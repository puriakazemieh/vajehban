package com.kazemieh.vajehban.feature.practice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.audio.RecordedClip
import com.kazemieh.vajehban.audio.VoiceRecorder
import com.kazemieh.vajehban.common.model.Mistake
import com.kazemieh.vajehban.common.model.MistakeCategory
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.MistakeRepository
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import com.kazemieh.vajehban.drill.DrillEngine
import com.kazemieh.vajehban.drill.GermanDrillPools
import com.kazemieh.vajehban.drill.MultipleChoiceDrillItem
import com.kazemieh.vajehban.drill.SentenceArrangeItem
import com.kazemieh.vajehban.drill.grammarPractice
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class MatchCard(val id: String, val text: String, val pairKey: String, val matched: Boolean = false)
data class MemoryCard(val id: Int, val text: String, val pairKey: String, val flipped: Boolean = false, val matched: Boolean = false)

data class PracticeDrillState(
    val search: String = "",
    val packSearch: Boolean = false,
    val packLevel: String? = null,
    val expanded: String? = null,
    val showPackPhrases: Boolean = false,
    val sentenceDraft: String = "",
    val sourceWords: List<Triple<String, String, String?>> = emptyList(),
    val wordPrompt: String = "",
    val groupIndex: Int = -1,
    val drillType: String = "gender",
    val title: String = "تمرین",
    val mcItems: List<MultipleChoiceDrillItem> = emptyList(),
    val arrangeItems: List<SentenceArrangeItem> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOpt: Int? = null,
    val isAnswered: Boolean = false,
    val isCorrect: Boolean = false,
    val score: Int = 0,
    val isDone: Boolean = false,
    // Arrange
    val chosenSlots: List<Int> = emptyList(),
    val arrangeBank: List<String> = emptyList(),
    // Dictation
    val dictationInput: String = "",
    // Speed 60s
    val secondsLeft: Int = 60,
    val speedBestScore: Int = 0,
    val sprintBestScore: Int = 0,
    val pairSeconds: Int = 0,
    // Match game
    val matchLeft: List<MatchCard> = emptyList(),
    val matchRight: List<MatchCard> = emptyList(),
    val selectedLeftKey: String? = null,
    val selectedRightKey: String? = null,
    // Memory game
    val memoryCards: List<MemoryCard> = emptyList(),
    val openMemoryIds: List<Int> = emptyList(),
    // Mistakes clinic
    val activeMistakes: List<Mistake> = emptyList(),
    // Shadowing & Pronunciation
    val pronunciationSample: String? = null,
    val isRecording: Boolean = false,
    val elapsedSeconds: Int = 0,
    val showingHint: Boolean = false,
    val recordingFailed: Boolean = false,
    val moves: Int = 0,
    val recorderSupported: Boolean = true,
    val lastClip: RecordedClip? = null,
    // Word of Day sentence builder
    val dailyWord: Word? = null,
    val dailyLoading: Boolean = false,
    val dailyFailed: Boolean = false,
    val dailySaving: Boolean = false,
    val dailySaved: Boolean = false,
    val dailySaveFailed: Boolean = false,
    val familyIndex: Int = 0,
    val savingPack: String? = null,
    val failedPack: String? = null,
    val savedPacks: Set<String> = emptySet(),
    val savingFamily: Boolean = false,
    val familySaveFailed: Boolean = false,
    val savedFamilies: Set<Int> = emptySet(),
    val userSentence: String = "",
    val sentenceFeedback: String? = null,
) {
    val arrangeSelected: List<String> get() = chosenSlots.map(arrangeBank::get)
}

