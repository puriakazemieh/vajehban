package com.kazemieh.vajehban.feature.review.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.kazemieh.vajehban.common.model.ReviewDirection
import com.kazemieh.vajehban.common.model.ReviewRating
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanDarkButton
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReviewScreen(
    mode: String = "leitner",
    boxNum: Int? = null,
    onNavigateBack: () -> Unit,
    onHome: () -> Unit,
    onSpeakGerman: (String) -> Unit,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    DisposableEffect(viewModel) {
        onDispose { viewModel.onIntent(ReviewIntent.StopPlayback) }
    }

    LaunchedEffect(mode, boxNum) {
        viewModel.onIntent(ReviewIntent.Load(mode, boxNum))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ReviewEffect.SpeakGerman -> onSpeakGerman(effect.text)
                ReviewEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    val title = when (mode) {
        "night" -> stringResource(Res.string.review_night_title)
        "handsfree" -> stringResource(Res.string.review_auto_title)
        "bag" -> stringResource(Res.string.review_bag_title)
        "box" -> stringResource(Res.string.review_box_title, (boxNum ?: 1).toFa())
        else -> stringResource(Res.string.review_leitner_title)
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(
                title = if (state.isDone) stringResource(Res.string.review_end) else title,
                closeIcon = "›",
                onClose = { viewModel.onIntent(ReviewIntent.Close) },
                trailingText = if (!state.isDone && state.queue.isNotEmpty()) {
                    stringResource(Res.string.review_queue_position, (state.currentIndex + 1).toFa(), state.queue.size.toFa())
                } else null,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (state.isLoading) {
                    androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                } else if (state.isDone) {
                    val empty = state.queue.isEmpty()
                    VajehbanCard(modifier = Modifier.weight(1f).fillMaxWidth(), borderColor = colors.surface) {
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                        ) {
                            SceneImage(Res.drawable.vb_scene_01, 216.dp)
                            Text(
                                stringResource(if (empty) Res.string.review_empty else Res.string.review_completed),
                                color = colors.ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                            )
                            if (!empty) Text(
                                stringResource(Res.string.review_summary, state.promotedCount.toFa(), state.againCount.toFa()),
                                color = colors.muted, textAlign = TextAlign.Center,
                            )
                        }
                    }
                    VajehbanPrimaryButton(
                        text = stringResource(if (empty) Res.string.review_back else Res.string.review_home),
                        onClick = if (empty) onNavigateBack else onHome,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    ExamProgressBar(progress = state.progress)
                    // Direction Toggle (2-way recall + Audio-only)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                    .clickable { viewModel.onIntent(ReviewIntent.SetDirection(dir)) }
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
                        key(item.word.id) {
                            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                                val cardHeight = maxHeight
                                VajehbanCard(
                                    radius = 20.dp,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { viewModel.onIntent(ReviewIntent.Flip) },
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.leitner_box_number, item.card.box.toFa()),
                                            color = colors.brand,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(Modifier.height(14.dp))

                                        when (state.direction) {
                                            ReviewDirection.DE_TO_FA -> {
                                                if (cardHeight >= 330.dp && androidx.compose.ui.platform.LocalDensity.current.fontScale <= 1.25f) {
                                                    SceneImage(Res.drawable.vb_scene_05, 186.dp)
                                                }
                                                Spacer(Modifier.height(16.dp))
                                                BidiText(
                                                    listOfNotNull(item.word.article, item.word.de).joinToString(" "),
                                                    color = colors.ink, fontSize = 32.sp, fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center,
                                                )
                                            }
                                            ReviewDirection.FA_TO_DE -> {
                                                Text(item.word.fa, color = colors.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                            ReviewDirection.AUDIO_ONLY -> {
                                                Text("🔊", fontSize = 48.sp, modifier = Modifier.clickable { viewModel.onIntent(ReviewIntent.SpeakCurrent) })
                                                Spacer(Modifier.height(6.dp))
                                                Text(stringResource(Res.string.review_audio_hint), color = colors.textSecondary, fontSize = 13.sp)
                                            }
                                        }

                                        Spacer(Modifier.height(16.dp))
                                        IconButton(onClick = { viewModel.onIntent(ReviewIntent.SpeakCurrent) }) {
                                            Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), tint = colors.brand)
                                        }

                                        if (state.isFlipped) {
                                            Spacer(Modifier.height(22.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(colors.surface)
                                                    .padding(16.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    if (state.direction == ReviewDirection.DE_TO_FA) {
                                                        Text(item.word.fa, color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                                    } else {
                                                        val fullDe = listOfNotNull(item.word.article, item.word.de).joinToString(" ")
                                                        BidiText(fullDe, color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                                        if (state.direction == ReviewDirection.AUDIO_ONLY) {
                                                            Text(item.word.fa, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                    item.word.exampleDe?.let { ex ->
                                                        BidiText(ex, color = colors.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                                                    }
                                                    item.word.exampleFa?.let { example ->
                                                        Text(example, color = colors.muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                                                    }
                                                    item.word.mnemonic?.let { mn ->
                                                        Text("🧠 $mn", color = colors.aiViolet, fontSize = 12.sp, textAlign = TextAlign.Center)
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(Modifier.height(24.dp))
                                            Text(stringResource(Res.string.review_hint), color = colors.textMuted, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                        if (state.writeFailed) {
                            Text(stringResource(Res.string.review_error), color = colors.error)
                        } else if (state.isSaving) {
                            androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                        } else if (mode == "handsfree") {
                            VajehbanDarkButton(
                                text = if (state.handsFreePlaying) stringResource(Res.string.review_pause) else stringResource(Res.string.review_resume),
                                onClick = { viewModel.onIntent(ReviewIntent.ToggleHandsFree) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else if (!state.isFlipped) {
                            VajehbanPrimaryButton(
                                text = stringResource(Res.string.review_flip),
                                onClick = { viewModel.onIntent(ReviewIntent.Flip) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                VajehbanPrimaryButton(
                                    text = stringResource(Res.string.review_known),
                                    onClick = { viewModel.onIntent(ReviewIntent.Grade(ReviewRating.GOOD)) },
                                    modifier = Modifier.weight(1f),
                                )
                                VajehbanSecondaryButton(
                                    text = stringResource(Res.string.review_unknown),
                                    onClick = { viewModel.onIntent(ReviewIntent.Grade(ReviewRating.AGAIN)) },
                                    modifier = Modifier.weight(1f), height = 54.dp,
                                )
                            }
                            if (state.mode != "bag") {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GradeButton(stringResource(Res.string.review_hard), colors.onAmber, colors.amber, Modifier.weight(1f)) {
                                        viewModel.onIntent(ReviewIntent.Grade(ReviewRating.HARD))
                                    }
                                    GradeButton(stringResource(Res.string.review_easy), colors.brand, colors.lavender, Modifier.weight(1f)) {
                                        viewModel.onIntent(ReviewIntent.Grade(ReviewRating.EASY))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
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
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.5.dp, fg.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}
