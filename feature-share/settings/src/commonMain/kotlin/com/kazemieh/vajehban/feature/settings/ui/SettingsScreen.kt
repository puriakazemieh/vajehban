package com.kazemieh.vajehban.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.vector.ImageVector
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.preferences.ThemeMode
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.generated.resources.appearance_title
import com.kazemieh.vajehban.designsystem.generated.resources.settings_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlinx.coroutines.flow.filterNotNull

@Composable
fun SettingsScreen(
    section: String?,
    onOpenSection: (String) -> Unit,
    onPermissions: (() -> Unit)? = null,
    onAppLock: ((Boolean) -> Unit)? = null,
    onSchedule: ((Boolean, Int, Int) -> Unit)?,
    onExport: ((String, String) -> Unit)?,
    onStats: () -> Unit,
    onNavigateBack: () -> Unit,
    onOpenDailyGoal: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onLeague: () -> Unit,
    onCourses: () -> Unit,
    onImport: () -> Unit,
    onShowToast: (String) -> Unit,
    extendedReminders: Boolean = false,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val s = state.settings
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is SettingsEffect.ShowToast -> onShowToast(eff.message)
                SettingsEffect.NavigateToOnboarding -> onOpenOnboarding()
                SettingsEffect.NavigateToAccessibility -> onOpenAccessibility()
                SettingsEffect.NavigateToGoal -> onOpenDailyGoal()
                SettingsEffect.NavigateToAppearance -> onOpenAppearance()
                is SettingsEffect.Section -> onOpenSection(eff.key)
                is SettingsEffect.Export -> onExport?.invoke(eff.name, eff.body)
                is SettingsEffect.Schedule -> onSchedule?.invoke(eff.active, eff.minute, eff.days)
                SettingsEffect.Permissions -> onPermissions?.invoke()
                SettingsEffect.Stats -> onStats()
                SettingsEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    val send = viewModel::onIntent
    LaunchedEffect(viewModel, section) {
        if (section != null) send(SettingsIntent.EnterSection)
    }
    val titles = mapOf(
        "profile" to Res.string.profile_section, "alarm" to Res.string.settings_alarm,
        "review" to Res.string.settings_review, "sync" to Res.string.settings_sync,
        "files" to Res.string.settings_files, "privacy" to Res.string.settings_privacy,
        "about" to Res.string.settings_about,
    )
    val unsupported = stringResource(Res.string.settings_unsupported)
    val save = stringResource(Res.string.appearance_save)
    val time = stringResource(Res.string.settings_time,
        (s.reminderMinute / 60).toString().padStart(2, '0').toFa(),
        (s.reminderMinute % 60).toString().padStart(2, '0').toFa())
    val scrollStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    scrollStates.SaveableStateProvider(section ?: "settings") {
    val initialScroll = remember(viewModel, section) { viewModel.scrollPosition(section) }
    val scroll = rememberScrollState(initialScroll)
    LaunchedEffect(viewModel, section, scroll) {
        snapshotFlow { scroll.value.takeIf { scroll.viewportSize > 0 && !scroll.isScrollInProgress } }
            .filterNotNull()
            .collect { send(SettingsIntent.SaveScrollPosition(section, it)) }
    }
    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            DetailHeading(title = stringResource(titles[section] ?: Res.string.settings_title), onBack = { viewModel.onIntent(SettingsIntent.Close) })

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (section) {
                    "profile" -> {
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                            Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(s.userName, color = colors.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                if (s.userEmail.isNotBlank()) BidiText(s.userEmail, color = colors.muted)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BidiText(s.userLevel, color = colors.brand)
                                    state.coins?.let { Text(stringResource(Res.string.stats_coins, it.toFa()), color = colors.brand) }
                                }
                            }
                        }
                        var editing by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
                        MenuItem(stringResource(Res.string.profile_local_edit), VajehbanIcons.Pencil, 0) { editing = !editing }
                        if (editing) {
                            VajehbanTextField(state.nameDraft, { send(SettingsIntent.UpdateName(it)) },
                                stringResource(Res.string.profile_edit), Modifier.fillMaxWidth())
                            VajehbanPrimaryButton(save, { send(SettingsIntent.SaveName) }, Modifier.fillMaxWidth(),
                                enabled = state.nameDraft.isNotBlank())
                        }
                        MenuItem(stringResource(Res.string.settings_report), VajehbanIcons.Bolt, 1,
                            state.streak?.let { stringResource(Res.string.home_streak_days, it.toFa()) }) { send(SettingsIntent.Stats) }
                        MenuItem(stringResource(Res.string.s52_league), VajehbanIcons.Medal, 2, onClick = onLeague)
                        MenuItem(stringResource(Res.string.course_catalog), VajehbanIcons.TabLessons, 3, onClick = onCourses)
                        MenuItem(stringResource(Res.string.settings_title), VajehbanIcons.Settings, 0, onClick = onNavigateBack)
                        MenuItem(stringResource(Res.string.profile_signin), VajehbanIcons.Pencil, 2) { send(SettingsIntent.OpenOnboarding) }
                    }
                    "alarm" -> {
                        SceneImage(Res.drawable.vb_scene_06, 190.dp)
                        ToggleRow(stringResource(Res.string.settings_reminder), state.alarm) { send(SettingsIntent.ToggleNotifications) }
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                            val later = stringResource(Res.string.settings_later)
                            val earlier = stringResource(Res.string.settings_earlier)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically) {
                                TextButton({ send(SettingsIntent.AdjustTime(15)) }, Modifier.semantics { contentDescription = later }) { Text("+") }
                                BidiText(stringResource(Res.string.settings_time,
                                    (state.minute / 60).toString().padStart(2, '0').toFa(),
                                    (state.minute % 60).toString().padStart(2, '0').toFa()),
                                    color = colors.brand, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                                TextButton({ send(SettingsIntent.AdjustTime(-15)) }, Modifier.semantics { contentDescription = earlier }) { Text("−") }
                            }
                            if (state.days == 127) Text(stringResource(Res.string.settings_everyday),
                                Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = colors.muted)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            stringResource(Res.string.settings_week).split('،').forEachIndexed { day, label ->
                                val active = state.days and (1 shl day) != 0
                                Box(Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                                    .background(if (active) colors.primary else colors.surface)
                                    .semantics { contentDescription = label }
                                    .toggleable(active, role = androidx.compose.ui.semantics.Role.Checkbox) { send(SettingsIntent.ToggleDay(day)) },
                                    contentAlignment = Alignment.Center) {
                                    Text(label.trim().take(1), color = if (active) colors.inverse else colors.muted)
                                }
                            }
                        }
                        if (state.alarm && onSchedule != null && extendedReminders) {
                            ToggleRow(stringResource(Res.string.settings_remind_lesson), state.remindLessons) { send(SettingsIntent.ToggleLessonReminder) }
                            ToggleRow(stringResource(Res.string.settings_remind_streak), state.remindStreak) { send(SettingsIntent.ToggleStreakReminder) }
                        }
                        Text(if (onSchedule == null) unsupported else stringResource(Res.string.settings_permission), color = colors.muted)
                        if (state.alarm && state.days == 0) Text(stringResource(Res.string.settings_choose_day), color = colors.error)
                        VajehbanPrimaryButton(save, { send(SettingsIntent.SaveAlarm) }, Modifier.fillMaxWidth(),
                            enabled = onSchedule != null && (!state.alarm || state.days != 0))
                    }
                    "review" -> {
                        Text(stringResource(Res.string.settings_engine), color = colors.muted)
                        listOf(SrsAlgorithm.LEITNER_5_BOX to Res.string.settings_boxes, SrsAlgorithm.FSRS_V5 to Res.string.settings_fsrs).forEach { (algo, label) ->
                            MenuItem(stringResource(label), if (algo == s.srsAlgorithm) VajehbanIcons.Check else VajehbanIcons.Cards, 0) {
                                send(SettingsIntent.SetSrsAlgorithm(algo))
                            }
                        }
                        ToggleRow(stringResource(Res.string.settings_audio), s.soundEnabled) { send(SettingsIntent.ToggleSound) }
                        ToggleRow(stringResource(Res.string.settings_heart), s.heartsEnabled) { send(SettingsIntent.ToggleHearts) }
                    }
                    "files" -> {
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                            Text(stringResource(Res.string.o55_device), color = colors.ink, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            state.wordCount?.let { Text(if (state.noteCount != null) stringResource(Res.string.settings_both, it.toFa(), state.noteCount!!.toFa())
                                else stringResource(Res.string.settings_word_total, it.toFa()),
                                color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(Res.string.settings_backup_description), color = colors.ink)
                        }
                        if (onExport == null) Text(unsupported, color = colors.muted)
                        else if (!state.exporting) {
                            MenuItem(stringResource(Res.string.settings_json), VajehbanIcons.Cards, 0) { send(SettingsIntent.ExportBackupJson) }
                            MenuItem(stringResource(Res.string.settings_csv), VajehbanIcons.FileText, 2) { send(SettingsIntent.ExportCsv) }
                            MenuItem(stringResource(Res.string.settings_tsv), VajehbanIcons.TabLibrary, 1) { send(SettingsIntent.ExportAnkiTsv) }
                        } else androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                        MenuItem(stringResource(Res.string.settings_import), VajehbanIcons.Folder, 3, onClick = onImport)
                        if (state.exportFailed) Text(stringResource(Res.string.settings_export_error), color = colors.error)
                    }
                    "sync" -> {
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                            Column(Modifier.fillMaxWidth().padding(vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                Icon(VajehbanIcons.CloudOff, null, Modifier.size(54.dp), tint = colors.brand)
                                Text(state.lastSyncStatus ?: stringResource(Res.string.settings_no_sync), color = colors.ink,
                                    fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Text(stringResource(Res.string.settings_sync_note), color = colors.muted)
                        }
                        if (s.userEmail.isBlank()) Text(stringResource(Res.string.settings_contact), color = colors.muted)
                        ToggleRow(stringResource(Res.string.settings_sync_permission), state.consent) { send(SettingsIntent.Consent) }
                        VajehbanPrimaryButton(stringResource(Res.string.settings_sync_send), { send(SettingsIntent.SyncNow) },
                            Modifier.fillMaxWidth(), enabled = state.consent && s.userEmail.isNotBlank() && !state.syncing)
                    }
                    "privacy" -> {
                        SceneImage(Res.drawable.vb_scene_07, 145.dp)
                        Text(stringResource(Res.string.settings_privacy_note), color = colors.ink)
                        if (onAppLock != null) {
                            ToggleRow(stringResource(Res.string.privacy_app_lock), s.appLock) { onAppLock(!s.appLock) }
                            Text(stringResource(Res.string.privacy_recording_session), color = colors.muted)
                        }
                        if (onPermissions != null) MenuItem(stringResource(Res.string.z129_permissions), VajehbanIcons.Lock, 0,
                            stringResource(Res.string.z129_system)) { send(SettingsIntent.Permissions) }
                        MenuItem(stringResource(Res.string.settings_files), VajehbanIcons.Cards, 1) { send(SettingsIntent.OpenSection("files")) }
                        MenuItem(stringResource(Res.string.settings_sync), VajehbanIcons.Repeat, 0) { send(SettingsIntent.OpenSection("sync")) }
                    }
                    "about" -> {
                        MenuItem(stringResource(Res.string.settings_ota), VajehbanIcons.Compass, 0, state.lastOtaVersion) { send(SettingsIntent.CheckOtaUpdates) }
                        Text(stringResource(Res.string.settings_credit), color = colors.ink, fontWeight = FontWeight.Bold)
                        Text(stringResource(Res.string.settings_sources), color = colors.muted, fontSize = 13.sp)
                    }
                    else -> {
                        MenuItem(stringResource(Res.string.goal_title), VajehbanIcons.Compass, 0,
                            stringResource(Res.string.goal_option, s.dailyGoal.toFa())) { send(SettingsIntent.OpenDailyGoal) }
                        MenuItem(stringResource(Res.string.settings_alarm), VajehbanIcons.Bell, 1,
                            if (s.notificationsEnabled && s.reminderConfigured) time else stringResource(Res.string.settings_off)) {
                            send(SettingsIntent.OpenSection("alarm"))
                        }
                        MenuItem(stringResource(Res.string.settings_review), VajehbanIcons.Speaker, 2) { send(SettingsIntent.OpenSection("review")) }
                        MenuItem(stringResource(Res.string.appearance_title), VajehbanIcons.Settings, 3,
                            stringResource(if (s.night.enabled) Res.string.night_schedule else when (s.themeMode) {
                                ThemeMode.Light -> Res.string.appearance_light
                                ThemeMode.Dark -> Res.string.appearance_dark
                                ThemeMode.System -> Res.string.appearance_system
                            })) { send(SettingsIntent.OpenAppearance) }
                        MenuItem(stringResource(Res.string.settings_sync), VajehbanIcons.Repeat, 0, state.lastSyncStatus) { send(SettingsIntent.OpenSection("sync")) }
                        MenuItem(stringResource(Res.string.settings_files), VajehbanIcons.Cards, 1) { send(SettingsIntent.OpenSection("files")) }
                        MenuItem(stringResource(Res.string.settings_about), VajehbanIcons.TabLibrary, 2) { send(SettingsIntent.OpenSection("about")) }
                        MenuItem(stringResource(Res.string.access_title), VajehbanIcons.TabDictionary, 0) { send(SettingsIntent.OpenAccessibility) }
                        MenuItem(stringResource(Res.string.profile_section), VajehbanIcons.Pencil, 1, s.userName) { send(SettingsIntent.OpenSection("profile")) }
                        MenuItem(stringResource(Res.string.settings_privacy), VajehbanIcons.Lock, 3) { send(SettingsIntent.OpenSection("privacy")) }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun MenuItem(title: String, icon: ImageVector, tone: Int, subtitle: String? = null, onClick: () -> Unit) {
    val c = VajehbanTheme.colors
    val (bg, fg) = when (tone) {
        1 -> c.mint to c.success
        2 -> c.amber to c.onAmber
        3 -> c.rose to c.pink
        else -> c.lavender to c.brand
    }
    VajehbanCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp), borderColor = c.surface, onClick = onClick) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(bg), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = fg)
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = c.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                subtitle?.let { Text(it, color = c.muted, fontSize = 12.sp) }
            }
            Icon(VajehbanIcons.ChevronBack, null, tint = c.muted, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
internal fun ToggleRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(checked, role = androidx.compose.ui.semantics.Role.Switch) { onToggle() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(label, Modifier.weight(1f), color = VajehbanTheme.colors.ink)
        Switch(checked, onCheckedChange = null)
    }
}
