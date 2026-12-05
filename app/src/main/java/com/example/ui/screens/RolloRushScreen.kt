package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import kotlin.math.cos
import kotlin.math.max
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PowerJuice
import com.example.ui.model.PuffleState
import com.example.data.local.RolloProgress
import com.example.data.model.SanctuaryLevel
import com.example.data.model.UserProfile
import com.example.domain.DailyChallenge
import com.example.domain.DailyModifier
import com.example.domain.GeneticsEngine
import com.example.domain.PowerUpEffects
import com.example.domain.PowerUpKind
import com.example.domain.PowerUpSpawner
import com.example.domain.PowerUpTimers
import com.example.domain.TrailStyle
import com.example.ui.components.BurstStyle
import com.example.ui.components.ParticleBus
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.components.rememberSelectedTrail
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism
import com.example.ui.viewmodel.CareAction
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.random.Random

private enum class RunnerState { READY, ELEVATOR, RUNNING, FINISHED }

private const val ELEVATOR_DURATION = 1.2f
private const val ELEVATOR_HEIGHT = 220f
private const val ELEVATOR_PLATFORM_HALF = 34f
private const val ELEVATOR_PLATFORM_HEIGHT = 8f
private const val ELEVATOR_PLATFORM_BASE = 4f
private const val ELEVATOR_PLATFORM_Y_OFFSET = 26f

private enum class PickupKind {
    COIN,
    STAR_GEM,
    BERRY_FOOD,
    SOAP_BUBBLE,
    HAPPY_STAR,
    SKY_RING,
    JELLY_SPRING,
    PET_CAPSULE,
    POWER_JUICE,
    ROLL_CHARGE,
    POWER_UP
}

private data class RolloZoneTheme(
    val name: String,
    val biomeName: String,
    val skyTop: Color,
    val skyBottom: Color,
    val mountainColor: Color,
    val hillTop: Color,
    val hillBottom: Color,
    val ridgeAccent: Color
)

private fun levelToZoneTheme(level: SanctuaryLevel, lap: Int): RolloZoneTheme {
    // Biome pack: distinct palettes per level band (Meadow / Forest / Crystal / Candy / Desert / Ocean / Snow / Neon)
    val biome = when (level.levelNumber) {
        in 1..2 -> 0   // Meadow
        in 3..4 -> 1   // Forest
        in 5..6 -> 2   // Crystal
        in 7..8 -> 3   // Candy
        in 9..10 -> 4  // Desert
        in 11..12 -> 5 // Ocean
        in 13..14 -> 6 // Snow
        else -> 7      // Neon
    }
    val biomeName = when (biome) {
        0 -> "Meadow"; 1 -> "Forest"; 2 -> "Crystal"; 3 -> "Candy"
        4 -> "Desert"; 5 -> "Ocean"; 6 -> "Snow"; else -> "Neon"
    }
    val palette = when (biome) {
        0 -> listOf(Color(0xFFE0F2FE), Color(0xFFFCE7F3), Color(0xFFC4B5FD), Color(0xFFA7F3D0), Color(0xFFFDE68A), Color(0xFFF9A8D4))
        1 -> listOf(Color(0xFFD1FAE5), Color(0xFFDCFCE7), Color(0xFF6EE7B7), Color(0xFF34D399), Color(0xFFA7F3D0), Color(0xFF6EE7B7))
        2 -> listOf(Color(0xFFEDE9FE), Color(0xFFDDD6FE), Color(0xFFA78BFA), Color(0xFFC4B5FD), Color(0xFFE9D5FF), Color(0xFFC084FC))
        3 -> listOf(Color(0xFFFCE7F3), Color(0xFFFDF2F8), Color(0xFFF9A8D4), Color(0xFFFBCFE8), Color(0xFFFDE68A), Color(0xFFF472B6))
        4 -> listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFFBBF24), Color(0xFFFDE68A), Color(0xFFF97316))
        5 -> listOf(Color(0xFFDBEAFE), Color(0xFFBFDBFE), Color(0xFF60A5FA), Color(0xFF38BDF8), Color(0xFF7DD3FC), Color(0xFF0EA5E9))
        6 -> listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFFE0F2FE), Color(0xFFF8FAFC), Color(0xFF93C5FD))
        else -> listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF8B5CF6), Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFFF472B6))
    }
    val skyTop = palette[0]
    val skyBottom = palette[1]
    val mountain = palette[2]
    val hillTop = palette[3]
    val hillBottom = palette[4]
    val ridge = palette[5]
    return RolloZoneTheme(
        name = if (lap > 1) "Lv.${level.levelNumber} ${level.title} (Lap $lap)" else "Lv.${level.levelNumber}: ${level.title}",
        biomeName = biomeName,
        skyTop = skyTop,
        skyBottom = skyBottom,
        mountainColor = mountain.copy(alpha = 0.62f),
        hillTop = hillTop,
        hillBottom = hillBottom,
        ridgeAccent = ridge
    )
}

private fun nightAmount(phase: Float): Float =
    ((1f - cos(phase * 2f * PI.toFloat())) / 2f).coerceIn(0f, 1f)

private data class RolloPickup(
    var x: Float,
    var y: Float,
    val kind: PickupKind,
    val speciesRewardId: String? = null,
    val juiceReward: PowerJuice? = null,
    val powerUp: PowerUpKind? = null,
    var collected: Boolean = false
)

internal enum class RolloHazardKind { CRATE, SPIKE, ENEMY, BOUNCE, SLIME, OVERHEAD }

internal val rolloutLanes = listOf(-1, 0, 1)

