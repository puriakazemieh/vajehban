package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope

private class JsGermanTts : GermanTts {
    override fun speak(text: String, speed: Float) {
        try {
            js(
                """
                if (typeof window !== 'undefined' && window.speechSynthesis) {
                    window.speechSynthesis.cancel();
                    var u = new SpeechSynthesisUtterance(text);
                    u.lang = 'de-DE';
                    u.rate = speed;
                    window.speechSynthesis.speak(u);
                }
                """
            )
        } catch (_: Throwable) {
        }
    }

    override fun stop() {
        try {
            js("if (typeof window !== 'undefined' && window.speechSynthesis) window.speechSynthesis.cancel();")
        } catch (_: Throwable) {
        }
    }
}

private class JsVoiceRecorder : VoiceRecorder {
    override val isSupported: Boolean = false
    override fun startRecording(maxSeconds: Int): Boolean = false
    override fun stopRecording(): RecordedClip? = null
    override fun playClip(clip: RecordedClip) {}
}

actual fun Scope.createGermanTts(): GermanTts = JsGermanTts()
actual fun Scope.createVoiceRecorder(): VoiceRecorder = JsVoiceRecorder()
