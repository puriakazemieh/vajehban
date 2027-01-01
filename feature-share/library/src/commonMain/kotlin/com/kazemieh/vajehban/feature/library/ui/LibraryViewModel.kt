package com.kazemieh.vajehban.feature.library.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.KnownLexeme
import com.kazemieh.vajehban.common.model.LexemeStatus
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.repository.StudyPackResult
import com.kazemieh.vajehban.domain.repository.StudyPackStatus
import com.kazemieh.vajehban.domain.repository.StudyPackUpdates
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.combine
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.linguistics.DictEntryModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

private val chapterHeading = Regex(
    """^(?:(?:Kapitel|Teil|Abschnitt)\s+(?:\d+|[IVXLCDM]+)|\d+\.\s*Kapitel)(?:$|[\s.:–—-].*)""",
    RegexOption.IGNORE_CASE,
)

// Headings start a new section. Keep the 80-token bound even for a single huge paragraph.
internal fun readerSections(
    paragraphs: List<Pair<String, String>>,
    detectChapters: Boolean = false,
): List<List<String>> = buildList {
    var page = mutableListOf<String>()
    for ((line, _) in paragraphs) {
        if (detectChapters && page.isNotEmpty() && chapterHeading.matches(line.trim())) {
            add(page)
            page = mutableListOf()
        }
        for (token in line.readingTokens()) {
            if (token.isBlank()) continue
            page.add(token)
            if (page.size == 80) {
                add(page)
                page = mutableListOf()
            }
        }
    }
    if (page.isNotEmpty()) add(page)
}

internal fun ReadingStoryUi.sections() = readerPages

private const val CHAPTER_TAG = "vajehban:chapters:v1"
private const val READER_TAG = "vajehban:reader:v2"

internal val personalLevels = listOf("A1", "A2", "B1", "B2", "C1", "C2")
private const val LEVEL_TAG = "vajehban:cefr:"

internal fun personalTags(level: String?, detectChapters: Boolean = false) = buildList {
    add(READER_TAG)
    if (detectChapters) add(CHAPTER_TAG)
    if (level in personalLevels) add(LEVEL_TAG + level)
}

internal fun personalLevel(tags: List<String>) =
    personalLevels.firstOrNull { LEVEL_TAG + it in tags }.orEmpty()

enum class LibraryCategory {
    MEDIA, DOWNLOADS, IMPORT,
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
    val linkedCounts: Map<Long, Int> = emptyMap(),
    val savingTerm: Pair<Long, String>? = null,
    val savedTerms: Set<Pair<Long, String>> = emptySet(),
    val failedTerm: Pair<Long, String>? = null,
    val videoSection: Int = 0,
    val videoPlayback: ClipPlayback = ClipPlayback(),
    val clipSelectedAnswer: Int? = null,
    val clipAnswerChecked: Boolean = false,
    val videoDrafts: Map<Long, String> = emptyMap(),
    val videoSaving: Set<Long> = emptySet(),
    val videoFailed: Set<Long> = emptySet(),
    val videoSaved: Set<Long> = emptySet(),
    val wordIndex: Int? = null,
    val wordRevealed: Boolean = false,
    val audioWords: Boolean = false,
    val audioOptions: Boolean = false,
    val listeningExercise: Boolean = false,
    val noteCount: Int = 0,
    val level: String? = null,
    val fromMedia: Boolean = false,
    val currentLine: Int = 0,
    val endLine: Int? = null,
    val activeCategory: LibraryCategory? = null,
    val listQuery: String = "",
    val resourceQuery: String = "",
    val grammarQuery: String = "",
    val selectedGrammar: GrammarTopicUi? = null,
    val stories: List<ReadingStoryUi> = LibraryCatalog.stories,
    val readerOffset: Int = 0,
    val readerChapter: Int = 0,
    val selectedStory: ReadingStoryUi? = null,
    val videoTranslation: Boolean = true,
    val bilingualParallel: Boolean = true,
    val showImportBox: Boolean = false,
    val bookEditor: Boolean = false,
    val detectChapters: Boolean = true,
    val importing: Boolean = false,
    val importFailed: Boolean = false,
    val personal: List<ReadingStoryUi> = emptyList(),
    val personalOnly: Boolean = false,
    val importLevel: String? = null,
    val importTitle: String = "",
    val importBodyDe: String = "",
    val masteryFailed: Boolean = false,
    val knownLexemes: Map<String, LexemeStatus> = emptyMap(),
    val selectedAudio: AudioSongOrPodcastUi? = null,
    val audioSpeed: Float = 1.0f,
    val loopAbActive: Boolean = false,
    val lyricsGameInput: String = "",
    val lyricsGameChecked: Boolean = false,
    val selectedVideo: VideoLessonUi? = null,
    val studyPack: StudyPackStatus? = null,
    val studyPackBusy: Boolean = false,
    val studyPackResult: StudyPackResult? = null,
)

