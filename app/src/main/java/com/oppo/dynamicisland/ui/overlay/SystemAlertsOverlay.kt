package com.oppo.dynamicisland.ui.overlay

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.AlarmRingingIslandItem
import com.oppo.dynamicisland.core.model.BluetoothIslandItem
import com.oppo.dynamicisland.core.model.ChargingIslandItem
import com.oppo.dynamicisland.core.model.IdlePillInfoMode
import com.oppo.dynamicisland.core.model.RingerIslandItem
import com.oppo.dynamicisland.core.model.RingerModeType
import com.oppo.dynamicisland.core.model.WalletPaymentIslandItem
import com.oppo.dynamicisland.core.model.WeatherSnapshot
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.blendColor
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
internal fun AlwaysOnPillContent(
    showInfoStrip: Boolean,
    infoMode: IdlePillInfoMode,
    weather: WeatherSnapshot?,
    isScreenOn: Boolean,
    showPrivacyDots: Boolean,
    cameraActive: Boolean,
    micActive: Boolean,
    coordinator: IslandStateCoordinator,
    batteryPct: Int,
    isCharging: Boolean,
    cameraGapDp: Dp,
    horizontalPadDp: Dp,
    pillWidthDp: Dp = 182.dp
) {
    if (!showInfoStrip && !showPrivacyDots) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    if (!showInfoStrip && showPrivacyDots) {
        CutoutSafeSplitRow(
            cameraGapDp = cameraGapDp,
            horizontalPadDp = horizontalPadDp,
            left = {
                Icon(
                    imageVector = if (cameraActive) Icons.Rounded.PhotoCamera else Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = if (cameraActive) PrivacyCamGreen else PrivacyMicOrange,
                    modifier = Modifier.size(13.dp)
                )
            },
            right = {
                PrivacyGlowDots(cameraActive = cameraActive, micActive = micActive, dotSize = 6.5.dp)
            }
        )
        return
    }

    val batteryTint = when {
        isCharging -> SuperVoocGreen.copy(alpha = 0.85f)
        batteryPct <= 20 -> WarmAmber.copy(alpha = 0.85f)
        else -> Color.White.copy(alpha = 0.74f)
    }
    val adaptivePad = minOf(
        horizontalPadDp.value,
        IslandOverlayLayoutPolicy.resolveIdleHorizontalPadDp(pillWidthDp.value)
    ).dp
    val tightIdle = pillWidthDp.value < 186f
    val idleFontSp = if (pillWidthDp.value < 165f) 9.5.sp else 10.sp

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = adaptivePad,
        left = {
            when (infoMode) {
                IdlePillInfoMode.NET_AND_BATTERY -> {
                    val netSpeed by coordinator.networkSpeedMonitor.speedState.collectAsState()
                    if (pillWidthDp.value >= 148f) {
                        Icon(
                            imageVector = if (netSpeed.transportLabel == "Wi-Fi") Icons.Rounded.Wifi else Icons.Rounded.SignalCellularAlt,
                            contentDescription = null,
                            tint = PastelBlueAccent.copy(alpha = 0.82f),
                            modifier = Modifier.size(if (tightIdle) 10.5.dp else 11.5.dp)
                        )
                        Spacer(modifier = Modifier.width(if (tightIdle) 2.5.dp else 3.5.dp))
                    }
                    Text(
                        text = netSpeed.formatCompact(),
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = idleFontSp,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                IdlePillInfoMode.WEATHER_AND_BATTERY -> {
                    if (weather != null) {
                        WeatherMiniBadge(weather = weather, onClick = { coordinator.onShortTap() })
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = ZoneWeatherAccent.copy(alpha = 0.82f),
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(2.5.dp))
                        Text(
                            text = "--°C",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = idleFontSp,
                            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                IdlePillInfoMode.CLOCK_AND_BATTERY -> {
                    var clockText by remember { mutableStateOf(formatClockTime(System.currentTimeMillis())) }
                    LaunchedEffect(isScreenOn) {
                        if (!isScreenOn) return@LaunchedEffect
                        while (true) {
                            val now = System.currentTimeMillis()
                            clockText = formatClockTime(now)
                            val remMs = 60_000L - (now % 60_000L)
                            delay(remMs.coerceIn(1_000L, 60_000L) + 50L)
                        }
                    }
                    if (pillWidthDp.value >= 152f) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = ZoneTimeAccent.copy(alpha = 0.82f),
                            modifier = Modifier.size(if (tightIdle) 10.5.dp else 11.dp)
                        )
                        Spacer(modifier = Modifier.width(if (tightIdle) 2.5.dp else 3.5.dp))
                    }
                    Text(
                        text = clockText,
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = idleFontSp,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        },
        right = {
            if (showPrivacyDots) {
                PrivacyGlowDots(cameraActive = cameraActive, micActive = micActive, dotSize = 5.dp)
                Spacer(modifier = Modifier.width(3.dp))
            }
            if (!(showPrivacyDots && pillWidthDp.value < 200f) && pillWidthDp.value >= 148f) {
                Icon(
                    imageVector = if (isCharging) Icons.Rounded.Bolt else Icons.Rounded.BatteryStd,
                    contentDescription = null,
                    tint = batteryTint,
                    modifier = Modifier.size(if (tightIdle) 10.5.dp else 11.5.dp)
                )
                Spacer(modifier = Modifier.width(1.5.dp))
            }
            Text(
                text = "$batteryPct%",
                color = batteryTint,
                fontSize = idleFontSp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    )
}


@Composable
internal fun TransientUnlockContent(cameraGapDp: Dp, hPad: Dp) {
    var unlocked by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(180L)
        unlocked = true
    }
    val lockScale by animateFloatAsState(
        targetValue = if (unlocked) 1.12f else 0.90f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 500f),
        label = "unlockScale"
    )
    val lockTilt by animateFloatAsState(
        targetValue = if (unlocked) 0f else -10f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 460f),
        label = "unlockTilt"
    )
    val tint by animateColorAsState(
        targetValue = if (unlocked) SuperVoocGreen else PastelBlueAccent,
        animationSpec = tween(220),
        label = "unlockTint"
    )

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            PastelIconBadge(
                icon = if (unlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                accent = tint,
                size = 22.dp,
                iconSize = 13.dp,
                cornerRadius = 11.dp
            )
        },
        right = {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = tint.copy(alpha = if (unlocked) 1f else 0.35f),
                modifier = Modifier.size(16.dp).scale(if (unlocked) lockScale else 0.76f).rotate(lockTilt * 0.4f)
            )
        }
    )
}


@Composable
internal fun TransientChargingContent(
    item: ChargingIslandItem,
    superVoocEffectEnabled: Boolean,
    cameraGapDp: Dp,
    hPad: Dp,
    pillWidthDp: Dp = 216.dp
) {
    val accent = if (item.isSuperVooc || item.isFastCharging) SuperVoocGreen else PastelMintSoft
    val isNarrow = IslandOverlayLayoutPolicy.isCompactPercentageNarrow(pillWidthDp.value)
    val adaptivePad = minOf(hPad.value, IslandOverlayLayoutPolicy.resolveCompactHorizontalPadDp(pillWidthDp.value)).dp
    val ringProg = (item.batteryPct / 100f).coerceIn(0f, 1f)

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = adaptivePad,
        left = {
            if (isNarrow) {
                Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(1.dp)) {
                        val sw = 2.dp.toPx()
                        drawArc(accent.copy(alpha = 0.24f), 0f, 360f, false, style = Stroke(width = sw))
                        drawArc(accent, -90f, 360f * ringProg, false, style = Stroke(width = sw, cap = StrokeCap.Round))
                    }
                    Icon(
                        imageVector = if (item.isSuperVooc && superVoocEffectEnabled) Icons.Rounded.Bolt else Icons.Rounded.BatteryChargingFull,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(11.5.dp)
                    )
                }
            } else {
                PastelIconBadge(
                    icon = if (item.isSuperVooc && superVoocEffectEnabled) Icons.Rounded.Bolt else Icons.Rounded.BatteryChargingFull,
                    accent = accent,
                    size = 22.dp,
                    iconSize = 13.dp,
                    cornerRadius = 11.dp
                )
            }
            val wattLabel = item.estimatedWatts?.takeIf { it >= 10f }?.let { "${it.roundToInt()}W" }
                ?: if (item.isSuperVooc) "VOOC" else ""
            if (wattLabel.isNotBlank() && pillWidthDp.value >= 168f) {
                Spacer(modifier = Modifier.width(5.dp))
                Text(wattLabel, color = Color.White, fontSize = 10.8.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        },
        right = {
            if (isNarrow) {
                Text(
                    text = "${item.batteryPct}%",
                    color = accent,
                    fontSize = if (pillWidthDp.value < 145f) 10.sp else 11.2.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                    maxLines = 1,
                    softWrap = false
                )
            } else {
                MiniCircularRingBadge(
                    progress = ringProg,
                    color = accent,
                    label = "${item.batteryPct}%",
                    ringSize = 18.dp
                )
            }
        }
    )
}

