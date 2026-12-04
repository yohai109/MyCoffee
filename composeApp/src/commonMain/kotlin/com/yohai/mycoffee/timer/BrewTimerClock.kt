package com.yohai.mycoffee.timer

import kotlin.time.TimeSource

/** Monotonic millisecond clock shared by the timer UI. */
object BrewTimerClock {
    private val origin = TimeSource.Monotonic.markNow()

    fun nowMillis(): Long = origin.elapsedNow().inWholeMilliseconds
}
