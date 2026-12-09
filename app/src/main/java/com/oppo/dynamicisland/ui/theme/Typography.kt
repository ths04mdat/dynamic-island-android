package com.oppo.dynamicisland.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.oppo.dynamicisland.R
import com.oppo.dynamicisland.core.model.AppFontPreset

/**
 * OpenType Tabular Numerals feature tag: aligns live ticking counters (Timer, %, °C, NetSpeed, W50)
 * without horizontal jitter while staying inside IBM Plex Sans (0 extra mono font bloat!).
 */
const val TABULAR_NUMS = "tnum"

@OptIn(ExperimentalTextApi::class)
val IbmPlexSansFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.ibm_plex_sans_var,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.ibm_plex_sans_var,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.ibm_plex_sans_var,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.ibm_plex_sans_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.ibm_plex_sans_var,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

val BeVietnamProFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.be_vietnam_pro_regular, weight = FontWeight.Normal),
    Font(resId = R.font.be_vietnam_pro_medium, weight = FontWeight.Medium),
    Font(resId = R.font.be_vietnam_pro_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.be_vietnam_pro_bold, weight = FontWeight.Bold),
    Font(resId = R.font.be_vietnam_pro_bold, weight = FontWeight.ExtraBold)
)

fun resolveFontFamily(preset: AppFontPreset): FontFamily = when (preset) {
    AppFontPreset.IBM_PLEX_SANS -> IbmPlexSansFontFamily
    AppFontPreset.BE_VIETNAM_PRO -> BeVietnamProFontFamily
    AppFontPreset.SYSTEM_ROBOTO -> FontFamily.Default
}

val LocalIslandFontFamily = staticCompositionLocalOf<FontFamily> { IbmPlexSansFontFamily }

fun buildIslandTypography(fontFamily: FontFamily): Typography {
    val base = Typography()
    fun TextStyle.withFont(): TextStyle = copy(fontFamily = fontFamily)
    return Typography(
        displayLarge = base.displayLarge.withFont(),
        displayMedium = base.displayMedium.withFont(),
        displaySmall = base.displaySmall.withFont(),
        headlineLarge = base.headlineLarge.withFont(),
        headlineMedium = base.headlineMedium.withFont(),
        headlineSmall = base.headlineSmall.withFont(),
        titleLarge = base.titleLarge.withFont(),
        titleMedium = base.titleMedium.withFont(),
        titleSmall = base.titleSmall.withFont(),
        bodyLarge = base.bodyLarge.withFont(),
        bodyMedium = base.bodyMedium.withFont(),
        bodySmall = base.bodySmall.withFont(),
        labelLarge = base.labelLarge.withFont(),
        labelMedium = base.labelMedium.withFont(),
        labelSmall = base.labelSmall.withFont()
    )
}
