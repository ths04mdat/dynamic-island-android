package com.oppo.dynamicisland.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oppo.dynamicisland.ui.icons.ChalkIcons

private data class DustSpeck(val fx: Float, val fy: Float, val rDp: Float)

// Precomputed deterministic chalk dust specks (zero per-frame allocations, strictly <= 4.5% alpha)
private val ChalkDustSpecks = listOf(
    DustSpeck(0.08f, 0.14f, 0.75f), DustSpeck(0.19f, 0.28f, 0.60f), DustSpeck(0.31f, 0.11f, 0.85f),
    DustSpeck(0.46f, 0.22f, 0.65f), DustSpeck(0.62f, 0.15f, 0.80f), DustSpeck(0.78f, 0.26f, 0.55f),
    DustSpeck(0.91f, 0.18f, 0.70f), DustSpeck(0.12f, 0.52f, 0.65f), DustSpeck(0.27f, 0.64f, 0.80f),
    DustSpeck(0.41f, 0.48f, 0.55f), DustSpeck(0.56f, 0.59f, 0.75f), DustSpeck(0.73f, 0.46f, 0.65f),
    DustSpeck(0.86f, 0.61f, 0.80f), DustSpeck(0.06f, 0.84f, 0.70f), DustSpeck(0.22f, 0.89f, 0.60f),
    DustSpeck(0.38f, 0.79f, 0.75f), DustSpeck(0.52f, 0.91f, 0.65f), DustSpeck(0.69f, 0.83f, 0.85f),
    DustSpeck(0.84f, 0.88f, 0.60f), DustSpeck(0.94f, 0.74f, 0.70f)
)

/**
 * Hand-drawn dashed chalk border + optional subtle inner double-chalk seam (cached PathEffect).
 */
fun Modifier.chalkDashedBorder(
    color: Color,
    cornerRadius: Dp,
    strokeWidth: Dp = TactileSurfaceTokens.CHALK_STROKE_DP.dp,
    dashOn: Dp = TactileSurfaceTokens.CHALK_DASH_ON_DP.dp,
    dashOff: Dp = TactileSurfaceTokens.CHALK_DASH_OFF_DP.dp,
    innerSeamColor: Color? = null
): Modifier = composed {
    val density = LocalDensity.current
    val outerStroke = remember(density, strokeWidth, dashOn, dashOff) {
        with(density) {
            val widthPx = strokeWidth.toPx()
            val intervals = TactileSurfaceTokens.computeRoundCapDashIntervals(
                visualDashOnPx = dashOn.toPx(),
                visualDashOffPx = dashOff.toPx(),
                strokeWidthPx = widthPx
            )
            Stroke(
                width = widthPx,
                cap = StrokeCap.Round,
                pathEffect = intervals?.let { PathEffect.dashPathEffect(it, 0f) }
            )
        }
    }
    val innerStroke = remember(density, dashOn, dashOff) {
        with(density) {
            val innerWidthPx = 0.85.dp.toPx()
            val intervals = TactileSurfaceTokens.computeRoundCapDashIntervals(
                visualDashOnPx = dashOn.toPx() * 0.85f,
                visualDashOffPx = dashOff.toPx() * 1.15f,
                strokeWidthPx = innerWidthPx
            )
            Stroke(
                width = innerWidthPx,
                cap = StrokeCap.Round,
                pathEffect = intervals?.let { PathEffect.dashPathEffect(it, 2.5.dp.toPx()) }
            )
        }
    }
    this.drawWithContent {
        drawContent()
        val half = outerStroke.width / 2f
        val maxR = minOf(size.width, size.height) / 2f
        val r = (cornerRadius.toPx().coerceAtMost(maxR) - half).coerceAtLeast(0f)
        drawRoundRect(
            color = color,
            topLeft = Offset(half, half),
            size = Size((size.width - outerStroke.width).coerceAtLeast(0f), (size.height - outerStroke.width).coerceAtLeast(0f)),
            cornerRadius = CornerRadius(r, r),
            style = outerStroke
        )
        if (innerSeamColor != null && innerSeamColor.alpha > 0f) {
            val inset = 3.5.dp.toPx()
            val ir = (cornerRadius.toPx().coerceAtMost(maxR) - inset).coerceAtLeast(0f)
            drawRoundRect(
                color = innerSeamColor,
                topLeft = Offset(inset, inset),
                size = Size((size.width - inset * 2f).coerceAtLeast(0f), (size.height - inset * 2f).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(ir, ir),
                style = innerStroke
            )
        }
    }
}

/**
 * Deterministic ultra-subtle chalk dust speckle (strictly clamped <= 4.5% alpha).
 * Applied ONLY to Bento card shells, dialogs, and expanded Island shell — never over small text blocks.
 */
fun Modifier.chalkDustOverlay(
    alpha: Float = 0.04f,
    tint: Color = Color(0xFFF2EFE9)
): Modifier {
    val clamped = alpha.coerceIn(0f, TactileSurfaceTokens.MAX_CHALK_DUST_ALPHA)
    if (clamped <= 0.001f) return this
    val dustColor = tint.copy(alpha = clamped)
    return this.drawBehind {
        for (s in ChalkDustSpecks) {
            drawCircle(
                color = dustColor,
                radius = s.rDp.dp.toPx(),
                center = Offset(size.width * s.fx, size.height * s.fy)
            )
        }
    }
}

/**
 * Lightweight 120Hz tactile "mochi" press feedback modifier (0 idle loops, 0% battery overhead).
 * Smoothly squishes to [pressedScale] while touched and springs back on release.
 */
fun Modifier.tactilePressClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "tactilePressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}

/**
 * Flat 100% opaque Soft Pastel Bento canvas backdrop.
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
 * Modular Soft Pastel Bento Card container (v5.2.0):
 * 28dp plush squircle, warm pastel tonal nesting, borderless in Dark mode (whisper-soft seam in Light/focused).
 */
@Composable
fun TactileBentoCard(
    modifier: Modifier = Modifier,
    zoneAccent: Color = LocalIslandZoneColors.current.z1System,
    cornerRadius: Dp = TactileSurfaceTokens.CARD_CORNER_DP.dp,
    elevated: Boolean = false,
    focused: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette, zoneAccent) { TactileSurfaceTokens.resolve(palette, zoneAccent) }
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val fill = if (elevated) tokens.cardElevated else tokens.cardSurface
    val borderColor = if (focused) tokens.chalkBorderActive else tokens.chalkBorder

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .chalkDustOverlay(alpha = tokens.chalkDustAlpha, tint = palette.textPrimary)
            .chalkDashedBorder(
                color = borderColor,
                cornerRadius = cornerRadius,
                innerSeamColor = if (elevated || focused) tokens.chalkInnerSeam else null
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Soft Pastel Bento Modal Dialog Container (28dp plush radius, opaque warm surface, gentle tonal rim).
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
            .chalkDashedBorder(
                color = tokens.chalkBorderActive,
                cornerRadius = cornerRadius,
                innerSeamColor = tokens.chalkInnerSeam
            ),
        shape = shape,
        color = tokens.dialogSurface,
        shadowElevation = if (palette.isDark) 6.dp else 10.dp
    ) {
        Box(
            modifier = Modifier
                .background(tokens.dialogSurface)
                .chalkDustOverlay(alpha = tokens.chalkDustAlpha, tint = palette.textPrimary)
        ) {
            content()
        }
    }
}

