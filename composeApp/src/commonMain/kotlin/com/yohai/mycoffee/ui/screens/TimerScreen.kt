package com.yohai.mycoffee.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yohai.mycoffee.database.BrewMethod
import com.yohai.mycoffee.timer.BrewTimerClock
import com.yohai.mycoffee.timer.BrewTimerState
import com.yohai.mycoffee.timer.rememberBrewTimerPlatform
import kotlinx.coroutines.delay
import mycoffee.composeapp.generated.resources.Res
import mycoffee.composeapp.generated.resources.brew_complete
import mycoffee.composeapp.generated.resources.brew_timer
import mycoffee.composeapp.generated.resources.done
import mycoffee.composeapp.generated.resources.enter_positive_number
import mycoffee.composeapp.generated.resources.notifications_disabled
import mycoffee.composeapp.generated.resources.reset
import mycoffee.composeapp.generated.resources.seconds
import mycoffee.composeapp.generated.resources.start
import mycoffee.composeapp.generated.resources.stop
import mycoffee.composeapp.generated.resources.timer_finished
import org.jetbrains.compose.resources.stringResource

private fun timerPreset(method: BrewMethod) = when (method) {
    BrewMethod.ESPRESSO -> 30
    BrewMethod.POUR_OVER -> 210
    BrewMethod.FRENCH_PRESS -> 240
    BrewMethod.AEROPRESS -> 120
    BrewMethod.MOKA_POT -> 300
    BrewMethod.COLD_BREW -> 43200
    BrewMethod.DRIP -> 300
    BrewMethod.OTHER -> 180
}

fun timerDurationMillis(text: String): Long = text.toLongOrNull()?.takeIf { it > 0 }?.times(1000) ?: 0

@Composable
fun TimerScreen() {
    var method by remember { mutableStateOf(BrewMethod.ESPRESSO) }
    var duration by remember { mutableStateOf(timerPreset(method).toString()) }
    var timer by remember { mutableStateOf(BrewTimerState(durationMillis = timerDurationMillis(duration))) }
    var remaining by remember { mutableLongStateOf(timerDurationMillis(duration)) }
    val brewTimerPlatform = rememberBrewTimerPlatform()
    val notificationsEnabled by brewTimerPlatform.notificationsEnabled
    val running = timer.isRunning

    LaunchedEffect(timer.deadlineMillis) {
        while (timer.isRunning) {
            val now = BrewTimerClock.nowMillis()
            remaining = timer.remainingAt(now)
            timer = timer.completeIfDue(now)
            if (timer.isRunning) delay(100)
        }
    }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)) {
        Text(stringResource(Res.string.brew_timer), style = MaterialTheme.typography.headlineMedium)
        Text(formatBrewTime((remaining / 1000).toInt()), style = MaterialTheme.typography.displayLarge)
        if (running && !notificationsEnabled) {
            Text(stringResource(Res.string.notifications_disabled), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(BrewMethod.ESPRESSO, BrewMethod.POUR_OVER, BrewMethod.FRENCH_PRESS, BrewMethod.AEROPRESS).forEach { preset ->
                Button(onClick = {
                    method = preset
                    duration = timerPreset(preset).toString()
                    timer = timer.reset(timerPreset(preset) * 1000L)
                    remaining = timerPreset(preset) * 1000L
                }, enabled = !running) { Text(formatBrewMethod(preset)) }
            }
        }
        OutlinedTextField(
            duration,
            {
                duration = it
                if (!running) {
                    timer = timer.reset(timerDurationMillis(it))
                    remaining = timerDurationMillis(it)
                }
            },
            label = { Text(stringResource(Res.string.seconds)) },
            enabled = !running,
            isError = duration.isNotBlank() && timerDurationMillis(duration) == 0L,
            supportingText = if (duration.isNotBlank() && timerDurationMillis(duration) == 0L) {
                { Text(stringResource(Res.string.enter_positive_number)) }
            } else {
                null
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (running) {
                    timer = timer.stop()
                    brewTimerPlatform.stop()
                } else {
                    val durationMillis = timerDurationMillis(duration)
                    if (durationMillis > 0L) {
                        timer = timer.start(BrewTimerClock.nowMillis(), durationMillis)
                        remaining = durationMillis
                        brewTimerPlatform.start(durationMillis)
                    }
                }
            }, enabled = if (running) true else timerDurationMillis(duration) > 0) { Text(stringResource(if (running) Res.string.stop else Res.string.start)) }
            Button(onClick = {
                timer = timer.reset(timerDurationMillis(duration))
                remaining = timerDurationMillis(duration)
                brewTimerPlatform.stop()
            }) { Text(stringResource(Res.string.reset)) }
        }
    }
    if (timer.completed) AlertDialog(onDismissRequest = { timer = timer.dismissCompletion() }, title = { Text(stringResource(Res.string.brew_complete)) }, text = { Text(stringResource(Res.string.timer_finished)) }, confirmButton = { Button(onClick = { timer = timer.dismissCompletion() }) { Text(stringResource(Res.string.done)) } })
}
