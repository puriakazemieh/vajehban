package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope
import java.io.File
import java.util.concurrent.Executors
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.TargetDataLine
import kotlin.math.abs

private class JvmGermanTts : GermanTts {
    override val failures = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val worker = Executors.newSingleThreadExecutor { Thread(it, "German speech").apply { isDaemon = true } }
    private var process: Process? = null
    private var generation = 0L

    @Synchronized override fun speak(text: String, speed: Float) {
        stop()
        if (text.isBlank()) return
        val rate = (165 * speed).toInt().coerceIn(75, 330).toString()
        val command = when {
            File("/usr/bin/say").canExecute() -> listOf("/usr/bin/say", "-v", "Anna", "-r", rate)
            File("/usr/bin/espeak-ng").canExecute() -> listOf("/usr/bin/espeak-ng", "-v", "de", "-s", rate, "--stdin")
            File("/usr/bin/espeak").canExecute() -> listOf("/usr/bin/espeak", "-v", "de", "-s", rate, "--stdin")
            else -> {
                failures.tryEmit(Unit)
                return
            }
        }
        val request = generation
        worker.execute {
            val child = synchronized(this) {
                if (generation != request) return@execute
                try {
                    ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD)
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD).start().also { process = it }
                } catch (_: java.io.IOException) {
                    failures.tryEmit(Unit)
                    return@execute
                }
            }
            try {
                child.outputStream.bufferedWriter().use { it.write(text) }
                if (child.waitFor() != 0) reportFailure(request)
            } catch (_: java.io.IOException) {
                reportFailure(request)
            } finally {
                child.destroy()
                synchronized(this) { if (process === child) process = null }
            }
        }
    }

    @Synchronized private fun reportFailure(request: Long) {
        if (request == generation) failures.tryEmit(Unit)
    }

    @Synchronized override fun stop() {
        generation++
        process?.destroy()
        process = null
    }
}

private const val SAMPLE_RATE = 16000
private val format = AudioFormat(SAMPLE_RATE.toFloat(), 16, 1, true, false)

internal fun recordedPcm(id: String, bytes: ByteArray, size: Int): RecordedClip? {
    val samples = size / 2
    if (samples == 0) return null
    val peaks = MutableList(36) { 0f }
    for (i in 0 until samples) {
        val value = (bytes[i * 2 + 1].toInt() shl 8) or (bytes[i * 2].toInt() and 255)
        val bin = i * peaks.size / samples
        peaks[bin] = maxOf(peaks[bin], abs(value) / 32768f)
    }
    return RecordedClip(id, samples * 1000L / SAMPLE_RATE, peaks)
}

private class JvmVoiceRecorder : VoiceRecorder {
    override val isSupported = AudioSystem.isLineSupported(javax.sound.sampled.DataLine.Info(TargetDataLine::class.java, format))
    private var input: TargetDataLine? = null
    private var output: Clip? = null
    private var pcm = ByteArray(0)
    private var used = 0
    private var generation = 0L

    @Synchronized override fun startRecording(maxSeconds: Int): Boolean {
        discard()
        if (!isSupported) return false
        return try {
            val line = AudioSystem.getTargetDataLine(format)
            input = line
            line.open(format)
            line.start()
            pcm = ByteArray(SAMPLE_RATE * 2 * maxSeconds.coerceIn(1, 60))
            kotlin.concurrent.thread(isDaemon = true, name = "Practice microphone") {
                val chunk = ByteArray(1600)
                try {
                    while (line.isOpen) {
                        val count = line.read(chunk, 0, chunk.size)
                        if (count <= 0) break
                        synchronized(this) {
                            if (input !== line) return@thread
                            val amount = minOf(count, pcm.size - used)
                            chunk.copyInto(pcm, used, 0, amount)
                            used += amount
                            if (used == pcm.size) return@thread
                        }
                    }
                } finally {
                    chunk.fill(0)
                    line.close()
                }
            }
            true
        } catch (_: Exception) {
            discard()
            false
        }
    }

    @Synchronized override fun stopRecording(): RecordedClip? {
        val line = input ?: return null
        input = null
        line.close()
        return recordedPcm(generation.toString(), pcm, used)
    }

    @Synchronized override fun playClip(clip: RecordedClip) {
        if (clip.id != generation.toString() || used == 0 || input != null) return
        output?.close()
        try {
            val player = AudioSystem.getClip()
            output = player
            player.open(format, pcm, 0, used)
            player.start()
        } catch (_: Exception) {
            output?.close()
            output = null
        }
    }

    @Synchronized override fun discard() {
        generation++
        input?.close()
        input = null
        output?.close()
        output = null
        pcm.fill(0)
        pcm = ByteArray(0)
        used = 0
    }
}

actual fun Scope.createGermanTts(): GermanTts = JvmGermanTts()
actual fun Scope.createVoiceRecorder(): VoiceRecorder = JvmVoiceRecorder()
