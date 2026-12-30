package com.kazemieh.vajehban.feature.practice.ui

import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
                val groups = PracticeCatalog.groups.mapIndexed { index, group ->
                    when (index) {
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
                    1 to Res.string.h38_sentence, 3 to Res.string.drill_voice)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    tabs.forEach { (index, label) ->
                        val active = selected == index
                        Box(Modifier.weight(1f).heightIn(min = 44.dp).clip(RoundedCornerShape(13.dp))
                            .background(if (active) colors.primary else colors.secondary)
                            .selectable(active, role = Role.Tab) { select(index) }.padding(4.dp),
                            contentAlignment = Alignment.Center) {
                            Text(stringResource(label), color = if (active) colors.inverse else colors.muted,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                                Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(20.dp)).background(bg)
                                    .clickable(role = Role.Button) {
                                        when (item.id) {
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
    viewModel: PracticeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    val owner = LocalLifecycleOwner.current
    DisposableEffect(viewModel, drillType, owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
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
    LaunchedEffect(drillType) {
        viewModel.onIntent(PracticeIntent.StartDrill(drillType))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is PracticeEffect.PlayTts -> onPlayTts(effect.text)
                is PracticeEffect.ShowToast -> onShowToast(effect.message)
                PracticeEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (state.drillType == "sentenceBuild" || state.drillType == "listenArrange") {
                ArrangementPanel(state, viewModel::onIntent)
                return@Column
            }
            OverlayTopBar(
                title = when (state.drillType) {
                    "everyday" -> stringResource(Res.string.dr9_situations)
                    "situations" -> stringResource(Res.string.dr9_migration)
                    "sentenceDaily" -> stringResource(Res.string.dr9_sentence)
                    "wordday" -> stringResource(Res.string.daily_word_title)
                    "listeningCard" -> stringResource(Res.string.drill_listen)
                    "pronun" -> stringResource(Res.string.drill_pronounce)
                    "shadow" -> stringResource(Res.string.drill_shadow)
                    "dictation" -> stringResource(Res.string.drill_dictation)
                    "memory" -> stringResource(Res.string.drill_memory)
                    "match" -> stringResource(Res.string.drill_match)
                    "speed" -> stringResource(Res.string.drill_speed)
                    else -> state.title
                },
                onClose = { viewModel.onIntent(PracticeIntent.Close) },
                trailingText = if (state.drillType == "speed") stringResource(Res.string.drill_timer, state.secondsLeft.toFa()) else null,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (state.drillType) {
                    "families" -> {
                        SceneImage(Res.drawable.vb_scene_05, 162.dp)
                        PracticeCatalog.wordFamilies.forEach { fam ->
                            VajehbanCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        BidiText("ریشه: ${fam.root}", color = colors.brand, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                        Text(fam.fa, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                    VajehbanSecondaryButton(
                                        text = stringResource(Res.string.dr9_add_all),
                                        onClick = { viewModel.onIntent(PracticeIntent.AddFamilyToLeitner(fam)) },
                                        height = 36.dp,
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                fam.members.forEach { (de, fa, art) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        art?.let { GenderBadge(it) }
                                        BidiText(de, color = colors.textPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text(fa, color = colors.textSecondary, fontSize = 12.sp)
                                        Text("🔊", modifier = Modifier.clickable { viewModel.onIntent(PracticeIntent.Speak(de)) })
                                    }
                                }
                                val prompt = stringResource(Res.string.dr9_meaning)
                                VajehbanPrimaryButton(stringResource(Res.string.dr9_family),
                                    { viewModel.onIntent(PracticeIntent.DrillWords(fam.members, prompt)) }, Modifier.fillMaxWidth())
                            }
                        }
                    }

                    "situations", "everyday" -> {
                        val daily = state.drillType == "everyday"
                        SceneImage(if (daily) Res.drawable.vb_scene_03 else Res.drawable.vb_scene_10, 146.dp)
                        VajehbanTextField(state.search, { viewModel.onIntent(PracticeIntent.FindPack(it)) },
                            stringResource(Res.string.dr9_find), Modifier.fillMaxWidth())
                        val q = state.search.trim()
                        val packs = PracticeCatalog.situationPacks.filter { pack ->
                            (!daily || pack.id in setOf("sp_cafe", "sp_shop", "sp_doctor", "sp_job")) &&
                                (pack.title.contains(q, true) || pack.words.any { it.first.contains(q, true) || it.second.contains(q) })
                        }
                        if (packs.isEmpty()) Text(stringResource(Res.string.dr9_empty), color = colors.muted)
                        val prompt = stringResource(Res.string.dr9_meaning)
                        packs.forEach { pack ->
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(PracticeIntent.ExpandPack(pack.id)) }) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(VajehbanIcons.TabLibrary, null, tint = colors.brand)
                                    Text(pack.title, color = colors.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(if (pack.id == state.expanded) "−" else "‹", color = colors.muted)
                                }
                                if (pack.id == state.expanded) {
                                    pack.words.forEach { (de, fa, article) ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(fa, color = colors.muted, modifier = Modifier.weight(1f))
                                            BidiText(listOfNotNull(article, de).joinToString(" "), color = colors.ink, fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f))
                                            androidx.compose.material3.IconButton({ viewModel.onIntent(PracticeIntent.Speak(de)) }) {
                                                Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), tint = colors.brand)
                                            }
                                        }
                                    }
                                    VajehbanSecondaryButton(stringResource(Res.string.dr9_add),
                                        { viewModel.onIntent(PracticeIntent.AddPackToBag(pack)) }, Modifier.fillMaxWidth())
                                    Spacer(Modifier.height(8.dp))
                                    VajehbanPrimaryButton(stringResource(Res.string.dr9_pack),
                                        { viewModel.onIntent(PracticeIntent.DrillWords(pack.words, prompt)) }, Modifier.fillMaxWidth())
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

                    "wordday" -> {
                        SceneImage(Res.drawable.vb_scene_01, 192.dp)
                        VajehbanCard(Modifier.fillMaxWidth(), radius = 20.dp) {
                            val word = state.dailyWord
                            if (word == null) {
                                Text(stringResource(Res.string.daily_word_empty), color = colors.muted)
                            } else {
                                val term = listOfNotNull(word.article, word.de).joinToString(" ")
                                BidiText(term, color = colors.ink, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                word.ipa?.let { BidiText(it, color = colors.muted) }
                                Text(word.fa, color = colors.ink)
                                word.exampleDe?.let { BidiText(it, color = colors.brand, fontWeight = FontWeight.Bold) }
                                word.exampleFa?.let { Text(it, color = colors.muted) }
                                Spacer(Modifier.height(10.dp))
                                VajehbanSecondaryButton(
                                    text = stringResource(Res.string.daily_word_speak),
                                    onClick = { viewModel.onIntent(PracticeIntent.Speak(word.exampleDe ?: term)) },
                                )
                            }
                        }
                        VajehbanCard {
                            Text(stringResource(Res.string.daily_word_sentence), color = colors.ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(
                                value = state.userSentence,
                                onValueChange = { viewModel.onIntent(PracticeIntent.UserSentenceChanged(it)) },
                                placeholder = stringResource(Res.string.daily_word_hint),
                            )
                            Spacer(Modifier.height(8.dp))
                            VajehbanPrimaryButton(
                                text = stringResource(Res.string.daily_word_check),
                                onClick = { viewModel.onIntent(PracticeIntent.CheckUserSentence) },
                                enabled = state.userSentence.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            state.sentenceFeedback?.let { fb ->
                                Spacer(Modifier.height(8.dp))
                                Text(fb, color = colors.brand, fontSize = 13.sp, lineHeight = 20.sp)
                            }
                        }
                    }

                    "listeningCard" -> {
                        if (state.isDone) {
                            Text(stringResource(Res.string.drill_finished), color = colors.ink, fontWeight = FontWeight.Bold)
                            VajehbanPrimaryButton(stringResource(Res.string.drill_retry),
                                { viewModel.onIntent(PracticeIntent.StartDrill("listeningCard")) }, Modifier.fillMaxWidth())
                        } else state.mcItems.getOrNull(state.currentIndex)?.let { item ->
                            ExamProgressBar((state.currentIndex + if (state.isAnswered) 1 else 0).toFloat() / state.mcItems.size)
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(PracticeIntent.Speak(item.germanKey)) }) {
                                SceneImage(Res.drawable.vb_scene_05, 186.dp)
                                Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Icon(VajehbanIcons.Speaker, stringResource(Res.string.drill_play),
                                        Modifier.size(72.dp).clip(RoundedCornerShape(36.dp)).background(colors.primary).padding(18.dp), tint = Color.White)
                                    if (state.isAnswered) {
                                        BidiText(item.germanKey, color = colors.ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(item.persianHint, color = colors.brand, fontSize = 18.sp)
                                    } else {
                                        Text(stringResource(Res.string.drill_listen_prompt), color = colors.ink, fontWeight = FontWeight.Bold)
                                        Text(stringResource(Res.string.drill_tap), color = colors.muted)
                                    }
                                }
                            }
                            VajehbanPrimaryButton(stringResource(if (state.isAnswered) Res.string.next else Res.string.drill_reveal),
                                { viewModel.onIntent(if (state.isAnswered) PracticeIntent.Next else PracticeIntent.RevealAudio) },
                                Modifier.fillMaxWidth())
                        }
                    }
                    "shadow", "pronun" -> {
                        if (state.isDone) {
                            VajehbanPrimaryButton(stringResource(Res.string.drill_retry),
                                { viewModel.onIntent(PracticeIntent.StartDrill(drillType)) }, Modifier.fillMaxWidth())
                        } else {
                        val pair = PracticeCatalog.shadowingSentences.getOrElse(state.currentIndex) { PracticeCatalog.shadowingSentences.first() }
                        VajehbanCard(radius = 20.dp) {
                            SceneImage(Res.drawable.vb_scene_04, 178.dp)
                            Spacer(Modifier.height(12.dp))
                            Text("جمله‌ی ${(state.currentIndex + 1).toFa()} از ${PracticeCatalog.shadowingSentences.size.toFa()}", color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            BidiText(pair.first, color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(6.dp))
                            Text(pair.second, color = colors.textSecondary, fontSize = 13.sp)
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VajehbanSecondaryButton(
                                    text = stringResource(Res.string.drill_play),
                                    onClick = { viewModel.onIntent(PracticeIntent.Speak(pair.first)) },
                                    modifier = Modifier.weight(1f),
                                )
                                VajehbanPrimaryButton(
                                    text = stringResource(if (state.isRecording) Res.string.drill_stop else Res.string.drill_record),
                                    enabled = state.recorderSupported,
                                    onClick = {
                                        if (state.isRecording || prepareMicrophone()) {
                                            stopAudio()
                                            viewModel.onIntent(PracticeIntent.ToggleRecording)
                                        }
                                    },
                                    height = 44.dp,
                                    radius = 12.dp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (!state.recorderSupported) {
                                Text(stringResource(Res.string.recording_unavailable), color = colors.muted, fontSize = 13.sp)
                            }
                            if (state.recorderSupported) Text(stringResource(Res.string.drill_limit), color = colors.muted, fontSize = 12.sp)
                            if (state.recordingFailed) Text(stringResource(Res.string.drill_failed), color = colors.error)
                            state.lastClip?.let { clip ->
                                Text(stringResource(Res.string.drill_duration, clip.durationMs.toString().toFa()), color = colors.muted)
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(40.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    clip.amplitudes.forEach { amp ->
                                        Box(
                                            modifier = Modifier
                                                .width(6.dp)
                                                .height((amp * 36).dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(colors.primary),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                VajehbanSecondaryButton(
                                    text = stringResource(Res.string.drill_clip),
                                    onClick = { viewModel.onIntent(PracticeIntent.PlayRecordedClip) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        VajehbanDarkButton(
                            text = stringResource(Res.string.drill_next),
                            enabled = !state.isRecording,
                            onClick = { viewModel.onIntent(PracticeIntent.Next) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    }
                    "match" -> {
                        Text(stringResource(Res.string.drill_moves, state.moves.toFa(), state.score.toFa()), color = colors.muted)
                        if (state.isDone) {
                            DrillDoneCard(score = state.score, total = 5, onRetry = { viewModel.onIntent(PracticeIntent.StartDrill("match")) }, onClose = { viewModel.onIntent(PracticeIntent.Close) })
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    state.matchLeft.forEach { card ->
                                        val selected = state.selectedLeftKey == card.pairKey
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(when { card.matched -> colors.successTint; selected -> colors.brandTint; else -> colors.card })
                                                .border(1.5.dp, when { card.matched -> colors.success; selected -> colors.brand; else -> colors.border }, RoundedCornerShape(12.dp))
                                                .clickable(enabled = !card.matched) { viewModel.onIntent(PracticeIntent.SelectMatchLeft(card.pairKey)) }
                                                .padding(14.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            BidiText(card.text, color = if (card.matched) colors.successText else colors.textPrimary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    state.matchRight.forEach { card ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (card.matched) colors.successTint else colors.card)
                                                .border(1.5.dp, if (card.matched) colors.success else colors.border, RoundedCornerShape(12.dp))
                                                .clickable(enabled = !card.matched) { viewModel.onIntent(PracticeIntent.SelectMatchRight(card.pairKey)) }
                                                .padding(14.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(card.text, color = if (card.matched) colors.successText else colors.textPrimary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "memory" -> {
                        Text(stringResource(Res.string.drill_moves, state.moves.toFa(), state.score.toFa()), color = colors.muted)
                        if (state.isDone) {
                            DrillDoneCard(score = state.score, total = 4, onRetry = { viewModel.onIntent(PracticeIntent.StartDrill("memory")) }, onClose = { viewModel.onIntent(PracticeIntent.Close) })
                        } else {
                            state.memoryCards.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { card ->
                                        val revealed = card.flipped || card.matched
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(84.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(when { card.matched -> colors.successTint; revealed -> colors.surface; else -> colors.lavender })
                                                .clickable(enabled = !revealed) { viewModel.onIntent(PracticeIntent.FlipMemoryCard(card.id)) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = if (revealed) card.text else "◇",
                                                color = if (revealed) colors.textPrimary else colors.brand,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = if (revealed) 15.sp else 24.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "dictation" -> {
                        if (state.isDone) {
                            DrillDoneCard(score = state.score, total = state.mcItems.size, onRetry = { viewModel.onIntent(PracticeIntent.StartDrill("dictation")) }, onClose = { viewModel.onIntent(PracticeIntent.Close) })
                        } else {
                            val item = state.mcItems.getOrNull(state.currentIndex)
                            if (item != null) {
                                ExamProgressBar(state.currentIndex.toFloat() / state.mcItems.size.coerceAtLeast(1))
                                VajehbanCard(radius = 20.dp) {
                                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        VajehbanSecondaryButton(text = "🔊 پخش تلفظ", onClick = { viewModel.onIntent(PracticeIntent.Speak(item.germanKey)) })
                                        Text("راهنما: ${item.subtitle}", color = colors.textSecondary, fontSize = 13.sp)
                                    }
                                }
                                VajehbanTextField(
                                    value = state.dictationInput,
                                    inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                    onValueChange = { viewModel.onIntent(PracticeIntent.DictationChanged(it)) },
                                    placeholder = stringResource(Res.string.drill_hint),
                                )
                                if (!state.isAnswered) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("ä", "ö", "ü", "ß").forEach { letter ->
                                            VajehbanSecondaryButton(letter, { viewModel.onIntent(PracticeIntent.DictationChanged(state.dictationInput + letter)) },
                                                Modifier.weight(1f))
                                        }
                                    }
                                    VajehbanPrimaryButton(text = stringResource(Res.string.drill_check), onClick = { viewModel.onIntent(PracticeIntent.CheckDictation) }, enabled = state.dictationInput.isNotBlank(), modifier = Modifier.fillMaxWidth())
                                } else {
                                    Text(if (state.isCorrect) "✅ درست بود!" else "❌ ${item.explanationFa}", color = if (state.isCorrect) colors.successText else colors.error, fontWeight = FontWeight.Bold)
                                    VajehbanDarkButton(text = "بعدی", onClick = { viewModel.onIntent(PracticeIntent.Next) }, modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }

                    else -> {
                        if (state.isDone) {
                            if (state.drillType == "mistakes" && state.mcItems.isEmpty()) {
                                EmptyStateDashed(message = "آفرین! در حال حاضر هیچ نقطه‌ضعف فعالی نداری 🎉", actionLabel = "بازگشت", onAction = { viewModel.onIntent(PracticeIntent.Close) })
                            } else {
                                DrillDoneCard(
                                    score = state.score,
                                    total = if (state.drillType == "speed") maxOf(state.score, 1) else state.mcItems.size,
                                    extraNote = if (state.drillType == "speed") "رکورد ۶۰ ثانیه‌ای تو: ${state.speedBestScore.toFa()}" else null,
                                    onRetry = { viewModel.onIntent(PracticeIntent.StartDrill(state.drillType)) },
                                    onClose = { viewModel.onIntent(PracticeIntent.Close) },
                                )
                            }
                        } else {
                            val item = state.mcItems.getOrNull(state.currentIndex)
                            if (item != null) {
                                ExamProgressBar(state.currentIndex.toFloat() / state.mcItems.size.coerceAtLeast(1))
                                VajehbanCard(backgroundColor = colors.lavender, borderColor = colors.lavender) {
                                    val scene = when (state.drillType) {
                                        "prep", "mistakes" -> Res.drawable.vb_scene_05
                                        "cases" -> Res.drawable.vb_scene_11
                                        "collocations" -> Res.drawable.vb_scene_10
                                        "numbers", "cloze" -> Res.drawable.vb_scene_01
                                        else -> null
                                    }
                                    if (scene != null) SceneImage(scene, 146.dp)
                                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        BidiText(
                                            text = item.prompt,
                                            color = colors.textPrimary,
                                            fontSize = if (state.drillType == "imageMatch") 48.sp else 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(item.subtitle, color = colors.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                                        item.audioText?.let { aud ->
                                            VajehbanSecondaryButton(text = "🔊 گوش دادن", onClick = { viewModel.onIntent(PracticeIntent.Speak(aud)) }, height = 36.dp)
                                        }
                                    }
                                }
                                item.options.forEachIndexed { idx, opt ->
                                    val isRight = idx == item.correctIndex
                                    val isPicked = idx == state.selectedOpt
                                    val bg = when {
                                        !state.isAnswered && isPicked -> colors.lavender
                                        !state.isAnswered -> colors.card
                                        isRight -> colors.successTint
                                        isPicked && !isRight -> colors.errorTint
                                        else -> colors.card
                                    }
                                    val border = when {
                                        !state.isAnswered && isPicked -> colors.brand
                                        !state.isAnswered -> colors.border
                                        isRight -> colors.success
                                        isPicked && !isRight -> colors.error
                                        else -> colors.border
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(bg)
                                            .heightIn(min = 56.dp)
                                            .border(2.dp, border, RoundedCornerShape(14.dp))
                                            .clickable(enabled = !state.isAnswered) { viewModel.onIntent(PracticeIntent.SelectOption(idx)) }
                                            .padding(14.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        val fg = if (state.drillType == "gender" && !state.isAnswered) colors.genderColor(opt) else colors.textPrimary
                                        if (state.isAnswered && (isRight || isPicked)) {
                                            Text(
                                                stringResource(if (isRight) Res.string.exam_hit else Res.string.exam_miss),
                                                Modifier.align(Alignment.CenterEnd),
                                                color = if (isRight) colors.success else colors.error, fontSize = 11.sp,
                                            )
                                        }
                                        BidiText(opt, Modifier.padding(horizontal = 54.dp), color = fg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                }
                                if (!state.isAnswered && state.drillType in confirmTypes) {
                                    VajehbanPrimaryButton(stringResource(Res.string.rv_check),
                                        { viewModel.onIntent(PracticeIntent.CheckOption) },
                                        Modifier.fillMaxWidth(), enabled = state.selectedOpt != null)
                                }
                                if (state.isAnswered && state.drillType != "speed") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.brandTint)
                                            .padding(12.dp),
                                    ) {
                                        Text("💡 ${item.explanationFa}", color = colors.brand, fontSize = 12.sp)
                                    }
                                    VajehbanDarkButton(text = "بعدی", onClick = { viewModel.onIntent(PracticeIntent.Next) }, modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DrillDoneCard(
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
            Text("🎉", fontSize = 44.sp)
            Text("تمرین تمام شد!", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("امتیاز: ${score.toFa()} از ${total.toFa()}", color = colors.brand, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            extraNote?.let { Text(it, color = colors.textSecondary, fontSize = 13.sp) }
            Spacer(Modifier.height(6.dp))
            VajehbanPrimaryButton(text = "تمرین دوباره", onClick = onRetry, modifier = Modifier.fillMaxWidth())
            VajehbanSecondaryButton(text = "بازگشت", onClick = onClose, modifier = Modifier.fillMaxWidth())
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
        { state.arrangeSelected.indices.reversed().forEach { send(PracticeIntent.RemoveArrangeToken(it)) } },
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
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.a39_instruction), Modifier.weight(1f),
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = colors.ink)
                Text(stringResource(Res.string.review_queue_position, position.toFa(), total.toFa()),
                    color = colors.brand, fontSize = 13.sp)
            }
            ExamProgressBar(position.toFloat() / total)
            if (listen) {
                VajehbanSecondaryButton(stringResource(Res.string.a39_speak),
                    { send(PracticeIntent.Speak(item.tokens.joinToString(" "))) }, Modifier.fillMaxWidth())
            } else {
                SceneImage(Res.drawable.vb_scene_05, 159.dp)
            }
            Text(item.fa, Modifier.fillMaxWidth(), color = colors.ink, textAlign = TextAlign.Center,
                fontSize = 21.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold)
            Column(Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(20.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                ) {
                    FlowRow(Modifier.fillMaxWidth().heightIn(min = 44.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.arrangeSelected.forEachIndexed { index, token ->
                            BidiText(token, Modifier.clip(RoundedCornerShape(8.dp)).clickable(
                                enabled = !state.isAnswered, onClickLabel = stringResource(Res.string.a39_remove, token)
                            ) { send(PracticeIntent.RemoveArrangeToken(index)) }.padding(horizontal = 4.dp, vertical = 9.dp),
                                color = colors.brand, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                ExamProgressBar(state.arrangeSelected.size.toFloat() / item.tokens.size.coerceAtLeast(1))
                if (state.isAnswered) {
                    Text(stringResource(if (state.isCorrect) Res.string.a39_success else Res.string.a39_solution),
                        color = if (state.isCorrect) colors.success else colors.error)
                    if (!state.isCorrect) BidiText(item.tokens.joinToString(" "), Modifier.fillMaxWidth(),
                        color = colors.ink, textAlign = TextAlign.Left)
                }
            }
            val bank = state.arrangeBank
            (bank + state.arrangeSelected).chunked(if (LocalDensity.current.fontScale >= 1.4f) 2 else 3).forEachIndexed { row, tokens ->
                val columns = if (LocalDensity.current.fontScale >= 1.4f) 2 else 3
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    tokens.forEachIndexed { offset, token ->
                        val index = row * columns + offset
                        val available = index < bank.size && !state.isAnswered
                        Box(Modifier.weight(1f).heightIn(min = 54.dp).clip(RoundedCornerShape(16.dp))
                            .background(if (available) colors.lavender else colors.secondary)
                            .clickable(enabled = available, role = Role.Button) { send(PracticeIntent.PickArrangeToken(index)) }
                            .padding(6.dp), contentAlignment = Alignment.Center) {
                            BidiText(token, color = if (available) colors.brand else colors.muted,
                                fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                    repeat(columns - tokens.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        VajehbanPrimaryButton(stringResource(if (state.isAnswered) Res.string.a39_next else Res.string.a39_check),
            { send(if (state.isAnswered) PracticeIntent.Next else PracticeIntent.CheckArrange) },
            Modifier.fillMaxWidth(), enabled = state.arrangeBank.isEmpty())
    }
}
