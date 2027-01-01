package com.kazemieh.vajehban.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.dsl.module

@Serializable
data class AiRequestDto(
    val mode: String,
    val level: String = "A2",
    val prompt: String,
    val contextWords: List<String> = emptyList(),
    val consent: Boolean = false,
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
    val expectedRevision: Long = 0,
)

@Serializable
data class SyncAckResponse(
    val status: String,
    val serverTimestamp: Long,
    val syncedWordCount: Int,
    val revision: Long = 0,
)

@Serializable
data class SessionResponse(val userId: String)

@Serializable
data class OtaManifestResponse(
    val version: String,
    val dictionaryFullUrl: String,
    val updatedAt: Long,
)

class VajehbanApiClient(
    private val baseUrl: String = "http://127.0.0.1:8080",
    private val sessionToken: () -> String? = { null },
) {
    private val https = Url(baseUrl).protocol == URLProtocol.HTTPS
    private val client = HttpClient {
        expectSuccess = true
        followRedirects = false
        install(HttpTimeout) {
            connectTimeoutMillis = 2_500L
            socketTimeoutMillis = 4_000L
            requestTimeoutMillis = 4_500L
        }
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun requestAi(req: AiRequestDto): Result<AiResponseDto> = requestResult {
        val token = requireSession()
        require(req.consent)
        client.post("$baseUrl/api/v1/ai/respond") {
            bearerAuth(token)
            timeout {
                socketTimeoutMillis = 30_000
                requestTimeoutMillis = 35_000
            }
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body<AiResponseDto>()
    }

    suspend fun pushSync(req: SyncSnapshotRequest): Result<SyncAckResponse> = requestResult {
        val token = requireSession()
        client.post("$baseUrl/api/v1/sync/push") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body<SyncAckResponse>()
    }

    suspend fun fetchSession(): Result<SessionResponse> = requestResult {
        val token = requireSession()
        client.get("$baseUrl/api/v1/auth/session") {
            bearerAuth(token)
        }.body<SessionResponse>()
    }

    suspend fun fetchOtaManifest(): Result<OtaManifestResponse> = requestResult {
        client.get("$baseUrl/api/v1/ota/manifest").body<OtaManifestResponse>()
    }

    fun hasSessionCredential(): Boolean = credential() != null

    private fun credential(): String? = if (https) sessionToken()?.takeIf(String::isNotBlank) else null

    private fun requireSession(): String = checkNotNull(credential()) { "Verified session required" }

    private suspend inline fun <T> requestResult(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }
}

val networkModule = module {
    single { VajehbanApiClient() }
}
