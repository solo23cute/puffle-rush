package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.CreatureTraits
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.WardrobeSlot
import com.example.data.model.AnimationStyle
import com.example.data.model.EggRecord
import com.example.data.model.EggType
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.ui.model.PuffleState
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.local.OfflineSave
import com.example.data.local.OfflineSaveStore
import com.example.data.local.RolloProgress
import com.example.data.repository.PuffleRepository
import com.example.domain.GeneticsEngine
import com.example.ui.components.HollowSeason
import com.example.ui.components.careCoinReward
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class CareAction(
    val label: String,
    val hungerDelta: Long,
    val hygieneDelta: Long,
    val happinessDelta: Long,
    val xpGain: Long,
    val coinReward: Long,
    val rpReward: Long
) {
    FEED("Feed Berry", +26L, -2L, +8L, 14L, 18L, 6L),
    CLEAN("Bubble Bath", 0L, +32L, +10L, 14L, 18L, 6L),
    PLAY("Play & Dance", -8L, -6L, +30L, 18L, 24L, 8L)
}

data class SanctuarySnapshot(
    val profile: UserProfile,
    val pets: List<PetRecord>,
    val eggs: List<EggRecord>
)

private val RETRYABLE_FIRESTORE_CODES = setOf(
    FirebaseFirestoreException.Code.UNAVAILABLE,
    FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
    FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED,
    FirebaseFirestoreException.Code.ABORTED,
    FirebaseFirestoreException.Code.INTERNAL
)

private fun Throwable.userMessage(fallback: String): String {
    val firestoreError = generateSequence(this) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    return when (firestoreError?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Cloud save blocked: Firestore rules denied this change."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Cloud is unreachable right now. Check your connection and try again."
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
            "Cloud took too long to respond. Please try again."
        else -> localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
    }
}

