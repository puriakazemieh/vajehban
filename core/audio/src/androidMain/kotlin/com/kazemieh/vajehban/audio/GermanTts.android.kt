package com.kazemieh.vajehban.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.os.Handler
import android.os.Looper
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.core.scope.Scope
import org.koin.mp.KoinPlatform
import java.util.Locale

private class AndroidGermanTts(context: Context) : GermanTts {
    override val failures = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val main = Handler(Looper.getMainLooper())
    private var pending: Pair<String, Float>? = null
    private var initialized = false
    private var failed = false
    private var nextId = 0L
    private var activeId: String? = null

    private val tts = TextToSpeech(context.applicationContext) { status ->
        main.post { initialize(status) }
    }

    private fun initialize(status: Int) {
        initialized = true
        failed = status != TextToSpeech.SUCCESS
        if (!failed) {
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) = finish(utteranceId, false)
                override fun onError(utteranceId: String?) = finish(utteranceId, true)
            })
        }
        val queued = pending
        pending = null
        if (queued != null) play(queued.first, queued.second)
    }

    private fun finish(id: String?, error: Boolean) {
        main.post {
            if (id != null && id == activeId) {
                activeId = null
                if (error) failures.tryEmit(Unit)
            }
        }
    }

    override fun speak(text: String, speed: Float) {
        main.post {
            if (text.isBlank()) return@post
            if (initialized) play(text, speed) else pending = text to speed
        }
    }

    private fun play(text: String, speed: Float) {
        activeId = null
        val started = !failed && runCatching {
            // Check again after the user installs a language pack.
            val voice = tts.voices.orEmpty().filter {
                it.locale.language == Locale.GERMAN.language && !it.isNetworkConnectionRequired &&
                    TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty()
            }.maxByOrNull { it.quality + if (it.locale.country == Locale.GERMANY.country) 1000 else 0 }
            if (voice == null || tts.setVoice(voice) != TextToSpeech.SUCCESS) return@runCatching false
            val id = "vajehban_${++nextId}"
            activeId = id
            tts.setSpeechRate(speed.coerceIn(0.5f, 1.5f))
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.SUCCESS
        }.getOrDefault(false)
        if (!started) {
            activeId = null
            failures.tryEmit(Unit)
        }
    }

    override fun stop() {
        main.post {
            pending = null
            activeId = null
            if (initialized && !failed) runCatching { tts.stop() }
        }
    }
}

actual fun Scope.createGermanTts(): GermanTts {
    val context = KoinPlatform.getKoin().get<Context>()
    return AndroidGermanTts(context)
}

actual fun Scope.createVoiceRecorder(): VoiceRecorder = AndroidVoiceRecorder(get<Context>().applicationContext)
