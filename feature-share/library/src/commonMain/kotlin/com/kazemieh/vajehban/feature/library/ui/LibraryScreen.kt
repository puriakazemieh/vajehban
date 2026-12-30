package com.kazemieh.vajehban.feature.library.ui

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
                        story.paragraphs.forEach { (de, fa) ->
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
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar(title = item.title, onClose = { viewModel.onIntent(LibraryIntent.CloseDetail) }, closeIcon = "›")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SceneImage(Res.drawable.vb_scene_04, 220.dp)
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
                                    Text("🔁 حلقه A-B", color = if (state.loopAbActive) Color.White else colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            VajehbanPrimaryButton(
                                text = "▶ پخش خط‌به‌خط",
                                onClick = { onPlayTts(item.lines.joinToString(". ") { it.first }, state.audioSpeed) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        item.lines.forEach { (de, fa) ->
                            VajehbanCard(onClick = { onPlayTts(de, state.audioSpeed) }) {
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
                                Spacer(Modifier.height(6.dp))
                                Text(fa, color = colors.textSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            state.activeCategory != null -> {
                val catTitle = when (state.activeCategory) {
                    LibraryCategory.GRAMMAR -> "گرامر آلمانی به فارسی"
                    LibraryCategory.READING -> "متن‌های خواندن و ایمپورت"
                    LibraryCategory.AUDIO -> "شنیداری، آهنگ و پادکست آهسته"
                    LibraryCategory.VIDEO -> "ویدیوهای آموزشی"
                    else -> "کتابخانه"
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar(title = catTitle, onClose = { viewModel.onIntent(LibraryIntent.BackToGrid) }, closeIcon = "›")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (state.activeCategory != LibraryCategory.GRAMMAR) {
                            VajehbanTextField(
                                state.listQuery, { viewModel.onIntent(LibraryIntent.ListQueryChanged(it)) },
                                stringResource(Res.string.resource_list_search),
                            )
                        }
                        val query = state.listQuery.trim()
                        when (state.activeCategory) {
                            LibraryCategory.GRAMMAR -> {
                                VajehbanTextField(
                                    value = state.grammarQuery,
                                    onValueChange = { viewModel.onIntent(LibraryIntent.GrammarQueryChanged(it)) },
                                    placeholder = "جستجو در مباحث گرامر...",
                                )
                                SceneImage(Res.drawable.vb_scene_03, 148.dp)
                                LibraryCatalog.grammarTopics
                                    .filter { state.grammarQuery.isBlank() || it.title.contains(state.grammarQuery, true) || it.summaryFa.contains(state.grammarQuery, true) }
                                    .forEach { topic ->
                                        VajehbanCard(onClick = { viewModel.onIntent(LibraryIntent.OpenGrammar(topic)) }) {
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
                                SceneImage(Res.drawable.vb_scene_01, 148.dp)
                                val available = if (state.personalOnly) state.personal else state.stories
                                if (available.isEmpty()) Text(stringResource(Res.string.reader_empty), color = colors.muted)
                                available.filter { it.titleDe.contains(query, true) || it.titleFa.contains(query) }.forEach { st ->
                                    VajehbanCard(onClick = { viewModel.onIntent(LibraryIntent.OpenStory(st)) }) {
                                        Text(st.level.ifBlank { stringResource(Res.string.reader_tag) }, color = colors.successText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        BidiText(st.titleDe, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                        if (st.titleFa.isNotBlank()) Text(st.titleFa, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                            LibraryCategory.AUDIO -> {
                                SceneImage(Res.drawable.vb_scene_04, 148.dp)
                                LibraryCatalog.audioItems.filter { it.title.contains(query, true) || it.artistOrSource.contains(query, true) }.forEach { item ->
                                    VajehbanCard(onClick = { viewModel.onIntent(LibraryIntent.OpenAudio(item)) }) {
                                        Text("${item.kind} · ${item.level}", color = colors.orange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(item.title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(item.artistOrSource, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                            LibraryCategory.VIDEO -> {
                                SceneImage(Res.drawable.vb_scene_03, 148.dp)
                                LibraryCatalog.videos.filter { it.title.contains(query, true) || it.descFa.contains(query) }.forEach { v ->
                                    VajehbanCard(onClick = { viewModel.onIntent(LibraryIntent.OpenVideo(v)) }) {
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
                // Exact 8-category 2-column grid from design handoff!
                val tiles = listOf(
                    TileSpec(LibraryCategory.GRAMMAR, "گرامر", "${LibraryCatalog.grammarTopics.size.toFa()} مبحث", "د", colors.lavender, colors.brand),
                    TileSpec(LibraryCategory.READING, "متن‌های خواندن", "${state.stories.size.toFa()} داستان + ایمپورت", "م", colors.successTint, colors.successText),
                    TileSpec(LibraryCategory.AUDIO, "شنیداری و آهنگ", "${LibraryCatalog.audioItems.size.toFa()} فایل صوتی", "♪", colors.amberTint, colors.orange),
                    TileSpec(LibraryCategory.BOOKS, "لغت کتاب‌ها", "Starten Wir / Menschen", "ک", colors.rose, colors.pink),
                    TileSpec(LibraryCategory.VIDEO, "ویدیوهای آموزشی", "${LibraryCatalog.videos.size.toFa()} ویدیو + زیرنویس", "►", colors.violetTint, colors.violet),
                    TileSpec(LibraryCategory.NOTES, "یادداشت‌ها", "تبدیل به فلش‌کارت", "✎", colors.mint, colors.success),
                    TileSpec(LibraryCategory.PRACTICE, "تمرین سریع", "۳۶+ تمرین و بازی", "⚡", colors.orangeTint, colors.orange),
                    TileSpec(LibraryCategory.AI, "چت با هوش مصنوعی", "۱۴ ابزار هوشمند AI", "✦", colors.rose, colors.pink),
                )
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(Res.string.tab_library), color = colors.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    VajehbanTextField(
                        state.resourceQuery,
                        { viewModel.onIntent(LibraryIntent.ResourceQueryChanged(it)) },
                        stringResource(Res.string.library_search),
                    )
                    val visible = tiles.filter {
                        it.title.contains(state.resourceQuery.trim(), ignoreCase = true) ||
                            it.subtitle.contains(state.resourceQuery.trim(), ignoreCase = true)
                    }
                    if (visible.isEmpty()) Text(stringResource(Res.string.library_no_match), color = colors.muted)
                    visible.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { t ->
                                VajehbanCard(
                                    backgroundColor = t.tintBg, borderColor = t.tintBg,
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 122.dp),
                                    onClick = { viewModel.onIntent(LibraryIntent.OpenCategory(t.category)) },
                                ) {
                                    Box(
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(t.tintBg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        when (t.category) {
                                            LibraryCategory.NOTES -> Icon(VajehbanIcons.Pencil, contentDescription = null, tint = t.tintFg, modifier = Modifier.size(20.dp))
                                            LibraryCategory.PRACTICE -> Icon(VajehbanIcons.Bolt, contentDescription = null, tint = t.tintFg, modifier = Modifier.size(20.dp))
                                            LibraryCategory.VIDEO -> Icon(VajehbanIcons.Play, contentDescription = null, tint = t.tintFg, modifier = Modifier.size(20.dp))
                                            else -> Text(t.glyph, color = t.tintFg, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(t.title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(t.subtitle, color = colors.textSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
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
    val glyph: String,
    val tintBg: Color,
    val tintFg: Color,
)
