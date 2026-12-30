package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

/** Stable across changes in review order for a given local day and vocabulary. */
internal fun selectDailyWord(words: List<Word>, date: LocalDate): Word? {
    val available = words.filter { it.deletedAt == null && it.de.isNotBlank() && it.fa.isNotBlank() }
        .sortedBy { it.id }
    if (available.isEmpty()) return null
    return available[date.toEpochDays().mod(available.size)]
}

class DailyWordUseCase(private val repository: LeitnerRepository) {
    operator fun invoke(words: List<Word>): Word? = selectDailyWord(words, activityDate())
    suspend operator fun invoke(): Word? = invoke(repository.observeAllCards().first().map { it.word })
}
