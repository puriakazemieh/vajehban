package com.kazemieh.vajehban.feature.stats.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StatsDashboardScreen(
    onNavigateBack: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: StatsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is StatsEffect.ShowToast -> onShowToast(eff.message)
                StatsEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(title = stringResource(Res.string.stats_overview), onClose = { viewModel.onIntent(StatsIntent.Close) })

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceNeutral)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                StatsTab.entries.forEach { tab ->
                    val active = state.activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) colors.primary else Color.Transparent)
                            .clickable { viewModel.onIntent(StatsIntent.SelectTab(tab)) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(tab.labelFa, color = if (active) colors.inverse else colors.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (state.activeTab) {
                    StatsTab.OVERVIEW -> {
                        val week = state.history.takeLast(7)
                        VajehbanCard(backgroundColor = colors.lavender, borderColor = colors.lavender) {
                            Text(stringResource(Res.string.stats_week), color = colors.ink, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val maximum = (week.maxOfOrNull { it.xp } ?: 0).coerceAtLeast(1)
                                week.forEach { day ->
                                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(day.xp.toFa(), color = colors.ink, fontSize = 11.sp)
                                        Box(Modifier.fillMaxWidth().height((day.xp * 85f / maximum).dp)
                                            .clip(RoundedCornerShape(8.dp)).background(colors.brand))
                                        Text(day.date.takeLast(2).toFa(), color = colors.muted, fontSize = 12.sp)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                stringResource(
                                    Res.string.stats_summary, week.sumOf { it.xp }.toFa(),
                                    week.sumOf { it.reviewCount }.toFa(), week.sumOf { it.correctCount }.toFa(),
                                ),
                                color = colors.ink,
                            )
                        }
                        SceneImage(Res.drawable.vb_scene_01, 154.dp)
                        // 6-axis Skill Map (Phase 40)
                        VajehbanCard {
                            Text("🗺️ نقشه‌ی مهارت‌های زبان آلمانی", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(10.dp))
                            listOf(
                                "واژگان" to state.skills.vocab,
                                "خواندن (Lesen)" to state.skills.reading,
                                "گرامر" to state.skills.grammar,
                                "شنیدن (Hören)" to state.skills.listening,
                                "نوشتن (Schreiben)" to state.skills.writing,
                                "گفتار (Sprechen)" to state.skills.speaking,
                            ).forEach { (label, score) ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(label, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text("${score.toFa()}٪", color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    ExamProgressBar(score / 100f)
                                }
                            }
                        }

                        // 28-day Activity Heatmap (Phase 40)
                        VajehbanCard {
                            Text("🔥 تقویم حرارتی فعالیت (۲۸ روز اخیر)", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(10.dp))
                            state.history.chunked(7).forEach { week ->
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    week.forEach { day ->
                                        val lvl = when { day.xp >= 50 -> 3; day.xp >= 20 -> 2; day.xp > 0 -> 1; else -> 0 }
                                        val bg = when (lvl) {
                                            0 -> colors.surfaceNeutral
                                            1 -> colors.brandTint
                                            2 -> colors.brand.copy(alpha = 0.55f)
                                            else -> colors.brand
                                        }
                                        Box(Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(10.dp)).background(bg), contentAlignment = Alignment.Center) {
                                            Text(day.date.takeLast(2).toFa(), color = if (lvl == 3) colors.surface else colors.ink, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "رکورد پیاپی: ${state.streak.longest.toFa()} روز · واژگان ثبت‌شده: ${(state.totalWords + state.knownLexemesCount).toFa()}",
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                    }

                    StatsTab.QUESTS -> {
                        SceneImage(Res.drawable.vb_scene_08, 158.dp)
                        VajehbanCard {
                            Text("🎯 مأموریت‌های روزانه", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(10.dp))
                            val today = state.history.lastOrNull()
                            listOf(
                                DailyQuestUi(stringResource(Res.string.stats_today_xp), today?.xp ?: 0, 50, 20),
                                DailyQuestUi(stringResource(Res.string.stats_today_reviews), today?.reviewCount ?: 0, 10, 15),
                            ).forEach { q ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(q.title, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(stringResource(Res.string.stats_quest_progress, q.current.toFa(), q.target.toFa()), color = colors.orange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    ExamProgressBar(q.current.toFloat() / q.target.coerceAtLeast(1))
                                }
                            }
                        }

                        VajehbanCard {
                            Text("🛒 فروشگاه سکه (موجودی: ${state.gamification.coins.toFa()} سکه)", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("❄ یخ‌شکن استریک (موجودی: ${state.streak.freezeCount.toFa()})", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("استریک تو را در یک روز غیبت حفظ می‌کند", color = colors.textSecondary, fontSize = 11.sp)
                                }
                                VajehbanSecondaryButton("۸۰ سکه", { viewModel.onIntent(StatsIntent.BuyStreakFreeze) }, height = 38.dp)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("♥ شارژ کامل قلب‌ها (${state.gamification.hearts.toFa()}/${state.gamification.maxHearts.toFa()})", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("بازگشت کامل جان‌ها برای درس و آزمون", color = colors.textSecondary, fontSize = 11.sp)
                                }
                                VajehbanSecondaryButton("۵۰ سکه", { viewModel.onIntent(StatsIntent.RefillHearts) }, height = 38.dp)
                            }
                        }
                    }

                    StatsTab.COMMUNITY -> {
                        Text(stringResource(Res.string.stats_local), color = colors.muted)
                        VajehbanCard {
                            Text("🤝 تالار رفع اشکال و تصحیح همتا (الهام از Busuu / زبان‌شناس)", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(
                                value = state.newPostInput,
                                onValueChange = { viewModel.onIntent(StatsIntent.NewPostChanged(it)) },
                                placeholder = "جمله‌ی آلمانی‌ات را بنویس تا همتایان بررسی کنند...",
                            )
                            Spacer(Modifier.height(8.dp))
                            VajehbanPrimaryButton(stringResource(Res.string.stats_draft), { viewModel.onIntent(StatsIntent.SubmitCommunityPost) }, enabled = state.newPostInput.isNotBlank(), modifier = Modifier.fillMaxWidth())
                        }
                        state.communityPosts.forEach { post ->
                            VajehbanCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(post.author, color = colors.brand, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("👍 ${post.likes.toFa()}", color = colors.textSecondary, fontSize = 12.sp, modifier = Modifier.clickable { viewModel.onIntent(StatsIntent.LikePost(post.id)) })
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(post.originalDe, color = colors.error, fontSize = 13.sp, textDecoration = TextDecoration.LineThrough)
                                BidiText(post.correctedDe, color = colors.successText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("💡 ${post.noteFa}", color = colors.textSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