sealed interface PracticeIntent {
    data class SelectGroup(val index: Int) : PracticeIntent
    data class StartDrill(val type: String, val pronunciationSample: String? = null) : PracticeIntent
    data object TogglePackSearch : PracticeIntent
    data class FilterPacks(val level: String?) : PracticeIntent
    data class FindPack(val query: String) : PracticeIntent
    data class ExpandPack(val id: String) : PracticeIntent
    data object TogglePackPhrases : PracticeIntent
    data class DailyDraft(val value: String) : PracticeIntent
    data class DrillWords(val words: List<Triple<String, String, String?>>, val prompt: String) : PracticeIntent
    data object CheckOption : PracticeIntent
    data class SelectOption(val index: Int) : PracticeIntent
    data class PickArrangeToken(val index: Int) : PracticeIntent
    data class RemoveArrangeToken(val index: Int) : PracticeIntent
    data object ResetArrangement : PracticeIntent
    data object CheckArrange : PracticeIntent
    data class DictationChanged(val value: String) : PracticeIntent
    data object CheckDictation : PracticeIntent
    data class SelectMatchLeft(val key: String) : PracticeIntent
    data class SelectMatchRight(val key: String) : PracticeIntent
    data class FlipMemoryCard(val id: Int) : PracticeIntent
    data object Next : PracticeIntent
    data object MicrophoneUnavailable : PracticeIntent
    data object ToggleRecording : PracticeIntent
    data object RevealAudio : PracticeIntent
    data class Foreground(val active: Boolean) : PracticeIntent
    data object PauseAudio : PracticeIntent
    data object PlayRecordedClip : PracticeIntent
    data class AddPackToBag(val pack: SituationPack) : PracticeIntent
    data object AddFamilyToLeitner : PracticeIntent
    data class UserSentenceChanged(val value: String) : PracticeIntent
    data object CheckUserSentence : PracticeIntent
    data object SaveDaily : PracticeIntent
    data class SelectFamily(val index: Int) : PracticeIntent
    data object ToggleHint : PracticeIntent
    data class Speak(val text: String, val slow: Boolean = false) : PracticeIntent
    data object Leave : PracticeIntent
    data object Close : PracticeIntent
}

sealed interface PracticeEffect {
    data class PlayTts(val text: String, val slow: Boolean = false) : PracticeEffect
    data class ShowToast(val message: String) : PracticeEffect
    data object NavigateBack : PracticeEffect
}

