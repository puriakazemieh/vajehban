@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.kazemieh.vajehban.audio

import kotlinx.coroutines.*
import platform.AVFAudio.*
import platform.CoreAudioTypes.kAudioFormatMPEG4AAC
import platform.Foundation.*

private val microphoneConfigured: Boolean
    get() = (NSBundle.mainBundle.objectForInfoDictionaryKey("NSMicrophoneUsageDescription") as? String)
        ?.isNotBlank() == true

// Like the Android host, require another deliberate tap after the OS permission sheet.
fun prepareIosMicrophone(): Boolean {
    if (!microphoneConfigured) return false
    val session = AVAudioSession.sharedInstance()
    if (session.recordPermission == AVAudioSessionRecordPermissionUndetermined) {
        session.requestRecordPermission { }
        return false
    }
    return session.recordPermission == AVAudioSessionRecordPermissionGranted
}

internal class IosVoiceRecorder : VoiceRecorder {
    override val isSupported get() = microphoneConfigured
    private var recorder: AVAudioRecorder? = null
    private var player: AVAudioPlayer? = null
    private var clipId: String? = null
    private var pending: NSURL? = null
    private var meter: Job? = null
    private val amplitudes = mutableListOf<Float>()
    private val session get() = AVAudioSession.sharedInstance()
    private var previousCategory: String? = null
    private var previousOptions = 0uL

    override fun startRecording(maxSeconds: Int): Boolean {
        discard()
        if (!isSupported || maxSeconds !in 1..60 ||
            session.recordPermission != AVAudioSessionRecordPermissionGranted) return false
        previousCategory = session.category
        previousOptions = session.categoryOptions
        if (!session.setCategory(AVAudioSessionCategoryRecord, error = null) ||
            !session.setActive(true, error = null)) {
            discard()
            return false
        }
        val url = NSURL.fileURLWithPath(NSTemporaryDirectory() + NSUUID().UUIDString + ".m4a")
        pending = url
        val settings = mapOf<Any?, Any>(
            AVFormatIDKey to kAudioFormatMPEG4AAC.toInt(),
            AVSampleRateKey to 44100.0,
            AVNumberOfChannelsKey to 1,
            AVEncoderBitRateKey to 64000,
        )
        val input = runCatching { AVAudioRecorder(url, settings, null) }.getOrNull()
        recorder = input
        input?.meteringEnabled = true
        if (input?.recordForDuration(maxSeconds.toDouble()) != true) {
            discard()
            return false
        }
        meter = CoroutineScope(Dispatchers.Main).launch {
            while (input.recording && amplitudes.size < maxSeconds * 10) {
                input.updateMeters()
                amplitudes += ((input.peakPowerForChannel(0uL) + 60f) / 60f).coerceIn(0f, 1f)
                delay(100)
            }
        }
        return true
    }

    private fun finishInput() {
        meter?.cancel()
        meter = null
        recorder?.stop()
        recorder = null
        previousCategory?.let {
            session.setActive(false, error = null)
            session.setCategory(it, withOptions = previousOptions, error = null)
        }
        previousCategory = null
    }

    private fun removeTemporaryFile() {
        pending?.let { NSFileManager.defaultManager.removeItemAtURL(it, error = null) }
        pending = null
    }

    override fun stopRecording(): RecordedClip? {
        val url = pending ?: return null
        finishInput()
        // Playback uses only memory, so the file can be deleted even before leaving the drill.
        val playback = try {
            val data = NSData.dataWithContentsOfURL(url) ?: return null
            runCatching { AVAudioPlayer(data, error = null) }.getOrNull() ?: return null
        } finally {
            removeTemporaryFile()
        }
        if (playback.duration <= 0.0) return null
        val id = NSUUID().UUIDString
        player = playback
        clipId = id
        return RecordedClip(id, (playback.duration * 1000).toLong(), amplitudes.toList())
    }

    override fun playClip(clip: RecordedClip) {
        if (clip.id != clipId) return
        player?.apply {
            currentTime = 0.0
            play()
        }
    }

    override fun discard() {
        finishInput()
        removeTemporaryFile()
        player?.stop()
        player = null
        clipId = null
        amplitudes.clear()
    }
}
