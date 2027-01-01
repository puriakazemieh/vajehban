package com.kazemieh.vajehban.feature.addword.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import com.kazemieh.vajehban.domain.usecase.splitGermanNoun
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import com.kazemieh.vajehban.domain.usecase.ImportColumns

enum class AddWordTab { MANUAL, BULK }
enum class WordDestination { LEITNER, BAG }

data class BulkCandidate(
    val de: String,
    val fa: String,
    val article: String? = null,
    val category: String,
)

data class AddWordState(
    val extra: Boolean = false,
    val selection: String = "",
    val quickMode: Boolean = false,
    val missingTerm: Boolean = false,
    val activeTab: AddWordTab = AddWordTab.MANUAL,
    val destination: WordDestination = WordDestination.LEITNER,
    val german: String = "",
    val persian: String = "",
    val selectedArticle: String? = null,
    val exampleDe: String = "",
    val mnemonic: String = "",
    val tagInput: String = "",
    val selectedCategory: String = "افعال",
    val bulkCandidates: List<BulkCandidate> = defaultBulkCandidates(),
    val selectedBulkDe: Set<String> = emptySet(),
    val columns: ImportColumns = ImportColumns(),
    val pasted: String = "",
    val preview: com.kazemieh.vajehban.domain.usecase.WordImportPreview = com.kazemieh.vajehban.domain.usecase.WordImportPreview(),
    val saveFailed: Boolean = false,
    val completedCount: Int = 0,
    val isSaving: Boolean = false,
) {
    val parsedTerm: Pair<String?, String>
        get() {
            val (article, term) = splitGermanNoun(german)
            return (selectedArticle ?: article) to term
        }
    val canSaveManual: Boolean
        get() = german.isNotBlank() && persian.isNotBlank()
    val filteredCandidates: List<BulkCandidate>
        get() = bulkCandidates.filter { it.category == selectedCategory }
}

sealed interface AddWordIntent {
    data object Pronounce : AddWordIntent
    data object ToggleExtra : AddWordIntent
    data class Quick(val selection: String) : AddWordIntent
    data class Suggest(val term: String) : AddWordIntent
    data class SetTab(val tab: AddWordTab) : AddWordIntent
    data class SetDestination(val dest: WordDestination) : AddWordIntent
    data class GermanChanged(val value: String) : AddWordIntent
    data class PersianChanged(val value: String) : AddWordIntent
    data class ArticleSelected(val article: String?) : AddWordIntent
    data class ExampleChanged(val value: String) : AddWordIntent
    data class MnemonicChanged(val value: String) : AddWordIntent
    data class TagChanged(val value: String) : AddWordIntent
    data class CategorySelected(val category: String) : AddWordIntent
    data class ToggleBulkItem(val de: String) : AddWordIntent
    data object SaveManual : AddWordIntent
    data class Paste(val text: String) : AddWordIntent
    data class MapColumn(val target: Int, val source: Int) : AddWordIntent
    data object SaveBulk : AddWordIntent
    data object Close : AddWordIntent
}

sealed interface AddWordEffect {
    data class Pronounce(val text: String) : AddWordEffect
    data class SavedWord(val term: String, val destination: WordDestination) : AddWordEffect
    data class SavedBatch(val count: Int, val destination: WordDestination) : AddWordEffect
    data object NavigateBack : AddWordEffect
}

