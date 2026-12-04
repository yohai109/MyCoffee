package com.yohai.mycoffee

import androidx.room.Room
import com.yohai.mycoffee.database.CoffeeDatabase
import com.yohai.mycoffee.database.getRoomDatabase
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.bearer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.PayloadTooLargeException
import io.ktor.server.plugins.bodylimit.RequestBodyLimit
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import java.io.File
import java.security.MessageDigest

private const val API_AUTH = "api-token"
private const val MAX_BODY_BYTES = 5L * 1024 * 1024

fun main() {
    val config = ServerConfig.fromEnvironment()
    embeddedServer(
        Netty,
        port = config.port,
        host = config.host,
        module = { module(config) },
    ).start(wait = true)
}

fun Application.module(config: ServerConfig = ServerConfig.fromEnvironment()) {
    val database = getRoomDatabase(
        Room.databaseBuilder<CoffeeDatabase>(name = File(config.databasePath).absolutePath),
    )
    monitor.subscribe(ApplicationStopped) { database.close() }

    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(RequestBodyLimit) {
        bodyLimit { MAX_BODY_BYTES }
    }
    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respond(cause.status, ErrorResponse(cause.message))
        }
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("malformed request"))
        }
        exception<PayloadTooLargeException> { call, _ ->
            call.respond(HttpStatusCode.PayloadTooLarge, ErrorResponse("request body is too large"))
        }
        exception<Throwable> { call, cause ->
            call.application.log.error(
                "Unhandled API error (${cause::class.simpleName ?: "unknown"})",
            )
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("internal server error"),
            )
        }
    }
    installCors(config.corsOrigins)
    installTokenAuth(config.token)

    routing {
        get("/") {
            call.respondText("Ktor: ${Greeting().greet()}")
        }
        route("/api") {
            if (config.token == null) {
                apiRoutes(database)
            } else {
                authenticate(API_AUTH) {
                    apiRoutes(database)
                }
            }
        }
    }
}

private fun Application.installCors(origins: List<String>) {
    val parsed = origins.map(::parseOrigin)
    install(CORS) {
        parsed.forEach { (scheme, host) ->
            allowHost(host, schemes = listOf(scheme))
        }
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Options)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Accept)
        allowNonSimpleContentTypes = true
    }
}

private fun Application.installTokenAuth(token: String?) {
    if (token == null) return
    install(Authentication) {
        bearer(API_AUTH) {
            authenticate { credentials ->
                if (MessageDigest.isEqual(token.encodeToByteArray(), credentials.token.encodeToByteArray())) {
                    UserIdPrincipal("api")
                } else {
                    null
                }
            }
        }
    }
}
