package com.kazemieh.vajehban.feature.library.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.KnownLexeme
import com.kazemieh.vajehban.common.model.LexemeStatus
import com.kazemieh.vajehban.domain.repository.StatsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

enum class LibraryCategory {
    GRAMMAR,
    READING,
    AUDIO,
    BOOKS,
    VIDEO,
    NOTES,
    PRACTICE,
    AI,
}

data class LibraryState(
    val activeCategory: LibraryCategory? = null,
    val listQuery: String = "",
    val resourceQuery: String = "",
    val grammarQuery: String = "",
    val selectedGrammar: GrammarTopicUi? = null,
    val stories: List<ReadingStoryUi> = LibraryCatalog.stories,
    val selectedStory: ReadingStoryUi? = null,
    val bilingualParallel: Boolean = true,
    val showImportBox: Boolean = false,
    val importTitle: String = "",
    val importBodyDe: String = "",
    val knownLexemes: Map<String, LexemeStatus> = emptyMap(),
    val selectedAudio: AudioSongOrPodcastUi? = null,
    val audioSpeed: Float = 1.0f,
    val loopAbActive: Boolean = false,
    val lyricsGameInput: String = "",
    val lyricsGameChecked: Boolean = false,
    val selectedVideo: VideoLessonUi? = null,
)

sealed interface LibraryIntent {
    data class OpenCategory(val cat: LibraryCategory) : LibraryIntent
    data object BackToGrid : LibraryIntent
    data class ListQueryChanged(val value: String) : LibraryIntent
    data class ResourceQueryChanged(val value: String) : LibraryIntent
    data class GrammarQueryChanged(val value: String) : LibraryIntent
    data class OpenGrammar(val topic: GrammarTopicUi) : LibraryIntent
    data object CloseDetail : LibraryIntent
    data class OpenStory(val story: ReadingStoryUi) : LibraryIntent
    data object ToggleBilingual : LibraryIntent
    data object ToggleImportBox : LibraryIntent
    data class ImportTitleChanged(val value: String) : LibraryIntent
    data class ImportBodyChanged(val value: String) : LibraryIntent
    data object SaveImportedStory : LibraryIntent
    data class CycleLexemeMastery(val token: String) : LibraryIntent
    data class OpenAudio(val item: AudioSongOrPodcastUi) : LibraryIntent
    data class SetAudioSpeed(val speed: Float) : LibraryIntent
    data object ToggleLoopAb : LibraryIntent
    data class LyricsInputChanged(val value: String) : LibraryIntent
    data object CheckLyricsGame : LibraryIntent
    data class OpenVideo(val video: VideoLessonUi) : LibraryIntent
}

sealed interface LibraryEffect {
    data object NavigateToBooks : LibraryEffect
    data object NavigateToNotes : LibraryEffect
    data object NavigateToPracticeHub : LibraryEffect
    data object NavigateToAiChat : LibraryEffect
    data class ShowToast(val message: String) : LibraryEffect
}

class LibraryViewModel(
    private val statsRepository: StatsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LibraryState())
    val state: StateFlow<LibraryState> = _state.asStateFlow()

    private val _effect = Channel<LibraryEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            statsRepository.observeKnownLexemes().collect { map ->
                _state.update { it.copy(knownLexemes = map) }
            }
        }
    }

    fun onIntent(intent: LibraryIntent) {
        when (intent) {
            is LibraryIntent.OpenCategory -> when (intent.cat) {
                LibraryCategory.BOOKS -> viewModelScope.launch { _effect.send(LibraryEffect.NavigateToBooks) }
                LibraryCategory.NOTES -> viewModelScope.launch { _effect.send(LibraryEffect.NavigateToNotes) }
                LibraryCategory.PRACTICE -> viewModelScope.launch { _effect.send(LibraryEffect.NavigateToPracticeHub) }
                LibraryCategory.AI -> viewModelScope.launch { _effect.send(LibraryEffect.NavigateToAiChat) }
                else -> _state.update { it.copy(activeCategory = intent.cat) }
            }
            LibraryIntent.BackToGrid -> _state.update {
                it.copy(activeCategory = null, listQuery = "", selectedGrammar = null, selectedStory = null, selectedAudio = null, selectedVideo = null)
            }
            is LibraryIntent.ListQueryChanged -> _state.update { it.copy(listQuery = intent.value) }
            is LibraryIntent.ResourceQueryChanged -> _state.update { it.copy(resourceQuery = intent.value) }
            is LibraryIntent.GrammarQueryChanged -> _state.update { it.copy(grammarQuery = intent.value) }
            is LibraryIntent.OpenGrammar -> _state.update { it.copy(selectedGrammar = intent.topic) }
            LibraryIntent.CloseDetail -> _state.update {
                it.copy(selectedGrammar = null, selectedStory = null, selectedAudio = null, selectedVideo = null, lyricsGameInput = "", lyricsGameChecked = false)
            }
            is LibraryIntent.OpenStory -> _state.update { it.copy(selectedStory = intent.story) }
            LibraryIntent.ToggleBilingual -> _state.update { it.copy(bilingualParallel = !it.bilingualParallel) }
            LibraryIntent.ToggleImportBox -> _state.update { it.copy(showImportBox = !it.showImportBox) }
            is LibraryIntent.ImportTitleChanged -> _state.update { it.copy(importTitle = intent.value) }
            is LibraryIntent.ImportBodyChanged -> _state.update { it.copy(importBodyDe = intent.value) }
            LibraryIntent.SaveImportedStory -> {
                val s = _state.value
                if (s.importBodyDe.isBlank()) return
                val story = ReadingStoryUi(
                    id = 100L + s.stories.size,
                    level = "متن من",
                    titleDe = s.importTitle.ifBlank { "متن ایمپورت‌شده" },
                    titleFa = "متن شخصی کاربر",
                    paragraphs = s.importBodyDe.split("\n").filter { it.isNotBlank() }.map { it.trim() to "" },
                )
                _state.update {
                    it.copy(
                        stories = listOf(story) + it.stories,
                        selectedStory = story,
                        showImportBox = false,
                        importTitle = "",
                        importBodyDe = "",
                    )
                }
                viewModelScope.launch { _effect.send(LibraryEffect.ShowToast("متن در خواننده‌ی تعاملی باز شد")) }
            }
            is LibraryIntent.CycleLexemeMastery -> {
                val clean = intent.token.trim('.', ',', '!', '?', ';', ':').lowercase()
                if (clean.isEmpty()) return
                val current = _state.value.knownLexemes[clean] ?: LexemeStatus.NEW
                val next = LexemeStatus.entries[(current.ordinal + 1) % LexemeStatus.entries.size]
                viewModelScope.launch {
                    statsRepository.setLexemeStatus(KnownLexeme(clean, next, Clock.System.now().toEpochMilliseconds()))
                }
            }
            is LibraryIntent.OpenAudio -> _state.update { it.copy(selectedAudio = intent.item, lyricsGameInput = "", lyricsGameChecked = false) }
            is LibraryIntent.SetAudioSpeed -> _state.update { it.copy(audioSpeed = intent.speed) }
            LibraryIntent.ToggleLoopAb -> _state.update { it.copy(loopAbActive = !it.loopAbActive) }
            is LibraryIntent.LyricsInputChanged -> _state.update { it.copy(lyricsGameInput = intent.value) }
            LibraryIntent.CheckLyricsGame -> _state.update { it.copy(lyricsGameChecked = true) }
            is LibraryIntent.OpenVideo -> _state.update { it.copy(selectedVideo = intent.video) }
        }
    }
}
