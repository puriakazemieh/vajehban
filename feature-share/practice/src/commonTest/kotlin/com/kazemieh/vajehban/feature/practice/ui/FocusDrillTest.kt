package com.kazemieh.vajehban.feature.practice.ui

import com.kazemieh.vajehban.audio.RecordedClip
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FocusDrillTest {
    @Test
    fun shadowingHasTenDistinctTranslatedPrompts() {
        val prompts = PracticeCatalog.shadowingSentences
        assertEquals(10, prompts.size)
        assertEquals(prompts.size, prompts.distinctBy { it.german }.size)
        assertTrue(prompts.all { it.german.isNotBlank() && it.persian.isNotBlank() })
        assertEquals(PracticeCatalog.Scene.PLATFORM, prompts.first().scene)
    }

    @Test
    fun elapsedPairTimeAndConfirmationGates() {
        assertEquals("۰۱:۰۷", PracticeDrillState(pairSeconds = 67).pairClock())
        assertTrue(PracticeDrillState(drillType = "sprint").canAdvance())
        assertFalse(PracticeDrillState(drillType = "presentVerb").canAdvance())
        assertTrue(PracticeDrillState(drillType = "presentVerb", isAnswered = true).canAdvance())
    }

    @Test fun compareDictionaryPronunciationWithoutAssigningPhonemeScores() {
        assertTrue(pronunciationWords.size > 1)
        assertTrue(pronunciationWords.all { it.ipa.isNotBlank() && it.syllables.orEmpty().contains('·') })
        val state = PracticeDrillState(drillType = "voiceCheck")
        assertTrue(state.drillType in voiceModes)
        assertTrue(state.canAdvance())
        assertTrue(!state.copy(isRecording = true).canAdvance())
    }

    @Test fun voiceChallengeCountsDownOnlyFromRecordingTime() {
        val item = PracticeDrillState(drillType = "speakingChallenge")
        assertEquals("۰۱:۰۰", item.timerText())
        assertEquals("۰۰:۵۹", item.copy(isRecording = true, elapsedSeconds = 1).timerText())
        assertEquals("۰۰:۰۰", item.copy(elapsedSeconds = 61).timerText())
        assertFalse(item.copy(isRecording = true).canAdvance())
    }

    @Test
    fun requireAnswerBeforeAdvancing() {
        for (type in listOf("sentenceBuild", "listenArrange", "listeningCard", "dictation")) {
            val state = PracticeDrillState(drillType = type)
            assertFalse(state.canAdvance())
            assertTrue(state.copy(isAnswered = true).canAdvance())
            assertFalse(state.copy(isAnswered = true, isDone = true).canAdvance())
        }
        assertTrue(PracticeDrillState(drillType = "speed").canAdvance())
    }

    @Test
    fun recordingBlocksNextAndUsesRealDuration() {
        val state = PracticeDrillState(drillType = "shadow", elapsedSeconds = 4, isRecording = true)
        assertFalse(state.canAdvance())
        assertEquals("۰۰:۰۴ / ۰۰:۳۰", state.timerText())
        val finished = state.copy(isRecording = false, lastClip = RecordedClip("sample", 5300L))
        assertTrue(finished.canAdvance())
        assertEquals("۰۰:۰۵ / ۰۰:۳۰", finished.timerText())
        assertEquals("۰۰:۰۰ / ۰۰:۳۰", finished.copy(lastClip = null).timerText())
    }
}
