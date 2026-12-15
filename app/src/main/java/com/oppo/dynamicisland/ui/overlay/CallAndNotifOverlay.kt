package com.oppo.dynamicisland.ui.overlay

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.CallIslandItem
import com.oppo.dynamicisland.core.model.NotificationIslandItem
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.ui.theme.LocalIslandFontFamily
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import kotlinx.coroutines.delay

@Composable
internal fun CompactCallContent(
    item: CallIslandItem,
    cameraGapDp: Dp,
    hPad: Dp,
    isScreenOn: Boolean = true,
    powerMode: PowerMode = PowerMode.BALANCED
) {
    var elapsedMs by remember(item.startTimeMs) { mutableLongStateOf((System.currentTimeMillis() - item.startTimeMs).coerceAtLeast(0L)) }
    LaunchedEffect(item.id, item.startTimeMs) {
        while (true) {
            elapsedMs = (System.currentTimeMillis() - item.startTimeMs).coerceAtLeast(0L)
            delay(1000L)
        }
    }
    val callAccent = if (item.isMuted) CallRed else SuperVoocGreen

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad.coerceAtMost(11.dp),
        left = {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(callAccent.copy(alpha = 0.22f))
                    .border(0.75.dp, callAccent.copy(alpha = 0.50f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Call,
                    contentDescription = null,
                    tint = callAccent,
                    modifier = Modifier.size(12.dp)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = item.callerName,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        right = {
            if (!item.isMuted) {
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
                fontSize = 11.2.sp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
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
    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(SuperVoocGreen.copy(alpha = 0.32f), SuperVoocGreen.copy(alpha = 0.14f))
                        )
                    )
                    .border(0.85.dp, SuperVoocGreen.copy(alpha = 0.56f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (item.avatarIcon != null) {
                    Image(bitmap = item.avatarIcon.asImageBitmap(), contentDescription = item.callerName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = SuperVoocGreen, modifier = Modifier.size(15.dp))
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
                            .background(
                                Brush.verticalGradient(
                                    listOf(CallRed, CallRed.copy(alpha = 0.78f))
                                )
                            )
                            .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable { coordinator.declineCall(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = s.declineCall, tint = Color.White, modifier = Modifier.size(14.5.dp))
                    }
                }
                if (item.hasAnswerAction && !item.isOngoing) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(SuperVoocGreen, SuperVoocGreen.copy(alpha = 0.80f))
                                )
                            )
                            .border(0.85.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                            .clickable { coordinator.answerCall(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = s.answerCall, tint = OverlayOnAccent, modifier = Modifier.size(14.5.dp))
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
            .padding(top = topClearance, start = 16.dp, end = 16.dp, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Row 1: Luminous Concentric Halo Avatar + Refined Caller Hierarchy + Quick & Settings
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { coordinator.openCallApp(item) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Soft concentric halo around circular avatar emblem
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(callAccent.copy(alpha = 0.28f), callAccent.copy(alpha = 0.04f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(callAccent.copy(alpha = 0.30f), callAccent.copy(alpha = 0.14f))
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.42f), callAccent.copy(alpha = 0.55f))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.avatarIcon != null) {
                            Image(
                                bitmap = item.avatarIcon.asImageBitmap(),
                                contentDescription = item.callerName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = if (item.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Call,
                                contentDescription = null,
                                tint = callAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(11.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(callAccent.copy(alpha = 0.18f))
                                .border(0.7.dp, callAccent.copy(alpha = 0.42f), RoundedCornerShape(9.dp))
                                .padding(horizontal = 6.5.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = item.appName,
                                color = callAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (item.isOngoing && !item.isMuted) {
                            BatteryFriendlyVisualizerBars(
                                active = isScreenOn,
                                powerMode = powerMode,
                                color = SuperVoocGreen,
                                modifier = Modifier.width(14.dp).height(10.dp)
                            )
                        } else if (!item.isOngoing) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SuperVoocGreen)
                            )
                        }
                    }
                    Text(
                        text = item.callerName,
                        color = Color.White,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (durationLabel != null) "$durationLabel • ${item.statusText}" else item.statusText,
                        color = if (durationLabel != null) callAccent.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        fontWeight = if (durationLabel != null) FontWeight.SemiBold else FontWeight.Normal,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                FrostedCircleIconButton(
                    icon = Icons.Rounded.Widgets,
                    tint = PastelBlueAccent,
                    size = 28.dp,
                    iconSize = 14.dp,
                    highlighted = true,
                    accent = PastelBlueAccent,
                    contentDescription = s.openQuickPanelCd
                ) { coordinator.openQuickActions(0) }

                FrostedCircleIconButton(
                    icon = Icons.Rounded.Settings,
                    tint = Color.White.copy(alpha = 0.90f),
                    size = 28.dp,
                    iconSize = 14.dp,
                    contentDescription = s.islandSettingsCd
                ) { coordinator.openIslandAppSettings() }
            }
        }

        // Row 2: Plush Liquid Glass Action Deck (Incoming: Decline / Answer; Ongoing: Return / Mute / End)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.hasAnswerAction && !item.isOngoing) {
                if (item.hasDeclineAction) {
                    val declineShape = RoundedCornerShape(22.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(declineShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(CallRed.copy(alpha = 0.95f), CallRed.copy(alpha = 0.76f))
                                )
                            )
                            .border(
                                width = 0.85.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.06f))
                                ),
                                shape = declineShape
                            )
                            .clickable { coordinator.declineCall(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.5.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.declineCall, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
                val answerShape = RoundedCornerShape(22.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(answerShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(SuperVoocGreen, SuperVoocGreen.copy(alpha = 0.82f))
                            )
                        )
                        .border(
                            width = 0.9.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.52f), Color.White.copy(alpha = 0.10f))
                            ),
                            shape = answerShape
                        )
                        .clickable { coordinator.answerCall(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = OverlayOnAccent, modifier = Modifier.size(16.5.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.answerCall, color = OverlayOnAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            } else {
                // Ongoing Call / Google Meet: Soft Mint Return Pill + Frosted Mute Circle + Crimson End Pill
                val returnShape = RoundedCornerShape(21.dp)
                Row(
                    modifier = Modifier
                        .weight(1.3f)
                        .height(40.dp)
                        .clip(returnShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(SuperVoocGreen.copy(alpha = 0.30f), SuperVoocGreen.copy(alpha = 0.16f))
                            )
                        )
                        .border(
                            width = 0.85.dp,
                            brush = Brush.verticalGradient(
                                listOf(SuperVoocGreen.copy(alpha = 0.68f), SuperVoocGreen.copy(alpha = 0.22f))
                            ),
                            shape = returnShape
                        )
                        .clickable { coordinator.openCallApp(item) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = SuperVoocGreen, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.returnToCall,
                        color = Color.White,
                        fontSize = 11.8.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FrostedCircleIconButton(
                    icon = if (item.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    tint = if (item.isMuted) CallRed else Color.White,
                    size = 40.dp,
                    iconSize = 18.dp,
                    highlighted = item.isMuted,
                    accent = CallRed,
                    contentDescription = if (item.isMuted) s.unmuteMic else s.muteMic
                ) { coordinator.toggleCallMute(item) }

                if (item.hasDeclineAction) {
                    val endShape = RoundedCornerShape(21.dp)
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(endShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(CallRed.copy(alpha = 0.95f), CallRed.copy(alpha = 0.78f))
                                )
                            )
                            .border(
                                width = 0.85.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.06f))
                                ),
                                shape = endShape
                            )
                            .clickable { coordinator.declineCall(item) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.5.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(s.endCall, color = Color.White, fontSize = 11.8.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// --- Smart Notification & App-Lock Sensitive Masking ---
@Composable
internal fun TransientNotificationContent(
    item: NotificationIslandItem,
    maskOnLockscreen: Boolean,
    cameraGapDp: Dp,
    hPad: Dp
) {
    val s = LocalIslandStrings.current
    val accent = Color(item.accentColor)
    val hidden = item.forceMaskAlways || (maskOnLockscreen && item.isSensitive)

    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Box(
                modifier = Modifier.size(24.dp).clip(CircleShape).background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                val bmp = if (hidden) item.appIcon else (item.avatarIcon ?: item.appIcon)
                if (bmp != null) {
                    Image(bitmap = bmp.asImageBitmap(), contentDescription = item.appName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (hidden) item.appName else item.senderTitle, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        right = {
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
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = ZoneCommsAccent, modifier = Modifier.size(13.dp))
            } else {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accent))
            }
        }
    )
}

@Composable
internal fun ExpandedNotificationContent(
    item: NotificationIslandItem,
    maskOnLockscreen: Boolean,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val accent = Color(item.accentColor)
    val hidden = item.forceMaskAlways || (maskOnLockscreen && item.isSensitive)
    val willOpenFloating = coordinator.shouldOpenNotificationInFloatingWindow(item.sourcePackage)
    var showReplyInput by remember(item.id) { mutableStateOf(false) }
    var replyDraft by remember(item.id) { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { coordinator.openNotification(item) }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                val bmp = if (hidden) item.appIcon else (item.avatarIcon ?: item.appIcon)
                if (bmp != null) {
                    Image(bitmap = bmp.asImageBitmap(), contentDescription = item.appName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (hidden) item.appName else item.senderTitle, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("• ${item.appName}", color = ZoneCommsAccent, fontSize = 10.5.sp, maxLines = 1)
                }
                Text(
                    text = when {
                        item.forceMaskAlways -> s.sensitiveNotifAppLockBody
                        hidden -> s.sensitiveNotifLockedBody
                        else -> item.messageText
                    },
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = 12.sp,
                    lineHeight = 16.5.sp,
                    maxLines = if (showReplyInput) 2 else 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            FrostedCircleIconButton(
                icon = if (willOpenFloating) Icons.Rounded.PictureInPictureAlt else Icons.AutoMirrored.Rounded.OpenInNew,
                tint = if (willOpenFloating) ZoneCommsAccent else Color.White.copy(alpha = 0.86f),
                size = 30.dp,
                iconSize = 15.dp,
                highlighted = willOpenFloating,
                accent = ZoneCommsAccent,
                contentDescription = if (willOpenFloating) s.openFloatingCd else s.openAppCd
            ) { coordinator.openNotification(item) }
        }

        if (showReplyInput && !hidden && item.canDirectReply) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    s.replyPresets.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable { coordinator.sendNotificationReply(item, preset) }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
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
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = OverlayOnAccent, modifier = Modifier.size(14.dp))
                    }
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (item.canDirectReply && !hidden) {
                    NotificationPillAction(Modifier.weight(1f), Icons.AutoMirrored.Rounded.Reply, s.quickReply, true, ZoneCommsAccent) { showReplyInput = true }
                }
                NotificationPillAction(Modifier.weight(1f), Icons.Rounded.DoneAll, s.markRead, false, ZoneCommsAccent) { coordinator.markNotificationRead(item) }
            }
        }
    }
}

// --- Iconic Cutout-Safe Screen Unlock Morph (Lock -> Unlocked, Zero Text Crowding!) ---
