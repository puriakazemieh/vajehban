package com.kazemieh.vajehban.feature.lessons.ui

import kotlinx.datetime.LocalDate
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlacementSessionTest {
    @Test
    fun placementKeepsTheCorrectTextAndBalancesPositions() {
        val originals = placementBank.associateBy { it.prompt }
        repeat(1 shl skillOrder.size) { mask ->
            val random = Random(mask)
            var pool = placementSession(random)
            val answers = mutableListOf<Boolean>()
            skillOrder.forEachIndexed { i, skill ->
                val step = pool[i]
                assertEquals(skill, step.skill)
                val original = originals.getValue(step.prompt)
                assertEquals(original.options.sorted(), step.options.sorted())
                assertEquals(original.options[original.correctIndex], step.options[step.correctIndex])
                assertEquals(skill == PlacementSkill.Listening, step.audioDe != null)
                answers += mask and (1 shl i) != 0
                val next = nextPlacement(pool, answers, random)
                assertEquals(pool.take(i + 1), next.take(i + 1))
                pool = next
            }
            assertEquals(setOf(0, 1, 2, 3), pool.map { it.correctIndex }.toSet())
            assertEquals(10, pool.distinctBy { it.prompt }.size)
        }
    }

    @Test
    fun everyLevelHasTwentyDistinctQuestionsPerSkill() {
        assertEquals(320, placementBank.size)
        assertEquals(320, placementBank.map { it.prompt.trim().lowercase() }.distinct().size)
        val listening = placementBank.mapNotNull { it.audioDe }
        assertEquals(80, listening.size)
        assertEquals(80, listening.map { it.trim().lowercase() }.distinct().size)
        for (level in listOf("A1", "A2", "B1", "B2")) {
            for (skill in PlacementSkill.entries) {
                val questions = placementBank.filter { it.tipFa == level && it.skill == skill }
                assertEquals(20, questions.size, "$level $skill")
                for (question in questions) {
                    assertEquals(4, question.options.map { it.trim().lowercase() }.distinct().size)
                    assertEquals(skill == PlacementSkill.Listening, !question.audioDe.isNullOrBlank())
                    assertTrue(question.correctIndex in question.options.indices)
                }
            }
        }
    }

    @Test
    fun nextQuestionAdaptsAndLevelIsOnlyASuggestion() {
        val pool = placementSession(Random(7))
        assertEquals("A1", nextPlacement(pool, listOf(false))[1].tipFa)
        assertEquals("A2", nextPlacement(pool, listOf(true))[1].tipFa)
        assertEquals(listOf("A1", "A2", "B1", "B2"), listOf(4, 5, 7, 9).map(::suggestedLevel))
    }

    @Test
    fun activityOnlyCountsThisWeekThroughToday() {
        val rows = listOf(
            com.kazemieh.vajehban.common.model.DailyStats("2026-01-02", xp = 2),
            com.kazemieh.vajehban.common.model.DailyStats("2026-01-03", readingWords = 1),
            com.kazemieh.vajehban.common.model.DailyStats("2026-01-04"),
            com.kazemieh.vajehban.common.model.DailyStats("2026-01-05", reviewCount = 1),
            com.kazemieh.vajehban.common.model.DailyStats("2026-01-06", xp = 1),
        )
        assertEquals(setOf(0, 2), activePlanDays(rows, LocalDate(2026, 1, 5)))
    }

    @Test
    fun saturdayStartsTheSevenDaySchedule() {
        assertEquals(0, planDay(LocalDate(2026, 1, 3)))
        assertEquals(6, planDay(LocalDate(2026, 1, 9)))
        StudyGoal.entries.forEach { assertEquals(7, it.drills.size) }
    }
}
