package com.kazemieh.vajehban.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.io.File
import java.io.RandomAccessFile

/** One session-local comparison clip. Removing the directory entry immediately also covers process death. */
internal class AndroidVoiceRecorder(private val context: Context) : VoiceRecorder {
    override val isSupported = true
    private var recorder: MediaRecorder? = null
    private var audio: RandomAccessFile? = null
    private var player: MediaPlayer? = null
    private var started = 0L
    private val peaks = mutableListOf<Float>()
    private val handler = Handler(Looper.getMainLooper())
    private val sample = object : Runnable {
        override fun run() {
            val current = recorder ?: return
            val peak = runCatching { current.maxAmplitude }.getOrNull() ?: return
            peaks.add((peak / 32767f).coerceIn(0f, 1f))
            handler.postDelayed(this, 100)
        }
    }

    @Suppress("DEPRECATION")
    override fun startRecording(maxSeconds: Int): Boolean {
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return false
        discard()
        return try {
            val temp = File.createTempFile("comparison-", ".m4a", context.cacheDir)
            audio = RandomAccessFile(temp, "rw")
            check(temp.delete())
            val source = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
            recorder = source
            source.setAudioSource(MediaRecorder.AudioSource.MIC)
            source.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            source.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            source.setOutputFile(requireNotNull(audio).fd)
            source.setMaxDuration((maxSeconds.coerceIn(1, 60) + 1) * 1000)
            source.prepare()
            source.start()
            started = SystemClock.elapsedRealtime()
            handler.post(sample)
            true
        } catch (_: Exception) {
            discard()
            false
        }
    }

    override fun stopRecording(): RecordedClip? {
        val current = recorder ?: return null
        handler.removeCallbacks(sample)
        recorder = null
        return try {
            current.stop()
            val duration = SystemClock.elapsedRealtime() - started
            val bins = peaks.chunked((peaks.size + 23).coerceAtLeast(24) / 24).map { it.max() }
            RecordedClip(started.toString(), duration, bins)
        } catch (_: Exception) {
            discard()
            null
        } finally {
            current.release()
        }
    }

    override fun playClip(clip: RecordedClip) {
        val file = audio ?: return
        if (recorder != null || clip.id != started.toString()) return
        player?.release()
        val next = MediaPlayer()
        player = next
        try {
            file.seek(0)
            next.setDataSource(file.fd)
            next.setOnPreparedListener { if (player === it) it.start() }
            next.setOnCompletionListener { if (player === it) player = null; it.release() }
            next.setOnErrorListener { mp, _, _ ->
                if (player === mp) player = null
                mp.release()
                true
            }
            next.prepareAsync()
        } catch (_: Exception) {
            next.release()
            player = null
        }
    }

    override fun discard() {
        handler.removeCallbacks(sample)
        recorder?.release()
        recorder = null
        player?.release()
        player = null
        runCatching { audio?.close() }
        audio = null
        peaks.clear()
    }
}
