package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.Mistake
import com.kazemieh.vajehban.common.model.MistakeCategory
import com.kazemieh.vajehban.common.model.ReviewDirection
import com.kazemieh.vajehban.common.model.ReviewLog
import com.kazemieh.vajehban.common.model.ReviewRating
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.model.WordWithCard
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.domain.repository.MistakeRepository
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import com.kazemieh.vajehban.domain.repository.WordRepository
import com.kazemieh.vajehban.leitner.FiveBoxLeitnerScheduler
import com.kazemieh.vajehban.leitner.LeitnerScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transformLatest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.dsl.module

data class LeitnerBoxSummary(
    val boxCounts: Map<Int, Int>,
    val dueCounts: Map<Int, Int>,
    val totalWords: Int,
    val totalDue: Int,
    val box5Count: Int,
)

data class TimedLeitnerCards(
    val cards: List<WordWithCard>,
    val summary: LeitnerBoxSummary,
    val date: LocalDate,
)

/**
 * Observe a single database subscription. A replacement snapshot cancels the
 * previous alarm. Recheck the wall clock after sleep or a clock/zone change.
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
fun LeitnerRepository.observeTimedCards(nowMillis: () -> Long): Flow<TimedLeitnerCards> =
    observeAllCards().transformLatest { cards ->
        val counts = (1..5).associateWith { box -> cards.count { it.card.box == box } }
        var previousDue: Long? = null
        var nextDue: Long? = null
        var lastDate: LocalDate? = null
        while (true) {
            val now = nowMillis()
            val date = Instant.fromEpochMilliseconds(now).toLocalDateTime(TimeZone.currentSystemDefault()).date
            if (date != lastDate || previousDue?.let { now < it } == true || nextDue?.let { now >= it } == true) {
                previousDue = null
                nextDue = null
                val dues = (1..5).associateWith { 0 }.toMutableMap()
                for ((_, card) in cards) {
                    val due = card.dueAtMillis
                    if (due <= now) {
                        previousDue = maxOf(previousDue ?: due, due)
                        if (card.box in dues) dues[card.box] = dues.getValue(card.box) + 1
                    } else {
                        nextDue = minOf(nextDue ?: due, due)
                    }
                }
                val summary = LeitnerBoxSummary(counts, dues, cards.size, dues.values.sum(), counts.getValue(5))
                emit(TimedLeitnerCards(cards, summary, date))
                lastDate = date
            }
            // Cap long waits for platform timer limits and manual clock changes.
            val minute = 60_000L
            val nextMinute = minute - now.mod(minute)
            val remaining = nextDue?.let { it - now }?.takeIf { it > 0 } ?: nextMinute
            delay(minOf(nextMinute, remaining))
        }
    }.distinctUntilChanged()

class ObserveLeitnerBoxesUseCase(
    private val leitnerRepository: LeitnerRepository,
) {
    operator fun invoke(nowMillisProvider: () -> Long): Flow<LeitnerBoxSummary> =
        leitnerRepository.observeTimedCards(nowMillisProvider).map { it.summary }.distinctUntilChanged()
}

class BuildTodayReviewQueueUseCase(
    private val leitnerRepository: LeitnerRepository,
) {
    suspend operator fun invoke(
        nowMillis: Long,
        boxNum: Int? = null,
        nightModeLimit: Int? = null,
        tagFilter: String? = null,
    ): List<WordWithCard> {
        val all = leitnerRepository.observeAllCards().first()
        val tagFiltered = if (tagFilter.isNullOrBlank()) all else all.filter { tagFilter in it.word.tags }
        val filtered = when {
            boxNum != null -> tagFiltered.filter { it.card.box == boxNum }
            nightModeLimit != null -> tagFiltered
                .sortedWith(compareByDescending<WordWithCard> { it.card.lapses }.thenBy { it.card.box }.thenBy { it.card.dueAtMillis })
                .take(nightModeLimit)
            else -> {
                val due = tagFiltered.filter { it.card.dueAtMillis <= nowMillis }
                if (due.isNotEmpty()) due else tagFiltered.sortedBy { it.card.box }.take(10)
            }
        }
        return filtered
    }
}

class GradeLeitnerCardUseCase(
    private val leitnerRepository: LeitnerRepository,
    private val mistakeRepository: MistakeRepository,
    private val statsRepository: StatsRepository,
    private val schedulerProvider: () -> LeitnerScheduler,
) {
    fun preview(card: LeitnerCardSnapshot) = schedulerProvider().previewIntervals(card)


    suspend operator fun invoke(
        item: WordWithCard,
        rating: ReviewRating,
        direction: ReviewDirection,
        nowMillis: Long,
        todayDate: String,
    ): LeitnerCardSnapshot {
        val scheduler = schedulerProvider()
        val updated = scheduler.onAnswer(item.card, rating, nowMillis)
        val isCorrect = rating != ReviewRating.AGAIN
        leitnerRepository.withReviewTransaction { currentGam, currentStreak ->
            leitnerRepository.saveCard(updated)
            leitnerRepository.logReview(
                ReviewLog(
                    wordId = item.word.id,
                    source = "leitner",
                    direction = direction,
                    rating = rating,
                    isCorrect = isCorrect,
                    reviewedAt = nowMillis,
                    fromBox = item.card.box,
                    toBox = updated.box,
                )
            )
            if (!isCorrect) {
                mistakeRepository.recordMistake(
                    Mistake(
                        wordId = item.word.id,
                        de = item.word.de,
                        fa = item.word.fa,
                        category = MistakeCategory.MEANING,
                        correctAnswer = item.word.fa,
                        lastMistakeAt = nowMillis,
                    )
                )
            } else {
                mistakeRepository.recordCorrectAttempt(item.word.de, nowMillis)
            }
            val xpGain = if (isCorrect) 5 else 1
            val coinGain = if (isCorrect) 2 else 0
            statsRepository.recordDailyProgress(
                date = todayDate,
                xpDelta = xpGain,
                reviewDelta = 1,
                correctDelta = if (isCorrect) 1 else 0,
                coinsDelta = coinGain,
            )
            statsRepository.saveGamification(
                currentGam.copy(
                    coins = currentGam.coins + coinGain,
                    dailyXp = currentGam.dailyXp + xpGain,
                    weeklyXp = currentGam.weeklyXp + xpGain,
                )
            )
            val updatedStreak = StreakCalculator.recordActivity(currentStreak, todayDate)
            if (updatedStreak != currentStreak) {
                statsRepository.saveStreak(updatedStreak)
            }
        }
        return updated
    }
}

class AddWordToDestinationUseCase(
    private val wordRepository: WordRepository,
    private val leitnerRepository: LeitnerRepository,
    private val wordBagRepository: WordBagRepository,
) {
    suspend fun addAll(words: List<Word>, toBag: Boolean, nowMillis: Long) {
        wordRepository.withWordTransaction {
            words.forEach { word -> saveToDestination(word, toBag, nowMillis) }
        }
    }

    suspend operator fun invoke(
        word: Word,
        toBag: Boolean,
        nowMillis: Long,
    ): Long {
        var wordId = 0L
        wordRepository.withWordTransaction {
            wordId = saveToDestination(word, toBag, nowMillis)
        }
        return wordId
    }

    private suspend fun saveToDestination(word: Word, toBag: Boolean, nowMillis: Long): Long {
        val sense = word.sourceRef?.takeIf { it.startsWith("dict-sense:") }
        val existing = wordRepository.findForDestination(word.de, sense)
        val wordId = existing?.id ?: wordRepository.saveWord(
            word.copy(createdAt = nowMillis, updatedAt = nowMillis)
        )
        check(wordId > 0L)
        if (toBag) {
            wordBagRepository.addToBag(wordId, nowMillis)
        } else if (leitnerRepository.getCard(wordId) == null) {
            leitnerRepository.saveCard(LeitnerCardSnapshot(wordId = wordId, box = 1, dueAtMillis = nowMillis))
        }
        return wordId
    }
}

data class WordDestinations(val inBag: Boolean, val inLeitner: Boolean, val savedExamples: Set<String>)

class ObserveWordDestinationsUseCase(
    private val leitner: LeitnerRepository,
    private val bag: WordBagRepository,
) {
    // Match SQLite LOWER in Word.selectByGerman, which folds ASCII letters only.
    private fun key(text: String) = buildString(text.length) {
        for (letter in text) append(if (letter in 'A'..'Z') letter.lowercaseChar() else letter)
    }

    operator fun invoke(lemma: String, examples: List<String>, senseRef: String? = null): Flow<WordDestinations> {
        val word = key(lemma)
        fun matches(item: Word) = key(item.de) == word &&
            item.sourceRef?.takeIf { it.startsWith("dict-sense:") } == senseRef
        val sentences = examples.groupBy(::key)
        return combine(leitner.observeAllCards(), bag.observeBagWords()) { cards, items ->
            var inLeitner = false
            val saved = mutableSetOf<String>()
            for (card in cards) {
                val de = key(card.word.de)
                if (matches(card.word)) inLeitner = true
                sentences[de]?.let { saved.addAll(it) }
            }
            WordDestinations(items.any { matches(it.word) }, inLeitner, saved)
        }.distinctUntilChanged()
    }
}

class LeitnerUseCaseGroup(
    val observeBoxes: ObserveLeitnerBoxesUseCase,
    val buildTodayQueue: BuildTodayReviewQueueUseCase,
    val gradeCard: GradeLeitnerCardUseCase,
    val addWord: AddWordToDestinationUseCase,
    val dailyWord: DailyWordUseCase,
    val observeDestinations: ObserveWordDestinationsUseCase,
    val previewImport: PreviewWordImportUseCase = PreviewWordImportUseCase(),
)

val domainModule = module {
    single { LoadStudyPack(get()) }
    single<LeitnerScheduler> { FiveBoxLeitnerScheduler() }
    single { ObserveLeitnerBoxesUseCase(get()) }
    single { BuildTodayReviewQueueUseCase(get()) }
    single { GradeLeitnerCardUseCase(get(), get(), get(), { get<LeitnerScheduler>() }) }
    single { AddNoteCardUseCase(get(), get()) }
    single { AddWordToDestinationUseCase(get(), get(), get()) }
    single { DailyWordUseCase(get()) }
    single { ObserveWordDestinationsUseCase(get(), get()) }
    single { LeitnerUseCaseGroup(get(), get(), get(), get(), get(), get()) }
}

class AddNoteCardUseCase(
    private val notes: com.kazemieh.vajehban.domain.repository.NoteRepository,
    private val addWord: AddWordToDestinationUseCase,
) {
    suspend fun saveReadingWord(noteId: Long, word: Word, nowMillis: Long) {
        require(noteId > 0)
        notes.createNoteCard(noteId, link = true, nowMillis = nowMillis) {
            addWord(word.copy(sourceRef = "note:$noteId"), toBag = true, nowMillis = nowMillis)
        }
    }

    suspend operator fun invoke(
        note: com.kazemieh.vajehban.common.model.UserNote,
        de: String, fa: String, toBag: Boolean, link: Boolean, nowMillis: Long,
    ) = notes.createNoteCard(note.id, link, nowMillis) {
        val word = Word(
            de = de, fa = fa,
            tags = if (link) listOf("یادداشت", note.title) else emptyList(),
            sourceRef = if (link) "note:${note.id}" else null,
        )
        addWord(word, toBag, nowMillis)
    }
}
