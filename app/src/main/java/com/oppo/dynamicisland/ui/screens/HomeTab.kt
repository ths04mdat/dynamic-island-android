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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.BuildConfig
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.IslandUiState
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.model.RingerModeType
import com.oppo.dynamicisland.ui.PermissionSnapshot
import com.oppo.dynamicisland.ui.theme.OppoDanger
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurface
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.OppoWarning
import com.oppo.dynamicisland.ui.theme.PastelGreen
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.ZoneAudio
import com.oppo.dynamicisland.ui.theme.ZoneComms
import com.oppo.dynamicisland.ui.theme.ZoneDanger
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import com.oppo.dynamicisland.ui.theme.ZoneTime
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
        AlertDialog(
            onDismissRequest = { showCustomPomoDialog = false },
            containerColor = OppoSurface,
            title = { Text(s.pomodoroCustomTitle, color = OppoTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactSliderRow(
                        label = s.pomodoroFocusMinLabel,
                        valueText = "${focusMin}m",
                        value = focusMin.toFloat(),
                        range = 5f..120f
                    ) { v ->
                        focusMin = ((v / 5f).roundToInt() * 5).coerceIn(5, 120)
                    }
                    CompactSliderRow(
                        label = s.pomodoroBreakMinLabel,
                        valueText = "${breakMin}m",
                        value = breakMin.toFloat(),
                        range = 1f..30f
                    ) { v ->
                        breakMin = v.roundToInt().coerceIn(1, 30)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePomodoroDurations(focusMin, breakMin)
                        coordinator.startPomodoro(focusMin, breakMin)
                        showCustomPomoDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZoneTime)
                ) {
                    Text(s.pomodoroStartBtn, color = OppoOnPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onUpdatePomodoroDurations(focusMin, breakMin)
                        showCustomPomoDialog = false
                    }
                ) {
                    Text(s.done, color = OppoTextSecondary)
                }
            }
        )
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
        uiState.isBankingPaused -> OppoWarning
        uiState.activeOverlayHost == OverlayHostMode.BANKING_SAFE && !permSnap.accessibility -> PastelGreen
        else -> OppoEmerald
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Clean Hero Master Switch Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = OppoSurface),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusDot(active = uiState.serviceConnected && prefs.masterEnabled && !uiState.isBankingPaused)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        uiState.isBankingPaused -> s.islandPausedBanking
                                        uiState.serviceConnected && prefs.masterEnabled -> s.islandActive
                                        else -> s.islandDisabled
                                    },
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OppoTextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                androidx.compose.foundation.layout.Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(modeBadgeColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = modeBadgeText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = modeBadgeColor
                                    )
                                }
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    fontSize = 11.sp,
                                    color = OppoTextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = prefs.masterEnabled,
                            onCheckedChange = onToggleMaster,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OppoOnPrimary,
                                checkedTrackColor = OppoEmerald
                            )
                        )
                    }

                    // 1-Tap Banking Pause / Resume bar right inside Hero Card
                    if (prefs.masterEnabled && uiState.serviceConnected) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (uiState.isBankingPaused) PastelGreen.copy(alpha = 0.16f)
                                    else OppoSurfaceVariant
                                )
                                .clickable { coordinator.toggleBankingPause() }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (uiState.isBankingPaused) Icons.Rounded.PlayCircleOutline else Icons.Rounded.PauseCircleOutline,
                                contentDescription = null,
                                tint = if (uiState.isBankingPaused) PastelGreen else OppoEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(OppoWarning.copy(alpha = 0.14f))
                                .clickable(onClick = onGoToSystemTab)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = OppoWarning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.missingPermsBanner(missingCorePerms),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = OppoWarning,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else if (bankingAttentionNeeded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(OppoWarning.copy(alpha = 0.12f))
                                .clickable(onClick = onGoToSystemTab)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = OppoWarning, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.bankingCheckBanner,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = OppoWarning,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Study & Deep Focus Card (Pomodoro + Focus Mute + Daily Focus Stats + Quick Study Pin)
        item {
            val todayIso = remember {
                try { java.time.LocalDate.now().toString() } catch (_: Exception) { "" }
            }
            val showDailyFocusBadge = prefs.dailyFocusDateIso == todayIso && prefs.dailyFocusSessions > 0
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel(s.studyFocusSection)
                if (showDailyFocusBadge) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(ZoneTime.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            text = s.dailyFocusBadge(prefs.dailyFocusSessions, prefs.dailyFocusMinutes),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                            color = ZoneTime
                        )
                    }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = OppoSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Pomodoro Header + Focus Mute Toggle Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = ZoneTime, modifier = Modifier.size(17.dp))
                            Text(s.pomodoroSectionLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OppoTextPrimary)
                        }
                        val muteOn = prefs.pomodoroFocusMuteEnabled
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (muteOn) ZoneStyle.copy(alpha = 0.18f) else OppoSurfaceVariant)
                                .border(
                                    width = if (muteOn) 0.85.dp else 0.dp,
                                    color = if (muteOn) ZoneStyle.copy(alpha = 0.45f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onTogglePomodoroFocusMute(!muteOn) }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = if (muteOn) ZoneStyle else OppoTextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = s.pomodoroFocusMuteChip,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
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
                                .size(38.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(OppoSurfaceVariant)
                                .clickable { showCustomPomoDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = s.pomodoroCustomTitle, tint = ZoneStyle, modifier = Modifier.size(17.dp))
                        }
                    }

                    GroupDivider()

                    // Quick Study Pin (Bidirectional sync with Dynamic Island Controls!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.PushPin, contentDescription = null, tint = ZoneTime, modifier = Modifier.size(16.dp))
                            Text(s.studyPinCardTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OppoTextPrimary)
                        }
                        if (prefs.quickStudyPinText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(ZoneDanger.copy(alpha = 0.14f))
                                    .clickable {
                                        pinDraft = ""
                                        onClearStudyPin()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(s.studyPinClear, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ZoneDanger)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = pinDraft,
                            onValueChange = { if (it.length <= 120) pinDraft = it },
                            placeholder = { Text(s.studyPinHint, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSaveStudyPin(pinDraft) }),
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (pinDraft.trim() != prefs.quickStudyPinText) ZoneTime else OppoSurfaceVariant)
                                .clickable { onSaveStudyPin(pinDraft) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = s.studyPinSave,
                                tint = if (pinDraft.trim() != prefs.quickStudyPinText) OppoOnPrimary else ZoneTime,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick Live Activities Launcher
        item {
            SectionLabel(s.quickLiveActivities)
            Card(
                colors = CardDefaults.cardColors(containerColor = OppoSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickPillChip(Modifier.weight(1f), Icons.Rounded.Timer, s.stopwatch, ZoneTime) {
                            coordinator.startQuickStopwatch()
                        }
                        QuickPillChip(Modifier.weight(1f), Icons.Rounded.DashboardCustomize, s.quickPanel, ZoneSystem) {
                            coordinator.openQuickActions(0)
                        }
                        QuickPillChip(Modifier.weight(0.75f), Icons.Rounded.Close, s.stopTimer, ZoneDanger) {
                            coordinator.timerEngine.stopAndClear()
                        }
                    }
                }
            }
        }

        // 4. Interactive Test Studio (4x3 Grid covering all 9 semantic zones!)
        item {
            SectionLabel(s.testStudio)
            Card(
                colors = CardDefaults.cardColors(containerColor = OppoSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
private fun QuickPillChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(OppoSurfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = OppoTextPrimary,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            maxLines = 1,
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(OppoSurfaceVariant)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = OppoTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
