package com.kazemieh.vajehban.feature.leitner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanFab
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.home_leitner_title
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_box5_count
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_how_it_works
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_review_today
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_start
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_subtitle
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_total_words
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LeitnerScreen(
    onNavigateBack: () -> Unit,
    onStartReview: (mode: String, boxNum: Int?) -> Unit,
    onOpenAddWord: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: LeitnerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    val spacing = VajehbanTheme.spacing

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LeitnerEffect.NavigateToReview -> onStartReview(effect.mode, effect.boxNum)
                LeitnerEffect.NavigateToAddWord -> onOpenAddWord()
                LeitnerEffect.NavigateBack -> onNavigateBack()
                is LeitnerEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(
                title = stringResource(Res.string.home_leitner_title),
                onClose = { viewModel.onIntent(LeitnerIntent.Close) },
                trailingText = if (state.srsAlgorithm == SrsAlgorithm.FSRS_V5) "FSRS" else "۵ خانه",
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.pagePadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.leitner_subtitle),
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                )

                // 5 Boxes Row (matching design handoff)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    colors.leitnerBoxStyles.forEachIndexed { idx, style ->
                        val boxNum = idx + 1
                        val count = state.boxCounts[boxNum] ?: 0
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.clickable { viewModel.onIntent(LeitnerIntent.ReviewBox(boxNum)) },
                        ) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(width = 56.dp, height = 50.dp)
                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(style.background),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = boxNum.toFa(),
                                        color = style.content,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                                if (count > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 4.dp, y = (-6).dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(colors.success),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = count.toFa(),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = style.frequencyLabel,
                                color = colors.textSecondary,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Today's Review Card
                VajehbanCard(radius = spacing.heroRadius) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(Res.string.leitner_review_today),
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "${state.totalDue.toFa()} لغت آماده مرور است",
                                color = colors.textSecondary,
                                fontSize = 13.sp,
                            )
                        }
                        VajehbanPrimaryButton(
                            text = stringResource(Res.string.leitner_start),
                            onClick = { viewModel.onIntent(LeitnerIntent.StartTodayReview) },
                            height = 44.dp,
                            radius = 12.dp,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VajehbanSecondaryButton(
                            text = "🌙 مرور شبانه (۵ کارت)",
                            onClick = { viewModel.onIntent(LeitnerIntent.StartNightReview) },
                            height = 38.dp,
                            modifier = Modifier.weight(1f),
                        )
                        VajehbanSecondaryButton(
                            text = "🎧 هندزفری صوتی",
                            onClick = { viewModel.onIntent(LeitnerIntent.StartHandsFreeReview) },
                            height = 38.dp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Two Stat Cards
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.gridGap)) {
                    VajehbanCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Text(state.box5Count.toFa(), color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text(stringResource(Res.string.leitner_box5_count), color = colors.textSecondary, fontSize = 11.sp)
                    }
                    VajehbanCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Text(state.totalWords.toFa(), color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text(stringResource(Res.string.leitner_total_words), color = colors.textSecondary, fontSize = 11.sp)
                    }
                }

                // SRS Algorithm Switch Card
                VajehbanCard(onClick = { viewModel.onIntent(LeitnerIntent.ToggleAlgorithm) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "موتور تکرار فاصله‌دار",
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (state.srsAlgorithm == SrsAlgorithm.FSRS_V5) {
                                    "هوشمند FSRS (کاهش مرورهای تکراری با حافظه‌ی علمی)"
                                } else {
                                    "لایتنر کلاسیک ۵ خانه (۱، ۲، ۷، ۱۴، ۳۰ روز)"
                                },
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Text("تغییر", color = colors.brand, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                // How it works card
                VajehbanCard {
                    Text(
                        text = stringResource(Res.string.leitner_how_it_works),
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "هر پاسخ درست لغت را به جعبه‌ی بالاتر می‌برد و فاصله‌ی مرور را بیشتر می‌کند. پاسخ غلط لغت را به جعبه‌ی ۱ برمی‌گرداند تا در حافظه‌ی بلندمدت تثبیت شود.",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                    )
                }

                Spacer(Modifier.height(72.dp))
            }
        }

        // Bottom-LEFT in RTL (Alignment.BottomEnd in RTL = bottom-left!)
        VajehbanFab(
            onClick = { viewModel.onIntent(LeitnerIntent.OpenAddWord) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        )
    }
}
