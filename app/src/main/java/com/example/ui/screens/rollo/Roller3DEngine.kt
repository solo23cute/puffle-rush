package com.example.ui.screens.rollo

import com.example.data.catalog.GameCatalog
import com.example.data.model.ArcadePowerUpType
import com.example.data.model.PetAbility
import com.example.data.model.PowerJuice
import com.example.data.model.SanctuaryLevel
import com.example.data.model.SpecialEventType
import com.example.data.model.TimedPowerUpState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class RunnerState { READY, RUNNING, PAUSED, FINISHED }

enum class PickupKind3D {
    ROLLO_GEM,       // Signature purple diamond gem floating along paths
    GOLD_COIN,
    BERRY_FOOD,
    SOAP_BUBBLE,
    HAPPY_STAR,
    TIMED_POWERUP,
    POWER_JUICE,
    PET_CAPSULE,
    EVENT_PORTAL,
    JUMP_PAD         // Cyan >> chevron booster inlaid on the grass
}

enum class HazardKind3D {
    BOULDER,
    WOOD_FENCE,
    CRATE,
    SPIKE_CRYSTAL
}

enum class IslandPropKind {
    PALM_TREE,
    ROUND_TREE,
    FLOWER_BUSH,
    GLOW_MUSHROOM,
    CRYSTAL_CLUSTER,
    VINES_RIGHT,
    VINES_LEFT
}

data class IslandProp3D(
    val localX: Float,
    val z: Float,
    val yOffset: Float,
    val kind: IslandPropKind,
    val scale: Float = 1.0f
)

data class IslandChunk3D(
    val id: Long,
    val zStart: Float,
    val zEnd: Float,
    val centerX: Float,
    val halfWidth: Float,
    val surfaceY: Float,
    val cliffDepth: Float = 4.2f,
    val upperDeck: UpperDeck3D? = null,
    val sideIsland: SideIsland3D? = null,
    val hasLeftFence: Boolean = false,
    val hasRightFence: Boolean = false,
    val props: List<IslandProp3D> = emptyList()
)

data class UpperDeck3D(
    val centerX: Float,
    val halfWidth: Float,
    val zStart: Float,
    val zEnd: Float,
    val surfaceY: Float,
    val hasVines: Boolean = true
)

data class SideIsland3D(
    val centerX: Float,
    val halfWidth: Float,
    val zStart: Float,
    val zEnd: Float,
    val surfaceY: Float,
    val props: List<IslandProp3D> = emptyList()
)

data class TrackPickup3D(
    val id: Long,
    var x: Float,
    var y: Float,
    var z: Float,
    val kind: PickupKind3D,
    val onUpperDeck: Boolean = false,
    val speciesRewardId: String? = null,
    val juiceReward: PowerJuice? = null,
    val timedPowerUpReward: ArcadePowerUpType? = null,
    val specialEventReward: SpecialEventType? = null,
    var collected: Boolean = false
)

data class TrackHazard3D(
    val id: Long,
    val x: Float,
    val y: Float,
    val z: Float,
    val halfWidth: Float,
    val height: Float,
    val kind: HazardKind3D,
    var smashed: Boolean = false
)

data class TrailNode3D(
    val x: Float,
    val y: Float,
    val z: Float,
    var age: Float = 0f
)

data class BurstEffect3D(
    val x: Float,
    val y: Float,
    val z: Float,
    val colorArgb: Long,
    var life: Float = 1.0f
)

data class Callout3D(
    val id: Long,
    val text: String,
    val colorArgb: Long,
    var normX: Float,
    var normY: Float,
    var life: Float = 1.0f
)

data class ProjectedPoint(
    val screenX: Float,
    val screenY: Float,
    val scale: Float,
    val depth: Float,
    val fogFactor: Float
)

/**
 * Third-person chase camera projection helper.
 * World coordinates:
 * - X: lateral across the island (-left .. +right)
 * - Y: vertical elevation (0 = base island grass, +up, negative = ocean below)
 * - Z: forward distance along track (+Z goes into screen toward horizon)
 */
object RollerProjection {
    const val BASE_OCEAN_Y = -3.4f
    const val HORIZON_Z = 48.0f
    const val NEAR_CLIP = 0.65f

    fun project(
        wx: Float,
        wy: Float,
        wz: Float,
        camX: Float,
        camY: Float,
        camZ: Float,
        viewportW: Float,
        viewportH: Float
    ): ProjectedPoint? {
        val dz = wz - camZ
        if (dz < NEAR_CLIP || dz > HORIZON_Z + 8f) return null
        val focal = viewportW * 0.98f
        val invZ = 1.0f / dz
        // Slight downward camera pitch (~14 deg) so islands sweep nicely from bottom to mid-horizon
        val pitchRad = 0.21f
        val relY = wy - camY
        val rotatedY = relY * cos(pitchRad) - dz * sin(pitchRad)
        val rotatedZ = max(NEAR_CLIP, relY * sin(pitchRad) + dz * cos(pitchRad))

        val sx = viewportW * 0.5f + (wx - camX) * focal / rotatedZ
        val horizonLineY = viewportH * 0.42f
        val sy = horizonLineY - (rotatedY * focal / rotatedZ) * 0.92f
        val scale = focal * invZ
        val fogFactor = ((dz - 14f) / (HORIZON_Z - 14f)).coerceIn(0f, 1f)
        return ProjectedPoint(sx, sy, scale, dz, fogFactor)
    }
}

sealed interface EngineStepEvent {
    data class PickupCollected(
        val kind: PickupKind3D,
        val x: Float,
        val y: Float,
        val z: Float,
        val label: String,
        val colorArgb: Long,
        val speciesRewardId: String? = null,
        val juiceReward: PowerJuice? = null,
        val timedPowerUp: ArcadePowerUpType? = null
    ) : EngineStepEvent