class PracticeViewModel(
    private val mistakeRepository: MistakeRepository,
    private val statsRepository: StatsRepository,
    private val leitnerUseCases: LeitnerUseCaseGroup,
    private val voiceRecorder: VoiceRecorder,
) : ViewModel() {

    private val _state = MutableStateFlow(PracticeDrillState(recorderSupported = voiceRecorder.isSupported))
    val state: StateFlow<PracticeDrillState> = _state.asStateFlow()

    private val _effect = Channel<PracticeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var wordJob: Job? = null
    private var recordingLimit: Job? = null
    private var flipJob: Job? = null
    private var generation = 0
    private val clock = PracticeClock()
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            mistakeRepository.observeActiveMistakes().collect { list ->
                _state.update { it.copy(activeMistakes = list) }
            }
        }
    }

    fun onIntent(intent: PracticeIntent) {
        when (intent) {
            is PracticeIntent.SelectGroup -> _state.update { it.copy(groupIndex = intent.index) }
            is PracticeIntent.StartDrill -> startDrill(intent.type, intent.pronunciationSample)
            PracticeIntent.TogglePackSearch -> _state.update {
                if (it.packSearch) it.copy(packSearch = false, search = "", expanded = null)
                else it.copy(packSearch = true)
            }
            is PracticeIntent.FilterPacks -> _state.update { it.copy(packLevel = intent.level, expanded = null) }
            is PracticeIntent.FindPack -> _state.update { it.copy(search = intent.query) }
            is PracticeIntent.ExpandPack -> _state.update {
                it.copy(expanded = intent.id.takeUnless { id -> id == it.expanded }, showPackPhrases = false)
            }
            PracticeIntent.TogglePackPhrases -> _state.update { it.copy(showPackPhrases = !it.showPackPhrases) }
            is PracticeIntent.DailyDraft -> _state.update { it.copy(sentenceDraft = intent.value) }
            is PracticeIntent.DrillWords -> drillWords(intent.words, intent.prompt)
            PracticeIntent.CheckOption -> _state.value.selectedOpt?.let(::handleOption)
            is PracticeIntent.SelectOption -> {
                val current = state.value
                if (current.drillType !in confirmTypes) handleOption(intent.index)
                else if (!current.isAnswered && !current.isDone && current.mcItems.getOrNull(current.currentIndex)?.options?.getOrNull(intent.index) != null)
                    _state.update { it.copy(selectedOpt = intent.index) }
            }
            is PracticeIntent.PickArrangeToken -> pickToken(intent.index)
            is PracticeIntent.RemoveArrangeToken -> removeToken(intent.index)
            PracticeIntent.ResetArrangement -> _state.update {
                if (it.isDone || it.isAnswered || it.arrangeItems.isEmpty()) it
                else it.copy(chosenSlots = emptyList())
            }
            PracticeIntent.CheckArrange -> checkArrange()
            is PracticeIntent.DictationChanged -> _state.update { if (it.isAnswered) it else it.copy(dictationInput = intent.value) }
            PracticeIntent.CheckDictation -> checkDictation()
            is PracticeIntent.SelectMatchLeft -> selectMatch(intent.key, german = true)
            is PracticeIntent.SelectMatchRight -> selectMatch(intent.key, german = false)
            is PracticeIntent.FlipMemoryCard -> handleMemoryFlip(intent.id)
            PracticeIntent.Next -> handleNext()
            PracticeIntent.MicrophoneUnavailable -> _state.update { it.copy(recordingFailed = true) }
            PracticeIntent.ToggleRecording -> handleRecording()
            is PracticeIntent.Foreground -> clock.foreground(intent.active)
            PracticeIntent.PauseAudio -> {
                recordingLimit?.cancel()
                voiceRecorder.discard()
                _state.update { it.copy(recordingFailed = false, isRecording = false, elapsedSeconds = 0, lastClip = null) }
            }
            PracticeIntent.RevealAudio -> _state.update {
                if (it.drillType == "listeningCard") it.copy(isAnswered = true) else it
            }
            PracticeIntent.PlayRecordedClip -> _state.value.lastClip?.let { voiceRecorder.playClip(it) }
            is PracticeIntent.AddPackToBag -> addPack(intent.pack)
            PracticeIntent.AddFamilyToLeitner -> addFamily()
            is PracticeIntent.UserSentenceChanged -> _state.update { it.copy(userSentence = intent.value) }
            PracticeIntent.CheckUserSentence -> evaluateSentence()
            PracticeIntent.SaveDaily -> saveDaily()
            is PracticeIntent.SelectFamily -> if (intent.index in PracticeCatalog.wordFamilies.indices) {
                _state.update { if (it.savingFamily) it else it.copy(familyIndex = intent.index, familySaveFailed = false) }
            }
            PracticeIntent.ToggleHint -> _state.update { it.copy(showingHint = !it.showingHint) }
            is PracticeIntent.Speak -> if (!state.value.isRecording) viewModelScope.launch {
                _effect.send(PracticeEffect.PlayTts(intent.text, intent.slow))
            }
            PracticeIntent.Leave -> stopSession()
            PracticeIntent.Close -> {
                stopSession()
                viewModelScope.launch { _effect.send(PracticeEffect.NavigateBack) }
            }
        }
    }

    private fun stopSession() {
        wordJob?.cancel()
        timerJob?.cancel()
        generation++
        flipJob?.cancel()
        onIntent(PracticeIntent.PauseAudio)
    }

    private fun drillWords(words: List<Triple<String, String, String?>>, prompt: String) {
        if (words.isEmpty()) return
        stopSession()
        val items = words.shuffled().map { (de, fa, article) ->
            val options = (words.map { it.second }.distinct().filter { it != fa }.shuffled().take(2) + fa).shuffled()
            MultipleChoiceDrillItem(prompt = listOfNotNull(article, de).joinToString(" "), subtitle = prompt,
                options = options, correctIndex = options.indexOf(fa), germanKey = de, explanationFa = fa, persianHint = fa, audioText = de)
        }
        _state.update { it.copy(drillType = "related", title = prompt, mcItems = items,
            currentIndex = 0, selectedOpt = null, isAnswered = false, isCorrect = false,
            isDone = false, score = 0, sourceWords = words, wordPrompt = prompt) }
    }

    private fun startDrill(type: String, pronunciationSample: String? = null) {
        if (type == "related") return drillWords(state.value.sourceWords, state.value.wordPrompt)
        stopSession()
        val base = PracticeDrillState(
            groupIndex = state.value.groupIndex,
            drillType = type,
            pronunciationSample = pronunciationSample,
            recorderSupported = voiceRecorder.isSupported,
            activeMistakes = _state.value.activeMistakes,
            speedBestScore = _state.value.speedBestScore,
            sprintBestScore = _state.value.sprintBestScore,
        )
        if (type.startsWith("sp_")) {
            val pack = PracticeCatalog.situationPacks.firstOrNull { it.id == type }
            if (pack != null) {
                _state.value = base.copy(drillType = "everyday", expanded = pack.id, search = pack.title)
                return
            }
        }
        grammarPractice[type]?.let { pool ->
            _state.value = base.copy(mcItems = DrillEngine.practiceSet(pool))
            return
        }
        when (type) {
            "gender" -> _state.value = base.copy(title = "مربی جنسیت (der / die / das)", mcItems = DrillEngine.buildGenderDrill(8))
            "prep" -> _state.value = base.copy(title = "تمرین حروف اضافه", mcItems = DrillEngine.practiceSet(GermanDrillPools.prepositionPool))
            "cases" -> _state.value = base.copy(title = "حالت‌های چهارگانه (Kasus)", mcItems = DrillEngine.practiceSet(GermanDrillPools.casePool))
            "cloze" -> _state.value = base.copy(title = "خالی‌جای‌پرکن (Cloze)", mcItems = DrillEngine.practiceSet(GermanDrillPools.clozePool))
            "collocations" -> _state.value = base.copy(title = "هم‌آیندها (Collocations)", mcItems = DrillEngine.practiceSet(GermanDrillPools.collocationPool))
            "numbers" -> _state.value = base.copy(title = "اعداد و ساعت آلمانی", mcItems = DrillEngine.practiceSet(GermanDrillPools.numbersPool))
            "imageMatch" -> _state.value = base.copy(title = "تطبیق تصویر-واژه", mcItems = DrillEngine.buildImageMatchDrill(6))
            "sprint" -> {
                val words = GermanDrillPools.practicePool
                val questions = words.shuffled().take(6).map { word ->
                    val distractors = words.map { it.fa }.distinct().filterNot { it == word.fa }.shuffled().take(3)
                    MultipleChoiceDrillItem(
                        prompt = listOfNotNull(word.article, word.de).joinToString(" "),
                        subtitle = "", options = listOf(word.fa) + distractors, correctIndex = 0,
                        explanationFa = word.fa, germanKey = word.de, persianHint = word.fa,
                    )
                }
                _state.value = base.copy(mcItems = DrillEngine.practiceSet(questions), secondsLeft = 10)
                startSprintTimer()
            }
            "speed" -> {
                val items = DrillEngine.practiceSet(DrillEngine.buildGenderDrill(10) + GermanDrillPools.clozePool + GermanDrillPools.prepositionPool)
                _state.value = base.copy(title = "حالت سرعتی ۶۰ ثانیه ⚡", mcItems = items, secondsLeft = 60)
                startSpeedTimer()
            }
            "sentenceBuild", "listenArrange" -> {
                val items = GermanDrillPools.sentencePool.shuffled()
                val first = items.first()
                _state.value = base.copy(
                    title = if (type == "listenArrange") "گوش کن و بچین 🔊" else "پازل جمله‌سازی 🧩",
                    arrangeItems = items,
                    arrangeBank = first.tokens.shuffled(),
                )
            }
            "dictation", "listeningCard" -> {
                val count = if (type == "listeningCard") 10 else 6
                val items = GermanDrillPools.practicePool.shuffled().take(count).map {
                    MultipleChoiceDrillItem(
                        prompt = "به تلفظ گوش بده و بنویس",
                        subtitle = it.fa,
                        options = emptyList(),
                        correctIndex = -1,
                        explanationFa = "املای درست: ${it.de}",
                        germanKey = it.de,
                        persianHint = it.fa,
                        audioText = it.de,
                    )
                }
                _state.value = base.copy(title = "دیکته صوتی 🎧", mcItems = items)
            }
            "match" -> {
                val pick = GermanDrillPools.practicePool.shuffled().distinctBy { it.de }.distinctBy { it.fa }.take(6)
                _state.value = base.copy(
                    title = "بازی تطبیق 🔗",
                    matchLeft = pick.map { MatchCard("l_${it.de}", it.de, it.de) }.shuffled(),
                    matchRight = pick.map { MatchCard("r_${it.de}", it.fa, it.de) }.shuffled(),
                )
                startPairClock()
            }
            "memory" -> {
                val pick = GermanDrillPools.practicePool.shuffled().distinctBy { it.de }.distinctBy { it.fa }.take(6)
                val cards = buildList {
                    var id = 1
                    pick.forEach {
                        add(MemoryCard(id++, it.de, it.de))
                        add(MemoryCard(id++, it.fa, it.de))
                    }
                }.shuffled()
                _state.value = base.copy(title = "بازی حافظه 🃏", memoryCards = cards)
                startPairClock()
            }
            "mistakes" -> {
                _state.value = base
                wordJob = viewModelScope.launch {
                val mistakes = mistakeRepository.observeActiveMistakes().first()
                val items = mistakes.map { m ->
                    val distractors = GermanDrillPools.practicePool.filter { it.fa != m.fa }.shuffled().take(3).map { it.fa }
                    val opts = (listOf(m.fa) + distractors).shuffled()
                    MultipleChoiceDrillItem(
                        prompt = m.de,
                        subtitle = "معنی درست را انتخاب کن (نیاز به ۲ پاسخ درست پی‌درپی برای رفع خطا)",
                        options = opts,
                        correctIndex = opts.indexOf(m.fa),
                        explanationFa = "«${m.de}» به معنی «${m.fa}» است.",
                        germanKey = m.de,
                        persianHint = m.fa,
                    )
                }
                _state.value = base.copy(title = "کلینیک نقاط ضعف ↩", mcItems = items, isDone = items.isEmpty(), activeMistakes = mistakes)
                }
            }
            "voiceCheck" -> _state.value = base.copy(isDone = base.pronunciationCount == 0)
            "speakingChallenge" -> _state.value = base
            "shadow", "pronun" -> _state.value = base.copy(
                title = if (type == "shadow") "شادوئینگ با صدای بومی 🔁" else "تمرین تلفظ و مقایسه A/B 🎙️",
            )
            "families" -> _state.value = base.copy(title = "کارت‌های هم‌خانواده 🌳")
            "sentenceDaily" -> {
                val pool = GermanDrillPools.sentencePool
                val date = com.kazemieh.vajehban.domain.usecase.activityDate()
                val sentence = pool[date.toString().hashCode().mod(pool.size)]
                _state.value = base.copy(arrangeItems = listOf(sentence))
            }
            "everyday", "situations", "workpacks", "regional" -> _state.value = base.copy(title = "بسته‌های موقعیتی مهاجرت 🎒")
            "wordday" -> {
                _state.value = base.copy(dailyLoading = true)
                wordJob = viewModelScope.launch {
                    try {
                        val word = leitnerUseCases.dailyWord()
                        _state.update { it.copy(dailyLoading = false, dailyWord = word) }
                    } catch (cancel: kotlinx.coroutines.CancellationException) {
                        throw cancel
                    } catch (_: Exception) {
                        _state.update { it.copy(dailyLoading = false, dailyFailed = true) }
                    }
                }
            }
            else -> _state.value = base.copy(title = "تمرین سریع", mcItems = DrillEngine.buildGenderDrill(6))
        }
    }

    private fun startPairClock() {
        clock.reset()
        timerJob = viewModelScope.launch {
            while (!_state.value.isDone) {
                delay(1000)
                _state.update { if (it.isDone) it else it.copy(pairSeconds = clock.seconds) }
            }
        }
    }

    private fun startSprintTimer() {
        timerJob?.cancel()
        clock.reset()
        timerJob = viewModelScope.launch {
            while (!_state.value.isDone && !_state.value.isAnswered) {
                delay(1000)
                val remaining = (10 - clock.seconds).coerceAtLeast(0)
                if (_state.value.isAnswered || _state.value.isDone) break
                _state.update { it.copy(secondsLeft = remaining) }
                if (remaining == 0) {
                    handleNext()
                    break
                }
            }
        }
    }

    private fun startSpeedTimer() {
        clock.reset()
        timerJob = viewModelScope.launch {
            while (_state.value.secondsLeft > 0 && !_state.value.isDone) {
                delay(1000)
                val next = (60 - clock.seconds).coerceAtLeast(0)
                _state.update { s ->
                    s.copy(
                        secondsLeft = next,
                        isDone = next <= 0,
                        speedBestScore = maxOf(s.speedBestScore, s.score),
                    )
                }
            }
        }
    }

    private fun handleOption(index: Int) {
        val s = _state.value
        if (s.isAnswered || s.isDone) return
        val item = s.mcItems.getOrNull(s.currentIndex) ?: return
        if (index !in item.options.indices) return
        val currentGeneration = generation
        val ok = index == item.correctIndex
        _state.update {
            it.copy(
                selectedOpt = index,
                isAnswered = true,
                isCorrect = ok,
                score = it.score + if (ok) 1 else 0,
                sprintBestScore = if (it.drillType == "sprint") maxOf(it.sprintBestScore, it.score + if (ok) 1 else 0) else it.sprintBestScore,
                speedBestScore = if (it.drillType == "speed") maxOf(it.speedBestScore, it.score + if (ok) 1 else 0) else it.speedBestScore,
            )
        }
        viewModelScope.launch {
            val now = Clock.System.now().toEpochMilliseconds()
            if (ok) {
                mistakeRepository.recordCorrectAttempt(item.germanKey, now)
            } else {
                mistakeRepository.recordMistake(
                    Mistake(
                        de = item.germanKey,
                        fa = item.persianHint.ifBlank { item.options.getOrNull(item.correctIndex).orEmpty() },
                        category = if (s.drillType == "gender") MistakeCategory.GENDER else MistakeCategory.MEANING,
                        lastMistakeAt = now,
                    )
                )
            }
        }
        if (s.drillType == "speed" || s.drillType == "sprint") {
            viewModelScope.launch {
                delay(300)
                if (currentGeneration == generation && state.value.currentIndex == s.currentIndex) handleNext()
            }
        }
    }

    private fun pickToken(index: Int) = _state.update { it.chooseSlot(index) }

    private fun removeToken(index: Int) = _state.update { it.releaseSlot(index) }

    private fun checkArrange() {
        _state.update { it.gradeArrangement() }
    }

    private fun checkDictation() {
        val s = _state.value
        val item = s.mcItems.getOrNull(s.currentIndex) ?: return
        if (s.isAnswered || s.isDone || s.dictationInput.isBlank()) return
        val ok = DrillEngine.isSpellingCorrect(s.dictationInput, item.germanKey)
        _state.update { it.copy(isAnswered = true, isCorrect = ok, score = it.score + if (ok) 1 else 0) }
    }

    private fun selectMatch(key: String, german: Boolean) {
        val before = _state.value
        val after = before.chooseMatch(key, german)
        if (!_state.compareAndSet(before, after)) return
        if (!before.isDone && after.isDone) awardXp(25)
        if (after.moves > before.moves && after.score == before.score) {
            viewModelScope.launch { _effect.send(PracticeEffect.ShowToast("این جفت مطابقت نداشت! دوباره تلاش کن")) }
        }
    }

    private fun handleMemoryFlip(cardId: Int) {
        val before = state.value
        val after = before.flipMemory(cardId)
        if (before == after) return
        _state.value = after
        if (after.isDone) awardXp(25)
        if (after.openMemoryIds.size == 2) {
            flipJob = viewModelScope.launch {
                delay(650)
                _state.update { it.hideMismatch() }
            }
        }
    }

    private fun handleNext() {
        val s = _state.value
        if (!s.canAdvance()) return
        if (s.drillType in voiceModes) onIntent(PracticeIntent.PauseAudio)
        val total = when (s.drillType) {
            "sentenceBuild", "listenArrange" -> s.arrangeItems.size
            "voiceCheck" -> s.pronunciationCount
            "speakingChallenge" -> 1
            "shadow", "pronun" -> PracticeCatalog.shadowingSentences.size
            else -> s.mcItems.size
        }
        val next = s.currentIndex + 1
        if (next >= total) {
            timerJob?.cancel()
            _state.update { it.copy(isDone = true) }
            when (s.drillType) {
                "listeningCard", "speakingChallenge", "voiceCheck" -> Unit
                "sprint" -> if (s.score > 0) awardXp(s.score * 4 + 10)
                else -> awardXp(s.score * 4 + 10)
            }
        } else {
            val nextBank = if (s.drillType == "sentenceBuild" || s.drillType == "listenArrange") {
                s.arrangeItems[next].tokens.shuffled()
            } else emptyList()
            _state.update {
                it.copy(
                    currentIndex = next,
                    secondsLeft = if (s.drillType == "sprint") 10 else it.secondsLeft,
                    showingHint = false,
                    recordingFailed = false,
                    selectedOpt = null,
                    isAnswered = false,
                    isCorrect = false,
                    dictationInput = "",
                    chosenSlots = emptyList(),
                    arrangeBank = nextBank,
                    lastClip = null,
                )
            }
            if (s.drillType == "sprint") startSprintTimer()
        }
    }

    private fun handleRecording() {
        val s = _state.value
        if (!voiceRecorder.isSupported || s.isDone || s.drillType !in voiceModes) return
        recordingLimit?.cancel()
        if (s.isRecording) {
            val clip = voiceRecorder.stopRecording()
            _state.update { it.copy(isRecording = false, lastClip = clip, recordingFailed = clip == null) }
        } else {
            val limit = if (s.drillType == "speakingChallenge") 60 else 30
            val started = voiceRecorder.startRecording(limit)
            _state.update { it.copy(isRecording = started, elapsedSeconds = 0, lastClip = null, recordingFailed = !started) }
            if (started) recordingLimit = viewModelScope.launch {
                repeat(limit) { second ->
                    delay(1000)
                    _state.update { it.copy(elapsedSeconds = second + 1) }
                }
                if (state.value.isRecording) handleRecording()
            }
        }
    }

    private fun addPack(pack: SituationPack) {
        val snapshot = state.value
        if (snapshot.savingPack != null || pack.id in snapshot.savedPacks || snapshot.expanded != pack.id) return
        val session = generation
        _state.update { it.copy(savingPack = pack.id, failedPack = null) }
        viewModelScope.launch {
            try {
                val words = pack.words.map { (de, fa, article) ->
                    Word(de = de, fa = fa, article = article, tags = listOf(pack.title))
                }
                leitnerUseCases.addWord.addAll(words, toBag = true, nowMillis = Clock.System.now().toEpochMilliseconds())
                if (session == generation) _state.update { it.copy(savedPacks = it.savedPacks + pack.id) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (session == generation) _state.update { it.copy(failedPack = pack.id) }
            } finally {
                if (session == generation) _state.update { it.copy(savingPack = null) }
            }
        }
    }

    private fun saveDaily() {
        val current = state.value
        val word = current.dailyWord ?: return
        if (current.dailySaving || current.dailySaved || current.drillType != "wordday") return
        val session = generation
        _state.update { it.copy(dailySaving = true, dailySaveFailed = false) }
        viewModelScope.launch {
            try {
                leitnerUseCases.addWord(word, toBag = true, nowMillis = Clock.System.now().toEpochMilliseconds())
                if (session == generation) _state.update { it.copy(dailySaving = false, dailySaved = true) }
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                if (session == generation) _state.update { it.copy(dailySaving = false, dailySaveFailed = true) }
            }
        }
    }

    private fun addFamily() {
        val current = state.value
        val index = current.familyIndex
        if (current.drillType != "families" || current.savingFamily || index in current.savedFamilies) return
        val family = PracticeCatalog.wordFamilies.getOrNull(index) ?: return
        val session = generation
        _state.update { it.copy(savingFamily = true, familySaveFailed = false) }
        viewModelScope.launch {
            try {
                val members = family.members.map { (de, fa, article) ->
                    Word(de = de, fa = fa, article = article, tags = listOf(family.root))
                }
                leitnerUseCases.addWord.addAll(members, toBag = false, nowMillis = Clock.System.now().toEpochMilliseconds())
                if (session == generation) _state.update {
                    it.copy(savingFamily = false, savedFamilies = it.savedFamilies + index)
                }
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                if (session == generation) _state.update { it.copy(savingFamily = false, familySaveFailed = true) }
            }
        }
    }

    private fun evaluateSentence() {
        val sentence = _state.value.userSentence.trim()
        if (sentence.isEmpty()) return
        val issues = com.kazemieh.vajehban.linguistics.GermanLinguistics.checkGermanTextOffline(sentence)
        val feedback = if (issues.isEmpty()) {
            "✅ آفرین! ساختار اولیه‌ی جمله‌ات درست و طبیعی است (+۱۰ XP)"
        } else {
            issues.joinToString("\n") { "⚠️ ${it.messageFa}" }
        }
        _state.update { it.copy(sentenceFeedback = feedback) }
        if (issues.isEmpty()) awardXp(10)
    }

    private fun awardXp(xp: Int) {
        viewModelScope.launch {
            statsRepository.recordDailyProgress(com.kazemieh.vajehban.domain.usecase.activityDate().toString(), xp, 1, 1, xp / 3)
            val gam = statsRepository.observeGamification().first()
            statsRepository.saveGamification(gam.copy(dailyXp = gam.dailyXp + xp, weeklyXp = gam.weeklyXp + xp, coins = gam.coins + xp / 3))
        }
    }

    override fun onCleared() {
        stopSession()
        super.onCleared()
    }
}

