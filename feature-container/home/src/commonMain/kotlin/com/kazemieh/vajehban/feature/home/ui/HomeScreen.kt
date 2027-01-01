package com.kazemieh.vajehban.feature.home.ui

import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import com.kazemieh.vajehban.designsystem.components.CategoryTile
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
import androidx.compose.foundation.layout.heightIn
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
    lessonLevel: String?,
    lessonNumber: Int?,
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
                .padding(start = spacing.pagePadding, end = spacing.pagePadding, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            androidx.compose.ui.layout.Layout(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    Text(
                        stringResource(Res.string.home_greeting, state.userName),
                        Modifier.semantics { heading() }, color = colors.ink, fontSize = 25.sp,
                        fontWeight = FontWeight(850), lineHeight = 35.sp,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(VajehbanIcons.Streak, null, Modifier.size(23.dp), tint = colors.orange)
                        Text(stringResource(Res.string.home_streak_days, state.streak.toFa()),
                            Modifier.padding(horizontal = 10.dp), color = colors.orange, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        androidx.compose.material3.IconButton({ viewModel.onIntent(HomeIntent.OpenExplore) }, Modifier.size(48.dp)) {
                            Icon(VajehbanIcons.Compass, stringResource(Res.string.home_explore), Modifier.size(23.dp), tint = colors.brand)
                        }
                        androidx.compose.material3.IconButton({ viewModel.onIntent(HomeIntent.OpenSettings) }, Modifier.size(48.dp)) {
                            Icon(VajehbanIcons.Adjust, stringResource(Res.string.settings_title), Modifier.size(23.dp), tint = colors.ink)
                        }
                    }
                },
            ) { (heading, controls), constraints ->
                val width = constraints.maxWidth
                val loose = constraints.copy(minWidth = 0, minHeight = 0)
                val actions = controls.measure(loose)
                val available = width - actions.width
                val stacked = width < 340.dp.roundToPx() || fontScale > 1.25f ||
                    available <= 0 || heading.minIntrinsicHeight(available) > 70.sp.roundToPx() + 1
                val title = heading.measure(loose.copy(maxWidth = if (stacked) width else available))
                val height = if (stacked) title.height + actions.height else maxOf(title.height, actions.height)
                layout(width, height) {
                    title.placeRelative(0, if (stacked) 0 else (height - title.height) / 2)
                    actions.placeRelative(width - actions.width, if (stacked) title.height else (height - actions.height) / 2)
                }
            }
            Column(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.stats_overview)) {
                        viewModel.onIntent(HomeIntent.OpenStats)
                    },
                verticalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterVertically),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(Res.string.home_daily_goal), color = colors.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(Res.string.home_points, state.dailyXp.toFa(), state.dailyGoal.toFa()),
                        Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        color = colors.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                ExamProgressBar(state.dailyProgress)
            }
            VajehbanCard(contentPadding = PaddingValues(10.dp), borderColor = colors.surface) {
                SceneImage(Res.drawable.vb_scene_01, 148.dp)
                Spacer(Modifier.height(10.dp))
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val stacked = maxWidth < 280.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.25f
                    val lessonInfo: @Composable (Modifier) -> Unit = { modifier ->
                        Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(lessonTitle ?: stringResource(Res.string.home_continue_learning),
                                color = colors.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                            if (lessonLevel != null && lessonNumber != null) {
                                Text(stringResource(Res.string.home_lesson_meta, lessonLevel, lessonNumber.toFa()),
                                    color = colors.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            } else BidiText(state.userLevel, color = colors.muted, fontSize = 13.sp)
                        }
                    }
                    val continueButton: @Composable (Modifier) -> Unit = { modifier ->
                        VajehbanPrimaryButton(
                            text = stringResource(Res.string.home_continue_lesson),
                            onClick = { viewModel.onIntent(HomeIntent.OpenCurrentLesson) },
                            modifier = modifier,
                        )
                    }
                    if (stacked) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            lessonInfo(Modifier.fillMaxWidth())
                            continueButton(Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            lessonInfo(Modifier.weight(192f))
                            continueButton(Modifier.weight(132f))
                        }
                    }
                }
            }
            HomeHeading(stringResource(Res.string.home_words), stringResource(Res.string.stats_overview)) {
                viewModel.onIntent(HomeIntent.OpenStats)
            }
            Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(spacing.gridGap)) {
                CategoryTile(Modifier.weight(1f), stringResource(Res.string.home_leitner_title),
                    stringResource(Res.string.home_ready, state.dueToday.toFa()), VajehbanIcons.Layers,
                    colors.lavender, colors.brand) { viewModel.onIntent(HomeIntent.OpenLeitner) }
                CategoryTile(Modifier.weight(1f), stringResource(Res.string.home_wordbag_title),
                    stringResource(Res.string.home_bag_count, state.bagWordCount.toFa()), VajehbanIcons.Backpack,
                    colors.mint, colors.success) { viewModel.onIntent(HomeIntent.OpenWordBag) }
            }
            HomeHeading(stringResource(Res.string.home_quick_practice), stringResource(Res.string.home_all_drills)) {
                viewModel.onIntent(HomeIntent.OpenPracticeHub)
            }
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                val itemWidth = ((maxWidth - 20.dp) / 3).coerceAtLeast(96.dp)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("listenArrange", Res.string.quick_listen, VajehbanIcons.Headphones),
                        Triple("pronun", Res.string.drill_pronounce, VajehbanIcons.Microphone),
                        Triple("dictation", Res.string.quick_dictation, VajehbanIcons.Pencil),
                        Triple("memory", Res.string.quick_memory, VajehbanIcons.Cards),
                        Triple("gender", Res.string.quick_gender, VajehbanIcons.TabDictionary),
                        Triple("cloze", Res.string.quick_cloze, VajehbanIcons.TabLessons),
                        Triple("speed", Res.string.quick_speed, VajehbanIcons.Bolt),
                        Triple("prep", Res.string.quick_prep, VajehbanIcons.TabLibrary),
                        Triple("mistakes", Res.string.quick_mistakes, VajehbanIcons.Check),
                    ).forEach { (id, label, icon) ->
                        Row(
                            Modifier.width(itemWidth).heightIn(min = 52.dp).clip(RoundedCornerShape(15.dp))
                                .background(colors.surface)
                                .clickable(role = Role.Button) { viewModel.onIntent(HomeIntent.OpenQuickPractice(id)) }
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(label), color = colors.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Icon(icon, null, Modifier.size(19.dp), tint = colors.brand)
                        }
                    }
                }
            }

            state.dailyWord?.let { word ->
                VajehbanCard(
                    radius = 16.dp, borderColor = colors.surface,
                    contentPadding = PaddingValues(start = 16.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                    onClick = { viewModel.onIntent(HomeIntent.OpenQuickPractice("wordday")) },
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(Res.string.home_daily_meaning, word.fa), Modifier.weight(1f),
                            color = colors.muted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        BidiText(listOfNotNull(word.article, word.de).joinToString(" "), Modifier.weight(1f),
                            color = colors.ink, fontSize = 17.sp, fontWeight = FontWeight(650),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Left)
                        androidx.compose.material3.IconButton(onClick = { viewModel.onIntent(HomeIntent.SpeakWord) }) {
                            Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak), Modifier.size(20.dp), tint = colors.brand)
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                VajehbanSecondaryButton(stringResource(Res.string.home_review_leitner),
                    { viewModel.onIntent(HomeIntent.StartReviewFromHome) }, Modifier.weight(1f))
                if (state.heartsEnabled) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(VajehbanIcons.Heart, stringResource(Res.string.home_hearts),
                            Modifier.size(18.dp), tint = colors.error)
                        Text(state.hearts.toFa(), color = colors.error, fontSize = 14.sp)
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

@Composable
private fun HomeHeading(title: String, action: String, onClick: () -> Unit) {
    val colors = VajehbanTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f).semantics { heading() }, color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(action, Modifier.clickable(role = Role.Button, onClick = onClick), color = colors.brand,
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
