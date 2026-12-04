package com.yohai.mycoffee

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Files

internal const val TEST_TOKEN = "test-token"
internal const val TEST_CORS_ORIGIN = "http://localhost:5173"

internal val testJson = Json { ignoreUnknownKeys = true }

internal fun newTempDir(): File = Files.createTempDirectory("mycoffee-api").toFile()

internal fun apiTest(
    databaseDir: File,
    token: String? = TEST_TOKEN,
    block: suspend ApplicationTestBuilder.() -> Unit,
) = testApplication {
    application {
        module(
            ServerConfig(
                host = "127.0.0.1",
                port = 8080,
                token = token,
                databasePath = File(databaseDir, "coffee.db").absolutePath,
                corsOrigins = listOf(TEST_CORS_ORIGIN),
            ),
        )
    }
    block()
}

internal fun HttpRequestBuilder.authorized() {
    header(HttpHeaders.Authorization, "Bearer $TEST_TOKEN")
}

internal fun testCoffee(
    id: Long? = null,
    name: String = "Yirgacheffe",
    roaster: String = "Test Roaster",
    roastDate: String = "2026-01-02",
    openDate: String? = null,
    finishDate: String? = null,
    state: String = "NEW",
    size: Double = 250.0,
    remainingWeight: Double? = null,
    rating: Int? = null,
    origin: String? = null,
    process: String? = null,
    tastingNotes: String? = null,
    height: Int? = null,
    species: String? = null,
) = CoffeeDto(
    id = id,
    name = name,
    roaster = roaster,
    roastDate = roastDate,
    openDate = openDate,
    finishDate = finishDate,
    state = state,
    size = size,
    remainingWeight = remainingWeight,
    rating = rating,
    origin = origin,
    process = process,
    tastingNotes = tastingNotes,
    height = height,
    species = species,
)

internal fun testBrew(
    id: Long? = null,
    coffeeStockId: Long = 1,
    date: String = "2026-01-03",
    method: String = "POUR_OVER",
    dose: Double = 18.0,
    brewTime: Int = 150,
    yield: Double? = 36.0,
    notes: String? = "Good cup",
    tastingNotes: String? = null,
    tastingTags: String? = null,
    whatWentWell: String? = null,
    whatToImprove: String? = null,
    wouldMakeAgain: Boolean? = null,
) = BrewDto(
    id = id,
    coffeeStockId = coffeeStockId,
    date = date,
    method = method,
    dose = dose,
    brewTime = brewTime,
    yield = yield,
    notes = notes,
    tastingNotes = tastingNotes,
    tastingTags = tastingTags,
    whatWentWell = whatWentWell,
    whatToImprove = whatToImprove,
    wouldMakeAgain = wouldMakeAgain,
)
