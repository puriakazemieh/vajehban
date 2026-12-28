package com.kazemieh.vajehban.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import co.touchlab.kermit.Logger
import org.koin.core.scope.Scope
import org.koin.mp.KoinPlatform
import java.util.Locale

private class AndroidGermanTts(context: Context) : GermanTts {
    private var ready = false
    private var pendingText: String? = null
    private var pendingSpeed: Float = 1.0f

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            val langResult = setGermanLanguage()
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                Logger.w("VajehbanTTS") { "Offline German voice data not installed yet (code=$langResult)" }
            }
            ready = true
            pendingText?.let { queued ->
                val speed = pendingSpeed
                pendingText = null
                speak(queued, speed)
            }
        } else {
            Logger.w("VajehbanTTS") { "TextToSpeech init failed (status=$status)" }
        }
    }

    private fun setGermanLanguage(): Int =
        runCatching { tts.setLanguage(Locale.GERMAN) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)

    override fun speak(text: String, speed: Float) {
        if (!ready) {
            pendingText = text
            pendingSpeed = speed
            Logger.d("VajehbanTTS") { "TTS initializing, queued text: $text" }
            return
        }
        runCatching {
            tts.setSpeechRate(speed.coerceIn(0.5f, 1.5f))
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "vajehban_${text.hashCode()}")
        }.onFailure {
            Logger.w("VajehbanTTS") { "Offline TTS speak failed: ${it.message}" }
        }
    }

    override fun stop() {
        pendingText = null
        if (ready) {
            runCatching { tts.stop() }
        }
    }
}

private class AndroidVoiceRecorder : VoiceRecorder {
    override val isSupported: Boolean = true
    private var startMs: Long = 0L

    override fun startRecording(): Boolean {
        startMs = System.currentTimeMillis()
        return true
    }

    override fun stopRecording(): RecordedClip {
        val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(500L)
        return RecordedClip(id = "rec_$startMs", durationMs = elapsed)
    }

    override fun playClip(clip: RecordedClip) {
        Logger.d("VajehbanRecorder") { "Playing clip ${clip.id} (${clip.durationMs}ms)" }
    }
}

actual fun Scope.createGermanTts(): GermanTts {
    val context = KoinPlatform.getKoin().get<Context>()
    return AndroidGermanTts(context)
}

actual fun Scope.createVoiceRecorder(): VoiceRecorder = AndroidVoiceRecorder()
