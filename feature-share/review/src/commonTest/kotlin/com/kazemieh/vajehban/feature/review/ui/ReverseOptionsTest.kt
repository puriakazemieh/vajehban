package com.kazemieh.vajehban.feature.review.ui

import com.kazemieh.vajehban.common.model.*
import kotlin.test.Test
import kotlin.test.assertEquals

class ReverseOptionsTest {
    @Test fun oneDueCardCanUseOtherWordsWithoutSchedulingThem() {
        val target = WordWithCard(Word(1, "Zug", "قطار"), LeitnerCardSnapshot(1))
        val pool = listOf(target.word, Word(2, "Bahn", " قطار "), Word(3, "Bus", "اتوبوس"),
            Word(4, "bus", "اتوبوس"), Word(5, "Haus", "خانه", deletedAt = 123), Word(6, "See", "دریاچه"))
        val state = ReviewState(queue = listOf(target), reversePool = pool.map {
            WordWithCard(it, LeitnerCardSnapshot(it.id, dueAtMillis = Long.MAX_VALUE))
        })
        assertEquals(listOf("Bus", "See"), state.reverseAlternatives())
        assertEquals(listOf(target), state.queue)
        assertEquals(emptyList(), state.copy(reversePool = listOf(target)).reverseAlternatives())
    }
}
