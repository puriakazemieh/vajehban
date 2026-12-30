package com.kazemieh.vajehban.feature.stats.ui

import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.domain.usecase.WalletUseCase
import com.kazemieh.vajehban.common.model.WalletResult
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Icon
import com.kazemieh.vajehban.domain.usecase.ActivityPeriod
import com.kazemieh.vajehban.domain.usecase.activityBars
import com.kazemieh.vajehban.domain.usecase.activityRange
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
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
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

private fun StatsTab.title() = when (this) {
    StatsTab.OVERVIEW -> Res.string.stats_overview
    StatsTab.SKILLS -> Res.string.stats_map
    StatsTab.LEAGUE -> Res.string.s52_league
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
    onPractice: (String) -> Unit,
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
            DetailHeading(title = stringResource(section.title()), onBack = { viewModel.onIntent(StatsIntent.Close) })
            LaunchedEffect(section) { viewModel.onIntent(StatsIntent.SelectTab(section)) }
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 6.dp),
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
                        ActivitySummary(state, viewModel::onIntent)
                        StatsTab.entries.drop(1).forEach { tab ->
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { onOpen(tab) }) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(if (tab == StatsTab.LEAGUE) VajehbanIcons.Medal else VajehbanIcons.Layers,
                                        null, tint = colors.brand)
                                    Text(stringResource(tab.title()), Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.Bold)
                                    Icon(VajehbanIcons.Next, null, tint = colors.muted)
                                }
                            }
                        }
                    }
                    StatsTab.SKILLS -> {
                        SceneImage(Res.drawable.vb_scene_01, 158.dp)
                        val assessed = state.skills.updatedAt > 0 &&
                            state.skills.copy(updatedAt = 0L) != com.kazemieh.vajehban.common.model.SkillProfile()
                        if (!assessed) Text(stringResource(Res.string.stats_no_skill), color = colors.muted)
                        listOf(
                            Triple(Res.string.s52_vocab, state.skills.vocab, "wordday"),
                            Triple(Res.string.s52_read, state.skills.reading, "cloze"),
                            Triple(Res.string.s52_listen, state.skills.listening, "listeningCard"),
                            Triple(Res.string.s52_write, state.skills.writing, "sentenceBuild"),
                            Triple(Res.string.s52_speak, state.skills.speaking, "shadow"),
                            Triple(Res.string.s52_grammar, state.skills.grammar, "cases"),
                        ).forEach { (name, score, drill) ->
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { onPractice(drill) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(name), Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text(if (assessed) score.coerceIn(0, 100).toFa() + "٪" else stringResource(Res.string.s52_train),
                                        color = colors.brand, fontSize = 13.sp)
                                }
                                if (assessed) {
                                    Spacer(Modifier.height(8.dp))
                                    ExamProgressBar(score.coerceIn(0, 100) / 100f)
                                }
                            }
                        }
                    }
                    StatsTab.LEAGUE -> {
                        val points = state.history.takeLast(7).sumOf { it.xp.toLong() }
                        Column(Modifier.fillMaxWidth().background(colors.primary, RoundedCornerShape(22.dp)).padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(stringResource(Res.string.stats_week), color = colors.inverse)
                            Text(stringResource(Res.string.s52_points, points.toFa()), color = colors.inverse,
                                fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            Text(stringResource(Res.string.stats_league_offline), color = colors.inverse)
                        }
                        Text(stringResource(Res.string.s52_badges), color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        val badges = listOf(
                            Triple(Res.string.s52_active, state.history.takeLast(7).count { it.xp > 0 || it.reviewCount > 0 }, 7),
                            Triple(Res.string.s52_reviews, state.history.takeLast(30).sumOf { it.reviewCount }, 50),
                            Triple(Res.string.s52_correct, state.history.takeLast(7).sumOf { it.correctCount }, 20),
                        )
                        badges.forEach { (title, count, goal) ->
                            val reached = count >= goal
                            VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = if (reached) colors.mint else colors.surface) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(if (reached) VajehbanIcons.Medal else VajehbanIcons.Lock, null, tint = colors.brand)
                                    Text(stringResource(title), Modifier.weight(1f), color = colors.ink)
                                    Text(stringResource(Res.string.stats_quest_progress, count.toFa(), goal.toFa()), color = colors.brand)
                                }
                            }
                        }
                        VajehbanSecondaryButton(stringResource(Res.string.stats_quests), { onOpen(StatsTab.QUESTS) }, Modifier.fillMaxWidth())
                    }
                    StatsTab.CALENDAR -> {
                        val selected = state.history.takeLast(28).find { it.date == state.selectedDay } ?: state.history.lastOrNull()
                        VajehbanCard {
                            Text(stringResource(Res.string.stats_recent), color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(10.dp))
                            state.history.takeLast(28).chunked(7).forEach { week ->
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
            if (section == StatsTab.SKILLS) {
                VajehbanPrimaryButton(stringResource(Res.string.s52_talk), { onPractice("shadow") },
                    Modifier.fillMaxWidth().padding(18.dp))
            }
        }
    }
}

