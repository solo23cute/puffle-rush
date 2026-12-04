package com.example.domain

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** A point in the runner's 3D world: X across the road, Y up, Z forward. */
data class Vec3(val x: Float, val y: Float, val z: Float)

/** A projected point plus the pixels-per-metre scale at that depth. */
data class ScreenPoint(val x: Float, val y: Float, val scale: Float, val depth: Float)

/**
 * Simple pinhole camera for the 3D runner. It sits behind the Puffle, looking down the +Z axis,
 * tilted down slightly so the road fills the lower screen.
 */
data class Camera3D(
    val position: Vec3,
    /** Downward tilt in radians. */
    val pitch: Float,
    val fovY: Float
)

object Projection3D {
    const val NEAR_PLANE = 0.12f

    /** Projects a world point to screen pixels, or null when it is behind the camera. */
    fun project(
        point: Vec3,
        camera: Camera3D,
        width: Float,
        height: Float
    ): ScreenPoint? {
        val dx = point.x - camera.position.x
        val dy = point.y - camera.position.y
        val dz = point.z - camera.position.z

        val cp = cos(camera.pitch)
        val sp = sin(camera.pitch)

        // Camera basis: right = (1,0,0), up = (0, cos p, sin p), forward = (0, -sin p, cos p)
        val viewX = dx
        val viewY = dy * cp + dz * sp
        val viewZ = -dy * sp + dz * cp

        if (viewZ <= NEAR_PLANE) return null

        val focal = height * 0.5f / tan(camera.fovY * 0.5f)
        return ScreenPoint(
            x = width * 0.5f + viewX * focal / viewZ,
            y = height * 0.5f - viewY * focal / viewZ,
            scale = focal / viewZ,
            depth = viewZ
        )
    }
}

/** The rolling 3D ground the Puffle rolls down: a few long sine waves, bounded and gentle. */
object Terrain3D {
    fun height(worldZ: Float): Float =
        sin(worldZ * 0.055f) * 1.15f +
            sin(worldZ * 0.021f + 1.3f) * 1.75f +
            sin(worldZ * 0.11f + 0.7f) * 0.22f

    /** Rise per metre at a world position, used for downhill speed and camera tilt. */
    fun slopeAt(worldZ: Float): Float = height(worldZ + 0.5f) - height(worldZ - 0.5f)
}

object RunnerLanes {
    const val SPACING = 1.1f
    val lanes = listOf(-1, 0, 1)

    fun x(lane: Int): Float = lane.coerceIn(-1, 1) * SPACING

    /** First lane that is not blocked; used to guarantee the spawn always leaves a way through. */
    fun freeLane(blocked: Collection<Int>): Int = lanes.firstOrNull { it !in blocked } ?: 0
}

/** Obstacle types with the design sheet's damage numbers and the height a jump must clear. */
enum class Obstacle3D(val damage: Int, val height: Float, val radius: Float) {
    ROCK(damage = 10, height = 0.55f, radius = 0.55f),
    LOG(damage = 15, height = 0.62f, radius = 0.80f),
    SPIKE(damage = 25, height = 0.82f, radius = 0.50f),
    BOULDER(damage = 40, height = 0.98f, radius = 0.62f),
    CRATE(damage = 0, height = 1.15f, radius = 0.70f),
    BARRIER(damage = 30, height = 0.85f, radius = 0.65f);

    companion object {
        fun roll(): Obstacle3D = entries.random()
    }
}


/** Continuous left/right movement helpers for the 3D run. */
object RunnerMovement {
    const val MIN_X = -2.2f
    const val MAX_X = 2.2f

    fun clampX(x: Float): Float = x.coerceIn(MIN_X, MAX_X)

    /** True when the player is close enough horizontally to interact with an object. */
    fun withinRange(playerX: Float, objectX: Float, radius: Float): Boolean =
        kotlin.math.abs(playerX - objectX) < radius

    fun horizontalDistance(playerX: Float, objectX: Float): Float =
        kotlin.math.abs(playerX - objectX)
}
