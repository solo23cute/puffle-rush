package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.model.PetRecord
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure rigid-body + curved-slope rolling & bouncing physics state for a Puffle.
 */
data class PuffleBodyState(
    val x: Float = 200f,
    val y: Float = 180f,
    val vx: Float = 260f,
    val vy: Float = -120f,
    val angleDeg: Float = 0f,
    val angularVelDeg: Float = 0f,
    val squashX: Float = 1f,
    val squashY: Float = 1f,
    val isGrounded: Boolean = false,
    val isDiving: Boolean = false,
    val isDragging: Boolean = false,
    val bounceCount: Int = 0
)

data class PufflePhysicsConfig(
    val gravityPxPerSec2: Float = 1680f,
    val diveGravityMultiplier: Float = 2.1f,
    val restitution: Float = 0.74f,
    val wallRestitution: Float = 0.82f,
    val airDrag: Float = 0.08f,
    val groundFriction: Float = 0.18f,
    val slopeAccelFactor: Float = 1.8f,
    val maxHorizontalSpeed: Float = 1050f,
    val autoCruiseSpeed: Float = 210f
)

data class PuffleStepResult(
    val state: PuffleBodyState,
    val didBounceFloor: Boolean = false,
    val didBounceWall: Boolean = false,
    val impactStrength: Float = 0f
)

/**
 * Deterministic 2D physics solver supporting curved slope acceleration, restitution bounces,
 * wall reflections, dive slams, squash-and-stretch recovery, and slip-free wheel rotation.
 */
object PufflePhysicsSolver {

    fun terrainSurfaceY(
        xPx: Float,
        widthPx: Float,
        baseFloorY: Float,
        waveAmplitudePx: Float,
        wavePhase: Float = 0f
    ): Float {
        if (widthPx <= 1f || waveAmplitudePx <= 0f) return baseFloorY
        val nx = (xPx / widthPx).coerceIn(0f, 1f)
        val wave = sin((nx * 2.5f * PI + wavePhase).toDouble()).toFloat() * waveAmplitudePx +
            cos((nx * 1.15f * PI - wavePhase * 0.5f).toDouble()).toFloat() * (waveAmplitudePx * 0.45f)
        return baseFloorY + wave
    }

    fun terrainSlope(
        xPx: Float,
        widthPx: Float,
        waveAmplitudePx: Float,
        wavePhase: Float = 0f
    ): Float {
        if (widthPx <= 1f || waveAmplitudePx <= 0f) return 0f
        val eps = 2f
        val y1 = terrainSurfaceY(xPx - eps, widthPx, 0f, waveAmplitudePx, wavePhase)
        val y2 = terrainSurfaceY(xPx + eps, widthPx, 0f, waveAmplitudePx, wavePhase)
        return (y2 - y1) / (2f * eps)
    }

    fun applyImpulse(state: PuffleBodyState, dvx: Float, dvy: Float): PuffleBodyState =
        state.copy(
            vx = state.vx + dvx,
            vy = state.vy + dvy,
            isGrounded = if (dvy < -40f) false else state.isGrounded,
            squashX = if (abs(dvy) > 180f) 0.84f else state.squashX,
            squashY = if (abs(dvy) > 180f) 1.20f else state.squashY
        )

