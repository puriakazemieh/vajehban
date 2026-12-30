package com.kazemieh.vajehban.feature.exam.ui

import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.common.model.WalletChange
import com.kazemieh.vajehban.common.model.WalletResult
import com.kazemieh.vajehban.common.model.BagWordItem
import com.kazemieh.vajehban.common.model.DailyStats
import com.kazemieh.vajehban.common.model.GamificationProfile
import com.kazemieh.vajehban.common.model.KnownLexeme
import com.kazemieh.vajehban.common.model.LexemeStatus
import com.kazemieh.vajehban.common.model.Mistake
import com.kazemieh.vajehban.common.model.SkillProfile
import com.kazemieh.vajehban.common.model.StreakInfo
import com.kazemieh.vajehban.domain.repository.MistakeRepository
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import com.kazemieh.vajehban.drill.ExamSkill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BagExamViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() { Dispatchers.setMain(dispatcher) }

    @AfterTest
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun examFlowsThroughAllEightQuestionsAndSetsIsDoneGateOnlyAtEnd() = runTest {
        val mistakes = mutableListOf<Mistake>()
        val bagRepo = object : WordBagRepository {
            override fun observeBagWords() = MutableStateFlow<List<BagWordItem>>(emptyList())
            override suspend fun addToBag(wordId: Long, addedAt: Long) {}
            override suspend fun removeFromBag(wordId: Long) {}
            override suspend fun setMastered(wordId: Long, mastered: Boolean) {}
            override suspend fun moveAllToLeitner(nowMillis: Long) = 0
        }
        val mistakeRepo = object : MistakeRepository {
            override fun observeActiveMistakes() = MutableStateFlow(mistakes.toList())
            override suspend fun recordMistake(mistake: Mistake) { mistakes += mistake }
            override suspend fun recordCorrectAttempt(de: String, nowMillis: Long) {}
        }
        var progressWrites = 0
        var failWrite = false
        val statsRepo = object : StatsRepository {
            val gam = MutableStateFlow(GamificationProfile())
            override fun observeRecentDailyStats(limit: Int) = MutableStateFlow<List<DailyStats>>(emptyList())
            override suspend fun recordDailyProgress(date: String, xpDelta: Int, reviewDelta: Int, correctDelta: Int, coinsDelta: Int) {
                progressWrites++
                check(!failWrite) { "Simulated stats write failure" }
            }
            override fun observeStreak() = MutableStateFlow(StreakInfo())
            override suspend fun saveStreak(streak: StreakInfo) {}
            override suspend fun bestDailyRun(date: String): Int = 0
            override suspend fun claimedRewards(date: String): Set<WalletItem> = emptySet()
            override suspend fun applyWalletChange(change: WalletChange) = error("Unexpected wallet operation")
            override fun observeGamification() = gam
            override suspend fun saveGamification(profile: GamificationProfile) { gam.value = profile }
            override fun observeSkillProfile() = MutableStateFlow(SkillProfile())
            override suspend fun saveSkillProfile(profile: SkillProfile) {}
            override fun observeKnownLexemes() = MutableStateFlow<Map<String, LexemeStatus>>(emptyMap())
            override suspend fun setLexemeStatus(lexeme: KnownLexeme) {}
        }

        val settings = com.russhwolf.settings.MapSettings()
        fun newProcess() = BagExamViewModel(
            bagRepo, mistakeRepo, statsRepo, com.kazemieh.vajehban.preferences.VajehbanPreferences(settings)
        )
        val vm = newProcess()
        vm.onIntent(BagExamIntent.Init)
        advanceUntilIdle()

        assertFalse(vm.state.value.isDone)
        assertEquals(8, vm.state.value.questions.size)

        repeat(8) { idx ->
            assertFalse(vm.state.value.isDone, "isDone must be false during question $idx")
            val q = vm.state.value.currentQuestion!!
            if (q.skill == ExamSkill.SPELLING) {
                vm.onIntent(BagExamIntent.SpellingChanged(q.expectedInput!!))
                vm.onIntent(BagExamIntent.CheckSpelling)
            } else {
                vm.onIntent(BagExamIntent.SelectOption(q.correctIndex))
                vm.onIntent(BagExamIntent.Next)
                assertEquals(idx, vm.state.value.currentIndex)
                assertFalse(vm.state.value.isAnswered)
                vm.onIntent(BagExamIntent.CheckOption)
                vm.onIntent(BagExamIntent.CheckOption)
            }
            val locked = vm.state.value
            vm.onIntent(BagExamIntent.SelectOption(0))
            vm.onIntent(BagExamIntent.SpellingChanged("changed"))
            assertEquals(locked, vm.state.value)
            vm.onIntent(BagExamIntent.Next)
            vm.onIntent(BagExamIntent.Next)
            advanceUntilIdle()
        }

        assertTrue(vm.state.value.isDone)
        assertEquals(8, vm.state.value.score)
        assertEquals(100, vm.state.value.scorePercent)
        assertEquals(1, progressWrites)
        assertEquals((0..7).toSet(), vm.state.value.correctIndices)
        assertTrue(vm.state.value.wrongAnswers.isEmpty())
        vm.onIntent(BagExamIntent.Retry)
        advanceUntilIdle()
        repeat(8) { index ->
            val question = vm.state.value.currentQuestion!!
            if (question.skill == ExamSkill.SPELLING) {
                vm.onIntent(BagExamIntent.SpellingChanged(question.expectedInput!!))
                vm.onIntent(BagExamIntent.CheckSpelling)
            } else {
                val choice = if (index == 0) (question.correctIndex + 1) % question.options.size else question.correctIndex
                vm.onIntent(BagExamIntent.SelectOption(choice))
                vm.onIntent(BagExamIntent.CheckOption)
            }
            vm.onIntent(BagExamIntent.Next)
        }
        advanceUntilIdle()
        assertEquals(2, progressWrites)
        val failed = vm.state.value.questions.first()
        assertEquals(setOf(0), vm.state.value.wrongAnswers.keys)
        vm.onIntent(BagExamIntent.ToggleReview)
        vm.onIntent(BagExamIntent.RepeatMistakes)
        assertEquals(listOf(failed), vm.state.value.questions)
        val restarted = newProcess()
        restarted.onIntent(BagExamIntent.Init)
        advanceUntilIdle()
        assertTrue(restarted.state.value.resumeAvailable)
        assertEquals(listOf(failed), restarted.state.value.questions)
        restarted.onIntent(BagExamIntent.ResumeCorrection)
        restarted.onIntent(BagExamIntent.SelectOption(failed.correctIndex))
        restarted.onIntent(BagExamIntent.CheckOption)
        advanceUntilIdle()
        val afterCheck = newProcess()
        afterCheck.onIntent(BagExamIntent.Init)
        advanceUntilIdle()
        assertTrue(afterCheck.state.value.resumeAvailable)
        afterCheck.onIntent(BagExamIntent.ResumeCorrection)
        assertTrue(afterCheck.state.value.isDone)
        assertEquals(1, afterCheck.state.value.score)
        assertEquals(0, afterCheck.state.value.pendingWrites)
        assertEquals(2, progressWrites)
        assertEquals(1, mistakes.size)
        val afterCompletion = newProcess()
        afterCompletion.onIntent(BagExamIntent.Init)
        advanceUntilIdle()
        assertFalse(afterCompletion.state.value.resumeAvailable)
        assertEquals(8, afterCompletion.state.value.questions.size)

        failWrite = true
        vm.onIntent(BagExamIntent.Retry)
        advanceUntilIdle()
        repeat(8) {
            val q = vm.state.value.currentQuestion!!
            if (q.skill == ExamSkill.SPELLING) {
                vm.onIntent(BagExamIntent.SpellingChanged(q.expectedInput!!))
                vm.onIntent(BagExamIntent.CheckSpelling)
            } else {
                vm.onIntent(BagExamIntent.SelectOption(q.correctIndex))
                vm.onIntent(BagExamIntent.CheckOption)
            }
            vm.onIntent(BagExamIntent.Next)
        }
        advanceUntilIdle()
        assertTrue(vm.state.value.isDone)
        assertTrue(vm.state.value.saveFailed)
        assertEquals(0, vm.state.value.pendingWrites)
        assertEquals(8, vm.state.value.score)
        vm.onIntent(BagExamIntent.Next)
        advanceUntilIdle()
        assertEquals(3, progressWrites)
    }
}