sealed interface LibraryIntent {
    sealed interface ResourceDetail : LibraryIntent
    data class OpenResource(val category: LibraryCategory, val detail: ResourceDetail?,
        val bilingual: Boolean? = null, val exercise: Boolean = false) : LibraryIntent
    data object OpenPersonal : LibraryIntent
    data object DownloadStudyPack : LibraryIntent
    data object ClearStudyPackDownloads : LibraryIntent
    data object RollBackStudyPack : LibraryIntent
    data class ReviewWord(val index: Int?) : LibraryIntent
    data object RevealWord : LibraryIntent
    data class AudioWords(val enabled: Boolean) : LibraryIntent
    data object ToggleAudioOptions : LibraryIntent
    data object ListeningExercise : LibraryIntent
    data class SetLevel(val value: String?) : LibraryIntent
    data class Line(val index: Int) : LibraryIntent
    data class MarkEnd(val index: Int) : LibraryIntent
    data class OpenCategory(val cat: LibraryCategory) : LibraryIntent
    data object BackToGrid : LibraryIntent
    data class ListQueryChanged(val value: String) : LibraryIntent
    data class ResourceQueryChanged(val value: String) : LibraryIntent
    data class GrammarQueryChanged(val value: String) : LibraryIntent
    data class OpenGrammar(val topic: GrammarTopicUi) : ResourceDetail
    data object CloseDetail : LibraryIntent
    data class ReadSection(val index: Int) : LibraryIntent
    data class ReadChapter(val index: Int) : LibraryIntent
    data class SavePosition(val id: Long, val offset: Int, val chapter: Int? = null) : LibraryIntent
    data class OpenStory(val story: ReadingStoryUi) : ResourceDetail
    data object ToggleBilingual : LibraryIntent
    data class SaveTerm(val entry: DictEntryModel) : LibraryIntent
    data object SavePersonalStory : LibraryIntent
    data object TogglePersonal : LibraryIntent
    data class BookEditor(val open: Boolean) : LibraryIntent
    data class BookText(val text: String) : LibraryIntent
    data object ToggleChapters : LibraryIntent
    data object ToggleImportBox : LibraryIntent
    data class ImportLevel(val value: String?) : LibraryIntent
    data class ImportTitleChanged(val value: String) : LibraryIntent
    data class ImportBodyChanged(val value: String) : LibraryIntent
    data object SaveImportedStory : LibraryIntent
    data class SetMastery(val token: String, val status: LexemeStatus) : LibraryIntent
    data class CycleLexemeMastery(val token: String) : LibraryIntent
    data class OpenAudio(val item: AudioSongOrPodcastUi) : ResourceDetail
    data class SetAudioSpeed(val speed: Float) : LibraryIntent
    data object ToggleLoopAb : LibraryIntent
    data class LyricsInputChanged(val value: String) : LibraryIntent
    data object CheckLyricsGame : LibraryIntent
    data class VideoSection(val index: Int) : LibraryIntent
    data object ToggleClipPlayback : LibraryIntent
    data class PauseClip(val videoId: Long) : LibraryIntent
    data class SeekClip(val positionMs: Long) : LibraryIntent
    data class AdvanceClip(val videoId: Long, val generation: Long, val positionMs: Long) : LibraryIntent
    data class ChooseClipAnswer(val index: Int) : LibraryIntent
    data object CheckClipAnswer : LibraryIntent
    data object ResetClipAnswer : LibraryIntent
    data class VideoDraft(val value: String) : LibraryIntent
    data object SaveVideoNote : LibraryIntent
    data class OpenVideo(val video: VideoLessonUi) : ResourceDetail
}

