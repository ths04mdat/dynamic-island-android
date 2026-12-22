package com.oppo.dynamicisland.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * AUTO-GENERATED from design-system/chalk-icons-catalog.json by scripts/generate_chalk_icons.mjs.
 * 100% pure-vector Chalk-on-Blackboard x ToQGer Rainbow Line icon set (zero filters/bitmaps).
 * Every icon uses a 24x24 viewport, StrokeCap.Round, StrokeJoin.Round, organic Q-curves,
 * and deliberate open-path chalk gaps complying with DESIGN.md (80/20 rule).
 */
data class ChalkStrokePath(
    val d: String,
    val strokeWidth: Float = 1.85f
)

object ChalkIcons {
    private val cache = HashMap<String, ImageVector>(160)

    val heroIconNames: Set<String> = setOf(
        "Alarm",
        "Animation",
        "AutoAwesome",
        "BlurOn",
        "DashboardCustomize",
        "GraphicEq",
        "Home",
        "HourglassTop",
        "Lyrics",
        "MusicNote",
        "OpenInFull",
        "Palette",
        "Pause",
        "PauseCircleOutline",
        "PhoneAndroid",
        "PlayArrow",
        "PlayCircleOutline",
        "QueueMusic",
        "Repeat",
        "SelfImprovement",
        "Shuffle",
        "SkipNext",
        "SkipPrevious",
        "Swipe",
        "Timer",
        "TouchApp",
        "TrainBadge",
        "Tune",
        "Widgets"
    )

