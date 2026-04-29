package com.kenyancharades.utils

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2

sealed class TiltGesture {
    object Up : TiltGesture()
    object Down : TiltGesture()
    object Left : TiltGesture()
    object Right : TiltGesture()
    object Neutral : TiltGesture()
    data class NearHitCombo(val direction: TiltGesture) : TiltGesture() // Up then Down fast
}

class TiltDetector(
    private val context: Context,
    private val coroutineScope: CoroutineScope
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private var rotationVectorSensor: Sensor? = null

    private val _gestureEvents = MutableSharedFlow<TiltGesture>()
    val gestureEvents: SharedFlow<TiltGesture> = _gestureEvents

    // Calibration state
    private var neutralPitch = 0f
    private var neutralRoll = 0f
    private var isCalibrated = false

    // Gesture detection parameters
    private var thresholdDegrees = 22f  // default, will be read from DataStore later
    private var debounceMs = 400L
    private var lastGestureTime = 0L
    private var lastGesture: TiltGesture = TiltGesture.Neutral
    private var canTrigger = true

    // For Near-Hit combo (Up then Down within 300ms)
    private var pendingUpTime = 0L

    fun startListening() {
        rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
        rotationVectorSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    fun calibrate() {
        // calibration happens by averaging 10 samples; we'll set a flag to accumulate
        calibrationSamples.clear()
        isCalibrated = false
    }

    private val calibrationSamples = mutableListOf<Pair<Float, Float>>()
    private var calibrationMode = false

    fun startCalibration() {
        calibrationMode = true
        calibrationSamples.clear()
    }

    fun stopCalibration() {
        calibrationMode = false
        if (calibrationSamples.isNotEmpty()) {
            neutralPitch = calibrationSamples.map { it.first }.average().toFloat()
            neutralRoll = calibrationSamples.map { it.second }.average().toFloat()
            isCalibrated = true
        }
    }

    fun setThreshold(degrees: Float) {
        thresholdDegrees = degrees
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_GAME_ROTATION_VECTOR) {
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)
            // orientation[1] = pitch, orientation[2] = roll, in radians
            val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
            val roll = Math.toDegrees(orientation[2].toDouble()).toFloat()

            if (calibrationMode) {
                calibrationSamples.add(pitch to roll)
                if (calibrationSamples.size >= 10) {
                    stopCalibration()
                }
                return
            }

            if (!isCalibrated) return

            val deltaPitch = pitch - neutralPitch
            val deltaRoll = roll - neutralRoll
            val now = System.currentTimeMillis()

            if (canTrigger && (now - lastGestureTime) > debounceMs) {
                val gesture = when {
                    deltaPitch > thresholdDegrees -> TiltGesture.Up
                    deltaPitch < -thresholdDegrees -> TiltGesture.Down
                    deltaRoll < -thresholdDegrees -> TiltGesture.Left
                    deltaRoll > thresholdDegrees -> TiltGesture.Right
                    else -> null
                }

                gesture?.let {
                    // Combo detection: Up then Down within 300ms -> NearHit
                    val isNearHitCombo = (it == TiltGesture.Down && lastGesture == TiltGesture.Up &&
                            (now - lastGestureTime) < 300L)
                    val finalGesture = if (isNearHitCombo) {
                        TiltGesture.NearHitCombo(TiltGesture.Down)
                    } else {
                        it
                    }
                    coroutineScope.launch {
                        _gestureEvents.emit(finalGesture)
                    }
                    canTrigger = false
                    lastGestureTime = now
                    lastGesture = it
                }
            } else if (abs(deltaPitch) < 10f && abs(deltaRoll) < 10f) {
                canTrigger = true
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

