package com.kazemieh.vajehban

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.kazemieh.vajehban.composeapp.App
import com.kazemieh.vajehban.composeapp.initKoin
import com.kazemieh.vajehban.composeapp.navigation.Screen
import com.kazemieh.vajehban.data.studyPackUpdateModule
import java.io.File
import com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES
import com.kazemieh.vajehban.common.decodeTextImport
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.import_text_failed
import org.jetbrains.compose.resources.stringResource
import com.kazemieh.vajehban.designsystem.generated.resources.book_read_failed
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.awt.Dimension

fun main(args: Array<String>) = application {
    val updateRoot = System.getProperty("vajehban.study.releaseRoot")
    val publisherKey = System.getProperty("vajehban.study.publisherKey")
    val updates = if (updateRoot != null && publisherKey != null) {
        studyPackUpdateModule(File(System.getProperty("user.home"), ".vajehban/study-packs"),
            updateRoot, publisherKey, appVersion = 1)
    } else null
    initKoin(studyPackUpdates = updates)
    Window(
        onCloseRequest = ::exitApplication,
        title = "واژه‌بان — Vajehban",
        state = rememberWindowState(width = 430.dp, height = 880.dp),
    ) {
        window.minimumSize = Dimension(390, 700)
        val scope = androidx.compose.runtime.rememberCoroutineScope()
        val invalidText = stringResource(Res.string.import_text_failed)
        val invalidBook = stringResource(Res.string.book_read_failed)
        fun pickFile(book: Boolean, callback: (String) -> Unit) {
            val dialog = java.awt.FileDialog(window, window.title, java.awt.FileDialog.LOAD)
            val selected = try {
                dialog.isVisible = true
                dialog.files.singleOrNull()
            } finally {
                dialog.dispose()
            }
            if (selected != null) scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        require(selected.isFile)
                        selected.inputStream().use {
                            if (book) com.kazemieh.vajehban.storage.readBookText(it)
                            else decodeTextImport(it.readNBytes(MAX_TEXT_IMPORT_BYTES + 1))
                        }
                    }.getOrNull()
                }
                if (text == null) javax.swing.JOptionPane.showMessageDialog(window, if (book) invalidBook else invalidText)
                else callback(text)
            }
        }
        App(initialScreen = Screen.QuickWord().takeIf { "--quick-add" in args },
            prepareMicrophone = { true }, onPickWords = { pickFile(false, it) },
            onPickBook = { pickFile(true, it) }, onExport = { name, body ->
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
