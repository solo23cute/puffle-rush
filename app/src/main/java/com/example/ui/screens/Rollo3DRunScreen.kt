package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.PetRecord
import com.example.data.model.PuffleStats
import com.example.data.model.SanctuaryLevel
import com.example.domain.BossFight
import com.example.domain.BossKind
import com.example.domain.BossRules
import com.example.domain.Camera3D
import com.example.domain.DashRules
import com.example.domain.GeneticsEngine
import com.example.domain.Obstacle3D
import com.example.domain.Projection3D
import com.example.domain.RunRewards
import com.example.domain.RunnerLanes
import com.example.domain.RunnerMovement
import com.example.domain.StatEffects
import com.example.domain.Terrain3D
import com.example.domain.Vec3
import com.example.ui.components.GamePanel
import com.example.ui.components.GamePrimaryButton
import com.example.ui.components.MicroLabel
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrism
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val MAX_HEALTH_3D = 100
private const val GRAVITY_3D = 26f
private const val BASE_SPEED_3D = 7.4f
private const val ROAD_HALF_WIDTH = 1.65f

private data class Face(val points: List<Offset>, val color: Color, val depth: Float)

private enum class Power3D(val label: String, val color: Color, val seconds: Float) {
    MAGNET("MAGNET", Color(0xFF22D3EE), 10f),
    SHIELD("SHIELD", Color(0xFFA3E635), 0f),
    SPEED("SPEED", Color(0xFFF472B6), 7f),
    STAR("INVINCIBLE", Color(0xFFFDE047), 6f)
}

private enum class Care3D(
    val label: String,
    val color: Color,
    val hunger: Long = 0L,
    val hygiene: Long = 0L,
    val happiness: Long = 0L
) {
    BERRY("BERRY", Color(0xFFF87171), hunger = 12L),
    BUBBLE("BUBBLE", Color(0xFF67E8F9), hygiene = 10L),
    STAR("FUN STAR", Color(0xFFFDE047), happiness = 14L)
}

private enum class CellKind(
    val obstacle: Obstacle3D? = null,
    val power: Power3D? = null,
    val care: Care3D? = null,
    val isCapsule: Boolean = false
) {
    COIN,
    GEM,
    ROCK(Obstacle3D.ROCK),
    LOG(Obstacle3D.LOG),
    SPIKE(Obstacle3D.SPIKE),
    BOULDER(Obstacle3D.BOULDER),
    CRATE(Obstacle3D.CRATE),
    BARRIER(Obstacle3D.BARRIER),
    GAP,
    BOSS_ORB,
    BOSS_SHOT,
    POWER_MAGNET(power = Power3D.MAGNET),
    POWER_SHIELD(power = Power3D.SHIELD),
    POWER_SPEED(power = Power3D.SPEED),
    POWER_STAR(power = Power3D.STAR),
    CAPSULE(isCapsule = true),
    CARE_BERRY(care = Care3D.BERRY),
    CARE_BUBBLE(care = Care3D.BUBBLE),
    CARE_STAR(care = Care3D.STAR);

    val isPickup: Boolean get() = obstacle == null && this != GAP
    val height: Float get() = obstacle?.height ?: 0f
}

private data class Cell(
    val kind: CellKind,
    val lane: Int,
    val worldZ: Float,
    val y: Float = 0.62f,
    val gapLength: Float = 0f,
    var resolved: Boolean = false,
    var lateralOffset: Float = 0f,
    var moveSpeed: Float = 0f
)

private fun cellX(cell: Cell): Float = RunnerLanes.x(cell.lane) + cell.lateralOffset
private fun bentCellX(cell: Cell, distance: Float): Float = cellX(cell) + kotlin.math.sin(cell.worldZ * 0.008f) * (cell.worldZ - distance) * 0.05f

/**
 * The 3D endless runner: a perspective-projected road, three lanes, jumping and double jumping,
 * coins, power-ups and four obstacle types with the design sheet's damage values.
 */
