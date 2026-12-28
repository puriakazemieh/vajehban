package com.kazemieh.vajehban.designsystem

import com.kazemieh.vajehban.designsystem.components.isolateLtr
import com.kazemieh.vajehban.designsystem.theme.DarkVajehbanColors
import com.kazemieh.vajehban.designsystem.theme.LightVajehbanColors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesignSystemTest {
    @Test
    fun isolateLtrWrapsWithUnicodeIsolates() {
        val wrapped = isolateLtr("der Apfel")
        assertEquals('\u2066', wrapped.first())
        assertEquals('\u2069', wrapped.last())
        assertTrue(wrapped.contains("der Apfel"))
    }

    @Test
    fun genderColorsMatchDesignSpec() {
        assertEquals(LightVajehbanColors.genderDer, LightVajehbanColors.genderColor("der"))
        assertEquals(LightVajehbanColors.genderDie, LightVajehbanColors.genderColor("DIE"))
        assertEquals(LightVajehbanColors.genderDas, LightVajehbanColors.genderColor(" das "))
        assertEquals(LightVajehbanColors.textSecondary, LightVajehbanColors.genderColor(null))
    }

    @Test
    fun fiveLeitnerBoxesConfigured() {
        assertEquals(5, LightVajehbanColors.leitnerBoxStyles.size)
        assertFalse(LightVajehbanColors.isDark)
        assertTrue(DarkVajehbanColors.isDark)
    }
}
