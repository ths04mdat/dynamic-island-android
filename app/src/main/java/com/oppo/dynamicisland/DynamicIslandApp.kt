package com.oppo.dynamicisland

import android.app.Application
import com.oppo.dynamicisland.core.coordinator.IslandStateCoordinator
import com.oppo.dynamicisland.core.di.AppContainer
import com.oppo.dynamicisland.core.settings.PreferencesRepository
import com.oppo.dynamicisland.core.settings.SafeSettingsManager

class DynamicIslandApp : Application() {

    lateinit var container: AppContainer
        private set

    val preferencesRepository: PreferencesRepository
        get() = container.preferencesRepository

    val safeSettingsManager: SafeSettingsManager
        get() = container.safeSettingsManager

    val coordinator: IslandStateCoordinator
        get() = container.coordinator

    override fun onCreate() {
        super.onCreate()
        instance = this
        container = AppContainer(this)
    }

    companion object {
        lateinit var instance: DynamicIslandApp
            private set
    }
}