    fun step(
        state: PuffleBodyState,
        dt: Float,
        boundsWidth: Float,
        boundsTop: Float,
        baseFloorY: Float,
        radiusPx: Float,
        waveAmplitudePx: Float = 18f,
        wavePhase: Float = 0f,
        config: PufflePhysicsConfig = PufflePhysicsConfig()
    ): PuffleStepResult {
        if (state.isDragging || boundsWidth <= radiusPx * 2f) {
            return PuffleStepResult(state)
        }
        val safeDt = dt.coerceIn(0.001f, 0.04f)
        val effGravity = config.gravityPxPerSec2 * if (state.isDiving) config.diveGravityMultiplier else 1f

        var vx = state.vx * (1f - config.airDrag * safeDt).coerceAtLeast(0.5f)
        var vy = state.vy + effGravity * safeDt
        var x = state.x + vx * safeDt
        var y = state.y + vy * safeDt
        var squashX = state.squashX
        var squashY = state.squashY
        var bounceCount = state.bounceCount
        var didBounceWall = false
        var didBounceFloor = false
        var impactStrength = 0f

        // Ceiling soft clamp so flings stay visible inside stage
        val minY = boundsTop + radiusPx
        if (y < minY) {
            y = minY
            if (vy < 0f) {
                vy = -vy * 0.55f
            }
        }

        // Left & Right wall elastic bounces with squash impulse
        val minX = radiusPx
        val maxX = boundsWidth - radiusPx
        if (x < minX) {
            x = minX
            if (vx < 0f) {
                impactStrength = maxOf(impactStrength, abs(vx) / 700f)
                vx = abs(vx) * config.wallRestitution
                if (abs(vx) < config.autoCruiseSpeed * 0.7f) vx = config.autoCruiseSpeed
                squashX = 0.80f
                squashY = 1.22f
                didBounceWall = true
                bounceCount++
            }
        } else if (x > maxX) {
            x = maxX
            if (vx > 0f) {
                impactStrength = maxOf(impactStrength, abs(vx) / 700f)
                vx = -abs(vx) * config.wallRestitution
                if (abs(vx) < config.autoCruiseSpeed * 0.7f) vx = -config.autoCruiseSpeed
                squashX = 0.80f
                squashY = 1.22f
                didBounceWall = true
                bounceCount++
            }
        }

        // Terrain / curved hill contact & slope-rolling physics
        val surfaceY = terrainSurfaceY(x, boundsWidth, baseFloorY, waveAmplitudePx, wavePhase)
        val groundCenterY = surfaceY - radiusPx
        var isGrounded = false

        if (y >= groundCenterY) {
            val slope = terrainSlope(x, boundsWidth, waveAmplitudePx, wavePhase)
            // Unit tangent pointing right along slope & unit normal pointing upward out of terrain
            val invLen = 1f / sqrt(1f + slope * slope)
            val tx = invLen
            val ty = slope * invLen
            val nx = slope * invLen
            val ny = -invLen

            y = groundCenterY

            // Impact velocity normal to the slope surface (positive when moving into terrain)
            val vDotN = vx * nx + vy * ny
            if (vDotN < -115f) {
                // Moving into ground (remember ny is negative upward, so moving down gives negative vDotN)
                val normalImpact = -vDotN
                val bounceRestitution = if (state.isDiving) 0.18f else config.restitution
                // Reflect velocity along surface normal
                vx -= (1f + bounceRestitution) * vDotN * nx
                vy -= (1f + bounceRestitution) * vDotN * ny

                if (!state.isDiving && normalImpact > 140f) {
                    val squashRatio = (normalImpact / 950f).coerceIn(0.08f, 0.30f)
                    squashX = 1f + squashRatio
                    squashY = 1f - squashRatio * 0.78f
                    didBounceFloor = true
                    impactStrength = maxOf(impactStrength, (normalImpact / 750f).coerceIn(0.15f, 1f))
                    bounceCount++
                }
            } else {
                // Smoothly roll along slope tangent
                isGrounded = true
                val vTan = vx * tx + vy * ty
                val diveBoost = if (state.isDiving) 2.2f else 1f
                // Downhill gravity component along tangent: g * sin(theta) = g * ty
                val slopePush = effGravity * ty * config.slopeAccelFactor * diveBoost
                val frictionDrag = vTan * config.groundFriction
                var nextTan = vTan + (slopePush - frictionDrag) * safeDt

                // Keep playful minimum Rollo Rush cruise momentum on flat spots unless nearly stopped
                if (abs(nextTan) < config.autoCruiseSpeed * 0.65f && !state.isDiving) {
                    nextTan += (if (nextTan >= 0f) 1f else -1f) * 140f * safeDt
                }
                nextTan = nextTan.coerceIn(-config.maxHorizontalSpeed, config.maxHorizontalSpeed)
                vx = nextTan * tx
                vy = nextTan * ty
            }
        }

        vx = vx.coerceIn(-config.maxHorizontalSpeed, config.maxHorizontalSpeed)

        // True wheel rolling rotation: omega = v / r (radians/sec -> degrees/sec)
        val safeRadius = radiusPx.coerceAtLeast(12f)
        val angularVelDeg = (vx / safeRadius) * (180f / PI.toFloat())
        val angleDeg = (state.angleDeg + angularVelDeg * safeDt) % 360f

        // Smooth squash-and-stretch recovery spring back to (1, 1)
        val recover = (safeDt * 11f).coerceAtMost(1f)
        squashX += (1f - squashX) * recover
        squashY += (1f - squashY) * recover

        // Dive tuck visual
        if (state.isDiving && isGrounded) {
            squashX = squashX.coerceAtLeast(1.10f)
            squashY = squashY.coerceAtMost(0.88f)
        }

        return PuffleStepResult(
            state = state.copy(
                x = x,
                y = y,
                vx = vx,
                vy = vy,
                angleDeg = angleDeg,
                angularVelDeg = angularVelDeg,
                squashX = squashX,
                squashY = squashY,
                isGrounded = isGrounded,
                bounceCount = bounceCount
            ),
            didBounceFloor = didBounceFloor,
            didBounceWall = didBounceWall,
            impactStrength = impactStrength
        )
    }
}

