package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.Word

/** Selecting an occupied field swaps it. Bound the menu size for untrusted input. */
data class ImportColumns(val german: Int = 0, val persian: Int = 1, val example: Int = 2) {
    companion object { const val MAX_COLUMNS = 32 }

    init {
        val fields = setOf(german, persian, example)
        require(fields.size == 3 && fields.all { it in 0 until MAX_COLUMNS })
    }

    fun assign(target: Int, source: Int): ImportColumns {
        if (target !in 0..2 || source !in 0 until MAX_COLUMNS) return this
        val order = mutableListOf(german, persian, example)
        val oldTarget = order.indexOf(source)
        if (oldTarget >= 0) order[oldTarget] = order[target]
        order[target] = source
        return ImportColumns(order[0], order[1], order[2])
    }
}

data class WordImportPreview(
    val words: List<Word> = emptyList(),
    val invalidLines: List<Int> = emptyList(),
    val duplicateLines: List<Int> = emptyList(),
    val sourceRows: List<String> = emptyList(),
    val columnCount: Int = 0,
)

/** Recognise a noun with a leading article without stripping the subject from a sentence. */
fun splitGermanNoun(text: String, allowExplicitPhrase: Boolean = false): Pair<String?, String> {
    val term = text.trim()
    val prefix = term.substringBefore(' ')
    val noun = term.substringAfter(' ', "").trim()
    return if (prefix.lowercase() in setOf("der", "die", "das") &&
        (allowExplicitPhrase && prefix == prefix.lowercase() && noun.isNotBlank() ||
            noun.firstOrNull()?.isUpperCase() == true && noun.none { it.isWhitespace() })
    ) prefix.lowercase() to noun else null to term
}

/** Pasted pairs only. Preserve commas within the translation and German noun case. */
class PreviewWordImportUseCase {
    operator fun invoke(text: String, mapping: ImportColumns = ImportColumns()): WordImportPreview {
        var columnCount = 0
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
            columnCount = maxOf(columnCount, parts.size)
            val (article, de) = splitGermanNoun(parts.getOrNull(mapping.german).orEmpty(), allowExplicitPhrase = true)
            val fa = parts.getOrNull(mapping.persian)?.trim().orEmpty()
            when {
                de.isBlank() || fa.isBlank() -> invalid.add(index + 1)
                de in words -> duplicates.add(index + 1)
                else -> words[de] = Word(
                    de = de, fa = fa, article = article,
                    exampleDe = parts.getOrNull(mapping.example)?.trim()?.takeIf { it.isNotBlank() },
                ).also { sourceRows.add(line) }
            }
        }
        return WordImportPreview(words.values.toList(), invalid, duplicates, sourceRows, columnCount.coerceAtMost(ImportColumns.MAX_COLUMNS))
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
            if (tabSeparated && result.size == ImportColumns.MAX_COLUMNS) return result
            if (!tabSeparated && result.size == 3) return null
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
