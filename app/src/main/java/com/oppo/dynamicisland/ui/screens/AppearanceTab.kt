package com.oppo.dynamicisland.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraFront
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.IDLE_BORDER_OFF
import com.oppo.dynamicisland.core.model.IDLE_BORDER_RAINBOW
import com.oppo.dynamicisland.core.model.IslandCalibration
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.ScreenCalibrationProfile
import com.oppo.dynamicisland.ui.theme.LiquidGlassActionButton
import com.oppo.dynamicisland.ui.theme.LiquidGlassCard
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.ZoneAudio
import com.oppo.dynamicisland.ui.theme.ZoneComms
import com.oppo.dynamicisland.ui.theme.ZoneDanger
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import com.oppo.dynamicisland.ui.theme.liquidGlassTileFill
import com.oppo.dynamicisland.ui.theme.rainbowSpectrum
import com.oppo.dynamicisland.ui.theme.zoneColors
import java.util.Locale
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Liquid Glass Geometry & 120Hz Fluid Motion Studio:
 * - Top Segmented Bar: [Home Screen] | [Lock Screen] | [Motion]
 * - Both Home & Lock independently calibrate all 6 Island categories with Semantic Zone coding:
 *   1. Idle Pill (Z1)  2. Media & Live (Z2)  3. Notif Alerts (Z5)
 *   4. System Events (Z6)  5. Expanded Panel (Z7)  6. Split Bubble (Z7)
 */
