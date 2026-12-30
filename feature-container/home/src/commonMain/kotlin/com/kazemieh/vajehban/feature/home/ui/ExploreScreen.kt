package com.kazemieh.vajehban.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ExploreScreen(
    onBack: () -> Unit,
    onOpen: (ExploreTarget) -> Unit,
    viewModel: ExploreViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    LaunchedEffect(viewModel) {
        viewModel.effect.collect {
            when (it) {
                ExploreEffect.Back -> onBack()
                is ExploreEffect.Navigate -> onOpen(it.target)
            }
        }
    }
    Box(Modifier.fillMaxSize().background(colors.canvas)) {
        Column(Modifier.fillMaxSize()) {
            DetailHeading(
                stringResource(Res.string.home_explore),
                onBack = { viewModel.onIntent(ExploreIntent.Back) },
            )
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VajehbanTextField(
                    state.query,
                    { viewModel.onIntent(ExploreIntent.Search(it)) },
                    stringResource(Res.string.explore_query), search = true, clearLabel = stringResource(Res.string.dict_clear),
                )
                val items = listOf(
                    Triple(ExploreTarget.Lessons, Res.string.e67_path, VajehbanIcons.Path),
                    Triple(ExploreTarget.Exams, Res.string.e67_exams, VajehbanIcons.TabCourses),
                    Triple(ExploreTarget.Coach, Res.string.explore_trainer, VajehbanIcons.Brain),
                    Triple(ExploreTarget.Situations, Res.string.e67_life, VajehbanIcons.TabLibrary),
                    Triple(ExploreTarget.Leitner, Res.string.e67_review, VajehbanIcons.Cards),
                    Triple(ExploreTarget.Media, Res.string.lib_media, VajehbanIcons.AudioLines),
                    Triple(ExploreTarget.League, Res.string.e67_league, VajehbanIcons.Medal),
                    Triple(ExploreTarget.Anki, Res.string.wid_anki, VajehbanIcons.Cards),
                    Triple(ExploreTarget.Access, Res.string.access_title, VajehbanIcons.Adjust),
                    Triple(ExploreTarget.Settings, Res.string.settings_title, VajehbanIcons.Settings),
                    Triple(ExploreTarget.Practice, Res.string.explore_practice, VajehbanIcons.Bolt),
                    Triple(ExploreTarget.Stats, Res.string.explore_stats, VajehbanIcons.Compass),
                    Triple(ExploreTarget.Library, Res.string.tab_library, VajehbanIcons.TabLibrary),
                    Triple(ExploreTarget.Notes, Res.string.explore_notes, VajehbanIcons.Pencil),
                    Triple(ExploreTarget.Quick, Res.string.wid_quick, VajehbanIcons.Add),
                    Triple(ExploreTarget.Widget, Res.string.wid_home, VajehbanIcons.TabHome),
                    Triple(ExploreTarget.Welcome, Res.string.wid_welcome, VajehbanIcons.Compass),
                ).map { (target, key, icon) ->
                    val detail = when (target) {
                        ExploreTarget.Lessons -> Res.string.e67_plan
                        ExploreTarget.Exams -> Res.string.e67_test
                        ExploreTarget.Coach -> Res.string.e67_coach
                        ExploreTarget.Situations -> Res.string.dr9_situations
                        ExploreTarget.Leitner -> Res.string.home_leitner_title
                        ExploreTarget.Media -> Res.string.e67_media
                        ExploreTarget.League -> Res.string.s52_league
                        ExploreTarget.Anki -> Res.string.e67_import
                        ExploreTarget.Access -> Res.string.e67_access
                        else -> null
                    }
                    Triple(target, stringResource(key) to (detail?.let { stringResource(it) } ?: ""), icon)
                }.filter { state.matches(it.second.first, it.second.second) }
                if (items.isEmpty()) Text(stringResource(Res.string.library_no_match), color = colors.muted)
                val columns = if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f) 1 else 2
                items.filterNot { state.query.isBlank() && it.first == ExploreTarget.Access }.chunked(columns).forEachIndexed { row, pair ->
                    if (row * columns == 8 && state.query.isBlank()) {
                        VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(ExploreIntent.Open(ExploreTarget.Access)) }) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Icon(VajehbanIcons.Adjust, null, tint = colors.brand)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(Res.string.e67_access), color = colors.ink, style = MaterialTheme.typography.titleMedium)
                                    Text(stringResource(Res.string.access_sample), color = colors.muted)
                                }
                                Icon(VajehbanIcons.Next, null, tint = colors.muted)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (target, labels, icon) ->
                            val tint = when (target) {
                                ExploreTarget.Lessons, ExploreTarget.Leitner -> colors.lavender
                                ExploreTarget.Library, ExploreTarget.Practice, ExploreTarget.Exams, ExploreTarget.Media -> colors.mint
                                ExploreTarget.Coach, ExploreTarget.Notes, ExploreTarget.League -> colors.amber
                                ExploreTarget.Stats, ExploreTarget.Settings, ExploreTarget.Situations, ExploreTarget.Anki -> colors.rose
                                ExploreTarget.Widget, ExploreTarget.Welcome -> colors.lavender
                                ExploreTarget.Quick, ExploreTarget.Access -> colors.mint
                            }
                            VajehbanCard(
                                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 104.dp),
                                radius = 20.dp, contentPadding = PaddingValues(14.dp),
                                backgroundColor = tint, borderColor = tint,
                                onClick = { viewModel.onIntent(ExploreIntent.Open(target)) },
                            ) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Icon(icon, null, Modifier.size(26.dp), tint = when (tint) {
                                        colors.lavender -> colors.brand
                                        colors.mint -> colors.success
                                        colors.amber -> colors.onAmber
                                        else -> colors.pink
                                    })
                                    Spacer(Modifier.weight(1f))
                                    Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), colors.muted)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(labels.first, color = colors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                if (labels.second.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(labels.second, color = colors.muted, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
