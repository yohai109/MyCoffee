package com.yohai.mycoffee

import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yohai.mycoffee.database.AndroidDatabaseFactory
import com.yohai.mycoffee.database.initDatabase

internal const val PRODUCTION_DATABASE_NAME = "coffee.db"

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_DATABASE_NAME = "com.yohai.mycoffee.DATABASE_NAME"
        const val E2E_DATABASE_NAME = "coffee-e2e.db"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val isDebuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        val databaseName = resolveDatabaseName(intent.getStringExtra(EXTRA_DATABASE_NAME), isDebuggable)
        initDatabase(AndroidDatabaseFactory(this, databaseName))
        setContent {
            App()
        }
    }
}

/**
 * Only a debuggable build may switch to the fixed E2E database; the intent value is never used
 * as a path.
 */
internal fun resolveDatabaseName(
    requestedDatabaseName: String?,
    isDebuggable: Boolean,
): String = if (isDebuggable && requestedDatabaseName == MainActivity.E2E_DATABASE_NAME) {
    MainActivity.E2E_DATABASE_NAME
} else {
    PRODUCTION_DATABASE_NAME
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
