package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance

private class IosGermanTts : GermanTts {
    override val failures = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val synthesizer = AVSpeechSynthesizer()

    override fun speak(text: String, speed: Float) {
        val utterance = AVSpeechUtterance.speechUtteranceWithString(text)
        val voice = AVSpeechSynthesisVoice.voiceWithLanguage("de-DE")
        if (voice == null) {
            failures.tryEmit(Unit)
            return
        }
        utterance.voice = voice
        utterance.rate = (0.5f * speed).coerceIn(0.25f, 0.75f)
        synthesizer.stopSpeakingAtBoundary(platform.AVFAudio.AVSpeechBoundary.AVSpeechBoundaryImmediate)
        synthesizer.speakUtterance(utterance)
    }

    override fun stop() {
        synthesizer.stopSpeakingAtBoundary(platform.AVFAudio.AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }
}

private class IosVoiceRecorder : VoiceRecorder {
    // No platform recorder or permission flow is wired yet. Do not return synthetic clips.
    override val isSupported: Boolean = false
    override fun startRecording(maxSeconds: Int): Boolean = false
    override fun stopRecording(): RecordedClip? = null
    override fun playClip(clip: RecordedClip) = Unit
}

actual fun Scope.createGermanTts(): GermanTts = IosGermanTts()
actual fun Scope.createVoiceRecorder(): VoiceRecorder = IosVoiceRecorder()
