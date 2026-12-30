package com.kazemieh.vajehban.feature.library.ui

private val readingWhitespace = Regex("[\\s\u00a0\u202f]+")

internal fun String.readingTokens() = splitToSequence(readingWhitespace).filter(String::isNotEmpty)

// Preserve punctuation in the displayed paragraph, but index the lexical form.
internal fun String.readingTerm() = trim { !it.isLetterOrDigit() }.takeIf { it.any(Char::isLetter) }

internal fun ReadingStoryUi.wordCount() = paragraphs.sumOf { (de, _) ->
    de.readingTokens().count { it.readingTerm() != null }
}