@Composable
private fun ActivitySummary(state: StatsDashboardState, send: (StatsIntent) -> Unit) {
    val c = VajehbanTheme.colors
    val period = state.period
    val rows = activityRange(state.history, period)
    val bars = activityBars(state.history, period)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ActivityPeriod.entries.forEach { item ->
            val selected = period == item
            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                .background(if (selected) c.primary else c.secondary)
                .selectable(selected, role = Role.Tab) { send(StatsIntent.Period(item)) }
                .heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(when (item) {
                    ActivityPeriod.Week -> Res.string.s52_week
                    ActivityPeriod.Month -> Res.string.s52_month
                    ActivityPeriod.Year -> Res.string.s52_year
                }), color = if (selected) c.inverse else c.ink, fontWeight = FontWeight.Bold)
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(when (period) {
            ActivityPeriod.Week -> Res.string.stats_week
            ActivityPeriod.Month -> Res.string.s52_30
            ActivityPeriod.Year -> Res.string.s52_12
        }), color = c.ink, fontWeight = FontWeight.Bold)
        Text(stringResource(Res.string.s52_points, bars.sumOf { it.points }.toFa()), color = c.brand)
    }
    val max = (bars.maxOfOrNull { it.points } ?: 0L).coerceAtLeast(1L)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).heightIn(min = 145.dp), verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        bars.forEachIndexed { i, bar ->
            Column(Modifier.widthIn(min = if (period == ActivityPeriod.Year) 30.dp else 44.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(bar.points.toFa(), fontSize = 11.sp, color = c.ink)
                Box(Modifier.width(if (period == ActivityPeriod.Year) 20.dp else 26.dp).height((bar.points.coerceAtLeast(0) * 96f / max).coerceAtLeast(2f).dp)
                    .background(if (i == bars.lastIndex) c.primary else c.brand.copy(alpha = 0.45f), RoundedCornerShape(7.dp)))
                Text((if (period == ActivityPeriod.Year) bar.to.substring(5, 7) else bar.to.takeLast(2)).toFa(),
                    fontSize = 12.sp, color = c.muted)
            }
        }
    }
    val reviews = rows.sumOf { it.reviewCount.toLong() }
    val correct = rows.sumOf { it.correctCount.toLong() }
    listOf(
        Triple(Res.string.s52_chain, stringResource(Res.string.home_streak_days, state.streak.current.toFa()), c.lavender),
        Triple(Res.string.s52_cards, state.totalWords.toFa(), c.mint),
        Triple(Res.string.stats_rate, if (reviews == 0L) stringResource(Res.string.stats_none) else (100L * correct / reviews).toFa() + "٪", c.amber),
        Triple(Res.string.s52_balance, state.gamification.coins.toFa(), c.rose),
    ).chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { (label, value, tint) ->
                Column(Modifier.weight(1f).background(tint, RoundedCornerShape(18.dp)).padding(14.dp)) {
                    Text(value, color = c.ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(label), color = c.muted, fontSize = 14.sp)
                }
            }
        }
    }
    Text(stringResource(Res.string.stats_summary, bars.sumOf { it.points }.toFa(), reviews.toFa(), correct.toFa()), color = c.muted)
}
