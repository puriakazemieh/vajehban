package com.kazemieh.vajehban.feature.aichat.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import com.kazemieh.vajehban.linguistics.GermanLinguistics
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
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
import kotlinx.coroutines.launch
import kotlin.time.Clock

enum class AiStudioTab(val labelFa: String) {
    ROLEPLAY("هم‌صحبت AI"),
    WRITING("مربی نگارش"),
    STORY("قصه‌ساز"),
    SCANNER("اسکنر کتاب"),
    TOOLS("ابزارها ✨"),
}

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

data class AiStudioState(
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
    val formalRegister: Boolean = true,
    val writingScore: Int? = null,
    val writingIssues: List<String> = emptyList(),
    val writingRewrite: String? = null,
    // Story generator
    val generatedStoryDe: String? = null,
    val generatedStoryFa: String? = null,
    val storyWordsUsed: List<String> = emptyList(),
    // Scanner / OCR text extractor
    val scannerRawText: String = "",
    val scannedWords: List<ScannedWordCandidate> = emptyList(),
    // Tools (Mnemonic / Syntax breakdown / Pronunciation / Picture challenge)
    val toolWordInput: String = "",
    val toolResultFa: String? = null,
    val dailyQuotaRemaining: Int = 15,
)

sealed interface AiStudioIntent {
    data class SelectTab(val tab: AiStudioTab) : AiStudioIntent
    data class SelectScenario(val scenario: RoleplayScenario) : AiStudioIntent
    data class ChatInputChanged(val value: String) : AiStudioIntent
    data object UseHint : AiStudioIntent
    data object SendChat : AiStudioIntent
    data class WritingChanged(val value: String) : AiStudioIntent
    data object ToggleRegister : AiStudioIntent
    data object AnalyzeWriting : AiStudioIntent
    data object GeneratePersonalizedStory : AiStudioIntent
    data class ScannerTextChanged(val value: String) : AiStudioIntent
    data object ExtractWordsFromScan : AiStudioIntent
    data class ToggleScannedWord(val de: String) : AiStudioIntent
    data object SaveScannedWordsToBag : AiStudioIntent
    data class ToolInputChanged(val value: String) : AiStudioIntent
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

    fun onIntent(intent: AiStudioIntent) {
        when (intent) {
            is AiStudioIntent.SelectTab -> _state.update { it.copy(activeTab = intent.tab) }
            is AiStudioIntent.SelectScenario -> _state.update {
                it.copy(
                    selectedScenario = intent.scenario,
                    completedGoals = emptySet(),
                    messages = listOf(AiChatMessage(false, intent.scenario.openingDe, intent.scenario.openingFa)),
                )
            }
            is AiStudioIntent.ChatInputChanged -> _state.update { it.copy(chatInput = intent.value) }
            AiStudioIntent.UseHint -> _state.update { it.copy(chatInput = it.selectedScenario.hintDe) }
            AiStudioIntent.SendChat -> sendRoleplayMessage()
            is AiStudioIntent.WritingChanged -> _state.update { it.copy(writingText = intent.value) }
            AiStudioIntent.ToggleRegister -> _state.update { it.copy(formalRegister = !it.formalRegister) }
            AiStudioIntent.AnalyzeWriting -> analyzeWriting()
            AiStudioIntent.GeneratePersonalizedStory -> generateStory()
            is AiStudioIntent.ScannerTextChanged -> _state.update { it.copy(scannerRawText = intent.value) }
            AiStudioIntent.ExtractWordsFromScan -> extractWords()
            is AiStudioIntent.ToggleScannedWord -> _state.update { s ->
                s.copy(scannedWords = s.scannedWords.map { if (it.de == intent.de) it.copy(selected = !it.selected) else it })
            }
            AiStudioIntent.SaveScannedWordsToBag -> saveScannedWords()
            is AiStudioIntent.ToolInputChanged -> _state.update { it.copy(toolWordInput = intent.value) }
            AiStudioIntent.GenerateMnemonic -> generateMnemonic()
            AiStudioIntent.AnalyzeSyntax -> analyzeSyntax()
            AiStudioIntent.GenerateWeeklyDigest -> buildWeeklyDigest()
            is AiStudioIntent.Speak -> viewModelScope.launch { _effect.send(AiStudioEffect.PlayTts(intent.text)) }
            AiStudioIntent.Close -> viewModelScope.launch { _effect.send(AiStudioEffect.NavigateBack) }
        }
    }

