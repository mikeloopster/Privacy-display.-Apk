package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RawAngles(
    val pitchDegrees: Float = 32f,
    val rollDegrees: Float = 0f,
    val hasSensor: Boolean = true
)

class TiltSensorMonitor(context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val rotationSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)

    private val gravitySensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val activeSensor: Sensor? = rotationSensor ?: gravitySensor

    private val _rawAngles = MutableStateFlow(
        RawAngles(hasSensor = activeSensor != null)
    )
    val rawAngles: StateFlow<RawAngles> = _rawAngles.asStateFlow()

    private val rotationMatrix = FloatArray(9)
    private var smoothedPitch = 32f
    private var smoothedRoll = 0f
    private var hasInitialSample = false
    private var isListening = false

    fun start(samplingPeriodUs: Int = SensorManager.SENSOR_DELAY_GAME) {
        if (isListening) return
        val sensor = activeSensor ?: run {
            _rawAngles.value = RawAngles(hasSensor = false)
            return
        }
        hasInitialSample = false
        isListening = sensorManager.registerListener(this, sensor, samplingPeriodUs)
    }

    fun stop() {
        if (!isListening) return
        sensorManager.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        val (rawPitch, rawRoll) = when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR,
            Sensor.TYPE_GAME_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                // Row 2 of rotation matrix is world UP vector in device coordinates
                TiltMath.vectorToPitchRoll(
                    ux = rotationMatrix[6],
                    uy = rotationMatrix[7],
                    uz = rotationMatrix[8]
                )
            }
            Sensor.TYPE_GRAVITY,
            Sensor.TYPE_ACCELEROMETER -> {
                TiltMath.vectorToPitchRoll(
                    ux = event.values[0],
                    uy = event.values[1],
                    uz = event.values[2]
                )
            }
            else -> return
        }

        if (!hasInitialSample) {
            smoothedPitch = rawPitch
            smoothedRoll = rawRoll
            hasInitialSample = true
        } else {
            val alpha = 0.24f
            smoothedPitch += alpha * TiltMath.angularDeltaDegrees(rawPitch, smoothedPitch)
            smoothedRoll += alpha * TiltMath.angularDeltaDegrees(rawRoll, smoothedRoll)
        }

        _rawAngles.value = RawAngles(
            pitchDegrees = smoothedPitch,
            rollDegrees = smoothedRoll,
            hasSensor = true
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
