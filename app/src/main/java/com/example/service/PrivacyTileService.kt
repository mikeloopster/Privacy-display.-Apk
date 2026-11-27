package com.example.service

import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.data.PrivacySettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PrivacyTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val repo = PrivacySettingsRepository(applicationContext)
        scope.launch {
            val current = repo.getCurrentSettings()
            val nextEnabled = !current.isProtectionEnabled
            if (nextEnabled && !Settings.canDrawOverlays(applicationContext)) {
                updateTileUi(active = false, subtitle = "Needs Overlay")
                return@launch
            }
            repo.setProtectionEnabled(nextEnabled)
            if (nextEnabled) {
                PrivacyDisplayService.start(applicationContext)
            } else {
                PrivacyDisplayService.stop(applicationContext)
            }
            updateTileUi(
                active = nextEnabled,
                subtitle = if (nextEnabled) "Armed" else "Off"
            )
        }
    }

    private fun refreshTile() {
        val repo = PrivacySettingsRepository(applicationContext)
        scope.launch {
            val current = repo.getCurrentSettings()
            val running = PrivacyRuntimeState.state.value.isServiceRunning
            val active = current.isProtectionEnabled && running
            updateTileUi(
                active = active,
                subtitle = if (active) "${current.tiltThresholdDegrees.toInt()}° Tilt" else "Off"
            )
        }
    }

    private fun updateTileUi(active: Boolean, subtitle: String) {
        val tile = qsTile ?: return
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = subtitle
        }
        tile.updateTile()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
