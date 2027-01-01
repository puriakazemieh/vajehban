package com.kazemieh.vajehban.composeapp

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.window.ComposeUIViewController
import com.kazemieh.vajehban.audio.prepareIosMicrophone
import com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES
import com.kazemieh.vajehban.common.decodeTextImport
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.close
import com.kazemieh.vajehban.designsystem.generated.resources.import_text_failed
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import platform.Foundation.NSInputStream
import platform.Foundation.NSURL
import platform.UIKit.*
import platform.UniformTypeIdentifiers.UTTypeText
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.UniformTypeIdentifiers.UTTypePDF
import com.kazemieh.vajehban.designsystem.generated.resources.book_pdf_error
import com.kazemieh.vajehban.designsystem.generated.resources.scan_error
import platform.darwin.NSObject

fun MainViewController(): UIViewController {
    initKoin()
    return ComposeUIViewController {
        val host = LocalUIViewController.current
        val scope = rememberCoroutineScope()
        val close = stringResource(Res.string.close)
        val message = stringResource(Res.string.import_text_failed)
        val bookError = stringResource(Res.string.book_pdf_error)
        val scanError = stringResource(Res.string.scan_error)
        // UIKit retains the presented controller, but its delegate is weak.
        val picker = remember(host, scope, close) { TextPicker(host, scope, close) }
        App(
            prepareMicrophone = ::prepareIosMicrophone,
            onPickWords = { callback -> picker.open(message, ImportKind.WORDS, callback) },
            onPickBook = { callback -> picker.open(bookError, ImportKind.BOOK, callback) },
            pdfBooks = true,
            onPickScan = { callback -> picker.open(scanError, ImportKind.IMAGE, callback) },
        )
    }
}

private enum class ImportKind { WORDS, BOOK, IMAGE }

private class TextPicker(
    private val host: UIViewController,
    private val scope: CoroutineScope,
    private val closeLabel: String,
) : NSObject(), UIDocumentPickerDelegateProtocol {
    private var pending: ((String) -> Unit)? = null
    private var failureMessage = ""

    private var kind = ImportKind.WORDS

    fun open(message: String, type: ImportKind, callback: (String) -> Unit) {
        if (pending != null || host.presentedViewController != null) return
        kind = type
        val accepted = when (type) {
            ImportKind.WORDS -> listOf(UTTypeText, UTTypeJSON)
            ImportKind.BOOK -> listOf(UTTypeText, UTTypePDF)
            ImportKind.IMAGE -> listOf(UTTypeImage)
        }
        val picker = UIDocumentPickerViewController(forOpeningContentTypes = accepted, asCopy = true)
        picker.delegate = this
        picker.allowsMultipleSelection = false
        failureMessage = message
        pending = callback
        host.presentViewController(picker, animated = true, completion = null)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        pending = null
    }

    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        val callback = pending ?: return
        val url = didPickDocumentsAtURLs.singleOrNull() as? NSURL
        scope.launch {
            try {
                val text = withContext(Dispatchers.Default) {
                    runCatching {
                        val copy = requireNotNull(url)
                        when {
                            kind == ImportKind.IMAGE -> PageReader.imageText(copy)
                            kind == ImportKind.BOOK && copy.pathExtension.equals("pdf", true) -> PageReader.pdfText(copy)
                            else -> readTextCopy(copy)
                        }
                    }.getOrNull()
                }
                if (text != null) callback(text)
                else {
                    val alert = UIAlertController.alertControllerWithTitle(null, failureMessage, UIAlertControllerStyleAlert)
                    alert.addAction(UIAlertAction.actionWithTitle(closeLabel, UIAlertActionStyleDefault, null))
                    host.presentViewController(alert, animated = true, completion = null)
                }
            } finally {
                pending = null
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun readTextCopy(url: NSURL): String {
    val stream = NSInputStream(uRL = url)
    val buffer = ByteArray(MAX_TEXT_IMPORT_BYTES + 1)
    var size = 0
    stream.open()
    try {
        buffer.usePinned { pinned ->
            while (size < buffer.size) {
                val count = stream.read(pinned.addressOf(size).reinterpret(), (buffer.size - size).toULong())
                require(count >= 0)
                if (count == 0L) break
                size += count.toInt()
            }
        }
    } finally {
        stream.close()
    }
    require(size <= MAX_TEXT_IMPORT_BYTES)
    return decodeTextImport(buffer.copyOf(size))
}
