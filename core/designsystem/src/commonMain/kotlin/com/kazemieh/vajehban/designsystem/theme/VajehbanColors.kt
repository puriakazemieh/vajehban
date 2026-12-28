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
    val brandTint: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textFaint: Color,
    val background: Color,
    val outerBackground: Color,
    val card: Color,
    val surfaceNeutral: Color,
    val border: Color,
    val divider: Color,
    val success: Color,
    val successTint: Color,
    val successText: Color,
    val error: Color,
    val errorTint: Color,
    val amber: Color,
    val amberTint: Color,
    val violet: Color,
    val violetTint: Color,
    val aiViolet: Color,
    val aiVioletTint: Color,
    val orange: Color,
    val orangeTint: Color,
    val slate: Color,
    val slateTint: Color,
    val rose: Color,
    val roseTint: Color,
    val disabled: Color,
    val genderDer: Color,
    val genderDie: Color,
    val genderDas: Color,
    val lexemeNewBg: Color,
    val lexemeSeenBg: Color,
    val lexemeLearningBg: Color,
    val coinGold: Color,
    val isDark: Boolean,
) {
    fun genderColor(article: String?): Color = when (article?.trim()?.lowercase()) {
        "der" -> genderDer
        "die" -> genderDie
        "das" -> genderDas
        else -> textSecondary
    }

    val leitnerBoxStyles: List<LeitnerBoxStyle>
        get() = if (isDark) {
            listOf(
                LeitnerBoxStyle(Color(0xFF1F2240), Color(0xFFA5B4FC), "هر روز"),
                LeitnerBoxStyle(Color(0xFF282C54), Color(0xFFC7D2FE), "هر ۲ روز"),
                LeitnerBoxStyle(Color(0xFF343A73), Color(0xFFE0E7FF), "هفتگی"),
                LeitnerBoxStyle(Color(0xFF454CA3), Color(0xFFFFFFFF), "دو هفته‌ای"),
                LeitnerBoxStyle(Color(0xFF6366F1), Color(0xFFFFFFFF), "ماهانه"),
            )
        } else {
            listOf(
                LeitnerBoxStyle(Color(0xFFEEF0FC), Color(0xFF4F46E5), "هر روز"),
                LeitnerBoxStyle(Color(0xFFDCE0F8), Color(0xFF4338CA), "هر ۲ روز"),
                LeitnerBoxStyle(Color(0xFFC3CAF3), Color(0xFF3730A3), "هفتگی"),
                LeitnerBoxStyle(Color(0xFF9AA5EA), Color(0xFFFFFFFF), "دو هفته‌ای"),
                LeitnerBoxStyle(Color(0xFF4F46E5), Color(0xFFFFFFFF), "ماهانه"),
            )
        }
}

val LightVajehbanColors = VajehbanColorPalette(
    brand = Color(0xFF4F46E5),
    brandTint = Color(0xFFEEF0FC),
    textPrimary = Color(0xFF18181B),
    textSecondary = Color(0xFF6B6977),
    textMuted = Color(0xFF787683),
    textFaint = Color(0xFFB4B2BE),
    background = Color(0xFFFAFAFA),
    outerBackground = Color(0xFFF4F4F6),
    card = Color(0xFFFFFFFF),
    surfaceNeutral = Color(0xFFF2F1F5),
    border = Color(0xFFE7E5EA),
    divider = Color(0xFFF2F1F5),
    success = Color(0xFF16A34A),
    successTint = Color(0xFFE9F6F2),
    successText = Color(0xFF12806A),
    error = Color(0xFFDC2626),
    errorTint = Color(0xFFFDEDED),
    amber = Color(0xFFB4790E),
    amberTint = Color(0xFFFBF2E3),
    violet = Color(0xFF7C3AED),
    violetTint = Color(0xFFF3EAFB),
    aiViolet = Color(0xFF6D28D9),
    aiVioletTint = Color(0xFFEDE9FE),
    orange = Color(0xFFC2410C),
    orangeTint = Color(0xFFFEF0E6),
    slate = Color(0xFF4B5768),
    slateTint = Color(0xFFEEF1F4),
    rose = Color(0xFFB4456B),
    roseTint = Color(0xFFFBEAF0),
    disabled = Color(0xFFC9C8D1),
    genderDer = Color(0xFF2563EB),
    genderDie = Color(0xFFDC2626),
    genderDas = Color(0xFF16A34A),
    lexemeNewBg = Color(0xFFEEF0FC),
    lexemeSeenBg = Color(0xFFFBF2E3),
    lexemeLearningBg = Color(0xFFE9F6F2),
    coinGold = Color(0xFFCA8A04),
    isDark = false,
)

val DarkVajehbanColors = VajehbanColorPalette(
    brand = Color(0xFF6366F1),
    brandTint = Color(0xFF23254A),
    textPrimary = Color(0xFFF4F4F6),
    textSecondary = Color(0xFFA1A1AA),
    textMuted = Color(0xFF71717A),
    textFaint = Color(0xFF52525B),
    background = Color(0xFF0F1014),
    outerBackground = Color(0xFF090A0D),
    card = Color(0xFF181920),
    surfaceNeutral = Color(0xFF23242E),
    border = Color(0xFF2B2D3A),
    divider = Color(0xFF23242E),
    success = Color(0xFF22C55E),
    successTint = Color(0xFF143127),
    successText = Color(0xFF4ADE80),
    error = Color(0xFFEF4444),
    errorTint = Color(0xFF3A1A1D),
    amber = Color(0xFFF59E0B),
    amberTint = Color(0xFF362A14),
    violet = Color(0xFFA78BFA),
    violetTint = Color(0xFF2B1F42),
    aiViolet = Color(0xFFA78BFA),
    aiVioletTint = Color(0xFF2B1F42),
    orange = Color(0xFFFB923C),
    orangeTint = Color(0xFF3A2215),
    slate = Color(0xFF94A3B8),
    slateTint = Color(0xFF1F2630),
    rose = Color(0xFFF472B6),
    roseTint = Color(0xFF3A1C2B),
    disabled = Color(0xFF3F3F46),
    genderDer = Color(0xFF60A5FA),
    genderDie = Color(0xFFF87171),
    genderDas = Color(0xFF4ADE80),
    lexemeNewBg = Color(0xFF23254A),
    lexemeSeenBg = Color(0xFF362A14),
    lexemeLearningBg = Color(0xFF143127),
    coinGold = Color(0xFFEAB308),
    isDark = true,
)

val LocalVajehbanColors = staticCompositionLocalOf { LightVajehbanColors }
