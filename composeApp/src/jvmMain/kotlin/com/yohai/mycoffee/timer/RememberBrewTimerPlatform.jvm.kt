package com.yohai.mycoffee.timer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberBrewTimerPlatform(): BrewTimerPlatform = remember { noOpBrewTimerPlatform() }
