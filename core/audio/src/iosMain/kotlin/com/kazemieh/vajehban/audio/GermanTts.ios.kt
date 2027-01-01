package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope
import kotlinx.coroutines.CompletableDeferred
import platform.AVFAudio.AVSpeechSynthesizerDelegateProtocol
import platform.darwin.NSObject
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance

private class IosGermanTts : GermanTts {
    override val failures = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val supportsTrackedSpeech = true
    private var active: Pair<AVSpeechUtterance, CompletableDeferred<Boolean>>? = null
    private val delegate = object : NSObject(), AVSpeechSynthesizerDelegateProtocol {
        override fun speechSynthesizer(synthesizer: AVSpeechSynthesizer, didFinishSpeechUtterance: AVSpeechUtterance) {
            val request = active ?: return
            if (request.first == didFinishSpeechUtterance) {
                active = null
                request.second.complete(true)
            }
        }
    }
    private val synthesizer = AVSpeechSynthesizer().apply { delegate = this@IosGermanTts.delegate }

    override fun speak(text: String, speed: Float) = play(text, speed, null)

    override suspend fun speakAndWait(text: String, speed: Float): Boolean {
        val completion = CompletableDeferred<Boolean>()
        play(text, speed, completion)
        return completion.await()
    }

    private fun play(text: String, speed: Float, completion: CompletableDeferred<Boolean>?) {
        stop()
        val utterance = AVSpeechUtterance.speechUtteranceWithString(text)
        val voice = AVSpeechSynthesisVoice.voiceWithLanguage("de-DE")
        if (voice == null) {
            completion?.complete(false)
            failures.tryEmit(Unit)
            return
        }
        utterance.voice = voice
        utterance.rate = (0.5f * speed).coerceIn(0.25f, 0.75f)
        if (completion != null) active = utterance to completion
        synthesizer.speakUtterance(utterance)
    }

    override fun stop() {
        active?.second?.complete(false)
        active = null
        synthesizer.stopSpeakingAtBoundary(platform.AVFAudio.AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }
}

actual fun Scope.createGermanTts(): GermanTts = IosGermanTts()
actual fun Scope.createVoiceRecorder(): VoiceRecorder = IosVoiceRecorder()