class AddWordViewModel(
    private val useCases: LeitnerUseCaseGroup,
) : ViewModel() {

    private val _state = MutableStateFlow(AddWordState())
    val state: StateFlow<AddWordState> = _state.asStateFlow()

    private val _effect = Channel<AddWordEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun setInitialDestination(dest: String) {
        val target = if (dest == "bag") WordDestination.BAG else WordDestination.LEITNER
        _state.update { it.copy(destination = target) }
    }

    fun onIntent(intent: AddWordIntent) {
        if (state.value.isSaving && intent != AddWordIntent.Close) return
        when (intent) {
            AddWordIntent.Pronounce -> {
                val draft = state.value
                if (draft.german.isNotBlank()) {
                    val (article, noun) = draft.parsedTerm
                    val term = listOfNotNull(article, noun).joinToString(" ")
                    viewModelScope.launch { _effect.send(AddWordEffect.Pronounce(term)) }
                }
            }
            AddWordIntent.ToggleExtra -> _state.update { it.copy(extra = !it.extra) }
            is AddWordIntent.Quick -> {
                if (!state.value.quickMode || state.value.selection != intent.selection) {
                    _state.value = AddWordState(quickMode = true, selection = intent.selection, destination = WordDestination.BAG)
                    val term = quickTerm(intent.selection)
                    if (term.isNotBlank()) onIntent(AddWordIntent.Suggest(term))
                }
            }
            is AddWordIntent.Suggest -> {
                val hit = com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine.lookupExactOrInflected(intent.term)?.entry
                _state.update { it.copy(german = hit?.lemma ?: intent.term, persian = hit?.meaningsFa?.firstOrNull().orEmpty(),
                    selectedArticle = hit?.article, missingTerm = hit == null && intent.term.isNotBlank(), saveFailed = false) }
            }
            is AddWordIntent.SetTab -> _state.update {
                if (it.activeTab == intent.tab) it else it.copy(activeTab = intent.tab, saveFailed = false, completedCount = 0)
            }
            is AddWordIntent.SetDestination -> _state.update { it.copy(destination = intent.dest) }
            is AddWordIntent.GermanChanged -> _state.update { it.copy(german = intent.value, selectedArticle = if (it.quickMode) null else it.selectedArticle, missingTerm = false, saveFailed = false) }
            is AddWordIntent.PersianChanged -> _state.update { it.copy(persian = intent.value) }
            is AddWordIntent.ArticleSelected -> _state.update {
                it.copy(selectedArticle = if (it.selectedArticle == intent.article) null else intent.article)
            }
            is AddWordIntent.ExampleChanged -> _state.update { it.copy(exampleDe = intent.value) }
            is AddWordIntent.MnemonicChanged -> _state.update { it.copy(mnemonic = intent.value) }
            is AddWordIntent.TagChanged -> _state.update { it.copy(tagInput = intent.value) }
            is AddWordIntent.CategorySelected -> _state.update { it.copy(selectedCategory = intent.category) }
            is AddWordIntent.ToggleBulkItem -> _state.update { s ->
                val next = if (intent.de in s.selectedBulkDe) s.selectedBulkDe - intent.de else s.selectedBulkDe + intent.de
                s.copy(selectedBulkDe = next)
            }
            AddWordIntent.SaveManual -> saveManual()
            is AddWordIntent.Paste -> if (!_state.value.isSaving) {
                val preview = useCases.previewImport(intent.text, _state.value.columns)
                _state.update { it.copy(pasted = intent.text, preview = preview, saveFailed = false) }
            }
            is AddWordIntent.MapColumn -> _state.update { state ->
                if (state.isSaving || state.saveFailed) state else {
                    val mapping = state.columns.assign(intent.target, intent.source)
                    state.copy(columns = mapping, preview = useCases.previewImport(state.pasted, mapping))
                }
            }
            AddWordIntent.SaveBulk -> saveBulk()
            AddWordIntent.Close -> viewModelScope.launch { _effect.send(AddWordEffect.NavigateBack) }
        }
    }

    private fun saveManual() {
        val s = _state.value
        if (!s.canSaveManual || s.isSaving) return
        _state.update { it.copy(isSaving = true, saveFailed = false, completedCount = 0) }
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toEpochMilliseconds()
                val (article, noun) = s.parsedTerm
                val tags = s.tagInput.split(",", "،").map { it.trim() }.filter { it.isNotEmpty() }
                useCases.addWord(
                    word = Word(
                        de = noun,
                        fa = s.persian.trim(),
                        article = article,
                        exampleDe = s.exampleDe.trim().ifEmpty { null },
                        mnemonic = s.mnemonic.trim().ifEmpty { null },
                        tags = tags,
                    ),
                    toBag = s.destination == WordDestination.BAG,
                    nowMillis = now,
                )
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                _state.update { it.copy(isSaving = false) }
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(isSaving = false, saveFailed = true) }
                return@launch
            }
            _state.update { it.copy(isSaving = false, german = "", persian = "", exampleDe = "", mnemonic = "", selection = "", selectedArticle = null, tagInput = "") }
            _effect.send(AddWordEffect.SavedWord(s.german.trim(), s.destination))
            _effect.send(AddWordEffect.NavigateBack)
        }
    }

    private fun saveBulk() {
        val s = _state.value
        if (s.isSaving) return
        val toAdd = if (s.pasted.isNotBlank()) {
            if (s.preview.invalidLines.isNotEmpty()) return
            s.preview.words
        } else {
            s.bulkCandidates.filter { it.de in s.selectedBulkDe }.map {
                Word(de = it.de, fa = it.fa, article = it.article, tags = listOf(it.category))
            }
        }
        if (toAdd.isEmpty()) return
        _state.update { it.copy(isSaving = true, saveFailed = false, completedCount = 0) }
        viewModelScope.launch {
            val now = Clock.System.now().toEpochMilliseconds()
            var completed = 0
            try {
                if (s.preview.isWordBackup) {
                    useCases.addWord.addAll(toAdd, toBag = s.destination == WordDestination.BAG, nowMillis = now)
                    completed = toAdd.size
                } else {
                    for (word in toAdd) {
                        useCases.addWord(word, toBag = s.destination == WordDestination.BAG, nowMillis = now)
                        completed++
                    }
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                _state.update { it.copy(isSaving = false) }
                throw cancelled
            } catch (_: Exception) {
                // Retry from the first unconfirmed row. Keep the original quoting and optional examples.
                val remainder = if (s.preview.isWordBackup) s.pasted else s.preview.sourceRows.drop(completed).joinToString("\n")
                _state.update {
                    it.copy(
                        isSaving = false, saveFailed = true, completedCount = completed,
                        pasted = remainder, preview = useCases.previewImport(remainder, s.columns),
                        selectedBulkDe = if (s.pasted.isBlank()) toAdd.drop(completed).map { word -> word.de }.toSet()
                            else s.selectedBulkDe,
                    )
                }
                return@launch
            }
            _state.update { it.copy(isSaving = false, selectedBulkDe = emptySet(), pasted = "", columns = ImportColumns(), preview = useCases.previewImport("")) }
            _effect.send(AddWordEffect.SavedBatch(toAdd.size, s.destination))
            _effect.send(AddWordEffect.NavigateBack)
        }
    }
}

