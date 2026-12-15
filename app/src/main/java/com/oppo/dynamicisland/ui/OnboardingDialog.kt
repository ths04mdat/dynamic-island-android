package com.oppo.dynamicisland.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.AppColorPack
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.IslandPreferences
import com.oppo.dynamicisland.core.model.OverlayHostMode
import com.oppo.dynamicisland.core.util.DeviceOemProfile
import com.oppo.dynamicisland.ui.screens.CompactSliderRow
import com.oppo.dynamicisland.ui.screens.SegmentedPillBar
import com.oppo.dynamicisland.ui.theme.LiquidGlassActionButton
import com.oppo.dynamicisland.ui.theme.LiquidGlassDialogSurface
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import com.oppo.dynamicisland.ui.theme.liquidGlassTileFill
import com.oppo.dynamicisland.ui.theme.resolveAppZonePalette
import com.oppo.dynamicisland.ui.util.PermissionChecker
import kotlin.math.roundToInt

/**
 * Interactive 3-Step First-Launch Liquid Glass Onboarding Wizard:
 * Step 1 (Z1 System): Language (EN/VI/DE), Color Pack & Banking-Safe vs Full Mode
 * Step 2 (Z6 Energy): Essential Permissions (Display Over Other Apps + Notification Access)
 * Step 3 (Z7 Style): Camera Cutout Quick-Align + Live Test Island
 */
