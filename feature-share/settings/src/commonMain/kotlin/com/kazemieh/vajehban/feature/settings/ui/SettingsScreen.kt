package com.kazemieh.vajehban.feature.settings.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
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
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onShowToast: (String) -> Unit,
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
                SettingsEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(title = "تنظیمات و حساب کاربری", onClose = { viewModel.onIntent(SettingsIntent.Close) })

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Appearance & Accessibility (Phase 48)
                VajehbanCard {
                    Text("🎨 ظاهر و دسترس‌پذیری", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    ToggleRow("تم تیره (Dark Mode)", s.darkTheme) { viewModel.onIntent(SettingsIntent.ToggleDarkTheme) }
                    Spacer(Modifier.height(8.dp))
                    Text("اندازه‌ی فونت (خوانش آسان)", color = colors.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.9f to "کوچک", 1.0f to "عادی", 1.15f to "درشت", 1.3f to "خیلی درشت").forEach { (scale, lbl) ->
                            val active = s.fontScale == scale
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                    .background(if (active) colors.brand else colors.surfaceNeutral)
                                    .clickable { viewModel.onIntent(SettingsIntent.SetFontScale(scale)) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(lbl, color = if (active) Color.White else colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Learning Preferences (Goal, SRS, Hearts, Notifications)
                VajehbanCard {
                    Text("🎯 تنظیمات یادگیری و هدف تطبیقی", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    Text("هدف روزانه (XP):", color = colors.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30, 50, 80, 120).forEach { goal ->
                            val active = s.dailyGoal == goal
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                    .background(if (active) colors.brand else colors.surfaceNeutral)
                                    .clickable { viewModel.onIntent(SettingsIntent.SetDailyGoal(goal)) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(goal.toFa(), color = if (active) Color.White else colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("موتور تکرار فاصله‌دار:", color = colors.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(SrsAlgorithm.LEITNER_5_BOX to "لایتنر ۵ خانه", SrsAlgorithm.FSRS_V5 to "هوشمند FSRS").forEach { (algo, lbl) ->
                            val active = s.srsAlgorithm == algo
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                    .background(if (active) colors.brandTint else colors.card)
                                    .border(1.dp, if (active) colors.brand else colors.border, RoundedCornerShape(10.dp))
                                    .clickable { viewModel.onIntent(SettingsIntent.SetSrsAlgorithm(algo)) }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(lbl, color = if (active) colors.brand else colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    ToggleRow("یادآور هوشمند روزانه", s.notificationsEnabled) { viewModel.onIntent(SettingsIntent.ToggleNotifications) }
                    ToggleRow("پخش صدا و افکت‌ها", s.soundEnabled) { viewModel.onIntent(SettingsIntent.ToggleSound) }
                    ToggleRow("نمایش سیستم قلب (جان)", s.heartsEnabled) { viewModel.onIntent(SettingsIntent.ToggleHearts) }
                }

                // Sync, Backup & OTA (Phases 44 & 46)
                VajehbanCard {
                    Text("☁️ همگام‌سازی، پشتیبان‌گیری و محتوا", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(4.dp))
                    Text("${state.lastSyncStatus} · ${state.lastOtaVersion}", color = colors.textSecondary, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VajehbanPrimaryButton("همگام‌سازی", { viewModel.onIntent(SettingsIntent.SyncNow) }, height = 42.dp, radius = 12.dp, modifier = Modifier.weight(1f))
                        VajehbanSecondaryButton("بروزرسانی OTA", { viewModel.onIntent(SettingsIntent.CheckOtaUpdates) }, height = 42.dp, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VajehbanSecondaryButton("خروجی JSON", { viewModel.onIntent(SettingsIntent.ExportBackupJson) }, height = 40.dp, modifier = Modifier.weight(1f))
                        VajehbanSecondaryButton("خروجی Anki TSV", { viewModel.onIntent(SettingsIntent.ExportAnkiTsv) }, height = 40.dp, modifier = Modifier.weight(1f))
                    }
                }

                // Account & Open-Source Attribution
                VajehbanCard {
                    VajehbanSecondaryButton(
                        text = "ورود / ثبت‌نام / تغییر حساب کاربری",
                        onClick = { viewModel.onIntent(SettingsIntent.OpenOnboarding) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    VajehbanSecondaryButton(
                        text = if (state.showAttribution) "بستن منابع و مجوزهای آزاد" else "📜 منابع رایگان دیکشنری و مجوزها (Attribution)",
                        onClick = { viewModel.onIntent(SettingsIntent.ToggleAttribution) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (state.showAttribution) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "• Kaikki.org / Wiktionary (CC BY-SA 4.0)\n• Wikidata Lexemes (CC0 Public Domain)\n• FreeDict & WikDict (GPL / CC BY-SA)\n• Tatoeba Parallel Sentences (CC BY 2.0 FR)\n• OpenThesaurus & OdeNet (LGPL / CC BY-SA)\n• Lingua Libre Audio (CC BY-SA / CC0)\n• LanguageTool German (LGPL 2.1)\n• فونت وزیرمتن (SIL OFL 1.1)",
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            lineHeight = 19.sp,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = VajehbanTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
