package com.kazemieh.vajehban.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

/** A null correctIndex keeps results private, including after a blind exam answer. */
@Composable
fun AnswerChoice(
    index: Int,
    selectedIndex: Int?,
    correctIndex: Int?,
    enabled: Boolean,
    onSelect: () -> Unit,
    radio: Boolean = true,
    showLabel: Boolean = false,
    content: @Composable () -> Unit,
) {
    val c = VajehbanTheme.colors
    val selected = selectedIndex == index
    val right = correctIndex == index
    val wrong = correctIndex != null && selected && !right
    val background = when {
        right -> c.positive
        wrong -> c.danger
        selected -> c.lavender
        else -> c.surface
    }
    val stroke = when {
        right -> c.success
        wrong -> c.error
        selected -> c.brand
        else -> c.border
    }
    val label = when {
        right -> stringResource(Res.string.exam_hit)
        wrong -> stringResource(Res.string.exam_miss)
        else -> null
    }
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape).background(background)
            .border(if (selected || right) 2.dp else 1.dp, stroke, shape)
            .semantics { if (label != null) liveRegion = LiveRegionMode.Polite }
            .then(
                if (radio) Modifier.selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
                else Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onSelect)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(Modifier.padding(horizontal = 31.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            content()
            if (showLabel && label != null) Text(label, color = c.ink, fontSize = 13.sp)
        }
        val indicator = Modifier.align(Alignment.CenterEnd).size(21.dp)
        if (label != null) {
            Icon(if (right) VajehbanIcons.Checked else VajehbanIcons.Close,
                if (showLabel) null else label, indicator, stroke)
        } else if (radio) {
            Box(indicator.border(1.dp, if (selected) c.brand else c.muted, CircleShape)
                .padding(5.dp).background(if (selected) c.brand else Color.Transparent, CircleShape))
        }
    }
}
