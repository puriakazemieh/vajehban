package com.kazemieh.vajehban.feature.aichat.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import com.kazemieh.vajehban.linguistics.GermanLinguistics
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import com.kazemieh.vajehban.linguistics.RequestCorrection
import com.kazemieh.vajehban.linguistics.correctRequest
import com.kazemieh.vajehban.network.AiRequestDto
import com.kazemieh.vajehban.network.VajehbanApiClient
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Clock

enum class AiStudioTab { ROLEPLAY, WRITING, STORY, SCANNER, TOOLS }

data class RoleplayScenario(
    val id: String,
    val title: String,
    val level: String,
    val openingDe: String,
    val openingFa: String,
    val goals: List<String>,
    val hintDe: String,
)

data class AiChatMessage(
    val isUser: Boolean,
    val textDe: String,
    val textFa: String? = null,
    val correctionFa: String? = null,
)

data class ScannedWordCandidate(
    val de: String,
    val fa: String,
    val article: String?,
    val selected: Boolean = true,
)

data class RoleplaySession(
    val draft: String,
    val messages: List<AiChatMessage>,
    val goals: Set<Int>,
)

internal fun AiStudioState.switchScenario(next: RoleplayScenario): AiStudioState {
    if (next.id == selectedScenario.id) return copy(consent = false)
    val existing = sessions[next.id]
    val current = RoleplaySession(chatInput, messages, completedGoals)
    return copy(
        sessions = (sessions - next.id) + (selectedScenario.id to current),
        selectedScenario = next,
        completedGoals = existing?.goals.orEmpty(),
        chatInput = existing?.draft.orEmpty(),
        consent = false,
        requestFailed = false,
        messages = existing?.messages ?: listOf(AiChatMessage(false, next.openingDe, next.openingFa)),
    )
}

enum class WritingKind { Letter, Message, Essay }

enum class MemorySave { Idle, Saving, Saved, Missing, Failed }

internal fun writingSuggestion(text: String, formal: Boolean, kind: WritingKind): String {
    val body = text.trim()
    if (kind != WritingKind.Letter || !formal || body.startsWith("Sehr geehrte", ignoreCase = true))
        return body.replaceFirstChar { it.uppercaseChar() }
    val closing = if (body.contains("freundlichen Grüßen", ignoreCase = true)) "" else "\n\nMit freundlichen Grüßen"
    val start = if (body.startsWith("Ich ")) body.replaceFirstChar { it.lowercaseChar() } else body
    return "Sehr geehrte Damen und Herren,\n\n$start$closing"
}

data class AiStudioState(
    val writingKind: WritingKind = WritingKind.Letter,
    val memorySave: MemorySave = MemorySave.Idle,
    val sessions: Map<String, RoleplaySession> = emptyMap(),
    val activeTab: AiStudioTab = AiStudioTab.ROLEPLAY,
    val scenarios: List<RoleplayScenario> = defaultScenarios(),
    val selectedScenario: RoleplayScenario = defaultScenarios().first(),
    val completedGoals: Set<Int> = emptySet(),
    val messages: List<AiChatMessage> = listOf(
        AiChatMessage(false, defaultScenarios().first().openingDe, defaultScenarios().first().openingFa)
    ),
    val chatInput: String = "",
    val isBusy: Boolean = false,
    // Writing coach
    val writingText: String = "",
    val beforeRewrite: String? = null,
    val formalRegister: Boolean = true,
    val consent: Boolean = false,
    val requestFailed: Boolean = false,
    val noWords: Boolean = false,
    val writingIssues: List<String> = emptyList(),
    val writingRewrite: String? = null,
    val correction: RequestCorrection? = null,
    val correctionSave: MemorySave = MemorySave.Idle,
    val choices: List<String> = emptyList(),
    val picked: Set<String> = emptySet(),
    val level: String = "A1",
    // Story generator
    val generatedStoryDe: String? = null,
    val generatedStoryFa: String? = null,
    val storyWordsUsed: List<String> = emptyList(),
    // Scanner / OCR text extractor
    val scannerRawText: String = "",
    val scannedWords: List<ScannedWordCandidate> = emptyList(),
    val editingMeanings: Boolean = false,
    val scanEmpty: Boolean = false,
    val scanSave: MemorySave = MemorySave.Idle,
    // Tools (Mnemonic / Syntax breakdown / Pronunciation / Picture challenge)
    val readingWeekend: Boolean = false,
    val weekendAnswer: Boolean? = null,
    val mnemonicTerm: String? = null,
    val memoryImage: String = "",
    val toolWordInput: String = "",
    val toolResultFa: String? = null,
    val syntaxGroups: List<String> = emptyList(),
)

