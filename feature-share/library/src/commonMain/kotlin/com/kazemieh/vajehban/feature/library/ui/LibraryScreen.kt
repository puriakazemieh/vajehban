package com.kazemieh.vajehban.feature.library.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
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
                val g = state.selectedGrammar!!
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar(title = g.title, onClose = { viewModel.onIntent(LibraryIntent.CloseDetail) }, closeIcon = "›")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        VajehbanCard(backgroundColor = colors.lavender, borderColor = colors.lavender) {
                            Text("سطح ${g.level}", color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(g.summaryFa, color = colors.textPrimary, fontSize = 14.sp, lineHeight = 23.sp)
                        }
                        VajehbanCard {
                            Text("مثال‌های کاربردی", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            g.examples.forEach { (de, fa) ->
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        BidiText(de, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                                        Text(fa, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                    Text("🔊", modifier = Modifier.clickable { onPlayTts(de, 1.0f) }.padding(6.dp))
                                }
                            }
                        }
                        VajehbanPrimaryButton(
                            text = "تمرین تعاملی این مبحث 🎯",
                            onClick = { onOpenDrill(g.relatedDrillId) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            state.selectedStory != null -> {
                val story = state.selectedStory!!
                androidx.compose.runtime.DisposableEffect(story.id) { onDispose { onStopTts() } }
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar(
                        title = story.titleDe,
                        onClose = { viewModel.onIntent(LibraryIntent.CloseDetail) },
                        trailingText = story.level,
                        closeIcon = "›",
                    )
                    val readerScroll = androidx.compose.runtime.saveable.rememberSaveable(
                        story.id, saver = androidx.compose.foundation.ScrollState.Saver,
                    ) { androidx.compose.foundation.ScrollState(state.readerOffset) }
                    androidx.compose.runtime.DisposableEffect(story.id, readerScroll) {
                        onDispose {
                            viewModel.onIntent(LibraryIntent.SavePosition(story.id, readerScroll.value))
                        }
                    }
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(readerScroll).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SceneImage(Res.drawable.vb_scene_01, 166.dp)
                        BidiText(story.titleDe, color = colors.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VajehbanSecondaryButton(
                                text = if (state.bilingualParallel) "دوزبانه: روشن ✓" else "دوزبانه: خاموش",
                                onClick = { viewModel.onIntent(LibraryIntent.ToggleBilingual) },
                                height = 38.dp,
                                modifier = Modifier.weight(1f),
                            )
                            VajehbanSecondaryButton(
                                text = "🔊 خوانش متن",
                                onClick = { onPlayTts(story.paragraphs.joinToString(" ") { it.first }, 0.9f) },
                                height = 38.dp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Text("روی هر واژه‌ی آلمانی بزن تا دیکشنری آنی باز شود (الگوی ۴ رنگ تسلط LingQ)", color = colors.textSecondary, fontSize = 11.sp)
                        story.paragraphs.forEachIndexed { index, (de, fa) ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(Res.string.lib_progress, (index + 1).toFa(), story.paragraphs.size.toFa()),
                                    modifier = Modifier.weight(1f), color = if (index == state.currentLine) colors.brand else colors.muted)
                                androidx.compose.material3.IconButton({
                                    viewModel.onIntent(LibraryIntent.Line(index))
                                    onPlayTts(de, 0.9f)
                                }) { Icon(VajehbanIcons.Speaker, stringResource(Res.string.lib_read_section), tint = colors.brand) }
                            }
                            VajehbanCard {
                                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    de.split(" ").forEach { token ->
                                        val clean = token.trim('.', ',', '!', '?', ';', ':').lowercase()
                                        val status = state.knownLexemes[clean] ?: LexemeStatus.NEW
                                        val bg = when (status) {
                                            LexemeStatus.NEW -> colors.lexemeNewBg
                                            LexemeStatus.SEEN -> colors.lexemeSeenBg
                                            LexemeStatus.LEARNING -> colors.lexemeLearningBg
                                            LexemeStatus.KNOWN -> Color.Transparent
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(bg)
                                                .clickable {
                                                    viewModel.onIntent(LibraryIntent.CycleLexemeMastery(token))
                                                    onOpenWordPopup(token)
                                                }
                                                .padding(horizontal = 5.dp, vertical = 2.dp),
                                        ) {
                                            BidiText(token, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                                }
                                if (state.bilingualParallel && fa.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(fa, color = colors.textSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            state.selectedAudio != null -> {
                val item = state.selectedAudio!!
                androidx.compose.runtime.DisposableEffect(item.id) { onDispose { onStopTts() } }
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar(title = item.title, onClose = { viewModel.onIntent(LibraryIntent.CloseDetail) }, closeIcon = "›")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SceneImage(if (item.id == 3L) Res.drawable.vb_scene_01 else Res.drawable.vb_scene_04, 180.dp)
                        VajehbanCard(backgroundColor = colors.amberTint, borderColor = colors.orange.copy(alpha = 0.3f)) {
                            Text("${item.kind} · ${item.artistOrSource} (${item.level})", color = colors.orange, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0.75f to "۰.۷۵x", 1.0f to "۱x", 1.25f to "۱.۲۵x").forEach { (spd, lbl) ->
                                    val active = state.audioSpeed == spd
                                    Box(
                                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(if (active) colors.textPrimary else colors.card)
                                            .clickable { viewModel.onIntent(LibraryIntent.SetAudioSpeed(spd)) }.padding(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Text(lbl, color = if (active) colors.card else colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(if (state.loopAbActive) colors.primary else colors.card)
                                        .clickable { viewModel.onIntent(LibraryIntent.ToggleLoopAb) }.padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text(stringResource(Res.string.lib_repeat), color = if (state.loopAbActive) Color.White else colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            VajehbanPrimaryButton(
                                text = stringResource(Res.string.lib_tts),
                                onClick = {
                                    val end = state.endLine ?: state.currentLine
                                    val range = if (state.loopAbActive) item.lines.slice(state.currentLine..end) else item.lines.drop(state.currentLine)
                                    val text = range.joinToString(". ") { it.first }
                                    onPlayTts(if (state.loopAbActive) "$text. $text" else text, state.audioSpeed)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        VajehbanSecondaryButton(stringResource(Res.string.lib_stop), onStopTts, Modifier.fillMaxWidth())
                        item.lines.forEachIndexed { index, (de, fa) ->
                            val active = index in state.currentLine..(state.endLine ?: state.currentLine)
                            VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = if (active) colors.lavender else colors.card,
                                onClick = {
                                    viewModel.onIntent(LibraryIntent.Line(index))
                                    onPlayTts(de, state.audioSpeed)
                                }) {
                                if (state.loopAbActive) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        VajehbanSecondaryButton(stringResource(Res.string.lib_start),
                                            { viewModel.onIntent(LibraryIntent.Line(index)) }, Modifier.weight(1f))
                                        VajehbanSecondaryButton(stringResource(Res.string.lib_end),
                                            { viewModel.onIntent(LibraryIntent.MarkEnd(index)) }, Modifier.weight(1f),
                                            enabled = index >= state.currentLine)
                                    }
                                }
                                BidiText(de, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(fa, color = colors.textSecondary, fontSize = 12.sp)
                            }
                        }

                        // LyricsTraining fill-in-the-blank mini-game
                        VajehbanCard {
                            Text("🎵 بازی جای‌خالی لیریک / شنیداری", color = colors.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("واژه‌ی کلیدی گم‌شده در متن را بشنو و بنویس:", color = colors.textSecondary, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(
                                value = state.lyricsGameInput,
                                onValueChange = { viewModel.onIntent(LibraryIntent.LyricsInputChanged(it)) },
                                placeholder = "واژه‌ی آلمانی...",
                            )
                            Spacer(Modifier.height(8.dp))
                            VajehbanSecondaryButton(
                                text = "بررسی پاسخ",
                                onClick = { viewModel.onIntent(LibraryIntent.CheckLyricsGame) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (state.lyricsGameChecked) {
                                val ok = state.lyricsGameInput.trim().equals(item.lyricsBlankWord, ignoreCase = true)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (ok) "✅ آفرین! واژه‌ی درست: ${item.lyricsBlankWord}" else "❌ پاسخ درست: ${item.lyricsBlankWord}",
                                    color = if (ok) colors.successText else colors.error,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }

            state.selectedVideo != null -> {
                val v = state.selectedVideo!!
                androidx.compose.runtime.DisposableEffect(v.id) { onDispose { onStopTts() } }
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar(title = v.title, onClose = { viewModel.onIntent(LibraryIntent.CloseDetail) }, closeIcon = "›")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SceneImage(Res.drawable.vb_scene_03, 194.dp)
                        Text(stringResource(Res.string.video_missing), color = colors.muted)
                        VajehbanSecondaryButton(
                            stringResource(Res.string.subtitles_audio),
                            { onPlayTts(v.subtitles.joinToString(" ") { it.first }, 1.0f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(v.descFa, color = colors.textSecondary, fontSize = 13.sp)
                        Text("زیرنویس دوزبانه‌ی کلیک‌پذیر (روی هر کلمه بزن):", color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        v.subtitles.forEach { (de, fa) ->
                            VajehbanCard {
                                androidx.compose.runtime.CompositionLocalProvider(
                                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr,
                                ) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        de.split(" ").forEach { tok ->
                                            Box(
                                                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(colors.violetTint)
                                                    .clickable { onOpenWordPopup(tok) }.padding(horizontal = 5.dp, vertical = 2.dp),
                                            ) {
                                                BidiText(tok, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(fa, color = colors.textSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            state.activeCategory != null -> {
                val catTitle = when (state.activeCategory) {
                    LibraryCategory.GRAMMAR -> stringResource(Res.string.lib_grammar)
                    LibraryCategory.READING -> stringResource(Res.string.lib_read_now)
                    LibraryCategory.AUDIO -> stringResource(Res.string.lib_listen)
                    LibraryCategory.VIDEO -> stringResource(Res.string.lib_video)
                    LibraryCategory.MEDIA -> stringResource(Res.string.lib_media)
                    LibraryCategory.IMPORT -> stringResource(Res.string.lib_import)
                    LibraryCategory.DOWNLOADS -> stringResource(Res.string.lib_download)
                    else -> stringResource(Res.string.tab_library)
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar(title = catTitle, onClose = { viewModel.onIntent(LibraryIntent.BackToGrid) }, closeIcon = "›")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val levels = when (state.activeCategory) {
                            LibraryCategory.GRAMMAR -> LibraryCatalog.grammarTopics.map { it.level }
                            LibraryCategory.READING -> if (state.personalOnly) emptyList() else state.stories.map { it.level }
                            LibraryCategory.AUDIO -> LibraryCatalog.audioItems.map { it.level }
                            LibraryCategory.VIDEO -> LibraryCatalog.videos.map { it.level }
                            else -> emptyList()
                        }.distinct().sorted()
                        if (state.activeCategory in listOf(LibraryCategory.READING, LibraryCategory.AUDIO, LibraryCategory.VIDEO)) {
                            VajehbanTextField(
                                state.listQuery, { viewModel.onIntent(LibraryIntent.ListQueryChanged(it)) },
                                stringResource(Res.string.resource_list_search),
                            )
                        }
                        val query = state.listQuery.trim()
                        if (levels.isNotEmpty()) {
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (listOf<String?>(null) + levels).forEach { level ->
                                    androidx.compose.material3.FilterChip(state.level == level,
                                        { viewModel.onIntent(LibraryIntent.SetLevel(level)) },
                                        label = { Text(level ?: stringResource(Res.string.lib_filter)) })
                                }
                            }
                        }
                        when (state.activeCategory) {
                            LibraryCategory.MEDIA -> {
                                SceneImage(Res.drawable.vb_scene_04, 158.dp)
                                listOf(
                                    Res.string.lib_podcast to LibraryIntent.OpenAudio(LibraryCatalog.audioItems.first { it.id == 2L }),
                                    Res.string.lib_news to LibraryIntent.OpenAudio(LibraryCatalog.audioItems.first { it.id == 3L }),
                                    Res.string.lib_read to LibraryIntent.OpenCategory(LibraryCategory.READING),
                                    Res.string.lib_import to LibraryIntent.OpenCategory(LibraryCategory.IMPORT),
                                    Res.string.lib_download to LibraryIntent.OpenCategory(LibraryCategory.DOWNLOADS),
                                ).forEach { (label, action) ->
                                    VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(action) }) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Icon(VajehbanIcons.TabLibrary, null, tint = colors.brand)
                                            Text(stringResource(label), Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.Bold)
                                            Text("‹", color = colors.muted)
                                        }
                                    }
                                }
                            }
                            LibraryCategory.DOWNLOADS -> {
                                Text(stringResource(Res.string.lib_download_note), color = colors.muted)
                                LibraryCatalog.audioItems.forEach { row ->
                                    VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(LibraryIntent.OpenAudio(row)) }) {
                                        Text(row.title, color = colors.ink, fontWeight = FontWeight.Bold)
                                        Text(stringResource(Res.string.lib_lines, row.lines.size.toFa()), color = colors.muted)
                                    }
                                }
                            }
                            LibraryCategory.IMPORT -> {
                                SceneImage(Res.drawable.vb_scene_07, 166.dp)
                                Text(stringResource(Res.string.lib_no_file), color = colors.muted)
                                VajehbanCard {
                                    VajehbanTextField(state.importTitle, { viewModel.onIntent(LibraryIntent.ImportTitleChanged(it)) }, stringResource(Res.string.reader_name))
                                        Spacer(Modifier.height(8.dp))
                                        VajehbanTextField(state.importBodyDe, { viewModel.onIntent(LibraryIntent.ImportBodyChanged(it)) }, stringResource(Res.string.reader_body), singleLine = false, inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                                        Spacer(Modifier.height(8.dp))
                                        Text(stringResource(Res.string.reader_hint), color = colors.muted, fontSize = 12.sp)
                                        if (state.importFailed) Text(stringResource(Res.string.reader_failed), color = colors.error)
                                        VajehbanPrimaryButton(stringResource(Res.string.reader_save),
                                            { viewModel.onIntent(LibraryIntent.SavePersonalStory) }, Modifier.fillMaxWidth(),
                                            enabled = !state.importing && state.importBodyDe.isNotBlank())
                                        if (!state.importing) VajehbanSecondaryButton(stringResource(Res.string.reader_open),
                                            { viewModel.onIntent(LibraryIntent.SaveImportedStory) }, Modifier.fillMaxWidth())
                                    }
                            }
                            LibraryCategory.GRAMMAR -> {
                                VajehbanTextField(
                                    value = state.grammarQuery,
                                    onValueChange = { viewModel.onIntent(LibraryIntent.GrammarQueryChanged(it)) },
                                    placeholder = "جستجو در مباحث گرامر...",
                                )
                                SceneImage(Res.drawable.vb_scene_03, 148.dp)
                                LibraryCatalog.grammarTopics.filter { state.level == null || state.level == it.level }
                                    .filter { state.grammarQuery.isBlank() || it.title.contains(state.grammarQuery, true) || it.summaryFa.contains(state.grammarQuery, true) }
                                    .forEach { topic ->
                                        VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(LibraryIntent.OpenGrammar(topic)) }) {
                                            Text(topic.level, color = colors.slate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text(topic.title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                            }
                            LibraryCategory.READING -> {
                                VajehbanSecondaryButton(
                                    text = stringResource(if (state.showImportBox) Res.string.reader_close else Res.string.reader_add),
                                    onClick = { viewModel.onIntent(LibraryIntent.ToggleImportBox) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                VajehbanSecondaryButton(
                                    stringResource(if (state.personalOnly) Res.string.reader_other else Res.string.reader_saved),
                                    { viewModel.onIntent(LibraryIntent.TogglePersonal) }, Modifier.fillMaxWidth(),
                                )
                                if (state.showImportBox) {
                                    VajehbanCard {
                                        VajehbanTextField(state.importTitle, { viewModel.onIntent(LibraryIntent.ImportTitleChanged(it)) }, stringResource(Res.string.reader_name))
                                        Spacer(Modifier.height(8.dp))
                                        VajehbanTextField(state.importBodyDe, { viewModel.onIntent(LibraryIntent.ImportBodyChanged(it)) }, stringResource(Res.string.reader_body), singleLine = false, inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                                        Spacer(Modifier.height(8.dp))
                                        Text(stringResource(Res.string.reader_hint), color = colors.muted, fontSize = 12.sp)
                                        if (state.importFailed) Text(stringResource(Res.string.reader_failed), color = colors.error)
                                        VajehbanPrimaryButton(stringResource(Res.string.reader_save),
                                            { viewModel.onIntent(LibraryIntent.SavePersonalStory) }, Modifier.fillMaxWidth(),
                                            enabled = !state.importing && state.importBodyDe.isNotBlank())
                                        if (!state.importing) VajehbanSecondaryButton(stringResource(Res.string.reader_open),
                                            { viewModel.onIntent(LibraryIntent.SaveImportedStory) }, Modifier.fillMaxWidth())
                                    }
                                }
                                SceneImage(if (state.personalOnly) Res.drawable.vb_scene_06 else Res.drawable.vb_scene_01, 148.dp)
                                val available = if (state.personalOnly) state.personal else state.stories
                                if (available.isEmpty()) Text(stringResource(Res.string.reader_empty), color = colors.muted)
                                available.filter { state.personalOnly || state.level == null || it.level == state.level }.filter { it.titleDe.contains(query, true) || it.titleFa.contains(query) }.forEach { st ->
                                    VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(LibraryIntent.OpenStory(st)) }) {
                                        Text(st.level.ifBlank { stringResource(Res.string.reader_tag) }, color = colors.successText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        BidiText(st.titleDe, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                        if (st.titleFa.isNotBlank()) Text(st.titleFa, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                            LibraryCategory.AUDIO -> {
                                SceneImage(Res.drawable.vb_scene_04, 148.dp)
                                LibraryCatalog.audioItems.filter { state.level == null || state.level == it.level }.filter { it.title.contains(query, true) || it.artistOrSource.contains(query, true) }.forEach { item ->
                                    VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(LibraryIntent.OpenAudio(item)) }) {
                                        Text("${item.kind} · ${item.level}", color = colors.orange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(item.title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(item.artistOrSource, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                            LibraryCategory.VIDEO -> {
                                SceneImage(Res.drawable.vb_scene_03, 148.dp)
                                LibraryCatalog.videos.filter { state.level == null || state.level == it.level }.filter { it.title.contains(query, true) || it.descFa.contains(query) }.forEach { v ->
                                    VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(LibraryIntent.OpenVideo(v)) }) {
                                        Text("${v.level} · ${v.duration}", color = colors.violet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(v.title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(v.descFa, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }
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
                    VajehbanTextField(
                        state.resourceQuery,
                        { viewModel.onIntent(LibraryIntent.ResourceQueryChanged(it)) },
                        stringResource(Res.string.lib_find),
                        search = true,
                    )
                    val visible = tiles.filter {
                        it.title.contains(state.resourceQuery.trim(), ignoreCase = true) ||
                            it.subtitle.contains(state.resourceQuery.trim(), ignoreCase = true)
                    }
                    if (visible.isEmpty()) Text(stringResource(Res.string.library_no_match), color = colors.muted)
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
                    VajehbanCard(Modifier.fillMaxWidth(), radius = 18.dp, borderColor = colors.surface,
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
                    Spacer(Modifier.height(12.dp))
                    VajehbanSecondaryButton(stringResource(Res.string.lib_media),
                        { viewModel.onIntent(LibraryIntent.OpenCategory(LibraryCategory.MEDIA)) }, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

private data class TileSpec(
    val category: LibraryCategory,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tintBg: Color,
    val tintFg: Color,
)
