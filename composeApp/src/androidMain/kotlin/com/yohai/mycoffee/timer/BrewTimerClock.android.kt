package com.yohai.mycoffee.timer

import android.os.SystemClock

actual object BrewTimerClock {
    actual fun nowMillis(): Long = SystemClock.elapsedRealtime()
}
