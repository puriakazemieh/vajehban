package com.kazemieh.vajehban.feature.exam.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.Mistake
import com.kazemieh.vajehban.common.model.MistakeCategory
import com.kazemieh.vajehban.domain.repository.MistakeRepository
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import com.kazemieh.vajehban.drill.DrillEngine
import com.kazemieh.vajehban.drill.ExamQuestion
import com.kazemieh.vajehban.drill.ExamSkill
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class BagExamState(
    val isLoading: Boolean = true,
    val questions: List<ExamQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val spellingInput: String = "",
    val isAnswered: Boolean = false,
    val isLastCorrect: Boolean = false,
    val score: Int = 0,
    val correctIndices: Set<Int> = emptySet(),
    val isDone: Boolean = false,
    val showExplanation: Boolean = false,
) {
    val currentQuestion: ExamQuestion? get() = questions.getOrNull(currentIndex)
    val activeSkill: ExamSkill get() = currentQuestion?.skill ?: ExamSkill.TRANSLATION
    val progress: Float
        get() = if (questions.isEmpty()) 0f else (currentIndex + if (isAnswered) 1 else 0).toFloat() / questions.size.toFloat()
    val scorePercent: Int
        get() = if (questions.isEmpty()) 0 else ((score * 100.0) / questions.size).toInt()
}

sealed interface BagExamIntent {
    data object Init : BagExamIntent
    data class SelectOption(val index: Int) : BagExamIntent
    data class SpellingChanged(val value: String) : BagExamIntent
    data object CheckSpelling : BagExamIntent
    data object PlayAudio : BagExamIntent
    data object ToggleExplanation : BagExamIntent
    data object Next : BagExamIntent
    data object Retry : BagExamIntent
    data object Close : BagExamIntent
}

sealed interface BagExamEffect {
    data class PlayTts(val text: String) : BagExamEffect
    data object NavigateBack : BagExamEffect
}

class BagExamViewModel(
    private val wordBagRepository: WordBagRepository,
    private val mistakeRepository: MistakeRepository,
    private val statsRepository: StatsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(BagExamState())
    val state: StateFlow<BagExamState> = _state.asStateFlow()

    private val _effect = Channel<BagExamEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: BagExamIntent) {
        when (intent) {
            BagExamIntent.Init, BagExamIntent.Retry -> startExam()
            is BagExamIntent.SelectOption -> handleOptionSelect(intent.index)
            is BagExamIntent.SpellingChanged -> _state.update { if (it.isAnswered) it else it.copy(spellingInput = intent.value) }
            BagExamIntent.CheckSpelling -> handleCheckSpelling()
            BagExamIntent.PlayAudio -> {
                val audio = _state.value.currentQuestion?.audioText ?: _state.value.currentQuestion?.germanWord ?: return
                viewModelScope.launch { _effect.send(BagExamEffect.PlayTts(audio)) }
            }
            BagExamIntent.ToggleExplanation -> _state.update { it.copy(showExplanation = !it.showExplanation) }
            BagExamIntent.Next -> handleNext()
            BagExamIntent.Close -> viewModelScope.launch { _effect.send(BagExamEffect.NavigateBack) }
        }
    }

    private fun startExam() {
        viewModelScope.launch {
            val words = wordBagRepository.observeBagWords().first().map { it.word }
            val qs = DrillEngine.buildBagExam(words)
            _state.value = BagExamState(
                isLoading = false,
                questions = qs,
                currentIndex = 0,
                isDone = false,
            )
            qs.firstOrNull()?.audioText?.let { _effect.send(BagExamEffect.PlayTts(it)) }
        }
    }

    private fun handleOptionSelect(index: Int) {
        val s = _state.value
        if (s.isAnswered || s.isDone) return
        val q = s.currentQuestion ?: return
        if (index !in q.options.indices) return
        val correct = index == q.correctIndex
        _state.update {
            it.copy(
                selectedOptionIndex = index,
                isAnswered = true,
                isLastCorrect = correct,
                correctIndices = if (correct) it.correctIndices + it.currentIndex else it.correctIndices,
                score = it.score + if (correct) 1 else 0,
            )
        }
        recordResult(q, correct, q.options.getOrNull(index))
    }

    private fun handleCheckSpelling() {
        val s = _state.value
        if (s.isAnswered || s.isDone || s.spellingInput.isBlank()) return
        val q = s.currentQuestion ?: return
        val expected = q.expectedInput ?: q.germanWord
        val correct = DrillEngine.isSpellingCorrect(s.spellingInput, expected)
        _state.update {
            it.copy(
                isAnswered = true,
                isLastCorrect = correct,
                correctIndices = if (correct) it.correctIndices + it.currentIndex else it.correctIndices,
                score = it.score + if (correct) 1 else 0,
            )
        }
        recordResult(q, correct, s.spellingInput)
    }

    private fun recordResult(q: ExamQuestion, correct: Boolean, userAnswer: String?) {
        viewModelScope.launch {
            val now = Clock.System.now().toEpochMilliseconds()
            if (!correct) {
                val cat = when (q.skill) {
                    ExamSkill.GENDER -> MistakeCategory.GENDER
                    ExamSkill.SPELLING -> MistakeCategory.SPELLING
                    else -> MistakeCategory.MEANING
                }
                mistakeRepository.recordMistake(
                    Mistake(
                        de = q.germanWord,
                        fa = q.persianWord,
                        category = cat,
                        wrongAnswer = userAnswer,
                        correctAnswer = q.expectedInput ?: q.options.getOrNull(q.correctIndex),
                        lastMistakeAt = now,
                    )
                )
            } else {
                mistakeRepository.recordCorrectAttempt(q.germanWord, now)
            }
        }
    }

    private fun handleNext() {
        val s = _state.value
        if (!s.isAnswered || s.isDone) return
        val nextIdx = s.currentIndex + 1
        if (nextIdx >= s.questions.size) {
            _state.update { it.copy(isDone = true, showExplanation = false) }
            viewModelScope.launch {
                val xp = s.score * 5 + 10
                val coins = s.score * 2
                val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
                statsRepository.recordDailyProgress(today.toString(), xp, s.questions.size, s.score, coins)
                val gam = statsRepository.observeGamification().first()
                statsRepository.saveGamification(
                    gam.copy(
                        coins = gam.coins + coins,
                        dailyXp = gam.dailyXp + xp,
                        weeklyXp = gam.weeklyXp + xp,
                    )
                )
            }
        } else {
            val nextQ = s.questions[nextIdx]
            _state.update {
                it.copy(
                    currentIndex = nextIdx,
                    selectedOptionIndex = null,
                    spellingInput = "",
                    isAnswered = false,
                    isLastCorrect = false,
                    showExplanation = false,
                )
            }
            nextQ.audioText?.let { audio ->
                viewModelScope.launch { _effect.send(BagExamEffect.PlayTts(audio)) }
            }
        }
    }
}
