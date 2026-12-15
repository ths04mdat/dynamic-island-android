package com.oppo.dynamicisland.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.ui.theme.LiquidGlassDialogSurface
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LiquidGlassSearchField
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.ZoneTime
import com.oppo.dynamicisland.ui.theme.liquidGlassTileFill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class QuickAppOption(
    val packageName: String,
    val label: String,
    val icon: Bitmap?
)

@Composable
fun QuickAppsPickerDialog(
    selectedPackages: List<String>,
    onTogglePackage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalIslandStrings.current
    val context = LocalContext.current
    val palette = LocalIslandZoneColors.current
    var query by remember { mutableStateOf("") }
    var apps by remember { mutableStateOf<List<QuickAppOption>>(emptyList()) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(mainIntent, 0)
                .mapNotNull { ri ->
                    val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    val bmp = try {
                        drawableToSmallBitmap(ri.loadIcon(pm), 72)
                    } catch (_: Exception) {
                        null
                    }
                    QuickAppOption(
                        packageName = pkg,
                        label = ri.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg,
                        icon = bmp
                    )
                }
                .distinctBy { it.packageName }
                .sortedWith(
                    compareByDescending<QuickAppOption> { selectedPackages.contains(it.packageName) }
                        .thenBy { it.label.lowercase() }
                )
        }
    }

    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassDialogSurface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .height(580.dp),
            zoneAccent = ZoneTime
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.Apps,
                            tint = ZoneTime,
                            size = 36.dp,
                            iconSize = 19.dp
                        )
                        Column {
                            Text(
                                text = s.quickAppsDialogTitle(selectedPackages.size),
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                            Text(
                                text = s.quickAppsDialogDesc,
                                fontSize = 11.sp,
                                color = OppoTextSecondary
                            )
                        }
                    }
                    TextButton(onClick = onDismiss) {
                        Text(s.done, color = ZoneTime, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LiquidGlassSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = s.quickAppsSearchHint,
                    accent = ZoneTime,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filtered, key = { it.packageName }) { app ->
                        val isSelected = selectedPackages.contains(app.packageName)
                        val canSelectMore = isSelected || selectedPackages.size < 8
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = canSelectMore) { onTogglePackage(app.packageName) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(liquidGlassTileFill(palette, ZoneTime, selected = isSelected))
                                    .border(0.75.dp, if (isSelected) ZoneTime.copy(alpha = 0.45f) else OppoSurfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon.asImageBitmap(),
                                        contentDescription = app.label,
                                        modifier = Modifier.size(30.dp)
                                    )
                                } else {
                                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = ZoneTime, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = if (canSelectMore) OppoTextPrimary else OppoTextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.packageName,
                                    color = OppoTextSecondary,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Checkbox(
                                checked = isSelected,
                                enabled = canSelectMore,
                                onCheckedChange = { onTogglePackage(app.packageName) },
                                colors = CheckboxDefaults.colors(checkedColor = ZoneTime, checkmarkColor = OppoOnPrimary)
                            )
                        }
                        HorizontalDivider(color = OppoSurfaceVariant.copy(alpha = 0.40f))
                    }
                }
            }
        }
    }
}

private fun drawableToSmallBitmap(drawable: Drawable, sizePx: Int): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
    }
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bmp
}
