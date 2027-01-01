package com.kazemieh.vajehban.feature.practice.ui

import com.kazemieh.vajehban.designsystem.components.AnswerChoice
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.kazemieh.vajehban.drill.SentenceWordOrder
import androidx.compose.ui.platform.LocalDensity
import com.kazemieh.vajehban.drill.grammarPractice
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.layout.layoutId
import com.kazemieh.vajehban.designsystem.components.QuestionColumn
import com.kazemieh.vajehban.designsystem.components.QuestionPart
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.foundation.horizontalScroll
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.heightIn
import com.kazemieh.vajehban.designsystem.components.WordIllustration
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.EmptyStateDashed
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanDarkButton
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun PracticeHubScreen(
    onClose: () -> Unit,
    onOpenDrill: (String) -> Unit,
    onStartReviewMode: (String) -> Unit,
    viewModel: PracticeViewModel = koinViewModel(),
) {
    val colors = VajehbanTheme.colors
    val hub by viewModel.state.collectAsStateWithLifecycle()
    val selected = hub.groupIndex
    val scroll = rememberScrollState()
    val select = { index: Int -> viewModel.onIntent(PracticeIntent.SelectGroup(index)) }
    LaunchedEffect(selected) { scroll.scrollTo(0) }
    Box(Modifier.fillMaxSize().background(colors.canvas)) {
        Column(Modifier.fillMaxSize()) {
            com.kazemieh.vajehban.designsystem.components.DetailHeading(
                stringResource(Res.string.explore_practice), onClose,
                stringResource(if (selected == -2) Res.string.drill_popular else Res.string.drill_all),
                { select(if (selected == -2) -1 else -2) },
            )
            Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val listening = PracticeFeatureItem("listeningCard", "", stringResource(Res.string.drill_listen),
                    stringResource(Res.string.drill_listen_sub))
                val grammar = grammarItems()
                val groups = PracticeCatalog.groups.mapIndexed { index, group ->
                    when (index) {
                        1 -> group.copy(items = group.items + grammar)
                        3 -> group.copy(items = listOf(listening) + group.items)
                        4 -> group.copy(items = group.items + listOf(
                            PracticeFeatureItem("everyday", "", stringResource(Res.string.dr9_situations), stringResource(Res.string.dr9_find)),
                            PracticeFeatureItem("sentenceDaily", "", stringResource(Res.string.dr9_sentence), stringResource(Res.string.dr9_make)),
                        ))
                        else -> group
                    }
                }
                val all = groups.flatMap { it.items }.associateBy { it.id }
                val featured = listOf("reverse", "listeningCard", "sentenceBuild", "pronun", "shadow", "speed", "memory", "match")
                val tabs = listOf(-1 to Res.string.drill_popular, 0 to Res.string.drill_cards,
                    1 to Res.string.h38_sentence, 3 to Res.string.drill_voice,
                    2 to Res.string.drill_games, 4 to Res.string.drill_daily)
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val visible = if (LocalDensity.current.fontScale > 1.3f || maxWidth < 310.dp) 3 else 4
                    val width = (maxWidth - 5.dp * (visible - 1)) / visible
                    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
                    LaunchedEffect(selected, visible) {
                        val index = tabs.indexOfFirst { it.first == selected }
                        if (index >= 0) listState.scrollToItem((index - visible + 1).coerceAtLeast(0))
                    }
                    androidx.compose.foundation.lazy.LazyRow(
                        modifier = Modifier.fillMaxWidth().selectableGroup(),
                        state = listState,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        items(tabs.size) { position ->
                            val (index, label) = tabs[position]
                            val active = selected == index
                            Box(Modifier.width(width).heightIn(min = 44.dp).clip(RoundedCornerShape(13.dp))
                                .background(if (active) colors.primary else colors.secondary)
                                .selectable(active, role = Role.Tab) { select(index) }.padding(4.dp),
                                contentAlignment = Alignment.Center) {
                                Text(stringResource(label), color = if (active) colors.inverse else colors.muted,
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(when (selected) {
                        -1 -> stringResource(Res.string.h38_selected, all.size.toFa())
                        -2 -> stringResource(Res.string.drill_all)
                        else -> groups[selected].title
                    }, Modifier.weight(1f), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(if (selected == -2) Res.string.drill_popular else Res.string.drill_all),
                        Modifier.clickable { select(if (selected == -2) -1 else -2) }.padding(6.dp),
                        color = colors.brand, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                val display = when (selected) {
                    -1 -> listOf(PracticeFeatureGroup("", 0, featured.mapNotNull(all::get)))
                    -2 -> groups
                    else -> listOfNotNull(groups.getOrNull(selected))
                }
                val palette = listOf(colors.brand to colors.lavender, colors.success to colors.mint,
                    colors.orange to colors.amber, colors.pink to colors.rose)
                display.forEach { group ->
                    if (selected == -2) Text(group.title, Modifier.clickable { select(groups.indexOf(group)) }.padding(vertical = 6.dp),
                        color = colors.brand, fontWeight = FontWeight.Bold)
                    group.items.chunked(if (LocalDensity.current.fontScale >= 1.4f) 1 else 2).forEachIndexed { row, pair ->
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEachIndexed { index, item ->
                                val (fg, bg) = palette[(row * 2 + index) % palette.size]
                                val (icon, title, sub) = when (item.id) {
                                    "reverse" -> Triple(VajehbanIcons.Layers, Res.string.h38_flash, Res.string.h38_meaning)
                                    "listeningCard" -> Triple(VajehbanIcons.Headphones, Res.string.drill_listen, Res.string.drill_listen_sub)
                                    "sentenceBuild" -> Triple(VajehbanIcons.Puzzle, Res.string.h38_build, Res.string.h38_sort)
                                    "pronun" -> Triple(VajehbanIcons.Microphone, Res.string.h38_pron, Res.string.h38_record)
                                    "shadow" -> Triple(VajehbanIcons.AudioLines, Res.string.h38_shadow, Res.string.h38_echo)
                                    "speed" -> Triple(VajehbanIcons.Timer, Res.string.h38_speed, Res.string.h38_time)
                                    "memory" -> Triple(VajehbanIcons.Brain, Res.string.h38_memory, Res.string.h38_pairs)
                                    "match" -> Triple(VajehbanIcons.Link, Res.string.h38_match, Res.string.h38_join)
                                    else -> Triple(VajehbanIcons.Cards, null, null)
                                }
                                Column(Modifier.weight(1f).fillMaxHeight().testTag("practice-item-${item.id}").clip(RoundedCornerShape(20.dp)).background(bg)
                                    .clickable(role = Role.Button) {
                                        when (item.id) {
                                            "speed" -> onOpenDrill(if (selected == -1) "sprint" else "speed")
                                            "reverse", "night" -> onStartReviewMode(item.id)
                                            "audioOnly" -> onStartReviewMode("handsfree")
                                            else -> onOpenDrill(item.id)
                                        }
                                    }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(icon, null, Modifier.size(26.dp), tint = fg)
                                        Spacer(Modifier.weight(1f))
                                        Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), tint = colors.muted)
                                    }
                                    Text(if (selected == -1 && title != null) stringResource(title) else item.title,
                                        fontSize = 16.sp, lineHeight = 23.sp, color = colors.ink, fontWeight = FontWeight.ExtraBold)
                                    Text(if (selected == -1 && sub != null) stringResource(sub) else item.sub,
                                        fontSize = 13.sp, lineHeight = 19.sp, color = colors.muted)
                                }
                            }
                        }
                    }
                }
                if (selected == -1) {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(colors.surface)
                        .clickable(role = Role.Button) { onOpenDrill("mistakes") }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(44.dp).background(colors.lavender, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Icon(VajehbanIcons.Repeat, null, Modifier.size(23.dp), colors.brand)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(Res.string.h38_errors), color = colors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(stringResource(Res.string.h38_previous), color = colors.muted, fontSize = 13.sp)
                        }
                        Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), tint = colors.muted)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeDrillScreen(
    drillType: String,
    onNavigateBack: () -> Unit,
    onPlayTts: (String) -> Unit,
    onShowToast: (String) -> Unit,
    prepareMicrophone: () -> Boolean = { false },
    stopAudio: () -> Unit = {},
    onSlowTts: (String) -> Unit = onPlayTts,
    viewModel: PracticeViewModel = koinViewModel(),
    pronunciationSample: String? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    val owner = LocalLifecycleOwner.current
    DisposableEffect(viewModel, drillType, owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) viewModel.onIntent(PracticeIntent.Foreground(true))
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onIntent(PracticeIntent.Foreground(false))
                stopAudio()
                viewModel.onIntent(PracticeIntent.PauseAudio)
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            stopAudio()
            viewModel.onIntent(PracticeIntent.Leave)
        }
    }
    LaunchedEffect(drillType, pronunciationSample) {
        viewModel.onIntent(PracticeIntent.StartDrill(drillType, pronunciationSample))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is PracticeEffect.PlayTts -> if (effect.slow) onSlowTts(effect.text) else onPlayTts(effect.text)
                is PracticeEffect.ShowToast -> onShowToast(effect.message)
                PracticeEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().testTag("active-drill-${state.drillType}").background(colors.background)) {
        androidx.compose.runtime.key(state.drillType) {
            when (state.drillType) {
                "wordday", "families" -> VocabularyDrillScreen(state, viewModel::onIntent)
                in focusDrills -> FocusDrillScreen(state, viewModel::onIntent, prepareMicrophone, stopAudio)
                "sentenceBuild", "listenArrange" -> Column(Modifier.fillMaxSize()) {
                    ArrangementPanel(state, viewModel::onIntent)
                }
                in confirmTypes -> androidx.compose.runtime.key(state.currentIndex, state.isDone) {
                    PracticeContent(state, viewModel, onPlayTts)
                }
                else -> PracticeContent(state, viewModel, onPlayTts)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticeContent(state: PracticeDrillState, viewModel: PracticeViewModel, onPlayTts: (String) -> Unit) {
    val colors = VajehbanTheme.colors
    Column(modifier = Modifier.fillMaxSize()) {
        val migration = state.drillType == "situations"
        val workplace = state.drillType == "workpacks"
        val regional = state.drillType == "regional"
        val packsVisible = migration || workplace || regional || state.drillType == "everyday"
        if (packsVisible) {
            val menu = androidx.compose.runtime.remember(state.drillType) { androidx.compose.runtime.mutableStateOf(false) }
            Box(Modifier.fillMaxWidth()) {
                com.kazemieh.vajehban.designsystem.components.DetailHeading(
                    stringResource(when {
                        migration -> Res.string.dr9_migration
                        workplace -> Res.string.work_packs
                        regional -> Res.string.regional_packs
                        else -> Res.string.dr9_situations
                    }),
                    { viewModel.onIntent(PracticeIntent.Close) },
                    stringResource(Res.string.pack_menu),
                    { menu.value = true },
                    VajehbanIcons.More,
                )
                Box(Modifier.align(Alignment.BottomEnd)) {
                    androidx.compose.material3.DropdownMenu(menu.value, { menu.value = false }) {
                        if (migration) androidx.compose.material3.DropdownMenuItem(
                            text = { Text(stringResource(Res.string.pack_browse_all)) },
                            onClick = {
                                menu.value = false
                                viewModel.onIntent(PracticeIntent.TogglePackSearch)
                            },
                        )
                        listOf("situations" to Res.string.dr9_migration, "everyday" to Res.string.dr9_situations,
                            "workpacks" to Res.string.work_packs, "regional" to Res.string.regional_packs).filterNot { it.first == state.drillType }.forEach { (type, label) ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(stringResource(label)) },
                                onClick = {
                                    menu.value = false
                                    viewModel.onIntent(PracticeIntent.StartDrill(type))
                                },
                            )
                        }
                    }
                }
            }
        } else OverlayTopBar(
            title = when (state.drillType) {
                "sentenceDaily" -> stringResource(Res.string.dr9_sentence)
                "numbers" -> stringResource(Res.string.z100_numbers)
                "cases" -> stringResource(Res.string.z100_cases)
                "collocations" -> stringResource(Res.string.z100_collocations)
                "prep" -> stringResource(Res.string.quick_prep)
                "cloze" -> stringResource(Res.string.quick_cloze)
                "imageMatch" -> stringResource(Res.string.z100_image)
                else -> grammarLabels[state.drillType]?.let { stringResource(it.first) }
                    ?: if (state.drillType in grammarPractice) stringResource(Res.string.lib_grammar) else state.title
            },
            onClose = { viewModel.onIntent(PracticeIntent.Close) },
        )

        val practiceScroll = androidx.compose.runtime.key(state.currentIndex, state.isDone) { rememberScrollState() }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val stretch = !state.isDone && !state.isAnswered && state.drillType in confirmTypes
            val questionHeight = if (stretch) (maxHeight - 16.dp).coerceAtLeast(0.dp) else 0.dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(practiceScroll)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (state.drillType) {
                    "situations", "everyday", "workpacks", "regional" -> {
                        val daily = state.drillType == "everyday"
                        if (daily || workplace || regional || state.packSearch) VajehbanTextField(state.search, { viewModel.onIntent(PracticeIntent.FindPack(it)) },
                            stringResource(Res.string.dr9_find), Modifier.fillMaxWidth(), search = true, clearLabel = stringResource(Res.string.dict_clear))
                        if (daily) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (listOf<String?>(null) + dailyBands.values.distinct()).forEach { level ->
                                    val selected = state.packLevel == level
                                    Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) colors.primary else colors.secondary)
                                        .selectable(selected, role = Role.Tab) { viewModel.onIntent(PracticeIntent.FilterPacks(level)) }
                                        .heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
                                        Text(level ?: stringResource(Res.string.drill_all),
                                            color = if (selected) Color.White else colors.muted, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        SceneImage(if (daily) Res.drawable.vb_scene_03 else Res.drawable.vb_scene_10, if (daily) 193.dp else 161.dp)
                        if (!daily) Text(stringResource(when {
                            workplace -> Res.string.work_packs_hint
                            regional -> Res.string.regional_packs_hint
                            else -> Res.string.p48_migration
                        }), color = colors.muted, fontSize = 15.sp)
                        val packs = situationList(daily, state.packLevel, state.search, workplace,
                            migrationOnly = migration && !state.packSearch, regional = regional)
                        if (packs.isEmpty()) Text(stringResource(Res.string.dr9_empty), color = colors.muted)
                        val prompt = stringResource(Res.string.dr9_meaning)
                        packs.forEachIndexed { index, pack ->
                            val (ink, tint) = listOf(colors.brand to colors.lavender, colors.success to colors.mint,
                                colors.orange to colors.amber, colors.pink to colors.rose)[index % 4]
                            VajehbanCard(Modifier.fillMaxWidth(), radius = 18.dp,
                                borderColor = if (migration) Color.Transparent else colors.border,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                                onClick = { viewModel.onIntent(PracticeIntent.ExpandPack(pack.id)) }) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(Modifier.size(44.dp).background(tint, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                        Icon(when {
                                            daily -> VajehbanIcons.Chat
                                            pack.id == "sp_housing" -> VajehbanIcons.TabHome
                                            pack.id == "sp_job" || workplace -> VajehbanIcons.Briefcase
                                            pack.id == "sp_doctor" -> VajehbanIcons.Stethoscope
                                            pack.id == "sp_bank" -> VajehbanIcons.CreditCard
                                            pack.id == "sp_auslaender" -> VajehbanIcons.CivicBuilding
                                            else -> VajehbanIcons.TabLibrary
                                        }, null, tint = ink)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        val topic = if (daily) dailyTopics[pack.id] else null
                                        val migrationTopic = when (pack.id) {
                                            "sp_auslaender" -> Res.string.pack_immigration_title to Res.string.pack_immigration_hint
                                            "sp_doctor" -> Res.string.pack_medical_title to Res.string.pack_medical_hint
                                            "sp_housing" -> Res.string.pack_housing_title to Res.string.pack_housing_hint
                                            "sp_job" -> Res.string.pack_job_title to Res.string.pack_job_hint
                                            "sp_bank" -> Res.string.pack_bank_title to Res.string.pack_bank_hint
                                            else -> null
                                        }.takeUnless { daily || workplace }
                                        val title = topic?.first ?: migrationTopic?.first?.let { stringResource(it) }
                                            ?: pack.title.substringBefore(" (")
                                        val summary = topic?.second ?: migrationTopic?.second?.let { stringResource(it) } ?: pack.summary
                                        Text(title, color = colors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        val count = if (pack.id == state.expanded && state.showPackPhrases) {
                                            stringResource(Res.string.work_phrase_count, pack.phrases.size.toFa())
                                        } else stringResource(Res.string.p48_count, pack.words.size.toFa())
                                        Text(if (summary != null && pack.id != state.expanded) summary else if (daily) stringResource(Res.string.p48_band, dailyBands.getValue(pack.id), count) else count,
                                            color = colors.muted, fontSize = 13.sp)
                                    }
                                    Icon(if (pack.id == state.expanded) VajehbanIcons.Close else VajehbanIcons.Next, null,
                                        Modifier.size(18.dp), tint = colors.muted)
                                }
                                if (pack.id == state.expanded) {
                                    if (workplace) WorkplaceMaterialsPanel(pack.id) {
                                        viewModel.onIntent(PracticeIntent.Speak(it))
                                    }
                                    val showPhrases = pack.phrases.isNotEmpty() && state.showPackPhrases
                                    val terms = if (showPhrases) pack.phrases else pack.words
                                    if (pack.phrases.isNotEmpty()) {
                                        VajehbanSecondaryButton(
                                            text = if (showPhrases) stringResource(Res.string.work_show_words)
                                                else stringResource(Res.string.work_show_phrases, pack.phrases.size.toFa()),
                                            onClick = { viewModel.onIntent(PracticeIntent.TogglePackPhrases) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                    terms.forEach { (de, fa, article) ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            val german = listOfNotNull(article, de).joinToString(" ")
                                            if (workplace || regional) {
                                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    BidiText(german, Modifier.fillMaxWidth(), color = colors.ink,
                                                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Left)
                                                    Text(fa, color = colors.muted, modifier = Modifier.fillMaxWidth(),
                                                        textAlign = TextAlign.Right)
                                                    pack.comparisonForms[de]?.let { comparable ->
                                                        Row(verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Text(stringResource(Res.string.regional_comparison), color = colors.muted,
                                                                fontSize = 12.sp)
                                                            BidiText(comparable, Modifier.weight(1f), color = colors.ink,
                                                                fontSize = 14.sp, textAlign = TextAlign.Left)
                                                        }
                                                    }
                                                }
                                            } else {
                                                Text(fa, color = colors.muted, modifier = Modifier.weight(1f))
                                                BidiText(german, Modifier.weight(1f), color = colors.ink,
                                                    fontWeight = FontWeight.Bold)
                                            }
                                            androidx.compose.material3.IconButton({ viewModel.onIntent(PracticeIntent.Speak(de)) }) {
                                                Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), tint = colors.brand)
                                            }
                                        }
                                    }
                                    if (!showPhrases) {
                                        if (state.failedPack == pack.id) Text(stringResource(Res.string.pack_error), color = colors.error)
                                        VajehbanSecondaryButton(stringResource(when {
                                            pack.id in state.savedPacks -> Res.string.pack_saved
                                            state.savingPack == pack.id -> Res.string.d41_saving
                                            else -> Res.string.dr9_add
                                        }), { viewModel.onIntent(PracticeIntent.AddPackToBag(pack)) }, Modifier.fillMaxWidth(),
                                            enabled = state.savingPack == null && pack.id !in state.savedPacks, height = 54.dp)
                                        Spacer(Modifier.height(8.dp))
                                    }
                                    VajehbanPrimaryButton(
                                        stringResource(if (showPhrases) Res.string.work_drill_phrases else Res.string.dr9_pack),
                                        { viewModel.onIntent(PracticeIntent.DrillWords(terms, prompt)) },
                                        Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                    "sentenceDaily" -> {
                        state.arrangeItems.firstOrNull()?.let { sentence ->
                            val german = sentence.tokens.joinToString(" ")
                            SceneImage(Res.drawable.vb_scene_01, 176.dp)
                            BidiText(german, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                            Text(sentence.fa, color = colors.muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                            sentence.wordOrder?.let { order ->
                                VajehbanCard(Modifier.fillMaxWidth()) {
                                    Text(stringResource(Res.string.daily_pattern), color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text(stringResource(when (order) {
                                        SentenceWordOrder.MainClause -> Res.string.daily_pattern_main
                                        SentenceWordOrder.Question -> Res.string.daily_pattern_question
                                        SentenceWordOrder.SubordinateClause -> Res.string.daily_pattern_subordinate
                                    }), color = colors.muted)
                                }
                            }
                            VajehbanSecondaryButton(stringResource(Res.string.dr9_repeat),
                                { viewModel.onIntent(PracticeIntent.Speak(german)) }, Modifier.fillMaxWidth())
                            Text(stringResource(Res.string.dr9_make), color = colors.ink, fontWeight = FontWeight.Bold)
                            VajehbanTextField(state.sentenceDraft, { viewModel.onIntent(PracticeIntent.DailyDraft(it)) },
                                sentence.tokens.firstOrNull().orEmpty() + " …", Modifier.fillMaxWidth(), singleLine = false,
                                inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                            VajehbanPrimaryButton(stringResource(Res.string.review_speak),
                                { viewModel.onIntent(PracticeIntent.Speak(state.sentenceDraft)) }, Modifier.fillMaxWidth(),
                                enabled = state.sentenceDraft.isNotBlank())
                        }
                    }

                    else -> {
                        if (state.isDone) {
                            if (state.drillType == "mistakes" && state.mcItems.isEmpty()) {
                                EmptyStateDashed(message = stringResource(Res.string.practice_no_mistakes), actionLabel = stringResource(Res.string.review_back), onAction = { viewModel.onIntent(PracticeIntent.Close) })
                            } else {
                                DrillDoneCard(
                                    score = state.score,
                                    total = state.mcItems.size,
                                    onRetry = { viewModel.onIntent(PracticeIntent.StartDrill(state.drillType)) },
                                    onClose = { viewModel.onIntent(PracticeIntent.Close) },
                                )
                            }
                        } else {
                            val item = state.mcItems.getOrNull(state.currentIndex)
                            if (item != null) {
                                QuestionColumn(questionHeight) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(stringResource(when (state.drillType) {
                                            "prep", "cloze" -> Res.string.drill_fill_gap
                                            "cases" -> Res.string.drill_pick_article
                                            "collocations" -> Res.string.drill_pick_verb
                                            "numbers" -> Res.string.z100_task
                                            "imageMatch" -> Res.string.z104_pick
                                            else -> Res.string.z100_pick
                                        }),
                                            Modifier.weight(1f), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Text(stringResource(Res.string.review_queue_position, (state.currentIndex + 1).toFa(), state.mcItems.size.toFa()), color = colors.brand, fontSize = 13.sp)
                                    }
                                    ExamProgressBar((state.currentIndex + 1).toFloat() / state.mcItems.size.coerceAtLeast(1))
                                    Column(
                                        Modifier.fillMaxWidth().layoutId(QuestionPart.Prompt)
                                            .background(colors.lavender, RoundedCornerShape(20.dp)).padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        val scene = when (state.drillType) {
                                            "prep", "mistakes" -> Res.drawable.vb_scene_05
                                            "cases" -> Res.drawable.vb_scene_11
                                            "collocations" -> Res.drawable.vb_scene_10
                                            "numbers", "cloze" -> Res.drawable.vb_scene_01
                                            else -> null
                                        }
                                        if (scene != null) SceneImage(scene, 145.dp)
                                        if (state.drillType == "imageMatch") {
                                            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                                                WordIllustration(item.germanKey, if (maxWidth < 285.dp) 96.dp else 145.dp)
                                            }
                                        }
                                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            BidiText(
                                                text = if (state.drillType == "imageMatch") stringResource(Res.string.z104_what) else item.prompt,
                                                color = colors.textPrimary,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                textAlign = TextAlign.Center,
                                            )
                                            if (state.drillType !in setOf("numbers", "imageMatch") || state.isAnswered) Text(item.subtitle, color = colors.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                                            item.audioText?.let { aud ->
                                                VajehbanSecondaryButton(text = stringResource(Res.string.dr9_repeat), onClick = { viewModel.onIntent(PracticeIntent.Speak(aud)) }, height = 36.dp)
                                            }
                                        }
                                    }
                                    val confirm = state.drillType in confirmTypes
                                    Column(
                                        modifier = if (confirm) Modifier.fillMaxWidth().selectableGroup() else Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        item.options.forEachIndexed { idx, opt ->
                                            AnswerChoice(idx, state.selectedOpt, item.correctIndex.takeIf { state.isAnswered },
                                                enabled = !state.isAnswered, radio = confirm, showLabel = true,
                                                onSelect = { viewModel.onIntent(PracticeIntent.SelectOption(idx)) }) {
                                                val fg = if (state.drillType == "gender" && !state.isAnswered) colors.genderColor(opt) else colors.ink
                                                BidiText(opt, color = fg, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                                                    textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                    if (state.isAnswered && state.drillType != "speed") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.brandTint)
                                                .semantics { liveRegion = LiveRegionMode.Polite }
                                                .padding(12.dp),
                                        ) {
                                            if (state.drillType in grammarPractice) {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    BidiText(item.germanKey, Modifier.fillMaxWidth(), color = colors.brand,
                                                        textAlign = TextAlign.Left, fontSize = 17.sp)
                                                    if (item.explanationFa != item.germanKey) {
                                                        Text(item.explanationFa, color = colors.textPrimary, fontSize = 13.sp)
                                                    }
                                                }
                                            } else Text("💡 ${item.explanationFa}", color = colors.brand, fontSize = 12.sp)
                                        }
                                        if (!confirm) VajehbanDarkButton(text = stringResource(Res.string.rv_next),
                                            onClick = { viewModel.onIntent(PracticeIntent.Next) }, modifier = Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    }
                }
                if (!stretch) Spacer(Modifier.height(16.dp))
            }
        }
        if (!state.isDone && state.drillType in confirmTypes && state.currentIndex in state.mcItems.indices) {
            val button = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)
            if (state.isAnswered) {
                VajehbanDarkButton(stringResource(Res.string.rv_next), { viewModel.onIntent(PracticeIntent.Next) }, button)
            } else {
                VajehbanPrimaryButton(stringResource(Res.string.rv_check), { viewModel.onIntent(PracticeIntent.CheckOption) },
                    button, enabled = state.selectedOpt != null)
            }
        }
    }
}

@Composable
internal fun DrillDoneCard(
    score: Int,
    total: Int,
    extraNote: String? = null,
    onRetry: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = VajehbanTheme.colors
    VajehbanCard(radius = 20.dp) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(VajehbanIcons.Checked, null, Modifier.size(44.dp), colors.success)
            Text(stringResource(Res.string.p40_done), color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(stringResource(Res.string.book_summary, score.toFa(), total.toFa()), color = colors.brand, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            extraNote?.let { Text(it, color = colors.textSecondary, fontSize = 13.sp) }
            Spacer(Modifier.height(6.dp))
            VajehbanPrimaryButton(text = stringResource(Res.string.ex37_again), onClick = onRetry, modifier = Modifier.fillMaxWidth())
            VajehbanSecondaryButton(text = stringResource(Res.string.review_back), onClick = onClose, modifier = Modifier.fillMaxWidth())
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArrangementPanel(state: PracticeDrillState, send: (PracticeIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    val listen = state.drillType == "listenArrange"
    com.kazemieh.vajehban.designsystem.components.DetailHeading(
        stringResource(if (listen) Res.string.drill_arrange else Res.string.drill_sentence),
        { send(PracticeIntent.Close) },
        if (!state.isAnswered && !state.isDone && state.arrangeSelected.isNotEmpty()) stringResource(Res.string.a39_restart) else null,
        { send(PracticeIntent.ResetArrangement) },
    )
    if (state.isDone) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(18.dp)) {
            DrillDoneCard(score = state.score, total = state.arrangeItems.size,
                onRetry = { send(PracticeIntent.StartDrill(state.drillType)) }, onClose = { send(PracticeIntent.Close) })
        }
        return
    }
    val item = state.arrangeItems.getOrNull(state.currentIndex) ?: return
    val position = state.currentIndex + 1
    val total = state.arrangeItems.size
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        val scroll = androidx.compose.runtime.key(position) { rememberScrollState() }
        val content: @Composable () -> Unit = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(if (listen) Res.string.arrange_listen_instruction else Res.string.a39_instruction), Modifier.weight(1f),
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = colors.ink)
                Text(stringResource(Res.string.review_queue_position, position.toFa(), total.toFa()),
                    color = colors.brand, fontSize = 13.sp)
            }
            ExamProgressBar(position.toFloat() / total)
            if (listen) {
                Column(
                    Modifier.fillMaxWidth().layoutId(QuestionPart.Prompt)
                        .background(colors.lavender, RoundedCornerShape(20.dp)).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    androidx.compose.material3.FilledIconButton(
                        { send(PracticeIntent.Speak(item.tokens.joinToString(" "))) }, Modifier.size(76.dp),
                        colors = androidx.compose.material3.IconButtonDefaults.filledIconButtonColors(containerColor = colors.primary),
                    ) { Icon(VajehbanIcons.Speaker, stringResource(Res.string.a39_speak), Modifier.size(34.dp), tint = colors.inverse) }
                    Text(stringResource(Res.string.arrange_replay), color = colors.brand, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                item.illustrationTerm?.let { WordIllustration(it, 159.dp) }
            }
            if (!listen || state.isAnswered) Text(item.fa, Modifier.fillMaxWidth(), color = colors.ink, textAlign = TextAlign.Center,
                fontSize = 21.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold)
            Column(Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(20.dp)).padding(if (listen) 16.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                ) {
                    FlowRow(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.arrangeSelected.forEachIndexed { index, token ->
                            androidx.compose.runtime.key(state.chosenSlots[index]) {
                                Box(
                                    Modifier.testTag("arranged-token-$index")
                                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                        .clip(RoundedCornerShape(8.dp)).clickable(
                                            enabled = !state.isAnswered,
                                            role = Role.Button,
                                            onClickLabel = stringResource(Res.string.a39_remove, token),
                                        ) { send(PracticeIntent.RemoveArrangeToken(index)) }.padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BidiText(token, color = colors.brand, fontSize = if (listen) 22.sp else 23.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
                ExamProgressBar(state.arrangeSelected.size.toFloat() / item.tokens.size.coerceAtLeast(1))
                if (state.isAnswered) {
                    Text(stringResource(if (state.isCorrect) Res.string.a39_success else Res.string.a39_solution),
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = if (state.isCorrect) colors.success else colors.error)
                    if (!state.isCorrect) BidiText(item.tokens.joinToString(" "), Modifier.fillMaxWidth(),
                        color = colors.ink, textAlign = TextAlign.Left)
                }
            }
            val bank = state.arrangeBank
            bank.chunked(if (LocalDensity.current.fontScale >= 1.4f) 2 else 3).forEachIndexed { row, tokens ->
                val columns = if (LocalDensity.current.fontScale >= 1.4f) 2 else 3
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    tokens.forEachIndexed { offset, token ->
                        val index = row * columns + offset
                        val available = index !in state.chosenSlots && !state.isAnswered
                        Box(Modifier.weight(1f).testTag("sentence-slot-$index").heightIn(min = 54.dp).clip(RoundedCornerShape(16.dp))
                            .background(if (!available) colors.secondary else if (listen) colors.surface else colors.lavender)
                            .clickable(enabled = available, role = Role.Button,
                                onClickLabel = stringResource(Res.string.arrange_add_token, token)) {
                                send(PracticeIntent.PickArrangeToken(index))
                            }
                            .padding(6.dp), contentAlignment = Alignment.Center) {
                            BidiText(token, color = if (!available) colors.muted else if (listen) colors.ink else colors.brand,
                                fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                    if (!listen) repeat(columns - tokens.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val area = Modifier.fillMaxSize().verticalScroll(scroll)
            if (listen) QuestionColumn(maxHeight, area, spacing = 14.dp, content = content)
            else Column(area, verticalArrangement = Arrangement.spacedBy(14.dp)) { content() }
        }
        VajehbanPrimaryButton(stringResource(if (state.isAnswered) Res.string.a39_next else Res.string.a39_check),
            { send(if (state.isAnswered) PracticeIntent.Next else PracticeIntent.CheckArrange) },
            Modifier.fillMaxWidth(), enabled = state.chosenSlots.size == item.tokens.size)
    }
}
