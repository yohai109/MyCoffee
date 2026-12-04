package com.yohai.mycoffee

import androidx.compose.runtime.Composable

data class AppVersion(
    val name: String,
    val code: Long? = null,
)

@Composable
expect fun rememberAppVersion(): AppVersion
