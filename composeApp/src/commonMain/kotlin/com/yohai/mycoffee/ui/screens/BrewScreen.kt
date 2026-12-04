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
import com.yohai.mycoffee.database.CoffeeStock
import com.yohai.mycoffee.database.Settings
import com.yohai.mycoffee.database.getDatabase
import kotlinx.coroutines.launch
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource

@Composable
fun BrewScreen(settings: Settings = Settings.DEFAULT) {
    val database = remember { getDatabase() }
    val scope = rememberCoroutineScope()
    val brewList: List<BrewRecord> by database.brewDao().getAllBrews()
        .collectAsState(initial = emptyList())
    val coffeeStock: List<CoffeeStock> by database.coffeeDao().getAllStock()
        .collectAsState(initial = emptyList())

    var showAddDialog by remember { mutableStateOf(false) }
    var editingBrew by remember { mutableStateOf<BrewRecord?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<BrewRecord?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (brewList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(bottom = 96.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(Res.string.brew_empty_title), style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(Res.string.brew_empty_message), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { showAddDialog = true }) { Text(stringResource(Res.string.log_brew)) }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        BrewAnalyticsCard(brewList, settings)
                        Text(
                            stringResource(Res.string.recent_brews),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                        )
                    }
                    items(brewList, key = { it.id }) { brew ->
                        val coffee = coffeeStock.find { it.id == brew.coffeeStockId }
                        BrewItem(
                            brew = brew,
                            coffeeName = coffee?.name ?: "Unknown Coffee",
                            settings = settings,
                            onEditClick = { editingBrew = brew },
                            onDeleteClick = { showDeleteConfirm = brew },
                        )
                    }
                }
            }
        }
        FloatingActionButton(onClick = { showAddDialog = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.add_brew))
        }
        if (showAddDialog) {
            AddBrewDialog(
                coffeeStock = coffeeStock,
                settings = settings,
                onDismiss = { showAddDialog = false },
                onConfirm = { coffeeStockId, date, method, dose, brewTime, yield, notes ->
                    scope.launch {
                        database.brewDao().insertBrew(
                            BrewRecord(
                                coffeeStockId = coffeeStockId,
                                date = date,
                                method = method,
                                dose = dose,
                                brewTime = brewTime,
                                yield = yield,
                                notes = notes,
                            ),
                        )
                        val stock = coffeeStock.find { it.id == coffeeStockId }
                        stock?.let {
                            val currentRemaining = it.remainingWeight ?: it.size
                            val newRemaining = (currentRemaining - dose).coerceAtLeast(0.0)
                            database.coffeeDao().updateStock(
                                it.copy(remainingWeight = newRemaining),
                            )
                        }
                        showAddDialog = false
                    }
                },
            )
        }

        editingBrew?.let { brew ->
            val coffee = coffeeStock.find { it.id == brew.coffeeStockId }
            AddBrewDialog(
                initialBrew = brew,
                coffeeStock = coffeeStock,
                settings = settings,
                selectedCoffeeName = coffee?.name,
                onDismiss = { editingBrew = null },
                onConfirm = { coffeeStockId, date, method, dose, brewTime, yield, notes ->
                    scope.launch {
                        database.brewDao().updateBrew(
                            brew.copy(
                                coffeeStockId = coffeeStockId,
                                date = date,
                                method = method,
                                dose = dose,
                                brewTime = brewTime,
                                yield = yield,
                                notes = notes,
                            ),
                        )
                        val oldStock = coffeeStock.find { it.id == brew.coffeeStockId }
                        val newStock = coffeeStock.find { it.id == coffeeStockId }
                        if (oldStock?.id == newStock?.id) {
                            newStock?.let {
                                database.coffeeDao().updateStock(
                                    it.copy(
                                        remainingWeight = remainingAfterBrewEdit(
                                            stock = it,
                                            oldDose = brew.dose,
                                            newDose = dose,
                                        ),
                                    ),
                                )
                            }
                        } else {
                            oldStock?.let {
                                database.coffeeDao().updateStock(
                                    it.copy(
                                        remainingWeight = remainingAfterRestoringBrew(
                                            stock = it,
                                            dose = brew.dose,
                                        ),
                                    ),
                                )
                            }
                            newStock?.let {
                                database.coffeeDao().updateStock(
                                    it.copy(
                                        remainingWeight = remainingAfterBrew(dose = dose, stock = it),
                                    ),
                                )
                            }
                        }
                        editingBrew = null
                    }
                },
            )
        }

        showDeleteConfirm?.let { brew ->
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = null },
                title = { Text(stringResource(Res.string.delete_brew)) },
                text = { Text(stringResource(Res.string.delete_brew_confirmation)) },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            coffeeStock.find { it.id == brew.coffeeStockId }?.let { stock ->
                                database.coffeeDao().updateStock(
                                    stock.copy(
                                        remainingWeight = remainingAfterRestoringBrew(
                                            stock = stock,
                                            dose = brew.dose,
                                        ),
                                    ),
                                )
                            }
                            database.brewDao().deleteBrew(brew)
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

fun remainingAfterBrew(stock: CoffeeStock, dose: Double): Double {
    val currentRemaining = stock.remainingWeight ?: stock.size
    return (currentRemaining - dose).coerceAtLeast(0.0)
}

fun remainingAfterRestoringBrew(stock: CoffeeStock, dose: Double): Double {
    val currentRemaining = stock.remainingWeight ?: stock.size
    return (currentRemaining + dose).coerceAtMost(stock.size)
}

fun remainingAfterBrewEdit(stock: CoffeeStock, oldDose: Double, newDose: Double): Double {
    val currentRemaining = stock.remainingWeight ?: stock.size
    return (currentRemaining + oldDose - newDose).coerceIn(0.0, stock.size)
}
