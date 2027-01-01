package com.kazemieh.vajehban.feature.lessons.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import com.kazemieh.vajehban.preferences.AnswerCount
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

enum class LessonsTrackTab(val labelFa: String) {
    PATH("مسیر A1–B2"),
    ALPHABET("الفبا و آوا"),
    TEXTBOOKS("کتاب‌های مرجع"),
    EXAMS("آزمون‌های رسمی"),
}

enum class StudyGoal(val drills: List<String>) {
    Migration(listOf("situations", "numbers", "listeningCard", "sentenceBuild", "pronun", "dictation", "mistakes")),
    Degree(listOf("cloze", "families", "cases", "dictation", "collocations", "listenArrange", "mistakes")),
    Work(listOf("collocations", "sentenceBuild", "pronun", "numbers", "cases", "dictation", "mistakes")),
    Travel(listOf("listeningCard", "numbers", "pronun", "memory", "match", "sentenceBuild", "mistakes")),
}

enum class ChapterMode { Overview, Study, Quiz, Result }

internal fun placementSession(random: kotlin.random.Random = kotlin.random.Random.Default): List<LessonStepUi> {
    val slots = (0..3).shuffled(random)
    val template = List(skillOrder.size) { index ->
        val q = placementBank[index]
        val slot = slots[index % slots.size]
        val options = q.options.filterIndexed { i, _ -> i != q.correctIndex }.toMutableList().apply { add(slot, q.options[q.correctIndex]) }
        q.copy(correctIndex = slot, options = options)
    }
    return nextPlacement(template, emptyList(), random)
}

internal fun planDay(date: kotlinx.datetime.LocalDate) = (date.dayOfWeek.ordinal + 2) % 7

internal fun planDate(today: LocalDate, index: Int): String =
    today.minus(planDay(today), DateTimeUnit.DAY).plus(index, DateTimeUnit.DAY).toString()

