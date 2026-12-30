package com.kazemieh.vajehban.feature.lessons.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeExamTest {
    @Test
    fun familyIncludesAllLevelsAndFiltersToFiveB1Questions() {
        val name = "Goethe-Zertifikat"
        assertEquals(setOf("A1", "A2", "B1", "B2"), examQuestions(name).map { it.level }.toSet())
        val reading = examQuestions(name, "B1")
        assertEquals(5, reading.size)
        assertTrue(reading.all { it.section == "Lesen" })
    }

    @Test
    fun mixedPoolHasUniqueItemsAndValidChoices() {
        val all = examQuestions(null)
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertTrue(all.all { it.correctIndex in it.options.indices && it.options.size >= 3 })
    }
}
