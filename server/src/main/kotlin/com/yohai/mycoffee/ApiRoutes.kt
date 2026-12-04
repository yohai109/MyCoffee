package com.yohai.mycoffee

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.yohai.mycoffee.database.CoffeeDatabase
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.request.receiveText
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.time.Instant

private val apiJson = Json { ignoreUnknownKeys = true }

internal fun Route.apiRoutes(database: CoffeeDatabase) {
    route("/coffee") {
        get {
            call.respond(database.coffeeDao().getAllStockOnce().map { it.toDto() })
        }
        post {
            val dto = call.receiveApiJson<CoffeeDto>()
            if (dto.id != null && dto.id != 0L) {
                throw badRequest("id must be omitted when creating coffee")
            }
            val entity = dto.toEntity(0)
            val id = database.coffeeDao().insertStock(entity)
            call.response.header(HttpHeaders.Location, "/api/coffee/$id")
            call.respond(HttpStatusCode.Created, entity.copy(id = id).toDto())
        }
        route("/{id}") {
            get {
                val id = call.idParameter()
                val stock = database.coffeeDao().getStockById(id)
                    ?: throw notFound("coffee not found")
                call.respond(stock.toDto())
            }
            put {
                val id = call.idParameter()
                val dto = call.receiveApiJson<CoffeeDto>()
                if (dto.id != null && dto.id != id) {
                    throw badRequest("id in body must match the path id")
                }
                if (database.coffeeDao().getStockById(id) == null) {
                    throw notFound("coffee not found")
                }
                val entity = dto.toEntity(id)
                database.coffeeDao().updateStock(entity)
                call.respond(entity.toDto())
            }
            delete {
                val id = call.idParameter()
                if (database.coffeeDao().getStockById(id) == null) {
                    throw notFound("coffee not found")
                }
                database.useWriterConnection { transactor ->
                    transactor.immediateTransaction {
                        database.brewDao().deleteBrewsForCoffee(id)
                        database.coffeeDao().deleteStockById(id)
                    }
                }
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }

    route("/brews") {
        get {
            call.respond(database.brewDao().getAllBrewsOnce().map { it.toDto() })
        }
        post {
            val dto = call.receiveApiJson<BrewDto>()
            if (dto.id != null && dto.id != 0L) {
                throw badRequest("id must be omitted when creating a brew")
            }
            val entity = dto.toEntity(0)
            requireCoffeeExists(database, entity.coffeeStockId)
            val id = database.brewDao().insertBrew(entity)
            call.response.header(HttpHeaders.Location, "/api/brews/$id")
            call.respond(HttpStatusCode.Created, entity.copy(id = id).toDto())
        }
        route("/{id}") {
            get {
                val id = call.idParameter()
                val brew = database.brewDao().getBrewById(id)
                    ?: throw notFound("brew not found")
                call.respond(brew.toDto())
            }
            put {
                val id = call.idParameter()
                val dto = call.receiveApiJson<BrewDto>()
                if (dto.id != null && dto.id != id) {
                    throw badRequest("id in body must match the path id")
                }
                if (database.brewDao().getBrewById(id) == null) {
                    throw notFound("brew not found")
                }
                val entity = dto.toEntity(id)
                requireCoffeeExists(database, entity.coffeeStockId)
                database.brewDao().updateBrew(entity)
                call.respond(entity.toDto())
            }
            delete {
                val id = call.idParameter()
                if (database.brewDao().getBrewById(id) == null) {
                    throw notFound("brew not found")
                }
                database.brewDao().deleteBrewById(id)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }

    get("/export") {
        call.respond(
            ExportDto(
                exportedAt = Instant.now().toString(),
                coffee = database.coffeeDao().getAllStockOnce().map { it.toDto() },
                brews = database.brewDao().getAllBrewsOnce().map { it.toDto() },
            ),
        )
    }

    post("/import") {
        val payload = call.receiveApiJson<ExportDto>()
        val imported = validateImport(payload)
        database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                database.brewDao().deleteAllBrews()
                database.coffeeDao().deleteAllStock()
                imported.stock.forEach { database.coffeeDao().insertStock(it) }
                imported.brews.forEach { database.brewDao().insertBrew(it) }
            }
        }
        call.respond(ImportResult(imported.stock.size, imported.brews.size))
    }
}

private suspend fun requireCoffeeExists(database: CoffeeDatabase, coffeeStockId: Long) {
    if (database.coffeeDao().getStockById(coffeeStockId) == null) {
        throw badRequest("coffeeStockId does not reference an existing coffee")
    }
}

private fun ApplicationCall.idParameter(): Long = parameters["id"]?.toLongOrNull()?.takeIf { it > 0 }
    ?: throw badRequest("id must be a positive integer")

private suspend inline fun <reified T> ApplicationCall.receiveApiJson(): T {
    val body = receiveText()
    return try {
        apiJson.decodeFromString<T>(body)
    } catch (_: SerializationException) {
        throw badRequest("malformed JSON")
    } catch (_: IllegalArgumentException) {
        throw badRequest("malformed JSON")
    }
}

private fun badRequest(message: String) = ApiException(HttpStatusCode.BadRequest, message)

private fun notFound(message: String) = ApiException(HttpStatusCode.NotFound, message)
