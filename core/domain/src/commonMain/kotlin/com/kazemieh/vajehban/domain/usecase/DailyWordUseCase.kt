package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

/** Stable across changes in review order for a given local day and vocabulary. */
internal fun selectDailyWord(words: List<Word>, date: LocalDate): Word? {
    val available = words.filter { it.deletedAt == null && it.de.isNotBlank() && it.fa.isNotBlank() }
        .sortedBy { it.id }
    if (available.isEmpty()) return null
    return available[date.toEpochDays().mod(available.size)]
}

// A new learner can practise before adding the first card. Dictionary IDs
// belong to a separate namespace and must never be used as user word IDs.
private val starterWords by lazy {
    OfflineDictionaryEngine.entries.sortedBy { it.id }.mapNotNull { entry ->
        val example = entry.examples.firstOrNull() ?: return@mapNotNull null
        val meaning = entry.meaningsFa.firstOrNull { it.isNotBlank() } ?: return@mapNotNull null
        Word(
            de = entry.lemma, fa = meaning, article = entry.article, plural = entry.plural,
            ipa = entry.ipa, exampleDe = example.de, exampleFa = example.fa,
            sourceRef = "dictionary:${entry.id}",
        )
    }
}

internal fun wordForToday(words: List<Word>, date: LocalDate): Word? =
    selectDailyWord(words, date) ?: selectDailyWord(starterWords, date)

class DailyWordUseCase(private val repository: LeitnerRepository) {
    operator fun invoke(words: List<Word>): Word? = wordForToday(words, activityDate())
    suspend operator fun invoke(): Word? = invoke(repository.observeAllCards().first().map { it.word })
}
