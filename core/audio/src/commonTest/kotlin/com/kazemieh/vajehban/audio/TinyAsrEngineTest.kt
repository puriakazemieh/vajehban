package com.kazemieh.vajehban.audio

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TinyAsrEngineTest {

    @Test
    fun catalogIncludesGermanPersianAndCompanionModules() {
        val codes = TinyAsrCatalog.defaultPacks.map { it.langCode }
        assertTrue("de" in codes)
        assertTrue("fa" in codes)
        assertTrue("lid" in codes)
        assertTrue("par" in codes)
        assertEquals(75, TinyAsrCatalog.TOTAL_SUPPORTED_LANGUAGES)
    }

    @Test
    fun fallbackEngineReportsNotReadyAndReturnsEmptySafeResult() = runBlocking {
        val engine: TinyAsrEngine = FallbackTinyAsrEngine()
        assertFalse(engine.isNativeRuntimeLoaded)
        assertFalse(engine.isPackReady("de"))

        val clip = RecordedClip(id = "test_1", durationMs = 1500L)
        val result = engine.transcribe(clip, langCode = "de")
        assertEquals("de", result.detectedLangCode)
        assertFalse(result.usedNativeRuntime)
        assertTrue(result.text.isEmpty())
        assertNull(engine.identifyLanguage(clip))
    }
}
