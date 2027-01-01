package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.SolarCoordinates
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Apparent sunset and sunrise use the NOAA fractional-year model and 90.833° zenith.
 * https://www.gml.noaa.gov/grad/solcalc/solareqns.PDF
 */
fun isSolarNight(coordinates: SolarCoordinates, instant: Instant): Boolean {
    val utc = instant.toLocalDateTime(TimeZone.UTC)
    val hour = utc.hour + utc.minute / 60.0
    val leap = utc.year % 4 == 0 && (utc.year % 100 != 0 || utc.year % 400 == 0)
    val yearAngle = 2 * PI / (if (leap) 366 else 365) * (utc.dayOfYear - 1 + (hour - 12) / 24)
    val equationOfTime = 229.18 * (
        0.000075 + 0.001868 * cos(yearAngle) - 0.032077 * sin(yearAngle) -
            0.014615 * cos(2 * yearAngle) - 0.040849 * sin(2 * yearAngle)
        )
    val declination = 0.006918 - 0.399912 * cos(yearAngle) + 0.070257 * sin(yearAngle) -
        0.006758 * cos(2 * yearAngle) + 0.000907 * sin(2 * yearAngle) -
        0.002697 * cos(3 * yearAngle) + 0.00148 * sin(3 * yearAngle)
    val latitude = coordinates.latitude * PI / 180
    val solarMinutes = hour * 60 + equationOfTime + 4 * coordinates.longitude
    val hourAngle = (solarMinutes / 4 - 180) * PI / 180
    val zenithCosine = sin(latitude) * sin(declination) + cos(latitude) * cos(declination) * cos(hourAngle)
    return zenithCosine < cos(90.833 * PI / 180)
}
