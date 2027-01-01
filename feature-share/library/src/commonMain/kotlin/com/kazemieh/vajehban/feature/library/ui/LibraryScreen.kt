package com.kazemieh.vajehban.feature.library.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextAlign
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.model.LexemeStatus
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    onPickText: (((String) -> Unit) -> Unit)? = null,
    onScanPage: () -> Unit,
    epubSupported: Boolean = false,
    pdfSupported: Boolean = false,
    imageScan: Boolean = false,
    onStopTts: () -> Unit,
    onOpenWordPopup: (String) -> Unit,
    onPlayTts: (String, Float) -> Unit,
    onOpenDrill: (String) -> Unit,
    onNavigateToBooks: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToPracticeHub: () -> Unit,
    onNavigateToAiChat: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: LibraryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                LibraryEffect.NavigateToBooks -> onNavigateToBooks()
                LibraryEffect.NavigateToNotes -> onNavigateToNotes()
                LibraryEffect.NavigateToPracticeHub -> onNavigateToPracticeHub()
                LibraryEffect.NavigateToAiChat -> onNavigateToAiChat()
                is LibraryEffect.ShowToast -> onShowToast(eff.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        when {
            state.selectedGrammar != null -> {
                GrammarPanel(state.selectedGrammar!!, { viewModel.onIntent(LibraryIntent.CloseDetail) }, onPlayTts, onOpenDrill)
            }

            state.selectedStory != null -> {
                val story = state.selectedStory!!
                androidx.compose.runtime.DisposableEffect(story.id, state.readerChapter) { onDispose { onStopTts() } }
                if (state.fromMedia && story.id >= 0) {
                    ParallelReaderScreen(state, viewModel::onIntent, onPlayTts, onStopTts, onOpenWordPopup)
                } else if (story.id < 0) {
                    PersonalReader(state, viewModel::onIntent, onPlayTts, onStopTts, onOpenWordPopup)
                } else Column(modifier = Modifier.fillMaxSize()) {
                    DetailHeading(story.titleFa.ifBlank { story.titleDe }, { viewModel.onIntent(LibraryIntent.CloseDetail) },
                        stringResource(if (state.bilingualParallel) Res.string.l42_on else Res.string.l42_off),
                        { viewModel.onIntent(LibraryIntent.ToggleBilingual) })
                    val chapter = state.readerChapter.takeIf { story.chapterCount > 1 }
                    val passage = remember(story, chapter) {
                        story.paragraphs.slice(story.chapterRange(chapter ?: 0))
                    }
                    val entries = remember(passage) { localWords(passage) }
                    val readerScroll = androidx.compose.runtime.saveable.rememberSaveable(
                        story.id, chapter, saver = androidx.compose.foundation.ScrollState.Saver,
                    ) { androidx.compose.foundation.ScrollState(state.readerOffset) }
                    androidx.compose.runtime.DisposableEffect(story.id, chapter, readerScroll) {
                        onDispose {
                            viewModel.onIntent(LibraryIntent.SavePosition(story.id, readerScroll.value, chapter))
                        }
                    }
                    Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(readerScroll).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SceneImage(when (story.id) {
                            4L -> Res.drawable.vb_scene_03
                            5L -> Res.drawable.vb_scene_05
                            6L -> Res.drawable.vb_scene_02
                            2L -> Res.drawable.vb_scene_10
                            else -> Res.drawable.vb_scene_01
                        }, 167.dp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(story.level, color = colors.brand, fontWeight = FontWeight.Bold)
                            BidiText(story.titleDe, Modifier.weight(1f), color = colors.ink, fontSize = 25.sp,
                                fontWeight = FontWeight.Bold, textAlign = TextAlign.Left)
                            androidx.compose.material3.IconButton({ onPlayTts(passage.joinToString(" ") { it.first }, 0.9f) }) {
                                Icon(VajehbanIcons.Speaker, stringResource(Res.string.l42_read), tint = colors.brand)
                            }
                        }
                        if (chapter != null) ChapterNavigation(chapter, story.chapterCount) {
                            viewModel.onIntent(LibraryIntent.ReadChapter(it))
                        }
                        passage.forEachIndexed { index, (de, fa) ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                androidx.compose.material3.IconButton({
                                    viewModel.onIntent(LibraryIntent.Line(index))
                                    onPlayTts(de, 0.9f)
                                }) {
                                    Icon(VajehbanIcons.Speaker,
                                        stringResource(Res.string.lib_progress, (index + 1).toFa(), passage.size.toFa()),
                                        tint = if (index == state.currentLine) colors.brand else colors.muted)
                                }
                                Column(Modifier.weight(1f)) {
                                    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        remember(de) { de.readingTokens().toList() }.forEach tokenLoop@ { token ->
                                            val term = token.readingTerm()
                                            if (term == null) {
                                                BidiText(token, color = colors.textPrimary, fontSize = 19.sp)
                                                return@tokenLoop
                                            }
                                            val clean = term.lowercase()
                                            val status = state.knownLexemes[clean] ?: LexemeStatus.NEW
                                            val bg = when (status) {
                                                LexemeStatus.NEW -> colors.lexemeNewBg
                                                LexemeStatus.SEEN -> colors.lexemeSeenBg
                                                LexemeStatus.LEARNING -> colors.lexemeLearningBg
                                                LexemeStatus.KNOWN -> Color.Transparent
                                                LexemeStatus.DIFFICULT -> colors.amber
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(bg)
                                                    .clickable {
                                                        viewModel.onIntent(LibraryIntent.CycleLexemeMastery(term))
                                                        onOpenWordPopup(term)
                                                    }
                                                    .padding(vertical = 2.dp),
                                            ) {
                                                BidiText(token, color = colors.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                                            }
                                        }
                                    }
                                    }
                                    if (state.bilingualParallel && fa.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Text(fa, color = colors.textSecondary, fontSize = 15.sp, lineHeight = 24.sp)
                                    }
                                }
                            }
                        }
                        entries.take(3).forEach { entry ->
                            StudyExample(listOfNotNull(entry.article, entry.lemma).joinToString(" "), entry.meaningsFa.firstOrNull().orEmpty(), onPlayTts)
                        }
                    }
                    if (entries.isNotEmpty()) {
                        VajehbanPrimaryButton(stringResource(Res.string.l42_quiz),
                            { viewModel.onIntent(LibraryIntent.ReviewWord(0)) }, Modifier.fillMaxWidth().padding(18.dp))
                        state.wordIndex?.let { index ->
                            WordDialog(entries, index, state.wordRevealed, viewModel::onIntent, onPlayTts)
                        }
                    }
                }
            }

            state.selectedAudio != null -> {
                androidx.compose.runtime.DisposableEffect(state.selectedAudio) { onDispose { onStopTts() } }
                ListeningPanel(state, viewModel::onIntent, onPlayTts, onStopTts)
            }

            state.selectedVideo != null -> {
                androidx.compose.runtime.DisposableEffect(state.selectedVideo) { onDispose { onStopTts() } }
                VideoPanel(state, viewModel::onIntent, onPlayTts, onStopTts, onOpenWordPopup)
            }

            state.activeCategory != null -> {
                val catTitle = when (state.activeCategory) {
                    LibraryCategory.GRAMMAR -> stringResource(Res.string.lib_grammar)
                    LibraryCategory.READING -> stringResource(if (state.personalOnly) Res.string.reader_saved else Res.string.lib_read_now)
                    LibraryCategory.AUDIO -> stringResource(Res.string.lib_listen)
                    LibraryCategory.VIDEO -> stringResource(Res.string.lib_video)
                    LibraryCategory.MEDIA -> stringResource(Res.string.lib_media)
                    LibraryCategory.IMPORT -> stringResource(Res.string.lib_import)
                    LibraryCategory.DOWNLOADS -> stringResource(Res.string.lib_download)
                    else -> stringResource(Res.string.tab_library)
                }
                val personal = state.activeCategory == LibraryCategory.READING && state.personalOnly
                val listScroll = rememberScrollState()
                androidx.compose.runtime.LaunchedEffect(state.showImportBox, personal, state.bookEditor) { listScroll.scrollTo(0) }
                Column(modifier = Modifier.fillMaxSize()) {
                    DetailHeading(catTitle, { viewModel.onIntent(LibraryIntent.BackToGrid) },
                        if (personal) stringResource(Res.string.reader_other) else if (state.activeCategory == LibraryCategory.READING) stringResource(if (state.showImportBox) Res.string.reader_close else Res.string.reader_add) else null,
                        { viewModel.onIntent(if (personal) LibraryIntent.TogglePersonal else LibraryIntent.ToggleImportBox) })
                    val resume = state.importBodyDe.isNotBlank()
                    val edit = { viewModel.onIntent(LibraryIntent.BookEditor(true)) }
                    val pick = {
                        if (resume || onPickText == null) edit()
                        else onPickText { viewModel.onIntent(LibraryIntent.BookText(it)) }
                    }
                    val bookChooser = state.activeCategory == LibraryCategory.IMPORT && !state.bookEditor
                    Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(listScroll).padding(horizontal = 18.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(if (bookChooser) 14.dp else 12.dp)) {
                        val levels = when (state.activeCategory) {
                            LibraryCategory.GRAMMAR -> LibraryCatalog.grammarTopics.map { it.level }
                            LibraryCategory.READING -> if (state.personalOnly) personalLevels.take(3) + state.personal.map { it.level }.filter { it.isNotBlank() } else state.stories.map { it.level }.filter { it.isNotBlank() }
                            LibraryCategory.AUDIO -> LibraryCatalog.audioItems.map { it.level }
                            LibraryCategory.VIDEO -> LibraryCatalog.videos.map { it.level }
                            else -> emptyList()
                        }.distinct().sorted()
                        val grammar = state.activeCategory == LibraryCategory.GRAMMAR
                        val raw = if (grammar) state.grammarQuery else state.listQuery
                        val query = raw.trim()
                        if (state.activeCategory in listOf(LibraryCategory.GRAMMAR, LibraryCategory.READING, LibraryCategory.AUDIO, LibraryCategory.VIDEO)) {
                            VajehbanTextField(raw, {
                                viewModel.onIntent(if (grammar) LibraryIntent.GrammarQueryChanged(it) else LibraryIntent.ListQueryChanged(it))
                            }, stringResource(when (state.activeCategory) {
                                LibraryCategory.GRAMMAR -> Res.string.l42_g
                                LibraryCategory.READING -> if (personal) Res.string.r45_search else Res.string.l42_r
                                LibraryCategory.AUDIO -> Res.string.l42_a
                                LibraryCategory.VIDEO -> Res.string.v44_search
                                else -> Res.string.resource_list_search
                            }), search = true, clearLabel = stringResource(Res.string.dict_clear))
                        }
                        if (levels.isNotEmpty()) LevelChooser(levels, state.level, viewModel::onIntent)
                        when (state.activeCategory) {
                            LibraryCategory.MEDIA -> {
                                SceneImage(Res.drawable.vb_scene_04, 161.dp)
                                listOf(
                                    Res.string.lib_podcast to LibraryIntent.OpenAudio(LibraryCatalog.audioItems.first { it.id == 2L }),
                                    Res.string.lib_news to LibraryIntent.OpenAudio(LibraryCatalog.audioItems.first { it.id == 3L }),
                                    Res.string.lib_read to LibraryIntent.OpenCategory(LibraryCategory.READING),
                                    Res.string.lib_import to LibraryIntent.OpenCategory(LibraryCategory.IMPORT),
                                    Res.string.lib_download to LibraryIntent.OpenCategory(LibraryCategory.DOWNLOADS),
                                ).forEachIndexed { index, (label, action) ->
                                    val (icon, tint, bg) = when (index) {
                                        0 -> Triple(VajehbanIcons.Headphones, colors.brand, colors.lavender)
                                        1 -> Triple(VajehbanIcons.FileText, colors.success, colors.mint)
                                        2 -> Triple(VajehbanIcons.Shelves, colors.orange, colors.amber)
                                        3 -> Triple(VajehbanIcons.Pencil, colors.pink, colors.rose)
                                        else -> Triple(VajehbanIcons.Layers, colors.brand, colors.lavender)
                                    }
                                    VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(action) }) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Icon(icon, null, Modifier.size(40.dp).background(bg, RoundedCornerShape(12.dp)).padding(9.dp), tint)
                                            Column(Modifier.weight(1f)) {
                                                Text(stringResource(label), color = colors.ink, fontWeight = FontWeight.Bold)
                                                val detail = when (action) {
                                                    is LibraryIntent.OpenAudio -> action.item.level + " · " + stringResource(Res.string.lib_lines, action.item.lines.size.toFa())
                                                    else -> when (label) {
                                                        Res.string.lib_download -> stringResource(Res.string.z109_local, LibraryCatalog.audioItems.size.toFa())
                                                        Res.string.lib_read -> stringResource(Res.string.lib_count_stories, (state.stories.size + state.personal.size).toFa())
                                                        else -> stringResource(Res.string.reader_body)
                                                    }
                                                }
                                                Text(detail, color = colors.muted, fontSize = 12.sp)
                                            }
                                            Icon(VajehbanIcons.Next, null, tint = colors.muted)
                                        }
                                    }
                                }
                            }
                            LibraryCategory.DOWNLOADS -> {
                                state.studyPack?.let { pack ->
                                    StudyPackDownloadCard(
                                        pack, state.studyPackBusy, state.studyPackResult, viewModel::onIntent,
                                    )
                                }
                                VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                                    Text(stringResource(Res.string.z109_local, LibraryCatalog.audioItems.size.toFa()), color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text(stringResource(Res.string.lib_download_note), color = colors.muted)
                                }
                                LibraryCatalog.audioItems.forEach { row ->
                                    VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(LibraryIntent.OpenAudio(row)) }) {
                                        BidiText(row.title, Modifier.fillMaxWidth(), color = colors.ink, fontWeight = FontWeight.Bold)
                                        Text(stringResource(Res.string.lib_lines, row.lines.size.toFa()), color = colors.muted)
                                    }
                                }
                            }
                            LibraryCategory.IMPORT -> {
                                if (!state.bookEditor) {
                                    SceneImage(Res.drawable.vb_scene_07, 173.dp)
                                    if (!resume) {
                                        if (onPickText != null) StudyListRow(0, VajehbanIcons.Folder,
                                            stringResource(Res.string.book_file), stringResource(when {
                                                pdfSupported -> Res.string.book_pdf
                                                epubSupported -> Res.string.book_types
                                                else -> Res.string.book_txt
                                            }), pick)
                                        StudyListRow(1, VajehbanIcons.Scan, stringResource(Res.string.book_scan),
                                            stringResource(if (imageScan) Res.string.scan_short else Res.string.book_scandesc), onScanPage)
                                    }
                                    StudyListRow(2, VajehbanIcons.FileText,
                                        stringResource(if (resume) Res.string.book_resume_edit else Res.string.book_paste),
                                        if (resume) state.importTitle.ifBlank { state.importBodyDe.take(48) }
                                        else stringResource(Res.string.book_pastedesc), edit)
                                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.surface)
                                        .toggleable(state.detectChapters, enabled = !state.importing,
                                            role = androidx.compose.ui.semantics.Role.Switch) {
                                            viewModel.onIntent(LibraryIntent.ToggleChapters)
                                        }.padding(15.dp),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Text(stringResource(Res.string.book_split), Modifier.weight(1f),
                                            color = colors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Box(Modifier.size(46.dp, 26.dp)
                                            .background(if (state.detectChapters) colors.primary else colors.muted, RoundedCornerShape(15.dp))
                                            .padding(3.dp),
                                            contentAlignment = if (state.detectChapters) Alignment.CenterStart else Alignment.CenterEnd) {
                                            Box(Modifier.size(20.dp).background(colors.inverse, RoundedCornerShape(10.dp)))
                                        }
                                    }
                                    Text(stringResource(Res.string.book_notice), color = colors.muted, fontSize = 15.sp)
                                } else {
                                    VajehbanCard {
                                    VajehbanTextField(state.importTitle, { viewModel.onIntent(LibraryIntent.ImportTitleChanged(it)) }, stringResource(Res.string.reader_name))
                                        Spacer(Modifier.height(8.dp))
                                        VajehbanTextField(state.importBodyDe, { viewModel.onIntent(LibraryIntent.ImportBodyChanged(it)) }, stringResource(Res.string.reader_body), modifier = Modifier.heightIn(min = 120.dp, max = 260.dp), singleLine = false, inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                                        Spacer(Modifier.height(8.dp))
                                        Text(stringResource(Res.string.reader_level), color = colors.ink)
                                        LevelChooser(personalLevels, state.importLevel, viewModel::onIntent, importing = true)
                                        Text(stringResource(Res.string.reader_hint), color = colors.muted, fontSize = 12.sp)
                                        if (state.importFailed) Text(stringResource(Res.string.reader_failed), color = colors.error)
                                        VajehbanPrimaryButton(stringResource(Res.string.reader_save),
                                            { viewModel.onIntent(LibraryIntent.SavePersonalStory) }, Modifier.fillMaxWidth(),
                                            enabled = !state.importing && state.importBodyDe.isNotBlank())
                                        if (!state.importing) VajehbanSecondaryButton(stringResource(Res.string.reader_open),
                                            { viewModel.onIntent(LibraryIntent.SaveImportedStory) }, Modifier.fillMaxWidth())
                                    }
                                }
                            }
                            LibraryCategory.GRAMMAR -> {
                                SceneImage(Res.drawable.vb_scene_03, 150.dp)
                                val items = LibraryCatalog.grammarTopics.filter { it.matches(state.level, query, it.shortTitle()) }
                                if (items.isEmpty()) Text(stringResource(Res.string.l42_empty), color = colors.muted)
                                items.forEachIndexed { index, topic ->
                                    val difficulty = when (topic.id) {
                                        1L, 2L -> stringResource(Res.string.lib_beginner)
                                        7L, 11L -> stringResource(Res.string.z129_medium)
                                        else -> topic.level
                                    }
                                    StudyListRow(index, VajehbanIcons.TabLibrary, topic.shortTitle(),
                                        stringResource(Res.string.lib_minutes, difficulty, topic.studyMinutes().toFa())) { viewModel.onIntent(LibraryIntent.OpenGrammar(topic)) }
                                }
                            }
                            LibraryCategory.READING -> {
                                if (state.showImportBox) {
                                    VajehbanCard {
                                        VajehbanTextField(state.importTitle, { viewModel.onIntent(LibraryIntent.ImportTitleChanged(it)) }, stringResource(Res.string.reader_name))
                                        Spacer(Modifier.height(8.dp))
                                        VajehbanTextField(state.importBodyDe, { viewModel.onIntent(LibraryIntent.ImportBodyChanged(it)) }, stringResource(Res.string.reader_body), modifier = Modifier.heightIn(min = 120.dp, max = 260.dp), singleLine = false, inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                                        Spacer(Modifier.height(8.dp))
                                        Text(stringResource(Res.string.reader_level), color = colors.ink)
                                        LevelChooser(personalLevels, state.importLevel, viewModel::onIntent, importing = true)
                                        Text(stringResource(Res.string.reader_hint), color = colors.muted, fontSize = 12.sp)
                                        if (state.importFailed) Text(stringResource(Res.string.reader_failed), color = colors.error)
                                        VajehbanPrimaryButton(stringResource(Res.string.reader_save),
                                            { viewModel.onIntent(LibraryIntent.SavePersonalStory) }, Modifier.fillMaxWidth(),
                                            enabled = !state.importing && state.importBodyDe.isNotBlank())
                                        if (!state.importing) VajehbanSecondaryButton(stringResource(Res.string.reader_open),
                                            { viewModel.onIntent(LibraryIntent.SaveImportedStory) }, Modifier.fillMaxWidth())
                                    }
                                }
                                SceneImage(if (state.personalOnly) Res.drawable.vb_scene_06 else Res.drawable.vb_scene_01, 150.dp)
                                val available = if (state.personalOnly) state.personal else state.stories
                                val items = remember(available, state.level, query) { available.filter { it.matches(state.level, query) } }
                                if (items.isEmpty()) Text(stringResource(if (available.isEmpty()) Res.string.reader_empty else Res.string.l42_empty), color = colors.muted)
                                items.forEachIndexed { index, story ->
                                    StudyListRow(index, VajehbanIcons.FileText, story.titleFa.ifBlank { story.titleDe },
                                        if (personal) listOfNotNull(story.level.takeIf { it.isNotBlank() },
                                            stringResource(Res.string.r45_size, story.sections().size.toFa()),
                                            stringResource(Res.string.reader_count, (state.linkedCounts[story.id] ?: 0).toFa())).joinToString(" · ") else {
                                            val count = story.wordCount()
                                            stringResource(Res.string.lib_read_time, count.toFa(), ((count + 29) / 30).coerceAtLeast(1).toFa())
                                        }) {
                                        viewModel.onIntent(LibraryIntent.OpenStory(story))
                                    }
                                }
                                if (!personal) VajehbanSecondaryButton(stringResource(Res.string.reader_saved),
                                    { viewModel.onIntent(LibraryIntent.TogglePersonal) }, Modifier.fillMaxWidth())
                            }
                            LibraryCategory.AUDIO -> {
                                SceneImage(Res.drawable.vb_scene_04, 150.dp)
                                val station = stringResource(Res.string.l42_station)
                                val items = remember(state.level, query, station) { LibraryCatalog.audioItems.filter { it.matches(state.level, query, station) } }
                                if (items.isEmpty()) Text(stringResource(Res.string.l42_empty), color = colors.muted)
                                items.forEachIndexed { index, item ->
                                    StudyListRow(index, VajehbanIcons.Headphones, item.displayTitle(station),
                                        listOf(item.kind, item.level, stringResource(Res.string.lib_lines, item.lines.size.toFa())).joinToString(" · ")) {
                                        viewModel.onIntent(LibraryIntent.OpenAudio(item))
                                    }
                                }
                            }
                            LibraryCategory.VIDEO -> {
                                SceneImage(Res.drawable.vb_scene_03, 150.dp)
                                val items = remember(state.level, query) { LibraryCatalog.videos.filter { it.matches(state.level, query) } }
                                if (items.isEmpty()) Text(stringResource(Res.string.l42_empty), color = colors.muted)
                                items.forEachIndexed { index, video ->
                                    StudyListRow(index, VajehbanIcons.Play, video.title,
                                        video.level + " · " + stringResource(Res.string.lib_lines, video.subtitles.size.toFa())) { viewModel.onIntent(LibraryIntent.OpenVideo(video)) }
                                }
                            }
                            else -> Unit
                        }
                    }
                    if (bookChooser) {
                        VajehbanPrimaryButton(stringResource(when {
                            resume -> Res.string.book_resume_edit
                            onPickText == null -> Res.string.book_edit
                            else -> Res.string.book_file
                        }), pick, Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 28.dp), enabled = !state.importing)
                    }
                    if (personal) VajehbanPrimaryButton(
                        stringResource(if (state.showImportBox) Res.string.reader_close else Res.string.reader_add),
                        { viewModel.onIntent(LibraryIntent.ToggleImportBox) }, Modifier.fillMaxWidth().padding(18.dp))
                }
            }

            else -> {
                val tiles = listOf(
                    TileSpec(LibraryCategory.GRAMMAR, stringResource(Res.string.lib_grammar),
                        stringResource(Res.string.lib_count_grammar, LibraryCatalog.grammarTopics.size.toFa()), VajehbanIcons.Spelling, colors.lavender, colors.brand),
                    TileSpec(LibraryCategory.READING, stringResource(Res.string.lib_read_now),
                        stringResource(Res.string.lib_count_stories, state.stories.size.toFa()), VajehbanIcons.TabLibrary, colors.mint, colors.success),
                    TileSpec(LibraryCategory.AUDIO, stringResource(Res.string.lib_listen),
                        stringResource(Res.string.lib_count_audio, LibraryCatalog.audioItems.size.toFa()), VajehbanIcons.Headphones, colors.amber, colors.orange),
                    TileSpec(LibraryCategory.BOOKS, stringResource(Res.string.lib_words_books),
                        stringResource(Res.string.lib_book_detail), VajehbanIcons.Shelves, colors.rose, colors.pink),
                    TileSpec(LibraryCategory.VIDEO, stringResource(Res.string.lib_title_video),
                        stringResource(Res.string.lib_count_video, LibraryCatalog.videos.size.toFa()), VajehbanIcons.Camera, colors.lavender, colors.brand),
                    TileSpec(LibraryCategory.NOTES, stringResource(Res.string.lib_notes),
                        stringResource(Res.string.lib_count_note, state.noteCount.toFa()), VajehbanIcons.Notebook, colors.mint, colors.success),
                    TileSpec(LibraryCategory.PRACTICE, stringResource(Res.string.home_quick_practice),
                        stringResource(Res.string.lib_drill_detail), VajehbanIcons.Bolt, colors.amber, colors.orange),
                    TileSpec(LibraryCategory.AI, stringResource(Res.string.lib_tutor),
                        stringResource(Res.string.lib_converse), VajehbanIcons.Chat, colors.rose, colors.pink),
                )
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    com.kazemieh.vajehban.designsystem.components.TabHeading(
                        stringResource(Res.string.tab_library), stringResource(Res.string.reader_saved)
                    ) { viewModel.onIntent(LibraryIntent.OpenPersonal) }
                    val needle = resourceKey(state.resourceQuery)
                    fun matches(text: String) = resourceKey(text).contains(needle, ignoreCase = true)
                    val visible = tiles.filter { matches(it.title) || matches(it.subtitle) }
                    val personal = matches(stringResource(Res.string.reader_saved)) ||
                        matches(stringResource(Res.string.lib_personal))
                    val media = matches(stringResource(Res.string.lib_media))
                    VajehbanTextField(
                        state.resourceQuery,
                        { viewModel.onIntent(LibraryIntent.ResourceQueryChanged(it)) },
                        stringResource(Res.string.lib_find),
                        search = true, clearLabel = stringResource(Res.string.dict_reset),
                        onSearchSubmit = {
                            // Do not guess when more than one destination matches the query.
                            val matches = visible.size + listOf(personal, media).count { it }
                            if (needle.isNotBlank() && matches == 1) {
                                viewModel.onIntent(when {
                                    personal -> LibraryIntent.OpenPersonal
                                    media -> LibraryIntent.OpenCategory(LibraryCategory.MEDIA)
                                    else -> LibraryIntent.OpenCategory(visible.single().category)
                                })
                            }
                        },
                    )
                    if (visible.isEmpty() && !personal && !media) Text(stringResource(Res.string.library_no_match), color = colors.muted)
                    visible.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { t ->
                                com.kazemieh.vajehban.designsystem.components.CategoryTile(
                                    Modifier.weight(1f), t.title, t.subtitle, t.icon, t.tintBg, t.tintFg,
                                ) { viewModel.onIntent(LibraryIntent.OpenCategory(t.category)) }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    if (personal) VajehbanCard(Modifier.fillMaxWidth(), radius = 18.dp, borderColor = colors.surface,
                        contentPadding = PaddingValues(12.dp), onClick = { viewModel.onIntent(LibraryIntent.OpenPersonal) }) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(colors.lavender), contentAlignment = Alignment.Center) {
                                Icon(VajehbanIcons.FileText, null, Modifier.size(23.dp), colors.brand)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(Res.string.reader_saved), color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(stringResource(Res.string.lib_personal), color = colors.muted, fontSize = 13.sp)
                            }
                            Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), colors.muted)
                        }
                    }
                    if (media) {
                        Spacer(Modifier.height(12.dp))
                        VajehbanSecondaryButton(stringResource(Res.string.lib_media),
                            { viewModel.onIntent(LibraryIntent.OpenCategory(LibraryCategory.MEDIA)) }, Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

private fun resourceKey(text: String) =
    com.kazemieh.vajehban.linguistics.GermanLinguistics.normalizePersian(text.replace('\u200c', ' ')).replace(" ", "")

private data class TileSpec(
    val category: LibraryCategory,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tintBg: Color,
    val tintFg: Color,
)
