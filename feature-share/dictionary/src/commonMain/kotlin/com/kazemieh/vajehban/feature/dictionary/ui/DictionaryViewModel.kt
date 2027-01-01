package com.kazemieh.vajehban.feature.dictionary.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import com.kazemieh.vajehban.linguistics.CompoundSplitResult
import com.kazemieh.vajehban.linguistics.DictEntryModel
import com.kazemieh.vajehban.linguistics.DictExampleSentence
import com.kazemieh.vajehban.linguistics.DictionarySearchHit
import com.kazemieh.vajehban.linguistics.GermanLinguistics
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import com.kazemieh.vajehban.linguistics.OfflineDictionaryIndex
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.kazemieh.vajehban.linguistics.VerbPractice
import com.kazemieh.vajehban.linguistics.practiceTense
import kotlin.time.Clock

enum class DictionaryMode(val labelFa: String) {
    WORDS("واژه‌نامه"),
    EXAMPLES("جملات موازی"),
    BOOKMARKS("نشان‌شده‌ها"),
}

data class FailedDictionarySave(val entry: DictEntryModel, val toBag: Boolean)

data class DictionaryState(
    val saving: Boolean = false,
    val loadingDictionary: Boolean = true,
    val dictionaryLoadFailed: Boolean = false,
    val resultsPage: Int = 0,
    val failedSave: FailedDictionarySave? = null,
    val savedToBag: Boolean = false,
    val savedToLeitner: Boolean = false,
    val expandedDetails: Boolean = false,
    val related: List<DictEntryModel> = emptyList(),
    val historyOnly: Boolean = false,
    val allMatchesVisible: Boolean = false,
    val filtersVisible: Boolean = false,
    val query: String = "",
    val mode: DictionaryMode = DictionaryMode.WORDS,
    val selectedCefr: String = "همه",
    val hits: List<DictionarySearchHit> = OfflineDictionaryEngine.search(""),
    val parallelExamples: List<DictExampleSentence> = OfflineDictionaryEngine.searchParallelExamples(""),
    val compoundResult: CompoundSplitResult? = null,
    val showCompound: Boolean = false,
    val compoundEntry: DictEntryModel? = null,
    val selectedEntry: DictEntryModel? = null,
    val entryTrail: List<Long> = emptyList(),
    val selectedExampleLevel: String? = null,
    val context: ContextFilter = ContextFilter(),
    val savedExamples: Set<String> = emptySet(),
    val failedExample: String? = null,
    val verbPractice: VerbPractice? = null,
    val compoundSaved: Long? = null,
    val compoundFailed: Long? = null,
    val selectedTenseIndex: Int = 0,
    val bookmarkedIds: Set<Long> = emptySet(),
    val recentEntries: List<DictEntryModel> = emptyList(),
    val panel: EntryPanel = EntryPanel.Meaning,
)

enum class ContextSection { Examples, Synonyms, Antonyms }

data class ContextFilter(
    val section: ContextSection = ContextSection.Examples,
    val query: String = "",
    val selected: DictExampleSentence? = null,
) {
    fun matches(text: String): Boolean {
        val normalize = com.kazemieh.vajehban.linguistics.GermanLinguistics::normalizeSearchQuery
        return normalize(text).contains(normalize(query.trim()))
    }
}

enum class EntryPanel { Meaning, Conjugation, Context }

