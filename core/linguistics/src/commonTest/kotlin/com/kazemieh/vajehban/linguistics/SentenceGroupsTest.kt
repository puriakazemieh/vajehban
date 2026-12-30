package com.kazemieh.vajehban.linguistics

import kotlin.test.Test
import kotlin.test.assertEquals

class SentenceGroupsTest {
    @Test
    fun separatesPhrasesFromSingleWordsAndSentenceBoundaries() {
        assertEquals(listOf("mit dem Zug", "zur Schule"), prepositionalGroups("Ich fahre mit dem Zug zur Schule."))
        assertEquals(listOf("Über die Brücke"), prepositionalGroups("Über die Brücke!"))
        assertEquals(emptyList(), prepositionalGroups("Damit dem Kind. Mit dem. Zug. Ohne dich."))
    }
}