@Composable
internal fun ExpandedChargingContent(
    item: ChargingIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val accent = if (item.isSuperVooc || item.isFastCharging) SuperVoocGreen else PastelMintSoft
    val modeLabel = when {
        item.isSuperVooc -> s.superVoocTitleShort
        item.isFastCharging -> s.fastCharging
        else -> s.charging
    }
    val hasCol2 = item.voltageVolts != null || item.temperatureC != null
    val hasCol3 = item.currentAmps != null || item.estimatedWatts != null

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ScallopedChargingRing(
            progress = item.batteryPct / 100f,
            accent = accent,
            size = 48.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = modeLabel,
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 10.8.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.batteryPct}%",
                    color = accent,
                    fontSize = 16.sp,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }

            if (hasCol2) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.voltageVolts?.let { "%.1f V".format(it) } ?: "—",
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 11.5.sp,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = item.temperatureC?.let { "%.1f°C".format(it) } ?: "—",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.5.sp,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }

            if (hasCol3) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.currentAmps?.let { "≈ %.2f A".format(it) } ?: "—",
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 11.5.sp,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = item.estimatedWatts?.let { "${it.roundToInt()} W" } ?: "—",
                        color = accent,
                        fontSize = 11.5.sp,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        ToneMatchedControlsButton(
            accent = accent,
            contentDescription = s.openQuickPanelCd,
            size = 30.dp
        ) { coordinator.openQuickActions(0) }
    }
}

