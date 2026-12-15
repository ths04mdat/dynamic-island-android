package com.oppo.dynamicisland.ui

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import com.oppo.dynamicisland.BuildConfig
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.core.settings.SettingsBackupManager
import com.oppo.dynamicisland.core.util.IslandLogger
import com.oppo.dynamicisland.service.IslandKeepAliveService
import com.oppo.dynamicisland.ui.theme.DynamicIslandTheme
import com.oppo.dynamicisland.ui.theme.isThemeDark
import com.oppo.dynamicisland.ui.util.PermissionChecker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val openQuickAppsTrigger = mutableStateOf(false)
    private val openAddCalendarTrigger = mutableStateOf(false)
    private val openAlarmManagerTrigger = mutableStateOf(false)
    private val editCalendarEventId = mutableLongStateOf(0L)
    private val editSystemCalendarEventId = mutableLongStateOf(0L)
    private val calendarPermRevision = mutableIntStateOf(0)
    private var returnToCallerAfterCalendarAdd = false
    private var returnToCallerAfterAlarmManager = false
    private var isActivityForeground = false

    private val bluetoothPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* UI refreshes automatically on resume */ }

    private val calendarPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        calendarPermRevision.intValue++
        if (results[Manifest.permission.READ_CALENDAR] == true || results[Manifest.permission.WRITE_CALENDAR] == true) {
            DynamicIslandApp.instance.coordinator.refreshCalendarToday(force = true)
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            DynamicIslandApp.instance.coordinator.refreshWeatherOnDemand(force = true)
        }
    }

    private val exportBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val app = DynamicIslandApp.instance
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val json = SettingsBackupManager.exportToJson(app.preferencesRepository.getCurrent())
                    contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } != null
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    IslandLogger.warn("MainActivity", "Settings export failed", e)
                    false
                }
            }
            val s = app.coordinator.currentStrings()
            Toast.makeText(
                this@MainActivity,
                if (ok) s.toastBackupExportSuccess else s.toastBackupExportFail,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val app = DynamicIslandApp.instance
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val text = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: return@withContext Result.failure<Unit>(IllegalStateException("Cannot open file"))
                    val parsed = SettingsBackupManager.importFromJson(text).getOrElse { return@withContext Result.failure(it) }
                    app.preferencesRepository.applyImportedPreferences(parsed)
                    Result.success(Unit)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    IslandLogger.warn("MainActivity", "Settings import failed", e)
                    Result.failure(e)
                }
            }
            val s = app.coordinator.currentStrings()
            Toast.makeText(
                this@MainActivity,
                if (result.isSuccess) s.toastBackupImportSuccess else s.toastBackupImportFail,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntentExtras(intent)

        val app = DynamicIslandApp.instance
        setContent {
            val uiState by app.coordinator.uiState.collectAsState()
            val themeMode = uiState.preferences.appThemeMode
            val dark = isThemeDark(themeMode)

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (dark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (dark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }

            DynamicIslandTheme(
                themeMode = themeMode,
                colorPack = uiState.preferences.appColorPack,
                fontPreset = uiState.preferences.appFontPreset
            ) {
                MainScreen(
                    coordinator = app.coordinator,
                    prefsRepo = app.preferencesRepository,
                    safeSettingsManager = app.safeSettingsManager,
                    openQuickAppsRequest = openQuickAppsTrigger.value,
                    onConsumeQuickAppsRequest = { openQuickAppsTrigger.value = false },
                    openAddCalendarRequest = openAddCalendarTrigger.value,
                    editCalendarEventId = editCalendarEventId.longValue,
                    editSystemCalendarEventId = editSystemCalendarEventId.longValue,
                    calendarPermRevision = calendarPermRevision.intValue,
                    onDismissAddCalendarRequest = {
                        openAddCalendarTrigger.value = false
                        editCalendarEventId.longValue = 0L
                        editSystemCalendarEventId.longValue = 0L
                        if (returnToCallerAfterCalendarAdd) {
                            returnToCallerAfterCalendarAdd = false
                            moveTaskToBack(true)
                        }
                    },
                    openAlarmManagerRequest = openAlarmManagerTrigger.value,
                    onOpenAlarmManagerRequest = {
                        returnToCallerAfterAlarmManager = false
                        openAlarmManagerTrigger.value = true
                    },
                    onDismissAlarmManagerRequest = {
                        openAlarmManagerTrigger.value = false
                        if (returnToCallerAfterAlarmManager) {
                            returnToCallerAfterAlarmManager = false
                            moveTaskToBack(true)
                        }
                    },
                    onRequestBluetoothPermission = {
                        bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    },
                    onRequestCalendarPermission = {
                        calendarPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.READ_CALENDAR,
                                Manifest.permission.WRITE_CALENDAR
                            )
                        )
                    },
                    onRequestLocationPermission = {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    onExportSettingsJson = {
                        exportBackupLauncher.launch("dynamic-island-backup-v${BuildConfig.VERSION_NAME}.json")
                    },
                    onImportSettingsJson = {
                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isActivityForeground = true
        val st = DynamicIslandApp.instance.coordinator.uiState.value
        if (st.preferences.masterEnabled && !st.accessibilityConnected && PermissionChecker.canDrawOverlays(this)) {
            IslandKeepAliveService.start(this)
        }
    }

    override fun onPause() {
        isActivityForeground = false
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntentExtras(intent)
    }

    private fun handleIntentExtras(intent: Intent?) {
        if (intent?.getBooleanExtra("open_quick_apps_picker", false) == true) {
            openQuickAppsTrigger.value = true
            intent.removeExtra("open_quick_apps_picker")
        }
        if (intent?.getBooleanExtra("open_add_calendar_event", false) == true) {
            returnToCallerAfterCalendarAdd = !isActivityForeground
            editCalendarEventId.longValue = intent.getLongExtra("edit_calendar_event_id", 0L)
            editSystemCalendarEventId.longValue = intent.getLongExtra("edit_system_calendar_event_id", 0L)
            openAddCalendarTrigger.value = true
            intent.removeExtra("open_add_calendar_event")
            intent.removeExtra("edit_calendar_event_id")
            intent.removeExtra("edit_system_calendar_event_id")
        }
        if (intent?.getBooleanExtra("open_alarm_manager", false) == true) {
            returnToCallerAfterAlarmManager = !isActivityForeground
            openAlarmManagerTrigger.value = true
            intent.removeExtra("open_alarm_manager")
        }
        if (intent?.getBooleanExtra("request_calendar_permission", false) == true) {
            intent.removeExtra("request_calendar_permission")
            calendarPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_CALENDAR,
                    Manifest.permission.WRITE_CALENDAR
                )
            )
        }
    }
}
