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
import androidx.compose.ui.text.font.FontFamily
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.outfit_medium
import com.kazemieh.vajehban.designsystem.generated.resources.outfit_bold
import com.kazemieh.vajehban.designsystem.generated.resources.outfit_extrabold
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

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
    onTextLayout: ((androidx.compose.ui.text.TextLayoutResult) -> Unit)? = null,
) {
    val latin = text.any { it in 'A'..'Z' || it in 'a'..'z' } && text.none { it in '؀'..'ۿ' }
    val resolvedStyle = (if (latin) {
        style.copy(fontFamily = FontFamily(
            Font(Res.font.outfit_medium, FontWeight.Medium),
            Font(Res.font.outfit_bold, FontWeight.Bold),
            Font(Res.font.outfit_extrabold, FontWeight.ExtraBold),
        ))
    } else style).let { base ->
        // A large prompt can inherit the body style's shorter baseline distance.
        if (fontSize.isSp && base.lineHeight.isSp && base.lineHeight.value < fontSize.value * 1.2f) {
            base.copy(lineHeight = (fontSize.value * 1.2f).sp)
        } else base
    }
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
                style = resolvedStyle,
                onTextLayout = onTextLayout,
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
            style = resolvedStyle,
            onTextLayout = onTextLayout,
        )
    }
}
