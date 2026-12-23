package com.oppo.dynamicisland.ui.overlay

import com.oppo.dynamicisland.ui.theme.tabularTextStyle

import com.oppo.dynamicisland.ui.icons.ChalkIcons
import com.oppo.dynamicisland.ui.theme.LocalIslandDisplayFontFamily
import com.oppo.dynamicisland.ui.theme.chalkDashedBorder

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.coordinator.IslandOverlayLayoutPolicy
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.NotificationIslandItem
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.ui.theme.LocalIslandFontFamily
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.blendColor
import kotlinx.coroutines.delay

@Composable
internal fun CompactCallContent(
    item: CallIslandItem,
    cameraGapDp: Dp,
    hPad: Dp,
    isScreenOn: Boolean = true,
    powerMode: PowerMode = PowerMode.BALANCED,
    pillWidthDp: Dp = 180.dp,
    isSplitDual: Boolean = false
) {
    var elapsedMs by remember(item.startTimeMs) { mutableLongStateOf((System.currentTimeMillis() - item.startTimeMs).coerceAtLeast(0L)) }
    LaunchedEffect(item.id, item.startTimeMs) {
        while (true) {
            elapsedMs = (System.currentTimeMillis() - item.startTimeMs).coerceAtLeast(0L)
            delay(1000L)
        }
    }
    val callAccent = if (item.isMuted) CallRed else SuperVoocGreen
    val isNarrow = IslandOverlayLayoutPolicy.isCompactCallNarrow(pillWidthDp.value, isSplitDual)
    val adaptivePad = minOf(hPad.value, IslandOverlayLayoutPolicy.resolveCompactHorizontalPadDp(pillWidthDp.value)).dp
    val tightTimerText = pillWidthDp.value < 140f

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = adaptivePad,
        left = {
            PastelIconBadge(
                icon = if (item.isMuted) ChalkIcons.MicOff else ChalkIcons.Call,
                accent = callAccent,
                size = if (tightTimerText) 20.dp else 22.dp,
                iconSize = if (tightTimerText) 11.dp else 12.dp,
                cornerRadius = 11.dp
            )
            if (!isNarrow) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = item.callerName,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        right = {
            if (!isNarrow && !item.isMuted) {
                BatteryFriendlyVisualizerBars(
                    active = isScreenOn,
                    powerMode = powerMode,
                    color = SuperVoocGreen,
                    modifier = Modifier.width(13.dp).height(10.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = formatTime(elapsedMs),
                color = callAccent,
                fontSize = if (tightTimerText) 10.2.sp else 11.2.sp,
                style = tabularTextStyle(),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    )
}

@Composable
internal fun TransientCallContent(
    item: CallIslandItem,
    coordinator: IslandStateCoordinator,
    cameraGapDp: Dp,
    hPad: Dp
) {
    val s = LocalIslandStrings.current
    val overlayZones = LocalIslandZoneColors.current
    val callTokens = TactileSurfaceTokens.resolve(overlayZones, SuperVoocGreen)
    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(callTokens.matteOverlayTileActive)
                    .border(0.85.dp, callTokens.matteOverlayBorderActive, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (item.avatarIcon != null) {
                    Image(bitmap = item.avatarIcon.asImageBitmap(), contentDescription = item.callerName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(ChalkIcons.Person, contentDescription = null, tint = SuperVoocGreen, modifier = Modifier.size(15.dp))
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(item.callerName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        right = {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                if (item.hasDeclineAction) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(CallRed)
                            .clickable { coordinator.declineCall(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(ChalkIcons.CallEnd, contentDescription = s.declineCall, tint = Color.White, modifier = Modifier.size(14.5.dp))
                    }
                }
                if (item.hasAnswerAction && !item.isOngoing) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(SuperVoocGreen)
                            .clickable { coordinator.answerCall(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(ChalkIcons.Call, contentDescription = s.answerCall, tint = OverlayOnAccent, modifier = Modifier.size(14.5.dp))
                    }
                }
            }
        }
    )
}

@Composable
internal fun ExpandedCallContent(
    item: CallIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp,
    isScreenOn: Boolean = true,
    powerMode: PowerMode = PowerMode.BALANCED
) {
    val s = LocalIslandStrings.current
    var elapsedMs by remember(item.startTimeMs, item.isOngoing) {
        mutableLongStateOf((System.currentTimeMillis() - item.startTimeMs).coerceAtLeast(0L))
    }
    LaunchedEffect(item.id, item.startTimeMs, item.isOngoing) {
        if (!item.isOngoing) return@LaunchedEffect
        while (true) {
            elapsedMs = (System.currentTimeMillis() - item.startTimeMs).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    val callAccent = if (item.isMuted) CallRed else SuperVoocGreen
    val durationLabel = if (item.isOngoing) formatTime(elapsedMs) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Row 1: Streamlined Pastel Call Header (no duplicate "Tap to return", no Settings gear, tone-matched Controls)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { coordinator.openCallApp(item) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avatarTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, callAccent)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(avatarTokens.matteOverlayTileActive)
                        .border(0.85.dp, avatarTokens.matteOverlayBorderActive, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.avatarIcon != null) {
                        Image(
                            bitmap = item.avatarIcon.asImageBitmap(),
                            contentDescription = item.callerName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle dark glaze so bright launcher icons blend comfortably into AMOLED dark
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.14f))
                        )
                    } else {
                        Icon(
                            imageVector = if (item.isMuted) ChalkIcons.MicOff else ChalkIcons.Call,
                            contentDescription = null,
                            tint = callAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (durationLabel != null) "${item.appName} · $durationLabel" else "${item.appName} · ${s.incomingCall}",
                            color = callAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = tabularTextStyle(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.isOngoing && !item.isMuted) {
                            BatteryFriendlyVisualizerBars(
                                active = isScreenOn,
                                powerMode = powerMode,
                                color = SuperVoocGreen,
                                modifier = Modifier.width(13.dp).height(9.dp)
                            )
                        }
                    }
                    Text(
                        text = item.callerName,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            ToneMatchedControlsButton(
                accent = callAccent,
                contentDescription = s.openQuickPanelCd,
                size = 30.dp
            ) { coordinator.openQuickActions(0) }
        }

        // Row 2: Streamlined Pastel Action Pills (Mic button shown ONLY when call app actually exposes Mute/Unmute!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.hasAnswerAction && !item.isOngoing) {
                if (item.hasDeclineAction) {
                    ExpressivePillButton(
                        label = s.declineCall,
                        accent = CallRed,
                        icon = ChalkIcons.CallEnd,
                        filled = true,
                        modifier = Modifier.weight(1f),
                        onClick = { coordinator.declineCall(item) }
                    )
                }
                ExpressivePillButton(
                    label = s.answerCall,
                    accent = SuperVoocGreen,
                    icon = ChalkIcons.Call,
                    filled = true,
                    modifier = Modifier.weight(1f),
                    onClick = { coordinator.answerCall(item) }
                )
            } else {
                ExpressivePillButton(
                    label = s.returnToCall,
                    accent = SuperVoocGreen,
                    icon = ChalkIcons.OpenInNew,
                    filled = false,
                    modifier = Modifier.weight(1.3f),
                    onClick = { coordinator.openCallApp(item) }
                )

                if (item.hasMuteAction || item.isDemo) {
                    FrostedCircleIconButton(
                        icon = if (item.isMuted) ChalkIcons.MicOff else ChalkIcons.Mic,
                        tint = if (item.isMuted) CallRed else Color.White,
                        size = 38.dp,
                        iconSize = 17.dp,
                        highlighted = item.isMuted,
                        accent = CallRed,
                        contentDescription = if (item.isMuted) s.unmuteMic else s.muteMic
                    ) { coordinator.toggleCallMute(item) }
                }

                if (item.hasDeclineAction) {
                    ExpressivePillButton(
                        label = s.endCall,
                        accent = CallRed,
                        icon = ChalkIcons.CallEnd,
                        filled = true,
                        onClick = { coordinator.declineCall(item) }
                    )
                }
            }
        }
    }
}

// --- Smart Notification & App-Lock Sensitive Masking (Streamlined Capsule Style) ---
@Composable
internal fun TransientNotificationContent(
    item: NotificationIslandItem,
    maskOnLockscreen: Boolean,
    cameraGapDp: Dp,
    hPad: Dp,
    pillWidthDp: Dp = 200.dp
) {
    val s = LocalIslandStrings.current
    val accent = Color(item.accentColor)
    val hidden = item.forceMaskAlways || (maskOnLockscreen && item.isSensitive)
    val isMinimal = IslandOverlayLayoutPolicy.isCompactNotificationMinimal(pillWidthDp.value)

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad.coerceAtMost(11.dp),
        left = {
            Box(
                modifier = Modifier.size(24.dp).clip(CircleShape).background(accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                val leftBmp = if (isMinimal) (item.appIcon ?: item.avatarIcon) else if (hidden) item.appIcon else (item.avatarIcon ?: item.appIcon)
                if (leftBmp != null) {
                    Image(bitmap = leftBmp.asImageBitmap(), contentDescription = item.appName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(ChalkIcons.Notifications, contentDescription = null, tint = accent, modifier = Modifier.size(13.5.dp))
                }
            }
            if (!isMinimal) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hidden) item.appName else item.senderTitle,
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        right = {
            if (isMinimal) {
                if (hidden) {
                    PastelIconBadge(
                        icon = ChalkIcons.Lock,
                        accent = ZoneCommsAccent,
                        size = 24.dp,
                        iconSize = 13.dp,
                        cornerRadius = 12.dp
                    )
                } else if (item.avatarIcon != null) {
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape).background(accent.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(bitmap = item.avatarIcon.asImageBitmap(), contentDescription = item.senderTitle, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                } else {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
                }
            } else {
                Text(
                    text = if (hidden) s.sensitiveNotifShort else item.messageText,
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(6.dp))
                if (hidden) {
                    Icon(ChalkIcons.Lock, contentDescription = null, tint = ZoneCommsAccent, modifier = Modifier.size(13.dp))
                } else {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accent))
                }
            }
        }
    )
}

@Composable
internal fun ExpandedNotificationContent(
    item: NotificationIslandItem,
    maskOnLockscreen: Boolean,
    coordinator: IslandStateCoordinator,
    topClearance: Dp,
    appLanguage: AppLanguage = AppLanguage.EN_US
) {
    val s = LocalIslandStrings.current
    val accent = Color(item.accentColor)
    val hidden = item.forceMaskAlways || (maskOnLockscreen && item.isSensitive)
    var showReplyInput by remember(item.id) { mutableStateOf(false) }
    var replyDraft by remember(item.id) { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val timeLabel = remember(item.timestampMs, appLanguage) {
        formatRelativeNotificationTime(item.timestampMs, System.currentTimeMillis(), appLanguage)
    }

    DisposableEffect(item.id) {
        onDispose { coordinator.setReplyInputFocused(false) }
    }

    LaunchedEffect(showReplyInput) {
        coordinator.setReplyInputFocused(showReplyInput)
        if (showReplyInput) {
            delay(120L)
            try {
                focusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Keep Station Dispatch Header + Sender/Message tightly bonded so they never drift apart on taller panels
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // ToQGer Station Dispatch Header: [🚂 AppName] ──╪──╪──╪── ● Now (single timestamp, clear railway motif!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChalkStationBoardBadge(
                    label = item.appName,
                    accent = accent,
                    icon = ChalkIcons.TrainBadge
                )
                ChalkRailDivider(
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.5.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.85f))
                    )
                    Text(
                        text = timeLabel,
                        color = Color(0xFFD6D2CA),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = tabularTextStyle(),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { coordinator.openNotification(item) },
                verticalAlignment = Alignment.Top
            ) {
            Box(modifier = Modifier.size(44.dp)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.20f))
                        .chalkDashedBorder(
                            color = accent.copy(alpha = 0.56f),
                            cornerRadius = 999.dp,
                            strokeWidth = 1.05.dp,
                            dashOn = 2.2.dp,
                            dashOff = 2.6.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val mainBmp = if (hidden) item.appIcon else (item.avatarIcon ?: item.appIcon)
                    if (mainBmp != null) {
                        Image(
                            bitmap = mainBmp.asImageBitmap(),
                            contentDescription = item.appName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(ChalkIcons.Notifications, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                    }
                }
                if (!hidden && item.avatarIcon != null && item.appIcon != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(AmoledBlack)
                            .padding(1.5.dp)
                            .clip(CircleShape)
                    ) {
                        Image(
                            bitmap = item.appIcon.asImageBitmap(),
                            contentDescription = item.appName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (hidden) item.appName else item.senderTitle,
                    fontFamily = LocalIslandDisplayFontFamily.current,
                    color = Color(0xFFF2EFE9),
                    fontSize = 17.sp,
                    lineHeight = 21.5.sp,
                    letterSpacing = 0.25.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                // Chalk Blackboard Message Ticket (clean matte body + curved flush pastel left border matching preview)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF13171F))
                        .border(
                            width = 1.dp,
                            color = Color(0xFFF2EFE9).copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .drawWithCache {
                            val r = minOf(12.dp.toPx(), size.height / 2f)
                            val barW = 3.dp.toPx().coerceAtMost((r - 0.5f).coerceAtLeast(0f))
                            val barColor = accent.copy(alpha = 0.85f)
                            val leftCrescent = if (size.height > 0f && size.width > 0f && barW > 0f) {
                                Path().apply {
                                    arcTo(
                                        rect = Rect(0f, 0f, 2f * r, 2f * r),
                                        startAngleDegrees = -90f,
                                        sweepAngleDegrees = -90f,
                                        forceMoveTo = true
                                    )
                                    lineTo(0f, size.height - r)
                                    arcTo(
                                        rect = Rect(0f, size.height - 2f * r, 2f * r, size.height),
                                        startAngleDegrees = 180f,
                                        sweepAngleDegrees = -90f,
                                        forceMoveTo = false
                                    )
                                    arcTo(
                                        rect = Rect(barW, size.height - 2f * r, 2f * r - barW, size.height),
                                        startAngleDegrees = 90f,
                                        sweepAngleDegrees = 90f,
                                        forceMoveTo = false
                                    )
                                    lineTo(barW, r)
                                    arcTo(
                                        rect = Rect(barW, 0f, 2f * r - barW, 2f * r),
                                        startAngleDegrees = 180f,
                                        sweepAngleDegrees = 90f,
                                        forceMoveTo = false
                                    )
                                    close()
                                }
                            } else {
                                null
                            }
                            onDrawWithContent {
                                drawContent()
                                if (leftCrescent != null) {
                                    drawPath(path = leftCrescent, color = barColor)
                                }
                            }
                        }
                        .padding(start = 13.dp, end = 10.dp, top = 5.dp, bottom = 5.dp)
                ) {
                    Text(
                        text = when {
                            item.forceMaskAlways -> s.sensitiveNotifAppLockBody
                            hidden -> s.sensitiveNotifLockedBody
                            else -> item.messageText
                        },
                        color = Color(0xFFF2EFE9),
                        fontSize = 12.2.sp,
                        lineHeight = 15.5.sp,
                        maxLines = if (showReplyInput) 2 else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            }
        }

        if (showReplyInput && !hidden && item.canDirectReply) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    s.replyPresets.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1A1F29))
                                .chalkDashedBorder(
                                    color = ZoneCommsAccent.copy(alpha = 0.45f),
                                    cornerRadius = 12.dp,
                                    strokeWidth = 1.dp,
                                    dashOn = 2.4.dp,
                                    dashOff = 2.6.dp
                                )
                                .clickable { coordinator.sendNotificationReply(item, preset) }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(preset, color = Color.White, fontSize = 10.5.sp, maxLines = 1)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.12f)).padding(start = 14.dp, end = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (replyDraft.isEmpty()) Text(s.replyInputHint, color = Color.White.copy(alpha = 0.48f), fontSize = 12.sp)
                        BasicTextField(
                            value = replyDraft,
                            onValueChange = { replyDraft = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontFamily = LocalIslandFontFamily.current
                            ),
                            cursorBrush = SolidColor(ZoneCommsAccent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { coordinator.sendNotificationReply(item, replyDraft) }),
                            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                        )
                    }
                    Box(
                        modifier = Modifier.size(26.dp).clip(CircleShape).background(if (replyDraft.isNotBlank()) ZoneCommsAccent else Color.White.copy(alpha = 0.2f)).clickable { coordinator.sendNotificationReply(item, replyDraft) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(ChalkIcons.Send, contentDescription = null, tint = OverlayOnAccent, modifier = Modifier.size(14.dp))
                    }
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (item.canDirectReply && !hidden) {
                    ExpressivePillButton(
                        label = s.quickReply,
                        accent = ZoneCommsAccent,
                        icon = ChalkIcons.Reply,
                        filled = true,
                        modifier = Modifier.weight(1f),
                        onClick = { showReplyInput = true }
                    )
                }
                ExpressivePillButton(
                    label = s.markRead,
                    accent = ZoneCommsAccent,
                    icon = ChalkIcons.DoneAll,
                    filled = false,
                    modifier = Modifier.weight(1f),
                    onClick = { coordinator.markNotificationRead(item) }
                )
            }
        }
    }
}

// --- Iconic Cutout-Safe Screen Unlock Morph (Lock -> Unlocked, Zero Text Crowding!) ---
