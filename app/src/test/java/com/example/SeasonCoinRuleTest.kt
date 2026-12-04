package com.example

import com.example.ui.components.HollowSeason
import com.example.ui.components.careCoinReward
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The season coin rule is shared by the online award, the offline award and the care-button
 * preview, so a change here must keep every path in step.
 */
class SeasonCoinRuleTest {

    @Test
    fun frostbiteWinterAddsFlatThreeCoins() {
        assertEquals(13L, HollowSeason.FROSTBITE_WINTER.careCoinReward(10L))
        assertEquals(5L, HollowSeason.FROSTBITE_WINTER.careCoinReward(2L))
    }

    @Test
    fun candySummerRoundsUpToAtLeastFourExtraCoins() {
        assertEquals(14L, HollowSeason.CANDY_SUMMER.careCoinReward(10L))
        assertEquals(25L, HollowSeason.CANDY_SUMMER.careCoinReward(20L))
    }

    @Test
    fun otherSeasonsPayTheBaseReward() {
        assertEquals(10L, HollowSeason.SPRING_FROSTING.careCoinReward(10L))
        assertEquals(10L, HollowSeason.CARAMEL_AUTUMN.careCoinReward(10L))
    }
}