internal fun hazardKindForBiome(biome: String, roll: Float): RolloHazardKind {
    val table: List<Pair<Float, RolloHazardKind>> = when (biome) {
        "Forest" -> listOf(0.20f to RolloHazardKind.CRATE, 0.36f to RolloHazardKind.SPIKE, 0.50f to RolloHazardKind.ENEMY, 0.72f to RolloHazardKind.BOUNCE, 0.86f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Crystal" -> listOf(0.18f to RolloHazardKind.CRATE, 0.52f to RolloHazardKind.SPIKE, 0.66f to RolloHazardKind.ENEMY, 0.78f to RolloHazardKind.BOUNCE, 0.88f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Desert" -> listOf(0.42f to RolloHazardKind.CRATE, 0.58f to RolloHazardKind.SPIKE, 0.72f to RolloHazardKind.ENEMY, 0.86f to RolloHazardKind.BOUNCE, 0.93f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Snow" -> listOf(0.30f to RolloHazardKind.CRATE, 0.55f to RolloHazardKind.SPIKE, 0.68f to RolloHazardKind.ENEMY, 0.82f to RolloHazardKind.BOUNCE, 0.90f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Ocean" -> listOf(0.22f to RolloHazardKind.CRATE, 0.40f to RolloHazardKind.SPIKE, 0.58f to RolloHazardKind.ENEMY, 0.74f to RolloHazardKind.BOUNCE, 0.86f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Neon" -> listOf(0.20f to RolloHazardKind.CRATE, 0.38f to RolloHazardKind.SPIKE, 0.60f to RolloHazardKind.ENEMY, 0.76f to RolloHazardKind.BOUNCE, 0.88f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        else -> listOf(0.25f to RolloHazardKind.CRATE, 0.45f to RolloHazardKind.SPIKE, 0.62f to RolloHazardKind.ENEMY, 0.75f to RolloHazardKind.BOUNCE, 0.88f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
    }
    return table.firstOrNull { roll < it.first }?.second ?: table.last().second
}

/** Picks a lane for a new hazard, never repeating the previous hazard's lane. */
internal fun hazardLaneForSpawn(lastLane: Int, random: kotlin.random.Random = kotlin.random.Random.Default): Int {
    val candidates = rolloutLanes.filter { it != lastLane }
    return candidates[random.nextInt(candidates.size)]
}

/**
 * Distance (in arena units) between hazard spawns. Scales gently with speed so
 * higher speeds leave a comparable reaction window instead of clustering hazards.
 */
internal fun hazardSpawnIntervalMeters(speed: Float): Float =
    (0.55f + speed * 0.30f).coerceIn(0.66f, 0.95f)

private data class RolloHazard(
    var x: Float,
    var width: Float,
    var height: Float,
    val kind: RolloHazardKind,
    val lane: Int = 0,
    var smashed: Boolean = false,
    var passed: Boolean = false
)

private data class FloatingCallout(
    val id: Long,
    val text: String,
    val color: Color,
    var normX: Float,
    var normY: Float,
    var life: Float = 1.0f
)

private data class RolloRunSummary(
    val distanceMeters: Long,
    val score: Long,
    val coinsCollected: Long,
    val capsulesCaught: Int,
    val isNewBestDistance: Boolean,
    val bestDistanceMeters: Long
)

@Composable
fun RolloRushScreen(
    profile: UserProfile,
    pets: List<PetRecord>,
    activePet: PetRecord?,
    puffleState: PuffleState,
    currentLevel: SanctuaryLevel,
    clearedLevels: Set<Int>,
    activeJuices: Set<PowerJuice>,
    onSelectLevel: (Int) -> Unit,
    onTogglePowerJuice: (PowerJuice) -> Unit,
    onActivatePowerJuice: (PowerJuice) -> Unit,
    onLevelCleared: (SanctuaryLevel) -> Unit,
    onSelectPet: (String) -> Unit,
    onCareAction: (PetRecord, CareAction) -> Unit,
    onCrackMysteryCapsule: () -> Unit,
    onRunCompleted: (
        pet: PetRecord,
        runScore: Long,
        coinsCollected: Long,
        careHungerGain: Long,
        careHygieneGain: Long,
        careHappinessGain: Long,
        capsuleSpeciesIds: List<String>
    ) -> Unit,
    onEnterSanctuary: () -> Unit = {},
    onOpenShop: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (activePet == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Hatch or create a Puffle first to play Rollo Rush!")
        }
        return
    }

    val abilities = remember(activePet.id, activePet.abilities) { activePet.abilityEnums.toSet() }
    val hasAbilityMagnet = PetAbility.COIN_MAGNET in abilities
    val hasDoubleBounce = PetAbility.DOUBLE_BOUNCE in abilities
    val hasAbilityShield = PetAbility.SHIELD_BUBBLE in abilities
    val hasAbilityTurbo = PetAbility.TURBO_ROLL in abilities
    val hasFrost = PetAbility.FROST_TRAIL in abilities
    val hasStarBurst = PetAbility.STAR_BURST in abilities
    val hasAbilityPrism = PetAbility.PRISM_MULTIPLIER in abilities
    val hasGlide = PetAbility.GRAVITY_GLIDE in abilities
    val hasLuckyCharm = PetAbility.LUCKY_CHARM in abilities
    val hasAirAce = PetAbility.AIR_ACE in abilities
    val hasHastePaws = PetAbility.HASTE_PAWS in abilities

    val latestJuices by rememberUpdatedState(activeJuices)
    val latestOnActivateJuice by rememberUpdatedState(onActivatePowerJuice)
    val latestOnLevelCleared by rememberUpdatedState(onLevelCleared)
    val latestOnSelectLevel by rememberUpdatedState(onSelectLevel)

    val juiceTurbo = PowerJuice.TURBO_BERRY in activeJuices
    val juiceShield = PowerJuice.SLURP_SHIELD in activeJuices
    val juiceMagnet = PowerJuice.MAGNET_NECTAR in activeJuices
    val juicePrism = PowerJuice.PRISM_STAR in activeJuices

    val hasMagnet = hasAbilityMagnet || juiceMagnet
    val hasShield = hasAbilityShield || juiceShield
    val hasTurbo = hasAbilityTurbo || juiceTurbo
    val hasPrism = hasAbilityPrism || juicePrism

    val petWellCaredFor = puffleState.hunger >= 50L && puffleState.hygiene >= 50L && puffleState.happiness >= 50L

    var runnerState by remember { mutableStateOf(RunnerState.READY) }
    var stageLevelNumber by remember(currentLevel.levelNumber) { mutableIntStateOf(currentLevel.levelNumber) }
    var endlessLap by remember { mutableIntStateOf(1) }
    var levelStartMeters by remember(currentLevel.levelNumber) { mutableLongStateOf(0L) }
    var nextLevelGoalMeters by remember(currentLevel.levelNumber) { mutableLongStateOf(currentLevel.goalMeters) }

    var worldScroll by remember { mutableFloatStateOf(0f) }
    var distanceMeters by remember { mutableLongStateOf(0L) }
    var nextMilestoneMeters by remember { mutableLongStateOf(160L) }
    var playerNormY by remember { mutableFloatStateOf(0f) }
    var playerLane by remember { mutableIntStateOf(0) }
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var verticalDragAccum by remember { mutableFloatStateOf(0f) }
    var laneSwipeConsumed by remember { mutableStateOf(false) }
    var playerVelY by remember { mutableFloatStateOf(0f) }
    var rollMomentum by remember { mutableFloatStateOf(1.0f) }
    var feverCharge by remember { mutableFloatStateOf(0f) }
    var feverTimer by remember { mutableFloatStateOf(0f) }
    var jumpsUsed by remember { mutableIntStateOf(0) }
    var rollAngle by remember { mutableFloatStateOf(0f) }
    var dashTimer by remember { mutableFloatStateOf(0f) }
    var dashCooldown by remember { mutableFloatStateOf(0f) }
    var bonusRolls by remember { mutableIntStateOf(1) }
    var shieldReady by remember(activePet.id, hasShield) { mutableStateOf(hasShield) }
    var shieldRecharge by remember { mutableFloatStateOf(0f) }
    var isHoldingDive by remember { mutableStateOf(false) }

    // Timed Power-Up orb spawn system (speed surge / coin magnet / star shield)
    val powerUpSpawner = remember { PowerUpSpawner() }
    var powerTimers by remember { mutableStateOf(PowerUpTimers()) }
    var powerUpsCollected by remember { mutableIntStateOf(0) }
    val activePowerUps = powerTimers.activeKinds
    val isPowerSpeedSurge = powerTimers.isActive(PowerUpKind.SPEED_SURGE)
    val isPowerInvincible = powerTimers.isActive(PowerUpKind.STAR_SHIELD)
    var selectedTrail by rememberSelectedTrail()
    val trailPalette = remember(selectedTrail) {
        selectedTrail.colorHexes.map { Color(GeneticsEngine.parseHexSafe(it)) }
    }

    // Offline career, daily challenge & comfort settings
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val progressStore = remember(context) {
        RolloProgress(
            context.applicationContext.getSharedPreferences(
                RolloProgress.PREFS_NAME,
                Context.MODE_PRIVATE
            )
        )
    }
    var bestDistance by remember { mutableLongStateOf(progressStore.bestDistanceMeters) }
    var careerBestScore by remember { mutableLongStateOf(progressStore.bestScore) }
    var totalRuns by remember { mutableIntStateOf(progressStore.totalRuns) }
    val todayDay = remember { DailyChallenge.todayDay() }
    val todayModifier = remember { DailyModifier.forDay(todayDay) }
    var dailyDone by remember { mutableStateOf(progressStore.dailyDoneOn(todayDay)) }
    var lastRunSummary by remember { mutableStateOf<RolloRunSummary?>(null) }
    var reduceMotion by remember { mutableStateOf(progressStore.reduceMotion) }
    var hapticsEnabled by remember { mutableStateOf(progressStore.hapticsEnabled) }
    var tipsSeen by remember { mutableStateOf(progressStore.tipsSeen) }
    var showOrbGuide by remember { mutableStateOf(false) }

    LaunchedEffect(reduceMotion) { ParticleBus.motionEnabled = !reduceMotion }
    LaunchedEffect(bestDistance) {
        if (!selectedTrail.isUnlocked(bestDistance)) selectedTrail = TrailStyle.SPECTRUM
    }

    // Signature Rollo Rush air-time, cloud-soar & perfect slide tracking
    var perfectCombo by remember { mutableIntStateOf(0) }
    var nearMisses by remember { mutableIntStateOf(0) }
    var maxAirThisJump by remember { mutableFloatStateOf(0f) }
    var cloudSoarTriggeredThisJump by remember { mutableStateOf(false) }
    var wasAirborne by remember { mutableStateOf(false) }
    var cameraElevation by remember { mutableFloatStateOf(0f) }
    var dayNightPhase by remember { mutableFloatStateOf(0f) }
    var isSliding by remember { mutableStateOf(false) }
    var slideTimer by remember { mutableFloatStateOf(0f) }
    var elevatorTimer by remember { mutableFloatStateOf(0f) }

    var score by remember { mutableLongStateOf(0L) }
    var lastLostPoints by remember { mutableLongStateOf(0L) }
    var coinsCollected by remember { mutableLongStateOf(0L) }
    var hungerGained by remember { mutableLongStateOf(0L) }
    var hygieneGained by remember { mutableLongStateOf(0L) }
    var happinessGained by remember { mutableLongStateOf(0L) }
    val caughtCapsuleSpecies = remember { mutableStateListOf<String>() }
    var levelsClearedInRun by remember { mutableIntStateOf(0) }
    var statusBanner by remember(currentLevel.levelNumber) {
        mutableStateOf("Endless Lv.${currentLevel.levelNumber}: ${currentLevel.title} • Dodge obstacles, grab Power-Ups & Coins!")
    }

    val pickups = remember { mutableStateListOf<RolloPickup>() }
    val hazards = remember { mutableStateListOf<RolloHazard>() }
    val trailPoints = remember { mutableStateListOf<Pair<Float, Float>>() }
    val callouts = remember { mutableStateListOf<FloatingCallout>() }
    var calloutSeq by remember { mutableLongStateOf(0L) }

    val stageLevel = remember(stageLevelNumber) { GameCatalog.getLevel(stageLevelNumber) }
    val currentZone = remember(stageLevel, endlessLap) { levelToZoneTheme(stageLevel, endlessLap) }

    fun addCallout(text: String, color: Color, nx: Float = 0.24f, ny: Float = 0.52f) {
        calloutSeq++
        callouts.add(FloatingCallout(calloutSeq, text, color, nx, ny, 1.0f))
        if (callouts.size > 6) callouts.removeAt(0)
    }

    fun hapticTap() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun hillHeightPx(scroll: Float, normX: Float): Float {
        val t = (normX * 3.4f + scroll) * PI.toFloat()
        return sin(t) * 32f + sin(t * 0.44f + 0.9f) * 22f
    }

    fun hillSlope(scroll: Float, normX: Float): Float {
        val eps = 0.02f
        return (hillHeightPx(scroll, normX + eps) - hillHeightPx(scroll, normX - eps)) / (2f * eps)
    }

    fun pickCapsuleSpecies(): String {
        val locked = GameCatalog.speciesList.filter { it.id !in profile.unlockedSpecies }
        return if (locked.isNotEmpty()) locked.random().id else GameCatalog.speciesList.random().id
    }

    fun resetAndStart() {
        runnerState = RunnerState.RUNNING
        stageLevelNumber = currentLevel.levelNumber
        endlessLap = 1
        levelStartMeters = 0L
        nextLevelGoalMeters = currentLevel.goalMeters
        levelsClearedInRun = 0
        worldScroll = 0f
        distanceMeters = 0L
        nextMilestoneMeters = 160L
        playerNormY = 0f
        playerVelY = 820f
        rollMomentum = if (petWellCaredFor) 1.28f else 1.0f
        feverCharge = if (petWellCaredFor) 0.25f else 0f
        feverTimer = 0f
        jumpsUsed = 0
        playerLane = 0
        dragAccum = 0f
        laneSwipeConsumed = false
        rollAngle = 0f
        dashTimer = 0f
        dashCooldown = 0f
        bonusRolls = 1
        shieldReady = hasAbilityShield || (PowerJuice.SLURP_SHIELD in latestJuices)
        shieldRecharge = 0f
        isHoldingDive = false
        powerUpSpawner.reset()
        powerTimers = PowerUpTimers()
        powerUpsCollected = 0
        perfectCombo = 0
        nearMisses = 0
        maxAirThisJump = 0f
        cloudSoarTriggeredThisJump = false
        wasAirborne = false
        cameraElevation = 0f
        dayNightPhase = 0f
        elevatorTimer = 0f
        isSliding = false
        slideTimer = 0f
        score = 0L
        lastLostPoints = 0L
        coinsCollected = 0L
        hungerGained = 0L
        hygieneGained = 0L
        happinessGained = 0L
        lastRunSummary = null
        caughtCapsuleSpecies.clear()
        pickups.clear()
        hazards.clear()
        trailPoints.clear()
        callouts.clear()
        statusBanner = "Endless Lv.${currentLevel.levelNumber}: ${currentLevel.title}! Bounce at ${currentLevel.goalMeters}m!"
        SoundEngine.play(SoundEffect.UI_CONFIRM)
        addCallout("LAUNCH!", GoldCoin, 0.24f, 0.40f)
    }

    fun finishAndSaveRun(victoryBank: Boolean) {
        if (runnerState != RunnerState.RUNNING) return
        runnerState = RunnerState.FINISHED
        isHoldingDive = false
        powerTimers = PowerUpTimers()
        if (victoryBank || caughtCapsuleSpecies.isNotEmpty() || levelsClearedInRun > 0) {
            SoundEngine.play(SoundEffect.UNLOCK_BELLS)
            ParticleBus.emit(BurstStyle.FIREWORKS, 0.5f, 0.4f)
        } else {
            SoundEngine.play(SoundEffect.UI_CANCEL)
        }
        onRunCompleted(
            activePet,
            score,
            coinsCollected.coerceAtLeast(12L),
            hungerGained,
            hygieneGained,
            happinessGained,
            caughtCapsuleSpecies.toList()
        )

        val record = progressStore.recordRun(
            distanceMeters = distanceMeters,
            score = score
        )
        bestDistance = record.bestDistanceMeters
        careerBestScore = record.bestScore
        totalRuns = record.totalRuns
        if (progressStore.completeDailyIfEligible(todayDay, distanceMeters)) {
            dailyDone = true
        }
        lastRunSummary = RolloRunSummary(
            distanceMeters = distanceMeters,
            score = score,
            coinsCollected = coinsCollected,
            capsulesCaught = caughtCapsuleSpecies.size,
            isNewBestDistance = record.isNewBestDistance && distanceMeters > 0L,
            bestDistanceMeters = record.bestDistanceMeters
        )
    }

    // Every score/coin source goes through these so buffs and the daily challenge apply consistently
    fun awardScore(baseScore: Long): Long {
        val buffed = PowerUpEffects.scoreAward(baseScore, powerTimers)
        val awarded = (buffed * todayModifier.scoreMultiplier).roundToLong()
        score += awarded
        return awarded
    }

    fun awardCoins(baseCoins: Long): Long {
        val buffed = PowerUpEffects.coinAward(baseCoins, powerTimers)
        val awarded = (buffed * todayModifier.coinMultiplier).roundToLong()
        coinsCollected += awarded
        return awarded
    }

    fun triggerJump() {
        if (runnerState != RunnerState.RUNNING) return
        val prismJumpBoost = if (PowerJuice.PRISM_STAR in latestJuices) 1.15f else 1.0f
        val jumpPower = prismJumpBoost * PowerUpEffects.jumpMultiplier(powerTimers) *
            (if (hasAirAce) 1.15f else 1f)
        val maxJumps = if (hasDoubleBounce) 2 else 1
        if (playerNormY <= 8f) {
            playerVelY = (780f + (rollMomentum - 1f) * 145f) * jumpPower
            jumpsUsed = 1
            wasAirborne = true
            hapticTap()
            SoundEngine.play(SoundEffect.CARE_PLAY)
        } else if (jumpsUsed < maxJumps) {
            playerVelY = 710f * jumpPower
            jumpsUsed++
            SoundEngine.play(SoundEffect.ABILITY_FROST_BEAM)
            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.25f, 0.65f)
            addCallout("DOUBLE HOP!", CyanPulse, 0.24f, 0.52f)
        }
    }

    fun triggerDash() {
        if (runnerState != RunnerState.RUNNING) return
        if (dashCooldown > 0f && bonusRolls <= 0) return
        if (dashCooldown > 0f && bonusRolls > 0) {
            bonusRolls--
        }
        val turboNow = hasAbilityTurbo || (PowerJuice.TURBO_BERRY in latestJuices)
        dashTimer = if (turboNow) 1.22f else 0.85f
        dashCooldown = if (turboNow) 2.1f else 3.2f
        rollMomentum = (rollMomentum + 0.52f).coerceAtMost(2.6f)
        SoundEngine.play(
            when {
                hasStarBurst -> SoundEffect.ABILITY_SUGAR_NOVA
                hasFrost -> SoundEffect.ABILITY_FROST_BEAM
                else -> SoundEffect.DASH_BURST
            }
        )
        ParticleBus.emit(
            when {
                hasStarBurst -> BurstStyle.SUGAR_NOVA
                hasFrost -> BurstStyle.FROST_BLAST
                else -> BurstStyle.RAINBOW_VORTEX
            },
            0.28f,
            0.62f
        )
        if (hasStarBurst) {
            hazards.removeAll { hz ->
                if (hz.x in 0.12f..0.82f) {
                    pickups.add(RolloPickup(hz.x, 75f, PickupKind.STAR_GEM))
                    true
                } else false
            }
            statusBanner = "STAR BURST! Hazards turned to Star Gems!"
            addCallout("STAR BURST!", GoldCoin, 0.3f, 0.48f)
        } else {
            statusBanner = "TURBO ROLL!"
            addCallout("TURBO ROLL!", VioletPrism, 0.26f, 0.55f)
        }
    }

    // Idle Terrain Glide when READY/FINISHED so the hills always roll smoothly
    LaunchedEffect(runnerState, activePet.id) {
        if (runnerState == RunnerState.RUNNING) return@LaunchedEffect
        var lastNanos = 0L
        while (runnerState != RunnerState.RUNNING) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.04f)
                lastNanos = nanos
                worldScroll += dt * 0.65f
                rollAngle = (rollAngle + dt * 165f) % 360f
                if (runnerState == RunnerState.ELEVATOR) {
                    elevatorTimer = (elevatorTimer - dt).coerceAtLeast(0f)
                    playerNormY = (elevatorTimer / ELEVATOR_DURATION) * ELEVATOR_HEIGHT
                    if (elevatorTimer <= 0f) {
                        resetAndStart()
                    }
                }
            }
        }
    }

    // 60fps Endless Rollo Rush Physics, Biome Level Bounce Gates, Power Juices & Roll Charges
    LaunchedEffect(runnerState, activePet.id) {
        if (runnerState != RunnerState.RUNNING) return@LaunchedEffect
        var lastNanos = 0L
        var pickupSpawnDist = 0f
        var hazardSpawnDist = 0f
        var lastHazardLane = 99

        while (runnerState == RunnerState.RUNNING) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.045f)
                lastNanos = nanos

                val juicesNow = latestJuices
                val turboNow = hasAbilityTurbo || (PowerJuice.TURBO_BERRY in juicesNow)
                val shieldNow = hasAbilityShield || (PowerJuice.SLURP_SHIELD in juicesNow)
                val magnetNow = hasAbilityMagnet || (PowerJuice.MAGNET_NECTAR in juicesNow)
                val prismNow = hasAbilityPrism || (PowerJuice.PRISM_STAR in juicesNow)

                // Timed Power-Up buffs tick down every frame and feed the physics below
                powerTimers = powerTimers.tick(dt)
                val starShieldActive = PowerUpEffects.isInvincible(powerTimers)
                val coinMagnet = PowerUpEffects.coinMagnetProfile(powerTimers)
                val gravityBuff = PowerUpEffects.gravityMultiplier(powerTimers)

                val playerX = 0.22f
                val slope = hillSlope(worldScroll, playerX)
                val grounded = playerNormY <= 6f

                if (!grounded) {
                    wasAirborne = true
                    if (playerNormY > maxAirThisJump) {
                        maxAirThisJump = playerNormY
                    }
                    if (!cloudSoarTriggeredThisJump && playerNormY >= 185f) {
                        cloudSoarTriggeredThisJump = true
                        val soarBonus = awardScore(120L)
                        awardCoins(6L)
                        feverCharge = (feverCharge + 0.14f).coerceAtMost(1f)
                        SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                        ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.24f, 0.22f)
                        addCallout("CLOUD SOAR! +$soarBonus", Color(0xFFFDE047), 0.28f, 0.26f)
                        statusBanner = "CLOUD SOAR! Dive onto the next downhill!"
                    }
                }

                // Slope-Dive Rollo Rush physics
                if (isHoldingDive) {
                    if (grounded && slope > 0f) {
                        rollMomentum = (rollMomentum + dt * (0.95f + slope * 0.0045f)).coerceAtMost(2.55f)
                        feverCharge = (feverCharge + dt * if (turboNow) 0.34f else 0.24f).coerceAtMost(1f)
                    } else if (!grounded) {
                        playerVelY -= 3100f * dt
                    }
                } else {
                    if (grounded && slope < -12f && rollMomentum > 1.24f) {
                        val prismMult = if (prismNow) 1.12f else 1f
                        playerVelY = ((410f + rollMomentum * 175f) * prismMult).coerceAtMost(890f)
                        playerNormY = 9f
                        wasAirborne = true
                        SoundEngine.play(SoundEffect.CARE_PLAY)
                        addCallout("CREST LAUNCH!", CyanPulse, 0.24f, 0.56f)
                        statusBanner = "CREST LAUNCH! ${"%.1f".format(rollMomentum)}x Speed!"
                    }
                    rollMomentum = (rollMomentum - dt * 0.16f).coerceAtLeast(if (petWellCaredFor) 1.18f else 1.0f)
                }

                val targetCamElev = ((playerNormY - 68f).coerceAtLeast(0f) * 0.42f).coerceAtMost(96f)
                cameraElevation += (targetCamElev - cameraElevation) * (dt * 7f).coerceAtMost(1f)

                if (feverCharge >= 1f && feverTimer <= 0f) {
                    feverTimer = 6.0f
                    feverCharge = 0f
                    SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                    ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.35f, 0.55f)
                    addCallout("RAINBOW FEVER 3x!", GoldCoin, 0.35f, 0.40f)
                    statusBanner = "RAINBOW FEVER! 3x Coins & Unstoppable Smash!"
                }
                if (feverTimer > 0f) {
                    feverTimer = (feverTimer - dt).coerceAtLeast(0f)
                }

                val isFever = feverTimer > 0f
                val baseSpeed = (if (hasFrost) 0.45f else 0.49f) * (if (turboNow) 1.18f else 1f) *
                    (if (hasHastePaws) 1.08f else 1f)
                val dashBoost = if (dashTimer > 0f) 1.56f else 1f
                val feverBoost = if (isFever) 1.35f else 1f
                val speed = (baseSpeed + (distanceMeters / 1700f).coerceAtMost(0.28f)) *
                    rollMomentum.coerceIn(1f, 1.95f) * dashBoost * feverBoost *
                    PowerUpEffects.speedMultiplier(powerTimers)

                worldScroll += speed * dt * 6.0f
                distanceMeters += (speed * dt * 42f).roundToInt().toLong().coerceAtLeast(1L)
                dayNightPhase = ((distanceMeters / 300f) % 1f)
                rollAngle = (rollAngle + dt * (390f * rollMomentum + if (dashTimer > 0f) 440f else 0f)) % 360f

                // End-of-Level Bounce Gate -> Endless Transition to Next Level!
                if (distanceMeters >= nextLevelGoalMeters) {
                    val justCleared = GameCatalog.getLevel(stageLevelNumber)
                    levelsClearedInRun++
                    val clearCoins = awardCoins(justCleared.rewardCoins)
                    awardScore(justCleared.rewardCoins * 15L)
                    bonusRolls++
                    playerVelY = maxOf(playerVelY, 890f)
                    playerNormY = maxOf(playerNormY, 16f)
                    wasAirborne = true
                    rollMomentum = (rollMomentum + 0.36f).coerceAtMost(2.55f)
                    feverCharge = (feverCharge + 0.35f).coerceAtMost(1f)

                    latestOnActivateJuice(justCleared.featuredJuice)
                    latestOnLevelCleared(justCleared)

                    val nextLv = if (stageLevelNumber >= GameCatalog.sanctuaryLevels.size) {
                        endlessLap++
                        1
                    } else {
                        stageLevelNumber + 1
                    }
                    stageLevelNumber = nextLv
                    latestOnSelectLevel(nextLv)
                    val nextLvSpec = GameCatalog.getLevel(nextLv)
                    levelStartMeters = nextLevelGoalMeters
                    nextLevelGoalMeters += nextLvSpec.goalMeters + (endlessLap - 1) * 60L

                    SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                    ParticleBus.emit(BurstStyle.FIREWORKS, 0.5f, 0.35f)
                    addCallout("LV.${justCleared.levelNumber} BOUNCE CLEAR!", GoldCoin, 0.25f, 0.30f)
                    statusBanner =
                        "BOUNCED OFF LV.${justCleared.levelNumber}! +${clearCoins}c & ${justCleared.featuredJuice.label} -> LV.$nextLv!"
                }

                val multiplier = (if (prismNow) 2L else 1L) * (if (isFever) 3L else 1L) +
                    (perfectCombo.coerceAtMost(4) / 2L)
                awardScore((dt * 75f * rollMomentum * multiplier).roundToInt().toLong())

                if (dashTimer > 0f) dashTimer = (dashTimer - dt).coerceAtLeast(0f)
                if (dashCooldown > 0f) dashCooldown = (dashCooldown - dt).coerceAtLeast(0f)
                if (shieldNow && !shieldReady) {
                    shieldRecharge += dt
                    val rechargeTarget = if (juiceShield) 4.8f else 8.0f
                    if (shieldRecharge >= rechargeTarget) {
                        shieldReady = true
                        shieldRecharge = 0f
                        statusBanner = "Slurp Shield Recharged!"
                    }
                }

                // Vertical Gravity + Aero Glide + Landing Perfect Slide
                val glideFactor = (if (hasGlide && !isHoldingDive && playerVelY < 0f) 690f else 1920f) * gravityBuff
                playerVelY -= glideFactor * dt
                playerNormY += playerVelY * dt
                if (isSliding) {
                    slideTimer = (slideTimer - dt).coerceAtLeast(0f)
                    if (slideTimer <= 0f) isSliding = false
                }
                if (playerNormY <= 0f) {
                    if (wasAirborne) {
                        // impact squash handled by velocity-based squash/stretch in render
                    }
                    if (wasAirborne && maxAirThisJump > 55f) {
                        if (slope > 2f && isHoldingDive) {
                            perfectCombo = (perfectCombo + 1).coerceAtMost(8)
                            val comboBonus = awardScore(60L * perfectCombo)
                            awardCoins(perfectCombo.toLong())
                            rollMomentum = (rollMomentum + 0.38f).coerceAtMost(2.55f)
                            feverCharge = (feverCharge + 0.16f).coerceAtMost(1f)
                            SoundEngine.play(SoundEffect.UI_CONFIRM)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.22f, 0.70f)
                            addCallout("PERFECT SLIDE x$perfectCombo!", MintGlow, 0.25f, 0.58f)
                            statusBanner = "PERFECT SLIDE x$perfectCombo! +$comboBonus pts!"
                        } else {
                            perfectCombo = 0
                        }
                    }
                    playerNormY = 0f
                    playerVelY = 0f
                    jumpsUsed = 0
                    wasAirborne = false
                    maxAirThisJump = 0f
                    cloudSoarTriggeredThisJump = false
                }

                trailPoints.add(0, playerX to playerNormY)
                if (trailPoints.size > 16) trailPoints.removeAt(trailPoints.lastIndex)
                for (tIdx in 1 until trailPoints.size) {
                    val (tx, ty) = trailPoints[tIdx]
                    trailPoints[tIdx] = (tx - speed * dt) to ty
                }

                for (cIdx in callouts.indices.reversed()) {
                    val c = callouts[cIdx]
                    c.normY -= dt * 0.16f
                    c.life -= dt * 1.15f
                    if (c.life <= 0f) callouts.removeAt(cIdx)
                }

                // Spawn Milestone Mystery Pet Capsule!
                if (distanceMeters >= nextMilestoneMeters) {
                    nextMilestoneMeters += 160L
                    pickups.add(
                        RolloPickup(
                            x = 1.12f,
                            y = 92f,
                            kind = PickupKind.PET_CAPSULE,
                            speciesRewardId = pickCapsuleSpecies()
                        )
                    )
                    statusBanner = "Mystery Pet Capsule Ahead! Jump to Unlock!"
                }

                // Spawn the timed Power-Up Orb: speed surge, coin magnetism, or invincibility
                powerUpSpawner.poll(distanceMeters)?.let { powerSpawn ->
                    pickups.add(
                        RolloPickup(
                            x = powerSpawn.normX,
                            y = powerSpawn.heightPx,
                            kind = PickupKind.POWER_UP,
                            powerUp = powerSpawn.kind
                        )
                    )
                    val powerCol = Color(GeneticsEngine.parseHexSafe(powerSpawn.kind.accentHex))
                    addCallout("${powerSpawn.kind.label.uppercase()} AHEAD!", powerCol, 0.54f, 0.30f)
                    statusBanner = "POWER-UP ORB: ${powerSpawn.kind.label} — ${powerSpawn.kind.shortEffect}!"
                }

                // Spawn Coins, Power Juices, Roll Charges, Sky Boost Rings, Jelly Springs & Care Pickups
                pickupSpawnDist += speed * dt
                if (pickupSpawnDist >= 0.24f) {
                    pickupSpawnDist = 0f
                    val arcHeight = 20f + Random.nextFloat() * 140f
                    val roll = Random.nextFloat()
                    when {
                        roll < 0.11f -> {
                            pickups.add(
                                RolloPickup(
                                    x = 1.10f,
                                    y = 65f + Random.nextFloat() * 75f,
                                    kind = PickupKind.POWER_JUICE,
                                    juiceReward = PowerJuice.entries.random()
                                )
                            )
                        }
                        roll < 0.20f -> {
                            pickups.add(RolloPickup(1.10f, 52f + Random.nextFloat() * 65f, PickupKind.ROLL_CHARGE))
                            pickups.add(RolloPickup(1.16f, 65f, PickupKind.COIN))
                        }
                        roll < 0.30f -> {
                            pickups.add(RolloPickup(1.10f, 155f + Random.nextFloat() * 55f, PickupKind.SKY_RING))
                            pickups.add(RolloPickup(1.16f, 155f, PickupKind.STAR_GEM))
                        }
                        roll < 0.39f -> {
                            pickups.add(RolloPickup(1.10f, 12f, PickupKind.JELLY_SPRING))
                            for (k in 0..2) {
                                pickups.add(RolloPickup(1.15f + k * 0.06f, 120f + k * 25f, PickupKind.COIN))
                            }
                        }
                        roll < 0.51f -> {
                            pickups.add(RolloPickup(1.08f, arcHeight, PickupKind.BERRY_FOOD))
                            pickups.add(RolloPickup(1.15f, arcHeight + 22f, PickupKind.COIN))
                        }
                        roll < 0.61f -> {
                            pickups.add(RolloPickup(1.08f, arcHeight, PickupKind.SOAP_BUBBLE))
                            pickups.add(RolloPickup(1.15f, arcHeight + 22f, PickupKind.COIN))
                        }
                        roll < 0.69f -> {
                            pickups.add(RolloPickup(1.08f, arcHeight + 18f, PickupKind.HAPPY_STAR))
                        }
                        else -> {
                            for (k in 0..2) {
                                val kind = if (k == 1 && Random.nextFloat() < 0.34f) PickupKind.STAR_GEM else PickupKind.COIN
                                pickups.add(RolloPickup(1.08f + k * 0.068f, arcHeight + (k % 2) * 26f, kind))
                            }
                        }
                    }
                }

                hazardSpawnDist += speed * dt
                if (hazardSpawnDist >= hazardSpawnIntervalMeters(speed)) {
                    hazardSpawnDist = 0f
                    val roll = Random.nextFloat()
                    val kind = hazardKindForBiome(currentZone.biomeName, roll)
                    val lane = hazardLaneForSpawn(lastHazardLane, Random)
                    lastHazardLane = lane
                    val (w, h) = when (kind) {
                        RolloHazardKind.CRATE -> 0.062f to 54f
                        RolloHazardKind.SPIKE -> 0.052f to 42f
                        RolloHazardKind.ENEMY -> 0.058f to 58f
                        RolloHazardKind.BOUNCE -> 0.070f to 24f
                        RolloHazardKind.SLIME -> 0.060f to 30f
                        RolloHazardKind.OVERHEAD -> 0.130f to 38f
                    }
                    hazards.add(
                        RolloHazard(
                            x = 1.16f,
                            width = w,
                            height = h,
                            kind = kind,
                            lane = lane
                        )
                    )
                }

                // Move & Collect Pickups
                val juiceMagnetActive = magnetNow || isFever
                val magnetActive = juiceMagnetActive || coinMagnet != null
                val magnetRangeX = coinMagnet?.rangeX ?: if (juiceMagnetActive) 0.27f else 0.078f
                val magnetRangeY = coinMagnet?.rangeY ?: if (juiceMagnetActive) 150f else 56f
                val magnetPullRate = coinMagnet?.pullRate ?: 8.5f
                for (i in pickups.indices.reversed()) {
                    val c = pickups[i]
                    c.x -= speed * dt
                    val isCoinLike = c.kind == PickupKind.COIN || c.kind == PickupKind.STAR_GEM
                    val isMagnetEligible = isCoinLike || (juiceMagnetActive && (
                        c.kind == PickupKind.POWER_JUICE || c.kind == PickupKind.ROLL_CHARGE
                        ))
                    if (magnetActive && isMagnetEligible && abs(c.x - playerX) < magnetRangeX && abs(c.y - playerNormY) < magnetRangeY) {
                        c.x += (playerX - c.x) * dt * magnetPullRate
                        c.y += (playerNormY - c.y) * dt * magnetPullRate
                    }
                    val hitRadiusY = if (c.kind == PickupKind.SKY_RING) 70f else 58f
                    if (!c.collected && abs(c.x - playerX) < 0.072f && abs(c.y - playerNormY) < hitRadiusY) {
                        c.collected = true
                        when (c.kind) {
                            PickupKind.COIN -> {
                                val gain = awardCoins((if (hasLuckyCharm) 3L else 2L) * multiplier)
                                awardScore(gain * 12L)
                                feverCharge = (feverCharge + 0.04f).coerceAtMost(1f)
                                SoundEngine.play(SoundEffect.COIN_PICKUP)
                            }
                            PickupKind.STAR_GEM -> {
                                val gain = awardCoins((if (hasLuckyCharm) 9L else 6L) * multiplier)
                                awardScore(gain * 18L)
                                feverCharge = (feverCharge + 0.10f).coerceAtMost(1f)
                                SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            }
                            PickupKind.POWER_JUICE -> {
                                val juice = c.juiceReward ?: PowerJuice.TURBO_BERRY
                                latestOnActivateJuice(juice)
                                if (juice == PowerJuice.SLURP_SHIELD) shieldReady = true
                                bonusRolls++
                                rollMomentum = (rollMomentum + 0.30f).coerceAtMost(2.55f)
                                feverCharge = (feverCharge + 0.22f).coerceAtMost(1f)
                                awardScore(140L)
                                val jCol = Color(GeneticsEngine.parseHexSafe(juice.accentHex))
                                SoundEngine.play(SoundEffect.ABILITY_SUGAR_NOVA)
                                ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.25f, 0.50f)
                                addCallout("${juice.label}! +1 ROLL", jCol, 0.26f, 0.44f)
                                statusBanner = "Power Juice: ${juice.label} Active + 1 Bonus Roll!"
                            }
                            PickupKind.ROLL_CHARGE -> {
                                bonusRolls++
                                dashCooldown = 0f
                                rollMomentum = (rollMomentum + 0.35f).coerceAtMost(2.55f)
                                awardScore(95L)
                                SoundEngine.play(SoundEffect.DASH_BURST)
                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.24f, 0.56f)
                                addCallout("+1 ROLL! TURBO READY!", CyanPulse, 0.26f, 0.50f)
                                statusBanner = "Rolled past Boost! +1 Roll & Instant TURBO!"
                            }
                            PickupKind.POWER_UP -> {
                                val powerKind = c.powerUp ?: PowerUpKind.SPEED_SURGE
                                val refreshed = powerTimers.isActive(powerKind)
                                powerTimers = powerTimers.activate(powerKind)
                                powerUpsCollected++
                                awardScore(160L)
                                hapticTap()
                                feverCharge = (feverCharge + 0.15f).coerceAtMost(1f)
                                val powerCol = Color(GeneticsEngine.parseHexSafe(powerKind.accentHex))
                                SoundEngine.play(
                                    if (powerKind == PowerUpKind.STAR_SHIELD) SoundEffect.ABILITY_SUGAR_NOVA
                                    else SoundEffect.UNLOCK_BELLS
                                )
                                ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.27f, 0.46f)
                                addCallout(
                                    "${powerKind.label.uppercase()} ${"%.0f".format(powerKind.durationSeconds)}s!",
                                    powerCol,
                                    0.26f,
                                    0.40f
                                )
                                statusBanner = if (refreshed) {
                                    "${powerKind.label} refreshed to ${"%.0f".format(powerKind.durationSeconds)}s! ${powerKind.shortEffect}!"
                                } else {
                                    "${powerKind.label}! ${powerKind.shortEffect}!"
                                }
                            }
                            PickupKind.SKY_RING -> {
                                val gain = awardCoins(14L * multiplier)
                                awardScore(180L)
                                rollMomentum = (rollMomentum + 0.45f).coerceAtMost(2.55f)
                                feverCharge = (feverCharge + 0.24f).coerceAtMost(1f)
                                playerVelY = maxOf(playerVelY, 340f)
                                SoundEngine.play(SoundEffect.DASH_BURST)
                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.25f, 0.34f)
                                addCallout("SKY RING! +${gain}c", GoldCoin, 0.26f, 0.34f)
                                statusBanner = "SKY RING BOOST! +${gain}c & Speed Surge!"
                            }
                            PickupKind.JELLY_SPRING -> {
                                playerVelY = 890f
                                playerNormY = 12f
                                jumpsUsed = 1
                                wasAirborne = true
                                rollMomentum = (rollMomentum + 0.22f).coerceAtMost(2.45f)
                                awardScore(60L)
                                SoundEngine.play(SoundEffect.CARE_PLAY)
                                ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.24f, 0.72f)
                                addCallout("JELLY BOUNCE!", Color(0xFFF472B6), 0.24f, 0.60f)
                                statusBanner = "JELLY SPRING! Hold Dive on the way down!"
                            }
                            PickupKind.BERRY_FOOD -> {
                                hungerGained += 8L
                                awardScore(45L)
                                SoundEngine.play(SoundEffect.CARE_FEED)
                                addCallout("+8 HUNGER", CoralPop, 0.24f, 0.56f)
                                statusBanner = "Yum Berry! +8 Hunger Care for ${activePet.name}!"
                            }
                            PickupKind.SOAP_BUBBLE -> {
                                hygieneGained += 8L
                                awardScore(45L)
                                SoundEngine.play(SoundEffect.CARE_BATH)
                                addCallout("+8 HYGIENE", CyanPulse, 0.24f, 0.56f)
                                statusBanner = "Bubble Pop! +8 Hygiene Care for ${activePet.name}!"
                            }
                            PickupKind.HAPPY_STAR -> {
                                happinessGained += 10L
                                feverCharge = (feverCharge + 0.18f).coerceAtMost(1f)
                                awardScore(65L)
                                SoundEngine.play(SoundEffect.CARE_PLAY)
                                addCallout("+10 HAPPY!", MintGlow, 0.24f, 0.54f)
                                statusBanner = "Happy Star! +10 Happiness & Fever Charge!"
                            }
                            PickupKind.PET_CAPSULE -> {
                                val spId = c.speciesRewardId ?: pickCapsuleSpecies()
                                caughtCapsuleSpecies.add(spId)
                                val spName = GameCatalog.getSpecies(spId).name
                                awardScore(250L)
                                hapticTap()
                                SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.35f, 0.55f)
                                addCallout("UNLOCKED: $spName!", VioletPrism, 0.3f, 0.42f)
                                statusBanner = "CAUGHT CAPSULE: $spName Unlocked!"
                            }
                        }
                    }
                    if (c.collected || c.x < -0.12f) {
                        pickups.removeAt(i)
                    }
                }

                // Move & Collide Obstacles: hitting ANY obstacle ends the run and loses points!
                for (i in hazards.indices.reversed()) {
                    val h = hazards[i]
                    h.x -= speed * dt
                    val ducking = isSliding && h.kind == RolloHazardKind.OVERHEAD
                    if (!h.smashed && h.lane == playerLane && abs(h.x - playerX) < (h.width / 2f + 0.02f) && playerNormY < h.height && !ducking) {
                        if (h.kind == RolloHazardKind.BOUNCE) {
                            playerVelY = 1100f
                            playerNormY = max(playerNormY, h.height + 8f)
                            h.smashed = true
                            awardScore(25L)
                            ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.24f, 0.60f)
                            SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                            addCallout("BOUNCE! +25", MintGlow, 0.26f, 0.56f)
                            continue
                        }
                        if (starShieldActive) {
                            // Star Shield invincibility: plow straight through the obstacle
                            h.smashed = true
                            val smashBonus = awardScore(PowerUpEffects.INVINCIBLE_SMASH_SCORE)
                            awardCoins(2L)
                            feverCharge = (feverCharge + 0.08f).coerceAtMost(1f)
                            ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.24f, 0.60f)
                            SoundEngine.play(SoundEffect.ABILITY_CANDY_BLAST)
                            addCallout("STAR SHIELD SMASH! +$smashBonus", Color(0xFF22D3EE), 0.26f, 0.56f)
                            statusBanner = "STAR SHIELD! Obstacle smashed — keep rolling!"
                        } else {
                            val lostPts = (score * 0.25f).toLong().coerceAtLeast(50L)
                            score = (score - lostPts).coerceAtLeast(0L)
                            lastLostPoints = lostPts
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.24f, 0.68f)
                            addCallout("HIT! -${lostPts} PTS", CoralPop, 0.26f, 0.56f)
                            statusBanner = "HIT OBSTACLE! -${lostPts} pts • Game Over!"
                                                         hapticTap()
                             finishAndSaveRun(victoryBank = false)
                            break
                        }
                    }
                    if (!h.passed && !h.smashed && h.lane == playerLane && h.x < playerX - (h.width / 2f + 0.02f)) {
                        h.passed = true
                        nearMisses++
                        val nm = awardScore(30L + nearMisses.coerceAtMost(10) * 5L)
                        feverCharge = (feverCharge + 0.02f).coerceAtMost(1f)
                        if (nearMisses % 3 == 0) {
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.24f, 0.62f)
                            addCallout("NEAR MISS x$nearMisses! +$nm", MintGlow, 0.26f, 0.60f)
                        }
                    }
                    if (h.smashed || h.x < -0.15f) {
                        hazards.removeAt(i)
                    }
                }
            }
        }
    }

    val spanMeters = (nextLevelGoalMeters - levelStartMeters).coerceAtLeast(1L)
    val metersToGate = (nextLevelGoalMeters - distanceMeters).coerceIn(0L, spanMeters)
    val levelGateProgress = (1f - metersToGate.toFloat() / spanMeters.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth()) {
            // Top Rollo HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (runnerState == RunnerState.RUNNING) "${currentZone.biomeName} • ${currentZone.name}" else "Rollo Rush • Lv.${stageLevel.levelNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${distanceMeters}m • Gate ${metersToGate}m • Rolls: $bonusRolls • Best: ${profile.bestRolloScore}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPulse,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(color = GoldCoin.copy(alpha = 0.22f), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = "$score pts • +${coinsCollected}c",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldCoin,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Inline Rollo Care + Level Picker + Power Juices + Capsule Unlocks (when not mid-roll)
            if (runnerState != RunnerState.RUNNING) {
                Spacer(Modifier.height(6.dp))
                // Meta content is capped so the arena keeps most of a small phone: the hub
                // scrolls inside this band instead of squeezing the playfield to nothing.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.42f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                lastRunSummary?.let { summary ->
                    RolloRunSummaryCard(summary)
                }
                RolloCareerStrip(
                    bestDistanceMeters = bestDistance,
                    bestScore = careerBestScore,
                    totalRuns = totalRuns,
                    dailyModifier = todayModifier,
                    dailyDone = dailyDone,
                    reduceMotion = reduceMotion,
                    hapticsEnabled = hapticsEnabled,
                    tipsSeen = tipsSeen,
                    onToggleReduceMotion = {
                        reduceMotion = it
                        progressStore.reduceMotion = it
                    },
                    onToggleHaptics = {
                        hapticsEnabled = it
                        progressStore.hapticsEnabled = it
                    },
                    onDismissTips = {
                        tipsSeen = true
                        progressStore.tipsSeen = true
                    },
                    onOpenOrbGuide = { showOrbGuide = true }
                )
                if (showOrbGuide) {
                    OrbGuideDialog(onDismiss = { showOrbGuide = false })
                }
                RolloHubCareAndUnlockStrip(
                    profile = profile,
                    pets = pets,
                    activePet = activePet,
                    puffleState = puffleState,
                    petWellCaredFor = petWellCaredFor,
                    currentLevel = currentLevel,
                    clearedLevels = clearedLevels,
                    activeJuices = activeJuices,
                    onSelectLevel = onSelectLevel,
                    onTogglePowerJuice = onTogglePowerJuice,
                    selectedTrail = selectedTrail,
                    bestDistance = bestDistance,
                    onSelectTrail = { selectedTrail = it },
                    onSelectPet = onSelectPet,
                    onCareAction = onCareAction,
                    onCrackMysteryCapsule = onCrackMysteryCapsule,
                    onEnterSanctuary = onEnterSanctuary,
                    onOpenShop = onOpenShop
                )
                }
            } else {
                // Live Fever + Endless End-of-Level Bounce Gate Tracker during Run
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (feverTimer > 0f) "FEVER 3x!" else "FEVER",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (feverTimer > 0f) GoldCoin else VioletPrism
                    )
                    LinearProgressIndicator(
                        progress = { if (feverTimer > 0f) (feverTimer / 6.0f).coerceIn(0f, 1f) else feverCharge.coerceIn(0f, 1f) },
                        color = if (feverTimer > 0f) GoldCoin else VioletPrism,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = "${"%.1f".format(rollMomentum)}x",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (rollMomentum >= 1.5f) GoldCoin else MintGlow
                    )
                    Surface(
                        color = currentZone.ridgeAccent.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Lv.${stageLevel.levelNumber} Gate ${metersToGate}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { levelGateProgress },
                    color = currentZone.ridgeAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp))
                )
                if (activePowerUps.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(activePowerUps, key = { it.name }) { powerKind ->
                            val pCol = Color(GeneticsEngine.parseHexSafe(powerKind.accentHex))
                            Surface(
                                color = pCol.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, pCol.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("rollo_powerup_${powerKind.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(pCol)
                                    )
                                    Text(
                                        text = "${powerKind.hudLabel} ${"%.1f".format(powerTimers.remainingSeconds(powerKind))}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Interactive Rolling Hills Arena (Left/Center Press & Hold = Dive & Roll • Right Tap = Jump!)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Brush.verticalGradient(
                            if (feverTimer > 0f) listOf(Color(0xFF3B0764), Color(0xFF1D4ED8))
                            else {
                                val na = nightAmount(dayNightPhase)
                                val nightTop = Color(0xFF0B1026)
                                val nightBottom = Color(0xFF1E1B4B)
                                listOf(
                                    lerp(currentZone.skyTop, nightTop, na),
                                    lerp(currentZone.skyBottom, nightBottom, na)
                                )
                            }
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .pointerInput(runnerState) {
                        detectTapGestures(
                            onPress = { offset ->
                                if (runnerState == RunnerState.RUNNING) {
                                    if (offset.x > size.width * 0.66f) {
                                        triggerJump()
                                    } else {
                                        isHoldingDive = true
                                        tryAwaitRelease()
                                        isHoldingDive = false
                                    }
                                }
                            }
                        )
                    }
                    .pointerInput(runnerState) {
                        detectDragGestures(
                            onDragStart = { dragAccum = 0f; verticalDragAccum = 0f; laneSwipeConsumed = false },
                            onDragEnd = { dragAccum = 0f; verticalDragAccum = 0f; laneSwipeConsumed = false },
                            onDragCancel = { dragAccum = 0f; verticalDragAccum = 0f; laneSwipeConsumed = false }
                        ) { change, dragAmount ->
                            if (runnerState == RunnerState.RUNNING && !laneSwipeConsumed) {
                                dragAccum += dragAmount.x
                                verticalDragAccum += dragAmount.y
                                if (dragAccum > 60f) {
                                    playerLane = (playerLane + 1).coerceAtMost(1)
                                    laneSwipeConsumed = true
                                } else if (dragAccum < -60f) {
                                    playerLane = (playerLane - 1).coerceAtLeast(-1)
                                    laneSwipeConsumed = true
                                } else if (verticalDragAccum > 60f && playerNormY <= 0f) {
                                    isSliding = true
                                    slideTimer = 0.7f
                                    laneSwipeConsumed = true
                                }
                            }
                            change.consume()
                        }
                    }
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
                val groundBaseY = heightPx * 0.72f + cameraElevation

                Image(
                    painter = painterResource(id = R.drawable.game_backdrop),
                    contentDescription = "Candy-fantasy Rollo Rush backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.35f)
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val na = if (feverTimer > 0f) 0f else nightAmount(dayNightPhase)
                    // Twinkling sky stars & rolling clouds
                    for (s in 0..10) {
                        val sx = ((s * 0.19f + 0.08f - (worldScroll * 0.04f) % 1f) + 1f) % 1f * size.width
                        val sy = (0.10f + (s % 4) * 0.08f) * size.height
                        val starAlpha = (0.30f + 0.55f * nightAmount(dayNightPhase)).coerceIn(0.2f, 0.85f)
                        drawCircle(Color.White.copy(alpha = starAlpha), radius = if (s % 2 == 0) 2.5f else 1.5f, center = Offset(sx, sy))
                    }
                    val cloudScreenY = groundBaseY - 210f
                    if (cloudScreenY > -40f) {
                        for (c in 0..4) {
                            val cx = (((c * 0.28f - (worldScroll * 0.14f) % 1.4f) + 1.4f) % 1.4f - 0.2f) * size.width
                            val cy = cloudScreenY + (c % 2) * 26f
                            drawOval(
                                color = Color.White.copy(alpha = 0.22f),
                                topLeft = Offset(cx - 55f, cy - 18f),
                                size = Size(110f, 36f)
                            )
                            drawCircle(Color.White.copy(alpha = 0.22f), 22f, Offset(cx - 18f, cy - 12f))
                            drawCircle(Color.White.copy(alpha = 0.22f), 26f, Offset(cx + 16f, cy - 10f))
                        }
                    }

                    // Aurora parallax mountains background
                    val mountainPath = Path().apply {
                        moveTo(0f, groundBaseY)
                        for (s in 0..9) {
                            val mx = s * (size.width / 9f)
                            val my = groundBaseY - 78f - abs(sin((s + worldScroll * 0.26f).toDouble())).toFloat() * 76f
                            lineTo(mx, my)
                        }
                        lineTo(size.width, groundBaseY)
                        close()
                    }
                    drawPath(mountainPath, color = lerp(currentZone.mountainColor, Color(0xFF1E1B4B), na).copy(alpha = 0.78f))

                    // Rolling Candy-Snow Hills Foreground
                    val hillPath = Path().apply {
                        moveTo(0f, size.height)
                        val steps = 36
                        for (i in 0..steps) {
                            val nx = i.toFloat() / steps
                            val px = nx * size.width
                            val py = groundBaseY + hillHeightPx(worldScroll, nx)
                            lineTo(px, py)
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(
                        hillPath,
                        brush = Brush.verticalGradient(
                            if (feverTimer > 0f) listOf(Color(0xFFF472B6), Color(0xFF7C3AED))
                            else listOf(
                                lerp(currentZone.hillTop, Color(0xFF1E3A8A), na),
                                lerp(currentZone.hillBottom, Color(0xFF312E81), na)
                            )
                        )
                    )
                    val crestPath = Path().apply {
                        val steps = 36
                        for (i in 0..steps) {
                            val nx = i.toFloat() / steps
                            val px = nx * size.width
                            val py = groundBaseY + hillHeightPx(worldScroll, nx)
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                    }
                    drawPath(
                        crestPath,
                        color = if (feverTimer > 0f) GoldCoin else lerp(currentZone.ridgeAccent, Color(0xFF818CF8), na),
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )

                    // Checkered End-of-Level Bounce Gate (approaching within last 90m before endless bounce-over!)
                    if (runnerState == RunnerState.RUNNING && metersToGate in 0L..90L) {
                        val gateNormX = 0.22f + (metersToGate / 90f) * 0.88f
                        val gx = gateNormX * size.width
                        val gy = groundBaseY + hillHeightPx(worldScroll, gateNormX.coerceIn(0f, 1f))
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(GoldCoin, Color(0xFFEC4899), currentZone.ridgeAccent)
                            ),
                            topLeft = Offset(gx - 11f, gy - 148f),
                            size = Size(22f, 148f)
                        )
                        drawCircle(
                            color = GoldCoin,
                            radius = 22f,
                            center = Offset(gx, gy - 156f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 28f,
                            center = Offset(gx, gy - 156f),
                            style = Stroke(width = 3.5f)
                        )
                    }

                    // Arcade Speed Lines
                    if (runnerState == RunnerState.RUNNING && (rollMomentum > 1.45f || dashTimer > 0f || feverTimer > 0f || isPowerSpeedSurge)) {
                        val lineCount = if (feverTimer > 0f || dashTimer > 0f || isPowerSpeedSurge) 9 else 5
                        for (l in 0 until lineCount) {
                            val ly = (0.14f + l * 0.09f) * size.height
                            val lx = ((l * 0.27f - (worldScroll * 1.9f) % 1f) + 1f) % 1f * size.width
                            drawLine(
                                color = Color.White.copy(alpha = 0.24f),
                                start = Offset(lx, ly),
                                end = Offset(lx + 72f, ly),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Elevator platform during descent into the mini-game
                    if (runnerState == RunnerState.ELEVATOR) {
                        val px = 0.22f * size.width
                        val py = groundBaseY + hillHeightPx(worldScroll, 0.22f) - playerNormY - ELEVATOR_PLATFORM_Y_OFFSET
                        drawRect(
                            color = Color(0xFF94A3B8).copy(alpha = 0.85f),
                            topLeft = Offset(px - ELEVATOR_PLATFORM_HALF, py + ELEVATOR_PLATFORM_Y_OFFSET),
                            size = Size(ELEVATOR_PLATFORM_HALF * 2f, ELEVATOR_PLATFORM_HEIGHT)
                        )
                        drawRect(
                            color = Color(0xFF64748B),
                            topLeft = Offset(px - ELEVATOR_PLATFORM_HALF, py + ELEVATOR_PLATFORM_Y_OFFSET + ELEVATOR_PLATFORM_HEIGHT),
                            size = Size(ELEVATOR_PLATFORM_HALF * 2f, ELEVATOR_PLATFORM_BASE)
                        )
                    }

                    // Rainbow Speed Trail behind Puffle
                    trailPoints.forEachIndexed { idx, (tx, ty) ->
                        val alpha = ((1f - idx / 16f) * if (feverTimer > 0f) 0.80f else 0.48f).coerceIn(0f, 1f)
                        val ptColor = if (feverTimer > 0f) {
                            listOf(CoralPop, GoldCoin, MintGlow, CyanPulse, VioletPrism)[idx % 5]
                        } else {
                            trailPalette[idx % trailPalette.size]
                        }
                        drawCircle(
                            color = ptColor.copy(alpha = alpha),
                            radius = (19f - idx * 1.0f).coerceAtLeast(4f),
                            center = Offset(tx * size.width, groundBaseY + hillHeightPx(worldScroll, tx) - ty - 26f)
                        )
                    }

                    // Pickups: Coins, Power Juices, Roll Charges, Care Items, Springs, Sky Rings & Capsules
                    pickups.forEach { item ->
                        val cx = item.x * size.width
                        val cy = groundBaseY + hillHeightPx(worldScroll, item.x) - item.y - 26f
                        when (item.kind) {
                            PickupKind.COIN -> {
                                drawCircle(Color(0xFFFDE68A), 13f, Offset(cx, cy))
                                drawCircle(Color.White.copy(alpha = 0.65f), 4.5f, Offset(cx - 4f, cy - 4f))
                            }
                            PickupKind.STAR_GEM -> {
                                drawCircle(Color(0xFFF472B6), 17f, Offset(cx, cy))
                                drawCircle(Color.White.copy(alpha = 0.72f), 6f, Offset(cx - 4f, cy - 4f))
                            }
                            PickupKind.POWER_UP -> {
                                val pKind = item.powerUp ?: PowerUpKind.SPEED_SURGE
                                val pCol = Color(GeneticsEngine.parseHexSafe(pKind.accentHex))
                                val pulse = 0.5f + 0.5f * sin((worldScroll * 6.0f).toDouble()).toFloat()
                                drawCircle(pCol.copy(alpha = 0.20f + pulse * 0.18f), 31f + pulse * 5f, Offset(cx, cy))
                                drawCircle(pCol, 19f, Offset(cx, cy))
                                drawCircle(Color.White.copy(alpha = 0.85f), 19f, Offset(cx, cy), style = Stroke(width = 3f))
                                when (pKind) {
                                    PowerUpKind.SPEED_SURGE -> {
                                        val bolt = Path().apply {
                                            moveTo(cx + 3f, cy - 13f)
                                            lineTo(cx - 8f, cy + 1f)
                                            lineTo(cx - 1f, cy + 1f)
                                            lineTo(cx - 4f, cy + 13f)
                                            lineTo(cx + 9f, cy - 3f)
                                            lineTo(cx + 1f, cy - 3f)
                                            close()
                                        }
                                        drawPath(bolt, Color(0xFF0B1020))
                                    }
                                    PowerUpKind.COIN_MAGNET -> {
                                        drawArc(
                                            color = Color(0xFF0B1020),
                                            startAngle = 180f,
                                            sweepAngle = 180f,
                                            useCenter = false,
                                            topLeft = Offset(cx - 11f, cy - 10f),
                                            size = Size(22f, 22f),
                                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                                        )
                                        drawRect(
                                            color = Color(0xFF0B1020),
                                            topLeft = Offset(cx - 11f, cy),
                                            size = Size(6f, 9f)
                                        )
                                        drawRect(
                                            color = Color(0xFF0B1020),
                                            topLeft = Offset(cx + 5f, cy),
                                            size = Size(6f, 9f)
                                        )
                                    }
                                    PowerUpKind.STAR_SHIELD -> {
                                        val star = Path().apply {
                                            for (sIdx in 0 until 10) {
                                                val angleRad = (-90f + sIdx * 36f) * PI.toFloat() / 180f
                                                val radius = if (sIdx % 2 == 0) 12.5f else 5.4f
                                                val sx = cx + radius * kotlin.math.cos(angleRad)
                                                val sy = cy + radius * sin(angleRad)
                                                if (sIdx == 0) moveTo(sx, sy) else lineTo(sx, sy)
                                            }
                                            close()
                                        }
                                        drawPath(star, Color(0xFF0B1020))
                                    }
                                    PowerUpKind.SCORE_PRISM -> {
                                        val diamond = Path().apply {
                                            moveTo(cx, cy - 13f)
                                            lineTo(cx + 10f, cy)
                                            lineTo(cx, cy + 13f)
                                            lineTo(cx - 10f, cy)
                                            close()
                                        }
                                        drawPath(diamond, Color(0xFF0B1020))
                                        drawCircle(Color(0xFFA855F7), 4f, Offset(cx, cy))
                                    }
                                    PowerUpKind.GOLD_RUSH -> {
                                        drawCircle(Color(0xFF0B1020), 7f, Offset(cx - 5f, cy + 5f))
                                        drawCircle(Color(0xFFFBBF24), 5f, Offset(cx + 5f, cy - 4f))
                                        drawCircle(
                                            Color(0xFF0B1020),
                                            5f,
                                            Offset(cx + 5f, cy - 4f),
                                            style = Stroke(width = 2f)
                                        )
                                    }
                                    PowerUpKind.SUPER_BOUNCE -> {
                                        for (chevron in 0..1) {
                                            val chevronY = cy + 1f + chevron * 9f
                                            val chevronPath = Path().apply {
                                                moveTo(cx - 9f, chevronY)
                                                lineTo(cx, chevronY - 9f)
                                                lineTo(cx + 9f, chevronY)
                                            }
                                            drawPath(
                                                chevronPath,
                                                Color(0xFF0B1020),
                                                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                                            )
                                        }
                                    }
                                }
                            }
                            PickupKind.POWER_JUICE -> {
                                val jCol = Color(GeneticsEngine.parseHexSafe((item.juiceReward ?: PowerJuice.TURBO_BERRY).accentHex))
                                drawCircle(jCol.copy(alpha = 0.34f), 26f, Offset(cx, cy))
                                drawRoundRect(
                                    color = jCol,
                                    topLeft = Offset(cx - 12f, cy - 17f),
                                    size = Size(24f, 32f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                                )
                                drawRect(
                                    color = Color.White,
                                    topLeft = Offset(cx - 6f, cy - 22f),
                                    size = Size(12f, 6f)
                                )
                                drawCircle(Color.White.copy(alpha = 0.85f), 4f, Offset(cx - 4f, cy - 5f))
                            }
                            PickupKind.ROLL_CHARGE -> {
                                drawCircle(CyanPulse.copy(alpha = 0.36f), 24f, Offset(cx, cy))
                                drawCircle(CyanPulse, 16f, Offset(cx, cy), style = Stroke(width = 5f))
                                drawCircle(GoldCoin, 9f, Offset(cx, cy))
                            }
                            PickupKind.SKY_RING -> {
                                drawOval(
                                    color = GoldCoin,
                                    topLeft = Offset(cx - 18f, cy - 30f),
                                    size = Size(36f, 60f),
                                    style = Stroke(width = 7f)
                                )
                                drawOval(
                                    color = CyanPulse.copy(alpha = 0.65f),
                                    topLeft = Offset(cx - 12f, cy - 23f),
                                    size = Size(24f, 46f),
                                    style = Stroke(width = 3f)
                                )
                            }
                            PickupKind.JELLY_SPRING -> {
                                val baseHy = groundBaseY + hillHeightPx(worldScroll, item.x)
                                drawOval(
                                    color = Color(0xFFF472B6),
                                    topLeft = Offset(cx - 24f, baseHy - 22f),
                                    size = Size(48f, 24f)
                                )
                                drawOval(
                                    color = Color.White.copy(alpha = 0.55f),
                                    topLeft = Offset(cx - 16f, baseHy - 18f),
                                    size = Size(20f, 8f)
                                )
                            }
                            PickupKind.BERRY_FOOD -> {
                                drawCircle(CoralPop, 16f, Offset(cx, cy))
                                drawCircle(MintGlow, 6f, Offset(cx, cy - 15f))
                            }
                            PickupKind.SOAP_BUBBLE -> {
                                drawCircle(CyanPulse.copy(alpha = 0.45f), 17f, Offset(cx, cy))
                                drawCircle(Color.White, 17f, Offset(cx, cy), style = Stroke(width = 3f))
                            }
                            PickupKind.HAPPY_STAR -> {
                                drawCircle(MintGlow, 17f, Offset(cx, cy))
                                drawCircle(Color.White, 7f, Offset(cx, cy))
                            }
                            PickupKind.PET_CAPSULE -> {
                                drawCircle(VioletPrism, 23f, Offset(cx, cy))
                                drawArc(
                                    color = GoldCoin,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = true,
                                    topLeft = Offset(cx - 23f, cy - 23f),
                                    size = Size(46f, 46f)
                                )
                                drawCircle(Color.White, 23f, Offset(cx, cy), style = Stroke(width = 3.5f))
                                drawCircle(Color.White, 7f, Offset(cx, cy))
                            }
                        }
                    }

                    // Subtle lane indicators for readability
                    for (l in -1..1) {
                        val lx = (0.22f + l * 0.18f) * size.width
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = Offset(lx, 0f),
                            end = Offset(lx, size.height),
                            strokeWidth = 2f
                        )
                    }

                    // Hazards (Spikes & Breakable Candy Crates)
                    hazards.forEach { hz ->
                        val hx = hz.x * size.width + hz.lane * size.width * 0.18f
                        val hy = groundBaseY + hillHeightPx(worldScroll, hz.x)
                        when (hz.kind) {
                            RolloHazardKind.CRATE -> {
                                drawRect(
                                    color = Color(0xFFC4B5FD),
                                    topLeft = Offset(hx - 24f, hy - hz.height),
                                    size = Size(48f, hz.height)
                                )
                                drawRect(
                                    color = Color.White.copy(alpha = 0.60f),
                                    topLeft = Offset(hx - 24f, hy - hz.height),
                                    size = Size(48f, hz.height),
                                    style = Stroke(width = 3f)
                                )
                                drawLine(
                                    color = Color(0xFFFDE047).copy(alpha = 0.8f),
                                    start = Offset(hx - 20f, hy - hz.height + 4f),
                                    end = Offset(hx + 20f, hy - 4f),
                                    strokeWidth = 3f
                                )
                            }
                            RolloHazardKind.SPIKE -> {
                                val spike = Path().apply {
                                    moveTo(hx - 21f, hy)
                                    lineTo(hx, hy - hz.height)
                                    lineTo(hx + 21f, hy)
                                    close()
                                }
                                drawPath(spike, color = Color(0xFFF9A8D4))
                                drawPath(spike, color = Color.White.copy(alpha = 0.35f), style = Stroke(width = 2f))
                            }
                            RolloHazardKind.ENEMY -> {
                                drawRoundRect(
                                    color = Color(0xFFFF8A8A),
                                    topLeft = Offset(hx - 22f, hy - hz.height),
                                    size = Size(44f, hz.height),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                                )
                                drawCircle(Color.White, 6f, Offset(hx - 8f, hy - hz.height + 12f))
                                drawCircle(Color(0xFF3B2F5C), 3f, Offset(hx - 8f, hy - hz.height + 12f))
                            }
                            RolloHazardKind.BOUNCE -> {
                                drawRoundRect(
                                    color = Color(0xFF7DD3A8),
                                    topLeft = Offset(hx - 26f, hy - hz.height),
                                    size = Size(52f, hz.height),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.7f),
                                    start = Offset(hx - 18f, hy - hz.height + 6f),
                                    end = Offset(hx + 18f, hy - hz.height + 6f),
                                    strokeWidth = 3f
                                )
                            }
                            RolloHazardKind.SLIME -> {
                                drawRoundRect(
                                    color = Color(0xFF86EFAC).copy(alpha = 0.85f),
                                    topLeft = Offset(hx - 24f, hy - hz.height),
                                    size = Size(48f, hz.height),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f)
                                )
                                drawCircle(
                                    color = Color(0xFF22C55E).copy(alpha = 0.6f),
                                    radius = 6f,
                                    center = Offset(hx, hy - hz.height / 2f)
                                )
                            }
                            RolloHazardKind.OVERHEAD -> {
                                // Hanging bar you must slide under
                                drawRoundRect(
                                    color = Color(0xFFFBBF24).copy(alpha = 0.85f),
                                    topLeft = Offset(hx - 40f, hy - hz.height),
                                    size = Size(80f, 14f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.5f),
                                    start = Offset(hx - 36f, hy - hz.height + 7f),
                                    end = Offset(hx + 36f, hy - hz.height + 7f),
                                    strokeWidth = 2f
                                )
                                // Slide telegraph: pulse a downward chevron while approaching
                                if (hx < widthPx * 0.92f) {
                                    val pulse = if (reduceMotion) 0.6f else (0.45f + 0.35f * abs(sin(worldScroll * 5f + hx)))
                                    val warnY = hy - hz.height - 20f
                                    val warn = Path().apply {
                                        moveTo(hx - 12f, warnY - 10f)
                                        lineTo(hx + 12f, warnY - 10f)
                                        lineTo(hx, warnY + 2f)
                                        close()
                                    }
                                    drawPath(warn, color = Color(0xFFFDE68A).copy(alpha = pulse))
                                }
                            }
                        }
                    }
                }

                // Rolling Puffle Sprite riding the curve
                val puffleSizeDp = 70.dp
                val puffleSizePx = with(LocalDensity.current) { puffleSizeDp.toPx() }
                val slopeAngleDeg = (atan((hillSlope(worldScroll, 0.22f) / 140f).toDouble()) * (180.0 / PI)).toFloat()
                val idleBob = if (runnerState == RunnerState.RUNNING) 0f else abs(sin(worldScroll * 3.2f)) * 18f
                val diveTuckOffset = if (isHoldingDive && runnerState == RunnerState.RUNNING) 6f else 0f
                val playerPxX = widthPx * (0.22f + playerLane * 0.18f) - puffleSizePx / 2f
                val playerPxY = groundBaseY + hillHeightPx(worldScroll, 0.22f) - playerNormY - idleBob - puffleSizePx * 0.84f + diveTuckOffset + if (isSliding) 18f else 0f
                val squash = (1f - (playerVelY / 900f).coerceIn(-0.25f, 0.25f)).coerceIn(0.75f, 1.25f)
                val stretch = (1f + (playerVelY / 900f).coerceIn(-0.25f, 0.25f)).coerceIn(0.75f, 1.25f)

                Box(
                    modifier = Modifier
                        .offset { IntOffset(playerPxX.roundToInt(), playerPxY.roundToInt()) }
                        .size(puffleSizeDp)
                        .shadow(8.dp, CircleShape)
                        .graphicsLayer(scaleX = if (isSliding) 1.35f else stretch, scaleY = if (isSliding) 0.55f else squash),
                    contentAlignment = Alignment.Center
                ) {
                    if (shieldReady || feverTimer > 0f || isPowerInvincible || (isHoldingDive && rollMomentum > 1.3f)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val auraCol = when {
                                feverTimer > 0f -> GoldCoin
                                isPowerInvincible -> Color.White
                                isHoldingDive -> MintGlow
                                else -> CyanPulse
                            }
                            drawCircle(auraCol.copy(alpha = 0.30f), size.minDimension * 0.56f)
                            drawCircle(auraCol, size.minDimension * 0.56f, style = Stroke(width = 4f))
                        }
                    }
                    // Round fluffy Sprite Puffle avatar (pastel candy-fantasy re-skin)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.34f
                        // Fluffy body
                        drawCircle(Color(0xFFFFB7D5), r, Offset(cx, cy))
                        drawCircle(Color(0xFFFFD6E7), r * 0.72f, Offset(cx - r * 0.18f, cy - r * 0.22f))
                        // Ears / tufts
                        drawCircle(Color(0xFFFFB7D5), r * 0.28f, Offset(cx - r * 0.72f, cy - r * 0.55f))
                        drawCircle(Color(0xFFFFB7D5), r * 0.28f, Offset(cx + r * 0.72f, cy - r * 0.55f))
                        // Eyes
                        drawCircle(Color.White, r * 0.22f, Offset(cx - r * 0.32f, cy - r * 0.08f))
                        drawCircle(Color.White, r * 0.22f, Offset(cx + r * 0.32f, cy - r * 0.08f))
                        drawCircle(Color(0xFF3B2F5C), r * 0.11f, Offset(cx - r * 0.32f, cy - r * 0.08f))
                        drawCircle(Color(0xFF3B2F5C), r * 0.11f, Offset(cx + r * 0.32f, cy - r * 0.08f))
                        drawCircle(Color.White, r * 0.05f, Offset(cx - r * 0.28f, cy - r * 0.14f))
                        drawCircle(Color.White, r * 0.05f, Offset(cx + r * 0.36f, cy - r * 0.14f))
                        // Blush
                        drawCircle(Color(0xFFFF8FB1).copy(alpha = 0.55f), r * 0.16f, Offset(cx - r * 0.55f, cy + r * 0.18f))
                        drawCircle(Color(0xFFFF8FB1).copy(alpha = 0.55f), r * 0.16f, Offset(cx + r * 0.55f, cy + r * 0.18f))
                        // Leaf on head
                        drawCircle(Color(0xFF7DD3A8), r * 0.14f, Offset(cx, cy - r * 0.92f))
                    }
                }

                // Floating Arcade Popups
                callouts.forEach { pop ->
                    val px = (pop.normX * widthPx).roundToInt()
                    val py = (pop.normY * heightPx).roundToInt()
                    Text(
                        text = pop.text,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = pop.color,
                        modifier = Modifier
                            .offset { IntOffset(px, py) }
                            .alpha(pop.life.coerceIn(0f, 1f))
                    )
                }

                // Status banner inside track
                Surface(
                    color = Color.Black.copy(alpha = 0.52f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp, start = 12.dp, end = 12.dp)
                ) {
                    Text(
                        text = statusBanner,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                if (runnerState != RunnerState.RUNNING) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.50f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
                            border = BorderStroke(1.5.dp, CyanPulse),
                            modifier = Modifier.padding(18.dp).widthIn(max = 390.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val titleScale = rememberInfiniteTransition(label = "titlePulse").animateFloat(
                                    initialValue = 1f,
                                    targetValue = 1.06f,
                                    animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse)
                                ).value
                                Text(
                                    text = when (runnerState) {
                                        RunnerState.READY -> "Endless Rollo • Lv.${currentLevel.levelNumber}"
                                        RunnerState.ELEVATOR -> "Descending..."
                                        else -> "Endless Run Complete!"
                                    },
                                    style = MaterialTheme.typography.headlineSmall,
                                    modifier = Modifier.graphicsLayer(scaleX = titleScale, scaleY = titleScale)
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.puffle_mascot),
                                    contentDescription = "Rollo mascot",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(96.dp)
                                )
                                if (runnerState == RunnerState.FINISHED) {
                                    if (lastLostPoints > 0L) {
                                        Text(
                                            text = "Obstacle Hit! Lost -$lastLostPoints pts",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CoralPop
                                        )
                                    }
                                    Text(
                                        "Score: $score (${distanceMeters}m • $levelsClearedInRun Gates) • +${coinsCollected.coerceAtLeast(12L)}c",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldCoin
                                    )
                                    if (powerUpsCollected > 0) {
                                        Text(
                                            "Power-Up Orbs: $powerUpsCollected collected",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CyanPulse
                                        )
                                    }
                                    if (hungerGained > 0 || hygieneGained > 0 || happinessGained > 0) {
                                        Text(
                                            "In-Run Pet Care: +${hungerGained} Hunger, +${hygieneGained} Hygiene, +${happinessGained} Happy!",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MintGlow
                                        )
                                    }
                                    if (caughtCapsuleSpecies.isNotEmpty()) {
                                        val unlockedNames = caughtCapsuleSpecies.distinct().joinToString { GameCatalog.getSpecies(it).name }
                                        Text(
                                            "CAPSULE UNLOCK: $unlockedNames!",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = VioletPrism
                                        )
                                    }
                                } else {
                                    val desc = if (runnerState == RunnerState.ELEVATOR) {
                                        "Descending with ${activeJuices.size} power juices armed • ${activePet.name} ready!"
                                    } else {
                                        "Roll endlessly through Biome Levels 1–${GameCatalog.sanctuaryLevels.size}! Bounce off End-of-Level Gates, grab 1 of 6 temporary Power-Up Orbs (speed, magnet, shield, 2x score, super bounce, gold rush), and crack Pet Capsules!"
                                    }
                                    Text(
                                        desc,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (runnerState == RunnerState.ELEVATOR) MintGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (runnerState == RunnerState.ELEVATOR) FontWeight.Bold else null
                                    )
                                }
                                val startInteraction = remember { MutableInteractionSource() }
                                val startPressed by startInteraction.collectIsPressedAsState()
                                val startScale by animateFloatAsState(
                                    targetValue = if (startPressed) 0.96f else 1f,
                                    label = "startScale"
                                )
                                Button(
                                    onClick = {
                                        runnerState = RunnerState.ELEVATOR
                                        elevatorTimer = ELEVATOR_DURATION
                                        playerNormY = ELEVATOR_HEIGHT
                                        playerVelY = 0f
                                        SoundEngine.play(SoundEffect.UI_CONFIRM)
                                    },
                                    enabled = runnerState != RunnerState.ELEVATOR,
                                    interactionSource = startInteraction,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .graphicsLayer(scaleX = startScale, scaleY = startScale)
                                        .testTag("start_rollo_run_button")
                                ) {
                                    Icon(
                                        imageVector = if (runnerState == RunnerState.READY) Icons.Filled.PlayArrow else Icons.Filled.Refresh,
                                        contentDescription = "Start Rollo Rush"
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (runnerState == RunnerState.ELEVATOR) "Descending..." else if (runnerState == RunnerState.READY) "Roll Endless Lv.${currentLevel.levelNumber}!" else "Roll Again!")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Arcade Controls: Hold DIVE & ROLL + JUMP + TURBO/BONUS ROLL + BANK
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = if (isHoldingDive && runnerState == RunnerState.RUNNING) GoldCoin
                    else CyanPulse.copy(alpha = if (runnerState == RunnerState.RUNNING) 0.92f else 0.45f),
                    contentColor = Color(0xFF090D1F),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(54.dp)
                        .pointerInput(runnerState) {
                            detectTapGestures(
                                onPress = {
                                    if (runnerState == RunnerState.RUNNING) {
                                        isHoldingDive = true
                                        SoundEngine.play(SoundEffect.UI_CLICK)
                                        tryAwaitRelease()
                                        isHoldingDive = false
                                    }
                                }
                            )
                        }
                        .testTag("rollo_dive_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Hold to Dive and Roll")
                        Spacer(Modifier.width(4.dp))
                        Text("HOLD DIVE", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { triggerJump() },
                    enabled = runnerState == RunnerState.RUNNING,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f).height(54.dp).testTag("rollo_jump_button")
                ) {
                    Text(if (hasDoubleBounce) "JUMP x2" else "JUMP", style = MaterialTheme.typography.titleSmall)
                }

                Button(
                    onClick = { triggerDash() },
                    enabled = runnerState == RunnerState.RUNNING && (dashCooldown <= 0f || bonusRolls > 0),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VioletPrism,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1.05f).height(54.dp).testTag("rollo_dash_button")
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = "Dash Ability")
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = when {
                            dashCooldown <= 0f -> "TURBO"
                            bonusRolls > 0 -> "ROLL ($bonusRolls)"
                            else -> "${"%.1f".format(dashCooldown)}s"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1
                    )
                }

                if (runnerState == RunnerState.RUNNING) {
                    OutlinedButton(
                        onClick = { finishAndSaveRun(victoryBank = true) },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.height(54.dp).testTag("rollo_bank_button")
                    ) {
                        Text("Bank")
                    }
                }
            }
        }
    }
}

