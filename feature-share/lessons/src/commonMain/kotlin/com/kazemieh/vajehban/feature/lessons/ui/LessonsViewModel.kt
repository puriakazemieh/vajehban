package com.kazemieh.vajehban.feature.lessons.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

enum class LessonsTrackTab(val labelFa: String) {
    PATH("مسیر A1–B2"),
    ALPHABET("الفبا و آوا"),
    TEXTBOOKS("کتاب‌های مرجع"),
    EXAMS("آزمون‌های رسمی"),
}

data class LessonsState(
    val activeTab: LessonsTrackTab = LessonsTrackTab.PATH,
    val units: List<LearningUnitUi> = LessonsCatalog.initialUnits,
    val activeLesson: LessonNodeUi? = null,
    val showGrammarTip: Boolean = true,
    val stepIndex: Int = 0,
    val selectedOption: Int? = null,
    val stepAnswered: Boolean = false,
    val lessonScore: Int = 0,
    val lessonDone: Boolean = false,
    // Placement test
    val placementRunning: Boolean = false,
    val placementIdx: Int = 0,
    val placementScore: Int = 0,
    val placementResultLevel: String? = null,
    // Official exams
    val activeExamRunning: Boolean = false,
    val examIdx: Int = 0,
    val examSelected: Int? = null,
    val examAnswered: Boolean = false,
    val examScore: Int = 0,
    val examDone: Boolean = false,
) {
    val currentLesson: LessonNodeUi?
        get() = activeLesson ?: units.firstNotNullOfOrNull { unit ->
            unit.lessons.firstOrNull { it.status == LessonStatus.CURRENT }
        }
}

sealed interface LessonsIntent {
    data class SelectTrack(val tab: LessonsTrackTab) : LessonsIntent
    data class OpenLesson(val lesson: LessonNodeUi) : LessonsIntent
    data object DismissGrammarTip : LessonsIntent
    data class AnswerLessonStep(val index: Int) : LessonsIntent
    data object NextLessonStep : LessonsIntent
    data object CloseLesson : LessonsIntent
    data class AddLessonVocabToLeitner(val lesson: LessonNodeUi) : LessonsIntent
    data class AddChapterToBag(val chapter: TextbookChapterUi) : LessonsIntent
    data object StartPlacement : LessonsIntent
    data class AnswerPlacement(val index: Int) : LessonsIntent
    data object ClosePlacement : LessonsIntent
    data object StartOfficialExam : LessonsIntent
    data class AnswerOfficialExam(val index: Int) : LessonsIntent
    data object NextOfficialExam : LessonsIntent
    data object CloseOfficialExam : LessonsIntent
    data class Speak(val text: String) : LessonsIntent
}

sealed interface LessonsEffect {
    data class PlayTts(val text: String) : LessonsEffect
    data class ShowToast(val message: String) : LessonsEffect
}

