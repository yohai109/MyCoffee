package com.yohai.mycoffee.timer

/**
 * Monotonic clock for the timer UI. Android uses elapsed realtime, which also advances while the
 * device is asleep, matching the foreground service's deadline.
 */
expect object BrewTimerClock {
    fun nowMillis(): Long
}
