package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.CreatureTraits
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.WardrobeSlot
import com.example.data.model.PowerJuice
import com.example.data.model.UiState
import com.example.ui.auth.signOutUser
import com.example.ui.components.BurstStyle
import com.example.ui.components.HollowBiome
import com.example.ui.components.HollowSeason
import com.example.ui.components.HollowWeather
import com.example.ui.components.ParticleBus
import com.example.ui.components.WorldParticleOverlay
import com.example.ui.screens.BreedingHatcheryScreen
import com.example.ui.screens.RolloRushScreen
import com.example.ui.screens.PlinkoScreen
import com.example.ui.screens.SanctuaryScreen
import com.example.ui.screens.WardrobeResearchScreen
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.viewmodel.PuffleViewModel
import kotlinx.coroutines.launch

enum class PuffleTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    ROLLO_RUSH("Rollo Rush", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_rollo_rush"),
    SANCTUARY("Care & World", Icons.Filled.Pets, Icons.Outlined.Pets, "nav_sanctuary"),
    BREEDING("Hatch & Breed", Icons.Filled.Egg, Icons.Outlined.Egg, "nav_breeding"),
    STUDIO("Style & Lab", Icons.Filled.Checkroom, Icons.Outlined.Checkroom, "nav_studio"),
    PLINKO("Plinko", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_plinko")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: PuffleViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val sanctuaryState by viewModel.sanctuaryState.collectAsStateWithLifecycle()
    val puffleState by viewModel.puffleState.collectAsStateWithLifecycle()
    val selectedPetId by viewModel.selectedPetId.collectAsStateWithLifecycle()
    val isMuted by SoundEngine.isMuted.collectAsStateWithLifecycle()
    val isMusicEnabled by SoundEngine.isMusicEnabled.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        SoundEngine.startBackgroundMusic()
        onDispose {
            SoundEngine.stopBackgroundMusic()
        }
    }

    var currentTab by remember { mutableStateOf(PuffleTab.ROLLO_RUSH) }
    // The runner is the game; the other three features live inside the Shop you enter from it.
    var shopOpen by remember { mutableStateOf(false) }
    var currentBiome by remember { mutableStateOf(HollowBiome.LOLLIPOP_MEADOWS) }
    var currentLevelNumber by rememberSaveable { mutableStateOf(1) }
    var clearedLevels by remember { mutableStateOf(setOf<Int>()) }
    var activePowerJuices by remember { mutableStateOf(setOf(PowerJuice.TURBO_BERRY)) }
    var currentSeason by remember { mutableStateOf(HollowSeason.SPRING_FROSTING) }
    var currentWeather by remember { mutableStateOf(HollowWeather.CLEAR) }
    var unlockedPetPopupName by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val currentLevel = remember(currentLevelNumber) { GameCatalog.getLevel(currentLevelNumber) }

    fun selectLevel(levelNumber: Int) {
        val lvl = GameCatalog.getLevel(levelNumber)
        currentLevelNumber = lvl.levelNumber
        currentBiome = HollowBiome.entries.firstOrNull { it.name == lvl.biomeId } ?: HollowBiome.LOLLIPOP_MEADOWS
    }

    fun togglePowerJuice(juice: PowerJuice) {
        activePowerJuices = if (juice in activePowerJuices) {
            activePowerJuices - juice
        } else {
            activePowerJuices + juice
        }
    }

    if (shopOpen) {
        BackHandler {
            SoundEngine.play(SoundEffect.UI_CANCEL)
            shopOpen = false
            currentTab = PuffleTab.ROLLO_RUSH
        }
    }

    LaunchedEffect(viewModel) {
        launch {
            viewModel.feedbackEvents.collect { msg ->
                snackbarHostState.showSnackbar(msg)
            }
        }
        launch {
            viewModel.capsuleUnlockEvents.collect { petNames ->
                unlockedPetPopupName = petNames
                SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.5f, 0.45f)
            }
        }
    }

    val snapshot = (sanctuaryState as? UiState.Success)?.data
    val activePet = remember(snapshot, selectedPetId) {
        snapshot?.let { viewModel.resolveActivePet(it.pets) }
    }
    val rarityTierLabel = remember(activePet) {
        activePet?.let {
            GameCatalog.computeRarityLabel(
                lineageType = it.lineageType,
                finish = it.finishEnum,
                mutationCount = it.physicalMutations.size,
                hasRareMutation = it.rareMutationId != null
            )
        } ?: "Common"
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (shopOpen) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                SoundEngine.play(SoundEffect.UI_CANCEL)
                                shopOpen = false
                                currentTab = PuffleTab.ROLLO_RUSH
                            },
                            modifier = Modifier.testTag("shop_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Rollo Rush"
                            )
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Puffle Shop", style = MaterialTheme.typography.titleLarge)
                            if (snapshot != null) {
                                Surface(
                                    color = GoldCoin.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${snapshot.profile.coins}🌸",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldCoin,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = MintGlow.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Science,
                                            contentDescription = "Research points",
                                            tint = MintGlow,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "${snapshot.profile.researchPoints} RP",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MintGlow
                                        )
                                    }
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { SoundEngine.toggleMusic() },
                            modifier = Modifier.testTag("toggle_music_button")
                        ) {
                            Icon(
                                imageVector = if (isMusicEnabled && !isMuted) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                                contentDescription = if (isMusicEnabled) "Mute background music" else "Play background music",
                                tint = if (isMusicEnabled && !isMuted) MintGlow else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { SoundEngine.toggleMute() },
                            modifier = Modifier.testTag("toggle_sound_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                contentDescription = if (isMuted) "Unmute sound effects" else "Mute sound effects",
                                tint = if (isMuted) MaterialTheme.colorScheme.onSurfaceVariant else CyanPulse
                            )
                        }
                        IconButton(
                            onClick = {
                                signOutUser(credentialManager, scope)
                            },
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                    )
                )
                }
            },
            bottomBar = {
                if (shopOpen && !useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        PuffleTab.entries.filter { it != PuffleTab.ROLLO_RUSH }.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    SoundEngine.play(SoundEffect.UI_CLICK)
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail && shopOpen) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            PuffleTab.entries.filter { it != PuffleTab.ROLLO_RUSH }.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_CLICK)
                                        currentTab = tab
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (val state = sanctuaryState) {
                            is UiState.Loading -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = CyanPulse)
                                    Spacer(Modifier.size(12.dp))
                                    Text("Entering Sprite Hollow...", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            is UiState.Error -> {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(24.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Sanctuary Sync Error", style = MaterialTheme.typography.headlineSmall)
                                    Spacer(Modifier.size(8.dp))
                                    Text(state.message, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.size(16.dp))
                                    Button(onClick = { signOutUser(credentialManager, scope) }) {
                                        Text("Switch Account")
                                    }
                                }
                            }
                            is UiState.Success -> {
                                val data = state.data
                                when (currentTab) {
                                    PuffleTab.SANCTUARY -> {
                                        SanctuaryScreen(
                                            profile = data.profile,
                                            pets = data.pets,
                                            activePet = activePet,
                                            puffleState = puffleState,
                                            currentLevel = currentLevel,
                                            clearedLevels = clearedLevels,
                                            activeJuices = activePowerJuices,
                                            currentBiome = currentBiome,
                                            currentSeason = currentSeason,
                                            currentWeather = currentWeather,
                                            onSelectLevel = { selectLevel(it) },
                                            onTogglePowerJuice = { togglePowerJuice(it) },
                                            onEndLevelBounce = { lvl ->
                                                val firstClear = lvl.levelNumber !in clearedLevels
                                                clearedLevels = clearedLevels + lvl.levelNumber
                                                activePowerJuices = activePowerJuices + lvl.featuredJuice
                                                val homeBonus = CreatureTraits.biomeRewardMultiplier(activePet?.speciesId, lvl.biomeId)
                                                val coinsAwarded = ((if (firstClear) lvl.rewardCoins else (lvl.rewardCoins / 3L).coerceAtLeast(15L)) * homeBonus).toLong()
                                                val rpAwarded = ((if (firstClear) lvl.rewardRp else 5L) * homeBonus).toLong()
                                                viewModel.completeQuestReward(
                                                    profile = data.profile,
                                                    questTitle = "Level ${lvl.levelNumber}: ${lvl.title} End Bounce",
                                                    rewardCoins = coinsAwarded,
                                                    rewardRp = rpAwarded,
                                                    rewardEggSpeciesId = null
                                                )
                                            },
                                            onBiomeChange = { biome ->
                                                currentBiome = biome
                                                currentLevelNumber = GameCatalog.getLevelForBiome(biome.name).levelNumber
                                            },
                                            onSeasonChange = { currentSeason = it },
                                            onWeatherChange = { currentWeather = it },
                                            onSelectPet = { viewModel.selectPet(it) },
                                            onCareAction = { pet, action ->
                                                viewModel.performCare(data.profile, pet, action, currentSeason)
                                            },
                                            onTogglePeriodicUpdates = { viewModel.togglePeriodicUpdates() },
                                            onToggleAbility = { pet, ability ->
                                                viewModel.toggleAbilityOnPet(data.profile, pet, ability)
                                            },
                                            onToggleFavorite = { pet ->
                                                viewModel.updatePetStyle(pet, favoriteFlag = !pet.favoriteFlag)
                                            },
                                            onCreateCustomPet = { name, sp, hex, fin, eye, anim ->
                                                viewModel.createCustomPet(data.profile, name, sp, hex, fin, eye, anim)
                                            },
                                            onCompleteQuest = { quest ->
                                                viewModel.completeQuestReward(
                                                    profile = data.profile,
                                                    questTitle = quest.title,
                                                    rewardCoins = quest.rewardCoins,
                                                    rewardRp = quest.rewardRp,
                                                    rewardEggSpeciesId = quest.rewardEggSpeciesId
                                                )
                                            },
                                            onPlayRolloRush = {
                                                shopOpen = false
                                                currentTab = PuffleTab.ROLLO_RUSH
                                            },
                                            onSwitchMode = { tab ->
                                                SoundEngine.play(SoundEffect.DASH_BURST)
                                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.5f, 0.78f)
                                                currentTab = tab
                                            }
                                        )
                                    }
                                    PuffleTab.BREEDING -> {
                                        BreedingHatcheryScreen(
                                            profile = data.profile,
                                            pets = data.pets,
                                            eggs = data.eggs,
                                            onTapEgg = { viewModel.tapEgg(it) },
                                            onHatchEgg = { egg, name -> viewModel.hatchEgg(egg, name) },
                                            onBreedParents = { parents -> viewModel.breedParents(data.profile, parents) },
                                            onBuySpeciesEgg = { spId -> viewModel.buySpeciesEgg(data.profile, spId) }
                                        )
                                    }
                                    PuffleTab.PLINKO -> {
                                        PlinkoScreen(
                                            profile = data.profile,
                                            viewModel = viewModel,
                                            onBack = { currentTab = PuffleTab.ROLLO_RUSH }
                                        )
                                    }
                                    PuffleTab.STUDIO -> {
                                        WardrobeResearchScreen(
                                            profile = data.profile,
                                            activePet = activePet,
                                            onBuyAndEquipItem = { pet, itemId ->
                                                viewModel.buyAndEquipWardrobeItem(data.profile, pet, itemId)
                                            },
                                            onClearSlot = { pet, slot ->
                                                when (slot) {
                                                    WardrobeSlot.HAT -> viewModel.updatePetStyle(pet, equippedHatId = "")
                                                    WardrobeSlot.OUTFIT -> viewModel.updatePetStyle(pet, equippedOutfitId = "")
                                                    WardrobeSlot.ACCESSORY -> viewModel.updatePetStyle(pet, equippedAccessoryId = "")
                                                }
                                            },
                                            onCustomizeAppearance = { pet, name, tintHex, fin, eye, anim, lore ->
                                                viewModel.updatePetStyle(
                                                    pet = pet,
                                                    name = name,
                                                    customTintHex = tintHex,
                                                    finishStyle = fin,
                                                    eyeStyle = eye,
                                                    animationStyle = anim,
                                                    customLoreNote = lore
                                                )
                                            },
                                            onUnlockSpecies = { spId ->
                                                viewModel.unlockSpeciesResearch(data.profile, spId)
                                            }
                                        )
                                    }
                                    PuffleTab.ROLLO_RUSH -> {
                                        RolloRushScreen(
                                            profile = data.profile,
                                            pets = data.pets,
                                            activePet = activePet,
                                            puffleState = puffleState,
                                            currentLevel = currentLevel,
                                            clearedLevels = clearedLevels,
                                            activeJuices = activePowerJuices,
                                            onSelectLevel = { selectLevel(it) },
                                            onTogglePowerJuice = { togglePowerJuice(it) },
                                            onActivatePowerJuice = { juice ->
                                                activePowerJuices = activePowerJuices + juice
                                            },
                                            onLevelCleared = { lvl ->
                                                val firstClear = lvl.levelNumber !in clearedLevels
                                                clearedLevels = clearedLevels + lvl.levelNumber
                                                activePowerJuices = activePowerJuices + lvl.featuredJuice
                                                if (firstClear) {
                                                    val homeBonus = CreatureTraits.biomeRewardMultiplier(activePet?.speciesId, lvl.biomeId)
                                                    viewModel.completeQuestReward(
                                                        profile = data.profile,
                                                        questTitle = "Level ${lvl.levelNumber}: ${lvl.title} Cleared",
                                                        rewardCoins = (lvl.rewardCoins * homeBonus).toLong(),
                                                        rewardRp = (lvl.rewardRp * homeBonus).toLong(),
                                                        rewardEggSpeciesId = null
                                                    )
                                                }
                                            },
                                            onSelectPet = { viewModel.selectPet(it) },
                                            onCareAction = { pet, action ->
                                                viewModel.performCare(data.profile, pet, action, currentSeason)
                                            },
                                            onCrackMysteryCapsule = {
                                                viewModel.rollCapsuleUnlockPet(data.profile)
                                            },
                                            onRunCompleted = { pet, runScore, coins, hungerGain, hygieneGain, happinessGain, capsules ->
                                                viewModel.recordRolloRushRewards(
                                                    profile = data.profile,
                                                    pet = pet,
                                                    runScore = runScore,
                                                    coinsCollected = coins,
                                                    careHungerGain = hungerGain,
                                                    careHygieneGain = hygieneGain,
                                                    careHappinessGain = happinessGain,
                                                    capsuleSpeciesIds = capsules
                                                )
                                            },
                                            onEnterSanctuary = {
                                                SoundEngine.play(SoundEffect.DASH_BURST)
                                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.5f, 0.78f)
                                                shopOpen = true
                                                currentTab = PuffleTab.SANCTUARY
                                            },
                                            onOpenShop = {
                                                SoundEngine.play(SoundEffect.DASH_BURST)
                                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.5f, 0.78f)
                                                shopOpen = true
                                                currentTab = PuffleTab.SANCTUARY
                                            },
                                            onOpenPlinko = {
                                                SoundEngine.play(SoundEffect.DASH_BURST)
                                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.5f, 0.78f)
                                                shopOpen = true
                                                currentTab = PuffleTab.PLINKO
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // World Particle, Biome, Weather & Burst Overlay (non-blocking visual polish)
                WorldParticleOverlay(
                    biome = currentBiome,
                    weather = currentWeather,
                    rarityTierLabel = rarityTierLabel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    unlockedPetPopupName?.let { petName ->
        AlertDialog(
            onDismissRequest = { unlockedPetPopupName = null },
            title = { Text("New Puffle Unlocked!") },
            text = {
                Text(
                    "Rollo Capsule Cracked! $petName has joined your Sanctuary and is ready to roll and care for!",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(onClick = { unlockedPetPopupName = null }) {
                    Text("Awesome!")
                }
            }
        )
    }
}
