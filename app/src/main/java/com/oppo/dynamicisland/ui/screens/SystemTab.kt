package com.oppo.dynamicisland.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.AppFontPreset
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.AppThemeMode
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.IslandUiState
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.settings.SafeSettingsManager
import com.oppo.dynamicisland.core.util.IslandLogger
import com.oppo.dynamicisland.service.BankingAutomationReceiver
import com.oppo.dynamicisland.ui.PermissionSnapshot
import com.oppo.dynamicisland.ui.theme.LiquidGlassActionButton
import com.oppo.dynamicisland.ui.theme.LiquidGlassDialogSurface
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LiquidGlassZoneBadge
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.resolveFontFamily
import com.oppo.dynamicisland.ui.theme.OppoBg
import com.oppo.dynamicisland.ui.theme.OppoDanger
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.PastelGreen
import com.oppo.dynamicisland.ui.theme.SemanticZone
import com.oppo.dynamicisland.ui.theme.ZoneBright
import com.oppo.dynamicisland.ui.theme.ZoneDanger
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import com.oppo.dynamicisland.ui.theme.allNineZoneColors
import com.oppo.dynamicisland.ui.theme.blendColor
import com.oppo.dynamicisland.ui.theme.liquidGlassTileFill
import com.oppo.dynamicisland.ui.theme.resolveAppZonePalette
import com.oppo.dynamicisland.ui.util.PermissionChecker
import kotlinx.coroutines.launch

