package com.yohai.mycoffee

import org.junit.Test
import kotlin.test.assertEquals

class DatabaseNameTest {
    @Test
    fun releaseBuildAlwaysUsesProductionDatabase() {
        assertEquals(PRODUCTION_DATABASE_NAME, resolveDatabaseName(MainActivity.E2E_DATABASE_NAME, isDebuggable = false))
        assertEquals(PRODUCTION_DATABASE_NAME, resolveDatabaseName("attacker.db", isDebuggable = false))
    }

    @Test
    fun debuggableBuildAcceptsOnlyTheFixedE2eDatabaseName() {
        assertEquals(MainActivity.E2E_DATABASE_NAME, resolveDatabaseName(MainActivity.E2E_DATABASE_NAME, isDebuggable = true))
        assertEquals(PRODUCTION_DATABASE_NAME, resolveDatabaseName("../../files/attacker.db", isDebuggable = true))
        assertEquals(PRODUCTION_DATABASE_NAME, resolveDatabaseName(null, isDebuggable = true))
    }
}