class LessonsViewModel(
    private val leitnerUseCases: LeitnerUseCaseGroup,
    private val statsRepository: StatsRepository,
    private val preferences: VajehbanPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(LessonsState())
    val state: StateFlow<LessonsState> = _state.asStateFlow()

    private val _effect = Channel<LessonsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: LessonsIntent) {
        when (intent) {
            is LessonsIntent.SelectTrack -> _state.update { it.copy(activeTab = intent.tab) }
            is LessonsIntent.OpenLesson -> {
                if (intent.lesson.status == LessonStatus.LOCKED) {
                    viewModelScope.launch { _effect.send(LessonsEffect.ShowToast("ابتدا درس قبلی یا تعیین سطح را کامل کن 🔒")) }
                } else {
                    _state.update {
                        it.copy(
                            activeLesson = intent.lesson,
                            showGrammarTip = true,
                            stepIndex = 0,
                            selectedOption = null,
                            stepAnswered = false,
                            lessonScore = 0,
                            lessonDone = false,
                        )
                    }
                }
            }
            LessonsIntent.DismissGrammarTip -> _state.update { it.copy(showGrammarTip = false) }
            is LessonsIntent.AnswerLessonStep -> answerLesson(intent.index)
            LessonsIntent.NextLessonStep -> nextLessonStep()
            LessonsIntent.CloseLesson -> _state.update { it.copy(activeLesson = null) }
            is LessonsIntent.AddLessonVocabToLeitner -> saveVocab(intent.lesson.vocabToSave, false, "واژگان درس به جعبه لایتنر اضافه شد")
            is LessonsIntent.AddChapterToBag -> saveVocab(intent.chapter.words, true, "واژگان «${intent.chapter.bookTitle}» به کیف لغت اضافه شد")
            LessonsIntent.StartPlacement -> _state.update { it.copy(placementRunning = true, placementIdx = 0, placementScore = 0, placementResultLevel = null) }
            is LessonsIntent.AnswerPlacement -> handlePlacement(intent.index)
            LessonsIntent.ClosePlacement -> _state.update { it.copy(placementRunning = false) }
            LessonsIntent.StartOfficialExam -> _state.update { it.copy(activeExamRunning = true, examIdx = 0, examSelected = null, examAnswered = false, examScore = 0, examDone = false) }
            is LessonsIntent.AnswerOfficialExam -> handleOfficialExamAnswer(intent.index)
            LessonsIntent.NextOfficialExam -> handleOfficialExamNext()
            LessonsIntent.CloseOfficialExam -> _state.update { it.copy(activeExamRunning = false) }
            is LessonsIntent.Speak -> viewModelScope.launch { _effect.send(LessonsEffect.PlayTts(intent.text)) }
        }
    }

    private fun answerLesson(index: Int) {
        val s = _state.value
        val lesson = s.activeLesson ?: return
        if (s.stepAnswered) return
        val step = lesson.steps.getOrNull(s.stepIndex) ?: return
        val ok = index == step.correctIndex
        _state.update { it.copy(selectedOption = index, stepAnswered = true, lessonScore = it.lessonScore + if (ok) 1 else 0) }
    }

    private fun nextLessonStep() {
        val s = _state.value
        val lesson = s.activeLesson ?: return
        val next = s.stepIndex + 1
        if (next >= lesson.steps.size) {
            unlockNextLesson(lesson.id)
            _state.update { it.copy(lessonDone = true) }
            awardXp(20)
        } else {
            _state.update { it.copy(stepIndex = next, selectedOption = null, stepAnswered = false) }
        }
    }

    private fun unlockNextLesson(completedId: Long) {
        val flatIds = _state.value.units.flatMap { it.lessons.map { l -> l.id } }
        val idx = flatIds.indexOf(completedId)
        val nextId = flatIds.getOrNull(idx + 1)
        _state.update { s ->
            s.copy(
                units = s.units.map { u ->
                    u.copy(
                        lessons = u.lessons.map { l ->
                            when {
                                l.id == completedId -> l.copy(status = LessonStatus.DONE)
                                l.id == nextId && l.status == LessonStatus.LOCKED -> l.copy(status = LessonStatus.CURRENT)
                                else -> l
                            }
                        }
                    )
                }
            )
        }
    }

    private fun handlePlacement(index: Int) {
        val s = _state.value
        val q = LessonsCatalog.placementQuestions.getOrNull(s.placementIdx) ?: return
        val nextScore = s.placementScore + if (index == q.correctIndex) 1 else 0
        val nextIdx = s.placementIdx + 1
        if (nextIdx >= LessonsCatalog.placementQuestions.size) {
            val level = when (nextScore) {
                0, 1 -> "A1"
                2 -> "A2"
                3 -> "B1"
                else -> "B2"
            }
            preferences.update { it.copy(userLevel = level) }
            _state.update { cur ->
                cur.copy(
                    placementScore = nextScore,
                    placementResultLevel = level,
                    units = cur.units.map { u ->
                        u.copy(lessons = u.lessons.map { l ->
                            if (l.status == LessonStatus.LOCKED && nextScore >= 2) l.copy(status = LessonStatus.CURRENT) else l
                        })
                    },
                )
            }
            viewModelScope.launch { _effect.send(LessonsEffect.ShowToast("سطح پیشنهادی تو: $level")) }
        } else {
            _state.update { it.copy(placementIdx = nextIdx, placementScore = nextScore) }
        }
    }

    private fun handleOfficialExamAnswer(index: Int) {
        val s = _state.value
        if (s.examAnswered) return
        val q = LessonsCatalog.officialExams.getOrNull(s.examIdx) ?: return
        val ok = index == q.correctIndex
        _state.update { it.copy(examSelected = index, examAnswered = true, examScore = it.examScore + if (ok) 1 else 0) }
    }

    private fun handleOfficialExamNext() {
        val s = _state.value
        val next = s.examIdx + 1
        if (next >= LessonsCatalog.officialExams.size) {
            _state.update { it.copy(examDone = true) }
            awardXp(s.examScore * 10)
        } else {
            _state.update { it.copy(examIdx = next, examSelected = null, examAnswered = false) }
        }
    }

    private fun saveVocab(words: List<Triple<String, String, String?>>, toBag: Boolean, msg: String) {
        viewModelScope.launch {
            val now = Clock.System.now().toEpochMilliseconds()
            words.forEach { (de, fa, art) ->
                leitnerUseCases.addWord(Word(de = de, fa = fa, article = art, tags = listOf("آموزش")), toBag = toBag, nowMillis = now)
            }
            _effect.send(LessonsEffect.ShowToast("$msg (${words.size.toFa()} لغت)"))
        }
    }

    private fun awardXp(xp: Int) {
        viewModelScope.launch {
            statsRepository.recordDailyProgress(com.kazemieh.vajehban.domain.usecase.activityDate().toString(), xp, 1, 1, xp / 2)
            val gam = statsRepository.observeGamification().first()
            statsRepository.saveGamification(gam.copy(dailyXp = gam.dailyXp + xp, weeklyXp = gam.weeklyXp + xp, coins = gam.coins + xp / 2))
        }
    }
}
