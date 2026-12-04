package com.example.ui.model

import com.example.data.catalog.SpeciesSprites
import com.example.data.model.PetRecord
import com.example.data.model.PuffleAssetModel

/** Care snapshot of the active pet, projected for the UI with its catalog sprite attached. */
data class PuffleState(
    val petId: String = "",
    val name: String = "Puffle",
    val speciesId: String = "frost_puffle",
    val assetModel: PuffleAssetModel = SpeciesSprites.forSpecies("frost_puffle"),
    val hunger: Long = 80L,
    val happiness: Long = 85L,
    val hygiene: Long = 80L,
    val level: Long = 1L,
    val xp: Long = 0L,
    val moodLabel: String = "Radiant",
    val moodSummary: String = "Well cared for and ready to roll!",
    val overallWellbeing: Long = 82L,
    val isPeriodicUpdatesActive: Boolean = true,
    val tickCount: Long = 0L
) {
    val isHungry: Boolean get() = hunger < 40L
    val isDirty: Boolean get() = hygiene < 40L
    val isBored: Boolean get() = happiness < 40L

    companion object {
        fun fromPet(
            pet: PetRecord,
            hungerDecay: Long = 0L,
            hygieneDecay: Long = 0L,
            happinessDecay: Long = 0L,
            isPeriodicActive: Boolean = true,
            tickCount: Long = 0L
        ): PuffleState {
            val h = (pet.hunger - hungerDecay).coerceIn(0L, 100L)
            val hy = (pet.hygiene - hygieneDecay).coerceIn(0L, 100L)
            val ha = (pet.happiness - happinessDecay).coerceIn(0L, 100L)
            val avg = ((h + hy + ha) / 3L).coerceIn(0L, 100L)
            val (label, summary) = when {
                h < 35L -> "Hungry" to "${pet.name} craves a sweet berry snack!"
                hy < 35L -> "Messy Fur" to "${pet.name} needs a sparkling bubble bath!"
                ha < 35L -> "Bored" to "Play or roll in Rollo Rush to cheer ${pet.name} up!"
                avg >= 80L -> "Radiant" to "${pet.name} is bursting with Sprite Hollow joy!"
                avg >= 55L -> "Content" to "${pet.name} is cozy and ready for adventure."
                else -> "Needs Care" to "Give ${pet.name} food, a bath, or playtime!"
            }
            return PuffleState(
                petId = pet.id,
                name = pet.name,
                speciesId = pet.speciesId,
                assetModel = SpeciesSprites.forPet(pet),
                hunger = h,
                happiness = ha,
                hygiene = hy,
                level = pet.level,
                xp = pet.xp,
                moodLabel = label,
                moodSummary = summary,
                overallWellbeing = avg,
                isPeriodicUpdatesActive = isPeriodicActive,
                tickCount = tickCount
            )
        }
    }
}
