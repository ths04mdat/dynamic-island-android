package com.oppo.dynamicisland.ui.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.ConnectedEarbudsInfo
import com.oppo.dynamicisland.core.model.LyricsUiState
import com.oppo.dynamicisland.core.model.MediaIslandItem
import com.oppo.dynamicisland.core.model.MediaSessionSummary
import com.oppo.dynamicisland.core.model.PowerMode
import com.oppo.dynamicisland.core.model.SleepTimerMode
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens
import com.oppo.dynamicisland.ui.theme.blendColor
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

internal val MediaFallbackGrayscaleFilter: ColorFilter =
    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })


// --- Media Player UI (Rounder Art + App Icon Fallback + Marquee + Live Lyrics + Play Queue + Soft Spotify/YTM Controls) ---
@Composable
internal fun CompactMediaContent(
    item: MediaIslandItem,
    cameraGapDp: Dp,
    hPad: Dp,
    isScreenOn: Boolean,
    powerMode: PowerMode
) {
    val accent = Color(item.accentColor)
    val artShape = RoundedCornerShape(9.5.dp)
    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(artShape)
                    .background(
                        when {
                            item.albumArt != null -> accent.copy(alpha = 0.22f)
                            item.appIcon != null -> Color.White.copy(alpha = 0.08f)
                            else -> accent.copy(alpha = 0.16f)
                        }
                    )
                    .border(
                        width = 0.8.dp,
                        color = if (item.albumArt != null) accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.18f),
                        shape = artShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    item.albumArt != null -> {
                        Image(
                            bitmap = item.albumArt.asImageBitmap(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    item.appIcon != null -> {
                        Image(
                            bitmap = item.appIcon.asImageBitmap(),
                            contentDescription = item.appName,
                            contentScale = ContentScale.Crop,
                            colorFilter = MediaFallbackGrayscaleFilter,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(1.5.dp)
                                .clip(RoundedCornerShape(7.5.dp))
                                .alpha(0.86f)
                        )
                    }
                    else -> {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                    }
                }
            }
        },
        right = {
            BatteryFriendlyVisualizerBars(
                active = item.isPlaying && isScreenOn,
                powerMode = powerMode,
                color = accent,
                modifier = Modifier.width(22.dp).height(15.dp)
            )
        }
    )
}