sealed interface AiStudioIntent {
    data class SelectTab(val tab: AiStudioTab) : AiStudioIntent
    data class SelectScenario(val scenario: RoleplayScenario) : AiStudioIntent
    data class ChatInputChanged(val value: String) : AiStudioIntent
    data object UseHint : AiStudioIntent
    data class Consent(val allowed: Boolean) : AiStudioIntent
    data object CancelRequest : AiStudioIntent
    data class Meaning(val de: String, val fa: String) : AiStudioIntent
    data object SendChat : AiStudioIntent
    data object ApplyRewrite : AiStudioIntent
    data object UndoRewrite : AiStudioIntent
    data class WritingChanged(val value: String) : AiStudioIntent
    data object ToggleRegister : AiStudioIntent
    data class ChooseWriting(val kind: WritingKind) : AiStudioIntent
    data object SaveMemory : AiStudioIntent
    data object AnalyzeWriting : AiStudioIntent
    data object SaveCorrection : AiStudioIntent
    data class Pick(val word: String) : AiStudioIntent
    data class Level(val value: String) : AiStudioIntent
    data object GeneratePersonalizedStory : AiStudioIntent
    data class ScannedImage(val value: String) : AiStudioIntent
    data class ScannerTextChanged(val value: String) : AiStudioIntent
    data object EditScan : AiStudioIntent
    data object EditMeanings : AiStudioIntent
    data object ExtractWordsFromScan : AiStudioIntent
    data class ToggleScannedWord(val de: String) : AiStudioIntent
    data object SaveScannedWordsToBag : AiStudioIntent
    data class ToolInputChanged(val value: String) : AiStudioIntent
    data class Weekend(val open: Boolean) : AiStudioIntent
    data class WeekendAnswer(val correct: Boolean) : AiStudioIntent
    data class ImageChanged(val text: String) : AiStudioIntent
    data object GenerateMnemonic : AiStudioIntent
    data object AnalyzeSyntax : AiStudioIntent
    data object GenerateWeeklyDigest : AiStudioIntent
    data class Speak(val text: String) : AiStudioIntent
    data object Close : AiStudioIntent
}

sealed interface AiStudioEffect {
    data class PlayTts(val text: String) : AiStudioEffect
    data class ShowToast(val message: String) : AiStudioEffect
    data object NavigateBack : AiStudioEffect
}

