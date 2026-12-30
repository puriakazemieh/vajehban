package com.kazemieh.vajehban.feature.wordbag.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.vb_scene_05
import com.kazemieh.vajehban.designsystem.generated.resources.vb_scene_06
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.home_wordbag_title
import com.kazemieh.vajehban.designsystem.generated.resources.wordbag_move_all
import com.kazemieh.vajehban.designsystem.generated.resources.wordbag_subtitle
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WordBagScreen(
    onDictionary: () -> Unit,
    onNavigateBack: () -> Unit,
    onOpenAddWord: () -> Unit,
    onStartExam: () -> Unit,
    onStartReview: () -> Unit,
    onOpenPracticeHub: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: WordBagViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    val spacing = VajehbanTheme.spacing

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                WordBagEffect.NavigateToAddBagWord -> onOpenAddWord()
                WordBagEffect.NavigateToExam -> onStartExam()
                WordBagEffect.NavigateToBagReview -> onStartReview()
                WordBagEffect.NavigateToPracticeHub -> onOpenPracticeHub()
                WordBagEffect.NavigateBack -> onNavigateBack()
                is WordBagEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        if (state.isStudying && state.studyItem != null) {
            val current = state.studyItem!!
            Column(modifier = Modifier.fillMaxSize()) {
                OverlayTopBar(
                    title = "مطالعه‌ی آزاد کیف لغت",
                    onClose = { viewModel.onIntent(WordBagIntent.ExitFreeStudy) },
                    trailingText = "${(state.studyIndex + 1).toFa()} از ${state.items.size.toFa()}",
                )
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    VajehbanCard(
                        radius = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable { viewModel.onIntent(WordBagIntent.FlipStudyCard) },
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            SceneImage(Res.drawable.vb_scene_05, 186.dp)
                            Spacer(Modifier.height(16.dp))
                            current.word.article?.let {
                                GenderBadge(it)
                                Spacer(Modifier.height(8.dp))
                            }
                            BidiText(current.word.de, color = colors.textPrimary, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(18.dp))
                            if (state.studyFlipped) {
                                Text(current.word.fa, color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            } else {
                                Text("برای دیدن معنی لمس کن", color = colors.textMuted, fontSize = 13.sp)
                            }
                        }
                    }
                    VajehbanPrimaryButton(
                        text = if (state.studyIndex + 1 < state.items.size) "کارت بعدی" else "پایان مطالعه",
                        onClick = { viewModel.onIntent(WordBagIntent.NextStudyCard) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                OverlayTopBar(
                    title = stringResource(Res.string.home_wordbag_title),
                    onClose = { viewModel.onIntent(WordBagIntent.Close) },
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.pagePadding, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.isLoading) {
                        androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                        return@Column
                    }
                    if (state.items.isEmpty()) {
                        SceneImage(Res.drawable.vb_scene_06, 220.dp)
                        Text(stringResource(Res.string.bag_empty), color = colors.ink, fontSize = 22.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                        Text(stringResource(Res.string.bag_tip), color = colors.muted)
                        VajehbanSecondaryButton(stringResource(Res.string.bag_sample),
                            { viewModel.onIntent(WordBagIntent.StartExam) }, Modifier.fillMaxWidth())
                        VajehbanPrimaryButton(stringResource(Res.string.bag_dict), onDictionary, Modifier.fillMaxWidth())
                        VajehbanSecondaryButton(stringResource(Res.string.add_word_title), onOpenAddWord, Modifier.fillMaxWidth())
                        VajehbanSecondaryButton(stringResource(Res.string.bag_drill), onOpenPracticeHub, Modifier.fillMaxWidth())
                        return@Column
                    }
                    Text(stringResource(Res.string.wordbag_subtitle), color = colors.textSecondary, fontSize = 13.sp)

                    // Hero count card (#4F46E5)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.lavender)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("${state.items.size.toFa()} لغت", color = colors.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text("در کیف لغت تو", color = colors.muted, fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surface)
                                .clickable { viewModel.onIntent(WordBagIntent.OpenAddToBag) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text("＋ افزودن لغت", color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    // 2x2 Study Modes Grid (exact design tokens)
                    Text("حالت‌های مطالعه", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BagModeTile("آزمون", "سنجش چهارمهارته", "📝", colors.brandTint, colors.brand, Modifier.weight(1f)) {
                                viewModel.onIntent(WordBagIntent.StartExam)
                            }
                            BagModeTile("مرور", "فلش‌کارت سریع", "🔁", colors.successTint, colors.successText, Modifier.weight(1f)) {
                                viewModel.onIntent(WordBagIntent.StartReview)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BagModeTile("مطالعه", "کارت دوطرفه", "📖", colors.amberTint, colors.orange, Modifier.weight(1f)) {
                                viewModel.onIntent(WordBagIntent.StartFreeStudy)
                            }
                            BagModeTile("تمرین بیشتر", "همه بازی‌ها", "🎯", colors.violetTint, colors.violet, Modifier.weight(1f)) {
                                viewModel.onIntent(WordBagIntent.OpenPracticeHub)
                            }
                        }
                    }

                    VajehbanSecondaryButton(
                        text = stringResource(Res.string.wordbag_move_all),
                        onClick = { viewModel.onIntent(WordBagIntent.MoveAllToLeitner) },
                        height = 48.dp,
                        radius = 14.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("لغت‌های کیف", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        state.items.forEach { item ->
                            VajehbanCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    item.word.article?.let { GenderBadge(it) }
                                    Column(modifier = Modifier.weight(1f)) {
                                        BidiText(item.word.de, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(item.word.fa, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                    Text(
                                        text = "×",
                                        color = colors.error,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { viewModel.onIntent(WordBagIntent.RemoveWord(item.word.id)) }.padding(4.dp),
                                    )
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

@Composable
private fun BagModeTile(
    title: String,
    subtitle: String,
    icon: String,
    tintBg: Color,
    tintFg: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = VajehbanTheme.colors
    VajehbanCard(
        modifier = modifier,
        backgroundColor = tintBg, borderColor = tintBg,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tintBg),
            contentAlignment = Alignment.Center,
        ) {
            Text(icon, fontSize = 18.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(title, color = tintFg, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = colors.textSecondary, fontSize = 11.sp)
    }
}
