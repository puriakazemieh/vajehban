package com.kazemieh.vajehban.feature.addword.ui

import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.horizontalScroll
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.generated.resources.add_word_title
import com.kazemieh.vajehban.designsystem.generated.resources.save
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddWordScreen(
    importOnly: Boolean = false,
    startBulk: Boolean = false,
    onPickWords: (((String) -> Unit) -> Unit)? = null,
    initialDest: String = "leitner",
    onNavigateBack: () -> Unit,
    onShowToast: (String) -> Unit,
    onSpeak: (String) -> Unit,
    viewModel: AddWordViewModel = koinViewModel(key = if (importOnly) "anki" else if (startBulk) "csv-$initialDest" else "add-$initialDest"),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    val spacing = VajehbanTheme.spacing

    LaunchedEffect(initialDest, startBulk, importOnly) {
        viewModel.setInitialDestination(initialDest)
        if (importOnly || startBulk) viewModel.onIntent(AddWordIntent.SetTab(AddWordTab.BULK))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            effect.dispatch(onSpeak, onShowToast, onNavigateBack)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            val manual = !importOnly && state.activeTab == AddWordTab.MANUAL
            val preview = state.preview
            val count = if (state.pasted.isBlank() && !importOnly) state.selectedBulkDe.size else preview.words.size
            com.kazemieh.vajehban.designsystem.components.DetailHeading(
                title = stringResource(when {
                    importOnly -> Res.string.wid_anki
                    manual -> Res.string.b36_new
                    else -> Res.string.b36_import
                }),
                onBack = { viewModel.onIntent(AddWordIntent.Close) },
                action = if (manual) stringResource(if (state.extra) Res.string.dict_less else Res.string.dict_more) else null,
                onAction = { viewModel.onIntent(AddWordIntent.ToggleExtra) },
            )
            androidx.compose.runtime.key(manual) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.pagePadding, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (importOnly && !preview.isWordBackup) {
                    Text(stringResource(Res.string.wid_file_help), color = colors.muted)
                    com.kazemieh.vajehban.designsystem.components.VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                        val defaults = listOf(Res.string.z109_front, Res.string.z109_back, Res.string.z109_extra)
                        val targets = listOf(Res.string.b36_de, Res.string.b36_fa, Res.string.b36_sentence)
                        val order = listOf(state.columns.german, state.columns.persian, state.columns.example)
                        val count = maxOf(defaults.size, state.preview.columnCount, order.max() + 1)
                        val sources = (0 until count).map { index ->
                            if (index < defaults.size) stringResource(defaults[index])
                            else stringResource(Res.string.z134_column, (index + 1).toFa())
                        }
                        targets.forEachIndexed { target, label ->
                            val menu = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                            val columnInput = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
                            Box {
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                        .clickable(enabled = !state.isSaving && !state.saveFailed, role = Role.Button) {
                                            columnInput.value = (order[target] + 1).toFa()
                                            menu.value = true
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(stringResource(label), Modifier.weight(1f), color = colors.brand)
                                    BidiText(sources[order[target]], color = colors.ink, fontWeight = FontWeight.Bold)
                                    androidx.compose.material3.Icon(VajehbanIcons.Next, null, tint = colors.muted)
                                }
                                if (count > 32 && menu.value) {
                                    val source = columnInput.value.mapNotNull { it.digitToIntOrNull() }
                                        .joinToString("").toIntOrNull()?.minus(1)
                                    val valid = source != null && source in 0 until count
                                    androidx.compose.material3.AlertDialog(
                                        onDismissRequest = { menu.value = false },
                                        title = { Text(stringResource(label)) },
                                        text = {
                                            androidx.compose.material3.OutlinedTextField(
                                                value = columnInput.value,
                                                onValueChange = { columnInput.value = it.filter(Char::isDigit).take(3) },
                                                label = { Text(stringResource(Res.string.anki_column_number, count.toFa())) },
                                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                                                ),
                                                singleLine = true,
                                            )
                                        },
                                        confirmButton = {
                                            androidx.compose.material3.TextButton({
                                                val selected = source ?: return@TextButton
                                                menu.value = false
                                                viewModel.onIntent(AddWordIntent.MapColumn(target, selected))
                                            }, enabled = valid) { Text(stringResource(Res.string.anki_map_column)) }
                                        },
                                        dismissButton = {
                                            androidx.compose.material3.TextButton({ menu.value = false }) {
                                                Text(stringResource(Res.string.nt_cancel))
                                            }
                                        },
                                    )
                                }
                                androidx.compose.material3.DropdownMenu(menu.value && count <= 32, { menu.value = false }) {
                                    sources.forEachIndexed { source, name ->
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = { BidiText(name, color = colors.ink) },
                                            enabled = source != order[target],
                                            onClick = {
                                                menu.value = false
                                                viewModel.onIntent(AddWordIntent.MapColumn(target, source))
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (!importOnly) Row(
                    modifier = Modifier.selectableGroup().fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    listOf(AddWordTab.MANUAL to stringResource(Res.string.b36_manual), AddWordTab.BULK to stringResource(Res.string.b36_bulk)).forEach { (tab, label) ->
                        val active = state.activeTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (active) colors.primary else colors.secondary)
                                .selectable(active, role = Role.Tab) { viewModel.onIntent(AddWordIntent.SetTab(tab)) }
                                .heightIn(min = 48.dp).padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) colors.inverse else colors.ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                if (state.saveFailed) Text(
                    if (state.completedCount > 0) stringResource(Res.string.bulk_partial, state.completedCount.toFa())
                    else stringResource(Res.string.wid_failed), color = colors.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                )
                if (manual) {
                    FieldLabel(stringResource(Res.string.b36_de))
                    VajehbanTextField(state.german, { viewModel.onIntent(AddWordIntent.GermanChanged(it)) },
                        stringResource(Res.string.wid_term), modifier = Modifier.heightIn(max = 112.dp), singleLine = false, inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                        trailingAction = { DraftPronunciation(state.german, viewModel::onIntent) })
                    FieldLabel(stringResource(Res.string.b36_fa))
                    VajehbanTextField(state.persian, { viewModel.onIntent(AddWordIntent.PersianChanged(it)) },
                        stringResource(Res.string.b36_fa), fieldIcon = VajehbanIcons.Pencil)
                    FieldLabel(stringResource(Res.string.b36_sentence))
                    VajehbanTextField(state.exampleDe, { viewModel.onIntent(AddWordIntent.ExampleChanged(it)) },
                        stringResource(Res.string.b36_sentence), modifier = Modifier.heightIn(max = 144.dp), singleLine = false, fieldIcon = VajehbanIcons.Chat, inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                    if (state.extra) {
                        // Article selector (der / die / das)
                        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("der", "die", "das").forEach { art ->
                                val selected = state.selectedArticle == art
                                val artColor = colors.genderColor(art)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(if (selected) artColor.copy(alpha = 0.16f) else colors.card)
                                        .border(1.5.dp, if (selected) artColor else colors.border, RoundedCornerShape(13.dp))
                                        .selectable(selected, role = Role.RadioButton) { viewModel.onIntent(AddWordIntent.ArticleSelected(art)) }
                                        .heightIn(min = 48.dp).padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BidiText(art, color = if (selected) artColor else colors.textSecondary, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        VajehbanTextField(
                            value = state.mnemonic,
                            onValueChange = { viewModel.onIntent(AddWordIntent.MnemonicChanged(it)) },
                            placeholder = stringResource(Res.string.b36_mnemonic),
                        )
                        VajehbanTextField(
                            value = state.tagInput,
                            onValueChange = { viewModel.onIntent(AddWordIntent.TagChanged(it)) },
                            placeholder = stringResource(Res.string.b36_tags),
                        )

                    }
                } else {
                    if (!importOnly) Text(stringResource(Res.string.b36_hint), color = colors.muted, fontSize = 15.sp)
                    VajehbanTextField(
                        state.pasted, { viewModel.onIntent(AddWordIntent.Paste(it)) },
                        stringResource(Res.string.bulk_hint), modifier = Modifier.height(210.dp), singleLine = false,
                        inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                    )
                    if (onPickWords != null) VajehbanSecondaryButton(
                        stringResource(if (importOnly) Res.string.wid_file else Res.string.b36_file),
                        { onPickWords { viewModel.onIntent(AddWordIntent.Paste(it)) } },
                        Modifier.fillMaxWidth(), enabled = !state.isSaving, height = 54.dp, radius = 16.dp,
                    )
                    if (state.pasted.isNotBlank()) {
                        com.kazemieh.vajehban.designsystem.components.VajehbanCard(Modifier.fillMaxWidth(),
                            radius = 18.dp, borderColor = colors.surface) {
                            Text(stringResource(Res.string.bulk_report, preview.words.size.toFa(),
                                preview.duplicateLines.size.toFa(), preview.invalidLines.size.toFa()),
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                color = if (preview.invalidLines.isEmpty()) colors.success else colors.error)
                            if (preview.invalidLines.isNotEmpty()) {
                                Text(stringResource(Res.string.bulk_invalid_lines,
                                    preview.invalidLines.take(8).joinToString("، ") { it.toFa() }), color = colors.error)
                            }
                        }
                    }
                }
                val box = state.destination == WordDestination.LEITNER
                com.kazemieh.vajehban.designsystem.components.VajehbanCard(
                    Modifier.fillMaxWidth(), radius = 18.dp, borderColor = colors.surface,
                    onClick = { viewModel.onIntent(AddWordIntent.SetDestination(
                        if (box) WordDestination.BAG else WordDestination.LEITNER)) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        androidx.compose.material3.Icon(if (box) VajehbanIcons.Layers else VajehbanIcons.Backpack,
                            null, tint = colors.brand)
                        Column(Modifier.weight(1f)) {
                            FieldLabel(stringResource(Res.string.b36_target))
                            Text(stringResource(if (box) Res.string.home_leitner_title else Res.string.home_wordbag_title),
                                color = colors.muted, fontSize = 13.sp)
                        }
                        androidx.compose.material3.Icon(VajehbanIcons.Next, null, tint = colors.muted)
                    }
                }
                if (!manual && preview.isWordBackup) {
                    Text(stringResource(Res.string.word_backup_restore_note), color = colors.muted)
                }
                if (!manual && state.pasted.isNotBlank()) {
                    preview.words.take(10).forEach { word ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(word.fa, Modifier.weight(1f), color = colors.ink)
                            BidiText(listOfNotNull(word.article, word.de).joinToString(" "), Modifier.weight(1f), color = colors.brand)
                        }
                        if (importOnly) word.exampleDe?.let { example ->
                            BidiText(example, Modifier.fillMaxWidth(), color = colors.muted)
                        }
                    }
                } else if (!manual && !importOnly) {
                    Text(stringResource(Res.string.bulk_catalog), color = colors.ink)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.bulkCandidates.map { it.category }.distinct().forEach { cat ->
                            val selected = state.selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(if (selected) colors.primary else colors.card)
                                    .border(1.dp, if (selected) colors.brand else colors.border, RoundedCornerShape(13.dp))
                                    .clickable { viewModel.onIntent(AddWordIntent.CategorySelected(cat)) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text(cat, color = if (selected) colors.inverse else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    state.filteredCandidates.forEach { item ->
                        val checked = item.de in state.selectedBulkDe
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (checked) colors.brandTint else colors.card)
                                .border(1.dp, if (checked) colors.brand else colors.border, RoundedCornerShape(14.dp))
                                .toggleable(checked, role = Role.Checkbox) { viewModel.onIntent(AddWordIntent.ToggleBulkItem(item.de)) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(if (checked) "☑" else "☐", color = if (checked) colors.brand else colors.textMuted, fontSize = 16.sp)
                            item.article?.let { GenderBadge(it) }
                            BidiText(item.de, color = colors.textPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(item.fa, color = colors.textSecondary, fontSize = 13.sp)
                        }
                    }

                }
            }
            }
            VajehbanPrimaryButton(
                text = if (manual) stringResource(Res.string.b36_save) else stringResource(Res.string.bulk_submit, count.toFa()),
                onClick = { viewModel.onIntent(if (manual) AddWordIntent.SaveManual else AddWordIntent.SaveBulk) },
                enabled = !state.isSaving && (if (manual) state.canSaveManual else count > 0 && preview.invalidLines.isEmpty()),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
internal fun DraftPronunciation(term: String, send: (AddWordIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    androidx.compose.material3.IconButton({ send(AddWordIntent.Pronounce) }, enabled = term.isNotBlank()) {
        androidx.compose.material3.Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak),
            tint = if (term.isNotBlank()) colors.brand else colors.muted)
    }
}

@Composable
private fun FieldLabel(label: String) {
    Text(label, color = VajehbanTheme.colors.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

private fun WordDestination.label() = when (this) {
    WordDestination.LEITNER -> Res.string.home_leitner_title
    WordDestination.BAG -> Res.string.home_wordbag_title
}

internal suspend fun AddWordEffect.dispatch(
    speak: (String) -> Unit,
    toast: (String) -> Unit,
    back: () -> Unit,
) {
    when (this) {
        is AddWordEffect.Pronounce -> speak(text)
        is AddWordEffect.SavedWord -> toast(getString(Res.string.add_word_saved, term, getString(destination.label())))
        is AddWordEffect.SavedBatch -> toast(getString(Res.string.add_batch_saved, count.toFa(), getString(destination.label())))
        AddWordEffect.NavigateBack -> back()
    }
}
