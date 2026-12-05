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
import androidx.compose.runtime.rememberUpdatedState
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
import com.example.data.model.ArcadePowerUpType
import com.example.data.model.PetRecord
import com.example.data.model.PowerJuice
import com.example.data.model.TimedPowerUpState
import com.example.data.model.TrailStyle
import com.example.domain.GeneticsEngine
import com.example.ui.theme.CoralPop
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
    val didHitRightBumper: Boolean = false,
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
        var didHitRightBumper = false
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
                didHitRightBumper = true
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
            didHitRightBumper = didHitRightBumper,
            impactStrength = impactStrength
        )
    }
}

class PuffleRollController {
    internal var pendingImpulseX: Float = 0f
    internal var pendingImpulseY: Float = 0f
    internal var isDivingHeld: Boolean = false

    fun bounce(directionX: Float = 0f) {
        pendingImpulseX += directionX * 180f
        pendingImpulseY -= 610f
    }

    fun rollLeft() {
        pendingImpulseX -= 320f
    }

    fun rollRight() {
        pendingImpulseX += 320f
    }

    fun setDiving(diving: Boolean) {
        isDivingHeld = diving
    }
}

private data class StagePowerOrb(
    val normX: Float,
    val heightAboveFloor: Float,
    val juice: PowerJuice,
    var collectedCooldown: Float = 0f
)

private data class StageTimedPowerUpOrb(
    val normX: Float,
    val heightAboveFloor: Float,
    val powerUpType: ArcadePowerUpType,
    var collectedCooldown: Float = 0f
)

private data class StageObstacle(
    var normX: Float,
    val heightPx: Float = 34f
)

private data class StageCoin(
    var normX: Float,
    val heightAboveFloor: Float,
    var respawnCooldown: Float = 0f
)

