package com.kazemieh.vajehban.feature.practice.ui

import com.kazemieh.vajehban.drill.DrillEngine
import com.kazemieh.vajehban.drill.grammarPractice
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GrammarCatalogTest {
    @Test
    fun eachGrammarRouteHasLabelsAndSixGradableQuestions() {
        assertEquals(grammarPractice.keys, grammarLabels.keys)
        val catalogIds = PracticeCatalog.groups.flatMap { it.items }.map { it.id }
        val extras = listOf("listeningCard", "everyday", "sentenceDaily")
        assertEquals(36, (catalogIds + extras + grammarPractice.keys).distinct().size)
        for ((key, pool) in grammarPractice) {
            assertTrue(key in confirmTypes)
            assertEquals(6, pool.distinctBy { it.prompt }.size)
            for (question in DrillEngine.practiceSet(pool, Random(45))) {
                assertEquals(3, question.options.distinct().size)
                assertEquals(question.germanKey, question.prompt.replace("…", question.options[question.correctIndex]))
                assertTrue(question.persianHint.isNotBlank())
            }
        }
    }
}
