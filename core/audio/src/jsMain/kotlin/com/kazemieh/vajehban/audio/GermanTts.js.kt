package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope

private class JsGermanTts : GermanTts {
    override val failures = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override fun speak(text: String, speed: Float) {
        val report: () -> Unit = { failures.tryEmit(Unit) }
        try {
            js(
                """
                if (typeof window !== 'undefined' && window.speechSynthesis) {
                    window.speechSynthesis.cancel();
                    var u = new SpeechSynthesisUtterance(text);
                    u.lang = 'de-DE';
                    u.rate = speed;
                    u.onerror = function(event) {
                        if (event.error !== 'canceled' && event.error !== 'interrupted') report();
                    };
                    window.speechSynthesis.speak(u);
                } else report();
                """
            )
        } catch (_: Throwable) {
            report()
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