/**
 * Cutout-safe Bluetooth Earbuds alert: pastel headphone badge left of camera + circular battery ring & % right of camera!
 */
@Composable
internal fun TransientBluetoothContent(
    item: BluetoothIslandItem,
    cameraGapDp: Dp,
    hPad: Dp,
    pillWidthDp: Dp = 216.dp
) {
    val s = LocalIslandStrings.current
    val tint = if (item.isConnected) ZoneAudioAccent else Color.White.copy(alpha = 0.65f)
    val pct = item.batteryPct
    val isNarrow = IslandOverlayLayoutPolicy.isCompactPercentageNarrow(pillWidthDp.value)
    val adaptivePad = minOf(hPad.value, IslandOverlayLayoutPolicy.resolveCompactHorizontalPadDp(pillWidthDp.value)).dp
    val ringColor = if (pct != null && pct <= 20) WarmAmber else ZoneAudioAccent

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = adaptivePad,
        left = {
            if (isNarrow && item.isConnected && pct != null) {
                Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(1.dp)) {
                        val sw = 2.dp.toPx()
                        drawArc(ringColor.copy(alpha = 0.24f), 0f, 360f, false, style = Stroke(width = sw))
                        drawArc(ringColor, -90f, 360f * (pct / 100f).coerceIn(0f, 1f), false, style = Stroke(width = sw, cap = StrokeCap.Round))
                    }
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = item.deviceName,
                        tint = tint,
                        modifier = Modifier.size(11.5.dp)
                    )
                }
            } else {
                PastelIconBadge(
                    icon = Icons.Rounded.Headphones,
                    accent = tint,
                    size = 22.dp,
                    iconSize = 13.dp,
                    cornerRadius = 11.dp,
                    contentDescription = item.deviceName
                )
            }
        },
        right = {
            if (item.isConnected && pct != null) {
                if (isNarrow) {
                    Text(
                        text = "$pct%",
                        color = ringColor,
                        fontSize = if (pillWidthDp.value < 145f) 10.sp else 11.2.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        maxLines = 1,
                        softWrap = false
                    )
                } else {
                    MiniCircularRingBadge(
                        progress = pct / 100f,
                        color = ringColor,
                        label = "$pct%",
                        ringSize = 18.dp
                    )
                }
            } else {
                Text(
                    text = if (item.isConnected) s.earbudsPaired else s.earbudsDisconnected,
                    color = tint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    )
}

@Composable
internal fun ExpandedBluetoothContent(
    item: BluetoothIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val tint = if (item.isConnected) ZoneAudioAccent else Color.White.copy(alpha = 0.65f)
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            PastelIconBadge(
                icon = Icons.Rounded.Headphones,
                accent = tint,
                size = 44.dp,
                iconSize = 22.dp,
                cornerRadius = 22.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.deviceName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = if (item.isConnected) s.earbudsConnected else s.earbudsDisconnected,
                    color = tint,
                    fontSize = 11.5.sp
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            item.batteryPct?.let { pct ->
                Text("$pct%", color = tint, fontSize = 20.sp, style = TextStyle(fontFeatureSettings = TABULAR_NUMS), fontWeight = FontWeight.ExtraBold)
            }
            ToneMatchedControlsButton(
                accent = tint,
                contentDescription = s.openQuickPanelCd,
                size = 30.dp
            ) { coordinator.openQuickActions(0) }
        }
    }
}

