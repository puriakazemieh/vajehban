package com.kazemieh.vajehban.feature.notes.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.heightIn
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.designsystem.components.EmptyStateDashed
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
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
        state.deleteTarget?.let { id ->
            val dismiss = { viewModel.onIntent(NotesIntent.ConfirmDelete(null)) }
            androidx.compose.material3.AlertDialog(
                onDismissRequest = dismiss,
                title = { Text(stringResource(Res.string.nt_ask)) },
                confirmButton = {
                    androidx.compose.material3.TextButton({ viewModel.onIntent(NotesIntent.DeleteNote(id)) }) {
                        Text(stringResource(Res.string.nt_delete_yes), color = colors.error)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(dismiss) { Text(stringResource(Res.string.nt_cancel)) }
                },
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(
                title = stringResource(if (state.preview != null) Res.string.nt_preview else if (state.isEditing) Res.string.note_new else Res.string.explore_notes),
                onClose = { viewModel.onIntent(if (state.preview != null) NotesIntent.CancelCards else if (state.isEditing) NotesIntent.CancelEdit else NotesIntent.Close) },
                closeIcon = "›",
            )
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.preview != null) {
                    Text(state.preview!!.title, color = colors.ink, fontWeight = FontWeight.Bold)
                    Text(stringResource(if (state.candidates.isEmpty()) Res.string.nt_pattern else Res.string.nt_choose),
                        color = colors.muted)
                    state.candidates.forEachIndexed { index, (de, fa) ->
                        val pick = { viewModel.onIntent(NotesIntent.PickCard(index)) }
                        VajehbanCard(Modifier.fillMaxWidth(), onClick = pick) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Checkbox(index in state.chosen, { pick() }, enabled = !state.converting)
                                Column(Modifier.weight(1f)) {
                                    com.kazemieh.vajehban.designsystem.components.BidiText(de, color = colors.brand,
                                        fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                    Text(fa, color = colors.ink)
                                }
                            }
                        }
                    }
                    if (state.conversionFailed) Text(stringResource(Res.string.nt_error), color = colors.error)
                    VajehbanPrimaryButton(stringResource(Res.string.nt_make, state.chosen.size.toFa()),
                        { viewModel.onIntent(NotesIntent.SaveCards) }, Modifier.fillMaxWidth(),
                        enabled = !state.converting && state.chosen.isNotEmpty())
                    return@Column
                }
                if (!state.isEditing) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            VajehbanTextField(
                                value = state.searchQuery,
                                onValueChange = { viewModel.onIntent(NotesIntent.SearchChanged(it)) },
                                placeholder = stringResource(Res.string.note_search),
                            )
                        }
                        VajehbanPrimaryButton(
                            text = stringResource(Res.string.note_new),
                            onClick = { viewModel.onIntent(NotesIntent.StartNew) },
                            height = 48.dp,
                            radius = 12.dp,
                        )
                    }
                } else {
                    VajehbanCard {
                        Spacer(Modifier.height(8.dp))
                        VajehbanTextField(state.titleInput, { viewModel.onIntent(NotesIntent.TitleChanged(it)) }, stringResource(Res.string.note_title))
                        Spacer(Modifier.height(8.dp))
                        VajehbanTextField(
                            value = state.bodyInput,
                            modifier = Modifier.heightIn(min = 260.dp),
                            onValueChange = { viewModel.onIntent(NotesIntent.BodyChanged(it)) },
                            placeholder = "متن یادداشت... (برای ساخت خودکار کارت بنویس: Reise :: سفر)",
                            singleLine = false,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VajehbanPrimaryButton(
                                text = "ذخیره",
                                onClick = { viewModel.onIntent(NotesIntent.SaveNote) },
                                enabled = state.titleInput.isNotBlank() && state.bodyInput.isNotBlank(),
                                height = 44.dp,
                                modifier = Modifier.weight(1f),
                            )
                            VajehbanSecondaryButton(
                                text = "انصراف",
                                onClick = { viewModel.onIntent(NotesIntent.CancelEdit) },
                                height = 44.dp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (state.isEditing) return@Column
                if (state.filteredNotes.isEmpty() && state.searchQuery.isNotBlank()) {
                    Text(stringResource(Res.string.note_no_match), color = colors.muted)
                } else if (state.filteredNotes.isEmpty()) {
                    EmptyStateDashed(
                        message = "هنوز یادداشتی نساخته‌ای",
                        actionLabel = "＋ ساخت اولین یادداشت",
                        onAction = { viewModel.onIntent(NotesIntent.StartNew) },
                    )
                } else {
                    state.filteredNotes.forEach { note ->
                        VajehbanCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(note.title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                Text(
                                    text = "×",
                                    color = colors.error,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { viewModel.onIntent(NotesIntent.ConfirmDelete(note.id)) }.padding(4.dp),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(note.body, color = colors.textSecondary, fontSize = 13.sp, lineHeight = 21.sp)
                            Spacer(Modifier.height(10.dp))
                            VajehbanSecondaryButton(
                                text = stringResource(Res.string.nt_convert),
                                onClick = { viewModel.onIntent(NotesIntent.ConvertNoteToFlashcards(note)) },
                                height = 36.dp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
