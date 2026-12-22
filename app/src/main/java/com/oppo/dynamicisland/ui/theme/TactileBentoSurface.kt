package com.oppo.dynamicisland.ui.theme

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Flat 100% opaque Tactile Bento canvas backdrop.
 * Zero radial gradients and zero animation loops -> zero GPU overdraw at 120Hz.
 */
@Composable
fun TactileBentoCanvas(
    modifier: Modifier = Modifier
) {
    val palette = LocalIslandZoneColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
    )
}

/**
 * Modular Tactile Bento Card container with 100% opaque tonal surface elevation
 * and crisp solid hairline border (zero frosted translucency, zero radial lens glow).
 */
@Composable
fun TactileBentoCard(
    modifier: Modifier = Modifier,
    zoneAccent: Color = LocalIslandZoneColors.current.z1System,
    cornerRadius: Dp = TactileSurfaceTokens.CARD_CORNER_DP.dp,
    elevated: Boolean = false,
    focused: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette, zoneAccent) { TactileSurfaceTokens.resolve(palette, zoneAccent) }
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val fill = if (elevated) tokens.cardElevated else tokens.cardSurface
    val borderColor = if (focused) tokens.focusBorder else tokens.hairlineBorder
    val borderWidth = when {
        focused -> 1.1.dp
        palette.isDark -> 0.75.dp
        else -> 1.dp
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Tactile Bento Modal Dialog Container with 100% opaque elevated surface and crisp solid rim.
 */
@Composable
fun TactileBentoDialogSurface(
    modifier: Modifier = Modifier,
    zoneAccent: Color = LocalIslandZoneColors.current.z1System,
    cornerRadius: Dp = TactileSurfaceTokens.DIALOG_CORNER_DP.dp,
    content: @Composable () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette, zoneAccent) { TactileSurfaceTokens.resolve(palette, zoneAccent) }
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, color = tokens.focusBorder, shape = shape),
        shape = shape,
        color = tokens.dialogSurface,
        shadowElevation = if (palette.isDark) 6.dp else 10.dp
    ) {
        Box(modifier = Modifier.background(tokens.dialogSurface)) {
            content()
        }
    }
}

/**
 * Squircle opaque tonal icon container (100% opaque surface blended from semantic zone color).
 */
@Composable
fun TactileIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 12.dp,
    contentDescription: String? = null
) {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette, tint) { TactileSurfaceTokens.resolve(palette, tint) }
    val shape = RoundedCornerShape(cornerRadius)
    val borderColor = blendColor(tokens.iconBadgeBg, tint, if (palette.isDark) 0.24f else 0.18f)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tokens.iconBadgeBg)
            .border(width = 0.75.dp, color = borderColor, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Compact opaque semantic status pill with optional 6dp status LED dot.
 */
@Composable
fun TactileZoneBadge(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = false,
    tabular: Boolean = false
) {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette, tint) { TactileSurfaceTokens.resolve(palette, tint) }
    val shape = RoundedCornerShape(9.dp)
    val borderColor = blendColor(tokens.zoneBadgeBg, tint, if (palette.isDark) 0.30f else 0.24f)

    Row(
        modifier = modifier
            .clip(shape)
            .background(tokens.zoneBadgeBg)
            .border(0.75.dp, borderColor, shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tint)
            )
        }
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            style = if (tabular) TextStyle(fontFeatureSettings = TABULAR_NUMS) else TextStyle.Default,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Tactile Bento solid action button with >=44dp hit target and crisp contrast.
 */
@Composable
fun TactileActionButton(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Color = LocalIslandZoneColors.current.z1System,
    filled: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val effectiveAccent = if (danger) palette.z9Danger else accent
    val tokens = remember(palette, effectiveAccent) { TactileSurfaceTokens.resolve(palette, effectiveAccent) }
    val shape = RoundedCornerShape(14.dp)

    val bgColor = when {
        !enabled -> blendColor(palette.surface, palette.surfaceVariant, 0.50f)
        filled -> effectiveAccent
        danger -> blendColor(palette.surface, effectiveAccent, if (palette.isDark) 0.18f else 0.12f)
        else -> tokens.tileSurface
    }
    val borderColor = when {
        !enabled -> tokens.hairlineBorder
        filled -> effectiveAccent
        danger -> blendColor(bgColor, effectiveAccent, 0.42f)
        else -> blendColor(tokens.hairlineBorder, effectiveAccent, 0.24f)
    }
    val contentColor = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.55f)
        filled -> palette.onPrimary
        danger -> effectiveAccent
        else -> palette.textPrimary
    }
    val iconColor = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.55f)
        filled -> palette.onPrimary
        else -> effectiveAccent
    }

    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(bgColor)
            .border(width = if (filled) 0.dp else 0.85.dp, color = borderColor, shape = shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (filled || danger) FontWeight.Bold else FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Reusable opaque Tactile Bento search field for App Pickers & Weather City dialog.
 */
@Composable
fun TactileSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    accent: Color = LocalIslandZoneColors.current.z1System
) {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette, accent) { TactileSurfaceTokens.resolve(palette, accent) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 12.5.sp,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = tokens.hairlineBorder,
            focusedContainerColor = tokens.tileSurface,
            unfocusedContainerColor = tokens.tileSurface,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            cursorColor = accent
        ),
        modifier = modifier
    )
}
