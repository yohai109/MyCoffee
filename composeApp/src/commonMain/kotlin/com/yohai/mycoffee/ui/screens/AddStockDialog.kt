package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.yohai.mycoffee.database.CoffeeStock
import com.yohai.mycoffee.database.ProcessMethod
import com.yohai.mycoffee.database.Settings
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Instant

private val ORIGIN_OPTIONS = listOf(
    "Ethiopia", "Colombia", "Kenya", "Brazil", "Costa Rica", "Guatemala",
    "Sumatra", "Tanzania", "Rwanda", "Honduras", "Mexico", "Panama",
    "Peru", "Java", "Yemen", "India", "Uganda", "Burundi", "Papua New Guinea", "Other",
)

private val SPECIES_OPTIONS = listOf("Arabica", "Robusta", "Liberica", "Excelsa")
private fun weightUnit(useGrams: Boolean): String = if (useGrams) "grams" else "oz"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStockDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, roaster: String, size: Double, roastDate: LocalDate, origin: String?, process: ProcessMethod?, tastingNotes: String?, height: Int?, species: String?) -> Unit,
    initialStock: CoffeeStock? = null,
    defaultBagSize: Double = Settings.DEFAULT.defaultBagSize,
    useGrams: Boolean = Settings.DEFAULT.useGrams,
) {
    val isEditing = initialStock != null
    var name by remember { mutableStateOf(initialStock?.name ?: "") }
    var roaster by remember { mutableStateOf(initialStock?.roaster ?: "") }
    var sizeText by remember { mutableStateOf(initialStock?.size?.let { formatMeasurement(it, useGrams) } ?: formatMeasurement(defaultBagSize, useGrams)) }
    var selectedDate by remember { mutableStateOf(initialStock?.roastDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(initialStock?.origin ?: "") }
    var originExpanded by remember { mutableStateOf(false) }
    var process by remember { mutableStateOf(initialStock?.process) }
    var tastingNotes by remember { mutableStateOf(initialStock?.tastingNotes ?: "") }
    var heightText by remember { mutableStateOf(initialStock?.height?.toString() ?: "") }
    var species by remember { mutableStateOf(initialStock?.species ?: "") }
    var speciesExpanded by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate?.atStartOfDayIn(TimeZone.UTC)
                ?.toEpochMilliseconds()
                ?: Clock.System.now().toEpochMilliseconds(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = Instant.fromEpochMilliseconds(millis)
                            .toLocalDateTime(TimeZone.UTC).date
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(Res.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = stringResource(if (isEditing) Res.string.edit_stock else Res.string.add_new_stock),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(Res.string.coffee_name)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = roaster,
                    onValueChange = { roaster = it },
                    label = { Text(stringResource(Res.string.roaster)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = sizeText,
                    onValueChange = { sizeText = it },
                    label = { Text(stringResource(if (useGrams) Res.string.size_grams else Res.string.size_ounces)) },
                    isError = measurementError(sizeText, "Size", 0.1, if (useGrams) 10000.0 else gramsToOunces(10000.0)) != null,
                    supportingText = measurementError(sizeText, "Size", 0.1, if (useGrams) 10000.0 else gramsToOunces(10000.0))?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedDate?.toString() ?: "",
                        onValueChange = {},
                        label = { Text(stringResource(Res.string.roast_date)) },
                        readOnly = true,
                        trailingIcon = {
                            Icon(Icons.Default.CalendarMonth, contentDescription = stringResource(Res.string.select_date))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true },
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                val filteredOrigins =
                    ORIGIN_OPTIONS.filter { it.contains(origin, ignoreCase = true) }
                ExposedDropdownMenuBox(
                    expanded = originExpanded && filteredOrigins.isNotEmpty(),
                    onExpandedChange = { originExpanded = it },
                ) {
                    OutlinedTextField(
                        value = origin,
                        onValueChange = {
                            origin = it
                            originExpanded = true
                        },
                        label = { Text(stringResource(Res.string.origin)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = originExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = originExpanded && filteredOrigins.isNotEmpty(),
                        onDismissRequest = { originExpanded = false },
                    ) {
                        filteredOrigins.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    origin = option
                                    originExpanded = false
                                },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                var processExpanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = process?.name?.replace("_", " ") ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(Res.string.process)) },
                        trailingIcon = {
                            Icon(
                                if (processExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = stringResource(Res.string.select_process),
                                modifier = Modifier.clickable { processExpanded = !processExpanded },
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DropdownMenu(
                        expanded = processExpanded,
                        onDismissRequest = { processExpanded = false },
                    ) {
                        ProcessMethod.entries.forEach { method ->
                            DropdownMenuItem(
                                text = { Text(method.name.replace("_", " ")) },
                                onClick = {
                                    process = method
                                    processExpanded = false
                                },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = { Text(stringResource(Res.string.height_masl)) },
                    isError = integerError(heightText, "Height", 0, 10000, required = false) != null,
                    supportingText = integerError(heightText, "Height", 0, 10000, required = false)?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                val filteredSpecies =
                    SPECIES_OPTIONS.filter { it.contains(species, ignoreCase = true) }
                ExposedDropdownMenuBox(
                    expanded = speciesExpanded && filteredSpecies.isNotEmpty(),
                    onExpandedChange = { speciesExpanded = it },
                ) {
                    OutlinedTextField(
                        value = species,
                        onValueChange = {
                            species = it
                            speciesExpanded = true
                        },
                        label = { Text(stringResource(Res.string.species)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = speciesExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = speciesExpanded && filteredSpecies.isNotEmpty(),
                        onDismissRequest = { speciesExpanded = false },
                    ) {
                        filteredSpecies.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    species = option
                                    speciesExpanded = false
                                },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = tastingNotes,
                    onValueChange = { tastingNotes = it },
                    label = { Text(stringResource(Res.string.tasting_notes)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    val size = sizeText.toDoubleOrNull() ?: 0.0
                    val sizeError = measurementError(sizeText, "Size", 0.1, if (useGrams) 10000.0 else gramsToOunces(10000.0))
                    val heightError = integerError(heightText, "Height", 0, 10000, required = false)
                    val isValid = name.isNotBlank() &&
                        roaster.isNotBlank() &&
                        sizeError == null &&
                        heightError == null &&
                        selectedDate != null
                    TextButton(
                        onClick = {
                            onConfirm(
                                name, roaster, if (useGrams) size else ouncesToGrams(size), selectedDate!!,
                                origin.ifBlank { null },
                                process,
                                tastingNotes.ifBlank { null },
                                heightText.toIntOrNull(),
                                species.ifBlank { null },
                            )
                        },
                        enabled = isValid,
                    ) {
                        Text(stringResource(if (isEditing) Res.string.save else Res.string.add))
                    }
                }
            }
        }
    }
}
