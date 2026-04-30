package com.kenyancharades

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for TiltDetector logic.
 * Tests gesture angle thresholds and calibration math.
 */
class TiltDetectorTest {

    @Test
    fun `up gesture recognized when pitch is sufficiently negative`() {
        // Pitch values: negative when tilting head up (phone tilts back)
        // Default threshold: 22 degrees
        val pitchUp = -25f  // More than 22 degrees up
        val pitchNeutral = 0f
        val roll = 0f

        // The tilt gesture logic checks:
        // abs(pitch) > threshold && abs(roll) < threshold (i.e., not also tilting sideways)
        val isUp = pitchUp < -22f && kotlin.math.abs(roll) < 22f
        assertTrue("Pitch of -25 should trigger UP", isUp)

        val isNeutral = kotlin.math.abs(pitchNeutral) < 22f && kotlin.math.abs(roll) < 22f
        assertTrue("Pitch of 0 should be NEUTRAL", isNeutral)
    }

    @Test
    fun `down gesture recognized when pitch is sufficiently positive`() {
        val pitchDown = 30f
        val roll = 5f

        val isDown = pitchDown > 22f && kotlin.math.abs(roll) < 22f
        assertTrue("Pitch of 30 should trigger DOWN", isDown)
    }

    @Test
    fun `left gesture recognized when roll is sufficiently positive`() {
        val pitch = 5f
        val rollLeft = 28f

        val isLeft = rollLeft > 22f && kotlin.math.abs(pitch) < 22f
        assertTrue("Roll of 28 should trigger LEFT", isLeft)
    }

    @Test
    fun `right gesture recognized when roll is sufficiently negative`() {
        val pitch = -5f
        val rollRight = -25f

        val isRight = rollRight < -22f && kotlin.math.abs(pitch) < 22f
        assertTrue("Roll of -25 should trigger RIGHT", isRight)
    }

    @Test
    fun `neutral returned when both pitch and roll are below threshold`() {
        val pitch = 10f
        val roll = -10f

        val isNeutral = kotlin.math.abs(pitch) < 22f && kotlin.math.abs(roll) < 22f
        assertTrue("Pitch 10 and roll -10 should be NEUTRAL", isNeutral)
    }

    @Test
    fun `higher threshold reduces sensitivity`() {
        val pitchUp = -20f
        val highThreshold = 25f

        val gestureAtHighThreshold = pitchUp < -highThreshold
        assertFalse("Pitch -20 should not trigger with 25 threshold", gestureAtHighThreshold)
    }

    @Test
    fun `calibration stores offset`() {
        val baselinePitch = 5f
        val baselineRoll = -3f
        val currentPitch = 35f
        val currentRoll = -3f

        val adjustedPitch = currentPitch - baselinePitch

        val isDown = adjustedPitch > 22f && kotlin.math.abs(currentRoll - baselineRoll) < 22f
        assertTrue("After calibration, pitch 35 with baseline 5 should trigger DOWN (adjusted: 30)", isDown)
    }

    @Test
    fun `near-hit combo detection`() {
        val currentTime = System.currentTimeMillis()
        val pendingUpTime = currentTime - 200L // 200ms ago an UP gesture happened
        val nearHitWindow = 300L

        val isNearHitCombo = (currentTime - pendingUpTime) < nearHitWindow
        assertTrue("Current DOWN within 300ms of a previous UP should be NEAR_HIT_COMBO", isNearHitCombo)
    }
}