/**
 * Google Wallet Contactless NFC & Transit Tap Effect (v4.3.0):
 * Animated concentric NFC radar waves -> checkmark morph for HCMC Bus T10 / Visa 0đ taps
 * as well as full Wallet payment receipts.
 */
@Composable
internal fun TransientWalletContent(item: WalletPaymentIslandItem, cameraGapDp: Dp, hPad: Dp) {
    var verified by remember(item.timestampMs) { mutableStateOf(!item.isProcessing && !item.isTransitTap) }
    var pulsePhase by remember(item.timestampMs) { mutableFloatStateOf(0f) }

    LaunchedEffect(item.timestampMs, item.isProcessing, item.isTransitTap) {
        if (item.isTransitTap && !item.isProcessing) {
            // Brief NFC wave pulse then crisp checkmark confirmation!
            var step = 0
            while (step < 14) {
                pulsePhase = (step % 10) / 10f
                if (step == 8) verified = true
                delay(65L)
                step++
            }
            verified = true
            pulsePhase = 1f
        } else if (item.isProcessing) {
            var step = 0
            while (step < 45) {
                pulsePhase = (step % 14) / 14f
                delay(70L)
                step++
            }
        } else {
            delay(140L)
            verified = true
            pulsePhase = 1f
        }
    }

    val iconScale by animateFloatAsState(
        targetValue = if (verified) 1.10f else 0.90f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 480f),
        label = "walletPop"
    )
    val payColor by animateColorAsState(
        targetValue = if (item.isProcessing || !verified) PastelBlueAccent else PastelMintSoft,
        animationSpec = tween(220),
        label = "walletColor"
    )
    val showRadarWaves = item.isProcessing || (item.isTransitTap && pulsePhase < 0.99f)

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                if (showRadarWaves) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r1 = (size.minDimension * 0.28f) + (size.minDimension * 0.22f * pulsePhase)
                        val r2 = (size.minDimension * 0.28f) + (size.minDimension * 0.22f * ((pulsePhase + 0.5f) % 1f))
                        drawCircle(
                            color = payColor.copy(alpha = (1f - pulsePhase).coerceIn(0f, 1f) * 0.55f),
                            radius = r1,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                        drawCircle(
                            color = payColor.copy(alpha = (1f - ((pulsePhase + 0.5f) % 1f)).coerceIn(0f, 1f) * 0.40f),
                            radius = r2,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }
                Icon(
                    imageVector = if (item.isProcessing || item.isTransitTap) Icons.Rounded.Contactless else Icons.Rounded.CreditCard,
                    contentDescription = "Google Wallet NFC",
                    tint = payColor,
                    modifier = Modifier.size(16.dp).scale(iconScale)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (item.isTransitTap) "NFC" else "Wallet",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        },
        right = {
            Text(
                text = item.amountText,
                color = payColor,
                fontSize = 11.5.sp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (item.isProcessing || !verified) Icons.Rounded.Contactless else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = payColor,
                modifier = Modifier.size(15.dp).scale(iconScale)
            )
        }
    )
}

@Composable
internal fun ExpandedWalletContent(
    item: WalletPaymentIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val payGreen = if (item.isProcessing) PastelBlueAccent else PastelMintSoft
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                val payTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, payGreen)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(payTokens.matteOverlayTileActive)
                        .border(0.9.dp, payTokens.matteOverlayBorderActive, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (item.isTransitTap || item.isProcessing) Icons.Rounded.Contactless else Icons.Rounded.CreditCard,
                        contentDescription = null,
                        tint = PastelBlueAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.merchant, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.cardLabel, color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, maxLines = 1)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(item.amountText, color = payGreen, fontSize = 15.5.sp, style = TextStyle(fontFeatureSettings = TABULAR_NUMS), fontWeight = FontWeight.ExtraBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (item.isProcessing) Icons.Rounded.Contactless else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = payGreen,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = when {
                            item.isProcessing -> s.walletReady
                            item.isTransitTap -> s.walletNfcVerified
                            else -> s.walletPaid
                        },
                        color = payGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        ExpressivePillButton(
            label = s.openWallet,
            accent = payGreen,
            icon = Icons.Rounded.Contactless,
            filled = true,
            modifier = Modifier.fillMaxWidth(),
            onClick = { coordinator.openWalletApp(item) }
        )
    }
}

