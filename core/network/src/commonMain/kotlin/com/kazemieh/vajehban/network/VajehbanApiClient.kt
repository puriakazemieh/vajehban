package com.kazemieh.vajehban.network

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.dsl.module

@Serializable
data class AiRequestDto(
    val mode: String,
    val level: String = "A2",
    val prompt: String,
    val contextWords: List<String> = emptyList(),
)

@Serializable
data class AiResponseDto(
    val replyDe: String,
    val replyFa: String,
    val correctionFa: String? = null,
    val hintDe: String? = null,
    val cached: Boolean = false,
)

@Serializable
data class SyncSnapshotRequest(
    val userId: String,
    val clientTimestamp: Long,
    val wordCount: Int,
    val payloadJson: String,
)

@Serializable
data class SyncAckResponse(
    val status: String,
    val serverTimestamp: Long,
    val syncedWordCount: Int,
)

@Serializable
data class OtaManifestResponse(
    val version: String,
    val dictionaryFullUrl: String,
    val updatedAt: Long,
)

class VajehbanApiClient(
    private val baseUrl: String = "http://127.0.0.1:8080",
) {
    private val client = HttpClient {
        install(HttpTimeout) {
            connectTimeoutMillis = 2_500L
            socketTimeoutMillis = 4_000L
            requestTimeoutMillis = 4_500L
        }
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun requestAi(req: AiRequestDto): Result<AiResponseDto> = runCatching {
        client.post("$baseUrl/api/v1/ai/respond") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body<AiResponseDto>()
    }.onFailure { Logger.d("VajehbanApi") { "Offline fallback for AI (${req.mode}): ${it.message}" } }

    suspend fun pushSync(req: SyncSnapshotRequest): Result<SyncAckResponse> = runCatching {
        client.post("$baseUrl/api/v1/sync/push") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body<SyncAckResponse>()
    }

    suspend fun fetchOtaManifest(): Result<OtaManifestResponse> = runCatching {
        client.get("$baseUrl/api/v1/ota/manifest").body<OtaManifestResponse>()
    }
}

val networkModule = module {
    single { VajehbanApiClient() }
}