sealed interface DictionaryIntent {
    data class ContextSearch(val query: String) : DictionaryIntent
    data class ContextTab(val section: ContextSection) : DictionaryIntent
    data class SelectExample(val example: DictExampleSentence) : DictionaryIntent
    data class SaveExample(val example: DictExampleSentence) : DictionaryIntent
    data object RetrySave : DictionaryIntent
    data object ToggleDetails : DictionaryIntent
    data object ToggleHistory : DictionaryIntent
    data object ToggleMatches : DictionaryIntent
    data class ResultsPage(val page: Int) : DictionaryIntent
    data object RetryDictionaryLoad : DictionaryIntent
    data object ToggleFilters : DictionaryIntent
    data object ClearHistory : DictionaryIntent
    data class Panel(val panel: EntryPanel) : DictionaryIntent
    data class QueryChanged(val value: String) : DictionaryIntent
    data class ModeSelected(val mode: DictionaryMode) : DictionaryIntent
    data class CefrSelected(val level: String) : DictionaryIntent
    data class OpenEntry(val entry: DictEntryModel) : DictionaryIntent
    data class OpenByLemma(val lemma: String) : DictionaryIntent
    data object CloseDetail : DictionaryIntent
    data class ExampleLevelSelected(val level: String?) : DictionaryIntent
    data object StartVerbPractice : DictionaryIntent
    data class ChooseForm(val form: String) : DictionaryIntent
    data object NextForm : DictionaryIntent
    data object SaveCompound : DictionaryIntent
    data class OpenCompound(val open: Boolean) : DictionaryIntent
    data class TenseSelected(val index: Int) : DictionaryIntent
    data class ToggleBookmark(val entryId: Long) : DictionaryIntent
    data class Speak(val text: String) : DictionaryIntent
    data class AddToLeitner(val entry: DictEntryModel) : DictionaryIntent
    data class AddToBag(val entry: DictEntryModel) : DictionaryIntent
}

sealed interface DictionaryEffect {
    data class PlayTts(val text: String) : DictionaryEffect
    data class ShowToast(val message: String) : DictionaryEffect
}

internal fun DictEntryModel.senseRef() = if (separateSense) "dict-sense:$id" else null

