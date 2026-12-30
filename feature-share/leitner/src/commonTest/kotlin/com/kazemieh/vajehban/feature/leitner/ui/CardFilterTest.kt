package com.kazemieh.vajehban.feature.leitner.ui

import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.model.WordWithCard
import kotlin.test.Test
import kotlin.test.assertEquals

class CardFilterTest {
    private val cards = (1..5).map { box ->
        WordWithCard(Word(box.toLong(), "Test$box", "آزمون", tags = listOf("A$box")),
            LeitnerCardSnapshot(box.toLong(), box, dueAtMillis = box * 100L))
    }

    @Test fun allBoxCombinationsRespectDueBoundaryAndOrder() {
        for (mask in 0..31) {
            val boxes = (1..5).filter { (mask shr (it - 1)) and 1 == 1 }.toSet()
            val state = ReviewOptionsState(cards = cards, filter = CardFilter.Due, boxes = boxes)
            assertEquals((1..3).filter { mask == 0 || it in boxes }, state.filteredCards(300).map { it.card.box })
        }
    }

    @Test fun tagSearchCombinesWithBoxSelection() {
        val state = ReviewOptionsState(cards = cards, query = " a3 ", boxes = setOf(1, 3))
        assertEquals(listOf(cards[2]), state.filteredCards(0))
        assertEquals(emptyList(), state.copy(boxes = setOf(4)).filteredCards(0))
    }
}
