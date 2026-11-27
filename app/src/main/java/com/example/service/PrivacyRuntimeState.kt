package com.example.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RuntimeSnapshot(
    val isServiceRunning: Boolean = false,
    val isPaused: Boolean = false,
    val pitchDegrees: Float = 32f,
    val rollDegrees: Float = 0f,
    val effectiveTiltDegrees: Float = 0f,
    val privacyStrength: Float = 0f,
    val hasHardwareSensor: Boolean = true
)

object PrivacyRuntimeState {
    private val _state = MutableStateFlow(RuntimeSnapshot())
    val state: StateFlow<RuntimeSnapshot> = _state.asStateFlow()

    fun updateServiceRunning(running: Boolean, paused: Boolean = _state.value.isPaused) {
        _state.update { it.copy(isServiceRunning = running, isPaused = if (running) paused else false) }
    }

    fun updatePaused(paused: Boolean) {
        _state.update { it.copy(isPaused = paused) }
    }

    fun updateTelemetry(
        pitchDegrees: Float,
        rollDegrees: Float,
        effectiveTiltDegrees: Float,
        privacyStrength: Float,
        hasHardwareSensor: Boolean
    ) {
        _state.update {
            it.copy(
                pitchDegrees = pitchDegrees,
                rollDegrees = rollDegrees,
                effectiveTiltDegrees = effectiveTiltDegrees,
                privacyStrength = privacyStrength,
                hasHardwareSensor = hasHardwareSensor
            )
        }
    }
}
