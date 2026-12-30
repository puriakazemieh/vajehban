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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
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
    val sectionGap: Dp = 20.dp,
    val gridGap: Dp = 10.dp,
    val itemGap: Dp = 8.dp,
    val cardPadding: Dp = 16.dp,
    val heroRadius: Dp = 20.dp,
    val cardRadius: Dp = 20.dp,
    val statRadius: Dp = 14.dp,
    val chipRadius: Dp = 12.dp,
    val inputHeight: Dp = 48.dp,
    val ctaHeight: Dp = 54.dp,
    val searchHeight: Dp = 46.dp,
    val fabSize: Dp = 56.dp,
)

val LocalReducedMotion = staticCompositionLocalOf { false }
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
        titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = s(18), lineHeight = s(26)),
        titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = s(16), lineHeight = s(24)),
        titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = s(14), lineHeight = s(22)),
        bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = s(16), lineHeight = s(24)),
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
    highContrast: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val base = if (darkTheme) DarkVajehbanColors else LightVajehbanColors
    val palette = if (highContrast) base.copy(muted = base.ink, subdued = base.ink, border = base.muted) else base
    val m3Scheme = (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
        primary = palette.primary,
        onPrimary = palette.inverse,
        primaryContainer = palette.lavender,
        onPrimaryContainer = palette.brand,
        secondaryContainer = palette.secondary,
        onSecondaryContainer = palette.ink,
        background = palette.canvas,
        onBackground = palette.ink,
        surface = palette.surface,
        onSurface = palette.ink,
        surfaceVariant = palette.secondary,
        onSurfaceVariant = palette.muted,
        error = palette.error,
        errorContainer = palette.danger,
        onErrorContainer = palette.error,
        outline = palette.border,
    )

    val typography = vajehbanTypography()
    val density = LocalDensity.current

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDensity provides Density(density.density, density.fontScale * fontScale),
        LocalVajehbanColors provides palette,
        LocalReducedMotion provides reducedMotion,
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
