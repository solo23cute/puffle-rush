package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.HollowQuest
import com.example.data.catalog.SpeciesColorPresets
import com.example.data.model.AnimationStyle
import com.example.data.model.ArcadePowerUpType
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PowerJuice
import com.example.ui.model.PuffleState
import com.example.data.model.SanctuaryLevel
import com.example.data.model.TimedPowerUpState
import com.example.data.model.TrailStyle
import com.example.data.model.UserProfile
import com.example.data.catalog.CreatureTraits
import com.example.domain.GeneticsEngine
import com.example.ui.PuffleTab
import com.example.ui.components.BurstStyle
import com.example.ui.components.CoatSwatch
import com.example.ui.components.HollowBiome
import com.example.ui.components.HollowSeason
import com.example.ui.components.careCoinReward
import com.example.ui.components.HollowWeather
import com.example.ui.components.ParticleBus
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.components.PuffleCareDashboard
import com.example.ui.components.PufflePhysicsPlayground
import com.example.ui.components.PuffleRollController
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism
import com.example.ui.viewmodel.CareAction

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SanctuaryScreen(
    profile: UserProfile,
    pets: List<PetRecord>,
    activePet: PetRecord?,
    puffleState: PuffleState,
    currentLevel: SanctuaryLevel,
    clearedLevels: Set<Int>,
    activeJuices: Set<PowerJuice>,
    currentBiome: HollowBiome,
    currentSeason: HollowSeason,
    currentWeather: HollowWeather,
    onSelectLevel: (Int) -> Unit,
    onTogglePowerJuice: (PowerJuice) -> Unit,
    onEndLevelBounce: (SanctuaryLevel) -> Unit,
    onBiomeChange: (HollowBiome) -> Unit,
    onSeasonChange: (HollowSeason) -> Unit,
    onWeatherChange: (HollowWeather) -> Unit,
    onSelectPet: (String) -> Unit,
    onCareAction: (PetRecord, CareAction) -> Unit,
    onTogglePeriodicUpdates: () -> Unit,
    onToggleAbility: (PetRecord, PetAbility) -> Unit,
    onToggleFavorite: (PetRecord) -> Unit,
    onCreateCustomPet: (String, String, String, FinishStyle, EyeStyle, AnimationStyle) -> Unit,
    onCompleteQuest: (HollowQuest) -> Unit,
    onPlayRolloRush: () -> Unit,
    selectedTrail: TrailStyle = TrailStyle.AURORA_STREAM,
    onOpenOracle: () -> Unit = {},
    onSwitchMode: (PuffleTab) -> Unit = { tab ->
        if (tab == PuffleTab.ROLLO_RUSH) onPlayRolloRush()
    },
    modifier: Modifier = Modifier
) {
    var showLoreDialog by remember { mutableStateOf(false) }
    var showAbilitiesDialog by remember { mutableStateOf(false) }
    var showCreatorForge by remember { mutableStateOf(false) }
    var showQuestsDialog by remember { mutableStateOf(false) }

    val rollController = remember { PuffleRollController() }
    var bonusRolls by remember { mutableIntStateOf(2) }
    var interlevelScore by remember { mutableStateOf(0L) }
    var interlevelCoins by remember { mutableStateOf(0L) }
    var interlevelTimedPowerUps by remember { mutableStateOf(TimedPowerUpState()) }
    var isInterlevelGameOver by remember { mutableStateOf(false) }
    var lastLostPoints by remember { mutableStateOf(0L) }
    var endlessInterlevelEnabled by remember { mutableStateOf(true) }
    var endlessLap by remember { mutableIntStateOf(1) }
    var lastBounceNotice by remember(currentLevel.levelNumber) {
        mutableStateOf("Endless Interlevel Lv.${currentLevel.levelNumber} • Dodge spikes, grab Power-Ups & Coins!")
    }
    var isHoldingDive by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
            // Sanctuary Biome Levels Header + Endless Interlevel Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sanctuary Levels (${clearedLevels.size}/${GameCatalog.sanctuaryLevels.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Lv.${currentLevel.levelNumber}: ${currentLevel.title} • Goal ${currentLevel.goalMeters}m • Lap $endlessLap",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPulse
                    )
                }
                FilterChip(
                    selected = endlessInterlevelEnabled,
                    onClick = {
                        endlessInterlevelEnabled = !endlessInterlevelEnabled
                        SoundEngine.play(SoundEffect.UI_CLICK)
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.AllInclusive,
                            contentDescription = "Endless Interlevel Mode",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(if (endlessInterlevelEnabled) "Endless Loop" else "Single Lv")
                    },
                    modifier = Modifier.testTag("toggle_endless_interlevel")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Structured Biome Levels 1–9 Horizontal Map
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 6.dp)
            ) {
                items(GameCatalog.sanctuaryLevels, key = { it.levelNumber }) { lvl ->
                    val isSelected = lvl.levelNumber == currentLevel.levelNumber
                    val isCleared = lvl.levelNumber in clearedLevels
                    val hillAccent = Color(GeneticsEngine.parseHexSafe(lvl.hillTopHex))
                    val juiceColor = Color(GeneticsEngine.parseHexSafe(lvl.featuredJuice.accentHex))
                    Card(
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.35f, 0.18f)
                            onSelectLevel(lvl.levelNumber)
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) hillAccent.copy(alpha = 0.24f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) hillAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .width(156.dp)
                            .testTag("sanctuary_level_${lvl.levelNumber}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LV.${lvl.levelNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = hillAccent
                                )
                                if (isCleared) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "Level cleared",
                                        tint = MintGlow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${lvl.goalMeters}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldCoin
                                    )
                                }
                            }
                            Text(
                                text = lvl.title,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${lvl.featuredJuice.label} • +${lvl.rewardCoins}c",
                                style = MaterialTheme.typography.labelSmall,
                                color = juiceColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Weather & Season quick strips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.WbSunny,
                    contentDescription = "Weather selector",
                    tint = GoldCoin,
                    modifier = Modifier.size(18.dp)
                )
                HollowWeather.entries.forEach { weather ->
                    FilterChip(
                        selected = weather == currentWeather,
                        onClick = {
                            onWeatherChange(weather)
                            when (weather) {
                                HollowWeather.STARFALL_NIGHT -> SoundEngine.play(SoundEffect.WEATHER_STARFALL)
                                HollowWeather.NEON_STORM, HollowWeather.ATOMIC_CANDY_STORM -> SoundEngine.play(SoundEffect.WEATHER_THUNDER)
                                else -> SoundEngine.play(SoundEffect.UI_CLICK)
                            }
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.5f, 0.15f)
                        },
                        label = { Text(weather.label, maxLines = 1) }
                    )
                }
                Icon(
                    imageVector = Icons.Filled.LocalFlorist,
                    contentDescription = "Season selector",
                    tint = MintGlow,
                    modifier = Modifier.size(18.dp)
                )
                HollowSeason.entries.forEach { season ->
                    FilterChip(
                        selected = season == currentSeason,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.4f, 0.2f)
                            onSeasonChange(season)
                        },
                        label = { Text(season.label, maxLines = 1) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (activePet == null) {
                EmptySanctuaryCard(onCreateClick = { showCreatorForge = true })
            } else {
                val rarityLabel = GameCatalog.computeRarityLabel(
                    lineageType = activePet.lineageType,
                    finish = activePet.finishEnum,
                    mutationCount = activePet.physicalMutations.size,
                    hasRareMutation = activePet.rareMutationId != null
                )
                val speciesSpec = GameCatalog.getSpecies(activePet.speciesId)
                val levelSkyTop = Color(GeneticsEngine.parseHexSafe(currentLevel.skyTopHex))
                val levelHillTop = Color(GeneticsEngine.parseHexSafe(currentLevel.hillTopHex))
                val levelHillBottom = Color(GeneticsEngine.parseHexSafe(currentLevel.hillBottomHex))
                val featuredJuiceColor = Color(GeneticsEngine.parseHexSafe(currentLevel.featuredJuice.accentHex))

                // Endless Interlevel Stage Card (with End-of-Level Bumper, Power Juices & Rollo Controls)
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, levelHillTop.copy(alpha = 0.72f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(275.dp)
                            .background(levelSkyTop)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sanctuary_backdrop),
                            contentDescription = "${currentLevel.title} habitat backdrop",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.45f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            levelSkyTop.copy(alpha = 0.55f),
                                            levelHillBottom.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )

                        // Physics-based Rolling & Bouncing Interlevel Stage (with Coins, Timed Power-Up Orbs, Obstacles & End-of-Level Bumper)
                        PufflePhysicsPlayground(
                            pet = activePet,
                            puffleSizeDp = 114.dp,
                            hillAccentColor = levelHillTop,
                            hillBaseColor = levelHillBottom,
                            waveAmplitudeDp = 15.dp,
                            floorPaddingBottomDp = 18.dp,
                            enableObstacles = true,
                            isGameOver = isInterlevelGameOver,
                            controller = rollController,
                            activeJuices = activeJuices,
                            selectedTrail = selectedTrail,
                            timedPowerUps = interlevelTimedPowerUps,
                            hasEndLevelBumper = true,
                            endBumperColor = featuredJuiceColor,
                            onCoinCollected = {
                                interlevelCoins += 2L
                                interlevelScore += 25L
                                lastBounceNotice = "+2c & +25 pts! Keep rolling to unlock Puffles!"
                            },
                            onPowerUpCollected = { collectedJuice ->
                                if (collectedJuice !in activeJuices) {
                                    onTogglePowerJuice(collectedJuice)
                                }
                                bonusRolls++
                                interlevelScore += 60L
                                lastBounceNotice = "Rolled by ${collectedJuice.label}! +1 Bonus Roll & +60 pts!"
                            },
                            onTimedPowerUpCollected = { powerType ->
                                interlevelTimedPowerUps = interlevelTimedPowerUps.activate(powerType)
                                bonusRolls++
                                interlevelScore += 80L
                                lastBounceNotice = "${powerType.label} Active (${powerType.durationSec.toInt()}s)!"
                            },
                            onTimedPowerUpTick = { dt ->
                                if (interlevelTimedPowerUps.timers.isNotEmpty()) {
                                    interlevelTimedPowerUps = interlevelTimedPowerUps.tick(dt)
                                }
                            },
                            onObstacleSmashedWhileInvincible = {
                                interlevelScore += 90L
                                interlevelCoins += 4L
                                lastBounceNotice = "Starlight Smash! +90 pts & +4c!"
                            },
                            onEndLevelBumperHit = {
                                val clearedLevel = currentLevel
                                onEndLevelBounce(clearedLevel)
                                bonusRolls++
                                interlevelScore += 150L
                                interlevelCoins += clearedLevel.rewardCoins
                                if (endlessInterlevelEnabled) {
                                    val nextNum = if (clearedLevel.levelNumber >= GameCatalog.sanctuaryLevels.size) {
                                        endlessLap++
                                        1
                                    } else {
                                        clearedLevel.levelNumber + 1
                                    }
                                    onSelectLevel(nextNum)
                                    lastBounceNotice =
                                        "Bounced Lv.${clearedLevel.levelNumber}! +${clearedLevel.featuredJuice.label} -> Rolling into Lv.$nextNum!"
                                } else {
                                    lastBounceNotice =
                                        "Bounced off Lv.${clearedLevel.levelNumber} End Bumper! +${clearedLevel.featuredJuice.label} & +1 Roll!"
                                }
                            },
                            onObstacleHit = {
                                val lost = (interlevelScore * 0.25f).toLong().coerceAtLeast(50L)
                                interlevelScore = (interlevelScore - lost).coerceAtLeast(0L)
                                lastLostPoints = lost
                                isInterlevelGameOver = true
                                interlevelTimedPowerUps = TimedPowerUpState()
                                lastBounceNotice = "Hit Obstacle! -$lost pts • Game Over!"
                            },
                            onPuffleTapped = {
                                SoundEngine.playSpeciesVoice(activePet.speciesId)
                                ParticleBus.emit(
                                    if (rarityLabel == "Creator-Class") BurstStyle.CREATOR_STORM else BurstStyle.SPARKLE_CLICK,
                                    0.5f,
                                    0.36f
                                )
                            },
                            modifier = Modifier.fillMaxSize()
                        ) { bodyState ->
                            // Timed Power-Up Countdown Pills inside Interlevel stage
                            if (interlevelTimedPowerUps.timers.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 10.dp, bottom = 36.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ArcadePowerUpType.entries.forEach { pType ->
                                        val rem = interlevelTimedPowerUps.remainingSeconds(pType)
                                        if (rem > 0f) {
                                            val pCol = Color(GeneticsEngine.parseHexSafe(pType.accentHex))
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.68f),
                                                border = BorderStroke(1.dp, pCol),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "${pType.label.substringBefore(" ")} ${"%.1f".format(rem)}s",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = pCol,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Surface(
                                color = Color.Black.copy(alpha = 0.52f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 10.dp, end = 10.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = "$lastBounceNotice • $interlevelScore pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            if (isInterlevelGameOver) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.56f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
                                        border = BorderStroke(1.5.dp, CoralPop),
                                        modifier = Modifier.padding(16.dp).testTag("interlevel_game_over_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Hit Obstacle!",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = CoralPop
                                            )
                                            Text(
                                                text = "Lost -$lastLostPoints pts • Score: $interlevelScore • +${interlevelCoins}c",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = GoldCoin
                                            )
                                            Button(
                                                onClick = {
                                                    SoundEngine.play(SoundEffect.UI_CONFIRM)
                                                    isInterlevelGameOver = false
                                                    lastBounceNotice = "Endless Interlevel Lv.${currentLevel.levelNumber} • Roll & Dodge!"
                                                },
                                                modifier = Modifier.height(44.dp).testTag("interlevel_retry_button")
                                            ) {
                                                Text("Roll Again!")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Top badges row & favorite/lore icon buttons above playground layer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BadgePill(text = "Lv.${currentLevel.levelNumber} ${currentBiome.label}", color = levelHillTop)
                                    BadgePill(text = "${interlevelScore} pts • $bonusRolls Rolls", color = GoldCoin)
                                }
                                val lifeStage = lifeStageLabel(activePet.level)
                                Text(
                                    text = "${activePet.name} • Lv.${activePet.level} ($lifeStage)",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${speciesSpec.name} • ${rarityLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_CLICK)
                                        onToggleFavorite(activePet)
                                    },
                                    modifier = Modifier.testTag("favorite_pet_button")
                                ) {
                                    Icon(
                                        imageVector = if (activePet.favoriteFlag) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Toggle favorite",
                                        tint = if (activePet.favoriteFlag) CoralPop else Color.White
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                                        showLoreDialog = true
                                    },
                                    modifier = Modifier.testTag("pet_lore_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = "Inspect pet lore and DNA",
                                        tint = GoldCoin
                                    )
                                }
                            }
                        }
                    }

                    // Interlevel Rollo-Style Controls Bar + Power Juices + Care Dashboard
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Rollo-style movement & bouncing controls inside Interlevel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    SoundEngine.play(SoundEffect.UI_CLICK)
                                    rollController.rollLeft()
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(0.95f).height(48.dp).testTag("interlevel_roll_left")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Roll left", modifier = Modifier.size(18.dp))
                                Text("Roll", maxLines = 1)
                            }

                            Surface(
                                color = if (isHoldingDive) GoldCoin else CyanPulse.copy(alpha = 0.85f),
                                contentColor = Color(0xFF090D1F),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .pointerInput(activePet.id) {
                                        detectTapGestures(
                                            onPress = {
                                                isHoldingDive = true
                                                rollController.setDiving(true)
                                                SoundEngine.play(SoundEffect.UI_CLICK)
                                                tryAwaitRelease()
                                                isHoldingDive = false
                                                rollController.setDiving(false)
                                            }
                                        )
                                    }
                                    .testTag("interlevel_dive_button")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = "Hold Dive", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("DIVE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = {
                                    SoundEngine.play(SoundEffect.CARE_PLAY)
                                    rollController.bounce()
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("interlevel_bounce_button")
                            ) {
                                Icon(Icons.Filled.ArrowUpward, contentDescription = "Bounce", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("BOUNCE", maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = {
                                    SoundEngine.play(SoundEffect.DASH_BURST)
                                    if (bonusRolls > 0) bonusRolls--
                                    rollController.rollRight()
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(0.95f).height(48.dp).testTag("interlevel_roll_right")
                            ) {
                                Text("Roll", maxLines = 1)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Roll right", modifier = Modifier.size(18.dp))
                            }
                        }

                        // Shared Power Juices Bar (same Power Juices used in Rollo Rush!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.LocalDrink,
                                    contentDescription = "Power Juices",
                                    tint = GoldCoin,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Power Juices (${activeJuices.size}/4)", style = MaterialTheme.typography.labelLarge)
                            }
                            Text(
                                text = "Rolls Earned: $bonusRolls",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintGlow
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PowerJuice.entries, key = { it.name }) { juice ->
                                val active = juice in activeJuices
                                val jColor = Color(GeneticsEngine.parseHexSafe(juice.accentHex))
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                                        ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.5f, 0.4f)
                                        onTogglePowerJuice(juice)
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(jColor)
                                        )
                                    },
                                    label = { Text("${juice.label} (${juice.bonusTag})", maxLines = 1) },
                                    modifier = Modifier.testTag("juice_chip_${juice.name}")
                                )
                            }
                        }

                        PuffleCareDashboard(
                            puffleState = puffleState,
                            onCareAction = { action -> onCareAction(activePet, action) },
                            onTogglePeriodicUpdates = onTogglePeriodicUpdates,
                            coinPreview = { action ->
                                CreatureTraits.careCoins(
                                    currentSeason.careCoinReward(action.coinReward),
                                    pets,
                                    puffleState.speciesId
                                )
                            }
                        )

                        // Enter Current Level in Rollo Rush + Powers + Next Level
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    SoundEngine.play(SoundEffect.DASH_BURST)
                                    ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.5f, 0.5f)
                                    onPlayRolloRush()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(50.dp)
                                    .testTag("launch_rollo_rush_button")
                            ) {
                                Icon(Icons.Filled.SportsEsports, contentDescription = "Enter Rollo Rush Level")
                                Spacer(Modifier.width(6.dp))
                                Text("Enter Lv.${currentLevel.levelNumber}", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = {
                                    SoundEngine.play(SoundEffect.UI_CLICK)
                                    showAbilitiesDialog = true
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("manage_abilities_button")
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = "Abilities", tint = GoldCoin)
                                Spacer(Modifier.width(4.dp))
                                Text("Powers (${activePet.abilities.size})", maxLines = 1)
                            }
                        }

                        // Roll Across Game Modes Portals
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    SoundEngine.play(SoundEffect.DASH_BURST)
                                    ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.35f, 0.65f)
                                    onSwitchMode(PuffleTab.BREEDING)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("roll_mode_breeding")
                            ) {
                                Icon(Icons.Filled.Egg, contentDescription = "Roll to Hatch and Breed", tint = MintGlow, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Roll to Hatch", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    SoundEngine.play(SoundEffect.DASH_BURST)
                                    ParticleBus.emit(BurstStyle.FROST_BLAST, 0.7f, 0.65f)
                                    onSwitchMode(PuffleTab.STUDIO)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("roll_mode_studio")
                            ) {
                                Icon(Icons.Filled.Checkroom, contentDescription = "Roll to Style and Lab", tint = VioletPrism, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Roll to Lab", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                                    onOpenOracle()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("open_oracle_sanctuary")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = "Ask Sprite Oracle", tint = GoldCoin, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Oracle AI", maxLines = 1)
                            }
                        }

                        // Active Abilities Chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activePet.abilityEnums.forEach { ability ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "⚡ ${ability.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldCoin,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            activePet.rareMutationEnum?.let { rare ->
                                Surface(
                                    color = VioletPrism.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, VioletPrism)
                                ) {
                                    Text(
                                        text = "★ ${rare.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pet Collection, Quests & Creator Forge Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Puffles (${pets.size})",
                    style = MaterialTheme.typography.titleLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            showQuestsDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("open_quests_button")
                    ) {
                        Icon(Icons.Filled.Explore, contentDescription = "Quests and Boss Raids", tint = GoldCoin)
                        Spacer(Modifier.width(4.dp))
                        Text("Quests")
                    }
                    OutlinedButton(
                        onClick = {
                            SoundEngine.play(SoundEffect.CREATOR_HARMONICS)
                            ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.5f, 0.5f)
                            showCreatorForge = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("open_creator_forge_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Creator Forge")
                        Spacer(Modifier.width(4.dp))
                        Text("Forge")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(pets, key = { it.id }) { pet ->
                    val isSelected = pet.id == activePet?.id
                    Card(
                        onClick = {
                            SoundEngine.playSpeciesVoice(pet.speciesId)
                            onSelectPet(pet.id)
                        },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) CyanPulse else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .width(118.dp)
                            .testTag("pet_card_${pet.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PuffleAvatarCanvas(
                                pet = pet,
                                modifier = Modifier.size(68.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = pet.name,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Lv.${pet.level} • ${pet.lineageEnum.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLoreDialog && activePet != null) {
        PetLoreDnaDialog(
            pet = activePet,
            onDismiss = {
                SoundEngine.play(SoundEffect.UI_CANCEL)
                showLoreDialog = false
            }
        )
    }

    if (showAbilitiesDialog && activePet != null) {
        AbilityManagerDialog(
            pet = activePet,
            coins = profile.coins,
            onToggleAbility = { ab ->
                SoundEngine.play(SoundEffect.ABILITY_SUGAR_NOVA)
                ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.5f, 0.4f)
                onToggleAbility(activePet, ab)
            },
            onDismiss = { showAbilitiesDialog = false }
        )
    }

    if (showCreatorForge) {
        CreatorForgeDialog(
            profile = profile,
            onCreate = { name, sp, hex, fin, eye, anim ->
                SoundEngine.play(SoundEffect.CREATOR_HARMONICS)
                ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.5f, 0.5f)
                onCreateCustomPet(name, sp, hex, fin, eye, anim)
                showCreatorForge = false
            },
            onDismiss = {
                SoundEngine.play(SoundEffect.UI_CANCEL)
                showCreatorForge = false
            }
        )
    }

    if (showQuestsDialog) {
        QuestsAndBossesDialog(
            activePet = activePet,
            onCompleteQuest = { quest ->
                if (quest.isBossRaid) {
                    SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                    ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.5f, 0.45f)
                } else {
                    SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                    ParticleBus.emit(BurstStyle.FIREWORKS, 0.5f, 0.45f)
                }
                onCompleteQuest(quest)
                showQuestsDialog = false
            },
            onDismiss = {
                SoundEngine.play(SoundEffect.UI_CANCEL)
                showQuestsDialog = false
            }
        )
    }
}

@Composable
private fun BadgePill(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.25f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.78f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private fun rarityColor(rarity: String): Color = when (rarity) {
    "Creator-Class" -> Color(0xFFF472B6)
    "Mythic" -> Color(0xFFA855F7)
    "Legendary" -> Color(0xFFFACC15)
    "Epic" -> Color(0xFF38BDF8)
    "Rare" -> Color(0xFF34D399)
    else -> Color(0xFF94A3B8)
}

@Composable
private fun EmptySanctuaryCard(onCreateClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Welcome to Sprite Hollow!", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(
                "Create a custom Puffle in the Creator Forge or hatch an egg from your Hatchery.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Button(onClick = onCreateClick, modifier = Modifier.height(48.dp)) {
                Text("Open Creator Forge")
            }
        }
    }
}