@Composable
fun OnboardingDialog(
    prefs: IslandPreferences,
    permSnap: PermissionSnapshot,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectColorPack: (AppColorPack) -> Unit,
    onSelectHostMode: (OverlayHostMode) -> Unit,
    onUpdateOffsetY: (Float) -> Unit,
    onTestIslandNow: () -> Unit,
    onComplete: () -> Unit
) {
    val s = LocalIslandStrings.current
    val context = LocalContext.current
    val palette = LocalIslandZoneColors.current
    val isDarkNow = palette.isDark
    var step by remember { mutableIntStateOf(0) }
    val stepAccent = when (step) {
        0 -> ZoneSystem
        1 -> ZoneEnergy
        else -> ZoneStyle
    }

    Dialog(
        onDismissRequest = onComplete,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassDialogSurface(
            modifier = Modifier.fillMaxWidth(0.94f),
            zoneAccent = stepAccent
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.AutoAwesome,
                            tint = stepAccent,
                            size = 38.dp,
                            iconSize = 20.dp,
                            cornerRadius = 12.dp
                        )
                        Column {
                            Text(
                                text = s.onboardingTitle,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                            Text(
                                text = "${DeviceOemProfile.deviceDisplayName} • ${s.onboardingStepOf(step + 1, 3)}",
                                fontSize = 10.5.sp,
                                color = stepAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    TextButton(onClick = onComplete) {
                        Text(s.onboardingSkip, fontSize = 12.sp, color = OppoTextSecondary)
                    }
                }

                // Semantic Step Progress Bar (Z1 -> Z6 -> Z7)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val stepColors = listOf(ZoneSystem, ZoneEnergy, ZoneStyle)
                    repeat(3) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (idx <= step) stepColors[idx]
                                    else OppoSurfaceVariant.copy(alpha = 0.7f)
                                )
                        )
                    }
                }

                when (step) {
                    0 -> {
                        Text(s.onboardingStep1Title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OppoTextPrimary)
                        SegmentedPillBar(
                            options = listOf("EN", "VI", "DE"),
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

                        // Quick 6-pack dot strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppColorPack.entries.forEach { pack ->
                                val pal = resolveAppZonePalette(pack, isDarkNow)
                                val selected = prefs.appColorPack == pack
                                val chipShape = RoundedCornerShape(11.dp)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(chipShape)
                                        .background(liquidGlassTileFill(palette, pal.z1System, selected = selected))
                                        .border(
                                            width = if (selected) 1.3.dp else 0.75.dp,
                                            color = if (selected) pal.z1System else OppoSurfaceVariant.copy(alpha = 0.7f),
                                            shape = chipShape
                                        )
                                        .clickable(role = Role.RadioButton) { onSelectColorPack(pack) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(pal.z1System))
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(pal.z4Time))
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(pal.z6Energy))
                                    }
                                }
                            }
                        }

                        SegmentedPillBar(
                            options = listOf(s.hostModeBankingSafe, s.hostModeFullAccess),
                            selectedIndex = prefs.overlayHostMode.id,
                            activeColor = ZoneEnergy,
                            onSelect = { idx -> onSelectHostMode(OverlayHostMode.fromId(idx)) }
                        )
                        Text(
                            text = if (prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE) {
                                s.hostModeBankingSafeDesc
                            } else {
                                s.hostModeFullAccessDesc
                            },
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = OppoTextSecondary
                        )
                    }

                    1 -> {
                        Text(s.onboardingStep2Title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OppoTextPrimary)
                        Text(s.onboardingStep2Desc, fontSize = 11.5.sp, lineHeight = 15.5.sp, color = OppoTextSecondary)

                        OnboardingPermCard(
                            icon = if (prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE) Icons.Rounded.Layers else Icons.Rounded.Shield,
                            title = if (prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE) s.permOverlayTitle else s.permAccessibilityTitle,
                            subtitle = if (prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE) s.permOverlayDesc else s.permAccessibilityDesc,
                            done = if (prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE) permSnap.overlay else permSnap.accessibility,
                            doneLabel = s.badgeDone,
                            openLabel = s.badgeOpen
                        ) {
                            if (prefs.overlayHostMode == OverlayHostMode.BANKING_SAFE) {
                                PermissionChecker.openOverlayPermissionSettings(context)
                            } else {
                                PermissionChecker.openAccessibilitySettings(context)
                            }
                        }

                        OnboardingPermCard(
                            icon = Icons.Rounded.NotificationsActive,
                            title = s.permNotifTitle,
                            subtitle = s.permNotifDesc,
                            done = permSnap.notification,
                            doneLabel = s.badgeDone,
                            openLabel = s.badgeOpen
                        ) {
                            PermissionChecker.openNotificationListenerSettings(context)
                        }
                    }

                    else -> {
                        Text(s.onboardingStep3Title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OppoTextPrimary)
                        Text(s.onboardingStep3Desc, fontSize = 11.5.sp, lineHeight = 15.5.sp, color = OppoTextSecondary)

                        val homeY = prefs.calibration.home.idleOffsetYDp
                        CompactSliderRow(
                            label = s.offsetY,
                            valueText = "${homeY.roundToInt()} dp",
                            value = homeY,
                            range = 0f..56f,
                            accent = ZoneStyle,
                            onChange = onUpdateOffsetY
                        )

                        LiquidGlassActionButton(
                            label = s.onboardingTryLiveBtn,
                            icon = Icons.Rounded.PlayArrow,
                            accent = ZoneStyle,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onTestIslandNow
                        )
                    }
                }

                // Bottom Navigation Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 0) {
                        TextButton(onClick = { step-- }) {
                            Text(s.onboardingBack, color = OppoTextSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    LiquidGlassActionButton(
                        label = if (step < 2) s.onboardingNext else s.onboardingFinish,
                        accent = stepAccent,
                        filled = true
                    ) {
                        if (step < 2) step++ else onComplete()
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPermCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    done: Boolean,
    doneLabel: String,
    openLabel: String,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val shape = RoundedCornerShape(15.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(liquidGlassTileFill(palette, if (done) ZoneEnergy else OppoEmerald, selected = done))
            .border(
                width = 0.9.dp,
                color = if (done) ZoneEnergy.copy(alpha = 0.50f) else OppoSurfaceVariant.copy(alpha = 0.8f),
                shape = shape
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiquidGlassIconBadge(
            icon = if (done) Icons.Rounded.Check else icon,
            tint = if (done) ZoneEnergy else OppoTextSecondary,
            size = 36.dp,
            iconSize = 18.dp,
            cornerRadius = 11.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
            Text(subtitle, fontSize = 10.5.sp, color = OppoTextSecondary, lineHeight = 14.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (done) ZoneEnergy.copy(alpha = 0.16f) else OppoEmerald)
                .border(
                    width = 0.75.dp,
                    color = if (done) ZoneEnergy.copy(alpha = 0.40f) else Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = if (done) doneLabel else openLabel,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (done) ZoneEnergy else OppoOnPrimary
            )
        }
    }
}