@Composable
internal fun TransientRingerContent(item: RingerIslandItem, cameraGapDp: Dp, hPad: Dp) {
    val s = LocalIslandStrings.current
    val (icon, label, badge, tint) = when (item.mode) {
        RingerModeType.NORMAL -> Quad(Icons.Rounded.NotificationsActive, s.ringerRing, s.ringerOn, PastelBlueAccent)
        RingerModeType.VIBRATE -> Quad(Icons.Rounded.Vibration, s.ringerVibrate, s.ringerVibrate, WarmAmber)
        RingerModeType.SILENT -> Quad(Icons.Rounded.NotificationsOff, s.ringerSilent, s.ringerMuted, CallRed)
    }

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            PastelIconBadge(
                icon = icon,
                accent = tint,
                size = 22.dp,
                iconSize = 13.dp,
                cornerRadius = 11.dp,
                contentDescription = label
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        right = {
            Box(modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.22f)).padding(horizontal = 8.dp, vertical = 2.5.dp)) {
                Text(badge, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    )
}

/**
 * Compact Ringing Alarm pill (in case user minimizes briefly): swinging bell + tabular alarm clock.
 */
@Composable
internal fun CompactAlarmRingingContent(
    item: AlarmRingingIslandItem,
    cameraGapDp: Dp,
    hPad: Dp
) {
    val infinite = rememberInfiniteTransition(label = "alarmCompact")
    val bellTilt by infinite.animateFloat(
        initialValue = -16f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(240), RepeatMode.Reverse),
        label = "bellTilt"
    )
    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Icon(
                imageVector = Icons.Rounded.Alarm,
                contentDescription = item.label,
                tint = ZoneWeatherAccent,
                modifier = Modifier.size(16.dp).rotate(bellTilt)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = item.timeText,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                maxLines = 1
            )
        },
        right = {
            Text(
                text = item.label,
                color = ZoneWeatherAccent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    )
}

/**
 * Full P0 Ringing Alarm Effect on Dynamic Island:
 * Concentric pulsing radar rings + swinging alarm bell + big tabular clock + Snooze 5m + Swipe-to-Dismiss bar!
 */
@Composable
internal fun ExpandedAlarmRingingContent(
    item: AlarmRingingIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val alarmColor = ZoneWeatherAccent
    val dangerColor = CallRed
    val infinite = rememberInfiniteTransition(label = "alarmExpanded")
    val bellTilt by infinite.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(220), RepeatMode.Reverse),
        label = "bellSwing"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Restart),
        label = "alarmRadar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r1 = (size.minDimension * 0.28f) + (size.minDimension * 0.22f * pulse)
                        val r2 = (size.minDimension * 0.28f) + (size.minDimension * 0.22f * ((pulse + 0.5f) % 1f))
                        drawCircle(
                            color = alarmColor.copy(alpha = (1f - pulse) * 0.55f),
                            radius = r1,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = dangerColor.copy(alpha = (1f - ((pulse + 0.5f) % 1f)) * 0.42f),
                            radius = r2,
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                    val alarmTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, alarmColor)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(alarmTokens.matteOverlayTileActive)
                            .border(1.dp, alarmTokens.matteOverlayBorderActive, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = alarmColor,
                            modifier = Modifier.size(20.dp).rotate(bellTilt)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = item.timeText,
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        maxLines = 1
                    )
                    Text(
                        text = item.label.ifBlank { s.alarmDefaultLabel },
                        color = alarmColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Optional 1-Tap Snooze 5m pill
            val snoozeTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, alarmColor)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(snoozeTokens.matteOverlayTile)
                    .border(0.8.dp, snoozeTokens.matteOverlayBorder, RoundedCornerShape(14.dp))
                    .clickable { coordinator.snoozeRingingAlarm() }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Snooze, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(s.alarmSnooze5m, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Tactile Swipe-to-Dismiss matte bar (swiping left/right anywhere on panel OR tapping stops alarm!)
        val dismissTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, CallRed)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(dismissTokens.matteOverlayTileActive)
                .border(0.9.dp, dismissTokens.matteOverlayBorderActive, RoundedCornerShape(19.dp))
                .clickable { coordinator.dismissRingingAlarm() }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Swipe,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = s.alarmSwipeToDismiss,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