data class LessonsState(
    val vocabSaving: Boolean = false,
    val chapterSaveError: String? = null,
    val onlySaved: Boolean = false,
    val expandedSyllabusLevel: String? = null,
    val pathLevel: String? = null,
    val saved: Set<Long> = emptySet(),
    val studyGoal: StudyGoal? = null,
    val choosingGoal: Boolean = false,
    val showingPlan: Boolean = false,
    val expandedTaskHistories: Set<Int> = emptySet(),
    val planHistory: Map<Int, Map<String, String>> = emptyMap(),
    val chapter: TextbookChapterUi? = null,
    val chapterMode: ChapterMode = ChapterMode.Overview,
    val chapterIndex: Int = 0,
    val chapterProgress: Map<String, Int> = emptyMap(),
    val pendingChoice: String? = null,
    val chapterChoice: String? = null,
    val chapterScore: Int = 0,
    val quizOrder: List<Int> = emptyList(),
    val companionMode: Boolean = false,
    val companionGuide: Boolean = false,
    val lastChapterId: String? = null,
    val bookQuery: String = "",
    val bookLevel: String? = null,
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
    val showSyllabus: Boolean = false,
    val soundGroup: Int = 0,
    val soundIndex: Int = 0,
    val placementIntro: Boolean = false,
    val examTimed: Boolean = false,
    val examSeconds: Int = 0,
    val examIntro: Boolean = false,
    val examPool: List<OfficialExamItemUi> = LessonsCatalog.officialExams,
    val examFeedback: Boolean = true,
    val shortReadingForm: ShortReadingForm? = null,
    val advancedPracticeLevel: String? = null,
    val examFlags: Set<String> = emptySet(),
    val examErrors: Set<String> = emptySet(),
    val placementPool: List<LessonStepUi> = emptyList(),
    val placementChoice: Int? = null,
    val placementResults: List<Boolean> = emptyList(),
    val goalDraft: StudyGoal? = null,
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

internal fun LessonsState.expireExamAt(elapsedSeconds: Int, limitSeconds: Int): LessonsState {
    if (!activeExamRunning || examIntro || examDone || !examTimed || elapsedSeconds < limitSeconds) return this
    val unanswered = examPool.drop(examIdx + if (examAnswered) 1 else 0)
    return copy(examSeconds = limitSeconds, examDone = true, examErrors = examErrors + unanswered.map { it.id })
}

internal fun LessonsState.reviewPool() = examPool.filter { it.id in examFlags || it.id in examErrors }

sealed interface LessonsIntent {
    data object RetryExamReview : LessonsIntent
    data class SelectPathLevel(val level: String?) : LessonsIntent
    data object ToggleSaved : LessonsIntent
    data object SaveCurrent : LessonsIntent
    data object ChooseGoal : LessonsIntent
    data class PickGoal(val goal: StudyGoal) : LessonsIntent
    data object ShowPlan : LessonsIntent
    data object ClosePlan : LessonsIntent
    data class StartDay(val index: Int) : LessonsIntent
    data class ToggleTaskHistory(val index: Int) : LessonsIntent
    data class SetTaskCompleted(val index: Int, val completed: Boolean) : LessonsIntent
    data class FindBook(val query: String) : LessonsIntent
    data class FilterBook(val level: String?) : LessonsIntent
    data class OpenChapter(val chapter: TextbookChapterUi) : LessonsIntent
    data object ChapterBack : LessonsIntent
    data object StudyChapter : LessonsIntent
    data object QuizChapter : LessonsIntent
    data object CheckChapter : LessonsIntent
    data class AnswerChapter(val choice: String) : LessonsIntent
    data object NextChapterWord : LessonsIntent
    data object SaveChapterWord : LessonsIntent
    data object CompanionBooks : LessonsIntent
    data object ToggleBookGuide : LessonsIntent
    data class SelectTrack(val tab: LessonsTrackTab) : LessonsIntent
    data class OpenLesson(val lesson: LessonNodeUi) : LessonsIntent
    data object DismissGrammarTip : LessonsIntent
    data class AnswerLessonStep(val index: Int) : LessonsIntent
    data object NextLessonStep : LessonsIntent
    data object CloseLesson : LessonsIntent
    data class AddLessonVocabToLeitner(val lesson: LessonNodeUi) : LessonsIntent
    data class AddChapterToBag(val chapter: TextbookChapterUi) : LessonsIntent
    data object ShowSyllabus : LessonsIntent
    data class ToggleSyllabusLevel(val level: String) : LessonsIntent
    data class PickSoundGroup(val index: Int) : LessonsIntent
    data class PickSound(val index: Int) : LessonsIntent
    data object StartAlphabet : LessonsIntent
    data object StartPlacement : LessonsIntent
    data object BeginPlacement : LessonsIntent
    data class ConfigureExam(val name: String?) : LessonsIntent
    data class ConfigureShortReading(val formId: String) : LessonsIntent
    data class ConfigureAdvancedPractice(val level: String) : LessonsIntent
    data class ExamLevel(val level: String) : LessonsIntent
    data object ToggleTimer : LessonsIntent
    data class PracticeSound(val sample: String) : LessonsIntent
    data object ToggleFeedback : LessonsIntent
    data object FlagQuestion : LessonsIntent
    data class SelectPlacement(val index: Int) : LessonsIntent
    data object CheckPlacement : LessonsIntent
    data object PlacementPlan : LessonsIntent
    data object ConfirmGoal : LessonsIntent
    data object ClosePlacement : LessonsIntent
    data object StartOfficialExam : LessonsIntent
    data class AnswerOfficialExam(val index: Int) : LessonsIntent
    data object NextOfficialExam : LessonsIntent
    data object CloseOfficialExam : LessonsIntent
    data class Speak(val text: String) : LessonsIntent
}

sealed interface LessonsEffect {
    data object SaveFailed : LessonsEffect
    data class Drill(val id: String) : LessonsEffect
    data class PlayTts(val text: String) : LessonsEffect
    data class RecordSound(val sample: String) : LessonsEffect
    data class ShowToast(val message: String) : LessonsEffect
}

class LessonsViewModel(
    private val leitnerUseCases: LeitnerUseCaseGroup,
    private val statsRepository: StatsRepository,
    private val preferences: VajehbanPreferences,
    loadStudyPack: com.kazemieh.vajehban.domain.usecase.LoadStudyPack,
) : ViewModel() {

    private fun workshops(pack: com.kazemieh.vajehban.common.model.StudyPack) = pack.units.map { unit ->
        LearningUnitUi(unit.id, unit.level, unit.title, unit.subtitle, unit.lessons.mapIndexed { index, lesson ->
            LessonNodeUi(
                lesson.id, lesson.title, lesson.level, lesson.grammarTipFa,
                if (index == 0) LessonStatus.CURRENT else LessonStatus.LOCKED,
                lesson.vocabToSave, lesson.steps.map { question ->
                    LessonStepUi(
                        question.prompt, question.subtitle, question.options, question.correctIndex,
                        question.tipFa, question.audioDe, PlacementSkill.valueOf(question.skill.name),
                    )
                },
            )
        }, unit.resources)
    }

    private fun restoredUnits(workshops: List<LearningUnitUi>): List<LearningUnitUi> {
        val completed = preferences.completedLessons()
        val placement = preferences.passedPlacement
        var previousDone = false
        return (LessonsCatalog.initialUnits + workshops).map { unit ->
            unit.copy(lessons = unit.lessons.map { lesson ->
                val status = when {
                    lesson.id in completed -> LessonStatus.DONE
                    lesson.status == LessonStatus.LOCKED && (previousDone || placement) -> LessonStatus.CURRENT
                    else -> lesson.status
                }
                previousDone = lesson.id in completed
                lesson.copy(status = status)
            })
        }
    }

    private val _state = MutableStateFlow(LessonsState(
        units = restoredUnits(workshops(loadStudyPack())),
        saved = preferences.savedLessonIds(),
        studyGoal = StudyGoal.entries.find { it.name == preferences.learningGoal },
    ))
    val state: StateFlow<LessonsState> = _state.asStateFlow()

    private val _effect = Channel<LessonsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            loadStudyPack.observe().collect { pack ->
                val units = restoredUnits(workshops(pack))
                _state.update { it.copy(units = units) }
            }
        }
    }

    private fun planHistory(goal: StudyGoal?): Map<Int, Map<String, String>> =
        goal?.drills?.mapIndexed { index, drill -> index to preferences.planCompletions(goal.name, index, drill) }
            ?.toMap().orEmpty()

    fun onIntent(intent: LessonsIntent) {
        when (intent) {
            is LessonsIntent.SelectPathLevel -> _state.update { state ->
                if (intent.level == null || state.units.any { it.level == intent.level }) state.copy(pathLevel = intent.level) else state
            }
            LessonsIntent.ToggleSaved -> _state.update { it.copy(onlySaved = !it.onlySaved, activeTab = LessonsTrackTab.PATH, companionMode = false) }
            LessonsIntent.SaveCurrent -> _state.value.activeLesson?.let { lesson ->
                val saved = preferences.toggleSavedLesson(lesson.id)
                _state.update { it.copy(saved = saved) }
            }
            LessonsIntent.ChooseGoal, LessonsIntent.PlacementPlan -> _state.update {
                it.copy(choosingGoal = true, goalDraft = it.studyGoal ?: StudyGoal.Migration, placementRunning = false)
            }
            is LessonsIntent.PickGoal -> _state.update { it.copy(goalDraft = intent.goal) }
            LessonsIntent.ConfirmGoal -> {
                val goal = state.value.goalDraft ?: return
                preferences.learningGoal = goal.name
                _state.update { it.copy(studyGoal = goal, choosingGoal = false, showingPlan = true, planHistory = planHistory(goal)) }
            }
            LessonsIntent.ShowPlan -> _state.update {
                it.copy(showingPlan = it.studyGoal != null, choosingGoal = it.studyGoal == null,
                    goalDraft = it.studyGoal ?: StudyGoal.Migration, planHistory = planHistory(it.studyGoal))
            }
            LessonsIntent.ClosePlan -> _state.update {
                if (it.choosingGoal) it.copy(choosingGoal = false) else it.copy(showingPlan = false)
            }
            is LessonsIntent.StartDay -> state.value.studyGoal?.drills?.getOrNull(intent.index)?.let {
                _effect.trySend(LessonsEffect.Drill(it))
            } ?: Unit
            is LessonsIntent.ToggleTaskHistory -> _state.update {
                val selected = it.expandedTaskHistories
                it.copy(expandedTaskHistories = if (intent.index in selected) selected - intent.index else selected + intent.index)
            }
            is LessonsIntent.SetTaskCompleted -> {
                val goal = state.value.studyGoal ?: return
                val drill = goal.drills.getOrNull(intent.index) ?: return
                val today = com.kazemieh.vajehban.domain.usecase.activityDate()
                preferences.setPlanCompletion(goal.name, intent.index, drill, planDate(today, intent.index),
                    today.toString().takeIf { intent.completed })
                _state.update { it.copy(planHistory = planHistory(goal)) }
            }
            is LessonsIntent.FindBook -> _state.update { it.copy(bookQuery = intent.query) }
            is LessonsIntent.FilterBook -> _state.update { it.copy(bookLevel = intent.level) }
            is LessonsIntent.OpenChapter -> {
                if (intent.chapter.words.isEmpty()) return
                preferences.lastChapterId = intent.chapter.id
                _state.update { it.copy(lastChapterId = intent.chapter.id) }
                val progress = LessonsCatalog.textbooks.filter { it.bookTitle == intent.chapter.bookTitle }
                    .associate { it.id to preferences.chapterProgress(it.id).coerceAtMost(it.words.size) }
                _state.update { it.copy(chapter = intent.chapter, chapterSaveError = null, chapterProgress = progress, chapterMode = ChapterMode.Overview,
                    chapterIndex = 0, chapterChoice = null, pendingChoice = null, chapterScore = 0) }
            }
            LessonsIntent.ChapterBack -> _state.update {
                if (it.chapterMode == ChapterMode.Overview) it.copy(chapter = null)
                else it.copy(chapterMode = ChapterMode.Overview, chapterChoice = null, pendingChoice = null)
            }
            LessonsIntent.StudyChapter -> {
                val chapter = state.value.chapter ?: return
                val index = preferences.chapterIndex(chapter.id).coerceAtMost(chapter.words.lastIndex)
                _state.update { it.copy(chapterMode = ChapterMode.Study, chapterIndex = index) }
            }
            LessonsIntent.QuizChapter -> _state.update { it.copy(
                chapterMode = ChapterMode.Quiz, quizOrder = it.chapter?.quizIndices().orEmpty(), chapterIndex = 0, chapterChoice = null, pendingChoice = null, chapterScore = 0) }
            is LessonsIntent.AnswerChapter -> _state.update { it.chooseChapterAnswer(intent.choice) }
            LessonsIntent.CheckChapter -> _state.update { it.gradeChapterAnswer() }
            LessonsIntent.NextChapterWord -> {
                val s = state.value
                val chapter = s.chapter ?: return
                val quiz = s.chapterMode == ChapterMode.Quiz
                if (quiz && s.chapterChoice == null || !quiz && s.chapterMode != ChapterMode.Study) return
                val last = s.chapterIndex == s.chapterLength - 1
                val next = if (last) 0 else s.chapterIndex + 1
                if (!quiz) {
                    preferences.saveChapterIndex(chapter.id, next)
                    val learned = maxOf(s.chapterProgress[chapter.id] ?: 0, s.chapterIndex + 1)
                    preferences.saveChapterProgress(chapter.id, learned)
                    _state.update { it.copy(chapterProgress = it.chapterProgress + (chapter.id to learned)) }
                }
                _state.update { it.copy(chapterIndex = next, chapterChoice = null, pendingChoice = null, chapterMode = when {
                    !last -> s.chapterMode
                    quiz -> ChapterMode.Result
                    else -> ChapterMode.Overview
                }) }
            }
            LessonsIntent.SaveChapterWord -> {
                val s = state.value
                val word = s.chapter?.words?.getOrNull(s.chapterIndex) ?: return
                saveVocab(listOf(word), true, "به کیف لغت اضافه شد")
            }
            LessonsIntent.ToggleBookGuide -> _state.update { it.copy(companionGuide = !it.companionGuide) }
            LessonsIntent.CompanionBooks -> _state.update { it.copy(companionMode = true, companionGuide = false, activeTab = LessonsTrackTab.TEXTBOOKS, chapter = null,
                bookQuery = "", bookLevel = null, lastChapterId = preferences.lastChapterId) }
            is LessonsIntent.SelectTrack -> _state.update { it.copy(activeTab = intent.tab, companionMode = false, companionGuide = false, onlySaved = false) }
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
            LessonsIntent.ShowSyllabus -> _state.update { it.copy(showSyllabus = !it.showSyllabus, expandedSyllabusLevel = null) }
            is LessonsIntent.ToggleSyllabusLevel -> _state.update { state ->
                if (!state.showSyllabus || state.units.none { unit -> unit.lessons.any { it.level == intent.level } }) state
                else state.copy(expandedSyllabusLevel = intent.level.takeUnless { it == state.expandedSyllabusLevel })
            }
            is LessonsIntent.PickSoundGroup -> _state.update { it.copy(soundGroup = intent.index, soundIndex = 0) }
            is LessonsIntent.PickSound -> _state.update { it.copy(soundIndex = intent.index) }
            LessonsIntent.StartAlphabet -> _state.update {
                if (!it.placementIntro || !it.placementRunning) it else it.copy(
                    placementRunning = false, placementIntro = false,
                    activeTab = LessonsTrackTab.ALPHABET, companionMode = false, companionGuide = false, onlySaved = false,
                )
            }
            LessonsIntent.StartPlacement -> _state.update { it.copy(placementIntro = true, placementRunning = true, placementResultLevel = null) }
            LessonsIntent.BeginPlacement -> {
                val pool = placementSession()
                _state.update { it.copy(placementIntro = false, placementRunning = true, placementIdx = 0,
                    placementScore = 0, placementResultLevel = null, placementPool = pool,
                    placementChoice = null, placementResults = emptyList()) }
            }
            is LessonsIntent.SelectPlacement -> {
                val current = state.value
                if (!current.placementRunning || current.placementIntro || current.placementResultLevel != null) return
                val question = current.placementPool.getOrNull(current.placementIdx) ?: return
                val option = question.options.getOrNull(intent.index) ?: return
                if (_state.compareAndSet(current, current.copy(placementChoice = intent.index)) &&
                    preferences.snapshot.value.speakPlacementOptions) {
                    _effect.trySend(LessonsEffect.PlayTts(option))
                }
            }
            LessonsIntent.CheckPlacement -> state.value.placementChoice?.let { handlePlacement(it) } ?: Unit
            LessonsIntent.ClosePlacement -> _state.update { it.copy(placementRunning = false) }
            is LessonsIntent.PracticeSound -> _effect.trySend(LessonsEffect.RecordSound(intent.sample))
            is LessonsIntent.ConfigureExam -> {
                val pool = examQuestions(intent.name)
                if (pool.isNotEmpty()) _state.update { it.copy(activeExamRunning = true, examIntro = true,
                    examDone = false, examPool = pool, examIdx = 0, examErrors = emptySet(), examFlags = emptySet(),
                    shortReadingForm = null, advancedPracticeLevel = null) }
            }
            is LessonsIntent.ConfigureShortReading -> {
                val form = shortReadingForms.firstOrNull { it.id == intent.formId } ?: return
                timer?.cancel()
                _state.update { it.copy(activeExamRunning = true, examIntro = true, examDone = false,
                    examPool = form.items, examIdx = 0, examErrors = emptySet(), examFlags = emptySet(),
                    shortReadingForm = form, advancedPracticeLevel = null) }
            }
            is LessonsIntent.ConfigureAdvancedPractice -> {
                val pool = advancedPracticeSession(intent.level)
                if (pool.isEmpty()) return
                timer?.cancel()
                _state.update { it.copy(activeExamRunning = true, examIntro = true, examDone = false,
                    examPool = pool, examIdx = 0, examErrors = emptySet(), examFlags = emptySet(),
                    shortReadingForm = null, advancedPracticeLevel = intent.level) }
            }
            is LessonsIntent.ExamLevel -> _state.update { s ->
                val exam = s.examPool.firstOrNull()?.family ?: return@update s
                val pool = examQuestions(exam, intent.level)
                if (pool.isEmpty()) s else s.copy(examPool = pool)
            }
            LessonsIntent.ToggleTimer -> _state.update { it.copy(examTimed = !it.examTimed) }
            LessonsIntent.ToggleFeedback -> _state.update { it.copy(examFeedback = !it.examFeedback) }
            LessonsIntent.FlagQuestion -> _state.update { s ->
                if (!s.activeExamRunning || s.examIntro || s.examDone) return@update s
                val id = s.examPool.getOrNull(s.examIdx)?.id ?: return@update s
                s.copy(examFlags = if (id in s.examFlags) s.examFlags - id else s.examFlags + id)
            }
            LessonsIntent.RetryExamReview -> {
                val session = state.value
                if (!session.activeExamRunning || !session.examDone) return
                val review = session.reviewPool()
                if (review.isEmpty()) return
                _state.update { it.copy(examIntro = true, examDone = false, examPool = review,
                    examIdx = 0, examFlags = emptySet(), examErrors = emptySet()) }
                onIntent(LessonsIntent.StartOfficialExam)
            }
            LessonsIntent.StartOfficialExam -> {
                val current = state.value
                if (!current.examIntro || current.examPool.isEmpty()) return
                val timerStart = kotlin.time.TimeSource.Monotonic.markNow()
                val limit = current.examPool.practiceMinutes() * 60
                _state.update { it.copy(examIntro = false, activeExamRunning = true, examIdx = 0,
                    examSeconds = 0, examSelected = null, examAnswered = false, examScore = 0, examDone = false) }
                timer?.cancel()
                timer = viewModelScope.launch {
                    while (state.value.activeExamRunning && !state.value.examDone) {
                        val elapsed = timerStart.elapsedNow().inWholeSeconds.toInt()
                        val session = state.value
                        val expired = session.expireExamAt(elapsed, limit)
                        if (expired != session && _state.compareAndSet(session, expired)) {
                            if (session.examScore > 0) awardXp(session.examScore * 10)
                            break
                        }
                        _state.update { it.copy(examSeconds = elapsed) }
                        kotlinx.coroutines.delay(1000L)
                    }
                }
            }
            is LessonsIntent.AnswerOfficialExam -> handleOfficialExamAnswer(intent.index)
            LessonsIntent.NextOfficialExam -> handleOfficialExamNext()
            LessonsIntent.CloseOfficialExam -> {
                timer?.cancel()
                _state.update { it.copy(activeExamRunning = false) }
            }
            is LessonsIntent.Speak -> viewModelScope.launch { _effect.send(LessonsEffect.PlayTts(intent.text)) }
        }
    }

    private fun answerLesson(index: Int) {
        val s = _state.value
        val lesson = s.activeLesson ?: return
        if (s.stepAnswered) return
        val step = lesson.steps.getOrNull(s.stepIndex) ?: return
        if (index !in step.options.indices) return
        val ok = index == step.correctIndex
        _state.update { it.copy(selectedOption = index, stepAnswered = true, lessonScore = it.lessonScore + if (ok) 1 else 0) }
    }

    private fun nextLessonStep() {
        val s = _state.value
        val lesson = s.activeLesson ?: return
        if (!s.stepAnswered || s.lessonDone) return
        val next = s.stepIndex + 1
        if (next >= lesson.steps.size) {
            val date = com.kazemieh.vajehban.domain.usecase.activityDate().toString()
            preferences.markLessonComplete(lesson.id, date)
            unlockNextLesson(lesson.id)
            _state.update { it.copy(lessonDone = true) }
            awardXp(20, date, lesson.id)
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
        if (!s.placementRunning || s.placementResultLevel != null) return
        val q = s.placementPool.getOrNull(s.placementIdx) ?: return
        if (s.placementIntro || index !in q.options.indices) return
        val results = s.placementResults + (index == q.correctIndex)
        val nextScore = s.placementScore + if (index == q.correctIndex) 1 else 0
        val nextIdx = s.placementIdx + 1
        if (nextIdx >= s.placementPool.size) {
            val level = suggestedLevel(nextScore)
            val reading = s.placementPool.indices.filter { s.placementPool[it].skill == PlacementSkill.Reading }
            if (reading.isNotEmpty()) {
                preferences.savePlacementReading(AnswerCount(reading.count { results[it] }, reading.size))
            }
            val passed = level != "A1"
            if (passed) preferences.passedPlacement = true
            preferences.update { it.copy(userLevel = level) }
            _state.update { cur ->
                cur.copy(
                    placementScore = nextScore,
                    placementResultLevel = level, placementResults = results, placementChoice = null,
                    units = cur.units.map { u ->
                        u.copy(lessons = u.lessons.map { l ->
                            if (l.status == LessonStatus.LOCKED && passed) l.copy(status = LessonStatus.CURRENT) else l
                        })
                    },
                )
            }
            viewModelScope.launch { _effect.send(LessonsEffect.ShowToast("سطح پیشنهادی تو: $level")) }
        } else {
            val adapted = nextPlacement(s.placementPool, results)
            _state.update { it.copy(placementPool = adapted, placementIdx = nextIdx,
                placementScore = nextScore, placementResults = results, placementChoice = null) }
        }
    }

    private var timer: kotlinx.coroutines.Job? = null

    private fun handleOfficialExamAnswer(index: Int) {
        val s = _state.value
        if (!s.activeExamRunning || s.examIntro || s.examAnswered || s.examDone) return
        val q = s.examPool.getOrNull(s.examIdx) ?: return
        if (index !in q.options.indices) return
        val ok = index == q.correctIndex
        _state.update { it.copy(examSelected = index, examAnswered = true, examErrors = if (ok) it.examErrors else it.examErrors + q.id, examScore = it.examScore + if (ok) 1 else 0) }
    }

    private fun handleOfficialExamNext() {
        val s = _state.value
        if (!s.examAnswered || s.examDone) return
        val next = s.examIdx + 1
        if (next >= s.examPool.size) {
            timer?.cancel()
            _state.update { it.copy(examDone = true) }
            awardXp(s.examScore * 10)
        } else {
            _state.update { it.copy(examIdx = next, examSelected = null, examAnswered = false) }
        }
    }

    private fun saveVocab(words: List<Triple<String, String, String?>>, toBag: Boolean, msg: String) {
        if (words.isEmpty() || state.value.vocabSaving) return
        val source = state.value.chapter?.id
        _state.update { it.copy(vocabSaving = true, chapterSaveError = null) }
        viewModelScope.launch {
            try {
                val vocabulary = words.map { (de, fa, article) ->
                    Word(de = de, fa = fa, article = article, tags = listOf("آموزش"))
                }
                leitnerUseCases.addWord.addAll(vocabulary, toBag, Clock.System.now().toEpochMilliseconds())
                _effect.send(LessonsEffect.ShowToast("$msg (${words.size.toFa()} لغت)"))
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                if (source != null && source == state.value.chapter?.id) {
                    _state.update { it.copy(chapterSaveError = source) }
                } else _effect.send(LessonsEffect.SaveFailed)
            } finally {
                _state.update { it.copy(vocabSaving = false) }
            }
        }
    }

    private fun awardXp(
        xp: Int,
        date: String = com.kazemieh.vajehban.domain.usecase.activityDate().toString(),
        completedLessonId: Long? = null,
    ) {
        viewModelScope.launch {
            if (completedLessonId != null) statsRepository.recordCompletedLesson(date, completedLessonId)
            statsRepository.recordDailyProgress(date, xp, 1, 1, xp / 2)
            val gam = statsRepository.observeGamification().first()
            statsRepository.saveGamification(gam.copy(dailyXp = gam.dailyXp + xp, weeklyXp = gam.weeklyXp + xp, coins = gam.coins + xp / 2))
        }
    }
}