    private fun sendRoleplayMessage() {
        val text = _state.value.chatInput.trim()
        if (text.isEmpty() || _state.value.isBusy) return
        val level = preferences.snapshot.value.userLevel
        val offlineIssues = GermanLinguistics.checkGermanTextOffline(text)
        val userCorrection = offlineIssues.firstOrNull()?.messageFa
        _state.update { s ->
            val nextGoalIdx = s.completedGoals.size.coerceAtMost(s.selectedScenario.goals.lastIndex)
            s.copy(
                messages = s.messages + AiChatMessage(true, text, correctionFa = userCorrection),
                chatInput = "",
                isBusy = true,
                completedGoals = s.completedGoals + nextGoalIdx,
                dailyQuotaRemaining = (s.dailyQuotaRemaining - 1).coerceAtLeast(0),
            )
        }
        viewModelScope.launch {
            val remote = apiClient.requestAi(AiRequestDto(mode = "roleplay", level = level, prompt = text)).getOrNull()
            val replyDe = remote?.replyDe ?: when (_state.value.selectedScenario.id) {
                "auslaender" -> "Vielen Dank! Ich prüfe Ihre Unterlagen. Wann sind Sie in diese Wohnung eingezogen?"
                "doctor" -> "Seit wann haben Sie diese Schmerzen? Haben Sie auch Fieber?"
                "job" -> "Sehr interessant! Welche Erfahrungen bringen Sie für diese Position mit?"
                else -> "Sehr gern! Möchten Sie noch etwas bestellen oder die Rechnung haben?"
            }
            val replyFa = remote?.replyFa ?: "پاسخ مربی هوش مصنوعی (حالت آفلاین هوشمند فعال است)"
            _state.update { s ->
                s.copy(
                    isBusy = false,
                    messages = s.messages + AiChatMessage(false, replyDe, replyFa, remote?.correctionFa),
                )
            }
        }
    }

    private fun analyzeWriting() {
        val text = _state.value.writingText.trim()
        if (text.isEmpty()) return
        val issues = GermanLinguistics.checkGermanTextOffline(text).map { "⚠️ ${it.messageFa}" }.toMutableList()
        if (_state.value.formalRegister && Regex("\\b(du|dein|dir|dich)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
            issues += "⚠️ لحن رسمی (Sie) انتخاب شده اما از ضمیر دوستانه‌ی «du» استفاده کرده‌ای."
        }
        val score = (95 - issues.size * 14).coerceIn(45, 98)
        val rewrite = if (_state.value.formalRegister && !text.startsWith("Sehr geehrte")) {
            "Sehr geehrte Damen und Herren,\n${text.replaceFirstChar { it.uppercaseChar() }}\nMit freundlichen Grüßen"
        } else {
            text.replaceFirstChar { it.uppercaseChar() }
        }
        _state.update {
            it.copy(
                writingScore = score,
                writingIssues = issues.ifEmpty { listOf("✅ هیچ خطای ساختاری یافت نشد! نمره در سطح استاندارد گوته/تلک عالی است.") },
                writingRewrite = rewrite,
            )
        }
    }

    private fun generateStory() {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val cards = leitnerRepository.observeAllCards().first()
            val picked = cards.sortedBy { it.card.box }.take(6).map { it.word.de }
                .ifEmpty { listOf("Haus", "Wasser", "Freund", "Zeit", "Arbeit", "Buch") }
            val level = preferences.snapshot.value.userLevel
            val remote = apiClient.requestAi(AiRequestDto(mode = "story", level = level, prompt = "story", contextWords = picked)).getOrNull()
            val de = remote?.replyDe
                ?: "Am Morgen wacht Ali in seinem ${picked.getOrElse(0) { "Haus" }} auf und trinkt ein Glas ${picked.getOrElse(1) { "Wasser" }}. Danach geht er zur ${picked.getOrElse(4) { "Arbeit" }}. Am Nachmittag hat er genug ${picked.getOrElse(3) { "Zeit" }} und trifft seinen ${picked.getOrElse(2) { "Freund" }}. Zusammen lesen sie ein interessantes ${picked.getOrElse(5) { "Buch" }}."
            val fa = remote?.replyFa
                ?: "این داستان کوتاه سطح $level دقیقاً با ${picked.size.toFa()} واژه‌ی موعددار جعبه‌ی لایتنر تو ساخته شد تا لغت‌ها در بافت واقعی تثبیت شوند."
            _state.update {
                it.copy(
                    isBusy = false,
                    generatedStoryDe = de,
                    generatedStoryFa = fa,
                    storyWordsUsed = picked,
                )
            }
        }
    }