/**
 * Interactive Compose physics playground component for Puffles.
 * Supports curved slope rolling, wall/floor bounces with squash & stretch, tap-to-bounce,
 * and pointer drag-and-fling momentum across the viewport.
 */
@Composable
fun PufflePhysicsPlayground(
    pet: PetRecord,
    modifier: Modifier = Modifier,
    puffleSizeDp: Dp = 104.dp,
    hillAccentColor: Color = CyanPulse,
    hillBaseColor: Color = Color(0xFF1E3A8A),
    waveAmplitudeDp: Dp = 18.dp,
    floorPaddingBottomDp: Dp = 14.dp,
    enableRolling: Boolean = true,
    onPuffleTapped: () -> Unit = {},
    overlayContent: @Composable BoxScope.(PuffleBodyState) -> Unit = {}
) {
    val density = LocalDensity.current
    val puffleSizePx = with(density) { puffleSizeDp.toPx() }
    val puffleRadiusPx = puffleSizePx * 0.34f
    val waveAmplitudePx = with(density) { waveAmplitudeDp.toPx() }
    val floorPadPx = with(density) { floorPaddingBottomDp.toPx() }

    BoxWithConstraints(modifier = modifier) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val baseFloorY = (heightPx - floorPadPx).coerceAtLeast(puffleRadiusPx * 2.5f)

        var body by remember(pet.id) {
            mutableStateOf(
                PuffleBodyState(
                    x = (widthPx * 0.5f).coerceAtLeast(puffleRadiusPx + 8f),
                    y = (baseFloorY - puffleRadiusPx * 2.4f).coerceAtLeast(puffleRadiusPx),
                    vx = 220f,
                    vy = -160f
                )
            )
        }
        var wavePhase by remember { mutableFloatStateOf(0f) }
        val trail = remember { mutableStateListOf<Offset>() }

        LaunchedEffect(pet.id, enableRolling, widthPx, heightPx) {
            if (!enableRolling || widthPx <= 0f || heightPx <= 0f) return@LaunchedEffect
            var lastNanos = 0L
            while (true) {
                withFrameNanos { nanos ->
                    if (lastNanos == 0L) {
                        lastNanos = nanos
                        return@withFrameNanos
                    }
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.04f)
                    lastNanos = nanos
                    wavePhase = (wavePhase + dt * 0.55f) % (2f * PI.toFloat())

                    val result = PufflePhysicsSolver.step(
                        state = body,
                        dt = dt,
                        boundsWidth = widthPx,
                        boundsTop = 40f,
                        baseFloorY = baseFloorY,
                        radiusPx = puffleRadiusPx,
                        waveAmplitudePx = waveAmplitudePx,
                        wavePhase = wavePhase
                    )
                    body = result.state

                    if (result.didBounceFloor && result.impactStrength > 0.38f) {
                        SoundEngine.play(SoundEffect.UI_CLICK)
                        ParticleBus.emit(
                            BurstStyle.SPARKLE_CLICK,
                            (body.x / widthPx).coerceIn(0.1f, 0.9f),
                            0.40f
                        )
                    } else if (result.didBounceWall && result.impactStrength > 0.45f) {
                        SoundEngine.play(SoundEffect.CARE_PLAY)
                    }

                    if (!body.isDragging && hypot(body.vx.toDouble(), body.vy.toDouble()) > 120.0) {
                        trail.add(0, Offset(body.x, body.y))
                        if (trail.size > 10) trail.removeAt(trail.lastIndex)
                    } else if (trail.isNotEmpty()) {
                        trail.removeAt(trail.lastIndex)
                    }
                }
            }
        }

        val velocityTracker = remember { VelocityTracker() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(pet.id, widthPx, heightPx) {
                    detectTapGestures(
                        onTap = { tapPos ->
                            val dir = if (tapPos.x < body.x) 1f else -1f
                            body = PufflePhysicsSolver.applyImpulse(
                                state = body,
                                dvx = dir * 240f,
                                dvy = -560f
                            )
                            onPuffleTapped()
                        }
                    )
                }
                .pointerInput(pet.id, widthPx, heightPx) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            velocityTracker.resetTracking()
                            body = body.copy(
                                isDragging = true,
                                x = startOffset.x.coerceIn(puffleRadiusPx, (widthPx - puffleRadiusPx).coerceAtLeast(puffleRadiusPx)),
                                y = startOffset.y.coerceIn(puffleRadiusPx, baseFloorY - puffleRadiusPx),
                                vx = 0f,
                                vy = 0f
                            )
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            body = body.copy(
                                isDragging = true,
                                x = (body.x + dragAmount.x).coerceIn(puffleRadiusPx, (widthPx - puffleRadiusPx).coerceAtLeast(puffleRadiusPx)),
                                y = (body.y + dragAmount.y).coerceIn(puffleRadiusPx, baseFloorY - puffleRadiusPx),
                                angleDeg = (body.angleDeg + dragAmount.x * 1.4f) % 360f
                            )
                        },
                        onDragEnd = {
                            val vel = velocityTracker.calculateVelocity()
                            body = body.copy(
                                isDragging = false,
                                vx = vel.x.coerceIn(-980f, 980f),
                                vy = vel.y.coerceIn(-950f, 750f)
                            )
                            SoundEngine.playSpeciesVoice(pet.speciesId)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, (body.x / widthPx).coerceIn(0.1f, 0.9f), 0.38f)
                        },
                        onDragCancel = {
                            body = body.copy(isDragging = false)
                        }
                    )
                }
                .testTag("puffle_physics_playground")
        ) {
            // Rolling candy slope track & live velocity trail + dynamic altitude shadow
            Canvas(modifier = Modifier.fillMaxSize()) {
                val hillPath = Path().apply {
                    moveTo(0f, size.height)
                    val steps = 32
                    for (i in 0..steps) {
                        val px = (i.toFloat() / steps) * size.width
                        val py = PufflePhysicsSolver.terrainSurfaceY(
                            xPx = px,
                            widthPx = size.width,
                            baseFloorY = baseFloorY,
                            waveAmplitudePx = waveAmplitudePx,
                            wavePhase = wavePhase
                        )
                        lineTo(px, py)
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(
                    path = hillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(hillAccentColor.copy(alpha = 0.42f), hillBaseColor.copy(alpha = 0.78f))
                    )
                )

                val crestPath = Path().apply {
                    val steps = 32
                    for (i in 0..steps) {
                        val px = (i.toFloat() / steps) * size.width
                        val py = PufflePhysicsSolver.terrainSurfaceY(
                            xPx = px,
                            widthPx = size.width,
                            baseFloorY = baseFloorY,
                            waveAmplitudePx = waveAmplitudePx,
                            wavePhase = wavePhase
                        )
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                }
                drawPath(
                    path = crestPath,
                    color = hillAccentColor.copy(alpha = 0.85f),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )

                // Dynamic surface contact shadow under the bouncing Puffle
                val groundY = PufflePhysicsSolver.terrainSurfaceY(
                    xPx = body.x,
                    widthPx = size.width,
                    baseFloorY = baseFloorY,
                    waveAmplitudePx = waveAmplitudePx,
                    wavePhase = wavePhase
                )
                val heightAboveGround = (groundY - (body.y + puffleRadiusPx)).coerceAtLeast(0f)
                val shadowScale = (1f - heightAboveGround / 220f).coerceIn(0.30f, 1f)
                drawOval(
                    color = Color.Black.copy(alpha = 0.36f * shadowScale),
                    topLeft = Offset(
                        x = body.x - puffleRadiusPx * 1.15f * shadowScale,
                        y = groundY - 6f * shadowScale
                    ),
                    size = Size(puffleRadiusPx * 2.3f * shadowScale, 12f * shadowScale)
                )

                // Motion trail behind fast rolling Puffle
                trail.forEachIndexed { idx, pt ->
                    val alpha = (1f - idx / 10f) * 0.28f
                    val trailColor = when (idx % 3) {
                        0 -> hillAccentColor
                        1 -> GoldCoin
                        else -> MintGlow
                    }
                    drawCircle(
                        color = trailColor.copy(alpha = alpha),
                        radius = (puffleRadiusPx * 0.55f - idx * 2.2f).coerceAtLeast(3f),
                        center = pt
                    )
                }
            }

            // Physical rolling & squashing Puffle sprite
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (body.x - puffleSizePx / 2f).roundToInt(),
                            y = (body.y - puffleSizePx / 2f).roundToInt()
                        )
                    }
                    .size(puffleSizeDp)
                    .testTag("tap_active_pet"),
                contentAlignment = Alignment.Center
            ) {
                PuffleAvatarCanvas(
                    pet = pet,
                    rollAngleDegrees = body.angleDeg,
                    isRollingMode = true,
                    externalSquashX = body.squashX,
                    externalSquashY = body.squashY,
                    modifier = Modifier.fillMaxSize()
                )
            }

            overlayContent(body)
        }
    }
}
