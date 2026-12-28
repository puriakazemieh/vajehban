package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance

private class IosGermanTts : GermanTts {
    private val synthesizer = AVSpeechSynthesizer()

    override fun speak(text: String, speed: Float) {
        val utterance = AVSpeechUtterance.speechUtteranceWithString(text)
        utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage("de-DE")
        utterance.rate = (0.5f * speed).coerceIn(0.25f, 0.75f)
        synthesizer.stopSpeakingAtBoundary(platform.AVFAudio.AVSpeechBoundary.AVSpeechBoundaryImmediate)
        synthesizer.speakUtterance(utterance)
    }

    override fun stop() {
        synthesizer.stopSpeakingAtBoundary(platform.AVFAudio.AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }
}

private class IosVoiceRecorder : VoiceRecorder {
    override val isSupported: Boolean = true
    override fun startRecording(): Boolean = true
    override fun stopRecording(): RecordedClip = RecordedClip(id = "ios_rec", durationMs = 1500L)
    override fun playClip(clip: RecordedClip) {}
}

actual fun Scope.createGermanTts(): GermanTts = IosGermanTts()
actual fun Scope.createVoiceRecorder(): VoiceRecorder = IosVoiceRecorder()