class AiStudioViewModel(
    private val words: com.kazemieh.vajehban.domain.repository.WordRepository,
    private val apiClient: VajehbanApiClient,
    private val leitnerRepository: LeitnerRepository,
    private val leitnerUseCases: LeitnerUseCaseGroup,
    private val preferences: VajehbanPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(AiStudioState())
    val state: StateFlow<AiStudioState> = _state.asStateFlow()

    private val _effect = Channel<AiStudioEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private val responseCache = mutableMapOf<String, String>()

    private var request: kotlinx.coroutines.Job? = null

    private fun cancelRequest() {
        request?.cancel()
        _state.update { it.copy(isBusy = false, consent = false, requestFailed = false, noWords = false) }
    }

    fun onIntent(intent: AiStudioIntent) {
        if (intent is AiStudioIntent.SelectTab || intent is AiStudioIntent.SelectScenario ||
            intent == AiStudioIntent.Close) cancelRequest()
        when (intent) {
            is AiStudioIntent.Weekend -> _state.update {
                if (it.isBusy) it else it.copy(readingWeekend = intent.open, weekendAnswer = null, consent = false)
            }
            is AiStudioIntent.WeekendAnswer -> _state.update { it.copy(weekendAnswer = intent.correct) }
            is AiStudioIntent.ImageChanged -> _state.update {
                if (it.memorySave == MemorySave.Saving) it else it.copy(memoryImage = intent.text, memorySave = MemorySave.Idle)
            }
            AiStudioIntent.SaveMemory -> saveMemory()
            is AiStudioIntent.ChooseWriting -> _state.update {
                it.copy(writingKind = intent.kind, writingRewrite = null, writingIssues = emptyList(), correction = null)
            }
            is AiStudioIntent.SelectTab -> {
                _state.update { it.copy(activeTab = intent.tab, readingWeekend = false) }
                if (intent.tab == AiStudioTab.STORY) loadChoices()
            }
            is AiStudioIntent.Pick -> _state.update { s ->
                val word = intent.word
                if (s.isBusy || word !in s.choices) s else s.copy(
                    picked = when {
                        word in s.picked -> s.picked - word
                        s.picked.size < 6 -> s.picked + word
                        else -> s.picked
                    },
                    consent = false, generatedStoryDe = null, generatedStoryFa = null,
                )
            }
            is AiStudioIntent.Level -> _state.update {
                if (it.isBusy) it else it.copy(level = intent.value, consent = false,
                    generatedStoryDe = null, generatedStoryFa = null)
            }
            is AiStudioIntent.SelectScenario -> _state.update { it.switchScenario(intent.scenario) }
            is AiStudioIntent.ChatInputChanged -> _state.update { it.copy(chatInput = intent.value, consent = false) }
            AiStudioIntent.UseHint -> _state.update { it.copy(chatInput = it.selectedScenario.hintDe, consent = false) }
            is AiStudioIntent.Consent -> _state.update { it.copy(consent = intent.allowed) }
            AiStudioIntent.CancelRequest -> cancelRequest()
            is AiStudioIntent.Meaning -> _state.update { state ->
                if (state.scanSave == MemorySave.Saving) state
                else state.copy(scanSave = MemorySave.Idle, scannedWords = state.scannedWords.map {
                    if (it.de == intent.de) it.copy(fa = intent.fa) else it
                })
            }
            AiStudioIntent.SendChat -> sendRoleplayMessage()
            AiStudioIntent.ApplyRewrite -> _state.update { draft ->
                val suggestion = draft.writingRewrite ?: return@update draft
                draft.copy(writingText = suggestion, beforeRewrite = draft.writingText,
                    writingRewrite = null, writingIssues = emptyList(), correction = null)
            }
            AiStudioIntent.UndoRewrite -> _state.update { draft ->
                val original = draft.beforeRewrite ?: return@update draft
                draft.copy(writingText = original, beforeRewrite = null,
                    writingRewrite = null, writingIssues = emptyList(), correction = null)
            }
            is AiStudioIntent.WritingChanged -> _state.update {
                it.copy(writingText = intent.value, beforeRewrite = null, writingRewrite = null, writingIssues = emptyList(), correction = null)
            }
            AiStudioIntent.ToggleRegister -> _state.update { it.copy(formalRegister = !it.formalRegister, writingRewrite = null, writingIssues = emptyList(), correction = null) }
            AiStudioIntent.AnalyzeWriting -> analyzeWriting()
            AiStudioIntent.SaveCorrection -> saveCorrection()
            AiStudioIntent.GeneratePersonalizedStory -> generateStory()
            is AiStudioIntent.ScannedImage -> _state.update {
                if (it.scannerRawText.isNotBlank() || intent.value.isBlank()) it
                else it.copy(scannerRawText = intent.value, scanEmpty = false, scannedWords = emptyList(), scanSave = MemorySave.Idle)
            }
            is AiStudioIntent.ScannerTextChanged -> _state.update {
                if (it.scanSave == MemorySave.Saving) it
                else it.copy(scannerRawText = intent.value, scanEmpty = false, scannedWords = emptyList(), scanSave = MemorySave.Idle)
            }
            AiStudioIntent.EditScan -> _state.update {
                if (it.scanSave == MemorySave.Saving) it
                else it.copy(scannedWords = emptyList(), editingMeanings = false, scanSave = MemorySave.Idle)
            }
            AiStudioIntent.EditMeanings -> _state.update { it.copy(editingMeanings = !it.editingMeanings) }
            AiStudioIntent.ExtractWordsFromScan -> extractWords()
            is AiStudioIntent.ToggleScannedWord -> _state.update { s ->
                if (s.scanSave == MemorySave.Saving) s
                else s.copy(
                    scanSave = MemorySave.Idle,
                    editingMeanings = s.editingMeanings || s.scannedWords.any {
                        it.de == intent.de && !it.selected && it.fa.isBlank()
                    },
                    scannedWords = s.scannedWords.map {
                        if (it.de == intent.de) it.copy(selected = !it.selected) else it
                    },
                )
            }
            AiStudioIntent.SaveScannedWordsToBag -> saveScannedWords()
            is AiStudioIntent.ToolInputChanged -> _state.update { it.copy(toolWordInput = intent.value, syntaxGroups = emptyList(), toolResultFa = null, mnemonicTerm = null, memoryImage = "", memorySave = MemorySave.Idle) }
            AiStudioIntent.GenerateMnemonic -> generateMnemonic()
            AiStudioIntent.AnalyzeSyntax -> analyzeSyntax()
            AiStudioIntent.GenerateWeeklyDigest -> {
                _state.update { it.copy(mnemonicTerm = null) }
                buildWeeklyDigest()
            }
            is AiStudioIntent.Speak -> viewModelScope.launch { _effect.send(AiStudioEffect.PlayTts(intent.text)) }
            AiStudioIntent.Close -> viewModelScope.launch { _effect.send(AiStudioEffect.NavigateBack) }
        }
    }

    private fun sendRoleplayMessage() {
        val text = _state.value.chatInput.trim()
        if (text.isEmpty() || _state.value.isBusy || !_state.value.consent) return
        val level = preferences.snapshot.value.userLevel
        val correction = GermanLinguistics.checkGermanTextOffline(text).firstOrNull()?.messageFa
        _state.update { it.copy(isBusy = true, consent = false, requestFailed = false) }
        request = viewModelScope.launch {
            val reply = apiClient.requestAi(AiRequestDto(mode = "roleplay", level = level, prompt = text, consent = true)).getOrNull()
            if (!isActive) return@launch
            _state.update { s ->
                if (reply == null) s.copy(isBusy = false, requestFailed = true)
                else s.copy(
                    isBusy = false,
                    chatInput = if (s.chatInput.trim() == text) "" else s.chatInput,
                    messages = s.messages + AiChatMessage(true, text, correctionFa = correction) +
                        AiChatMessage(false, reply.replyDe, reply.replyFa, reply.correctionFa),
                )
            }
        }
    }

    private fun saveCorrection() {
        val draft = _state.value
        val correction = draft.correction ?: return
        if (draft.correctionSave == MemorySave.Saving || draft.correctionSave == MemorySave.Saved) return
        _state.update { it.copy(correctionSave = MemorySave.Saving) }
        viewModelScope.launch {
            val outcome = try {
                leitnerUseCases.addWord(
                    Word(de = correction.phrase, fa = correction.meaning),
                    toBag = false, nowMillis = Clock.System.now().toEpochMilliseconds(),
                )
                MemorySave.Saved
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                MemorySave.Failed
            }
            _state.update { if (it.correction === correction) it.copy(correctionSave = outcome) else it }
        }
    }

    private fun analyzeWriting() {
        val text = _state.value.writingText.trim()
        if (text.isEmpty()) return
        val issues = GermanLinguistics.checkGermanTextOffline(text).map { "⚠️ ${it.messageFa}" }.toMutableList()
        if (_state.value.formalRegister && Regex("\\b(du|dein|dir|dich)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
            issues += "⚠️ لحن رسمی (Sie) انتخاب شده اما از ضمیر دوستانه‌ی «du» استفاده کرده‌ای."
        }
        val correction = correctRequest(text)
        val rewrite = writingSuggestion(correction?.revised ?: text, state.value.formalRegister, state.value.writingKind)
        _state.update {
            it.copy(
                writingIssues = issues,
                writingRewrite = rewrite, correction = correction, correctionSave = MemorySave.Idle,
            )
        }
    }

    private fun loadChoices() {
        request = viewModelScope.launch {
            val words = leitnerRepository.observeAllCards().first().sortedBy { it.card.box }
                .map { it.word.de.trim() }.filter { it.isNotBlank() }.distinct().take(12)
            if (isActive) _state.update { s ->
                if (words == s.choices && words.isNotEmpty()) s
                else s.copy(choices = words, picked = words.take(3).toSet(), noWords = words.isEmpty(),
                    level = preferences.snapshot.value.userLevel.takeIf { it in storyLevels } ?: "A1",
                    consent = false, generatedStoryDe = null, generatedStoryFa = null)
            }
        }
    }

    private fun generateStory() {
        val state = _state.value
        if (state.isBusy || !state.consent || state.picked.isEmpty()) return
        val picked = state.picked.toList()
        val level = state.level
        _state.update { it.copy(isBusy = true, consent = false, requestFailed = false, noWords = false) }
        request = viewModelScope.launch {
            val reply = apiClient.requestAi(AiRequestDto(mode = "story", level = level, prompt = "story", contextWords = picked, consent = true)).getOrNull()
            if (!isActive) return@launch
            _state.update {
                if (reply == null) it.copy(isBusy = false, requestFailed = true)
                else it.copy(
                    isBusy = false,
                    generatedStoryDe = reply.replyDe,
                    generatedStoryFa = reply.replyFa,
                    storyWordsUsed = picked,
                )
            }
        }
    }

    private fun extractWords() {
        val raw = _state.value.scannerRawText.trim()
        if (raw.isEmpty() || state.value.scanSave == MemorySave.Saving) return
        val tokens = Regex("[A-Za-zÄÖÜäöüß]{3,}").findAll(raw).map { it.value }.distinct().take(200)
        val candidates = tokens.mapNotNull { tok ->
            val hit = OfflineDictionaryEngine.lookupExactOrInflected(tok)
            val compound = if (hit == null) GermanLinguistics.splitCompound(tok) else null
            val rule = GermanLinguistics.inferGenderRule(tok)
            when {
                hit != null -> ScannedWordCandidate(hit.entry.lemma, hit.entry.meaningsFa.first(), hit.entry.article)
                compound != null -> ScannedWordCandidate(tok, compound.parts.joinToString(" + ") { it.meaningFa }, compound.inferredArticle)
                tok.first().isUpperCase() -> ScannedWordCandidate(tok, "", rule?.article, selected = false)
                else -> null
            }
        }.distinctBy { it.de.lowercase() }.take(20).toList()
        _state.update {
            it.copy(scannedWords = candidates, editingMeanings = false,
                scanEmpty = candidates.isEmpty(), scanSave = MemorySave.Idle)
        }
    }

    private fun saveScannedWords() {
        val snapshot = state.value
        if (snapshot.scanSave == MemorySave.Saving) return
        val chosen = snapshot.scannedWords.filter { it.selected }
        if (chosen.isEmpty() || chosen.any { it.fa.isBlank() }) return
        _state.update { it.copy(scanSave = MemorySave.Saving) }
        viewModelScope.launch {
            try {
                leitnerUseCases.addWord.addAll(
                    words = chosen.map { Word(de = it.de, fa = it.fa.trim(), article = it.article, tags = listOf("اسکنر AI")) },
                    toBag = true,
                    nowMillis = Clock.System.now().toEpochMilliseconds(),
                )
                _state.update {
                    it.copy(scannedWords = emptyList(), scannerRawText = "", editingMeanings = false, scanSave = MemorySave.Saved)
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                _state.update { it.copy(scanSave = MemorySave.Idle) }
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(scanSave = MemorySave.Failed) }
            }
        }
    }

    private fun saveMemory() {
        val draft = state.value
        val term = draft.mnemonicTerm ?: return
        if (draft.memorySave == MemorySave.Saving || draft.memoryImage.isBlank()) return
        _state.update { it.copy(memorySave = MemorySave.Saving) }
        viewModelScope.launch {
            val result = try {
                val entry = OfflineDictionaryEngine.lookupExactOrInflected(term)?.entry
                val meaning = entry?.meaningsFa?.firstOrNull { it.isNotBlank() }
                var outcome = MemorySave.Missing
                words.withWordTransaction {
                    val target = words.findByGerman(term) ?: entry?.let { words.findByGerman(it.lemma) }
                    val now = Clock.System.now().toEpochMilliseconds()
                    if (target != null && target.deletedAt == null) {
                        val updated = appendMemory(target, draft.memoryImage, now)
                        if (updated != target) words.saveWord(updated)
                        outcome = MemorySave.Saved
                    } else if (target == null && entry != null && meaning != null) {
                        val word = Word(de = entry.lemma, fa = meaning, article = entry.article,
                            ipa = entry.ipa.takeIf { it.isNotBlank() }, createdAt = now, updatedAt = now)
                        words.saveWord(appendMemory(word, draft.memoryImage, now))
                        outcome = MemorySave.Saved
                    }
                }
                outcome
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                MemorySave.Failed
            }
            _state.update {
                if (it.mnemonicTerm == term && it.memoryImage == draft.memoryImage) it.copy(memorySave = result) else it
            }
        }
    }

    private fun generateMnemonic() {
        val w = _state.value.toolWordInput.trim()
        if (w.isEmpty()) return
        val key = "mn:$w"
        val res = responseCache.getOrPut(key) {
            val hit = OfflineDictionaryEngine.lookupExactOrInflected(w)
            val art = hit?.entry?.article ?: GermanLinguistics.inferGenderRule(w)?.article
            val colorCue = when (art) {
                "der" -> "آبی (مذکر · der)"
                "die" -> "قرمز (مؤنث · die)"
                "das" -> "سبز (خنثی · das)"
                else -> "خنثی/فعل"
            }
            "🧠 کدگذاری ذهنی برای «$w»:\n• رنگ جنسیت: $colorCue\n• معنی: ${hit?.entry?.meaningsFa?.joinToString("، ") ?: "واژه‌ی هدف"}\n• تکنیک تصویرسازی: صحنه‌ای با رنگ $colorCue بساز و تلفظ «$w» را به یک تصویر آشنا در فارسی پیوند بزن."
        }
        _state.update { it.copy(toolResultFa = res, syntaxGroups = emptyList(), mnemonicTerm = w) }
    }

    private fun analyzeSyntax() {
        val s = _state.value.toolWordInput.trim()
        if (s.isEmpty()) return
        val breakdown = buildString {
            Regex("[A-Za-zÄÖÜäöüß]+").findAll(s).take(40).forEach { token ->
                val entry = OfflineDictionaryEngine.lookupExactOrInflected(token.value)?.entry
                appendLine(token.value + "  ·  " + (entry?.meaningsFa?.firstOrNull() ?: "—"))
            }
            GermanLinguistics.checkGermanTextOffline(s).forEach { appendLine(it.messageFa) }
        }
        val groups = com.kazemieh.vajehban.linguistics.prepositionalGroups(s)
        _state.update { it.copy(toolResultFa = breakdown, syntaxGroups = groups, mnemonicTerm = null) }
    }

    private fun buildWeeklyDigest() {
        viewModelScope.launch {
            val cards = leitnerRepository.observeAllCards().first()
            val box5 = cards.count { it.card.box == 5 }
            val box1 = cards.count { it.card.box == 1 }
            _state.update {
                it.copy(
                    syntaxGroups = emptyList(),
                    toolResultFa = "📊 گزارش هوشمند هفتگی واژه‌بان:\n" +
                        "• کل لغات لایتنر: ${cards.size.toFa()} (تثبیت‌شده در جعبه ۵: ${box5.toFa()})\n" +
                        "• پیشنهاد ۱: ${box1.toFa()} واژه‌ی جعبه ۱ را امشب در حالت مرور ۵ دقیقه‌ای مرور کن.\n" +
                        "• پیشنهاد ۲: یک سناریوی Roleplay در اداره‌ی مهاجرت برای تقویت Speaking انجام بده.\n" +
                        "• پیشنهاد ۳: ۱۰ تمرین جنسیت (der/die/das) برای تثبیت دقت بالای ۹۰٪.",
                )
            }
        }
    }
}

private fun defaultScenarios() = listOf(
    RoleplayScenario(
        id = "auslaender", title = "اداره‌ی مهاجرت (Anmeldung)", level = "A2",
        openingDe = "Guten Tag! Nehmen Sie bitte Platz. Wobei kann ich Ihnen heute helfen?",
        openingFa = "روز بخیر! لطفاً بفرمایید بنشینید. امروز چطور می‌توانم کمکتان کنم؟",
        goals = listOf("معرفی خود و اعلام هدف ثبت آدرس", "تحویل گذرنامه و فرم", "پرسیدن زمان دریافت تأییدیه"),
        hintDe = "Guten Tag, ich möchte mich anmelden. Hier ist mein Reisepass.",
    ),
    RoleplayScenario(
        id = "townhall", title = "ثبت نشانی در شهرداری", level = "A2",
        openingDe = "Willkommen im Bürgerbüro. Haben Sie einen Termin für die Anmeldung?",
        openingFa = "به دفتر خدمات شهروندی خوش آمدید. برای ثبت نشانی وقت دارید؟",
        goals = listOf("گفتن ساعت قرار", "معرفی خود", "پرسیدن دربارهٔ مدارک"),
        hintDe = "Ja, ich habe um zehn Uhr einen Termin. Welche Unterlagen brauchen Sie?",
    ),
    RoleplayScenario(
        id = "doctor", title = "ویزیت پزشک (Beim Arzt)", level = "A2",
        openingDe = "Hallo! Was führt Sie heute zu mir? Wo haben Sie Schmerzen?",
        openingFa = "سلام! چه مشکلی پیش آمده؟ کجا درد دارید؟",
        goals = listOf("توضیح علائم بیماری", "بیان مدت زمان بیماری", "پرسیدن درباره‌ی نسخه و داروخانه"),
        hintDe = "Ich habe seit zwei Tagen Kopfschmerzen und Fieber.",
    ),
    RoleplayScenario(
        id = "job", title = "مصاحبه‌ی کاری / آزمون Sprechen", level = "B1",
        openingDe = "Willkommen zum Gespräch! Erzählen Sie bitte kurz über sich und Ihre Berufserfahrung.",
        openingFa = "به مصاحبه خوش آمدید! لطفاً کوتاه از خودتان و تجربه‌ی کاری‌تان بگویید.",
        goals = listOf("معرفی تخصص و سابقه", "بیان انگیزه برای کار در آلمان", "پرسیدن سؤال از مصاحبه‌گر"),
        hintDe = "Ich bin Softwareentwickler und arbeite seit fünf Jahren mit mobilen Apps.",
    ),
    RoleplayScenario(
        id = "cafe", title = "سفارش در کافه و رستوران", level = "A1",
        openingDe = "Hallo und herzlich willkommen! Was möchten Sie trinken oder essen?",
        openingFa = "سلام و خوش آمدید! چه چیزی میل دارید بنوشید یا بخورید؟",
        goals = listOf("سفارش نوشیدنی با لحن مؤدبانه", "پرسیدن قیمت", "درخواست صورتحساب"),
        hintDe = "Ich hätte gern eine Tasse Kaffee und ein Stück Kuchen, bitte.",
    ),
)

internal val storyLevels = listOf("A1", "A2", "B1", "B2", "C1", "C2")

internal fun appendMemory(word: Word, image: String, now: Long): Word {
    val note = image.trim()
    val existing = word.mnemonic.orEmpty()
    if (note.isEmpty() || existing == note || existing.endsWith("\n$note")) return word
    return word.copy(mnemonic = listOf(existing, note).filter(String::isNotBlank).joinToString("\n"), updatedAt = now)
}
