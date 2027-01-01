package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.common.model.WalletChange
import com.kazemieh.vajehban.common.model.WalletResult
import com.kazemieh.vajehban.common.model.BagWordItem
import com.kazemieh.vajehban.common.model.DailyStats
import com.kazemieh.vajehban.common.model.GamificationProfile
import com.kazemieh.vajehban.common.model.KnownLexeme
import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.LexemeStatus
import com.kazemieh.vajehban.common.model.Mistake
import com.kazemieh.vajehban.common.model.ReviewDirection
import com.kazemieh.vajehban.common.model.ReviewLog
import com.kazemieh.vajehban.common.model.ReviewRating
import com.kazemieh.vajehban.common.model.SkillProfile
import com.kazemieh.vajehban.common.model.StreakInfo
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.model.WordWithCard
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.domain.repository.MistakeRepository
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import com.kazemieh.vajehban.domain.repository.WordRepository
import com.kazemieh.vajehban.domain.usecase.AddWordToDestinationUseCase
import com.kazemieh.vajehban.domain.usecase.BuildTodayReviewQueueUseCase
import com.kazemieh.vajehban.domain.usecase.GradeLeitnerCardUseCase
import com.kazemieh.vajehban.domain.usecase.ObserveLeitnerBoxesUseCase
import com.kazemieh.vajehban.leitner.FiveBoxLeitnerScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.launch
import com.kazemieh.vajehban.domain.usecase.observeTimedCards
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class LeitnerUseCasesTest {
    @Test
    fun localDayChangesEvenWhenNoCardIsScheduled() = runTest {
        val tomorrow = LocalDate(2026, 12, 31)
        val midnight = tomorrow.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
        val dates = fakeLeitnerRepo.observeTimedCards { midnight - 250 + testScheduler.currentTime }
            .take(2).map { it.date }.toList()
        assertEquals(listOf(LocalDate(2026, 12, 30), tomorrow), dates)
        assertEquals(250L, testScheduler.currentTime)
    }

    @Test
    fun dueCountChangesAtDeadlineWithoutDatabaseWrites() = runTest {
        wordsFlow.value = listOf(Word(id = 1, de = "See", fa = "دریاچه"), Word(id = 2, de = "Tag", fa = "روز"))
        cardsFlow.value = mapOf(
            1L to LeitnerCardSnapshot(1, box = 2, dueAtMillis = 1100),
            2L to LeitnerCardSnapshot(2, box = 5, dueAtMillis = 1100),
        )
        val states = ObserveLeitnerBoxesUseCase(fakeLeitnerRepo).invoke { testScheduler.currentTime }.take(2).toList()
        assertEquals(1100L, testScheduler.currentTime)
        assertEquals(listOf(0, 2), states.map { it.totalDue })
        assertEquals(1, states.last().dueCounts[2])
        assertEquals(1, states.last().dueCounts[5])
    }

    @Test
    fun replacingCardCancelsOldDeadlineAndClockRollbackRecomputesDue() = runTest {
        wordsFlow.value = listOf(Word(id = 1, de = "See", fa = "دریاچه"))
        cardsFlow.value = mapOf(1L to LeitnerCardSnapshot(1, dueAtMillis = 500))
        var offset = 0L
        val counts = mutableListOf<Int>()
        backgroundScope.launch {
            ObserveLeitnerBoxesUseCase(fakeLeitnerRepo).invoke { testScheduler.currentTime + offset }
                .collect { counts += it.totalDue }
        }
        runCurrent()
        fakeLeitnerRepo.saveCard(LeitnerCardSnapshot(1, dueAtMillis = 900))
        advanceTimeBy(899)
        runCurrent()
        assertEquals(listOf(0), counts)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf(0, 1), counts)
        offset = -60_000L
        advanceTimeBy(59_100)
        runCurrent()
        assertEquals(listOf(0, 1, 0), counts)
    }

    private val wordsFlow = MutableStateFlow<List<Word>>(emptyList())
    private val cardsFlow = MutableStateFlow<Map<Long, LeitnerCardSnapshot>>(emptyMap())
    private val bagFlow = MutableStateFlow<List<BagWordItem>>(emptyList())
    private val mistakesFlow = MutableStateFlow<List<Mistake>>(emptyList())
    private val gamFlow = MutableStateFlow(GamificationProfile(coins = 100, dailyXp = 0, weeklyXp = 0))

    private val fakeWordRepo = object : WordRepository {
        override suspend fun withWordTransaction(write: suspend () -> Unit) = write()
        private var nextId = 1L
        override fun observeActiveWords() = wordsFlow
        override suspend fun getWordById(id: Long) = wordsFlow.value.firstOrNull { it.id == id }
        override suspend fun findByGerman(de: String) = wordsFlow.value.firstOrNull { it.de.equals(de, true) }
        override suspend fun findForDestination(de: String, senseRef: String?) = wordsFlow.value.firstOrNull {
            it.de.equals(de, true) && it.sourceRef?.takeIf { ref -> ref.startsWith("dict-sense:") } == senseRef
        }
        override suspend fun saveWord(word: Word): Long {
            val id = if (word.id > 0) word.id else nextId++
            wordsFlow.value = wordsFlow.value.filterNot { it.id == id } + word.copy(id = id)
            return id
        }
        override suspend fun deleteWord(id: Long, nowMillis: Long) {
            wordsFlow.value = wordsFlow.value.filterNot { it.id == id }
        }
    }

    private val fakeLeitnerRepo = object : LeitnerRepository {
        override suspend fun withReviewTransaction(write: suspend (GamificationProfile, StreakInfo) -> Unit) = write(gamFlow.value, StreakInfo())
        val logs = mutableListOf<ReviewLog>()
        override fun observeAllCards(): Flow<List<WordWithCard>> = cardsFlow.map { map ->
            map.values.mapNotNull { c -> wordsFlow.value.firstOrNull { it.id == c.wordId }?.let { WordWithCard(it, c) } }
        }
        override suspend fun getCard(wordId: Long) = cardsFlow.value[wordId]
        override suspend fun saveCard(card: LeitnerCardSnapshot) {
            cardsFlow.value = cardsFlow.value + (card.wordId to card)
        }
        override suspend fun logReview(log: ReviewLog) { logs += log }
        override suspend fun getRecentLogs(limit: Int) = logs.takeLast(limit)
        override fun observeAccuracyPercent() = MutableStateFlow(100)
    }

    private val fakeBagRepo = object : WordBagRepository {
        override fun observeBagWords() = bagFlow
        override suspend fun addToBag(wordId: Long, addedAt: Long) {
            val w = fakeWordRepo.getWordById(wordId) ?: return
            bagFlow.value = bagFlow.value + BagWordItem(w, addedAt)
        }
        override suspend fun removeFromBag(wordId: Long) { bagFlow.value = bagFlow.value.filterNot { it.word.id == wordId } }
        override suspend fun setMastered(wordId: Long, mastered: Boolean) {}
        override suspend fun moveAllToLeitner(nowMillis: Long) = 0
    }

    private val fakeMistakeRepo = object : MistakeRepository {
        override fun observeActiveMistakes() = mistakesFlow
        override suspend fun recordMistake(mistake: Mistake) { mistakesFlow.value = mistakesFlow.value + mistake }
        override suspend fun recordCorrectAttempt(de: String, nowMillis: Long) {}
    }

    private val fakeStatsRepo = object : StatsRepository {
        override fun observeRecentDailyStats(limit: Int) = MutableStateFlow<List<DailyStats>>(emptyList())
        override suspend fun recordDailyProgress(date: String, xpDelta: Int, reviewDelta: Int, correctDelta: Int, coinsDelta: Int) {}
        override fun observeStreak() = MutableStateFlow(StreakInfo())
        override suspend fun saveStreak(streak: StreakInfo) {}
        override suspend fun bestDailyRun(date: String): Int = 0
        override suspend fun claimedRewards(date: String): Set<WalletItem> = emptySet()
        override suspend fun applyWalletChange(change: WalletChange) = error("Unexpected wallet operation")
        override fun observeGamification() = gamFlow
        override suspend fun saveGamification(profile: GamificationProfile) { gamFlow.value = profile }
        override fun observeSkillProfile() = MutableStateFlow(SkillProfile())
        override suspend fun saveSkillProfile(profile: SkillProfile) {}
        override fun observeKnownLexemes() = MutableStateFlow<Map<String, LexemeStatus>>(emptyMap())
        override suspend fun setLexemeStatus(lexeme: KnownLexeme) {}
    }

    @Test
    fun dictionarySensesDoNotMergeWithPersonalCards() = runTest {
        val save = AddWordToDestinationUseCase(fakeWordRepo, fakeLeitnerRepo, fakeBagRepo)
        val personal = Word(de = "Bank", fa = "یادداشت من")
        val bank = personal.copy(fa = "بانک", sourceRef = "dict-sense:10001")
        val bench = personal.copy(fa = "نیمکت", sourceRef = "dict-sense:10002")
        val old = save(personal, false, 1)
        val first = save(bank, false, 2)
        val second = save(bench, false, 3)
        assertEquals(3, setOf(old, first, second).size)
        assertEquals(first, save(bank, true, 4))
        assertEquals(old, save(personal, true, 5))
        assertEquals("یادداشت من", fakeWordRepo.getWordById(old)?.fa)
        assertEquals(3, cardsFlow.value.size)
    }

    @Test
    fun addBuildQueueAndGradeFlowWorksEndToEnd() = runTest {
        val now = 1_700_000_000_000L
        val addWord = AddWordToDestinationUseCase(fakeWordRepo, fakeLeitnerRepo, fakeBagRepo)
        val observeBoxes = ObserveLeitnerBoxesUseCase(fakeLeitnerRepo)
        val buildQueue = BuildTodayReviewQueueUseCase(fakeLeitnerRepo)
        val grade = GradeLeitnerCardUseCase(fakeLeitnerRepo, fakeMistakeRepo, fakeStatsRepo) { FiveBoxLeitnerScheduler() }

        addWord(Word(de = "Sonne", fa = "خورشید", article = "die"), toBag = false, nowMillis = now)
        val summary = observeBoxes { now }.first()
        assertEquals(1, summary.totalWords)
        assertEquals(1, summary.totalDue)

        val queue = buildQueue(now)
        assertEquals(1, queue.size)

        val updated = grade(queue.first(), ReviewRating.GOOD, ReviewDirection.DE_TO_FA, now, "2026-12-28")
        assertEquals(2, updated.box)
        assertEquals(102, gamFlow.value.coins)
        assertEquals(5, gamFlow.value.dailyXp)

        val failed = grade(queue.first().copy(card = updated), ReviewRating.AGAIN, ReviewDirection.FA_TO_DE, now, "2026-12-28")
        assertEquals(1, failed.box)
        assertEquals(1, mistakesFlow.value.size)
    }
}
