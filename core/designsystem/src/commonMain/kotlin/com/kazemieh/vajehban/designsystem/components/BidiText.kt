package com.kazemieh.vajehban.designsystem.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit

private const val LRI = '\u2066'
private const val PDI = '\u2069'

/**
 * Wraps LTR German text or numeric ratios with Unicode LRI..PDI isolates
 * so mixed Persian (RTL) + German (LTR) strings render cleanly like HTML <bdi>.
 */
fun isolateLtr(text: String): String = "$LRI$text$PDI"

@Composable
fun BidiText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    forceLtr: Boolean = true,
    style: TextStyle = LocalTextStyle.current,
) {
    if (forceLtr) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = isolateLtr(text),
                modifier = modifier,
                color = color,
                fontSize = fontSize,
                fontWeight = fontWeight,
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = overflow,
                style = style,
            )
        }
    } else {
        Text(
            text = isolateLtr(text),
            modifier = modifier,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
            style = style,
        )
    }
}