@Composable
internal fun ExpandedMediaContent(
    item: MediaIslandItem,
    batteryPct: Int,
    isCharging: Boolean,
    connectedEarbuds: ConnectedEarbudsInfo?,
    isLyricsEnabled: Boolean,
    isQueueOpen: Boolean,
    isSleepTimerMenuOpen: Boolean,
    lyricsState: LyricsUiState,
    lyricsOffsetMs: Long,
    lyricsTwoLineMode: Boolean,
    marqueeSpeedDp: Float,
    sleepTimerMode: SleepTimerMode,
    sleepTimerRemainingMs: Long,
    availableMediaSessions: List<MediaSessionSummary>,
    coordinator: IslandStateCoordinator,
    topClearance: Dp,
    isScreenOn: Boolean,
    powerMode: PowerMode
) {
    val s = LocalIslandStrings.current
    val overlayZones = LocalIslandZoneColors.current
    val accent = Color(item.accentColor)
    val mediaTokens = TactileSurfaceTokens.resolve(overlayZones, accent)
    val mediaContainerBg = TactileSurfaceTokens.resolveMediaTonalSurface(overlayZones.overlayExpandedBg, accent, 0.11f)
    val mediaChipBg = TactileSurfaceTokens.resolveMediaTonalSurface(overlayZones.overlayExpandedBg, accent, 0.18f)
    val mediaChipBorder = blendColor(overlayZones.overlayExpandedBg, accent, 0.42f)
    val controls = coordinator.quickControls
    var volumeFrac by remember { mutableFloatStateOf(controls.getMediaVolumeFraction()) }
    var lastNonZeroVolume by remember { mutableFloatStateOf(volumeFrac.coerceAtLeast(0.45f)) }
    var isDraggingVolume by remember { mutableStateOf(false) }

    ObserveSystemVolumeLive(
        controls = controls,
        isDragging = isDraggingVolume
    ) { freshVol ->
        volumeFrac = freshVol
        if (freshVol > 0.02f) lastNonZeroVolume = freshVol
    }

    var livePositionMs by remember(item.positionMs, item.isPlaying, item.lastPositionUpdateMs, item.title) {
        mutableLongStateOf(item.positionMs)
    }

    // 250ms tick ONLY while Lyrics is actively displayed; 1000ms lightweight tick otherwise; 0ms when paused/screen off!
    LaunchedEffect(item.isPlaying, isScreenOn, item.positionMs, item.durationMs, item.playbackSpeed, isLyricsEnabled) {
        if (!item.isPlaying || !isScreenOn || item.durationMs <= 0L) return@LaunchedEffect
        val tickMs = if (isLyricsEnabled) 250L else 1000L
        while (true) {
            val elapsed = ((System.currentTimeMillis() - item.lastPositionUpdateMs) * item.playbackSpeed).toLong()
            livePositionMs = (item.positionMs + elapsed).coerceIn(0L, item.durationMs)
            delay(tickMs)
        }
    }

    val artShape = RoundedCornerShape(18.dp)
    val hasMultiSession = availableMediaSessions.size > 1
    val safeMarqueeVel = marqueeSpeedDp.coerceIn(18f, 60f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = 16.dp, end = 16.dp, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ROW 1 (Obsidian Matte OLED + Album-Art Tonal Music Studio):
        // Left: 58dp Album Art with crisp matte hardware hairline border
        // Right: Opaque album-tinted source & battery chips, crisp 15sp title & artist line
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(artShape)
                    .background(
                        if (item.albumArt == null && item.appIcon != null) mediaTokens.matteOverlayTile
                        else mediaChipBg
                    )
                    .border(
                        width = 1.dp,
                        color = if (item.albumArt == null && item.appIcon != null) {
                            mediaTokens.matteOverlayBorder
                        } else {
                            mediaChipBorder
                        },
                        shape = artShape
                    )
                    .clickable { coordinator.openCurrentMediaAppFromPanel() },
                contentAlignment = Alignment.Center
            ) {
                when {
                    item.albumArt != null -> {
                        Image(
                            bitmap = item.albumArt.asImageBitmap(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    item.appIcon != null -> {
                        Image(
                            bitmap = item.appIcon.asImageBitmap(),
                            contentDescription = item.appName,
                            contentScale = ContentScale.Crop,
                            colorFilter = MediaFallbackGrayscaleFilter,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .alpha(0.88f)
                        )
                    }
                    else -> {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                // Top Status Strip: Source Switcher + Visualizer on left; Earbuds + Phone Battery + Settings on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(mediaChipBg)
                                .border(0.75.dp, mediaChipBorder, RoundedCornerShape(10.dp))
                                .then(
                                    if (hasMultiSession) {
                                        Modifier.clickable { coordinator.cycleNextMediaSession() }
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (hasMultiSession) "${item.appName} ▾" else item.appName,
                                color = accent,
                                fontSize = 8.8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.45.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        BatteryFriendlyVisualizerBars(
                            active = item.isPlaying && isScreenOn,
                            powerMode = powerMode,
                            color = accent,
                            modifier = Modifier.width(14.dp).height(10.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (connectedEarbuds != null) {
                            EarbudsMiniChip(
                                earbuds = connectedEarbuds,
                                showName = false,
                                pairedFallbackLabel = s.earbudsPaired,
                                accentOverride = accent,
                                onClick = { coordinator.openAudioOutputSwitcher() }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(mediaChipBg)
                                .border(0.75.dp, mediaChipBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 5.5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isCharging) Icons.Rounded.Bolt else Icons.Rounded.BatteryStd,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(10.5.dp)
                            )
                            Spacer(modifier = Modifier.width(1.5.dp))
                            Text(
                                text = "$batteryPct%",
                                color = accent,
                                fontSize = 9.2.sp,
                                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        FrostedCircleIconButton(
                            icon = Icons.Rounded.Settings,
                            tint = accent,
                            size = 24.dp,
                            iconSize = 13.dp,
                            highlighted = true,
                            accent = accent,
                            contentDescription = s.islandSettingsCd
                        ) { coordinator.openIslandAppSettings() }
                    }
                }

                // Full-width Song Title & Artist with crisp hierarchy & customizable Marquee speed
                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .basicMarquee(
                            iterations = if (isScreenOn) Int.MAX_VALUE else 0,
                            animationMode = MarqueeAnimationMode.Immediately,
                            repeatDelayMillis = 2200,
                            initialDelayMillis = 1200,
                            spacing = MarqueeSpacing(28.dp),
                            velocity = safeMarqueeVel.dp
                        )
                )
                Text(
                    text = item.artist.ifBlank { s.nowPlaying },
                    color = Color.White.copy(alpha = 0.70f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .basicMarquee(
                            iterations = if (isScreenOn) Int.MAX_VALUE else 0,
                            animationMode = MarqueeAnimationMode.Immediately,
                            repeatDelayMillis = 2600,
                            initialDelayMillis = 1600,
                            spacing = MarqueeSpacing(24.dp),
                            velocity = (safeMarqueeVel * 0.82f).coerceAtLeast(18f).dp
                        )
                )
            }
        }

        // OPTIONAL DRAWER A: Live Synced Lyrics Stage (2 eighth-note icons + ±0.5s sync offset + 1L/2L toggle!)
        AnimatedVisibility(
            visible = isLyricsEnabled,
            enter = fadeIn(tween(220, easing = FluidSilkEasing)) + expandVertically(tween(260, easing = FluidSilkEasing)),
            exit = fadeOut(tween(150, easing = FluidSilkEasing)) + shrinkVertically(tween(200, easing = FluidSilkEasing))
        ) {
            MediaLyricsStage(
                lyricsState = lyricsState,
                livePositionMs = livePositionMs,
                durationMs = item.durationMs,
                offsetMs = lyricsOffsetMs,
                twoLineMode = lyricsTwoLineMode,
                accent = accent,
                onAdjustOffset = { delta -> coordinator.adjustLyricsOffset(delta) },
                onResetOffset = { coordinator.resetLyricsOffset() },
                onToggleTwoLine = { coordinator.toggleLyricsTwoLineMode() },
                onCopyLine = { line -> coordinator.copyLyricLineToClipboard(line) },
                onRetryLyrics = { coordinator.retryLyricsFetch() }
            )
        }

        // OPTIONAL DRAWER B: Interactive In-Island Play Queue (Spotify / YouTube Music live queue!)
        AnimatedVisibility(
            visible = isQueueOpen,
            enter = fadeIn(tween(220, easing = FluidSilkEasing)) + expandVertically(tween(260, easing = FluidSilkEasing)),
            exit = fadeOut(tween(150, easing = FluidSilkEasing)) + shrinkVertically(tween(200, easing = FluidSilkEasing))
        ) {
            MediaPlayQueueDrawer(
                queueTitle = item.queueTitle.ifBlank { s.queueDefaultTitle },
                tracks = item.queueTracks,
                accent = accent,
                onSelectTrack = { qId -> coordinator.onQueueTrackSelected(qId) },
                onOpenApp = { coordinator.openCurrentMediaAppFromPanel() }
            )
        }

        // OPTIONAL DRAWER C: Sleep Timer Strip (Off • End of Track • 15m • 30m • 45m with 5s fade-out)
        AnimatedVisibility(
            visible = isSleepTimerMenuOpen,
            enter = fadeIn(tween(200, easing = FluidSilkEasing)) + expandVertically(tween(220, easing = FluidSilkEasing)),
            exit = fadeOut(tween(140, easing = FluidSilkEasing)) + shrinkVertically(tween(180, easing = FluidSilkEasing))
        ) {
            MediaSleepTimerBar(
                activeMode = sleepTimerMode,
                remainingMs = sleepTimerRemainingMs,
                accent = accent,
                onSelectMode = { mode -> coordinator.setSleepTimer(mode) }
            )
        }

        // ROW 2: Crisp Pastel Seekbar with Monospace Timestamps
        val durationSafe = item.durationMs.coerceAtLeast(0L)
        val seekFraction = if (durationSafe > 0L) (livePositionMs.toFloat() / durationSafe.toFloat()).coerceIn(0f, 1f) else 0f
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatTime(livePositionMs),
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 10.5.sp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
            )
            Spacer(modifier = Modifier.width(9.dp))
            SlimDraggableBar(
                fraction = seekFraction,
                activeColor = accent,
                trackHeightDp = 7.dp,
                thumbRadiusDp = 7.2.dp,
                modifier = Modifier.weight(1f).height(26.dp),
                onFractionChange = { newFrac ->
                    coordinator.notifyExpandedUserInteraction()
                    if (durationSafe > 0L) {
                        val targetMs = (newFrac * durationSafe).toLong()
                        livePositionMs = targetMs
                        if (!item.isDemo) coordinator.mediaTransportHandler?.onSeekTo(targetMs)
                    }
                }
            )
            Spacer(modifier = Modifier.width(9.dp))
            Text(
                text = formatTime(durationSafe),
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 10.5.sp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
            )
        }

        // ROW 3: Soft Floating Tactile Playback Deck + Sleek Circular Close Player
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoftSpotifyShuffleButton(
                active = item.shuffleEnabled,
                accent = accent
            ) {
                coordinator.notifyExpandedUserInteraction()
                if (item.isDemo) coordinator.toggleDemoMediaShuffle()
                else coordinator.mediaTransportHandler?.onToggleShuffle()
            }

            SoftMediaTransportButton(
                icon = Icons.Rounded.SkipPrevious,
                contentDescription = s.prevTrackCd
            ) {
                coordinator.notifyExpandedUserInteraction()
                if (!item.isDemo) coordinator.mediaTransportHandler?.onPrevious()
            }

            SoftMorphPlayPauseButton(
                isPlaying = item.isPlaying,
                accent = accent,
                contentDescription = s.playPauseCd
            ) {
                coordinator.notifyExpandedUserInteraction()
                if (item.isDemo) coordinator.toggleDemoMediaPlayPause()
                else coordinator.mediaTransportHandler?.onPlayPause()
            }

            SoftMediaTransportButton(
                icon = Icons.Rounded.SkipNext,
                contentDescription = s.nextTrackCd
            ) {
                coordinator.notifyExpandedUserInteraction()
                if (!item.isDemo) coordinator.mediaTransportHandler?.onNext()
            }

            SoftSpotifyRepeatButton(
                loopMode = item.loopMode,
                accent = accent
            ) {
                coordinator.notifyExpandedUserInteraction()
                if (item.isDemo) coordinator.cycleDemoMediaLoop()
                else coordinator.mediaTransportHandler?.onCycleLoopMode()
            }

            // Soft circular Close Player button seamlessly integrated beside Repeat
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(mediaTokens.matteOverlayTile)
                    .border(0.75.dp, mediaTokens.matteOverlayBorder, CircleShape)
                    .clickable { coordinator.closeActiveMediaPlayer() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = s.closePlayerCd,
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        // ROW 4: Album-Synced Ergonomic Volume Bar + Unified Frosted Utility Dock (Like / Sleep / Lyrics / Queue)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isMuted = volumeFrac <= 0.01f
            FrostedCircleIconButton(
                icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                tint = if (isMuted) CallRed else accent,
                size = 26.dp,
                iconSize = 13.5.dp,
                highlighted = !isMuted,
                accent = accent,
                contentDescription = s.muteVolumeCd
            ) {
                coordinator.notifyExpandedUserInteraction()
                val next = if (isMuted) lastNonZeroVolume.coerceIn(0.25f, 1f) else 0f
                if (!isMuted) lastNonZeroVolume = volumeFrac
                volumeFrac = next
                controls.setMediaVolumeFraction(next)
            }

            Spacer(modifier = Modifier.width(6.dp))

            SlimDraggableBar(
                fraction = volumeFrac,
                activeColor = accent,
                trackAlpha = 0.26f,
                trackHeightDp = 6.5.dp,
                thumbRadiusDp = 6.8.dp,
                modifier = Modifier.weight(1f).height(26.dp),
                onDragStateChange = { dragging -> isDraggingVolume = dragging },
                onFractionChange = { newVol ->
                    coordinator.notifyExpandedUserInteraction()
                    volumeFrac = newVol
                    if (newVol > 0.02f) lastNonZeroVolume = newVol
                    controls.setMediaVolumeFraction(newVol)
                }
            )

            Spacer(modifier = Modifier.width(5.dp))

            Text(
                text = "${(volumeFrac * 100).roundToInt()}%",
                color = accent.copy(alpha = 0.92f),
                fontSize = 9.5.sp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.width(28.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Unified Matte OLED Utility Dock Capsule (Like / Sleep / Lyrics / Queue)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(13.dp))
                    .background(mediaContainerBg)
                    .border(
                        width = 0.75.dp,
                        color = mediaTokens.matteOverlayBorder,
                        shape = RoundedCornerShape(13.dp)
                    )
                    .padding(2.5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.hasLikeAction) {
                    SoftMediaUtilityIcon(
                        icon = if (item.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        active = item.isLiked,
                        accent = accent,
                        contentDescription = s.likeTrackCd
                    ) { coordinator.toggleCurrentMediaLike() }
                }

                SoftMediaUtilityIcon(
                    icon = Icons.Rounded.Bedtime,
                    active = isSleepTimerMenuOpen || sleepTimerMode != SleepTimerMode.OFF,
                    accent = accent,
                    contentDescription = s.sleepTimerCd
                ) { coordinator.toggleSleepTimerMenu() }

                SoftMediaUtilityIcon(
                    icon = Icons.Rounded.Lyrics,
                    active = isLyricsEnabled,
                    accent = accent,
                    contentDescription = s.lyricsCd
                ) { coordinator.toggleMediaLyrics() }

                SoftMediaUtilityIcon(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    active = isQueueOpen,
                    accent = accent,
                    contentDescription = s.queueCd
                ) { coordinator.toggleMediaQueue() }
            }
        }
    }
}

@Composable
private fun MediaLyricsStage(
    lyricsState: LyricsUiState,
    livePositionMs: Long,
    durationMs: Long,
    offsetMs: Long,
    twoLineMode: Boolean,
    accent: Color,
    onAdjustOffset: (Long) -> Unit,
    onResetOffset: () -> Unit,
    onToggleTwoLine: () -> Unit,
    onCopyLine: (String) -> Unit,
    onRetryLyrics: () -> Unit
) {
    val s = LocalIslandStrings.current
    val linePair: Pair<String, String?> = when (lyricsState) {
        is LyricsUiState.Loading -> s.lyricsLoading to null
        is LyricsUiState.NotFound -> s.lyricsNotFound to null
        is LyricsUiState.NetworkError -> s.lyricsNetworkError to null
        is LyricsUiState.Idle -> "" to null
        is LyricsUiState.Synced -> {
            val lines = lyricsState.lines
            if (lines.isEmpty()) {
                s.lyricsNotFound to null
            } else {
                // Find latest lyric line whose timestamp <= current position (+180ms lead + user offset)
                val probe = livePositionMs + 180L + offsetMs
                val idx = lines.indexOfLast { it.timeMs <= probe }
                if (idx >= 0) {
                    val current = lines[idx].text
                    val upcoming = lines.getOrNull(idx + 1)?.text
                    current to upcoming
                } else {
                    "•  •  •" to lines.firstOrNull()?.text
                }
            }
        }
        is LyricsUiState.Plain -> {
            val lines = lyricsState.lines
            if (lines.isEmpty()) {
                s.lyricsNotFound to null
            } else if (durationMs > 0L) {
                val frac = ((livePositionMs + offsetMs).toFloat() / durationMs.toFloat()).coerceIn(0f, 0.999f)
                val idx = (frac * lines.size).toInt().coerceIn(0, lines.lastIndex)
                lines[idx] to lines.getOrNull(idx + 1)
            } else {
                lines.first() to lines.getOrNull(1)
            }
        }
    }

    val isNetworkError = lyricsState is LyricsUiState.NetworkError
    val isStatusText = lyricsState is LyricsUiState.Loading ||
        lyricsState is LyricsUiState.NotFound ||
        isNetworkError
    val showNotes = !isStatusText && linePair.first.isNotBlank()
    val minStageHeight = if (twoLineMode && !isStatusText) 90.dp else 66.dp
    val maxStageHeight = if (twoLineMode && !isStatusText) 108.dp else 82.dp

    val overlayZones = LocalIslandZoneColors.current
    val stageBg = TactileSurfaceTokens.resolveMediaTonalSurface(overlayZones.overlayExpandedBg, accent, 0.10f)
    val stageBorder = blendColor(overlayZones.overlayExpandedBg, accent, 0.34f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minStageHeight, max = maxStageHeight)
            .clip(RoundedCornerShape(14.dp))
            .background(stageBg)
            .border(0.75.dp, stageBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = linePair,
                transitionSpec = {
                    (slideInVertically(tween(240, easing = FluidSilkEasing)) { it / 3 } +
                        fadeIn(tween(220, easing = FluidSilkEasing))) togetherWith
                        (slideOutVertically(tween(170, easing = FluidSilkEasing)) { -it / 3 } +
                            fadeOut(tween(150, easing = FluidSilkEasing)))
                },
                label = "lyricsLinePair"
            ) { (curLine, nextLine) ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Main lyric line flanked by 2 static eighth-note icons (wraps flexibly up to 2 lines -> 3 lines total with next line!)
                    val copyable = !isStatusText && curLine.isNotBlank() && curLine != "•  •  •"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .then(
                                when {
                                    isNetworkError -> Modifier.clickable { onRetryLyrics() }
                                    copyable -> Modifier.clickable { onCopyLine(curLine) }
                                    else -> Modifier
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (showNotes) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = accent.copy(alpha = 0.82f),
                                modifier = Modifier.size(12.5.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = curLine,
                            color = if (isStatusText) Color.White.copy(alpha = 0.60f) else Color.White,
                            fontSize = when {
                                isStatusText -> 11.5.sp
                                twoLineMode -> 11.8.sp
                                else -> 12.5.sp
                            },
                            fontWeight = if (isStatusText) FontWeight.Medium else FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            lineHeight = if (twoLineMode) 14.5.sp else 15.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (showNotes) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = accent.copy(alpha = 0.82f),
                                modifier = Modifier.size(12.5.dp)
                            )
                        }
                    }

                    // Optional dimmed next lyric line when 2-Line Mode is active (makes 2+1 = 3 flexible lines for long lyrics!)
                    if (twoLineMode && !isStatusText && !nextLine.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(1.5.dp))
                        Text(
                            text = nextLine,
                            color = Color.White.copy(alpha = 0.44f),
                            fontSize = 10.2.sp,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            lineHeight = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                        )
                    }
                }
            }
        }

        // Compact Sync Offset (±0.5s) & 1L/2L Toggle Strip (zero clutter when Lyrics is closed!)
        if (!isStatusText) {
            val offsetSecText = when {
                offsetMs == 0L -> "0.0s"
                offsetMs > 0L -> "+%.1fs".format(offsetMs / 1000f)
                else -> "%.1fs".format(offsetMs / 1000f)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LyricMicroChip("-0.5s", false, accent) { onAdjustOffset(-500L) }
                    LyricMicroChip(offsetSecText, offsetMs != 0L, accent) { onResetOffset() }
                    LyricMicroChip("+0.5s", false, accent) { onAdjustOffset(+500L) }
                }
                LyricMicroChip(
                    label = if (twoLineMode) "2L" else "1L",
                    highlighted = twoLineMode,
                    accent = accent,
                    onClick = onToggleTwoLine
                )
            }
        }
    }
}

@Composable
private fun LyricMicroChip(
    label: String,
    highlighted: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val overlayZones = LocalIslandZoneColors.current
    val chipTokens = TactileSurfaceTokens.resolve(overlayZones, accent)
    val chipBg = if (highlighted) {
        TactileSurfaceTokens.resolveMediaTonalSurface(overlayZones.overlayExpandedBg, accent, 0.24f)
    } else {
        chipTokens.matteOverlayTile
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(chipBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 1.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (highlighted) accent else Color.White.copy(alpha = 0.68f),
            fontSize = 8.5.sp,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun MediaSleepTimerBar(
    activeMode: SleepTimerMode,
    remainingMs: Long,
    accent: Color,
    onSelectMode: (SleepTimerMode) -> Unit
) {
    val s = LocalIslandStrings.current
    val overlayZones = LocalIslandZoneColors.current
    val sleepTokens = TactileSurfaceTokens.resolve(overlayZones, accent)
    val sleepBarBg = TactileSurfaceTokens.resolveMediaTonalSurface(overlayZones.overlayExpandedBg, accent, 0.10f)
    val sleepBarBorder = blendColor(overlayZones.overlayExpandedBg, accent, 0.34f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(sleepBarBg)
            .border(0.75.dp, sleepBarBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 7.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Bedtime,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(13.dp)
        )
        if (activeMode != SleepTimerMode.OFF && remainingMs > 0L) {
            Text(
                text = formatTime(remainingMs),
                color = accent,
                fontSize = 9.5.sp,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                fontWeight = FontWeight.Bold
            )
        }
        val options = listOf(
            SleepTimerMode.OFF to s.sleepOff,
            SleepTimerMode.END_OF_TRACK to s.sleepEndTrack,
            SleepTimerMode.MINUTES_15 to "15m",
            SleepTimerMode.MINUTES_30 to "30m",
            SleepTimerMode.MINUTES_45 to "45m"
        )
        options.forEach { (mode, label) ->
            val selected = activeMode == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) accent else sleepTokens.matteOverlayTile)
                    .clickable { onSelectMode(mode) }
                    .padding(vertical = 3.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) OverlayOnAccent else Color.White.copy(alpha = 0.82f),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MediaPlayQueueDrawer(
    queueTitle: String,
    tracks: List<com.oppo.dynamicisland.core.model.MediaQueueTrack>,
    accent: Color,
    onSelectTrack: (Long) -> Unit,
    onOpenApp: () -> Unit
) {
    val s = LocalIslandStrings.current
    val listState = rememberLazyListState()
    val currentIdx = remember(tracks) { tracks.indexOfFirst { it.isCurrent }.coerceAtLeast(0) }
    LaunchedEffect(currentIdx, tracks.size) {
        if (currentIdx > 0 && currentIdx < tracks.size) {
            listState.scrollToItem(currentIdx)
        }
    }

    val overlayZones = LocalIslandZoneColors.current
    val queueTokens = TactileSurfaceTokens.resolve(overlayZones, accent)
    val queueBg = TactileSurfaceTokens.resolveMediaTonalSurface(overlayZones.overlayExpandedBg, accent, 0.09f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(106.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(queueBg)
            .border(0.75.dp, queueTokens.matteOverlayBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = queueTitle,
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            if (tracks.isNotEmpty()) {
                Text(
                    text = "${tracks.size}",
                    color = Color.White.copy(alpha = 0.58f),
                    fontSize = 9.5.sp,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onOpenApp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = s.queueEmpty,
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = s.queueUnsupportedHint,
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = s.openAppCd,
                        color = accent,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                items(tracks, key = { it.queueId }) { track ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (track.isCurrent) accent.copy(alpha = 0.18f) else Color.Transparent)
                            .clickable { onSelectTrack(track.queueId) }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (track.isCurrent) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(12.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.42f),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                color = if (track.isCurrent) accent else Color.White.copy(alpha = 0.90f),
                                fontSize = 11.sp,
                                fontWeight = if (track.isCurrent) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (track.artist.isNotBlank()) {
                                Text(
                                    text = track.artist,
                                    color = Color.White.copy(alpha = 0.56f),
                                    fontSize = 9.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Iconic Cutout-Safe System Alerts (SuperVOOC, Earbuds, Google Wallet, Ringer) ---
