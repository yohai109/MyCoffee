package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yohai.mycoffee.database.BrewRecord
import com.yohai.mycoffee.database.CoffeeDatabase
import com.yohai.mycoffee.database.CoffeeState
import com.yohai.mycoffee.database.CoffeeStock
import com.yohai.mycoffee.database.Settings
import com.yohai.mycoffee.database.getDatabase
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Clock

@Composable
fun StockScreen(settings: Settings = Settings.DEFAULT) {
    val database = remember { getDatabase() }
    val scope = rememberCoroutineScope()
    val stockList: List<CoffeeStock> by database.coffeeDao().getAllStock()
        .collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var editingStock by remember { mutableStateOf<CoffeeStock?>(null) }
    var finishingStock by remember { mutableStateOf<CoffeeStock?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<CoffeeStock?>(null) }
    var finishedBagsExpanded by remember { mutableStateOf(false) }

    val activeStockList = remember(stockList) {
        stockList.filter { it.state != CoffeeState.FINISHED }.sortedBy {
            when (it.state) {
                CoffeeState.OPEN -> 0
                CoffeeState.NEW -> 1
                CoffeeState.FINISHED -> 2
            }
        }
    }

    val finishedStockList = remember(stockList) {
        stockList.filter { it.state == CoffeeState.FINISHED }.sortedByDescending { it.rating ?: 0 }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            val contentPadding = PaddingValues(bottom = 96.dp)
            if (stockList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(Res.string.stock_empty_title), style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(Res.string.stock_empty_message), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { showAddDialog = true }) { Text(stringResource(Res.string.add_coffee)) }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item { StatisticsBanner(stockList, settings = settings) }
                    if (activeStockList.any { it.state == CoffeeState.OPEN }) {
                        item {
                            Text(
                                stringResource(Res.string.currently_open),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                    items(activeStockList, key = { it.id }) { stock ->
                        StockItem(
                            stock = stock,
                            settings = settings,
                            onOpenClick = {
                                scope.launch {
                                    database.coffeeDao().updateStock(
                                        stock.copy(
                                            state = CoffeeState.OPEN,
                                            openDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
                                            remainingWeight = stock.size,
                                        ),
                                    )
                                }
                            },
                            onFinishClick = { finishingStock = stock },
                            onEditClick = { editingStock = stock },
                            onDeleteClick = { showDeleteConfirm = stock },
                        )
                    }
                    if (finishedStockList.isNotEmpty()) {
                        item { FinishedBagsHeader(finishedStockList.size, finishedBagsExpanded) { finishedBagsExpanded = !finishedBagsExpanded } }
                        if (finishedBagsExpanded) {
                            items(finishedStockList, key = { it.id }) { stock ->
                                StockItem(stock, settings, onDeleteClick = { showDeleteConfirm = stock })
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.add_stock))
        }

        if (showAddDialog) {
            AddStockDialog(
                defaultBagSize = settings.defaultBagSize,
                useGrams = settings.useGrams,
                onDismiss = { showAddDialog = false },
                onConfirm = { name, roaster, size, roastDate, origin, process, notes, height, species ->
                    scope.launch {
                        database.coffeeDao().insertStock(
                            CoffeeStock(
                                name = name,
                                roaster = roaster,
                                state = CoffeeState.NEW,
                                size = size,
                                roastDate = roastDate,
                                openDate = null,
                                finishDate = null,
                                origin = origin,
                                process = process,
                                tastingNotes = notes,
                                height = height,
                                species = species,
                            ),
                        )
                        showAddDialog = false
                    }
                },
            )
        }

        editingStock?.let { stock ->
            AddStockDialog(
                initialStock = stock,
                useGrams = settings.useGrams,
                onDismiss = { editingStock = null },
                onConfirm = { name, roaster, size, roastDate, origin, process, notes, height, species ->
                    scope.launch {
                        database.coffeeDao().updateStock(
                            stock.copy(
                                name = name,
                                roaster = roaster,
                                size = size,
                                roastDate = roastDate,
                                origin = origin,
                                process = process,
                                tastingNotes = notes,
                                height = height,
                                species = species,
                            ),
                        )
                        editingStock = null
                    }
                },
            )
        }

        finishingStock?.let { stock ->
            FinishStockDialog(
                stock = stock,
                onDismiss = { finishingStock = null },
                onConfirm = { rating ->
                    scope.launch {
                        database.coffeeDao().updateStock(
                            stock.copy(
                                state = CoffeeState.FINISHED,
                                finishDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
                                rating = rating,
                            ),
                        )
                        finishingStock = null
                    }
                },
            )
        }

        showDeleteConfirm?.let { stock ->
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = null },
                title = { Text(stringResource(Res.string.delete_bag)) },
                text = { Text(stringResource(Res.string.delete_bag_confirmation)) },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            database.brewDao().deleteBrewsForCoffee(stock.id)
                            database.coffeeDao().deleteStock(stock)
                            showDeleteConfirm = null
                        }
                    }) {
                        Text(stringResource(Res.string.delete))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = null }) {
                        Text(stringResource(Res.string.cancel))
                    }
                },
            )
        }
    }
}

suspend fun insertDummyStock(database: CoffeeDatabase) {
    database.coffeeDao().insertStock(
        CoffeeStock(
            name = "tmp",
            roaster = "tmp",
            state = CoffeeState.NEW,
            size = 250.0,
            roastDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            openDate = null,
            finishDate = null,
        ),
    )
}

fun calculateAverageOpenTime(stockList: List<CoffeeStock>): Double? {
    val finishedBags = stockList.filter { stock ->
        stock.openDate != null && stock.finishDate != null
    }

    if (finishedBags.isEmpty()) {
        return null
    }

    val totalDays = finishedBags.sumOf { stock ->
        val openDate = stock.openDate!!
        val finishDate = stock.finishDate!!
        (finishDate.toEpochDays() - openDate.toEpochDays()).toDouble()
    }

    return totalDays / finishedBags.size
}

fun calculateAverageRating(stockList: List<CoffeeStock>): Double? {
    val ratedBags = stockList.filter { it.state == CoffeeState.FINISHED && it.rating != null }

    if (ratedBags.isEmpty()) {
        return null
    }

    return ratedBags.sumOf { it.rating!! }.toDouble() / ratedBags.size
}

fun calculateBrewStats(brewList: List<BrewRecord>): Pair<Int, Int>? {
    if (brewList.isEmpty()) return null
    val totalBrews = brewList.size
    val avgDose = brewList.map { it.dose }.average().roundToInt()
    return Pair(totalBrews, avgDose)
}
