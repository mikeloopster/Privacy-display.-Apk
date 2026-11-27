package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.privacyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "privacy_display_prefs"
)

class PrivacySettingsRepository(private val context: Context) {

    private object Keys {
        val PROTECTION_ENABLED = booleanPreferencesKey("protection_enabled")
        val AUTO_START_ON_BOOT = booleanPreferencesKey("auto_start_on_boot")
        val TILT_THRESHOLD_DEG = floatPreferencesKey("tilt_threshold_deg")
        val MAX_DIM_INTENSITY = floatPreferencesKey("max_dim_intensity")
        val FILTER_MODE = stringPreferencesKey("filter_mode")
        val TRIGGER_AXIS = stringPreferencesKey("trigger_axis")
        val NEUTRAL_PITCH_DEG = floatPreferencesKey("neutral_pitch_deg")
        val NEUTRAL_ROLL_DEG = floatPreferencesKey("neutral_roll_deg")
        val COMPLETED_ONBOARDING = booleanPreferencesKey("completed_onboarding")
    }

    val settingsFlow: Flow<PrivacySettings> = context.privacyDataStore.data.map { prefs ->
        PrivacySettings(
            isProtectionEnabled = prefs[Keys.PROTECTION_ENABLED] ?: false,
            autoStartOnBoot = prefs[Keys.AUTO_START_ON_BOOT] ?: true,
            tiltThresholdDegrees = prefs[Keys.TILT_THRESHOLD_DEG] ?: 18f,
            maxDimIntensity = prefs[Keys.MAX_DIM_INTENSITY] ?: 0.78f,
            filterMode = prefs[Keys.FILTER_MODE]?.let { name ->
                PrivacyFilterMode.entries.firstOrNull { it.name == name }
            } ?: PrivacyFilterMode.S26_FLEX_LOUVER,
            triggerAxis = prefs[Keys.TRIGGER_AXIS]?.let { name ->
                TiltTriggerAxis.entries.firstOrNull { it.name == name }
            } ?: TiltTriggerAxis.BOTH_AXES,
            neutralPitchDegrees = prefs[Keys.NEUTRAL_PITCH_DEG] ?: 32f,
            neutralRollDegrees = prefs[Keys.NEUTRAL_ROLL_DEG] ?: 0f,
            hasCompletedOnboarding = prefs[Keys.COMPLETED_ONBOARDING] ?: false
        )
    }

    suspend fun getCurrentSettings(): PrivacySettings = settingsFlow.first()

    suspend fun setProtectionEnabled(enabled: Boolean) {
        context.privacyDataStore.edit { it[Keys.PROTECTION_ENABLED] = enabled }
    }

    suspend fun setAutoStartOnBoot(enabled: Boolean) {
        context.privacyDataStore.edit { it[Keys.AUTO_START_ON_BOOT] = enabled }
    }

    suspend fun setTiltThresholdDegrees(degrees: Float) {
        context.privacyDataStore.edit {
            it[Keys.TILT_THRESHOLD_DEG] = degrees.coerceIn(6f, 50f)
        }
    }

    suspend fun setMaxDimIntensity(intensity: Float) {
        context.privacyDataStore.edit {
            it[Keys.MAX_DIM_INTENSITY] = intensity.coerceIn(0.30f, 0.92f)
        }
    }

    suspend fun setFilterMode(mode: PrivacyFilterMode) {
        context.privacyDataStore.edit { it[Keys.FILTER_MODE] = mode.name }
    }

    suspend fun setTriggerAxis(axis: TiltTriggerAxis) {
        context.privacyDataStore.edit { it[Keys.TRIGGER_AXIS] = axis.name }
    }

    suspend fun setNeutralCalibration(pitchDegrees: Float, rollDegrees: Float) {
        context.privacyDataStore.edit {
            it[Keys.NEUTRAL_PITCH_DEG] = pitchDegrees.coerceIn(-90f, 150f)
            it[Keys.NEUTRAL_ROLL_DEG] = rollDegrees.coerceIn(-60f, 60f)
        }
    }

    suspend fun resetCalibration() {
        setNeutralCalibration(pitchDegrees = 32f, rollDegrees = 0f)
    }
}
