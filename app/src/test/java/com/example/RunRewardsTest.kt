package com.example

import com.example.domain.RunRewards
import org.junit.Assert.assertEquals
import org.junit.Test

class RunRewardsTest {

    @Test
    fun theDesignSheetExamplePaysOneHundredSeventy() {
        assertEquals(
            170L,
            RunRewards.coinsEarned(coinsCollected = 120L, distanceMeters = 500L)
        )
    }

    @Test
    fun distancePaysOneCoinPerTenMetres() {
        assertEquals(50L, RunRewards.distanceBonusCoins(500L))
        assertEquals(0L, RunRewards.distanceBonusCoins(9L))
        assertEquals(1L, RunRewards.distanceBonusCoins(10L))
        assertEquals(0L, RunRewards.distanceBonusCoins(-40L))
    }

    @Test
    fun aShortRunStillPaysTheMinimum() {
        assertEquals(RunRewards.MIN_RUN_COINS, RunRewards.coinsEarned(0L, 0L))
        assertEquals(RunRewards.MIN_RUN_COINS, RunRewards.coinsEarned(3L, 20L))
    }

    @Test
    fun collectingIsNeverLostToTheFormula() {
        assertEquals(120L, RunRewards.coinsEarned(120L, 0L))
        assertEquals(150L, RunRewards.coinsEarned(120L, 300L))
        assertEquals(170L, RunRewards.coinsEarned(170L, 0L))
    }

    @Test
    fun longerRunsAlwaysPayAtLeastAsMuch() {
        val short = RunRewards.coinsEarned(40L, 100L)
        val long = RunRewards.coinsEarned(40L, 900L)

        assertEquals(short + 80L, long)
    }
}
