package com.kazemieh.vajehban.feature.review.ui

import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import com.kazemieh.vajehban.designsystem.components.WordIllustration
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kazemieh.vajehban.common.model.ReviewDirection
import com.kazemieh.vajehban.common.model.ReviewRating
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.RetryPanel
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanDarkButton
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReviewScreen(
    autoSpeak: Boolean,
    dimNight: Boolean = false,
    timedNight: Boolean = false,
    reverse: Boolean,
    selectedIds: List<Long>,
    onStopSpeech: () -> Unit,
    mode: String = "leitner",
    boxNum: Int? = null,
    onNavigateBack: () -> Unit,
    onHome: () -> Unit,
    onSpeakGerman: (String) -> Unit,
    notes: List<com.kazemieh.vajehban.common.model.UserNote>,
    onEditSource: (com.kazemieh.vajehban.common.model.UserNote) -> Unit,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val alternatives = androidx.compose.runtime.remember(state.reversePool, state.currentItem) {
        if (mode == "reverse") state.reverseAlternatives().shuffled().take(2) else emptyList()
    }
    val colors = VajehbanTheme.colors

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val stopSpeech by androidx.compose.runtime.rememberUpdatedState(onStopSpeech)
    DisposableEffect(viewModel, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) viewModel.onIntent(ReviewIntent.Foreground(true))
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onIntent(ReviewIntent.Foreground(false))
                stopSpeech()
            }
        }
        viewModel.onIntent(ReviewIntent.Foreground(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)))
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            viewModel.onIntent(ReviewIntent.StopPlayback)
            stopSpeech()
        }
    }

    LaunchedEffect(mode, boxNum, reverse, selectedIds, timedNight) {
        viewModel.onIntent(ReviewIntent.Load(mode, boxNum, reverse, selectedIds, timedNight))
    }

    LaunchedEffect(state.currentItem?.word?.id, state.isLoading) {
        if (autoSpeak && !state.isLoading && !state.isDone && state.mode == mode) {
            viewModel.onIntent(ReviewIntent.SpeakCurrent)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ReviewEffect.SpeakGerman -> if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) onSpeakGerman(effect.text)
                ReviewEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    val title = when (mode) {
        "smart" -> stringResource(Res.string.rv_recall)
        "manage" -> stringResource(Res.string.rv_custom)
        "reverse" -> stringResource(Res.string.rv_reverse)
        "night" -> stringResource(Res.string.review_night_title)
        "handsfree" -> stringResource(Res.string.review_auto_title)
        "bag" -> stringResource(Res.string.review_bag_title)
        "box" -> stringResource(Res.string.review_box_title, (boxNum ?: 1).toFa())
        else -> stringResource(Res.string.review_leitner_title)
    }

    val shade = if (mode == "night" && dimNight) Modifier.drawWithContent {
        drawContent()
        drawRect(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.20f))
    } else Modifier
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = Modifier.fillMaxSize().then(shade).background(colors.background),
    ) {
        val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
        val bottom = if (maxHeight >= 748.dp && fontScale <= 1.25f) 28.dp else 8.dp
        Column(modifier = Modifier.fillMaxSize()) {
            val standard = mode == "leitner"
            val canChoose = !state.isDone && !state.writeFailed && !state.isSaving && state.currentItem != null &&
                mode != "handsfree" && !(alternatives.isNotEmpty())
            com.kazemieh.vajehban.designsystem.components.DetailHeading(
                title = when {
                    state.isDone -> stringResource(Res.string.review_end)
                    standard && state.isFlipped -> stringResource(Res.string.rv_back_side)
                    else -> title
                },
                onBack = { viewModel.onIntent(ReviewIntent.Close) },
                action = if (canChoose) stringResource(Res.string.rv_more) else null,
                onAction = { viewModel.onIntent(ReviewIntent.ToggleOptions) },
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = bottom),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (state.isLoading) {
                    androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                } else if (state.loadFailed || state.writeFailed) {
                    RetryPanel(
                        message = stringResource(if (state.loadFailed) Res.string.rv_load_error else Res.string.review_error),
                        label = stringResource(if (state.loadFailed) Res.string.rv_retry else Res.string.review_refresh),
                        onRetry = { viewModel.onIntent(ReviewIntent.Load(mode, boxNum, reverse, selectedIds, timedNight)) },
                    ) {
                        if (state.writeFailed) state.currentItem?.word?.let { word ->
                            BidiText(listOfNotNull(word.article, word.de).joinToString(" "), color = colors.ink,
                                fontWeight = FontWeight.Bold, fontSize = 24.sp)
                            Text(word.fa, color = colors.muted, textAlign = TextAlign.Center)
                        }
                    }
                } else if (state.isDone) {
                    val empty = state.queue.isEmpty()
                    VajehbanCard(modifier = Modifier.weight(1f).fillMaxWidth(), borderColor = colors.surface, contentPadding = PaddingValues(20.dp)) {
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                        ) {
                            SceneImage(Res.drawable.vb_scene_01, 216.dp)
                            Text(
                                stringResource(when {
                                    empty -> Res.string.review_empty
                                    state.nightExpired -> Res.string.night_time_up
                                    standard -> Res.string.review_completed
                                    else -> Res.string.rv_session_done
                                }),
                                modifier = Modifier.semantics { heading() },
                                color = colors.ink, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                            )
                            if (!empty) Text(
                                if (standard) stringResource(Res.string.rv_movement, state.movedUp.toFa(),
                                    state.movedBack.toFa(), state.unchanged.toFa())
                                else if (mode == "handsfree" && state.promotedCount + state.againCount == 0) stringResource(Res.string.rv_played)
                                else stringResource(Res.string.review_summary, state.promotedCount.toFa(), state.againCount.toFa()),
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                color = colors.muted, textAlign = TextAlign.Center, fontSize = 16.sp, lineHeight = 24.sp,
                            )
                        }
                    }
                    VajehbanPrimaryButton(
                        text = stringResource(if (empty) Res.string.review_back else Res.string.rv_home),
                        onClick = if (empty) onNavigateBack else onHome,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else if (mode == "handsfree") {
                    PlaybackPanel(state, viewModel::onIntent, onStopSpeech)
                } else if (alternatives.isNotEmpty()) {
                    ReversePanel(state, alternatives, viewModel::onIntent)
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        state.currentItem?.let {
                            Text(if (mode == "smart") stringResource(Res.string.rv_smart)
                                else stringResource(Res.string.leitner_box_number, it.card.box.toFa()), Modifier.weight(1f),
                                color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Text(stringResource(Res.string.review_queue_position, (state.currentIndex + 1).toFa(), state.queue.size.toFa()),
                            color = colors.brand, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    ExamProgressBar(progress = state.progress)
                    state.nightRemainingSeconds?.let { NightRemaining(it) }
                    if (state.optionsOpen || (!standard && mode != "smart") || state.direction != ReviewDirection.DE_TO_FA) Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            ReviewDirection.DE_TO_FA to stringResource(Res.string.review_forward),
                            ReviewDirection.FA_TO_DE to stringResource(Res.string.review_reverse),
                            ReviewDirection.AUDIO_ONLY to stringResource(Res.string.review_audio),
                        ).forEach { (dir, label) ->
                            val selected = state.direction == dir
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) colors.textPrimary else colors.surfaceNeutral)
                                    .selectable(selected, role = Role.RadioButton) { viewModel.onIntent(ReviewIntent.SetDirection(dir)) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 17.sp,
                                    color = if (selected) colors.card else colors.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    val item = state.currentItem
                    if (item != null) {
                        key(item.word.id, state.direction, state.isFlipped) {
                            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                                val cardHeight = maxHeight
                                VajehbanCard(
                                    radius = 20.dp,
                                    contentPadding = PaddingValues(20.dp),
                                    borderColor = colors.surface,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable(enabled = !state.isSaving && !state.writeFailed, role = Role.Button, onClickLabel = stringResource(Res.string.flip_card)) { viewModel.onIntent(ReviewIntent.Flip) },
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        when (state.direction) {
                                            ReviewDirection.DE_TO_FA -> {
                                                val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                                                val illustrationHeight = (cardHeight - 220.dp * fontScale).coerceIn(72.dp, 185.dp)
                                                WordIllustration(item.word.de, illustrationHeight, item.word.exampleDe)
                                                Spacer(Modifier.height(18.dp))
                                                BidiText(
                                                    listOfNotNull(item.word.article, item.word.de).joinToString(" "),
                                                    color = colors.ink, fontSize = 33.sp, fontWeight = FontWeight(750),
                                                    textAlign = TextAlign.Center,
                                                )
                                            }
                                            ReviewDirection.FA_TO_DE -> {
                                                Text(item.word.fa, color = colors.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                            ReviewDirection.AUDIO_ONLY -> {
                                                IconButton(onClick = { viewModel.onIntent(ReviewIntent.SpeakCurrent) }) {
                                                    Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), Modifier.size(42.dp), colors.brand)
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Text(stringResource(Res.string.review_audio_hint), color = colors.textSecondary, fontSize = 13.sp)
                                            }
                                        }

                                        Spacer(Modifier.height(16.dp))
                                        if (state.direction != ReviewDirection.AUDIO_ONLY && (!state.isFlipped || mode != "smart")) {
                                            IconButton(onClick = { viewModel.onIntent(ReviewIntent.SpeakCurrent) }) {
                                                Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), Modifier.size(32.dp), tint = colors.brand)
                                            }
                                        }

                                        if (state.isFlipped) {
                                            val answer = androidx.compose.runtime.remember { BringIntoViewRequester() }
                                            // Reveal the answer, not the end of a potentially long example.
                                            val placed = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                                            if (placed.value) LaunchedEffect(answer) { answer.bringIntoView() }
                                            val answerModifier = Modifier.bringIntoViewRequester(answer)
                                                .onGloballyPositioned { placed.value = true }
                                                .semantics { liveRegion = LiveRegionMode.Polite }
                                            Spacer(Modifier.height(10.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(colors.surface)
                                                    .padding(horizontal = 4.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    if (state.direction == ReviewDirection.DE_TO_FA) {
                                                        Text(item.word.fa, answerModifier, color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                                                    } else {
                                                        val fullDe = listOfNotNull(item.word.article, item.word.de).joinToString(" ")
                                                        BidiText(fullDe, answerModifier, color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                                                        if (state.direction == ReviewDirection.AUDIO_ONLY) {
                                                            Text(item.word.fa, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                    if (mode == "smart" && state.direction != ReviewDirection.AUDIO_ONLY) {
                                                        IconButton(onClick = { viewModel.onIntent(ReviewIntent.SpeakCurrent) }) {
                                                            Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), Modifier.size(32.dp), tint = colors.brand)
                                                        }
                                                    }
                                                    val sentence = androidx.compose.runtime.remember(item.word, state.isFlipped) { state.currentExample }
                                                    sentence?.first?.let { ex ->
                                                        BidiText(ex, color = colors.ink, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, textAlign = TextAlign.Center)
                                                    }
                                                    sentence?.second?.let { example ->
                                                        Text(example, color = colors.muted, fontSize = 15.sp, textAlign = TextAlign.Center)
                                                    }
                                                    com.kazemieh.vajehban.designsystem.components.NoteLinks(item.word, notes) { note ->
                                                        viewModel.onIntent(ReviewIntent.StopPlayback)
                                                        onStopSpeech()
                                                        onEditSource(note)
                                                    }
                                                    item.word.mnemonic?.let { mn ->
                                                        Text("🧠 $mn", color = colors.aiViolet, fontSize = 12.sp, textAlign = TextAlign.Center)
                                                    }
                                                }
                                            }
                                        } else if (state.direction != ReviewDirection.AUDIO_ONLY) {
                                            Spacer(Modifier.height(24.dp))
                                            Text(stringResource(Res.string.review_hint), color = colors.muted, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }
                        if (state.isSaving) {
                            androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                        } else if (!state.isFlipped) {
                            VajehbanPrimaryButton(
                                text = stringResource(Res.string.review_flip),
                                onClick = { viewModel.onIntent(ReviewIntent.Flip) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else if (mode == "smart") {
                            Text(stringResource(Res.string.z92_how), Modifier.fillMaxWidth(),
                                color = colors.muted, textAlign = TextAlign.Center)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GradeButton(gradeLabel(Res.string.review_again, ReviewRating.AGAIN, mode, item, viewModel),
                                    colors.error, colors.errorTint, Modifier.weight(1f)) {
                                    viewModel.onIntent(ReviewIntent.Grade(ReviewRating.AGAIN))
                                }
                                GradeButton(gradeLabel(Res.string.review_hard, ReviewRating.HARD, mode, item, viewModel),
                                    colors.brand, colors.lavender, Modifier.weight(1f)) {
                                    viewModel.onIntent(ReviewIntent.Grade(ReviewRating.HARD))
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GradeButton(gradeLabel(Res.string.review_good, ReviewRating.GOOD, mode, item, viewModel),
                                    colors.inverse, colors.primary, Modifier.weight(1f)) {
                                    viewModel.onIntent(ReviewIntent.Grade(ReviewRating.GOOD))
                                }
                                GradeButton(gradeLabel(Res.string.review_easy, ReviewRating.EASY, mode, item, viewModel),
                                    colors.successText, colors.mint, Modifier.weight(1f)) {
                                    viewModel.onIntent(ReviewIntent.Grade(ReviewRating.EASY))
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                VajehbanPrimaryButton(
                                    text = gradeLabel(Res.string.review_known, ReviewRating.GOOD, mode, item, viewModel),
                                    onClick = { viewModel.onIntent(ReviewIntent.Grade(ReviewRating.GOOD)) },
                                    modifier = Modifier.weight(1f),
                                )
                                VajehbanSecondaryButton(
                                    text = gradeLabel(Res.string.review_unknown, ReviewRating.AGAIN, mode, item, viewModel),
                                    onClick = { viewModel.onIntent(ReviewIntent.Grade(ReviewRating.AGAIN)) },
                                    modifier = Modifier.weight(1f), height = 54.dp,
                                )
                            }
                            if (state.mode != "bag" && (!standard || state.optionsOpen)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GradeButton(gradeLabel(Res.string.review_hard, ReviewRating.HARD, mode, item, viewModel), colors.onAmber, colors.amber, Modifier.weight(1f)) {
                                        viewModel.onIntent(ReviewIntent.Grade(ReviewRating.HARD))
                                    }
                                    GradeButton(gradeLabel(Res.string.review_easy, ReviewRating.EASY, mode, item, viewModel), colors.brand, colors.lavender, Modifier.weight(1f)) {
                                        viewModel.onIntent(ReviewIntent.Grade(ReviewRating.EASY))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeButton(
    label: String,
    fg: Color,
    bg: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, Modifier.padding(6.dp), color = fg, fontSize = 13.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun gradeLabel(
    label: org.jetbrains.compose.resources.StringResource,
    rating: ReviewRating,
    mode: String,
    item: com.kazemieh.vajehban.common.model.WordWithCard,
    vm: ReviewViewModel,
): String {
    val name = stringResource(label)
    if (mode != "smart") return name
    val interval = vm.intervals(item)[rating] ?: return name
    val time = if (interval.inWholeDays >= 1) stringResource(Res.string.rv_days, interval.inWholeDays.toString().toFa())
        else stringResource(Res.string.rv_mins, interval.inWholeMinutes.toString().toFa())
    return "$name · $time"
}

@Composable
private fun PlaybackPanel(state: ReviewState, send: (ReviewIntent) -> Unit, stop: () -> Unit) {
    val c = VajehbanTheme.colors
    val item = state.currentItem ?: return
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ExamProgressBar(state.progress)
        VajehbanCard(Modifier.fillMaxWidth()) {
            WordIllustration(item.word.de, 184.dp)
            Spacer(Modifier.height(18.dp))
            BidiText(listOfNotNull(item.word.article, item.word.de).joinToString(" "),
                Modifier.fillMaxWidth(), color = c.ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(if (state.isFlipped) item.word.fa else stringResource(Res.string.review_audio_hint),
                Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = c.muted)
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VajehbanSecondaryButton(stringResource(Res.string.rv_previous),
                    { stop(); send(ReviewIntent.Move(-1)) }, Modifier.weight(1f), enabled = !state.isSaving && state.currentIndex > 0)
                VajehbanPrimaryButton(stringResource(if (state.handsFreePlaying) Res.string.review_pause else Res.string.review_resume),
                    { stop(); send(ReviewIntent.ToggleHandsFree) }, Modifier.weight(1.3f), enabled = !state.isSaving)
                VajehbanSecondaryButton(stringResource(Res.string.rv_next),
                    { stop(); send(ReviewIntent.Move(1)) }, Modifier.weight(1f),
                    enabled = !state.isSaving && state.currentIndex < state.queue.lastIndex)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Res.string.rv_slow, Res.string.rv_normal, Res.string.rv_fast).forEachIndexed { index, label ->
                    androidx.compose.material3.FilterChip(state.speed == index, { send(ReviewIntent.Speed(index)) },
                        modifier = Modifier.weight(1f), label = { Text(stringResource(label)) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.rv_auto_grade), Modifier.weight(1f), color = c.ink)
                androidx.compose.material3.Switch(state.automaticGrade, { send(ReviewIntent.ToggleGrade) }, enabled = !state.isSaving)
            }
            if (!state.automaticGrade) Text(stringResource(Res.string.rv_no_answer), color = c.muted)
        }
    }
}

@Composable
private fun ReversePanel(state: ReviewState, alternatives: List<String>, send: (ReviewIntent) -> Unit) {
    val c = VajehbanTheme.colors
    val word = state.currentItem?.word ?: return
    val options = androidx.compose.runtime.remember(alternatives, word.de) {
        (alternatives + word.de).shuffled()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ExamProgressBar(state.progress)
        Text(stringResource(Res.string.rv_choose), color = c.muted)
        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = c.lavender) {
            WordIllustration(word.de, 145.dp)
            Text(word.fa, Modifier.fillMaxWidth().padding(vertical = 14.dp), textAlign = TextAlign.Center,
                color = c.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        options.forEachIndexed { index, option ->
            com.kazemieh.vajehban.designsystem.components.AnswerChoice(
                index = index,
                selectedIndex = options.indexOf(state.reverseChoice).takeIf { it >= 0 },
                correctIndex = options.indexOf(word.de).takeIf { state.reverseChecked },
                enabled = !state.reverseChecked,
                onSelect = { send(ReviewIntent.Guess(option)) }, showLabel = true,
            ) {
                val article = state.reversePool.firstOrNull { it.word.de == option }?.word?.article
                BidiText(listOfNotNull(article, option).joinToString(" "), color = c.ink,
                    textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
            }
        }
        when {
            state.reverseChecked -> {
                BidiText(word.de, color = c.success, fontWeight = FontWeight.Bold)
                VajehbanPrimaryButton(stringResource(Res.string.rv_next), {
                    send(ReviewIntent.Grade(if (word.de == state.reverseChoice) ReviewRating.GOOD else ReviewRating.AGAIN))
                }, Modifier.fillMaxWidth(), enabled = !state.isSaving)
            }
            else -> VajehbanPrimaryButton(stringResource(Res.string.rv_check),
                { send(ReviewIntent.Check) }, Modifier.fillMaxWidth(), enabled = state.reverseChoice != null)
        }
    }
}

@Composable
private fun NightRemaining(seconds: Int) {
    Text(
        stringResource(Res.string.night_remaining, (seconds / 60).toFa(),
            (seconds % 60).toString().padStart(2, '0').toFa()),
        color = VajehbanTheme.colors.muted, fontSize = 13.sp,
    )
}
