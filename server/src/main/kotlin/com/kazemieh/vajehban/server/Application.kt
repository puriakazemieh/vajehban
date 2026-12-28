package com.kazemieh.vajehban.server

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.compression.Compression
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String, val service: String, val version: String)

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::vajehbanModule)
        .start(wait = true)
}

fun Application.vajehbanModule() {
    install(ContentNegotiation) { json() }
    install(Compression)
    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok", service = "vajehban-server", version = "1.0.0"))
        }
    }
}
