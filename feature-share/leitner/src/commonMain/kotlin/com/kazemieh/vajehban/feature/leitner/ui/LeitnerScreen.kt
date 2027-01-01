package com.kazemieh.vajehban.feature.leitner.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import com.kazemieh.vajehban.designsystem.generated.resources.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanFab
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.home_leitner_title
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_box5_count
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_how_it_works
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_review_today
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_start
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_subtitle
import com.kazemieh.vajehban.designsystem.generated.resources.leitner_total_words
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LeitnerScreen(
    onNavigateBack: () -> Unit,
    onStartReview: (mode: String, boxNum: Int?) -> Unit,
    onOpenAddWord: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: LeitnerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    val spacing = VajehbanTheme.spacing

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LeitnerEffect.NavigateToReview -> onStartReview(effect.mode, effect.boxNum)
                LeitnerEffect.NavigateToAddWord -> onOpenAddWord()
                LeitnerEffect.NavigateBack -> onNavigateBack()
                is LeitnerEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            com.kazemieh.vajehban.designsystem.components.DetailHeading(
                stringResource(Res.string.home_leitner_title),
                { viewModel.onIntent(LeitnerIntent.Close) },
                stringResource(Res.string.rv_menu),
                { viewModel.onIntent(LeitnerIntent.ToggleOptions) },
            )

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.pagePadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (state.optionsOpen) {
                    VajehbanSecondaryButton(stringResource(Res.string.rv_manage),
                        { onStartReview("manage", null) }, Modifier.fillMaxWidth())
                    VajehbanSecondaryButton(stringResource(Res.string.rv_smart),
                        { onStartReview("smart", null) }, Modifier.fillMaxWidth())
                    VajehbanSecondaryButton(stringResource(Res.string.review_night_title),
                        { viewModel.onIntent(LeitnerIntent.StartNightReview) }, Modifier.fillMaxWidth())
                    VajehbanSecondaryButton(stringResource(Res.string.review_auto_title),
                        { viewModel.onIntent(LeitnerIntent.StartHandsFreeReview) }, Modifier.fillMaxWidth())
                    VajehbanSecondaryButton(stringResource(Res.string.rv_reverse),
                        { onStartReview("reverse", null) }, Modifier.fillMaxWidth())
                    VajehbanCard(Modifier.fillMaxWidth().toggleable(
                        value = state.srsAlgorithm == SrsAlgorithm.FSRS_V5, role = Role.Switch,
                        onValueChange = { viewModel.onIntent(LeitnerIntent.ToggleAlgorithm) },
                    )) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(Res.string.rv_system), color = colors.ink, fontWeight = FontWeight.Bold)
                                Text(stringResource(if (state.srsAlgorithm == SrsAlgorithm.FSRS_V5)
                                    Res.string.rv_adaptive else Res.string.rv_five), color = colors.muted)
                            }
                            Text(stringResource(Res.string.rv_switch), color = colors.brand)
                        }
                    }
                }
                VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.primary,
                    borderColor = colors.primary, contentPadding = PaddingValues(22.dp)) {
                    Text(stringResource(Res.string.leitner_review_today), color = colors.inverse,
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(Res.string.leitner_due, state.totalDue.toFa()), color = colors.inverse,
                        fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(10.dp))
                    Text(when {
                        state.totalWords == 0 -> stringResource(Res.string.rv_add_first)
                        state.totalDue == 0 -> stringResource(Res.string.rv_extra)
                        else -> stringResource(Res.string.rv_estimate, ((state.totalDue + 3) / 4).toFa())
                    }, color = colors.inverse, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    androidx.compose.material3.Button(
                        onClick = { viewModel.onIntent(LeitnerIntent.StartTodayReview) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = colors.surface, contentColor = colors.brand),
                        enabled = !state.isLoading && state.totalWords > 0,
                    ) {
                        Text(stringResource(Res.string.leitner_begin), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.rv_boxes), Modifier.weight(1f), color = colors.ink,
                        fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(stringResource(Res.string.leitner_due, state.totalWords.toFa()), color = colors.brand,
                        fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                    val slots = if (maxWidth < 330.dp || fontScale > 1.25f) 3 else 5
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        colors.leitnerBoxStyles.withIndex().chunked(slots).forEach { group ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                group.forEach { (index, style) ->
                                    val box = index + 1
                                    val label = stringResource(Res.string.leitner_box_number, box.toFa())
                                    Column(
                                        Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(style.background)
                                            .clickable(role = Role.Button, onClickLabel = label) {
                                                viewModel.onIntent(LeitnerIntent.ReviewBox(box))
                                            }.padding(horizontal = 4.dp, vertical = 14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(VajehbanIcons.Folder, label, Modifier.size(29.dp), style.content)
                                        Text((state.boxCounts[box] ?: 0).toFa(), color = colors.ink,
                                            fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                                        Text(if (state.srsAlgorithm == SrsAlgorithm.FSRS_V5) label else style.frequencyLabel,
                                            color = colors.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    }
                                }
                                repeat(slots - group.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
                VajehbanCard(Modifier.fillMaxWidth(), radius = 18.dp, borderColor = colors.surface,
                    contentPadding = PaddingValues(12.dp), onClick = { viewModel.onIntent(LeitnerIntent.ReviewBox(5)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(colors.mint), contentAlignment = Alignment.Center) {
                            Icon(VajehbanIcons.Medal, null, Modifier.size(23.dp), colors.success)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(Res.string.rv_box5, state.box5Count.toFa()), color = colors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(stringResource(Res.string.rv_last_box), color = colors.muted, fontSize = 13.sp)
                        }
                        Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), colors.muted)
                    }
                }
                VajehbanCard(Modifier.fillMaxWidth(), borderColor = colors.surface) {
                    Text(stringResource(Res.string.rv_info), color = colors.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(if (state.srsAlgorithm == SrsAlgorithm.FSRS_V5)
                        Res.string.rv_fsrs_note else Res.string.rv_note), color = colors.ink, fontSize = 15.sp, lineHeight = 24.sp)
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)) {
                Text(stringResource(Res.string.rv_new), color = colors.brand, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                VajehbanFab(onClick = { viewModel.onIntent(LeitnerIntent.OpenAddWord) })
            }
        }
    }
}
