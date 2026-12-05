package com.example

import com.example.data.model.ArcadePowerUpType
import com.example.ui.screens.rollo.EngineStepEvent
import com.example.ui.screens.rollo.HazardKind3D
import com.example.ui.screens.rollo.PickupKind3D
import com.example.ui.screens.rollo.Roller3DWorldState
import com.example.ui.screens.rollo.RollerAbilityFlags
import com.example.ui.screens.rollo.RollerProjection
import com.example.ui.screens.rollo.TrackHazard3D
import com.example.ui.screens.rollo.TrackPickup3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Roller3DEngineTest {

    @Test
    fun perspectiveProjectionScalesDownWithDepthAndAppliesHorizonFog() {
        val near = RollerProjection.project(
            wx = 0f, wy = 0f, wz = 4f,
            camX = 0f, camY = 2.7f, camZ = -3.85f,
            viewportW = 1080f, viewportH = 2200f
        )
        val far = RollerProjection.project(
            wx = 0f, wy = 0f, wz = 36f,
            camX = 0f, camY = 2.7f, camZ = -3.85f,
            viewportW = 1080f, viewportH = 2200f
        )
        val behind = RollerProjection.project(
            wx = 0f, wy = 0f, wz = -5f,
            camX = 0f, camY = 2.7f, camZ = -3.85f,
            viewportW = 1080f, viewportH = 2200f
        )

        assertNotNull(near)
        assertNotNull(far)
        assertNull("Points behind near clip must return null", behind)
        assertTrue("Near scale (${near!!.scale}) should exceed far scale (${far!!.scale})", near.scale > far.scale)
        assertTrue("Far point should sit higher toward horizon than near point", far.screenY < near.screenY)
        assertTrue("Far horizon fog should be greater than near", far.fogFactor > near.fogFactor)
    }

    @Test
    fun starterWorldGeneratesFloatingIslandsGemsAndJumpPads() {
        val world = Roller3DWorldState(initialLevelNumber = 1, random = Random(42))
        assertTrue("Should generate chunks out to horizon", world.chunks.size >= 3)
        assertTrue(
            "Starter track should contain Jump Pads",
            world.pickups.any { it.kind == PickupKind3D.JUMP_PAD }
        )
        assertTrue(
            "Starter track should contain iconic purple Rollo gems",
            world.pickups.any { it.kind == PickupKind3D.ROLLO_GEM }
        )
        assertNotNull(
            "Player should start grounded on first island",
            world.groundHeightAt(0f, 0f, world.playerY)
        )
    }

    @Test
    fun jumpPadLaunchesPuffleAndSteeringClampsBounds() {
        val world = Roller3DWorldState(initialLevelNumber = 1, random = Random(7))
        val abilities = RollerAbilityFlags()
        world.pickups.clear()
        world.hazards.clear()

        world.pickups.add(TrackPickup3D(999L, x = 0f, y = 0.04f, z = 0.35f, kind = PickupKind3D.JUMP_PAD))
        val events = world.step(0.04f, abilities, isRunning = true)

        assertTrue("Should emit JumpPadLaunched event", events.any { it is EngineStepEvent.JumpPadLaunched })
        assertTrue("Jump pad should impart strong upward velocity", world.playerVelY > 10f)

        world.steerByDeltaNorm(5.0f)
        assertTrue(world.targetX <= 3.8f)
        world.steerByDeltaNorm(-10.0f)
        assertTrue(world.targetX >= -3.8f)
    }

    @Test
    fun obstacleHitEndsRunAndDeductsPointsWhileInvincibilitySmashesHarmlessly() {
        val world = Roller3DWorldState(initialLevelNumber = 1, random = Random(11))
        val abilities = RollerAbilityFlags()
        world.hazards.clear()
        world.score = 100L

        // Unprotected obstacle hit -> ends run & loses points
        world.hazards.add(
            TrackHazard3D(
                id = 500L,
                x = world.playerX,
                y = 0f,
                z = world.playerZ + 0.15f,
                halfWidth = 0.45f,
                height = 0.8f,
                kind = HazardKind3D.BOULDER
            )
        )
        val crashEvents = world.step(0.03f, abilities, isRunning = true)
        val endEvent = crashEvents.filterIsInstance<EngineStepEvent.RunEndedByObstacleOrFall>().firstOrNull()
        assertNotNull("Expected run-ending obstacle collision", endEvent)
        assertTrue("Expected point penalty on collision", (endEvent?.lostPoints ?: 0L) > 0L)
        assertTrue("Score should decrease after obstacle hit", world.score < 100L)

        // Now reset with Starlight Invincibility active -> smashes crate & continues!
        world.resetWorld(1, abilities)
        world.hazards.clear()
        world.timedPowerUps = world.timedPowerUps.activate(ArcadePowerUpType.INVINCIBILITY_STAR)
        world.hazards.add(
            TrackHazard3D(
                id = 501L,
                x = world.playerX,
                y = 0f,
                z = world.playerZ + 0.15f,
                halfWidth = 0.45f,
                height = 0.8f,
                kind = HazardKind3D.CRATE
            )
        )
        val smashEvents = world.step(0.03f, abilities, isRunning = true)
        assertTrue("Invincible Puffle should smash hazard instead of ending run", smashEvents.any { it is EngineStepEvent.HazardSmashed })
        assertTrue("Run should continue without ending", smashEvents.none { it is EngineStepEvent.RunEndedByObstacleOrFall })
    }

    @Test
    fun fallingIntoCrystalOceanEndsRunWithWaterSplash() {
        val world = Roller3DWorldState(initialLevelNumber = 1, random = Random(3))
        val abilities = RollerAbilityFlags(hasShield = false)
        world.score = 80L
        world.playerX = 12.0f // far outside any island deck
        world.playerY = RollerProjection.BASE_OCEAN_Y + 0.6f
        world.playerVelY = -4.0f

        val events = world.step(0.03f, abilities, isRunning = true)
        val fallEvent = events.filterIsInstance<EngineStepEvent.RunEndedByObstacleOrFall>().firstOrNull()
        assertNotNull("Falling into ocean should end the run", fallEvent)
        assertEquals(true, fallEvent?.fellInWater)
        assertTrue(world.waterSplashTimer > 0f)
    }
}
