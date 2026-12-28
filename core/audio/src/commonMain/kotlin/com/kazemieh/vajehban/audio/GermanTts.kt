package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope
import org.koin.dsl.module

interface GermanTts {
    fun speak(text: String, speed: Float = 1.0f)
    fun stop()
}

interface VoiceRecorder {
    val isSupported: Boolean
    fun startRecording(): Boolean
    fun stopRecording(): RecordedClip?
    fun playClip(clip: RecordedClip)
}

data class RecordedClip(
    val id: String,
    val durationMs: Long,
    val amplitudes: List<Float> = listOf(0.2f, 0.6f, 0.9f, 0.5f, 0.8f, 0.3f, 0.7f, 0.4f),
    val localPath: String? = null,
)

expect fun Scope.createGermanTts(): GermanTts
expect fun Scope.createVoiceRecorder(): VoiceRecorder

val audioModule = module {
    single<GermanTts> { createGermanTts() }
    single<VoiceRecorder> { createVoiceRecorder() }
    single<TinyAsrEngine> { FallbackTinyAsrEngine() }
}
