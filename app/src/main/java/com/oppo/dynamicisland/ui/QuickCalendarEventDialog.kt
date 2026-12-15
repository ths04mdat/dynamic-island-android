package com.oppo.dynamicisland.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.toArgb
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
import com.oppo.dynamicisland.core.model.AppLanguage
import com.oppo.dynamicisland.core.model.CustomCalendarEvent
import com.oppo.dynamicisland.core.model.CustomEventRepeat
import com.oppo.dynamicisland.providers.calendar.CalendarAgendaProvider
import com.oppo.dynamicisland.providers.calendar.SystemCalendarEventInput
import com.oppo.dynamicisland.providers.calendar.WritableCalendarInfo
import com.oppo.dynamicisland.ui.theme.LiquidGlassDialogSurface
import com.oppo.dynamicisland.ui.theme.LiquidGlassIconBadge
import com.oppo.dynamicisland.ui.theme.LocalIslandZoneColors
import com.oppo.dynamicisland.ui.theme.OppoBg
import com.oppo.dynamicisland.ui.theme.OppoDanger
import com.oppo.dynamicisland.ui.theme.OppoOnPrimary
import com.oppo.dynamicisland.ui.theme.OppoSurface
import com.oppo.dynamicisland.ui.theme.OppoSurfaceVariant
import com.oppo.dynamicisland.ui.theme.OppoTextPrimary
import com.oppo.dynamicisland.ui.theme.OppoTextSecondary
import com.oppo.dynamicisland.ui.theme.TABULAR_NUMS
import com.oppo.dynamicisland.ui.theme.eventColorSwatch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ExamTimePresets = listOf(
    7 * 60 + 30 to "07:30",
    9 * 60 + 30 to "09:30",
    13 * 60 + 30 to "13:30",
    15 * 60 + 30 to "15:30"
)

private val ExamDurationPresets = listOf(45, 60, 90, 120, 150)
private val ReminderPresets = listOf(0, 15, 30, 60)

private fun formatMinutesClock(minuteOfDay: Int): String {
    val norm = ((minuteOfDay % (24 * 60)) + (24 * 60)) % (24 * 60)
    return String.format(Locale.US, "%02d:%02d", norm / 60, norm % 60)
}

