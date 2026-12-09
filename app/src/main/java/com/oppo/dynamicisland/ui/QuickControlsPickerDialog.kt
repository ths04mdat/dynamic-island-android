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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.DefaultQuickControlSlots
import com.oppo.dynamicisland.core.model.QuickControlAction
import com.oppo.dynamicisland.ui.theme.OppoBg
import com.oppo.dynamicisland.ui.theme.OppoEmerald
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurface
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.ZoneBright
import com.oppo.dynamicisland.ui.theme.ZoneEnergy
import com.oppo.dynamicisland.ui.theme.ZoneStyle
import com.oppo.dynamicisland.ui.theme.ZoneSystem
import com.oppo.dynamicisland.ui.theme.ZoneTime

@Composable
fun QuickControlsPickerDialog(
    selectedSlots: List<QuickControlAction>,
    isAccessibilityActive: Boolean,
    onSaveSlots: (List<QuickControlAction>) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalIslandStrings.current
    var draft by remember(selectedSlots) { mutableStateOf(selectedSlots.distinct().take(4)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .height(540.dp),
            shape = RoundedCornerShape(22.dp),
            color = OppoSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.quickControlsDialogTitle(draft.size),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OppoTextPrimary
                        )
                        Text(
                            text = s.quickControlsDialogDesc,
                            fontSize = 11.sp,
                            color = OppoTextSecondary
                        )
                    }
                    TextButton(onClick = { draft = DefaultQuickControlSlots }) {
                        Text(s.defaultBtn, color = OppoTextSecondary, fontSize = 12.sp)
                    }
                    TextButton(
                        enabled = draft.size == 4,
                        onClick = {
                            onSaveSlots(draft)
                            onDismiss()
                        }
                    ) {
                        Text(
                            text = s.done,
                            color = if (draft.size == 4) OppoEmerald else OppoTextSecondary.copy(alpha = 0.45f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(QuickControlAction.entries) { action ->
                        val slotIdx = draft.indexOf(action)
                        val selected = slotIdx >= 0
                        val (icon, label, desc, tint) = quickControlMeta(action)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    draft = when {
                                        selected -> draft - action
                                        draft.size < 4 -> draft + action
                                        else -> draft
                                    }
                                }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = OppoTextPrimary
                                    )
                                    if (action.requiresAccessibility) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isAccessibilityActive) ZoneEnergy.copy(alpha = 0.15f) else OppoBg)
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = s.quickControlFullModeTag,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isAccessibilityActive) ZoneEnergy else OppoTextSecondary
                                            )
                                        }
                                    }
                                }
                                Text(desc, fontSize = 10.5.sp, color = OppoTextSecondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) OppoEmerald else OppoBg)
                                    .border(1.dp, if (selected) OppoEmerald else OppoSurfaceVariant, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Text(
                                        text = "${slotIdx + 1}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OppoOnPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.Transparent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = OppoSurfaceVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

private data class QuickControlMeta(
    val icon: ImageVector,
    val label: String,
    val desc: String,
    val tint: Color
)

@Composable
private fun quickControlMeta(action: QuickControlAction): QuickControlMeta {
    val s = LocalIslandStrings.current
    return when (action) {
        QuickControlAction.TORCH -> QuickControlMeta(Icons.Rounded.FlashlightOn, s.torchOff, s.quickControlTorchDesc, ZoneBright)
        QuickControlAction.POMODORO -> QuickControlMeta(Icons.Rounded.SelfImprovement, s.pomodoroShort, s.quickControlPomodoroDesc, ZoneTime)
        QuickControlAction.TIMER_5M -> QuickControlMeta(Icons.Rounded.HourglassTop, s.timer5mShort, s.quickControlTimer5mDesc, ZoneTime)
        QuickControlAction.CALCULATOR -> QuickControlMeta(Icons.Rounded.Calculate, s.calculatorShort, s.quickControlCalcDesc, ZoneSystem)
        QuickControlAction.ALARM -> QuickControlMeta(Icons.Rounded.Alarm, s.alarmShort, s.quickControlAlarmDesc, ZoneBright)
        QuickControlAction.BANKING_PAUSE -> QuickControlMeta(Icons.Rounded.PauseCircleOutline, s.bankingPauseShort, s.quickControlBankDesc, ZoneEnergy)
        QuickControlAction.SLEEP_TIMER -> QuickControlMeta(Icons.Rounded.Bedtime, s.sleepTileShort, s.quickControlSleepDesc, ZoneStyle)
        QuickControlAction.SCREENSHOT -> QuickControlMeta(Icons.Rounded.Screenshot, s.screenshot, s.quickControlShotDesc, ZoneSystem)
        QuickControlAction.LOCK_SCREEN -> QuickControlMeta(Icons.Rounded.Lock, s.lockScreenBtn, s.quickControlLockDesc, ZoneSystem)
    }
}
