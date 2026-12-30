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
        App(onExport = { name, body ->
            val dialog = java.awt.FileDialog(window, window.title, java.awt.FileDialog.SAVE)
            try {
                dialog.file = name
                dialog.isVisible = true
                dialog.file?.let { selected ->
                    try {
                        java.io.File(dialog.directory, selected).writeText(body)
                    } catch (error: java.io.IOException) {
                        javax.swing.JOptionPane.showMessageDialog(window, error.localizedMessage)
                    }
                }
            } finally {
                dialog.dispose()
            }
        })
    }
}
