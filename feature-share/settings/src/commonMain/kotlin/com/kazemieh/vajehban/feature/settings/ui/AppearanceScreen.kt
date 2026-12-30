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
import androidx.compose.ui.unit.dp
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
                Text(stringResource(Res.string.appearance_select), style = MaterialTheme.typography.titleLarge, color = colors.ink)
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = mode == state.preview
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
                if (state.preview == ThemeMode.System) {
                    Text(stringResource(Res.string.appearance_system_hint), style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                }
                com.kazemieh.vajehban.designsystem.components.VajehbanCard(Modifier.fillMaxWidth(), onClick = onAccess) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(com.kazemieh.vajehban.designsystem.components.VajehbanIcons.Adjust, null, tint = colors.brand)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(Res.string.e67_access), color = colors.ink, style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(Res.string.access_sample), color = colors.muted)
                        }
                        androidx.compose.material3.Icon(com.kazemieh.vajehban.designsystem.components.VajehbanIcons.Next, null, tint = colors.muted)
                    }
                }
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.appearance_cancel), color = colors.brand)
                }
            }
            VajehbanPrimaryButton(
                text = stringResource(Res.string.appearance_save),
                onClick = { viewModel.onIntent(SettingsIntent.SaveAppearance) },
                modifier = Modifier.fillMaxWidth().padding(18.dp),
            )
        }
    }
}
