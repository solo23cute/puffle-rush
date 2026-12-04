package com.example

import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.PowerJuice
import com.example.domain.GeneticsEngine
import com.example.ui.components.HollowBiome
import com.example.ui.components.PuffleBodyState
import com.example.ui.components.PufflePhysicsSolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SanctuaryLevelsAndAudioTest {

    @Test
    fun sanctuaryLevelsCoverAllBiomesWithAscendingGoals() {
        val levels = GameCatalog.sanctuaryLevels
        assertEquals(14, levels.size)
        assertEquals((1..14).toList(), levels.map { it.levelNumber })

        val biomeIds = HollowBiome.entries.map { it.name }.toSet()
        var previousGoal = 0L
        levels.forEach { lvl ->
            assertTrue("Biome ${lvl.biomeId} should exist", lvl.biomeId in biomeIds)
            assertTrue("Level ${lvl.levelNumber} goal should ascend", lvl.goalMeters > previousGoal)
            assertTrue(lvl.rewardCoins > 0L)
            assertTrue(lvl.rewardRp > 0L)
            assertTrue(lvl.featuredJuice in PowerJuice.entries)
            assertTrue(lvl.skyTopHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
            assertTrue(lvl.hillTopHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
            previousGoal = lvl.goalMeters
        }
    }

    @Test
    fun physicsSolverTriggersRightBumperOnEndOfLevelBounce() {
        val body = PuffleBodyState(x = 770f, y = 200f, vx = 520f, vy = 0f)
        val result = PufflePhysicsSolver.step(
            state = body,
            dt = 0.03f,
            boundsWidth = 800f,
            boundsTop = 40f,
            baseFloorY = 400f,
            radiusPx = 32f
        )
        assertTrue("Expected right-side end-of-level bumper hit", result.didHitRightBumper)
        assertTrue("Expected bounce back leftward", result.state.vx < 0f)
    }

    @Test
    fun calmingJingleLoopSynthesizesCleanAudio() {
        val samples = SoundEngine.synthesizeCalmingJingleLoop()
        assertTrue("Jingle buffer should cover multiple seconds", samples.size > 44100)
        assertTrue("Jingle should contain non-silent audio", samples.any { it.toInt() != 0 })
    }
}
