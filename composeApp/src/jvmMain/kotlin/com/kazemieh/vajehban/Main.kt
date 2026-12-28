package com.kazemieh.vajehban

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.kazemieh.vajehban.composeapp.App
import com.kazemieh.vajehban.composeapp.initKoin
import java.awt.Dimension

fun main() = application {
    initKoin()
    Window(
        onCloseRequest = ::exitApplication,
        title = "واژه‌بان — Vajehban",
        state = rememberWindowState(width = 430.dp, height = 880.dp),
    ) {
        window.minimumSize = Dimension(390, 700)
        App()
    }
}
