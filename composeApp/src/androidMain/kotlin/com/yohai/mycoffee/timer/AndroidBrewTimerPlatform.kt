package com.yohai.mycoffee.timer

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State

class AndroidBrewTimerPlatform(
    private val context: Context,
    private val notificationsEnabledState: MutableState<Boolean>,
    private val requestNotificationsPermission: () -> Unit,
) : BrewTimerPlatform {
    override val notificationsEnabled: State<Boolean> = notificationsEnabledState

    private var permissionRequested = false

    override fun start(durationMillis: Long) {
        if (durationMillis <= 0L) return
        if (!notificationsEnabledState.value && !permissionRequested) {
            permissionRequested = true
            requestNotificationsPermission()
        }
        BrewTimerService.start(context, durationMillis)
    }

    override fun stop() {
        BrewTimerService.stop(context)
    }
}
