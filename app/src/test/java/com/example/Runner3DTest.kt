package com.example

import com.example.domain.Camera3D
import com.example.domain.Obstacle3D
import com.example.domain.Projection3D
import com.example.domain.RunnerLanes
import com.example.domain.RunnerMovement
import com.example.domain.Terrain3D
import com.example.domain.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs

class Runner3DTest {

    private val camera = Camera3D(
        position = Vec3(0f, 1.8f, -4f),
        pitch = 0f,
        fovY = (PI / 2).toFloat()
    )

    @Test
    fun aPointStraightAheadProjectsToTheScreenCentre() {
        val point = Projection3D.project(Vec3(0f, 1.8f, 0f), camera, width = 1000f, height = 800f)

        requireNotNull(point)
        assertEquals(500f, point.x, 0.01f)
        assertEquals(400f, point.y, 0.01f)
        assertEquals(100f, point.scale, 0.01f)
    }

    @Test
    fun distanceShrinksWhatTheCameraSees() {
        val near = Projection3D.project(Vec3(0f, 1.8f, 0f), camera, 1000f, 800f)!!
        val far = Projection3D.project(Vec3(0f, 1.8f, 6f), camera, 1000f, 800f)!!

        assertTrue(far.scale < near.scale)
        assertTrue(far.depth > near.depth)
    }

    @Test
    fun pointsBehindTheCameraAreCulled() {
        assertNull(Projection3D.project(Vec3(0f, 1.8f, -20f), camera, 1000f, 800f))
    }

    @Test
    fun lateralPositionMovesAcrossTheScreen() {
        val left = Projection3D.project(Vec3(-1.1f, 1.8f, 0f), camera, 1000f, 800f)!!
        val right = Projection3D.project(Vec3(1.1f, 1.8f, 0f), camera, 1000f, 800f)!!

        assertTrue(left.x < 500f)
        assertTrue(right.x > 500f)
        assertEquals(1000f - right.x, left.x, 0.01f)
    }

    @Test
    fun theCameraTiltLiftsTheHorizon() {
        val tilted = camera.copy(pitch = 0.17f)
        val level = Projection3D.project(Vec3(0f, 0f, 60f), camera, 1000f, 800f)!!
        val pitched = Projection3D.project(Vec3(0f, 0f, 60f), tilted, 1000f, 800f)!!

        assertTrue(pitched.y < level.y)
    }

    @Test
    fun lanesSitSymmetricAroundTheCentre() {
        assertEquals(0f, RunnerLanes.x(0), 0.0001f)
        assertEquals(-RunnerLanes.SPACING, RunnerLanes.x(-1), 0.0001f)
        assertEquals(RunnerLanes.SPACING, RunnerLanes.x(1), 0.0001f)
        assertEquals(RunnerLanes.SPACING, RunnerLanes.x(9), 0.0001f)
        assertEquals(-RunnerLanes.SPACING, RunnerLanes.x(-9), 0.0001f)
    }

    @Test
    fun obstacleDamageMatchesTheDesignSheet() {
        assertEquals(10, Obstacle3D.ROCK.damage)
        assertEquals(15, Obstacle3D.LOG.damage)
        assertEquals(25, Obstacle3D.SPIKE.damage)
        assertEquals(40, Obstacle3D.BOULDER.damage)
        assertTrue(Obstacle3D.BOULDER.height > Obstacle3D.ROCK.height)
    }

    @Test
    fun theGroundRollsInGentleContinuousHills() {
        var previous = Terrain3D.height(-50f)
        var maxStep = 0f
        var z = -50f
        while (z < 260f) {
            val height = Terrain3D.height(z)
            assertTrue("height $height at $z", height in -3.3f..3.3f)
            maxStep = maxOf(maxStep, abs(height - previous))
            previous = height
            z += 0.5f
        }
        assertTrue("step $maxStep", maxStep < 0.25f)
    }

    @Test
    fun slopesStayFairForGameplay() {
        var z = -50
        while (z < 400) {
            assertTrue("slope at $z", abs(Terrain3D.slopeAt(z.toFloat())) < 0.25f)
            z += 2
        }
    }

    @Test
    fun theTrackActuallyHasHills() {
        val heights = (0..220).map { Terrain3D.height(it * 2f) }

        assertTrue(heights.max() - heights.min() > 1.5f)
    }

    @Test
    fun aBlockedSpawnStillLeavesAFreeLane() {
        assertEquals(0, RunnerLanes.freeLane(listOf(-1, 1)))
        assertEquals(-1, RunnerLanes.freeLane(listOf(0)))
    }

    @Test
    fun continuousMovementClampsToBounds() {
        assertEquals(-2.2f, RunnerMovement.clampX(-5f), 0.0001f)
        assertEquals(2.2f, RunnerMovement.clampX(5f), 0.0001f)
        assertEquals(0.7f, RunnerMovement.clampX(0.7f), 0.0001f)
    }

    @Test
    fun collisionDistanceCheckUsesRealPosition() {
        assertTrue(RunnerMovement.withinRange(0f, 0.5f, 0.8f))
        assertFalse(RunnerMovement.withinRange(0f, 2.0f, 0.8f))
        assertEquals(1.2f, RunnerMovement.horizontalDistance(-0.4f, 0.8f), 0.0001f)
    }

}
