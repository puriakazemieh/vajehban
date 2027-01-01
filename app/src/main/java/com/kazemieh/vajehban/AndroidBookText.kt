package com.kazemieh.vajehban

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.annotation.RequiresApi
import com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES
import com.kazemieh.vajehban.common.decodeTextImport
import com.kazemieh.vajehban.storage.readBookText
import java.io.File
import java.io.InputStream

internal fun Context.readPickedBook(uri: Uri): String? =
    contentResolver.openInputStream(uri)?.buffered()?.use { input ->
        input.mark(5)
        val signature = ByteArray(5)
        val length = input.read(signature)
        input.reset()
        if (Build.VERSION.SDK_INT >= 35 && (contentResolver.getType(uri) == "application/pdf" ||
                (length == 5 && signature.contentEquals("%PDF-".encodeToByteArray())))) {
            extractPdfBookText(input)
        } else readBookText(input)
    }

@RequiresApi(35)
private fun Context.extractPdfBookText(input: InputStream): String {
    val file = File.createTempFile("import-book-", ".pdf", cacheDir)
    try {
        file.outputStream().use { output ->
            val buffer = ByteArray(8192)
            var size = 0
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                size += count
                require(size <= 16 * 1024 * 1024)
                output.write(buffer, 0, count)
            }
        }
        val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = try { PdfRenderer(descriptor) } catch (error: Exception) {
            descriptor.close()
            throw error
        }
        val result = renderer.use { document ->
            require(document.pageCount in 1..500)
            buildString {
                for (index in 0 until document.pageCount) {
                    document.openPage(index).use { page ->
                        for (block in page.textContents) {
                            val value = block.text.trim()
                            if (value.isNotEmpty()) appendLine(value)
                            require(length <= MAX_TEXT_IMPORT_BYTES)
                        }
                    }
                }
            }
        }
        return decodeTextImport(result.trimEnd().encodeToByteArray())
    } finally {
        file.delete()
    }
}
