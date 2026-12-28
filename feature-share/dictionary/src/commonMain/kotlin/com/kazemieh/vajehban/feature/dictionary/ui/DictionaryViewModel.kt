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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

enum class DictionaryMode(val labelFa: String) {
    WORDS("واژه‌نامه"),
    EXAMPLES("جملات موازی"),
    BOOKMARKS("نشان‌شده‌ها"),
}

data class DictionaryState(
    val query: String = "",
    val mode: DictionaryMode = DictionaryMode.WORDS,
    val selectedCefr: String = "همه",
    val hits: List<DictionarySearchHit> = OfflineDictionaryEngine.search(""),
    val parallelExamples: List<DictExampleSentence> = OfflineDictionaryEngine.searchParallelExamples(""),
    val compoundResult: CompoundSplitResult? = null,
    val selectedEntry: DictEntryModel? = null,
    val selectedExampleLevel: String = "همه",
    val selectedTenseIndex: Int = 0,
    val bookmarkedIds: Set<Long> = setOf(1L, 5L),
    val recentQueries: List<String> = listOf("gehen", "Entscheidung", "Krankenhaus"),
)

sealed interface DictionaryIntent {
    data class QueryChanged(val value: String) : DictionaryIntent
    data class ModeSelected(val mode: DictionaryMode) : DictionaryIntent
    data class CefrSelected(val level: String) : DictionaryIntent
    data class OpenEntry(val entry: DictEntryModel) : DictionaryIntent
    data class OpenByLemma(val lemma: String) : DictionaryIntent
    data object CloseDetail : DictionaryIntent
    data class ExampleLevelSelected(val level: String) : DictionaryIntent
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

class DictionaryViewModel(
    private val leitnerUseCases: LeitnerUseCaseGroup,
) : ViewModel() {

    private val _state = MutableStateFlow(DictionaryState())
    val state: StateFlow<DictionaryState> = _state.asStateFlow()

    private val _effect = Channel<DictionaryEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: DictionaryIntent) {
        when (intent) {
            is DictionaryIntent.QueryChanged -> updateQuery(intent.value)
            is DictionaryIntent.ModeSelected -> _state.update { it.copy(mode = intent.mode) }
            is DictionaryIntent.CefrSelected -> _state.update { s ->
                s.copy(
                    selectedCefr = intent.level,
                    hits = OfflineDictionaryEngine.search(s.query, intent.level),
                )
            }
            is DictionaryIntent.OpenEntry -> _state.update { s ->
                val nextRecent = (listOf(intent.entry.lemma) + s.recentQueries).distinct().take(6)
                s.copy(selectedEntry = intent.entry, selectedExampleLevel = "همه", selectedTenseIndex = 0, recentQueries = nextRecent)
            }
            is DictionaryIntent.OpenByLemma -> {
                val hit = OfflineDictionaryEngine.lookupExactOrInflected(intent.lemma)
                if (hit != null) {
                    onIntent(DictionaryIntent.OpenEntry(hit.entry))
                } else {
                    updateQuery(intent.lemma)
                    _state.update { it.copy(selectedEntry = null) }
                }
            }
            DictionaryIntent.CloseDetail -> _state.update { it.copy(selectedEntry = null) }
            is DictionaryIntent.ExampleLevelSelected -> _state.update { it.copy(selectedExampleLevel = intent.level) }
            is DictionaryIntent.TenseSelected -> _state.update { it.copy(selectedTenseIndex = intent.index) }
            is DictionaryIntent.ToggleBookmark -> _state.update { s ->
                val next = if (intent.entryId in s.bookmarkedIds) s.bookmarkedIds - intent.entryId else s.bookmarkedIds + intent.entryId
                s.copy(bookmarkedIds = next)
            }
            is DictionaryIntent.Speak -> viewModelScope.launch { _effect.send(DictionaryEffect.PlayTts(intent.text)) }
            is DictionaryIntent.AddToLeitner -> saveEntry(intent.entry, toBag = false)
            is DictionaryIntent.AddToBag -> saveEntry(intent.entry, toBag = true)
        }
    }

    private fun updateQuery(q: String) {
        _state.update { s ->
            s.copy(
                query = q,
                hits = OfflineDictionaryEngine.search(q, s.selectedCefr),
                parallelExamples = OfflineDictionaryEngine.searchParallelExamples(q),
                compoundResult = GermanLinguistics.splitCompound(q),
            )
        }
    }

    private fun saveEntry(entry: DictEntryModel, toBag: Boolean) {
        viewModelScope.launch {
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
                    tags = listOf(entry.cefrLevel, "دیکشنری"),
                    sourceRef = "dict:${entry.id}",
                ),
                toBag = toBag,
                nowMillis = now,
            )
            val dest = if (toBag) "کیف لغت" else "جعبه ۱ لایتنر"
            _effect.send(DictionaryEffect.ShowToast("«${entry.lemma}» به $dest اضافه شد"))
        }
    }
}
