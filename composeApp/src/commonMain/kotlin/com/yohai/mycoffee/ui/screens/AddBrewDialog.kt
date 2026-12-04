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
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import com.yohai.mycoffee.database.BrewMethod
import com.yohai.mycoffee.database.BrewRecord
import com.yohai.mycoffee.database.CoffeeState
import com.yohai.mycoffee.database.CoffeeStock
import com.yohai.mycoffee.database.Settings
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import mycoffee.composeapp.generated.resources.*
import mycoffee.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Instant

private const val BREW_GRAMS_PER_OUNCE = 28.3495

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBrewDialog(
    coffeeStock: List<CoffeeStock>,
    onDismiss: () -> Unit,
    onConfirm: (coffeeStockId: Long, date: LocalDate, method: BrewMethod, dose: Double, brewTime: Int, yield: Double?, notes: String?) -> Unit,
    initialBrew: BrewRecord? = null,
    selectedCoffeeName: String? = null,
    settings: Settings = Settings.DEFAULT,
) {
    val isEditing = initialBrew != null
    val eligibleCoffeeStock = coffeeStock.filter {
        it.state == CoffeeState.OPEN || it.id == initialBrew?.coffeeStockId
    }
    var selectedCoffee by remember {
        mutableStateOf(
            initialBrew?.coffeeStockId
                ?: eligibleCoffeeStock.firstOrNull()?.id,
        )
    }
    var selectedDate by remember {
        mutableStateOf(
            initialBrew?.date ?: Clock.System.todayIn(TimeZone.currentSystemDefault()),
        )
    }
    var selectedMethod by remember { mutableStateOf(initialBrew?.method ?: settings.defaultBrewMethod) }
    var doseText by remember { mutableStateOf(initialBrew?.dose?.let { formatMeasurement(it, settings.useGrams) } ?: formatMeasurement(settings.defaultBrewDose, settings.useGrams)) }
    var brewTimeMinutes by remember { mutableStateOf(initialBrew?.brewTime?.div(60)?.toString() ?: "") }
    var brewTimeSeconds by remember { mutableStateOf(initialBrew?.brewTime?.rem(60)?.toString() ?: "") }
    var yieldText by remember { mutableStateOf(initialBrew?.yield?.let { formatMeasurement(it, settings.useGrams) } ?: formatMeasurement(settings.defaultBrewYield, settings.useGrams)) }
    var notes by remember { mutableStateOf(initialBrew?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var methodExpanded by remember { mutableStateOf(false) }
    var coffeeExpanded by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDayIn(TimeZone.UTC)
                .toEpochMilliseconds(),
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
                    text = if (isEditing) "Edit Brew" else "Add Brew",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                BrewFormSection("COFFEE & DATE")

                if (eligibleCoffeeStock.isEmpty()) {
                    Text(
                        "No open coffee in stock. Open a coffee bag first.",
                        color = MaterialTheme.colorScheme.error,
                    )
                } else {
                    ExposedDropdownMenuBox(
                        expanded = coffeeExpanded,
                        onExpandedChange = { coffeeExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = eligibleCoffeeStock.find { it.id == selectedCoffee }?.name
                                ?: selectedCoffeeName ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(Res.string.coffee)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = coffeeExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(
                            expanded = coffeeExpanded,
                            onDismissRequest = { coffeeExpanded = false },
                        ) {
                            eligibleCoffeeStock.forEach { coffee ->
                                DropdownMenuItem(
                                    text = { Text(coffee.name) },
                                    onClick = {
                                        selectedCoffee = coffee.id
                                        coffeeExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedDate.toString(),
                        onValueChange = {},
                        label = { Text(stringResource(Res.string.date)) },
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

                BrewFormSection("RECIPE")
                ExposedDropdownMenuBox(
                    expanded = methodExpanded,
                    onExpandedChange = { methodExpanded = it },
                ) {
                    OutlinedTextField(
                        value = formatBrewMethod(selectedMethod),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(Res.string.brew_method)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = methodExpanded,
                        onDismissRequest = { methodExpanded = false },
                    ) {
                        BrewMethod.entries.forEach { method ->
                            DropdownMenuItem(
                                text = { Text(formatBrewMethod(method)) },
                                onClick = {
                                    selectedMethod = method
                                    methodExpanded = false
                                },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = doseText,
                        onValueChange = { doseText = it },
                        label = { Text(stringResource(if (settings.useGrams) Res.string.dose_grams else Res.string.dose_ounces)) },
                        isError = measurementError(doseText, "Dose", if (settings.useGrams) 0.1 else gramsToOunces(0.1), if (settings.useGrams) 1000.0 else gramsToOunces(1000.0)) != null,
                        supportingText = measurementError(doseText, "Dose", if (settings.useGrams) 0.1 else gramsToOunces(0.1), if (settings.useGrams) 1000.0 else gramsToOunces(1000.0))?.let { { Text(it) } },
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = yieldText,
                        onValueChange = { yieldText = it },
                        label = { Text(stringResource(if (settings.useGrams) Res.string.yield_grams else Res.string.yield_ounces)) },
                        isError = optionalMeasurementError(yieldText, "Yield", if (settings.useGrams) 0.1 else gramsToOunces(0.1), if (settings.useGrams) 5000.0 else gramsToOunces(5000.0)) != null,
                        supportingText = optionalMeasurementError(yieldText, "Yield", if (settings.useGrams) 0.1 else gramsToOunces(0.1), if (settings.useGrams) 5000.0 else gramsToOunces(5000.0))?.let { { Text(it) } },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = brewTimeMinutes,
                        onValueChange = { brewTimeMinutes = it },
                        label = { Text(stringResource(Res.string.minutes)) },
                        isError = integerError(brewTimeMinutes, "Minutes", 0, 1440, required = false) != null,
                        supportingText = integerError(brewTimeMinutes, "Minutes", 0, 1440, required = false)?.let { { Text(it) } },
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = brewTimeSeconds,
                        onValueChange = { brewTimeSeconds = it },
                        label = { Text(stringResource(Res.string.seconds)) },
                        isError = integerError(brewTimeSeconds, "Seconds", 0, 59, required = false) != null,
                        supportingText = integerError(brewTimeSeconds, "Seconds", 0, 59, required = false)?.let { { Text(it) } },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                BrewFormSection("BREW NOTES")
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(Res.string.notes)) },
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
                    val dose = doseText.toDoubleOrNull() ?: 0.0
                    val minutes = brewTimeMinutes.toIntOrNull() ?: 0
                    val seconds = brewTimeSeconds.toIntOrNull() ?: 0
                    val doseError = measurementError(doseText, "Dose", if (settings.useGrams) 0.1 else gramsToOunces(0.1), if (settings.useGrams) 1000.0 else gramsToOunces(1000.0))
                    val yieldError = optionalMeasurementError(yieldText, "Yield", if (settings.useGrams) 0.1 else gramsToOunces(0.1), if (settings.useGrams) 5000.0 else gramsToOunces(5000.0))
                    val minutesError = integerError(brewTimeMinutes, "Minutes", 0, 1440, required = false)
                    val secondsError = integerError(brewTimeSeconds, "Seconds", 0, 59, required = false)
                    val totalBrewTime = minutes * 60 + seconds
                    val isValid = selectedCoffee != null &&
                        doseError == null &&
                        yieldError == null &&
                        minutesError == null &&
                        secondsError == null &&
                        isValidBrewTime(minutes, seconds)
                    Button(
                        onClick = {
                            val yield = yieldText.toDoubleOrNull()
                            onConfirm(
                                selectedCoffee!!,
                                selectedDate,
                                selectedMethod,
                                if (settings.useGrams) dose else dose * BREW_GRAMS_PER_OUNCE,
                                totalBrewTime,
                                yield?.let { if (settings.useGrams) it else it * BREW_GRAMS_PER_OUNCE },
                                notes.ifBlank { null },
                            )
                        },
                        enabled = isValid && selectedCoffee != null,
                    ) {
                        Text(if (isEditing) "Save" else "Add")
                    }
                }
            }
        }
    }
}

@Composable
private fun BrewFormSection(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
    )
}
