package com.oppo.dynamicisland.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.AppFontPreset
import com.oppo.dynamicisland.core.model.AppThemeMode

// Reactive Compose-backed tokens preserving drop-in compatibility across all screens & dialogs
val PastelBlue: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z1System
val PastelBlueSoft: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z2Audio
val PastelGreen: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z6Energy
val PastelGreenSoft: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z6Energy
val OppoEmerald: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z1System
val OppoOnPrimary: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.onPrimary
val OppoBg: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.bg
val OppoSurface: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.surface
val OppoSurfaceVariant: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.surfaceVariant
val OppoTextPrimary: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.textPrimary
val OppoTextSecondary: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.textSecondary
val OppoWarning: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z3Bright
val OppoDanger: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z9Danger

// Explicit 9-Zone Semantic Shortcuts
val ZoneSystem: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z1System
val ZoneAudio: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z2Audio
val ZoneBright: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z3Bright
val ZoneTime: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z4Time
val ZoneComms: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z5Comms
val ZoneEnergy: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z6Energy
val ZoneStyle: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z7Style
val ZoneWeather: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z8Weather
val ZoneDanger: Color @Composable @ReadOnlyComposable get() = LocalIslandZoneColors.current.z9Danger

@Composable
fun isThemeDark(themeMode: AppThemeMode): Boolean = when (themeMode) {
    AppThemeMode.DARK -> true
    AppThemeMode.LIGHT -> false
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun DynamicIslandTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    colorPack: AppColorPack = AppColorPack.CATPPUCCIN,
    fontPreset: AppFontPreset = AppFontPreset.IBM_PLEX_SANS,
    content: @Composable () -> Unit
) {
    val dark = isThemeDark(themeMode)
    val palette = resolveAppZonePalette(colorPack, dark)
    val fontFamily = remember(fontPreset) { resolveFontFamily(fontPreset) }
    val typography = remember(fontFamily) { buildIslandTypography(fontFamily) }

    val scheme = if (dark) {
        darkColorScheme(
            primary = palette.z1System,
            onPrimary = palette.onPrimary,
            secondary = palette.z4Time,
            onSecondary = palette.onPrimary,
            tertiary = palette.z7Style,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.textSecondary,
            error = palette.z9Danger,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = palette.z1System,
            onPrimary = palette.onPrimary,
            secondary = palette.z4Time,
            onSecondary = palette.onPrimary,
            tertiary = palette.z7Style,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.textSecondary,
            error = palette.z9Danger,
            onError = Color.White
        )
    }

    CompositionLocalProvider(
        LocalIslandZoneColors provides palette,
        LocalIslandFontFamily provides fontFamily,
        LocalIslandDisplayFontFamily provides PatrickHandFontFamily
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            content = content
        )
    }
}
