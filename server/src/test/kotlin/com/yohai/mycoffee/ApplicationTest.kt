package com.yohai.mycoffee

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals

class ApplicationTest {

    @Test
    fun testRoot() {
        val databaseDir = newTempDir()
        try {
            apiTest(databaseDir) {
                val response = client.get("/")
                assertEquals(HttpStatusCode.OK, response.status)
                assertEquals("Ktor: ${Greeting().greet()}", response.bodyAsText())
            }
        } finally {
            databaseDir.deleteRecursively()
        }
    }
}