internal fun LessonsState.chooseChapterAnswer(choice: String): LessonsState {
    if (chapterMode != ChapterMode.Quiz || chapterChoice != null) return this
    if (chapter?.words?.none { it.second == choice } != false) return this
    return copy(pendingChoice = choice)
}

internal fun LessonsState.gradeChapterAnswer(): LessonsState {
    val choice = pendingChoice ?: return this
    val target = chapter?.words?.getOrNull(wordPosition) ?: return this
    if (chapterMode != ChapterMode.Quiz || chapterChoice != null) return this
    return copy(chapterChoice = choice, chapterScore = chapterScore + if (target.second == choice) 1 else 0)
}

internal fun TextbookChapterUi.quizIndices(random: kotlin.random.Random = kotlin.random.Random.Default): List<Int> =
    if (words.size <= 10) words.indices.toList() else words.indices.shuffled(random).take(10)

internal val LessonsState.wordPosition: Int
    get() = if (chapterMode == ChapterMode.Quiz) quizOrder.getOrNull(chapterIndex) ?: chapterIndex else chapterIndex

internal val LessonsState.chapterLength: Int
    get() = if ((chapterMode == ChapterMode.Quiz || chapterMode == ChapterMode.Result) && quizOrder.isNotEmpty())
        quizOrder.size else chapter?.words?.size ?: 0
