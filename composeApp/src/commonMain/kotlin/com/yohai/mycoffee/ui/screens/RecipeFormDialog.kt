package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.yohai.mycoffee.database.BrewMethod
import com.yohai.mycoffee.database.BrewRecipe
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecipeFormDialog(
    initial: BrewRecipe?,
    useGrams: Boolean,
    onDismiss: () -> Unit,
    onSave: (BrewRecipe) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var method by remember(initial) { mutableStateOf(initial?.method ?: BrewMethod.ESPRESSO) }
    var dose by remember(initial) { mutableStateOf(initial?.dose?.let { formatMeasurement(it, useGrams) } ?: "18") }
    var yield by remember(initial) { mutableStateOf(initial?.yield?.let { formatMeasurement(it, useGrams) } ?: "36") }
    var time by remember(initial) { mutableStateOf(initial?.brewTime?.toString() ?: "30") }
    var temperature by remember(initial) { mutableStateOf(initial?.waterTemperature?.let { formatMeasurement(it, useGrams) } ?: "") }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var expanded by remember { mutableStateOf(false) }
    val doseError = measurementError(dose, "Dose", 0.1, 1000.0)
    val yieldError = optionalMeasurementError(yield, "Yield", 0.1, 5000.0)
    val timeError = integerError(time, "Brew time", 1, 86400, true)
    val tempError = optionalMeasurementError(temperature, "Water temperature", 0.1, 1000.0)
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(if (initial == null) Res.string.new_recipe_title else Res.string.edit_recipe), style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(name, { name = it }, label = { Text(stringResource(Res.string.coffee_name)) }, modifier = Modifier.fillMaxWidth(), isError = name.isBlank())
                ExposedDropdownMenuBox(expanded, { expanded = it }) {
                    OutlinedTextField(formatBrewMethod(method), {}, readOnly = true, label = { Text(stringResource(Res.string.method)) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable))
                    ExposedDropdownMenu(expanded, { expanded = false }) {
                        BrewMethod.entries.forEach { option ->
                            DropdownMenuItem({ Text(formatBrewMethod(option)) }, {
                                method = option
                                expanded = false
                            })
                        }
                    }
                }
                MeasurementField(stringResource(Res.string.dose), dose, { dose = it }, doseError)
                MeasurementField(stringResource(Res.string.yield_optional), yield, { yield = it }, yieldError)
                MeasurementField(stringResource(Res.string.water_temperature_optional), temperature, { temperature = it }, tempError)
                OutlinedTextField(time, { time = it }, label = { Text(stringResource(Res.string.brew_time_seconds)) }, isError = timeError != null, supportingText = timeError?.let { { Text(it) } }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text(stringResource(Res.string.notes)) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
                    Button(onClick = {
                        onSave(
                            BrewRecipe(
                                initial?.id ?: 0,
                                name.trim(),
                                method,
                                dose.toDouble() * if (useGrams) 1.0 else 28.3495,
                                yield.toDoubleOrNull()?.times(if (useGrams) 1.0 else 28.3495),
                                time.toInt(),
                                temperature.toDoubleOrNull()?.times(if (useGrams) 1.0 else 28.3495),
                                notes.ifBlank { null },
                            ),
                        )
                    }, enabled = name.isNotBlank() && doseError == null && yieldError == null && tempError == null && timeError == null) { Text(stringResource(Res.string.save)) }
                }
            }
        }
    }
}

@Composable
private fun MeasurementField(label: String, value: String, onValueChange: (String) -> Unit, error: String?) {
    OutlinedTextField(value, onValueChange, label = { Text(label) }, isError = error != null, supportingText = error?.let { { Text(it) } }, modifier = Modifier.fillMaxWidth())
}
