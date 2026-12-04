package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yohai.mycoffee.database.BrewRecipe
import com.yohai.mycoffee.database.CoffeeDatabase
import com.yohai.mycoffee.database.Settings
import com.yohai.mycoffee.database.getDatabase
import kotlinx.coroutines.launch
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecipeScreen(
    database: CoffeeDatabase = remember { getDatabase() },
    settings: Settings = Settings.DEFAULT,
) {
    val recipes by database.recipeDao().getAllRecipes().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<BrewRecipe?>(null) }
    var showNew by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(query, { query = it }, label = { Text(stringResource(Res.string.search_recipes)) }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { showNew = true }) { Text(stringResource(Res.string.new_recipe)) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(recipes.filter { it.name.contains(query, true) }, key = { it.id }) { recipe ->
                Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${recipe.name} · ${formatBrewMethod(recipe.method)}", style = MaterialTheme.typography.titleMedium)
                        Text("Dose ${formatDisplayMeasurement(recipe.dose, settings.useGrams)}${if (settings.useGrams) "g" else "oz"} · Yield ${recipe.yield?.let { formatDisplayMeasurement(it, settings.useGrams) + if (settings.useGrams) "g" else "oz" } ?: "-"} · ${recipe.brewTime}s")
                        Text("Water ${recipe.waterTemperature?.let { formatDisplayMeasurement(it, settings.useGrams) + if (settings.useGrams) "g" else "oz" } ?: "-"}")
                        Row {
                            TextButton(onClick = { editing = recipe }) { Text(stringResource(Res.string.edit)) }
                            TextButton(onClick = { scope.launch { database.recipeDao().insertRecipe(recipe.copy(id = 0, name = "${recipe.name} copy")) } }) { Text(stringResource(Res.string.copy)) }
                            TextButton(onClick = { scope.launch { database.recipeDao().deleteRecipe(recipe) } }) { Text(stringResource(Res.string.delete)) }
                        }
                    }
                }
            }
        }
    }
    if (showNew || editing != null) {
        RecipeFormDialog(
            initial = editing,
            useGrams = settings.useGrams,
            onDismiss = {
                editing = null
                showNew = false
            },
            onSave = { recipe ->
                scope.launch { if (recipe.id == 0L) database.recipeDao().insertRecipe(recipe) else database.recipeDao().updateRecipe(recipe) }
                editing = null
                showNew = false
            },
        )
    }
}
