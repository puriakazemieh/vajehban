package com.kazemieh.vajehban.feature.lessons.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeExamTest {
    @Test
    fun deadlineKeepsAnsweredScoreAndAddsUnansweredItemsOnlyOnce() {
        val pool = examQuestions("Goethe-Zertifikat", "B1").take(3)
        assertEquals(3, pool.size)
        val session = LessonsState(activeExamRunning = true, examTimed = true, examPool = pool,
            examAnswered = true, examScore = 1)
        assertEquals(session, session.expireExamAt(179, 180))
        val result = session.expireExamAt(180, 180)
        assertEquals(true, result.examDone)
        assertEquals(180, result.examSeconds)
        assertEquals(1, result.examScore)
        assertEquals(pool.drop(1).map { it.id }.toSet(), result.examErrors)
        assertEquals(result, result.expireExamAt(181, 180))
    }

    @Test
    fun advancedPracticeIsSeparateFromAdaptivePlacementAndRetainsAudio() {
        assertEquals(160, advancedPracticeBank.size)
        assertEquals(160, advancedPracticeBank.distinctBy { it.prompt }.size)
        assertEquals(40, advancedPracticeBank.mapNotNull { it.audioDe }.distinct().size)
        assertEquals(emptySet(), advancedPracticeBank.map { it.prompt }.toSet()
            .intersect(placementBank.map { it.prompt }.toSet()))
        for (level in listOf("C1", "C2")) {
            val pool = advancedPracticeBank.filter { it.tipFa == level }
            assertEquals(80, pool.size)
            assertEquals(PlacementSkill.entries.associateWith { 20 }, pool.groupingBy { it.skill }.eachCount())
            val originals = pool.associateBy { it.prompt }
            val session = advancedPracticeSession(level, kotlin.random.Random(5))
            assertEquals(16, session.distinctBy { it.id }.size)
            assertEquals(setOf(4), session.groupingBy { it.section }.eachCount().values.toSet())
            for (item in session) {
                val original = originals.getValue(item.prompt)
                assertEquals(4, item.options.distinct().size)
                assertEquals(original.options[original.correctIndex], item.options[item.correctIndex])
                assertEquals(original.audioDe, item.audioDe)
            }
        }
        assertEquals(emptyList(), advancedPracticeSession("A1"))
    }

    @Test
    fun originalShortFormsHaveIndependentPassagesAndGradableChoices() {
        val forms = shortReadingForms
        assertEquals(27, forms.size)
        assertEquals(9, forms.map { it.series }.distinct().size)
        assertEquals(27, forms.map { it.items.first().prompt.substringBefore("\n\n") }.distinct().size)
        assertEquals(27, forms.map { it.id }.distinct().size)
        val ids = forms.flatMap { it.items }.map { it.id }
        assertEquals(81, ids.distinct().size)
        assertEquals(emptySet(), ids.toSet().intersect(LessonsCatalog.officialExams.map { it.id }.toSet()))
        for ((_, variants) in forms.groupBy { it.series }) {
            assertEquals(listOf(1, 2, 3), variants.map { it.number }.sorted())
            for (form in variants) {
                assertEquals(3, form.items.size)
                assertEquals(setOf(0, 1, 2), form.items.map { it.correctIndex }.toSet())
                for (item in form.items) {
                    assertEquals(3, item.options.distinct().size)
                    assertEquals(true, item.explanationFa.isNotBlank())
                }
            }
        }
    }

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
