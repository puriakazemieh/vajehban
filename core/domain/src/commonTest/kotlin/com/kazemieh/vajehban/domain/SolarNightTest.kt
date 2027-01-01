package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.common.model.SolarCoordinates
import com.kazemieh.vajehban.domain.usecase.isSolarNight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class SolarNightTest {
    @Test
    fun berlinWinterTransitionsAcrossSunriseAndSunset() {
        val berlin = SolarCoordinates(52.52, 13.405)
        fun nightAt(utc: String) = isSolarNight(berlin, Instant.parse("2026-12-21T${utc}:00Z"))

        assertTrue(nightAt("07:00"))
        assertFalse(nightAt("07:30"))
        assertFalse(nightAt("14:30"))
        assertTrue(nightAt("15:15"))
    }

    @Test
    fun polarDayAndNightDoNotNeedClockFallback() {
        val tromso = SolarCoordinates(69.65, 18.96)
        assertFalse(isSolarNight(tromso, Instant.parse("2026-06-21T00:00:00Z")))
        assertTrue(isSolarNight(tromso, Instant.parse("2026-12-21T12:00:00Z")))
        assertEquals(SolarCoordinates(35.7, 51.4), SolarCoordinates.parse("۳۵٫۷", "۵۱٫۴"))
        assertNull(SolarCoordinates.parse("91", "51"))
    }
}
