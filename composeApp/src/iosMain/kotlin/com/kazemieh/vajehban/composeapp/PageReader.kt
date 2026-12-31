package com.kazemieh.vajehban.composeapp

import com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES
import com.kazemieh.vajehban.common.decodeTextImport
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.PDFKit.PDFDocument
import platform.Vision.VNImageRequestHandler
import platform.Vision.VNRecognizeTextRequest
import platform.Vision.VNRecognizedText
import platform.Vision.VNRecognizedTextObservation

/** Files picked as private copies only. All processing runs locally off the UI thread. */
@OptIn(ExperimentalForeignApi::class)
object PageReader {
    private fun checkSize(file: NSURL) {
        require(file.isFileURL())
        val info = NSFileManager.defaultManager.attributesOfItemAtPath(requireNotNull(file.path), null)
        val size = info?.get(NSFileSize) as? NSNumber
        require(size != null && size.longLongValue in 1L..16L * 1024 * 1024)
    }

    fun imageText(file: NSURL): String? = runCatching {
        checkSize(file)
        val request = VNRecognizeTextRequest().apply {
            recognitionLanguages = listOf("de-DE")
            usesLanguageCorrection = true
        }
        val handler = VNImageRequestHandler(uRL = file, options = emptyMap<Any?, Any>())
        check(handler.performRequests(listOf(request), null))
        val observations = request.results.orEmpty().filterIsInstance<VNRecognizedTextObservation>()
        val text = observations.mapNotNull { line ->
            (line.topCandidates(1uL).firstOrNull() as? VNRecognizedText)?.string
        }.joinToString("\n")
        decodeTextImport(text.encodeToByteArray())
    }.getOrNull()

    fun pdfText(file: NSURL): String? = runCatching {
        checkSize(file)
        val document = PDFDocument(uRL = file)
        require(!document.isLocked && document.pageCount in 1uL..500uL)
        val pages = StringBuilder()
        for (index in 0uL until document.pageCount) {
            val text = requireNotNull(document.pageAtIndex(index)).string.orEmpty()
            if (text.isNotBlank()) pages.appendLine(text.trim())
            require(pages.length <= MAX_TEXT_IMPORT_BYTES)
        }
        decodeTextImport(pages.toString().trimEnd().encodeToByteArray())
    }.getOrNull()
}