    val allIconSpecs: Map<String, List<ChalkStrokePath>> = linkedMapOf(
        "AcUnit" to listOf(ChalkStrokePath("M12.0 3.6 Q11.8 12.0 12.0 20.4 M4.6 7.8 Q12.0 12.0 19.4 16.2 M19.4 7.8 Q12.0 12.0 4.6 16.2", 1.75f), ChalkStrokePath("M10.2 5.4 L12.0 7.0 L13.8 5.4 M10.2 18.6 L12.0 17.0 L13.8 18.6", 1.55f)),
        "AccessibilityNew" to listOf(ChalkStrokePath("M10.5 5.4 Q10.6 3.8 12.0 3.8 Q13.4 3.8 13.5 5.4 Q13.4 6.9 12.0 6.9 Q10.6 6.9 10.5 5.4", 1.8f), ChalkStrokePath("M4.6 9.0 Q12.0 10.0 19.4 9.0", 1.85f), ChalkStrokePath("M12.0 9.6 L12.0 14.4 M12.0 14.4 L9.2 20.2 M12.0 14.4 L14.8 20.2", 1.85f)),
        "Add" to listOf(ChalkStrokePath("M12.0 4.8 Q11.8 12.0 12.0 19.2", 1.9f), ChalkStrokePath("M4.8 12.0 Q12.0 11.8 19.2 12.0", 1.9f)),
        "Alarm" to listOf(ChalkStrokePath("M12.0 5.4 Q17.6 5.6 18.8 11.4 Q19.4 16.6 14.6 19.4 Q9.4 20.8 5.8 16.6 Q3.8 12.0 6.8 7.6 Q8.2 6.0 10.2 5.6", 1.85f), ChalkStrokePath("M4.0 6.4 Q5.6 4.4 7.6 3.6 M20.0 6.4 Q18.4 4.4 16.4 3.6", 1.85f), ChalkStrokePath("M12.0 9.0 L12.0 13.0 L14.8 14.6", 1.8f)),
        "Animation" to listOf(ChalkStrokePath("M15.4 4.2 Q19.6 4.3 19.8 8.6 Q19.7 12.8 15.4 12.8 Q11.4 12.7 11.2 8.6 Q11.3 5.8 13.6 4.6", 1.85f), ChalkStrokePath("M9.6 8.2 Q6.8 9.2 6.8 12.6 Q6.9 16.2 10.8 16.2 Q13.4 16.1 14.6 14.4", 1.75f), ChalkStrokePath("M5.8 13.6 Q4.0 15.2 4.6 17.8 Q5.6 20.0 8.6 19.4", 1.65f)),
        "AppBlocking" to listOf(ChalkStrokePath("M12.0 3.6 Q19.0 3.8 20.4 10.8 Q20.8 16.8 15.8 19.8 Q9.8 21.4 5.2 17.2 Q2.6 12.4 4.8 7.0 Q6.6 4.4 9.8 3.8", 1.85f), ChalkStrokePath("M6.2 6.2 Q12.0 12.0 17.8 17.8", 1.85f)),
        "Apps" to listOf(ChalkStrokePath("M6.0 6.0 L6.2 6.0 M12.0 6.0 L12.2 6.0 M18.0 6.0 L18.2 6.0", 2.4f), ChalkStrokePath("M6.0 12.0 L6.2 12.0 M12.0 12.0 L12.2 12.0 M18.0 12.0 L18.2 12.0", 2.4f), ChalkStrokePath("M6.0 18.0 L6.2 18.0 M12.0 18.0 L12.2 18.0 M18.0 18.0 L18.2 18.0", 2.4f)),
        "AutoAwesome" to listOf(ChalkStrokePath("M10.4 4.2 Q11.4 9.0 16.0 10.6 Q11.4 12.2 10.4 17.2 Q9.2 12.2 4.6 10.6 Q8.6 9.3 9.8 6.0", 1.85f), ChalkStrokePath("M18.2 4.0 L18.2 7.6 M16.4 5.8 L20.0 5.8", 1.6f), ChalkStrokePath("M17.4 15.4 L17.4 19.2 M15.5 17.3 L19.3 17.3", 1.6f)),
        "BatteryChargingFull" to listOf(ChalkStrokePath("M9.6 3.4 Q12.0 3.1 14.4 3.4", 1.85f), ChalkStrokePath("M16.6 8.4 Q16.7 14.4 16.4 19.4 Q12.0 20.2 7.6 19.4 Q7.3 12.6 7.6 6.2 Q11.6 5.6 15.8 6.2", 1.8f), ChalkStrokePath("M12.6 8.6 L10.2 13.0 L13.8 13.0 L11.4 17.2", 1.75f)),
        "BatteryStd" to listOf(ChalkStrokePath("M9.6 3.6 Q12.0 3.3 14.4 3.6", 1.85f), ChalkStrokePath("M16.4 8.6 Q16.5 14.4 16.3 19.4 Q12.0 20.2 7.7 19.4 Q7.4 12.6 7.7 6.2 Q11.6 5.6 15.8 6.2", 1.85f), ChalkStrokePath("M10.0 14.6 Q12.0 14.4 14.0 14.6", 1.6f)),
        "Bedtime" to listOf(ChalkStrokePath("M14.8 4.4 Q9.4 4.6 7.4 9.6 Q5.6 14.8 10.2 18.4 Q15.0 21.0 19.6 17.2 Q14.4 17.4 12.2 13.4 Q10.6 9.6 13.4 6.2", 1.85f), ChalkStrokePath("M17.8 6.4 L17.8 8.6 M16.7 7.5 L18.9 7.5", 1.5f)),
        "Block" to listOf(ChalkStrokePath("M12.0 3.6 Q19.0 3.8 20.4 10.8 Q20.8 16.8 15.8 19.8 Q9.8 21.4 5.2 17.2 Q2.6 12.4 4.8 7.0 Q6.6 4.4 9.8 3.8", 1.85f), ChalkStrokePath("M6.2 6.2 Q12.0 12.0 17.8 17.8", 1.85f)),
        "Bluetooth" to listOf(ChalkStrokePath("M11.8 3.6 Q11.6 12.0 11.8 20.4", 1.85f), ChalkStrokePath("M12.0 3.8 Q14.8 6.0 17.0 8.2 Q14.4 10.2 11.8 12.0 Q14.6 13.8 17.0 15.8 Q14.8 18.0 12.6 19.8", 1.85f), ChalkStrokePath("M7.2 8.2 Q9.5 10.1 11.8 12.0 Q9.5 13.9 7.2 15.8", 1.8f)),
        "BlurOn" to listOf(ChalkStrokePath("M8.0 6.0 L8.1 6.0 M12.0 6.0 L12.1 6.0 M16.0 6.0 L16.1 6.0", 2.2f), ChalkStrokePath("M6.0 10.0 L6.1 10.0 M10.0 10.0 L10.1 10.0 M14.0 10.0 L14.1 10.0 M18.0 10.0 L18.1 10.0", 2.3f), ChalkStrokePath("M6.0 14.0 L6.1 14.0 M10.0 14.0 L10.1 14.0 M14.0 14.0 L14.1 14.0 M18.0 14.0 L18.1 14.0", 2.3f), ChalkStrokePath("M8.0 18.0 L8.1 18.0 M12.0 18.0 L12.1 18.0 M16.0 18.0 L16.1 18.0", 2.2f)),
        "Bolt" to listOf(ChalkStrokePath("M13.6 3.2 Q10.1 7.8 6.6 12.3 Q9.1 12.2 11.7 12.3", 1.85f), ChalkStrokePath("M14.0 11.8 Q15.8 11.8 17.4 11.9 Q13.8 16.5 10.4 20.8 Q11.0 17.7 11.5 15.3", 1.85f)),
        "BrightnessAuto" to listOf(ChalkStrokePath("M12.0 3.6 Q18.4 4.0 20.0 10.4 Q20.6 16.4 15.6 19.6 Q9.6 21.4 5.4 17.2 Q2.6 12.4 5.2 7.2 Q6.8 4.6 9.8 3.8", 1.8f), ChalkStrokePath("M9.4 15.6 Q10.7 12.0 12.0 8.6 Q13.3 12.0 14.6 15.6 M10.3 13.4 Q12.0 13.2 13.7 13.4", 1.8f)),
        "BrightnessHigh" to listOf(ChalkStrokePath("M12.0 7.6 Q16.2 7.7 16.4 12.0 Q16.2 16.3 12.0 16.4 Q7.8 16.2 7.6 12.0 Q7.7 9.2 9.8 8.0", 1.85f), ChalkStrokePath("M12.0 3.0 L12.0 4.8 M12.0 19.2 L12.0 21.0 M3.0 12.0 L4.8 12.0 M19.2 12.0 L21.0 12.0", 1.75f), ChalkStrokePath("M5.6 5.6 L6.9 6.9 M17.1 17.1 L18.4 18.4 M18.4 5.6 L17.1 6.9 M6.9 17.1 L5.6 18.4", 1.65f)),
        "Calculate" to listOf(ChalkStrokePath("M19.4 7.8 Q19.6 13.8 19.2 19.4 Q12.0 20.2 4.8 19.4 Q4.4 12.0 4.8 4.6 Q11.4 4.0 17.8 4.6", 1.85f), ChalkStrokePath("M7.6 8.4 L10.6 8.4 M9.1 6.9 L9.1 9.9 M13.8 8.4 L16.6 8.4", 1.65f), ChalkStrokePath("M7.8 14.2 L10.4 16.8 M10.4 14.2 L7.8 16.8 M13.8 14.6 L16.6 14.6 M13.8 16.8 L16.6 16.8", 1.6f)),
        "CalendarMonth" to listOf(ChalkStrokePath("M19.8 9.2 Q20.0 14.8 19.6 19.2 Q12.0 20.0 4.4 19.2 Q4.0 12.6 4.4 6.6 Q11.4 5.9 18.2 6.5", 1.85f), ChalkStrokePath("M8.2 3.8 L8.2 7.2 M15.8 3.8 L15.8 7.2 M4.8 10.6 Q12.0 10.2 19.2 10.6", 1.75f), ChalkStrokePath("M8.6 14.2 L8.7 14.2 M12.0 14.2 L12.1 14.2 M15.4 14.2 L15.5 14.2 M8.6 17.0 L8.7 17.0 M12.0 17.0 L12.1 17.0", 2.15f)),
        "Call" to listOf(ChalkStrokePath("M5.4 4.6 Q7.4 4.2 8.6 5.2 L10.2 8.4 Q9.4 9.8 8.4 10.6 Q10.0 13.4 13.4 15.6 Q14.4 14.6 15.6 13.8 L18.8 15.4 Q19.8 16.6 19.4 18.6 Q18.0 20.2 15.6 19.8 Q9.6 18.4 5.8 13.2", 1.85f), ChalkStrokePath("M4.6 10.6 Q3.8 7.4 5.4 4.6", 1.85f)),
        "CallEnd" to listOf(ChalkStrokePath("M3.4 13.2 Q7.8 9.2 12.0 9.2 Q16.2 9.2 20.6 13.2", 1.9f), ChalkStrokePath("M3.4 13.2 Q4.0 15.4 6.2 15.6 L8.6 14.6 M20.6 13.2 Q20.0 15.4 17.8 15.6 L15.4 14.6", 1.85f), ChalkStrokePath("M10.4 13.2 Q12.0 12.8 13.6 13.2", 1.55f)),
        "CameraFront" to listOf(ChalkStrokePath("M20.2 10.4 Q20.4 14.8 20.0 18.6 Q12.0 19.4 4.0 18.6 Q3.6 13.0 4.0 7.6 L7.6 7.6 L9.4 5.0 L14.6 5.0 L16.4 7.6 L18.6 7.6", 1.85f), ChalkStrokePath("M9.0 13.2 Q9.2 10.2 12.0 10.2 Q14.8 10.2 15.0 13.2 Q14.8 16.2 12.0 16.2 Q9.8 16.2 9.2 14.6", 1.8f)),
        "Check" to listOf(ChalkStrokePath("M4.8 12.8 Q7.2 15.4 9.6 17.8 Q13.8 12.2 19.4 6.8", 1.95f)),
        "CheckCircle" to listOf(ChalkStrokePath("M12.0 3.4 Q19.0 3.6 20.4 10.6 Q21.0 16.6 16.0 19.8 Q9.8 21.6 5.2 17.4 Q2.4 12.6 4.8 7.0 Q6.6 4.3 9.8 3.6", 1.8f), ChalkStrokePath("M8.6 12.4 Q10.0 13.8 11.2 15.0 Q13.4 12.2 15.8 9.6", 1.85f)),
        "ChevronLeft" to listOf(ChalkStrokePath("M14.8 5.8 Q11.6 8.8 8.8 12.0 Q11.6 15.2 14.8 18.2", 1.9f)),
        "ChevronRight" to listOf(ChalkStrokePath("M9.2 5.8 Q12.4 8.8 15.2 12.0 Q12.4 15.2 9.2 18.2", 1.9f)),
        "CleaningServices" to listOf(ChalkStrokePath("M10.4 3.8 L13.6 3.8 L13.6 11.2 L10.4 11.2 L10.4 6.2", 1.8f), ChalkStrokePath("M18.6 15.0 L18.8 19.8 Q12.0 20.2 5.2 19.8 L5.6 14.6 Q6.4 11.6 12.0 11.4 Q16.6 11.6 17.8 13.2", 1.85f), ChalkStrokePath("M9.4 16.4 L9.4 19.6 M14.6 16.4 L14.6 19.6", 1.6f)),
        "Close" to listOf(ChalkStrokePath("M5.8 5.8 Q12.0 11.8 18.2 18.2", 1.9f), ChalkStrokePath("M18.2 5.8 Q12.2 12.0 5.8 18.2", 1.9f)),
        "Cloud" to listOf(ChalkStrokePath("M7.2 17.8 Q4.0 17.6 3.8 14.4 Q3.8 11.4 6.8 11.0 Q7.6 6.8 12.2 6.8 Q16.2 6.9 17.2 10.6 Q20.4 11.0 20.4 14.2 Q20.3 17.4 17.0 17.8 L9.8 17.8", 1.85f)),
        "CloudSync" to listOf(ChalkStrokePath("M7.0 17.6 Q4.0 17.4 3.8 14.4 Q3.8 11.4 6.8 11.0 Q7.6 6.8 12.2 6.8 Q16.2 6.9 17.2 10.6 Q20.4 11.0 20.4 14.2 Q20.3 17.2 17.2 17.6", 1.8f), ChalkStrokePath("M12.0 19.4 L12.0 12.4 M9.4 14.8 Q10.8 13.4 12.0 12.2 Q13.2 13.4 14.6 14.8", 1.8f)),
        "CloudUpload" to listOf(ChalkStrokePath("M7.0 17.6 Q4.0 17.4 3.8 14.4 Q3.8 11.4 6.8 11.0 Q7.6 6.8 12.2 6.8 Q16.2 6.9 17.2 10.6 Q20.4 11.0 20.4 14.2 Q20.3 17.2 17.2 17.6", 1.8f), ChalkStrokePath("M12.0 19.4 L12.0 12.4 M9.4 14.8 Q10.8 13.4 12.0 12.2 Q13.2 13.4 14.6 14.8", 1.8f)),
        "Contactless" to listOf(ChalkStrokePath("M12.0 3.4 Q19.0 3.6 20.4 10.6 Q21.0 16.6 16.0 19.8 Q9.8 21.6 5.2 17.4 Q2.4 12.6 4.8 7.0 Q6.6 4.3 9.8 3.6", 1.75f), ChalkStrokePath("M8.8 9.8 Q10.2 12.0 8.8 14.2 M11.8 8.4 Q13.8 12.0 11.8 15.6 M14.8 7.2 Q17.4 12.0 14.8 16.8", 1.75f)),
        "ContentCopy" to listOf(ChalkStrokePath("M18.6 10.8 Q18.8 15.4 18.4 19.6 Q13.8 20.0 9.4 19.6 Q9.0 14.0 9.4 8.4 Q13.6 8.0 17.4 8.4", 1.85f), ChalkStrokePath("M6.4 15.6 L5.6 15.6 Q5.2 10.0 5.6 4.4 Q10.0 4.0 14.8 4.4 L14.8 6.0", 1.8f)),
        "CreditCard" to listOf(ChalkStrokePath("M20.2 9.4 Q20.4 13.8 20.0 17.6 Q12.0 18.4 4.0 17.6 Q3.6 12.0 4.0 6.4 Q11.4 5.8 18.2 6.4", 1.85f), ChalkStrokePath("M4.4 10.4 Q12.0 10.0 19.6 10.4 M7.0 14.4 L11.4 14.4", 1.75f)),
        "DarkMode" to listOf(ChalkStrokePath("M14.8 4.4 Q9.4 4.6 7.4 9.6 Q5.6 14.8 10.2 18.4 Q15.0 21.0 19.6 17.2 Q14.4 17.4 12.2 13.4 Q10.6 9.6 13.4 6.2", 1.85f), ChalkStrokePath("M17.8 6.4 L17.8 8.6 M16.7 7.5 L18.9 7.5", 1.5f)),
        "DashboardCustomize" to listOf(ChalkStrokePath("M4.2 6.8 Q4.2 4.4 6.8 4.4 L10.0 4.4 L10.0 9.8 L4.4 9.8", 1.85f), ChalkStrokePath("M14.0 4.4 L19.6 4.4 L19.6 9.8 L14.0 9.8 L14.0 6.4", 1.85f), ChalkStrokePath("M4.2 14.0 L10.0 14.0 L10.0 19.6 L4.4 19.6 L4.3 16.2", 1.85f), ChalkStrokePath("M16.8 13.8 L16.8 19.8 M13.8 16.8 L19.8 16.8", 1.85f)),
        "DeleteForever" to listOf(ChalkStrokePath("M5.4 6.8 Q12.0 6.4 18.6 6.8 M9.4 6.4 L10.0 4.0 L14.0 4.0 L14.6 6.4", 1.85f), ChalkStrokePath("M17.2 9.4 Q17.0 14.8 16.6 19.6 Q12.0 20.2 7.4 19.6 Q6.8 13.6 6.8 7.2", 1.85f), ChalkStrokePath("M10.2 10.4 L10.4 16.4 M13.8 10.4 L13.6 16.4", 1.65f)),
        "DeleteOutline" to listOf(ChalkStrokePath("M5.4 6.8 Q12.0 6.4 18.6 6.8 M9.4 6.4 L10.0 4.0 L14.0 4.0 L14.6 6.4", 1.85f), ChalkStrokePath("M17.2 9.4 Q17.0 14.8 16.6 19.6 Q12.0 20.2 7.4 19.6 Q6.8 13.6 6.8 7.2", 1.85f), ChalkStrokePath("M10.2 10.4 L10.4 16.4 M13.8 10.4 L13.6 16.4", 1.65f)),
        "DeliveryDining" to listOf(ChalkStrokePath("M4.0 15.6 L4.2 7.6 Q9.4 7.0 14.2 7.6 L14.2 15.6 L9.6 15.6", 1.85f), ChalkStrokePath("M14.4 10.0 L18.0 10.0 L20.0 13.0 L20.0 15.6 L17.6 15.6", 1.85f), ChalkStrokePath("M6.4 16.4 Q6.4 14.8 8.0 14.8 Q9.6 14.8 9.6 16.4 Q9.6 18.0 8.0 18.0 Q6.4 18.0 6.4 16.4", 1.75f), ChalkStrokePath("M14.4 16.4 Q14.4 14.8 16.0 14.8 Q17.6 14.8 17.6 16.4 Q17.6 18.0 16.0 18.0 Q14.4 18.0 14.4 16.4", 1.75f)),
        "DeveloperMode" to listOf(ChalkStrokePath("M8.8 8.0 Q6.4 10.0 4.2 12.0 Q6.4 14.0 8.8 16.0", 1.85f), ChalkStrokePath("M15.2 8.0 Q17.6 10.0 19.8 12.0 Q17.6 14.0 15.2 16.0", 1.85f), ChalkStrokePath("M13.2 6.0 Q12.0 12.0 10.8 18.0", 1.75f)),
        "DirectionsCar" to listOf(ChalkStrokePath("M5.6 11.4 L7.4 6.6 Q12.0 5.8 16.6 6.6 L18.4 11.4", 1.85f), ChalkStrokePath("M19.8 14.4 L19.6 17.2 L4.4 17.2 L4.2 12.4 Q11.2 11.4 18.2 11.8", 1.85f), ChalkStrokePath("M7.2 17.4 L7.2 19.4 M16.8 17.4 L16.8 19.4 M7.8 14.6 L8.0 14.6 M16.0 14.6 L16.2 14.6", 1.85f)),
        "DoneAll" to listOf(ChalkStrokePath("M3.4 13.0 Q5.2 14.8 7.0 16.8 Q10.4 12.2 14.4 7.6", 1.85f), ChalkStrokePath("M9.4 15.0 L11.4 16.8 Q15.0 12.2 19.8 7.4", 1.85f)),
        "Download" to listOf(ChalkStrokePath("M12.0 4.4 Q11.8 10.0 12.0 15.2", 1.85f), ChalkStrokePath("M7.8 11.6 Q9.8 13.6 12.0 15.6 Q14.2 13.6 16.2 11.6", 1.85f), ChalkStrokePath("M5.2 19.2 Q12.0 19.6 18.8 19.2", 1.85f)),
        "Downloading" to listOf(ChalkStrokePath("M12.0 4.4 Q11.8 10.0 12.0 15.2", 1.85f), ChalkStrokePath("M7.8 11.6 Q9.8 13.6 12.0 15.6 Q14.2 13.6 16.2 11.6", 1.85f), ChalkStrokePath("M5.2 19.2 Q12.0 19.6 18.8 19.2", 1.85f)),
        "EventAvailable" to listOf(ChalkStrokePath("M19.8 9.2 Q20.0 14.8 19.6 19.2 Q12.0 20.0 4.4 19.2 Q4.0 12.6 4.4 6.6 Q11.4 5.9 18.2 6.5", 1.85f), ChalkStrokePath("M8.2 3.8 L8.2 7.0 M15.8 3.8 L15.8 7.0 M4.8 10.2 Q12.0 9.9 19.2 10.2", 1.75f), ChalkStrokePath("M9.0 14.8 Q10.4 16.2 11.4 17.2 Q13.4 14.8 15.6 12.6", 1.75f)),
        "EventNote" to listOf(ChalkStrokePath("M19.8 9.2 Q20.0 14.8 19.6 19.2 Q12.0 20.0 4.4 19.2 Q4.0 12.6 4.4 6.6 Q11.4 5.9 18.2 6.5", 1.85f), ChalkStrokePath("M8.2 3.8 L8.2 7.2 M15.8 3.8 L15.8 7.2 M4.8 10.6 Q12.0 10.2 19.2 10.6", 1.75f), ChalkStrokePath("M8.6 14.2 L8.7 14.2 M12.0 14.2 L12.1 14.2 M15.4 14.2 L15.5 14.2 M8.6 17.0 L8.7 17.0 M12.0 17.0 L12.1 17.0", 2.15f)),
        "ExpandMore" to listOf(ChalkStrokePath("M6.0 9.4 Q9.0 12.4 12.0 15.2 Q15.0 12.4 18.0 9.4", 1.9f)),
        "Favorite" to listOf(ChalkStrokePath("M12.0 19.6 Q6.0 15.4 4.4 10.6 Q3.4 6.6 7.0 5.4 Q9.8 4.6 12.0 7.6 Q14.2 4.6 17.0 5.4 Q20.4 6.5 19.6 10.5 Q18.6 13.8 14.8 17.2", 1.95f), ChalkStrokePath("M8.8 10.2 Q10.8 12.4 12.0 14.0 Q13.4 12.2 15.4 10.2", 1.65f)),
        "FavoriteBorder" to listOf(ChalkStrokePath("M12.0 19.6 Q6.0 15.4 4.4 10.6 Q3.4 6.6 7.0 5.4 Q9.8 4.6 12.0 7.6 Q14.2 4.6 17.0 5.4 Q20.4 6.5 19.6 10.5 Q18.6 13.8 14.8 17.2", 1.85f)),
        "FilterDrama" to listOf(ChalkStrokePath("M7.2 17.8 Q4.0 17.6 3.8 14.4 Q3.8 11.4 6.8 11.0 Q7.6 6.8 12.2 6.8 Q16.2 6.9 17.2 10.6 Q20.4 11.0 20.4 14.2 Q20.3 17.4 17.0 17.8 L9.8 17.8", 1.85f)),
        "FilterList" to listOf(ChalkStrokePath("M4.2 6.8 Q12.0 6.4 19.8 6.8", 1.85f), ChalkStrokePath("M6.8 12.0 Q12.0 11.7 17.2 12.0", 1.85f), ChalkStrokePath("M9.8 17.2 Q12.0 17.0 14.2 17.2", 1.85f)),
        "Fingerprint" to listOf(ChalkStrokePath("M6.2 7.8 Q8.8 4.4 12.4 4.4 Q16.6 4.6 18.2 8.4", 1.75f), ChalkStrokePath("M5.4 13.8 Q5.2 9.4 9.0 7.6 Q14.2 6.6 16.4 10.6 Q17.2 13.8 16.2 17.6", 1.75f), ChalkStrokePath("M8.6 17.8 Q8.2 12.0 11.4 10.6 Q14.0 10.2 14.2 13.4 Q14.0 16.6 12.4 19.4", 1.75f), ChalkStrokePath("M11.2 13.8 Q11.4 16.4 10.0 18.8", 1.7f)),
        "Flag" to listOf(ChalkStrokePath("M6.4 20.4 Q6.2 12.0 6.4 4.2", 1.85f), ChalkStrokePath("M6.6 5.0 Q11.0 4.4 13.4 6.0 Q15.6 7.2 18.6 6.2 L17.6 13.2 Q14.6 14.0 12.4 12.8 Q10.2 11.8 8.4 12.4", 1.85f)),
        "FlashlightOff" to listOf(ChalkStrokePath("M9.8 6.8 Q13.4 6.5 16.8 7.0 L15.1 10.8 L15.0 13.2", 1.85f), ChalkStrokePath("M8.8 11.4 Q9.1 15.4 9.0 19.8 Q11.6 20.4 14.4 19.9", 1.85f), ChalkStrokePath("M4.2 4.2 Q12.0 12.0 19.8 19.8", 1.85f)),
        "FlashlightOn" to listOf(ChalkStrokePath("M7.2 7.0 Q12.0 6.5 16.8 7.0 L15.1 10.8 Q14.8 14.5 14.9 18.2", 1.85f), ChalkStrokePath("M7.2 7.0 L8.9 10.8 Q9.1 15.2 9.0 19.8 Q11.2 20.5 13.6 20.1", 1.85f), ChalkStrokePath("M12.0 13.6 L12.0 14.8", 1.75f), ChalkStrokePath("M12.0 3.0 L12.0 4.5 M7.8 3.8 L8.8 5.0 M16.2 3.8 L15.2 5.0", 1.5f)),
        "Grain" to listOf(ChalkStrokePath("M4.6 8.4 Q10.0 7.6 15.8 8.4 M18.4 8.4 L19.8 8.4", 1.8f), ChalkStrokePath("M4.2 12.4 Q12.0 11.6 19.8 12.4", 1.8f), ChalkStrokePath("M4.6 16.4 L6.4 16.4 M9.0 16.4 Q14.4 15.6 19.6 16.4", 1.8f)),
        "GraphicEq" to listOf(ChalkStrokePath("M4.4 10.0 Q4.2 12.0 4.4 14.0", 1.85f), ChalkStrokePath("M8.2 6.8 Q8.0 12.0 8.2 17.2", 1.85f), ChalkStrokePath("M12.0 3.8 Q11.8 12.0 12.0 20.2", 1.95f), ChalkStrokePath("M15.8 6.8 Q16.0 12.0 15.8 17.2", 1.85f), ChalkStrokePath("M19.6 10.0 Q19.8 12.0 19.6 14.0", 1.85f)),
        "Headphones" to listOf(ChalkStrokePath("M4.4 14.4 Q4.4 5.4 12.0 5.0 Q19.6 5.4 19.6 14.4", 1.85f), ChalkStrokePath("M4.4 14.4 Q4.4 13.0 6.8 13.0 Q8.2 13.2 8.2 16.4 Q8.1 19.4 6.2 19.4 Q4.4 19.3 4.4 17.0", 1.85f), ChalkStrokePath("M19.6 14.4 Q19.6 13.0 17.2 13.0 Q15.8 13.2 15.8 16.4 Q15.9 19.4 17.8 19.4 Q19.5 19.3 19.6 17.2", 1.85f)),
        "Home" to listOf(ChalkStrokePath("M3.2 10.7 Q7.5 6.8 12.0 3.9 Q16.6 6.9 20.8 10.5", 1.85f), ChalkStrokePath("M5.5 11.4 Q5.3 14.9 5.6 18.2", 1.85f), ChalkStrokePath("M18.5 13.4 Q18.6 15.9 18.4 18.2", 1.85f), ChalkStrokePath("M9.7 18.2 Q9.6 14.4 12.0 14.2 Q14.4 14.4 14.3 18.2", 1.7f), ChalkStrokePath("M3.8 20.5 Q12.0 20.1 20.2 20.5", 1.5f), ChalkStrokePath("M7.4 19.6 L6.8 21.3 M16.6 19.6 L17.2 21.3", 1.45f)),
        "HourglassTop" to listOf(ChalkStrokePath("M6.4 3.8 Q12.0 3.5 17.6 3.8 M6.4 20.2 Q12.0 20.5 17.6 20.2", 1.85f), ChalkStrokePath("M7.6 4.0 Q7.8 9.0 12.0 12.0 Q16.2 9.0 16.4 4.0", 1.85f), ChalkStrokePath("M7.6 20.0 Q7.8 15.0 12.0 12.0 Q15.4 14.4 16.2 17.8", 1.85f)),
        "Layers" to listOf(ChalkStrokePath("M12.0 4.2 Q16.0 6.4 19.8 8.8 Q16.0 11.2 12.0 13.4 Q8.0 11.2 4.2 8.8 Q7.2 7.0 10.2 5.2", 1.85f), ChalkStrokePath("M4.4 13.0 Q8.2 15.2 12.0 17.4 Q15.8 15.2 19.6 13.0", 1.8f), ChalkStrokePath("M5.2 16.6 Q8.6 18.6 12.0 20.4 Q15.4 18.6 18.8 16.6", 1.75f)),
        "LightMode" to listOf(ChalkStrokePath("M12.0 7.6 Q16.2 7.7 16.4 12.0 Q16.2 16.3 12.0 16.4 Q7.8 16.2 7.6 12.0 Q7.7 9.2 9.8 8.0", 1.85f), ChalkStrokePath("M12.0 3.0 L12.0 4.8 M12.0 19.2 L12.0 21.0 M3.0 12.0 L4.8 12.0 M19.2 12.0 L21.0 12.0", 1.75f), ChalkStrokePath("M5.6 5.6 L6.9 6.9 M17.1 17.1 L18.4 18.4 M18.4 5.6 L17.1 6.9 M6.9 17.1 L5.6 18.4", 1.65f)),
        "LocalCafe" to listOf(ChalkStrokePath("M5.2 6.6 Q10.6 6.2 16.2 6.6 Q16.4 11.4 15.6 14.2 Q14.6 16.4 10.6 16.4 Q6.6 16.4 5.6 14.2 Q5.2 11.8 5.2 8.6", 1.85f), ChalkStrokePath("M16.4 8.0 Q19.6 8.0 19.6 10.4 Q19.6 12.8 16.2 12.8", 1.8f), ChalkStrokePath("M4.8 19.4 Q11.6 19.8 18.4 19.4", 1.8f)),
        "LocalShipping" to listOf(ChalkStrokePath("M4.0 15.6 L4.2 7.6 Q9.4 7.0 14.2 7.6 L14.2 15.6 L9.6 15.6", 1.85f), ChalkStrokePath("M14.4 10.0 L18.0 10.0 L20.0 13.0 L20.0 15.6 L17.6 15.6", 1.85f), ChalkStrokePath("M6.4 16.4 Q6.4 14.8 8.0 14.8 Q9.6 14.8 9.6 16.4 Q9.6 18.0 8.0 18.0 Q6.4 18.0 6.4 16.4", 1.75f), ChalkStrokePath("M14.4 16.4 Q14.4 14.8 16.0 14.8 Q17.6 14.8 17.6 16.4 Q17.6 18.0 16.0 18.0 Q14.4 18.0 14.4 16.4", 1.75f)),
        "LocationOn" to listOf(ChalkStrokePath("M12.0 20.6 Q6.4 14.8 6.0 10.0 Q5.8 4.4 12.0 4.0 Q18.0 4.3 18.0 10.0 Q17.8 13.4 14.2 17.8", 1.85f), ChalkStrokePath("M10.2 10.0 Q10.2 8.2 12.0 8.2 Q13.8 8.2 13.8 10.0 Q13.8 11.8 12.0 11.8 Q10.2 11.8 10.2 10.0", 1.75f)),
        "Lock" to listOf(ChalkStrokePath("M8.4 10.4 L8.4 7.8 Q8.5 4.2 12.0 4.2 Q15.4 4.2 15.6 7.8 L15.6 8.8", 1.85f), ChalkStrokePath("M17.8 13.0 Q17.9 16.8 17.5 19.2 Q12.0 20.2 6.5 19.2 Q6.0 15.0 6.4 11.0 Q11.2 10.4 16.2 10.8", 1.85f), ChalkStrokePath("M12.0 13.8 L12.0 16.6", 1.7f)),
        "LockOpen" to listOf(ChalkStrokePath("M8.6 10.4 L8.6 7.6 Q8.8 4.0 12.4 4.0 Q15.6 4.1 16.4 6.6", 1.85f), ChalkStrokePath("M17.8 13.0 Q17.9 16.8 17.5 19.2 Q12.0 20.2 6.5 19.2 Q6.0 15.0 6.4 11.0 Q11.2 10.4 16.2 10.8", 1.85f), ChalkStrokePath("M12.0 13.8 L12.0 16.6", 1.7f)),
        "Lyrics" to listOf(ChalkStrokePath("M4.6 6.6 Q10.8 6.2 17.4 6.6", 1.8f), ChalkStrokePath("M4.6 11.2 Q9.8 10.9 14.8 11.2", 1.8f), ChalkStrokePath("M4.6 15.8 Q8.2 15.6 11.2 15.8", 1.8f), ChalkStrokePath("M16.2 18.0 Q16.1 14.4 16.4 12.0 L19.8 11.0", 1.8f), ChalkStrokePath("M13.8 18.4 Q13.9 17.0 15.1 17.0 Q16.3 17.0 16.3 18.3 Q16.2 19.6 15.0 19.6 Q13.9 19.6 13.8 18.4", 1.7f)),
        "MarkChatUnread" to listOf(ChalkStrokePath("M19.8 9.8 Q20.0 13.8 19.6 16.4 Q14.0 17.0 8.2 16.6 L4.2 19.8 L4.4 6.2 Q10.0 5.6 15.2 6.0", 1.85f), ChalkStrokePath("M17.2 5.6 Q17.3 4.2 18.6 4.2 Q19.9 4.2 20.0 5.6 Q19.9 7.0 18.6 7.0 Q17.3 7.0 17.2 5.6", 1.75f)),
        "Mic" to listOf(ChalkStrokePath("M9.4 10.8 Q9.2 7.0 9.4 5.6 Q9.8 3.6 12.0 3.6 Q14.2 3.6 14.6 5.6 Q14.8 8.8 14.4 11.4 Q13.8 13.4 12.0 13.4 Q10.6 13.4 9.8 12.4", 1.85f), ChalkStrokePath("M6.6 11.6 Q6.8 16.6 12.0 16.8 Q16.8 16.6 17.4 12.4", 1.85f), ChalkStrokePath("M12.0 17.0 L12.0 20.2 M9.0 20.4 Q12.0 20.1 15.0 20.4", 1.8f)),
        "MicOff" to listOf(ChalkStrokePath("M9.6 6.4 Q10.0 3.6 12.0 3.6 Q14.2 3.6 14.6 5.6 L14.6 10.6", 1.85f), ChalkStrokePath("M6.8 11.8 Q7.0 16.4 12.0 16.8 Q13.8 16.8 15.2 16.0 M12.0 17.0 L12.0 20.2 M9.0 20.4 L15.0 20.4", 1.8f), ChalkStrokePath("M4.2 4.2 Q12.0 12.0 19.8 19.8", 1.85f)),
        "MusicNote" to listOf(ChalkStrokePath("M10.4 16.8 Q10.2 10.8 10.5 5.4 Q14.4 4.8 18.2 4.0 L18.0 7.6 Q14.5 8.3 11.8 8.8", 1.85f), ChalkStrokePath("M6.0 17.6 Q6.1 15.3 8.4 15.3 Q10.4 15.4 10.4 17.4 Q10.3 19.6 8.1 19.7 Q6.1 19.6 6.0 17.6", 1.85f), ChalkStrokePath("M14.8 18.8 Q17.2 18.5 19.2 18.8", 1.4f)),
        "MyLocation" to listOf(ChalkStrokePath("M12.0 5.6 Q17.8 5.8 18.4 12.0 Q18.2 18.0 12.0 18.4 Q6.0 18.0 5.6 12.0 Q5.8 8.2 9.2 6.2", 1.8f), ChalkStrokePath("M12.0 2.8 L12.0 5.4 M12.0 18.6 L12.0 21.2 M2.8 12.0 L5.4 12.0 M18.6 12.0 L21.2 12.0", 1.8f), ChalkStrokePath("M10.6 12.0 Q10.6 10.6 12.0 10.6 Q13.4 10.6 13.4 12.0 Q13.4 13.4 12.0 13.4 Q10.6 13.4 10.6 12.0", 1.8f)),
        "Navigation" to listOf(ChalkStrokePath("M12.0 3.6 Q15.4 11.4 18.6 19.4 Q15.4 17.8 12.0 16.2 Q8.6 17.8 5.4 19.4 Q8.0 13.0 10.6 7.0", 1.85f)),
        "NightsStay" to listOf(ChalkStrokePath("M14.8 4.4 Q9.4 4.6 7.4 9.6 Q5.6 14.8 10.2 18.4 Q15.0 21.0 19.6 17.2 Q14.4 17.4 12.2 13.4 Q10.6 9.6 13.4 6.2", 1.85f), ChalkStrokePath("M17.8 6.4 L17.8 8.6 M16.7 7.5 L18.9 7.5", 1.5f)),
        "Notifications" to listOf(ChalkStrokePath("M6.4 15.8 Q6.6 10.2 7.5 8.0 Q8.9 5.0 12.0 5.0 Q15.3 5.0 16.6 8.1 Q17.2 10.0 17.5 13.3", 1.85f), ChalkStrokePath("M4.5 16.8 Q12.0 16.3 19.4 16.9", 1.85f), ChalkStrokePath("M10.1 19.4 Q12.0 21.0 13.9 19.3", 1.7f), ChalkStrokePath("M11.1 4.5 Q12.0 3.0 12.9 4.5", 1.6f)),
        "NotificationsActive" to listOf(ChalkStrokePath("M7.2 15.6 Q7.4 10.4 8.2 8.2 Q9.4 5.4 12.0 5.4 Q14.8 5.4 15.9 8.2 Q16.5 10.2 16.8 13.2", 1.85f), ChalkStrokePath("M5.4 16.6 Q12.0 16.1 18.6 16.6 M10.2 19.4 Q12.0 20.8 13.8 19.4", 1.8f), ChalkStrokePath("M4.4 7.6 Q3.4 9.6 3.6 11.8 M19.6 7.6 Q20.6 9.6 20.4 11.8", 1.6f)),
        "NotificationsOff" to listOf(ChalkStrokePath("M7.0 15.6 Q7.2 12.0 7.6 10.2 M10.0 5.6 Q12.2 4.8 14.8 6.2 Q16.4 7.8 16.8 12.4", 1.85f), ChalkStrokePath("M5.0 16.6 Q10.2 16.3 14.2 16.6 M10.2 19.4 Q12.0 20.8 13.8 19.4", 1.8f), ChalkStrokePath("M4.2 4.2 Q12.0 12.0 19.8 19.8", 1.85f)),
        "OpenInFull" to listOf(ChalkStrokePath("M14.2 4.2 Q17.0 4.0 19.8 4.2 L19.8 9.8", 1.85f), ChalkStrokePath("M19.4 4.6 Q16.2 7.8 13.4 10.6", 1.85f), ChalkStrokePath("M9.8 19.8 Q7.0 20.0 4.2 19.8 L4.2 14.2", 1.85f), ChalkStrokePath("M4.6 19.4 Q7.8 16.2 10.6 13.4", 1.85f)),
        "OpenInNew" to listOf(ChalkStrokePath("M18.4 13.4 L18.4 18.6 Q12.0 19.4 5.4 18.6 Q4.8 12.2 5.4 5.6 L10.6 5.6", 1.85f), ChalkStrokePath("M14.4 4.4 L19.6 4.4 L19.6 9.6 M11.6 12.4 Q15.4 8.6 19.2 4.8", 1.85f)),
        "Palette" to listOf(ChalkStrokePath("M12.2 3.4 Q18.8 3.6 20.4 9.2 Q21.2 13.4 16.8 13.8 Q14.4 14.0 14.6 16.4 Q14.8 19.8 11.4 20.4 Q5.2 20.6 3.6 14.6 Q2.6 8.8 6.8 5.2 Q8.4 3.9 10.4 3.6", 1.85f), ChalkStrokePath("M7.6 11.2 L7.7 11.2 M10.2 7.8 L10.3 7.8 M14.4 7.8 L14.5 7.8 M16.8 10.6 L16.9 10.6", 2.3f)),
        "Password" to listOf(ChalkStrokePath("M4.4 12.0 Q4.6 8.6 8.0 8.4 Q11.4 8.6 11.6 12.0 Q11.4 15.4 8.0 15.6 Q5.4 15.4 4.6 13.4", 1.85f), ChalkStrokePath("M11.8 12.0 Q15.8 11.8 19.8 12.0 M16.4 12.2 L16.4 15.4 M19.2 12.2 L19.2 14.8", 1.85f)),
        "Pause" to listOf(ChalkStrokePath("M8.2 7.6 Q8.0 12.8 8.3 18.2", 1.95f), ChalkStrokePath("M6.9 5.3 Q6.9 4.1 8.2 4.1 Q9.5 4.1 9.5 5.3 Q9.5 6.4 8.2 6.4 Q7.1 6.4 6.9 5.6", 1.5f), ChalkStrokePath("M15.8 7.6 Q16.0 12.8 15.7 18.2", 1.95f), ChalkStrokePath("M14.5 5.3 Q14.5 4.1 15.8 4.1 Q17.1 4.1 17.1 5.3 Q17.1 6.4 15.8 6.4 Q14.7 6.4 14.5 5.6", 1.5f), ChalkStrokePath("M5.6 19.8 Q8.2 19.5 10.6 19.8 M13.4 19.8 Q15.8 19.5 18.4 19.8", 1.45f)),
        "PauseCircleOutline" to listOf(ChalkStrokePath("M12.0 3.2 Q19.2 3.3 20.6 10.6 Q21.2 16.4 16.2 19.8 Q10.0 21.8 5.2 17.8 Q2.4 13.0 4.6 7.4 Q6.4 4.3 9.6 3.5", 1.8f), ChalkStrokePath("M9.8 8.6 Q9.6 12.0 9.8 15.4 M14.2 8.6 Q14.4 12.0 14.2 15.4", 1.85f)),
        "Person" to listOf(ChalkStrokePath("M8.8 7.8 Q9.0 4.4 12.0 4.4 Q15.0 4.4 15.2 7.8 Q15.0 11.0 12.0 11.0 Q9.6 11.0 9.0 9.4", 1.85f), ChalkStrokePath("M4.8 19.8 Q5.4 14.6 12.0 14.4 Q18.6 14.6 19.2 19.8", 1.85f)),
        "PhoneAndroid" to listOf(ChalkStrokePath("M6.8 4.4 Q10.0 3.7 13.2 4.4 Q13.8 7.6 13.6 11.4", 1.85f), ChalkStrokePath("M13.0 14.3 Q10.0 14.9 6.8 14.3 Q6.2 9.6 6.8 4.4", 1.85f), ChalkStrokePath("M10.0 14.9 Q10.1 17.7 10.0 20.2", 1.85f), ChalkStrokePath("M5.2 20.4 Q10.2 20.0 18.8 20.4", 1.65f), ChalkStrokePath("M8.8 7.5 Q8.8 6.3 10.0 6.3 Q11.2 6.3 11.2 7.5 Q11.2 8.7 10.0 8.7 Q8.8 8.7 8.8 7.5", 1.55f), ChalkStrokePath("M8.8 11.6 Q10.0 11.1 11.2 11.6", 1.7f), ChalkStrokePath("M13.8 8.4 Q16.6 7.3 19.8 5.6", 1.85f), ChalkStrokePath("M16.2 7.2 L16.2 14.6", 1.5f)),
        "PhotoCamera" to listOf(ChalkStrokePath("M20.2 10.4 Q20.4 14.8 20.0 18.6 Q12.0 19.4 4.0 18.6 Q3.6 13.0 4.0 7.6 L7.6 7.6 L9.4 5.0 L14.6 5.0 L16.4 7.6 L18.6 7.6", 1.85f), ChalkStrokePath("M9.0 13.2 Q9.2 10.2 12.0 10.2 Q14.8 10.2 15.0 13.2 Q14.8 16.2 12.0 16.2 Q9.8 16.2 9.2 14.6", 1.8f)),
        "PictureInPictureAlt" to listOf(ChalkStrokePath("M20.2 9.0 Q20.4 14.2 20.0 18.6 Q12.0 19.4 4.0 18.6 Q3.6 12.0 4.0 5.4 Q11.4 4.8 18.2 5.4", 1.85f), ChalkStrokePath("M12.2 11.4 Q14.8 11.2 17.4 11.4 L17.4 15.8 L12.2 15.8 L12.2 13.2", 1.75f)),
        "PlayArrow" to listOf(ChalkStrokePath("M7.0 5.6 Q7.4 4.5 8.6 5.1 Q14.3 8.0 18.8 11.2 Q19.6 11.9 18.7 12.7 Q14.1 16.1 8.5 18.8 Q7.3 19.4 7.0 18.3", 1.85f), ChalkStrokePath("M6.8 8.6 Q6.6 12.0 6.8 15.6", 1.85f), ChalkStrokePath("M3.2 10.2 Q4.1 10.1 4.8 10.2 M2.8 13.8 Q3.8 13.7 4.7 13.8", 1.45f)),
        "PlayCircleOutline" to listOf(ChalkStrokePath("M12.0 3.2 Q19.2 3.3 20.6 10.6 Q21.2 16.4 16.2 19.8 Q10.0 21.8 5.2 17.8 Q2.4 13.0 4.6 7.4 Q6.4 4.3 9.6 3.5", 1.8f), ChalkStrokePath("M10.1 8.8 Q13.4 10.5 15.8 12.0 Q13.3 13.6 10.1 15.2 L10.0 10.8", 1.8f)),
        "PrivacyTip" to listOf(ChalkStrokePath("M12.0 3.2 Q15.8 4.8 19.2 5.6 Q19.2 11.4 17.4 15.4", 1.85f), ChalkStrokePath("M15.8 17.8 Q14.0 19.6 12.0 20.8 Q6.4 18.2 4.8 12.2 Q4.6 8.8 4.8 5.6 Q8.2 4.8 12.0 3.2", 1.85f), ChalkStrokePath("M12.0 11.2 L12.0 15.4 M12.0 8.2 L12.0 8.4", 1.85f)),
        "PushPin" to listOf(ChalkStrokePath("M8.6 4.4 Q12.0 4.0 15.4 4.4 M9.4 4.8 L9.0 10.4 Q6.8 11.6 6.4 13.8 Q12.0 14.2 17.6 13.8 Q17.2 11.6 15.0 10.4 L14.6 6.8", 1.85f), ChalkStrokePath("M12.0 14.2 Q11.8 17.4 12.0 20.4", 1.85f)),
        "QueueMusic" to listOf(ChalkStrokePath("M3.8 6.8 Q8.6 6.5 13.4 6.8 M3.8 11.2 Q8.4 10.9 13.0 11.2 M3.8 15.6 Q7.4 15.4 10.6 15.6", 1.8f), ChalkStrokePath("M16.8 16.6 Q16.7 11.6 16.9 7.2 Q18.8 6.8 20.6 6.4", 1.85f), ChalkStrokePath("M13.6 17.2 Q13.7 15.5 15.3 15.5 Q16.8 15.5 16.8 17.1 Q16.7 18.8 15.1 18.8 Q13.7 18.8 13.6 17.2", 1.8f)),
        "Refresh" to listOf(ChalkStrokePath("M19.2 12.0 Q19.2 18.2 12.4 19.4 Q6.4 19.6 4.8 13.8 Q3.8 8.0 8.8 5.2 Q13.6 3.4 17.8 6.8", 1.85f), ChalkStrokePath("M15.4 7.6 L18.6 7.4 L18.4 4.2", 1.85f)),
        "Repeat" to listOf(ChalkStrokePath("M4.2 11.4 Q4.0 6.4 9.2 6.4 Q14.2 6.1 18.8 6.4", 1.85f), ChalkStrokePath("M16.2 3.8 Q17.8 5.1 19.4 6.4 Q17.8 7.7 16.2 9.0", 1.8f), ChalkStrokePath("M19.8 12.6 Q20.0 17.6 14.8 17.6 Q9.8 17.9 5.2 17.6", 1.85f), ChalkStrokePath("M7.8 15.0 Q6.2 16.3 4.6 17.6 Q6.2 18.9 7.8 20.2", 1.8f), ChalkStrokePath("M10.4 5.1 L10.0 7.7 M13.8 16.3 L13.4 18.9", 1.4f)),
        "Reply" to listOf(ChalkStrokePath("M9.6 7.0 Q7.0 9.4 4.6 11.6 Q7.1 13.8 9.6 16.2", 1.85f), ChalkStrokePath("M5.4 11.6 Q12.8 11.2 16.4 13.2 Q18.6 14.6 19.2 18.0", 1.85f)),
        "Restore" to listOf(ChalkStrokePath("M5.2 12.0 Q5.2 18.2 12.0 19.4 Q18.0 19.4 19.4 13.4 Q20.0 7.6 14.8 5.0 Q10.0 3.6 6.2 7.0", 1.85f), ChalkStrokePath("M5.4 4.4 L5.4 7.6 L8.6 7.6", 1.85f), ChalkStrokePath("M12.0 8.8 L12.0 12.6 L14.8 14.2", 1.7f)),
        "Schedule" to listOf(ChalkStrokePath("M12.0 3.4 Q19.0 3.6 20.4 10.6 Q21.0 16.6 16.0 19.8 Q9.8 21.6 5.2 17.4 Q2.4 12.6 4.8 7.0 Q6.6 4.3 9.8 3.6", 1.85f), ChalkStrokePath("M12.0 7.6 L12.0 12.4 L15.6 14.4", 1.8f)),
        "ScreenRotation" to listOf(ChalkStrokePath("M9.8 4.6 Q12.4 7.2 19.2 14.0 Q16.6 16.6 14.0 19.2 Q7.2 12.4 4.6 9.8 Q6.4 8.0 8.2 6.2", 1.85f), ChalkStrokePath("M16.2 3.8 Q19.6 5.4 20.4 9.0 M7.8 20.2 Q4.4 18.6 3.6 15.0", 1.7f)),
        "Screenshot" to listOf(ChalkStrokePath("M17.2 7.2 Q17.4 13.6 17.0 20.0 Q12.0 20.6 7.0 20.0 Q6.6 12.0 7.0 4.0 Q11.4 3.4 15.6 4.0", 1.85f), ChalkStrokePath("M9.6 9.4 L9.6 7.6 L11.4 7.6 M14.4 14.6 L14.4 16.4 L12.6 16.4", 1.65f)),
        "Search" to listOf(ChalkStrokePath("M10.8 4.4 Q16.6 4.6 17.0 10.8 Q16.8 16.4 10.8 17.0 Q5.0 16.6 4.4 10.8 Q4.6 7.2 8.0 5.0", 1.85f), ChalkStrokePath("M15.4 15.4 Q17.6 17.6 19.8 19.8", 1.9f)),
        "Security" to listOf(ChalkStrokePath("M12.0 3.2 Q15.8 4.8 19.2 5.6 Q19.2 11.2 17.6 15.2", 1.85f), ChalkStrokePath("M15.8 17.8 Q14.0 19.6 12.0 20.8 Q6.4 18.2 4.8 12.2 Q4.6 8.8 4.8 5.6 Q8.2 4.8 12.0 3.2", 1.85f)),
        "SelfImprovement" to listOf(ChalkStrokePath("M10.4 5.4 Q10.5 3.6 12.0 3.6 Q13.5 3.6 13.6 5.4 Q13.5 7.0 12.0 7.0 Q10.6 7.0 10.4 5.4", 1.8f), ChalkStrokePath("M12.0 8.6 Q12.0 12.0 12.0 15.4 M6.4 13.2 Q9.2 10.8 12.0 10.8 Q14.8 10.8 17.6 13.2", 1.85f), ChalkStrokePath("M5.4 18.8 Q9.2 16.8 12.0 17.2 Q14.8 16.8 18.6 18.8 Q15.2 20.2 12.0 19.8 Q8.8 20.2 6.8 19.4", 1.8f)),
        "Send" to listOf(ChalkStrokePath("M4.2 5.2 Q12.0 8.4 19.8 12.0 Q12.0 15.6 4.2 18.8 Q5.4 15.2 6.4 12.0 Q5.6 9.8 5.0 7.6", 1.85f), ChalkStrokePath("M6.6 12.0 Q10.0 11.8 12.8 12.0", 1.7f)),
        "Settings" to listOf(ChalkStrokePath("M12.0 8.6 Q15.2 8.7 15.4 12.0 Q15.2 15.3 12.0 15.4 Q8.8 15.2 8.6 12.0 Q8.8 9.8 10.4 9.0", 1.8f), ChalkStrokePath("M12.0 3.6 L12.0 5.8 M12.0 18.2 L12.0 20.4 M3.6 12.0 L5.8 12.0 M18.2 12.0 L20.4 12.0", 1.85f), ChalkStrokePath("M6.0 6.0 L7.6 7.6 M16.4 16.4 L18.0 18.0 M18.0 6.0 L16.4 7.6 M7.6 16.4 L6.0 18.0", 1.8f)),
        "Shield" to listOf(ChalkStrokePath("M12.0 3.2 Q15.8 4.8 19.2 5.6 Q19.2 11.2 17.6 15.2", 1.85f), ChalkStrokePath("M15.8 17.8 Q14.0 19.6 12.0 20.8 Q6.4 18.2 4.8 12.2 Q4.6 8.8 4.8 5.6 Q8.2 4.8 12.0 3.2", 1.85f)),
        "Shuffle" to listOf(ChalkStrokePath("M3.2 7.2 Q8.8 7.0 12.0 12.0 Q15.2 17.0 19.6 16.8", 1.85f), ChalkStrokePath("M3.2 16.8 Q7.2 17.0 9.6 14.4", 1.85f), ChalkStrokePath("M14.2 9.6 Q16.6 7.0 19.6 7.2", 1.85f), ChalkStrokePath("M17.0 4.6 Q18.6 5.9 20.2 7.2 Q18.6 8.5 17.0 9.8", 1.8f), ChalkStrokePath("M17.0 14.2 Q18.6 15.5 20.2 16.8 Q18.6 18.1 17.0 19.4", 1.8f), ChalkStrokePath("M5.4 5.8 L5.0 8.6 M5.4 15.4 L5.0 18.2", 1.4f)),
        "SignalCellularAlt" to listOf(ChalkStrokePath("M5.8 19.4 Q5.6 17.0 5.8 15.0", 2f), ChalkStrokePath("M10.0 19.4 Q9.8 15.0 10.0 11.6", 2f), ChalkStrokePath("M14.2 19.4 Q14.0 13.4 14.2 8.4", 2f), ChalkStrokePath("M18.4 19.4 Q18.2 12.0 18.4 5.0", 2f)),
        "SkipNext" to listOf(ChalkStrokePath("M18.4 5.8 Q18.6 12.0 18.4 18.2", 1.95f), ChalkStrokePath("M16.8 18.4 Q18.4 18.1 19.8 18.4", 1.45f), ChalkStrokePath("M6.8 6.0 Q7.2 5.1 8.2 5.6 Q11.8 8.2 15.0 11.4 Q15.7 12.0 15.0 12.6 Q11.8 15.8 8.2 18.4 Q7.2 18.9 6.8 18.0", 1.85f), ChalkStrokePath("M6.6 8.8 Q6.4 12.0 6.6 15.2", 1.8f), ChalkStrokePath("M3.0 10.4 Q3.6 10.3 4.4 10.4 M2.8 13.6 Q3.5 13.5 4.2 13.6", 1.4f)),
        "SkipPrevious" to listOf(ChalkStrokePath("M5.6 5.8 Q5.4 12.0 5.6 18.2", 1.95f), ChalkStrokePath("M4.2 18.4 Q5.6 18.1 7.2 18.4", 1.45f), ChalkStrokePath("M17.2 6.0 Q16.8 5.1 15.8 5.6 Q12.2 8.2 9.0 11.4 Q8.3 12.0 9.0 12.6 Q12.2 15.8 15.8 18.4 Q16.8 18.9 17.2 18.0", 1.85f), ChalkStrokePath("M17.4 8.8 Q17.6 12.0 17.4 15.2", 1.8f), ChalkStrokePath("M19.6 10.4 Q20.4 10.3 21.0 10.4 M19.8 13.6 Q20.5 13.5 21.2 13.6", 1.4f)),
        "Snooze" to listOf(ChalkStrokePath("M12.0 5.4 Q17.6 5.6 18.8 11.4 Q19.4 16.6 14.6 19.4 Q9.4 20.8 5.8 16.6 Q3.8 12.0 6.8 7.6 Q8.2 6.0 10.2 5.6", 1.8f), ChalkStrokePath("M4.2 6.2 Q5.8 4.4 7.6 3.6 M19.8 6.2 Q18.2 4.4 16.4 3.6", 1.8f), ChalkStrokePath("M9.8 10.4 L14.2 10.4 L9.8 15.2 L14.2 15.2", 1.7f)),
        "Speed" to listOf(ChalkStrokePath("M4.6 17.4 Q3.4 12.4 6.2 8.2 Q9.8 4.4 15.0 5.8 Q19.4 7.4 19.8 13.0 Q19.8 15.4 18.8 17.4", 1.85f), ChalkStrokePath("M12.0 15.6 Q14.2 12.6 16.4 9.6", 1.85f), ChalkStrokePath("M10.8 16.0 Q12.0 14.8 13.2 16.0 Q12.0 17.2 10.8 16.0", 1.75f)),
        "Straight" to listOf(ChalkStrokePath("M12.0 20.0 Q11.8 12.6 12.0 5.0", 1.85f), ChalkStrokePath("M8.4 8.6 Q10.2 6.6 12.0 4.6 Q13.8 6.6 15.6 8.6", 1.85f)),
        "Swipe" to listOf(ChalkStrokePath("M4.2 7.2 Q8.8 5.2 14.0 5.4 Q17.2 5.6 19.8 7.0", 1.75f), ChalkStrokePath("M17.2 4.6 L19.9 7.0 L17.0 9.0", 1.75f), ChalkStrokePath("M10.4 15.4 L10.4 9.8 Q10.5 8.4 11.9 8.4 Q13.3 8.5 13.3 10.0 L13.3 13.4 Q16.6 13.6 17.8 14.8 Q18.8 16.8 17.4 19.8 L9.8 19.8 Q7.6 17.6 6.4 15.2 Q7.8 14.2 9.2 15.2", 1.85f)),
        "Sync" to listOf(ChalkStrokePath("M19.2 12.0 Q19.2 18.2 12.4 19.4 Q6.4 19.6 4.8 13.8 Q3.8 8.0 8.8 5.2 Q13.6 3.4 17.8 6.8", 1.85f), ChalkStrokePath("M15.4 7.6 L18.6 7.4 L18.4 4.2", 1.85f)),
        "Terminal" to listOf(ChalkStrokePath("M20.2 8.8 Q20.4 13.8 20.0 18.4 Q12.0 19.2 4.0 18.4 Q3.6 12.0 4.0 5.6 Q11.4 5.0 18.2 5.6", 1.85f), ChalkStrokePath("M7.2 9.4 L10.4 12.0 L7.2 14.6 M12.2 15.0 L16.4 15.0", 1.8f)),
        "Thunderstorm" to listOf(ChalkStrokePath("M6.8 13.6 Q4.0 13.4 4.0 10.6 Q4.1 8.0 6.8 7.8 Q7.8 4.4 12.0 4.4 Q15.6 4.5 16.6 7.8 Q19.6 8.2 19.6 10.8 Q19.5 13.4 16.8 13.6", 1.8f), ChalkStrokePath("M12.6 13.4 L10.2 17.2 L13.4 17.2 L11.4 20.6", 1.8f)),
        "Timer" to listOf(ChalkStrokePath("M9.4 3.4 Q12.0 3.1 14.6 3.4", 1.85f), ChalkStrokePath("M12.0 6.2 Q17.6 6.4 18.8 11.8 Q19.4 16.8 14.8 19.6 Q9.4 21.0 5.8 16.8 Q3.8 12.2 6.8 8.0 Q8.2 6.7 10.2 6.3", 1.85f), ChalkStrokePath("M12.0 13.0 L12.0 9.4 M17.6 7.4 L19.2 5.8", 1.8f)),
        "TouchApp" to listOf(ChalkStrokePath("M7.4 10.4 Q6.4 6.6 9.8 4.6 Q13.4 3.4 15.8 6.4 Q16.6 8.2 15.8 10.2", 1.65f), ChalkStrokePath("M10.4 15.8 L10.4 8.6 Q10.6 7.2 11.9 7.2 Q13.2 7.3 13.2 8.8 L13.2 13.2 Q16.4 13.6 17.6 15.0 Q18.4 17.2 17.0 20.0 L9.8 20.0 Q7.6 17.6 6.8 15.4 Q8.2 14.4 9.6 15.4", 1.85f)),
        "TrainBadge" to listOf(ChalkStrokePath("M6.4 14.8 Q6.2 7.2 7.2 5.4 Q12.0 4.2 16.8 5.4 Q17.6 7.4 17.6 12.6", 1.85f), ChalkStrokePath("M6.6 16.4 Q12.0 17.1 17.4 16.4", 1.85f), ChalkStrokePath("M8.6 9.8 Q12.0 9.5 15.4 9.8", 1.55f), ChalkStrokePath("M9.0 13.4 L9.2 13.4 M14.8 13.4 L15.0 13.4", 2.3f), ChalkStrokePath("M8.2 17.8 L6.2 20.6 M15.8 17.8 L17.8 20.6", 1.6f)),
        "Tune" to listOf(ChalkStrokePath("M3.4 17.8 Q4.1 7.2 12.2 6.8 Q19.7 7.1 20.6 15.8", 1.85f), ChalkStrokePath("M7.2 17.6 Q7.9 10.8 12.2 10.6 Q16.6 10.8 17.1 17.1", 1.7f), ChalkStrokePath("M10.2 17.5 Q10.6 14.3 12.3 14.3 Q13.9 14.4 14.1 17.0", 1.55f), ChalkStrokePath("M18.6 4.0 L18.6 6.4 M17.4 5.2 L19.8 5.2", 1.45f)),
        "TurnLeft" to listOf(ChalkStrokePath("M16.0 19.8 Q16.2 15.0 16.0 11.2 Q15.8 9.4 13.6 9.4 L5.4 9.4", 1.85f), ChalkStrokePath("M8.6 6.2 Q6.8 7.8 5.0 9.4 Q6.8 11.0 8.6 12.6", 1.85f)),
        "TurnRight" to listOf(ChalkStrokePath("M8.0 19.8 Q7.8 15.0 8.0 11.2 Q8.2 9.4 10.4 9.4 L18.6 9.4", 1.85f), ChalkStrokePath("M15.4 6.2 Q17.2 7.8 19.0 9.4 Q17.2 11.0 15.4 12.6", 1.85f)),
        "UTurnLeft" to listOf(ChalkStrokePath("M16.4 19.8 L16.4 9.6 Q16.2 4.8 12.0 4.8 Q7.8 4.8 7.6 9.6 L7.6 15.6", 1.85f), ChalkStrokePath("M4.8 13.0 Q6.2 14.6 7.6 16.2 Q9.0 14.6 10.4 13.0", 1.85f)),
        "Upload" to listOf(ChalkStrokePath("M12.0 15.6 Q11.8 10.0 12.0 4.8", 1.85f), ChalkStrokePath("M7.8 8.6 Q9.8 6.6 12.0 4.6 Q14.2 6.6 16.2 8.6", 1.85f), ChalkStrokePath("M5.2 19.2 Q12.0 19.6 18.8 19.2", 1.85f)),
        "VerifiedUser" to listOf(ChalkStrokePath("M12.0 3.2 Q15.8 4.8 19.2 5.6 Q19.2 11.4 17.4 15.4", 1.85f), ChalkStrokePath("M15.8 17.8 Q14.0 19.6 12.0 20.8 Q6.4 18.2 4.8 12.2 Q4.6 8.8 4.8 5.6 Q8.2 4.8 12.0 3.2", 1.85f), ChalkStrokePath("M9.0 12.2 Q10.4 13.6 11.4 14.6 Q13.4 12.0 15.6 9.6", 1.75f)),
        "Vibration" to listOf(ChalkStrokePath("M15.8 8.0 Q16.0 13.4 15.6 19.0 Q12.0 19.4 8.4 19.0 Q8.0 12.0 8.4 5.0 Q11.4 4.6 14.4 5.0", 1.85f), ChalkStrokePath("M5.2 8.2 Q4.8 12.0 5.2 15.8 M2.8 10.2 L2.8 13.8 M18.8 8.2 Q19.2 12.0 18.8 15.8 M21.2 10.2 L21.2 13.8", 1.7f)),
        "Visibility" to listOf(ChalkStrokePath("M3.2 12.0 Q7.2 6.4 12.0 6.4 Q16.8 6.4 20.8 12.0 Q17.6 16.6 13.6 17.4", 1.85f), ChalkStrokePath("M10.4 17.4 Q6.4 16.8 3.2 12.0", 1.85f), ChalkStrokePath("M9.8 12.0 Q9.9 9.8 12.0 9.8 Q14.1 9.8 14.2 12.0 Q14.1 14.2 12.0 14.2 Q9.9 14.2 9.8 12.0", 1.8f)),
        "VisibilityOff" to listOf(ChalkStrokePath("M9.8 6.8 Q15.4 5.8 20.8 12.0 Q19.0 14.6 16.8 16.0", 1.85f), ChalkStrokePath("M13.6 17.2 Q8.0 18.2 3.2 12.0 Q4.8 9.8 6.8 8.4", 1.85f), ChalkStrokePath("M4.2 4.2 Q12.0 12.0 19.8 19.8", 1.85f)),
        "VolumeOff" to listOf(ChalkStrokePath("M4.2 10.0 Q4.0 12.0 4.2 14.0 L7.6 14.0 L12.0 17.8 L12.0 13.6 M12.0 8.6 L12.0 6.2 L9.8 8.0", 1.85f), ChalkStrokePath("M4.0 4.0 Q12.0 12.0 20.0 20.0", 1.85f)),
        "VolumeUp" to listOf(ChalkStrokePath("M4.2 10.0 Q4.0 12.0 4.2 14.0 L7.6 14.0 L12.0 17.8 L12.0 6.2 L7.6 10.0 L5.8 10.0", 1.85f), ChalkStrokePath("M15.4 9.2 Q17.2 12.0 15.4 14.8", 1.8f), ChalkStrokePath("M18.0 6.6 Q21.2 12.0 18.0 17.4", 1.75f)),
        "WarningAmber" to listOf(ChalkStrokePath("M11.2 4.6 Q12.0 3.4 12.8 4.6 Q16.4 11.4 20.0 18.4 Q20.4 19.4 19.2 19.6 Q12.0 20.0 4.8 19.6 Q3.6 19.4 4.0 18.4 Q6.8 13.0 9.8 7.2", 1.85f), ChalkStrokePath("M12.0 10.2 L12.0 14.0 M12.0 16.8 L12.0 17.0", 1.9f)),
        "WaterDrop" to listOf(ChalkStrokePath("M12.0 3.8 Q16.8 9.8 17.6 13.8 Q18.0 18.6 13.6 19.8 Q8.6 20.6 6.8 16.4 Q5.6 12.6 9.8 6.8", 1.85f), ChalkStrokePath("M9.6 14.8 Q9.8 16.6 11.4 17.2", 1.5f)),
        "WbSunny" to listOf(ChalkStrokePath("M12.0 7.6 Q16.2 7.7 16.4 12.0 Q16.2 16.3 12.0 16.4 Q7.8 16.2 7.6 12.0 Q7.7 9.2 9.8 8.0", 1.85f), ChalkStrokePath("M12.0 3.0 L12.0 4.8 M12.0 19.2 L12.0 21.0 M3.0 12.0 L4.8 12.0 M19.2 12.0 L21.0 12.0", 1.75f), ChalkStrokePath("M5.6 5.6 L6.9 6.9 M17.1 17.1 L18.4 18.4 M18.4 5.6 L17.1 6.9 M6.9 17.1 L5.6 18.4", 1.65f)),
        "Widgets" to listOf(ChalkStrokePath("M4.2 7.6 Q4.1 4.3 7.2 4.2 Q9.9 4.2 10.0 7.0 L10.0 9.1", 1.85f), ChalkStrokePath("M4.3 9.5 Q5.0 10.2 7.8 10.1", 1.85f), ChalkStrokePath("M15.8 4.2 Q19.7 4.1 19.8 7.3 Q19.9 10.1 16.8 10.1 L14.1 10.0", 1.85f), ChalkStrokePath("M14.0 7.6 L14.0 6.1", 1.85f), ChalkStrokePath("M4.2 14.4 Q4.2 13.9 7.2 13.9 Q10.0 14.0 10.0 16.9 Q9.9 19.8 7.0 19.8 Q4.4 19.7 4.2 17.3", 1.85f), ChalkStrokePath("M14.0 16.3 Q14.0 13.9 17.0 13.9 Q19.9 14.0 19.8 17.0 Q19.7 19.9 16.3 19.8", 1.85f), ChalkStrokePath("M10.9 16.9 Q12.0 16.7 13.1 16.9", 1.5f)),
        "Wifi" to listOf(ChalkStrokePath("M3.3 9.6 Q8.2 5.4 14.2 6.2", 1.85f), ChalkStrokePath("M16.7 7.1 Q18.8 8.0 20.6 9.6", 1.85f), ChalkStrokePath("M6.6 13.0 Q12.0 8.9 17.4 13.0", 1.8f), ChalkStrokePath("M9.7 16.2 Q12.0 14.3 14.3 16.2", 1.75f), ChalkStrokePath("M11.6 19.3 Q12.0 18.7 12.4 19.3 Q12.0 19.9 11.6 19.3", 1.8f))
    )

