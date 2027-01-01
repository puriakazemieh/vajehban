package com.kazemieh.vajehban.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.selection.toggleable
import com.kazemieh.vajehban.common.toFa
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.preferences.ThemeMode
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppearanceScreen(onBack: () -> Unit, onAccess: () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.onIntent(SettingsIntent.ResetAppearanceDraft)
        viewModel.effect.collect { if (it == SettingsEffect.NavigateBack) onBack() }
    }

    val colors = VajehbanTheme.colors
    Box(Modifier.fillMaxSize().background(colors.canvas)) {
        Column(Modifier.fillMaxSize()) {
            DetailHeading(stringResource(Res.string.appearance_title), onBack)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SceneImage(Res.drawable.vb_scene_09, 158.dp)
                Text(stringResource(Res.string.appearance_select),
                    Modifier.semantics { heading() },
                    fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                    color = colors.ink)
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = !state.night.enabled && mode == state.preview
                        val shape = RoundedCornerShape(16.dp)
                        val label = when (mode) {
                            ThemeMode.Light -> Res.string.appearance_light
                            ThemeMode.Dark -> Res.string.appearance_dark
                            ThemeMode.System -> Res.string.appearance_system
                        }
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape)
                                .background(if (selected) colors.positive else colors.surface)
                                .border(1.dp, if (selected) colors.success else colors.border, shape)
                                .selectable(selected, role = Role.RadioButton) {
                                    viewModel.onIntent(SettingsIntent.Preview(mode))
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(stringResource(label), Modifier.padding(horizontal = 44.dp), color = colors.ink, style = MaterialTheme.typography.titleMedium)
                            RadioButton(
                                selected, onClick = null, modifier = Modifier.align(Alignment.CenterEnd).padding(14.dp),
                                colors = RadioButtonDefaults.colors(selectedColor = colors.success, unselectedColor = colors.muted),
                            )
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.surface)
                        .toggleable(state.night.enabled, role = Role.Switch) { viewModel.onIntent(SettingsIntent.ToggleNight) }
                        .padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(stringResource(Res.string.night_schedule), Modifier.weight(1f), color = colors.ink, fontSize = 16.sp)
                    Switch(state.night.enabled, onCheckedChange = null)
                }
                if (state.night.enabled) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.surface)
                            .toggleable(state.solarNight, role = Role.Switch) { viewModel.onIntent(SettingsIntent.ToggleSolarNight) }
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(Res.string.night_solar), Modifier.weight(1f), color = colors.ink)
                        Switch(state.solarNight, onCheckedChange = null)
                    }
                    if (state.solarNight) {
                        Text(stringResource(Res.string.night_coordinates_hint), color = colors.muted)
                        OutlinedTextField(state.latitude, {
                            viewModel.onIntent(SettingsIntent.SetCoordinate(true, it))
                        }, Modifier.fillMaxWidth(), label = { Text(stringResource(Res.string.night_latitude)) }, singleLine = true)
                        OutlinedTextField(state.longitude, {
                            viewModel.onIntent(SettingsIntent.SetCoordinate(false, it))
                        }, Modifier.fillMaxWidth(), label = { Text(stringResource(Res.string.night_longitude)) }, singleLine = true)
                        if (state.night.solarCoordinates == null) Text(stringResource(Res.string.night_coordinates_invalid), color = colors.error)
                    } else listOf(true to state.night.start, false to state.night.end).forEach { (start, minute) ->
                        val title = stringResource(if (start) Res.string.night_start else Res.string.night_end)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(title, Modifier.weight(1f), color = colors.ink)
                            fun shift(delta: Int) = viewModel.onIntent(SettingsIntent.ShiftNight(start, delta))
                            val other = if (start) state.night.end else state.night.start
                            IconButton({ shift(15) }, enabled = (minute + 15).mod(1440) != other) {
                                Icon(com.kazemieh.vajehban.designsystem.components.VajehbanIcons.Add,
                                    stringResource(Res.string.night_later, title), tint = colors.brand)
                            }
                            com.kazemieh.vajehban.designsystem.components.BidiText(
                                stringResource(Res.string.settings_time, (minute / 60).toString().padStart(2, '0').toFa(),
                                    (minute % 60).toString().padStart(2, '0').toFa()), color = colors.ink)
                            val earlier = stringResource(Res.string.night_earlier, title)
                            IconButton({ shift(-15) }, Modifier.semantics { contentDescription = earlier },
                                enabled = (minute - 15).mod(1440) != other) {
                                Text(stringResource(Res.string.night_minus), color = colors.brand, fontSize = 22.sp)
                            }
                        }
                    }
                }
                if (!state.night.enabled && state.preview == ThemeMode.System) {
                    Text(stringResource(Res.string.appearance_system_hint), style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                }
                com.kazemieh.vajehban.designsystem.components.SettingsLink(
                    stringResource(Res.string.e67_access), stringResource(Res.string.access_sample),
                    com.kazemieh.vajehban.designsystem.components.VajehbanIcons.Adjust, onAccess,
                )
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.appearance_cancel), color = colors.brand)
                }
            }
            VajehbanPrimaryButton(
                text = stringResource(Res.string.appearance_save),
                onClick = { viewModel.onIntent(SettingsIntent.SaveAppearance) },
                enabled = !state.night.enabled || !state.solarNight || state.night.solarCoordinates != null,
                modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 28.dp),
            )
        }
    }
}
