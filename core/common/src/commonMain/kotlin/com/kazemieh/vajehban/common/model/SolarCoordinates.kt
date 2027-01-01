package com.kazemieh.vajehban.common.model

data class SolarCoordinates(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
    }

    companion object {
        fun parse(latitude: String, longitude: String): SolarCoordinates? {
            fun number(text: String) = text.trim().map {
                when (it) {
                    in '۰'..'۹' -> '0' + (it - '۰')
                    in '٠'..'٩' -> '0' + (it - '٠')
                    '٫', ',' -> '.'
                    '−' -> '-'
                    else -> it
                }
            }.joinToString("").toDoubleOrNull()

            val lat = number(latitude) ?: return null
            val lon = number(longitude) ?: return null
            return if (lat in -90.0..90.0 && lon in -180.0..180.0) SolarCoordinates(lat, lon) else null
        }
    }
}