internal val confirmTypes = setOf("prep", "cases", "collocations", "numbers", "imageMatch", "cloze", "related") + grammarPractice.keys

internal fun PracticeDrillState.gradeArrangement(): PracticeDrillState {
    val target = arrangeItems.getOrNull(currentIndex) ?: return this
    if (isDone || isAnswered || chosenSlots.size != target.tokens.size || chosenSlots.isEmpty()) return this
    val correct = arrangeSelected == target.tokens
    return copy(isAnswered = true, isCorrect = correct, score = score + if (correct) 1 else 0)
}

internal fun PracticeDrillState.canAdvance(): Boolean = !isDone && !isRecording && when (drillType) {
    "pronun", "shadow", "speed", "sprint" -> true
    in confirmTypes -> isAnswered
    "sentenceBuild", "listenArrange", "dictation", "listeningCard" -> isAnswered
    else -> true
}

internal val voiceModes = setOf("shadow", "pronun", "speakingChallenge", "voiceCheck")

internal val PracticeDrillState.pronunciationCount: Int
    get() = if (pronunciationSample == null) pronunciationWords.size else 1

internal val pronunciationWords by lazy {
    com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine.entries
        .filter { it.ipa.isNotBlank() && it.syllables?.contains('·') == true && it.meaningsFa.isNotEmpty() }
        .sortedBy { it.cefrLevel }
        .distinctBy { it.lemma }
}

