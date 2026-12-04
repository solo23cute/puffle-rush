package com.example

import com.example.domain.DashRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DashRulesTest {

    @Test
    fun meterGainClampsAtFull() {
        assertEquals(20f, DashRules.gain(0f, 20f), 0.0001f)
        assertEquals(100f, DashRules.gain(95f, 20f), 0.0001f)
        assertEquals(100f, DashRules.gain(100f, 5f), 0.0001f)
    }

    @Test
    fun fullMeterIsNeededToSpend() {
        assertFalse(DashRules.isFull(99f))
        assertTrue(DashRules.isFull(100f))
        assertEquals(40f, DashRules.spend(40f), 0.0001f)
        assertEquals(0f, DashRules.spend(100f), 0.0001f)
    }

    @Test
    fun coinAndBossGainsAreMeaningful() {
        assertEquals(40f, DashRules.gain(0f, DashRules.COIN_GAIN * 20), 0.0001f)
        assertEquals(35f, DashRules.gain(0f, DashRules.BOSS_GAIN), 0.0001f)
        assertEquals(250f, DashRules.MILESTONE_METERS, 0.0001f)
        assertEquals(100f, DashRules.gain(95f, DashRules.MILESTONE_GAIN), 0.0001f)
    }

    @Test
    fun chargedDashesLastLongerAndCap() {
        assertEquals(1.1f, DashRules.dashDuration(0f), 0.0001f)
        assertEquals(1.55f, DashRules.dashDuration(0.45f), 0.0001f)
        assertEquals(2f, DashRules.dashDuration(5f), 0.0001f)
    }
}
