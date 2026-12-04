package com.yohai.mycoffee.timer

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf

/**
 * Platform side of the brew timer. Only Android keeps a timer alive outside the composition;
 * other targets keep the existing in-app behavior.
 */
interface BrewTimerPlatform {
    val notificationsEnabled: State<Boolean>

    fun start(durationMillis: Long)

    fun stop()
}

fun noOpBrewTimerPlatform(): BrewTimerPlatform = object : BrewTimerPlatform {
    override val notificationsEnabled: State<Boolean> = mutableStateOf(true)

    override fun start(durationMillis: Long) = Unit

    override fun stop() = Unit
}
