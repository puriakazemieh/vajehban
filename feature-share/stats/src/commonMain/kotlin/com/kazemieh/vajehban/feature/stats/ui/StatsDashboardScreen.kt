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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import com.kazemieh.vajehban.preferences.BagTask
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
    StatsTab.CHALLENGE -> Res.string.z125_title
}

@Composable
fun StatsDashboardScreen(
    section: StatsTab,
    onOpen: (StatsTab) -> Unit,
    draftId: Long?,
    onReadDraft: (Long) -> Unit,
    onPractice: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onShowToast: (String) -> Unit,
    weeklyReportEnabled: Boolean = false,
    onWeeklyReport: ((Boolean) -> Unit)? = null,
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
        if (section == StatsTab.COMMUNITY && draftId != null) {
            val post = state.communityPosts.firstOrNull { it.id == draftId }
            Column(Modifier.fillMaxSize()) {
                DetailHeading(stringResource(Res.string.peer_title), onBack = { viewModel.onIntent(StatsIntent.Close) })
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (post == null) {
                        Text(stringResource(Res.string.peer_expired), color = colors.muted)
                    } else {
                        Text(stringResource(Res.string.peer_original), color = colors.ink, fontWeight = FontWeight.Bold)
                        VajehbanCard(Modifier.fillMaxWidth()) {
                            BidiText(post.originalDe, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 18.sp)
                        }
                        if (post.correctedDe != post.originalDe) {
                            Text(stringResource(Res.string.peer_proposal), color = colors.ink, fontWeight = FontWeight.Bold)
                            VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.mint) {
                                BidiText(post.correctedDe, Modifier.fillMaxWidth(), color = colors.successText,
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (post.noteFa.isNotBlank()) {
                            Text(stringResource(Res.string.peer_reason), color = colors.ink, fontWeight = FontWeight.Bold)
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Text(post.noteFa, color = colors.ink, fontSize = 15.sp, lineHeight = 25.sp)
                            }
                        }
                        Text(stringResource(Res.string.stats_local), color = colors.muted)
                    }
                }
            }
            return@Box
        }
        Column(modifier = Modifier.fillMaxSize()) {
            DetailHeading(title = stringResource(section.title()), onBack = { viewModel.onIntent(StatsIntent.Close) })
            LaunchedEffect(section) { viewModel.onIntent(StatsIntent.SelectTab(section)) }
            val sectionScroll = androidx.compose.runtime.key(section) { rememberScrollState() }
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(sectionScroll).padding(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(if (section == StatsTab.SKILLS) 10.dp else 14.dp),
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
                        Text(stringResource(label), color = colors.ink, modifier = Modifier.semantics {
                            liveRegion = if (result == WalletResult.Unavailable) LiveRegionMode.Assertive else LiveRegionMode.Polite
                        })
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
                        SceneImage(Res.drawable.vb_scene_01, 164.dp)
                        val assessed = state.skills.updatedAt > 0 &&
                            state.skills.copy(updatedAt = 0L) != com.kazemieh.vajehban.common.model.SkillProfile()
                        if (!assessed && state.bagResult.isEmpty() && state.placementReading == null) {
                            Text(stringResource(Res.string.stats_no_skill), color = colors.muted)
                        }
                        if (!assessed && state.bagResult.isNotEmpty()) {
                            Text(stringResource(Res.string.bag_result_label), color = colors.muted)
                        }
                        listOf(
                            Triple(Res.string.s52_vocab, state.skills.vocab, "wordday"),
                            Triple(Res.string.s52_read, state.skills.reading, "cloze"),
                            Triple(Res.string.s52_listen, state.skills.listening, "listeningCard"),
                            Triple(Res.string.s52_write, state.skills.writing, "sentenceBuild"),
                            Triple(Res.string.s52_speak, state.skills.speaking, "shadow"),
                            Triple(Res.string.s52_grammar, state.skills.grammar, "cases"),
                        ).forEach { (name, score, drill) ->
                            val task = when (name) {
                                Res.string.s52_vocab -> BagTask.TRANSLATION
                                Res.string.s52_listen -> BagTask.LISTENING
                                Res.string.s52_write -> BagTask.SPELLING
                                Res.string.s52_grammar -> BagTask.GENDER
                                else -> null
                            }
                            val result = task?.let { state.bagResult[it] }?.takeUnless { assessed }
                            val reading = state.placementReading.takeIf { name == Res.string.s52_read }
                            val label = when (task) {
                                BagTask.TRANSLATION -> Res.string.bag_translate
                                BagTask.SPELLING -> Res.string.quick_dictation
                                BagTask.LISTENING -> Res.string.quick_listen
                                BagTask.GENDER -> Res.string.quick_gender
                                null -> null
                            }
                            VajehbanCard(Modifier.fillMaxWidth(), radius = 20.dp, borderColor = colors.surface,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(13.dp), onClick = { onPractice(drill) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(name), Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text(when {
                                        reading != null -> stringResource(Res.string.stats_placement_reading,
                                            reading.correct.toFa(), reading.total.toFa())
                                        result != null && label != null -> stringResource(Res.string.bag_accuracy,
                                            stringResource(label), result.correct.toFa(), result.total.toFa())
                                        assessed -> score.coerceIn(0, 100).toFa() + "٪"
                                        else -> stringResource(Res.string.s52_train)
                                    },
                                        color = colors.brand, fontSize = 13.sp)
                                }
                                if (assessed || result != null || reading != null) {
                                    Spacer(Modifier.height(10.dp))
                                    val answers = reading ?: result
                                    ExamProgressBar(if (answers != null) answers.correct.toFloat() / answers.total
                                        else score.coerceIn(0, 100) / 100f)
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
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                Triple(Res.string.s52_chain, state.streak.current, 7),
                                Triple(Res.string.s52_cards, state.totalWords, 100),
                            ).forEachIndexed { index, (label, current, target) ->
                                val reached = current >= target
                                val tint = if (index == 0) colors.lavender else colors.mint
                                val ink = if (index == 0) colors.brand else colors.success
                                Column(Modifier.weight(1f).background(tint, RoundedCornerShape(18.dp)).padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(if (reached) VajehbanIcons.Medal else VajehbanIcons.Lock, null, tint = ink)
                                    Text(stringResource(label), color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text(stringResource(Res.string.stats_quest_progress, current.toFa(), target.toFa()), color = ink)
                                }
                            }
                        }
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
                        val months = androidx.compose.runtime.remember(state.history) {
                            state.history.map { it to calendarCell(kotlinx.datetime.LocalDate.parse(it.date)) }
                                .groupBy { (_, cell) -> cell.year to cell.month }.values.toList()
                        }
                        if (months.isNotEmpty()) {
                            val current = months.indexOfFirst { month -> month.any { it.first.date == state.selectedDay } }
                                .takeIf { it >= 0 } ?: months.lastIndex
                            val month = months[current]
                            val (day, cell) = month.firstOrNull { it.first.date == state.selectedDay } ?: month.last()
                            val name = if (cell.year in 1210..1634) {
                                stringResource(Res.string.z121_months).split(" ")[cell.month - 1]
                            } else cell.month.toFa()
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.TextButton({
                                    viewModel.onIntent(StatsIntent.Day(months[current - 1].last().first.date))
                                }, enabled = current > 0) { Text(stringResource(Res.string.rv_previous)) }
                                Text("$name ${cell.year.toFa()}", Modifier.weight(1f), color = colors.ink,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontWeight = FontWeight.Bold)
                                androidx.compose.material3.TextButton({
                                    viewModel.onIntent(StatsIntent.Day(months[current + 1].first().first.date))
                                }, enabled = current < months.lastIndex) { Text(stringResource(Res.string.rv_next)) }
                            }
                            Row(Modifier.fillMaxWidth()) {
                                stringResource(Res.string.z121_days).split(" ").forEach { label ->
                                    Text(label, Modifier.weight(1f), color = colors.muted,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                }
                            }
                            val grid = androidx.compose.runtime.remember(month) {
                                calendarMonth(kotlinx.datetime.LocalDate.parse(month.first().first.date))
                            }
                            val records = androidx.compose.runtime.remember(month) { month.associateBy { it.second.day } }
                            repeat((grid.offset + grid.dayCount + 6) / 7) { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    repeat(7) { col ->
                                        val number = row * 7 + col - grid.offset + 1
                                        val pair = records[number]
                                        if (number !in 1..grid.dayCount) Spacer(Modifier.weight(1f))
                                        else if (pair == null) {
                                            Box(Modifier.weight(1f).height(44.dp)
                                                .background(colors.secondary, RoundedCornerShape(12.dp))
                                                .semantics { disabled() }, contentAlignment = Alignment.Center) {
                                                Text(number.toFa(), color = colors.muted)
                                            }
                                        } else {
                                            val record = pair.first
                                            val active = record.xp > 0 || record.reviewCount > 0 || record.readingWords > 0 || record.listeningSec > 0
                                            val shape = RoundedCornerShape(12.dp)
                                            val activity = stringResource(if (active) Res.string.stats_day_active else Res.string.stats_day_inactive)
                                            val dayLabel = stringResource(Res.string.stats_day_accessible, pair.second.day.toFa(), name, cell.year.toFa(), activity)
                                            Box(Modifier.weight(1f).height(44.dp).clip(shape)
                                                .background(if (active) colors.primary else colors.lavender)
                                                .then(if (record == day) Modifier.border(2.dp, colors.ink, shape) else Modifier)
                                                .semantics { contentDescription = dayLabel }
                                                .selectable(record == day, role = Role.RadioButton) {
                                                    viewModel.onIntent(StatsIntent.Day(record.date))
                                                },
                                                contentAlignment = Alignment.Center) {
                                                Text(pair.second.day.toFa(), color = if (active) colors.inverse else colors.ink)
                                            }
                                        }
                                    }
                                }
                            }
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Text(stringResource(Res.string.stats_day_info, "${cell.day.toFa()} $name", day.xp.toFa(), day.reviewCount.toFa()), color = colors.ink)
                            }
                        }
                        VajehbanSecondaryButton(stringResource(Res.string.stats_report), { onOpen(StatsTab.WEEK) }, Modifier.fillMaxWidth())
                    }
                    StatsTab.WEEK -> {
                        SceneImage(Res.drawable.vb_scene_08, 154.dp)
                        if (onWeeklyReport != null) {
                            val weeklyReportLabel = stringResource(Res.string.stats_weekly_notification)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(Res.string.stats_weekly_notification), Modifier.weight(1f), color = colors.ink)
                                androidx.compose.material3.Switch(weeklyReportEnabled, onCheckedChange = onWeeklyReport,
                                    modifier = Modifier.semantics { contentDescription = weeklyReportLabel })
                            }
                        }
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
                        val needsReview = reviews == 0 || correct.toLong() * 5 < reviews.toLong() * 4
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                            Text(stringResource(if (needsReview) Res.string.z121_repeat else Res.string.z121_sentence), color = colors.ink)
                        }
                        VajehbanPrimaryButton(stringResource(Res.string.z121_start),
                            { onPractice(if (needsReview) "listeningCard" else "sentenceBuild") }, Modifier.fillMaxWidth())
                    }
                    StatsTab.QUESTS -> {
                        SceneImage(Res.drawable.vb_scene_08, 173.dp)
                        val today = state.history.lastOrNull()
                        listOf(WalletItem.DailyReviews, WalletItem.DailyXp, WalletItem.DailyRun, WalletItem.DailyLessons).forEach { item ->
                            val offer = WalletUseCase.offer(item, today?.date.orEmpty())
                            val (title, current) = when (item) {
                                WalletItem.DailyRun -> Res.string.stats_today_run to state.bestRun
                                WalletItem.DailyLessons -> Res.string.stats_today_lessons to state.dailyLessons
                                WalletItem.DailyXp -> Res.string.stats_today_xp to (today?.xp ?: 0)
                                else -> Res.string.stats_today_reviews to (today?.reviewCount ?: 0)
                            }
                            val taken = item in state.claimed
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Text(stringResource(title),
                                    color = colors.ink, fontWeight = FontWeight.Bold)
                                Text(stringResource(Res.string.stats_quest_progress, current.toFa(), offer.target.toFa()), color = if (taken) colors.successText else colors.muted)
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
                            Text(wallet.coins.toFa(), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = colors.inverse, fontSize = 36.sp, lineHeight = 50.sp,
                                fontWeight = FontWeight.ExtraBold, modifier = Modifier.fillMaxWidth())
                            Text(stringResource(Res.string.shop_available), Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = colors.inverse)
                        }
                        listOf(WalletItem.Freeze, WalletItem.Refill).forEach { item ->
                            val price = -WalletUseCase.offer(item, "").coins
                            val freeze = item == WalletItem.Freeze
                            val selected = state.shopItem == item
                            val shape = RoundedCornerShape(18.dp)
                            Row(
                                Modifier.fillMaxWidth().clip(shape).background(colors.surface)
                                    .then(if (selected) Modifier.border(1.dp, colors.brand, shape) else Modifier)
                                    .selectable(selected, enabled = !state.processing, role = Role.RadioButton) {
                                        viewModel.onIntent(StatsIntent.SelectOffer(item))
                                    }.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(if (freeze) VajehbanIcons.StreakFreeze else VajehbanIcons.RefillHeart, null,
                                    Modifier.size(44.dp).background(if (freeze) colors.lavender else colors.rose,
                                        RoundedCornerShape(14.dp)).padding(10.dp),
                                    tint = if (freeze) colors.brand else colors.pink)
                                Column(Modifier.weight(1f)) {
                                    Text(if (freeze) stringResource(Res.string.stats_freeze_count, state.streak.freezeCount.toFa())
                                        else stringResource(Res.string.stats_refill, wallet.hearts.toFa(), wallet.maxHearts.toFa()),
                                        color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text(stringResource(Res.string.stats_coins, price.toFa()), color = colors.muted)
                                }
                                Icon(if (selected) VajehbanIcons.Checked else VajehbanIcons.Next, null, tint = colors.brand)
                            }
                        }
                    }
                    StatsTab.CHALLENGE -> {
                        val edit = state.editing
                        val draft = state.challenge
                        val send = viewModel::onIntent
                        if (edit == null) {
                            SceneImage(Res.drawable.vb_scene_08, 181.dp)
                            Text(stringResource(Res.string.z125_offline), color = colors.muted)
                            if (draft != null) {
                                val count = state.history.takeLast(draft.days).sumOf { it.reviewCount }
                                VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                                    Text(draft.name, color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text(stringResource(Res.string.z125_compare, draft.days.toFa(), count.toFa(), draft.goal.toFa()), color = colors.ink)
                                    ExamProgressBar((count.toFloat() / draft.goal.toInt()).coerceIn(0f, 1f))
                                }
                            }
                            VajehbanPrimaryButton(stringResource(if (draft == null) Res.string.z125_make else Res.string.v44_edit),
                                { send(StatsIntent.Challenge(draft ?: ChallengeDraft())) }, Modifier.fillMaxWidth())
                        } else {
                            Text(stringResource(Res.string.z125_make), color = colors.ink, fontWeight = FontWeight.Bold)
                            VajehbanTextField(edit.name, { send(StatsIntent.Challenge(edit.copy(name = it))) }, stringResource(Res.string.z125_name))
                            VajehbanTextField(edit.goal.toFa(), { value ->
                                val digits = value.mapNotNull { it.digitToIntOrNull() }.take(4).joinToString("")
                                send(StatsIntent.Challenge(edit.copy(goal = digits)))
                            }, stringResource(Res.string.z125_goal))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3, 7, 14).forEach { days ->
                                    androidx.compose.material3.FilterChip(edit.days == days,
                                        { send(StatsIntent.Challenge(edit.copy(days = days))) },
                                        label = { Text(stringResource(Res.string.rv_days, days.toFa())) })
                                }
                            }
                            Text(stringResource(Res.string.z125_offline), color = colors.muted)
                            VajehbanPrimaryButton(stringResource(Res.string.stats_draft), { send(StatsIntent.SaveChallenge) },
                                Modifier.fillMaxWidth(), enabled = edit.valid)
                            VajehbanSecondaryButton(stringResource(Res.string.ai_cancel),
                                { send(StatsIntent.Challenge(null)) }, Modifier.fillMaxWidth())
                        }
                    }
                    StatsTab.COMMUNITY -> {
                        Text(stringResource(Res.string.stats_local), color = colors.muted)
                        VajehbanCard {
                            Text(stringResource(Res.string.stats_community), color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(
                                value = state.newPostInput,
                                onValueChange = { viewModel.onIntent(StatsIntent.NewPostChanged(it)) },
                                placeholder = stringResource(Res.string.z121_local),
                                singleLine = false, inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                            )
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(state.correction, { viewModel.onIntent(StatsIntent.Correction(it)) },
                                stringResource(Res.string.z125_fix), inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr, singleLine = false)
                            VajehbanTextField(state.explanation, { viewModel.onIntent(StatsIntent.Explain(it)) },
                                stringResource(Res.string.z125_reason), singleLine = false)
                            VajehbanPrimaryButton(stringResource(Res.string.stats_draft), { viewModel.onIntent(StatsIntent.SubmitCommunityPost) }, enabled = state.newPostInput.isNotBlank(), modifier = Modifier.fillMaxWidth())
                        }
                        if (state.communityPosts.isNotEmpty()) VajehbanTextField(state.postQuery,
                            { viewModel.onIntent(StatsIntent.Search(it)) }, stringResource(Res.string.z125_find), search = true)
                        val query = state.postQuery.trim()
                        val matches = state.communityPosts.filter {
                            it.originalDe.contains(query, true) || it.correctedDe.contains(query, true) || it.noteFa.contains(query)
                        }
                        if (matches.isEmpty() && query.isNotEmpty()) {
                            Text(stringResource(Res.string.dict_empty, query), color = colors.muted)
                        }
                        matches.forEach { post ->
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { onReadDraft(post.id) }) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(Res.string.z134_me), color = colors.brand,
                                        fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterVertically))
                                    androidx.compose.material3.TextButton({ viewModel.onIntent(StatsIntent.LikePost(post.id)) }) {
                                        Text(stringResource(if (post.liked) Res.string.z134_unlike else Res.string.z134_like))
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                BidiText(post.originalDe, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 16.sp)
                                if (post.correctedDe != post.originalDe) BidiText(post.correctedDe, color = colors.successText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(Modifier.height(4.dp))
                                if (post.noteFa.isNotBlank()) Text(post.noteFa, color = colors.textSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            if (section == StatsTab.SHOP) {
                val item = state.shopItem
                val price = -WalletUseCase.offer(item, "").coins
                val wallet = state.gamification
                val full = item == WalletItem.Refill && wallet.hearts >= wallet.maxHearts
                val title = stringResource(if (item == WalletItem.Freeze) Res.string.stats_freeze else Res.string.shop_refill)
                VajehbanPrimaryButton(
                    when {
                        full -> stringResource(Res.string.stats_full)
                        wallet.coins < price -> stringResource(Res.string.stats_no_coin)
                        else -> stringResource(Res.string.shop_buy, title, price.toFa())
                    },
                    { viewModel.onIntent(StatsIntent.Wallet(item)) }, Modifier.fillMaxWidth().padding(18.dp),
                    enabled = !state.processing && !full && wallet.coins >= price,
                )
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
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        ActivityPeriod.entries.forEach { item ->
            val selected = period == item
            Box(Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                .background(if (selected) c.primary else c.secondary)
                .selectable(selected, role = Role.Tab) { send(StatsIntent.Period(item)) }
                .heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(when (item) {
                    ActivityPeriod.Week -> Res.string.s52_week
                    ActivityPeriod.Month -> Res.string.s52_month
                    ActivityPeriod.Year -> Res.string.s52_year
                }), color = if (selected) c.inverse else c.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(when (period) {
            ActivityPeriod.Week -> Res.string.stats_week
            ActivityPeriod.Month -> Res.string.s52_30
            ActivityPeriod.Year -> Res.string.s52_12
        }), Modifier.weight(1f), color = c.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(stringResource(Res.string.s52_points, bars.sumOf { it.points }.toFa()), color = c.brand, fontSize = 13.sp)
    }
    val max = (bars.maxOfOrNull { it.points } ?: 0L).coerceAtLeast(1L)
    Box(Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(20.dp)).padding(16.dp)) {
        val scroll = androidx.compose.runtime.key(period) { rememberScrollState(Int.MAX_VALUE) }
        Row(Modifier.fillMaxWidth().horizontalScroll(scroll).heightIn(min = 155.dp), verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)) {
            val weekdays = stringResource(Res.string.settings_week).split('،')
            bars.forEachIndexed { i, bar ->
                val weekday = weekdays[calendarCell(kotlinx.datetime.LocalDate.parse(bar.to)).offset]
                val points = stringResource(Res.string.s52_points, bar.points.toFa())
                val description = listOf(weekday, bar.from.toFa(), bar.to.toFa(), points).distinct().joinToString(" · ")
                Column(Modifier.clearAndSetSemantics { contentDescription = description }.widthIn(min = 37.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(bar.points.toFa(), fontSize = 13.sp, color = c.ink)
                    Box(Modifier.width(23.dp).height((bar.points.coerceAtLeast(0) * 108f / max).coerceAtLeast(2f).dp)
                        .background(if (i == bars.lastIndex) c.primary else c.brand.copy(alpha = 0.45f), RoundedCornerShape(7.dp)))
                    Text(when (period) {
                        ActivityPeriod.Week -> weekday.take(1)
                        ActivityPeriod.Month -> bar.to.takeLast(2).toFa()
                        ActivityPeriod.Year -> bar.to.substring(5, 7).toFa()
                    },
                        fontSize = 13.sp, color = c.muted)
                }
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
                Column(Modifier.weight(1f).background(tint, RoundedCornerShape(20.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(value, color = c.ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(label), color = c.muted, fontSize = 14.sp)
                }
            }
        }
    }
    Text(stringResource(Res.string.stats_summary, bars.sumOf { it.points }.toFa(), reviews.toFa(), correct.toFa()), color = c.muted)
}