    private fun buildVector(name: String): ImageVector {
        val specs = allIconSpecs[name] ?: allIconSpecs["AutoAwesome"]!!
        val builder = ImageVector.Builder(
            name = "Chalk_$name",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        )
        val parser = PathParser()
        for (stroke in specs) {
            val nodes = parser.parsePathString(stroke.d).toNodes()
            builder.addPath(
                pathData = nodes,
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = stroke.strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                strokeLineMiter = 4f
            )
        }
        return builder.build()
    }

    fun byName(name: String): ImageVector = cache.getOrPut(name) { buildVector(name) }

    val AcUnit: ImageVector get() = byName("AcUnit")
    val AccessibilityNew: ImageVector get() = byName("AccessibilityNew")
    val Add: ImageVector get() = byName("Add")
    val Alarm: ImageVector get() = byName("Alarm")
    val Animation: ImageVector get() = byName("Animation")
    val AppBlocking: ImageVector get() = byName("AppBlocking")
    val Apps: ImageVector get() = byName("Apps")
    val AutoAwesome: ImageVector get() = byName("AutoAwesome")
    val BatteryChargingFull: ImageVector get() = byName("BatteryChargingFull")
    val BatteryStd: ImageVector get() = byName("BatteryStd")
    val Bedtime: ImageVector get() = byName("Bedtime")
    val Block: ImageVector get() = byName("Block")
    val Bluetooth: ImageVector get() = byName("Bluetooth")
    val BlurOn: ImageVector get() = byName("BlurOn")
    val Bolt: ImageVector get() = byName("Bolt")
    val BrightnessAuto: ImageVector get() = byName("BrightnessAuto")
    val BrightnessHigh: ImageVector get() = byName("BrightnessHigh")
    val Calculate: ImageVector get() = byName("Calculate")
    val CalendarMonth: ImageVector get() = byName("CalendarMonth")
    val Call: ImageVector get() = byName("Call")
    val CallEnd: ImageVector get() = byName("CallEnd")
    val CameraFront: ImageVector get() = byName("CameraFront")
    val Check: ImageVector get() = byName("Check")
    val CheckCircle: ImageVector get() = byName("CheckCircle")
    val ChevronLeft: ImageVector get() = byName("ChevronLeft")
    val ChevronRight: ImageVector get() = byName("ChevronRight")
    val CleaningServices: ImageVector get() = byName("CleaningServices")
    val Close: ImageVector get() = byName("Close")
    val Cloud: ImageVector get() = byName("Cloud")
    val CloudSync: ImageVector get() = byName("CloudSync")
    val CloudUpload: ImageVector get() = byName("CloudUpload")
    val Contactless: ImageVector get() = byName("Contactless")
    val ContentCopy: ImageVector get() = byName("ContentCopy")
    val CreditCard: ImageVector get() = byName("CreditCard")
    val DarkMode: ImageVector get() = byName("DarkMode")
    val DashboardCustomize: ImageVector get() = byName("DashboardCustomize")
    val DeleteForever: ImageVector get() = byName("DeleteForever")
    val DeleteOutline: ImageVector get() = byName("DeleteOutline")
    val DeliveryDining: ImageVector get() = byName("DeliveryDining")
    val DeveloperMode: ImageVector get() = byName("DeveloperMode")
    val DirectionsCar: ImageVector get() = byName("DirectionsCar")
    val DoneAll: ImageVector get() = byName("DoneAll")
    val Download: ImageVector get() = byName("Download")
    val Downloading: ImageVector get() = byName("Downloading")
    val EventAvailable: ImageVector get() = byName("EventAvailable")
    val EventNote: ImageVector get() = byName("EventNote")
    val ExpandMore: ImageVector get() = byName("ExpandMore")
    val Favorite: ImageVector get() = byName("Favorite")
    val FavoriteBorder: ImageVector get() = byName("FavoriteBorder")
    val FilterDrama: ImageVector get() = byName("FilterDrama")
    val FilterList: ImageVector get() = byName("FilterList")
    val Fingerprint: ImageVector get() = byName("Fingerprint")
    val Flag: ImageVector get() = byName("Flag")
    val FlashlightOff: ImageVector get() = byName("FlashlightOff")
    val FlashlightOn: ImageVector get() = byName("FlashlightOn")
    val Grain: ImageVector get() = byName("Grain")
    val GraphicEq: ImageVector get() = byName("GraphicEq")
    val Headphones: ImageVector get() = byName("Headphones")
    val Home: ImageVector get() = byName("Home")
    val HourglassTop: ImageVector get() = byName("HourglassTop")
    val Layers: ImageVector get() = byName("Layers")
    val LightMode: ImageVector get() = byName("LightMode")
    val LocalCafe: ImageVector get() = byName("LocalCafe")
    val LocalShipping: ImageVector get() = byName("LocalShipping")
    val LocationOn: ImageVector get() = byName("LocationOn")
    val Lock: ImageVector get() = byName("Lock")
    val LockOpen: ImageVector get() = byName("LockOpen")
    val Lyrics: ImageVector get() = byName("Lyrics")
    val MarkChatUnread: ImageVector get() = byName("MarkChatUnread")
    val Mic: ImageVector get() = byName("Mic")
    val MicOff: ImageVector get() = byName("MicOff")
    val MusicNote: ImageVector get() = byName("MusicNote")
    val MyLocation: ImageVector get() = byName("MyLocation")
    val Navigation: ImageVector get() = byName("Navigation")
    val NightsStay: ImageVector get() = byName("NightsStay")
    val Notifications: ImageVector get() = byName("Notifications")
    val NotificationsActive: ImageVector get() = byName("NotificationsActive")
    val NotificationsOff: ImageVector get() = byName("NotificationsOff")
    val OpenInFull: ImageVector get() = byName("OpenInFull")
    val OpenInNew: ImageVector get() = byName("OpenInNew")
    val Palette: ImageVector get() = byName("Palette")
    val Password: ImageVector get() = byName("Password")
    val Pause: ImageVector get() = byName("Pause")
    val PauseCircleOutline: ImageVector get() = byName("PauseCircleOutline")
    val Person: ImageVector get() = byName("Person")
    val PhoneAndroid: ImageVector get() = byName("PhoneAndroid")
    val PhotoCamera: ImageVector get() = byName("PhotoCamera")
    val PictureInPictureAlt: ImageVector get() = byName("PictureInPictureAlt")
    val PlayArrow: ImageVector get() = byName("PlayArrow")
    val PlayCircleOutline: ImageVector get() = byName("PlayCircleOutline")
    val PrivacyTip: ImageVector get() = byName("PrivacyTip")
    val PushPin: ImageVector get() = byName("PushPin")
    val QueueMusic: ImageVector get() = byName("QueueMusic")
    val Refresh: ImageVector get() = byName("Refresh")
    val Repeat: ImageVector get() = byName("Repeat")
    val Reply: ImageVector get() = byName("Reply")
    val Restore: ImageVector get() = byName("Restore")
    val Schedule: ImageVector get() = byName("Schedule")
    val ScreenRotation: ImageVector get() = byName("ScreenRotation")
    val Screenshot: ImageVector get() = byName("Screenshot")
    val Search: ImageVector get() = byName("Search")
    val Security: ImageVector get() = byName("Security")
    val SelfImprovement: ImageVector get() = byName("SelfImprovement")
    val Send: ImageVector get() = byName("Send")
    val Settings: ImageVector get() = byName("Settings")
    val Shield: ImageVector get() = byName("Shield")
    val Shuffle: ImageVector get() = byName("Shuffle")
    val SignalCellularAlt: ImageVector get() = byName("SignalCellularAlt")
    val SkipNext: ImageVector get() = byName("SkipNext")
    val SkipPrevious: ImageVector get() = byName("SkipPrevious")
    val Snooze: ImageVector get() = byName("Snooze")
    val Speed: ImageVector get() = byName("Speed")
    val Straight: ImageVector get() = byName("Straight")
    val Swipe: ImageVector get() = byName("Swipe")
    val Sync: ImageVector get() = byName("Sync")
    val Terminal: ImageVector get() = byName("Terminal")
    val Thunderstorm: ImageVector get() = byName("Thunderstorm")
    val Timer: ImageVector get() = byName("Timer")
    val TouchApp: ImageVector get() = byName("TouchApp")
    val TrainBadge: ImageVector get() = byName("TrainBadge")
    val Tune: ImageVector get() = byName("Tune")
    val TurnLeft: ImageVector get() = byName("TurnLeft")
    val TurnRight: ImageVector get() = byName("TurnRight")
    val UTurnLeft: ImageVector get() = byName("UTurnLeft")
    val Upload: ImageVector get() = byName("Upload")
    val VerifiedUser: ImageVector get() = byName("VerifiedUser")
    val Vibration: ImageVector get() = byName("Vibration")
    val Visibility: ImageVector get() = byName("Visibility")
    val VisibilityOff: ImageVector get() = byName("VisibilityOff")
    val VolumeOff: ImageVector get() = byName("VolumeOff")
    val VolumeUp: ImageVector get() = byName("VolumeUp")
    val WarningAmber: ImageVector get() = byName("WarningAmber")
    val WaterDrop: ImageVector get() = byName("WaterDrop")
    val WbSunny: ImageVector get() = byName("WbSunny")
    val Widgets: ImageVector get() = byName("Widgets")
    val Wifi: ImageVector get() = byName("Wifi")
}
