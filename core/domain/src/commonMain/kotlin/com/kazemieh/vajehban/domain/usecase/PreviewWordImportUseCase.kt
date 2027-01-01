package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.MAX_TEXT_IMPORT_BYTES
import com.kazemieh.vajehban.common.model.Word
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray

/** Selecting an occupied field swaps it. Bound the menu size for untrusted input. */
data class ImportColumns(val german: Int = 0, val persian: Int = 1, val example: Int = 2) {
    companion object { const val MAX_COLUMNS = 512 }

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
    val isWordBackup: Boolean = false,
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

/** Previews delimited vocabulary or the existing JSON word-only backup. */
class PreviewWordImportUseCase {
    operator fun invoke(text: String, mapping: ImportColumns = ImportColumns()): WordImportPreview {
        val content = text.removePrefix("\uFEFF")
        if (content.trimStart().startsWith("[")) return wordBackup(content)
        var columnCount = 0
        val words = linkedMapOf<String, Word>()
        val sourceRows = mutableListOf<String>()
        val invalid = mutableListOf<Int>()
        val duplicates = mutableListOf<Int>()
        records(content).flatMap { (index, raw) ->
            if ('\n' in raw && columns(raw.trim(' ', '\r')) == null)
                raw.lineSequence().mapIndexed { offset, part -> index + offset to part }
            else sequenceOf(index to raw)
        }.forEach { (index, raw) ->
            val line = raw.trim(' ', '\r')
            if (line.isBlank() || line.startsWith("#")) return@forEach
            val parts = columns(line)
            if (parts == null) {
                invalid.add(index)
                return@forEach
            }
            columnCount = maxOf(columnCount, parts.size)
            val (article, de) = splitGermanNoun(parts.getOrNull(mapping.german).orEmpty(), allowExplicitPhrase = true)
            val fa = parts.getOrNull(mapping.persian)?.trim().orEmpty()
            when {
                de.isBlank() || fa.isBlank() -> invalid.add(index)
                de in words -> duplicates.add(index)
                else -> words[de] = Word(
                    de = de, fa = fa, article = article,
                    exampleDe = parts.getOrNull(mapping.example)?.trim()?.takeIf { it.isNotBlank() },
                ).also { sourceRows.add(line) }
            }
        }
        return WordImportPreview(words.values.toList(), invalid, duplicates, sourceRows, columnCount.coerceAtMost(ImportColumns.MAX_COLUMNS))
    }

    private fun wordBackup(text: String): WordImportPreview {
        if (text.length > MAX_TEXT_IMPORT_BYTES || text.encodeToByteArray().size > MAX_TEXT_IMPORT_BYTES)
            return WordImportPreview(isWordBackup = true, invalidLines = listOf(1))
        val items = runCatching { backupJson.parseToJsonElement(text) as JsonArray }.getOrNull()
            ?: return WordImportPreview(isWordBackup = true, invalidLines = listOf(1))
        val invalid = mutableListOf<Int>()
        val duplicates = mutableListOf<Int>()
        val words = linkedMapOf<Pair<String, String?>, Word>()
        items.forEachIndexed { index, item ->
            val word = runCatching { backupJson.decodeFromJsonElement(Word.serializer(), item) }.getOrNull()
            if (word == null || word.deletedAt != null || word.de.isBlank() || word.fa.isBlank()) {
                invalid += index + 1
            } else {
                val sense = word.sourceRef?.takeIf { it.matches(backupSense) }
                val restored = word.copy(id = 0, de = word.de.trim(), fa = word.fa.trim(),
                    audioUri = null, sourceRef = sense, createdAt = 0, updatedAt = 0)
                val key = restored.de.lowercase() to sense
                if (key in words) duplicates += index + 1 else words[key] = restored
            }
        }
        return WordImportPreview(words = words.values.toList(), invalidLines = invalid,
            duplicateLines = duplicates, isWordBackup = true)
    }

    private val backupJson = Json { ignoreUnknownKeys = true }
    private val backupSense = Regex("dict-sense:[0-9]{1,18}")

    private fun records(input: String): Sequence<Pair<Int, String>> = sequence {
        var start = 0
        var line = 1
        var firstLine = 1
        var quote = false
        var fieldStart = true
        var comment = false
        var index = 0
        while (index < input.length) {
            val char = input[index]
            when {
                char == '\n' -> {
                    line++
                    if (!quote) {
                        yield(firstLine to input.substring(start, index))
                        start = index + 1
                        firstLine = line
                        fieldStart = true
                        comment = false
                    }
                }
                comment -> Unit
                quote -> if (char == '"') {
                    if (input.getOrNull(index + 1) == '"') index++ else quote = false
                }
                char == '#' && fieldStart && input.substring(start, index).all { it == ' ' } -> comment = true
                char == '"' && fieldStart -> { quote = true; fieldStart = false }
                char == '\t' || char == ',' || char == '،' -> fieldStart = true
                char != ' ' -> fieldStart = false
            }
            index++
        }
        if (start < input.length) yield(firstLine to input.substring(start))
    }

    private val quotedColumn = Regex("[,،] *\"")

    // Keep a bare comma in the translation for older two-column exports.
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
            if (tabSeparated && result.size == ImportColumns.MAX_COLUMNS) return null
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
