package com.kazemieh.vajehban.feature.review.ui

import androidx.compose.foundation.background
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
    onSpeakGerman: (String) -> Unit,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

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
        "night" -> "مرور شبانه (۵ کارت)"
        "handsfree" -> "مرور صوتی هندزفری"
        "bag" -> "مرور کیف لغت"
        "box" -> "مرور جعبه ${(boxNum ?: 1).toFa()}"
        else -> "مرور لایتنر"
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(
                title = title,
                onClose = { viewModel.onIntent(ReviewIntent.Close) },
                trailingText = if (!state.isDone && state.queue.isNotEmpty()) {
                    "${(state.currentIndex + 1).toFa()} از ${state.queue.size.toFa()}"
                } else null,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ExamProgressBar(progress = if (state.isDone) 1f else state.progress)

                if (state.isDone) {
                    Spacer(Modifier.height(24.dp))
                    VajehbanCard(radius = 20.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("🎉", fontSize = 44.sp)
                            Text("جلسه‌ی مرور تمام شد!", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = "${state.promotedCount.toFa()} پاسخ درست · ${state.againCount.toFa()} نیاز به تکرار",
                                color = colors.textSecondary,
                                fontSize = 13.sp,
                            )
                            Spacer(Modifier.height(8.dp))
                            VajehbanPrimaryButton(
                                text = "بازگشت",
                                onClick = { viewModel.onIntent(ReviewIntent.Close) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    // Direction Toggle (2-way recall + Audio-only)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            ReviewDirection.DE_TO_FA to "آلمانی ← فارسی",
                            ReviewDirection.FA_TO_DE to "فارسی ← آلمانی",
                            ReviewDirection.AUDIO_ONLY to "🎧 صوتی",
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
                                    color = if (selected) colors.card else colors.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    val item = state.currentItem
                    if (item != null) {
                        // Flashcard
                        VajehbanCard(
                            radius = 20.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clickable { viewModel.onIntent(ReviewIntent.Flip) },
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "جعبه ${item.card.box.toFa()}",
                                    color = colors.brand,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(14.dp))

                                when (state.direction) {
                                    ReviewDirection.DE_TO_FA -> {
                                        item.word.article?.let {
                                            GenderBadge(it)
                                            Spacer(Modifier.height(8.dp))
                                        }
                                        BidiText(item.word.de, color = colors.textPrimary, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    ReviewDirection.FA_TO_DE -> {
                                        Text(item.word.fa, color = colors.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    ReviewDirection.AUDIO_ONLY -> {
                                        Text("🔊", fontSize = 48.sp, modifier = Modifier.clickable { viewModel.onIntent(ReviewIntent.SpeakCurrent) })
                                        Spacer(Modifier.height(6.dp))
                                        Text("گوش بده و معنی را حدس بزن", color = colors.textSecondary, fontSize = 13.sp)
                                    }
                                }

                                Spacer(Modifier.height(16.dp))
                                VajehbanSecondaryButton(
                                    text = "🔊 تلفظ آلمانی",
                                    onClick = { viewModel.onIntent(ReviewIntent.SpeakCurrent) },
                                    height = 36.dp,
                                )

                                if (state.isFlipped) {
                                    Spacer(Modifier.height(22.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colors.brandTint)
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
                                            item.word.mnemonic?.let { mn ->
                                                Text("🧠 $mn", color = colors.aiViolet, fontSize = 12.sp, textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.height(24.dp))
                                    Text("برای دیدن پاسخ روی کارت بزن", color = colors.textMuted, fontSize = 12.sp)
                                }
                            }
                        }

                        if (mode == "handsfree") {
                            VajehbanDarkButton(
                                text = if (state.handsFreePlaying) "⏸ توقف هندزفری" else "▶ ادامه هندزفری",
                                onClick = { viewModel.onIntent(ReviewIntent.ToggleHandsFree) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else if (!state.isFlipped) {
                            VajehbanDarkButton(
                                text = "نمایش پاسخ",
                                onClick = { viewModel.onIntent(ReviewIntent.Flip) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                GradeButton("دوباره", colors.error, colors.errorTint, Modifier.weight(1f)) {
                                    viewModel.onIntent(ReviewIntent.Grade(ReviewRating.AGAIN))
                                }
                                GradeButton("سخت", colors.amber, colors.amberTint, Modifier.weight(1f)) {
                                    viewModel.onIntent(ReviewIntent.Grade(ReviewRating.HARD))
                                }
                                GradeButton("خوب", colors.successText, colors.successTint, Modifier.weight(1f)) {
                                    viewModel.onIntent(ReviewIntent.Grade(ReviewRating.GOOD))
                                }
                                GradeButton("عالی", colors.brand, colors.brandTint, Modifier.weight(1f)) {
                                    viewModel.onIntent(ReviewIntent.Grade(ReviewRating.EASY))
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