    private fun extractWords() {
        val raw = _state.value.scannerRawText.trim()
        if (raw.isEmpty()) return
        val tokens = Regex("[A-Za-zÄÖÜäöüß]{3,}").findAll(raw).map { it.value }.distinct().take(20).toList()
        val candidates = tokens.mapNotNull { tok ->
            val hit = OfflineDictionaryEngine.lookupExactOrInflected(tok)
            val compound = if (hit == null) GermanLinguistics.splitCompound(tok) else null
            val rule = GermanLinguistics.inferGenderRule(tok)
            when {
                hit != null -> ScannedWordCandidate(hit.entry.lemma, hit.entry.meaningsFa.first(), hit.entry.article)
                compound != null -> ScannedWordCandidate(tok, compound.parts.joinToString(" + ") { it.meaningFa }, compound.inferredArticle)
                tok.first().isUpperCase() -> ScannedWordCandidate(tok, "اسم استخراج‌شده از متن", rule?.article)
                else -> null
            }
        }.distinctBy { it.de.lowercase() }
        _state.update { it.copy(scannedWords = candidates) }
        viewModelScope.launch {
            _effect.send(AiStudioEffect.ShowToast("${candidates.size.toFa()} واژه‌ی آلمانی استخراج شد"))
        }
    }

    private fun saveScannedWords() {
        val chosen = _state.value.scannedWords.filter { it.selected }
        if (chosen.isEmpty()) return
        viewModelScope.launch {
            val now = Clock.System.now().toEpochMilliseconds()
            chosen.forEach { w ->
                leitnerUseCases.addWord(Word(de = w.de, fa = w.fa, article = w.article, tags = listOf("اسکنر AI")), toBag = true, nowMillis = now)
            }
            _effect.send(AiStudioEffect.ShowToast("${chosen.size.toFa()} واژه به کیف لغت اضافه شد"))
            _state.update { it.copy(scannedWords = emptyList(), scannerRawText = "") }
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
        _state.update { it.copy(toolResultFa = res) }
    }

    private fun analyzeSyntax() {
        val s = _state.value.toolWordInput.trim()
        if (s.isEmpty()) return
        val tokens = s.split(" ").filter { it.isNotBlank() }
        val hasNebensatz = tokens.any { it.lowercase() in setOf("weil", "dass", "obwohl", "wenn") }
        val breakdown = buildString {
            appendLine("🔍 تحلیل ساختاری جمله:")
            appendLine("• جایگاه ۱ (فاعل/قید): ${tokens.firstOrNull().orEmpty()}")
            appendLine("• جایگاه ۲ (فعل اصلی): ${tokens.getOrNull(1).orEmpty()}")
            if (hasNebensatz) appendLine("• تشخیص جمله‌ی پیرو (Nebensatz): فعل به انتهای جمله رفته است.")
            val issues = GermanLinguistics.checkGermanTextOffline(s)
            if (issues.isNotEmpty()) {
                issues.forEach { appendLine("⚠️ ${it.messageFa}") }
            } else {
                appendLine("✅ ترتیب اجزای جمله استاندارد است.")
            }
        }
        _state.update { it.copy(toolResultFa = breakdown) }
    }

    private fun buildWeeklyDigest() {
        viewModelScope.launch {
            val cards = leitnerRepository.observeAllCards().first()
            val box5 = cards.count { it.card.box == 5 }
            val box1 = cards.count { it.card.box == 1 }
            _state.update {
                it.copy(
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
