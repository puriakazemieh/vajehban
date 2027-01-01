package com.kazemieh.vajehban.designsystem.components

import androidx.compose.material3.Text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import com.kazemieh.vajehban.common.model.UserNote
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoteLinks(word: Word, notes: List<UserNote>, onEdit: (UserNote) -> Unit) {
    val sources = remember(word.id, word.sourceRef, notes) {
        notes.filter { it.deletedAt == null && (word.id in it.linkedWordIds || word.sourceRef == "note:${it.id}") }
    }
    if (sources.isEmpty()) return
    var expanded by remember(word.id) { mutableStateOf(false) }
    val colors = VajehbanTheme.colors
    TextButton(onClick = { expanded = !expanded }) {
        Text(stringResource(Res.string.nt_source), color = colors.brand)
    }
    if (expanded) sources.forEach { note ->
        key(note.id) {
            TextButton(onClick = { onEdit(note) }) {
                Text(stringResource(Res.string.nt_open_source, note.title), color = colors.brand)
            }
            Text(remember(note.body) { noteParagraphs(note.body) }, color = colors.textMuted)
        }
    }
}

// Skia resolves Content once per layout paragraph. Give each original line its own range,
// using the paragraph boundary as the line break. Keeping a literal LF as well
// inserts an extra line on desktop. Only the read-only display uses this copy.
fun noteParagraphs(body: String): AnnotatedString = buildAnnotatedString {
    append(body.replace('\n', ' ').replace('\r', ' '))
    val style = ParagraphStyle(textDirection = TextDirection.Content)
    var start = 0
    while (start < body.length) {
        val newline = body.indexOf('\n', start)
        val end = if (newline < 0) body.length else newline + 1
        addStyle(style, start, end)
        start = end
    }
}
