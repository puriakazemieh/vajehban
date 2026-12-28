package com.kazemieh.vajehban.audio

import co.touchlab.kermit.Logger
import org.koin.core.scope.Scope

private class JvmGermanTts : GermanTts {
    override fun speak(text: String, speed: Float) {
        Logger.i("VajehbanTTS-JVM") { "Speak DE (${speed}x): $text" }
    }

    override fun stop() {}
}

private class JvmVoiceRecorder : VoiceRecorder {
    override val isSupported: Boolean = false
    override fun startRecording(): Boolean = false
    override fun stopRecording(): RecordedClip? = null
    override fun playClip(clip: RecordedClip) {}
}

actual fun Scope.createGermanTts(): GermanTts = JvmGermanTts()
actual fun Scope.createVoiceRecorder(): VoiceRecorder = JvmVoiceRecorder()