@Composable
fun AppearanceTab(
    prefs: IslandPreferences,
    isExpanded: Boolean,
    onUpdateCalibration: ((IslandCalibration) -> IslandCalibration) -> Unit,
    onToggleAlwaysOn: (Boolean) -> Unit,
    onSetIdleBorderColorMode: (Int) -> Unit,
    onSetIdleBorderWidthDp: (Float) -> Unit,
    onSetIdleBorderBrightness: (Float) -> Unit,
    onSetIdleBorderRainbowAnimated: (Boolean) -> Unit,
    onSetAmbientGlowIntensity: (Float) -> Unit,
    onSetMarqueeSpeed: (Float) -> Unit,
    onSetLyricsTwoLine: (Boolean) -> Unit,
    onToggleSizingPreview: () -> Unit,
    onTestNotif: () -> Unit,
    onTestMedia: () -> Unit,
    onTestSplit: () -> Unit,
    onTestCharge: () -> Unit,
    onTestWallet: () -> Unit,
    onTestUnlock: () -> Unit,
    onTestEarbuds: () -> Unit,
    onTestSilent: () -> Unit
) {
    val s = LocalIslandStrings.current
    val cal = prefs.calibration
    val maxOffsetXDp = ((LocalConfiguration.current.screenWidthDp / 2f) - 44f).coerceIn(40f, 180f)
    val offsetXRange = -maxOffsetXDp..maxOffsetXDp
    // 0 = Home Screen, 1 = Lock Screen, 2 = Motion & Physics
    var subTab by remember { mutableIntStateOf(0) }
    var openCards by remember { mutableStateOf(setOf(0)) }

    fun toggleCard(id: Int) {
        openCards = if (openCards.contains(id)) openCards - id else openCards + id
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = FloatingDockBottomClearance),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // Top Segmented Selector: Home Screen | Lock Screen | Motion
        item {
            SegmentedPillBar(
                options = listOf(s.homeScreen, s.lockScreen, s.subTabMotion),
                selectedIndex = subTab,
                activeColor = ZoneStyle,
                onSelect = { subTab = it }
            )
        }

        if (subTab == 0 || subTab == 1) {
            val isLock = subTab == 1
            val profile = if (isLock) cal.lock else cal.home

            fun updateProfile(transform: (ScreenCalibrationProfile) -> ScreenCalibrationProfile) {
                onUpdateCalibration { current ->
                    if (isLock) current.copy(lock = transform(current.lock))
                    else current.copy(home = transform(current.home))
                }
            }

            // Cutout Hardware Blueprint + Lock Screen Helper Glass Card
            item {
                LiquidGlassCard(
                    zoneAccent = if (isLock) ZoneStyle else ZoneSystem,
                    cornerRadius = 20.dp,
                    elevated = true,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Hardware Punch-Hole Cutout Indicator Emblem
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF000000))
                                .border(0.9.dp, ZoneSystem.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFF3A4E7A), Color(0xFF070A12))
                                        )
                                    )
                                    .border(0.8.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (cal.cutoutDetected) {
                                    s.cutoutDetectedLabel(cal.cutoutWidthPx, cal.cutoutHeightPx)
                                } else {
                                    s.cutoutDefaultLabel
                                },
                                fontSize = 12.sp,
                                color = ZoneSystem,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
                            )
                            if (isLock) {
                                Text(
                                    text = s.lockscreenCalDesc,
                                    fontSize = 11.sp,
                                    color = OppoTextSecondary,
                                    lineHeight = 14.5.sp
                                )
                            }
                        }
                    }

                    if (isLock) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LiquidGlassActionButton(
                            label = s.copyAllFromHome,
                            icon = Icons.Rounded.ContentCopy,
                            accent = ZoneStyle,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            onUpdateCalibration { it.copy(lock = it.home) }
                        }
                    }
                }
            }

            // 1. IDLE PILL (Zone 1 System)
            item {
                IslandStyleAccordionCard(
                    icon = Icons.Rounded.CameraFront,
                    iconTint = ZoneSystem,
                    title = s.secIdlePill,
                    summary = "${profile.idleWidthDp.roundToInt()}×${profile.idleHeightDp.roundToInt()} dp",
                    expanded = openCards.contains(0),
                    onToggleExpand = { toggleCard(0) },
                    testLabel = if (prefs.alwaysOnPill) s.btnHideIdle else s.btnShowIdle,
                    onTestClick = { onToggleAlwaysOn(!prefs.alwaysOnPill) }
                ) {
                    SettingSwitchRow(
                        icon = Icons.Rounded.Visibility,
                        iconTint = ZoneSystem,
                        title = s.showPillWhileCalibrating,
                        checked = prefs.alwaysOnPill,
                        onCheckedChange = onToggleAlwaysOn
                    )
                    CompactSliderRow(s.offsetX, "${profile.idleOffsetXDp.roundToInt()} dp", profile.idleOffsetXDp.coerceIn(offsetXRange), offsetXRange, ZoneSystem) { v ->
                        updateProfile { it.copy(idleOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.idleOffsetYDp.roundToInt()} dp", profile.idleOffsetYDp, 0f..56f, ZoneSystem) { v ->
                        updateProfile { it.copy(idleOffsetYDp = v) }
                    }
                    CompactSliderRow(s.baseWidth, "${profile.idleWidthDp.roundToInt()} dp", profile.idleWidthDp, 40f..240f, ZoneSystem) { v ->
                        updateProfile { it.copy(idleWidthDp = v) }
                    }
                    CompactSliderRow(s.baseHeight, "${profile.idleHeightDp.roundToInt()} dp", profile.idleHeightDp, 20f..56f, ZoneSystem) { v ->
                        updateProfile { it.copy(idleHeightDp = v) }
                    }
                    CompactSliderRow(s.baseCornerRadius, "${profile.idleCornerRadiusDp.roundToInt()} dp", profile.idleCornerRadiusDp, 8f..32f, ZoneSystem) { v ->
                        updateProfile { it.copy(idleCornerRadiusDp = v) }
                    }
                    GroupDivider()
                    IdleBorderCustomizerBlock(
                        colorMode = prefs.idleBorderColorMode,
                        widthDp = prefs.idleBorderWidthDp,
                        brightness = prefs.idleBorderBrightness,
                        rainbowAnimated = prefs.idleBorderRainbowAnimated,
                        onSelectColorMode = onSetIdleBorderColorMode,
                        onChangeWidthDp = onSetIdleBorderWidthDp,
                        onChangeBrightness = onSetIdleBorderBrightness,
                        onToggleRainbowAnimated = onSetIdleBorderRainbowAnimated
                    )
                }
            }

            // 2. MEDIA & LIVE ACTIVITIES (Zone 2 Audio)
            item {
                IslandStyleAccordionCard(
                    icon = Icons.Rounded.MusicNote,
                    iconTint = ZoneAudio,
                    title = s.secCompactState,
                    summary = "${profile.compactWidthDp.roundToInt()}×${profile.compactHeightDp.roundToInt()} dp",
                    expanded = openCards.contains(1),
                    onToggleExpand = { toggleCard(1) },
                    testLabel = s.btnTestMedia,
                    onTestClick = onTestMedia
                ) {
                    CompactSliderRow(s.offsetX, "${profile.compactOffsetXDp.roundToInt()} dp", profile.compactOffsetXDp.coerceIn(offsetXRange), offsetXRange, ZoneAudio) { v ->
                        updateProfile { it.copy(compactOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.compactOffsetYDp.roundToInt()} dp", profile.compactOffsetYDp, 0f..56f, ZoneAudio) { v ->
                        updateProfile { it.copy(compactOffsetYDp = v) }
                    }
                    CompactSliderRow(s.compactWidth, "${profile.compactWidthDp.roundToInt()} dp", profile.compactWidthDp, 84f..356f, ZoneAudio) { v ->
                        updateProfile { it.copy(compactWidthDp = v) }
                    }
                    CompactSliderRow(s.compactHeight, "${profile.compactHeightDp.roundToInt()} dp", profile.compactHeightDp, 24f..64f, ZoneAudio) { v ->
                        updateProfile { it.copy(compactHeightDp = v) }
                    }
                    SyncPositionWithIdleButton(s.copyFromIdle, ZoneAudio) {
                        updateProfile { it.copy(compactOffsetXDp = it.idleOffsetXDp, compactOffsetYDp = it.idleOffsetYDp) }
                    }
                }
            }

            // 3. NOTIFICATION ALERTS (Zone 5 Comms)
            item {
                IslandStyleAccordionCard(
                    icon = Icons.Rounded.MarkChatUnread,
                    iconTint = ZoneComms,
                    title = s.secTransientState,
                    summary = "${profile.notifWidthDp.roundToInt()}×${profile.notifHeightDp.roundToInt()} dp",
                    expanded = openCards.contains(2),
                    onToggleExpand = { toggleCard(2) },
                    testLabel = s.btnTestNotif,
                    onTestClick = onTestNotif
                ) {
                    CompactSliderRow(s.offsetX, "${profile.notifOffsetXDp.roundToInt()} dp", profile.notifOffsetXDp.coerceIn(offsetXRange), offsetXRange, ZoneComms) { v ->
                        updateProfile { it.copy(notifOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.notifOffsetYDp.roundToInt()} dp", profile.notifOffsetYDp, 0f..56f, ZoneComms) { v ->
                        updateProfile { it.copy(notifOffsetYDp = v) }
                    }
                    CompactSliderRow(s.transientWidth, "${profile.notifWidthDp.roundToInt()} dp", profile.notifWidthDp, 100f..356f, ZoneComms) { v ->
                        updateProfile { it.copy(notifWidthDp = v) }
                    }
                    CompactSliderRow(s.transientHeight, "${profile.notifHeightDp.roundToInt()} dp", profile.notifHeightDp, 26f..96f, ZoneComms) { v ->
                        updateProfile { it.copy(notifHeightDp = v) }
                    }
                    SyncPositionWithIdleButton(s.copyFromIdle, ZoneComms) {
                        updateProfile { it.copy(notifOffsetXDp = it.idleOffsetXDp, notifOffsetYDp = it.idleOffsetYDp) }
                    }
                }
            }

            // 4. SYSTEM STATUS / CONFIG ISLANDS (Zone 6 Energy)
            item {
                IslandStyleAccordionCard(
                    icon = Icons.Rounded.Bolt,
                    iconTint = ZoneEnergy,
                    title = s.secSystemConfigState,
                    summary = "${profile.systemWidthDp.roundToInt()}×${profile.systemHeightDp.roundToInt()} dp",
                    expanded = openCards.contains(3),
                    onToggleExpand = { toggleCard(3) },
                    testLabel = s.btnTestMedia,
                    onTestClick = onTestCharge
                ) {
                    Text(
                        text = s.systemConfigDesc,
                        fontSize = 11.sp,
                        color = OppoTextSecondary,
                        lineHeight = 14.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniTestChip(Modifier.weight(1f), Icons.Rounded.Contactless, s.demoWallet, ZoneEnergy, onTestWallet)
                        MiniTestChip(Modifier.weight(1f), Icons.Rounded.LockOpen, s.demoUnlock, ZoneSystem, onTestUnlock)
                        MiniTestChip(Modifier.weight(1f), Icons.Rounded.Headphones, s.demoEarbuds, ZoneAudio, onTestEarbuds)
                        MiniTestChip(Modifier.weight(1f), Icons.Rounded.NotificationsOff, s.demoSilent, ZoneDanger, onTestSilent)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    CompactSliderRow(s.offsetX, "${profile.systemOffsetXDp.roundToInt()} dp", profile.systemOffsetXDp.coerceIn(offsetXRange), offsetXRange, ZoneEnergy) { v ->
                        updateProfile { it.copy(systemOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.systemOffsetYDp.roundToInt()} dp", profile.systemOffsetYDp, 0f..56f, ZoneEnergy) { v ->
                        updateProfile { it.copy(systemOffsetYDp = v) }
                    }
                    CompactSliderRow(s.systemConfigWidth, "${profile.systemWidthDp.roundToInt()} dp", profile.systemWidthDp, 104f..340f, ZoneEnergy) { v ->
                        updateProfile { it.copy(systemWidthDp = v) }
                    }
                    CompactSliderRow(s.systemConfigHeight, "${profile.systemHeightDp.roundToInt()} dp", profile.systemHeightDp, 26f..68f, ZoneEnergy) { v ->
                        updateProfile { it.copy(systemHeightDp = v) }
                    }
                    SyncPositionWithIdleButton(s.copyFromIdle, ZoneEnergy) {
                        updateProfile { it.copy(systemOffsetXDp = it.idleOffsetXDp, systemOffsetYDp = it.idleOffsetYDp) }
                    }
                }
            }

            // 5. EXPANDED PANEL (Zone 7 Style)
            item {
                IslandStyleAccordionCard(
                    icon = Icons.Rounded.OpenInFull,
                    iconTint = ZoneStyle,
                    title = s.secExpandedState,
                    summary = "${profile.expandedWidthDp.roundToInt()}×${profile.expandedHeightDp.roundToInt()} dp",
                    expanded = openCards.contains(4),
                    onToggleExpand = { toggleCard(4) },
                    testLabel = if (isExpanded) s.btnCollapse else s.btnTestExpand,
                    onTestClick = onToggleSizingPreview
                ) {
                    CompactSliderRow(s.offsetX, "${profile.expandedOffsetXDp.roundToInt()} dp", profile.expandedOffsetXDp.coerceIn(offsetXRange), offsetXRange, ZoneStyle) { v ->
                        updateProfile { it.copy(expandedOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.expandedOffsetYDp.roundToInt()} dp", profile.expandedOffsetYDp, 0f..72f, ZoneStyle) { v ->
                        updateProfile { it.copy(expandedOffsetYDp = v) }
                    }
                    CompactSliderRow(s.expandedWidth, "${profile.expandedWidthDp.roundToInt()} dp", profile.expandedWidthDp, 140f..356f, ZoneStyle) { v ->
                        updateProfile { it.copy(expandedWidthDp = v) }
                    }
                    CompactSliderRow(s.expandedHeight, "${profile.expandedHeightDp.roundToInt()} dp", profile.expandedHeightDp, 76f..320f, ZoneStyle) { v ->
                        updateProfile { it.copy(expandedHeightDp = v) }
                    }
                    CompactSliderRow(s.expandedCornerRadius, "${profile.expandedCornerRadiusDp.roundToInt()} dp", profile.expandedCornerRadiusDp, 8f..48f, ZoneStyle) { v ->
                        updateProfile { it.copy(expandedCornerRadiusDp = v) }
                    }
                    SyncPositionWithIdleButton(s.copyFromIdle, ZoneStyle) {
                        updateProfile { it.copy(expandedOffsetXDp = it.idleOffsetXDp, expandedOffsetYDp = it.idleOffsetYDp) }
                    }
                }
            }

            // 6. SPLIT BUBBLE (Zone 7 Style)
            item {
                IslandStyleAccordionCard(
                    icon = Icons.Rounded.Layers,
                    iconTint = ZoneStyle,
                    title = s.secSplitBubble,
                    summary = "${profile.splitBubbleSizeDp.roundToInt()} dp • ${if (profile.splitBubbleOnLeft) s.bubbleLeftShort else s.bubbleRightShort}",
                    expanded = openCards.contains(5),
                    onToggleExpand = { toggleCard(5) },
                    testLabel = s.btnTestSplit,
                    onTestClick = onTestSplit
                ) {
                    Text(s.splitBubblePosition, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    SegmentedPillBar(
                        options = listOf(s.bubbleLeft, s.bubbleRight),
                        selectedIndex = if (profile.splitBubbleOnLeft) 0 else 1,
                        activeColor = ZoneStyle,
                        onSelect = { idx ->
                            updateProfile { it.copy(splitBubbleOnLeft = idx == 0) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CompactSliderRow(s.bubbleSize, "${profile.splitBubbleSizeDp.roundToInt()} dp", profile.splitBubbleSizeDp, 22f..56f, ZoneStyle) { v ->
                        updateProfile { it.copy(splitBubbleSizeDp = v) }
                    }
                    CompactSliderRow(s.bubbleGap, "${profile.splitBubbleGapDp.roundToInt()} dp", profile.splitBubbleGapDp, 0f..28f, ZoneStyle) { v ->
                        updateProfile { it.copy(splitBubbleGapDp = v) }
                    }
                }
            }
        } else {
            // SUB-TAB 2: Fluid Non-Bouncy Motion & 120Hz Physics
            item {
                IslandStyleAccordionCard(
                    icon = Icons.Rounded.Animation,
                    iconTint = ZoneStyle,
                    title = s.secSpringPresets,
                    summary = "%.2f • %d".format(cal.springDamping, cal.springStiffness.roundToInt()),
                    expanded = true,
                    onToggleExpand = {},
                    testLabel = if (isExpanded) s.btnCollapse else s.btnTestExpand,
                    onTestClick = onToggleSizingPreview
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpringPresetCard(
                            modifier = Modifier.weight(1f),
                            title = s.presetFluidSilk,
                            subtitle = "0.96 • 460",
                            curveMode = 0,
                            selected = cal.springDamping >= 0.94f && cal.springStiffness <= 520f
                        ) {
                            onUpdateCalibration { it.copy(springDamping = 0.96f, springStiffness = 460f) }
                        }
                        SpringPresetCard(
                            modifier = Modifier.weight(1f),
                            title = s.presetSnappy,
                            subtitle = "0.98 • 660",
                            curveMode = 1,
                            selected = cal.springDamping >= 0.95f && cal.springStiffness > 560f
                        ) {
                            onUpdateCalibration { it.copy(springDamping = 0.98f, springStiffness = 660f) }
                        }
                        SpringPresetCard(
                            modifier = Modifier.weight(1f),
                            title = s.presetGentleElastic,
                            subtitle = "0.86 • 440",
                            curveMode = 2,
                            selected = cal.springDamping < 0.92f
                        ) {
                            onUpdateCalibration { it.copy(springDamping = 0.86f, springStiffness = 440f) }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    CompactSliderRow(
                        label = s.springDampingLabel,
                        valueText = "%.2f".format(cal.springDamping),
                        value = cal.springDamping,
                        range = 0.72f..1.00f,
                        accent = ZoneStyle
                    ) { v -> onUpdateCalibration { it.copy(springDamping = v) } }

                    CompactSliderRow(
                        label = s.springStiffnessLabel,
                        valueText = "${cal.springStiffness.roundToInt()}",
                        value = cal.springStiffness,
                        range = 280f..900f,
                        accent = ZoneStyle
                    ) { v -> onUpdateCalibration { it.copy(springStiffness = v) } }
                }
            }

            // Music Studio Visuals (Zone 2 Audio)
            item {
                IslandStyleAccordionCard(
                    icon = Icons.Rounded.MusicNote,
                    iconTint = ZoneAudio,
                    title = s.secMusicStudioVisuals,
                    summary = "${(prefs.ambientGlowIntensity * 100f).roundToInt()}% • ${prefs.marqueeSpeedDp.roundToInt()} dp/s",
                    expanded = true,
                    onToggleExpand = {},
                    testLabel = s.btnTestMedia,
                    onTestClick = onTestMedia
                ) {
                    CompactSliderRow(
                        label = s.ambientGlowIntensityLabel,
                        valueText = "${(prefs.ambientGlowIntensity * 100f).roundToInt()}%",
                        value = prefs.ambientGlowIntensity,
                        range = 0.25f..1.50f,
                        accent = ZoneAudio,
                        onChange = onSetAmbientGlowIntensity
                    )
                    CompactSliderRow(
                        label = s.marqueeSpeedLabel,
                        valueText = "${prefs.marqueeSpeedDp.roundToInt()} dp/s",
                        value = prefs.marqueeSpeedDp,
                        range = 18f..60f,
                        accent = ZoneAudio,
                        onChange = onSetMarqueeSpeed
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.Lyrics,
                        iconTint = ZoneAudio,
                        title = s.lyricsTwoLineTitle,
                        subtitle = s.lyricsTwoLineDesc,
                        checked = prefs.lyricsTwoLineMode,
                        onCheckedChange = onSetLyricsTwoLine
                    )
                }
            }
        }

        // Global Reset Button
        item {
            LiquidGlassActionButton(
                label = s.resetAllCalibration,
                icon = Icons.Rounded.Restore,
                accent = ZoneSystem,
                modifier = Modifier.fillMaxWidth()
            ) {
                onUpdateCalibration { current ->
                    IslandCalibration(
                        cutoutDetected = current.cutoutDetected,
                        cutoutWidthPx = current.cutoutWidthPx,
                        cutoutHeightPx = current.cutoutHeightPx,
                        cutoutTopPx = current.cutoutTopPx
                    )
                }
            }
        }
    }
}

@Composable
private fun IslandStyleAccordionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    summary: String,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    testLabel: String,
    onTestClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val chevronRot by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "accordionChevron"
    )

    LiquidGlassCard(
        zoneAccent = iconTint,
        cornerRadius = 22.dp,
        focused = expanded,
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggleExpand)
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassIconBadge(
                icon = icon,
                tint = iconTint,
                size = 34.dp,
                iconSize = 18.dp,
                cornerRadius = 11.dp
            )
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = OppoTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = summary,
                    fontSize = 10.5.sp,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                    color = OppoTextSecondary,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            // Zone-coded Inline Live Test Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(iconTint.copy(alpha = if (palette.isDark) 0.18f else 0.13f))
                    .border(0.8.dp, iconTint.copy(alpha = if (palette.isDark) 0.45f else 0.34f), RoundedCornerShape(11.dp))
                    .clickable(role = Role.Button, onClick = onTestClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = iconTint, modifier = Modifier.size(13.5.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = testLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = iconTint,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = if (expanded) iconTint else OppoTextSecondary,
                modifier = Modifier.size(20.dp).rotate(chevronRot)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                content = content
            )
        }
    }
}

@Composable
private fun SyncPositionWithIdleButton(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Spacer(modifier = Modifier.height(6.dp))
    LiquidGlassActionButton(
        label = label,
        icon = Icons.Rounded.Sync,
        accent = accent,
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    )
}

@Composable
private fun MiniTestChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(liquidGlassTileFill(palette, tint, selected = false))
            .border(0.75.dp, tint.copy(alpha = if (palette.isDark) 0.32f else 0.24f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 9.5.sp,
            color = OppoTextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Spring Physics Preset Card with miniature Canvas step-response curve visualizing:
 * 0 = Fluid Silk (critically damped glide), 1 = Snappy (steep high-stiffness lock), 2 = Gentle Elastic (soft wave).
 */
@Composable
private fun SpringPresetCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    curveMode: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(15.dp)
    val accent = ZoneStyle
    val curveColor = if (selected) accent else OppoTextSecondary
    Column(
        modifier = modifier
            .clip(shape)
            .background(liquidGlassTileFill(palette, accent, selected = selected))
            .border(
                width = if (selected) 1.2.dp else 0.75.dp,
                color = if (selected) accent.copy(alpha = 0.72f) else accent.copy(alpha = 0.22f),
                shape = shape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Mini Canvas Spring Curve Preview
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .padding(horizontal = 4.dp)
        ) {
            val w = size.width
            val h = size.height
            val targetY = h * 0.26f
            // Baseline dashed-feel reference
            drawLine(
                color = accent.copy(alpha = 0.22f),
                start = Offset(0f, targetY),
                end = Offset(w, targetY),
                strokeWidth = 1.dp.toPx()
            )
            val path = Path()
            val steps = 28
            for (i in 0..steps) {
                val t = i.toFloat() / steps.toFloat()
                val response = when (curveMode) {
                    0 -> 1f - exp(-5.2f * t) // Fluid Silk: silky zero-overshoot glide
                    1 -> 1f - exp(-9.5f * t) // Snappy: immediate steep lock
                    else -> 1f - exp(-4.0f * t) * (1f - 0.34f * sin(12.5f * t)) // Gentle Elastic: subtle organic ripple
                }
                val x = w * t
                val y = h * 0.90f - (h * 0.64f) * response
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = curveColor,
                style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = OppoTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            color = if (selected) accent else OppoTextSecondary
        )
    }
}

@Composable
private fun IdleBorderCustomizerBlock(
    colorMode: Int,
    widthDp: Float,
    brightness: Float,
    rainbowAnimated: Boolean,
    onSelectColorMode: (Int) -> Unit,
    onChangeWidthDp: (Float) -> Unit,
    onChangeBrightness: (Float) -> Unit,
    onToggleRainbowAnimated: (Boolean) -> Unit
) {
    val s = LocalIslandStrings.current
    val palette = LocalIslandZoneColors.current
    val packColors = remember(palette) { palette.zoneColors() }
    val rainbowColors = remember(palette) { palette.rainbowSpectrum() }
    val activeAccent = when (colorMode) {
        IDLE_BORDER_OFF -> OppoTextSecondary
        IDLE_BORDER_RAINBOW -> ZoneStyle
        else -> packColors.getOrElse(colorMode) { ZoneSystem }
    }
    val modeBadgeText = when (colorMode) {
        IDLE_BORDER_OFF -> s.idleBorderOff
        IDLE_BORDER_RAINBOW -> s.idleBorderRainbow
        else -> s.zoneNames.getOrNull(colorMode) ?: "Z${colorMode + 1}"
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = s.idleBorderTitle,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = OppoTextPrimary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(activeAccent.copy(alpha = if (palette.isDark) 0.18f else 0.12f))
                    .border(0.75.dp, activeAccent.copy(alpha = 0.42f), RoundedCornerShape(9.dp))
                    .padding(horizontal = 8.dp, vertical = 2.5.dp)
            ) {
                Text(
                    text = modeBadgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = activeAccent,
                    maxLines = 1
                )
            }
        }

        // Row 1: Off + Z1..Z5 (6 swatches, comfortably fits 360dp!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Off swatch
            val offSelected = colorMode == IDLE_BORDER_OFF
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (offSelected) OppoTextPrimary.copy(alpha = 0.16f)
                        else palette.surfaceVariant.copy(alpha = 0.55f)
                    )
                    .border(
                        width = if (offSelected) 1.8.dp else 0.8.dp,
                        color = if (offSelected) OppoTextPrimary else OppoTextSecondary.copy(alpha = 0.35f),
                        shape = CircleShape
                    )
                    .clickable(role = Role.RadioButton) { onSelectColorMode(IDLE_BORDER_OFF) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = s.idleBorderOff,
                    tint = if (offSelected) OppoTextPrimary else OppoTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            for (idx in 0..4) {
                val c = packColors[idx]
                val selected = colorMode == idx
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(
                            width = if (selected) 2.2.dp else 0.9.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.24f),
                            shape = CircleShape
                        )
                        .clickable(role = Role.RadioButton) { onSelectColorMode(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = palette.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Row 2: Z6..Z9 + 7-Color Rainbow Swatch (5 swatches)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (idx in 5..8) {
                val c = packColors[idx]
                val selected = colorMode == idx
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(
                            width = if (selected) 2.2.dp else 0.9.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.24f),
                            shape = CircleShape
                        )
                        .clickable(role = Role.RadioButton) { onSelectColorMode(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = palette.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 7-Color Pastel Rainbow Pill Button
            val rainbowSelected = colorMode == IDLE_BORDER_RAINBOW
            val rainbowBrush = remember(rainbowColors) {
                Brush.sweepGradient(colors = rainbowColors + rainbowColors.first())
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (rainbowSelected) ZoneStyle.copy(alpha = if (palette.isDark) 0.24f else 0.16f)
                        else palette.surfaceVariant.copy(alpha = 0.50f)
                    )
                    .border(
                        width = if (rainbowSelected) 1.8.dp else 1.1.dp,
                        brush = rainbowBrush,
                        shape = CircleShape
                    )
                    .clickable(role = Role.RadioButton) { onSelectColorMode(IDLE_BORDER_RAINBOW) }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(rainbowBrush)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = s.idleBorderRainbow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = OppoTextPrimary,
                    maxLines = 1
                )
            }
        }

        AnimatedVisibility(visible = colorMode == IDLE_BORDER_RAINBOW) {
            SettingSwitchRow(
                icon = Icons.Rounded.AutoAwesome,
                iconTint = ZoneStyle,
                title = s.idleBorderRainbowAnimTitle,
                subtitle = s.idleBorderRainbowAnimDesc,
                checked = rainbowAnimated,
                onCheckedChange = onToggleRainbowAnimated
            )
        }

        AnimatedVisibility(visible = colorMode != IDLE_BORDER_OFF) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                CompactSliderRow(
                    s.idleBorderWidthLabel,
                    String.format(Locale.US, "%.1f dp", widthDp),
                    widthDp.coerceIn(0.5f, 2.5f),
                    0.5f..2.5f,
                    activeAccent,
                    onChangeWidthDp
                )
                CompactSliderRow(
                    s.idleBorderBrightnessLabel,
                    "${(brightness * 100f).roundToInt()}%",
                    brightness.coerceIn(0.15f, 1.0f),
                    0.15f..1.0f,
                    activeAccent,
                    onChangeBrightness
                )
            }
        }
    }
}
