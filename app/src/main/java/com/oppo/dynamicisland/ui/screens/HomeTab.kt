package com.oppo.dynamicisland.ui.screens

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oppo.dynamicisland.BuildConfig
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.IslandUiState
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.model.RingerModeType
import com.oppo.dynamicisland.ui.PermissionSnapshot
import com.oppo.dynamicisland.ui.theme.LiquidGlassActionButton
import com.oppo.dynamicisland.ui.theme.LiquidGlassCard
import com.oppo.dynamicisland.ui.theme.LiquidGlassDialogSurface
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LiquidGlassZoneBadge
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.OppoWarning
import com.oppo.dynamicisland.ui.theme.PastelGreen
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.ZoneAudio
import com.oppo.dynamicisland.ui.theme.ZoneBright
import com.oppo.dynamicisland.ui.theme.ZoneComms
import com.oppo.dynamicisland.ui.theme.ZoneDanger
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import com.oppo.dynamicisland.ui.theme.ZoneTime
import com.oppo.dynamicisland.ui.theme.liquidGlassTileFill
import kotlin.math.roundToInt

@Composable
fun HomeTab(
    uiState: IslandUiState,
    permSnap: PermissionSnapshot,
    coordinator: IslandStateCoordinator,
    onToggleMaster: (Boolean) -> Unit,
    onSaveStudyPin: (String) -> Unit,
    onClearStudyPin: () -> Unit,
    onUpdatePomodoroDurations: (focusMin: Int, breakMin: Int) -> Unit,
    onTogglePomodoroFocusMute: (Boolean) -> Unit,
    onGoToSystemTab: () -> Unit
) {
    val s = LocalIslandStrings.current
    val palette = LocalIslandZoneColors.current
    val prefs = uiState.preferences
    var pinDraft by remember { mutableStateOf(prefs.quickStudyPinText) }
    LaunchedEffect(prefs.quickStudyPinText) {
        if (pinDraft != prefs.quickStudyPinText) {
            pinDraft = prefs.quickStudyPinText
        }
    }
    var showCustomPomoDialog by remember { mutableStateOf(false) }

    if (showCustomPomoDialog) {
        var focusMin by remember(prefs.pomodoroFocusMin) { mutableIntStateOf(prefs.pomodoroFocusMin) }
        var breakMin by remember(prefs.pomodoroBreakMin) { mutableIntStateOf(prefs.pomodoroBreakMin) }
        Dialog(
            onDismissRequest = { showCustomPomoDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LiquidGlassDialogSurface(
                modifier = Modifier.fillMaxWidth(0.90f),
                zoneAccent = ZoneTime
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
                            icon = Icons.Rounded.SelfImprovement,
                            tint = ZoneTime,
                            size = 36.dp,
                            iconSize = 19.dp
                        )
                        Text(
                            text = s.pomodoroCustomTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OppoTextPrimary
                        )
                    }

                    CompactSliderRow(
                        label = s.pomodoroFocusMinLabel,
                        valueText = "${focusMin}m",
                        value = focusMin.toFloat(),
                        range = 5f..120f,
                        accent = ZoneTime
                    ) { v ->
                        focusMin = ((v / 5f).roundToInt() * 5).coerceIn(5, 120)
                    }
                    CompactSliderRow(
                        label = s.pomodoroBreakMinLabel,
                        valueText = "${breakMin}m",
                        value = breakMin.toFloat(),
                        range = 1f..30f,
                        accent = ZoneEnergy
                    ) { v ->
                        breakMin = v.roundToInt().coerceIn(1, 30)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                onUpdatePomodoroDurations(focusMin, breakMin)
                                showCustomPomoDialog = false
                            }
                        ) {
                            Text(s.done, color = OppoTextSecondary, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        LiquidGlassActionButton(
                            label = s.pomodoroStartBtn,
                            icon = Icons.Rounded.PlayCircleOutline,
                            accent = ZoneTime,
                            filled = true
                        ) {
                            onUpdatePomodoroDurations(focusMin, breakMin)
                            coordinator.startPomodoro(focusMin, breakMin)
                            showCustomPomoDialog = false
                        }
                    }
                }
            }
        }
    }

    val isBankingSafePreferred = prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE
    val overlayCoreReady = if (isBankingSafePreferred) (permSnap.overlay || permSnap.accessibility) else permSnap.accessibility
    val missingCorePerms = listOf(overlayCoreReady, permSnap.notification).count { !it }
    val bankingAttentionNeeded = isBankingSafePreferred &&
        (permSnap.accessibility || permSnap.devModeEnabled || permSnap.usbDebuggingEnabled)

    val modeBadgeText = when {
        uiState.isBankingPaused -> s.modeBadgePaused
        uiState.activeOverlayHost == OverlayHostMode.BANKING_SAFE -> s.modeBadgeBankingSafe
        uiState.activeOverlayHost == OverlayHostMode.FULL_ACCESSIBILITY -> s.modeBadgeFullMode
        isBankingSafePreferred -> s.modeBadgeBankingSafe
        else -> s.modeBadgeFullMode
    }
    val modeBadgeColor = when {
        uiState.isBankingPaused -> ZoneBright
        uiState.activeOverlayHost == OverlayHostMode.BANKING_SAFE && !permSnap.accessibility -> ZoneEnergy
        else -> ZoneSystem
    }
    val isLiveActive = uiState.serviceConnected && prefs.masterEnabled && !uiState.isBankingPaused
    val activePackName = when (prefs.appColorPack) {
        AppColorPack.CATPPUCCIN -> s.colorPackCatppuccin
        AppColorPack.PASTEL_OCEAN -> s.colorPackPastelOcean
        AppColorPack.ROSE_PINE -> s.colorPackRosePine
        AppColorPack.NORD_ARCTIC -> s.colorPackNord
        AppColorPack.MATCHA_SAGE -> s.colorPackMatcha
        AppColorPack.GRAPHITE_PRO -> s.colorPackGraphite
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = FloatingDockBottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hero Liquid Glass Mission Control Card
        item {
            LiquidGlassCard(
                zoneAccent = modeBadgeColor,
                cornerRadius = 26.dp,
                elevated = true,
                focused = isLiveActive,
                contentPadding = PaddingValues(16.dp)
            ) {
                // Live AMOLED Cutout Silhouette Preview Strip
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF000000))
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        modeBadgeColor.copy(alpha = if (isLiveActive) 0.78f else 0.35f),
                                        Color.White.copy(alpha = 0.14f),
                                        ZoneSystem.copy(alpha = 0.40f)
                                    )
                                ),
                                shape = CircleShape
                            )
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            StatusDot(active = isLiveActive, activeColor = modeBadgeColor)
                            Text(
                                text = modeBadgeText,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = modeBadgeColor,
                                maxLines = 1
                            )
                        }
                        // Center punch-hole camera simulation
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFF314066), Color(0xFF0A0D18), Color(0xFF020306))
                                    )
                                )
                                .border(0.75.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        )
                        Text(
                            text = if (uiState.isBankingPaused && uiState.bankingResumeRemainingSec > 0) {
                                val m = uiState.bankingResumeRemainingSec / 60
                                val sec = uiState.bankingResumeRemainingSec % 60
                                "%02d:%02d".format(m, sec)
                            } else {
                                "v${BuildConfig.VERSION_NAME}"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Master Engine Switch Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = when {
                                uiState.isBankingPaused -> s.islandPausedBanking
                                uiState.serviceConnected && prefs.masterEnabled -> s.islandActive
                                else -> s.islandDisabled
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OppoTextPrimary
                        )
                        Text(
                            text = s.heroSubtitle,
                            fontSize = 11.5.sp,
                            color = OppoTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = prefs.masterEnabled,
                        onCheckedChange = onToggleMaster,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OppoOnPrimary,
                            checkedTrackColor = modeBadgeColor,
                            checkedBorderColor = modeBadgeColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3-Column Live Telemetry Strip (Engine Z6 • Palette Z7 • Core Perms Z6/Z3)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TelemetryMiniTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Shield,
                        label = s.telemetryHostLabel,
                        value = modeBadgeText,
                        tint = modeBadgeColor,
                        onClick = onGoToSystemTab
                    )
                    TelemetryMiniTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Palette,
                        label = s.telemetryThemeLabel,
                        value = activePackName,
                        tint = ZoneStyle,
                        onClick = onGoToSystemTab
                    )
                    TelemetryMiniTile(
                        modifier = Modifier.weight(1f),
                        icon = if (missingCorePerms == 0) Icons.Rounded.VerifiedUser else Icons.Rounded.WarningAmber,
                        label = s.telemetryPermsLabel,
                        value = if (missingCorePerms == 0) s.telemetryReady else s.telemetryNeedsSetup(missingCorePerms),
                        tint = if (missingCorePerms == 0) ZoneEnergy else ZoneBright,
                        onClick = onGoToSystemTab
                    )
                }

                // 1-Tap Banking Pause / Resume Glass Action Bar
                if (prefs.masterEnabled && uiState.serviceConnected) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val pauseTint = if (uiState.isBankingPaused) PastelGreen else ZoneSystem
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        pauseTint.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                                        pauseTint.copy(alpha = if (palette.isDark) 0.10f else 0.06f)
                                    )
                                )
                            )
                            .border(
                                width = 0.9.dp,
                                color = pauseTint.copy(alpha = if (palette.isDark) 0.45f else 0.34f),
                                shape = RoundedCornerShape(15.dp)
                            )
                            .clickable(role = Role.Button) { coordinator.toggleBankingPause() }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (uiState.isBankingPaused) Icons.Rounded.PlayCircleOutline else Icons.Rounded.PauseCircleOutline,
                            contentDescription = null,
                            tint = pauseTint,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Text(
                            text = when {
                                uiState.isBankingPaused && uiState.bankingResumeRemainingSec > 0 -> {
                                    val m = uiState.bankingResumeRemainingSec / 60
                                    val sec = uiState.bankingResumeRemainingSec % 60
                                    s.resumeFromBankingCountdown("%02d:%02d".format(m, sec))
                                }
                                uiState.isBankingPaused -> s.resumeFromBankingBtn
                                else -> s.pauseForBankingBtn
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                            color = if (uiState.isBankingPaused) PastelGreen else OppoTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (missingCorePerms > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassWarningBanner(
                        icon = Icons.Rounded.WarningAmber,
                        text = s.missingPermsBanner(missingCorePerms),
                        tint = OppoWarning,
                        onClick = onGoToSystemTab
                    )
                } else if (bankingAttentionNeeded) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassWarningBanner(
                        icon = Icons.Rounded.Shield,
                        text = s.bankingCheckBanner,
                        tint = OppoWarning,
                        onClick = onGoToSystemTab
                    )
                }
            }
        }

        // 2. Study & Deep Focus Studio (Zone 4 Time + Zone 7 Style Focus Mute)
        item {
            val todayIso = remember {
                try { java.time.LocalDate.now().toString() } catch (_: Exception) { "" }
            }
            val showDailyFocusBadge = prefs.dailyFocusDateIso == todayIso && prefs.dailyFocusSessions > 0

            SectionLabel(
                text = s.studyFocusSection,
                zoneColor = ZoneTime,
                trailing = if (showDailyFocusBadge) {
                    {
                        LiquidGlassZoneBadge(
                            text = s.dailyFocusBadge(prefs.dailyFocusSessions, prefs.dailyFocusMinutes),
                            tint = ZoneTime,
                            showDot = true,
                            tabular = true
                        )
                    }
                } else null
            )

            LiquidGlassCard(
                zoneAccent = ZoneTime,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    // Pomodoro Header + Focus Mute Toggle Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidGlassIconBadge(
                                icon = Icons.Rounded.SelfImprovement,
                                tint = ZoneTime,
                                size = 30.dp,
                                iconSize = 16.dp,
                                cornerRadius = 9.dp
                            )
                            Text(
                                text = s.pomodoroSectionLabel,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                        }
                        val muteOn = prefs.pomodoroFocusMuteEnabled
                        val muteShape = RoundedCornerShape(11.dp)
                        Row(
                            modifier = Modifier
                                .clip(muteShape)
                                .background(
                                    if (muteOn) ZoneStyle.copy(alpha = if (palette.isDark) 0.20f else 0.14f)
                                    else liquidGlassTileFill(palette, ZoneStyle, selected = false)
                                )
                                .border(
                                    width = 0.85.dp,
                                    color = if (muteOn) ZoneStyle.copy(alpha = 0.55f) else OppoSurfaceVariant.copy(alpha = 0.65f),
                                    shape = muteShape
                                )
                                .clickable(role = Role.Switch) { onTogglePomodoroFocusMute(!muteOn) }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = if (muteOn) ZoneStyle else OppoTextSecondary,
                                modifier = Modifier.size(13.5.dp)
                            )
                            Text(
                                text = s.pomodoroFocusMuteChip,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (muteOn) ZoneStyle else OppoTextSecondary
                            )
                        }
                    }

                    // Pomodoro Preset Launchers (25/5, 50/10, Custom + Tune button)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickPillChip(Modifier.weight(1f), Icons.Rounded.SelfImprovement, "25/5", ZoneTime) {
                            coordinator.startPomodoro(25, 5)
                        }
                        QuickPillChip(Modifier.weight(1f), Icons.Rounded.SelfImprovement, "50/10", ZoneTime) {
                            coordinator.startPomodoro(50, 10)
                        }
                        QuickPillChip(
                            Modifier.weight(1.1f),
                            Icons.Rounded.Timer,
                            "${prefs.pomodoroFocusMin}/${prefs.pomodoroBreakMin}",
                            ZoneStyle
                        ) {
                            coordinator.startPomodoro(prefs.pomodoroFocusMin, prefs.pomodoroBreakMin)
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(liquidGlassTileFill(palette, ZoneStyle, selected = false))
                                .border(0.8.dp, ZoneStyle.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .clickable(role = Role.Button) { showCustomPomoDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = s.pomodoroCustomTitle,
                                tint = ZoneStyle,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    GroupDivider()

                    // Quick Study Pin Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidGlassIconBadge(
                                icon = Icons.Rounded.PushPin,
                                tint = ZoneTime,
                                size = 28.dp,
                                iconSize = 15.dp,
                                cornerRadius = 9.dp
                            )
                            Text(
                                text = s.studyPinCardTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                        }
                        if (prefs.quickStudyPinText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(ZoneDanger.copy(alpha = 0.15f))
                                    .border(0.75.dp, ZoneDanger.copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                                    .clickable(role = Role.Button) {
                                        pinDraft = ""
                                        onClearStudyPin()
                                    }
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(s.studyPinClear, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ZoneDanger)
                            }
                        }
                    }

                    // Quick Study Pin Input Row
                    val isDirty = pinDraft.trim() != prefs.quickStudyPinText
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = pinDraft,
                            onValueChange = { if (it.length <= 120) pinDraft = it },
                            placeholder = {
                                Text(
                                    text = s.studyPinHint,
                                    fontSize = 12.sp,
                                    color = OppoTextSecondary.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ZoneTime,
                                unfocusedBorderColor = OppoSurfaceVariant.copy(alpha = 0.75f),
                                focusedContainerColor = palette.bg.copy(alpha = if (palette.isDark) 0.50f else 0.65f),
                                unfocusedContainerColor = palette.bg.copy(alpha = if (palette.isDark) 0.36f else 0.50f),
                                focusedTextColor = OppoTextPrimary,
                                unfocusedTextColor = OppoTextPrimary,
                                cursorColor = ZoneTime
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSaveStudyPin(pinDraft) }),
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isDirty) ZoneTime
                                    else liquidGlassTileFill(palette, ZoneTime, selected = false)
                                )
                                .border(
                                    width = 0.85.dp,
                                    color = if (isDirty) Color.White.copy(alpha = 0.30f) else ZoneTime.copy(alpha = 0.36f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(role = Role.Button) { onSaveStudyPin(pinDraft) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = s.studyPinSave,
                                tint = if (isDirty) OppoOnPrimary else ZoneTime,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick Live Activities Launcher (Zone 4 Time + Zone 1 System + Zone 9 Danger)
        item {
            SectionLabel(text = s.quickLiveActivities, zoneColor = ZoneSystem)
            LiquidGlassCard(
                zoneAccent = ZoneSystem,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickPillChip(Modifier.weight(1f), Icons.Rounded.HourglassTop, s.timer1m, ZoneTime) {
                        coordinator.startQuickTimer(1)
                    }
                    QuickPillChip(Modifier.weight(1f), Icons.Rounded.HourglassTop, s.timer5m, ZoneTime) {
                        coordinator.startQuickTimer(5)
                    }
                    QuickPillChip(Modifier.weight(1f), Icons.Rounded.HourglassTop, s.timer15m, ZoneTime) {
                        coordinator.startQuickTimer(15)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    QuickPillChip(Modifier.weight(1.06f), Icons.Rounded.Timer, s.stopwatch, ZoneTime) {
                        coordinator.startQuickStopwatch()
                    }
                    QuickPillChip(Modifier.weight(1.18f), Icons.Rounded.DashboardCustomize, s.quickPanel, ZoneSystem) {
                        coordinator.openQuickActions(0)
                    }
                    QuickPillChip(Modifier.weight(0.76f), Icons.Rounded.Close, s.stopTimer, ZoneDanger) {
                        coordinator.timerEngine.stopAndClear()
                    }
                }
            }
        }

        // 4. Interactive 9-Zone Test Studio (4x3 Liquid Glass Bento Grid)
        item {
            SectionLabel(text = s.testStudio, zoneColor = ZoneStyle)
            LiquidGlassCard(
                zoneAccent = ZoneStyle,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = s.homeLivePreviewHint,
                    fontSize = 11.sp,
                    color = OppoTextSecondary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.Layers, s.demoSplit, ZoneStyle) {
                            coordinator.triggerDemoSplitIsland()
                        }
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.Navigation, s.demoMaps, ZoneEnergy) {
                            coordinator.toggleDemoNavigation()
                        }
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.Downloading, s.demoDownload, ZoneAudio) {
                            coordinator.toggleDemoDownload(isUploading = false)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.MarkChatUnread, s.demoMessage, ZoneComms) {
                            coordinator.triggerDemoNotification()
                        }
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.Call, s.demoCall, ZoneEnergy) {
                            coordinator.toggleDemoCall()
                        }
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.MusicNote, s.demoMedia, ZoneStyle) {
                            coordinator.toggleDemoMedia()
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.Contactless, s.demoWallet, ZoneEnergy) {
                            coordinator.triggerDemoWalletPayment()
                        }
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.CloudUpload, s.demoSending, ZoneEnergy) {
                            coordinator.toggleDemoDownload(isUploading = true)
                        }
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.Headphones, s.demoEarbuds, ZoneAudio) {
                            coordinator.triggerDemoBluetooth()
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.Bolt, s.demoSuperVooc, ZoneEnergy) {
                            coordinator.triggerDemoSuperVooc()
                        }
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.LockOpen, s.demoUnlock, ZoneSystem) {
                            coordinator.onDeviceUnlocked(forceImmediate = true)
                        }
                        TestGridTile(Modifier.weight(1f), Icons.Rounded.NotificationsOff, s.demoSilent, ZoneDanger) {
                            coordinator.triggerDemoRinger(RingerModeType.SILENT)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(liquidGlassTileFill(palette, tint, selected = false))
            .border(0.75.dp, tint.copy(alpha = if (palette.isDark) 0.28f else 0.22f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = OppoTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = OppoTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GlassWarningBanner(
    icon: ImageVector,
    text: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(tint.copy(alpha = if (palette.isDark) 0.14f else 0.11f))
            .border(0.85.dp, tint.copy(alpha = 0.40f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            lineHeight = 15.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickPillChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(liquidGlassTileFill(palette, tint, selected = false))
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        tint.copy(alpha = if (palette.isDark) 0.36f else 0.28f),
                        tint.copy(alpha = 0.10f)
                    )
                ),
                shape = shape
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = OppoTextPrimary,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TestGridTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(liquidGlassTileFill(palette, tint, selected = false))
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tint.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.22f),
                        radius = size.width * 0.85f
                    )
                )
            }
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        tint.copy(alpha = if (palette.isDark) 0.36f else 0.26f),
                        tint.copy(alpha = 0.09f)
                    )
                ),
                shape = shape
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LiquidGlassIconBadge(
            icon = icon,
            tint = tint,
            size = 34.dp,
            iconSize = 18.dp,
            cornerRadius = 11.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = OppoTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
