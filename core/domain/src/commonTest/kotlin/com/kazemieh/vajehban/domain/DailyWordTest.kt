package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.domain.usecase.selectDailyWord
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class DailyWordTest {
    @Test
    fun ignoresDeletedWordsAndQueueOrderAndRotatesOnNewDay() {
        val first = Word(1, "Haus", "خانه")
        val second = Word(2, "Wasser", "آب")
        val words = listOf(first, second, first.copy(id = 3, deletedAt = 1))
        val date = LocalDate(2026, 12, 31)
        assertNull(selectDailyWord(words.takeLast(1), date))
        assertEquals(selectDailyWord(words.take(2), date), selectDailyWord(words.reversed(), date))
        assertNotEquals(selectDailyWord(words, date), selectDailyWord(words, LocalDate(2027, 1, 1)))
    }
}