@Composable
private fun PetLoreDnaDialog(pet: PetRecord, onDismiss: () -> Unit) {
    val spec = GameCatalog.getSpecies(pet.speciesId)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${pet.name} • Lore & Genome") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${spec.name} (${spec.originRealm})", style = MaterialTheme.typography.titleMedium, color = CyanPulse)
                Text(
                    "Family: ${spec.family} • Element: ${spec.element} • Bloodline: ${spec.bloodline}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MintGlow
                )
                Text(
                    "Stage: ${lifeStageLabel(pet.level)} (Lv.${pet.level}) • Personality: ${spec.personality} • Favorite Food: ${spec.favoriteFood}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(spec.loreStory, style = MaterialTheme.typography.bodyMedium)
                if (pet.customLoreNote.isNotBlank()) {
                    Text("Keeper's Note: ${pet.customLoreNote}", style = MaterialTheme.typography.bodyMedium, color = GoldCoin)
                }
                if (pet.parentNames.isNotEmpty()) {
                    Text("Lineage Parents: ${pet.parentNames.joinToString(" × ")} (Gen ${pet.generation})", style = MaterialTheme.typography.labelLarge)
                }
                Text("Dominant Genes:", style = MaterialTheme.typography.labelLarge, color = MintGlow)
                Text(
                    pet.dominantGenes.joinToString(", ") { GeneticsEngine.describeGeneCode(it) },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Hidden Recessive Carrier Genes:", style = MaterialTheme.typography.labelLarge, color = VioletPrism)
                Text(
                    pet.recessiveGenes.joinToString(", ") { GeneticsEngine.describeGeneCode(it) },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Physical Mutations: ${pet.mutationEnums.joinToString { it.label }.ifBlank { "None" }}", style = MaterialTheme.typography.bodyMedium)
                pet.rareMutationEnum?.let { rare ->
                    Text("Rare Mutation — ${rare.title}: ${rare.lore}", style = MaterialTheme.typography.bodyMedium, color = GoldCoin)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun AbilityManagerDialog(
    pet: PetRecord,
    coins: Long,
    onToggleAbility: (PetAbility) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Powers & Abilities (${pet.abilities.size}/6)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Equip up to 6 abilities for Rollo Rush! Learning a new power costs 40 Coins (Balance: $coins).",
                    style = MaterialTheme.typography.bodyMedium
                )
                PetAbility.entries.forEach { ability ->
                    val active = ability.name in pet.abilities
                    Surface(
                        onClick = { onToggleAbility(ability) },
                        color = if (active) CyanPulse.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (active) CyanPulse else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ability.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(ability.rollyEffect, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (active) {
                                Icon(Icons.Filled.Check, contentDescription = "Active", tint = CyanPulse)
                            } else {
                                Text("40c", style = MaterialTheme.typography.labelSmall, color = GoldCoin)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreatorForgeDialog(
    profile: UserProfile,
    onCreate: (String, String, String, FinishStyle, EyeStyle, AnimationStyle) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedSpeciesId by remember { mutableStateOf(profile.unlockedSpecies.firstOrNull() ?: "frost_puffle") }
    var selectedColorHex by remember { mutableStateOf(GameCatalog.colorSwatches.first().hex) }
    var selectedFinish by remember { mutableStateOf(FinishStyle.HOLOGRAPHIC) }
    var selectedEye by remember { mutableStateOf(EyeStyle.STARRY) }
    var selectedAnim by remember { mutableStateOf(AnimationStyle.BOUNCY) }

    val previewPet = remember(name, selectedSpeciesId, selectedColorHex, selectedFinish, selectedEye, selectedAnim) {
        GeneticsEngine.createStarterPet("preview", selectedSpeciesId, name.ifBlank { "New Puff" }).copy(
            primaryColorHex = selectedColorHex,
            finishStyle = selectedFinish.name,
            eyeStyle = selectedEye.name,
            animationStyle = selectedAnim.name
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Creator Forge (100 Coins)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PuffleAvatarCanvas(pet = previewPet, modifier = Modifier.size(110.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("Puffle Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Unlocked Species", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    profile.unlockedSpecies.forEach { spId ->
                        val spec = GameCatalog.getSpecies(spId)
                        FilterChip(
                            selected = selectedSpeciesId == spId,
                            onClick = { selectedSpeciesId = spId },
                            label = { Text(spec.name) }
                        )
                    }
                }
                val speciesCoats = remember(selectedSpeciesId) { SpeciesColorPresets.forSpecies(selectedSpeciesId) }
                if (speciesCoats.isNotEmpty()) {
                    Text(
                        "${GameCatalog.getSpecies(selectedSpeciesId).name} Coats",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        speciesCoats.forEach { preset ->
                            CoatSwatch(
                                swatch = preset,
                                selected = selectedColorHex == preset.hex,
                                onSelect = { picked -> selectedColorHex = picked.hex }
                            )
                        }
                    }
                }
                Text("Color Coat", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameCatalog.colorSwatches.forEach { swatch ->
                        CoatSwatch(
                            swatch = swatch,
                            selected = selectedColorHex == swatch.hex,
                            onSelect = { picked -> selectedColorHex = picked.hex }
                        )
                    }
                }
                Text("Sprite Finish", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FinishStyle.entries.forEach { fin ->
                        FilterChip(
                            selected = selectedFinish == fin,
                            onClick = { selectedFinish = fin },
                            label = { Text(fin.label) }
                        )
                    }
                }
                Text("Eyes & Animation", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EyeStyle.entries.forEach { eye ->
                        FilterChip(
                            selected = selectedEye == eye,
                            onClick = { selectedEye = eye },
                            label = { Text(eye.label) }
                        )
                    }
                    AnimationStyle.entries.forEach { anim ->
                        FilterChip(
                            selected = selectedAnim == anim,
                            onClick = { selectedAnim = anim },
                            label = { Text(anim.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, selectedSpeciesId, selectedColorHex, selectedFinish, selectedEye, selectedAnim) },
                enabled = profile.coins >= 100L
            ) {
                Text("Forge (100c)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun lifeStageLabel(level: Long): String = when {
    level >= 21L -> "Ancient"
    level >= 11L -> "Elder"
    level >= 6L -> "Adult"
    level >= 3L -> "Teen"
    else -> "Baby"
}

@Composable
private fun QuestsAndBossesDialog(
    activePet: PetRecord?,
    onCompleteQuest: (HollowQuest) -> Unit,
    onDismiss: () -> Unit
) {
    val petLevel = activePet?.level ?: 0L
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sprite Hollow Quests & Bosses") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (activePet != null) {
                        "Active Champion: ${activePet.name} (Lv.${activePet.level})"
                    } else {
                        "Select or create a Puffle to embark on quests!"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanPulse
                )
                GameCatalog.questsList.forEach { quest ->
                    val eligible = activePet != null && petLevel >= quest.requiredLevel
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (quest.isBossRaid) CoralPop.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (quest.isBossRaid) CoralPop else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = quest.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (quest.isBossRaid) CoralPop else GoldCoin
                            )
                            Text(quest.description, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Reward: ${quest.rewardLabel} • Req: Lv.${quest.requiredLevel}+",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintGlow
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { onCompleteQuest(quest) },
                                enabled = eligible,
                                modifier = Modifier.fillMaxWidth().height(44.dp).testTag("claim_${quest.id}")
                            ) {
                                Text(
                                    when {
                                        activePet == null -> "Need Active Puffle"
                                        !eligible -> "Reach Lv.${quest.requiredLevel}"
                                        quest.isBossRaid -> "Challenge Boss Raid!"
                                        else -> "Complete Quest"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
