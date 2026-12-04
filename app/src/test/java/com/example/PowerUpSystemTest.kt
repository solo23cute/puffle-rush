package com.example

import com.example.domain.PowerUpEffects
import com.example.domain.PowerUpKind
import com.example.domain.PowerUpSpawner
import com.example.domain.PowerUpTimers
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PowerUpSystemTest {

    @Test
    fun spawnerWaitsForFirstThresholdThenRespectsGaps() {
        val spawner = PowerUpSpawner(random = Random(7))
        assertEquals(PowerUpSpawner.FIRST_SPAWN_METERS, spawner.nextSpawnDistanceMeters)
        assertTrue("First orb should arrive early in a run", spawner.nextSpawnDistanceMeters <= 120L)

        assertNull(spawner.poll(0L))
        assertNull(spawner.poll(spawner.nextSpawnDistanceMeters - 1L))

        val first = spawner.poll(PowerUpSpawner.FIRST_SPAWN_METERS)
        assertNotNull(first)
        assertEquals(1, spawner.spawnedCount)
        assertTrue("Orb enters from the right edge", first!!.normX >= 1.0f && first.normX <= 1.2f)
        assertTrue("Orb floats above the hills", first.heightPx in 40f..200f)

        val gapStart = spawner.nextSpawnDistanceMeters
        val gap = gapStart - first.atDistanceMeters
        assertTrue("Gap $gap must stay in the tuned band", gap in PowerUpSpawner.MIN_GAP_METERS..PowerUpSpawner.MAX_GAP_METERS)
        assertNull(spawner.poll(gapStart - 1L))
        val second = spawner.poll(gapStart)
        assertNotNull(second)
        assertEquals(gapStart, second!!.atDistanceMeters)
        assertEquals(2, spawner.spawnedCount)
    }

    @Test
    fun everyPowerUpKindAppearsBeforeAnyKindRepeats() {
        val spawner = PowerUpSpawner(random = Random(11))
        val seen = mutableListOf<PowerUpKind>()
        var distance = 0L
        repeat(PowerUpKind.entries.size) {
            distance = spawner.nextSpawnDistanceMeters
            seen += spawner.poll(distance)!!.kind
        }
        assertEquals(
            "One full bag must cover every kind exactly once",
            PowerUpKind.entries.toSet(),
            seen.toSet()
        )
        assertEquals(PowerUpKind.entries.size, seen.size)
    }

    @Test
    fun spawnerCyclesThroughEveryPowerUpKind() {
        val spawner = PowerUpSpawner(random = Random(1234))
        val seen = mutableSetOf<PowerUpKind>()
        var distance = 0L
        while (distance < 40_000L) {
            distance += 50L
            spawner.poll(distance)?.let { seen.add(it.kind) }
        }
        assertEquals(PowerUpKind.entries.toSet(), seen)
        assertTrue(spawner.spawnedCount > 40)
    }

    @Test
    fun resetRestartsSpawnCadence() {
        val spawner = PowerUpSpawner(random = Random(3))
        spawner.poll(500L)
        assertTrue(spawner.spawnedCount > 0)

        spawner.reset()
        assertEquals(PowerUpSpawner.FIRST_SPAWN_METERS, spawner.nextSpawnDistanceMeters)
        assertEquals(0, spawner.spawnedCount)
        assertNull(spawner.poll(PowerUpSpawner.FIRST_SPAWN_METERS - 1L))
        assertNotNull(spawner.poll(PowerUpSpawner.FIRST_SPAWN_METERS))
    }

    @Test
    fun timersTickDownAndExpire() {
        val activated = PowerUpTimers().activate(PowerUpKind.COIN_MAGNET)
        assertTrue(activated.isActive(PowerUpKind.COIN_MAGNET))
        assertEquals(8f, activated.remainingSeconds(PowerUpKind.COIN_MAGNET), 0.001f)

        val partial = activated.tick(3f)
        assertEquals(5f, partial.remainingSeconds(PowerUpKind.COIN_MAGNET), 0.001f)
        assertTrue(partial.isActive(PowerUpKind.COIN_MAGNET))

        val expired = partial.tick(5.5f)
        assertFalse(expired.isActive(PowerUpKind.COIN_MAGNET))
        assertTrue(expired.activeKinds.isEmpty())
        assertEquals(PowerUpTimers(), expired)
    }

    @Test
    fun collectingTheSameOrbAgainRefreshesInsteadOfStacking() {
        val ticked = PowerUpTimers().activate(PowerUpKind.SPEED_SURGE).tick(4f)
        assertEquals(2f, ticked.remainingSeconds(PowerUpKind.SPEED_SURGE), 0.001f)

        val refreshed = ticked.activate(PowerUpKind.SPEED_SURGE)
        assertEquals(PowerUpKind.SPEED_SURGE.durationSeconds, refreshed.remainingSeconds(PowerUpKind.SPEED_SURGE), 0.001f)
        assertEquals(1, refreshed.activeKinds.size)
    }

    @Test
    fun powerUpsRunOnIndependentTimers() {
        val both = PowerUpTimers()
            .activate(PowerUpKind.SPEED_SURGE)
            .activate(PowerUpKind.STAR_SHIELD)
        assertEquals(2, both.activeKinds.size)

        val afterShieldExpires = both.tick(5.5f)
        assertFalse(afterShieldExpires.isActive(PowerUpKind.STAR_SHIELD))
        assertTrue(afterShieldExpires.isActive(PowerUpKind.SPEED_SURGE))
        assertEquals(0.5f, afterShieldExpires.remainingSeconds(PowerUpKind.SPEED_SURGE), 0.01f)
    }

    @Test
    fun temporaryBuffsOnlyApplyWhileTheirTimerRuns() {
        val none = PowerUpTimers()
        assertEquals(1f, PowerUpEffects.speedMultiplier(none), 0.001f)
        assertNull(PowerUpEffects.coinMagnetProfile(none))
        assertFalse(PowerUpEffects.isInvincible(none))

        val surged = none.activate(PowerUpKind.SPEED_SURGE)
        assertEquals(PowerUpEffects.SPEED_MULTIPLIER, PowerUpEffects.speedMultiplier(surged), 0.001f)
        assertEquals(1f, PowerUpEffects.speedMultiplier(surged.tick(6.5f)), 0.001f)

        val magnet = PowerUpEffects.coinMagnetProfile(none.activate(PowerUpKind.COIN_MAGNET))
        assertNotNull(magnet)
        assertTrue(magnet!!.rangeX > 0.078f)
        assertTrue(magnet.rangeY > 56f)
        assertTrue(magnet.pullRate > 8.5f)

        val shielded = none.activate(PowerUpKind.STAR_SHIELD)
        assertTrue(PowerUpEffects.isInvincible(shielded))
        assertFalse(PowerUpEffects.isInvincible(shielded.tick(5.1f)))
    }

    @Test
    fun scorePrismGoldRushAndSuperBounceOnlyApplyWhileActive() {
        val none = PowerUpTimers()
        assertEquals(1L, PowerUpEffects.rewardMultiplier(none, PowerUpKind.SCORE_PRISM))
        assertEquals(1L, PowerUpEffects.rewardMultiplier(none, PowerUpKind.GOLD_RUSH))
        assertEquals(1f, PowerUpEffects.jumpMultiplier(none), 0.001f)
        assertEquals(1f, PowerUpEffects.gravityMultiplier(none), 0.001f)

        assertEquals(2L, PowerUpEffects.rewardMultiplier(none.activate(PowerUpKind.SCORE_PRISM), PowerUpKind.SCORE_PRISM))
        assertEquals(2L, PowerUpEffects.rewardMultiplier(none.activate(PowerUpKind.GOLD_RUSH), PowerUpKind.GOLD_RUSH))
        // The shared multiplier path keeps each orb's payout separate.
        assertEquals(1L, PowerUpEffects.rewardMultiplier(none.activate(PowerUpKind.GOLD_RUSH), PowerUpKind.SCORE_PRISM))
        assertEquals(1L, PowerUpEffects.rewardMultiplier(none.activate(PowerUpKind.SCORE_PRISM), PowerUpKind.GOLD_RUSH))
        assertEquals(
            PowerUpEffects.SUPER_BOUNCE_JUMP_MULTIPLIER,
            PowerUpEffects.jumpMultiplier(none.activate(PowerUpKind.SUPER_BOUNCE)),
            0.001f
        )
        assertEquals(
            PowerUpEffects.SUPER_BOUNCE_GRAVITY_MULTIPLIER,
            PowerUpEffects.gravityMultiplier(none.activate(PowerUpKind.SUPER_BOUNCE)),
            0.001f
        )
    }

    @Test
    fun scoreAndCoinAwardsDoubleEverySourceWhileBuffed() {
        val prism = PowerUpTimers().activate(PowerUpKind.SCORE_PRISM)
        val gold = PowerUpTimers().activate(PowerUpKind.GOLD_RUSH)

        // Sky ring, pet capsule, cloud soar and level-clear score awards
        assertEquals(360L, PowerUpEffects.scoreAward(180L, prism))
        assertEquals(500L, PowerUpEffects.scoreAward(250L, prism))
        assertEquals(240L, PowerUpEffects.scoreAward(120L, prism))
        assertEquals(280L, PowerUpEffects.scoreAward(140L, prism))
        assertEquals(180L, PowerUpEffects.scoreAward(180L, PowerUpTimers()))
        assertEquals("Gold Rush must not double score", 180L, PowerUpEffects.scoreAward(180L, gold))

        // Sky ring, cloud soar, shield smash and level-clear coin payouts
        assertEquals(28L, PowerUpEffects.coinAward(14L, gold))
        assertEquals(12L, PowerUpEffects.coinAward(6L, gold))
        assertEquals(4L, PowerUpEffects.coinAward(2L, gold))
        assertEquals(14L, PowerUpEffects.coinAward(14L, PowerUpTimers()))
        assertEquals("Score Prism must not double coins", 14L, PowerUpEffects.coinAward(14L, prism))
    }

    @Test
    fun allSixKindsSpawnAndExpireOnTheirOwn() {
        assertEquals(6, PowerUpKind.entries.size)
        assertEquals(
            "HUD labels must stay distinct",
            PowerUpKind.entries.size,
            PowerUpKind.entries.map { it.hudLabel }.toSet().size
        )
        PowerUpKind.entries.forEach { kind ->
            val active = PowerUpTimers().activate(kind)
            assertTrue(active.isActive(kind))
            assertFalse(active.tick(kind.durationSeconds + 0.1f).isActive(kind))
        }
    }

    @Test
    fun zeroOrNegativeTicksLeaveStateUntouched() {
        val active = PowerUpTimers().activate(PowerUpKind.COIN_MAGNET)
        assertEquals(active, active.tick(0f))
        assertEquals(active, active.tick(-1f))
        assertEquals(PowerUpTimers(), PowerUpTimers().tick(1f))
    }
}
