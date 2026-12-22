package com.oppo.dynamicisland.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.R
import com.oppo.dynamicisland.core.model.AppFontPreset

/**
 * OpenType Tabular Numerals feature tag: aligns live ticking counters (Timer, %, °C, NetSpeed, W50)
 * without horizontal jitter while staying inside IBM Plex Sans (0 extra mono font bloat!).
 */
const val TABULAR_NUMS = "tnum"

/**
 * Pure JVM-testable helper guaranteeing tabular numerals NEVER drop the active app fontFamily
 * back to Android system Roboto.
 */
fun buildTabularTextStyle(fontFamily: FontFamily): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontFeatureSettings = TABULAR_NUMS
)

@Composable
@ReadOnlyComposable
fun tabularTextStyle(): TextStyle = buildTabularTextStyle(LocalIslandFontFamily.current)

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

/**
 * Approved Chalk-on-Blackboard Display Font (Patrick Hand — OFL, full Vietnamese diacritic support).
 * Mapped across all weights so SemiBold/Bold headers never fall back to system Roboto.
 */
val PatrickHandFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.patrick_hand_regular, weight = FontWeight.Normal),
    Font(resId = R.font.patrick_hand_regular, weight = FontWeight.Medium),
    Font(resId = R.font.patrick_hand_regular, weight = FontWeight.SemiBold),
    Font(resId = R.font.patrick_hand_regular, weight = FontWeight.Bold),
    Font(resId = R.font.patrick_hand_regular, weight = FontWeight.ExtraBold)
)

fun chalkDisplayTextStyle(
    fontSize: TextUnit,
    color: Color = Color.Unspecified,
    lineHeightMultiplier: Float = 1.28f
): TextStyle = TextStyle(
    fontFamily = PatrickHandFontFamily,
    fontSize = fontSize,
    lineHeight = fontSize * lineHeightMultiplier,
    letterSpacing = 0.25.sp,
    color = color
)

fun resolveFontFamily(preset: AppFontPreset): FontFamily = when (preset) {
    AppFontPreset.IBM_PLEX_SANS -> IbmPlexSansFontFamily
    AppFontPreset.BE_VIETNAM_PRO -> BeVietnamProFontFamily
    AppFontPreset.SYSTEM_ROBOTO -> FontFamily.Default
}

val LocalIslandFontFamily = staticCompositionLocalOf<FontFamily> { BeVietnamProFontFamily }
val LocalIslandDisplayFontFamily = staticCompositionLocalOf<FontFamily> { PatrickHandFontFamily }

fun buildIslandTypography(
    bodyFontFamily: FontFamily,
    displayFontFamily: FontFamily = PatrickHandFontFamily
): Typography {
    val base = Typography()
    fun TextStyle.withBody(): TextStyle = copy(fontFamily = bodyFontFamily)
    fun TextStyle.withDisplay(): TextStyle = copy(
        fontFamily = displayFontFamily,
        letterSpacing = 0.25.sp
    )
    return Typography(
        displayLarge = base.displayLarge.withDisplay(),
        displayMedium = base.displayMedium.withDisplay(),
        displaySmall = base.displaySmall.withDisplay(),
        headlineLarge = base.headlineLarge.withDisplay(),
        headlineMedium = base.headlineMedium.withDisplay(),
        headlineSmall = base.headlineSmall.withDisplay(),
        titleLarge = base.titleLarge.withDisplay(),
        titleMedium = base.titleMedium.withBody(),
        titleSmall = base.titleSmall.withBody(),
        bodyLarge = base.bodyLarge.withBody(),
        bodyMedium = base.bodyMedium.withBody(),
        bodySmall = base.bodySmall.withBody(),
        labelLarge = base.labelLarge.withBody(),
        labelMedium = base.labelMedium.withBody(),
        labelSmall = base.labelSmall.withBody()
    )
}
