package com.kazemieh.vajehban.designsystem.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class QuestionPart { Prompt }


/** Measure the real header and answers first. The prompt can grow beyond its
 * share for large type because the parent scrolls and the CTA is outside it. */
@Composable
fun QuestionColumn(
    minHeight: Dp,
    modifier: Modifier = Modifier,
    spacing: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier.fillMaxWidth()) { children, constraints ->
        val gap = spacing.roundToPx()
        val prompt = children.single { it.layoutId == QuestionPart.Prompt }
        val loose = constraints.copy(minHeight = 0, minWidth = 0)
        val others = children.filterNot { it === prompt }.associateWith { it.measure(loose) }
        val used = others.values.sumOf { it.height } + gap * others.size
        val card = prompt.measure(loose.copy(minHeight = (minHeight.roundToPx() - used).coerceAtLeast(0)))
        layout(constraints.maxWidth, used + card.height) {
            var y = 0
            for (child in children) {
                val item = if (child === prompt) card else others.getValue(child)
                item.placeRelative(0, y)
                y += item.height + gap
            }
        }
    }
}
