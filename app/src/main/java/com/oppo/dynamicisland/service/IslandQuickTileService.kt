package com.oppo.dynamicisland.service

import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.oppo.dynamicisland.DynamicIslandApp
import com.oppo.dynamicisland.core.model.OverlayHostMode

/**
 * 1-Tap ColorOS Control Center Quick Settings Tile (v4.0.0):
 * Instantly pauses Dynamic Island and performs a TRUE WindowManager.removeView() before opening
 * strict banking apps (VietinBank, Techcombank, Vietcombank, Green SM), and resumes in 1 tap!
 */
class IslandQuickTileService : TileService() {

    companion object {
        fun requestSync(context: Context) {
            try {
                requestListeningState(
                    context.applicationContext,
                    ComponentName(context.applicationContext, IslandQuickTileService::class.java)
                )
            } catch (_: Exception) {
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        syncTileVisual()
    }

    override fun onClick() {
        super.onClick()
        val coordinator = DynamicIslandApp.instance.coordinator
        val state = coordinator.uiState.value
        val resuming = state.isBankingPaused

        coordinator.toggleBankingPause()

        // Ensure Banking-Safe host service is running when resuming
        if (resuming && Settings.canDrawOverlays(this)) {
            IslandKeepAliveService.start(this)
        }
        syncTileVisual()
    }

    private fun syncTileVisual() {
        val tile = qsTile ?: return
        val coordinator = DynamicIslandApp.instance.coordinator
        val state = coordinator.uiState.value
        val s = coordinator.currentStrings()

        val active = state.preferences.masterEnabled && !state.isBankingPaused && state.serviceConnected
        tile.label = s.appTitle
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when {
                state.isBankingPaused -> s.qsTilePausedBanking
                !state.preferences.masterEnabled -> s.qsTileOff
                state.activeOverlayHost == OverlayHostMode.BANKING_SAFE -> s.qsTileBankingSafe
                state.activeOverlayHost == OverlayHostMode.FULL_ACCESSIBILITY -> s.qsTileFullMode
                else -> s.qsTileTapToEnable
            }
        }
        tile.updateTile()
    }
}
