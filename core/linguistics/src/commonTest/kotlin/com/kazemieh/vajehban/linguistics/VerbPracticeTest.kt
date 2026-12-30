package com.kazemieh.vajehban.linguistics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertNotNull

class VerbPracticeTest {
    private val fahren = OfflineDictionaryEngine.entries.first { it.lemma == "fahren" }

    @Test
    fun allTensesHaveSixAnswerableQuestionsWithDistinctChoices() {
        for (tense in 0..4) {
            var round = assertNotNull(fahren.practiceTense(tense))
            assertEquals(6, round.questions.size)
            for (question in round.questions) {
                assertEquals(1, question.options.count { it == question.answer })
                assertEquals(question.options.distinct(), question.options)
                assertEquals(round, round.advance())
                assertEquals(round, round.choose(""))
                val picked = round.choose(question.answer)
                assertEquals(picked, picked.choose(question.answer))
                round = picked.advance()
            }
            assertEquals(6, round.score)
            assertNull(round.current)
            assertEquals(round, round.advance())
        }
    }

    @Test
    fun wrongAnswerStaysWrongAndMissingTablesDoNotCreateRounds() {
        val round = assertNotNull(fahren.practiceTense(2))
        val first = round.questions.first()
        assertEquals("bin gefahren", first.answer)
        val wrong = round.choose(first.options.first { it != first.answer })
        assertEquals(0, wrong.choose(first.answer).advance().score)
        assertNull(fahren.practiceTense(5))
        assertNull(fahren.copy(conjugation = null).practiceTense(0))
    }
}
