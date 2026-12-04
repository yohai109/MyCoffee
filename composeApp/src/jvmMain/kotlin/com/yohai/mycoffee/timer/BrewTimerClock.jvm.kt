package com.yohai.mycoffee.timer

actual object BrewTimerClock {
    actual fun nowMillis(): Long = System.nanoTime() / 1_000_000
}
