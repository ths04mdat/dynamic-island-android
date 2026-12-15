package com.oppo.dynamicisland.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraFront
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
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
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.IslandCalibration
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.ScreenCalibrationProfile
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoSurface
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.ZoneAudio
import com.oppo.dynamicisland.ui.theme.ZoneComms
import com.oppo.dynamicisland.ui.theme.ZoneDanger
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import kotlin.math.roundToInt

/**
 * Reorganized Style & Motion tab (v3.3.0):
 * - Top Segmented Bar: [Home Screen] | [Lock Screen] | [Motion]
 * - Both Home & Lock independently configure all 6 Island categories:
 *   1. Idle Pill  2. Media & Live  3. Notif Alerts  4. System Events (Charge/Wallet/Unlock/BT/Ringer)
 *   5. Expanded Panel  6. Split Bubble
 * - Each category places its own live Test button right in the card heading!
 */
@Composable
fun AppearanceTab(
    prefs: IslandPreferences,
    isExpanded: Boolean,
    onUpdateCalibration: ((IslandCalibration) -> IslandCalibration) -> Unit,
    onToggleAlwaysOn: (Boolean) -> Unit,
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Segmented Selector: Home Screen | Lock Screen | Motion
        item {
            SegmentedPillBar(
                options = listOf(s.homeScreen, s.lockScreen, s.subTabMotion),
                selectedIndex = subTab,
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

            // Cutout status + Lock Screen helper banner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = OppoSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                        Text(
                            text = if (cal.cutoutDetected) {
                                s.cutoutDetectedLabel(cal.cutoutWidthPx, cal.cutoutHeightPx)
                            } else {
                                s.cutoutDefaultLabel
                            },
                            fontSize = 11.5.sp,
                            color = OppoEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isLock) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = s.lockscreenCalDesc,
                                fontSize = 11.sp,
                                color = OppoTextSecondary,
                                lineHeight = 14.5.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onUpdateCalibration { it.copy(lock = it.home) } },
                                modifier = Modifier.fillMaxWidth().height(36.dp),
                                shape = RoundedCornerShape(11.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.copyAllFromHome, color = OppoEmerald, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // 1. IDLE PILL (Cutout)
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
                        title = s.showPillWhileCalibrating,
                        checked = prefs.alwaysOnPill,
                        onCheckedChange = onToggleAlwaysOn
                    )
                    CompactSliderRow(s.offsetX, "${profile.idleOffsetXDp.roundToInt()} dp", profile.idleOffsetXDp.coerceIn(offsetXRange), offsetXRange) { v ->
                        updateProfile { it.copy(idleOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.idleOffsetYDp.roundToInt()} dp", profile.idleOffsetYDp, 0f..56f) { v ->
                        updateProfile { it.copy(idleOffsetYDp = v) }
                    }
                    CompactSliderRow(s.baseWidth, "${profile.idleWidthDp.roundToInt()} dp", profile.idleWidthDp, 40f..240f) { v ->
                        updateProfile { it.copy(idleWidthDp = v) }
                    }
                    CompactSliderRow(s.baseHeight, "${profile.idleHeightDp.roundToInt()} dp", profile.idleHeightDp, 20f..56f) { v ->
                        updateProfile { it.copy(idleHeightDp = v) }
                    }
                    CompactSliderRow(s.baseCornerRadius, "${profile.idleCornerRadiusDp.roundToInt()} dp", profile.idleCornerRadiusDp, 8f..32f) { v ->
                        updateProfile { it.copy(idleCornerRadiusDp = v) }
                    }
                }
            }

            // 2. MEDIA & LIVE ACTIVITIES (Compact)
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
                    CompactSliderRow(s.offsetX, "${profile.compactOffsetXDp.roundToInt()} dp", profile.compactOffsetXDp.coerceIn(offsetXRange), offsetXRange) { v ->
                        updateProfile { it.copy(compactOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.compactOffsetYDp.roundToInt()} dp", profile.compactOffsetYDp, 0f..56f) { v ->
                        updateProfile { it.copy(compactOffsetYDp = v) }
                    }
                    CompactSliderRow(s.compactWidth, "${profile.compactWidthDp.roundToInt()} dp", profile.compactWidthDp, 84f..356f) { v ->
                        updateProfile { it.copy(compactWidthDp = v) }
                    }
                    CompactSliderRow(s.compactHeight, "${profile.compactHeightDp.roundToInt()} dp", profile.compactHeightDp, 24f..64f) { v ->
                        updateProfile { it.copy(compactHeightDp = v) }
                    }
                    SyncPositionWithIdleButton(s.copyFromIdle) {
                        updateProfile { it.copy(compactOffsetXDp = it.idleOffsetXDp, compactOffsetYDp = it.idleOffsetYDp) }
                    }
                }
            }

            // 3. NOTIFICATION ALERTS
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
                    CompactSliderRow(s.offsetX, "${profile.notifOffsetXDp.roundToInt()} dp", profile.notifOffsetXDp.coerceIn(offsetXRange), offsetXRange) { v ->
                        updateProfile { it.copy(notifOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.notifOffsetYDp.roundToInt()} dp", profile.notifOffsetYDp, 0f..56f) { v ->
                        updateProfile { it.copy(notifOffsetYDp = v) }
                    }
                    CompactSliderRow(s.transientWidth, "${profile.notifWidthDp.roundToInt()} dp", profile.notifWidthDp, 100f..356f) { v ->
                        updateProfile { it.copy(notifWidthDp = v) }
                    }
                    CompactSliderRow(s.transientHeight, "${profile.notifHeightDp.roundToInt()} dp", profile.notifHeightDp, 26f..96f) { v ->
                        updateProfile { it.copy(notifHeightDp = v) }
                    }
                    SyncPositionWithIdleButton(s.copyFromIdle) {
                        updateProfile { it.copy(notifOffsetXDp = it.idleOffsetXDp, notifOffsetYDp = it.idleOffsetYDp) }
                    }
                }
            }

            // 4. SYSTEM STATUS / CONFIG ISLANDS (Charge • Wallet Pay • Unlock • Earbuds • Ringer)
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
                    // Quick Test Pills for every System Config island right inside the section!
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
                    CompactSliderRow(s.offsetX, "${profile.systemOffsetXDp.roundToInt()} dp", profile.systemOffsetXDp.coerceIn(offsetXRange), offsetXRange) { v ->
                        updateProfile { it.copy(systemOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.systemOffsetYDp.roundToInt()} dp", profile.systemOffsetYDp, 0f..56f) { v ->
                        updateProfile { it.copy(systemOffsetYDp = v) }
                    }
                    CompactSliderRow(s.systemConfigWidth, "${profile.systemWidthDp.roundToInt()} dp", profile.systemWidthDp, 104f..340f) { v ->
                        updateProfile { it.copy(systemWidthDp = v) }
                    }
                    CompactSliderRow(s.systemConfigHeight, "${profile.systemHeightDp.roundToInt()} dp", profile.systemHeightDp, 26f..68f) { v ->
                        updateProfile { it.copy(systemHeightDp = v) }
                    }
                    SyncPositionWithIdleButton(s.copyFromIdle) {
                        updateProfile { it.copy(systemOffsetXDp = it.idleOffsetXDp, systemOffsetYDp = it.idleOffsetYDp) }
                    }
                }
            }

            // 5. EXPANDED PANEL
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
                    CompactSliderRow(s.offsetX, "${profile.expandedOffsetXDp.roundToInt()} dp", profile.expandedOffsetXDp.coerceIn(offsetXRange), offsetXRange) { v ->
                        updateProfile { it.copy(expandedOffsetXDp = v) }
                    }
                    CompactSliderRow(s.offsetY, "${profile.expandedOffsetYDp.roundToInt()} dp", profile.expandedOffsetYDp, 0f..72f) { v ->
                        updateProfile { it.copy(expandedOffsetYDp = v) }
                    }
                    CompactSliderRow(s.expandedWidth, "${profile.expandedWidthDp.roundToInt()} dp", profile.expandedWidthDp, 140f..356f) { v ->
                        updateProfile { it.copy(expandedWidthDp = v) }
                    }
                    CompactSliderRow(s.expandedHeight, "${profile.expandedHeightDp.roundToInt()} dp", profile.expandedHeightDp, 76f..320f) { v ->
                        updateProfile { it.copy(expandedHeightDp = v) }
                    }
                    CompactSliderRow(s.expandedCornerRadius, "${profile.expandedCornerRadiusDp.roundToInt()} dp", profile.expandedCornerRadiusDp, 8f..48f) { v ->
                        updateProfile { it.copy(expandedCornerRadiusDp = v) }
                    }
                    SyncPositionWithIdleButton(s.copyFromIdle) {
                        updateProfile { it.copy(expandedOffsetXDp = it.idleOffsetXDp, expandedOffsetYDp = it.idleOffsetYDp) }
                    }
                }
            }

            // 6. SPLIT BUBBLE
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
                    Text(s.splitBubblePosition, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = OppoTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    SegmentedPillBar(
                        options = listOf(s.bubbleLeft, s.bubbleRight),
                        selectedIndex = if (profile.splitBubbleOnLeft) 0 else 1,
                        onSelect = { idx ->
                            updateProfile { it.copy(splitBubbleOnLeft = idx == 0) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CompactSliderRow(s.bubbleSize, "${profile.splitBubbleSizeDp.roundToInt()} dp", profile.splitBubbleSizeDp, 22f..56f) { v ->
                        updateProfile { it.copy(splitBubbleSizeDp = v) }
                    }
                    CompactSliderRow(s.bubbleGap, "${profile.splitBubbleGapDp.roundToInt()} dp", profile.splitBubbleGapDp, 0f..28f) { v ->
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
                            selected = cal.springDamping >= 0.94f && cal.springStiffness <= 520f
                        ) {
                            onUpdateCalibration { it.copy(springDamping = 0.96f, springStiffness = 460f) }
                        }
                        SpringPresetCard(
                            modifier = Modifier.weight(1f),
                            title = s.presetSnappy,
                            subtitle = "0.98 • 660",
                            selected = cal.springDamping >= 0.95f && cal.springStiffness > 560f
                        ) {
                            onUpdateCalibration { it.copy(springDamping = 0.98f, springStiffness = 660f) }
                        }
                        SpringPresetCard(
                            modifier = Modifier.weight(1f),
                            title = s.presetGentleElastic,
                            subtitle = "0.86 • 440",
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
                        range = 0.72f..1.00f
                    ) { v -> onUpdateCalibration { it.copy(springDamping = v) } }

                    CompactSliderRow(
                        label = s.springStiffnessLabel,
                        valueText = "${cal.springStiffness.roundToInt()}",
                        value = cal.springStiffness,
                        range = 280f..900f
                    ) { v -> onUpdateCalibration { it.copy(springStiffness = v) } }
                }
            }

            // Music Studio Visuals: Ambient Glow Intensity + Marquee Speed + 2-Line Lyrics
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
                        onChange = onSetAmbientGlowIntensity
                    )
                    CompactSliderRow(
                        label = s.marqueeSpeedLabel,
                        valueText = "${prefs.marqueeSpeedDp.roundToInt()} dp/s",
                        value = prefs.marqueeSpeedDp,
                        range = 18f..60f,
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
            OutlinedButton(
                onClick = {
                    onUpdateCalibration { current ->
                        IslandCalibration(
                            cutoutDetected = current.cutoutDetected,
                            cutoutWidthPx = current.cutoutWidthPx,
                            cutoutHeightPx = current.cutoutHeightPx,
                            cutoutTopPx = current.cutoutTopPx
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Restore, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(s.resetAllCalibration, color = OppoTextPrimary, fontSize = 12.sp)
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
    Card(
        colors = CardDefaults.cardColors(containerColor = OppoSurface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Heading: Icon + Title/Summary + Dedicated Island Test Button + Expand Chevron
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconTint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(17.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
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
                // Inline Test Pill right inside each Island section's heading!
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(OppoEmerald.copy(alpha = 0.16f))
                        .border(0.75.dp, OppoEmerald.copy(alpha = 0.36f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onTestClick)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = OppoEmerald, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = testLabel,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = OppoEmerald,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = OppoTextSecondary,
                    modifier = Modifier.size(19.dp)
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
}

@Composable
private fun SyncPositionWithIdleButton(label: String, onClick: () -> Unit) {
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(34.dp),
        shape = RoundedCornerShape(11.dp),
        contentPadding = PaddingValues(horizontal = 10.dp)
    ) {
        Text(label, color = OppoEmerald, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MiniTestChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(OppoSurfaceVariant)
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(label, fontSize = 9.5.sp, color = OppoTextPrimary, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SpringPresetCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) OppoEmerald.copy(alpha = 0.16f) else OppoSurfaceVariant)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) OppoEmerald.copy(alpha = 0.55f) else Color.Transparent,
                shape = RoundedCornerShape(13.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = OppoTextPrimary, maxLines = 1)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, fontSize = 9.5.sp, style = TextStyle(fontFeatureSettings = TABULAR_NUMS), color = OppoEmerald)
    }
}
