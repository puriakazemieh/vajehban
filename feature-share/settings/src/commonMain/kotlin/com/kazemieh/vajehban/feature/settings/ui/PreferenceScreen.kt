package com.kazemieh.vajehban.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PreferenceScreen(isGoal: Boolean, onBack: () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    LaunchedEffect(isGoal) { viewModel.onIntent(if (isGoal) SettingsIntent.ResetGoalDraft else SettingsIntent.ResetAccessDraft) }
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { if (it == SettingsEffect.NavigateBack) onBack() }
    }
    Box(Modifier.fillMaxSize().background(colors.canvas)) {
        Column(Modifier.fillMaxSize()) {
            DetailHeading(
                stringResource(if (isGoal) Res.string.goal_title else Res.string.access_title),
                onBack = onBack,
            )
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(if (isGoal) 12.dp else 14.dp),
            ) {
                if (isGoal) {
                    SceneImage(Res.drawable.vb_scene_06, 199.dp)
                    Text(stringResource(Res.string.o55_prompt), Modifier.align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.titleLarge, color = colors.ink)
                    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val defaults = listOf(50, 100, 150, 200)
                        var extra by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
                        val goals = (defaults + state.settings.dailyGoal + listOfNotNull(state.goal.takeIf { state.customGoal == null }) +
                            if (extra) listOf(30, 80, 120) else emptyList()).distinct().sorted()
                        goals.forEach { goal ->
                            val active = state.customGoal == null && state.goal == goal
                            VajehbanCard(
                                Modifier.fillMaxWidth().selectable(active, role = Role.RadioButton) {
                                    viewModel.onIntent(SettingsIntent.SetDailyGoal(goal))
                                },
                                backgroundColor = if (active) colors.positive else colors.surface,
                                borderColor = if (active) colors.success else colors.border,
                            ) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (goal % 10 == 0) stringResource(Res.string.o55_minutes, (goal / 10).toFa(), goal.toFa())
                                        else stringResource(Res.string.goal_option, goal.toFa()),
                                        Modifier.weight(1f), color = colors.ink, fontSize = 17.sp)
                                    RadioButton(active, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = colors.success))
                                }
                            }
                        }
                        TextButton({
                            extra = !extra
                            if (!extra && state.customGoal != null) viewModel.onIntent(SettingsIntent.ResetGoalDraft)
                        }) {
                            Text(stringResource(if (extra) Res.string.o55_less else Res.string.o55_more), color = colors.brand)
                        }
                        if (extra) {
                            OutlinedTextField(
                                value = state.customGoal.orEmpty(),
                                onValueChange = { viewModel.onIntent(SettingsIntent.CustomGoal(it)) },
                                label = { Text(stringResource(Res.string.custom_goal)) },
                                isError = state.goal <= 0, singleLine = true, modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                                ),
                            )
                            if (state.goal <= 0) Text(
                                stringResource(Res.string.goal_invalid),
                                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                color = colors.error,
                            )
                        }
                    }
                } else {
                    Text(stringResource(Res.string.access_sample), color = colors.ink)
                    VajehbanCard(Modifier.fillMaxWidth(), radius = 20.dp, backgroundColor = colors.lavender,
                        borderColor = colors.lavender, contentPadding = PaddingValues(22.dp)) {
                        val size = (19 * state.scale / state.settings.fontScale.coerceAtLeast(0.5f)).sp
                        BidiText(stringResource(Res.string.access_german), Modifier.fillMaxWidth(), fontSize = size, color = colors.ink)
                        Spacer(Modifier.height(10.dp))
                        Text(stringResource(Res.string.access_persian), fontSize = size, color = if (state.highContrast) colors.ink else colors.muted)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(Res.string.access_size), color = colors.ink)
                        Text((state.scale * 100 + 0.5f).toInt().toFa() + "٪", color = colors.brand)
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(90, 100, 115, 120, 130, 150).forEach { percent ->
                            val scale = percent / 100f
                            val selected = state.scale == scale
                            Box(Modifier.widthIn(min = 54.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(13.dp))
                                .background(if (selected) colors.primary else colors.secondary)
                                .selectable(selected, role = Role.RadioButton) { viewModel.onIntent(SettingsIntent.SetFontScale(scale)) }
                                .heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                                Text(percent.toFa() + "٪", color = if (selected) colors.inverse else colors.ink, fontSize = 14.sp)
                            }
                        }
                    }
                    ToggleRow(stringResource(Res.string.access_contrast), state.highContrast) {
                        viewModel.onIntent(SettingsIntent.ToggleContrast)
                    }
                    ToggleRow(stringResource(Res.string.access_motion), state.reducedMotion) {
                        viewModel.onIntent(SettingsIntent.ToggleMotion)
                    }
                    ToggleRow(stringResource(Res.string.e67_sub), state.videoTranslation) {
                        viewModel.onIntent(SettingsIntent.ToggleVideoTranslation)
                    }
                    ToggleRow(stringResource(Res.string.access_speak_options), state.speakPlacementOptions) {
                        viewModel.onIntent(SettingsIntent.TogglePlacementSpeech)
                    }
                }
            }
            VajehbanPrimaryButton(
                stringResource(if (isGoal) Res.string.o55_save else Res.string.access_apply),
                { viewModel.onIntent(if (isGoal) SettingsIntent.SaveGoal else SettingsIntent.SaveAccessibility) },
                Modifier.fillMaxWidth().padding(18.dp), enabled = !isGoal || state.goal > 0,
            )
        }
    }
}
