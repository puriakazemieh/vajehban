package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.Word

data class WordImportPreview(
    val words: List<Word> = emptyList(),
    val invalidLines: List<Int> = emptyList(),
    val duplicateLines: List<Int> = emptyList(),
)

/** Pasted pairs only. Preserve commas within the translation and German noun case. */
class PreviewWordImportUseCase {
    operator fun invoke(text: String): WordImportPreview {
        val words = linkedMapOf<String, Word>()
        val invalid = mutableListOf<Int>()
        val duplicates = mutableListOf<Int>()
        text.lineSequence().forEachIndexed { index, raw ->
            val line = raw.removePrefix("\uFEFF").trim(' ', '\r')
            if (line.isBlank() || line.startsWith("#separator:") || line.startsWith("#html:") || line.startsWith("#columns:")) return@forEachIndexed
            val parts = if ('\t' in line) line.split('\t') else line.split(',', '،', limit = 2)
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
                )
            }
        }
        return WordImportPreview(words.values.toList(), invalid, duplicates)
    }
}
