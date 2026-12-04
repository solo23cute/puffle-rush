package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PowerJuice
import com.example.ui.model.PuffleState
import com.example.data.local.RolloProgress
import com.example.data.model.KeeperLevels
import com.example.data.model.KeeperProgress
import com.example.data.model.SanctuaryLevel
import com.example.data.model.UserProfile
import com.example.domain.DailyChallenge
import com.example.domain.DailyModifier
import com.example.domain.GeneticsEngine
import com.example.domain.PowerUpEffects
import com.example.domain.PowerUpKind
import com.example.domain.PuffleStatSystem
import com.example.domain.RunRewards
import com.example.domain.StatEffects
import com.example.domain.PowerUpSpawner
import com.example.domain.PowerUpTimers
import com.example.domain.TrailStyle
import com.example.ui.PuffleTab
import com.example.ui.components.BurstStyle
import com.example.ui.components.GamePanel
import com.example.ui.components.GamePrimaryButton
import com.example.ui.components.MicroLabel
import com.example.ui.components.ParticleBus
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.components.biomeAccent
import com.example.ui.components.idleBob
import com.example.ui.components.rememberSelectedTrail
import com.example.ui.theme.TextSecondary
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

private enum class RunnerState { READY, RUNNING, FINISHED }

private const val MAX_HEALTH = 100

/** Between-run destinations: the lobby, the world map and the shop are each their own page. */
private enum class HubPage { HOME, WORLDS, BESTIARY, SHOP, HATCH }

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
    val skyTop: Color,
    val skyBottom: Color,
    val mountainColor: Color,
    val hillTop: Color,
    val hillBottom: Color,
    val ridgeAccent: Color
)

private fun levelToZoneTheme(level: SanctuaryLevel, lap: Int): RolloZoneTheme {
    val skyTop = Color(GeneticsEngine.parseHexSafe(level.skyTopHex))
    val skyBottom = Color(GeneticsEngine.parseHexSafe(level.skyBottomHex))
    return RolloZoneTheme(
        name = if (lap > 1) "Lv.${level.levelNumber} ${level.title} (Lap $lap)" else "Lv.${level.levelNumber}: ${level.title}",
        skyTop = skyTop,
        skyBottom = skyBottom,
        mountainColor = skyBottom.copy(alpha = 0.78f),
        hillTop = Color(GeneticsEngine.parseHexSafe(level.hillTopHex)),
        hillBottom = Color(GeneticsEngine.parseHexSafe(level.hillBottomHex)),
        ridgeAccent = Color(GeneticsEngine.parseHexSafe(level.ridgeAccentHex))
    )
}

private data class RolloPickup(
    var x: Float,
    var y: Float,
    val kind: PickupKind,
    val speciesRewardId: String? = null,
    val juiceReward: PowerJuice? = null,
    val powerUp: PowerUpKind? = null,
    var collected: Boolean = false
)

/**
 * Obstacle types and the health each one costs. Values follow the Puffle Rush design sheet:
 * rock 10, log 15, spike 25, boulder 40.
 */
private enum class HazardKind(val damage: Int, val width: Float, val height: Float) {
    ROCK(damage = 10, width = 0.050f, height = 34f),
    LOG(damage = 15, width = 0.072f, height = 30f),
    SPIKE(damage = 25, width = 0.062f, height = 42f),
    BOULDER(damage = 40, width = 0.080f, height = 64f);

    companion object {
        /** Rocks are the most common obstacle, boulders the rarest. */
        fun roll(): HazardKind {
            val roll = Random.nextFloat()
            return when {
                roll < 0.34f -> ROCK
                roll < 0.58f -> LOG
                roll < 0.88f -> SPIKE
                else -> BOULDER
            }
        }
    }
}

/** Deliberate coin shapes instead of random scatter: readable lines, arcs and high lanes. */
private enum class CoinPattern { GROUND_ROW, JUMP_ARC, HIGH_LINE }

private fun coinPatternPoints(pattern: CoinPattern): List<Pair<Float, Float>> = when (pattern) {
    CoinPattern.GROUND_ROW -> List(6) { index -> 1.08f + index * 0.062f to 16f }
    CoinPattern.JUMP_ARC -> List(7) { index ->
        val progress = index / 6f
        1.08f + index * 0.058f to (18f + sin(progress * PI).toFloat() * 128f)
    }
    CoinPattern.HIGH_LINE -> List(5) { index -> 1.08f + index * 0.060f to 104f }
}

