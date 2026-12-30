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
import kotlin.test.Test
import kotlin.test.assertEquals

class LeitnerUseCasesTest {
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
