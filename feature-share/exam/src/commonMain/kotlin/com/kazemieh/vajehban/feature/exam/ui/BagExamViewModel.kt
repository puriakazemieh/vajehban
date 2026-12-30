package com.kazemieh.vajehban.feature.exam.ui

import com.kazemieh.vajehban.preferences.AnswerCount
import com.kazemieh.vajehban.preferences.BagTask
import com.kazemieh.vajehban.preferences.VajehbanPreferences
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
    val learner: String = "",
    val resumeAvailable: Boolean = false,
    val reviewing: Boolean = false,
    val correctionRound: Boolean = false,
    val spellingHints: Map<Int, List<com.kazemieh.vajehban.drill.SpellingHint>> = emptyMap(),
    val wrongAnswers: Map<Int, String> = emptyMap(),
    val loadFailed: Boolean = false,
    val saveFailed: Boolean = false,
    val pendingWrites: Int = 0,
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
    data object CheckOption : BagExamIntent
    data object ToggleReview : BagExamIntent
    data object RepeatMistakes : BagExamIntent
    data object ResumeCorrection : BagExamIntent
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
    private val preferences: VajehbanPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(BagExamState())
    val state: StateFlow<BagExamState> = _state.asStateFlow()

    private val _effect = Channel<BagExamEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: BagExamIntent) {
        when (intent) {
            BagExamIntent.Init -> startExam(restore = true)
            BagExamIntent.Retry -> startExam(restore = state.value.loadFailed)
            BagExamIntent.ResumeCorrection -> {
                val current = state.value
                if (!current.resumeAvailable) return
                _state.value = current.copy(resumeAvailable = false)
                if (current.isDone) clearCorrection()
                else current.currentQuestion?.audioText?.let { _effect.trySend(BagExamEffect.PlayTts(it)) }
            }
            is BagExamIntent.SelectOption -> _state.update { current ->
                if (current.isAnswered || current.isDone || intent.index !in current.currentQuestion?.options.orEmpty().indices)
                    current else current.copy(selectedOptionIndex = intent.index)
            }
            BagExamIntent.CheckOption -> _state.value.selectedOptionIndex?.let(::handleOptionSelect)
            BagExamIntent.ToggleReview -> _state.update {
                if (it.isDone && it.wrongAnswers.isNotEmpty()) it.copy(reviewing = !it.reviewing) else it
            }
            BagExamIntent.RepeatMistakes -> {
                val result = state.value
                if (!result.reviewing || result.pendingWrites > 0) return
                val missed = result.questions.filterIndexed { index, _ -> index in result.wrongAnswers }
                if (missed.isEmpty()) return
                positions = positions.filterIndexed { index, _ -> index in result.wrongAnswers }
                _state.value = BagExamState(isLoading = false, questions = missed, correctionRound = true, learner = result.learner)
                saveCorrection()
                missed.first().audioText?.let { _effect.trySend(BagExamEffect.PlayTts(it)) }
            }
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

    private var loading: kotlinx.coroutines.Job? = null
    private var session = 0L

    private var seed = 0L
    private var poolVersion = 0
    private var positions = emptyList<Int>()

    private fun clearCorrection() {
        try {
            preferences.correctionCheckpoint = null
        } catch (_: Exception) {
            _state.update { it.copy(saveFailed = true) }
        }
    }

    private fun saveCorrection() {
        val current = state.value
        if (!current.correctionRound || current.isDone || current.resumeAvailable) return
        try {
            preferences.correctionCheckpoint = CorrectionCheckpoint(
                seed, poolVersion, positions, current.currentIndex + (if (current.isAnswered) 1 else 0),
                current.correctIndices.toList(), current.saveFailed || current.pendingWrites > 0,
                Clock.System.now().toEpochMilliseconds(),
            ).encode()
        } catch (_: Exception) {
            _state.update { it.copy(saveFailed = true) }
        }
    }

    private fun startExam(restore: Boolean) {
        loading?.cancel()
        session++
        _state.value = BagExamState()
        loading = viewModelScope.launch {
            try {
                val words = wordBagRepository.observeBagWords().first().map { it.word }
                val raw = preferences.correctionCheckpoint
                val draft = if (restore) CorrectionCheckpoint.decode(raw) else null
                seed = draft?.seed ?: kotlin.random.Random.nextLong()
                val pool = DrillEngine.buildBagExam(words, kotlin.random.Random(seed))
                poolVersion = CorrectionCheckpoint.version(pool)
                val restored = draft?.restore(pool, Clock.System.now().toEpochMilliseconds())
                if (restored != null) {
                    positions = draft.positions
                    _state.value = restored.copy(learner = preferences.snapshot.value.userName)
                    return@launch
                }
                positions = pool.indices.toList()
                _state.value = BagExamState(isLoading = false, questions = pool, loadFailed = pool.isEmpty(),
                    learner = preferences.snapshot.value.userName)
                if (raw != null) clearCorrection()
                pool.firstOrNull()?.audioText?.let { _effect.send(BagExamEffect.PlayTts(it)) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.value = BagExamState(isLoading = false, loadFailed = true)
            }
        }
    }

    private fun persist(write: suspend () -> Unit) {
        val expectedSession = session
        _state.update { it.copy(pendingWrites = it.pendingWrites + 1) }
        saveCorrection()
        viewModelScope.launch {
            try {
                write()
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (session == expectedSession) _state.update { it.copy(saveFailed = true) }
            } finally {
                if (session == expectedSession) {
                    _state.update { it.copy(pendingWrites = it.pendingWrites - 1) }
                    saveCorrection()
                }
            }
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
                wrongAnswers = if (correct) it.wrongAnswers else it.wrongAnswers + (it.currentIndex to q.options[index]),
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
        if (q.skill != ExamSkill.SPELLING) return
        val expected = q.expectedInput ?: q.germanWord
        val correct = DrillEngine.isSpellingCorrect(s.spellingInput, expected)
        val hints = com.kazemieh.vajehban.drill.spellingCorrections(s.spellingInput, expected)
        _state.update {
            it.copy(
                spellingHints = if (hints.isEmpty()) it.spellingHints else it.spellingHints + (it.currentIndex to hints),
                wrongAnswers = if (correct) it.wrongAnswers else it.wrongAnswers + (it.currentIndex to s.spellingInput),
                isAnswered = true,
                isLastCorrect = correct,
                correctIndices = if (correct) it.correctIndices + it.currentIndex else it.correctIndices,
                score = it.score + if (correct) 1 else 0,
            )
        }
        recordResult(q, correct, s.spellingInput)
    }

    private fun recordResult(q: ExamQuestion, correct: Boolean, userAnswer: String?) {
        persist {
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
            if (s.correctionRound) {
                clearCorrection()
                return
            }
            persist {
                val tasks = s.questions.indices.groupBy { index ->
                    when (s.questions[index].skill) {
                        ExamSkill.TRANSLATION -> BagTask.TRANSLATION
                        ExamSkill.SPELLING -> BagTask.SPELLING
                        ExamSkill.LISTENING -> BagTask.LISTENING
                        ExamSkill.GENDER -> BagTask.GENDER
                    }
                }
                preferences.saveBagResult(tasks.mapValues { (_, indices) ->
                    AnswerCount(indices.count { it in s.correctIndices }, indices.size)
                })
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
