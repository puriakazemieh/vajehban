package com.kazemieh.vajehban.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.os.Handler
import android.os.Looper
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.core.scope.Scope
import org.koin.mp.KoinPlatform
import java.util.Locale

private class AndroidGermanTts(context: Context) : GermanTts {
    override val failures = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val main = Handler(Looper.getMainLooper())
    private val audioManager = context.applicationContext.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private var hasFocus = false
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change < 0) {
            main.post { if (hasFocus) stopActive() }
        }
    }
    private val focusRequest = if (Build.VERSION.SDK_INT >= 26) {
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attributes)
            .setOnAudioFocusChangeListener(focusListener, main)
            .setWillPauseWhenDucked(true)
            .build()
    } else null
    private data class Request(val text: String, val speed: Float, val completion: CompletableDeferred<Boolean>?)
    override val supportsTrackedSpeech = true
    private var pending: Request? = null
    private var completion: CompletableDeferred<Boolean>? = null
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
            tts.setAudioAttributes(attributes)
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) = finish(utteranceId, false)
                override fun onError(utteranceId: String?) = finish(utteranceId, true)
                override fun onStop(utteranceId: String?, interrupted: Boolean) = finish(utteranceId, true)
            })
        }
        val queued = pending
        pending = null
        if (queued != null) play(queued)
    }

    private fun finish(id: String?, error: Boolean) {
        main.post {
            if (id != null && id == activeId) {
                activeId = null
                releaseFocus()
                completion?.complete(!error)
                completion = null
                if (error) failures.tryEmit(Unit)
            }
        }
    }

    override fun speak(text: String, speed: Float) = submit(Request(text, speed, null))

    override suspend fun speakAndWait(text: String, speed: Float): Boolean {
        val result = CompletableDeferred<Boolean>()
        submit(Request(text, speed, result))
        return try {
            result.await()
        } catch (cancelled: CancellationException) {
            result.cancel(cancelled)
            main.post {
                if (pending?.completion === result) pending = null
                if (completion === result) stopActive()
            }
            throw cancelled
        }
    }

    private fun submit(request: Request) {
        main.post {
            if (request.completion?.isCancelled == true) return@post
            if (request.text.isBlank()) {
                request.completion?.complete(false)
            } else if (initialized) play(request) else {
                pending?.completion?.complete(false)
                pending = request
            }
        }
    }

    private fun play(request: Request) {
        if (request.completion?.isCancelled == true) return
        stopActive()
        completion = request.completion
        val started = !failed && runCatching {
            // Check again after the user installs a language pack.
            val voice = tts.voices.orEmpty().filter {
                it.locale.language == Locale.GERMAN.language && !it.isNetworkConnectionRequired &&
                    TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty()
            }.maxByOrNull { it.quality + if (it.locale.country == Locale.GERMANY.country) 1000 else 0 }
            if (voice == null || tts.setVoice(voice) != TextToSpeech.SUCCESS || !acquireFocus()) return@runCatching false
            val id = "vajehban_${++nextId}"
            activeId = id
            tts.setSpeechRate(request.speed.coerceIn(0.5f, 1.5f))
            tts.speak(request.text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.SUCCESS
        }.getOrDefault(false)
        if (!started) {
            stopActive()
            failures.tryEmit(Unit)
        }
    }

    override fun stop() {
        main.post {
            pending?.completion?.complete(false)
            pending = null
            stopActive()
        }
    }

    private fun stopActive() {
        val wasSpeaking = activeId != null
        activeId = null
        completion?.complete(false)
        completion = null
        if (wasSpeaking) runCatching { tts.stop() }
        releaseFocus()
    }

    @Suppress("DEPRECATION")
    private fun acquireFocus(): Boolean {
        val result = if (Build.VERSION.SDK_INT >= 26 && focusRequest != null) {
            audioManager.requestAudioFocus(focusRequest)
        } else {
            audioManager.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        }
        hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    @Suppress("DEPRECATION")
    private fun releaseFocus() {
        if (!hasFocus) return
        hasFocus = false
        if (Build.VERSION.SDK_INT >= 26 && focusRequest != null) {
            audioManager.abandonAudioFocusRequest(focusRequest)
        } else {
            audioManager.abandonAudioFocus(focusListener)
        }
    }
}

actual fun Scope.createGermanTts(): GermanTts {
    val context = KoinPlatform.getKoin().get<Context>()
    return AndroidGermanTts(context)
}

actual fun Scope.createVoiceRecorder(): VoiceRecorder = AndroidVoiceRecorder(get<Context>().applicationContext)
