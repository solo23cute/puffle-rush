package com.example

import com.example.ui.components.PuffleBodyState
import com.example.ui.components.PufflePhysicsSolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PufflePhysicsTest {

    @Test
    fun fallingPuffleBouncesOffFloorWithRestitutionAndSquash() {
        var state = PuffleBodyState(
            x = 200f,
            y = 100f,
            vx = 180f,
            vy = 420f
        )

        var bounced = false
        repeat(25) {
            val result = PufflePhysicsSolver.step(
                state = state,
                dt = 0.016f,
                boundsWidth = 500f,
                boundsTop = 0f,
                baseFloorY = 240f,
                radiusPx = 32f,
                waveAmplitudePx = 0f
            )
            state = result.state
            if (result.didBounceFloor) {
                bounced = true
                assertTrue(state.vy < 0f)
                assertTrue(state.squashX > 1f)
                assertTrue(state.squashY < 1f)
                assertTrue(result.impactStrength > 0f)
            }
        }
        assertTrue("Expected Puffle to bounce off floor", bounced)
        assertTrue(state.bounceCount >= 1)
    }

    @Test
    fun puffleReflectsOffScreenWallsAndAdvancesRollAngle() {
        val initial = PuffleBodyState(
            x = 465f,
            y = 140f,
            vx = 600f,
            vy = 0f,
            angleDeg = 0f
        )

        val result = PufflePhysicsSolver.step(
            state = initial,
            dt = 0.02f,
            boundsWidth = 500f,
            boundsTop = 0f,
            baseFloorY = 260f,
            radiusPx = 30f,
            waveAmplitudePx = 0f
        )

        assertTrue(result.didBounceWall)
        assertTrue("Expected horizontal velocity to reverse off right wall", result.state.vx < 0f)
        assertEquals(470f, result.state.x, 0.01f)
        assertTrue(result.state.squashX < 1f)
        assertTrue(result.state.squashY > 1f)
    }

    @Test
    fun divingDownhillIncreasesRollingVelocityAndRotatesPuffle() {
        // Pick a position along the curve with positive slope (downhill)
        val width = 600f
        val xPos = 100f
        val slope = PufflePhysicsSolver.terrainSlope(xPos, width, waveAmplitudePx = 28f, wavePhase = 0f)
        assertTrue("Expected positive downhill slope at x=$xPos, got $slope", slope > 0f)

        val surfaceY = PufflePhysicsSolver.terrainSurfaceY(xPos, width, 240f, waveAmplitudePx = 28f, wavePhase = 0f)
        val radius = 32f
        val grounded = PuffleBodyState(
            x = xPos,
            y = surfaceY - radius + 2f,
            vx = 180f,
            vy = 40f,
            isGrounded = true,
            isDiving = true
        )

        val result = PufflePhysicsSolver.step(
            state = grounded,
            dt = 0.016f,
            boundsWidth = width,
            boundsTop = 0f,
            baseFloorY = 240f,
            radiusPx = radius,
            waveAmplitudePx = 28f,
            wavePhase = 0f
        )

        assertTrue("Downhill dive should accelerate forward roll", result.state.vx > grounded.vx)
        assertTrue("Rolling forward must increase roll angle", result.state.angleDeg > 0f)
    }
}
