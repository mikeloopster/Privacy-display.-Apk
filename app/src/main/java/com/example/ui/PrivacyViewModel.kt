package com.example.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PrivacyFilterMode
import com.example.data.PrivacySettings
import com.example.data.PrivacySettingsRepository
import com.example.data.TiltTriggerAxis
import com.example.sensor.RawAngles
import com.example.sensor.TiltMath
import com.example.sensor.TiltSensorMonitor
import com.example.service.PrivacyDisplayService
import com.example.service.PrivacyRuntimeState
import com.example.service.RuntimeSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PrivacyUiState(
    val settings: PrivacySettings = PrivacySettings(),
    val runtime: RuntimeSnapshot = RuntimeSnapshot(),
    val hasOverlayPermission: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val previewRollOverrideDegrees: Float? = null,
    val displayPitchDegrees: Float = 32f,
    val displayRollDegrees: Float = 0f,
    val displayEffectiveTiltDegrees: Float = 0f,
    val displayPrivacyStrength: Float = 0f,
    val calibrationBannerMessage: String? = null
)

class PrivacyViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = PrivacySettingsRepository(appContext)
    private val foregroundMonitor = TiltSensorMonitor(appContext)

    private val hasOverlayPermission = MutableStateFlow(Settings.canDrawOverlays(appContext))
    private val hasNotificationPermission = MutableStateFlow(checkNotificationPermission())
    private val previewRollOverride = MutableStateFlow<Float?>(null)
    private val calibrationMessage = MutableStateFlow<String?>(null)

    private data class PermissionAndPreview(
        val overlayGranted: Boolean,
        val notificationGranted: Boolean,
        val previewOverride: Float?,
        val message: String?
    )

    val uiState: StateFlow<PrivacyUiState> = combine(
        repository.settingsFlow,
        PrivacyRuntimeState.state,
        foregroundMonitor.rawAngles,
        combine(
            hasOverlayPermission,
            hasNotificationPermission,
            previewRollOverride,
            calibrationMessage
        ) { overlay, notif, override, msg ->
            PermissionAndPreview(overlay, notif, override, msg)
        }
    ) { settings, runtime, localRaw, extra ->
        val pitch = if (runtime.isServiceRunning) runtime.pitchDegrees else localRaw.pitchDegrees
        val sensorRoll = if (runtime.isServiceRunning) runtime.rollDegrees else localRaw.rollDegrees
        val effectiveRoll = extra.previewOverride ?: sensorRoll

        val effectiveTilt = if (extra.previewOverride != null) {
            kotlin.math.abs(extra.previewOverride)
        } else {
            TiltMath.computeEffectiveTilt(pitch, effectiveRoll, settings)
        }

        val strength = TiltMath.computePrivacyStrength(
            effectiveTiltDegrees = effectiveTilt,
            thresholdDegrees = settings.tiltThresholdDegrees
        )

        PrivacyUiState(
            settings = settings,
            runtime = runtime.copy(hasHardwareSensor = localRaw.hasSensor),
            hasOverlayPermission = extra.overlayGranted,
            hasNotificationPermission = extra.notificationGranted,
            previewRollOverrideDegrees = extra.previewOverride,
            displayPitchDegrees = pitch,
            displayRollDegrees = effectiveRoll,
            displayEffectiveTiltDegrees = effectiveTilt,
            displayPrivacyStrength = strength,
            calibrationBannerMessage = extra.message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PrivacyUiState(
            hasOverlayPermission = Settings.canDrawOverlays(appContext),
            hasNotificationPermission = checkNotificationPermission()
        )
    )

    fun onUiStarted() {
        refreshPermissionsAndSyncService()
        foregroundMonitor.start()
    }

    fun onUiStopped() {
        foregroundMonitor.stop()
    }

    fun refreshPermissionsAndSyncService() {
        val overlayOk = Settings.canDrawOverlays(appContext)
        hasOverlayPermission.value = overlayOk
        hasNotificationPermission.value = checkNotificationPermission()

        viewModelScope.launch {
            val current = repository.getCurrentSettings()
            if (current.isProtectionEnabled && overlayOk && !PrivacyRuntimeState.state.value.isServiceRunning) {
                PrivacyDisplayService.start(appContext)
            }
        }
    }

    fun setProtectionEnabled(enabled: Boolean, onNeedsOverlayPermission: () -> Unit) {
        val overlayOk = Settings.canDrawOverlays(appContext)
        hasOverlayPermission.value = overlayOk
        if (enabled && !overlayOk) {
            onNeedsOverlayPermission()
            return
        }

        viewModelScope.launch {
            repository.setProtectionEnabled(enabled)
            if (enabled) {
                PrivacyDisplayService.start(appContext)
            } else {
                PrivacyDisplayService.stop(appContext)
            }
        }
    }

    fun setAutoStartOnBoot(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoStartOnBoot(enabled) }
    }

    fun setTiltThresholdDegrees(degrees: Float) {
        viewModelScope.launch { repository.setTiltThresholdDegrees(degrees) }
    }

    fun setMaxDimIntensity(intensity: Float) {
        viewModelScope.launch { repository.setMaxDimIntensity(intensity) }
    }

    fun setFilterMode(mode: PrivacyFilterMode) {
        viewModelScope.launch { repository.setFilterMode(mode) }
    }

    fun setTriggerAxis(axis: TiltTriggerAxis) {
        viewModelScope.launch { repository.setTriggerAxis(axis) }
    }

    fun calibrateCurrentHold() {
        val current = uiState.value
        val pitch = current.displayPitchDegrees
        val roll = if (current.runtime.isServiceRunning) {
            current.runtime.rollDegrees
        } else {
            foregroundMonitor.rawAngles.value.rollDegrees
        }
        viewModelScope.launch {
            repository.setNeutralCalibration(pitch, roll)
            previewRollOverride.value = null
            calibrationMessage.value = "Neutral hold calibrated (${pitch.toInt()}° pitch, ${roll.toInt()}° roll)"
        }
    }

    fun resetCalibration() {
        viewModelScope.launch {
            repository.resetCalibration()
            previewRollOverride.value = null
            calibrationMessage.value = "Calibration reset to default (32° pitch, 0° roll)"
        }
    }

    fun clearCalibrationMessage() {
        calibrationMessage.value = null
    }

    fun setPreviewRollOverride(degrees: Float?) {
        previewRollOverride.value = degrees
    }

    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    override fun onCleared() {
        foregroundMonitor.stop()
        super.onCleared()
    }
}
