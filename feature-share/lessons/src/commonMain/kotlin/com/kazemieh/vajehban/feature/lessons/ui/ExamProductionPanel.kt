package com.kazemieh.vajehban.feature.lessons.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExamProductionPanel(formId: String, speak: (String) -> Unit) {
    val task = examProductionPractice.getValue(formId)
    val colors = VajehbanTheme.colors
    var show by rememberSaveable(formId) { mutableStateOf(false) }
    var reveal by rememberSaveable(formId) { mutableStateOf(false) }
    var draft by rememberSaveable(formId) { mutableStateOf("") }

    VajehbanSecondaryButton(stringResource(if (show) Res.string.exam_practice_hide else Res.string.exam_practice_show),
        { show = !show }, Modifier.fillMaxWidth())
    if (show) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(Res.string.exam_practice_listening), color = colors.ink, fontWeight = FontWeight.Bold)
        BidiText(task.listeningQuestion, color = colors.ink)
        VajehbanSecondaryButton(stringResource(Res.string.review_speak),
            { speak(task.listeningText) }, Modifier.fillMaxWidth())
        if (reveal) {
            BidiText(task.listeningAnswer, color = colors.brand)
            BidiText(task.listeningText, color = colors.textSecondary)
        } else VajehbanSecondaryButton(stringResource(Res.string.exam_practice_reveal), { reveal = true }, Modifier.fillMaxWidth())
        Text(stringResource(Res.string.exam_practice_writing), color = colors.ink, fontWeight = FontWeight.Bold)
        BidiText(task.writingTask, color = colors.ink)
        VajehbanTextField(draft, { draft = it.take(2000) }, stringResource(Res.string.exam_practice_draft),
            singleLine = false, inputDirection = TextDirection.Ltr)
        Text(stringResource(Res.string.exam_practice_speaking), color = colors.ink, fontWeight = FontWeight.Bold)
        BidiText(task.speakingTask, color = colors.ink)
        Text(stringResource(Res.string.exam_practice_rubric), color = colors.muted)
    }
}
