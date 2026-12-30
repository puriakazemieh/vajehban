package com.kazemieh.vajehban.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.components.EmptyStateDashed
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.home_all_practices
import com.kazemieh.vajehban.designsystem.generated.resources.home_badges
import com.kazemieh.vajehban.designsystem.generated.resources.home_continue_learning
import com.kazemieh.vajehban.designsystem.generated.resources.home_continue_lesson
import com.kazemieh.vajehban.designsystem.generated.resources.home_daily_goal
import com.kazemieh.vajehban.designsystem.generated.resources.home_leitner_title
import com.kazemieh.vajehban.designsystem.generated.resources.home_logout
import com.kazemieh.vajehban.designsystem.generated.resources.home_my_courses
import com.kazemieh.vajehban.designsystem.generated.resources.home_quick_practice
import com.kazemieh.vajehban.designsystem.generated.resources.home_review_leitner
import com.kazemieh.vajehban.designsystem.generated.resources.home_settings_account
import com.kazemieh.vajehban.designsystem.generated.resources.home_weekly_league
import com.kazemieh.vajehban.designsystem.generated.resources.home_weekly_progress
import com.kazemieh.vajehban.designsystem.generated.resources.home_wordbag_title
import com.kazemieh.vajehban.designsystem.generated.resources.stat_accuracy
import com.kazemieh.vajehban.designsystem.generated.resources.stat_coins
import com.kazemieh.vajehban.designsystem.generated.resources.stat_streak
import com.kazemieh.vajehban.designsystem.generated.resources.stat_words
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    lessonTitle: String?,
    onSpeak: (String) -> Unit,
    onOpenExplore: () -> Unit,
    onOpenLeitner: () -> Unit,
    onOpenWordBag: () -> Unit,
    onStartReview: () -> Unit,
    onOpenLessons: () -> Unit,
    onOpenPracticeHub: () -> Unit,
    onOpenDrill: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    val spacing = VajehbanTheme.spacing

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToExplore -> onOpenExplore()
                HomeEffect.NavigateToLeitner -> onOpenLeitner()
                HomeEffect.NavigateToWordBag -> onOpenWordBag()
                HomeEffect.NavigateToReview -> onStartReview()
                HomeEffect.NavigateToLessons -> onOpenLessons()
                HomeEffect.NavigateToPracticeHub -> onOpenPracticeHub()
                is HomeEffect.Speak -> onSpeak(effect.text)
                is HomeEffect.NavigateToDrill -> onOpenDrill(effect.id)
                HomeEffect.NavigateToSettings -> onOpenSettings()
                HomeEffect.NavigateToStats -> onOpenStats()
                is HomeEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.pagePadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Identity header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(Res.string.home_greeting, state.userName),
                    modifier = Modifier.weight(1f),
                    color = colors.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(Res.string.home_streak_days, state.streak.toFa()), color = colors.onAmber, fontSize = 13.sp)
                    if (state.heartsEnabled) Text(stringResource(Res.string.home_hearts, state.hearts.toFa()), color = colors.error, fontSize = 12.sp)
                }
                androidx.compose.material3.IconButton(onClick = { viewModel.onIntent(HomeIntent.OpenExplore) }) {
                    Icon(VajehbanIcons.Compass, stringResource(Res.string.home_explore), tint = colors.brand)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.card)
                        .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                        .clickable { viewModel.onIntent(HomeIntent.OpenSettings) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = VajehbanIcons.Settings,
                        contentDescription = stringResource(Res.string.settings_title),
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(Modifier.fillMaxWidth().clickable { viewModel.onIntent(HomeIntent.OpenStats) }, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(Res.string.home_daily_goal), color = colors.ink, fontWeight = FontWeight.Bold)
                    Text(stringResource(Res.string.home_points, state.dailyXp.toFa(), state.dailyGoal.toFa()), color = colors.muted)
                }
                ExamProgressBar(state.dailyProgress)
                VajehbanCard(contentPadding = PaddingValues(10.dp), borderColor = colors.surface) {
                    SceneImage(Res.drawable.vb_scene_01, 148.dp)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(lessonTitle ?: stringResource(Res.string.home_continue_learning), color = colors.ink, fontWeight = FontWeight.ExtraBold)
                            BidiText(state.userLevel, color = colors.muted, fontSize = 13.sp)
                        }
                        VajehbanPrimaryButton(
                            text = stringResource(Res.string.home_continue_lesson),
                            onClick = { viewModel.onIntent(HomeIntent.OpenCurrentLesson) },
                        )
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.home_words), Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text(
                    stringResource(Res.string.home_review_leitner), color = colors.brand,
                    modifier = Modifier.clickable { viewModel.onIntent(HomeIntent.StartReviewFromHome) }.padding(vertical = 12.dp),
                )
            }

            // Leitner & WordBag 2-column Entry Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gridGap),
            ) {
                VajehbanCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    backgroundColor = colors.lavender,
                    borderColor = colors.lavender,
                    onClick = { viewModel.onIntent(HomeIntent.OpenLeitner) },
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.brandTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(VajehbanIcons.Cards, null, tint = colors.brand)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.home_leitner_title),
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = stringResource(Res.string.home_ready, state.dueToday.toFa()),
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                    )
                }
                VajehbanCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    backgroundColor = colors.mint,
                    borderColor = colors.mint,
                    onClick = { viewModel.onIntent(HomeIntent.OpenWordBag) },
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.successTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(VajehbanIcons.Bag, null, tint = colors.success)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.home_wordbag_title),
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = stringResource(Res.string.home_bag_count, state.bagWordCount.toFa()),
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                    )
                }
            }

            // Quick Practice Row
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.home_quick_practice),
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = stringResource(Res.string.home_all_practices),
                        color = colors.brand,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { viewModel.onIntent(HomeIntent.OpenPracticeHub) },
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    listOf(
                        Triple("listenArrange", Res.string.quick_listen, VajehbanIcons.Speaker),
                        Triple("memory", Res.string.quick_memory, VajehbanIcons.Cards),
                        Triple("dictation", Res.string.quick_dictation, VajehbanIcons.Pencil),
                        Triple("gender", Res.string.quick_gender, VajehbanIcons.TabDictionary),
                        Triple("cloze", Res.string.quick_cloze, VajehbanIcons.TabLessons),
                        Triple("speed", Res.string.quick_speed, VajehbanIcons.Bolt),
                        Triple("prep", Res.string.quick_prep, VajehbanIcons.TabLibrary),
                        Triple("mistakes", Res.string.quick_mistakes, VajehbanIcons.Check),
                    ).forEach { (id, label, icon) ->
                        Row(
                            Modifier.width(112.dp).clip(RoundedCornerShape(16.dp))
                                .background(colors.surface)
                                .clickable { viewModel.onIntent(HomeIntent.OpenQuickPractice(id)) }
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(icon, null, Modifier.size(19.dp), tint = colors.brand)
                            Text(stringResource(label), color = colors.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            state.dailyWord?.let { word ->
                VajehbanCard(
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    onClick = { viewModel.onIntent(HomeIntent.OpenQuickPractice("wordday")) },
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(Res.string.daily_word), color = colors.muted, fontSize = 12.sp)
                        Text(word.fa, Modifier.weight(1f), color = colors.ink, fontSize = 14.sp)
                        BidiText(listOfNotNull(word.article, word.de).joinToString(" "), Modifier.weight(1.2f),
                            color = colors.ink, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Left)
                        androidx.compose.material3.IconButton(onClick = { viewModel.onIntent(HomeIntent.SpeakWord) }) {
                            Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak), tint = colors.brand)
                        }
                    }
                }
            }

            VajehbanSecondaryButton(
                text = stringResource(Res.string.home_stats_link, state.streakFreezeCount.toFa()),
                onClick = { viewModel.onIntent(HomeIntent.OpenStats) },
                modifier = Modifier.fillMaxWidth(),
            )
            // 2x2 Stats Grid
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gridGap)) {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.gridGap)) {
                    StatTile(state.streak.toFa(), stringResource(Res.string.stat_streak), Modifier.weight(1f))
                    StatTile(state.totalWords.toFa(), stringResource(Res.string.stat_words), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.gridGap)) {
                    StatTile(state.coins.toFa(), stringResource(Res.string.stat_coins), Modifier.weight(1f))
                    StatTile("${state.accuracyPercent.toFa()}٪", stringResource(Res.string.stat_accuracy), Modifier.weight(1f))
                }
            }

            // Weekly Progress Chart
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(Res.string.home_weekly_progress),
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                VajehbanCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        state.weeklyBars.forEach { bar ->
                            Column(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(bar.heightFraction * 0.7f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (bar.isToday) colors.textFaint else colors.brand),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(bar.label, color = colors.textSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(Res.string.home_week_total, state.weeklyXp.toFa()),
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
            }

            // My Courses
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(Res.string.home_my_courses),
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                EmptyStateDashed(
                    message = stringResource(Res.string.home_browse_courses),
                )
            }

            // League
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(Res.string.home_weekly_league),
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                VajehbanCard(contentPadding = PaddingValues(0.dp)) {
                    if (state.leaderboard.isEmpty()) Text(stringResource(Res.string.stats_league_offline), color = colors.muted)
                    state.leaderboard.forEachIndexed { idx, row ->
                        if (idx > 0) HorizontalDivider(color = colors.divider)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (row.isMe) colors.brandTint else Color.Transparent)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = row.rank.toFa(),
                                color = if (row.isMe) colors.brand else colors.textMuted,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                modifier = Modifier.width(24.dp),
                            )
                            Text(
                                text = row.name,
                                color = colors.textPrimary,
                                fontWeight = if (row.isMe) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f),
                            )
                            BidiText(
                                text = "${row.xp.toFa()} XP",
                                color = if (row.isMe) colors.brand else colors.textSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            // Badges
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(Res.string.home_badges),
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                state.badges.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { badge ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (badge.unlocked) colors.amberTint else colors.surfaceNeutral)
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = badge.title,
                                    color = if (badge.unlocked) colors.textPrimary else colors.textSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = badge.desc,
                                    color = if (badge.unlocked) colors.textSecondary else colors.textMuted,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
            }

            // Account menu
            VajehbanCard(contentPadding = PaddingValues(0.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onIntent(HomeIntent.OpenSettings) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(Res.string.home_settings_account), color = colors.textPrimary, fontSize = 14.sp)
                    Text("‹", color = colors.textFaint, fontSize = 16.sp)
                }
                HorizontalDivider(color = colors.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onIntent(HomeIntent.Logout) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(Res.string.home_logout), color = colors.error, fontSize = 14.sp)
                    Text("‹", color = colors.textFaint, fontSize = 16.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = VajehbanTheme.colors
    VajehbanCard(
        modifier = modifier,
        radius = VajehbanTheme.spacing.statRadius,
        contentPadding = PaddingValues(12.dp),
    ) {
        Text(value, color = colors.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = colors.textSecondary, fontSize = 11.sp)
    }
}
