package com.kazemieh.vajehban.feature.exam.ui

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
import androidx.compose.foundation.layout.heightIn
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.ConicProgressRing
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanDarkButton
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.drill.ExamSkill
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BagExamScreen(
    onNavigateBack: () -> Unit,
    onPlayTts: (String) -> Unit,
    viewModel: BagExamViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(Unit) {
        viewModel.onIntent(BagExamIntent.Init)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is BagExamEffect.PlayTts -> onPlayTts(effect.text)
                BagExamEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(
                title = "آزمون کیف لغت",
                onClose = { viewModel.onIntent(BagExamIntent.Close) },
                trailingText = if (!state.isDone && state.questions.isNotEmpty()) {
                    "${(state.currentIndex + 1).toFa()} از ${state.questions.size.toFa()}"
                } else null,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (state.isDone) {
                    // Result screen (when isDone)
                    val pct = state.scorePercent
                    val headline = when {
                        pct >= 70 -> "عالی بود! 🎉"
                        pct >= 50 -> "خوب پیش رفتی 👍"
                        else -> "نیاز به مرور بیشتر داری 💪"
                    }
                    VajehbanCard(radius = 20.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            SceneImage(Res.drawable.vb_scene_06, 184.dp)
                            ConicProgressRing(
                                progress = pct / 100f,
                                size = 104.dp,
                                strokeWidth = 10.dp,
                                trackColor = colors.brandTint,
                                progressColor = if (pct >= 70) colors.success else colors.brand,
                            ) {
                                BidiText(
                                    text = "${state.score.toFa()}/${state.questions.size.toFa()}",
                                    color = colors.textPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            ExamSkill.entries.forEach { skill ->
                                val indices = state.questions.indices.filter { state.questions[it].skill == skill }
                                val correct = indices.count { it in state.correctIndices }
                                if (indices.isNotEmpty()) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(skill.labelFa, color = colors.ink)
                                    BidiText("${correct.toFa()}/${indices.size.toFa()}", color = colors.brand)
                                }
                            }
                            Text(headline, color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = "دقت آزمون: ${pct.toFa()}٪ · پاسخ‌های غلط در کلینیک نقاط ضعف ذخیره شدند",
                                color = colors.textSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(6.dp))
                            VajehbanPrimaryButton(
                                text = "آزمون دوباره",
                                onClick = { viewModel.onIntent(BagExamIntent.Retry) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            VajehbanSecondaryButton(
                                text = "بستن",
                                onClick = { viewModel.onIntent(BagExamIntent.Close) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    // 4 Skill Tabs (active #18181B / white)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ExamSkill.entries.forEach { skill ->
                            val active = state.activeSkill == skill
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (active) colors.primary else colors.secondary)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = skill.labelFa,
                                    color = if (active) colors.inverse else colors.muted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    ExamProgressBar(progress = state.progress)

                    val q = state.currentQuestion
                    if (q != null) {
                        VajehbanCard(backgroundColor = colors.lavender, borderColor = colors.lavender) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (q.skill == ExamSkill.LISTENING) {
                                    Box(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .clip(CircleShape)
                                            .background(colors.primary)
                                            .clickable { viewModel.onIntent(BagExamIntent.PlayAudio) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), tint = colors.inverse)
                                    }
                                    Text(q.subtitle, color = colors.textSecondary, fontSize = 13.sp)
                                } else {
                                    if (q.skill == ExamSkill.SPELLING) {
                                        Text(q.prompt, color = colors.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                                    } else {
                                        BidiText(q.prompt, color = colors.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Text(q.subtitle, color = colors.textSecondary, fontSize = 13.sp)
                                }
                            }
                        }

                        // Answer Area
                        if (q.skill == ExamSkill.SPELLING) {
                            val borderColor = when {
                                !state.isAnswered -> colors.border
                                state.isLastCorrect -> colors.success
                                else -> colors.error
                            }
                            val bgColor = when {
                                !state.isAnswered -> colors.card
                                state.isLastCorrect -> colors.successTint
                                else -> colors.errorTint
                            }
                            OutlinedTextField(
                                value = state.spellingInput,
                                onValueChange = { if (!state.isAnswered) viewModel.onIntent(BagExamIntent.SpellingChanged(it)) },
                                placeholder = { Text("املای آلمانی...", color = colors.textMuted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                                singleLine = true,
                                readOnly = state.isAnswered,
                                textStyle = TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr, textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = borderColor,
                                    unfocusedBorderColor = borderColor,
                                    focusedContainerColor = bgColor,
                                    unfocusedContainerColor = bgColor,
                                ),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                            )
                            if (state.isAnswered && !state.isLastCorrect) {
                                Text(
                                    text = "پاسخ درست: ${q.expectedInput ?: q.germanWord}",
                                    color = colors.error,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            if (!state.isAnswered) {
                                VajehbanPrimaryButton(
                                    text = "بررسی",
                                    onClick = { viewModel.onIntent(BagExamIntent.CheckSpelling) },
                                    enabled = state.spellingInput.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        } else {
                            q.options.forEachIndexed { idx, opt ->
                                val isCorrectOpt = idx == q.correctIndex
                                val isSelected = idx == state.selectedOptionIndex
                                val bg = when {
                                    !state.isAnswered -> colors.card
                                    isCorrectOpt -> colors.successTint
                                    isSelected && !isCorrectOpt -> colors.errorTint
                                    else -> colors.card
                                }
                                val border = when {
                                    !state.isAnswered -> colors.border
                                    isCorrectOpt -> colors.success
                                    isSelected && !isCorrectOpt -> colors.error
                                    else -> colors.border
                                }
                                val fg = when {
                                    !state.isAnswered -> if (q.skill == ExamSkill.GENDER) colors.genderColor(opt) else colors.textPrimary
                                    isCorrectOpt -> colors.successText
                                    isSelected && !isCorrectOpt -> colors.error
                                    else -> colors.textSecondary
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(bg)
                                        .border(2.dp, border, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !state.isAnswered) {
                                            viewModel.onIntent(BagExamIntent.SelectOption(idx))
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (state.isAnswered && (isSelected || isCorrectOpt)) {
                                        Icon(
                                            if (isCorrectOpt) VajehbanIcons.Check else VajehbanIcons.Close,
                                            stringResource(if (isCorrectOpt) Res.string.exam_hit else Res.string.exam_miss),
                                            Modifier.align(Alignment.CenterEnd).size(20.dp), tint = fg,
                                        )
                                    }
                                    if (q.skill == ExamSkill.TRANSLATION) {
                                        Text(opt, Modifier.padding(horizontal = 24.dp), color = fg, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        BidiText(opt, Modifier.padding(horizontal = 24.dp), color = fg, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (state.isAnswered) {
                            if (!state.isLastCorrect) {
                                VajehbanSecondaryButton(
                                    text = if (state.showExplanation) "بستن توضیح ✨" else "چرا غلط شد؟ ✨",
                                    onClick = { viewModel.onIntent(BagExamIntent.ToggleExplanation) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (state.showExplanation && !q.explanationFa.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.aiVioletTint)
                                        .padding(14.dp),
                                ) {
                                    Text("✨ ${q.explanationFa}", color = colors.aiViolet, fontSize = 13.sp, lineHeight = 20.sp)
                                }
                            }
                            VajehbanPrimaryButton(
                                text = "بعدی",
                                onClick = { viewModel.onIntent(BagExamIntent.Next) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