/**
 * Soft circular borderless tonal icon badge (Material 3 Expressive pastel pebble).
 */
@Composable
fun TactileIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    @Suppress("UNUSED_PARAMETER") cornerRadius: Dp = TactileSurfaceTokens.PILL_CORNER_DP.dp,
    contentDescription: String? = null
) {
    val palette = LocalIslandZoneColors.current
    val tokens = remember(palette, tint) { TactileSurfaceTokens.resolve(palette, tint) }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(tokens.iconBadgeBg)
            .chalkDashedBorder(
                color = tint.copy(alpha = 0.42f),
                cornerRadius = 999.dp,
                strokeWidth = 1.05.dp,
                dashOn = 2.4.dp,
                dashOff = 2.6.dp
            ),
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
 * Compact borderless Full-Pill semantic status badge with optional 6dp pastel LED dot.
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

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(tokens.zoneBadgeBg)
            .chalkDashedBorder(color = tint.copy(alpha = 0.45f), cornerRadius = 999.dp, strokeWidth = 1.dp, dashOn = 2.4.dp, dashOff = 2.6.dp)
            .padding(horizontal = 9.dp, vertical = 3.5.dp),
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
            style = if (tabular) tabularTextStyle() else TextStyle(fontFamily = LocalIslandFontFamily.current),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Soft Pastel Full-Pill tactile action button (>=44dp hit target, borderless tonal fill, spring press squish).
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

    val bgColor = when {
        !enabled -> blendColor(palette.surface, palette.surfaceVariant, 0.48f)
        filled -> effectiveAccent
        danger -> blendColor(palette.surface, effectiveAccent, if (palette.isDark) 0.18f else 0.13f)
        else -> tokens.tileSurface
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
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (!filled) {
                    Modifier.chalkDashedBorder(
                        color = if (enabled) effectiveAccent.copy(alpha = 0.50f) else tokens.chalkDivider,
                        cornerRadius = 999.dp,
                        strokeWidth = 1.15.dp,
                        dashOn = 2.8.dp,
                        dashOff = 3.0.dp
                    )
                } else {
                    Modifier
                }
            )
            .tactilePressClickable(enabled = enabled, pressedScale = 0.96f, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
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
 * Soft Pill search field for App Pickers & Weather City dialog (borderless until focused).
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
                imageVector = ChalkIcons.Search,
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
                        imageVector = ChalkIcons.Close,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(22.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = tokens.tileSurface,
            unfocusedContainerColor = tokens.tileSurface,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            cursorColor = accent
        ),
        modifier = modifier
    )
}