internal fun PracticeDrillState.timerText(): String {
    if (drillType == "speakingChallenge") {
        val left = 60 - elapsedSeconds.coerceIn(0, 60)
        return ("0" + left / 60 + ":" + (left % 60).toString().padStart(2, '0')).toFa()
    }
    val seconds = if (isRecording) elapsedSeconds else ((lastClip?.durationMs ?: 0L) / 1000L).toInt()
    return "00:${seconds.coerceIn(0, 30).toString().padStart(2, '0')} / 00:30".toFa()
}

/** Index by pair key so either language may be the first selection. */
internal fun PracticeDrillState.chooseMatch(key: String, german: Boolean): PracticeDrillState {
    val column = if (german) matchLeft else matchRight
    if (isDone || column.none { it.pairKey == key && !it.matched }) return this
    val opposite = if (german) selectedRightKey else selectedLeftKey
    if (opposite == null) {
        return if (german) copy(selectedLeftKey = key.takeUnless { it == selectedLeftKey })
        else copy(selectedRightKey = key.takeUnless { it == selectedRightKey })
    }
    val cleared = copy(selectedLeftKey = null, selectedRightKey = null, moves = moves + 1)
    if (opposite != key) return cleared
    fun mark(card: MatchCard) = if (card.pairKey == key) card.copy(matched = true) else card
    val left = matchLeft.map(::mark)
    return cleared.copy(
        matchLeft = left, matchRight = matchRight.map(::mark),
        score = score + 1, isDone = left.all { it.matched },
    )
}

internal fun PracticeDrillState.chooseSlot(index: Int): PracticeDrillState {
    if (isAnswered || isDone || index !in arrangeBank.indices || index in chosenSlots) return this
    return copy(chosenSlots = chosenSlots + index)
}

internal fun PracticeDrillState.releaseSlot(index: Int): PracticeDrillState {
    if (isAnswered || isDone || index !in chosenSlots.indices) return this
    return copy(chosenSlots = chosenSlots.filterIndexed { position, _ -> position != index })
}

internal fun PracticeDrillState.pairClock(): String =
    ((pairSeconds / 60).toString().padStart(2, '0') + ":" + (pairSeconds % 60).toString().padStart(2, '0')).toFa()
