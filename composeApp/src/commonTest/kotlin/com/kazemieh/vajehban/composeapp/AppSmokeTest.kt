package com.kazemieh.vajehban.composeapp

import com.kazemieh.vajehban.composeapp.navigation.MainTab
import com.kazemieh.vajehban.composeapp.navigation.Screen
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class AppSmokeTest {
    @Test
    fun mainTabsMatchExactFiveDesignTabs() {
        assertEquals(
            listOf(MainTab.HOME, MainTab.LESSONS, MainTab.LIBRARY, MainTab.COURSES, MainTab.DICTIONARY),
            MainTab.entries,
        )
    }

    @Test
    fun typeSafeRoutesSerializeAndDeserializeCleanly() {
        val route: Screen = Screen.ReviewSession(mode = "night", boxNum = 2)
        val encoded = Json.encodeToString(Screen.serializer(), route)
        val decoded = Json.decodeFromString(Screen.serializer(), encoded)
        assertEquals(route, decoded)
    }
}
