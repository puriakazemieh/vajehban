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
            OverlayTopBar(
                stringResource(Res.string.home_explore),
                onClose = { viewModel.onIntent(ExploreIntent.Back) },
                closeIcon = "›",
            )
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VajehbanTextField(
                    state.query,
                    { viewModel.onIntent(ExploreIntent.Search(it)) },
                    stringResource(Res.string.explore_query),
                )
                val items = listOf(
                    Triple(ExploreTarget.Lessons, stringResource(Res.string.learning_path), VajehbanIcons.TabLessons),
                    Triple(ExploreTarget.Practice, stringResource(Res.string.explore_practice), VajehbanIcons.Bolt),
                    Triple(ExploreTarget.Coach, stringResource(Res.string.explore_trainer), VajehbanIcons.Speaker),
                    Triple(ExploreTarget.Stats, stringResource(Res.string.explore_stats), VajehbanIcons.Compass),
                    Triple(ExploreTarget.Leitner, stringResource(Res.string.home_leitner_title), VajehbanIcons.TabDictionary),
                    Triple(ExploreTarget.Library, stringResource(Res.string.tab_library), VajehbanIcons.TabLibrary),
                    Triple(ExploreTarget.Notes, stringResource(Res.string.explore_notes), VajehbanIcons.Pencil),
                    Triple(ExploreTarget.Settings, stringResource(Res.string.settings_title), VajehbanIcons.Settings),
                    Triple(ExploreTarget.Quick, stringResource(Res.string.wid_quick), VajehbanIcons.Add),
                    Triple(ExploreTarget.Widget, stringResource(Res.string.wid_home), VajehbanIcons.TabHome),
                    Triple(ExploreTarget.Anki, stringResource(Res.string.wid_anki), VajehbanIcons.Cards),
                    Triple(ExploreTarget.Welcome, stringResource(Res.string.wid_welcome), VajehbanIcons.Compass),
                ).filter { it.second.contains(state.query.trim()) }
                if (items.isEmpty()) Text(stringResource(Res.string.library_no_match), color = colors.muted)
                items.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (target, title, icon) ->
                            val tint = when (target) {
                                ExploreTarget.Lessons, ExploreTarget.Leitner -> colors.lavender
                                ExploreTarget.Library, ExploreTarget.Practice -> colors.mint
                                ExploreTarget.Coach, ExploreTarget.Notes -> colors.amber
                                ExploreTarget.Stats, ExploreTarget.Settings -> colors.rose
                                ExploreTarget.Widget, ExploreTarget.Welcome -> colors.lavender
                                ExploreTarget.Quick, ExploreTarget.Anki -> colors.mint
                            }
                            VajehbanCard(
                                modifier = Modifier.weight(1f).heightIn(min = 104.dp),
                                backgroundColor = tint, borderColor = tint,
                                onClick = { viewModel.onIntent(ExploreIntent.Open(target)) },
                            ) {
                                Icon(icon, null, tint = colors.ink)
                                Spacer(Modifier.height(10.dp))
                                Text(title, color = colors.ink, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
