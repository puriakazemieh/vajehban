package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.Word

data class WordImportPreview(
    val words: List<Word> = emptyList(),
    val invalidLines: List<Int> = emptyList(),
    val duplicateLines: List<Int> = emptyList(),
    val sourceRows: List<String> = emptyList(),
)

/** Pasted pairs only. Preserve commas within the translation and German noun case. */
class PreviewWordImportUseCase {
    operator fun invoke(text: String): WordImportPreview {
        val words = linkedMapOf<String, Word>()
        val sourceRows = mutableListOf<String>()
        val invalid = mutableListOf<Int>()
        val duplicates = mutableListOf<Int>()
        text.lineSequence().forEachIndexed { index, raw ->
            val line = raw.removePrefix("\uFEFF").trim(' ', '\r')
            if (line.isBlank() || line.startsWith("#separator:") || line.startsWith("#html:") || line.startsWith("#columns:")) return@forEachIndexed
            val parts = columns(line)
            if (parts == null) {
                invalid.add(index + 1)
                return@forEachIndexed
            }
            val term = parts.first().trim()
            val article = term.substringBefore(' ').takeIf { it in setOf("der", "die", "das") && ' ' in term }
            val de = if (article == null) term else term.substringAfter(' ').trim()
            val fa = parts.getOrNull(1)?.trim().orEmpty()
            when {
                de.isBlank() || fa.isBlank() -> invalid.add(index + 1)
                de in words -> duplicates.add(index + 1)
                else -> words[de] = Word(
                    de = de, fa = fa, article = article,
                    exampleDe = parts.getOrNull(2)?.trim()?.takeIf { it.isNotBlank() },
                ).also { sourceRows.add(line) }
            }
        }
        return WordImportPreview(words.values.toList(), invalid, duplicates, sourceRows)
    }

    private val quotedColumn = Regex("[,،] *\"")

    // Input is one card per line. Keep a bare comma in the translation for older two-column exports.
    private fun columns(line: String): List<String>? {
        val tabSeparated = '\t' in line
        if (!tabSeparated && !line.startsWith('"') && !quotedColumn.containsMatchIn(line)) {
            return line.split(',', '،', limit = 2)
        }
        fun separator(ch: Char) = if (tabSeparated) ch == '\t' else ch == ',' || ch == '،'
        val result = mutableListOf<String>()
        var i = 0
        while (true) {
            while (i < line.length && line[i] == ' ') i++
            if (line.getOrNull(i) == '"') {
                i++
                val field = StringBuilder()
                while (true) {
                    if (i == line.length) return null
                    val ch = line[i++]
                    if (ch != '"') field.append(ch)
                    else if (line.getOrNull(i) == '"') {
                        field.append('"')
                        i++
                    } else break
                }
                result += field.toString()
                while (i < line.length && line[i] == ' ') i++
                if (i < line.length && !separator(line[i])) return null
            } else {
                val start = i
                while (i < line.length && !separator(line[i])) i++
                result += line.substring(start, i)
            }
            if (i == line.length) return result
            if (result.size == 3) return if (tabSeparated) result else null
            i++
        }
    }
}

/** One quoted record per line, matching the importer's three-column vocabulary format. */
fun exportWordCsv(words: List<Word>): String = words.joinToString("\r\n") { word ->
    val term = listOfNotNull(word.article, word.de).joinToString(" ")
    listOf(term, word.fa, word.exampleDe.orEmpty()).joinToString(",") { field ->
        val flat = field.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ')
        val safe = if (flat.trimStart().firstOrNull() in listOf('=', '+', '-', '@')) "'$flat" else flat
        "\"" + safe.replace("\"", "\"\"") + "\""
    }
}