    data class JumpPadLaunched(val x: Float, val y: Float, val z: Float) : EngineStepEvent
    data class HazardSmashed(val x: Float, val y: Float, val z: Float, val rewardPoints: Long) : EngineStepEvent
    data class ShieldBlocked(val x: Float, val y: Float, val z: Float) : EngineStepEvent
    data class SpecialEventTriggered(val event: SpecialEventType) : EngineStepEvent
    data class LevelGateCleared(val clearedLevel: SanctuaryLevel, val nextLevel: SanctuaryLevel, val lap: Int) : EngineStepEvent
    data class MilestoneReached(val meters: Long) : EngineStepEvent
    data class RunEndedByObstacleOrFall(val fellInWater: Boolean, val lostPoints: Long) : EngineStepEvent
}

data class RollerAbilityFlags(
    val hasMagnet: Boolean = false,
    val hasDoubleBounce: Boolean = false,
    val hasShield: Boolean = false,
    val hasTurbo: Boolean = false,
    val hasFrost: Boolean = false,
    val hasStarBurst: Boolean = false,
    val hasPrism: Boolean = false,
    val hasGlide: Boolean = false,
    val hasOceanSurge: Boolean = false,
    val hasPortalWarp: Boolean = false,
    val hasPhoenixRebound: Boolean = false,
    val petWellCaredFor: Boolean = true
) {
    companion object {
        fun from(
            abilities: Set<PetAbility>,
            juices: Set<PowerJuice>,
            petWellCaredFor: Boolean
        ): RollerAbilityFlags {
            return RollerAbilityFlags(
                hasMagnet = PetAbility.COIN_MAGNET in abilities || PowerJuice.MAGNET_NECTAR in juices,
                hasDoubleBounce = PetAbility.DOUBLE_BOUNCE in abilities,
                hasShield = PetAbility.SHIELD_BUBBLE in abilities || PowerJuice.SLURP_SHIELD in juices,
                hasTurbo = PetAbility.TURBO_ROLL in abilities || PowerJuice.TURBO_BERRY in juices,
                hasFrost = PetAbility.FROST_TRAIL in abilities,
                hasStarBurst = PetAbility.STAR_BURST in abilities,
                hasPrism = PetAbility.PRISM_MULTIPLIER in abilities || PowerJuice.PRISM_STAR in juices,
                hasGlide = PetAbility.GRAVITY_GLIDE in abilities,
                hasOceanSurge = PetAbility.OCEAN_SURGE in abilities,
                hasPortalWarp = PetAbility.PORTAL_WARP in abilities,
                hasPhoenixRebound = PetAbility.PHOENIX_REBOUND in abilities,
                petWellCaredFor = petWellCaredFor
            )
        }
    }
}