@Composable
private fun RolloHubCareAndUnlockStrip(
    profile: UserProfile,
    pets: List<PetRecord>,
    activePet: PetRecord,
    puffleState: PuffleState,
    petWellCaredFor: Boolean,
    currentLevel: SanctuaryLevel,
    clearedLevels: Set<Int>,
    activeJuices: Set<PowerJuice>,
    selectedTrail: TrailStyle,
    bestDistance: Long,
    onSelectLevel: (Int) -> Unit,
    onTogglePowerJuice: (PowerJuice) -> Unit,
    onSelectTrail: (TrailStyle) -> Unit,
    onSelectPet: (String) -> Unit,
    onCareAction: (PetRecord, CareAction) -> Unit,
    onCrackMysteryCapsule: () -> Unit,
    onEnterSanctuary: () -> Unit,
    onOpenShop: (() -> Unit)? = null
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Switch Pet + Interlevel Sanctuary Portal + Capsule Unlock Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(pets, key = { it.id }) { pet ->
                        val selected = pet.id == activePet.id
                        Surface(
                            onClick = {
                                SoundEngine.playSpeciesVoice(pet.speciesId)
                                onSelectPet(pet.id)
                            },
                            color = if (selected) CyanPulse.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (selected) CyanPulse else Color.Transparent),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(48.dp).testTag("rollo_pet_${pet.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PuffleAvatarCanvas(pet = pet, modifier = Modifier.size(30.dp).clip(CircleShape))
                                Text(pet.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        SoundEngine.play(SoundEffect.DASH_BURST)
                        (onOpenShop ?: onEnterSanctuary)()
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("roll_to_sanctuary_button")
                ) {
                    if (onOpenShop != null) {
                        Icon(Icons.Filled.Storefront, contentDescription = "Open Puffle Shop", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Shop", maxLines = 1)
                    } else {
                        Icon(Icons.Filled.Pets, contentDescription = "Roll to Interlevel Sanctuary", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Levels", maxLines = 1)
                    }
                }

                Button(
                    onClick = {
                        SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                        ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.78f, 0.22f)
                        onCrackMysteryCapsule()
                    },
                    enabled = profile.coins >= 100L,
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrism, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("rollo_crack_capsule_button")
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = "Unlock Pet Capsule", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("100c", maxLines = 1)
                }
            }

            // Starting Biome Level Switcher (Endless progression starts from chosen Level)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(GameCatalog.sanctuaryLevels, key = { it.levelNumber }) { lvl ->
                    val selected = lvl.levelNumber == currentLevel.levelNumber
                    val cleared = lvl.levelNumber in clearedLevels
                    val lvlColor = Color(GeneticsEngine.parseHexSafe(lvl.hillTopHex))
                    FilterChip(
                        selected = selected,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            onSelectLevel(lvl.levelNumber)
                        },
                        leadingIcon = if (cleared) {
                            {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "Cleared",
                                    tint = MintGlow,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else null,
                        label = {
                            Text(
                                "Lv.${lvl.levelNumber} ${lvl.title}",
                                maxLines = 1,
                                color = if (selected) lvlColor else Color.Unspecified
                            )
                        },
                        modifier = Modifier.testTag("rollo_level_chip_${lvl.levelNumber}")
                    )
                }
            }

            // Shared Power Juices Bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Icon(
                        Icons.Filled.LocalDrink,
                        contentDescription = "Power Juices",
                        tint = GoldCoin,
                        modifier = Modifier.size(16.dp)
                    )
                }
                items(PowerJuice.entries, key = { it.name }) { juice ->
                    val active = juice in activeJuices
                    val jColor = Color(GeneticsEngine.parseHexSafe(juice.accentHex))
                    FilterChip(
                        selected = active,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            onTogglePowerJuice(juice)
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(jColor)
                            )
                        },
                        label = { Text(juice.label, maxLines = 1) },
                        modifier = Modifier.testTag("rollo_juice_${juice.name}")
                    )
                }
            }

            // Rolling Trail Style Picker
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TrailPreview(
                            trail = selectedTrail,
                            modifier = Modifier
                                .width(54.dp)
                                .height(16.dp)
                                .testTag("rollo_trail_preview")
                        )
                        Text(
                            "TRAILS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyanPulse
                        )
                    }
                }
                items(TrailStyle.entries, key = { it.name }) { trail ->
                    val active = trail == selectedTrail
                    val unlocked = trail.isUnlocked(bestDistance)
                    val trailColor = Color(GeneticsEngine.parseHexSafe(trail.colorHexes.first()))
                    FilterChip(
                        selected = active,
                        enabled = unlocked,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            onSelectTrail(trail)
                        },
                        leadingIcon = if (unlocked) {
                            {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(trailColor)
                                )
                            }
                        } else {
                            {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = "Unlocks at ${trail.unlockDistanceMeters}m",
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        },
                        label = {
                            Text(
                                if (unlocked) trail.label else "${trail.label} ${trail.unlockDistanceMeters}m",
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("rollo_trail_${trail.name}")
                    )
                }
            }

            // Live Care Meters & Quick Care Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniCarePill("Food ${puffleState.hunger}%", CoralPop, Icons.Filled.Restaurant, "rollo_care_feed", Modifier.weight(1f)) {
                    SoundEngine.play(SoundEffect.CARE_FEED)
                    ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.2f, 0.28f)
                    onCareAction(activePet, CareAction.FEED)
                }
                MiniCarePill("Bath ${puffleState.hygiene}%", CyanPulse, Icons.Filled.WaterDrop, "rollo_care_clean", Modifier.weight(1f)) {
                    SoundEngine.play(SoundEffect.CARE_BATH)
                    ParticleBus.emit(BurstStyle.FROST_BLAST, 0.5f, 0.28f)
                    onCareAction(activePet, CareAction.CLEAN)
                }
                MiniCarePill("Fun ${puffleState.happiness}%", MintGlow, Icons.Filled.Favorite, "rollo_care_play", Modifier.weight(1f)) {
                    SoundEngine.play(SoundEffect.CARE_PLAY)
                    ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.8f, 0.28f)
                    onCareAction(activePet, CareAction.PLAY)
                }
            }

            Text(
                text = if (petWellCaredFor) {
                    "Mood: ${puffleState.moodLabel} (${puffleState.overallWellbeing}%) • +28% Start Speed Bonus!"
                } else {
                    "Mood: ${puffleState.moodLabel} (${puffleState.overallWellbeing}%) • Tap Food / Bath / Fun to boost Speed!"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (petWellCaredFor) MintGlow else GoldCoin
            )
        }
    }
}

