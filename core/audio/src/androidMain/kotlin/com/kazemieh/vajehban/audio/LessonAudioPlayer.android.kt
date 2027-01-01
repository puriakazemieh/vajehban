package com.kazemieh.vajehban.audio

import android.content.Context
import android.media.MediaPlayer
import java.io.File
import org.koin.core.scope.Scope

actual fun Scope.createLessonAudioPlayer(): LessonAudioPlayer = AndroidLessonAudioPlayer(get<Context>().cacheDir)

private class AndroidLessonAudioPlayer(private val cacheDir: File) : LessonAudioPlayer {
    override val isAvailable = true
    private var player: MediaPlayer? = null
    private var file: File? = null

    override fun play(wave: ByteArray, speed: Float, repeat: Boolean): Boolean {
        stop()
        return runCatching {
            val source = File.createTempFile("lesson-audio-", ".wav", cacheDir).also { file = it }
            source.writeBytes(wave)
            val next = MediaPlayer().also { player = it }
            next.setDataSource(source.absolutePath)
            next.isLooping = repeat
            next.setOnCompletionListener { if (player === it) stop() }
            next.setOnErrorListener { failed, _, _ ->
                if (player === failed) stop()
                true
            }
            next.prepare()
            next.playbackParams = next.playbackParams.setSpeed(speed)
            next.start()
            true
        }.getOrElse {
            stop()
            false
        }
    }

    override fun stop() {
        val previous = player
        player = null
        previous?.release()
        file?.delete()
        file = null
    }
}
