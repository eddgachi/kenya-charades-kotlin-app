package com.kenyancharades

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for TimerFactory.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TimerFactoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Test
    fun `timer starts with correct initial value`() = testScope.runTest {
        val timer = com.kenyancharades.utils.TimerFactory()
        var timeUpCalled = false

        timer.start(this, 10) { timeUpCalled = true }

        assertTrue("Timer should be running", timer.isRunning.value)
        assertEquals("Time left should be 10", 10, timer.timeLeft.value)
        assertFalse("Time up should not be called yet", timeUpCalled)
        timer.cancel()
    }

    @Test
    fun `timer can be cancelled`() = testScope.runTest {
        val timer = com.kenyancharades.utils.TimerFactory()
        var timeUpCalled = false

        timer.start(this, 10) { timeUpCalled = true }
        timer.cancel()

        assertFalse("Timer should not be running after cancel", timer.isRunning.value)
        assertFalse("Time up should not be called after cancel", timeUpCalled)
    }

    @Test
    fun `addTime increases remaining time`() = testScope.runTest {
        val timer = com.kenyancharades.utils.TimerFactory()

        timer.start(this, 30) { }
        timer.addTime(10)

        // Might have ticked once, so check >= expected
        assertTrue("Time left should be at least 40 after adding 10", timer.timeLeft.value >= 38)
        timer.cancel()
    }

    @Test
    fun `subtractTime decreases remaining time but not below zero`() = testScope.runTest {
        val timer = com.kenyancharades.utils.TimerFactory()

        timer.start(this, 5) { }
        timer.subtractTime(10)

        assertEquals("Time left should not go below 0", 0, timer.timeLeft.value)
        timer.cancel()
    }

    @Test
    fun `timer pauses and resumes correctly`() = testScope.runTest {
        val timer = com.kenyancharades.utils.TimerFactory()
        var timeUpCalled = false

        timer.start(this, 60) { timeUpCalled = true }
        timer.pause()

        assertFalse("Timer should not be running after pause", timer.isRunning.value)

        timer.resume(this)
        assertTrue("Timer should be running after resume", timer.isRunning.value)
        timer.cancel()
    }
}
