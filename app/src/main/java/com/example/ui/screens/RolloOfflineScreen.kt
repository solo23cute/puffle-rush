package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.catalog.CreatureTraits
import com.example.data.local.OfflineSave
import com.example.data.local.OfflineSaveStore
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.HollowQuest
import com.example.data.catalog.WardrobeSlot
import com.example.data.model.AnimationStyle
import com.example.data.model.EggRecord
import com.example.data.model.EggType
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PowerJuice
import com.example.data.model.SanctuaryLevel
import com.example.data.model.UserProfile
import com.example.domain.GeneticsEngine
import com.example.ui.PuffleTab
import com.example.ui.components.HollowBiome
import com.example.ui.components.HollowSeason
import com.example.ui.components.careCoinReward
import com.example.ui.components.HollowWeather
import com.example.ui.model.PuffleState
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.viewmodel.CareAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Fully local session for the downloadable build: no Firebase account or network needed.
 * Progress persists across restarts via OfflineSaveStore (coins, pets, eggs, cleared levels);
 * every feature (care, hatchery, breeding, wardrobe, research, quests) works against the
 * same persisted profile the runner uses.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RolloOfflineScreen(modifier: Modifier = Modifier) {
    val offlineUserId = "offline-keeper"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val saved = remember { OfflineSaveStore.load(context) }

    // Local ids: Pets/Eggs normally get document ids from Firestore. Offline they must be unique
    // here or pet switching, hatching and breeding all collapse onto the same empty id.
    var petSeq by remember { mutableIntStateOf((saved?.pets?.size ?: 0) + 10) }
    var eggSeq by remember { mutableIntStateOf((saved?.eggs?.size ?: 0) + 10) }

    fun nextPetId(): String = "offline-pet-${petSeq++}"
    fun nextEggId(): String = "offline-egg-${eggSeq++}"

    fun localPet(speciesId: String, name: String): PetRecord =
        GeneticsEngine.createStarterPet(offlineUserId, speciesId, name).copy(id = nextPetId())

    fun localEgg(speciesId: String, type: EggType): EggRecord =
        GeneticsEngine.createEggFromSpecies(offlineUserId, speciesId, type).copy(id = nextEggId())

    fun toast(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    var profile by remember {
        mutableStateOf(
            saved?.profile ?: UserProfile(
                id = offlineUserId,
                userId = offlineUserId,
                displayName = "Offline Keeper",
                coins = 500L,
                researchPoints = 90L,
                unlockedSpecies = listOf("frost_puffle", "coral_otter", "prism_bunny")
            )
        )
    }
    var pets by remember {
        mutableStateOf(
            saved?.pets ?: listOf(
                localPet("frost_puffle", "Pip"),
                localPet("coral_otter", "Ripple"),
                localPet("prism_bunny", "Prism")
            )
        )
    }
    var eggs by remember { mutableStateOf(saved?.eggs ?: listOf(localEgg("dragon_puff", EggType.WILD))) }
    var activePetId by remember { mutableStateOf(saved?.activePetId ?: pets.first().id) }
    var claimedQuests by remember { mutableStateOf(setOf<String>()) }
    var periodicActive by remember { mutableStateOf(true) }

    var currentLevelNumber by remember { mutableIntStateOf(saved?.currentLevelNumber ?: 1) }
    var clearedLevels by remember { mutableStateOf(saved?.clearedLevels ?: emptySet()) }
    var activeJuices by remember { mutableStateOf<Set<PowerJuice>>(emptySet()) }
    var currentBiome by remember { mutableStateOf(HollowBiome.LOLLIPOP_MEADOWS) }
    var currentSeason by remember { mutableStateOf(HollowSeason.SPRING_FROSTING) }
    var currentWeather by remember { mutableStateOf(HollowWeather.CLEAR) }

    var shopOpen by remember { mutableStateOf(false) }
    var shopTab by remember { mutableStateOf(PuffleTab.SANCTUARY) }

    // Persist the offline session so coins, pets, eggs and cleared levels survive a restart.
    LaunchedEffect(profile, pets, eggs, clearedLevels, activePetId, currentLevelNumber) {
        OfflineSaveStore.save(
            context,
            OfflineSave(
                profile = profile,
                pets = pets,
                eggs = eggs,
                clearedLevels = clearedLevels,
                activePetId = activePetId,
                currentLevelNumber = currentLevelNumber
            )
        )
    }

    val activePet = pets.firstOrNull { it.id == activePetId } ?: pets.first()
    val currentLevel = GameCatalog.getLevel(currentLevelNumber)
    val puffleState = PuffleState.fromPet(activePet, isPeriodicActive = periodicActive)

    // Care stats drift while the periodic toggle is on, exactly like the synced build.
    LaunchedEffect(periodicActive) {
        while (true) {
            delay(7_000L)
            if (periodicActive) {
                pets = pets.map { pet ->
                    if (pet.id != activePetId) {
                        pet
                    } else {
                        pet.copy(
                            hunger = (pet.hunger - CreatureTraits.hungerDecayStep(2L, pet.speciesId)).coerceAtLeast(0L),
                            hygiene = (pet.hygiene - CreatureTraits.hygieneDecayStep(1L, pet.speciesId)).coerceAtLeast(0L),
                            happiness = (pet.happiness - 2L).coerceAtLeast(0L)
                        )
                    }
                }
            }
        }
    }

    fun careFor(pet: PetRecord, action: CareAction) {
        val coinReward = currentSeason.careCoinReward(action.coinReward)
        val rpReward = when (currentSeason) {
            HollowSeason.CARAMEL_AUTUMN -> (action.rpReward * 1.25f).toLong().coerceAtLeast(action.rpReward + 2L)
            HollowSeason.FROSTBITE_WINTER -> action.rpReward + 2L
            else -> action.rpReward
        }
        val xpGain = if (currentSeason == HollowSeason.SPRING_FROSTING) {
            (action.xpGain * 1.35f).toLong()
        } else {
            action.xpGain
        }
        val extraHappiness = if (currentSeason == HollowSeason.FROSTBITE_WINTER) 2L else 0L
        val traitCoins = CreatureTraits.careCoins(coinReward, pets, pet.speciesId)
        val traitRp = CreatureTraits.boostedResearch(rpReward, pet.speciesId)
        val traitXp = CreatureTraits.boostedXp(xpGain, pet.speciesId)
        val traitHappiness = CreatureTraits.boostedHappiness(action.happinessDelta, pet.speciesId)
        val nextXpRaw = pet.xp + traitXp
        val nextLevel = (pet.level + nextXpRaw / 100L).coerceAtMost(100L)
        pets = pets.map { existing ->
            if (existing.id != pet.id) {
                existing
            } else {
                existing.copy(
                    hunger = (existing.hunger + action.hungerDelta).coerceIn(0L, 100L),
                    hygiene = (existing.hygiene + action.hygieneDelta).coerceIn(0L, 100L),
                    happiness = (existing.happiness + traitHappiness + extraHappiness).coerceIn(0L, 100L),
                    xp = nextXpRaw % 100L,
                    level = nextLevel
                )
            }
        }
        profile = profile.copy(
            coins = profile.coins + traitCoins,
            researchPoints = profile.researchPoints + traitRp
        )
        toast("${pet.name} loved ${action.label}! +$traitCoins Coins, +$traitRp RP")
    }

    fun applyStyle(
        pet: PetRecord,
        name: String,
        tintHex: String?,
        finish: FinishStyle,
        eye: EyeStyle,
        anim: AnimationStyle,
        loreNote: String
    ) {
        pets = pets.map { existing ->
            if (existing.id != pet.id) {
                existing
            } else {
                existing.copy(
                    name = name.trim().take(32).ifBlank { existing.name },
                    customTintHex = tintHex,
                    finishStyle = finish.name,
                    eyeStyle = eye.name,
                    animationStyle = anim.name,
                    customLoreNote = loreNote
                )
            }
        }
        toast("Updated ${name.ifBlank { pet.name }}!")
    }

    fun toggleAbility(pet: PetRecord, ability: PetAbility) {
        val current = pet.abilities.toMutableList()
        if (ability.name in current) {
            if (current.size <= 1) {
                toast("A pet needs at least 1 active ability!")
                return
            }
            current.remove(ability.name)
            pets = pets.map { if (it.id == pet.id) it.copy(abilities = current) else it }
            toast("Removed ${ability.label} from ${pet.name}")
        } else {
            if (current.size >= 6) {
                toast("Max 6 abilities equipped! Tap one to swap.")
                return
            }
            val trainCost = 40L
            if (profile.coins < trainCost) {
                toast("Need $trainCost Coins to train ${ability.label}!")
                return
            }
            current.add(ability.name)
            val nextXpRaw = pet.xp + 20L
            pets = pets.map {
                if (it.id != pet.id) {
                    it
                } else {
                    it.copy(
                        abilities = current,
                        xp = nextXpRaw % 100L,
                        level = (pet.level + nextXpRaw / 100L).coerceAtMost(100L)
                    )
                }
            }
            profile = profile.copy(coins = profile.coins - trainCost)
            toast("${pet.name} learned ${ability.label}!")
        }
    }

    fun equipItem(pet: PetRecord, itemId: String) {
        val item = GameCatalog.getWardrobeItem(itemId) ?: return
        val owned = itemId in profile.unlockedOutfits || item.coinCost == 0L
        if (!owned && profile.coins < item.coinCost) {
            toast("Need ${item.coinCost} Coins for ${item.name}!")
            return
        }
        if (!owned) {
            profile = profile.copy(
                coins = profile.coins - item.coinCost,
                unlockedOutfits = (profile.unlockedOutfits + itemId).distinct()
            )
        }
        pets = pets.map { existing ->
            if (existing.id != pet.id) {
                existing
            } else {
                existing.copy(
                    equippedHatId = if (item.slot == WardrobeSlot.HAT) itemId else existing.equippedHatId,
                    equippedOutfitId = if (item.slot == WardrobeSlot.OUTFIT) itemId else existing.equippedOutfitId,
                    equippedAccessoryId = if (item.slot == WardrobeSlot.ACCESSORY) itemId else existing.equippedAccessoryId
                )
            }
        }
        toast("Equipped ${item.name} on ${pet.name}!")
    }

    fun clearSlot(pet: PetRecord, slot: WardrobeSlot) {
        pets = pets.map { existing ->
            if (existing.id != pet.id) {
                existing
            } else {
                when (slot) {
                    WardrobeSlot.HAT -> existing.copy(equippedHatId = "")
                    WardrobeSlot.OUTFIT -> existing.copy(equippedOutfitId = "")
                    WardrobeSlot.ACCESSORY -> existing.copy(equippedAccessoryId = "")
                }
            }
        }
    }

    fun claimQuest(quest: HollowQuest) {
        if (quest.id in claimedQuests) {
            toast("${quest.title} reward already claimed!")
            return
        }
        claimedQuests = claimedQuests + quest.id
        val nextSpecies = quest.rewardEggSpeciesId?.let { speciesId ->
            if (speciesId in profile.unlockedSpecies) {
                profile.unlockedSpecies
            } else {
                (profile.unlockedSpecies + speciesId).distinct()
            }
        } ?: profile.unlockedSpecies
        profile = profile.copy(
            coins = profile.coins + quest.rewardCoins,
            researchPoints = profile.researchPoints + quest.rewardRp,
            unlockedSpecies = nextSpecies
        )
        quest.rewardEggSpeciesId?.let { eggs = eggs + localEgg(it, EggType.RESEARCH) }
        toast("${quest.title} complete! +${quest.rewardCoins} Coins & +${quest.rewardRp} RP!")
    }

    // ---------------- Rollo Rush (no shop) ----------------

    if (!shopOpen) {
        Box(modifier = modifier.fillMaxSize()) {
            RolloRushScreen(
                profile = profile,
                pets = pets,
                activePet = activePet,
                puffleState = puffleState,
                currentLevel = currentLevel,
                clearedLevels = clearedLevels,
                activeJuices = activeJuices,
                onSelectLevel = { levelNumber ->
                    val lvl = GameCatalog.getLevel(levelNumber)
                    currentLevelNumber = lvl.levelNumber
                    currentBiome = HollowBiome.entries.firstOrNull { it.name == lvl.biomeId } ?: currentBiome
                },
                onTogglePowerJuice = { juice ->
                    activeJuices = if (juice in activeJuices) activeJuices - juice else activeJuices + juice
                },
                onActivatePowerJuice = { juice -> activeJuices = activeJuices + juice },
                onLevelCleared = { level: SanctuaryLevel ->
                    clearedLevels = clearedLevels + level.levelNumber
                    val homeBonus = CreatureTraits.biomeRewardMultiplier(activePet.speciesId, level.biomeId)
                    profile = profile.copy(
                        coins = profile.coins + (level.rewardCoins * homeBonus).toLong(),
                        researchPoints = profile.researchPoints + (level.rewardRp * homeBonus).toLong()
                    )
                },
                onSelectPet = { activePetId = it },
                onCareAction = { pet, action -> careFor(pet, action) },
                onCrackMysteryCapsule = {
                    if (profile.coins >= 100L) {
                        val locked = GameCatalog.speciesList.filter { it.id !in profile.unlockedSpecies }
                        val reward = (locked.ifEmpty { GameCatalog.speciesList }).random()
                        val newPet = localPet(reward.id, reward.name)
                        pets = pets + newPet
                        activePetId = newPet.id
                        profile = profile.copy(
                            coins = profile.coins - 100L,
                            researchPoints = profile.researchPoints + 10L,
                            unlockedSpecies = (profile.unlockedSpecies + reward.id).distinct()
                        )
                        toast("Capsule Cracked! Unlocked & Adopted ${reward.name}!")
                    } else {
                        toast("Roll more to earn 100 Coins for a Mystery Pet Capsule!")
                    }
                },
                onRunCompleted = { pet, runScore, coinsCollected, hungerGain, hygieneGain, happinessGain, capsuleSpeciesIds ->
                    val earnedCoins = coinsCollected
                    val earnedRp = (runScore / 65L).coerceIn(5L, 90L)
                    profile = profile.copy(
                        coins = profile.coins + earnedCoins,
                        researchPoints = profile.researchPoints + earnedRp,
                        bestRolloScore = maxOf(profile.bestRolloScore, runScore),
                        totalRuns = profile.totalRuns + 1L
                    )
                    val xpGain = 28L + (runScore / 150L).coerceAtMost(45L)
                    pets = pets.map { existing ->
                        if (existing.id != pet.id) {
                            existing
                        } else {
                            val raw = existing.xp + xpGain
                            existing.copy(
                                // Offline has no time-based pet-decay model (online subtracts decay
                                // here); see the parity audit. Clamp the base stat first to match
                                // online's intermediate clamp, then apply the run deltas.
                                hunger = ((existing.hunger).coerceIn(0L, 100L) - 8L + hungerGain).coerceIn(10L, 100L),
                                hygiene = ((existing.hygiene).coerceIn(0L, 100L) - 6L + hygieneGain).coerceIn(10L, 100L),
                                happiness = ((existing.happiness).coerceIn(0L, 100L) + 12L + happinessGain).coerceIn(0L, 100L),
                                xp = raw % 100L,
                                level = (existing.level + raw / 100L).coerceAtMost(100L)
                            )
                        }
                    }
                    val unlocked = capsuleSpeciesIds.distinct()
                    if (unlocked.isNotEmpty()) {
                        profile = profile.copy(
                            unlockedSpecies = (profile.unlockedSpecies + unlocked).distinct()
                        )
                        unlocked.forEach { speciesId ->
                            if (pets.none { it.speciesId == speciesId }) {
                                pets = pets + localPet(speciesId, GameCatalog.getSpecies(speciesId).name)
                            }
                        }
                        val names = unlocked.joinToString(", ") { GameCatalog.getSpecies(it).name }
                        toast("Rollo Rush Complete! +$earnedCoins Coins, +$earnedRp RP & UNLOCKED: $names!")
                    } else {
                        toast("Rollo Rush Complete! +$earnedCoins Coins & +$earnedRp RP!")
                    }
                },
                onEnterSanctuary = {
                    shopTab = PuffleTab.SANCTUARY
                    shopOpen = true
                },
                onOpenShop = {
                    shopTab = PuffleTab.SANCTUARY
                    shopOpen = true
                }
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
        return
    }

    // ---------------- Offline Puffle Shop ----------------

    BackHandler {
        shopOpen = false
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = { shopOpen = false },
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
                        Surface(
                            color = GoldCoin.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${profile.coins}c",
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
                                    text = "${profile.researchPoints} RP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MintGlow
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                PuffleTab.entries.filter { it != PuffleTab.ROLLO_RUSH }.forEach { tab ->
                    val selected = shopTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { shopTab = tab },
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
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Crossfade(
                targetState = shopTab,
                animationSpec = tween(durationMillis = 260),
                label = "offline_shop_tab"
            ) { tab ->
                when (tab) {
                PuffleTab.PLINKO -> Text("Plinko is available when signed in.")
                PuffleTab.SANCTUARY -> SanctuaryScreen(
                    profile = profile,
                    pets = pets,
                    activePet = activePet,
                    puffleState = puffleState,
                    currentLevel = currentLevel,
                    clearedLevels = clearedLevels,
                    activeJuices = activeJuices,
                    currentBiome = currentBiome,
                    currentSeason = currentSeason,
                    currentWeather = currentWeather,
                    onSelectLevel = { levelNumber ->
                        val lvl = GameCatalog.getLevel(levelNumber)
                        currentLevelNumber = lvl.levelNumber
                        currentBiome = HollowBiome.entries.firstOrNull { it.name == lvl.biomeId } ?: currentBiome
                    },
                    onTogglePowerJuice = { juice ->
                        activeJuices = if (juice in activeJuices) activeJuices - juice else activeJuices + juice
                    },
                    onEndLevelBounce = { level ->
                        clearedLevels = clearedLevels + level.levelNumber
                        val homeBonus = CreatureTraits.biomeRewardMultiplier(activePet.speciesId, level.biomeId)
                        val coins = (level.rewardCoins * homeBonus).toLong()
                        val rp = (level.rewardRp * homeBonus).toLong()
                        profile = profile.copy(
                            coins = profile.coins + coins,
                            researchPoints = profile.researchPoints + rp
                        )
                        toast("${level.title} cleared! +$coins Coins & +$rp RP")
                    },
                    onBiomeChange = { currentBiome = it },
                    onSeasonChange = { currentSeason = it },
                    onWeatherChange = { currentWeather = it },
                    onSelectPet = { activePetId = it },
                    onCareAction = { pet, action -> careFor(pet, action) },
                    onTogglePeriodicUpdates = { periodicActive = !periodicActive },
                    onToggleAbility = { pet, ability -> toggleAbility(pet, ability) },
                    onToggleFavorite = { pet ->
                        pets = pets.map { if (it.id == pet.id) it.copy(favoriteFlag = !it.favoriteFlag) else it }
                    },
                    onCreateCustomPet = { name, speciesId, colorHex, finish, eye, anim ->
                        val cost = 100L
                        if (profile.coins < cost) {
                            toast("Need $cost Coins to create a custom Puffle!")
                        } else {
                            val created = localPet(speciesId, name.trim().take(32).ifBlank { GameCatalog.getSpecies(speciesId).name })
                                .copy(
                                    primaryColorHex = colorHex,
                                    finishStyle = finish.name,
                                    eyeStyle = eye.name,
                                    animationStyle = anim.name
                                )
                            pets = pets + created
                            activePetId = created.id
                            profile = profile.copy(
                                coins = profile.coins - cost,
                                unlockedSpecies = (profile.unlockedSpecies + speciesId).distinct()
                            )
                            toast("Created ${created.name}!")
                        }
                    },
                    onCompleteQuest = { quest -> claimQuest(quest) },
                    onPlayRolloRush = { shopOpen = false },
                    onSwitchMode = { tab ->
                        if (tab == PuffleTab.ROLLO_RUSH) shopOpen = false else shopTab = tab
                    }
                )

                PuffleTab.BREEDING -> BreedingHatcheryScreen(
                    profile = profile,
                    pets = pets,
                    eggs = eggs,
                    onTapEgg = { egg ->
                        if (!egg.hatchReadyFlag && egg.tapsRemaining > 0L) {
                            eggs = eggs.map {
                                if (it.id == egg.id) it.copy(tapsRemaining = (it.tapsRemaining - 1L).coerceAtLeast(0L)) else it
                            }
                        }
                    },
                    onHatchEgg = { egg, customName ->
                        val hatched = GeneticsEngine.hatchEggToPet(egg, customName).copy(id = nextPetId())
                        pets = pets + hatched
                        eggs = eggs.filterNot { it.id == egg.id }
                        activePetId = hatched.id
                        profile = profile.copy(
                            unlockedSpecies = (profile.unlockedSpecies + hatched.speciesId).distinct()
                        )
                        toast("${hatched.name} hatched into your Sanctuary!")
                    },
                    onBreedParents = { parents ->
                        if (parents.size !in 2..3) {
                            toast("Select 2 parents (Hybrid) or 3 parents (Tri-Brid)!")
                        } else {
                            val breedCost = if (parents.size >= 3) 90L else 50L
                            if (profile.coins < breedCost) {
                                toast("Breeding requires $breedCost Coins!")
                            } else {
                                val egg = GeneticsEngine.breedOffspringEgg(offlineUserId, parents)
                                    .copy(id = nextEggId())
                                eggs = eggs + egg
                                profile = profile.copy(coins = profile.coins - breedCost)
                                val rare = egg.rareMutationEnum?.let { " RARE MUTATION: ${it.label}!" } ?: ""
                                toast("Created ${egg.eggName}!$rare")
                            }
                        }
                    },
                    onBuySpeciesEgg = { speciesId ->
                        val spec = GameCatalog.getSpecies(speciesId)
                        if (profile.coins < spec.eggCostCoins) {
                            toast("Need ${spec.eggCostCoins} Coins for a ${spec.name} Egg!")
                        } else {
                            eggs = eggs + localEgg(speciesId, EggType.WILD)
                            profile = profile.copy(
                                coins = profile.coins - spec.eggCostCoins,
                                unlockedSpecies = (profile.unlockedSpecies + speciesId).distinct()
                            )
                            toast("${spec.name} Egg placed in Incubator!")
                        }
                    }
                )

                PuffleTab.STUDIO -> WardrobeResearchScreen(
                    profile = profile,
                    activePet = activePet,
                    onBuyAndEquipItem = { pet, itemId -> equipItem(pet, itemId) },
                    onClearSlot = { pet, slot -> clearSlot(pet, slot) },
                    onCustomizeAppearance = { pet, name, tintHex, finish, eye, anim, loreNote ->
                        applyStyle(pet, name, tintHex, finish, eye, anim, loreNote)
                    },
                    onUnlockSpecies = { speciesId ->
                        val spec = GameCatalog.getSpecies(speciesId)
                        when {
                            speciesId in profile.unlockedSpecies -> Unit
                            profile.researchPoints < spec.researchCostRp ->
                                toast("Need ${spec.researchCostRp} Research Points! Care for pets or play Rollo Rush.")
                            else -> {
                                profile = profile.copy(
                                    researchPoints = profile.researchPoints - spec.researchCostRp,
                                    unlockedSpecies = (profile.unlockedSpecies + speciesId).distinct()
                                )
                                eggs = eggs + localEgg(speciesId, EggType.RESEARCH)
                                toast("Researched ${spec.name}! Free Research Egg added to Hatchery!")
                            }
                        }
                    }
                )

                PuffleTab.ROLLO_RUSH -> shopOpen = false
                }
            }
        }
    }
}