/**
 * Interactive Compose physics playground component for Puffles.
 * Supports curved slope rolling, wall/floor bounces with squash & stretch, tap-to-bounce,
 * collectible rolling power-ups, coins, end-of-level bumper bounce, optional scrolling obstacles, and Rollo-style dive/roll controls.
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
    enableObstacles: Boolean = false,
    isGameOver: Boolean = false,
    controller: PuffleRollController? = null,
    activeJuices: Set<PowerJuice> = emptySet(),
    selectedTrail: TrailStyle = TrailStyle.AURORA_STREAM,
    timedPowerUps: TimedPowerUpState = TimedPowerUpState(),
    hasEndLevelBumper: Boolean = false,
    endBumperColor: Color = GoldCoin,
    onPowerUpCollected: (PowerJuice) -> Unit = {},
    onTimedPowerUpCollected: (ArcadePowerUpType) -> Unit = {},
    onTimedPowerUpTick: (Float) -> Unit = {},
    onCoinCollected: () -> Unit = {},
    onEndLevelBumperHit: () -> Unit = {},
    onObstacleHit: () -> Unit = {},
    onObstacleSmashedWhileInvincible: () -> Unit = {},
    onPuffleTapped: () -> Unit = {},
    overlayContent: @Composable BoxScope.(PuffleBodyState) -> Unit = {}
) {
    val density = LocalDensity.current
    val puffleSizePx = with(density) { puffleSizeDp.toPx() }
    val puffleRadiusPx = puffleSizePx * 0.34f
    val waveAmplitudePx = with(density) { waveAmplitudeDp.toPx() }
    val floorPadPx = with(density) { floorPaddingBottomDp.toPx() }
    val latestJuices by rememberUpdatedState(activeJuices)
    val latestTimedPowerUps by rememberUpdatedState(timedPowerUps)
    val latestSelectedTrail by rememberUpdatedState(selectedTrail)
    val latestOnEndBumper by rememberUpdatedState(onEndLevelBumperHit)
    val latestOnPowerUp by rememberUpdatedState(onPowerUpCollected)
    val latestOnTimedPowerUp by rememberUpdatedState(onTimedPowerUpCollected)
    val latestOnTimedTick by rememberUpdatedState(onTimedPowerUpTick)
    val latestOnCoin by rememberUpdatedState(onCoinCollected)
    val latestOnObstacleHit by rememberUpdatedState(onObstacleHit)
    val latestOnObstacleSmashed by rememberUpdatedState(onObstacleSmashedWhileInvincible)

    BoxWithConstraints(modifier = modifier) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val baseFloorY = (heightPx - floorPadPx).coerceAtLeast(puffleRadiusPx * 2.5f)

        var body by remember(pet.id, isGameOver) {
            mutableStateOf(
                PuffleBodyState(
                    x = (widthPx * 0.30f).coerceAtLeast(puffleRadiusPx + 8f),
                    y = (baseFloorY - puffleRadiusPx * 2.4f).coerceAtLeast(puffleRadiusPx),
                    vx = 250f,
                    vy = -170f
                )
            )
        }
        var wavePhase by remember { mutableFloatStateOf(0f) }
        val trail = remember { mutableStateListOf<Offset>() }
        val powerOrbs = remember {
            mutableStateListOf(
                StagePowerOrb(0.24f, 68f, PowerJuice.TURBO_BERRY),
                StagePowerOrb(0.52f, 92f, PowerJuice.PRISM_STAR),
                StagePowerOrb(0.76f, 64f, PowerJuice.MAGNET_NECTAR)
            )
        }
        val timedOrbs = remember {
            mutableStateListOf(
                StageTimedPowerUpOrb(0.35f, 82f, ArcadePowerUpType.SPEED_SURGE),
                StageTimedPowerUpOrb(0.62f, 74f, ArcadePowerUpType.COIN_MAGNET),
                StageTimedPowerUpOrb(0.84f, 88f, ArcadePowerUpType.INVINCIBILITY_STAR)
            )
        }
        val stageCoins = remember {
            mutableStateListOf(
                StageCoin(0.16f, 36f),
                StageCoin(0.39f, 44f),
                StageCoin(0.64f, 40f),
                StageCoin(0.84f, 52f)
            )
        }
        val stageObstacles = remember(pet.id, isGameOver) {
            mutableStateListOf(
                StageObstacle(0.92f, 34f),
                StageObstacle(1.48f, 38f)
            )
        }

        LaunchedEffect(pet.id, enableRolling, enableObstacles, isGameOver, widthPx, heightPx) {
            if (!enableRolling || isGameOver || widthPx <= 0f || heightPx <= 0f) return@LaunchedEffect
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
                    latestOnTimedTick(dt)

                    val juices = latestJuices
                    val timedNow = latestTimedPowerUps
                    val hasTurbo = (PowerJuice.TURBO_BERRY in juices) || timedNow.isSpeedBoosted
                    val hasMagnet = (PowerJuice.MAGNET_NECTAR in juices) || timedNow.isMagnetActive
                    val hasInvincibility = timedNow.isInvincible
                    val hasPrism = PowerJuice.PRISM_STAR in juices
                    val cfg = PufflePhysicsConfig(
                        restitution = if (hasPrism) 0.87f else 0.74f,
                        wallRestitution = if (hasEndLevelBumper) 1.05f else 0.82f,
                        autoCruiseSpeed = if (timedNow.isSpeedBoosted) 390f else if (hasTurbo) 350f else 220f,
                        maxHorizontalSpeed = if (timedNow.isSpeedBoosted) 1360f else if (hasTurbo) 1240f else 1050f
                    )

                    val pendingX = controller?.pendingImpulseX ?: 0f
                    val pendingY = controller?.pendingImpulseY ?: 0f
                    val divingNow = controller?.isDivingHeld ?: false
                    if (controller != null) {
                        controller.pendingImpulseX = 0f
                        controller.pendingImpulseY = 0f
                    }
                    var steppedSource = body.copy(isDiving = divingNow)
                    if (abs(pendingX) > 0.1f || abs(pendingY) > 0.1f) {
                        steppedSource = PufflePhysicsSolver.applyImpulse(steppedSource, pendingX, pendingY)
                    }

                    val result = PufflePhysicsSolver.step(
                        state = steppedSource,
                        dt = dt,
                        boundsWidth = widthPx,
                        boundsTop = 40f,
                        baseFloorY = baseFloorY,
                        radiusPx = puffleRadiusPx,
                        waveAmplitudePx = waveAmplitudePx,
                        wavePhase = wavePhase,
                        config = cfg
                    )
                    var nextBody = result.state

                    // Collectible Power-Up & Roll Boost Orbs along the curved hills!
                    for (idx in powerOrbs.indices) {
                        val orb = powerOrbs[idx]
                        if (orb.collectedCooldown > 0f) {
                            powerOrbs[idx] = orb.copy(collectedCooldown = (orb.collectedCooldown - dt).coerceAtLeast(0f))
                        } else {
                            val orbX = orb.normX * widthPx
                            val orbY = PufflePhysicsSolver.terrainSurfaceY(orbX, widthPx, baseFloorY, waveAmplitudePx, wavePhase) - orb.heightAboveFloor
                            val dist = hypot((nextBody.x - orbX).toDouble(), (nextBody.y - orbY).toDouble()).toFloat()
                            val grabRadius = if (hasMagnet) puffleRadiusPx * 2.4f else puffleRadiusPx * 1.45f
                            if (dist < grabRadius) {
                                val nextJuice = PowerJuice.entries[(orb.juice.ordinal + 1) % PowerJuice.entries.size]
                                powerOrbs[idx] = orb.copy(juice = nextJuice, collectedCooldown = 5.5f)
                                nextBody = PufflePhysicsSolver.applyImpulse(
                                    state = nextBody,
                                    dvx = if (nextBody.vx >= 0f) 140f else -140f,
                                    dvy = -240f
                                )
                                SoundEngine.play(SoundEffect.COIN_PICKUP)
                                ParticleBus.emit(BurstStyle.SUGAR_NOVA, orb.normX, 0.42f)
                                latestOnPowerUp(orb.juice)
                            }
                        }
                    }

                    // Collectible Timed Arcade Power-Ups (Speed Surge, Coin Magnet, Invincibility Star)
                    for (idx in timedOrbs.indices) {
                        val orb = timedOrbs[idx]
                        if (orb.collectedCooldown > 0f) {
                            timedOrbs[idx] = orb.copy(collectedCooldown = (orb.collectedCooldown - dt).coerceAtLeast(0f))
                        } else {
                            val ox = orb.normX * widthPx
                            val oy = PufflePhysicsSolver.terrainSurfaceY(ox, widthPx, baseFloorY, waveAmplitudePx, wavePhase) - orb.heightAboveFloor
                            val dist = hypot((nextBody.x - ox).toDouble(), (nextBody.y - oy).toDouble()).toFloat()
                            val grabRadius = if (hasMagnet) puffleRadiusPx * 2.4f else puffleRadiusPx * 1.45f
                            if (dist < grabRadius) {
                                val nextType = ArcadePowerUpType.entries[(orb.powerUpType.ordinal + 1) % ArcadePowerUpType.entries.size]
                                timedOrbs[idx] = orb.copy(powerUpType = nextType, collectedCooldown = 6.5f)
                                nextBody = PufflePhysicsSolver.applyImpulse(
                                    state = nextBody,
                                    dvx = if (nextBody.vx >= 0f) 165f else -165f,
                                    dvy = -220f
                                )
                                SoundEngine.play(SoundEffect.ABILITY_SUGAR_NOVA)
                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, orb.normX, 0.36f)
                                latestOnTimedPowerUp(orb.powerUpType)
                            }
                        }
                    }

                    // Collectible Stage Coins along the hills (pulled by Coin Magnet!)
                    for (idx in stageCoins.indices) {
                        val sc = stageCoins[idx]
                        if (sc.respawnCooldown > 0f) {
                            stageCoins[idx] = sc.copy(respawnCooldown = (sc.respawnCooldown - dt).coerceAtLeast(0f))
                        } else {
                            val cx = sc.normX * widthPx
                            val cy = PufflePhysicsSolver.terrainSurfaceY(cx, widthPx, baseFloorY, waveAmplitudePx, wavePhase) - sc.heightAboveFloor
                            val dist = hypot((nextBody.x - cx).toDouble(), (nextBody.y - cy).toDouble()).toFloat()
                            if (hasMagnet && dist < puffleRadiusPx * 3.8f && widthPx > 1f) {
                                val pullX = ((nextBody.x - cx) / widthPx) * dt * 7.5f
                                val nextNx = (sc.normX + pullX).coerceIn(0.05f, 0.95f)
                                stageCoins[idx] = sc.copy(normX = nextNx)
                            }
                            if (dist < puffleRadiusPx * (if (hasMagnet) 1.9f else 1.45f)) {
                                stageCoins[idx] = sc.copy(respawnCooldown = 4.0f)
                                SoundEngine.play(SoundEffect.COIN_PICKUP)
                                ParticleBus.emit(BurstStyle.SPARKLE_CLICK, sc.normX, 0.55f)
                                latestOnCoin()
                            }
                        }
                    }

                    // Scrolling ground obstacles for endless Interlevel challenge (Invincibility Starlight smashes harmlessly!)
                    if (enableObstacles) {
                        val obsSpeed = if (hasTurbo) 0.28f else 0.22f
                        var hitAny = false
                        for (idx in stageObstacles.indices) {
                            val obs = stageObstacles[idx]
                            var nx = obs.normX - obsSpeed * dt
                            if (nx < -0.08f) {
                                nx = 1.15f + (idx * 0.22f)
                            }
                            var smashedThisObs = false
                            if (nx in 0.05f..0.95f) {
                                val ox = nx * widthPx
                                val surfY = PufflePhysicsSolver.terrainSurfaceY(ox, widthPx, baseFloorY, waveAmplitudePx, wavePhase)
                                val spikeTipY = surfY - obs.heightPx
                                val distX = abs(nextBody.x - ox)
                                if (distX < puffleRadiusPx * 0.72f && (nextBody.y + puffleRadiusPx * 0.72f) >= spikeTipY) {
                                    if (hasInvincibility) {
                                        smashedThisObs = true
                                        nx = 1.25f + (idx * 0.22f)
                                        SoundEngine.play(SoundEffect.DASH_BURST)
                                        ParticleBus.emit(BurstStyle.SUGAR_NOVA, (ox / widthPx).coerceIn(0.1f, 0.9f), 0.55f)
                                        latestOnObstacleSmashed()
                                    } else {
                                        hitAny = true
                                    }
                                }
                            }
                            stageObstacles[idx] = obs.copy(normX = nx)
                            if (smashedThisObs) continue
                        }
                        if (hitAny) {
                            body = nextBody
                            SoundEngine.play(SoundEffect.UI_CANCEL)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, (nextBody.x / widthPx).coerceIn(0.1f, 0.9f), 0.55f)
                            latestOnObstacleHit()
                            return@withFrameNanos
                        }
                    }

                    if (hasEndLevelBumper && result.didHitRightBumper) {
                        nextBody = nextBody.copy(
                            vx = -560f,
                            vy = if (hasPrism) -620f else -490f,
                            squashX = 0.74f,
                            squashY = 1.30f
                        )
                        SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                        ParticleBus.emit(BurstStyle.FIREWORKS, 0.90f, 0.36f)
                        latestOnEndBumper()
                    } else if (result.didBounceFloor && result.impactStrength > 0.38f) {
                        SoundEngine.play(SoundEffect.UI_CLICK)
                        ParticleBus.emit(
                            BurstStyle.SPARKLE_CLICK,
                            (nextBody.x / widthPx).coerceIn(0.1f, 0.9f),
                            0.40f
                        )
                    } else if (result.didBounceWall && result.impactStrength > 0.45f) {
                        SoundEngine.play(SoundEffect.CARE_PLAY)
                    }

                    body = nextBody

                    if (!body.isDragging && hypot(body.vx.toDouble(), body.vy.toDouble()) > 120.0) {
                        trail.add(0, Offset(body.x, body.y))
                        if (trail.size > 12) trail.removeAt(trail.lastIndex)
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
                // Crystal-blue Ocean Mist + Floating Island Horizon + God Rays
                val oceanBandTop = size.height * 0.62f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xFF0284C7).copy(alpha = 0.34f), Color(0xFF0EA5E9).copy(alpha = 0.52f))
                    ),
                    topLeft = Offset(0f, oceanBandTop),
                    size = Size(size.width, size.height - oceanBandTop)
                )
                // Diagonal God Rays & Environmental Glow
                for (ray in 0..2) {
                    val rx = (0.14f + ray * 0.32f) * size.width + sin(wavePhase * 0.8f + ray) * 18f
                    val rayPath = Path().apply {
                        moveTo(rx, 0f)
                        lineTo(rx + 65f, 0f)
                        lineTo(rx + 150f, size.height)
                        lineTo(rx + 45f, size.height)
                        close()
                    }
                    drawPath(
                        path = rayPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFEF08A).copy(alpha = 0.11f), Color.Transparent)
                        )
                    )
                }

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
                        colors = listOf(hillAccentColor.copy(alpha = 0.48f), hillBaseColor.copy(alpha = 0.82f))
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
                    color = hillAccentColor.copy(alpha = 0.9f),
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

                // Collectible Stage Coins on the Hills
                stageCoins.forEach { sc ->
                    if (sc.respawnCooldown <= 0f) {
                        val cx = sc.normX * size.width
                        val cy = PufflePhysicsSolver.terrainSurfaceY(
                            xPx = cx,
                            widthPx = size.width,
                            baseFloorY = baseFloorY,
                            waveAmplitudePx = waveAmplitudePx,
                            wavePhase = wavePhase
                        ) - sc.heightAboveFloor + sin(wavePhase * 4f + sc.normX * 8f) * 4f
                        drawCircle(GoldCoin.copy(alpha = 0.25f), 16f, Offset(cx, cy))
                        drawCircle(GoldCoin, 10f, Offset(cx, cy))
                        drawCircle(Color.White.copy(alpha = 0.75f), 3.5f, Offset(cx - 3f, cy - 3f))
                    }
                }

                // Collectible Rolling Power Juice Orbs on the Hills
                powerOrbs.forEach { orb ->
                    if (orb.collectedCooldown <= 0f) {
                        val ox = orb.normX * size.width
                        val oy = PufflePhysicsSolver.terrainSurfaceY(
                            xPx = ox,
                            widthPx = size.width,
                            baseFloorY = baseFloorY,
                            waveAmplitudePx = waveAmplitudePx,
                            wavePhase = wavePhase
                        ) - orb.heightAboveFloor + sin(wavePhase * 3f + orb.normX * 10f) * 6f
                        val orbCol = Color(GeneticsEngine.parseHexSafe(orb.juice.accentHex))
                        drawCircle(orbCol.copy(alpha = 0.34f), 21f, Offset(ox, oy))
                        drawCircle(orbCol, 13f, Offset(ox, oy))
                        drawCircle(Color.White.copy(alpha = 0.8f), 4.5f, Offset(ox - 4f, oy - 4f))
                    }
                }

                // Collectible Timed Power-Up Orbs (Speed Surge, Coin Magnet, Starlight Invincibility)
                timedOrbs.forEach { orb ->
                    if (orb.collectedCooldown <= 0f) {
                        val ox = orb.normX * size.width
                        val oy = PufflePhysicsSolver.terrainSurfaceY(
                            xPx = ox,
                            widthPx = size.width,
                            baseFloorY = baseFloorY,
                            waveAmplitudePx = waveAmplitudePx,
                            wavePhase = wavePhase
                        ) - orb.heightAboveFloor + cos(wavePhase * 3.5f + orb.normX * 9f) * 7f
                        val orbCol = Color(GeneticsEngine.parseHexSafe(orb.powerUpType.accentHex))
                        drawCircle(orbCol.copy(alpha = 0.28f), 24f, Offset(ox, oy))
                        drawCircle(orbCol, 14f, Offset(ox, oy))
                        drawCircle(Color.White, 16f, Offset(ox, oy), style = Stroke(width = 2.5f))
                        drawCircle(Color.White.copy(alpha = 0.85f), 5f, Offset(ox, oy))
                    }
                }

                // Scrolling Spike Obstacles on Sanctuary Interlevel Stage
                if (enableObstacles) {
                    stageObstacles.forEach { obs ->
                        if (obs.normX in -0.04f..1.04f) {
                            val ox = obs.normX * size.width
                            val oy = PufflePhysicsSolver.terrainSurfaceY(
                                xPx = ox,
                                widthPx = size.width,
                                baseFloorY = baseFloorY,
                                waveAmplitudePx = waveAmplitudePx,
                                wavePhase = wavePhase
                            )
                            val spikePath = Path().apply {
                                moveTo(ox - 16f, oy)
                                lineTo(ox, oy - obs.heightPx)
                                lineTo(ox + 16f, oy)
                                close()
                            }
                            drawPath(spikePath, color = CoralPop)
                            drawPath(spikePath, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = 2.5f))
                        }
                    }
                }

                // End-of-Level Goal Bumper Arch on the right side
                if (hasEndLevelBumper) {
                    val bumperY = PufflePhysicsSolver.terrainSurfaceY(
                        xPx = size.width - 14f,
                        widthPx = size.width,
                        baseFloorY = baseFloorY,
                        waveAmplitudePx = waveAmplitudePx,
                        wavePhase = wavePhase
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(endBumperColor, Color(0xFFEC4899), GoldCoin)
                        ),
                        topLeft = Offset(size.width - 22f, bumperY - 115f),
                        size = Size(18f, 115f)
                    )
                    drawCircle(
                        color = GoldCoin.copy(alpha = 0.35f),
                        radius = 28f,
                        center = Offset(size.width - 13f, bumperY - 120f)
                    )
                    drawCircle(
                        color = GoldCoin,
                        radius = 14f,
                        center = Offset(size.width - 13f, bumperY - 120f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.75f),
                        radius = 18f,
                        center = Offset(size.width - 13f, bumperY - 120f),
                        style = Stroke(width = 3f)
                    )
                }

                // Motion trail behind fast rolling Puffle (reflects Equipped TrailStyle + Active Power Juices)
                val trailPalette = latestSelectedTrail.colorHexes.map { Color(GeneticsEngine.parseHexSafe(it)) }
                val juiceColors = latestJuices.map { Color(GeneticsEngine.parseHexSafe(it.accentHex)) }
                val activePalette = if (latestTimedPowerUps.isInvincible) {
                    listOf(CyanPulse, GoldCoin, Color.White)
                } else if (juiceColors.isNotEmpty()) {
                    trailPalette + juiceColors
                } else {
                    trailPalette
                }
                trail.forEachIndexed { idx, pt ->
                    val alpha = (1f - idx / 12f) * 0.52f
                    val trailColor = activePalette[idx % activePalette.size]
                    drawCircle(
                        color = trailColor.copy(alpha = alpha),
                        radius = (puffleRadiusPx * 0.58f - idx * 2.0f).coerceAtLeast(3f),
                        center = pt
                    )
                }

                // Active Timed Invincibility / Power Juice Auras around Puffle
                if (latestTimedPowerUps.isInvincible || PowerJuice.SLURP_SHIELD in latestJuices) {
                    val shieldColor = if (latestTimedPowerUps.isInvincible) GoldCoin else CyanPulse
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(shieldColor.copy(alpha = 0.36f), Color.Transparent),
                            center = Offset(body.x, body.y),
                            radius = puffleRadiusPx * 1.65f
                        ),
                        radius = puffleRadiusPx * 1.65f,
                        center = Offset(body.x, body.y)
                    )
                    drawCircle(
                        color = shieldColor,
                        radius = puffleRadiusPx * 1.28f,
                        center = Offset(body.x, body.y),
                        style = Stroke(width = 3.5f)
                    )
                }
                if (latestTimedPowerUps.isMagnetActive || PowerJuice.MAGNET_NECTAR in latestJuices) {
                    for (orb in 0..2) {
                        val a = wavePhase * 3f + orb * 2.09f
                        drawCircle(
                            color = GoldCoin,
                            radius = 5.5f,
                            center = Offset(
                                body.x + cos(a) * puffleRadiusPx * 1.42f,
                                body.y + sin(a) * puffleRadiusPx * 1.42f
                            )
                        )
                    }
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
