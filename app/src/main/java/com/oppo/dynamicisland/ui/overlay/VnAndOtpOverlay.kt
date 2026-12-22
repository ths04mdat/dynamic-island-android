package com.oppo.dynamicisland.ui.overlay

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.OtpIslandItem
import com.oppo.dynamicisland.core.model.VnLiveActivityIslandItem
import com.oppo.dynamicisland.core.model.VnServiceKind
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.TactileSurfaceTokens

internal fun vnServiceIcon(kind: VnServiceKind): ImageVector = when (kind) {
    VnServiceKind.RIDE_HAILING -> Icons.Rounded.DirectionsCar
    VnServiceKind.FOOD_DELIVERY -> Icons.Rounded.DeliveryDining
    VnServiceKind.PARCEL_DELIVERY -> Icons.Rounded.LocalShipping
}

@Composable
internal fun CompactVnLiveActivityContent(
    item: VnLiveActivityIslandItem,
    cameraGapDp: Dp,
    hPad: Dp
) {
    val accent = Color(item.accentColor)
    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Icon(
                imageVector = vnServiceIcon(item.serviceKind),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.5.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = item.plateNumber.ifBlank { item.providerName },
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        right = {
            Text(
                text = item.etaText.ifBlank { item.badgeText },
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    )
}

@Composable
internal fun ExpandedVnLiveActivityContent(
    item: VnLiveActivityIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val accent = Color(item.accentColor)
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
                PastelIconBadge(
                    icon = vnServiceIcon(item.serviceKind),
                    accent = accent,
                    size = 40.dp,
                    iconSize = 20.dp,
                    cornerRadius = 14.dp
                )
                Spacer(modifier = Modifier.width(11.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = item.providerName,
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        if (item.plateNumber.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = item.plateNumber,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = item.headline,
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subline,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (item.etaText.isNotBlank()) {
                val etaTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, accent)
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(etaTokens.matteOverlayTileActive)
                        .border(0.85.dp, etaTokens.matteOverlayBorderActive, RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = item.etaText,
                        color = accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        maxLines = 1
                    )
                }
            }
        }

        ExpressivePillButton(
            label = s.openAppCd,
            accent = accent,
            icon = Icons.AutoMirrored.Rounded.OpenInNew,
            filled = false,
            modifier = Modifier.fillMaxWidth(),
            onClick = { coordinator.openVnLiveActivityApp(item.notificationKey, item.sourcePackage) }
        )
    }
}

@Composable
internal fun TransientOtpContent(
    item: OtpIslandItem,
    coordinator: IslandStateCoordinator,
    cameraGapDp: Dp,
    hPad: Dp
) {
    val s = LocalIslandStrings.current
    val accent = SuperVoocGreen
    CutoutSafeSplitRow(
        cameraGapDp = cameraGapDp,
        horizontalPadDp = hPad,
        left = {
            Icon(Icons.Rounded.Password, contentDescription = null, tint = accent, modifier = Modifier.size(14.5.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = item.senderLabel,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        right = {
            val otpTokens = TactileSurfaceTokens.resolve(LocalIslandZoneColors.current, accent)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(otpTokens.matteOverlayTileActive)
                    .border(0.85.dp, otpTokens.matteOverlayBorderActive, RoundedCornerShape(10.dp))
                    .clickable { coordinator.copyOtpCodeToClipboard(item.otpCode) }
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.5.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = accent, modifier = Modifier.size(11.dp))
                Text(
                    text = s.otpCopyBtn(item.otpCode),
                    color = accent,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                    maxLines = 1
                )
            }
        }
    )
}

@Composable
internal fun ExpandedOtpContent(
    item: OtpIslandItem,
    coordinator: IslandStateCoordinator,
    topClearance: Dp
) {
    val s = LocalIslandStrings.current
    val accent = SuperVoocGreen
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topClearance, start = ExpandedHorizontalPadding, end = ExpandedHorizontalPadding, bottom = ExpandedBottomPadding),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Password, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.senderLabel,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "OTP",
                color = accent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Text(
            text = item.otpCode,
            color = accent,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp,
            style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
        )

        ExpressivePillButton(
            label = s.otpCopyBtn(item.otpCode),
            accent = accent,
            icon = Icons.Rounded.ContentCopy,
            filled = true,
            modifier = Modifier.fillMaxWidth(),
            onClick = { coordinator.copyOtpCodeToClipboard(item.otpCode) }
        )
    }
}
