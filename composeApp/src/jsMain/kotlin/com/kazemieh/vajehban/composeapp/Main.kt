package com.kazemieh.vajehban.composeapp

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES
import com.kazemieh.vajehban.common.decodeTextImport
import com.kazemieh.vajehban.composeapp.navigation.Screen
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.import_text_failed
import com.kazemieh.vajehban.designsystem.generated.resources.web_db_error
import com.kazemieh.vajehban.designsystem.generated.resources.drill_retry
import com.kazemieh.vajehban.database.prepareWebDatabase
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLInputElement
import org.w3c.files.FileReader
import org.w3c.files.get
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int8Array
import org.khronos.webgl.get

@OptIn(ExperimentalComposeUiApi::class)
suspend fun main() {
    try {
        prepareWebDatabase()
    } catch (_: Exception) {
        val body = requireNotNull(document.body)
        val message = document.createElement("p")
        message.setAttribute("role", "alert")
        message.textContent = getString(Res.string.web_db_error)
        val retry = document.createElement("button")
        retry.textContent = getString(Res.string.drill_retry)
        retry.addEventListener("click", { window.location.reload() })
        body.appendChild(message)
        body.appendChild(retry)
        return
    }
    initKoin()
    val initialScreen = Screen.QuickWord().takeIf { window.location.hash == "#quick-add" }
    val shortcut = Channel<Screen>(Channel.CONFLATED)
    val incomingScreens = shortcut.receiveAsFlow()
    window.addEventListener("hashchange", {
        if (window.location.hash == "#quick-add") shortcut.trySend(Screen.QuickWord())
    })
    ComposeViewport(document.body!!) {
        val invalidText = stringResource(Res.string.import_text_failed)
        App(initialScreen = initialScreen, incomingScreens = incomingScreens, onPickWords = { callback ->
            val picker = document.createElement("input") as HTMLInputElement
            picker.type = "file"
            picker.accept = "text/*,.tsv,.csv,.txt,.json"
            picker.onchange = {
                val file = picker.files?.get(0)
                if (file != null) {
                    if (file.size.toDouble() > MAX_TEXT_IMPORT_BYTES) window.alert(invalidText)
                    else {
                        val reader = FileReader()
                        reader.onerror = { window.alert(invalidText) }
                        reader.onload = {
                            val text = runCatching {
                                val data = Int8Array(reader.result as ArrayBuffer)
                                decodeTextImport(ByteArray(data.length) { index -> data[index] })
                            }.getOrNull()
                            if (text == null) window.alert(invalidText) else callback(text)
                        }
                        reader.readAsArrayBuffer(file)
                    }
                }
                Unit
            }
            picker.click()
        })
    }
}
