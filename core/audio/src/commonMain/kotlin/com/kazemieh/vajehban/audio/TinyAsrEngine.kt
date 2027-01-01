package com.kazemieh.vajehban.audio

/**
 * Metadata for an on-device INT4 quantized language pack from Telegram TinyASR
 * (`TelegramMessenger/TinyASR` on Hugging Face, runtime: `dkaraush/tinyasr`).
 *
 * Note: TinyASR is Speech-to-Text (STT/ASR) ONLY — it transcribes spoken audio
 * to text. To read German words/texts aloud (TTS), use [GermanTts].
 */
data class TinyAsrModelPack(
    val langCode: String,
    val displayNameFa: String,
    val approxSizeMiB: Int,
    val approxRamMiB: Int = 46,
    val supportsPunctuation: Boolean = true,
    val supportsWordTimestamps: Boolean = true,
    val isDownloaded: Boolean = false,
    val localPath: String? = null,
)

data class AsrWordTimestamp(
    val word: String,
    val startMs: Long,
    val endMs: Long,
    val confidence: Float = 1.0f,
)

data class AsrTranscription(
    val text: String,
    val detectedLangCode: String,
    val paragraphs: List<String> = listOf(text),
    val wordTimestamps: List<AsrWordTimestamp> = emptyList(),
    val usedNativeRuntime: Boolean = false,
)

object TinyAsrCatalog {
    const val REPO_GITHUB = "https://github.com/dkaraush/tinyasr"
    const val REPO_HUGGINGFACE = "https://huggingface.co/TelegramMessenger/TinyASR"
    const val LICENSE = "Apache-2.0"
    const val TOTAL_SUPPORTED_LANGUAGES = 75

    val germanPack = TinyAsrModelPack(
        langCode = "de",
        displayNameFa = "آلمانی (TinyASR · INT4)",
        approxSizeMiB = 31,
    )

    val persianPack = TinyAsrModelPack(
        langCode = "fa",
        displayNameFa = "فارسی (TinyASR · INT4)",
        approxSizeMiB = 34,
    )

    val tinyLidPack = TinyAsrModelPack(
        langCode = "lid",
        displayNameFa = "تشخیص خودکار زبان (tinylid · ۷۸ زبان)",
        approxSizeMiB = 4,
        approxRamMiB = 12,
        supportsPunctuation = false,
        supportsWordTimestamps = false,
    )

    val tinyParPack = TinyAsrModelPack(
        langCode = "par",
        displayNameFa = "بندبندی خودکار متن (tinypar)",
        approxSizeMiB = 1,
        approxRamMiB = 4,
        supportsPunctuation = false,
        supportsWordTimestamps = false,
    )

    val defaultPacks: List<TinyAsrModelPack> = listOf(
        germanPack,
        persianPack,
        tinyLidPack,
        tinyParPack,
    )
}

interface TinyAsrEngine {
    val isNativeRuntimeLoaded: Boolean
    fun availablePacks(): List<TinyAsrModelPack>
    fun isPackReady(langCode: String): Boolean
    suspend fun transcribe(clip: RecordedClip, langCode: String = "de"): AsrTranscription
    suspend fun identifyLanguage(clip: RecordedClip): String?
}

/**
 * Safe KMP fallback used until the native Rust/C-API (`libtinyasr.so` / XCFramework / WASM)
 * and INT4 model weights are bundled or downloaded into platform storage.
 */
class FallbackTinyAsrEngine(
    private val packs: List<TinyAsrModelPack> = TinyAsrCatalog.defaultPacks,
) : TinyAsrEngine {
    override val isNativeRuntimeLoaded: Boolean = false

    override fun availablePacks(): List<TinyAsrModelPack> = packs

    override fun isPackReady(langCode: String): Boolean =
        packs.any { it.langCode.equals(langCode, ignoreCase = true) && it.isDownloaded }

    override suspend fun transcribe(clip: RecordedClip, langCode: String): AsrTranscription =
        AsrTranscription(
            text = "",
            detectedLangCode = langCode,
            paragraphs = emptyList(),
            wordTimestamps = emptyList(),
            usedNativeRuntime = false,
        )

    override suspend fun identifyLanguage(clip: RecordedClip): String? = null
}