@Composable
fun Rollo3DRunScreen(
    activePet: PetRecord?,
    petStats: PuffleStats,
    level: SanctuaryLevel,
    bestDistanceMeters: Long,
    onBankRun: (
        distanceMeters: Long,
        score: Long,
        coinsCollected: Long,
        hungerGain: Long,
        hygieneGain: Long,
        happinessGain: Long,
        capsuleSpecies: List<String>
    ) -> Unit,
    onGateCleared: (SanctuaryLevel) -> Unit,
    onSelectLevel: (Int) -> Unit,
    pickCapsuleReward: () -> String,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val skyTop = Color(GeneticsEngine.parseHexSafe(level.skyTopHex))
    val skyBottom = Color(GeneticsEngine.parseHexSafe(level.skyBottomHex))
    val hillTop = Color(GeneticsEngine.parseHexSafe(level.hillTopHex))
    val hillBottom = Color(GeneticsEngine.parseHexSafe(level.hillBottomHex))
    val accent = Color(GeneticsEngine.parseHexSafe(level.ridgeAccentHex))
    val petPrimary = Color(GeneticsEngine.parseHexSafe(activePet?.primaryColorHex ?: "#38BDF8"))
    val petSecondary = Color(GeneticsEngine.parseHexSafe(activePet?.secondaryColorHex ?: "#E0F2FE"))
    val petDark = Color(petPrimary.red * 0.62f, petPrimary.green * 0.62f, petPrimary.blue * 0.62f)
    val biomeName = level.title.lowercase()
    val foliageMid = when {
        biomeName.contains("candy") -> Color(0xFFFF8AC8)
        biomeName.contains("crystal") -> Color(0xFF7DD3FC)
        biomeName.contains("volcano") -> Color(0xFFB91C1C)
        biomeName.contains("galaxy") -> Color(0xFF8B5CF6)
        biomeName.contains("sky") -> Color(0xFF93C5FD)
        else -> Color(0xFF2F8F4E)
    }
    val foliageLight = when {
        biomeName.contains("candy") -> Color(0xFFFFC1E3)
        biomeName.contains("crystal") -> Color(0xFFCFFAFE)
        biomeName.contains("volcano") -> Color(0xFFF97316)
        biomeName.contains("galaxy") -> Color(0xFFC4B5FD)
        biomeName.contains("sky") -> Color(0xFFE0F2FE)
        else -> Color(0xFF5CD68A)
    }
    val foliageToast = when {
        biomeName.contains("candy") -> Color(0xFFFFE4F1)
        biomeName.contains("crystal") -> Color(0xFFA5F3FC)
        biomeName.contains("volcano") -> Color(0xFFFDE047)
        biomeName.contains("galaxy") -> Color(0xFFE9D5FF)
        biomeName.contains("sky") -> Color(0xFFFFFFFF)
        else -> Color(0xFF3BB35F)
    }
    val trunkColor = when {
        biomeName.contains("candy") -> Color(0xFFD97706)
        biomeName.contains("crystal") -> Color(0xFF475569)
        biomeName.contains("volcano") -> Color(0xFF3F3F46)
        biomeName.contains("galaxy") -> Color(0xFF4C1D95)
        biomeName.contains("sky") -> Color(0xFF94A3B8)
        else -> Color(0xFF8B5E3C)
    }
    val pathLight = when {
        biomeName.contains("candy") -> Color(0xFFFFE4F1)
        biomeName.contains("crystal") -> Color(0xFFE0F2FE)
        biomeName.contains("volcano") -> Color(0xFF78716C)
        biomeName.contains("galaxy") -> Color(0xFF3730A3)
        biomeName.contains("sky") -> Color(0xFFF8FAFC)
        else -> Color(0xFFD8C08A)
    }
    val pathDark = when {
        biomeName.contains("candy") -> Color(0xFFFBCFE8)
        biomeName.contains("crystal") -> Color(0xFFBAE6FD)
        biomeName.contains("volcano") -> Color(0xFF57534E)
        biomeName.contains("galaxy") -> Color(0xFF312E81)
        biomeName.contains("sky") -> Color(0xFFE2E8F0)
        else -> Color(0xFFCEB57E)
    }
    val groundLight = when {
        biomeName.contains("candy") -> Color(0xFFB9F6CA)
        biomeName.contains("crystal") -> Color(0xFFA7F3D0)
        biomeName.contains("volcano") -> Color(0xFF7C2D12)
        biomeName.contains("galaxy") -> Color(0xFF4C1D95)
        biomeName.contains("sky") -> Color(0xFFBAE6FD)
        else -> Color(0xFF3FA65A)
    }
    val groundDark = when {
        biomeName.contains("candy") -> Color(0xFF86EFAC)
        biomeName.contains("crystal") -> Color(0xFF6EE7B7)
        biomeName.contains("volcano") -> Color(0xFF431407)
        biomeName.contains("galaxy") -> Color(0xFF2E1065)
        biomeName.contains("sky") -> Color(0xFF7DD3FC)
        else -> Color(0xFF37995A)
    }
    val bloomColor = when {
        biomeName.contains("candy") -> Color(0xFFF9A8D4)
        biomeName.contains("crystal") -> Color(0xFF67E8F9)
        biomeName.contains("volcano") -> Color(0xFFFDBA74)
        biomeName.contains("galaxy") -> Color(0xFFC084FC)
        biomeName.contains("sky") -> Color(0xFFFFFFFF)
        else -> Color(0xFFFDE68A)
    }

    var runKey by remember { mutableIntStateOf(0) }
    var distance by remember(runKey) { mutableFloatStateOf(0f) }
    var speed by remember(runKey) { mutableFloatStateOf(BASE_SPEED_3D) }
    var playerX by remember(runKey) { mutableFloatStateOf(0f) }
    var playerVX by remember(runKey) { mutableFloatStateOf(0f) }
    var playerY by remember(runKey) { mutableFloatStateOf(0f) }
    var velY by remember(runKey) { mutableFloatStateOf(0f) }
    var jumpsLeft by remember(runKey) { mutableIntStateOf(1) }
    var rollAngle by remember(runKey) { mutableFloatStateOf(0f) }
    var bounceClock by remember(runKey) { mutableFloatStateOf(0f) }
    var health by remember(runKey) { mutableIntStateOf(MAX_HEALTH_3D) }
    var coins by remember(runKey) { mutableLongStateOf(0L) }
    var score by remember(runKey) { mutableLongStateOf(0L) }
    var invuln by remember(runKey) { mutableFloatStateOf(0f) }
    var magnetTimer by remember(runKey) { mutableFloatStateOf(0f) }
    var speedTimer by remember(runKey) { mutableFloatStateOf(0f) }
    var invincibleTimer by remember(runKey) { mutableFloatStateOf(0f) }
    var shieldReady by remember(runKey) { mutableStateOf(false) }
    var flash by remember(runKey) { mutableFloatStateOf(0f) }
    var puff by remember(runKey) { mutableFloatStateOf(0f) }
    var status by remember(runKey) { mutableStateOf("") }
    var statusTimer by remember(runKey) { mutableFloatStateOf(0f) }
    var terrainSlope by remember(runKey) { mutableFloatStateOf(0f) }
    var paused by remember(runKey) { mutableStateOf(false) }
    var finished by remember(runKey) { mutableStateOf(false) }
    var banked by remember(runKey) { mutableStateOf(false) }
    var nextSpawnZ by remember(runKey) { mutableFloatStateOf(32f) }
    var nextCapsuleZ by remember(runKey) { mutableFloatStateOf(150f) }
    var nextGateMeters by remember(runKey) { mutableFloatStateOf(level.goalMeters.toFloat()) }
    var stageLevelNumber by remember(runKey) { mutableIntStateOf(level.levelNumber) }
    var gatesCleared by remember(runKey) { mutableIntStateOf(0) }
    var hungerGain by remember(runKey) { mutableLongStateOf(0L) }
    var hygieneGain by remember(runKey) { mutableLongStateOf(0L) }
    var happinessGain by remember(runKey) { mutableLongStateOf(0L) }
    val capsuleSpecies = remember(runKey) { mutableStateListOf<String>() }
    val cells = remember(runKey) { mutableStateListOf<Cell>() }
    var boss by remember(runKey) { mutableStateOf<BossFight?>(null) }
    var bossOrbTimer by remember(runKey) { mutableFloatStateOf(3.4f) }
    var bossShotTimer by remember(runKey) { mutableFloatStateOf(2.2f) }
    var dashMeter by remember(runKey) { mutableFloatStateOf(0f) }
    var dashTimer by remember(runKey) { mutableFloatStateOf(0f) }
    var nextDashMile by remember(runKey) { mutableFloatStateOf(DashRules.MILESTONE_METERS) }
    var tilt by remember(runKey) { mutableFloatStateOf(0f) }
    var slamPending by remember(runKey) { mutableStateOf(false) }
    var holdSeconds by remember(runKey) { mutableFloatStateOf(0f) }
    val haptics = LocalHapticFeedback.current

    fun dash() {
        if (finished || paused || dashTimer > 0f) return
        if (!DashRules.isFull(dashMeter)) {
            status = "BOOST METER ${dashMeter.toInt()}%"
            statusTimer = 1.2f
            return
        }
        if (playerY > 0.05f) {
            status = "LAND TO BOOST"
            statusTimer = 1.2f
            return
        }
        dashMeter = DashRules.spend(dashMeter)
        dashTimer = DashRules.dashDuration(holdSeconds)
        holdSeconds = 0f
        invincibleTimer = maxOf(invincibleTimer, dashTimer)
        magnetTimer = maxOf(magnetTimer, dashTimer + 0.6f)
        status = "BOOST!"
        statusTimer = 1.6f
        puff = 1f
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        SoundEngine.play(SoundEffect.ABILITY_CRYSTAL_SPEAR)
    }

    fun clearGate() {
        val cleared = GameCatalog.getLevel(stageLevelNumber)
        gatesCleared++
        val reward = cleared.rewardCoins.coerceAtLeast(50L)
        coins += reward
        score += reward * 15L
        health = (health + 15).coerceAtMost(MAX_HEALTH_3D)
        onGateCleared(cleared)
        SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
        status = "LV.${cleared.levelNumber} GATE! +${reward}c · +15 HP"
        statusTimer = 3f
        val nextLevel = if (stageLevelNumber >= GameCatalog.sanctuaryLevels.size) 1 else stageLevelNumber + 1
        stageLevelNumber = nextLevel
        onSelectLevel(nextLevel)
        nextGateMeters = distance + GameCatalog.getLevel(nextLevel).goalMeters
    }

    fun jump() {
        if (finished || paused) return
        val fight = boss
        if (fight != null && fight.weakPointOpen) {
            if (fight.dash()) {
                SoundEngine.play(SoundEffect.ABILITY_CRYSTAL_SPEAR)
                if (fight.defeated) {
                    coins += 150L
                    score += 1500L
                    dashMeter = DashRules.gain(dashMeter, DashRules.BOSS_GAIN)
                    health = (health + 20).coerceAtMost(MAX_HEALTH_3D)
                    status = "BOSS DEFEATED! +150c · +20 HP"
                    statusTimer = 3f
                    boss = null
                    nextSpawnZ = maxOf(nextSpawnZ, distance + 24f)
                    clearGate()
                } else {
                    status = "WEAK POINT HIT! ${fight.health}/${fight.maxHealth}"
                    statusTimer = 2.2f
                }
            }
            return
        }
        if (jumpsLeft <= 0) return
        val mult = StatEffects.jumpMultiplier(petStats)
        velY = 8.7f * mult
        jumpsLeft -= 1
        puff = 1f
        SoundEngine.play(SoundEffect.CARE_PLAY)
    }

    fun applyPower(power: Power3D) {
        when (power) {
            Power3D.MAGNET -> magnetTimer = power.seconds
            Power3D.SHIELD -> shieldReady = true
            Power3D.SPEED -> speedTimer = power.seconds
            Power3D.STAR -> invincibleTimer = power.seconds
        }
        status = "${power.label} ACTIVE"
        statusTimer = 2.4f
    }

    fun endRun() {
        if (finished) return
        finished = true
        paused = false
        SoundEngine.play(SoundEffect.UI_CANCEL)
        if (!banked) {
            banked = true
            onBankRun(
                distance.toLong(),
                score,
                coins,
                hungerGain,
                hygieneGain,
                happinessGain,
                capsuleSpecies.toList()
            )
        }
    }

    fun spawnCoinFormation(z: Float) {
        val lane = Random.nextInt(-1, 2)
        fun add(kind: CellKind, at: Float, height: Float) {
            cells.add(Cell(kind, lane, z + at, y = height))
        }
        when (Random.nextInt(0, 4)) {
            0 -> for (i in 0 until 5) {
                add(
                    if (i == 2 && Random.nextFloat() < 0.24f) CellKind.GEM else CellKind.COIN,
                    i * 1.6f,
                    if (Random.nextFloat() < 0.30f) 1.4f else 0.62f
                )
            }
            1 -> for (i in 0 until 7) { // Arch
                val t = i / 6f
                add(if (i == 3) CellKind.GEM else CellKind.COIN, i * 1.3f, 0.62f + sin(t * PI.toFloat()) * 1.3f)
            }
            2 -> for (i in 0 until 8) { // Circle
                val angle = i / 8f * 2f * PI.toFloat()
                add(if (i == 0) CellKind.GEM else CellKind.COIN, 1.0f + cos(angle) * 0.85f, 1.2f + sin(angle) * 0.65f)
            }
            else -> for (i in 0 until 5) { // Tunnel, two rails
                add(CellKind.COIN, i * 1.4f, 0.62f)
                add(CellKind.COIN, i * 1.4f, 1.28f)
            }
        }
    }

    fun spawnAhead() {
        while (nextCapsuleZ < distance + 78f) {
            cells.add(Cell(CellKind.CAPSULE, Random.nextInt(-1, 2), nextCapsuleZ, y = 1.5f))
            nextCapsuleZ += (160f - petStats.luck / 8f).coerceIn(110f, 160f)
        }
        while (boss == null && nextSpawnZ < distance + 78f) {
            val z = nextSpawnZ
            val roll = Random.nextFloat()
            when {
                roll < 0.15f -> {
                    val powers = CellKind.entries.filter { it.power != null }
                    cells.add(Cell(powers.random(), Random.nextInt(-1, 2), z, y = 1.15f))
                }
                roll < 0.27f -> {
                    val care = CellKind.entries.filter { it.care != null }
                    cells.add(Cell(care.random(), Random.nextInt(-1, 2), z, y = 0.62f))
                }
                roll < 0.12f -> {
                    val lane = Random.nextInt(-1, 2)
                    repeat(4) { i -> cells.add(Cell(CellKind.GAP, lane, z + i * 1.0f, y = 0f)) }
                }
                roll < 0.62f -> spawnCoinFormation(z)
                else -> {
                    val blocked = mutableSetOf<Int>()
                    val count = if (distance > 220f && Random.nextFloat() < 0.42f) 2 else 1
                    repeat(count) { blocked.add(Random.nextInt(-1, 2)) }
                    val obstacles = CellKind.entries.filter { it.obstacle != null }
                    blocked.forEach { lane ->
                        val kind = when {
                            Random.nextFloat() < 0.18f -> CellKind.BARRIER
                            Random.nextFloat() < 0.25f -> CellKind.CRATE
                            else -> obstacles.random()
                        }
                        val cell = Cell(kind, lane, z, y = 0.62f)
                        if (kind == CellKind.BARRIER) cell.moveSpeed = if (Random.nextBoolean()) 1.4f else -1.4f
                        cells.add(cell)
                    }
                }
            }
            nextSpawnZ = z + 12f + Random.nextFloat() * 6f
        }
    }

    fun step(dt: Float) {
        if (finished || paused) return

        terrainSlope = Terrain3D.slopeAt(distance)
        val downhill = (-terrainSlope).coerceIn(-0.32f, 0.32f) * 0.22f
        speed = (BASE_SPEED_3D + (distance / 240f).coerceAtMost(6.8f)) *
            (if (speedTimer > 0f) 1.45f else 1f) *
            (if (dashTimer > 0f) DashRules.SPEED_MULTIPLIER else 1f) *
            (1f + downhill) *
            StatEffects.speedMultiplier(petStats)
        distance += speed * dt

        // Follow the road's curve so steering is required, not just visuals.
        playerX += kotlin.math.sin(distance * 0.008f) * 0.05f * speed * dt

        playerX += playerVX * dt
        playerVX *= 0.86f
        if (playerX <= -2.2f || playerX >= 2.2f) playerVX = 0f
        playerX = RunnerMovement.clampX(playerX)

        // Moving barriers slide laterally across the road.
        for (cell in cells) {
            if (cell.moveSpeed != 0f) {
                cell.lateralOffset += cell.moveSpeed * dt
                if (cell.lateralOffset > 1.5f || cell.lateralOffset < -1.5f) cell.moveSpeed = -cell.moveSpeed
            }
        }

        val prevY = playerY
        var support = 0f
        var overGap = false
        for (cell in cells) {
            if (cell.kind == CellKind.GAP) {
                if (kotlin.math.abs(bentCellX(cell, distance) - playerX) < 0.85f) {
                    val z = cell.worldZ - distance
                    if (kotlin.math.abs(z) < 0.8f) overGap = true
                }
                continue
            }
            val obstacle = cell.kind.obstacle ?: continue
            if (kotlin.math.abs(bentCellX(cell, distance) - playerX) > 0.75f) continue
            val z = cell.worldZ - distance
            if (kotlin.math.abs(z) > 0.75f) continue
            val top = obstacle.height
            if (prevY >= top - 0.06f) support = maxOf(support, top)
        }
        if (overGap) support = -1000f
        velY -= GRAVITY_3D * dt
        playerY += velY * dt
        if (playerY < -4f && !finished) endRun()
        if (playerY <= support) {
            if (prevY - support > 0.22f) {
                puff = 1f
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            playerY = support
            velY = 0f
            jumpsLeft = 1
            if (slamPending) {
                slamPending = false
                puff = 1f
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                SoundEngine.play(SoundEffect.UI_CONFIRM)
            }
        }

        rollAngle = (rollAngle + speed * dt * 62f) % 360f
        bounceClock += dt
        if (invuln > 0f) invuln = (invuln - dt).coerceAtLeast(0f)
        if (flash > 0f) flash = (flash - dt).coerceAtLeast(0f)
        if (puff > 0f) puff = (puff - dt * 2.4f).coerceAtLeast(0f)
        if (magnetTimer > 0f) magnetTimer = (magnetTimer - dt).coerceAtLeast(0f)
        if (speedTimer > 0f) speedTimer = (speedTimer - dt).coerceAtLeast(0f)
        if (invincibleTimer > 0f) invincibleTimer = (invincibleTimer - dt).coerceAtLeast(0f)
        if (statusTimer > 0f) statusTimer = (statusTimer - dt).coerceAtLeast(0f)
        if (dashTimer > 0f) dashTimer = (dashTimer - dt).coerceAtLeast(0f)
        tilt -= tilt * (dt * 9f).coerceAtMost(1f)
        if (abs(tilt) < 0.05f) tilt = 0f
        while (distance >= nextDashMile) {
            nextDashMile += DashRules.MILESTONE_METERS
            dashMeter = DashRules.gain(dashMeter, DashRules.MILESTONE_GAIN)
        }

        score = distance.toLong() * 4L + coins * 15L
        spawnAhead()

        // Every third gate is a boss encounter; the gate only clears once the boss is beaten.
        if (distance >= nextGateMeters && boss == null) {
            val gateNumber = gatesCleared + 1
            if (BossRules.shouldSpawn(gateNumber)) {
                val fight = BossFight(BossRules.bossFor(gateNumber), nextGateMeters)
                boss = fight
                bossOrbTimer = 0f
                bossShotTimer = 2.4f
                status = "BOSS · ${fight.kind.title.uppercase()} — COLLECT ${BossRules.ORBS_TO_CHARGE} ORBS"
                statusTimer = 3.6f
                SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
            } else {
                clearGate()
            }
        }

        boss?.let { fight ->
            fight.tick(dt)
            if (!fight.weakPointOpen) {
                bossOrbTimer -= dt
                if (bossOrbTimer <= 0f && cells.none { it.kind == CellKind.BOSS_ORB && !it.resolved }) {
                    repeat(3) { index ->
                        cells.add(Cell(CellKind.BOSS_ORB, Random.nextInt(-1, 2), distance + 12f + index * 6f))
                    }
                    bossOrbTimer = 3.4f
                }
            }
            bossShotTimer -= dt
            if (bossShotTimer <= 0f) {
                cells.add(Cell(CellKind.BOSS_SHOT, Random.nextInt(-1, 2), distance + 14f, y = 0.9f))
                bossShotTimer = 1.8f
            }
        }

        for (i in cells.indices.reversed()) {
            val cell = cells[i]
            val z = cell.worldZ - distance
            val power = cell.kind.power
            val obstacle = cell.kind.obstacle
            when {
                cell.kind == CellKind.BOSS_ORB -> {
                    if (kotlin.math.abs(bentCellX(cell, distance) - playerX) < 0.8f && abs(z) < 1.0f && playerY < 1.6f) {
                        cell.resolved = true
                        val fight = boss
                        if (fight != null && fight.collectOrb()) {
                            score += 80L
                            status = if (fight.weakPointOpen) "WEAK POINT OPEN — SWIPE UP!" else "ORB ${fight.orbs}/${BossRules.ORBS_TO_CHARGE}"
                            statusTimer = 1.8f
                            SoundEngine.play(SoundEffect.ABILITY_CRYSTAL_SPEAR)
                        }
                    }
                }
                cell.kind == CellKind.BOSS_SHOT -> {
                    // Grounded Puffles take the hit; a jump clears the shot.
                    if (kotlin.math.abs(bentCellX(cell, distance) - playerX) < 0.8f && abs(z) < 1.0f && playerY < 0.9f && invuln <= 0f) {
                        cell.resolved = true
                        if (invincibleTimer > 0f) {
                            puff = 1f
                        } else if (shieldReady) {
                            shieldReady = false
                            invuln = 0.9f
                            SoundEngine.play(SoundEffect.ABILITY_CRYSTAL_SPEAR)
                        } else {
                            health = (health - 14).coerceAtLeast(0)
                            invuln = 0.8f
                            flash = 0.7f
                            SoundEngine.play(SoundEffect.UI_CANCEL)
                            if (health <= 0) endRun()
                        }
                    }
                }
                power != null -> {
                    if (kotlin.math.abs(bentCellX(cell, distance) - playerX) < 0.8f && abs(z) < 1.0f && playerY < 1.5f) {
                        cell.resolved = true
                        applyPower(power)
                        SoundEngine.play(SoundEffect.UI_CONFIRM)
                    }
                }
                cell.kind.isCapsule -> {
                    if (kotlin.math.abs(bentCellX(cell, distance) - playerX) < 0.85f && abs(z) < 1.1f && playerY + 0.6f > cell.y - 0.9f) {
                        cell.resolved = true
                        val reward = pickCapsuleReward()
                        capsuleSpecies.add(reward)
                        score += 300L
                        status = "MYSTERY CAPSULE! ${GameCatalog.getSpecies(reward).name}"
                        statusTimer = 2.6f
                        SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                    }
                }
                cell.kind.care != null -> {
                    if (kotlin.math.abs(bentCellX(cell, distance) - playerX) < 0.85f && abs(z) < 1.0f && abs((playerY + 0.35f) - cell.y) < 1.1f) {
                        val care = cell.kind.care
                        cell.resolved = true
                        hungerGain += care.hunger
                        hygieneGain += care.hygiene
                        happinessGain += care.happiness
                        score += 60L
                        status = "+${care.label} FOR THE PUFFLE"
                        statusTimer = 1.8f
                        SoundEngine.play(
                            when (care) {
                                Care3D.BERRY -> SoundEffect.CARE_FEED
                                Care3D.BUBBLE -> SoundEffect.CARE_BATH
                                Care3D.STAR -> SoundEffect.CARE_PLAY
                            }
                        )
                    }
                }
                obstacle == null -> {
                    val magnetHit = magnetTimer > 0f && z in 0f..14f
                    val laneHit = kotlin.math.abs(bentCellX(cell, distance) - playerX) < 0.85f || magnetHit
                    val heightHit = abs((playerY + 0.35f) - cell.y) < 1.1f || magnetHit
                    if (laneHit && heightHit && abs(z) < 1.15f) {
                        cell.resolved = true
                        val gain = if (cell.kind == CellKind.GEM) 5L else 1L
                        coins += gain
                        score += gain * 15L
                        dashMeter = DashRules.gain(dashMeter, DashRules.COIN_GAIN)
                        SoundEngine.play(SoundEffect.COIN_PICKUP)
                    }
                }
                !cell.resolved &&
                    kotlin.math.abs(bentCellX(cell, distance) - playerX) < 0.85f &&
                    abs(z) < 0.95f &&
                    playerY < obstacle.height - 0.06f -> {
                    cell.resolved = true
                    if (dashTimer > 0f) {
                        coins += 2L
                        score += 80L
                        puff = 1f
                    } else if (invincibleTimer > 0f) {
                        puff = 1f
                    } else if (shieldReady) {
                        shieldReady = false
                        invuln = 0.9f
                        SoundEngine.play(SoundEffect.ABILITY_CRYSTAL_SPEAR)
                        status = "SHIELD BLOCKED"
                        statusTimer = 1.6f
                    } else if (obstacle.damage <= 0) {
                        puff = 1f
                        status = "CRATE HOP"
                        statusTimer = 1.2f
                        SoundEngine.play(SoundEffect.UI_CLICK)
                    } else {
                        health = (health - obstacle.damage).coerceAtLeast(0)
                        invuln = 0.95f
                        flash = 0.8f
                        SoundEngine.play(SoundEffect.UI_CANCEL)
                        status = "-${obstacle.damage} HP"
                        statusTimer = 1.6f
                        if (health <= 0) endRun()
                    }
                }
            }
        }

        cells.removeAll { cell ->
            cell.worldZ - distance < -4f || (cell.kind.isPickup && cell.resolved)
        }
    }

    LaunchedEffect(runKey) {
        var lastNanos = 0L
        while (!finished) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                } else {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    lastNanos = nanos
                    if (!paused) step(dt)
                }
            }
        }
    }

    BackHandler {
        if (finished || paused) onExit() else paused = true
    }

    val earnedCoins = RunRewards.coinsEarned(coins, distance.toLong())
    val best = maxOf(bestDistanceMeters, distance.toLong())

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(skyBottom)
            .pointerInput(runKey, finished, paused) {
                if (finished || paused) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var dx = 0f
                        var dy = 0f
                        var previous = down.position
                        var pressed = true
                        var dragged = false
                        while (pressed) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                pressed = false
                            } else {
                                val delta = change.position - previous
                                previous = change.position
                                dx += delta.x
                                dy += delta.y
                                if (abs(dx) > 16f && abs(dx) > abs(dy) * 1.15f) {
                                    dragged = true
                                    val worldDelta = delta.x * 0.013f
                                    playerX = RunnerMovement.clampX(playerX + worldDelta)
                                    playerVX = (worldDelta * 48f).coerceIn(-9f, 9f)
                                    tilt = (worldDelta * -1.4f).coerceIn(-7f, 7f)
                                }
                            }
                        }
                        if (dragged) {
                            if (abs(dx) > 40f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                puff = 0.6f
                            }
                        } else if (dy < -46f) {
                            jump()
                        }
                    }
                }
            }
            .testTag("rollo3d_track")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    rotationZ = tilt * 0.25f,
                    scaleX = 1.03f,
                    scaleY = 1.03f
                )
        ) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    0f to skyTop,
                    0.55f to skyBottom,
                    1f to hillBottom
                ),
                size = size
            )

            // Sun and haze
            drawCircle(Color(0xFFFFF6C2).copy(alpha = 0.20f), h * 0.11f, Offset(w * 0.76f, h * 0.15f))
            drawCircle(Color(0xFFFFF6C2).copy(alpha = 0.85f), h * 0.055f, Offset(w * 0.76f, h * 0.15f))

            // Distant rolling hills with parallax
            fun drawHills(baseY: Float, amplitude: Float, color: Color, scroll: Float) {
                val path = Path()
                path.moveTo(0f, h)
                path.lineTo(0f, baseY)
                val stepPx = w / 14f
                val phase = (distance * scroll) / 80f
                var x = 0f
                while (x <= w + stepPx) {
                    val y = baseY - sin((x / w) * 9.4f + phase) * amplitude
                    path.lineTo(x, y)
                    x += stepPx
                }
                path.lineTo(w, h)
                path.close()
                drawPath(path, color)
            }
            drawHills(h * 0.34f, h * 0.030f, hillTop.copy(alpha = 0.55f), 0.35f)
            drawHills(h * 0.375f, h * 0.024f, hillBottom.copy(alpha = 0.85f), 0.7f)

            val groundHere = Terrain3D.height(distance)
            val camera = Camera3D(
                position = Vec3(
                    playerX * 0.32f,
                    Terrain3D.height(distance - 4.2f) + 1.8f + playerY * 0.18f,
                    -4.2f
                ),
                pitch = (0.17f - terrainSlope * 0.45f).coerceIn(0.05f, 0.32f),
                fovY = (62f * PI / 180f).toFloat()
            )

            // The road slowly snakes left and right instead of running perfectly straight.
            fun bend(z: Float): Float = sin((distance + z) * 0.008f) * z * 0.05f
            fun shift(point: Vec3): Vec3 = Vec3(point.x + bend(point.z), point.y, point.z)
            fun project(x: Float, y: Float, z: Float) =
                Projection3D.project(Vec3(x + bend(z), y, z), camera, w, h)

            val faces = ArrayList<Face>(180)
            val objectFaces = ArrayList<Face>(72)
            fun quad(a: Vec3, b: Vec3, c: Vec3, d: Vec3, color: Color, into: MutableList<Face> = faces) {
                val pa = Projection3D.project(shift(a), camera, w, h) ?: return
                val pb = Projection3D.project(shift(b), camera, w, h) ?: return
                val pc = Projection3D.project(shift(c), camera, w, h) ?: return
                val pd = Projection3D.project(shift(d), camera, w, h) ?: return
                into.add(
                    Face(
                        points = listOf(
                            Offset(pa.x, pa.y),
                            Offset(pb.x, pb.y),
                            Offset(pc.x, pc.y),
                            Offset(pd.x, pd.y)
                        ),
                        color = color,
                        depth = (pa.depth + pb.depth + pc.depth + pd.depth) / 4f
                    )
                )
            }
            fun tri(a: Vec3, b: Vec3, c: Vec3, color: Color, into: MutableList<Face> = faces) {
                val pa = Projection3D.project(shift(a), camera, w, h) ?: return
                val pb = Projection3D.project(shift(b), camera, w, h) ?: return
                val pc = Projection3D.project(shift(c), camera, w, h) ?: return
                into.add(
                    Face(
                        points = listOf(Offset(pa.x, pa.y), Offset(pb.x, pb.y), Offset(pc.x, pc.y)),
                        color = color,
                        depth = (pa.depth + pb.depth + pc.depth) / 3f
                    )
                )
            }

            fun addBox(
                cx: Float,
                z: Float,
                width: Float,
                height: Float,
                depth: Float,
                top: Color,
                side: Color,
                front: Color,
                baseY: Float = 0f,
                into: MutableList<Face> = faces
            ) {
                val x0 = cx - width / 2f
                val x1 = cx + width / 2f
                val z0 = z - depth / 2f
                val z1 = z + depth / 2f
                val y0 = baseY
                val y1 = baseY + height
                quad(Vec3(x0, y0, z0), Vec3(x1, y0, z0), Vec3(x1, y1, z0), Vec3(x0, y1, z0), front, into)
                quad(Vec3(x0, y1, z0), Vec3(x1, y1, z0), Vec3(x1, y1, z1), Vec3(x0, y1, z1), top, into)
                quad(Vec3(x1, y0, z0), Vec3(x1, y0, z1), Vec3(x1, y1, z1), Vec3(x1, y1, z0), side, into)
                quad(Vec3(x0, y0, z0), Vec3(x0, y0, z1), Vec3(x0, y1, z1), Vec3(x0, y1, z0), side, into)
            }

            // Road, lanes and grass verge
            val segment = 3.0f
            val grassLight = groundLight
            val grassDark = groundDark
            for (i in 0 until 34) {
                val near = -2.4f + i * segment
                val far = near + segment
                val parity = (((distance / segment).toInt() + i) % 2) == 0
                val pathColor = if (parity) pathLight else pathDark
                val nearY = Terrain3D.height(distance + near)
                val farY = Terrain3D.height(distance + far)
                quad(
                    Vec3(-ROAD_HALF_WIDTH, nearY, near),
                    Vec3(ROAD_HALF_WIDTH, nearY, near),
                    Vec3(ROAD_HALF_WIDTH, farY, far),
                    Vec3(-ROAD_HALF_WIDTH, farY, far),
                    pathColor
                )
                quad(
                    Vec3(-18f, nearY, near),
                    Vec3(-ROAD_HALF_WIDTH, nearY, near),
                    Vec3(-ROAD_HALF_WIDTH, farY, far),
                    Vec3(-18f, farY, far),
                    if (parity) grassDark else grassLight
                )
                quad(
                    Vec3(ROAD_HALF_WIDTH, nearY, near),
                    Vec3(18f, nearY, near),
                    Vec3(18f, farY, far),
                    Vec3(ROAD_HALF_WIDTH, farY, far),
                    if (parity) grassDark else grassLight
                )
                if (i % 2 == 0) {
                    for (laneLine in listOf(-RunnerLanes.SPACING / 2f, RunnerLanes.SPACING / 2f)) {
                        val dashNearY = Terrain3D.height(distance + near) + 0.01f
                        val dashFarY = Terrain3D.height(distance + near + 1.2f) + 0.01f
                        quad(
                            Vec3(laneLine - 0.035f, dashNearY, near),
                            Vec3(laneLine + 0.035f, dashNearY, near),
                            Vec3(laneLine + 0.035f, dashFarY, near + 1.2f),
                            Vec3(laneLine - 0.035f, dashFarY, near + 1.2f),
                            Color(0xFFFFF7DD).copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Obstacles built from 3D boxes and pyramids
            val near = cells.filter {
                it.kind.obstacle != null && it.kind != CellKind.BOULDER
            }
            near.forEach { cell ->
                val z = cell.worldZ - distance
                if (z < -0.8f || z > 70f) return@forEach
                val cx = cellX(cell)
                val baseY = Terrain3D.height(cell.worldZ)
                when (cell.kind) {
                    CellKind.ROCK -> addBox(cx, z, 0.75f, 0.55f, 0.7f, Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFF7C8A9C), baseY, objectFaces)
                    CellKind.LOG -> addBox(cx, z, 1.55f, 0.52f, 0.55f, Color(0xFFC08552), Color(0xFF8B5E3C), Color(0xFF9C6B45), baseY, objectFaces)
                    CellKind.CRATE -> addBox(cx, z, 0.95f, 1.15f, 0.95f, Color(0xFFFDE047), Color(0xFFCA8A04), Color(0xFFEAB308), baseY, objectFaces)
                    CellKind.BARRIER -> addBox(cx, z, 0.9f, 0.85f, 0.9f, Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFFDC2626), baseY, objectFaces)
                    CellKind.SPIKE -> {
                        val apex = Vec3(cx, baseY + 0.82f, z)
                        val left = Vec3(cx - 0.35f, baseY, z - 0.35f)
                        val right = Vec3(cx + 0.35f, baseY, z - 0.35f)
                        val backRight = Vec3(cx + 0.35f, baseY, z + 0.35f)
                        val backLeft = Vec3(cx - 0.35f, baseY, z + 0.35f)
                        tri(left, right, apex, CoralPop, objectFaces)
                        tri(right, backRight, apex, Color(0xFFB3455A), objectFaces)
                        tri(backLeft, left, apex, Color(0xFFB3455A), objectFaces)
                    }
                    else -> Unit
                }
            }

            fun paint(facesToDraw: List<Face>) {
                facesToDraw.forEach { face ->
                    val path = Path()
                    path.moveTo(face.points[0].x, face.points[0].y)
                    for (index in 1 until face.points.size) {
                        path.lineTo(face.points[index].x, face.points[index].y)
                    }
                    path.close()
                    drawPath(path, face.color)
                }
            }

            // Bounce gate arch across the road
            val gateZ = nextGateMeters - distance
            if (gateZ in 4f..70f) {
                val gateGround = Terrain3D.height(nextGateMeters)
                val gateTop = Color(0xFFFDE047)
                val gateSide = Color(0xFFCA8A04)
                val gateFront = Color(0xFFEAB308)
                addBox(-1.9f, gateZ, 0.16f, 2.7f, 0.16f, gateTop, gateSide, gateFront, gateGround, objectFaces)
                addBox(1.9f, gateZ, 0.16f, 2.7f, 0.16f, gateTop, gateSide, gateFront, gateGround, objectFaces)
                addBox(0f, gateZ, 3.96f, 0.16f, 0.16f, gateTop, gateSide, gateFront, gateGround + 2.54f, objectFaces)
            }

            faces.sortByDescending { it.depth }
            paint(faces)
            objectFaces.sortByDescending { it.depth }
            paint(objectFaces)

            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    1f to hillBottom.copy(alpha = 0.92f),
                    startY = h * 0.30f,
                    endY = h * 0.40f
                ),
                topLeft = Offset(0f, h * 0.30f),
                size = Size(w, h * 0.12f)
            )

            // Roadside trees
            val treeSpacing = 7f
            val firstTree = (distance / treeSpacing).toInt()
            for (i in 0 until 11) {
                val index = firstTree + i
                val z = index * treeSpacing - distance
                if (z < 0.5f || z > 62f) continue
                val side = if (index % 2 == 0) -1f else 1f
                val offset = ((index * 37) % 100) / 100f
                val x = side * (2.9f + offset * 2.4f)
                val treeBaseY = Terrain3D.height(distance + z)
                val base = project(x, treeBaseY, z) ?: continue
                val top = project(x, treeBaseY + 3.1f, z) ?: continue
                val heightPx = base.y - top.y
                if (heightPx < 3f) continue
                val trunkWidth = (base.scale * 0.18f).coerceAtLeast(1f)
                drawRect(
                    color = trunkColor,
                    topLeft = Offset(base.x - trunkWidth / 2f, base.y - heightPx * 0.45f),
                    size = Size(trunkWidth, heightPx * 0.45f)
                )
                val canopy = (base.scale * 0.9f).coerceAtLeast(2f)
                drawCircle(foliageMid, canopy, Offset(base.x, base.y - heightPx * 0.58f))
                drawCircle(foliageToast, canopy * 0.78f, Offset(base.x - canopy * 0.25f, base.y - heightPx * 0.72f))
                drawCircle(foliageLight, canopy * 0.52f, Offset(base.x + canopy * 0.3f, base.y - heightPx * 0.84f))
            }

            // Flowers on the verge
            for (i in 0 until 16) {
                val index = (distance / 5f).toInt() + i
                val z = index * 5f - distance + ((index * 13) % 5) * 0.4f
                if (z < -2f || z > 40f) continue
                val side = if (index % 3 == 0) -1f else 1f
                val x = side * (2.0f + ((index * 29) % 100) / 100f * 1.3f)
                val p = project(x, Terrain3D.height(distance + z) + 0.05f, z) ?: continue
                val r = (p.scale * 0.06f).coerceIn(1f, 7f)
                drawCircle(if (index % 2 == 0) bloomColor else foliageLight, r, Offset(p.x, p.y))
            }

            // Coins, gems, power-ups and boulders, far to near
            val drawable = cells.filter {
                it.kind.obstacle == null || it.kind == CellKind.BOULDER
            }
                .sortedByDescending { it.worldZ }
            drawable.forEach { cell ->
                val z = cell.worldZ - distance
                if (z < -0.8f || z > 70f) return@forEach
                val x = cellX(cell)
                val p = project(x, Terrain3D.height(cell.worldZ) + cell.y, z) ?: return@forEach
                when (cell.kind) {
                    CellKind.GAP -> {
                        val r = (p.scale * 1.2f).coerceAtLeast(4f)
                        drawCircle(Color(0xFF0F172A), r, Offset(p.x, p.y))
                        drawCircle(Color(0xFF334155), r * 0.6f, Offset(p.x, p.y))
                    }
                    CellKind.COIN -> {
                        val spin = ((distance * 130f) + cell.worldZ * 40f) * (PI.toFloat() / 180f)
                        val halfW = (p.scale * 0.28f * abs(cos(spin))).coerceAtLeast(p.scale * 0.05f)
                        val halfH = p.scale * 0.28f
                        drawCircle(GoldCoin.copy(alpha = 0.22f), halfH * 1.8f, Offset(p.x, p.y))
                        drawOval(GoldCoin, Offset(p.x - halfW, p.y - halfH), Size(halfW * 2f, halfH * 2f))
                        drawOval(
                            Color(0xFFFDE68A),
                            Offset(p.x - halfW * 0.45f, p.y - halfH * 0.45f),
                            Size(halfW * 0.9f, halfH * 0.9f)
                        )
                    }
                    CellKind.GEM -> {
                        val r = (p.scale * 0.3f).coerceAtLeast(2f)
                        val diamond = Path().apply {
                            moveTo(p.x, p.y - r)
                            lineTo(p.x + r * 0.8f, p.y)
                            lineTo(p.x, p.y + r)
                            lineTo(p.x - r * 0.8f, p.y)
                            close()
                        }
                        drawPath(diamond, CyanPulse)
                        drawPath(diamond, Color.White.copy(alpha = 0.6f), style = Stroke(width = 2f))
                    }
                    CellKind.CAPSULE -> {
                        val r = (p.scale * 0.34f).coerceAtLeast(3f)
                        drawCircle(VioletPrism.copy(alpha = 0.25f), r * 1.9f, Offset(p.x, p.y))
                        drawOval(
                            VioletPrism,
                            Offset(p.x - r * 0.7f, p.y - r),
                            Size(r * 1.4f, r * 2f)
                        )
                        drawOval(
                            Color.White.copy(alpha = 0.85f),
                            Offset(p.x - r * 0.7f, p.y - r * 0.25f),
                            Size(r * 1.4f, r * 0.5f)
                        )
                        drawCircle(Color(0xFFFDE047), r * 0.22f, Offset(p.x, p.y - r * 0.55f))
                    }
                    CellKind.CARE_BERRY -> {
                        val r = (p.scale * 0.22f).coerceAtLeast(2f)
                        drawCircle(Care3D.BERRY.color, r, Offset(p.x, p.y))
                        drawCircle(Color.White.copy(alpha = 0.5f), r * 0.3f, Offset(p.x - r * 0.3f, p.y - r * 0.3f))
                        drawLine(
                            Color(0xFF4ADE80),
                            Offset(p.x, p.y - r),
                            Offset(p.x + r * 0.5f, p.y - r * 1.6f),
                            strokeWidth = 3f
                        )
                    }
                    CellKind.CARE_BUBBLE -> {
                        val r = (p.scale * 0.26f).coerceAtLeast(2f)
                        drawCircle(Care3D.BUBBLE.color.copy(alpha = 0.25f), r, Offset(p.x, p.y))
                        drawCircle(Care3D.BUBBLE.color, r, Offset(p.x, p.y), style = Stroke(3f))
                        drawCircle(Color.White.copy(alpha = 0.7f), r * 0.18f, Offset(p.x - r * 0.35f, p.y - r * 0.35f))
                    }
                    CellKind.CARE_STAR -> {
                        val r = (p.scale * 0.28f).coerceAtLeast(2f)
                        val star = Path()
                        for (i in 0 until 10) {
                            val angle = (-90f + i * 36f) * PI.toFloat() / 180f
                            val radius = if (i % 2 == 0) r else r * 0.45f
                            val sx = p.x + cos(angle) * radius
                            val sy = p.y + sin(angle) * radius
                            if (i == 0) star.moveTo(sx, sy) else star.lineTo(sx, sy)
                        }
                        star.close()
                        drawPath(star, Care3D.STAR.color)
                        drawPath(star, Color.White.copy(alpha = 0.5f), style = Stroke(2f))
                    }
                    CellKind.BOULDER -> {
                        val r = (p.scale * 0.55f).coerceAtLeast(4f)
                        drawOval(
                            Color.Black.copy(alpha = 0.22f),
                            Offset(p.x - r * 0.9f, p.y - r * 0.2f),
                            Size(r * 1.8f, r * 0.4f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF94A3B8), Color(0xFF475569)),
                                center = Offset(p.x - r * 0.3f, p.y - r * 0.35f),
                                radius = r * 1.3f
                            ),
                            radius = r,
                            center = Offset(p.x, p.y)
                        )
                        drawCircle(
                            color = Color(0xFF1E293B).copy(alpha = 0.6f),
                            radius = r * 0.5f,
                            center = Offset(p.x + r * 0.25f, p.y + r * 0.1f),
                            style = Stroke(width = 2.5f)
                        )
                    }
                    CellKind.BOSS_ORB -> {
                        val r = (p.scale * 0.3f).coerceAtLeast(3f)
                        drawCircle(Color(0xFF22D3EE).copy(alpha = 0.3f), r * 2f, Offset(p.x, p.y))
                        drawCircle(Color(0xFF67E8F9), r, Offset(p.x, p.y))
                        drawCircle(Color.White.copy(alpha = 0.75f), r * 0.3f, Offset(p.x - r * 0.3f, p.y - r * 0.3f))
                    }
                    CellKind.BOSS_SHOT -> {
                        val r = (p.scale * 0.34f).coerceAtLeast(4f)
                        drawCircle(Color(0xFFDC2626).copy(alpha = 0.35f), r * 1.7f, Offset(p.x, p.y))
                        drawCircle(Color(0xFFEF4444), r, Offset(p.x, p.y))
                        drawCircle(Color(0xFFFCA5A5), r * 0.35f, Offset(p.x - r * 0.25f, p.y - r * 0.25f))
                    }
    
                    else -> {
                        val power = cell.kind.power ?: return@forEach
                        val r = (p.scale * 0.34f).coerceAtLeast(3f)
                        drawCircle(power.color.copy(alpha = 0.22f), r * 1.9f, Offset(p.x, p.y))
                        val diamond = Path().apply {
                            moveTo(p.x, p.y - r * 1.25f)
                            lineTo(p.x + r, p.y)
                            lineTo(p.x, p.y + r * 1.25f)
                            lineTo(p.x - r, p.y)
                            close()
                        }
                        drawPath(diamond, power.color)
                        drawPath(diamond, Color.White.copy(alpha = 0.7f), style = Stroke(width = 2f))
                    }
                }
            }

            // Boss body ahead of the runner
            boss?.let { fight ->
                val bossX = sin(distance * 0.28f) * RunnerLanes.SPACING
                val bossZ = 13f
                val bossY = Terrain3D.height(distance + bossZ) + 1.55f
                val bp = project(bossX, bossY, bossZ)
                if (bp != null) {
                    val r = (bp.scale * 1.2f).coerceAtLeast(16f)
                    drawCircle(Color(fight.kind.bodyArgb).copy(alpha = 0.22f), r * 1.55f, Offset(bp.x, bp.y))
                    drawCircle(Color(fight.kind.bodyArgb), r, Offset(bp.x, bp.y))
                    drawCircle(Color(fight.kind.accentArgb), r * 0.72f, Offset(bp.x, bp.y + r * 0.16f))
                    drawCircle(Color.White, r * 0.25f, Offset(bp.x - r * 0.36f, bp.y - r * 0.2f))
                    drawCircle(Color.White, r * 0.25f, Offset(bp.x + r * 0.36f, bp.y - r * 0.2f))
                    drawCircle(Color(0xFF0F172A), r * 0.12f, Offset(bp.x - r * 0.36f, bp.y - r * 0.18f))
                    drawCircle(Color(0xFF0F172A), r * 0.12f, Offset(bp.x + r * 0.36f, bp.y - r * 0.18f))
                    if (fight.weakPointOpen) {
                        drawCircle(Color.White.copy(alpha = 0.4f), r * 1.3f, Offset(bp.x, bp.y), style = Stroke(5f))
                    }
                }
            }

            // Jump puff ring at the Puffle's feet
            if (puff > 0f) {
                val foot = project(playerX, groundHere, 0f)
                if (foot != null) {
                    drawOval(
                        Color.White.copy(alpha = puff * 0.35f),
                        topLeft = Offset(foot.x - foot.scale * 0.45f * (1.4f - puff), foot.y - foot.scale * 0.1f),
                        size = Size(
                            foot.scale * 0.9f * (1.4f - puff),
                            foot.scale * 0.22f * (1.4f - puff)
                        ),
                        style = Stroke(width = 3f)
                    )
                }
            }

            // The Puffle itself
            val bounce = if (playerY <= 0.01f) abs(sin(bounceClock * 7f)) * 0.05f else 0f
            val center = project(playerX, groundHere + playerY + 0.38f + bounce, 0f)
            if (center != null) {
                val r = (center.scale * 0.38f).coerceAtLeast(10f)
                val squash = 1f
                val c = Offset(center.x, center.y)

                val ground = project(playerX, groundHere, 0f)
                if (ground != null) {
                    drawOval(
                        Color.Black.copy(alpha = 0.26f),
                        Offset(ground.x - r * 0.95f, ground.y - r * 0.2f),
                        Size(r * 1.9f, r * 0.42f)
                    )
                }

                if (dashTimer > 0f) {
                    drawCircle(Color(0xFFFDE047).copy(alpha = 0.32f), r * 1.7f, Offset(c.x - r * 0.2f, c.y))
                    drawCircle(Color(0xFF67E8F9).copy(alpha = 0.26f), r * 1.25f, Offset(c.x - r * 1.05f, c.y + r * 0.2f))
                    drawCircle(Color.White.copy(alpha = 0.20f), r * 0.9f, Offset(c.x - r * 1.8f, c.y + r * 0.32f))
                }
                if (speedTimer > 0f || invincibleTimer > 0f) {
                    drawCircle(Color(0xFFFDE047).copy(alpha = 0.20f), r * 1.5f, Offset(c.x - r * 0.35f, c.y))
                    drawCircle(Color.White.copy(alpha = 0.18f), r * 1.2f, Offset(c.x - r * 0.6f, c.y + r * 0.1f))
                }

                for (fluff in 0 until 8) {
                    val angle = (fluff / 8f) * 2f * PI.toFloat()
                    drawCircle(
                        petPrimary.copy(alpha = 0.55f),
                        r * 0.30f,
                        Offset(c.x + cos(angle) * r * 0.86f, c.y + sin(angle) * r * 0.78f * squash)
                    )
                }
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(petSecondary, petPrimary, petDark),
                        center = Offset(c.x - r * 0.32f, c.y - r * 0.36f),
                        radius = r * 1.35f
                    ),
                    topLeft = Offset(c.x - r, c.y - r * squash),
                    size = Size(r * 2f, r * 2f * squash)
                )
                drawCircle(petSecondary.copy(alpha = 0.55f), r * 0.55f, Offset(c.x - r * 0.05f, c.y + r * 0.36f))
                drawOval(
                    color = Color(0xFF4ADE80),
                    topLeft = Offset(c.x - r * 0.10f, c.y - r * 1.02f),
                    size = Size(r * 0.20f, r * 0.34f)
                )
                drawCircle(accent, r * 0.10f, Offset(c.x + r * 0.05f, c.y - r * 1.06f))

                val eyeRoll = rollAngle * (PI.toFloat() / 180f)
                val eyeDx = r * 0.36f
                val eyeDy = -r * 0.16f * squash
                val eyeR = r * 0.30f
                for (side in listOf(-1f, 1f)) {
                    val ex = c.x + side * eyeDx
                    drawCircle(Color.White, eyeR, Offset(ex, c.y + eyeDy))
                    drawCircle(
                        Color(0xFF0F172A),
                        eyeR * 0.55f,
                        Offset(ex + cos(eyeRoll) * eyeR * 0.22f, c.y + eyeDy + sin(eyeRoll) * eyeR * 0.22f)
                    )
                    drawCircle(Color.White, eyeR * 0.18f, Offset(ex - eyeR * 0.16f, c.y + eyeDy - eyeR * 0.22f))
                    drawCircle(Color.White, eyeR * 0.09f, Offset(ex + eyeR * 0.28f, c.y + eyeDy + eyeR * 0.20f))
                }
                drawCircle(Color(0xFFFF9BB0).copy(alpha = 0.45f), r * 0.16f, Offset(c.x - r * 0.64f, c.y + r * 0.22f))
                drawCircle(Color(0xFFFF9BB0).copy(alpha = 0.45f), r * 0.16f, Offset(c.x + r * 0.64f, c.y + r * 0.22f))

                if (invincibleTimer > 0f || invuln > 0f) {
                    drawCircle(
                        color = if (invincibleTimer > 0f) Color(0xFFFDE047) else Color.White,
                        radius = r * 1.22f,
                        center = c,
                        style = Stroke(width = 4f)
                    )
                }
            }

            if (flash > 0f) {
                drawRect(Color(0xFFFF3B30).copy(alpha = flash * 0.32f))
            }


        }

        // HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: health and coins
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.widthIn(max = 150.dp).testTag("rollo3d_health"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = CoralPop, modifier = Modifier.size(14.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(health.toFloat() / MAX_HEALTH_3D.toFloat())
                                    .background(
                                        when {
                                            health > 60 -> MintGlow
                                            health > 30 -> GoldCoin
                                            else -> CoralPop
                                        }
                                    )
                            )
                        }
                        Text(
                            text = "$health",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.32f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Toll, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$coins",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Centre: distance
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${distance.toInt()}m",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "${score} pts · Gate ${(nextGateMeters - distance).toInt().coerceAtLeast(0)}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1
                    )
                }

                // Right: pause
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = {
                            paused = !paused
                            SoundEngine.play(SoundEffect.UI_CLICK)
                        },
                        modifier = Modifier.size(38.dp).testTag("rollo3d_pause")
                    ) {
                        Icon(
                            imageVector = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = if (paused) "Resume" else "Pause",
                            tint = Color.White
                        )
                    }
                }
            }

            boss?.let { fight ->
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "BOSS · ${fight.kind.title}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFDE047)
                    )
                    Text(
                        text = "${fight.health}/${fight.maxHealth}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fight.health.toFloat() / fight.maxHealth.toFloat())
                            .background(CoralPop)
                    )
                }
                Text(
                    text = if (fight.weakPointOpen) {
                        "WEAK POINT OPEN — SWIPE UP TO DASH"
                    } else {
                        "COLLECT ENERGY ORBS ${fight.orbs}/${BossRules.ORBS_TO_CHARGE}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (fight.weakPointOpen) Color(0xFFFDE047) else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 3.dp)
                )
            }

            if (magnetTimer > 0f || speedTimer > 0f || invincibleTimer > 0f || shieldReady) {
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (magnetTimer > 0f) hudChip("MAGNET ${magnetTimer.toInt()}s", CyanPulse)
                    if (speedTimer > 0f) hudChip("SPEED ${speedTimer.toInt()}s", Color(0xFFF472B6))
                    if (invincibleTimer > 0f) hudChip("STAR ${invincibleTimer.toInt()}s", GoldCoin)
                    if (shieldReady) hudChip("SHIELD", Color(0xFFA3E635))
                }
            }

            if (statusTimer > 0f) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            if (distance < 45f && !finished) {
                Text(
                    text = "Swipe left / right to move · swipe up to jump",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }

        // Dash meter and button
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .width(130.dp)
        ) {
            Text(
                text = if (DashRules.isFull(dashMeter)) "BOOST READY" else "BOOST ${dashMeter.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (DashRules.isFull(dashMeter)) Color(0xFFFDE047) else Color.White
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(dashMeter / DashRules.MAX)
                        .background(if (DashRules.isFull(dashMeter)) Color(0xFFFDE047) else CyanPulse)
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(84.dp)
                .clip(CircleShape)
                .background(if (DashRules.isFull(dashMeter)) GoldCoin else Color.Black.copy(alpha = 0.35f))
                .clickable { dash() }
                .testTag("rollo3d_boost"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (DashRules.isFull(dashMeter)) "BOOST" else "${dashMeter.toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (DashRules.isFull(dashMeter)) Color(0xFF10131F) else Color.White
            )
        }

        if (paused && !finished) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .widthIn(max = 320.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MicroLabel("Green Meadows · 3D", color = Color(0xFFFFE58A))
                    Text("Paused", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Text(
                        "${distance.toInt()}m · $score pts · $coins coins",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    GamePrimaryButton(
                        text = "Resume",
                        onClick = {
                            paused = false
                            SoundEngine.play(SoundEffect.UI_CONFIRM)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("rollo3d_resume"),
                        height = 50.dp
                    )
                    Text(
                        text = "Main Menu",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier
                            .clickable { onExit() }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (finished) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .widthIn(max = 420.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GamePanel(accent = accent.copy(alpha = 0.6f), padding = 14.dp) {
                        MicroLabel("Run complete", color = Color(0xFFFFE58A))
                        Text(
                            text = "${distance.toInt()}m",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "$score points · $coins coins collected · $gatesCleared gates",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary
                        )
                        if (hungerGain + hygieneGain + happinessGain > 0L) {
                            Text(
                                text = "Care: +$hungerGain food · +$hygieneGain clean · +$happinessGain fun",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintGlow
                            )
                        }
                        if (capsuleSpecies.isNotEmpty()) {
                            val names = capsuleSpecies.distinct().joinToString { GameCatalog.getSpecies(it).name }
                            Text(
                                text = "Capsules: $names",
                                style = MaterialTheme.typography.labelSmall,
                                color = VioletPrism
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "+$earnedCoins coins banked (${RunRewards.distanceBonusCoins(distance.toLong())} distance bonus)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = GoldCoin
                        )
                        Text(
                            text = "Best ${best}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPulse
                        )
                        Spacer(Modifier.height(10.dp))
                        GamePrimaryButton(
                            text = "Play again",
                            onClick = {
                                SoundEngine.play(SoundEffect.UI_CONFIRM)
                                runKey++
                            },
                            modifier = Modifier.fillMaxWidth().testTag("rollo3d_play_again"),
                            accent = accent,
                            height = 52.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Main Menu",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clickable { onExit() }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun hudChip(text: String, accent: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF090D1F),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(accent.copy(alpha = 0.92f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