@Composable
fun SystemTab(
    prefs: IslandPreferences,
    uiState: IslandUiState,
    permSnap: PermissionSnapshot,
    safeSettingsManager: SafeSettingsManager,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectColorPack: (AppColorPack) -> Unit,
    onSelectFontPreset: (AppFontPreset) -> Unit,
    onSelectBankingAutoResume: (Int) -> Unit,
    onToggleBankingAutomation: (Boolean) -> Unit = {},
    onExportSettingsJson: () -> Unit,
    onImportSettingsJson: () -> Unit,
    onReopenOnboarding: () -> Unit,
    onSelectOverlayHostMode: (OverlayHostMode) -> Unit,
    onDisableAccessibilityNow: () -> Unit,
    onRequestBluetooth: () -> Unit,
    onRequestCalendar: () -> Unit,
    onRequestLocation: () -> Unit,
    onRefreshPermissions: () -> Unit
) {
    val s = LocalIslandStrings.current
    val context = LocalContext.current
    val palette = LocalIslandZoneColors.current
    val scope = rememberCoroutineScope()
    var showZoneMapExpanded by remember { mutableStateOf(true) }
    var showAdbCommands by remember { mutableStateOf(false) }
    var showUninstallDialog by remember { mutableStateOf(false) }

    if (showUninstallDialog) {
        Dialog(
            onDismissRequest = { showUninstallDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LiquidGlassDialogSurface(
                modifier = Modifier.fillMaxWidth(0.90f),
                zoneAccent = ZoneDanger
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.DeleteForever,
                            tint = ZoneDanger,
                            size = 38.dp,
                            iconSize = 20.dp
                        )
                        Text(
                            text = s.uninstallDialogTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OppoTextPrimary
                        )
                    }
                    Text(
                        text = s.uninstallDialogBody,
                        color = OppoTextSecondary,
                        fontSize = 12.5.sp,
                        lineHeight = 17.5.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showUninstallDialog = false }) {
                            Text(s.cancel, color = OppoTextSecondary, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        LiquidGlassActionButton(
                            label = s.uninstallConfirm,
                            icon = Icons.Rounded.DeleteForever,
                            accent = ZoneDanger,
                            filled = true
                        ) {
                            showUninstallDialog = false
                            scope.launch {
                                val res = safeSettingsManager.launchSafeUninstall(context)
                                Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = FloatingDockBottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Language & App Theme Switcher (Zone 1 System)
        item {
            SectionLabel(text = s.secLanguage, zoneColor = ZoneSystem)
            SettingsGroupCard(zoneAccent = ZoneSystem) {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    SegmentedPillBar(
                        options = listOf(AppLanguage.EN_US.displayName, AppLanguage.VI.displayName, AppLanguage.DE.displayName),
                        selectedIndex = when (prefs.appLanguage) {
                            AppLanguage.EN_US -> 0
                            AppLanguage.VI -> 1
                            AppLanguage.DE -> 2
                        },
                        activeColor = ZoneSystem,
                        onSelect = { idx ->
                            onSelectLanguage(
                                when (idx) {
                                    1 -> AppLanguage.VI
                                    2 -> AppLanguage.DE
                                    else -> AppLanguage.EN_US
                                }
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = s.languageDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 14.5.sp
                    )
                }
                GroupDivider()
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    SegmentedPillBar(
                        options = listOf(s.themeDark, s.themeLight, s.themeSystem),
                        selectedIndex = prefs.appThemeMode.id,
                        activeColor = ZoneSystem,
                        onSelect = { idx -> onSelectThemeMode(AppThemeMode.fromId(idx)) }
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = s.themeModeDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 14.5.sp
                    )
                }
            }
        }

        // 0.25. Color Packs (6 Curated Packs) + Interactive 9-Zone Semantic Map + Typography (Zone 7 Style)
        item {
            val isDarkNow = palette.isDark
            SectionLabel(
                text = s.secColorPackFont,
                zoneColor = ZoneStyle,
                trailing = {
                    LiquidGlassZoneBadge(text = "9 Zones", tint = ZoneStyle, showDot = true)
                }
            )
            SettingsGroupCard(zoneAccent = ZoneStyle) {
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorPackSwatchCard(
                            modifier = Modifier.weight(1f),
                            title = s.colorPackCatppuccin,
                            subtitle = s.colorPackCatppuccinSub,
                            pack = AppColorPack.CATPPUCCIN,
                            isDark = isDarkNow,
                            selected = prefs.appColorPack == AppColorPack.CATPPUCCIN,
                            onClick = { onSelectColorPack(AppColorPack.CATPPUCCIN) }
                        )
                        ColorPackSwatchCard(
                            modifier = Modifier.weight(1f),
                            title = s.colorPackPastelOcean,
                            subtitle = s.colorPackPastelOceanSub,
                            pack = AppColorPack.PASTEL_OCEAN,
                            isDark = isDarkNow,
                            selected = prefs.appColorPack == AppColorPack.PASTEL_OCEAN,
                            onClick = { onSelectColorPack(AppColorPack.PASTEL_OCEAN) }
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorPackSwatchCard(
                            modifier = Modifier.weight(1f),
                            title = s.colorPackRosePine,
                            subtitle = s.colorPackRosePineSub,
                            pack = AppColorPack.ROSE_PINE,
                            isDark = isDarkNow,
                            selected = prefs.appColorPack == AppColorPack.ROSE_PINE,
                            onClick = { onSelectColorPack(AppColorPack.ROSE_PINE) }
                        )
                        ColorPackSwatchCard(
                            modifier = Modifier.weight(1f),
                            title = s.colorPackNord,
                            subtitle = s.colorPackNordSub,
                            pack = AppColorPack.NORD_ARCTIC,
                            isDark = isDarkNow,
                            selected = prefs.appColorPack == AppColorPack.NORD_ARCTIC,
                            onClick = { onSelectColorPack(AppColorPack.NORD_ARCTIC) }
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorPackSwatchCard(
                            modifier = Modifier.weight(1f),
                            title = s.colorPackMatcha,
                            subtitle = s.colorPackMatchaSub,
                            pack = AppColorPack.MATCHA_SAGE,
                            isDark = isDarkNow,
                            selected = prefs.appColorPack == AppColorPack.MATCHA_SAGE,
                            onClick = { onSelectColorPack(AppColorPack.MATCHA_SAGE) }
                        )
                        ColorPackSwatchCard(
                            modifier = Modifier.weight(1f),
                            title = s.colorPackGraphite,
                            subtitle = s.colorPackGraphiteSub,
                            pack = AppColorPack.GRAPHITE_PRO,
                            isDark = isDarkNow,
                            selected = prefs.appColorPack == AppColorPack.GRAPHITE_PRO,
                            onClick = { onSelectColorPack(AppColorPack.GRAPHITE_PRO) }
                        )
                    }
                    Text(
                        text = s.colorPackDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 14.5.sp
                    )
                }

                GroupDivider()

                // Live 9-Zone Semantic Color Legend (Interactive & Synced with Active Color Pack!)
                val zoneChevronRot by animateFloatAsState(
                    targetValue = if (showZoneMapExpanded) 180f else 0f,
                    animationSpec = tween(220),
                    label = "zoneMapChevron"
                )
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { showZoneMapExpanded = !showZoneMapExpanded }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.Palette,
                            tint = ZoneStyle,
                            size = 32.dp,
                            iconSize = 17.dp,
                            cornerRadius = 10.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.zoneMapTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                            Text(
                                text = s.zoneMapSubtitle,
                                fontSize = 10.5.sp,
                                color = OppoTextSecondary,
                                lineHeight = 14.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = ZoneStyle,
                            modifier = Modifier.size(20.dp).rotate(zoneChevronRot)
                        )
                    }

                    AnimatedVisibility(visible = showZoneMapExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SemanticZone.entries.forEach { zone ->
                                val zColor = zone.color(palette)
                                val zName = s.zoneNames.getOrNull(zone.index) ?: zone.code
                                val zRole = s.zoneRoles.getOrNull(zone.index).orEmpty()
                                val rowShape = RoundedCornerShape(13.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(rowShape)
                                        .background(liquidGlassTileFill(palette, zColor, selected = false))
                                        .border(0.75.dp, zColor.copy(alpha = if (palette.isDark) 0.34f else 0.24f), rowShape)
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(zColor.copy(alpha = if (palette.isDark) 0.22f else 0.16f))
                                            .border(0.7.dp, zColor.copy(alpha = 0.50f), RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(zone.icon, contentDescription = null, tint = zColor, modifier = Modifier.size(14.dp))
                                    }
                                    Spacer(modifier = Modifier.width(9.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = zName,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = zColor,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = zRole,
                                            fontSize = 10.5.sp,
                                            color = OppoTextSecondary,
                                            lineHeight = 13.5.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(zColor)
                                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                                    )
                                }
                            }

                            // Music Studio Album-Art Dynamic Exemption Note
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(ZoneSystem.copy(alpha = if (palette.isDark) 0.12f else 0.08f))
                                    .border(0.7.dp, ZoneSystem.copy(alpha = 0.28f), RoundedCornerShape(11.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = ZoneSystem, modifier = Modifier.size(14.dp))
                                Text(
                                    text = s.zoneMapMediaExemptNote,
                                    fontSize = 10.5.sp,
                                    color = OppoTextPrimary,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }

                GroupDivider()

                // Typography Selector — 3-Column 2-Line Glass Cards (100% readable, zero ellipsis on 360dp!)
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    val fontOptions = listOf(
                        Triple(AppFontPreset.IBM_PLEX_SANS, "IBM Plex", "Sans"),
                        Triple(AppFontPreset.BE_VIETNAM_PRO, "Be Vietnam", "Pro"),
                        Triple(AppFontPreset.SYSTEM_ROBOTO, s.fontSystemDefault, s.defaultBtn)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fontOptions.forEach { (preset, line1, line2) ->
                            val selected = prefs.appFontPreset == preset
                            val cardShape = RoundedCornerShape(14.dp)
                            val fontFamily = remember(preset) { resolveFontFamily(preset) }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(cardShape)
                                    .background(
                                        if (selected) ZoneStyle else liquidGlassTileFill(palette, ZoneStyle, selected = false)
                                    )
                                    .border(
                                        width = if (selected) 1.dp else 0.8.dp,
                                        color = if (selected) ZoneStyle else ZoneStyle.copy(alpha = if (palette.isDark) 0.28f else 0.22f),
                                        shape = cardShape
                                    )
                                    .clickable(role = Role.RadioButton) { onSelectFontPreset(preset) }
                                    .padding(horizontal = 6.dp, vertical = 9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = line1,
                                    fontFamily = fontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) OppoOnPrimary else OppoTextPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = line2,
                                    fontFamily = fontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) OppoOnPrimary.copy(alpha = 0.85f) else OppoTextSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = s.fontPresetDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 14.5.sp
                    )
                }
            }
        }

        // 0.5. Banking-Safe Dual-Mode Engine & Environment Readiness (Zone 6 Energy)
        item {
            val isBankingMode = prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE
            val devClean = !permSnap.devModeEnabled && !permSnap.usbDebuggingEnabled
            val accClean = !permSnap.accessibility
            val bankingAllGood = permSnap.overlay && (!isBankingMode || (accClean && devClean))

            SectionLabel(
                text = s.secBankingMode,
                zoneColor = ZoneEnergy,
                trailing = {
                    LiquidGlassZoneBadge(
                        text = if (bankingAllGood) s.bankingEnvReady else s.bankingEnvAction,
                        tint = if (bankingAllGood) ZoneEnergy else ZoneBright,
                        showDot = true
                    )
                }
            )
            SettingsGroupCard(zoneAccent = ZoneEnergy) {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    SegmentedPillBar(
                        options = listOf(s.hostModeBankingSafe, s.hostModeFullAccess),
                        selectedIndex = prefs.overlayHostMode.id,
                        activeColor = ZoneEnergy,
                        onSelect = { idx -> onSelectOverlayHostMode(OverlayHostMode.fromId(idx)) }
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = if (isBankingMode) s.hostModeBankingSafeDesc else s.hostModeFullAccessDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 15.sp
                    )
                }
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.Layers,
                    title = s.permOverlayTitle,
                    subtitle = s.permOverlayDesc,
                    done = permSnap.overlay,
                    doneColor = ZoneEnergy,
                    onClick = { PermissionChecker.openOverlayPermissionSettings(context) }
                )
                GroupDivider()
                if (isBankingMode) {
                    CompactChecklistRow(
                        icon = Icons.Rounded.Shield,
                        title = s.bankingCheckAccTitle,
                        subtitle = if (accClean) s.bankingCheckAccSafe else s.bankingCheckAccWarn,
                        done = accClean,
                        doneColor = PastelGreen,
                        doneBadgeText = s.badgeSafe,
                        actionBadgeText = s.badgeTurnOff,
                        onClick = onDisableAccessibilityNow
                    )
                } else {
                    CompactChecklistRow(
                        icon = Icons.Rounded.AccessibilityNew,
                        title = s.permAccessibilityTitle,
                        subtitle = s.permAccessibilityDesc,
                        done = permSnap.accessibility,
                        doneColor = ZoneEnergy,
                        onClick = { PermissionChecker.openAccessibilitySettings(context) }
                    )
                }
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.DeveloperMode,
                    title = s.bankingCheckDevTitle,
                    subtitle = if (devClean) s.bankingCheckDevSafe else s.bankingCheckDevWarn,
                    done = devClean,
                    doneColor = PastelGreen,
                    doneBadgeText = s.badgeSafe,
                    actionBadgeText = s.badgeTurnOff,
                    onClick = { PermissionChecker.openDeveloperOptions(context) }
                )
                GroupDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassIconBadge(
                        icon = Icons.Rounded.Tune,
                        tint = ZoneSystem,
                        size = 34.dp,
                        iconSize = 17.dp,
                        cornerRadius = 11.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(s.qsTileTipTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                        Text(s.qsTileTipDesc, fontSize = 11.sp, color = OppoTextSecondary, lineHeight = 14.5.sp)
                    }
                }
                GroupDivider()
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.Timer,
                            tint = ZoneEnergy,
                            size = 28.dp,
                            iconSize = 15.dp,
                            cornerRadius = 9.dp
                        )
                        Text(s.bankingAutoResumeTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                    }
                    val options = listOf(0, 3, 5, 10)
                    val selectedIdx = options.indexOf(prefs.bankingAutoResumeMinutes).coerceAtLeast(0)
                    SegmentedPillBar(
                        options = listOf(s.bankingAutoResumeManual, "3m", "5m", "10m"),
                        selectedIndex = selectedIdx,
                        activeColor = ZoneEnergy,
                        onSelect = { idx -> onSelectBankingAutoResume(options[idx]) }
                    )
                    Text(s.bankingAutoResumeDesc, fontSize = 11.sp, color = OppoTextSecondary, lineHeight = 14.5.sp)
                }
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = ZoneEnergy,
                    title = s.bankingAutoTitle,
                    subtitle = s.bankingAutoDesc,
                    checked = prefs.bankingAutomationEnabled,
                    onCheckedChange = onToggleBankingAutomation
                )
                AnimatedVisibility(visible = prefs.bankingAutomationEnabled && prefs.bankingAutomationToken.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(OppoBg.copy(alpha = if (palette.isDark) 0.65f else 0.85f))
                            .border(0.8.dp, ZoneEnergy.copy(alpha = 0.36f), RoundedCornerShape(14.dp))
                            .padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${s.bankingAutoTokenLabel}: ${prefs.bankingAutomationToken}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ZoneEnergy
                        )
                        LiquidGlassActionButton(
                            label = s.bankingAutoCopySetupBtn,
                            icon = Icons.Rounded.ContentCopy,
                            accent = ZoneEnergy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val setupText = buildString {
                                appendLine("Action: ${BankingAutomationReceiver.ACTION_SET_BANKING_PAUSE}")
                                appendLine("Package: ${context.packageName}")
                                appendLine("Extra (String) token = ${prefs.bankingAutomationToken}")
                                appendLine("Extra (Boolean) paused = true  (on Banking App open)")
                                appendLine("Extra (Boolean) paused = false (on Banking App exit)")
                            }
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("banking_auto_setup", setupText))
                            Toast.makeText(context, s.toastBankingAutoCopied, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        // 1. Compact ColorOS Permissions Checklist (Zone 1 System)
        item {
            val grantedPerms = listOf(
                permSnap.notification || permSnap.accessibility,
                permSnap.notification,
                permSnap.battery,
                permSnap.bluetooth,
                permSnap.writeSettings,
                permSnap.calendar,
                permSnap.location,
                permSnap.usageAccess
            ).count { it }

            SectionLabel(
                text = s.secPermissions,
                zoneColor = ZoneSystem,
                trailing = {
                    LiquidGlassZoneBadge(
                        text = s.permsProgressBadge(grantedPerms, 8),
                        tint = if (grantedPerms >= 5) ZoneEnergy else ZoneSystem,
                        tabular = true
                    )
                }
            )
            SettingsGroupCard(zoneAccent = ZoneSystem) {
                CompactChecklistRow(
                    icon = Icons.Rounded.Security,
                    title = s.permRestrictedTitle,
                    subtitle = s.permRestrictedDesc,
                    done = permSnap.notification || permSnap.accessibility,
                    onClick = { PermissionChecker.openAppDetailsForRestrictedSettings(context) }
                )
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = s.permNotifTitle,
                    subtitle = s.permNotifDesc,
                    done = permSnap.notification,
                    onClick = { PermissionChecker.openNotificationListenerSettings(context) }
                )
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = s.permBatteryTitle,
                    subtitle = s.permBatteryDesc,
                    done = permSnap.battery,
                    onClick = { PermissionChecker.requestIgnoreBatteryOptimizations(context) }
                )
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.Bluetooth,
                    title = s.permBluetoothTitle,
                    subtitle = s.permBluetoothDesc,
                    done = permSnap.bluetooth,
                    onClick = onRequestBluetooth
                )
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.BrightnessHigh,
                    title = s.permBrightnessTitle,
                    subtitle = s.permBrightnessDesc,
                    done = permSnap.writeSettings,
                    onClick = { PermissionChecker.openWriteSettingsPage(context) }
                )
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.CalendarMonth,
                    title = s.permCalendarTitle,
                    subtitle = s.permCalendarDesc,
                    done = permSnap.calendar,
                    onClick = onRequestCalendar
                )
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.LocationOn,
                    title = s.permLocationTitle,
                    subtitle = s.permLocationDesc,
                    done = permSnap.location,
                    onClick = onRequestLocation
                )
                GroupDivider()
                CompactChecklistRow(
                    icon = Icons.Rounded.Contactless,
                    title = s.permUsageNfcTitle,
                    subtitle = s.permUsageNfcDesc,
                    done = permSnap.usageAccess,
                    onClick = { PermissionChecker.openUsageAccessSettings(context) }
                )
            }
        }

        // 2. ColorOS Sound & Optional ADB Mode (Zone 3 Bright)
        item {
            val adbChevronRot by animateFloatAsState(
                targetValue = if (showAdbCommands) 180f else 0f,
                animationSpec = tween(200),
                label = "adbChevron"
            )
            SectionLabel(text = s.secColorOsAdb, zoneColor = ZoneBright)
            SettingsGroupCard(zoneAccent = ZoneBright) {
                SettingSwitchRow(
                    icon = Icons.Rounded.NotificationsOff,
                    iconTint = ZoneBright,
                    title = s.suppressHeadsUpTitle,
                    subtitle = if (permSnap.writeSecure) {
                        s.headsUpStatusAdbGranted(permSnap.systemHeadsUpValue)
                    } else {
                        s.headsUpStatusNeedAdb(permSnap.systemHeadsUpValue)
                    },
                    checked = prefs.suppressNativeHeadsUp,
                    enabled = permSnap.writeSecure,
                    onCheckedChange = { enable ->
                        scope.launch {
                            val ok = safeSettingsManager.setNativeHeadsUpSuppressed(enable)
                            onRefreshPermissions()
                            Toast.makeText(
                                context,
                                if (ok) {
                                    if (enable) s.toastHeadsUpOff else s.toastHeadsUpOn
                                } else s.toastNeedAdb,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
                GroupDivider()
                SettingSwitchRow(
                    icon = Icons.Rounded.Fingerprint,
                    iconTint = ZoneSystem,
                    title = s.fpSoundTitle,
                    subtitle = if (permSnap.fingerprintSoundDisabled) s.fpSoundDisabledDesc else s.fpSoundEnabledDesc,
                    checked = permSnap.fingerprintSoundDisabled,
                    onCheckedChange = { disable ->
                        if (permSnap.writeSecure) {
                            safeSettingsManager.setFingerprintUnlockSoundDisabled(disable)
                            onRefreshPermissions()
                        } else {
                            try {
                                context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (_: Exception) {
                            }
                        }
                    }
                )
                GroupDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { showAdbCommands = !showAdbCommands }
                        .padding(vertical = 10.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassIconBadge(
                        icon = Icons.Rounded.Terminal,
                        tint = ZoneSystem,
                        size = 34.dp,
                        iconSize = 18.dp,
                        cornerRadius = 11.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = s.adbCommandsRow,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OppoTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = OppoTextSecondary,
                        modifier = Modifier.size(20.dp).rotate(adbChevronRot)
                    )
                }

                AnimatedVisibility(visible = showAdbCommands) {
                    Column(modifier = Modifier.padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CopyableCommandBox(s.adbGrantLabel, safeSettingsManager.getAdbGrantCommand(), s.toastCopiedAdb)
                        CopyableCommandBox(s.adbRestoreLabel, safeSettingsManager.getAdbRestoreCommand(), s.toastCopiedAdb)
                    }
                }
            }
        }

        // 3. Backup, Onboarding, Safe Restore & Safe Uninstall (Zone 9 Danger)
        item {
            SectionLabel(text = s.secSafetyUninstall, zoneColor = ZoneDanger)
            SettingsGroupCard(zoneAccent = ZoneDanger) {
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidGlassActionButton(
                            label = s.btnExportJson,
                            icon = Icons.Rounded.Upload,
                            accent = ZoneSystem,
                            modifier = Modifier.weight(1f),
                            onClick = onExportSettingsJson
                        )
                        LiquidGlassActionButton(
                            label = s.btnImportJson,
                            icon = Icons.Rounded.Download,
                            accent = ZoneEnergy,
                            modifier = Modifier.weight(1f),
                            onClick = onImportSettingsJson
                        )
                    }

                    LiquidGlassActionButton(
                        label = s.btnCopyDiagLog,
                        icon = Icons.Rounded.Terminal,
                        accent = ZoneSystem,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val report = IslandLogger.exportDiagnosticReport()
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("dynamic_island_diag_log", report))
                        Toast.makeText(
                            context,
                            s.toastDiagLogCopied(IslandLogger.entryCount()),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    LiquidGlassActionButton(
                        label = s.btnReopenOnboarding,
                        icon = Icons.Rounded.AutoAwesome,
                        accent = ZoneStyle,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onReopenOnboarding
                    )

                    LiquidGlassActionButton(
                        label = s.btnRestoreDefaults,
                        icon = Icons.Rounded.Restore,
                        accent = ZoneSystem,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        scope.launch {
                            val res = safeSettingsManager.restoreOriginalSettings()
                            onRefreshPermissions()
                            Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                        }
                    }

                    LiquidGlassActionButton(
                        label = s.btnSafeUninstall,
                        icon = Icons.Rounded.DeleteForever,
                        danger = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        showUninstallDialog = true
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorPackSwatchCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    pack: AppColorPack,
    isDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val preview = resolveAppZonePalette(pack, isDark)
    val swatches = preview.allNineZoneColors()
    val shape = RoundedCornerShape(16.dp)
    val cardFill = Brush.verticalGradient(
        colors = listOf(
            blendColor(preview.surface, preview.z1System, if (selected) 0.16f else 0.05f).copy(alpha = if (isDark) 0.90f else 0.96f),
            preview.bg.copy(alpha = if (isDark) 0.86f else 0.92f)
        )
    )

    Column(
        modifier = modifier
            .clip(shape)
            .background(cardFill)
            .border(
                width = if (selected) 1.4.dp else 0.8.dp,
                color = if (selected) preview.z1System else preview.surfaceVariant.copy(alpha = 0.85f),
                shape = shape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = preview.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(preview.z1System),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = preview.onPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        // Complete 9-Zone Spectrum Dots Strip (Z1..Z9)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            swatches.forEach { dotColor ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
        Text(
            text = subtitle,
            fontSize = 10.sp,
            color = preview.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactChecklistRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    done: Boolean,
    doneColor: Color = OppoEmerald,
    doneBadgeText: String? = null,
    actionBadgeText: String? = null,
    onClick: () -> Unit
) {
    val s = LocalIslandStrings.current
    val palette = LocalIslandZoneColors.current
    val resolvedDoneBadge = doneBadgeText ?: s.badgeDone
    val resolvedActionBadge = actionBadgeText ?: s.badgeOpen
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiquidGlassIconBadge(
            icon = if (done) Icons.Rounded.Check else icon,
            tint = if (done) doneColor else OppoTextSecondary,
            size = 34.dp,
            iconSize = 17.dp,
            cornerRadius = 11.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
            Text(subtitle, fontSize = 11.sp, color = OppoTextSecondary, lineHeight = 14.5.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        val pillShape = RoundedCornerShape(10.dp)
        Box(
            modifier = Modifier
                .clip(pillShape)
                .background(
                    if (done) doneColor.copy(alpha = if (palette.isDark) 0.16f else 0.12f)
                    else OppoEmerald
                )
                .border(
                    width = 0.75.dp,
                    color = if (done) doneColor.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.25f),
                    shape = pillShape
                )
                .padding(horizontal = 10.dp, vertical = 5.5.dp)
        ) {
            Text(
                text = if (done) resolvedDoneBadge else resolvedActionBadge,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (done) doneColor else OppoOnPrimary
            )
        }
    }
}

@Composable
private fun CopyableCommandBox(label: String, command: String, copiedToast: String) {
    val context = LocalContext.current
    val palette = LocalIslandZoneColors.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = OppoTextSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(OppoBg.copy(alpha = if (palette.isDark) 0.65f else 0.82f))
                .border(0.8.dp, ZoneSystem.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                .padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = command,
                fontSize = 10.5.sp,
                fontFamily = FontFamily.Monospace,
                color = ZoneSystem,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("adb_cmd", command))
                    Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = ZoneSystem, modifier = Modifier.size(16.dp))
            }
        }
    }
}