@Composable
fun QuickCalendarEventDialog(
    appLanguage: AppLanguage,
    calendarProvider: CalendarAgendaProvider,
    defaultWriteCalendarId: Long = -1L,
    calendarPermRevision: Int = 0,
    existingEvents: List<CustomCalendarEvent>,
    initialEditEventId: Long = 0L,
    initialEditSystemEventId: Long = 0L,
    onRequestCalendarWritePermission: () -> Unit = {},
    onSaveSystemEvent: (SystemCalendarEventInput, Long) -> Unit = { _, _ -> },
    onDeleteSystemEvent: (Long) -> Unit = {},
    onMigrateLegacyEvents: (Long) -> Unit = {},
    onSaveEvent: (CustomCalendarEvent) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalIslandStrings.current
    val context = LocalContext.current
    val palette = LocalIslandZoneColors.current

    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    val initialEvent = remember(initialEditEventId, existingEvents) {
        if (initialEditEventId != 0L) existingEvents.firstOrNull { it.id == initialEditEventId } else null
    }

    var hasWritePerm by remember(calendarPermRevision) { mutableStateOf(calendarProvider.hasWriteCalendarPermission()) }
    var writableCalendars by remember { mutableStateOf<List<WritableCalendarInfo>>(emptyList()) }
    var selectedCalendarId by remember { mutableLongStateOf(defaultWriteCalendarId) }
    var editingSystemId by remember(initialEditSystemEventId) { mutableLongStateOf(initialEditSystemEventId) }
    var editingHasRecurrence by remember(initialEditSystemEventId) { mutableStateOf(false) }
    var reminderMinutes by remember { mutableIntStateOf(15) }

    var editingId by remember(initialEditEventId) { mutableLongStateOf(initialEvent?.id ?: 0L) }
    var title by remember(initialEditEventId) { mutableStateOf(initialEvent?.title.orEmpty()) }
    var location by remember(initialEditEventId) { mutableStateOf(initialEvent?.location.orEmpty()) }
    var dateEpochDay by remember(initialEditEventId) {
        mutableLongStateOf(initialEvent?.dateEpochDay ?: todayEpoch)
    }
    var startMinuteOfDay by remember(initialEditEventId) {
        mutableIntStateOf(initialEvent?.startMinuteOfDay ?: (7 * 60 + 30))
    }
    var durationMinutes by remember(initialEditEventId) {
        mutableIntStateOf((initialEvent?.durationMinutes ?: 90).coerceIn(5, 720))
    }
    var repeat by remember(initialEditEventId) {
        mutableStateOf(initialEvent?.repeat ?: CustomEventRepeat.NONE)
    }
    var colorZoneIndex by remember(initialEditEventId) {
        mutableIntStateOf(initialEvent?.colorZoneIndex ?: 0)
    }

    LaunchedEffect(calendarPermRevision, initialEditSystemEventId) {
        hasWritePerm = calendarProvider.hasWriteCalendarPermission()
        val cals = withContext(Dispatchers.IO) { calendarProvider.getWritableCalendars() }
        writableCalendars = cals
        if (cals.isNotEmpty() && cals.none { it.id == selectedCalendarId }) {
            selectedCalendarId = cals.firstOrNull { it.id == defaultWriteCalendarId }?.id ?: cals.first().id
        }
        if (initialEditSystemEventId > 0L) {
            val draft = withContext(Dispatchers.IO) { calendarProvider.loadSystemEventForEdit(initialEditSystemEventId) }
            if (draft != null) {
                editingSystemId = draft.eventId
                editingId = 0L
                selectedCalendarId = draft.calendarId
                title = draft.title
                location = draft.location
                dateEpochDay = draft.dateEpochDay
                startMinuteOfDay = draft.startMinuteOfDay
                durationMinutes = draft.durationMinutes
                repeat = draft.repeat
                editingHasRecurrence = draft.hasRecurrence
            }
        }
    }

    val willSyncToGoogle = editingId == 0L && hasWritePerm && writableCalendars.isNotEmpty() && selectedCalendarId > 0L

    val selectedSwatch = palette.eventColorSwatch(colorZoneIndex)
    val selectedDate = remember(dateEpochDay) { LocalDate.ofEpochDay(dateEpochDay) }
    val formattedDate = remember(selectedDate, appLanguage) {
        val locale = when (appLanguage) {
            AppLanguage.VI -> Locale("vi", "VN")
            AppLanguage.DE -> Locale.GERMANY
            AppLanguage.EN_US -> Locale.US
        }
        val pattern = when (appLanguage) {
            AppLanguage.VI -> "EEE, dd/MM/yyyy"
            AppLanguage.DE -> "EEE, dd.MM.yyyy"
            AppLanguage.EN_US -> "EEE, MMM dd, yyyy"
        }
        selectedDate.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
    val endMinuteOfDay = remember(startMinuteOfDay, durationMinutes) {
        (startMinuteOfDay + durationMinutes) % (24 * 60)
    }
    val formattedStart = remember(startMinuteOfDay) { formatMinutesClock(startMinuteOfDay) }
    val formattedEnd = remember(endMinuteOfDay) { formatMinutesClock(endMinuteOfDay) }
    val formattedRange = remember(formattedStart, formattedEnd) { "$formattedStart–$formattedEnd" }
    val canSave = title.trim().isNotEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassDialogSurface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 650.dp),
            zoneAccent = selectedSwatch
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Rounded.CalendarMonth,
                            tint = selectedSwatch,
                            size = 36.dp,
                            iconSize = 19.dp
                        )
                        Column {
                            Text(
                                text = if (editingId != 0L || editingSystemId > 0L) s.calendarEditDialogTitle else s.calendarAddDialogTitle,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = OppoTextPrimary
                            )
                            Text(
                                text = if (willSyncToGoogle) {
                                    "${s.calendarSyncGoogleBadge} • ${s.calendarAddDialogSub}"
                                } else {
                                    s.calendarAddDialogSub
                                },
                                fontSize = 11.sp,
                                color = OppoTextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = s.close, tint = OppoTextSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                // Live 3-Item Island Calendar Row Preview (matches exact overlay appearance!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF11111B))
                        .border(0.8.dp, selectedSwatch.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height(if (location.isNotBlank()) 28.dp else 20.dp)
                            .clip(CircleShape)
                            .background(selectedSwatch)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formattedRange,
                        color = selectedSwatch,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                        modifier = Modifier.width(70.dp),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title.trim().ifEmpty { s.calendarFieldTitleHint },
                            color = if (title.isNotBlank()) Color.White else Color.White.copy(alpha = 0.42f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (location.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.58f),
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = location.trim(),
                                    color = Color.White.copy(alpha = 0.68f),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Text(
                        text = String.format(Locale.US, "%02d/%02d", selectedDate.dayOfMonth, selectedDate.monthValue),
                        color = Color.White.copy(alpha = 0.52f),
                        fontSize = 10.sp,
                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
                    )
                }

                // 1. Subject / Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 80) title = it },
                    label = { Text(s.calendarFieldTitleLabel, fontSize = 12.sp) },
                    placeholder = { Text(s.calendarFieldTitleHint, fontSize = 12.sp, color = OppoTextSecondary.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.EventNote, contentDescription = null, tint = selectedSwatch, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = selectedSwatch,
                        focusedLabelColor = selectedSwatch,
                        unfocusedBorderColor = OppoSurfaceVariant,
                        focusedTextColor = OppoTextPrimary,
                        unfocusedTextColor = OppoTextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // 2. Room / Location
                OutlinedTextField(
                    value = location,
                    onValueChange = { if (it.length <= 60) location = it },
                    label = { Text(s.calendarFieldLocationLabel, fontSize = 12.sp) },
                    placeholder = { Text(s.calendarFieldLocationHint, fontSize = 12.sp, color = OppoTextSecondary.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = OppoTextSecondary, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = selectedSwatch,
                        focusedLabelColor = selectedSwatch,
                        unfocusedBorderColor = OppoSurfaceVariant,
                        focusedTextColor = OppoTextPrimary,
                        unfocusedTextColor = OppoTextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // 3. Date Row (Today / Tomorrow / Native DatePicker)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "${s.calendarFieldDateLabel}: $formattedDate",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OppoTextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickFormChip(
                            label = s.calendarDateToday,
                            selected = dateEpochDay == todayEpoch,
                            accent = selectedSwatch,
                            modifier = Modifier.weight(1f)
                        ) { dateEpochDay = todayEpoch }
                        QuickFormChip(
                            label = s.calendarDateTomorrow,
                            selected = dateEpochDay == todayEpoch + 1L,
                            accent = selectedSwatch,
                            modifier = Modifier.weight(1f)
                        ) { dateEpochDay = todayEpoch + 1L }
                        QuickFormChip(
                            label = s.calendarDatePick,
                            selected = dateEpochDay != todayEpoch && dateEpochDay != todayEpoch + 1L,
                            accent = selectedSwatch,
                            icon = Icons.Rounded.CalendarMonth,
                            modifier = Modifier.weight(1.25f)
                        ) {
                            DatePickerDialog(
                                context,
                                { _, year, monthZero, day ->
                                    dateEpochDay = LocalDate.of(year, monthZero + 1, day).toEpochDay()
                                },
                                selectedDate.year,
                                selectedDate.monthValue - 1,
                                selectedDate.dayOfMonth
                            ).show()
                        }
                    }
                }

                // 4. Time Start -> End + Exam Start Presets + Quick Duration Setup
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.calendarFieldTimeLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OppoTextPrimary
                        )
                        Text(
                            text = "${s.calendarFieldDurationLabel}: ${s.calendarDurationShort(durationMinutes)}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = selectedSwatch,
                            style = TextStyle(fontFeatureSettings = TABULAR_NUMS)
                        )
                    }

                    // Start -> End clickable 24h Time Pickers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(selectedSwatch.copy(alpha = 0.16f))
                                .border(1.dp, selectedSwatch.copy(alpha = 0.62f), RoundedCornerShape(11.dp))
                                .clickable {
                                    TimePickerDialog(
                                        context,
                                        { _, h, m -> startMinuteOfDay = h * 60 + m },
                                        startMinuteOfDay / 60,
                                        startMinuteOfDay % 60,
                                        true
                                    ).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = selectedSwatch, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${s.calendarTimeStartLabel} ",
                                color = OppoTextSecondary,
                                fontSize = 10.5.sp,
                                maxLines = 1
                            )
                            Text(
                                text = formattedStart,
                                color = selectedSwatch,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                                maxLines = 1
                            )
                        }

                        Text(
                            text = "→",
                            color = OppoTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(selectedSwatch.copy(alpha = 0.16f))
                                .border(1.dp, selectedSwatch.copy(alpha = 0.62f), RoundedCornerShape(11.dp))
                                .clickable {
                                    TimePickerDialog(
                                        context,
                                        { _, h, m ->
                                            val pickedEnd = h * 60 + m
                                            val rawDiff = pickedEnd - startMinuteOfDay
                                            val diff = if (rawDiff > 0) rawDiff else rawDiff + 24 * 60
                                            durationMinutes = diff.coerceIn(5, 720)
                                        },
                                        endMinuteOfDay / 60,
                                        endMinuteOfDay % 60,
                                        true
                                    ).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${s.calendarTimeEndLabel} ",
                                color = OppoTextSecondary,
                                fontSize = 10.5.sp,
                                maxLines = 1
                            )
                            Text(
                                text = formattedEnd,
                                color = selectedSwatch,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                                maxLines = 1
                            )
                        }
                    }

                    // Quick Exam Start Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ExamTimePresets.forEach { (mins, label) ->
                            QuickFormChip(
                                label = label,
                                selected = startMinuteOfDay == mins,
                                accent = selectedSwatch,
                                tabular = true,
                                modifier = Modifier.weight(1f)
                            ) { startMinuteOfDay = mins }
                        }
                    }

                    // Quick Duration Setup Chips (45m / 60m / 90m / 120m / 150m)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ExamDurationPresets.forEach { dur ->
                            QuickFormChip(
                                label = s.calendarDurationShort(dur),
                                selected = durationMinutes == dur,
                                accent = selectedSwatch,
                                tabular = true,
                                modifier = Modifier.weight(1f)
                            ) { durationMinutes = dur }
                        }
                    }
                }

                // 5. Repeat Toggle (Compact 3-chip row, default = Once)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Repeat, contentDescription = null, tint = OppoTextSecondary, modifier = Modifier.size(15.dp))
                    Text(
                        text = s.calendarFieldRepeatLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OppoTextPrimary
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    QuickFormChip(
                        label = s.calendarRepeatOnce,
                        selected = repeat == CustomEventRepeat.NONE,
                        accent = selectedSwatch,
                        modifier = Modifier.weight(1f)
                    ) { repeat = CustomEventRepeat.NONE }
                    QuickFormChip(
                        label = s.calendarRepeatWeekly,
                        selected = repeat == CustomEventRepeat.WEEKLY,
                        accent = selectedSwatch,
                        modifier = Modifier.weight(1.1f)
                    ) { repeat = CustomEventRepeat.WEEKLY }
                    QuickFormChip(
                        label = s.calendarRepeatDaily,
                        selected = repeat == CustomEventRepeat.DAILY,
                        accent = selectedSwatch,
                        modifier = Modifier.weight(1f)
                    ) { repeat = CustomEventRepeat.DAILY }
                }

                // 6. Color Picker from Active App Color Pack (8 harmonious swatches!)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = s.calendarFieldColorLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OppoTextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (idx in 0..7) {
                            val swatch = palette.eventColorSwatch(idx)
                            val isSelected = colorZoneIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(2.2.dp, OppoTextPrimary, CircleShape)
                                        } else {
                                            Modifier.border(0.8.dp, OppoSurfaceVariant, CircleShape)
                                        }
                                    )
                                    .clickable { colorZoneIndex = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = OppoOnPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 6.5. Google Calendar Target Picker + Reminder + Fallback / Migration (v4.5.0)
                if (editingId == 0L) {
                    if (hasWritePerm && writableCalendars.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = selectedSwatch, modifier = Modifier.size(14.dp))
                                Text(
                                    text = s.calendarSyncTargetLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OppoTextPrimary
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                writableCalendars.forEach { cal ->
                                    val calSel = selectedCalendarId == cal.id
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (calSel) selectedSwatch.copy(alpha = 0.22f) else OppoBg.copy(alpha = 0.7f))
                                            .border(
                                                width = if (calSel) 1.dp else 0.7.dp,
                                                color = if (calSel) selectedSwatch else OppoSurfaceVariant,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { selectedCalendarId = cal.id }
                                            .padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(Color(cal.color))
                                        )
                                        Text(
                                            text = cal.displayName,
                                            color = if (calSel) OppoTextPrimary else OppoTextSecondary,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (calSel) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // Reminder Selector (Off / 15m / 30m / 1h) for new Google Calendar events
                            if (editingSystemId == 0L) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = OppoTextSecondary, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = s.calendarReminderLabel,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OppoTextPrimary
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    ReminderPresets.forEach { mins ->
                                        QuickFormChip(
                                            label = if (mins == 0) s.calendarReminderOff else s.calendarReminderMins(mins),
                                            selected = reminderMinutes == mins,
                                            accent = selectedSwatch,
                                            tabular = mins > 0,
                                            modifier = Modifier.weight(1f)
                                        ) { reminderMinutes = mins }
                                    }
                                }
                            }

                            if (editingSystemId > 0L && editingHasRecurrence) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(OppoDanger.copy(alpha = 0.12f))
                                        .border(0.7.dp, OppoDanger.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = OppoDanger, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = s.calendarRecurringWarn,
                                        color = OppoTextPrimary,
                                        fontSize = 10.sp,
                                        lineHeight = 13.5.sp
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(OppoBg.copy(alpha = 0.72f))
                                .border(0.8.dp, selectedSwatch.copy(alpha = 0.36f), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = s.calendarWritePermBanner,
                                color = OppoTextSecondary,
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRequestCalendarWritePermission,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = selectedSwatch, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(s.calendarGrantWriteBtn, color = OppoTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                OutlinedButton(
                                    enabled = canSave,
                                    onClick = {
                                        val fallbackIntent = calendarProvider.buildInsertCalendarFallbackIntent(
                                            SystemCalendarEventInput(
                                                calendarId = -1L,
                                                title = title.trim(),
                                                location = location.trim(),
                                                dateEpochDay = dateEpochDay,
                                                startMinuteOfDay = startMinuteOfDay,
                                                durationMinutes = durationMinutes,
                                                repeat = repeat,
                                                preferredColorArgb = null,
                                                reminderMinutes = reminderMinutes
                                            )
                                        )
                                        try {
                                            context.startActivity(fallbackIntent)
                                            onDismiss()
                                        } catch (_: Exception) {
                                            Toast.makeText(context, s.toastCalendarSyncFail, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = selectedSwatch, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(s.calendarFallbackInsertBtn, color = OppoTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Action Row: Delete (when editing) / Cancel / Save
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (editingId != 0L || editingSystemId > 0L) {
                        TextButton(
                            onClick = {
                                if (editingSystemId > 0L) {
                                    onDeleteSystemEvent(editingSystemId)
                                } else {
                                    onDeleteEvent(editingId)
                                }
                                onDismiss()
                            }
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = OppoDanger, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(s.calendarDeleteBtn, color = OppoDanger, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) {
                        Text(s.cancel, color = OppoTextSecondary, fontSize = 12.5.sp)
                    }
                    Button(
                        enabled = canSave,
                        onClick = {
                            if (willSyncToGoogle) {
                                onSaveSystemEvent(
                                    SystemCalendarEventInput(
                                        calendarId = selectedCalendarId,
                                        title = title.trim(),
                                        location = location.trim(),
                                        dateEpochDay = dateEpochDay,
                                        startMinuteOfDay = startMinuteOfDay,
                                        durationMinutes = durationMinutes,
                                        repeat = repeat,
                                        preferredColorArgb = selectedSwatch.toArgb(),
                                        reminderMinutes = reminderMinutes
                                    ),
                                    editingSystemId
                                )
                            } else {
                                val finalId = if (editingId != 0L) editingId else System.currentTimeMillis()
                                onSaveEvent(
                                    CustomCalendarEvent(
                                        id = finalId,
                                        title = title.trim(),
                                        location = location.trim(),
                                        dateEpochDay = dateEpochDay,
                                        startMinuteOfDay = startMinuteOfDay,
                                        durationMinutes = durationMinutes,
                                        repeat = repeat,
                                        colorZoneIndex = colorZoneIndex
                                    )
                                )
                            }
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = selectedSwatch,
                            contentColor = OppoOnPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(s.calendarSaveBtn, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Existing Saved Legacy Local Schedules (+ 1-Tap Google Calendar Migration Banner!)
                if (existingEvents.isNotEmpty()) {
                    HorizontalDivider(color = OppoSurfaceVariant.copy(alpha = 0.7f))
                    if (hasWritePerm && writableCalendars.isNotEmpty() && selectedCalendarId > 0L) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(selectedSwatch.copy(alpha = 0.14f))
                                .border(0.8.dp, selectedSwatch.copy(alpha = 0.45f), RoundedCornerShape(11.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = selectedSwatch, modifier = Modifier.size(16.dp))
                            Text(
                                text = s.calendarMigrateBanner(existingEvents.size),
                                color = OppoTextPrimary,
                                fontSize = 10.5.sp,
                                lineHeight = 13.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    onMigrateLegacyEvents(selectedCalendarId)
                                }
                            ) {
                                Text(s.calendarMigrateBtn, color = selectedSwatch, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        text = s.calendarSavedListTitle(existingEvents.size),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OppoTextSecondary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        existingEvents.forEach { ev ->
                            val evColor = palette.eventColorSwatch(ev.colorZoneIndex)
                            val evDate = LocalDate.ofEpochDay(ev.dateEpochDay)
                            val evStart = formatMinutesClock(ev.startMinuteOfDay)
                            val evEnd = formatMinutesClock(ev.startMinuteOfDay + ev.durationMinutes)
                            val evStamp = String.format(
                                Locale.US,
                                "%02d/%02d • %s–%s",
                                evDate.dayOfMonth,
                                evDate.monthValue,
                                evStart,
                                evEnd
                            )
                            val repeatTag = when (ev.repeat) {
                                CustomEventRepeat.NONE -> ""
                                CustomEventRepeat.WEEKLY -> " • ${s.calendarRepeatWeekly}"
                                CustomEventRepeat.DAILY -> " • ${s.calendarRepeatDaily}"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(OppoBg.copy(alpha = 0.65f))
                                    .border(
                                        width = if (editingId == ev.id) 1.dp else 0.6.dp,
                                        color = if (editingId == ev.id) evColor else OppoSurfaceVariant,
                                        shape = RoundedCornerShape(11.dp)
                                    )
                                    .clickable {
                                        editingId = ev.id
                                        title = ev.title
                                        location = ev.location
                                        dateEpochDay = ev.dateEpochDay
                                        startMinuteOfDay = ev.startMinuteOfDay
                                        durationMinutes = ev.durationMinutes.coerceIn(5, 720)
                                        repeat = ev.repeat
                                        colorZoneIndex = ev.colorZoneIndex
                                    }
                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(evColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ev.title,
                                        color = OppoTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = buildString {
                                        append(evStamp)
                                        if (ev.location.isNotBlank()) append(" • ${ev.location}")
                                        append(repeatTag)
                                    }
                                    Text(
                                        text = sub,
                                        color = OppoTextSecondary,
                                        fontSize = 10.sp,
                                        style = TextStyle(fontFeatureSettings = TABULAR_NUMS),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (editingId == ev.id) {
                                            editingId = 0L
                                            title = ""
                                            location = ""
                                        }
                                        onDeleteEvent(ev.id)
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = s.calendarDeleteCustomCd,
                                        tint = OppoTextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickFormChip(
    label: String,
    selected: Boolean,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    tabular: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent else OppoBg.copy(alpha = 0.7f))
            .border(
                width = 0.8.dp,
                color = if (selected) accent else OppoSurfaceVariant,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) OppoOnPrimary else OppoTextSecondary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
        }
        Text(
            text = label,
            color = if (selected) OppoOnPrimary else OppoTextPrimary,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            style = if (tabular) TextStyle(fontFeatureSettings = TABULAR_NUMS) else TextStyle.Default,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
