package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yohai.mycoffee.database.BrewRecipe
import com.yohai.mycoffee.database.Settings

@Composable
fun RecipePreviewCard(recipe: BrewRecipe, settings: Settings = Settings.DEFAULT) {
    Column(Modifier.padding(12.dp)) {
        Text("${recipe.name} · ${formatBrewMethod(recipe.method)}", style = MaterialTheme.typography.titleMedium)
        Text("Dose ${formatDisplayMeasurement(recipe.dose, settings.useGrams)}${if (settings.useGrams) "g" else "oz"} · Yield ${recipe.yield?.let { formatDisplayMeasurement(it, settings.useGrams) } ?: "-"}")
    }
}
