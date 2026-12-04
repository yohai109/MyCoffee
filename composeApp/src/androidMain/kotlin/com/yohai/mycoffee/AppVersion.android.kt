package com.yohai.mycoffee

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberAppVersion(): AppVersion {
    val context = LocalContext.current
    return remember(context) {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        AppVersion(
            name = packageInfo.versionName ?: "Unknown",
            code = packageInfo.longVersionCode,
        )
    }
}
