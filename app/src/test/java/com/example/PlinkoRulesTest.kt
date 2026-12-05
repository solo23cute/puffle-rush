package com.example

import com.example.ui.screens.PlinkoRules
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlinkoRulesTest {

    @Test
    fun freeRewardTriggersEveryFourthDrop() {
        assertFalse(PlinkoRules.shouldGrantFreeReward(0))
        assertFalse(PlinkoRules.shouldGrantFreeReward(1))
        assertFalse(PlinkoRules.shouldGrantFreeReward(2))
        assertFalse(PlinkoRules.shouldGrantFreeReward(3))
        assertTrue(PlinkoRules.shouldGrantFreeReward(4))
        assertFalse(PlinkoRules.shouldGrantFreeReward(5))
        assertTrue(PlinkoRules.shouldGrantFreeReward(8))
    }

    @Test
    fun affordabilityChecks() {
        assertTrue(PlinkoRules.canAfford(100L, 50L))
        assertTrue(PlinkoRules.canAfford(50L, 50L))
        assertFalse(PlinkoRules.canAfford(49L, 50L))
    }
}