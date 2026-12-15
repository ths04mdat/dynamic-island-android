package com.oppo.dynamicisland.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AppBlocking
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.oppo.dynamicisland.ui.theme.OppoBg
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.ZoneBright
import com.oppo.dynamicisland.ui.theme.ZoneComms
import com.oppo.dynamicisland.ui.theme.ZoneDanger
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledAppEntry(
    val packageName: String,
    val label: String
)

@Composable
fun AppBlacklistDialog(
    hiddenInAppPackages: Set<String>,
    mutedNotificationPackages: Set<String>,
    sensitiveNotificationPackages: Set<String>,
    onToggleHideInApp: (String) -> Unit,
    onToggleMuteNotif: (String) -> Unit,
    onToggleSensitiveNotif: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalIslandStrings.current
    val context = LocalContext.current
    val palette = LocalIslandZoneColors.current
    var query by remember { mutableStateOf("") }
    var apps by remember { mutableStateOf<List<InstalledAppEntry>>(emptyList()) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(mainIntent, 0)
                .mapNotNull { ri ->
                    val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    InstalledAppEntry(
                        packageName = pkg,
                        label = ri.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                    )
                }
                .distinctBy { it.packageName }
                .sortedWith(
                    compareByDescending<InstalledAppEntry> {
                        hiddenInAppPackages.contains(it.packageName) ||
                            mutedNotificationPackages.contains(it.packageName) ||
                            sensitiveNotificationPackages.contains(it.packageName)
                    }.thenBy { it.label.lowercase() }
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
                .fillMaxWidth(0.95f)
                .height(600.dp),
            zoneAccent = ZoneDanger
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
                            icon = Icons.Rounded.AppBlocking,
                            tint = ZoneDanger,
                            size = 36.dp,
                            iconSize = 19.dp
                        )
                        Column {
                            Text(
                                text = s.appRulesDialogTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                            Text(
                                text = s.appRulesDialogDesc,
                                fontSize = 11.sp,
                                color = OppoTextSecondary
                            )
                        }
                    }
                    TextButton(onClick = onDismiss) {
                        Text(s.close, color = ZoneDanger, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LiquidGlassSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = s.searchAppsHint,
                    accent = ZoneDanger,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(11.dp))
                        .background(OppoBg.copy(alpha = if (palette.isDark) 0.55f else 0.72f))
                        .border(0.75.dp, OppoSurfaceVariant.copy(alpha = 0.7f), RoundedCornerShape(11.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.colApp, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OppoTextSecondary, modifier = Modifier.weight(1f))
                    Text(s.colHide, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ZoneSystem, textAlign = TextAlign.Center, modifier = Modifier.width(48.dp))
                    Text(s.colMute, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ZoneComms, textAlign = TextAlign.Center, modifier = Modifier.width(48.dp))
                    Text(s.colSensitive, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ZoneBright, textAlign = TextAlign.Center, modifier = Modifier.width(48.dp))
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filtered, key = { it.packageName }) { app ->
                        val isHidden = hiddenInAppPackages.contains(app.packageName)
                        val isMuted = mutedNotificationPackages.contains(app.packageName)
                        val isSensitive = sensitiveNotificationPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = OppoTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isHidden || isMuted || isSensitive) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.packageName,
                                    color = OppoTextSecondary,
                                    fontSize = 9.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Checkbox(
                                checked = isHidden,
                                onCheckedChange = { onToggleHideInApp(app.packageName) },
                                colors = CheckboxDefaults.colors(checkedColor = ZoneSystem, checkmarkColor = OppoOnPrimary),
                                modifier = Modifier.width(48.dp)
                            )
                            Checkbox(
                                checked = isMuted,
                                onCheckedChange = { onToggleMuteNotif(app.packageName) },
                                colors = CheckboxDefaults.colors(checkedColor = ZoneComms, checkmarkColor = OppoOnPrimary),
                                modifier = Modifier.width(48.dp)
                            )
                            Checkbox(
                                checked = isSensitive,
                                onCheckedChange = { onToggleSensitiveNotif(app.packageName) },
                                colors = CheckboxDefaults.colors(checkedColor = ZoneBright, checkmarkColor = OppoOnPrimary),
                                modifier = Modifier.width(48.dp)
                            )
                        }
                        HorizontalDivider(color = OppoSurfaceVariant.copy(alpha = 0.40f))
                    }
                }
            }
        }
    }
}
