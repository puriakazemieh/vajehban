package com.kazemieh.vajehban.designsystem.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.vazirmatn_bold
import com.kazemieh.vajehban.designsystem.generated.resources.vazirmatn_extrabold
import com.kazemieh.vajehban.designsystem.generated.resources.vazirmatn_medium
import com.kazemieh.vajehban.designsystem.generated.resources.vazirmatn_regular
import com.kazemieh.vajehban.designsystem.generated.resources.vazirmatn_semibold
import org.jetbrains.compose.resources.Font

@Immutable
data class VajehbanSpacing(
    val pagePadding: Dp = 18.dp,
    val sectionGap: Dp = 18.dp,
    val gridGap: Dp = 10.dp,
    val itemGap: Dp = 8.dp,
    val cardPadding: Dp = 16.dp,
    val heroRadius: Dp = 18.dp,
    val cardRadius: Dp = 16.dp,
    val statRadius: Dp = 14.dp,
    val chipRadius: Dp = 12.dp,
    val inputHeight: Dp = 48.dp,
    val ctaHeight: Dp = 52.dp,
    val searchHeight: Dp = 46.dp,
    val fabSize: Dp = 56.dp,
)

val LocalSpacing = staticCompositionLocalOf { VajehbanSpacing() }

@Composable
fun rememberVazirmatnFontFamily(): FontFamily = FontFamily(
    Font(Res.font.vazirmatn_regular, FontWeight.Normal),
    Font(Res.font.vazirmatn_medium, FontWeight.Medium),
    Font(Res.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(Res.font.vazirmatn_bold, FontWeight.Bold),
    Font(Res.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)

@Composable
fun vajehbanTypography(fontScale: Float = 1f): Typography {
    val family = rememberVazirmatnFontFamily()
    fun s(base: Int) = (base * fontScale).sp
    return Typography(
        displayLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = s(28), lineHeight = s(38)),
        displayMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = s(26), lineHeight = s(36)),
        displaySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = s(22), lineHeight = s(32)),
        headlineLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = s(24), lineHeight = s(34)),
        headlineMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = s(20), lineHeight = s(28)),
        headlineSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = s(18), lineHeight = s(26)),
        titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = s(19), lineHeight = s(26)),
        titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = s(16), lineHeight = s(24)),
        titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = s(14), lineHeight = s(22)),
        bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = s(15), lineHeight = s(24)),
        bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = s(14), lineHeight = s(22)),
        bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = s(12), lineHeight = s(19)),
        labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = s(14), lineHeight = s(20)),
        labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = s(12), lineHeight = s(16)),
        labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = s(11), lineHeight = s(15)),
    )
}

object VajehbanTheme {
    val colors: VajehbanColorPalette
        @Composable get() = LocalVajehbanColors.current

    val spacing: VajehbanSpacing
        @Composable get() = LocalSpacing.current
}

@Composable
fun VajehbanTheme(
    darkTheme: Boolean = false,
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkVajehbanColors else LightVajehbanColors
    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.brand,
            onPrimary = palette.card,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.card,
            onSurface = palette.textPrimary,
            error = palette.error,
            outline = palette.border,
        )
    } else {
        lightColorScheme(
            primary = palette.brand,
            onPrimary = palette.card,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.card,
            onSurface = palette.textPrimary,
            error = palette.error,
            outline = palette.border,
        )
    }

    val typography = vajehbanTypography(fontScale)

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalVajehbanColors provides palette,
        LocalSpacing provides VajehbanSpacing(),
        LocalTextStyle provides typography.bodyMedium,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography,
            content = content,
        )
    }
}
