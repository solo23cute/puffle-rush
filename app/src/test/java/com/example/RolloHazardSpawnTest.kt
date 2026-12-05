package com.example

import com.example.ui.screens.RolloHazardKind
import com.example.ui.screens.hazardKindForBiome
import com.example.ui.screens.hazardLaneForSpawn
import com.example.ui.screens.hazardSpawnIntervalMeters
import com.example.ui.screens.isNearMissEngaged
import com.example.ui.screens.rolloutLanes
import com.example.ui.screens.shouldAwardNearMiss
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RolloHazardSpawnTest {

    private val biomes = listOf("Meadow", "Forest", "Crystal", "Candy", "Desert", "Ocean", "Snow", "Neon")

    @Test
    fun everyBiomeCanSpawnOverhead() {
        for (biome in biomes) {
            val canSpawnOverhead = (0..99).any { i ->
                hazardKindForBiome(biome, i / 100f) == RolloHazardKind.OVERHEAD
            }
            assertTrue("$biome should be able to spawn OVERHEAD", canSpawnOverhead)
        }
    }

    @Test
    fun biomeWeightsAlwaysReturnAKind() {
        for (biome in biomes) {
            for (i in 0..99) {
                val kind = hazardKindForBiome(biome, i / 100f)
                assertTrue(kind in RolloHazardKind.values())
            }
        }
    }

    @Test
    fun biomePersonalitiesAreDistinct() {
        // Desert favors crates; Crystal favors spikes.
        assertEquals(RolloHazardKind.CRATE, hazardKindForBiome("Desert", 0.01f))
        assertEquals(RolloHazardKind.SPIKE, hazardKindForBiome("Crystal", 0.30f))
        assertEquals(RolloHazardKind.SLIME, hazardKindForBiome("Forest", 0.80f))
    }

    @Test
    fun laneNeverRepeatsPreviousHazardLane() {
        var last = 99
        repeat(500) {
            val lane = hazardLaneForSpawn(last, Random(it))
            assertTrue(lane in rolloutLanes)
            assertTrue("lane $lane repeated previous $last", lane != last)
            last = lane
        }
    }

    @Test
    fun spawnIntervalStaysWithinFairBoundsAndRisesWithSpeed() {
        val slow = hazardSpawnIntervalMeters(0.5f)
        val fast = hazardSpawnIntervalMeters(1.5f)
        assertTrue(slow >= 0.55f && slow <= 0.95f)
        assertTrue(fast >= 0.55f && fast <= 0.95f)
        assertTrue("higher speed should not tighten spacing", fast >= slow)
    }

    @Test
    fun spawnIntervalClampsAtExtremes() {
        assertEquals(0.55f, hazardSpawnIntervalMeters(-5f), 0.0001f)
        assertEquals(0.95f, hazardSpawnIntervalMeters(99f), 0.0001f)
    }

    @Test
    fun engagementRequiresSameLaneAndCloseApproach() {
        assertTrue(isNearMissEngaged(laneMatches = true, distanceX = 0.05f))
        assertTrue(isNearMissEngaged(laneMatches = true, distanceX = -0.05f))
        assertTrue(!isNearMissEngaged(laneMatches = false, distanceX = 0.05f))
        assertTrue(!isNearMissEngaged(laneMatches = true, distanceX = 0.30f))
    }

    @Test
    fun nearMissAwardsOnlyWhenEngagedAndBehindAndIntact() {
        assertTrue(
            shouldAwardNearMiss(
                laneMatches = true, engaged = true, alreadyPassed = false,
                smashed = false, behindPlayer = true
            )
        )
    }

    @Test
    fun nearMissNeverAwardsTwiceForSameHazard() {
        assertTrue(
            !shouldAwardNearMiss(
                laneMatches = true, engaged = true, alreadyPassed = true,
                smashed = false, behindPlayer = true
            )
        )
    }

    @Test
    fun nearMissDoesNotFireForHazardsThePlayerDidNotDodge() {
        // Never in the lane near the player, so not engaged.
        assertTrue(
            !shouldAwardNearMiss(
                laneMatches = true, engaged = false, alreadyPassed = false,
                smashed = false, behindPlayer = true
            )
        )
        // Lane no longer matches (player walked elsewhere).
        assertTrue(
            !shouldAwardNearMiss(
                laneMatches = false, engaged = true, alreadyPassed = false,
                smashed = false, behindPlayer = true
            )
        )
        // Smashed (bounce/shield) is not a dodge.
        assertTrue(
            !shouldAwardNearMiss(
                laneMatches = true, engaged = true, alreadyPassed = false,
                smashed = true, behindPlayer = true
            )
        )
        // Hazard not yet behind the player.
        assertTrue(
            !shouldAwardNearMiss(
                laneMatches = true, engaged = true, alreadyPassed = false,
                smashed = false, behindPlayer = false
            )
        )
    }
}
