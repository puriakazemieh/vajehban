package com.kazemieh.vajehban.feature.aichat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AiStudioScreen(
    onVoiceChallenge: () -> Unit,
    initialTab: AiStudioTab,
    onNavigateBack: () -> Unit,
    onPlayTts: (String) -> Unit,
    onShowToast: (String) -> Unit,
    onPickScan: (((String) -> Unit) -> Unit)? = null,
    onUseBookText: ((String) -> Unit)? = null,
    initialScenarioId: String? = null,
    viewModel: AiStudioViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(initialTab, initialScenarioId) {
        viewModel.onIntent(AiStudioIntent.SelectTab(initialTab))
        if (initialTab == AiStudioTab.ROLEPLAY && initialScenarioId != null) {
            state.scenarios.firstOrNull { it.id == initialScenarioId }?.let {
                viewModel.onIntent(AiStudioIntent.SelectScenario(it))
            }
        }
    }
    DisposableEffect(viewModel) {
        onDispose { viewModel.onIntent(AiStudioIntent.CancelRequest) }
    }
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is AiStudioEffect.PlayTts -> onPlayTts(eff.text)
                is AiStudioEffect.ShowToast -> onShowToast(eff.message)
                AiStudioEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize().imePadding()) {
            val chat = state.activeTab == AiStudioTab.ROLEPLAY
            OverlayTopBar(
                title = stringResource(when (state.activeTab) {
                    AiStudioTab.ROLEPLAY -> Res.string.r45_chat
                    AiStudioTab.WRITING -> if (state.writingRewrite == null) Res.string.coach_write_title else Res.string.z82_review
                    AiStudioTab.STORY -> if (state.readingWeekend) Res.string.z88_title else Res.string.coach_story_title
                    AiStudioTab.SCANNER -> Res.string.coach_scan_title
                    AiStudioTab.TOOLS -> if (state.mnemonicTerm == null) Res.string.coach_syntax else Res.string.z82_action6
                }),
                onClose = { viewModel.onIntent(AiStudioIntent.Close) },
            )

            val reviewing = state.activeTab == AiStudioTab.SCANNER && state.scannedWords.isNotEmpty()
            val saving = state.scanSave == MemorySave.Saving
            if (!reviewing) Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState()).selectableGroup()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AiStudioTab.entries.forEach { tab ->
                    val active = state.activeTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) colors.primary else colors.card)
                            .border(1.dp, if (active) colors.aiViolet else colors.border, RoundedCornerShape(12.dp))
                            .selectable(active, role = Role.Tab) { viewModel.onIntent(AiStudioIntent.SelectTab(tab)) }
                            .heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(stringResource(when (tab) {
                            AiStudioTab.ROLEPLAY -> Res.string.coach_chat_tab
                            AiStudioTab.WRITING -> Res.string.coach_write_title
                            AiStudioTab.STORY -> Res.string.coach_story_title
                            AiStudioTab.SCANNER -> Res.string.coach_scan_tab
                            AiStudioTab.TOOLS -> Res.string.coach_tools_tab
                        }), color = if (active) colors.inverse else colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f).fillMaxWidth()
                    .verticalScroll(remember(state.activeTab, reviewing) { androidx.compose.foundation.ScrollState(0) })
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (state.activeTab == AiStudioTab.STORY && state.readingWeekend) {
                    WeekendReading(state.weekendAnswer, viewModel::onIntent)
                    return@Column
                }
                if (state.activeTab == AiStudioTab.WRITING) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WritingKind.entries.forEach { kind ->
                            val label = when (kind) {
                                WritingKind.Letter -> Res.string.writing_letter
                                WritingKind.Message -> Res.string.writing_message
                                WritingKind.Essay -> Res.string.writing_essay
                            }
                            androidx.compose.material3.FilterChip(
                                selected = kind == state.writingKind,
                                onClick = { viewModel.onIntent(AiStudioIntent.ChooseWriting(kind)) },
                                label = { Text(stringResource(label)) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                val scene = when (state.activeTab) {
                    AiStudioTab.ROLEPLAY -> if (state.selectedScenario.id == "cafe") Res.drawable.vb_scene_03 else Res.drawable.vb_scene_10
                    AiStudioTab.WRITING, AiStudioTab.SCANNER -> Res.drawable.vb_scene_07
                    AiStudioTab.STORY -> if (state.generatedStoryDe == null) Res.drawable.vb_scene_06 else Res.drawable.vb_scene_02
                    AiStudioTab.TOOLS -> Res.drawable.vb_scene_11
                }
                val sceneHeight = when (state.activeTab) {
                    AiStudioTab.ROLEPLAY -> if (state.messages.size <= 1) 177.dp else null
                    AiStudioTab.WRITING -> if (state.writingRewrite == null) 156.dp else null
                    AiStudioTab.STORY -> 180.dp
                    AiStudioTab.SCANNER -> 218.dp
                    AiStudioTab.TOOLS -> null
                }
                sceneHeight?.let { SceneImage(scene, it) }
                if (state.activeTab == AiStudioTab.STORY) {
                    VajehbanSecondaryButton(stringResource(Res.string.z88_open),
                        { viewModel.onIntent(AiStudioIntent.Weekend(true)) }, Modifier.fillMaxWidth(), enabled = !state.isBusy)
                    Text(stringResource(Res.string.coach_server), color = colors.muted, fontSize = 12.sp)
                    if (state.activeTab == AiStudioTab.STORY) {
                        Text(stringResource(Res.string.coach_pick), color = colors.ink, fontSize = 14.sp)
                        listOf(state.choices, storyLevels).forEachIndexed { index, values ->
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                values.forEach { value ->
                                    val selected = if (index == 0) value in state.picked else value == state.level
                                    androidx.compose.material3.FilterChip(
                                        selected = selected,
                                        onClick = {
                                            viewModel.onIntent(if (index == 0) AiStudioIntent.Pick(value) else AiStudioIntent.Level(value))
                                        },
                                        enabled = !state.isBusy && (index == 1 || selected || state.picked.size < 6),
                                        label = { BidiText(value) },
                                    )
                                }
                            }
                        }
                    }
                    if (state.isBusy) {
                        VajehbanSecondaryButton(stringResource(Res.string.ai_cancel), { viewModel.onIntent(AiStudioIntent.CancelRequest) })
                    } else {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(state.consent, role = Role.Checkbox) {
                                viewModel.onIntent(AiStudioIntent.Consent(it))
                            }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            androidx.compose.material3.Checkbox(state.consent, onCheckedChange = null)
                            Text(stringResource(Res.string.ai_permission), color = colors.muted, fontSize = 13.sp)
                        }
                    }
                    if (state.requestFailed) Text(stringResource(Res.string.ai_error), color = colors.error)
                    if (state.noWords) Text(stringResource(Res.string.ai_no_words), color = colors.muted)
                }
                when (state.activeTab) {
                    AiStudioTab.ROLEPLAY -> {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.scenarios.forEach { sc ->
                                val active = state.selectedScenario.id == sc.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) colors.aiVioletTint else colors.card)
                                        .border(1.dp, if (active) colors.aiViolet else colors.border, RoundedCornerShape(10.dp))
                                        .selectable(active, role = Role.Tab) { viewModel.onIntent(AiStudioIntent.SelectScenario(sc)) }
                                        .heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("${sc.title} (${sc.level})", color = if (active) colors.aiViolet else colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        VajehbanSecondaryButton(stringResource(Res.string.z88_cafe), onVoiceChallenge, Modifier.fillMaxWidth())
                        val expanded = remember(state.selectedScenario.id) { mutableStateOf(false) }
                        VajehbanCard(Modifier.fillMaxWidth(), onClick = { expanded.value = !expanded.value }) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(VajehbanIcons.Chat, null, tint = colors.brand)
                                Column(Modifier.weight(1f)) {
                                    Text(state.selectedScenario.title, color = colors.ink, fontWeight = FontWeight.Bold)
                                    Text(state.selectedScenario.level + " · " + stringResource(Res.string.r45_goals),
                                        color = colors.muted, fontSize = 13.sp)
                                }
                                Icon(VajehbanIcons.Next, stringResource(Res.string.r45_goals), tint = colors.brand)
                            }
                            if (expanded.value) state.selectedScenario.goals.forEachIndexed { index, goal ->
                                val done = index in state.completedGoals
                                Text((if (done) "☑ " else "☐ ") + goal,
                                    color = if (done) colors.successText else colors.ink)
                            }
                        }
                        state.messages.forEach { msg ->
                            val translation = remember(state.selectedScenario.id, msg) { mutableStateOf(false) }
                            val corrected = !msg.correctionFa.isNullOrBlank()
                            Column(Modifier.align(if (msg.isUser) Alignment.Start else Alignment.End)
                                .fillMaxWidth(if (msg.isUser) 0.84f else 1f)
                                .background(if (msg.isUser) colors.primary else if (corrected) colors.mint else colors.surface,
                                    RoundedCornerShape(18.dp)).padding(14.dp)) {
                                BidiText(msg.textDe, Modifier.fillMaxWidth(), color = if (msg.isUser) colors.inverse else colors.ink,
                                    fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                if (translation.value) msg.textFa?.let { Text(it, color = colors.ink) }
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    if (!msg.textFa.isNullOrBlank()) {
                                        androidx.compose.material3.TextButton({ translation.value = !translation.value }) {
                                            Text(stringResource(if (translation.value) Res.string.r45_hide else Res.string.r45_fa), color = colors.brand)
                                        }
                                    }
                                    Spacer(Modifier.weight(1f))
                                    IconButton({ viewModel.onIntent(AiStudioIntent.Speak(msg.textDe)) }) {
                                        Icon(VajehbanIcons.Speaker, stringResource(Res.string.l42_read),
                                            tint = if (msg.isUser) colors.inverse else colors.brand)
                                    }
                                }
                            }
                            msg.correctionFa?.takeIf { it.isNotBlank() }?.let {
                                Text(it, Modifier.fillMaxWidth().background(colors.mint, RoundedCornerShape(16.dp)).padding(14.dp),
                                    color = colors.successText)
                            }
                        }
                        Text(stringResource(Res.string.coach_server), color = colors.muted, fontSize = 12.sp)
                        if (state.requestFailed) Text(stringResource(Res.string.ai_error), color = colors.error)
                    }

                    AiStudioTab.WRITING -> {
                        VajehbanCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(Res.string.z82_words, state.writingText.split(Regex("\\s+")).count { it.isNotBlank() }.toFa()), Modifier.weight(1f), color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(colors.brandTint)
                                        .clickable { viewModel.onIntent(AiStudioIntent.ToggleRegister) }.padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text(stringResource(if (state.formalRegister) Res.string.z82_sie else Res.string.z82_du), color = colors.brand, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            VajehbanTextField(
                                value = state.writingText,
                                onValueChange = { viewModel.onIntent(AiStudioIntent.WritingChanged(it)) },
                                placeholder = stringResource(Res.string.z82_draft),
                                inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 152.dp),
                                singleLine = false,
                            )
                            if (state.beforeRewrite != null) {
                                VajehbanSecondaryButton(stringResource(Res.string.coach_restore_draft),
                                    { viewModel.onIntent(AiStudioIntent.UndoRewrite) }, Modifier.fillMaxWidth())
                            }
                            Spacer(Modifier.height(10.dp))
                            VajehbanPrimaryButton(
                                text = stringResource(Res.string.z82_action0),
                                onClick = { viewModel.onIntent(AiStudioIntent.AnalyzeWriting) },
                                enabled = state.writingText.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (state.writingRewrite != null) {
                            state.correction?.let { correction ->
                                VajehbanCard(Modifier.fillMaxWidth(), radius = 20.dp, backgroundColor = colors.danger, borderColor = colors.danger) {
                                    Text(stringResource(Res.string.writing_original), color = colors.error, fontSize = 13.sp)
                                    BidiText(state.writingText, Modifier.fillMaxWidth(), color = colors.error, fontSize = 19.sp)
                                }
                                VajehbanCard(Modifier.fillMaxWidth(), radius = 20.dp, backgroundColor = colors.mint, borderColor = colors.mint) {
                                    Text(stringResource(Res.string.writing_corrected), color = colors.success, fontSize = 13.sp)
                                    BidiText(correction.revised, Modifier.fillMaxWidth(), color = colors.success, fontSize = 19.sp)
                                }
                                if (correction.articleChanged) Text(stringResource(Res.string.case_hint), color = colors.ink, fontSize = 15.sp)
                                if (correction.verbChanged) Text(stringResource(Res.string.polite_hint), color = colors.ink, fontSize = 15.sp)
                                VajehbanSecondaryButton(
                                    stringResource(if (state.correctionSave == MemorySave.Saved) Res.string.case_saved else Res.string.case_to_card),
                                    { viewModel.onIntent(AiStudioIntent.SaveCorrection) }, Modifier.fillMaxWidth(),
                                    enabled = state.correctionSave != MemorySave.Saved && state.correctionSave != MemorySave.Saving,
                                )
                                if (state.correctionSave == MemorySave.Failed) Text(stringResource(Res.string.case_failed), color = colors.error)
                            }
                            VajehbanCard(backgroundColor = colors.successTint, borderColor = colors.success.copy(alpha = 0.3f)) {
                                Text(stringResource(Res.string.ai_local), color = colors.successText, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(6.dp))
                                if (state.writingIssues.isEmpty() && state.correction == null) Text(stringResource(Res.string.ai_no_issues), color = colors.ink)
                                state.writingIssues.forEach { Text(it, color = colors.textPrimary, fontSize = 12.sp, lineHeight = 20.sp) }
                                state.writingRewrite?.let { rw ->
                                    Spacer(Modifier.height(10.dp))
                                    Text(stringResource(Res.string.ai_rewrite), color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    BidiText(rw, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 16.sp)
                                    if (rw != state.writingText) VajehbanSecondaryButton(
                                        stringResource(Res.string.z82_apply),
                                        { viewModel.onIntent(AiStudioIntent.ApplyRewrite) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }

                    AiStudioTab.STORY -> {
                        VajehbanCard(backgroundColor = colors.aiVioletTint, borderColor = colors.aiViolet.copy(alpha = 0.3f)) {
                            Text(stringResource(Res.string.coach_story), color = colors.aiViolet, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(6.dp))
                            Spacer(Modifier.height(10.dp))
                            VajehbanPrimaryButton(
                                text = stringResource(if (state.isBusy) Res.string.coach_wait else Res.string.coach_make),
                                enabled = state.consent && state.picked.isNotEmpty() && !state.isBusy,
                                onClick = { viewModel.onIntent(AiStudioIntent.GeneratePersonalizedStory) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        state.generatedStoryDe?.let { de ->
                            VajehbanCard {
                                Text(stringResource(Res.string.z82_used, state.storyWordsUsed.joinToString(" · ")), color = colors.brand, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                BidiText(de, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(8.dp))
                                Text(state.generatedStoryFa.orEmpty(), color = colors.textSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(10.dp))
                                VajehbanSecondaryButton(text = stringResource(Res.string.z82_action1), onClick = { viewModel.onIntent(AiStudioIntent.Speak(de)) })
                            }
                        }
                    }

                    AiStudioTab.SCANNER -> if (!reviewing) {
                        if (state.scanSave == MemorySave.Saved) {
                            Text(stringResource(Res.string.scan_done), color = colors.successText, fontWeight = FontWeight.Bold)
                        }
                        VajehbanCard {
                            Text(stringResource(if (onPickScan == null) Res.string.ai_scan else Res.string.scan_short), color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(6.dp))
                            Text(stringResource(if (onPickScan == null) Res.string.z82_action9 else Res.string.scan_info),
                                color = colors.textSecondary, fontSize = 12.sp)
                            if (onPickScan != null && state.scannerRawText.isBlank()) {
                                Spacer(Modifier.height(8.dp))
                                VajehbanPrimaryButton(stringResource(Res.string.scan_pick), {
                                    onPickScan { result -> viewModel.onIntent(AiStudioIntent.ScannedImage(result)) }
                                }, Modifier.fillMaxWidth())
                            }
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(
                                value = state.scannerRawText,
                                onValueChange = { viewModel.onIntent(AiStudioIntent.ScannerTextChanged(it)) },
                                placeholder = stringResource(Res.string.z82_action10),
                                singleLine = false,
                                inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                            )
                            Text(stringResource(if (state.scanEmpty) Res.string.scan_no_results else Res.string.scan_limit),
                                color = if (state.scanEmpty) colors.error else colors.muted, fontSize = 13.sp)
                            if (onUseBookText != null) {
                                Spacer(Modifier.height(8.dp))
                                VajehbanPrimaryButton(stringResource(Res.string.book_send),
                                    { onUseBookText(state.scannerRawText) }, Modifier.fillMaxWidth(),
                                    enabled = state.scannerRawText.isNotBlank())
                            }
                            Spacer(Modifier.height(8.dp))
                            VajehbanPrimaryButton(
                                text = stringResource(Res.string.z82_action2),
                                onClick = { viewModel.onIntent(AiStudioIntent.ExtractWordsFromScan) },
                                enabled = state.scannerRawText.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(Res.string.scan_text), Modifier.weight(1f), color = colors.ink,
                                fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            androidx.compose.material3.TextButton({ viewModel.onIntent(AiStudioIntent.EditScan) }, enabled = !saving) {
                                Text(stringResource(Res.string.scan_edit), color = colors.brand)
                            }
                        }
                        VajehbanCard(Modifier.fillMaxWidth(), radius = 20.dp) {
                            BidiText(state.scannerRawText, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 19.sp)
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(Res.string.scan_results), Modifier.weight(1f), color = colors.ink,
                                fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text(stringResource(Res.string.scan_total, state.scannedWords.size.toFa()), color = colors.brand)
                        }
                        state.scannedWords.forEach { word ->
                            val term = listOfNotNull(word.article, word.de).joinToString(" ")
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                .background(if (word.selected) colors.surface else colors.secondary)
                                .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Row(Modifier.weight(1f).heightIn(min = 48.dp)
                                    .toggleable(word.selected, enabled = !saving, role = Role.Checkbox) {
                                        viewModel.onIntent(AiStudioIntent.ToggleScannedWord(word.de))
                                    }, verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (word.selected) Icon(VajehbanIcons.Check, null, tint = colors.brand)
                                    Text(word.fa.ifBlank { stringResource(Res.string.ai_meaning) },
                                        Modifier.weight(1f), color = colors.muted, fontSize = 14.sp)
                                    BidiText(term, Modifier.weight(1f), color = if (word.selected) colors.ink else colors.muted,
                                        fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                }
                                IconButton({ viewModel.onIntent(AiStudioIntent.Speak(term)) }) {
                                    Icon(VajehbanIcons.Speaker, stringResource(Res.string.scan_play, term), tint = colors.brand)
                                }
                            }
                            if (state.editingMeanings && !saving) {
                                VajehbanTextField(word.fa, { viewModel.onIntent(AiStudioIntent.Meaning(word.de, it)) },
                                    stringResource(Res.string.ai_meaning))
                            }
                        }
                        androidx.compose.material3.TextButton({ viewModel.onIntent(AiStudioIntent.EditMeanings) }, enabled = !saving) {
                            Text(stringResource(if (state.editingMeanings) Res.string.scan_finish else Res.string.scan_modify))
                        }
                    }

                    AiStudioTab.TOOLS -> {
                        Text(stringResource(Res.string.coach_limit), color = colors.muted, fontSize = 13.sp)
                        VajehbanCard {
                            Text(stringResource(Res.string.z82_action4), color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            VajehbanTextField(
                                value = state.toolWordInput,
                                onValueChange = { viewModel.onIntent(AiStudioIntent.ToolInputChanged(it)) },
                                placeholder = stringResource(Res.string.z82_action5),
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VajehbanSecondaryButton(stringResource(Res.string.z82_action6), { viewModel.onIntent(AiStudioIntent.GenerateMnemonic) }, modifier = Modifier.weight(1f))
                                VajehbanSecondaryButton(stringResource(Res.string.z82_action7), { viewModel.onIntent(AiStudioIntent.AnalyzeSyntax) }, modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            VajehbanPrimaryButton(stringResource(Res.string.z82_action8), { viewModel.onIntent(AiStudioIntent.GenerateWeeklyDigest) }, modifier = Modifier.fillMaxWidth())
                        }
                        state.mnemonicTerm?.let { term ->
                            if (term.equals("Bahnhof", true) || term.equals("Hauptbahnhof", true)) {
                                SceneImage(Res.drawable.vb_scene_05, 213.dp)
                            }
                            BidiText(term, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            VajehbanTextField(state.memoryImage, { viewModel.onIntent(AiStudioIntent.ImageChanged(it)) },
                                stringResource(Res.string.z88_image), singleLine = false)
                            VajehbanPrimaryButton(
                                text = stringResource(when (state.memorySave) {
                                    MemorySave.Saved -> Res.string.memory_saved
                                    MemorySave.Saving -> Res.string.memory_saving
                                    else -> Res.string.memory_save
                                }),
                                enabled = state.memoryImage.isNotBlank() && state.memorySave != MemorySave.Saving &&
                                    state.memorySave != MemorySave.Saved,
                                onClick = { viewModel.onIntent(AiStudioIntent.SaveMemory) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(stringResource(Res.string.memory_save_scope), color = colors.muted, fontSize = 13.sp)
                            if (state.memorySave == MemorySave.Missing || state.memorySave == MemorySave.Failed) {
                                Text(stringResource(if (state.memorySave == MemorySave.Missing)
                                    Res.string.memory_missing else Res.string.memory_failed), color = colors.error)
                            }
                        }
                        state.syntaxGroups.forEach { phrase ->
                            VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.mint,
                                onClick = { viewModel.onIntent(AiStudioIntent.Speak(phrase)) }) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    BidiText(phrase, Modifier.weight(1f), color = colors.ink,
                                        fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), tint = colors.brand)
                                }
                            }
                        }
                        state.toolResultFa?.let { res ->
                            VajehbanCard(backgroundColor = colors.aiVioletTint, borderColor = colors.aiViolet.copy(alpha = 0.25f)) {
                                res.lines().filter(String::isNotBlank).forEach { line ->
                                    val pair = line.split("  ·  ", limit = 2)
                                    if (pair.size == 2) {
                                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                            Text(pair.last(), Modifier.weight(1f), color = colors.brand)
                                            BidiText(pair.first(), Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.Bold)
                                        }
                                    } else Text(line, color = colors.ink, fontSize = 14.sp, lineHeight = 22.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            if (reviewing) {
                val selected = state.scannedWords.filter { it.selected }
                Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 28.dp)) {
                    if (state.scanSave == MemorySave.Failed) Text(stringResource(Res.string.scan_fail), color = colors.error)
                    VajehbanPrimaryButton(
                        text = when (state.scanSave) {
                            MemorySave.Saving -> stringResource(Res.string.memory_saving)
                            MemorySave.Failed -> stringResource(Res.string.rv_retry)
                            else -> stringResource(Res.string.scan_add, selected.size.toFa())
                        },
                        enabled = !saving && selected.isNotEmpty() && selected.none { it.fa.isBlank() },
                        onClick = { viewModel.onIntent(AiStudioIntent.SaveScannedWordsToBag) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (chat) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
                    VajehbanTextField(state.chatInput, { viewModel.onIntent(AiStudioIntent.ChatInputChanged(it)) },
                        stringResource(Res.string.r45_reply), inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                    if (state.chatInput.isNotBlank() && !state.isBusy) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(state.consent, role = Role.Checkbox) {
                                viewModel.onIntent(AiStudioIntent.Consent(it))
                            }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            androidx.compose.material3.Checkbox(state.consent, onCheckedChange = null)
                            Text(stringResource(Res.string.ai_permission), color = colors.muted, fontSize = 13.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VajehbanSecondaryButton(stringResource(Res.string.r45_hint), { viewModel.onIntent(AiStudioIntent.UseHint) },
                            Modifier.weight(1f), height = 46.dp, enabled = !state.isBusy)
                        VajehbanPrimaryButton(stringResource(if (state.isBusy) Res.string.ai_cancel else Res.string.r45_send),
                            { viewModel.onIntent(if (state.isBusy) AiStudioIntent.CancelRequest else AiStudioIntent.SendChat) },
                            Modifier.weight(1f), enabled = state.isBusy || (state.consent && state.chatInput.isNotBlank()), height = 46.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekendReading(answer: Boolean?, send: (AiStudioIntent) -> Unit) {
    val c = VajehbanTheme.colors
    val body = stringResource(Res.string.z88_de)
    SceneImage(Res.drawable.vb_scene_02, 194.dp)
    Text(stringResource(Res.string.z88_source), color = c.muted, fontSize = 13.sp)
    BidiText(body, Modifier.fillMaxWidth(), color = c.ink, fontSize = 18.sp)
    Text(stringResource(Res.string.z88_fa), color = c.muted)
    VajehbanSecondaryButton(stringResource(Res.string.z82_action1), { send(AiStudioIntent.Speak(body)) }, Modifier.fillMaxWidth())
    Text(stringResource(Res.string.z88_question), color = c.ink, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(Res.string.z88_boat, Res.string.z88_bus).forEach { label ->
            VajehbanSecondaryButton(stringResource(label), { send(AiStudioIntent.WeekendAnswer(label == Res.string.z88_boat)) },
                Modifier.weight(1f))
        }
    }
    if (answer != null) Text(stringResource(if (answer) Res.string.exam_hit else Res.string.exam_miss),
        color = if (answer) c.successText else c.error)
    VajehbanPrimaryButton(stringResource(Res.string.coach_story_title), { send(AiStudioIntent.Weekend(false)) }, Modifier.fillMaxWidth())
}
