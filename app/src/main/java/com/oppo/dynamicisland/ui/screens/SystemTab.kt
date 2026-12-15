package com.oppo.dynamicisland.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoBg
import com.oppo.dynamicisland.ui.theme.OppoDanger
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurface
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.PastelGreen
import com.oppo.dynamicisland.ui.theme.ZoneBright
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
    val scope = rememberCoroutineScope()
    var showAdbCommands by remember { mutableStateOf(false) }
    var showUninstallDialog by remember { mutableStateOf(false) }

    if (showUninstallDialog) {
        AlertDialog(
            onDismissRequest = { showUninstallDialog = false },
            containerColor = OppoSurface,
            title = { Text(s.uninstallDialogTitle, color = OppoTextPrimary) },
            text = {
                Text(
                    s.uninstallDialogBody,
                    color = OppoTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUninstallDialog = false
                        scope.launch {
                            val res = safeSettingsManager.launchSafeUninstall(context)
                            Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OppoDanger)
                ) {
                    Text(s.uninstallConfirm, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUninstallDialog = false }) {
                    Text(s.cancel, color = OppoTextSecondary)
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Language & App Theme Switcher Cards
        item {
            SectionLabel(s.secLanguage)
            SettingsGroupCard {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    SegmentedPillBar(
                        options = listOf(AppLanguage.EN_US.displayName, AppLanguage.VI.displayName, AppLanguage.DE.displayName),
                        selectedIndex = when (prefs.appLanguage) {
                            AppLanguage.EN_US -> 0
                            AppLanguage.VI -> 1
                            AppLanguage.DE -> 2
                        },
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
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = s.languageDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 14.sp
                    )
                }
                GroupDivider()
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    SegmentedPillBar(
                        options = listOf(s.themeDark, s.themeLight, s.themeSystem),
                        selectedIndex = prefs.appThemeMode.id,
                        onSelect = { idx -> onSelectThemeMode(AppThemeMode.fromId(idx)) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = s.themeModeDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // 0.25. v4.3.0 Color Pack (6 Curated 9-Zone Packs) & Typography Selector
        item {
            val isDarkNow = LocalIslandZoneColors.current.isDark
            SectionLabel(s.secColorPackFont)
            SettingsGroupCard {
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    val fontOptions = listOf(
                        AppFontPreset.IBM_PLEX_SANS to s.fontIbmPlex,
                        AppFontPreset.BE_VIETNAM_PRO to s.fontBeVietnamPro,
                        AppFontPreset.SYSTEM_ROBOTO to s.fontSystemDefault
                    )
                    SegmentedPillBar(
                        options = fontOptions.map { it.second },
                        selectedIndex = fontOptions.indexOfFirst { it.first == prefs.appFontPreset }.coerceAtLeast(0),
                        onSelect = { idx -> onSelectFontPreset(fontOptions.getOrNull(idx)?.first ?: AppFontPreset.IBM_PLEX_SANS) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = s.fontPresetDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 14.5.sp
                    )
                }
            }
        }

        // 0.5. v4.0.0 Banking-Safe Dual-Mode Engine & Environment Readiness (VietinBank / Techcombank / VCB / Green SM)
        item {
            val isBankingMode = prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE
            val devClean = !permSnap.devModeEnabled && !permSnap.usbDebuggingEnabled
            val accClean = !permSnap.accessibility

            SectionLabel(s.secBankingMode)
            SettingsGroupCard {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    SegmentedPillBar(
                        options = listOf(s.hostModeBankingSafe, s.hostModeFullAccess),
                        selectedIndex = prefs.overlayHostMode.id,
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
                    modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(OppoSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.qsTileTipTitle, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                        Text(s.qsTileTipDesc, fontSize = 11.sp, color = OppoTextSecondary, lineHeight = 14.sp)
                    }
                }
                GroupDivider()
                // v4.3.0 Banking Auto-Resume Timer
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = PastelGreen, modifier = Modifier.size(16.dp))
                        Text(s.bankingAutoResumeTitle, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                    }
                    val options = listOf(0, 3, 5, 10)
                    val selectedIdx = options.indexOf(prefs.bankingAutoResumeMinutes).coerceAtLeast(0)
                    SegmentedPillBar(
                        options = listOf(s.bankingAutoResumeManual, "3m", "5m", "10m"),
                        selectedIndex = selectedIdx,
                        onSelect = { idx -> onSelectBankingAutoResume(options[idx]) }
                    )
                    Text(s.bankingAutoResumeDesc, fontSize = 11.sp, color = OppoTextSecondary, lineHeight = 14.sp)
                }
                GroupDivider()
                // v4.6.0 Zero-Drain Banking Auto-Pause Automation (ColorOS Routines / Tasker / MacroDroid)
                SettingSwitchRow(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = PastelGreen,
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(OppoBg)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${s.bankingAutoTokenLabel}: ${prefs.bankingAutomationToken}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PastelGreen
                        )
                        OutlinedButton(
                            onClick = {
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
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.bankingAutoCopySetupBtn, color = OppoTextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 1. Compact ColorOS Permissions Checklist
        item {
            SectionLabel(s.secPermissions)
            SettingsGroupCard {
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

        // 2. ColorOS Sound & Optional ADB Mode
        item {
            SectionLabel(s.secColorOsAdb)
            SettingsGroupCard {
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
                    iconTint = OppoEmerald,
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
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showAdbCommands = !showAdbCommands }
                        .padding(vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(OppoSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Terminal, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(s.adbCommandsRow, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = OppoTextPrimary, modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = if (showAdbCommands) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = OppoTextSecondary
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

        // 3. Backup, Onboarding, Safe Restore & Uninstall
        item {
            SectionLabel(s.secSafetyUninstall)
            SettingsGroupCard {
                Column(modifier = Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // JSON Backup / Restore (Android SAF — 0 storage permissions!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportSettingsJson,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.btnExportJson, color = OppoTextPrimary, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onImportSettingsJson,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = PastelGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.btnImportJson, color = OppoTextPrimary, fontSize = 12.sp)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val report = IslandLogger.exportDiagnosticReport()
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("dynamic_island_diag_log", report))
                            Toast.makeText(
                                context,
                                s.toastDiagLogCopied(IslandLogger.entryCount()),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Rounded.Terminal, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.btnCopyDiagLog, color = OppoTextPrimary, fontSize = 12.5.sp)
                    }

                    OutlinedButton(
                        onClick = onReopenOnboarding,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.btnReopenOnboarding, color = OppoTextPrimary, fontSize = 12.5.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val res = safeSettingsManager.restoreOriginalSettings()
                                onRefreshPermissions()
                                Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.btnRestoreDefaults, color = OppoTextPrimary, fontSize = 13.sp)
                    }

                    Button(
                        onClick = { showUninstallDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OppoDanger.copy(alpha = 0.16f))
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = OppoDanger, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.btnSafeUninstall, color = OppoDanger, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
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
    val swatches = listOf(
        preview.z1System,
        preview.z4Time,
        preview.z6Energy,
        preview.z7Style,
        preview.z8Weather
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) OppoEmerald.copy(alpha = 0.14f) else OppoSurfaceVariant.copy(alpha = 0.72f))
            .border(
                width = if (selected) 1.25.dp else 0.75.dp,
                color = if (selected) OppoEmerald else OppoSurfaceVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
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
                color = OppoTextPrimary,
                maxLines = 1
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(OppoEmerald),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = OppoOnPrimary,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            swatches.forEach { dotColor ->
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
        Text(
            text = subtitle,
            fontSize = 10.sp,
            color = OppoTextSecondary,
            maxLines = 1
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
    val resolvedDoneBadge = doneBadgeText ?: s.badgeDone
    val resolvedActionBadge = actionBadgeText ?: s.badgeOpen
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (done) doneColor.copy(alpha = 0.18f) else OppoSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (done) Icons.Rounded.Check else icon,
                contentDescription = null,
                tint = if (done) doneColor else OppoTextSecondary,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = OppoTextPrimary)
            Text(subtitle, fontSize = 11.sp, color = OppoTextSecondary, lineHeight = 14.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (done) OppoSurfaceVariant else OppoEmerald)
                .padding(horizontal = 10.dp, vertical = 5.dp)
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
    Column {
        Text(label, fontSize = 11.sp, color = OppoTextSecondary)
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(OppoBg)
                .border(1.dp, OppoSurfaceVariant, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = command,
                fontSize = 10.5.sp,
                fontFamily = FontFamily.Monospace,
                color = OppoEmerald,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("adb_cmd", command))
                    Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = OppoTextSecondary, modifier = Modifier.size(15.dp))
            }
        }
    }
}
