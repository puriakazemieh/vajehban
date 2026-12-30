package com.kazemieh.vajehban.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class LeitnerBoxStyle(
    val background: Color,
    val content: Color,
    val frequencyLabel: String,
)

@Immutable
data class VajehbanColorPalette(
    val brand: Color,
    val ink: Color,
    val muted: Color,
    val primary: Color,
    val canvas: Color,
    val surface: Color,
    val lavender: Color,
    val mint: Color,
    val success: Color,
    val amber: Color,
    val orange: Color,
    val rose: Color,
    val pink: Color,
    val error: Color,
    val danger: Color,
    val positive: Color,
    val rail: Color,
    val secondary: Color,
    val border: Color,
    val subdued: Color,
    val chart: Color,
    val inverse: Color,
    val fab: Color,
    val isDark: Boolean,
) {
    // Compatibility names for screens migrating from the first handoff.
    val brandTint get() = lavender
    val textPrimary get() = ink
    val textSecondary get() = muted
    val textMuted get() = muted
    val textFaint get() = subdued
    val background get() = canvas
    val outerBackground get() = canvas
    val card get() = surface
    val surfaceNeutral get() = secondary
    val divider get() = secondary
    val successTint get() = positive
    val successText get() = success
    val errorTint get() = danger
    val onAmber get() = if (isDark) orange else Color(0xFFA74612)
    val amberTint get() = amber
    val violet get() = brand
    val violetTint get() = lavender
    val aiViolet get() = brand
    val aiVioletTint get() = lavender
    val orangeTint get() = amber
    val slate get() = muted
    val slateTint get() = secondary
    val roseTint get() = rose
    val disabled get() = secondary
    val genderDer get() = brand
    val genderDie get() = error
    val genderDas get() = success
    val lexemeNewBg get() = lavender
    val lexemeSeenBg get() = amber
    val lexemeLearningBg get() = mint
    val coinGold get() = orange
    val roseText get() = pink

    fun genderColor(article: String?): Color = when (article?.trim()?.lowercase()) {
        "der" -> genderDer
        "die" -> genderDie
        "das" -> genderDas
        else -> textSecondary
    }

    val leitnerBoxStyles: List<LeitnerBoxStyle>
        get() = listOf(
            LeitnerBoxStyle(lavender, brand, "هر روز"),
            LeitnerBoxStyle(lavender, brand, "هر ۲ روز"),
            LeitnerBoxStyle(lavender, brand, "هفتگی"),
            LeitnerBoxStyle(lavender, brand, "دو هفته‌ای"),
            LeitnerBoxStyle(mint, success, "ماهانه"),
        )
}

val LightVajehbanColors = VajehbanColorPalette(
    brand = Color(0xFF5045DF),
    ink = Color(0xFF191B39),
    muted = Color(0xFF666B83),
    primary = Color(0xFF5045DF),
    canvas = Color(0xFFF8F9FE),
    surface = Color(0xFFFFFFFF),
    lavender = Color(0xFFEEEDFF),
    mint = Color(0xFFDDF6EF),
    success = Color(0xFF087C61),
    amber = Color(0xFFFFEBD8),
    orange = Color(0xFFB85018),
    rose = Color(0xFFFBE7F2),
    pink = Color(0xFFA34677),
    error = Color(0xFFB63640),
    danger = Color(0xFFFFE5E6),
    positive = Color(0xFFD8F6EA),
    rail = Color(0xFFE3E4F2),
    secondary = Color(0xFFEAECF5),
    border = Color(0xFFDDDFEC),
    subdued = Color(0xFFAFB4CA),
    chart = Color(0xFFBBB8F9),
    inverse = Color(0xFFFFFFFF),
    fab = Color(0xFF191B39),
    isDark = false,
)

val DarkVajehbanColors = VajehbanColorPalette(
    brand = Color(0xFFB8AEFF),
    ink = Color(0xFFF4F4FF),
    muted = Color(0xFFB2B8D0),
    primary = Color(0xFF6456E8),
    canvas = Color(0xFF0D1020),
    surface = Color(0xFF1B2034),
    lavender = Color(0xFF302B54),
    mint = Color(0xFF153B37),
    success = Color(0xFF65E0BA),
    amber = Color(0xFF422E23),
    orange = Color(0xFFFFB379),
    rose = Color(0xFF43293F),
    pink = Color(0xFFF6ADD7),
    error = Color(0xFFFF989E),
    danger = Color(0xFF492832),
    positive = Color(0xFF133F36),
    rail = Color(0xFF343C56),
    secondary = Color(0xFF252C43),
    border = Color(0xFF39425D),
    subdued = Color(0xFF8691AF),
    chart = Color(0xFF7E75CC),
    inverse = Color(0xFFFFFFFF),
    fab = Color(0xFF6456E8),
    isDark = true,
)

val LocalVajehbanColors = staticCompositionLocalOf { LightVajehbanColors }
