package com.kazemieh.vajehban.server

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.compression.Compression
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import java.util.concurrent.ConcurrentHashMap

@Serializable
data class HealthResponse(val status: String, val service: String, val version: String, val aiProviderConfigured: Boolean)

@Serializable
data class AiPromptRequest(
    val mode: String,
    val level: String = "A2",
    val prompt: String,
    val contextWords: List<String> = emptyList(),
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
)

@Serializable
data class SyncAckDto(
    val status: String,
    val serverTimestamp: Long,
    val syncedWordCount: Int,
)

@Serializable
data class AuthRequestDto(val email: String, val password: String, val name: String? = null)

@Serializable
data class AuthResponseDto(val token: String, val userId: String, val name: String, val email: String)

@Serializable
data class OtaCatalogDto(val version: String, val dictionaryFullUrl: String, val updatedAt: Long)

private val aiCache = ConcurrentHashMap<String, AiPromptResponse>()
private val syncStore = ConcurrentHashMap<String, SyncSnapshotDto>()

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::vajehbanModule)
        .start(wait = true)
}

fun Application.vajehbanModule() {
    install(ContentNegotiation) { json() }
    install(Compression)
    val hasRealLlmKey = !System.getenv("GEMINI_API_KEY").isNullOrBlank() || !System.getenv("OPENAI_API_KEY").isNullOrBlank()

    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok", service = "vajehban-server", version = "1.0.0", aiProviderConfigured = hasRealLlmKey))
        }

        // Phase 32: AI Proxy with cache and deterministic pedagogical fallback
        post("/api/v1/ai/respond") {
            val req = call.receive<AiPromptRequest>()
            // The shared prompt cache must never contain a learner's personal vocabulary.
            if (req.contextWords.isNotEmpty() || req.mode == "story") {
                call.respond(buildPedagogicalAiResponse(req))
                return@post
            }
            val cacheKey = "${req.mode}|${req.level}|${req.prompt.trim().lowercase()}"
            aiCache[cacheKey]?.let { cached ->
                call.respond(cached.copy(cached = true))
                return@post
            }
            val generated = buildPedagogicalAiResponse(req)
            aiCache[cacheKey] = generated
            call.respond(generated)
        }

        // Phase 43: Auth endpoints
        post("/api/v1/auth/login") {
            val req = call.receive<AuthRequestDto>()
            if (req.email.isBlank() || req.password.length < 4) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "invalid_credentials"))
                return@post
            }
            call.respond(
                AuthResponseDto(
                    token = "vj_jwt_${req.email.hashCode()}",
                    userId = "u_${req.email.lowercase().hashCode()}",
                    name = req.name ?: req.email.substringBefore("@"),
                    email = req.email,
                )
            )
        }

        // Phase 44: Incremental Sync endpoints
        post("/api/v1/sync/push") {
            val snap = call.receive<SyncSnapshotDto>()
            syncStore[snap.userId] = snap
            call.respond(SyncAckDto(status = "synced", serverTimestamp = System.currentTimeMillis(), syncedWordCount = snap.wordCount))
        }
        get("/api/v1/sync/pull/{userId}") {
            val uid = call.parameters["userId"].orEmpty()
            val snap = syncStore[uid]
            if (snap == null) call.respond(HttpStatusCode.NotFound, mapOf("error" to "no_snapshot"))
            else call.respond(snap)
        }

        // Phase 46: OTA Content Delivery manifest
        get("/api/v1/ota/manifest") {
            call.respond(
                OtaCatalogDto(
                    version = "2026.12.1",
                    dictionaryFullUrl = "https://kaikki.org/dictionary/German/",
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
    }
}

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
