package com.kazemieh.vajehban.feature.lessons.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeExamTest {
    @Test
    fun reviewPreservesSessionOrderAndIncludesOverlappingFlagsOnce() {
        val pool = examQuestions("Goethe-Zertifikat", "B1").take(4)
        val state = LessonsState(examPool = pool)
        assertTrue(state.reviewPool().isEmpty())
        assertEquals(listOf(pool[0], pool[2], pool[3]), state.copy(
            examFlags = setOf(pool[3].id, pool[2].id),
            examErrors = setOf(pool[2].id, pool[0].id),
        ).reviewPool())
    }

    @Test
    fun familyIncludesAllLevelsAndFiltersToThirtyB1Questions() {
        val name = "Goethe-Zertifikat"
        assertEquals(setOf("A1", "A2", "B1", "B2"), examQuestions(name).map { it.level }.toSet())
        val reading = examQuestions(name, "B1")
        assertEquals(30, reading.size)
        assertEquals(65, reading.practiceMinutes())
        assertEquals(30, reading.distinctBy { it.prompt }.size)
        assertEquals(1, examQuestions(name, "A1").practiceMinutes())
        assertTrue(reading.all { it.section == "Lesen" })
    }

    @Test
    fun mixedPoolHasUniqueItemsAndValidChoices() {
        val all = examQuestions(null)
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertTrue(all.all { it.correctIndex in it.options.indices && it.options.size >= 3 })
    }
}
