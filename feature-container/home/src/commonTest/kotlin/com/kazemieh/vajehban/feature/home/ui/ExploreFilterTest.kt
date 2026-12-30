package com.kazemieh.vajehban.feature.home.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExploreFilterTest {
    @Test
    fun searchMatchesArabicKeyboardAndSubtitles() {
        assertTrue(ExploreState("كارت هاي من").matches("کارت‌های من", ""))
        assertTrue(ExploreState("B1 آزمون").matches("آزمون", "b1"))
        assertTrue(ExploreState("آزمون\tشبيهساز").matches("آزمون و شبیه‌ساز", ""))
        assertFalse(ExploreState("B2 آزمون").matches("آزمون", "b1"))
    }
}
