package com.kazemieh.vajehban.feature.library.ui

// The bundled A1 dialogue is 24 kHz, 16-bit mono PCM with a canonical 44-byte WAV header.
internal object StationRecording {
    const val itemId = 4L
    const val path = "files/audio/station-dialogue.wav"
    private const val headerSize = 44
    private const val bytesPerMs = 48
    private val boundariesMs = intArrayOf(0, 4400, 8800, 13400, 18000)

    fun start(line: Int): Long = boundariesMs[line].toLong()
    fun end(line: Int): Long = boundariesMs[line + 1].toLong()

    fun range(wave: ByteArray, first: Int, last: Int): ByteArray? {
        if (first < 0 || last < first || last >= boundariesMs.lastIndex ||
            wave.size != headerSize + boundariesMs.last() * bytesPerMs
        ) return null
        val from = boundariesMs[first] * bytesPerMs
        val to = boundariesMs[last + 1] * bytesPerMs
        val result = wave.copyOf(headerSize + to - from)
        wave.copyInto(result, headerSize, headerSize + from, headerSize + to)
        result.putSize(4, result.size - 8)
        result.putSize(40, to - from)
        return result
    }

    private fun ByteArray.putSize(offset: Int, value: Int) {
        repeat(4) { byte -> this[offset + byte] = (value shr (byte * 8)).toByte() }
    }
}
