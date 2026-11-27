package com.example

import com.example.data.PrivacySettings
import com.example.data.TiltTriggerAxis
import com.example.sensor.TiltMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TiltMathTest {

    @Test
    fun `flat phone reports near-zero pitch and roll`() {
        val (pitch, roll) = TiltMath.vectorToPitchRoll(0f, 0f, 9.81f)
        assertEquals(0f, pitch, 0.5f)
        assertEquals(0f, roll, 0.5f)
    }

    @Test
    fun `upright phone tilted sideways 30 deg avoids gimbal lock`() {
        // Upright (+Y up) tilted 30 degrees right (+X = sin 30, +Y = cos 30, +Z = 0)
        val (pitch, roll) = TiltMath.vectorToPitchRoll(0.5f, 0.8660254f, 0f)
        assertEquals(90f, pitch, 0.5f)
        assertEquals(30f, roll, 0.5f)
    }

    @Test
    fun `privacy strength stays zero below threshold and ramps to full`() {
        val settings = PrivacySettings(
            tiltThresholdDegrees = 18f,
            triggerAxis = TiltTriggerAxis.SIDE_ROLL_ONLY,
            neutralRollDegrees = 0f
        )
        val lowTilt = TiltMath.computeEffectiveTilt(32f, 10f, settings)
        assertEquals(0f, TiltMath.computePrivacyStrength(lowTilt, settings.tiltThresholdDegrees), 0.001f)

        val highTilt = TiltMath.computeEffectiveTilt(32f, 40f, settings)
        val strength = TiltMath.computePrivacyStrength(highTilt, settings.tiltThresholdDegrees)
        assertTrue("Expected near-full privacy strength, got $strength", strength > 0.9f)
    }
}