class Roller3DWorldState(
    initialLevelNumber: Int = 1,
    private val random: Random = Random.Default
) {
    var stageLevelNumber: Int = initialLevelNumber
    var endlessLap: Int = 1
    var levelStartMeters: Long = 0L
    var nextLevelGoalMeters: Long = GameCatalog.getLevel(initialLevelNumber).goalMeters
    var levelsClearedInRun: Int = 0

    var playerX: Float = 0f
    var targetX: Float = 0f
    var playerY: Float = 0.42f
    var playerVelY: Float = 0f
    var playerZ: Float = 0f
    var rollAngleDeg: Float = 0f
    var playerSquashX: Float = 1f
    var playerSquashY: Float = 1f
    var grounded: Boolean = true
    var jumpsUsed: Int = 0
    var isHoldingGlide: Boolean = false

    var camX: Float = 0f
    var camY: Float = 2.75f
    var camZ: Float = -3.85f

    var forwardSpeed: Float = 9.2f
    var dashTimer: Float = 0f
    var dashCooldown: Float = 0f
    var bonusRolls: Int = 1
    var shieldReady: Boolean = false
    var shieldRecharge: Float = 0f
    var waterSplashTimer: Float = 0f
    var worldTime: Float = 0f

    var distanceMeters: Long = 0L
    var score: Long = 0L
    var lastLostPoints: Long = 0L
    var coinsCollected: Long = 0L
    var hungerGained: Long = 0L
    var hygieneGained: Long = 0L
    var happinessGained: Long = 0L
    val caughtCapsuleSpecies = mutableListOf<String>()

    var timedPowerUps: TimedPowerUpState = TimedPowerUpState()
    var activeEvent: SpecialEventType? = null
    var activeEventTimer: Float = 0f
    var nextEventMeters: Long = 90L
    var nextMilestoneMeters: Long = 150L
    var eventsTriggeredCount: Int = 0

    val chunks = mutableListOf<IslandChunk3D>()
    val pickups = mutableListOf<TrackPickup3D>()
    val hazards = mutableListOf<TrackHazard3D>()
    val trailNodes = mutableListOf<TrailNode3D>()
    val bursts = mutableListOf<BurstEffect3D>()
    val callouts = mutableListOf<Callout3D>()

    private var entitySeq: Long = 0L
    private var generatedUntilZ: Float = 0f
    private var prevChunkCenterX: Float = 0f
    private var prevChunkSurfaceY: Float = 0f

    init {
        resetWorld(initialLevelNumber, RollerAbilityFlags())
    }

    fun resetWorld(levelNumber: Int, abilities: RollerAbilityFlags, unlockedSpecies: List<String> = emptyList()) {
        stageLevelNumber = levelNumber
        endlessLap = 1
        levelStartMeters = 0L
        nextLevelGoalMeters = GameCatalog.getLevel(levelNumber).goalMeters
        levelsClearedInRun = 0

        playerX = 0f
        targetX = 0f
        playerY = 0.42f
        playerVelY = 0f
        playerZ = 0f
        rollAngleDeg = 0f
        playerSquashX = 1f
        playerSquashY = 1f
        grounded = true
        jumpsUsed = 0
        isHoldingGlide = false

        camX = 0f
        camY = 2.75f
        camZ = -3.85f

        forwardSpeed = if (abilities.petWellCaredFor) 10.6f else 9.4f
        dashTimer = 0f
        dashCooldown = 0f
        bonusRolls = 1
        shieldReady = abilities.hasShield
        shieldRecharge = 0f
        waterSplashTimer = 0f

        distanceMeters = 0L
        score = 0L
        lastLostPoints = 0L
        coinsCollected = 0L
        hungerGained = 0L
        hygieneGained = 0L
        happinessGained = 0L
        caughtCapsuleSpecies.clear()

        timedPowerUps = TimedPowerUpState()
        activeEvent = null
        activeEventTimer = 0f
        nextEventMeters = if (abilities.hasPortalWarp) 70L else 100L
        nextMilestoneMeters = 150L
        eventsTriggeredCount = 0

        chunks.clear()
        pickups.clear()
        hazards.clear()
        trailNodes.clear()
        bursts.clear()
        callouts.clear()
        entitySeq = 0L
        generatedUntilZ = -1.5f
        prevChunkCenterX = 0f
        prevChunkSurfaceY = 0f

        // Generate starter runway chunk matching the clean opening in the screenshots
        addStarterChunk(unlockedSpecies)
        ensureTrackAhead(unlockedSpecies)
    }

    private fun nextId(): Long = ++entitySeq

    private fun pickCapsuleSpecies(unlockedSpecies: List<String>): String {
        val locked = GameCatalog.speciesList.filter { it.id !in unlockedSpecies }
        return if (locked.isNotEmpty()) locked.random(random).id else GameCatalog.speciesList.random(random).id
    }

    private fun addStarterChunk(unlockedSpecies: List<String>) {
        val zStart = -1.5f
        val zEnd = 18.0f
        val props = listOf(
            IslandProp3D(-1.35f, 7.5f, 0f, IslandPropKind.PALM_TREE, 1.05f),
            IslandProp3D(1.38f, 11.2f, 0f, IslandPropKind.ROUND_TREE, 0.95f),
            IslandProp3D(0.95f, 14.5f, 0f, IslandPropKind.FLOWER_BUSH, 0.9f)
        )
        val upper = UpperDeck3D(
            centerX = 0.72f,
            halfWidth = 1.05f,
            zStart = 11.5f,
            zEnd = 16.5f,
            surfaceY = 1.55f,
            hasVines = true
        )
        val side = SideIsland3D(
            centerX = 3.25f,
            halfWidth = 1.15f,
            zStart = 12.0f,
            zEnd = 22.0f,
            surfaceY = 0.1f,
            props = listOf(
                IslandProp3D(0.65f, 16.5f, 0.1f, IslandPropKind.CRYSTAL_CLUSTER, 1.0f),
                IslandProp3D(-0.5f, 18.5f, 0.1f, IslandPropKind.FLOWER_BUSH, 0.9f)
            )
        )
        chunks.add(
            IslandChunk3D(
                id = nextId(),
                zStart = zStart,
                zEnd = zEnd,
                centerX = 0f,
                halfWidth = 2.05f,
                surfaceY = 0f,
                cliffDepth = 4.4f,
                upperDeck = upper,
                sideIsland = side,
                hasLeftFence = false,
                hasRightFence = false,
                props = props
            )
        )
        // Curved trail of signature purple gems on the starter grass + on upper cliff
        for (i in 0..4) {
            val z = 5.5f + i * 1.4f
            val x = sin(i * 0.55f) * 0.55f
            pickups.add(TrackPickup3D(nextId(), x, 0.48f, z, PickupKind3D.ROLLO_GEM))
        }
        // Cyan jump pad leading up to the elevated cliff plateau!
        pickups.add(TrackPickup3D(nextId(), 0.55f, 0.04f, 9.2f, PickupKind3D.JUMP_PAD))
        for (i in 0..2) {
            pickups.add(
                TrackPickup3D(
                    nextId(),
                    0.72f,
                    1.55f + 0.48f,
                    12.6f + i * 1.35f,
                    PickupKind3D.ROLLO_GEM,
                    onUpperDeck = true
                )
            )
        }
        // First timed power-up visible down the starter island
        pickups.add(
            TrackPickup3D(
                nextId(),
                -0.65f,
                0.58f,
                15.2f,
                PickupKind3D.TIMED_POWERUP,
                timedPowerUpReward = ArcadePowerUpType.COIN_MAGNET
            )
        )
        // Ensure unused parameter warning avoided
        if (unlockedSpecies.isEmpty() && random.nextFloat() < 0f) {
            pickCapsuleSpecies(unlockedSpecies)
        }
        generatedUntilZ = zEnd
        prevChunkCenterX = 0f
        prevChunkSurfaceY = 0f
    }

    fun ensureTrackAhead(unlockedSpecies: List<String> = emptyList()) {
        val targetHorizon = playerZ + RollerProjection.HORIZON_Z + 18f
        while (generatedUntilZ < targetHorizon) {
            generateNextChunk(unlockedSpecies)
        }
        val cullBehindZ = playerZ - 8.5f
        chunks.removeAll { it.zEnd < cullBehindZ }
        pickups.removeAll { it.collected || it.z < cullBehindZ }
        hazards.removeAll { it.z < cullBehindZ }
    }

    private fun generateNextChunk(unlockedSpecies: List<String>) {
        val chunkIdx = entitySeq
        val hasWaterGap = (chunkIdx > 2L) && (random.nextFloat() < 0.34f)
        val gapLen = if (hasWaterGap) random.nextFloat() * 1.4f + 2.3f else 0f

        if (hasWaterGap && chunks.isNotEmpty()) {
            // Place a cyan jump pad near the lip of the previous island so gaps are exciting & always crossable!
            val prev = chunks.last()
            val padZ = prev.zEnd - 1.35f
            val alreadyHasPad = pickups.any { it.kind == PickupKind3D.JUMP_PAD && abs(it.z - padZ) < 1.6f }
            if (!alreadyHasPad) {
                pickups.add(TrackPickup3D(nextId(), prev.centerX, prev.surfaceY + 0.04f, padZ, PickupKind3D.JUMP_PAD))
            }
        }

        val zStart = generatedUntilZ + gapLen
        val length = 11.5f + random.nextFloat() * 7.5f
        val zEnd = zStart + length

        val shiftX = (random.nextFloat() - 0.5f) * 1.7f
        val centerX = (prevChunkCenterX + shiftX).coerceIn(-2.2f, 2.2f)
        val halfWidth = (1.68f + random.nextFloat() * 0.65f).coerceIn(1.65f, 2.35f)
        val surfaceY = if (hasWaterGap) (random.nextFloat() - 0.4f) * 0.45f else prevChunkSurfaceY

        val upperDeck = if (length > 13.5f && random.nextFloat() < 0.58f) {
            val deckX = centerX + (if (random.nextBoolean()) 0.55f else -0.55f)
            UpperDeck3D(
                centerX = deckX,
                halfWidth = 0.92f,
                zStart = zStart + 4.8f,
                zEnd = zStart + 10.0f,
                surfaceY = surfaceY + 1.45f,
                hasVines = random.nextFloat() < 0.72f
            )
        } else null

        val sideIsland = if (random.nextFloat() < 0.48f) {
            val sideDir = if (centerX > 0f) -1f else 1f
            SideIsland3D(
                centerX = centerX + sideDir * (halfWidth + 2.1f),
                halfWidth = 1.05f,
                zStart = zStart + 2.0f,
                zEnd = zEnd - 1.2f,
                surfaceY = surfaceY + 0.18f,
                props = listOf(
                    IslandProp3D(
                        localX = sideDir * 0.25f,
                        z = zStart + length * 0.5f,
                        yOffset = surfaceY + 0.18f,
                        kind = if (random.nextBoolean()) IslandPropKind.PALM_TREE else IslandPropKind.CRYSTAL_CLUSTER
                    )
                )
            )
        } else null

        val props = mutableListOf<IslandProp3D>()
        val propCount = 2 + random.nextInt(3)
        for (p in 0 until propCount) {
            val side = if (p % 2 == 0) -1f else 1f
            val lx = side * (halfWidth - 0.28f - random.nextFloat() * 0.22f)
            val pz = zStart + 1.6f + random.nextFloat() * (length - 3.2f)
            val kind = when (random.nextInt(5)) {
                0 -> IslandPropKind.PALM_TREE
                1 -> IslandPropKind.ROUND_TREE
                2 -> IslandPropKind.FLOWER_BUSH
                3 -> IslandPropKind.GLOW_MUSHROOM
                else -> IslandPropKind.CRYSTAL_CLUSTER
            }
            props.add(IslandProp3D(lx, pz, surfaceY, kind, 0.85f + random.nextFloat() * 0.35f))
        }

        chunks.add(
            IslandChunk3D(
                id = nextId(),
                zStart = zStart,
                zEnd = zEnd,
                centerX = centerX,
                halfWidth = halfWidth,
                surfaceY = surfaceY,
                cliffDepth = 4.1f + random.nextFloat() * 1.1f,
                upperDeck = upperDeck,
                sideIsland = sideIsland,
                hasLeftFence = random.nextFloat() < 0.28f,
                hasRightFence = random.nextFloat() < 0.28f,
                props = props
            )
        )

        // Populate pickups (purple diamond gems, gold coins, care drops, power-ups, capsules, event portals)
        val laneOffset = (random.nextFloat() - 0.5f) * (halfWidth * 1.1f)
        val gemCount = 3 + random.nextInt(4)
        val kindArc = if (activeEvent == SpecialEventType.COIN_STORM || activeEvent == SpecialEventType.GOLDEN_ISLAND) {
            PickupKind3D.GOLD_COIN
        } else if (random.nextFloat() < 0.65f) {
            PickupKind3D.ROLLO_GEM
        } else {
            PickupKind3D.GOLD_COIN
        }
        for (g in 0 until gemCount) {
            val gz = zStart + 2.2f + g * 1.3f
            if (gz < zEnd - 1.2f) {
                val gx = (centerX + laneOffset + sin(g * 0.65f) * 0.38f)
                    .coerceIn(centerX - halfWidth + 0.35f, centerX + halfWidth - 0.35f)
                pickups.add(TrackPickup3D(nextId(), gx, surfaceY + 0.48f, gz, kindArc))
            }
        }

        // Jump pad before upper deck + bonus gems on upper deck
        if (upperDeck != null) {
            pickups.add(
                TrackPickup3D(
                    nextId(),
                    upperDeck.centerX,
                    surfaceY + 0.04f,
                    upperDeck.zStart - 2.3f,
                    PickupKind3D.JUMP_PAD
                )
            )
            for (u in 0..2) {
                pickups.add(
                    TrackPickup3D(
                        nextId(),
                        upperDeck.centerX,
                        upperDeck.surfaceY + 0.5f,
                        upperDeck.zStart + 0.9f + u * 1.35f,
                        PickupKind3D.ROLLO_GEM,
                        onUpperDeck = true
                    )
                )
            }
        }

        // Timed power-up / Care / Capsule / Portal spawn
        val specialRoll = random.nextFloat()
        val specialZ = zStart + length * 0.52f
        val specialX = (centerX + (random.nextFloat() - 0.5f) * (halfWidth * 0.9f))
            .coerceIn(centerX - halfWidth + 0.45f, centerX + halfWidth - 0.45f)
        when {
            specialRoll < 0.24f -> {
                val powerUp = ArcadePowerUpType.entries[random.nextInt(ArcadePowerUpType.entries.size)]
                pickups.add(
                    TrackPickup3D(
                        nextId(),
                        specialX,
                        surfaceY + 0.60f,
                        specialZ,
                        PickupKind3D.TIMED_POWERUP,
                        timedPowerUpReward = powerUp
                    )
                )
            }
            specialRoll < 0.36f -> {
                val careKind = when (random.nextInt(3)) {
                    0 -> PickupKind3D.BERRY_FOOD
                    1 -> PickupKind3D.SOAP_BUBBLE
                    else -> PickupKind3D.HAPPY_STAR
                }
                pickups.add(TrackPickup3D(nextId(), specialX, surfaceY + 0.56f, specialZ, careKind))
            }
            specialRoll < 0.43f -> {
                pickups.add(
                    TrackPickup3D(
                        nextId(),
                        specialX,
                        surfaceY + 0.65f,
                        specialZ,
                        PickupKind3D.PET_CAPSULE,
                        speciesRewardId = pickCapsuleSpecies(unlockedSpecies)
                    )
                )
            }
            specialRoll < 0.49f -> {
                val juice = PowerJuice.entries[random.nextInt(PowerJuice.entries.size)]
                pickups.add(
                    TrackPickup3D(
                        nextId(),
                        specialX,
                        surfaceY + 0.62f,
                        specialZ,
                        PickupKind3D.POWER_JUICE,
                        juiceReward = juice
                    )
                )
            }
            specialRoll < 0.55f -> {
                val ev = SpecialEventType.entries[random.nextInt(SpecialEventType.entries.size)]
                pickups.add(
                    TrackPickup3D(
                        nextId(),
                        centerX,
                        surfaceY + 0.72f,
                        specialZ,
                        PickupKind3D.EVENT_PORTAL,
                        specialEventReward = ev
                    )
                )
            }
        }

        // Hazards: place obstacles on non-trivial chunks leaving clear side lanes to steer around OR jump over!
        if (chunkIdx >= 1L && length > 10f) {
            val hazardZ = zStart + length * 0.62f
            val avoidUpperOverlap = upperDeck != null && hazardZ in (upperDeck.zStart - 2.6f)..(upperDeck.zEnd + 1.0f)
            if (!avoidUpperOverlap) {
                val hx = (centerX + (random.nextFloat() - 0.5f) * (halfWidth * 1.15f))
                    .coerceIn(centerX - halfWidth + 0.5f, centerX + halfWidth - 0.5f)
                val hKind = when (random.nextInt(4)) {
                    0 -> HazardKind3D.BOULDER
                    1 -> HazardKind3D.WOOD_FENCE
                    2 -> HazardKind3D.CRATE
                    else -> HazardKind3D.SPIKE_CRYSTAL
                }
                hazards.add(
                    TrackHazard3D(
                        id = nextId(),
                        x = hx,
                        y = surfaceY,
                        z = hazardZ,
                        halfWidth = if (hKind == HazardKind3D.WOOD_FENCE) 0.62f else 0.42f,
                        height = if (hKind == HazardKind3D.WOOD_FENCE) 0.56f else 0.72f,
                        kind = hKind
                    )
                )
            }
        }

        generatedUntilZ = zEnd
        prevChunkCenterX = centerX
        prevChunkSurfaceY = surfaceY
    }

    /**
     * Queries the ground height beneath `(wx, wz)`, or `null` if over crystal ocean water!
     */
    fun groundHeightAt(wx: Float, wz: Float, currentPlayerY: Float): Float? {
        for (c in chunks) {
            val upper = c.upperDeck
            if (upper != null && wz in upper.zStart..upper.zEnd && abs(wx - upper.centerX) <= upper.halfWidth + 0.18f) {
                if (currentPlayerY >= upper.surfaceY - 0.38f) {
                    return upper.surfaceY
                }
            }
            if (wz in c.zStart..c.zEnd && abs(wx - c.centerX) <= c.halfWidth + 0.22f) {
                return c.surfaceY
            }
            val side = c.sideIsland
            if (side != null && wz in side.zStart..side.zEnd && abs(wx - side.centerX) <= side.halfWidth + 0.18f) {
                return side.surfaceY
            }
        }
        return null
    }

    fun triggerJump(abilities: RollerAbilityFlags): Boolean {
        val maxJumps = if (abilities.hasDoubleBounce) 2 else 1
        if (jumpsUsed >= maxJumps) return false
        val powerBoost = if (abilities.hasPrism) 1.12f else 1.0f
        playerVelY = (if (jumpsUsed == 0) 9.4f else 8.2f) * powerBoost
        jumpsUsed++
        grounded = false
        playerSquashX = 0.78f
        playerSquashY = 1.24f
        bursts.add(BurstEffect3D(playerX, playerY, playerZ, 0xFF38BDF8L))
        return true
    }

    fun triggerDash(abilities: RollerAbilityFlags): Boolean {
        if (dashCooldown > 0f) {
            if (bonusRolls > 0) {
                bonusRolls--
            } else {
                return false
            }
        }
        dashTimer = 1.45f
        dashCooldown = if (abilities.hasTurbo) 3.0f else 4.8f
        bursts.add(BurstEffect3D(playerX, playerY + 0.3f, playerZ, 0xFFA855F7L))
        addCallout("TURBO ROLL!", 0xFFA855F7L, 0.34f, 0.36f)
        return true
    }

    fun steerByDeltaNorm(deltaNormX: Float) {
        targetX = (targetX + deltaNormX * 4.4f).coerceIn(-3.8f, 3.8f)
    }

    fun addCallout(text: String, colorArgb: Long, normX: Float = 0.32f, normY: Float = 0.42f) {
        callouts.add(Callout3D(nextId(), text, colorArgb, normX, normY, 1.0f))
        if (callouts.size > 6) callouts.removeAt(0)
    }

    fun activateSpecialEvent(event: SpecialEventType, unlockedSpecies: List<String> = emptyList()): SpecialEventType {
        activeEvent = event
        activeEventTimer = event.durationSec
        eventsTriggeredCount++
        addCallout("EVENT: ${event.label.uppercase()}!", parseHexArgb(event.accentHex), 0.24f, 0.24f)

        val spawnZ = playerZ + 12f
        when (event) {
            SpecialEventType.COIN_STORM, SpecialEventType.GOLDEN_ISLAND -> {
                for (k in 0..7) {
                    pickups.add(
                        TrackPickup3D(
                            nextId(),
                            playerX + sin(k * 0.8f) * 0.9f,
                            0.55f + (k % 2) * 0.45f,
                            spawnZ + k * 1.4f,
                            PickupKind3D.GOLD_COIN
                        )
                    )
                }
            }
            SpecialEventType.TREASURE_CAVE, SpecialEventType.CRYSTAL_RUSH -> {
                for (k in 0..6) {
                    pickups.add(
                        TrackPickup3D(
                            nextId(),
                            playerX + cos(k * 0.7f) * 0.8f,
                            0.65f,
                            spawnZ + k * 1.3f,
                            PickupKind3D.ROLLO_GEM
                        )
                    )
                }
            }
            SpecialEventType.RAINBOW_BRIDGE -> {
                for (k in 0..7) {
                    val archY = 0.6f + sin(k / 7f * PI.toFloat()) * 1.55f
                    pickups.add(
                        TrackPickup3D(
                            nextId(),
                            playerX,
                            archY,
                            spawnZ + k * 1.2f,
                            if (k % 2 == 0) PickupKind3D.ROLLO_GEM else PickupKind3D.GOLD_COIN
                        )
                    )
                }
            }
            SpecialEventType.MYTHIC_EGG_EVENT -> {
                pickups.add(
                    TrackPickup3D(
                        nextId(),
                        playerX,
                        0.72f,
                        spawnZ + 2f,
                        PickupKind3D.PET_CAPSULE,
                        speciesRewardId = pickCapsuleSpecies(unlockedSpecies)
                    )
                )
            }
            SpecialEventType.ANCIENT_SHRINE -> {
                bonusRolls++
                pickups.add(
                    TrackPickup3D(
                        nextId(),
                        playerX,
                        0.68f,
                        spawnZ + 1.5f,
                        PickupKind3D.TIMED_POWERUP,
                        timedPowerUpReward = ArcadePowerUpType.INVINCIBILITY_STAR
                    )
                )
            }
            SpecialEventType.SPRITE_PORTAL -> {
                score += 180L
            }
            SpecialEventType.BOSS_ENCOUNTER -> {
                pickups.add(TrackPickup3D(nextId(), playerX - 0.5f, 0.65f, spawnZ + 3f, PickupKind3D.ROLLO_GEM))
                pickups.add(TrackPickup3D(nextId(), playerX + 0.5f, 0.65f, spawnZ + 4.5f, PickupKind3D.ROLLO_GEM))
            }
        }
        return event
    }

    /**
     * Advances the 3D Roller simulation by `dt` seconds and returns discrete gameplay events.
     */
    fun step(
        dt: Float,
        abilities: RollerAbilityFlags,
        unlockedSpecies: List<String> = emptyList(),
        isRunning: Boolean = true
    ): List<EngineStepEvent> {
        val safeDt = dt.coerceIn(0.001f, 0.05f)
        worldTime += safeDt
        val events = mutableListOf<EngineStepEvent>()

        // Fade callouts and bursts even during ready/finish animations
        callouts.forEach {
            it.normY -= safeDt * 0.08f
            it.life -= safeDt * 0.72f
        }
        callouts.removeAll { it.life <= 0f }
        bursts.forEach { it.life -= safeDt * 2.1f }
        bursts.removeAll { it.life <= 0f }
        if (waterSplashTimer > 0f) {
            waterSplashTimer = (waterSplashTimer - safeDt).coerceAtLeast(0f)
        }

        if (!isRunning) {
            // Subtle idle bounce in READY state
            playerSquashX = 1f + sin(worldTime * 3.8f) * 0.035f
            playerSquashY = 2f - playerSquashX
            camX = playerX * 0.55f
            camZ = playerZ - 3.85f
            return events
        }

        // Tick active timed powerups & events
        timedPowerUps = timedPowerUps.tick(safeDt)
        if (activeEvent != null) {
            activeEventTimer -= safeDt
            if (activeEventTimer <= 0f) {
                activeEvent = null
                activeEventTimer = 0f
            }
        }
        if (dashTimer > 0f) dashTimer = (dashTimer - safeDt).coerceAtLeast(0f)
        if (dashCooldown > 0f) dashCooldown = (dashCooldown - safeDt).coerceAtLeast(0f)
        if (!shieldReady && abilities.hasShield) {
            shieldRecharge -= safeDt
            if (shieldRecharge <= 0f) shieldReady = true
        }

        // Squash/stretch spring recovery
        playerSquashX += (1f - playerSquashX) * (safeDt * 12f).coerceAtMost(1f)
        playerSquashY += (1f - playerSquashY) * (safeDt * 12f).coerceAtMost(1f)

        // Speed calculation
        val levelSpeedScale = 1f + ((stageLevelNumber - 1) * 0.038f) + ((endlessLap - 1) * 0.06f)
        val dashMul = if (dashTimer > 0f) 1.55f else 1.0f
        val eventMul = if (activeEvent == SpecialEventType.CRYSTAL_RUSH) 1.22f else 1.0f
        val targetSpeed = (9.8f * levelSpeedScale * timedPowerUps.speedMultiplier * dashMul * eventMul).coerceAtMost(21.5f)
        forwardSpeed += (targetSpeed - forwardSpeed) * (safeDt * 4.5f).coerceAtMost(1f)

        // Lateral steering & forward movement
        val chunkUnder = chunks.firstOrNull { playerZ in it.zStart..it.zEnd }
        val maxSteerX = if (chunkUnder != null && chunkUnder.sideIsland != null) 3.8f else 3.2f
        targetX = targetX.coerceIn(-maxSteerX, maxSteerX)
        playerX += (targetX - playerX) * (safeDt * 13.5f).coerceAtMost(1f)
        playerZ += forwardSpeed * safeDt
        rollAngleDeg = (rollAngleDeg + forwardSpeed * safeDt * 72f) % 360f

        // Gravity & ground/platform landing
        val gravity = if (isHoldingGlide && abilities.hasGlide && playerVelY < 0f) -7.2f else -24.5f
        playerVelY += gravity * safeDt
        val nextY = playerY + playerVelY * safeDt
        val groundY = groundHeightAt(playerX, playerZ, playerY)
        val playerRadius = 0.42f

        if (groundY != null && nextY <= groundY + playerRadius && playerVelY <= 0.15f && playerY >= groundY - 0.35f) {
            if (!grounded && playerVelY < -4.5f) {
                playerSquashX = 1.24f
                playerSquashY = 0.78f
            }
            playerY = groundY + playerRadius
            playerVelY = 0f
            grounded = true
            jumpsUsed = 0
        } else {
            playerY = nextY
            grounded = false
        }

        // Fall into crystal ocean check!
        if (playerY <= RollerProjection.BASE_OCEAN_Y + 0.65f) {
            if (timedPowerUps.isInvincible || shieldReady) {
                if (!timedPowerUps.isInvincible) {
                    shieldReady = false
                    shieldRecharge = 11f
                    events.add(EngineStepEvent.ShieldBlocked(playerX, playerY, playerZ))
                }
                // Rescue bounce out of the ocean!
                val nearestChunk = chunks.minByOrNull { abs(it.zStart - playerZ) }
                if (nearestChunk != null) {
                    targetX = nearestChunk.centerX
                }
                playerVelY = 12.2f
                waterSplashTimer = 0.8f
                bursts.add(BurstEffect3D(playerX, RollerProjection.BASE_OCEAN_Y + 0.6f, playerZ, 0xFF67E8F9L))
                addCallout("OCEAN RESCUE!", 0xFF38BDF8L, 0.30f, 0.35f)
            } else {
                waterSplashTimer = 1.0f
                val penalty = if (score > 0L) (score / 4L).coerceIn(10L, 120L) else 15L
                lastLostPoints = penalty
                score = (score - penalty).coerceAtLeast(0L)
                events.add(EngineStepEvent.RunEndedByObstacleOrFall(fellInWater = true, lostPoints = penalty))
                return events
            }
        }

        // Smooth chase camera follow
        camX += (playerX * 0.58f - camX) * (safeDt * 7.5f).coerceAtMost(1f)
        val targetCamY = 2.65f + (playerY - 0.42f).coerceAtLeast(0f) * 0.62f
        camY += (targetCamY - camY) * (safeDt * 6.5f).coerceAtMost(1f)
        camZ = playerZ - 3.85f

        // Trail ribbon nodes
        trailNodes.add(TrailNode3D(playerX, playerY - 0.12f, playerZ - 0.25f, 0f))
        trailNodes.forEach { it.age += safeDt }
        trailNodes.removeAll { it.age > 0.65f }

        // Distance & score progression
        val newMeters = (playerZ * 2.4f).toLong().coerceAtLeast(0L)
        if (newMeters > distanceMeters) {
            val deltaM = newMeters - distanceMeters
            distanceMeters = newMeters
            val mult = if (abilities.hasPrism) 2L else 1L
            score += deltaM * 2L * mult
        }

        if (distanceMeters >= nextMilestoneMeters) {
            score += 65L
            nextMilestoneMeters += 150L
            addCallout("BONUS +65 PTS!", 0xFFFACC15L, 0.32f, 0.28f)
            events.add(EngineStepEvent.MilestoneReached(distanceMeters))
        }

        if (distanceMeters >= nextEventMeters) {
            nextEventMeters += if (abilities.hasPortalWarp) 85L else 115L
            val ev = SpecialEventType.entries[random.nextInt(SpecialEventType.entries.size)]
            activateSpecialEvent(ev, unlockedSpecies)
            events.add(EngineStepEvent.SpecialEventTriggered(ev))
        }

        if (distanceMeters >= nextLevelGoalMeters) {
            val cleared = GameCatalog.getLevel(stageLevelNumber)
            levelsClearedInRun++
            val nextNum = if (stageLevelNumber < 12) stageLevelNumber + 1 else 1
            if (stageLevelNumber >= 12) endlessLap++
            stageLevelNumber = nextNum
            val nextLevel = GameCatalog.getLevel(nextNum)
            levelStartMeters = distanceMeters
            nextLevelGoalMeters = distanceMeters + nextLevel.goalMeters
            score += 200L + cleared.levelNumber * 35L
            addCallout("WORLD ${nextLevel.levelNumber}: ${nextLevel.title}!", 0xFF34D399L, 0.22f, 0.24f)
            events.add(EngineStepEvent.LevelGateCleared(cleared, nextLevel, endlessLap))
        }

        // Collectibles & Cyan Jump Pads
        val magnetRange = when {
            timedPowerUps.isMagnetActive -> 4.6f
            abilities.hasMagnet -> 2.75f
            else -> 0.0f
        }
        val scoreMult = if (abilities.hasPrism) 2L else 1L
        val coinMult = if (abilities.hasPrism || activeEvent == SpecialEventType.GOLDEN_ISLAND) 2L else 1L

        for (item in pickups) {
            if (item.collected) continue

            if (item.kind != PickupKind3D.JUMP_PAD && magnetRange > 0f) {
                val dx = playerX - item.x
                val dy = playerY - item.y
                val dz = playerZ - item.z
                val distSq = dx * dx + dy * dy + dz * dz
                if (distSq < magnetRange * magnetRange && dz > -1.2f) {
                    val pull = (safeDt * 12.5f).coerceAtMost(0.85f)
                    item.x += dx * pull
                    item.y += dy * pull
                    item.z += dz * pull
                }
            }

            val hitX = abs(playerX - item.x) < (if (item.kind == PickupKind3D.JUMP_PAD) 0.85f else 0.72f)
            val hitY = abs(playerY - item.y) < (if (item.kind == PickupKind3D.JUMP_PAD) 0.78f else 0.92f)
            val hitZ = abs(playerZ - item.z) < (if (item.kind == PickupKind3D.JUMP_PAD) 0.85f else 0.80f)

            if (hitX && hitY && hitZ) {
                item.collected = true
                when (item.kind) {
                    PickupKind3D.JUMP_PAD -> {
                        val surgeBoost = if (abilities.hasOceanSurge) 1.15f else 1.0f
                        playerVelY = 12.8f * surgeBoost
                        grounded = false
                        jumpsUsed = 1
                        playerSquashX = 0.74f
                        playerSquashY = 1.30f
                        score += 25L * scoreMult
                        bursts.add(BurstEffect3D(item.x, item.y + 0.3f, item.z, 0xFF22D3EEL))
                        addCallout("BOOST JUMP!", 0xFF22D3EEL, 0.35f, 0.36f)
                        events.add(EngineStepEvent.JumpPadLaunched(item.x, item.y, item.z))
                    }
                    PickupKind3D.ROLLO_GEM -> {
                        coinsCollected += 2L * coinMult
                        score += 35L * scoreMult
                        bursts.add(BurstEffect3D(item.x, item.y, item.z, 0xFFA855F7L))
                        events.add(
                            EngineStepEvent.PickupCollected(
                                item.kind, item.x, item.y, item.z, "+${2L * coinMult} Gem", 0xFFA855F7L
                            )
                        )
                    }
                    PickupKind3D.GOLD_COIN -> {
                        coinsCollected += 1L * coinMult
                        score += 18L * scoreMult
                        bursts.add(BurstEffect3D(item.x, item.y, item.z, 0xFFFACC15L))
                        events.add(
                            EngineStepEvent.PickupCollected(
                                item.kind, item.x, item.y, item.z, "+${1L * coinMult}c", 0xFFFACC15L
                            )
                        )
                    }
                    PickupKind3D.BERRY_FOOD -> {
                        hungerGained += 8L
                        score += 24L
                        bursts.add(BurstEffect3D(item.x, item.y, item.z, 0xFFFB7185L))
                        addCallout("+8 Hunger!", 0xFFFB7185L)
                        events.add(
                            EngineStepEvent.PickupCollected(
                                item.kind, item.x, item.y, item.z, "+8 Hunger", 0xFFFB7185L
                            )
                        )
                    }
                    PickupKind3D.SOAP_BUBBLE -> {
                        hygieneGained += 8L
                        score += 24L
                        bursts.add(BurstEffect3D(item.x, item.y, item.z, 0xFF38BDF8L))
                        addCallout("+8 Clean!", 0xFF38BDF8L)
                        events.add(
                            EngineStepEvent.PickupCollected(
                                item.kind, item.x, item.y, item.z, "+8 Clean", 0xFF38BDF8L
                            )
                        )
                    }
                    PickupKind3D.HAPPY_STAR -> {
                        happinessGained += 10L
                        score += 28L
                        bursts.add(BurstEffect3D(item.x, item.y, item.z, 0xFF34D399L))
                        addCallout("+10 Joy!", 0xFF34D399L)
                        events.add(
                            EngineStepEvent.PickupCollected(
                                item.kind, item.x, item.y, item.z, "+10 Joy", 0xFF34D399L
                            )
                        )
                    }
                    PickupKind3D.TIMED_POWERUP -> {
                        val pType = item.timedPowerUpReward ?: ArcadePowerUpType.SPEED_SURGE
                        timedPowerUps = timedPowerUps.activate(pType)
                        score += 55L * scoreMult
                        val col = parseHexArgb(pType.accentHex)
                        bursts.add(BurstEffect3D(item.x, item.y, item.z, col))
                        addCallout("${pType.label}!", col, 0.28f, 0.34f)
                        events.add(
                            EngineStepEvent.PickupCollected(
                                item.kind, item.x, item.y, item.z, pType.label, col, timedPowerUp = pType
                            )
                        )
                    }
                    PickupKind3D.POWER_JUICE -> {
                        val juice = item.juiceReward ?: PowerJuice.TURBO_BERRY
                        if (juice == PowerJuice.SLURP_SHIELD) shieldReady = true
                        score += 50L
                        val col = parseHexArgb(juice.accentHex)
                        bursts.add(BurstEffect3D(item.x, item.y, item.z, col))
                        addCallout("${juice.label}!", col)
                        events.add(
                            EngineStepEvent.PickupCollected(
                                item.kind, item.x, item.y, item.z, juice.label, col, juiceReward = juice
                            )
                        )
                    }
                    PickupKind3D.PET_CAPSULE -> {
                        val spId = item.speciesRewardId ?: GameCatalog.speciesList.first().id
                        caughtCapsuleSpecies.add(spId)
                        score += 120L
                        val spName = GameCatalog.getSpecies(spId).name
                        bursts.add(BurstEffect3D(item.x, item.y, item.z, 0xFFC084FCL))
                        addCallout("UNLOCKED: $spName!", 0xFFC084FCL, 0.20f, 0.30f)
                        events.add(
                            EngineStepEvent.PickupCollected(
                                item.kind, item.x, item.y, item.z, spName, 0xFFC084FCL, speciesRewardId = spId
                            )
                        )
                    }
                    PickupKind3D.EVENT_PORTAL -> {
                        val ev = item.specialEventReward ?: SpecialEventType.COIN_STORM
                        activateSpecialEvent(ev, unlockedSpecies)
                        events.add(EngineStepEvent.SpecialEventTriggered(ev))
                    }
                }
            }
        }

        // Hazard collisions
        val invincibleNow = timedPowerUps.isInvincible || dashTimer > 0f
        for (hz in hazards) {
            if (hz.smashed) continue
            val hitX = abs(playerX - hz.x) < (hz.halfWidth + 0.32f)
            val hitZ = abs(playerZ - hz.z) < 0.54f
            val hitY = playerY - 0.38f < hz.y + hz.height && playerY + 0.35f > hz.y
            if (hitX && hitZ && hitY) {
                when {
                    invincibleNow -> {
                        hz.smashed = true
                        val bonus = if (abilities.hasStarBurst) 100L else 60L
                        score += bonus
                        bursts.add(BurstEffect3D(hz.x, hz.y + 0.4f, hz.z, 0xFF22D3EEL))
                        addCallout("SMASH! +$bonus", 0xFF22D3EEL)
                        events.add(EngineStepEvent.HazardSmashed(hz.x, hz.y, hz.z, bonus))
                    }
                    shieldReady -> {
                        hz.smashed = true
                        shieldReady = false
                        shieldRecharge = 10f
                        playerVelY = 6.5f
                        bursts.add(BurstEffect3D(hz.x, hz.y + 0.4f, hz.z, 0xFF38BDF8L))
                        addCallout("SHIELD BLOCKED!", 0xFF38BDF8L)
                        events.add(EngineStepEvent.ShieldBlocked(hz.x, hz.y, hz.z))
                    }
                    else -> {
                        hz.smashed = true
                        val penalty = if (score > 0L) (score / 4L).coerceIn(10L, 120L) else 15L
                        lastLostPoints = penalty
                        score = (score - penalty).coerceAtLeast(0L)
                        bursts.add(BurstEffect3D(hz.x, hz.y + 0.4f, hz.z, 0xFFFB7185L))
                        events.add(EngineStepEvent.RunEndedByObstacleOrFall(fellInWater = false, lostPoints = penalty))
                        return events
                    }
                }
            }
        }

        ensureTrackAhead(unlockedSpecies)
        return events
    }

    companion object {
        fun parseHexArgb(hex: String): Long {
            val clean = hex.trim().removePrefix("#")
            val raw = clean.toLongOrNull(16) ?: return 0xFF38BDF8L
            return if (clean.length <= 6) (0xFF000000L or raw) else raw
        }
    }
}
