package com.kazemieh.vajehban.feature.library.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.isolateLtr
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

private val quotedGerman = Regex("«[^»]+»")

@Composable
internal fun ClipPracticePanel(practice: ClipPractice, selected: Int?, checked: Boolean, send: (LibraryIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Text(practice.prompt, color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        practice.options.forEachIndexed { index, answer ->
            Text(
                answer,
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape)
                    .background(if (index == selected) colors.lavender else colors.surface)
                    .selectable(index == selected, enabled = !checked, role = Role.RadioButton) {
                        send(LibraryIntent.ChooseClipAnswer(index))
                    }.padding(12.dp),
                color = colors.ink,
            )
        }
    }
    if (checked) {
        val correct = selected == practice.correctIndex
        Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(if (correct) Res.string.clip_answer_correct else Res.string.clip_answer_incorrect),
                color = if (correct) colors.success else colors.error, fontWeight = FontWeight.Bold)
            val explanation = remember(practice.explanation) {
                quotedGerman.replace(practice.explanation) { isolateLtr(it.value) }
            }
            Text(explanation, color = colors.ink)
        }
        VajehbanSecondaryButton(stringResource(Res.string.drill_retry), { send(LibraryIntent.ResetClipAnswer) })
    } else {
        VajehbanPrimaryButton(stringResource(Res.string.drill_check), { send(LibraryIntent.CheckClipAnswer) },
            Modifier.fillMaxWidth(), enabled = selected != null)
    }
}
