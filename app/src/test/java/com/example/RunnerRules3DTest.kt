package com.example

import com.example.domain.RunnerRules3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RunnerRules3DTest {

    @Test
    fun slideTimerCountsDownAndStopsAtZero() {
        assertEquals(0.4f, RunnerRules3D.slideTimerAfter(0.6f, 0.2f), 0.0001f)
        assertEquals(0f, RunnerRules3D.slideTimerAfter(0.1f, 0.5f), 0.0001f)
        assertEquals(0f, RunnerRules3D.slideTimerAfter(0f, 0.5f), 0.0001f)
    }

    @Test
    fun slideOnTheGroundKeepsFallSpeedAndSlamsInTheAir() {
        assertEquals(0f, RunnerRules3D.slideFallVelocity(0f, 0f), 0.0001f)
        assertEquals(3f, RunnerRules3D.slideFallVelocity(0f, 3f), 0.0001f)
        assertEquals(-18f, RunnerRules3D.slideFallVelocity(0.8f, 4f), 0.0001f)
    }

    @Test
    fun bladeHitsOnlyWhenNotSlidingAndNotAboveIt() {
        assertTrue(RunnerRules3D.bladeHits(sliding = 0f, playerY = 0f))
        assertTrue(RunnerRules3D.bladeHits(sliding = 0f, playerY = 1.29f))
        assertFalse(RunnerRules3D.bladeHits(sliding = 0f, playerY = 1.3f))
        assertFalse(RunnerRules3D.bladeHits(sliding = 0.6f, playerY = 0f))
        // A slide that has just run out no longer clears the blade.
        assertTrue(RunnerRules3D.bladeHits(sliding = 0f, playerY = 0f))
    }

    @Test
    fun comboMultiplierClimbsToFiveTimes() {
        assertEquals(1L, RunnerRules3D.comboMultiplier(0))
        assertEquals(1L, RunnerRules3D.comboMultiplier(9))
        assertEquals(2L, RunnerRules3D.comboMultiplier(10))
        assertEquals(3L, RunnerRules3D.comboMultiplier(20))
        assertEquals(4L, RunnerRules3D.comboMultiplier(30))
        assertEquals(5L, RunnerRules3D.comboMultiplier(40))
        assertEquals(5L, RunnerRules3D.comboMultiplier(500))
    }

    @Test
    fun comboTimerExpiresAndPickupsExtendIt() {
        assertEquals(1.4f, RunnerRules3D.comboTimerAfter(2.4f, 1f), 0.0001f)
        assertEquals(0f, RunnerRules3D.comboTimerAfter(0.2f, 1f), 0.0001f)
        assertEquals(1, RunnerRules3D.comboAfterPickup(0))
        assertEquals(11, RunnerRules3D.comboAfterPickup(10))
        assertEquals(0, RunnerRules3D.comboAfterDamage())
    }
}
