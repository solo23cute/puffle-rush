package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.EggRecord
import com.example.data.model.PetRecord
import com.example.data.model.UserProfile

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val coins: Long,
    val researchPoints: Long,
    val bestRolloScore: Long,
    val totalRuns: Long,
    val unlockedSpecies: List<String>,
    val unlockedOutfits: List<String>,
    val discoveredMutations: List<String>,
    val starterSeeded: Boolean
) {
    fun toDomain(): UserProfile = UserProfile(
        id = userId,
        userId = userId,
        displayName = displayName,
        coins = coins,
        researchPoints = researchPoints,
        bestRolloScore = bestRolloScore,
        totalRuns = totalRuns,
        unlockedSpecies = unlockedSpecies,
        unlockedOutfits = unlockedOutfits,
        discoveredMutations = discoveredMutations,
        starterSeeded = starterSeeded
    )

    companion object {
        fun fromDomain(profile: UserProfile): UserProfileEntity = UserProfileEntity(
            userId = profile.userId,
            displayName = profile.displayName,
            coins = profile.coins,
            researchPoints = profile.researchPoints,
            bestRolloScore = profile.bestRolloScore,
            totalRuns = profile.totalRuns,
            unlockedSpecies = profile.unlockedSpecies,
            unlockedOutfits = profile.unlockedOutfits,
            discoveredMutations = profile.discoveredMutations,
            starterSeeded = profile.starterSeeded
        )
    }
}

@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val speciesId: String,
    val lineageType: String,
    val generation: Long,
    val parentNames: List<String>,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val customTintHex: String?,
    val finishStyle: String,
    val animationStyle: String,
    val eyeStyle: String,
    val physicalMutations: List<String>,
    val rareMutationId: String?,
    val dominantGenes: List<String>,
    val recessiveGenes: List<String>,
    val mutationPotential: Long,
    val abilities: List<String>,
    val hunger: Long,
    val hygiene: Long,
    val happiness: Long,
    val xp: Long,
    val level: Long,
    val equippedHatId: String,
    val equippedOutfitId: String,
    val equippedAccessoryId: String,
    val customLoreNote: String,
    val favoriteFlag: Boolean
) {
    fun toDomain(): PetRecord = PetRecord(
        id = id,
        userId = userId,
        name = name,
        speciesId = speciesId,
        lineageType = lineageType,
        generation = generation,
        parentNames = parentNames,
        primaryColorHex = primaryColorHex,
        secondaryColorHex = secondaryColorHex,
        customTintHex = customTintHex,
        finishStyle = finishStyle,
        animationStyle = animationStyle,
        eyeStyle = eyeStyle,
        physicalMutations = physicalMutations,
        rareMutationId = rareMutationId,
        dominantGenes = dominantGenes,
        recessiveGenes = recessiveGenes,
        mutationPotential = mutationPotential,
        abilities = abilities,
        hunger = hunger,
        hygiene = hygiene,
        happiness = happiness,
        xp = xp,
        level = level,
        equippedHatId = equippedHatId,
        equippedOutfitId = equippedOutfitId,
        equippedAccessoryId = equippedAccessoryId,
        customLoreNote = customLoreNote,
        favoriteFlag = favoriteFlag
    )

    companion object {
        fun fromDomain(pet: PetRecord, generatedId: String): PetEntity = PetEntity(
            id = generatedId,
            userId = pet.userId,
            name = pet.name,
            speciesId = pet.speciesId,
            lineageType = pet.lineageType,
            generation = pet.generation,
            parentNames = pet.parentNames,
            primaryColorHex = pet.primaryColorHex,
            secondaryColorHex = pet.secondaryColorHex,
            customTintHex = pet.customTintHex,
            finishStyle = pet.finishStyle,
            animationStyle = pet.animationStyle,
            eyeStyle = pet.eyeStyle,
            physicalMutations = pet.physicalMutations,
            rareMutationId = pet.rareMutationId,
            dominantGenes = pet.dominantGenes,
            recessiveGenes = pet.recessiveGenes,
            mutationPotential = pet.mutationPotential,
            abilities = pet.abilities,
            hunger = pet.hunger,
            hygiene = pet.hygiene,
            happiness = pet.happiness,
            xp = pet.xp,
            level = pet.level,
            equippedHatId = pet.equippedHatId,
            equippedOutfitId = pet.equippedOutfitId,
            equippedAccessoryId = pet.equippedAccessoryId,
            customLoreNote = pet.customLoreNote,
            favoriteFlag = pet.favoriteFlag
        )
    }
}

@Entity(tableName = "eggs")
data class EggEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val eggName: String,
    val eggType: String,
    val previewSpeciesId: String,
    val lineageType: String,
    val generation: Long,
    val parentNames: List<String>,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val finishStyle: String,
    val animationStyle: String,
    val eyeStyle: String,
    val physicalMutations: List<String>,
    val rareMutationId: String?,
    val dominantGenes: List<String>,
    val recessiveGenes: List<String>,
    val mutationPotential: Long,
    val abilities: List<String>,
    val tapsRemaining: Long,
    val hatchReadyFlag: Boolean
) {
    fun toDomain(): EggRecord = EggRecord(
        id = id,
        userId = userId,
        eggName = eggName,
        eggType = eggType,
        previewSpeciesId = previewSpeciesId,
        lineageType = lineageType,
        generation = generation,
        parentNames = parentNames,
        primaryColorHex = primaryColorHex,
        secondaryColorHex = secondaryColorHex,
        finishStyle = finishStyle,
        animationStyle = animationStyle,
        eyeStyle = eyeStyle,
        physicalMutations = physicalMutations,
        rareMutationId = rareMutationId,
        dominantGenes = dominantGenes,
        recessiveGenes = recessiveGenes,
        mutationPotential = mutationPotential,
        abilities = abilities,
        tapsRemaining = tapsRemaining,
        hatchReadyFlag = hatchReadyFlag
    )

    companion object {
        fun fromDomain(egg: EggRecord, generatedId: String): EggEntity = EggEntity(
            id = generatedId,
            userId = egg.userId,
            eggName = egg.eggName,
            eggType = egg.eggType,
            previewSpeciesId = egg.previewSpeciesId,
            lineageType = egg.lineageType,
            generation = egg.generation,
            parentNames = egg.parentNames,
            primaryColorHex = egg.primaryColorHex,
            secondaryColorHex = egg.secondaryColorHex,
            finishStyle = egg.finishStyle,
            animationStyle = egg.animationStyle,
            eyeStyle = egg.eyeStyle,
            physicalMutations = egg.physicalMutations,
            rareMutationId = egg.rareMutationId,
            dominantGenes = egg.dominantGenes,
            recessiveGenes = egg.recessiveGenes,
            mutationPotential = egg.mutationPotential,
            abilities = egg.abilities,
            tapsRemaining = egg.tapsRemaining,
            hatchReadyFlag = egg.hatchReadyFlag
        )
    }
}
