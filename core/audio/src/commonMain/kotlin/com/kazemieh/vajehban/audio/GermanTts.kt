package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope
import org.koin.dsl.module

interface GermanTts {
    val failures: kotlinx.coroutines.flow.Flow<Unit> get() = kotlinx.coroutines.flow.emptyFlow()
    val supportsTrackedSpeech: Boolean get() = false
    suspend fun speakAndWait(text: String, speed: Float): Boolean = false
    fun speak(text: String, speed: Float = 1.0f)
    fun stop()
}

interface VoiceRecorder {
    val isSupported: Boolean
    fun startRecording(maxSeconds: Int): Boolean
    fun stopRecording(): RecordedClip?
    fun playClip(clip: RecordedClip)
    fun discard() = Unit
}

data class RecordedClip(
    val id: String,
    val durationMs: Long,
    val amplitudes: List<Float> = emptyList(),
    val localPath: String? = null,
)

expect fun Scope.createGermanTts(): GermanTts
expect fun Scope.createVoiceRecorder(): VoiceRecorder

val audioModule = module {
    single<GermanTts> { createGermanTts() }
    single<LessonAudioPlayer> { createLessonAudioPlayer() }
    single<VoiceRecorder> { createVoiceRecorder() }
    single<TinyAsrEngine> { FallbackTinyAsrEngine() }
}
