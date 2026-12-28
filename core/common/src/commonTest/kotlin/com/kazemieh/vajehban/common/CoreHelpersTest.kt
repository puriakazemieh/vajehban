package com.kazemieh.vajehban.common

import kotlin.test.Test
import kotlin.test.assertEquals

class CoreHelpersTest {
    @Test
    fun toFaConvertsDigits() {
        assertEquals("۱۲۳۴۵۶۷۸۹۰", "1234567890".toFa())
        assertEquals("جعبه ۵", "جعبه 5".toFa())
        assertEquals("۴۲", 42.toFa())
        assertEquals("۹۲٪", "${faNum(92)}٪")
    }
}
