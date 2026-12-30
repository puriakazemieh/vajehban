package com.kazemieh.vajehban.common

const val MAX_TEXT_IMPORT_BYTES = 1024 * 1024

/** Shared input boundary for personal reading, CSV and Anki text exports. */
fun decodeTextImport(bytes: ByteArray): String {
    require(bytes.size <= MAX_TEXT_IMPORT_BYTES)
    val text = bytes.decodeToString(throwOnInvalidSequence = true).removePrefix("\uFEFF")
        .replace("\r\n", "\n").replace('\r', '\n')
    require(text.isNotBlank() && '\u0000' !in text && text.count { it == '\n' } < 10_000)
    return text
}