private fun defaultBulkCandidates() = listOf(
    BulkCandidate("sprechen", "صحبت کردن", null, "افعال"),
    BulkCandidate("verstehen", "فهمیدن", null, "افعال"),
    BulkCandidate("arbeiten", "کار کردن", null, "افعال"),
    BulkCandidate("wohnen", "زندگی کردن", null, "افعال"),
    BulkCandidate("kaufen", "خریدن", null, "افعال"),
    BulkCandidate("Flughafen", "فرودگاه", "der", "سفر"),
    BulkCandidate("Fahrkarte", "بلیط", "die", "سفر"),
    BulkCandidate("Gepäck", "چمدان", "das", "سفر"),
    BulkCandidate("Bahnhof", "ایستگاه قطار", "der", "سفر"),
    BulkCandidate("Brot", "نان", "das", "غذا"),
    BulkCandidate("Kaffee", "قهوه", "der", "غذا"),
    BulkCandidate("Milch", "شیر", "die", "غذا"),
    BulkCandidate("Apfel", "سیب", "der", "غذا"),
    BulkCandidate("Antrag", "درخواست اداری", "der", "مهاجرت"),
    BulkCandidate("Termin", "وقت ملاقات", "der", "مهاجرت"),
    BulkCandidate("Anmeldung", "ثبت‌نام محل سکونت", "die", "مهاجرت"),
    BulkCandidate("Ausweis", "کارت شناسایی", "der", "مهاجرت"),
)

private val quickToken = Regex("[A-Za-zäöüÄÖÜßẞ]+(?:[-‐‑][A-Za-zäöüÄÖÜßẞ]+)*")

internal fun quickWords(text: String): List<String> =
    quickToken.findAll(text).map { it.value.replace('‐', '-').replace('‑', '-') }
        .distinct().take(32).toList()

internal fun quickTerm(text: String): String {
    val tokens = quickWords(text)
    return when {
        tokens.size == 1 -> tokens.first()
        tokens.size == 2 && tokens.first().lowercase() in setOf("der", "die", "das") -> tokens.last()
        else -> ""
    }
}
