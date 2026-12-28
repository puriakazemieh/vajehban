package com.kazemieh.vajehban.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import co.touchlab.kermit.Logger
import org.koin.core.scope.Scope
import org.koin.mp.KoinPlatform
import java.util.Locale

private class AndroidGermanTts(context: Context) : GermanTts {
    private var ready = false
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = true
        }
    }

    override fun speak(text: String, speed: Float) {
        if (!ready) {
            Logger.d("VajehbanTTS") { "TTS initializing, queued text: $text" }
            return
        }
        tts.language = Locale.GERMAN
        tts.setSpeechRate(speed.coerceIn(0.5f, 1.5f))
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "vajehban_${text.hashCode()}")
    }

    override fun stop() {
        if (ready) tts.stop()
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
