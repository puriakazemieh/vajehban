package com.kazemieh.vajehban.feature.review.ui

import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.model.WordWithCard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReviewExampleTest {
    private val haus = Word(1, "Haus", "خانه", "das")
    private fun flipped(word: Word) = ReviewState(
        queue = listOf(WordWithCard(word, LeitnerCardSnapshot(word.id))),
        isFlipped = true,
    )

    @Test
    fun dictionarySentenceOnlyOnMatchingCardBack() {
        val state = flipped(haus)
        assertNull(state.copy(isFlipped = false).currentExample)
        assertEquals("Das Haus ist groß und hell." to "خانه بزرگ و روشن است.", state.currentExample)
        assertNull(flipped(haus.copy(article = "die")).currentExample)
        assertNull(flipped(haus.copy(fa = "معنای شخصی")).currentExample)
    }

    @Test
    fun incompleteUserSentenceIsNeverPairedWithUnrelatedTranslation() {
        assertEquals("Unser Haus." to null, flipped(haus.copy(exampleDe = "Unser Haus.")).currentExample)
        assertEquals(null to "خانهٔ ما", flipped(haus.copy(exampleFa = "خانهٔ ما")).currentExample)
    }
}