sealed interface LibraryEffect {
    data object NavigateToBooks : LibraryEffect
    data object NavigateToNotes : LibraryEffect
    data object NavigateToPracticeHub : LibraryEffect
    data object NavigateToAiChat : LibraryEffect
    data class ShowToast(val message: String) : LibraryEffect
}

class LibraryViewModel(
    private val noteCards: com.kazemieh.vajehban.domain.usecase.AddNoteCardUseCase,
    private val words: com.kazemieh.vajehban.domain.repository.WordRepository,
    private val notes: com.kazemieh.vajehban.domain.repository.NoteRepository,
    private val statsRepository: StatsRepository,
    private val preferences: com.kazemieh.vajehban.preferences.VajehbanPreferences,
    private val studyPackUpdates: StudyPackUpdates,
) : ViewModel() {

    private val _state = MutableStateFlow(LibraryState())
    val state: StateFlow<LibraryState> = _state.asStateFlow()

    private val _effect = Channel<LibraryEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private fun asReaderText(note: com.kazemieh.vajehban.common.model.UserNote) = ReadingStoryUi(
        id = -note.id, level = personalLevel(note.tags), titleDe = note.title, titleFa = "",
        detectChapters = CHAPTER_TAG in note.tags,
        paragraphs = note.body.lines().filter { it.isNotBlank() }.map { it to "" },
    )

    init {
        if (studyPackUpdates.enabled) {
            viewModelScope.launch {
                studyPackUpdates.status.collect { status -> _state.update { it.copy(studyPack = status) } }
            }
            viewModelScope.launch { studyPackUpdates.refresh() }
        }
        viewModelScope.launch {
            preferences.snapshot.collect { prefs -> _state.update { it.copy(videoTranslation = prefs.videoTranslation) } }
        }
        viewModelScope.launch {
            combine(notes.observeNotes(), words.observeActiveWords()) { rows, active ->
                val readers = rows.filter { READER_TAG in it.tags && it.deletedAt == null }
                val ids = active.mapTo(mutableSetOf()) { it.id }
                val counts = readers.associate { -it.id to it.linkedWordIds.distinct().count(ids::contains) }
                Triple(readers.map(::asReaderText), counts, rows.count { it.deletedAt == null && READER_TAG !in it.tags })
            }.collect { (personal, counts, otherNotes) ->
                _state.update { it.copy(personal = personal, linkedCounts = counts, noteCount = otherNotes) }
            }
        }
        viewModelScope.launch {
            statsRepository.observeKnownLexemes().collect { map ->
                _state.update { it.copy(knownLexemes = map) }
            }
        }
    }

    fun onIntent(intent: LibraryIntent) {
        when (intent) {
            LibraryIntent.ClearStudyPackDownloads -> updateStudyPack(studyPackUpdates::clearDownloads)
            LibraryIntent.DownloadStudyPack -> updateStudyPack(studyPackUpdates::download)
            LibraryIntent.RollBackStudyPack -> updateStudyPack(studyPackUpdates::rollback)
            is LibraryIntent.ReviewWord -> _state.update { it.copy(wordIndex = intent.index, wordRevealed = false) }
            LibraryIntent.RevealWord -> _state.update { it.copy(wordRevealed = true) }
            is LibraryIntent.AudioWords -> _state.update { it.copy(audioWords = intent.enabled) }
            LibraryIntent.ToggleAudioOptions -> _state.update { it.copy(audioOptions = !it.audioOptions) }
            LibraryIntent.ListeningExercise -> _state.update { it.copy(listeningExercise = !it.listeningExercise) }
            is LibraryIntent.SetLevel -> _state.update { it.copy(level = intent.value) }
            is LibraryIntent.Line -> {
                val current = state.value
                val clip = current.selectedVideo?.timedClip
                if (clip != null) {
                    if (intent.index in clip.cueDurationsMs.indices) {
                        onIntent(LibraryIntent.SeekClip(clip.startOf(intent.index)))
                    }
                    return
                }
                val parallel = current.selectedStory?.takeIf { current.fromMedia && it.id >= 0 }
                if (parallel != null) {
                    if (intent.index !in parallel.paragraphs.indices) return
                    preferences.saveReaderSection(parallel.id, intent.index)
                }
                _state.update { it.copy(currentLine = intent.index, endLine = null) }
            }
            is LibraryIntent.MarkEnd -> _state.update { it.markListeningEnd(intent.index) }
            LibraryIntent.OpenPersonal -> _state.update {
                it.copy(activeCategory = LibraryCategory.READING, personalOnly = true, fromMedia = false,
                    level = null, listQuery = "", showImportBox = false)
            }
            is LibraryIntent.OpenResource -> {
                _state.update {
                    it.copy(activeCategory = intent.category, selectedGrammar = null, selectedStory = null,
                        selectedAudio = null, selectedVideo = null, fromMedia = false, listQuery = "",
                        grammarQuery = "", level = null, personalOnly = false, wordIndex = null,
                        audioOptions = false, listeningExercise = false, wordRevealed = false,
                        bilingualParallel = intent.bilingual ?: it.bilingualParallel)
                }
                intent.detail?.let(::onIntent)
                if (intent.exercise && intent.detail is LibraryIntent.OpenAudio) onIntent(LibraryIntent.ListeningExercise)
            }
            is LibraryIntent.OpenCategory -> when (intent.cat) {
                LibraryCategory.BOOKS -> viewModelScope.launch { _effect.send(LibraryEffect.NavigateToBooks) }
                LibraryCategory.NOTES -> viewModelScope.launch { _effect.send(LibraryEffect.NavigateToNotes) }
                LibraryCategory.PRACTICE -> viewModelScope.launch { _effect.send(LibraryEffect.NavigateToPracticeHub) }
                LibraryCategory.AI -> viewModelScope.launch { _effect.send(LibraryEffect.NavigateToAiChat) }
                else -> _state.update { it.copy(activeCategory = intent.cat, level = null, personalOnly = false,
                    fromMedia = it.activeCategory == LibraryCategory.MEDIA, listQuery = "") }
            }
            LibraryIntent.BackToGrid -> _state.update {
                if (it.activeCategory == LibraryCategory.IMPORT && it.bookEditor) return@update it.copy(bookEditor = false)
                it.copy(activeCategory = if (it.fromMedia) LibraryCategory.MEDIA else null, fromMedia = false,
                    level = null, listQuery = "", selectedGrammar = null, selectedStory = null, selectedAudio = null, selectedVideo = null)
            }
            is LibraryIntent.ListQueryChanged -> _state.update { it.copy(listQuery = intent.value) }
            is LibraryIntent.ResourceQueryChanged -> _state.update { it.copy(resourceQuery = intent.value) }
            is LibraryIntent.GrammarQueryChanged -> _state.update { it.copy(grammarQuery = intent.value) }
            is LibraryIntent.OpenGrammar -> _state.update { it.copy(selectedGrammar = intent.topic) }
            LibraryIntent.CloseDetail -> _state.update {
                if (it.wordIndex != null) it.copy(wordIndex = null, wordRevealed = false)
                else if (it.listeningExercise) it.copy(listeningExercise = false)
                else it.copy(selectedGrammar = null, selectedStory = null, selectedAudio = null, selectedVideo = null, lyricsGameInput = "", lyricsGameChecked = false)
            }
            is LibraryIntent.ReadSection -> {
                val story = state.value.selectedStory ?: return
                if (story.id >= 0 || intent.index !in story.sections().indices) return
                if (state.value.personal.any { it.id == story.id }) {
                    preferences.saveReaderSection(story.id, intent.index)
                    preferences.saveReaderPosition(story.id, 0)
                }
                _state.update { it.copy(currentLine = intent.index, readerOffset = 0, wordIndex = null) }
            }
            is LibraryIntent.ReadChapter -> {
                val current = state.value
                val story = current.selectedStory ?: return
                if (story.id < 0 || story.chapterCount == 1 || intent.index !in 0 until story.chapterCount) return
                if (current.fromMedia) {
                    onIntent(LibraryIntent.Line(story.chapterRange(intent.index).first))
                } else if (intent.index != current.readerChapter) {
                    preferences.saveReaderChapter(story.id, intent.index)
                    val position = preferences.readerChapterPosition(story.id, intent.index)
                    _state.update {
                        it.copy(readerChapter = intent.index, readerOffset = position, currentLine = -1,
                            wordIndex = null, wordRevealed = false)
                    }
                }
            }
            is LibraryIntent.SavePosition -> {
                val chapter = intent.chapter
                if (chapter == null) preferences.saveReaderPosition(intent.id, intent.offset)
                else preferences.saveReaderChapterPosition(intent.id, chapter, intent.offset)
            }
            is LibraryIntent.OpenStory -> {
                val chapter = if (intent.story.chapterCount > 1 && !state.value.fromMedia)
                    preferences.readerChapter(intent.story.id).coerceIn(0, intent.story.chapterCount - 1)
                else 0
                val position = if (intent.story.chapterCount > 1 && !state.value.fromMedia)
                    preferences.readerChapterPosition(intent.story.id, chapter)
                else preferences.readerPosition(intent.story.id)
                val section = when {
                    intent.story.id < 0 -> preferences.readerSection(intent.story.id)
                        .coerceIn(0, intent.story.sections().lastIndex.coerceAtLeast(0))
                    state.value.fromMedia -> preferences.readerSection(intent.story.id)
                        .coerceIn(0, intent.story.paragraphs.lastIndex.coerceAtLeast(0))
                    else -> 0
                }
                _state.update {
                    it.copy(selectedStory = intent.story, masteryFailed = false, wordIndex = null, wordRevealed = false,
                        readerOffset = position, readerChapter = chapter, currentLine = section)
                }
            }
            LibraryIntent.ToggleBilingual -> _state.update { it.copy(bilingualParallel = !it.bilingualParallel) }
            LibraryIntent.TogglePersonal -> _state.update { it.copy(personalOnly = !it.personalOnly, level = null, listQuery = "") }
            is LibraryIntent.SaveTerm -> saveTerm(intent.entry)
            LibraryIntent.SavePersonalStory -> {
                val draft = state.value
                if (draft.importing || draft.importBodyDe.isBlank()) return
                _state.update { it.copy(importing = true, importFailed = false) }
                viewModelScope.launch {
                    try {
                        val now = Clock.System.now().toEpochMilliseconds()
                        val note = com.kazemieh.vajehban.common.model.UserNote(
                            title = draft.importTitle.trim().ifBlank { draft.importBodyDe.trim().take(48) },
                            body = draft.importBodyDe, tags = personalTags(draft.importLevel, draft.detectChapters), createdAt = now, updatedAt = now,
                        )
                        val id = notes.saveNote(note)
                        check(id > 0)
                        _state.update { current ->
                            if (!current.canOpenSavedImport(draft)) current
                            else current.copy(personalOnly = true, selectedStory = asReaderText(note.copy(id = id)),
                                readerOffset = 0, currentLine = 0, listQuery = "", showImportBox = false, bookEditor = false, importBodyDe = "", importTitle = "", importLevel = null, level = null)
                        }
                    } catch (cancelled: kotlinx.coroutines.CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        _state.update { it.copy(importFailed = true) }
                    } finally {
                        _state.update { it.copy(importing = false) }
                    }
                }
            }
            is LibraryIntent.BookEditor -> _state.update { it.copy(bookEditor = intent.open) }
            LibraryIntent.ToggleChapters -> _state.update { if (it.importing) it else it.copy(detectChapters = !it.detectChapters) }
            is LibraryIntent.BookText -> _state.update {
                if (it.importing || it.importBodyDe.isNotBlank() || it.activeCategory != LibraryCategory.IMPORT) it
                else it.copy(importBodyDe = intent.text.removePrefix("\uFEFF"), bookEditor = true, importFailed = false)
            }
            LibraryIntent.ToggleImportBox -> _state.update { it.copy(showImportBox = !it.showImportBox) }
            is LibraryIntent.ImportLevel -> _state.update { state ->
                state.copy(importLevel = intent.value?.takeIf { it in personalLevels })
            }
            is LibraryIntent.ImportTitleChanged -> _state.update { it.copy(importTitle = intent.value) }
            is LibraryIntent.ImportBodyChanged -> _state.update { it.copy(importBodyDe = intent.value) }
            LibraryIntent.SaveImportedStory -> {
                val s = _state.value
                if (s.importBodyDe.isBlank()) return
                val story = ReadingStoryUi(
                    id = -kotlin.time.Clock.System.now().toEpochMilliseconds(),
                    level = s.importLevel.orEmpty(),
                    titleDe = s.importTitle.ifBlank { "متن ایمپورت‌شده" },
                    titleFa = "متن شخصی کاربر",
                    detectChapters = s.detectChapters,
                    paragraphs = s.importBodyDe.split("\n").filter { it.isNotBlank() }.map { it.trim() to "" },
                )
                _state.update {
                    it.copy(
                        stories = listOf(story) + it.stories,
                        selectedStory = story, readerOffset = 0, currentLine = 0,
                        showImportBox = false, bookEditor = false,
                        importLevel = null,
                        importTitle = "",
                        importBodyDe = "",
                    )
                }
                viewModelScope.launch { _effect.send(LibraryEffect.ShowToast("متن در خواننده‌ی تعاملی باز شد")) }
            }
            is LibraryIntent.CycleLexemeMastery -> {
                val clean = intent.token.readingTerm()?.lowercase() ?: return
                val current = _state.value.knownLexemes[clean] ?: LexemeStatus.NEW
                val next = LexemeStatus.entries[(current.ordinal + 1) % LexemeStatus.entries.size]
                onIntent(LibraryIntent.SetMastery(clean, next))
            }
            is LibraryIntent.SetMastery -> {
                val clean = intent.token.trim().lowercase()
                if (clean.isEmpty()) return
                val story = _state.value.selectedStory?.id
                _state.update { it.copy(masteryFailed = false) }
                viewModelScope.launch {
                    try {
                        statsRepository.setLexemeStatus(KnownLexeme(clean, intent.status, Clock.System.now().toEpochMilliseconds()))
                    } catch (cancel: kotlinx.coroutines.CancellationException) {
                        throw cancel
                    } catch (_: Exception) {
                        _state.update { if (it.selectedStory?.id == story) it.copy(masteryFailed = true) else it }
                    }
                }
            }
            is LibraryIntent.OpenAudio -> _state.update { it.copy(selectedAudio = intent.item, audioOptions = false, audioWords = false, listeningExercise = false, currentLine = 0, endLine = null, loopAbActive = false, lyricsGameInput = "", lyricsGameChecked = false) }
            is LibraryIntent.SetAudioSpeed -> _state.update { it.copy(audioSpeed = intent.speed) }
            LibraryIntent.ToggleLoopAb -> _state.update { it.copy(loopAbActive = !it.loopAbActive, endLine = null) }
            is LibraryIntent.LyricsInputChanged -> _state.update { it.copy(lyricsGameInput = intent.value, lyricsGameChecked = false) }
            LibraryIntent.CheckLyricsGame -> _state.update { it.copy(lyricsGameChecked = true) }
            is LibraryIntent.OpenVideo -> _state.update {
                it.copy(selectedVideo = intent.video, videoSection = 0, currentLine = 0,
                    videoPlayback = ClipPlayback(generation = it.videoPlayback.generation + 1),
                    clipSelectedAnswer = null, clipAnswerChecked = false)
            }
            LibraryIntent.ToggleClipPlayback -> updateClip { clip, playback -> playback.toggle(clip) }
            is LibraryIntent.PauseClip -> updateClip(intent.videoId) { _, playback -> playback.pause() }
            is LibraryIntent.SeekClip -> updateClip { clip, playback -> playback.seek(clip, intent.positionMs) }
            is LibraryIntent.AdvanceClip -> updateClip(intent.videoId) { clip, playback ->
                playback.advance(clip, intent.generation, intent.positionMs)
            }
            is LibraryIntent.VideoSection -> _state.update {
                val lastSection = if (it.selectedVideo?.timedClip?.practice != null) 3 else 2
                val section = intent.index.coerceIn(0, lastSection)
                it.copy(videoSection = section, videoPlayback = if (section == 3) it.videoPlayback.pause() else it.videoPlayback)
            }
            is LibraryIntent.ChooseClipAnswer -> _state.update {
                val practice = it.selectedVideo?.timedClip?.practice ?: return@update it
                if (it.clipAnswerChecked || intent.index !in practice.options.indices) it
                else it.copy(clipSelectedAnswer = intent.index)
            }
            LibraryIntent.CheckClipAnswer -> _state.update {
                if (it.clipSelectedAnswer == null) it else it.copy(clipAnswerChecked = true)
            }
            LibraryIntent.ResetClipAnswer -> _state.update {
                it.copy(clipSelectedAnswer = null, clipAnswerChecked = false)
            }
            is LibraryIntent.VideoDraft -> _state.update { current ->
                val id = current.selectedVideo?.id ?: return@update current
                current.copy(videoDrafts = current.videoDrafts + (id to intent.value),
                    videoSaved = current.videoSaved - id, videoFailed = current.videoFailed - id)
            }
            LibraryIntent.SaveVideoNote -> saveVideoNote()
        }
    }

    private fun saveTerm(entry: DictEntryModel) {
        val snapshot = state.value
        val story = snapshot.selectedStory ?: return
        val key = story.id to entry.lemma
        if (!snapshot.personalOnly || story.id >= 0 || snapshot.savingTerm != null || key in snapshot.savedTerms) return
        val example = entry.examples.firstOrNull()
        val word = Word(
            de = entry.lemma, fa = entry.meaningsFa.firstOrNull() ?: return,
            article = entry.article, plural = entry.plural, ipa = entry.ipa,
            exampleDe = example?.de, exampleFa = example?.fa,
        )
        _state.update { it.copy(savingTerm = key, failedTerm = null) }
        viewModelScope.launch {
            try {
                noteCards.saveReadingWord(-story.id, word, Clock.System.now().toEpochMilliseconds())
                _state.update { it.copy(savedTerms = it.savedTerms + key) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(failedTerm = key) }
            } finally {
                _state.update { it.copy(savingTerm = null) }
            }
        }
    }

    private fun updateStudyPack(action: suspend () -> StudyPackResult) {
        if (!studyPackUpdates.enabled || state.value.studyPackBusy) return
        _state.update { it.copy(studyPackBusy = true, studyPackResult = null) }
        viewModelScope.launch {
            try {
                val result = action()
                _state.update { it.copy(studyPackResult = result, studyPack = studyPackUpdates.status.value) }
            } finally {
                _state.update { it.copy(studyPackBusy = false) }
            }
        }
    }

    private fun updateClip(videoId: Long? = null, change: (TimedClip, ClipPlayback) -> ClipPlayback) {
        _state.update { current ->
            val video = current.selectedVideo ?: return@update current
            val clip = video.timedClip ?: return@update current
            if (videoId != null && video.id != videoId) return@update current
            val next = change(clip, current.videoPlayback)
            current.copy(videoPlayback = next, currentLine = clip.cueAt(next.positionMs))
        }
    }

    private fun saveVideoNote() {
        val snapshot = state.value
        val video = snapshot.selectedVideo ?: return
        val id = video.id
        val body = snapshot.videoDrafts[id] ?: return
        if (body.isBlank() || id in snapshot.videoSaving) return
        _state.update { it.copy(videoSaving = it.videoSaving + id, videoFailed = it.videoFailed - id) }
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toEpochMilliseconds()
                val note = com.kazemieh.vajehban.common.model.UserNote(
                    title = video.title, body = body.trim(), tags = listOf("video:$id"), createdAt = now, updatedAt = now)
                check(notes.saveNote(note) > 0)
                _state.update { current ->
                    if (current.videoDrafts[id] != body) current
                    else current.copy(videoDrafts = current.videoDrafts - id, videoSaved = current.videoSaved + id)
                }
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                _state.update { it.copy(videoFailed = it.videoFailed + id) }
            } finally {
                _state.update { it.copy(videoSaving = it.videoSaving - id) }
            }
        }
    }
}

internal fun LibraryState.canOpenSavedImport(draft: LibraryState): Boolean =
    activeCategory == draft.activeCategory && selectedStory == null &&
        (activeCategory == LibraryCategory.IMPORT || (activeCategory == LibraryCategory.READING && showImportBox)) &&
        importBodyDe == draft.importBodyDe && importTitle == draft.importTitle && importLevel == draft.importLevel &&
        detectChapters == draft.detectChapters

internal fun LibraryState.markListeningEnd(index: Int): LibraryState {
    val lines = selectedAudio?.lines ?: return this
    if (!loopAbActive || currentLine !in lines.indices || index !in currentLine..lines.lastIndex) return this
    return copy(endLine = index)
}
