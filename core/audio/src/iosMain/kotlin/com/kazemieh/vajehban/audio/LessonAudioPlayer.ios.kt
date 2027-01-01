@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.kazemieh.vajehban.audio

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.koin.core.scope.Scope
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSData
import platform.Foundation.create

actual fun Scope.createLessonAudioPlayer(): LessonAudioPlayer = IosLessonAudioPlayer()

private class IosLessonAudioPlayer : LessonAudioPlayer {
    override val isAvailable = true
    private var player: AVAudioPlayer? = null

    override fun play(wave: ByteArray, speed: Float, repeat: Boolean): Boolean {
        stop()
        return runCatching {
            val source = wave.usePinned { NSData.create(bytes = it.addressOf(0), length = wave.size.toULong()) }
            val next = AVAudioPlayer(source, error = null).also { player = it }
            next.enableRate = true
            next.rate = speed
            next.numberOfLoops = if (repeat) -1L else 0L
            next.play()
        }.getOrDefault(false)
    }

    override fun stop() {
        player?.stop()
        player = null
    }
}
