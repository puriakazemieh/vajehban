package com.kazemieh.vajehban.designsystem.components

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import com.kazemieh.vajehban.common.model.UserNote
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoteLinks(word: Word, notes: List<UserNote>) {
    val sources = remember(word.id, word.sourceRef, notes) {
        notes.filter { it.deletedAt == null && (word.id in it.linkedWordIds || word.sourceRef == "note:${it.id}") }
    }
    if (sources.isEmpty()) return
    var expanded by remember(word.id) { mutableStateOf(false) }
    val colors = VajehbanTheme.colors
    TextButton(onClick = { expanded = !expanded }) {
        Text(stringResource(Res.string.nt_source), color = colors.brand)
    }
    if (expanded) sources.forEach {
        Text(it.title, color = colors.ink)
        Text(it.body, color = colors.textMuted)
    }
}
