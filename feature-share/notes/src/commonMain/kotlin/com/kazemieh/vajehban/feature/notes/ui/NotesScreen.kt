package com.kazemieh.vajehban.feature.notes.ui

import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.heightIn
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import com.kazemieh.vajehban.designsystem.components.noteParagraphs
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.common.toFa
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NotesScreen(
    onNavigateBack: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: NotesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is NotesEffect.ShowToast -> onShowToast(eff.message)
                NotesEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        state.deleteTarget?.let { original ->
            val dismiss = { viewModel.onIntent(NotesIntent.ConfirmDelete(null)) }
            androidx.compose.material3.AlertDialog(
                onDismissRequest = dismiss,
                title = { Text(stringResource(Res.string.nt_ask)) },
                confirmButton = {
                    androidx.compose.material3.TextButton({ viewModel.onIntent(NotesIntent.DeleteNote(original.id)) }) {
                        Text(stringResource(Res.string.nt_delete_yes), color = colors.error)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(dismiss) { Text(stringResource(Res.string.nt_cancel)) }
                },
            )
        }
        val listScroll = rememberScrollState()
        androidx.compose.runtime.key(state.isEditing, state.preview?.id) {
            Column(modifier = Modifier.fillMaxSize().imePadding()) {
                DetailHeading(
                    title = stringResource(if (state.preview != null) Res.string.nt_preview else if (state.isEditing && state.editingNote != null) Res.string.v44_edit else if (state.isEditing) Res.string.note_new else Res.string.explore_notes),
                    onBack = { viewModel.onIntent(if (state.preview != null) NotesIntent.CancelCards else if (state.isEditing) NotesIntent.CancelEdit else NotesIntent.Close) },
                )
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(if (state.isEditing || state.preview != null) rememberScrollState() else listScroll)
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (state.preview != null) {
                        val source = requireNotNull(state.preview)
                        Text(source.title, color = colors.ink, fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp, lineHeight = 32.sp)
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.surface) {
                            Text(androidx.compose.runtime.remember(source.body) { noteParagraphs(source.body) }, color = colors.ink, fontSize = 16.sp, lineHeight = 25.sp,
                                fontWeight = FontWeight.Medium, maxLines = 5,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                        Text(stringResource(if (state.candidates.isEmpty()) Res.string.nt_pattern else Res.string.nt_choose),
                            fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = colors.ink)
                        state.candidates.forEachIndexed { index, (de, fa) ->
                            VajehbanCard(
                                Modifier.fillMaxWidth().toggleable(
                                    value = index in state.chosen, enabled = !state.converting,
                                    role = androidx.compose.ui.semantics.Role.Checkbox,
                                    onValueChange = { viewModel.onIntent(NotesIntent.PickCard(index)) },
                                ),
                                backgroundColor = if (index in state.chosen) colors.lavender else colors.card,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    androidx.compose.material3.Checkbox(index in state.chosen, null, enabled = !state.converting)
                                    Column(Modifier.weight(1f).padding(end = 24.dp, top = 6.dp, bottom = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        com.kazemieh.vajehban.designsystem.components.BidiText(de, color = colors.brand,
                                            fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                                        Text(fa, color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                        if (state.candidates.isNotEmpty()) {
                            VajehbanCard(Modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 15.dp, vertical = 8.dp)) {
                                Row(Modifier.fillMaxWidth().toggleable(
                                    value = state.linkCards, enabled = !state.converting,
                                    role = androidx.compose.ui.semantics.Role.Switch,
                                    onValueChange = { viewModel.onIntent(NotesIntent.ToggleLink) },
                                ), verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(Res.string.nt_link), Modifier.weight(1f), color = colors.ink,
                                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    androidx.compose.material3.Switch(state.linkCards, null, enabled = !state.converting)
                                }
                            }
                            VajehbanCard(Modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp)) {
                                Row(Modifier.fillMaxWidth().clickable(enabled = !state.converting) {
                                    viewModel.onIntent(NotesIntent.ToggleBag)
                                }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (state.toBag) VajehbanIcons.Bag else VajehbanIcons.Layers, null,
                                        Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(colors.lavender).padding(9.dp), tint = colors.brand)
                                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                        Text(stringResource(Res.string.b36_target), color = colors.ink, fontWeight = FontWeight.Bold)
                                        Text(stringResource(if (state.toBag) Res.string.home_wordbag_title else Res.string.home_leitner_title),
                                            color = colors.muted, fontSize = 13.sp)
                                    }
                                    Icon(VajehbanIcons.ChevronBack, null, Modifier.rotate(180f), tint = colors.muted)
                                }
                            }
                        }
                        if (state.conversionFailed) Text(stringResource(Res.string.nt_error), color = colors.error)
                        return@Column
                    }
                    if (state.isEditing) {
                        val titleLabel = stringResource(Res.string.note_title)
                        val bodyLabel = stringResource(Res.string.note_body)
                        Text(titleLabel, color = colors.ink, fontWeight = FontWeight.Bold)
                        VajehbanTextField(state.titleInput, { viewModel.onIntent(NotesIntent.TitleChanged(it)) },
                            titleLabel, Modifier.semantics { contentDescription = titleLabel },
                            fieldIcon = VajehbanIcons.Pencil, cornerRadius = 16.dp)
                        Text(bodyLabel, color = colors.ink, fontWeight = FontWeight.Bold)
                        VajehbanTextField(state.bodyInput, { viewModel.onIntent(NotesIntent.BodyChanged(it)) },
                            bodyLabel, Modifier.fillMaxWidth().heightIn(min = 240.dp, max = 460.dp)
                                .semantics { contentDescription = bodyLabel }, singleLine = false, cornerRadius = 20.dp)
                        if (state.saveFailed) Text(stringResource(Res.string.v44_failed), color = colors.error,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive })
                    } else {
                        VajehbanTextField(state.searchQuery, { viewModel.onIntent(NotesIntent.SearchChanged(it)) },
                            stringResource(Res.string.note_search), search = true, clearLabel = stringResource(Res.string.dict_clear))
                        if (state.deleteConflict) Text(stringResource(Res.string.nt_changed_delete), color = colors.error)
                        if (state.deleteFailed) Text(stringResource(Res.string.nt_delete_error), color = colors.error)
                        val rows = state.filteredNotes
                        if (rows.isEmpty()) Text(stringResource(if (state.searchQuery.isBlank()) Res.string.v44_no_notes else Res.string.note_no_match),
                            color = colors.muted)
                        rows.forEachIndexed { index, note ->
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                                .background(if (index == 0) colors.lavender else colors.surface)
                                .clickable(role = androidx.compose.ui.semantics.Role.Button) { viewModel.onIntent(NotesIntent.Edit(note)) }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(note.title, Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                                    androidx.compose.material3.IconButton({ viewModel.onIntent(NotesIntent.ConfirmDelete(note.id)) }, Modifier.size(48.dp)) {
                                        Icon(VajehbanIcons.Trash, stringResource(Res.string.nt_delete), Modifier.size(18.dp), colors.muted)
                                    }
                                }
                                Text(androidx.compose.runtime.remember(note.body) { noteParagraphs(note.body) }, color = colors.ink, fontSize = 15.sp, lineHeight = 24.sp,
                                    maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(noteDate(note.updatedAt), Modifier.weight(1f), color = colors.brand, fontSize = 13.sp)
                                    androidx.compose.material3.TextButton({ viewModel.onIntent(NotesIntent.ConvertNoteToFlashcards(note)) },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text(stringResource(Res.string.nt_convert), color = colors.brand, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                if (state.preview != null) {
                    VajehbanPrimaryButton(stringResource(Res.string.nt_make, state.chosen.size.toFa()),
                        { viewModel.onIntent(NotesIntent.SaveCards) },
                        Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
                        enabled = !state.converting && state.chosen.isNotEmpty())
                }
                if (state.isEditing && state.preview == null) {
                    if (state.editConflict) Text(stringResource(Res.string.nt_changed_edit),
                        Modifier.padding(horizontal = 18.dp), color = colors.error)
                    Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        VajehbanPrimaryButton(stringResource(if (state.editConflict) Res.string.nt_copy else Res.string.save),
                            { viewModel.onIntent(if (state.editConflict) NotesIntent.SaveCopy else NotesIntent.SaveNote) },
                            Modifier.weight(1f), enabled = !state.saving && state.titleInput.isNotBlank() && state.bodyInput.isNotBlank())
                        VajehbanSecondaryButton(stringResource(Res.string.nt_cancel), { viewModel.onIntent(NotesIntent.CancelEdit) },
                            Modifier.weight(1f), height = 54.dp, enabled = !state.saving)
                    }
                }
                if (!state.isEditing && state.preview == null) {
                    VajehbanPrimaryButton(stringResource(Res.string.note_new), { viewModel.onIntent(NotesIntent.StartNew) },
                        Modifier.fillMaxWidth().padding(18.dp))
                }
            }
        }
    }
}

@Composable
private fun noteDate(millis: Long): String {
    if (millis <= 0) return ""
    val zone = TimeZone.currentSystemDefault()
    val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(zone).date
    val today = Clock.System.now().toLocalDateTime(zone).date
    return when ((today.toEpochDays() - date.toEpochDays()).toInt()) {
        0 -> stringResource(Res.string.v44_today)
        1 -> stringResource(Res.string.v44_yesterday)
        in 2..6 -> stringResource(Res.string.settings_week).split('،')
            .getOrNull((date.dayOfWeek.ordinal + 2) % 7) ?: date.toString().toFa()
        else -> date.toString().toFa()
    }
}
