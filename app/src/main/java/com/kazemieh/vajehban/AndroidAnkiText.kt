package com.kazemieh.vajehban

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.text.Html
import com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipFile

internal class UnsupportedAnkiPackage : Exception()

private const val MAX_ARCHIVE = 64L * 1024 * 1024
private const val MAX_DATABASE = 32L * 1024 * 1024
private val audioMarkup = Regex("\\[sound:[^]\\r\\n]+]")

internal fun Context.readAnkiPackage(uri: Uri): String {
    val archive = File.createTempFile("anki-import-", ".zip", cacheDir)
    try {
        requireNotNull(contentResolver.openInputStream(uri)).use { input ->
            archive.outputStream().use { input.copyBounded(it, MAX_ARCHIVE) }
        }
        return ZipFile(archive).use { zip ->
            // New packages include a dummy legacy database. Never import that notice as a card.
            if (zip.getEntry("collection.anki21b") != null) throw UnsupportedAnkiPackage()
            val entry = zip.getEntry("collection.anki21") ?: zip.getEntry("collection.anki2")
                ?: throw UnsupportedAnkiPackage()
            val database = File.createTempFile("anki-notes-", ".sqlite", cacheDir)
            try {
                zip.getInputStream(entry).use { input ->
                    database.outputStream().use { input.copyBounded(it, MAX_DATABASE) }
                }
                SQLiteDatabase.openDatabase(database.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
                    buildString {
                        append("#separator:tab\n")
                        db.rawQuery("SELECT flds FROM notes ORDER BY id", null).use { notes ->
                            var totalBytes = length
                            while (notes.moveToNext()) {
                                val row = notes.getString(0).split('\u001f').joinToString("\t") { field ->
                                    val text = Html.fromHtml(audioMarkup.replace(field, ""), Html.FROM_HTML_MODE_LEGACY)
                                        .toString().replace("\uFFFC", "").trim()
                                    "\"" + text.replace("\"", "\"\"") + "\""
                                }
                                totalBytes += row.toByteArray(Charsets.UTF_8).size + 1
                                require(totalBytes <= MAX_TEXT_IMPORT_BYTES)
                                appendLine(row)
                            }
                        }
                    }
                }
            } finally {
                database.delete()
            }
        }
    } finally {
        archive.delete()
    }
}

private fun InputStream.copyBounded(output: OutputStream, limit: Long) {
    val buffer = ByteArray(8192)
    var total = 0L
    while (true) {
        val count = read(buffer)
        if (count < 0) return
        total += count
        require(total <= limit)
        output.write(buffer, 0, count)
    }
}
