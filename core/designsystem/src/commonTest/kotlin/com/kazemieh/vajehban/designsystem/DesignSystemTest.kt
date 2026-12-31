package com.kazemieh.vajehban.designsystem

import com.kazemieh.vajehban.designsystem.components.isolateLtr
import com.kazemieh.vajehban.designsystem.theme.DarkVajehbanColors
import com.kazemieh.vajehban.designsystem.theme.LightVajehbanColors
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesignSystemTest {
    @Test
    fun homeAndNavigationHaveReadableContrastInBothThemes() {
        for (c in listOf(LightVajehbanColors, DarkVajehbanColors)) {
            val text = listOf(c.ink to c.canvas, c.muted to c.canvas, c.orange to c.canvas,
                c.brand to c.canvas, c.inverse to c.primary, c.brand to c.lavender,
                c.ink to c.surface, c.muted to c.surface, c.ink to c.lavender,
                c.ink to c.positive, c.ink to c.danger, c.muted to c.lavender, c.ink to c.mint, c.muted to c.mint)
            val icons = listOf(c.muted to c.surface, c.success to c.positive, c.error to c.danger, c.success to c.mint, c.brand to c.rail, c.brand to c.surface)
            for ((foreground, background) in text + icons) {
                val a = foreground.luminance() + 0.05f
                val b = background.luminance() + 0.05f
                val ratio = maxOf(a, b) / minOf(a, b)
                val minimum = if ((foreground to background) in text) 4.5f else 3f
                assertTrue(ratio >= minimum, "Contrast $ratio for $foreground over $background")
            }
        }
    }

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
