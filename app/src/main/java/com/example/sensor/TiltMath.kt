package com.example.sensor

import com.example.data.PrivacySettings
import com.example.data.TiltTriggerAxis
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

data class TiltReading(
    val pitchDegrees: Float = 32f,
    val rollDegrees: Float = 0f,
    val effectiveTiltDegrees: Float = 0f,
    val privacyStrength: Float = 0f,
    val hasHardwareSensor: Boolean = true
)

object TiltMath {

    private const val RAD_TO_DEG = (180.0 / PI).toFloat()

    /**
     * Converts a device-local up/gravity vector (ux, uy, uz) into gimbal-lock-free
     * pitchDegrees (0 = flat screen-up, 90 = upright portrait) and
     * rollDegrees (-90 = tilted left, +90 = tilted right).
     */
    fun vectorToPitchRoll(ux: Float, uy: Float, uz: Float): Pair<Float, Float> {
        val norm = sqrt(ux * ux + uy * uy + uz * uz)
        if (norm < 0.001f) return 0f to 0f
        val nx = ux / norm
        val ny = uy / norm
        val nz = uz / norm

        val rollRad = atan2(nx.toDouble(), hypot(ny.toDouble(), nz.toDouble()))
        val pitchRad = atan2(ny.toDouble(), nz.toDouble())
        return (pitchRad.toFloat() * RAD_TO_DEG) to (rollRad.toFloat() * RAD_TO_DEG)
    }

    /**
     * Computes shortest angular difference in degrees in range [-180, 180].
     */
    fun angularDeltaDegrees(current: Float, baseline: Float): Float {
        var diff = (current - baseline) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return diff
    }

    /**
     * Computes effective off-axis tilt relative to the calibrated neutral hold position.
     */
    fun computeEffectiveTilt(
        pitchDegrees: Float,
        rollDegrees: Float,
        settings: PrivacySettings
    ): Float {
        val rollDelta = abs(angularDeltaDegrees(rollDegrees, settings.neutralRollDegrees))
        val pitchDelta = abs(angularDeltaDegrees(pitchDegrees, settings.neutralPitchDegrees))
        return when (settings.triggerAxis) {
            TiltTriggerAxis.SIDE_ROLL_ONLY -> rollDelta
            TiltTriggerAxis.PITCH_ONLY -> pitchDelta
            TiltTriggerAxis.BOTH_AXES -> hypot(rollDelta.toDouble(), pitchDelta.toDouble()).toFloat()
        }
    }

    /**
     * Computes normalized privacy filter strength [0f..1f] using a smooth ease-out curve
     * once effectiveTilt exceeds thresholdDegrees.
     */
    fun computePrivacyStrength(
        effectiveTiltDegrees: Float,
        thresholdDegrees: Float,
        rampSpanDegrees: Float = 18f
    ): Float {
        if (effectiveTiltDegrees <= thresholdDegrees) return 0f
        val linear = ((effectiveTiltDegrees - thresholdDegrees) / rampSpanDegrees).coerceIn(0f, 1f)
        // Smoothstep curve for natural optical polarizer engagement
        return linear * linear * (3f - 2f * linear)
    }
}
