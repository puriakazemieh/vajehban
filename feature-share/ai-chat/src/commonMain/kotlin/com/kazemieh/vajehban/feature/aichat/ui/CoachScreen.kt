package com.kazemieh.vajehban.feature.aichat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun CoachScreen(onBack: () -> Unit, onTool: (AiStudioTab) -> Unit, onVoice: () -> Unit) {
    val c = VajehbanTheme.colors
    Box(Modifier.fillMaxSize().background(c.background)) {
        Column {
            OverlayTopBar(title = stringResource(Res.string.explore_trainer), onClose = onBack, closeIcon = "›")
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SceneImage(Res.drawable.vb_scene_11, 158.dp)
                Text(stringResource(Res.string.coach_menu), color = c.textSecondary, fontSize = 13.sp)
                listOf(AiStudioTab.ROLEPLAY, AiStudioTab.WRITING, AiStudioTab.TOOLS, null,
                    AiStudioTab.STORY, AiStudioTab.SCANNER).forEach { tab ->
                    val (icon, subtitle) = when (tab) {
                        AiStudioTab.ROLEPLAY -> VajehbanIcons.Cards to Res.string.coach_talk
                        AiStudioTab.WRITING -> VajehbanIcons.Pencil to Res.string.coach_write
                        AiStudioTab.TOOLS -> VajehbanIcons.Compass to Res.string.coach_tools
                        null -> VajehbanIcons.Speaker to Res.string.coach_voice
                        AiStudioTab.STORY -> VajehbanIcons.Bolt to Res.string.coach_story
                        AiStudioTab.SCANNER -> VajehbanIcons.TabDictionary to Res.string.coach_scan
                    }
                    VajehbanCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp),
                        onClick = { if (tab == null) onVoice() else onTool(tab) }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(icon, null, Modifier.background(c.aiVioletTint, RoundedCornerShape(14.dp)).padding(10.dp), tint = c.aiViolet)
                            Column(Modifier.weight(1f)) {
                                val title = when (tab) {
                                    AiStudioTab.TOOLS -> stringResource(Res.string.coach_syntax)
                                    null -> stringResource(Res.string.study_speak)
                                    else -> tab.labelFa
                                }
                                Text(title, color = c.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(stringResource(subtitle), color = c.textSecondary, fontSize = 12.sp)
                            }
                            Icon(VajehbanIcons.ChevronBack, null, tint = c.muted)
                        }
                    }
                }
            }
        }
    }
}
