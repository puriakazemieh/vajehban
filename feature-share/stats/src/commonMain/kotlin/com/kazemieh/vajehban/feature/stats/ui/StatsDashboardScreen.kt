package com.kazemieh.vajehban.feature.stats.ui

import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.domain.usecase.WalletUseCase
import com.kazemieh.vajehban.common.model.WalletResult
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

private fun StatsTab.title() = when (this) {
    StatsTab.OVERVIEW -> Res.string.stats_overview
    StatsTab.SKILLS -> Res.string.stats_map
    StatsTab.QUESTS -> Res.string.stats_quests
    StatsTab.SHOP -> Res.string.stats_shop
    StatsTab.CALENDAR -> Res.string.stats_calendar
    StatsTab.WEEK -> Res.string.stats_report
    StatsTab.COMMUNITY -> Res.string.stats_community
}

@Composable
fun StatsDashboardScreen(
    section: StatsTab,
    onOpen: (StatsTab) -> Unit,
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
            OverlayTopBar(title = stringResource(section.title()), onClose = { viewModel.onIntent(StatsIntent.Close) })
            LaunchedEffect(section) { viewModel.onIntent(StatsIntent.SelectTab(section)) }
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (state.activeTab == section && (section == StatsTab.QUESTS || section == StatsTab.SHOP)) {
                    state.walletResult?.let { result ->
                        val label = when (result) {
                            WalletResult.Applied -> Res.string.stats_applied
                            WalletResult.AlreadyClaimed -> Res.string.stats_taken
                            WalletResult.Incomplete -> Res.string.stats_incomplete
                            WalletResult.Full -> Res.string.stats_full
                            WalletResult.Insufficient -> Res.string.stats_no_coin
                            WalletResult.Unavailable -> Res.string.stats_failed
                        }
                        Text(stringResource(label), color = colors.ink)
                    }
                }
                when (section) {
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
                        StatsTab.entries.drop(1).forEach { tab ->
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { onOpen(tab) }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(tab.title()), color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text("‹", color = colors.brand)
                                }
                            }
                        }
                    }
                    StatsTab.SKILLS -> {
                        SceneImage(Res.drawable.vb_scene_01, 154.dp)
                        if (state.skills.updatedAt == 0L) {
                            Text(stringResource(Res.string.stats_no_skill), color = colors.muted)
                        } else {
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

                        }
                    }
                    StatsTab.CALENDAR -> {
                        val selected = state.history.find { it.date == state.selectedDay } ?: state.history.lastOrNull()
                        VajehbanCard {
                            Text(stringResource(Res.string.stats_recent), color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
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
                                        Box(Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(10.dp)).background(bg)
                                            .border(if (day == selected) 2.dp else 0.dp, if (day == selected) colors.brand else Color.Transparent, RoundedCornerShape(10.dp))
                                            .clickable { viewModel.onIntent(StatsIntent.Day(day.date)) }, contentAlignment = Alignment.Center) {
                                            Text(day.date.takeLast(2).toFa(), color = if (lvl == 3) colors.surface else colors.ink, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            selected?.let { day ->
                                Text(stringResource(Res.string.stats_day_info, day.date.toFa(), day.xp.toFa(), day.reviewCount.toFa()), color = colors.ink)
                            }
                        }
                        VajehbanSecondaryButton(stringResource(Res.string.stats_report), { onOpen(StatsTab.WEEK) }, Modifier.fillMaxWidth())
                    }
                    StatsTab.WEEK -> {
                        SceneImage(Res.drawable.vb_scene_08, 158.dp)
                        val week = state.history.takeLast(7)
                        val xp = week.sumOf { it.xp }
                        val reviews = week.sumOf { it.reviewCount }
                        val previous = state.history.dropLast(7).takeLast(7).sumOf { it.xp }
                        val correct = week.sumOf { it.correctCount }
                        val active = week.count { it.xp > 0 || it.reviewCount > 0 || it.readingWords > 0 || it.listeningSec > 0 }
                        listOf(
                            Res.string.stats_xp to xp.toFa(),
                            Res.string.stats_active to active.toFa(),
                            Res.string.stats_reviewed to reviews.toFa(),
                            Res.string.stats_rate to if (reviews == 0) stringResource(Res.string.stats_none) else (correct * 100 / reviews).toFa() + "٪",
                            Res.string.stats_earned to week.sumOf { it.coinsEarned }.toFa(),
                            Res.string.stats_week_delta to (xp - previous).toFa(),
                        ).forEach { (label, value) ->
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(stringResource(label), modifier = Modifier.weight(1f), color = colors.muted)
                                    Text(value, color = colors.brand, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    StatsTab.QUESTS -> {
                        SceneImage(Res.drawable.vb_scene_08, 158.dp)
                        val today = state.history.lastOrNull()
                        listOf(WalletItem.DailyXp, WalletItem.DailyReviews).forEach { item ->
                            val offer = WalletUseCase.offer(item, today?.date.orEmpty())
                            val xp = item == WalletItem.DailyXp
                            val current = if (xp) today?.xp ?: 0 else today?.reviewCount ?: 0
                            val taken = item in state.claimed
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Text(stringResource(if (xp) Res.string.stats_today_xp else Res.string.stats_today_reviews),
                                    color = colors.ink, fontWeight = FontWeight.Bold)
                                Text(stringResource(Res.string.stats_quest_progress, current.toFa(), offer.target.toFa()), color = colors.muted)
                                ExamProgressBar((current.toFloat() / offer.target).coerceIn(0f, 1f))
                                Spacer(Modifier.height(12.dp))
                                VajehbanSecondaryButton(
                                    if (taken) stringResource(Res.string.stats_taken) else stringResource(Res.string.stats_claim, offer.coins.toFa()),
                                    { viewModel.onIntent(StatsIntent.Wallet(item)) }, Modifier.fillMaxWidth(),
                                    enabled = !state.processing && !taken && current >= offer.target)
                            }
                        }
                        VajehbanSecondaryButton(stringResource(Res.string.stats_shop), { onOpen(StatsTab.SHOP) }, Modifier.fillMaxWidth())
                    }
                    StatsTab.SHOP -> {
                        val wallet = state.gamification
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.primary, borderColor = colors.primary) {
                            Text(stringResource(Res.string.stats_balance, wallet.coins.toFa()), color = colors.inverse,
                                fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 18.dp))
                        }
                        listOf(WalletItem.Freeze, WalletItem.Refill).forEach { item ->
                            val price = -WalletUseCase.offer(item, "").coins
                            val freeze = item == WalletItem.Freeze
                            val full = !freeze && wallet.hearts >= wallet.maxHearts
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Text(if (freeze) stringResource(Res.string.stats_freeze_count, state.streak.freezeCount.toFa())
                                    else stringResource(Res.string.stats_refill, wallet.hearts.toFa(), wallet.maxHearts.toFa()),
                                    color = colors.ink, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(12.dp))
                                VajehbanSecondaryButton(
                                    if (full) stringResource(Res.string.stats_full) else stringResource(Res.string.stats_coins, price.toFa()),
                                    { viewModel.onIntent(StatsIntent.Wallet(item)) }, Modifier.fillMaxWidth(),
                                    enabled = !state.processing && !full && wallet.coins >= price)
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