class DictionaryViewModel(
    private val leitnerUseCases: LeitnerUseCaseGroup,
    private val preferences: com.kazemieh.vajehban.preferences.VajehbanPreferences,
    private val bundledDictionary: BundledDictionary,
) : ViewModel() {

    private var dictionary = bundledDictionary.seed
    private val _state = MutableStateFlow(DictionaryState(
        bookmarkedIds = preferences.bookmarkedEntryIds(),
        recentEntries = preferences.recentEntryIds().mapNotNull(dictionary::get),
    ))
    val state: StateFlow<DictionaryState> = _state.asStateFlow()

    private val _effect = Channel<DictionaryEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadDictionary()
        viewModelScope.launch {
            state.map { it.selectedEntry }.distinctUntilChanged().collectLatest { entry ->
                if (entry == null) return@collectLatest
                leitnerUseCases.observeDestinations(
                    entry.lemma, entry.examples.map { it.de }, entry.senseRef(),
                )
                    .catch { if (it !is Exception) throw it /* Keep offline lookup available on read failure. */ }
                    .collect { saved ->
                        _state.update {
                            if (it.selectedEntry?.id != entry.id) it else it.copy(
                                savedToLeitner = saved.inLeitner,
                                savedToBag = saved.inBag,
                                savedExamples = saved.savedExamples,
                            )
                        }
                    }
            }
        }
    }

    fun onIntent(intent: DictionaryIntent) {
        when (intent) {
            DictionaryIntent.ToggleDetails -> _state.update { it.copy(expandedDetails = !it.expandedDetails) }
            DictionaryIntent.ToggleHistory -> _state.update { it.copy(historyOnly = !it.historyOnly) }
            DictionaryIntent.ToggleMatches -> _state.update { it.copy(allMatchesVisible = !it.allMatchesVisible) }
            is DictionaryIntent.ResultsPage -> _state.update { it.copy(resultsPage = intent.page) }
            DictionaryIntent.RetryDictionaryLoad -> loadDictionary()
            DictionaryIntent.ToggleFilters -> _state.update { it.copy(filtersVisible = !it.filtersVisible) }
            is DictionaryIntent.QueryChanged -> updateQuery(intent.value)
            is DictionaryIntent.ModeSelected -> _state.update { it.copy(mode = intent.mode) }
            is DictionaryIntent.CefrSelected -> _state.update { s ->
                s.copy(
                    resultsPage = 0,
                    selectedCefr = intent.level,
                    hits = dictionary.search(s.query, intent.level),
                )
            }
            DictionaryIntent.ClearHistory -> {
                preferences.clearHistory()
                _state.update { it.copy(recentEntries = emptyList()) }
            }
            is DictionaryIntent.ContextSearch -> _state.update {
                it.copy(context = it.context.copy(query = intent.query, selected = null))
            }
            is DictionaryIntent.ContextTab -> _state.update {
                it.copy(context = it.context.copy(section = intent.section, query = ""))
            }
            is DictionaryIntent.SelectExample -> _state.update {
                it.copy(context = it.context.copy(selected = intent.example))
            }
            is DictionaryIntent.SaveExample -> saveExample(intent.example)
            is DictionaryIntent.Panel -> _state.update { it.copy(panel = intent.panel) }
            is DictionaryIntent.OpenEntry -> {
                val recent = preferences.recordEntry(intent.entry.id).mapNotNull(dictionary::get)
                _state.update {
                    val previous = it.selectedEntry?.id?.takeUnless { id -> id == intent.entry.id }
                    it.copy(selectedEntry = intent.entry, expandedDetails = false,
                        entryTrail = if (previous == null) it.entryTrail else (it.entryTrail + previous).takeLast(32),
                        related = dictionary.relatedTo(intent.entry),
                        savedToBag = false, savedToLeitner = false, failedSave = null,
                        savedExamples = emptySet(), failedExample = null, selectedExampleLevel = null, context = ContextFilter(),
                        panel = EntryPanel.Meaning, verbPractice = null, selectedTenseIndex = 0, recentEntries = recent,
                    )
                }
            }
            is DictionaryIntent.OpenByLemma -> {
                val hit = dictionary.lookupExactOrInflected(intent.lemma)
                if (hit != null) {
                    onIntent(DictionaryIntent.OpenEntry(hit.entry))
                } else {
                    updateQuery(intent.lemma)
                    _state.update { it.copy(selectedEntry = null, entryTrail = emptyList(), related = emptyList()) }
                }
            }
            DictionaryIntent.CloseDetail -> _state.update {
                if (it.verbPractice != null) return@update it.copy(verbPractice = null)
                if (it.panel != EntryPanel.Meaning) return@update it.copy(panel = EntryPanel.Meaning)
                val previous = it.entryTrail.lastOrNull()?.let(dictionary::get)
                it.copy(
                    selectedEntry = previous, entryTrail = it.entryTrail.dropLast(1),
                    related = previous?.let(dictionary::relatedTo).orEmpty(),
                    expandedDetails = false, savedToBag = false, savedToLeitner = false, failedSave = null,
                    savedExamples = emptySet(), failedExample = null,
                    selectedExampleLevel = null, selectedTenseIndex = 0,
                )
            }
            is DictionaryIntent.ExampleLevelSelected -> _state.update { it.copy(selectedExampleLevel = intent.level) }
            DictionaryIntent.StartVerbPractice -> _state.update { state ->
                if (state.panel != EntryPanel.Conjugation) state
                else state.copy(verbPractice = state.selectedEntry?.practiceTense(state.selectedTenseIndex))
            }
            is DictionaryIntent.ChooseForm -> _state.update { it.copy(verbPractice = it.verbPractice?.choose(intent.form)) }
            DictionaryIntent.NextForm -> _state.update { it.copy(verbPractice = it.verbPractice?.advance()) }
            is DictionaryIntent.OpenCompound -> _state.update { it.copy(showCompound = intent.open) }
            DictionaryIntent.SaveCompound -> state.value.compoundEntry?.let {
                if (it.id != state.value.compoundSaved) saveEntry(it, toBag = true, compound = true)
            }
            is DictionaryIntent.TenseSelected -> _state.update { it.copy(selectedTenseIndex = intent.index) }
            is DictionaryIntent.ToggleBookmark -> {
                val ids = preferences.toggleBookmark(intent.entryId)
                _state.update { it.copy(bookmarkedIds = ids) }
            }
            is DictionaryIntent.Speak -> viewModelScope.launch { _effect.send(DictionaryEffect.PlayTts(intent.text)) }
            is DictionaryIntent.AddToLeitner -> saveEntry(intent.entry, toBag = false)
            DictionaryIntent.RetrySave -> {
                val current = state.value
                current.failedSave?.takeIf { it.entry.id == current.selectedEntry?.id }?.let {
                    saveEntry(it.entry, it.toBag)
                }
            }
            is DictionaryIntent.AddToBag -> saveEntry(intent.entry, toBag = true)
        }
    }

    private fun loadDictionary() {
        viewModelScope.launch {
            _state.update { it.copy(loadingDictionary = true, dictionaryLoadFailed = false) }
            try {
                dictionary = bundledDictionary.load()
                _state.update { current ->
                    current.copy(
                        loadingDictionary = false,
                        hits = dictionary.search(current.query, current.selectedCefr),
                        compoundEntry = current.compoundResult?.original?.let(dictionary::findExactEntry),
                        recentEntries = preferences.recentEntryIds().mapNotNull(dictionary::get),
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(loadingDictionary = false, dictionaryLoadFailed = true) }
            }
        }
    }

    private fun updateQuery(q: String) {
        val compound = GermanLinguistics.splitCompound(q)
        _state.update { s ->
            s.copy(
                query = q,
                allMatchesVisible = false,
                resultsPage = 0,
                hits = dictionary.search(q, s.selectedCefr),
                parallelExamples = OfflineDictionaryEngine.searchParallelExamples(q),
                compoundResult = compound,
                compoundEntry = compound?.original?.let(dictionary::findExactEntry),
            )
        }
    }

    private fun saveExample(example: DictExampleSentence) {
        val current = state.value
        if (current.saving || example.de in current.savedExamples || current.panel != EntryPanel.Context ||
            current.selectedEntry?.examples?.contains(example) != true) return
        _state.update { it.copy(saving = true, failedExample = null) }
        viewModelScope.launch {
            try {
                leitnerUseCases.addWord(
                    Word(de = example.de, fa = example.fa), toBag = false,
                    nowMillis = Clock.System.now().toEpochMilliseconds(),
                )
                _state.update {
                    if (it.selectedEntry?.id == current.selectedEntry.id) it.copy(savedExamples = it.savedExamples + example.de)
                    else it
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update {
                    if (it.selectedEntry?.id == current.selectedEntry.id) it.copy(failedExample = example.de)
                    else it
                }
            } finally {
                _state.update { it.copy(saving = false) }
            }
        }
    }

    private fun saveEntry(entry: DictEntryModel, toBag: Boolean, compound: Boolean = false) {
        val current = state.value
        if (current.saving) return
        if (!compound && current.selectedEntry?.id == entry.id &&
            (if (toBag) current.savedToBag else current.savedToLeitner)) return
        _state.update { it.copy(saving = true, failedSave = null, compoundFailed = null) }
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toEpochMilliseconds()
                val firstExample = entry.examples.firstOrNull()
                leitnerUseCases.addWord(
                    word = Word(
                        de = entry.lemma,
                        fa = entry.meaningsFa.firstOrNull().orEmpty(),
                        article = entry.article,
                        plural = entry.plural,
                        ipa = entry.ipa,
                        exampleDe = firstExample?.de,
                        exampleFa = firstExample?.fa,
                        tags = listOf(entry.cefrLevel, "دیکشنری").filter { it.isNotBlank() },
                        sourceRef = entry.senseRef() ?: "dict:${entry.id}",
                    ),
                    toBag = toBag,
                    nowMillis = now,
                )
                _state.update {
                    when {
                        compound -> it.copy(compoundSaved = entry.id)
                        it.selectedEntry?.id == entry.id -> if (toBag) it.copy(savedToBag = true) else it.copy(savedToLeitner = true)
                        else -> it
                    }
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update {
                    when {
                        compound -> it.copy(compoundFailed = entry.id)
                        it.selectedEntry?.id == entry.id -> it.copy(failedSave = FailedDictionarySave(entry, toBag))
                        else -> it
                    }
                }
            } finally {
                _state.update { it.copy(saving = false) }
            }
        }
    }
}

private fun OfflineDictionaryIndex.findExactEntry(lemma: String): DictEntryModel? =
    lookupCandidates(lemma).firstOrNull { it.entry.lemma.equals(lemma, ignoreCase = true) }?.entry
