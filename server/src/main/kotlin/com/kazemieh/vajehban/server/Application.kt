package com.kazemieh.vajehban.server

import io.ktor.http.HttpStatusCode
import io.ktor.http.HttpHeaders
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receiveChannel
import io.ktor.server.routing.delete
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import java.nio.file.Path
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.compression.Compression
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String, val service: String, val version: String, val aiProviderConfigured: Boolean)

@Serializable
data class AiPromptRequest(
    val mode: String,
    val level: String = "A2",
    val prompt: String,
    val contextWords: List<String> = emptyList(),
    val consent: Boolean = false,
)

@Serializable
data class AiPromptResponse(
    val replyDe: String,
    val replyFa: String,
    val correctionFa: String? = null,
    val hintDe: String? = null,
    val cached: Boolean = false,
)

@Serializable
data class SyncSnapshotDto(
    val userId: String,
    val clientTimestamp: Long,
    val wordCount: Int,
    val payloadJson: String,
    val expectedRevision: Long = 0,
)

@Serializable
data class SyncAckDto(
    val status: String,
    val serverTimestamp: Long,
    val syncedWordCount: Int,
    val revision: Long = 0,
)

@Serializable
data class SessionDto(val userId: String)

@Serializable
data class OtaCatalogDto(val version: String, val dictionaryFullUrl: String, val updatedAt: Long)

private const val SNAPSHOT_LIMIT = 524_288L

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::vajehbanModule)
        .start(wait = true)
}

fun Application.vajehbanModule() {
    val directory = System.getenv("VAJEHBAN_SNAPSHOT_DIR")?.takeIf(String::isNotBlank)?.let(Path::of)
    vajehbanModule(configuredSessionVerifier(), directory?.let(::SnapshotStore), configuredCoach(), configuredOtaCatalog())
}

internal fun Application.vajehbanModule(
    verifier: SessionVerifier?,
    syncStore: SnapshotStore?,
    coach: CoachProvider? = null,
    ota: OtaCatalogDto? = null,
) {
    install(ContentNegotiation) { json() }
    install(Compression)
    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok", service = "vajehban-server", version = "1.0.0", aiProviderConfigured = coach != null && verifier != null))
        }

        post("/api/v1/ai/respond") {
            val req = call.readJson<AiPromptRequest>(16_384) ?: return@post
            if (!req.valid()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "invalid_prompt"))
                return@post
            }
            if (coach == null) {
                call.respond(buildPedagogicalAiResponse(req))
                return@post
            }
            if (!req.consent) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "consent_required"))
                return@post
            }
            val account = call.authorize(verifier, "coach") ?: return@post
            when (val result = coach.respond(account, req)) {
                is CoachResult.Answer -> call.respond(result.message)
                CoachResult.QuotaExceeded -> call.respond(HttpStatusCode.TooManyRequests, mapOf("error" to "coach_quota"))
                CoachResult.Unavailable -> call.respond(HttpStatusCode.BadGateway, mapOf("error" to "coach_unavailable"))
            }
        }

        post("/api/v1/auth/login") {
            call.respond(HttpStatusCode.ServiceUnavailable, mapOf("error" to "use_identity_provider"))
        }
        get("/api/v1/auth/session") {
            val account = call.authorize(verifier, null) ?: return@get
            call.respond(SessionDto(account.subject))
        }

        post("/api/v1/sync/push") {
            val account = call.authorize(verifier, "sync") ?: return@post
            if (syncStore == null) {
                call.respond(HttpStatusCode.ServiceUnavailable)
                return@post
            }
            val input = call.readJson<SyncSnapshotDto>(SNAPSHOT_LIMIT) ?: return@post
            if (input.userId != account.subject) {
                call.respond(HttpStatusCode.Forbidden)
                return@post
            }
            val data = runCatching { Json.parseToJsonElement(input.payloadJson) }.getOrNull()
            if (input.wordCount !in 0..50_000 || input.expectedRevision < 0 ||
                (data !is JsonObject && data !is JsonArray) ||
                (data is JsonArray && data.size != input.wordCount)) {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }
            val stored = withContext(Dispatchers.IO) { syncStore.compareAndSet(account, input.expectedRevision, input) }
            if (stored == null) call.respond(HttpStatusCode.Conflict, mapOf("error" to "revision_conflict"))
            else call.respond(SyncAckDto("synced", stored.updatedAt, input.wordCount, stored.revision))
        }
        get("/api/v1/sync/pull/{userId}") {
            val account = call.authorize(verifier, "sync") ?: return@get
            if (call.parameters["userId"] != account.subject) {
                call.respond(HttpStatusCode.Forbidden)
                return@get
            }
            if (syncStore == null) {
                call.respond(HttpStatusCode.ServiceUnavailable)
                return@get
            }
            val current = withContext(Dispatchers.IO) { syncStore.read(account) }
            call.response.headers.append(HttpHeaders.ETag, "\"${current.revision}\"")
            val snapshot = current.snapshot
            if (snapshot == null) call.respond(HttpStatusCode.NotFound, mapOf("error" to "no_snapshot"))
            else call.respond(snapshot.copy(expectedRevision = current.revision))
        }
        delete("/api/v1/sync/snapshot") {
            val account = call.authorize(verifier, "sync") ?: return@delete
            if (syncStore == null) {
                call.respond(HttpStatusCode.ServiceUnavailable)
                return@delete
            }
            val revision = call.request.headers[HttpHeaders.IfMatch]?.trim('"')?.toLongOrNull()
            if (revision == null || revision < 0) {
                call.respond(HttpStatusCode(428, "Precondition Required"))
                return@delete
            }
            val removed = withContext(Dispatchers.IO) { syncStore.compareAndSet(account, revision, null) }
            if (removed == null) call.respond(HttpStatusCode.Conflict, mapOf("error" to "revision_conflict"))
            else call.respond(SyncAckDto("deleted", removed.updatedAt, 0, removed.revision))
        }

        get("/api/v1/ota/manifest") {
            if (ota == null) call.respond(HttpStatusCode.ServiceUnavailable, mapOf("error" to "catalog_unavailable"))
            else call.respond(ota)
        }
    }
}

