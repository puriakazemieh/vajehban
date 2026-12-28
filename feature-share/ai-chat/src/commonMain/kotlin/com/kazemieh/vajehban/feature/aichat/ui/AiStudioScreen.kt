package com.kazemieh.vajehban.feature.aichat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AiStudioScreen(
    onNavigateBack: () -> Unit,
    onPlayTts: (String) -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: AiStudioViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is AiStudioEffect.PlayTts -> onPlayTts(eff.text)
                is AiStudioEffect.ShowToast -> onShowToast(eff.message)
                AiStudioEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(
                title = "دستیار هوش مصنوعی ✦",
                onClose = { viewModel.onIntent(AiStudioIntent.Close) },
                trailingText = "سهمیه: ${state.dailyQuotaRemaining.toFa()}",
            )

            // AI Mode Tabs
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AiStudioTab.entries.forEach { tab ->
                    val active = state.activeTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) colors.aiViolet else colors.card)
                            .border(1.dp, if (active) colors.aiViolet else colors.border, RoundedCornerShape(12.dp))
                            .clickable { viewModel.onIntent(AiStudioIntent.SelectTab(tab)) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(tab.labelFa, color = if (active) Color.White else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (state.activeTab) {
                    AiStudioTab.ROLEPLAY -> {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.scenarios.forEach { sc ->
                                val active = state.selectedScenario.id == sc.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) colors.aiVioletTint else colors.card)
                                        .border(1.dp, if (active) colors.aiViolet else colors.border, RoundedCornerShape(10.dp))
                                        .clickable { viewModel.onIntent(AiStudioIntent.SelectScenario(sc)) }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                ) {
                                    Text("${sc.title} (${sc.level})", color = if (active) colors.aiViolet else colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // 3 Mission Goals (Univerbal-style)
                        VajehbanCard(backgroundColor = colors.aiVioletTint, borderColor = colors.aiViolet.copy(alpha = 0.25f)) {
                            Text("🎯 اهداف این گفتگو:", color = colors.aiViolet, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(4.dp))
                            state.selectedScenario.goals.forEachIndexed { idx, g ->
                                val done = idx in state.completedGoals
                                Text("${if (done) "☑" else "☐"} $g", color = if (done) colors.successText else colors.textPrimary, fontSize = 12.sp)
                            }
                        }

                        // Messages
                        state.messages.forEach { msg ->
                            VajehbanCard(
                                backgroundColor = if (msg.isUser) colors.brandTint else colors.card,
                                borderColor = if (msg.isUser) colors.brand.copy(alpha = 0.3f) else colors.border,
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(if (msg.isUser) "تو" else "مربی آلمانی ✦", color = if (msg.isUser) colors.brand else colors.aiViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("🔊", modifier = Modifier.clickable { viewModel.onIntent(AiStudioIntent.Speak(msg.textDe)) })
                                }
                                Spacer(Modifier.height(4.dp))
                                BidiText(msg.textDe, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                msg.textFa?.let { Text(it, color = colors.textSecondary, fontSize = 12.sp) }
                                msg.correctionFa?.let { corr ->
                                    Spacer(Modifier.height(4.dp))
                                    Text("✨ $corr", color = colors.error, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        VajehbanTextField(
                            value = state.chatInput,
                            onValueChange = { viewModel.onIntent(AiStudioIntent.ChatInputChanged(it)) },
                            placeholder = "پاسخت را به آلمانی بنویس...",
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VajehbanSecondaryButton(
                                text = "💡 پیشنهاد پاسخ",
                                onClick = { viewModel.onIntent(AiStudioIntent.UseHint) },
                                height = 44.dp,
                                modifier = Modifier.weight(1f),
                            )
                            VajehbanPrimaryButton(
                                text = if (state.isBusy) "..." else "ارسال",
                                onClick = { viewModel.onIntent(AiStudioIntent.SendChat) },
                                enabled = state.chatInput.isNotBlank() && !state.isBusy,
                                height = 44.dp,
                                radius = 12.dp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    AiStudioTab.WRITING -> {
                        VajehbanCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("✍️ مربی نگارش (ایمیل / نامه / TestDaF)", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(colors.brandTint)
                                        .clickable { viewModel.onIntent(AiStudioIntent.ToggleRegister) }.padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text(if (state.formalRegister) "لحن: رسمی (Sie)" else "لحن: دوستانه (du)", color = colors.brand, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            VajehbanTextField(
                                value = state.writingText,
                                onValueChange = { viewModel.onIntent(AiStudioIntent.WritingChanged(it)) },
                                placeholder = "متن آلمانی‌ات را بنویس تا گرامر، لحن و امتیاز گوته/تلک بررسی شود...",
                                singleLine = false,
                            )
                            Spacer(Modifier.height(10.dp))
                            VajehbanPrimaryButton(
                                text = "بررسی و نمره‌دهی ✨",
                                onClick = { viewModel.onIntent(AiStudioIntent.AnalyzeWriting) },
                                enabled = state.writingText.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        state.writingScore?.let { sc ->
                            VajehbanCard(backgroundColor = colors.successTint, borderColor = colors.success.copy(alpha = 0.3f)) {
                                Text("نمره‌ی نگارش: ${sc.toFa()} از ۱۰۰", color = colors.successText, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(6.dp))
                                state.writingIssues.forEach { Text(it, color = colors.textPrimary, fontSize = 12.sp, lineHeight = 20.sp) }
                                state.writingRewrite?.let { rw ->
                                    Spacer(Modifier.height(10.dp))
                                    Text("نسخه‌ی بازنویسی‌شده‌ی طبیعی:", color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    BidiText(rw, color = colors.textPrimary, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    AiStudioTab.STORY -> {
                        VajehbanCard(backgroundColor = colors.aiVioletTint, borderColor = colors.aiViolet.copy(alpha = 0.3f)) {
                            Text("📖 قصه‌ساز هوشمند با لغات لایتنر تو", color = colors.aiViolet, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(6.dp))
                            Text("هوش مصنوعی لغات موعددار جعبه‌ی ۱ تو را برمی‌دارد و یک داستان آلمانی در سطحت می‌سازد.", color = colors.textSecondary, fontSize = 12.sp)
                            Spacer(Modifier.height(10.dp))
                            VajehbanPrimaryButton(
                                text = if (state.isBusy) "در حال ساخت..." else "✨ بساز با لغات من",
                                onClick = { viewModel.onIntent(AiStudioIntent.GeneratePersonalizedStory) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        state.generatedStoryDe?.let { de ->
                            VajehbanCard {
                                Text("واژگان به‌کاررفته: ${state.storyWordsUsed.joinToString(" · ")}", color = colors.brand, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                BidiText(de, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(8.dp))
                                Text(state.generatedStoryFa.orEmpty(), color = colors.textSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(10.dp))
                                VajehbanSecondaryButton(text = "🔊 گوش دادن به داستان", onClick = { viewModel.onIntent(AiStudioIntent.Speak(de)) })
                            }
                        }
                    }

                    AiStudioTab.SCANNER -> {
                        VajehbanCard {
                            Text("📷 اسکنر هوشمند کتاب / PDF / متن", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(6.dp))
                            Text("متن صفحه‌ی کتاب (مثل Menschen یا Starten Wir) را بچسبان تا لغات + آرتیکل + ترجمه استخراج شود:", color = colors.textSecondary, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(
                                value = state.scannerRawText,
                                onValueChange = { viewModel.onIntent(AiStudioIntent.ScannerTextChanged(it)) },
                                placeholder = "مثلاً: Ich gehe heute in die Bibliothek und lese ein Buch über Entscheidung...",
                                singleLine = false,
                            )
                            Spacer(Modifier.height(8.dp))
                            VajehbanPrimaryButton(
                                text = "استخراج خودکار لغات ✨",
                                onClick = { viewModel.onIntent(AiStudioIntent.ExtractWordsFromScan) },
                                enabled = state.scannerRawText.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (state.scannedWords.isNotEmpty()) {
                            state.scannedWords.forEach { w ->
                                VajehbanCard(onClick = { viewModel.onIntent(AiStudioIntent.ToggleScannedWord(w.de)) }) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(if (w.selected) "☑" else "☐", color = colors.brand)
                                        w.article?.let { GenderBadge(it) }
                                        BidiText(w.de, color = colors.textPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text(w.fa, color = colors.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                            VajehbanPrimaryButton(
                                text = "افزودن لغات انتخاب‌شده به کیف لغت",
                                onClick = { viewModel.onIntent(AiStudioIntent.SaveScannedWordsToBag) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    AiStudioTab.TOOLS -> {
                        VajehbanCard {
                            Text("✨ ابزارهای هوشمند زبان‌آموزی", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(
                                value = state.toolWordInput,
                                onValueChange = { viewModel.onIntent(AiStudioIntent.ToolInputChanged(it)) },
                                placeholder = "یک واژه یا جمله‌ی آلمانی وارد کن...",
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VajehbanSecondaryButton("🧠 ساخت Mnemonic", { viewModel.onIntent(AiStudioIntent.GenerateMnemonic) }, modifier = Modifier.weight(1f))
                                VajehbanSecondaryButton("🔍 تحلیل جمله", { viewModel.onIntent(AiStudioIntent.AnalyzeSyntax) }, modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            VajehbanPrimaryButton("📊 تولید گزارش هوشمند هفتگی", { viewModel.onIntent(AiStudioIntent.GenerateWeeklyDigest) }, modifier = Modifier.fillMaxWidth())
                        }
                        state.toolResultFa?.let { res ->
                            VajehbanCard(backgroundColor = colors.aiVioletTint, borderColor = colors.aiViolet.copy(alpha = 0.25f)) {
                                Text(res, color = colors.textPrimary, fontSize = 13.sp, lineHeight = 22.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
