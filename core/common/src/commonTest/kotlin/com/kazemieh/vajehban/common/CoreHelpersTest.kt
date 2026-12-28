package com.kazemieh.vajehban.common

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CoreHelpersTest {
    @Test
    fun toFaConvertsDigits() {
        assertEquals("۱۲۳۴۵۶۷۸۹۰", "1234567890".toFa())
        assertEquals("جعبه ۵", "جعبه 5".toFa())
        assertEquals("۴۲", 42.toFa())
        assertEquals("۹۲٪", "${faNum(92)}٪")
    }

    @Test
    fun pageRequestPaginatesLargeListsSafely() {
        val data = (1..65).toList()
        val p0 = data.paginate(PageRequest(page = 0, pageSize = 30))
        assertEquals(30, p0.items.size)
        assertEquals(1, p0.items.first())
        assertTrue(p0.hasNext)

        val p2 = data.paginate(PageRequest(page = 2, pageSize = 30))
        assertEquals(listOf(61, 62, 63, 64, 65), p2.items)
        assertFalse(p2.hasNext)

        val overflow = data.paginate(PageRequest(page = 99, pageSize = 30))
        assertTrue(overflow.items.isEmpty())
        assertFalse(overflow.hasNext)
    }
}