class PuffleViewModel(
    private val repository: PuffleRepository,
    private val currentUserId: String,
    initialDisplayName: String,
    private val rolloProgress: RolloProgress? = null,
    private val offlineSavePrefs: android.content.SharedPreferences? = null
) : ViewModel() {

    private val _selectedPetId = MutableStateFlow<String?>(null)
    val selectedPetId: StateFlow<String?> = _selectedPetId.asStateFlow()

    private val _isPeriodicUpdatesActive = MutableStateFlow(true)
    private val _tickCount = MutableStateFlow(0L)
    private val _petDecayMap = MutableStateFlow<Map<String, Triple<Long, Long, Long>>>(emptyMap())

    /** Set when first-time profile/starter seeding fails, so the UI can leave the loading spinner. */
    private val _startupError = MutableStateFlow<String?>(null)

    private val _feedbackEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val feedbackEvents = _feedbackEvents.asSharedFlow()

    private val _capsuleUnlockEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val capsuleUnlockEvents = _capsuleUnlockEvents.asSharedFlow()

    private val profileFlow = repository.observeUserProfile(currentUserId)
    private val petsFlow = repository.observePets(currentUserId)
    private val eggsFlow = repository.observeEggs(currentUserId)

    val sanctuaryState: StateFlow<UiState<SanctuarySnapshot>> = combine(
        profileFlow,
        petsFlow,
        eggsFlow,
        _startupError
    ) { profile, pets, eggs, startupError ->
        if (profile == null && startupError != null) {
            UiState.Error(startupError)
        } else if (profile == null) {
            UiState.Loading
        } else {
            val sortedPets = pets.sortedWith(
                compareByDescending<PetRecord> { it.favoriteFlag }
                    .thenByDescending { it.level }
                    .thenBy { it.name }
            )
            val sortedEggs = eggs.sortedBy { it.tapsRemaining }
            UiState.Success(SanctuarySnapshot(profile, sortedPets, sortedEggs))
        }
    }.retryWhen { cause, attempt ->
        // Only transient cloud failures retry; denials and logic errors surface immediately.
        val retryable = generateSequence(cause) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .any { it.code in RETRYABLE_FIRESTORE_CODES }
        if (!retryable) {
            false
        } else {
            delay((attempt + 1).coerceAtMost(5L) * 1_000L)
            true
        }
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing sanctuary", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to sync sanctuary data"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    val puffleState: StateFlow<PuffleState> = combine(
        sanctuaryState,
        _selectedPetId,
        _petDecayMap,
        _isPeriodicUpdatesActive,
        _tickCount
    ) { uiState, selectedId, decayMap, periodicActive, ticks ->
        val pets = (uiState as? UiState.Success)?.data?.pets.orEmpty()
        val activePet = pets.firstOrNull { it.id == selectedId } ?: pets.firstOrNull()
        if (activePet == null) {
            PuffleState(
                isPeriodicUpdatesActive = periodicActive,
                tickCount = ticks
            )
        } else {
            val (hDecay, hyDecay, haDecay) = decayMap[activePet.id] ?: Triple(0L, 0L, 0L)
            PuffleState.fromPet(
                pet = activePet,
                hungerDecay = hDecay,
                hygieneDecay = hyDecay,
                happinessDecay = haDecay,
                isPeriodicActive = periodicActive,
                tickCount = ticks
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PuffleState()
    )

    init {
        viewModelScope.launch {
            repository.ensureStarterSanctuary(currentUserId, initialDisplayName)
                .onFailure { err ->
                    _startupError.value = err.userMessage("Failed to initialize your sanctuary")
                    _feedbackEvents.tryEmit(err.userMessage("Failed to initialize your sanctuary"))
                }
        }
        // Offline -> online sync of Rollo Rush data on sign-in.
        viewModelScope.launch {
            try {
                val profile = profileFlow.filterNotNull().first()
                val offlineSave = offlineSavePrefs?.let { OfflineSaveStore.load(it) }
                if (offlineSave != null) {
                    // Merge coins, RP, unlocks, pets and eggs from the offline save.
                    // Only migrate currency earned above the offline seeded baseline,
                    // so the one-time seed is never granted twice on sign-in.
                    val offlineEarnedCoins = (offlineSave.profile.coins - OfflineSaveStore.SEED_COINS).coerceAtLeast(0L)
                    val offlineEarnedRp = (offlineSave.profile.researchPoints - OfflineSaveStore.SEED_RESEARCH_POINTS).coerceAtLeast(0L)
                    val mergedCoins = profile.coins + offlineEarnedCoins
                    val mergedRp = profile.researchPoints + offlineEarnedRp
                    val mergedSpecies = (profile.unlockedSpecies + offlineSave.profile.unlockedSpecies).distinct()
                    val mergedOutfits = (profile.unlockedOutfits + offlineSave.profile.unlockedOutfits).distinct()
                    val mergedMutations = (profile.discoveredMutations + offlineSave.profile.discoveredMutations).distinct()
                    val mergedBest = maxOf(
                        profile.bestRolloScore,
                        offlineSave.profile.bestRolloScore,
                        rolloProgress?.bestScore ?: 0L
                    )
                    val mergedRuns = maxOf(
                        profile.totalRuns,
                        offlineSave.profile.totalRuns,
                        rolloProgress?.totalRuns?.toLong() ?: 0L
                    )
                    repository.updateUnlocks(
                        currentUserId,
                        mergedCoins,
                        mergedRp,
                        mergedSpecies,
                        mergedOutfits,
                        mergedMutations
                    )
                    if (mergedBest != profile.bestRolloScore || mergedRuns != profile.totalRuns) {
                        repository.syncRolloCareer(currentUserId, mergedBest, mergedRuns)
                    }
                    // Avoid duplicating pets/eggs that already exist online (e.g. replayed saves).
                    val onlinePets = petsFlow.first()
                    val onlineEggs = eggsFlow.first()
                    offlineSave.pets.forEach { offlinePet ->
                        val alreadyExists = onlinePets.any { it.speciesId == offlinePet.speciesId && it.name == offlinePet.name }
                        if (!alreadyExists) repository.createDirectPet(currentUserId, offlinePet)
                    }
                    val mergedProfile = profile.copy(
                        coins = mergedCoins,
                        researchPoints = mergedRp,
                        unlockedSpecies = mergedSpecies,
                        unlockedOutfits = mergedOutfits,
                        discoveredMutations = mergedMutations,
                        bestRolloScore = mergedBest,
                        totalRuns = mergedRuns
                    )
                    offlineSave.eggs.forEach { offlineEgg ->
                        val alreadyExists = onlineEggs.any { it.previewSpeciesId == offlineEgg.previewSpeciesId && it.eggName == offlineEgg.eggName }
                        if (!alreadyExists) repository.createEgg(currentUserId, offlineEgg, mergedCoins, mergedProfile)
                    }
                    OfflineSaveStore.clear(offlineSavePrefs)
                } else if (rolloProgress != null) {
                    // No offline save: still sync career bests from RolloProgress.
                    val (mergedBest, mergedRuns) = RolloProgress.mergeCareerBests(
                        profile.bestRolloScore,
                        profile.totalRuns,
                        rolloProgress.bestScore,
                        rolloProgress.totalRuns.toLong()
                    )
                    if (RolloProgress.needsCareerSync(
                            profile.bestRolloScore,
                            profile.totalRuns,
                            rolloProgress.bestScore,
                            rolloProgress.totalRuns.toLong()
                        )
                    ) {
                        repository.syncRolloCareer(currentUserId, mergedBest, mergedRuns)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Offline-to-online sync failed", e)
            }
        }
        startPeriodicStatUpdates()
    }

    private fun startPeriodicStatUpdates() {
        viewModelScope.launch {
            while (isActive) {
                delay(7_000L)
                if (!_isPeriodicUpdatesActive.value) continue
                val snapshot = (sanctuaryState.value as? UiState.Success)?.data ?: continue
                val activePet = resolveActivePet(snapshot.pets) ?: continue
                _tickCount.update { it + 1L }
                _petDecayMap.update { current ->
                    val (hD, hyD, haD) = current[activePet.id] ?: Triple(0L, 0L, 0L)
                    current + (
                        activePet.id to Triple(
                            (hD + CreatureTraits.hungerDecayStep(2L, activePet.speciesId)).coerceAtMost(activePet.hunger),
                            (hyD + CreatureTraits.hygieneDecayStep(1L, activePet.speciesId)).coerceAtMost(activePet.hygiene),
                            (haD + 2L).coerceAtMost(activePet.happiness)
                        )
                    )
                }
            }
        }
    }

    fun togglePeriodicUpdates() {
        _isPeriodicUpdatesActive.update { !it }
    }

    fun selectPet(petId: String) {
        _selectedPetId.value = petId
    }

    fun resolveActivePet(pets: List<PetRecord>): PetRecord? {
        if (pets.isEmpty()) return null
        val chosen = _selectedPetId.value
        return pets.firstOrNull { it.id == chosen } ?: pets.first()
    }

    fun performCare(
        profile: UserProfile,
        pet: PetRecord,
        action: CareAction,
        season: HollowSeason = HollowSeason.SPRING_FROSTING
    ) {
        viewModelScope.launch {
            val coinReward = season.careCoinReward(action.coinReward)
            val rpReward = when (season) {
                HollowSeason.CARAMEL_AUTUMN -> (action.rpReward * 1.25f).toLong().coerceAtLeast(action.rpReward + 2L)
                HollowSeason.FROSTBITE_WINTER -> action.rpReward + 2L
                else -> action.rpReward
            }
            val xpGain = when (season) {
                HollowSeason.SPRING_FROSTING -> (action.xpGain * 1.35f).toLong()
                else -> action.xpGain
            }
            // Family traits and coat mastery layer on top of the season bonus.
            val allPets = (sanctuaryState.value as? UiState.Success)?.data?.pets.orEmpty()
            val traitCoins = CreatureTraits.careCoins(coinReward, allPets, pet.speciesId)
            val traitRp = CreatureTraits.boostedResearch(rpReward, pet.speciesId)
            val traitXp = CreatureTraits.boostedXp(xpGain, pet.speciesId)
            val traitHappiness = CreatureTraits.boostedHappiness(action.happinessDelta, pet.speciesId)
            val (hDecay, hyDecay, haDecay) = _petDecayMap.value[pet.id] ?: Triple(0L, 0L, 0L)
            val currentHunger = (pet.hunger - hDecay).coerceIn(0L, 100L)
            val currentHygiene = (pet.hygiene - hyDecay).coerceIn(0L, 100L)
            val currentHappiness = (pet.happiness - haDecay).coerceIn(0L, 100L)

            val nextHunger = (currentHunger + action.hungerDelta).coerceIn(0L, 100L)
            val nextHygiene = (currentHygiene + action.hygieneDelta).coerceIn(0L, 100L)
            val nextHappiness = (currentHappiness + traitHappiness + if (season == HollowSeason.FROSTBITE_WINTER) 2L else 0L).coerceIn(0L, 100L)
            val nextXpRaw = pet.xp + traitXp
            val levelUps = nextXpRaw / 100L
            val nextLevel = (pet.level + levelUps).coerceAtMost(100L)
            val nextXp = nextXpRaw % 100L

            _petDecayMap.update { it - pet.id }

            val res = repository.applyCareAndReward(
                userId = currentUserId,
                petId = pet.id,
                hunger = nextHunger,
                hygiene = nextHygiene,
                happiness = nextHappiness,
                xp = nextXp,
                level = nextLevel,
                newCoins = profile.coins + traitCoins,
                newResearchPoints = profile.researchPoints + traitRp,
                bestRolloScore = profile.bestRolloScore,
                totalRuns = profile.totalRuns
            )
            res.onSuccess {
                _feedbackEvents.tryEmit("${pet.name} loved ${action.label}! +$traitCoins 🌸, +$traitRp RP")
            }.onFailure { err ->
                _feedbackEvents.tryEmit(err.userMessage("Could not save care update"))
            }
        }
    }

    fun createCustomPet(
        profile: UserProfile,
        name: String,
        speciesId: String,
        colorHex: String,
        finish: FinishStyle,
        eyeStyle: EyeStyle,
        animationStyle: AnimationStyle
    ) {
        val spec = GameCatalog.getSpecies(speciesId)
        val cost = 100L
        if (profile.coins < cost) {
            _feedbackEvents.tryEmit("Need $cost 🌸 to create a custom Puffle!")
            return
        }
        viewModelScope.launch {
            val newPet = GeneticsEngine.createStarterPet(
                userId = currentUserId,
                speciesId = spec.id,
                customName = name.trim().take(32).ifBlank { spec.name }
            ).copy(
                primaryColorHex = colorHex,
                finishStyle = finish.name,
                eyeStyle = eyeStyle.name,
                animationStyle = animationStyle.name
            )
            val createResult = repository.createDirectPet(currentUserId, newPet)
            if (createResult.isFailure) {
                _feedbackEvents.tryEmit(
                    createResult.exceptionOrNull()?.userMessage("Failed to create pet") ?: "Failed to create pet"
                )
                return@launch
            }
            repository.updateUnlocks(
                userId = currentUserId,
                coins = profile.coins - cost,
                researchPoints = profile.researchPoints,
                unlockedSpecies = profile.unlockedSpecies,
                unlockedOutfits = profile.unlockedOutfits,
                discoveredMutations = profile.discoveredMutations
            ).onSuccess {
                _feedbackEvents.tryEmit("Created ${newPet.name}!")
            }.onFailure { err ->
                _feedbackEvents.tryEmit(
                    err.userMessage("Created ${newPet.name}, but the $cost Coin charge could not be saved")
                )
            }
        }
    }

    fun updatePetStyle(
        pet: PetRecord,
        name: String = pet.name,
        primaryColorHex: String = pet.primaryColorHex,
        secondaryColorHex: String = pet.secondaryColorHex,
        customTintHex: String? = pet.customTintHex,
        finishStyle: FinishStyle = pet.finishEnum,
        animationStyle: AnimationStyle = pet.animationEnum,
        eyeStyle: EyeStyle = pet.eyeEnum,
        equippedHatId: String = pet.equippedHatId,
        equippedOutfitId: String = pet.equippedOutfitId,
        equippedAccessoryId: String = pet.equippedAccessoryId,
        customLoreNote: String = pet.customLoreNote,
        favoriteFlag: Boolean = pet.favoriteFlag
    ) {
        viewModelScope.launch {
            repository.customizePet(
                userId = currentUserId,
                petId = pet.id,
                name = name,
                primaryColorHex = primaryColorHex,
                secondaryColorHex = secondaryColorHex,
                customTintHex = customTintHex,
                finishStyle = finishStyle.name,
                animationStyle = animationStyle.name,
                eyeStyle = eyeStyle.name,
                equippedHatId = equippedHatId,
                equippedOutfitId = equippedOutfitId,
                equippedAccessoryId = equippedAccessoryId,
                customLoreNote = customLoreNote,
                favoriteFlag = favoriteFlag
            ).onSuccess {
                _feedbackEvents.tryEmit("Updated ${name.ifBlank { pet.name }}!")
            }.onFailure { err ->
                _feedbackEvents.tryEmit(err.userMessage("Failed to update customization"))
            }
        }
    }

    fun buyAndEquipWardrobeItem(profile: UserProfile, pet: PetRecord, itemId: String) {
        val item = GameCatalog.getWardrobeItem(itemId) ?: return
        val owned = itemId in profile.unlockedOutfits || item.coinCost == 0L
        if (!owned && profile.coins < item.coinCost) {
            _feedbackEvents.tryEmit("Need ${item.coinCost} 🌸 for ${item.name}!")
            return
        }
        viewModelScope.launch {
            if (!owned) {
                val unlockRes = repository.updateUnlocks(
                    userId = currentUserId,
                    coins = profile.coins - item.coinCost,
                    researchPoints = profile.researchPoints,
                    unlockedSpecies = profile.unlockedSpecies,
                    unlockedOutfits = (profile.unlockedOutfits + itemId).distinct(),
                    discoveredMutations = profile.discoveredMutations
                )
                if (unlockRes.isFailure) {
                    _feedbackEvents.tryEmit("Purchase failed")
                    return@launch
                }
            }
            val nextHat = if (item.slot == WardrobeSlot.HAT) itemId else pet.equippedHatId
            val nextOutfit = if (item.slot == WardrobeSlot.OUTFIT) itemId else pet.equippedOutfitId
            val nextAcc = if (item.slot == WardrobeSlot.ACCESSORY) itemId else pet.equippedAccessoryId
            repository.customizePet(
                userId = currentUserId,
                petId = pet.id,
                name = pet.name,
                primaryColorHex = pet.primaryColorHex,
                secondaryColorHex = pet.secondaryColorHex,
                customTintHex = pet.customTintHex,
                finishStyle = pet.finishStyle,
                animationStyle = pet.animationStyle,
                eyeStyle = pet.eyeStyle,
                equippedHatId = nextHat,
                equippedOutfitId = nextOutfit,
                equippedAccessoryId = nextAcc,
                customLoreNote = pet.customLoreNote,
                favoriteFlag = pet.favoriteFlag
            ).onSuccess {
                _feedbackEvents.tryEmit("Equipped ${item.name} on ${pet.name}!")
            }
        }
    }

    fun toggleAbilityOnPet(profile: UserProfile, pet: PetRecord, ability: PetAbility) {
        val current = pet.abilities.toMutableList()
        if (ability.name in current) {
            if (current.size <= 1) {
                _feedbackEvents.tryEmit("A pet needs at least 1 active ability!")
                return
            }
            current.remove(ability.name)
            viewModelScope.launch {
                repository.updatePetAbilities(
                    userId = currentUserId,
                    petId = pet.id,
                    abilities = current,
                    xp = pet.xp,
                    level = pet.level,
                    newCoins = profile.coins,
                    profile = profile
                ).onSuccess {
                    _feedbackEvents.tryEmit("Removed ${ability.label} from ${pet.name}")
                }
            }
        } else {
            if (current.size >= 6) {
                _feedbackEvents.tryEmit("Max 6 abilities equipped! Tap one to swap.")
                return
            }
            val trainCost = 40L
            if (profile.coins < trainCost) {
                _feedbackEvents.tryEmit("Need $trainCost 🌸 to train ${ability.label}!")
                return
            }
            current.add(ability.name)
            viewModelScope.launch {
                repository.updatePetAbilities(
                    userId = currentUserId,
                    petId = pet.id,
                    abilities = current,
                    xp = (pet.xp + 20L) % 100L,
                    level = (pet.level + (pet.xp + 20L) / 100L).coerceAtMost(100L),
                    newCoins = profile.coins - trainCost,
                    profile = profile
                ).onSuccess {
                    _feedbackEvents.tryEmit("${pet.name} learned ${ability.label}!")
                }
            }
        }
    }

    fun unlockSpeciesResearch(profile: UserProfile, speciesId: String) {
        val spec = GameCatalog.getSpecies(speciesId)
        if (speciesId in profile.unlockedSpecies) return
        if (profile.researchPoints < spec.researchCostRp) {
            _feedbackEvents.tryEmit("Need ${spec.researchCostRp} Research Points! Care for pets or play Rollo Rush.")
            return
        }
        viewModelScope.launch {
            val nextSpecies = (profile.unlockedSpecies + speciesId).distinct()
            repository.updateUnlocks(
                userId = currentUserId,
                coins = profile.coins,
                researchPoints = profile.researchPoints - spec.researchCostRp,
                unlockedSpecies = nextSpecies,
                unlockedOutfits = profile.unlockedOutfits,
                discoveredMutations = profile.discoveredMutations
            ).onSuccess {
                // Also reward a research egg automatically!
                val egg = GeneticsEngine.createEggFromSpecies(currentUserId, speciesId, EggType.RESEARCH)
                repository.createEgg(currentUserId, egg, profile.coins, profile.copy(unlockedSpecies = nextSpecies))
                _feedbackEvents.tryEmit("Researched ${spec.name}! Free Research Egg added to Hatchery!")
            }.onFailure { err ->
                _feedbackEvents.tryEmit(err.userMessage("Research unlock failed"))
            }
        }
    }

    fun buyResearchPoints(profile: UserProfile, rpAmount: Long, cost: Long) {
        if (profile.coins < cost) {
            _feedbackEvents.tryEmit("Need $cost 🌸 for $rpAmount RP!")
            return
        }
        viewModelScope.launch {
            repository.updateUnlocks(
                currentUserId,
                profile.coins - cost,
                profile.researchPoints + rpAmount,
                profile.unlockedSpecies,
                profile.unlockedOutfits,
                profile.discoveredMutations
            ).onSuccess {
                _feedbackEvents.tryEmit("+$rpAmount RP purchased!")
            }.onFailure { err ->
                _feedbackEvents.tryEmit(err.userMessage("RP purchase failed"))
            }
        }
    }

    fun unlockCosmetic(profile: UserProfile, outfitId: String, cost: Long) {
        if (outfitId in profile.unlockedOutfits) {
            _feedbackEvents.tryEmit("Already owned!")
            return
        }
        if (profile.coins < cost) {
            _feedbackEvents.tryEmit("Need $cost 🌸 for this cosmetic!")
            return
        }
        viewModelScope.launch {
            repository.updateUnlocks(
                currentUserId,
                profile.coins - cost,
                profile.researchPoints,
                profile.unlockedSpecies,
                profile.unlockedOutfits + outfitId,
                profile.discoveredMutations
            ).onSuccess {
                _feedbackEvents.tryEmit("Cosmetic unlocked!")
            }.onFailure { err ->
                _feedbackEvents.tryEmit(err.userMessage("Cosmetic unlock failed"))
            }
        }
    }

    /** Grants a species egg without charging coins (used by Plinko rewards). */
    fun grantPlinkoEgg(profile: UserProfile, speciesId: String) {
        viewModelScope.launch {
            val egg = GeneticsEngine.createEggFromSpecies(currentUserId, speciesId, EggType.WILD)
            repository.createEgg(currentUserId, egg, profile.coins, profile)
                .onSuccess {
                    _feedbackEvents.tryEmit("${GameCatalog.getSpecies(speciesId).name} Egg placed in Incubator!")
                }
                .onFailure { err ->
                    _feedbackEvents.tryEmit(err.userMessage("Failed to grant egg"))
                }
        }
    }

    fun buySpeciesEgg(profile: UserProfile, speciesId: String) {
        val spec = GameCatalog.getSpecies(speciesId)
        if (profile.coins < spec.eggCostCoins) {
            _feedbackEvents.tryEmit("Need ${spec.eggCostCoins} 🌸 for a ${spec.name} Egg!")
            return
        }
        viewModelScope.launch {
            val egg = GeneticsEngine.createEggFromSpecies(currentUserId, speciesId, EggType.WILD)
            repository.createEgg(currentUserId, egg, profile.coins - spec.eggCostCoins, profile)
                .onSuccess {
                    _feedbackEvents.tryEmit("${spec.name} Egg placed in Incubator!")
                }
                .onFailure { err ->
                    _feedbackEvents.tryEmit(err.userMessage("Failed to purchase egg"))
                }
        }
    }

    fun breedParents(profile: UserProfile, parents: List<PetRecord>) {
        if (parents.size !in 2..3) {
            _feedbackEvents.tryEmit("Select 2 parents (Hybrid) or 3 parents (Tri-Brid)!")
            return
        }
        val breedCost = if (parents.size >= 3) 90L else 50L
        if (profile.coins < breedCost) {
            _feedbackEvents.tryEmit("Breeding requires $breedCost 🌸!")
            return
        }
        viewModelScope.launch {
            val egg = GeneticsEngine.breedOffspringEgg(currentUserId, parents)
            repository.createEgg(currentUserId, egg, profile.coins - breedCost, profile)
                .onSuccess {
                    val rareMsg = egg.rareMutationEnum?.let { " RARE MUTATION: ${it.label}!" } ?: ""
                    _feedbackEvents.tryEmit("Created ${egg.eggName}!$rareMsg")
                }
                .onFailure { err ->
                    _feedbackEvents.tryEmit(err.userMessage("Breeding failed"))
                }
        }
    }

    fun tapEgg(egg: EggRecord) {
        if (egg.hatchReadyFlag || egg.tapsRemaining <= 0L) return
        viewModelScope.launch {
            repository.tapEgg(currentUserId, egg.id, (egg.tapsRemaining - 1L).coerceAtLeast(0L))
        }
    }

    fun hatchEgg(egg: EggRecord, customPetName: String) {
        viewModelScope.launch {
            repository.hatchEgg(currentUserId, egg, customPetName)
                .onSuccess {
                    _feedbackEvents.tryEmit("${customPetName.ifBlank { egg.eggName }} hatched into your Sanctuary!")
                }
                .onFailure { err ->
                    _feedbackEvents.tryEmit(err.userMessage("Could not hatch egg"))
                }
        }
    }

    fun releasePet(pet: PetRecord) {
        viewModelScope.launch {
            repository.releasePet(currentUserId, pet.id)
                .onSuccess {
                    _feedbackEvents.tryEmit("${pet.name} returned to the wild aurora.")
                }
        }
    }

    fun recordRolloRushRewards(
        profile: UserProfile,
        pet: PetRecord,
        runScore: Long,
        coinsCollected: Long,
        careHungerGain: Long = 0L,
        careHygieneGain: Long = 0L,
        careHappinessGain: Long = 0L,
        capsuleSpeciesIds: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            val (hDecay, hyDecay, haDecay) = _petDecayMap.value[pet.id] ?: Triple(0L, 0L, 0L)
            val totalCoinsEarned = coinsCollected
            val rpEarned = (runScore / 65L).coerceIn(5L, 90L)
            val nextHunger = ((pet.hunger - hDecay).coerceIn(0L, 100L) - 8L + careHungerGain).coerceIn(10L, 100L)
            val nextHygiene = ((pet.hygiene - hyDecay).coerceIn(0L, 100L) - 6L + careHygieneGain).coerceIn(10L, 100L)
            val nextHappiness = ((pet.happiness - haDecay).coerceIn(0L, 100L) + 12L + careHappinessGain).coerceIn(0L, 100L)
            val nextXpRaw = pet.xp + 28L + (runScore / 150L).coerceAtMost(45L)
            val nextLevel = (pet.level + nextXpRaw / 100L).coerceAtMost(100L)
            val nextBest = maxOf(profile.bestRolloScore, runScore)
            _petDecayMap.update { it - pet.id }

            repository.applyCareAndReward(
                userId = currentUserId,
                petId = pet.id,
                hunger = nextHunger,
                hygiene = nextHygiene,
                happiness = nextHappiness,
                xp = nextXpRaw % 100L,
                level = nextLevel,
                newCoins = profile.coins + totalCoinsEarned,
                newResearchPoints = profile.researchPoints + rpEarned,
                bestRolloScore = nextBest,
                totalRuns = profile.totalRuns + 1L
            ).onSuccess {
                val distinctCapsules = capsuleSpeciesIds.distinct()
                if (distinctCapsules.isNotEmpty()) {
                    val newlyUnlocked = distinctCapsules.filter { it !in profile.unlockedSpecies }
                    val nextUnlocked = (profile.unlockedSpecies + distinctCapsules).distinct()
                    repository.updateUnlocks(
                        userId = currentUserId,
                        coins = profile.coins + totalCoinsEarned,
                        researchPoints = profile.researchPoints + rpEarned,
                        unlockedSpecies = nextUnlocked,
                        unlockedOutfits = profile.unlockedOutfits,
                        discoveredMutations = profile.discoveredMutations
                    )
                    newlyUnlocked.forEach { spId ->
                        val spec = GameCatalog.getSpecies(spId)
                        val newPet = GeneticsEngine.createStarterPet(
                            userId = currentUserId,
                            speciesId = spId,
                            customName = spec.name
                        )
                        repository.createDirectPet(currentUserId, newPet)
                    }
                    val names = distinctCapsules.joinToString(", ") { GameCatalog.getSpecies(it).name }
                    _capsuleUnlockEvents.tryEmit(names)
                    _feedbackEvents.tryEmit("Rollo Rush Complete! +${totalCoinsEarned}c, +$rpEarned RP & UNLOCKED: $names!")
                } else {
                    _feedbackEvents.tryEmit("Rollo Rush Complete! +$totalCoinsEarned 🌸 & +$rpEarned RP!")
                }
            }.onFailure { err ->
                _feedbackEvents.tryEmit(err.userMessage("Failed to save Rollo Rush rewards"))
            }
        }
    }

    fun rollCapsuleUnlockPet(profile: UserProfile, coinCost: Long = 100L) {
        if (profile.coins < coinCost) {
            _feedbackEvents.tryEmit("Roll more to earn $coinCost 🌸 for a Mystery Pet Capsule!")
            return
        }
        viewModelScope.launch {
            val lockedPool = GameCatalog.speciesList.filter { it.id !in profile.unlockedSpecies }
            val chosenSpec = if (lockedPool.isNotEmpty()) {
                lockedPool.random()
            } else {
                GameCatalog.speciesList.random()
            }
            val nextUnlocked = (profile.unlockedSpecies + chosenSpec.id).distinct()
            val newPet = GeneticsEngine.createStarterPet(
                userId = currentUserId,
                speciesId = chosenSpec.id,
                customName = chosenSpec.name
            )
            repository.createDirectPet(currentUserId, newPet)
                .onSuccess {
                    repository.updateUnlocks(
                        userId = currentUserId,
                        coins = profile.coins - coinCost,
                        researchPoints = profile.researchPoints + 10L,
                        unlockedSpecies = nextUnlocked,
                        unlockedOutfits = profile.unlockedOutfits,
                        discoveredMutations = profile.discoveredMutations
                    )
                    _capsuleUnlockEvents.tryEmit(chosenSpec.name)
                    _feedbackEvents.tryEmit("Capsule Cracked! Unlocked & Adopted ${chosenSpec.name}!")
                }
                .onFailure { err ->
                    _feedbackEvents.tryEmit(err.userMessage("Capsule unlock failed"))
                }
        }
    }

    fun completeQuestReward(
        profile: UserProfile,
        questTitle: String,
        rewardCoins: Long,
        rewardRp: Long,
        rewardEggSpeciesId: String?
    ) {
        viewModelScope.launch {
            val nextUnlocked = if (rewardEggSpeciesId != null && rewardEggSpeciesId !in profile.unlockedSpecies) {
                (profile.unlockedSpecies + rewardEggSpeciesId).distinct()
            } else {
                profile.unlockedSpecies
            }
            val res = repository.updateUnlocks(
                userId = currentUserId,
                coins = profile.coins + rewardCoins,
                researchPoints = profile.researchPoints + rewardRp,
                unlockedSpecies = nextUnlocked,
                unlockedOutfits = profile.unlockedOutfits,
                discoveredMutations = profile.discoveredMutations
            )
            if (res.isSuccess) {
                if (rewardEggSpeciesId != null) {
                    val egg = GeneticsEngine.createEggFromSpecies(currentUserId, rewardEggSpeciesId, EggType.RESEARCH)
                    repository.createEgg(
                        currentUserId,
                        egg,
                        profile.coins + rewardCoins,
                        profile.copy(
                            coins = profile.coins + rewardCoins,
                            researchPoints = profile.researchPoints + rewardRp,
                            unlockedSpecies = nextUnlocked
                        )
                    )
                }
                _feedbackEvents.tryEmit("$questTitle complete! +$rewardCoins 🌸 & +$rewardRp RP!")
            } else {
                _feedbackEvents.tryEmit("Could not claim quest reward")
            }
        }
    }

    private companion object {
        const val TAG = "PuffleVM"
    }
}
