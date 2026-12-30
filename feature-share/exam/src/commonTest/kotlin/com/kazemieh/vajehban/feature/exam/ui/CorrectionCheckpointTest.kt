package com.kazemieh.vajehban.feature.exam.ui

import com.kazemieh.vajehban.drill.DrillEngine
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import com.russhwolf.settings.MapSettings
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CorrectionCheckpointTest {
    private val now = 123456789L
    private val pool = DrillEngine.buildBagExam(emptyList(), Random(19L))
    private val draft = CorrectionCheckpoint(19L, CorrectionCheckpoint.version(pool),
        listOf(0, 2, 5), 2, listOf(0), false, now)

    @Test
    fun restoresOnlyUnfinishedWorkWithoutStoringWordOrAnswerText() {
        val encoded = draft.encode()
        pool.forEach { assertFalse(it.germanWord in encoded) }
        val restored = checkNotNull(CorrectionCheckpoint.decode(encoded)?.restore(pool, now))
        assertEquals(pool[5], restored.currentQuestion)
        assertEquals(setOf(1), restored.wrongAnswers.keys)
        assertEquals(1, restored.score)
        assertFalse(restored.isAnswered)
        assertTrue(restored.correctionRound)
        assertTrue(draft.copy(unconfirmed = true).restore(pool, now)!!.saveFailed)
    }

    @Test
    fun ignoresIncompatibleExpiredOrMalformedData() {
        assertNull(CorrectionCheckpoint.decode("broken"))
        assertNull(CorrectionCheckpoint.decode(" ".repeat(2049)))
        assertNull(draft.restore(pool.reversed(), now))
        assertNull(draft.restore(pool, now + 86_400_001))
        assertNull(draft.restore(pool, now - 1))
        assertNull(draft.copy(positions = listOf(1, 1)).restore(pool, now))
        assertNull(draft.copy(positions = listOf(0, 98)).restore(pool, now))
        assertNull(draft.copy(completed = 4).restore(pool, now))
        assertNull(draft.copy(correct = listOf(0, 0)).restore(pool, now))
        assertNull(draft.copy(correct = listOf(2)).restore(pool, now))
    }

    @Test
    fun profileSwitchClearsCheckpointButThemeChangeDoesNot() {
        val settings = MapSettings()
        val prefs = VajehbanPreferences(settings)
        prefs.correctionCheckpoint = draft.encode()
        prefs.update { it.copy(themeMode = com.kazemieh.vajehban.preferences.ThemeMode.Dark) }
        assertEquals(draft.encode(), VajehbanPreferences(settings).correctionCheckpoint)
        prefs.update { it.copy(userEmail = "second@example.org") }
        assertNull(VajehbanPreferences(settings).correctionCheckpoint)
    }
}
