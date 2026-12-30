package com.kazemieh.vajehban.linguistics

private val nominalGroup = Regex(
    """(?:(?:mit|bei|nach|von|zu|aus|seit|durch|für|gegen|ohne|um|an|auf|hinter|in|neben|über|unter|vor|zwischen)\s+(?:dem|den|der|die|das|ein|eine|einen|einem|einer)|im|am|beim|vom|zum|zur|ins|ans)\s+([a-zäöüß][a-zäöüß-]*)""",
    RegexOption.IGNORE_CASE,
)

/** Recognize short phrases ending in a capitalized noun, without guessing gender or case. */
fun prepositionalGroups(text: String): List<String> =
    nominalGroup.findAll(text).filter { match ->
        match.groupValues[1].first().isUpperCase() &&
            text.getOrNull(match.range.first - 1)?.isLetterOrDigit() != true &&
            text.getOrNull(match.range.last + 1)?.isLetterOrDigit() != true
    }.map { it.value }.distinct().take(8).toList()