private fun configuredOtaCatalog(): OtaCatalogDto? {
    val version = System.getenv("VAJEHBAN_OTA_VERSION")?.takeIf(String::isNotBlank) ?: return null
    val url = System.getenv("VAJEHBAN_OTA_MANIFEST_URL") ?: return null
    val uri = runCatching { java.net.URI(url) }.getOrNull() ?: return null
    if (uri.scheme != "https" || uri.host == null || uri.userInfo != null) return null
    val updatedAt = System.getenv("VAJEHBAN_OTA_UPDATED_AT")?.toLongOrNull()?.takeIf { it > 0 } ?: return null
    return OtaCatalogDto(version, url, updatedAt)
}

private suspend inline fun <reified T> ApplicationCall.readJson(limit: Long): T? {
    val bytes = receiveChannel().readRemaining(limit + 1).readByteArray()
    if (bytes.size > limit) {
        respond(HttpStatusCode.PayloadTooLarge)
        return null
    }
    val result = runCatching { Json.decodeFromString<T>(bytes.decodeToString(throwOnInvalidSequence = true)) }.getOrNull()
    if (result == null) respond(HttpStatusCode.BadRequest)
    return result
}

private suspend fun ApplicationCall.authorize(verifier: SessionVerifier?, scope: String?): VerifiedAccount? {
    if (verifier == null) {
        respond(HttpStatusCode.ServiceUnavailable)
        return null
    }
    val header = request.headers[HttpHeaders.Authorization]
    val token = header?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }?.substring(7)
    if (token == null || token.length !in 1..8192 || token.any(Char::isWhitespace)) {
        response.headers.append(HttpHeaders.WWWAuthenticate, "Bearer")
        respond(HttpStatusCode.Unauthorized)
        return null
    }
    val account = try {
        verifier.verify(token)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        respond(HttpStatusCode.ServiceUnavailable)
        return null
    }
    if (account == null) {
        response.headers.append(HttpHeaders.WWWAuthenticate, "Bearer")
        respond(HttpStatusCode.Unauthorized)
        return null
    }
    if (scope != null && scope !in account.scopes) {
        respond(HttpStatusCode.Forbidden)
        return null
    }
    response.headers.append(HttpHeaders.CacheControl, "no-store")
    return account
}

private fun AiPromptRequest.valid(): Boolean =
    mode in setOf("roleplay", "writing", "story", "mnemonic", "analysis", "explain") &&
        level in setOf("A1", "A2", "B1", "B2", "C1", "C2") &&
        prompt.isNotBlank() && prompt.length <= 3000 &&
        contextWords.size <= 12 && contextWords.all { it.isNotBlank() && it.length <= 128 }

private fun buildPedagogicalAiResponse(req: AiPromptRequest): AiPromptResponse = when (req.mode) {
    "roleplay" -> AiPromptResponse(
        replyDe = "Sehr gut! Haben Sie Ihren Reisepass und das Anmeldeformular dabei?",
        replyFa = "خیلی خوب! آیا گذرنامه و فرم ثبت‌نام را همراه دارید؟",
        correctionFa = if (req.prompt.firstOrNull()?.isLowerCase() == true) "نکته: حرف اول جمله در آلمانی همیشه بزرگ نوشته می‌شود." else null,
        hintDe = "Ja, hier ist mein Reisepass und das ausgefüllte Formular.",
    )
    "writing" -> AiPromptResponse(
        replyDe = req.prompt.replaceFirstChar { it.uppercaseChar() },
        replyFa = "ارزیابی روبریک گوته/تلک (${req.level}): ساختار پیام واضح و محترمانه است. به جایگاه فعل پس از حروف ربط پیرو دقت کن.",
        correctionFa = "پیشنهاد بهبود لحن رسمی (Sie): «Sehr geehrte Damen und Herren, ich schreibe Ihnen bezüglich...»",
    )
    "story" -> {
        val words = req.contextWords.ifEmpty { listOf("Haus", "Arbeit", "Freund", "Zeit") }.take(6)
        AiPromptResponse(
            replyDe = "Heute hat Ali viel ${words.getOrElse(3) { "Zeit" }}. Er geht aus dem ${words.getOrElse(0) { "Haus" }} und trifft seinen ${words.getOrElse(2) { "Freund" }}. Nach der ${words.getOrElse(1) { "Arbeit" }} lernen sie zusammen Deutsch.",
            replyFa = "داستان کوتاه سطح ${req.level} با ترکیب واژگان موعددار لایتنر تو: ${words.joinToString("، ")}",
        )
    }
    "mnemonic" -> AiPromptResponse(
        replyDe = req.prompt,
        replyFa = "🧠 رمز حافظه برای «${req.prompt}»: این واژه را در یک صحنه‌ی رنگی تجسم کن (آبی = der، قرمز = die، سبز = das) و آن را با صدای بلند در یک جمله‌ی شخصی تکرار کن.",
    )
    else -> AiPromptResponse(
        replyDe = "Gute Frage! Im Deutschen steht das konjugierte Verb im Hauptsatz immer an Position 2.",
        replyFa = "سؤال عالی! در جمله‌ی خبری آلمانی، فعل صرف‌شده همیشه در جایگاه دوم قرار می‌گیرد. اگر جمله‌ات را بفرستی، دقیق تحلیل و اصلاحش می‌کنم.",
    )
}