@Composable
private fun TrailPreview(trail: TrailStyle, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "${trail.label} trail preview"
        }
    ) {
        val colors = trail.colorHexes.map { Color(GeneticsEngine.parseHexSafe(it)) }
        colors.forEachIndexed { idx, color ->
            val fraction = (idx + 1f) / (colors.size + 1f)
            drawCircle(
                color = color,
                radius = size.height * (0.12f + 0.22f * fraction),
                center = Offset(size.width * fraction, size.height / 2f)
            )
        }
    }
}

@Composable
private fun MiniCarePill(
    label: String,
    accent: Color,
    icon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(48.dp).testTag(tag)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
        }
    }
}

/**
 * End-of-run breakdown: the four things a keeper earned this run plus whether the distance
 * beat the stored career record. Values come from the same [RolloProgress.RunRecord] that is saved.
 */
@Composable
private fun RolloRunSummaryCard(summary: RolloRunSummary) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (summary.isNewBestDistance) GoldCoin.copy(alpha = 0.75f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth().testTag("rollo_run_summary")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "RUN SUMMARY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyanPulse
                )
                if (summary.isNewBestDistance) {
                    Surface(
                        color = GoldCoin.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            "NEW PERSONAL BEST",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldCoin,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RunSummaryStat("Distance", "${summary.distanceMeters}m", CyanPulse, Modifier.weight(1f))
                RunSummaryStat("Score", "%,d".format(summary.score), GoldCoin, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RunSummaryStat("Coins", "+${summary.coinsCollected}", MintGlow, Modifier.weight(1f))
                RunSummaryStat("Capsules", "${summary.capsulesCaught}", VioletPrism, Modifier.weight(1f))
            }

            Text(
                if (summary.isNewBestDistance) {
                    "Career best: ${summary.bestDistanceMeters}m — you just set it!"
                } else {
                    "Career best: ${summary.bestDistanceMeters}m"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RunSummaryStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Career bests, today's daily challenge, comfort toggles and the first-run tips card.
 * Shown only between runs so it never competes with the arena.
 */
@Composable
private fun RolloCareerStrip(
    bestDistanceMeters: Long,
    bestScore: Long,
    totalRuns: Int,
    dailyModifier: DailyModifier,
    dailyDone: Boolean,
    reduceMotion: Boolean,
    hapticsEnabled: Boolean,
    tipsSeen: Boolean,
    onToggleReduceMotion: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onDismissTips: () -> Unit,
    onOpenOrbGuide: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Career line and orb guide share one row.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "CAREER",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyanPulse
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${bestDistanceMeters}m • ${"%,d".format(bestScore)} pts • $totalRuns runs",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onOpenOrbGuide,
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.testTag("rollo_orb_guide")
                ) {
                    Text("Orbs", style = MaterialTheme.typography.labelSmall)
                }
            }

            // Daily challenge as one compact line instead of its own card.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (dailyDone) "DAILY ✓" else "DAILY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (dailyDone) MintGlow else GoldCoin
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${dailyModifier.title}: ${dailyModifier.blurb}",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).testTag("rollo_daily_challenge")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = reduceMotion,
                    onClick = { onToggleReduceMotion(!reduceMotion) },
                    label = { Text("Reduce motion", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    border = BorderStroke(1.dp, if (reduceMotion) CyanPulse else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("rollo_reduce_motion")
                )
                FilterChip(
                    selected = hapticsEnabled,
                    onClick = { onToggleHaptics(!hapticsEnabled) },
                    label = { Text("Haptics", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    border = BorderStroke(1.dp, if (hapticsEnabled) MintGlow else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("rollo_haptics")
                )
            }

            if (!tipsSeen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tap right to jump (twice = double hop), hold left to dive, swipe down to slide, bounce the gate to bank.",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).testTag("rollo_first_run_tips")
                    )
                    TextButton(
                        onClick = onDismissTips,
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.testTag("rollo_tips_dismiss")
                    ) {
                        Text("Got it", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrbGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Got it") }
        },
        title = { Text("Power-Up Orbs") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PowerUpKind.entries.forEach { kind ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            kind.hudLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(GeneticsEngine.parseHexSafe(kind.accentHex))
                        )
                        Text(
                            "${kind.label} — ${kind.shortEffect}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    )
}
