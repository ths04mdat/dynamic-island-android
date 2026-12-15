package com.oppo.dynamicisland.ui

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oppo.dynamicisland.core.i18n.LocalIslandStrings
import com.oppo.dynamicisland.core.model.IslandAlarm
import com.oppo.dynamicisland.providers.alarm.IslandAlarmScheduler
import com.oppo.dynamicisland.providers.alarm.SystemAlarmBridge
import com.oppo.dynamicisland.ui.theme.OppoBg
import com.oppo.dynamicisland.ui.theme.OppoDanger
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurface
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.ZoneWeather

private val AlarmTimePresets = listOf(
    (5 to 30) to "05:30",
    (6 to 0) to "06:00",
    (6 to 30) to "06:30",
    (7 to 0) to "07:00"
)

private const val MASK_WEEKDAYS = 0b0011111
private const val MASK_EVERYDAY = 0b1111111

@Composable
fun AlarmManagerDialog(
    alarms: List<IslandAlarm>,
    defaultSaveToSystemClock: Boolean = true,
    onChangeSaveToSystemClock: (Boolean) -> Unit = {},
    onSystemAlarmChanged: () -> Unit = {},
    onSaveAlarm: (IslandAlarm) -> Unit,
    onToggleAlarm: (Long, Boolean) -> Unit,
    onDeleteAlarm: (Long) -> Unit,
    onTestRinging: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalIslandStrings.current
    val context = LocalContext.current
    val accent = ZoneWeather

    var isEditing by remember { mutableStateOf(alarms.isEmpty() || defaultSaveToSystemClock) }
    var saveToSystemClock by remember(defaultSaveToSystemClock) { mutableStateOf(defaultSaveToSystemClock) }
    var editingId by remember { mutableLongStateOf(0L) }
    var label by remember { mutableStateOf("") }
    var hour by remember { mutableIntStateOf(6) }
    var minute by remember { mutableIntStateOf(30) }
    var repeatDaysMask by remember { mutableIntStateOf(0) }
    var ringtoneUri by remember { mutableStateOf("") }
    var ringtoneTitle by remember { mutableStateOf("") }
    var vibrate by remember { mutableStateOf(true) }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val data = res.data ?: return@rememberLauncherForActivityResult
        val picked: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
        if (picked == null) {
            ringtoneUri = ""
            ringtoneTitle = ""
        } else {
            ringtoneUri = picked.toString()
            ringtoneTitle = try {
                RingtoneManager.getRingtone(context, picked)?.getTitle(context).orEmpty()
            } catch (_: Exception) {
                ""
            }
        }
    }

    fun startNewAlarmForm() {
        editingId = 0L
        label = ""
        hour = 6
        minute = 30
        repeatDaysMask = 0
        ringtoneUri = ""
        ringtoneTitle = ""
        vibrate = true
        isEditing = true
    }

    fun startEditAlarmForm(a: IslandAlarm) {
        editingId = a.id
        label = a.label
        hour = a.hour
        minute = a.minute
        repeatDaysMask = a.repeatDaysMask
        ringtoneUri = a.ringtoneUri
        ringtoneTitle = a.ringtoneTitle
        vibrate = a.vibrate
        isEditing = true
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp),
            shape = RoundedCornerShape(24.dp),
            color = OppoSurface
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = s.alarmManagerTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                            Text(
                                text = s.alarmManagerSub,
                                fontSize = 11.sp,
                                color = OppoTextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = s.close, tint = OppoTextSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                // Quick top bar: Add New Alarm + Test Ringing Effect on Island
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { startNewAlarmForm() },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = OppoOnPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.alarmAddBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onTestRinging()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(s.alarmTestRingBtn, color = OppoTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }

                // 1-Tap shortcut to Native System Clock app (Single Source of Truth for OPPO/Google Clock alarms)
                OutlinedButton(
                    onClick = {
                        if (!SystemAlarmBridge.openSystemClockAlarms(context)) {
                            Toast.makeText(context, s.toastSystemAlarmFail, Toast.LENGTH_SHORT).show()
                        } else {
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.alarmOpenNativeClockBtn, color = OppoTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }

                if (isEditing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(OppoBg.copy(alpha = 0.72f))
                            .border(0.9.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Dual-Engine Target Switch (only when creating a new alarm)
                        if (editingId == 0L) {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(OppoSurface)
                                        .border(0.7.dp, OppoSurfaceVariant, RoundedCornerShape(11.dp))
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(
                                        true to s.alarmTargetSystem,
                                        false to s.alarmTargetIsland
                                    ).forEach { (isSystem, titleText) ->
                                        val selected = saveToSystemClock == isSystem
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selected) accent else Color.Transparent)
                                                .clickable {
                                                    saveToSystemClock = isSystem
                                                    onChangeSaveToSystemClock(isSystem)
                                                }
                                                .padding(vertical = 6.dp, horizontal = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = titleText,
                                                color = if (selected) OppoOnPrimary else OppoTextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (saveToSystemClock) s.alarmTargetSystemHint else s.alarmTargetIslandHint,
                                    color = OppoTextSecondary,
                                    fontSize = 10.sp,
                                    lineHeight = 13.5.sp
                                )
                            }
                        }
                        // Big clickable 24h Time Picker + 4 quick morning presets
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(accent.copy(alpha = 0.14f))
                                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .clickable {
                                    TimePickerDialog(
                                        context,
                                        { _, h, m ->
                                            hour = h
                                            minute = m
                                        },
                                        hour,
                                        minute,
                                        true
                                    ).show()
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = IslandAlarmScheduler.formatAlarmClock(hour, minute),
                                color = accent,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AlarmTimePresets.forEach { (hm, txt) ->
                                val sel = hour == hm.first && minute == hm.second
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (sel) accent else OppoSurface)
                                        .border(0.7.dp, if (sel) accent else OppoSurfaceVariant, RoundedCornerShape(9.dp))
                                        .clickable {
                                            hour = hm.first
                                            minute = hm.second
                                        }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = txt,
                                        color = if (sel) OppoOnPrimary else OppoTextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
                                    )
                                }
                            }
                        }

                        // Optional Alarm Name
                        OutlinedTextField(
                            value = label,
                            onValueChange = { if (it.length <= 60) label = it },
                            label = { Text(s.alarmLabelField, fontSize = 12.sp) },
                            placeholder = { Text(s.alarmLabelHint, fontSize = 12.sp, color = OppoTextSecondary.copy(alpha = 0.6f)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                focusedLabelColor = accent,
                                unfocusedBorderColor = OppoSurfaceVariant,
                                focusedTextColor = OppoTextPrimary,
                                unfocusedTextColor = OppoTextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Repeat Mode Presets + 7-Day Selector (Mon..Sun)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = OppoTextSecondary, modifier = Modifier.size(14.dp))
                                Text(s.calendarFieldRepeatLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                                Spacer(modifier = Modifier.weight(1f))
                                listOf(
                                    0 to s.alarmRepeatOnce,
                                    MASK_WEEKDAYS to s.alarmRepeatWeekdays,
                                    MASK_EVERYDAY to s.alarmRepeatEveryday
                                ).forEach { (presetMask, presetLabel) ->
                                    val sel = repeatDaysMask == presetMask
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (sel) accent else OppoSurface)
                                            .border(0.7.dp, if (sel) accent else OppoSurfaceVariant, RoundedCornerShape(8.dp))
                                            .clickable { repeatDaysMask = presetMask }
                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = presetLabel,
                                            color = if (sel) OppoOnPrimary else OppoTextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                s.alarmWeekdayShorts.take(7).forEachIndexed { bitIdx, dayShort ->
                                    val bit = 1 shl bitIdx
                                    val sel = (repeatDaysMask and bit) != 0
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (sel) accent else OppoSurface)
                                            .border(0.8.dp, if (sel) accent else OppoSurfaceVariant, CircleShape)
                                            .clickable { repeatDaysMask = repeatDaysMask xor bit },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayShort,
                                            color = if (sel) OppoOnPrimary else OppoTextPrimary,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Ringtone Picker Row (native Android Alarm Ringtone Picker!)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(OppoSurface)
                                .border(0.7.dp, OppoSurfaceVariant, RoundedCornerShape(12.dp))
                                .clickable {
                                    val existingUri = ringtoneUri.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
                                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, s.alarmRingtoneLabel)
                                    }
                                    try {
                                        ringtonePickerLauncher.launch(intent)
                                    } catch (_: Exception) {
                                    }
                                }
                                .padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.alarmRingtoneLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                                Text(
                                    text = ringtoneTitle.ifBlank { s.alarmRingtoneDefault },
                                    fontSize = 10.5.sp,
                                    color = OppoTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(s.alarmChooseRingtone, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Vibrate Switch Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(OppoSurface)
                                .border(0.7.dp, OppoSurfaceVariant, RoundedCornerShape(12.dp))
                                .clickable { vibrate = !vibrate }
                                .padding(horizontal = 11.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Vibration, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(s.alarmVibrateLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = OppoTextPrimary)
                            }
                            Switch(
                                checked = vibrate,
                                onCheckedChange = { vibrate = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OppoOnPrimary,
                                    checkedTrackColor = accent
                                )
                            )
                        }

                        // Form Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (editingId != 0L) {
                                TextButton(
                                    onClick = {
                                        onDeleteAlarm(editingId)
                                        isEditing = false
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = OppoDanger, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(s.calendarDeleteBtn, color = OppoDanger, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (alarms.isNotEmpty()) {
                                TextButton(onClick = { isEditing = false }) {
                                    Text(s.cancel, color = OppoTextSecondary, fontSize = 12.sp)
                                }
                            }
                            Button(
                                onClick = {
                                    if (editingId == 0L && saveToSystemClock) {
                                        val ok = SystemAlarmBridge.createSystemAlarm(
                                            context = context,
                                            hour = hour,
                                            minute = minute,
                                            label = label.trim(),
                                            repeatDaysMask = repeatDaysMask,
                                            vibrate = vibrate,
                                            ringtoneUri = ringtoneUri,
                                            skipUi = true
                                        )
                                        if (ok) {
                                            val timeStr = IslandAlarmScheduler.formatAlarmClock(hour, minute)
                                            onSystemAlarmChanged()
                                            Toast.makeText(context, s.toastSystemAlarmSent(timeStr), Toast.LENGTH_SHORT).show()
                                            onDismiss()
                                        } else {
                                            Toast.makeText(context, s.toastSystemAlarmFail, Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        val finalId = if (editingId != 0L) editingId else System.currentTimeMillis()
                                        onSaveAlarm(
                                            IslandAlarm(
                                                id = finalId,
                                                label = label.trim(),
                                                hour = hour,
                                                minute = minute,
                                                repeatDaysMask = repeatDaysMask,
                                                ringtoneUri = ringtoneUri,
                                                ringtoneTitle = ringtoneTitle,
                                                vibrate = vibrate,
                                                enabled = true
                                            )
                                        )
                                        isEditing = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = OppoOnPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(s.alarmSaveBtn, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Saved Alarms List
                if (alarms.isNotEmpty()) {
                    HorizontalDivider(color = OppoSurfaceVariant.copy(alpha = 0.7f))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        alarms.forEach { alarm ->
                            val repeatSummary = formatRepeatSummary(alarm.repeatDaysMask, s)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OppoBg.copy(alpha = 0.65f))
                                    .border(
                                        width = if (alarm.enabled) 0.9.dp else 0.6.dp,
                                        color = if (alarm.enabled) accent.copy(alpha = 0.45f) else OppoSurfaceVariant,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { startEditAlarmForm(alarm) }
                                    .padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                        Text(
                                            text = IslandAlarmScheduler.formatAlarmClock(alarm.hour, alarm.minute),
                                            color = if (alarm.enabled) OppoTextPrimary else OppoTextSecondary,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
                                        )
                                        if (alarm.label.isNotBlank()) {
                                            Text(
                                                text = alarm.label,
                                                color = if (alarm.enabled) accent else OppoTextSecondary,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(bottom = 2.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = repeatSummary,
                                            color = OppoTextSecondary,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (alarm.vibrate) {
                                            Icon(Icons.Rounded.Vibration, contentDescription = null, tint = OppoTextSecondary, modifier = Modifier.size(11.dp))
                                        }
                                        if (alarm.ringtoneTitle.isNotBlank()) {
                                            Text(
                                                text = "• ${alarm.ringtoneTitle}",
                                                color = OppoTextSecondary.copy(alpha = 0.8f),
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Switch(
                                    checked = alarm.enabled,
                                    onCheckedChange = { onToggleAlarm(alarm.id, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = OppoOnPrimary,
                                        checkedTrackColor = accent
                                    )
                                )
                                IconButton(
                                    onClick = { onDeleteAlarm(alarm.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = s.calendarDeleteBtn, tint = OppoTextSecondary, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatRepeatSummary(mask: Int, s: com.oppo.dynamicisland.core.i18n.IslandStrings): String {
    val clean = mask and 0x7F
    if (clean == 0) return s.alarmRepeatOnce
    if (clean == MASK_EVERYDAY) return s.alarmRepeatEveryday
    if (clean == MASK_WEEKDAYS) return s.alarmRepeatWeekdays
    return buildList {
        s.alarmWeekdayShorts.take(7).forEachIndexed { idx, name ->
            if ((clean and (1 shl idx)) != 0) add(name)
        }
    }.joinToString(", ")
}
