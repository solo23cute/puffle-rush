package com.example.data.model

import com.example.data.catalog.SpeciesSprites

/**
 * Hereditary and appearance genes carried by a [Puffle], driving breeding and expression.
 */
data class PuffleGenetics(
    val lineageType: LineageType = LineageType.PURE,
    val generation: Long = 1L,
    val parentNames: List<String> = emptyList(),
    val primaryColorHex: String = "#0EA5E9",
    val secondaryColorHex: String = "#BAE6FD",
    val customTintHex: String? = null,
    val finishStyle: FinishStyle = FinishStyle.IRIDESCENT,
    val animationStyle: AnimationStyle = AnimationStyle.BOUNCY,
    val eyeStyle: EyeStyle = EyeStyle.STARRY,
    val dominantGenes: List<String> = emptyList(),
    val recessiveGenes: List<String> = emptyList(),
    val inheritedAbilities: List<PetAbility> = emptyList()
) {
    val effectiveColorHex: String
        get() = customTintHex ?: primaryColorHex

    val isHybridOrTribrid: Boolean
        get() = lineageType == LineageType.HYBRID || lineageType == LineageType.TRIBRID
}

/**
 * Expressed physical mutations, rare combo mutations, and hidden mutation potential.
 */
data class PuffleMutations(
    val physicalMutations: List<PhysicalMutation> = emptyList(),
    val rareMutation: RareMutation? = null,
    val mutationPotential: Long = 25L
) {
    val hasRareMutation: Boolean
        get() = rareMutation != null

    val totalMutationCount: Int
        get() = physicalMutations.size + if (rareMutation != null) 1 else 0
}

/**
 * Live simulator care, vitality, and progression stats for a [Puffle].
 */
data class PuffleCareStats(
    val hunger: Long = 80L,
    val hygiene: Long = 80L,
    val happiness: Long = 85L,
    val energy: Long = 85L,
    val level: Long = 1L,
    val xp: Long = 0L
) {
    val wellbeingScore: Long
        get() = ((hunger + hygiene + happiness) / 3L).coerceIn(0L, 100L)

    val isHungry: Boolean get() = hunger < 40L
    val isDirty: Boolean get() = hygiene < 40L
    val isBored: Boolean get() = happiness < 40L
    val isTired: Boolean get() = energy < 30L

    fun withDecay(
        hungerDecay: Long = 0L,
        hygieneDecay: Long = 0L,
        happinessDecay: Long = 0L,
        energyDecay: Long = 0L
    ): PuffleCareStats = copy(
        hunger = (hunger - hungerDecay).coerceIn(0L, 100L),
        hygiene = (hygiene - hygieneDecay).coerceIn(0L, 100L),
        happiness = (happiness - happinessDecay).coerceIn(0L, 100L),
        energy = (energy - energyDecay).coerceIn(0L, 100L)
    )

    fun applyCareDelta(
        hungerDelta: Long = 0L,
        hygieneDelta: Long = 0L,
        happinessDelta: Long = 0L,
        energyDelta: Long = 0L,
        xpGain: Long = 0L
    ): PuffleCareStats {
        val totalXp = (xp + xpGain).coerceAtLeast(0L)
        val levelUps = totalXp / 100L
        return copy(
            hunger = (hunger + hungerDelta).coerceIn(0L, 100L),
            hygiene = (hygiene + hygieneDelta).coerceIn(0L, 100L),
            happiness = (happiness + happinessDelta).coerceIn(0L, 100L),
            energy = (energy + energyDelta).coerceIn(0L, 100L),
            level = (level + levelUps).coerceIn(1L, 100L),
            xp = totalXp % 100L
        )
    }
}

/**
 * Unified domain data class representing a virtual pet Puffle with structured [genetics],
 * [mutations], live simulator [stats], and classic rounded [assetModel].
 */
