package com.oppo.dynamicisland.core.di

import android.content.Context
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.settings.PreferencesRepository
import com.oppo.dynamicisland.core.settings.SafeSettingsManager

/**
 * Zero-bloat Manual Dependency Injection Container (v4.7.0 Gate 5).
 * Centralizes singleton construction and ownership without adding Hilt/Koin bytecode overhead.
 */
class AppContainer(appContext: Context) {

    val applicationContext: Context = appContext.applicationContext

    val preferencesRepository: PreferencesRepository = PreferencesRepository(applicationContext)

    val safeSettingsManager: SafeSettingsManager = SafeSettingsManager(
        context = applicationContext,
        prefsRepo = preferencesRepository
    )

    val coordinator: IslandStateCoordinator = IslandStateCoordinator(
        context = applicationContext,
        prefsRepo = preferencesRepository,
        safeSettingsManager = safeSettingsManager
    )
}