private data class RolloHazard(
    var x: Float,
    var kind: HazardKind,
    var smashed: Boolean = false
) {
    val width: Float get() = kind.width
    val height: Float get() = kind.height
}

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
    val distanceBonusCoins: Long,
    val coinsEarned: Long,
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
    onOpenKeeperTab: ((PuffleTab) -> Unit)? = null,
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
    var in3DRun by remember { mutableStateOf(false) }
    var hubPage by remember { mutableStateOf(HubPage.HOME) }
    var health by remember { mutableIntStateOf(MAX_HEALTH) }
    var invulnTimer by remember { mutableFloatStateOf(0f) }
    var hazardsDodged by remember { mutableIntStateOf(0) }
    var runXpGained by remember { mutableLongStateOf(0L) }
    var keeperLevelAtStart by remember { mutableIntStateOf(1) }
    var isPaused by remember { mutableStateOf(false) }
    var stageLevelNumber by remember(currentLevel.levelNumber) { mutableIntStateOf(currentLevel.levelNumber) }
    var endlessLap by remember { mutableIntStateOf(1) }
    var levelStartMeters by remember(currentLevel.levelNumber) { mutableLongStateOf(0L) }
    var nextLevelGoalMeters by remember(currentLevel.levelNumber) { mutableLongStateOf(currentLevel.goalMeters) }

    var worldScroll by remember { mutableFloatStateOf(0f) }
    var distanceMeters by remember { mutableLongStateOf(0L) }
    var nextMilestoneMeters by remember { mutableLongStateOf(160L) }
    var playerNormY by remember { mutableFloatStateOf(0f) }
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
    var training by remember { mutableStateOf(progressStore.trainingLevels()) }
    var keeperXp by remember { mutableLongStateOf(progressStore.keeperXp) }
    val keeper = remember(keeperXp) { KeeperProgress(keeperXp) }
    val skillPoints = remember(keeper, training) { keeper.skillPointsAvailable(training) }
    val petStats = remember(activePet, training) { PuffleStatSystem.statsFor(activePet, training) }

    val todayDay = remember { DailyChallenge.todayDay() }
    val todayModifier = remember { DailyModifier.forDay(todayDay) }
    var dailyDone by remember { mutableStateOf(progressStore.dailyDoneOn(todayDay)) }

    fun pickCapsuleSpecies(): String {
        val locked = GameCatalog.speciesList.filter { it.id !in profile.unlockedSpecies }
        return if (locked.isNotEmpty()) locked.random().id else GameCatalog.speciesList.random().id
    }

    /** 3D runs still feed the same wallet, career best and keeper XP as the 2.5D runs. */
    fun bank3DRun(
        distanceMeters: Long,
        runScore: Long,
        runCoins: Long,
        hunger: Long,
        hygiene: Long,
        happiness: Long,
        capsules: List<String>
    ) {
        if (distanceMeters <= 0L) return
        val earned = RunRewards.coinsEarned(runCoins, distanceMeters)
        val xpGain = KeeperLevels.xpForRun(earned, distanceMeters, 0)
        keeperXp = progressStore.addKeeperXp(xpGain)
        onRunCompleted(activePet, runScore, earned, hunger, hygiene, happiness, capsules)
        val record = progressStore.recordRun(distanceMeters, runScore)
        bestDistance = record.bestDistanceMeters
        careerBestScore = record.bestScore
        totalRuns = record.totalRuns
        if (progressStore.completeDailyIfEligible(todayDay, distanceMeters)) dailyDone = true
    }

    if (in3DRun) {
        Rollo3DRunScreen(
            activePet = activePet,
            petStats = petStats,
            level = currentLevel,
            bestDistanceMeters = bestDistance,
            onBankRun = { runDistance, runScore, runCoins, hunger, hygiene, happiness, capsules ->
                bank3DRun(runDistance, runScore, runCoins, hunger, hygiene, happiness, capsules)
            },
            onGateCleared = { cleared -> onLevelCleared(cleared) },
            onSelectLevel = { levelNumber -> onSelectLevel(levelNumber) },
            pickCapsuleReward = { pickCapsuleSpecies() },
            onExit = {
                in3DRun = false
                hubPage = HubPage.HOME
            }
        )
        return
    }
    var lastRunSummary by remember { mutableStateOf<RolloRunSummary?>(null) }
    var reduceMotion by remember { mutableStateOf(progressStore.reduceMotion) }
    var hapticsEnabled by remember { mutableStateOf(progressStore.hapticsEnabled) }
    var tipsSeen by remember { mutableStateOf(progressStore.tipsSeen) }
    var showTutorial by remember { mutableStateOf(false) }
    if (showTutorial) {
        PuffleTutorialScreen(
            onFinish = {
                progressStore.tutorialSeen = true
                showTutorial = false
                in3DRun = true
            }
        )
        return
    }

    LaunchedEffect(reduceMotion) { ParticleBus.motionEnabled = !reduceMotion }
    LaunchedEffect(bestDistance) {
        if (!selectedTrail.isUnlocked(bestDistance)) selectedTrail = TrailStyle.SPECTRUM
    }

    // Signature Rollo Rush air-time, cloud-soar & perfect slide tracking
    var perfectCombo by remember { mutableIntStateOf(0) }
    var maxAirThisJump by remember { mutableFloatStateOf(0f) }
    var cloudSoarTriggeredThisJump by remember { mutableStateOf(false) }
    var wasAirborne by remember { mutableStateOf(false) }
    var cameraElevation by remember { mutableFloatStateOf(0f) }
    var playerSquashX by remember { mutableFloatStateOf(1f) }
    var playerSquashY by remember { mutableFloatStateOf(1f) }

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


    fun resetAndStart() {
        runnerState = RunnerState.RUNNING
        health = MAX_HEALTH
        isPaused = false
        invulnTimer = 0f
        hazardsDodged = 0
        runXpGained = 0L
        keeperLevelAtStart = keeper.level
        stageLevelNumber = currentLevel.levelNumber
        endlessLap = 1
        levelStartMeters = 0L
        nextLevelGoalMeters = currentLevel.goalMeters
        levelsClearedInRun = 0
        worldScroll = 0f
        distanceMeters = 0L
        nextMilestoneMeters = 160L
        playerNormY = 0f
        playerVelY = 0f
        rollMomentum = if (petWellCaredFor) 1.28f else 1.0f
        feverCharge = if (petWellCaredFor) 0.25f else 0f
        feverTimer = 0f
        jumpsUsed = 0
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
        maxAirThisJump = 0f
        cloudSoarTriggeredThisJump = false
        wasAirborne = false
        cameraElevation = 0f
        playerSquashX = 1f
        playerSquashY = 1f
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
        val distanceBonusCoins = RunRewards.distanceBonusCoins(distanceMeters)
        val coinsEarned = RunRewards.coinsEarned(coinsCollected, distanceMeters)
        val xpGain = KeeperLevels.xpForRun(
            coinsCollected = coinsEarned,
            distanceMeters = distanceMeters,
            hazardsDodged = hazardsDodged
        )
        keeperXp = progressStore.addKeeperXp(xpGain)
        runXpGained = xpGain

        onRunCompleted(
            activePet,
            score,
            coinsEarned,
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
            distanceBonusCoins = distanceBonusCoins,
            coinsEarned = coinsEarned,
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
        val personal = StatEffects.coins(buffed, petStats)
        val awarded = (personal * todayModifier.coinMultiplier).roundToLong()
        coinsCollected += awarded
        return awarded
    }

    fun triggerJump() {
        if (runnerState != RunnerState.RUNNING || isPaused) return
        val prismJumpBoost = if (PowerJuice.PRISM_STAR in latestJuices) 1.15f else 1.0f
        val jumpPower = prismJumpBoost * PowerUpEffects.jumpMultiplier(powerTimers) *
            (if (hasAirAce) 1.15f else 1f) * StatEffects.jumpMultiplier(petStats)
        // Double jump is on from the start; the Double Bounce ability adds a third hop.
        val maxJumps = if (hasDoubleBounce) 3 else 2
        if (playerNormY <= 8f) {
            playerVelY = (780f + (rollMomentum - 1f) * 145f) * jumpPower
            jumpsUsed = 1
            wasAirborne = true
            hapticTap()
            playerSquashX = 0.82f
            playerSquashY = 1.24f
            SoundEngine.play(SoundEffect.CARE_PLAY)
        } else if (jumpsUsed < maxJumps) {
            playerVelY = 710f * jumpPower
            jumpsUsed++
            playerSquashX = 0.84f
            playerSquashY = 1.20f
            SoundEngine.play(SoundEffect.ABILITY_FROST_BEAM)
            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.25f, 0.65f)
            addCallout("DOUBLE HOP!", CyanPulse, 0.24f, 0.52f)
        }
    }

    fun triggerDash() {
        if (runnerState != RunnerState.RUNNING || isPaused) return
        if (dashCooldown > 0f && bonusRolls <= 0) return
        if (dashCooldown > 0f && bonusRolls > 0) {
            bonusRolls--
        }
        val turboNow = hasAbilityTurbo || (PowerJuice.TURBO_BERRY in latestJuices)
        dashTimer = StatEffects.boostSeconds(if (turboNow) 1.22f else 0.85f, petStats)
        dashCooldown = (if (turboNow) 2.1f else 3.2f) * StatEffects.dashCooldownMultiplier(petStats)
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
            }
        }
    }

    // 60fps Endless Rollo Rush Physics, Biome Level Bounce Gates, Power Juices & Roll Charges
    LaunchedEffect(runnerState, activePet.id) {
        if (runnerState != RunnerState.RUNNING) return@LaunchedEffect
        var lastNanos = 0L
        var pickupSpawnDist = 0f
        var hazardSpawnDist = 0f

        while (runnerState == RunnerState.RUNNING) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.045f)
                lastNanos = nanos
                if (isPaused) return@withFrameNanos

                val juicesNow = latestJuices
                val turboNow = hasAbilityTurbo || (PowerJuice.TURBO_BERRY in juicesNow)
                val shieldNow = hasAbilityShield || (PowerJuice.SLURP_SHIELD in juicesNow)
                val magnetNow = hasAbilityMagnet || (PowerJuice.MAGNET_NECTAR in juicesNow)
                val prismNow = hasAbilityPrism || (PowerJuice.PRISM_STAR in juicesNow)

                // Timed Power-Up buffs tick down every frame and feed the physics below
                powerTimers = powerTimers.tick(dt)
                if (invulnTimer > 0f) invulnTimer = (invulnTimer - dt).coerceAtLeast(0f)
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
                    (if (hasHastePaws) 1.08f else 1f) * StatEffects.speedMultiplier(petStats)
                val dashBoost = if (dashTimer > 0f) 1.56f else 1f
                val feverBoost = if (isFever) 1.35f else 1f
                val speed = (baseSpeed + (distanceMeters / 1700f).coerceAtMost(0.28f)) *
                    rollMomentum.coerceIn(1f, 1.95f) * dashBoost * feverBoost *
                    PowerUpEffects.speedMultiplier(powerTimers)

                worldScroll += speed * dt * 6.0f
                distanceMeters += (speed * dt * 42f).roundToInt().toLong().coerceAtLeast(1L)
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
                    playerSquashX = 0.72f
                    playerSquashY = 1.32f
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
                val glideFactor = (if (hasGlide && !isHoldingDive && playerVelY < 0f) {
                    690f * StatEffects.glideGravityMultiplier(petStats)
                } else 1920f) * gravityBuff
                playerVelY -= glideFactor * dt
                playerNormY += playerVelY * dt
                if (playerNormY <= 0f) {
                    if (wasAirborne) {
                        val impactSquash = (abs(playerVelY) / 1450f).coerceIn(0.08f, 0.28f)
                        playerSquashX = 1f + impactSquash
                        playerSquashY = 1f - impactSquash * 0.78f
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
                val squashRecover = (dt * 11f).coerceAtMost(1f)
                val targetSquashX = if (isHoldingDive && playerNormY <= 6f) 1.12f else 1f
                val targetSquashY = if (isHoldingDive && playerNormY <= 6f) 0.88f else 1f
                playerSquashX += (targetSquashX - playerSquashX) * squashRecover
                playerSquashY += (targetSquashY - playerSquashY) * squashRecover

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
                    // Luck brings mystery capsules around more often.
                    nextMilestoneMeters += (160L - petStats.luck / 8L).coerceIn(110L, 160L)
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
                            val pattern = CoinPattern.entries.random()
                            coinPatternPoints(pattern).forEachIndexed { index, point ->
                                val (px, py) = point
                                val kind = if (index == 2 && Random.nextFloat() < 0.22f) {
                                    PickupKind.STAR_GEM
                                } else {
                                    PickupKind.COIN
                                }
                                pickups.add(RolloPickup(px, py, kind))
                            }
                        }
                    }
                }

                hazardSpawnDist += speed * dt
                if (hazardSpawnDist >= 0.80f) {
                    hazardSpawnDist = 0f
                    hazards.add(RolloHazard(x = 1.16f, kind = HazardKind.roll()))
                }

                // Move & Collect Pickups
                val juiceMagnetActive = magnetNow || isFever
                val magnetActive = juiceMagnetActive || coinMagnet != null
                val magnetBoost = StatEffects.magnetRangeMultiplier(petStats)
                val magnetRangeX = (coinMagnet?.rangeX ?: if (juiceMagnetActive) 0.27f else 0.078f) * magnetBoost
                val magnetRangeY = (coinMagnet?.rangeY ?: if (juiceMagnetActive) 150f else 56f) * magnetBoost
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

                // Move & Collide Obstacles: hits cost health; at zero health the run ends and loses points!
                for (i in hazards.indices.reversed()) {
                    val h = hazards[i]
                    h.x -= speed * dt
                    if (!h.smashed && invulnTimer <= 0f && abs(h.x - playerX) < h.width && playerNormY < h.height) {
                        if (starShieldActive || shieldReady) {
                            // Star Shield / bubble: plow straight through the obstacle
                            h.smashed = true
                            if (!starShieldActive) {
                                shieldReady = false
                                shieldRecharge = 0f
                            }
                            invulnTimer = 0.9f
                            val smashBonus = awardScore(PowerUpEffects.INVINCIBLE_SMASH_SCORE)
                            awardCoins(2L)
                            feverCharge = (feverCharge + 0.08f).coerceAtMost(1f)
                            ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.24f, 0.60f)
                            SoundEngine.play(SoundEffect.ABILITY_CANDY_BLAST)
                            addCallout("STAR SHIELD SMASH! +$smashBonus", Color(0xFF22D3EE), 0.26f, 0.56f)
                            statusBanner = "STAR SHIELD! Obstacle smashed — keep rolling!"
                        } else {
                            val damage = h.kind.damage
                            health = (health - damage).coerceAtLeast(0)
                            h.smashed = true
                            invulnTimer = 1.25f
                            rollMomentum = (rollMomentum - 0.22f).coerceAtLeast(1f)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.24f, 0.68f)
                            addCallout("-$damage HP", CoralPop, 0.26f, 0.56f)
                            hapticTap()
                            if (health <= 0) {
                                val lostPts = (score * 0.25f).toLong().coerceAtLeast(50L)
                                score = (score - lostPts).coerceAtLeast(0L)
                                lastLostPoints = lostPts
                                statusBanner = "OUT OF HEALTH! -${lostPts} pts • Run over"
                                finishAndSaveRun(victoryBank = false)
                                break
                            } else {
                                statusBanner = "HIT! -$damage HP • $health health left"
                            }
                        }
                    }
                    if (h.x < -0.15f && !h.smashed) hazardsDodged++
                    if (h.smashed || h.x < -0.15f) {
                        hazards.removeAt(i)
                    }
                }
            }
        }
    }

    fun backToLobby(page: HubPage = HubPage.HOME) {
        SoundEngine.play(SoundEffect.UI_CLICK)
        runnerState = RunnerState.READY
        hubPage = page
    }

    // Between runs the game steps out of the way: lobby, world map and shop are full pages.
    if (runnerState == RunnerState.READY) {
        BackHandler(enabled = hubPage != HubPage.HOME) { backToLobby() }
        when (hubPage) {
            HubPage.HOME -> RolloLobbyScreen(
                profile = profile,
                pets = pets,
                activePet = activePet,
                puffleState = puffleState,
                currentLevel = currentLevel,
                clearedLevels = clearedLevels,
                bestDistanceMeters = bestDistance,
                bestScore = careerBestScore,
                totalRuns = totalRuns,
                keeperLevel = keeper.level,
                skillPoints = skillPoints,
                training = training,
                selectedTrail = selectedTrail,
                dailyModifier = todayModifier,
                dailyDone = dailyDone,
                reduceMotion = reduceMotion,
                hapticsEnabled = hapticsEnabled,
                tipsSeen = tipsSeen,
                petWellCaredFor = petWellCaredFor,
                onPlay = {
                    if (RolloProgress.shouldStartRun(progressStore.tutorialSeen)) in3DRun = true else showTutorial = true
                },
                onOpenWorlds = {
                    SoundEngine.play(SoundEffect.UI_CLICK)
                    hubPage = HubPage.WORLDS
                },
                onOpenShop = {
                    SoundEngine.play(SoundEffect.UI_CLICK)
                    hubPage = HubPage.SHOP
                },
                onOpenPuffles = {
                    SoundEngine.play(SoundEffect.UI_CLICK)
                    hubPage = HubPage.BESTIARY
                },
                onOpenHatch = {
                    SoundEngine.play(SoundEffect.UI_CLICK)
                    hubPage = HubPage.HATCH
                },
                onOpenKeeper = {
                    SoundEngine.play(SoundEffect.DASH_BURST)
                    (onOpenShop ?: onEnterSanctuary)()
                },
                onSelectPet = onSelectPet,
                onCareAction = onCareAction,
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
                onReplayTutorial = { showTutorial = true }
            )
            HubPage.WORLDS -> RolloWorldMapScreen(
                levels = GameCatalog.sanctuaryLevels,
                selectedLevel = currentLevel,
                clearedLevels = clearedLevels,
                bestDistanceMeters = bestDistance,
                activePet = activePet,
                onSelectLevel = onSelectLevel,
                onPlay = {
                    if (RolloProgress.shouldStartRun(progressStore.tutorialSeen)) in3DRun = true else showTutorial = true
                },
                onBack = { backToLobby() }
            )
            HubPage.BESTIARY -> PuffleBestiaryScreen(
                profile = profile,
                activePet = activePet,
                onBack = { backToLobby() }
            )
            HubPage.HATCH -> SpriteHatchScreen(
                onBack = { backToLobby() }
            )
            HubPage.SHOP -> RolloShopScreen(
                profile = profile,
                activePet = activePet,
                puffleState = puffleState,
                activeJuices = activeJuices,
                selectedTrail = selectedTrail,
                bestDistanceMeters = bestDistance,
                training = training,
                keeper = keeper,
                onTrain = { track ->
                    if (skillPoints > 0 && !training.isMaxed(track)) {
                        training = training.upgraded(track)
                        progressStore.saveTrainingLevels(training)
                        SoundEngine.play(SoundEffect.UI_CONFIRM)
                    }
                },
                onTogglePowerJuice = onTogglePowerJuice,
                onSelectTrail = { selectedTrail = it },
                onCrackMysteryCapsule = onCrackMysteryCapsule,
                onCareAction = { action -> onCareAction(activePet, action) },
                onOpenKeeperTab = onOpenKeeperTab,
                onBack = { backToLobby() }
            )
        }
        return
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
                        text = if (runnerState == RunnerState.RUNNING) currentZone.name else "Rollo Rush • Lv.${stageLevel.levelNumber}",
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
                IconButton(
                    onClick = {
                        isPaused = !isPaused
                        SoundEngine.play(SoundEffect.UI_CLICK)
                    },
                    modifier = Modifier.size(34.dp).testTag("run_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = if (isPaused) "Resume run" else "Pause run",
                        tint = CyanPulse,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Health: obstacles now wound instead of ending the run outright
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().testTag("rollo_health_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = if (health > 35) CoralPop else Color(0xFFFF3B30),
                    modifier = Modifier.size(14.dp)
                )
                LinearProgressIndicator(
                    progress = { health.toFloat() / MAX_HEALTH.toFloat() },
                    color = when {
                        health > 60 -> MintGlow
                        health > 30 -> GoldCoin
                        else -> CoralPop
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Text(
                    text = "$health/$MAX_HEALTH",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        health > 60 -> MintGlow
                        health > 30 -> GoldCoin
                        else -> CoralPop
                    }
                )
            }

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

            Spacer(Modifier.height(6.dp))

            // Interactive Rolling Hills Arena (Left/Center Press & Hold = Dive & Roll • Right Tap = Jump!)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Brush.verticalGradient(
                            if (feverTimer > 0f) listOf(Color(0xFF3B0764), Color(0xFF1D4ED8))
                            else listOf(currentZone.skyTop, currentZone.skyBottom)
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
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
                val groundBaseY = heightPx * 0.72f + cameraElevation

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Twinkling sky stars & rolling clouds
                    for (s in 0..10) {
                        val sx = ((s * 0.19f + 0.08f - (worldScroll * 0.04f) % 1f) + 1f) % 1f * size.width
                        val sy = (0.10f + (s % 4) * 0.08f) * size.height
                        drawCircle(Color.White.copy(alpha = 0.55f), radius = if (s % 2 == 0) 2.5f else 1.5f, center = Offset(sx, sy))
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
                    drawPath(mountainPath, color = currentZone.mountainColor.copy(alpha = 0.78f))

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
                            else listOf(currentZone.hillTop, currentZone.hillBottom)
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
                        color = if (feverTimer > 0f) GoldCoin else currentZone.ridgeAccent,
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
                                drawCircle(GoldCoin, 13f, Offset(cx, cy))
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

                    // Obstacles: rock (10), log (15), spike (25) and boulder (40)
                    hazards.forEach { hz ->
                        val hx = hz.x * size.width
                        val hy = groundBaseY + hillHeightPx(worldScroll, hz.x)
                        when (hz.kind) {
                            HazardKind.ROCK -> {
                                drawRoundRect(
                                    color = Color(0xFF64748B),
                                    topLeft = Offset(hx - 18f, hy - hz.height),
                                    size = Size(36f, hz.height),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.35f),
                                    start = Offset(hx - 10f, hy - hz.height + 8f),
                                    end = Offset(hx + 4f, hy - hz.height + 3f),
                                    strokeWidth = 3f
                                )
                            }
                            HazardKind.LOG -> {
                                drawRoundRect(
                                    color = Color(0xFF8B5E3C),
                                    topLeft = Offset(hx - 26f, hy - hz.height),
                                    size = Size(52f, hz.height),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                                drawCircle(
                                    color = Color(0xFFD6A46A),
                                    radius = hz.height * 0.42f,
                                    center = Offset(hx + 18f, hy - hz.height * 0.5f)
                                )
                                drawLine(
                                    color = Color(0xFF5B3B22),
                                    start = Offset(hx - 18f, hy - hz.height + 6f),
                                    end = Offset(hx - 2f, hy - 6f),
                                    strokeWidth = 2.5f
                                )
                            }
                            HazardKind.SPIKE -> {
                                val spike = Path().apply {
                                    moveTo(hx - 21f, hy)
                                    lineTo(hx, hy - hz.height)
                                    lineTo(hx + 21f, hy)
                                    close()
                                }
                                drawPath(spike, color = CoralPop)
                                drawPath(spike, color = Color.White.copy(alpha = 0.28f), style = Stroke(width = 2f))
                            }
                            HazardKind.BOULDER -> {
                                val radius = hz.height * 0.52f
                                val center = Offset(hx, hy - radius)
                                drawCircle(color = Color(0xFF475569), radius = radius, center = center)
                                drawCircle(
                                    color = Color(0xFF94A3B8),
                                    radius = radius * 0.55f,
                                    center = Offset(hx - radius * 0.22f, hy - radius * 1.24f)
                                )
                                drawLine(
                                    color = Color(0xFF1E293B),
                                    start = Offset(hx + 4f, hy - radius * 1.3f),
                                    end = Offset(hx + radius * 0.5f, hy - radius * 0.55f),
                                    strokeWidth = 2.5f
                                )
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
                val playerPxX = widthPx * 0.22f - puffleSizePx / 2f
                val playerPxY = groundBaseY + hillHeightPx(worldScroll, 0.22f) - playerNormY - idleBob - puffleSizePx * 0.84f + diveTuckOffset

                Box(
                    modifier = Modifier
                        .offset { IntOffset(playerPxX.roundToInt(), playerPxY.roundToInt()) }
                        .size(puffleSizeDp)
                        .alpha(
                            if (invulnTimer > 0f && (invulnTimer * 12f).toInt() % 2 == 0) 0.35f else 1f
                        ),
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
                    PuffleAvatarCanvas(
                        pet = activePet,
                        rollAngleDegrees = rollAngle + slopeAngleDeg * 0.35f,
                        isRollingMode = true,
                        externalSquashX = playerSquashX,
                        externalSquashY = playerSquashY,
                        modifier = Modifier.fillMaxSize()
                    )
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

                if (isPaused && runnerState == RunnerState.RUNNING) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.66f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                                .widthIn(max = 320.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MicroLabel("Rollo Rush", color = CyanPulse)
                            Text(
                                text = "Paused",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                            Text(
                                text = "${distanceMeters}m · $score pts · $health/$MAX_HEALTH health",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary
                            )
                            GamePrimaryButton(
                                text = "Resume",
                                onClick = {
                                    isPaused = false
                                    SoundEngine.play(SoundEffect.UI_CONFIRM)
                                },
                                modifier = Modifier.fillMaxWidth().testTag("resume_run_button"),
                                height = 50.dp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        isPaused = false
                                        finishAndSaveRun(victoryBank = false)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("end_run_button")
                            ) {
                                Text(
                                    text = "End run",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralPop
                                )
                            }
                        }
                    }
                }

                if (runnerState == RunnerState.FINISHED) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(14.dp)
                                .widthIn(max = 400.dp)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            lastRunSummary?.let { RolloRunSummaryCard(it) }

                            GamePanel(accent = GoldCoin.copy(alpha = 0.45f), padding = 12.dp) {
                                Text(
                                    text = if (keeper.level > keeperLevelAtStart) {
                                        "Keeper XP +$runXpGained · Level up! Lv ${keeper.level}"
                                    } else {
                                        "Keeper XP +$runXpGained · Lv ${keeper.level} (${keeper.xpIntoLevel}/${keeper.xpForNextLevel})"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (keeper.level > keeperLevelAtStart) GoldCoin else TextSecondary
                                )
                                if (keeper.level > keeperLevelAtStart) {
                                    Text(
                                        text = "+${keeper.level - keeperLevelAtStart} skill point • spend it in Shop → Training",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintGlow
                                    )
                                }
                                Text(
                                    text = "$hazardsDodged obstacles dodged",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }

                            GamePanel(accent = CoralPop.copy(alpha = 0.45f), padding = 12.dp) {
                                if (lastLostPoints > 0L) {
                                    Text(
                                        text = "Knocked out · -$lastLostPoints pts",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CoralPop
                                    )
                                }
                                Text(
                                    text = "${levelsClearedInRun} gates bounced · ${powerUpsCollected} orbs collected",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextSecondary
                                )
                                if (hungerGained > 0L || hygieneGained > 0L || happinessGained > 0L) {
                                    Text(
                                        text = "In-run care: +${hungerGained} food · +${hygieneGained} hygiene · +${happinessGained} fun",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintGlow
                                    )
                                }
                                if (caughtCapsuleSpecies.isNotEmpty()) {
                                    val unlockedNames = caughtCapsuleSpecies.distinct().joinToString { GameCatalog.getSpecies(it).name }
                                    Text(
                                        text = "Capsule unlock · $unlockedNames",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = VioletPrism
                                    )
                                }
                            }

                            GamePrimaryButton(
                                text = "Roll again",
                                eyebrow = "${currentLevel.title} · best ${bestDistance}m",
                                icon = Icons.Filled.Refresh,
                                accent = currentLevel.biomeAccent(),
                                onClick = { resetAndStart() },
                                modifier = Modifier.testTag("start_rollo_run_button")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { backToLobby(HubPage.WORLDS) },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("run_complete_worlds")
                                ) {
                                    Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Worlds", style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(
                                    onClick = { backToLobby(HubPage.SHOP) },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("run_complete_shop")
                                ) {
                                    Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Shop", style = MaterialTheme.typography.labelLarge)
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
                    Text(if (hasDoubleBounce) "JUMP x3" else "JUMP x2", style = MaterialTheme.typography.titleSmall)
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
                RunSummaryStat("Coins", "+${summary.coinsEarned}", MintGlow, Modifier.weight(1f))
                RunSummaryStat("Capsules", "${summary.capsulesCaught}", VioletPrism, Modifier.weight(1f))
            }

            Text(
                text = "${summary.coinsCollected} collected + ${summary.distanceBonusCoins} distance bonus (${RunRewards.DISTANCE_METERS_PER_BONUS_COIN}m each)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
