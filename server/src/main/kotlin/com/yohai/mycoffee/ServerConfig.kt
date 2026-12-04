package com.yohai.mycoffee

val DEFAULT_CORS_ORIGINS = listOf("http://localhost:5173", "http://localhost:3000")

data class ServerConfig(
    val host: String = "127.0.0.1",
    val port: Int = SERVER_PORT,
    val token: String? = null,
    val databasePath: String = "coffee-server.db",
    val corsOrigins: List<String> = DEFAULT_CORS_ORIGINS,
) {
    init {
        require(host.isNotBlank()) { "Server host must not be blank" }
        require(port in 1..65535) { "Server port must be between 1 and 65535" }
        require(databasePath.isNotBlank()) { "Database path must not be blank" }
        require(token == null || token.isNotBlank()) { "API token must not be blank" }
        require(token == null || token.none { it.isWhitespace() }) {
            "API token must not contain whitespace"
        }
        require(token != null || isLoopbackHost(host)) {
            "MYCOFFEE_API_TOKEN is required when binding to a non-loopback host"
        }
        corsOrigins.forEach(::parseOrigin)
    }

    companion object {
        fun fromEnvironment(env: Map<String, String> = System.getenv()): ServerConfig {
            val token = env["MYCOFFEE_API_TOKEN"]?.also {
                require(it.isNotBlank()) { "MYCOFFEE_API_TOKEN must not be blank" }
            }
            val host = env["MYCOFFEE_HOST"]?.also {
                require(it.isNotBlank()) { "MYCOFFEE_HOST must not be blank" }
            } ?: "127.0.0.1"
            val port = env["MYCOFFEE_PORT"]?.let {
                it.toIntOrNull() ?: error("MYCOFFEE_PORT must be a number")
            } ?: SERVER_PORT
            val databasePath = env["MYCOFFEE_DB_PATH"]?.also {
                require(it.isNotBlank()) { "MYCOFFEE_DB_PATH must not be blank" }
            } ?: "coffee-server.db"
            val corsOrigins = env["MYCOFFEE_CORS_ORIGINS"]
                ?.split(',')
                ?.map(String::trim)
                ?.filter(String::isNotEmpty)
                ?: DEFAULT_CORS_ORIGINS

            return ServerConfig(
                host = host,
                port = port,
                token = token,
                databasePath = databasePath,
                corsOrigins = corsOrigins,
            )
        }
    }
}

internal fun isLoopbackHost(host: String): Boolean = host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "[::1]"

internal fun parseOrigin(origin: String): Pair<String, String> {
    val scheme = origin.substringBefore("://", missingDelimiterValue = "")
    require(scheme == "http" || scheme == "https") {
        "CORS origin must start with http:// or https://: $origin"
    }
    val host = origin.substringAfter("://")
    require(
        host.isNotBlank() &&
            host.none { it == '/' || it == '?' || it == '#' || it == '*' || it == '@' || it.isWhitespace() },
    ) {
        "CORS origin must be scheme://host[:port]: $origin"
    }
    return scheme to host
}
