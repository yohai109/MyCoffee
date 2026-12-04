package com.yohai.mycoffee

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.options
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ApiTest {

    private lateinit var databaseDir: File

    @BeforeTest
    fun setUp() {
        databaseDir = newTempDir()
    }

    @AfterTest
    fun tearDown() {
        databaseDir.deleteRecursively()
    }

    @Test
    fun coffeeCrud() = apiTest(databaseDir) {
        val empty = client.get("/api/coffee") { authorized() }
        assertEquals(HttpStatusCode.OK, empty.status)
        assertEquals(emptyList(), empty.decode<List<CoffeeDto>>())

        val create = client.post("/api/coffee") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(testCoffee()))
        }
        assertEquals(HttpStatusCode.Created, create.status, create.bodyAsText())
        val created = create.decode<CoffeeDto>()
        val id = assertNotNull(created.id)
        assertTrue(id > 0)
        assertEquals("/api/coffee/$id", create.headers[HttpHeaders.Location])

        val list = client.get("/api/coffee") { authorized() }.decode<List<CoffeeDto>>()
        assertEquals(1, list.size)

        val fetched = client.get("/api/coffee/$id") { authorized() }
        assertEquals(HttpStatusCode.OK, fetched.status)
        assertEquals("Yirgacheffe", fetched.decode<CoffeeDto>().name)

        val update = client.put("/api/coffee/$id") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(
                testJson.encodeToString(
                    testCoffee(id = id, name = "Updated", state = "OPEN", openDate = "2026-01-04"),
                ),
            )
        }
        assertEquals(HttpStatusCode.OK, update.status, update.bodyAsText())
        val updated = update.decode<CoffeeDto>()
        assertEquals("Updated", updated.name)
        assertEquals("OPEN", updated.state)
        assertEquals("2026-01-04", updated.openDate)

        val delete = client.delete("/api/coffee/$id") { authorized() }
        assertEquals(HttpStatusCode.NoContent, delete.status)
        assertEquals(
            HttpStatusCode.NotFound,
            client.get("/api/coffee/$id") { authorized() }.status,
        )
        assertEquals(
            HttpStatusCode.NotFound,
            client.delete("/api/coffee/$id") { authorized() }.status,
        )
    }

    @Test
    fun brewCrudAndCoffeeDeleteCascades() = apiTest(databaseDir) {
        val coffee = client.createCoffee()
        val coffeeId = assertNotNull(coffee.id)

        assertEquals(
            emptyList(),
            client.get("/api/brews") { authorized() }.decode<List<BrewDto>>(),
        )

        val brew = client.createBrew(testBrew(coffeeStockId = coffeeId))
        val brewId = assertNotNull(brew.id)

        val list = client.get("/api/brews") { authorized() }.decode<List<BrewDto>>()
        assertEquals(1, list.size)
        assertEquals(coffeeId, list[0].coffeeStockId)

        val update = client.put("/api/brews/$brewId") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(
                testJson.encodeToString(
                    testBrew(id = brewId, coffeeStockId = coffeeId, notes = "Updated notes"),
                ),
            )
        }
        assertEquals(HttpStatusCode.OK, update.status, update.bodyAsText())
        assertEquals("Updated notes", update.decode<BrewDto>().notes)

        assertEquals(
            HttpStatusCode.NoContent,
            client.delete("/api/brews/$brewId") { authorized() }.status,
        )
        assertEquals(
            HttpStatusCode.NotFound,
            client.get("/api/brews/$brewId") { authorized() }.status,
        )

        client.createBrew(testBrew(coffeeStockId = coffeeId))
        assertEquals(
            HttpStatusCode.NoContent,
            client.delete("/api/coffee/$coffeeId") { authorized() }.status,
        )
        assertEquals(
            emptyList(),
            client.get("/api/brews") { authorized() }.decode<List<BrewDto>>(),
        )
    }

    @Test
    fun validationReturnsClientErrors() = apiTest(databaseDir) {
        suspend fun postCoffee(dto: CoffeeDto): HttpResponse = client.post("/api/coffee") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(dto))
        }

        assertEquals(HttpStatusCode.BadRequest, postCoffee(testCoffee(name = " ")).status)
        assertEquals(
            HttpStatusCode.BadRequest,
            postCoffee(testCoffee(roastDate = "not-a-date")).status,
        )
        assertEquals(HttpStatusCode.BadRequest, postCoffee(testCoffee(state = "UNKNOWN")).status)
        assertEquals(HttpStatusCode.BadRequest, postCoffee(testCoffee(size = 0.0)).status)
        assertEquals(HttpStatusCode.BadRequest, postCoffee(testCoffee(rating = 6)).status)
        assertEquals(
            HttpStatusCode.BadRequest,
            postCoffee(testCoffee(openDate = "2026-01-01", roastDate = "2026-01-02")).status,
        )
        assertEquals(
            HttpStatusCode.BadRequest,
            postCoffee(testCoffee(remainingWeight = 300.0, size = 250.0)).status,
        )

        val malformed = client.post("/api/coffee") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody("{not valid json")
        }
        assertEquals(HttpStatusCode.BadRequest, malformed.status)
        assertTrue(malformed.decode<ErrorResponse>().error.isNotBlank())

        val missingFields = client.post("/api/coffee") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody("""{"name":"Only a name"}""")
        }
        assertEquals(HttpStatusCode.BadRequest, missingFields.status)

        val coffee = client.createCoffee()
        val id = assertNotNull(coffee.id)
        val idMismatch = client.put("/api/coffee/$id") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(testCoffee(id = id + 1)))
        }
        assertEquals(HttpStatusCode.BadRequest, idMismatch.status)

        assertEquals(
            HttpStatusCode.BadRequest,
            client.get("/api/coffee/not-a-number") { authorized() }.status,
        )
        assertEquals(
            HttpStatusCode.BadRequest,
            client.get("/api/coffee/0") { authorized() }.status,
        )
        assertEquals(
            HttpStatusCode.NotFound,
            client.put("/api/coffee/${id + 1}") {
                authorized()
                contentType(ContentType.Application.Json)
                setBody(testJson.encodeToString(testCoffee(id = id + 1)))
            }.status,
        )
        assertEquals(
            HttpStatusCode.NotFound,
            client.delete("/api/coffee/${id + 1}") { authorized() }.status,
        )

        val missingCoffee = client.post("/api/brews") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(testBrew(coffeeStockId = 9999)))
        }
        assertEquals(HttpStatusCode.BadRequest, missingCoffee.status)

        val badBrew = client.post("/api/brews") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(testBrew(coffeeStockId = id, method = "TEAPOT")))
        }
        assertEquals(HttpStatusCode.BadRequest, badBrew.status)

        val badBrewTime = client.post("/api/brews") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(testBrew(coffeeStockId = id, brewTime = -1)))
        }
        assertEquals(HttpStatusCode.BadRequest, badBrewTime.status)
    }

    @Test
    fun oversizedBodyReturns413() = apiTest(databaseDir) {
        val response = client.post("/api/coffee") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody("x".repeat(5 * 1024 * 1024 + 1))
        }
        assertEquals(HttpStatusCode.PayloadTooLarge, response.status)
    }

    @Test
    fun authRequiresConfiguredToken() = apiTest(databaseDir) {
        assertEquals(HttpStatusCode.Unauthorized, client.get("/api/coffee").status)
        assertEquals(HttpStatusCode.Unauthorized, client.get("/api/export").status)
        assertEquals(
            HttpStatusCode.Unauthorized,
            client.get("/api/coffee") {
                header(HttpHeaders.Authorization, "Bearer wrong-token")
            }.status,
        )
        assertEquals(HttpStatusCode.OK, client.get("/api/coffee") { authorized() }.status)
        assertEquals(HttpStatusCode.OK, client.get("/").status)
    }

    @Test
    fun noTokenModeAllowsLoopbackOnly() {
        val databaseDir = newTempDir()
        try {
            apiTest(databaseDir, token = null) {
                assertEquals(HttpStatusCode.OK, client.get("/api/coffee").status)
            }
        } finally {
            databaseDir.deleteRecursively()
        }

        assertFailsWith<IllegalArgumentException> {
            ServerConfig(host = "0.0.0.0", token = null)
        }
        assertFailsWith<IllegalArgumentException> {
            ServerConfig(host = "127.0.0.1", token = "")
        }
        assertFailsWith<IllegalArgumentException> {
            ServerConfig(corsOrigins = listOf("*"))
        }
        assertFailsWith<IllegalArgumentException> {
            ServerConfig(corsOrigins = listOf("http://localhost:5173/path"))
        }
        assertEquals(
            "0.0.0.0",
            ServerConfig(host = "0.0.0.0", token = "configured").host,
        )
    }

    @Test
    fun persistenceSurvivesRestart() {
        apiTest(databaseDir) {
            client.createCoffee(testCoffee(name = "Persisted"))
        }

        apiTest(databaseDir) {
            val list = client.get("/api/coffee") { authorized() }.decode<List<CoffeeDto>>()
            assertEquals(1, list.size)
            assertEquals("Persisted", list[0].name)
        }
    }

    @Test
    fun exportImportRoundTripAndAtomicReplacement() = apiTest(databaseDir) {
        val coffee = client.createCoffee()
        client.createBrew(testBrew(coffeeStockId = assertNotNull(coffee.id)))

        val exported = client.get("/api/export") { authorized() }
        assertEquals(HttpStatusCode.OK, exported.status)
        val payload = exported.decode<ExportDto>()
        assertEquals(1, payload.coffee.size)
        assertEquals(1, payload.brews.size)

        val imported = client.post("/api/import") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(exported.bodyAsText())
        }
        assertEquals(HttpStatusCode.OK, imported.status, imported.bodyAsText())
        val result = imported.decode<ImportResult>()
        assertEquals(1, result.coffee)
        assertEquals(1, result.brews)

        val reexported = client.get("/api/export") { authorized() }.decode<ExportDto>()
        assertEquals(payload.coffee, reexported.coffee)
        assertEquals(payload.brews, reexported.brews)

        val invalid = payload.copy(
            brews = listOf(testBrew(id = 1, coffeeStockId = 9999)),
        )
        val rejected = client.post("/api/import") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(invalid))
        }
        assertEquals(HttpStatusCode.BadRequest, rejected.status)

        val unchanged = client.get("/api/export") { authorized() }.decode<ExportDto>()
        assertEquals(payload.coffee, unchanged.coffee)
        assertEquals(payload.brews, unchanged.brews)
    }

    @Test
    fun corsAllowsOnlyConfiguredOrigins() = apiTest(databaseDir) {
        val preflight = client.options("/api/coffee") {
            header(HttpHeaders.Origin, TEST_CORS_ORIGIN)
            header(HttpHeaders.AccessControlRequestMethod, "POST")
            header(HttpHeaders.AccessControlRequestHeaders, "content-type,authorization")
        }
        assertEquals(
            TEST_CORS_ORIGIN,
            preflight.headers[HttpHeaders.AccessControlAllowOrigin],
        )
        assertTrue(preflight.headers[HttpHeaders.AccessControlAllowOrigin] != "*")

        val disallowed = client.options("/api/coffee") {
            header(HttpHeaders.Origin, "http://evil.example")
            header(HttpHeaders.AccessControlRequestMethod, "POST")
            header(HttpHeaders.AccessControlRequestHeaders, "content-type")
        }
        assertNull(disallowed.headers[HttpHeaders.AccessControlAllowOrigin])
    }

    private suspend fun HttpClient.createCoffee(coffee: CoffeeDto = testCoffee()): CoffeeDto {
        val response = post("/api/coffee") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(coffee))
        }
        assertEquals(HttpStatusCode.Created, response.status, response.bodyAsText())
        return response.decode()
    }

    private suspend fun HttpClient.createBrew(brew: BrewDto): BrewDto {
        val response = post("/api/brews") {
            authorized()
            contentType(ContentType.Application.Json)
            setBody(testJson.encodeToString(brew))
        }
        assertEquals(HttpStatusCode.Created, response.status, response.bodyAsText())
        return response.decode()
    }

    private suspend inline fun <reified T> HttpResponse.decode(): T = testJson.decodeFromString(bodyAsText())
}
