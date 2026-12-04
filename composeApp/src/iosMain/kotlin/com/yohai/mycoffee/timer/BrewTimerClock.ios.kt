package com.yohai.mycoffee.timer

import kotlin.time.TimeSource

actual object BrewTimerClock {
    private val origin = TimeSource.Monotonic.markNow()

    actual fun nowMillis(): Long = origin.elapsedNow().inWholeMilliseconds
}
