package com.kazemieh.vajehban.linguistics

class OfflineDictionaryIndex(entries: List<DictEntryModel>) {
    private data class SearchRow(
        val hit: DictionarySearchHit,
        val german: String,
        val persian: List<String>,
        val forms: List<Pair<String, DictionarySearchHit>>,
    )

    private val byId = entries.associateBy { it.id }
    private val exact = entries.groupBy { it.lemma.lowercase() }
    private val entriesInOrder = entries.map { entry ->
        SearchRow(
            hit = DictionarySearchHit(entry),
            german = GermanLinguistics.foldGermanUmlauts(entry.lemma),
            persian = entry.meaningsFa.map(::persianKey),
            forms = entry.inflections.map { (form, tag) ->
                GermanLinguistics.foldGermanUmlauts(form) to DictionarySearchHit(entry, "$form ($tag)")
            },
        )
    }
    private val rows = entriesInOrder.sortedBy { it.hit.entry.freqRank ?: Int.MAX_VALUE }
    private val folded = entriesInOrder.groupBy { it.german }
    private val forms = entriesInOrder.flatMap { it.forms }.groupBy({ it.first }, { it.second })
    private val browse = rows.map { it.hit }

    operator fun get(id: Long): DictEntryModel? = byId[id]

    fun search(query: String, cefrFilter: String? = null): List<DictionarySearchHit> {
        val trimmed = query.trim()
        val filter = cefrFilter?.takeUnless { it.isBlank() || it == "همه" }
        if (trimmed.isEmpty()) {
            return if (filter == null) browse else browse.filter { it.entry.cefrLevel.equals(filter, true) }
        }

        val article = trimmed.substringBefore(' ').lowercase()
            .takeIf { it in articles && trimmed.substringAfter(' ', "").isNotBlank() }
        val word = if (article == null) trimmed else trimmed.substringAfter(' ').trimStart()
        val german = GermanLinguistics.normalizeSearchQuery(word)
        val persian = persianKey(trimmed)
        if (german.isBlank() || persian.isBlank()) return emptyList()
        val ranks = Array(6) { mutableListOf<DictionarySearchHit>() }
        for (row in rows) {
            if (filter != null && !row.hit.entry.cefrLevel.equals(filter, true)) continue
            if (article != null && row.hit.entry.article != article &&
                !row.hit.entry.lemma.equals(trimmed, true)
            ) continue
            when {
                row.hit.entry.lemma.equals(word, true) ||
                    row.hit.entry.lemma.equals(trimmed, true) -> ranks[0].add(row.hit)
                persian in row.persian -> ranks[1].add(row.hit)
                row.german == german -> ranks[2].add(row.hit)
                row.german.startsWith(german) -> ranks[3].add(row.hit)
                row.german.contains(german) || row.persian.any { it.contains(persian) } -> ranks[5].add(row.hit)
                else -> row.forms.firstOrNull { (form, _) -> form.startsWith(german) }
                    ?.let { ranks[4].add(it.second) }
            }
        }
        val hits = ranks.flatMap { it }
        return if (hits.isEmpty()) spellingSuggestions(german, article, filter) else hits
    }

    private fun spellingSuggestions(german: String, article: String?, level: String?): List<DictionarySearchHit> {
        if (german.length < 5 || german.any { it !in 'a'..'z' }) return emptyList()

        return rows.asSequence()
            .filter { article == null || it.hit.entry.article == article }
            .filter { level == null || it.hit.entry.cefrLevel.equals(level, true) }
            .filter { oneEditApart(german, it.german) }
            .take(12)
            .map { it.hit.copy(isSpellingSuggestion = true) }
            .toList()
    }

    fun lookupCandidates(token: String): List<DictionarySearchHit> {
        val clean = token.trim().trim('.', ',', '!', '?', ';', ':', '"', '«', '»', '(', ')')
        if (clean.isEmpty()) return emptyList()
        exact[clean.lowercase()]?.let { return it.map(::DictionarySearchHit) }
        val key = GermanLinguistics.foldGermanUmlauts(clean)
        return folded[key]?.map { it.hit } ?: forms[key].orEmpty().distinctBy { it.entry.id }
    }

    fun lookupExactOrInflected(token: String): DictionarySearchHit? = lookupCandidates(token).singleOrNull()

    fun relatedTo(entry: DictEntryModel): List<DictEntryModel> =
        (entry.relatedLemmas + entry.synonyms + entry.antonyms)
            .mapNotNull { lookupExactOrInflected(it)?.entry }
            .filterNot { it.id == entry.id }
            .distinctBy { it.id }
            .take(3)

    private fun persianKey(text: String): String =
        GermanLinguistics.normalizePersian(text).replace('ۀ', 'ه')
            .filterNot { it == '\u200C' || it == '\u0654' || it.isWhitespace() }
}

private val articles = setOf("der", "die", "das")

private fun oneEditApart(query: String, lemma: String): Boolean {
    if (query == lemma || kotlin.math.abs(query.length - lemma.length) > 1) return false
    val shorter = if (query.length <= lemma.length) query else lemma
    val longer = if (query.length <= lemma.length) lemma else query
    val first = shorter.indices.firstOrNull { shorter[it] != longer[it] } ?: shorter.length
    if (shorter.length != longer.length) {
        return (first until shorter.length).all { shorter[it] == longer[it + 1] }
    }
    if ((first + 1 until shorter.length).all { shorter[it] == longer[it] }) return true
    return first + 1 < shorter.length &&
        shorter[first] == longer[first + 1] && shorter[first + 1] == longer[first] &&
        (first + 2 until shorter.length).all { shorter[it] == longer[it] }
}
