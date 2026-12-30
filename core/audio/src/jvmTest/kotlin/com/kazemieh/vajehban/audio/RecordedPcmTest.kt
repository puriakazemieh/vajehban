package com.kazemieh.vajehban.audio

import kotlin.test.*

class RecordedPcmTest {
    @Test fun binsUseSignedLittleEndianPeaksAndOnlyRecordedSamples() {
        val bytes = ByteArray(64000)
        bytes[1] = -128
        bytes[31999] = 64
        bytes[32001] = 127
        assertNull(recordedPcm("0", bytes, 0))
        val clip = assertNotNull(recordedPcm("1", bytes, 32000))
        assertEquals(1000L, clip.durationMs)
        assertEquals(listOf(1f) + List(34) { 0f } + 0.5f, clip.amplitudes)
        assertNull(clip.localPath)
    }
}
