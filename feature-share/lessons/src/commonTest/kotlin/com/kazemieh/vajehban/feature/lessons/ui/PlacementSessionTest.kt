package com.kazemieh.vajehban.feature.lessons.ui

import kotlinx.datetime.LocalDate
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

class PlacementSessionTest {
    @Test
    fun placementKeepsTheCorrectTextAndBalancesPositions() {
        repeat(32) { seed ->
            val pool = placementSession(Random(seed))
            assertEquals(setOf(0, 1, 2, 3), pool.map { it.correctIndex }.toSet())
            pool.zip(LessonsCatalog.placementQuestions).forEach { (step, original) ->
                assertEquals(original.options.sorted(), step.options.sorted())
                assertEquals(original.options[original.correctIndex], step.options[step.correctIndex])
            }
        }
    }
    @Test
    fun saturdayStartsTheSevenDaySchedule() {
        assertEquals(0, planDay(LocalDate(2026, 1, 3)))
        assertEquals(6, planDay(LocalDate(2026, 1, 9)))
        StudyGoal.entries.forEach { assertEquals(7, it.drills.size) }
    }
}
