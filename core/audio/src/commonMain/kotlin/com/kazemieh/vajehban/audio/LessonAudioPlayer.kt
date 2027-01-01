package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope

interface LessonAudioPlayer {
    val isAvailable: Boolean
    fun play(wave: ByteArray, speed: Float, repeat: Boolean): Boolean
    fun stop()
}

internal object UnavailableLessonAudioPlayer : LessonAudioPlayer {
    override val isAvailable = false
    override fun play(wave: ByteArray, speed: Float, repeat: Boolean) = false
    override fun stop() = Unit
}

expect fun Scope.createLessonAudioPlayer(): LessonAudioPlayer