data class Puffle(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "Puffle",
    val speciesId: String = "blue_sprite_puffle",
    val genetics: PuffleGenetics = PuffleGenetics(),
    val mutations: PuffleMutations = PuffleMutations(),
    val stats: PuffleCareStats = PuffleCareStats(),
    val assetModel: PuffleAssetModel = SpeciesSprites.forSpecies(speciesId),
    val equippedHatId: String = "",
    val equippedOutfitId: String = "",
    val equippedAccessoryId: String = "",
    val customLoreNote: String = "",
    val isFavorite: Boolean = false
) {
    val moodLabel: String
        get() = when {
            stats.hunger < 35L -> "Hungry"
            stats.hygiene < 35L -> "Messy Fur"
            stats.happiness < 35L -> "Bored"
            stats.wellbeingScore >= 80L -> "Radiant"
            stats.wellbeingScore >= 55L -> "Content"
            else -> "Needs Care"
        }

    fun withStats(updatedStats: PuffleCareStats): Puffle = copy(stats = updatedStats)

    fun toPetRecord(): PetRecord = PetRecord(
        id = id,
        userId = ownerId,
        name = name,
        speciesId = speciesId,
        lineageType = genetics.lineageType.name,
        generation = genetics.generation,
        parentNames = genetics.parentNames,
        primaryColorHex = genetics.primaryColorHex,
        secondaryColorHex = genetics.secondaryColorHex,
        customTintHex = genetics.customTintHex,
        finishStyle = genetics.finishStyle.name,
        animationStyle = genetics.animationStyle.name,
        eyeStyle = genetics.eyeStyle.name,
        physicalMutations = mutations.physicalMutations.map { it.name },
        rareMutationId = mutations.rareMutation?.name,
        dominantGenes = genetics.dominantGenes,
        recessiveGenes = genetics.recessiveGenes,
        mutationPotential = mutations.mutationPotential,
        abilities = genetics.inheritedAbilities.map { it.name },
        hunger = stats.hunger,
        hygiene = stats.hygiene,
        happiness = stats.happiness,
        xp = stats.xp,
        level = stats.level,
        equippedHatId = equippedHatId,
        equippedOutfitId = equippedOutfitId,
        equippedAccessoryId = equippedAccessoryId,
        customLoreNote = customLoreNote,
        favoriteFlag = isFavorite
    )

    companion object {
        fun fromPetRecord(
            pet: PetRecord,
            hungerDecay: Long = 0L,
            hygieneDecay: Long = 0L,
            happinessDecay: Long = 0L,
            energyDecay: Long = 0L
        ): Puffle {
            val baseStats = PuffleCareStats(
                hunger = pet.hunger,
                hygiene = pet.hygiene,
                happiness = pet.happiness,
                energy = ((pet.hunger + pet.happiness) / 2L).coerceIn(0L, 100L),
                level = pet.level,
                xp = pet.xp
            ).withDecay(
                hungerDecay = hungerDecay,
                hygieneDecay = hygieneDecay,
                happinessDecay = happinessDecay,
                energyDecay = energyDecay
            )

            return Puffle(
                id = pet.id,
                ownerId = pet.userId,
                name = pet.name,
                speciesId = pet.speciesId,
                genetics = PuffleGenetics(
                    lineageType = pet.lineageEnum,
                    generation = pet.generation,
                    parentNames = pet.parentNames,
                    primaryColorHex = pet.primaryColorHex,
                    secondaryColorHex = pet.secondaryColorHex,
                    customTintHex = pet.customTintHex,
                    finishStyle = pet.finishEnum,
                    animationStyle = pet.animationEnum,
                    eyeStyle = pet.eyeEnum,
                    dominantGenes = pet.dominantGenes,
                    recessiveGenes = pet.recessiveGenes,
                    inheritedAbilities = pet.abilityEnums
                ),
                mutations = PuffleMutations(
                    physicalMutations = pet.mutationEnums,
                    rareMutation = pet.rareMutationEnum,
                    mutationPotential = pet.mutationPotential
                ),
                stats = baseStats,
                assetModel = SpeciesSprites.forPet(pet),
                equippedHatId = pet.equippedHatId,
                equippedOutfitId = pet.equippedOutfitId,
                equippedAccessoryId = pet.equippedAccessoryId,
                customLoreNote = pet.customLoreNote,
                isFavorite = pet.favoriteFlag
            )
        }
    }
}
