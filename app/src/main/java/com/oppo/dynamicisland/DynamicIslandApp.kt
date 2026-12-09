package com.oppo.dynamicisland

import android.app.Application
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.settings.PreferencesRepository
import com.oppo.dynamicisland.core.settings.SafeSettingsManager

class DynamicIslandApp : Application() {

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var safeSettingsManager: SafeSettingsManager
        private set

    lateinit var coordinator: IslandStateCoordinator
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        preferencesRepository = PreferencesRepository(this)
        safeSettingsManager = SafeSettingsManager(this, preferencesRepository)
        coordinator = IslandStateCoordinator(this, preferencesRepository, safeSettingsManager)
    }

    companion object {
        lateinit var instance: DynamicIslandApp
            private set
    }
}
