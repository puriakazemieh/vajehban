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

        val german = GermanLinguistics.normalizeSearchQuery(trimmed)
        val persian = persianKey(trimmed)
        if (german.isBlank() || persian.isBlank()) return emptyList()
        val ranks = Array(6) { mutableListOf<DictionarySearchHit>() }
        for (row in rows) {
            if (filter != null && !row.hit.entry.cefrLevel.equals(filter, true)) continue
            when {
                row.hit.entry.lemma.equals(trimmed, true) -> ranks[0].add(row.hit)
                persian in row.persian -> ranks[1].add(row.hit)
                row.german == german -> ranks[2].add(row.hit)
                row.german.startsWith(german) -> ranks[3].add(row.hit)
                row.german.contains(german) || row.persian.any { it.contains(persian) } -> ranks[5].add(row.hit)
                else -> row.forms.firstOrNull { (form, _) -> form.startsWith(german) }
                    ?.let { ranks[4].add(it.second) }
            }
        }
        return ranks.flatMap { it }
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
        GermanLinguistics.normalizePersian(text).filterNot { it == '\u200C' || it.isWhitespace() }
}
