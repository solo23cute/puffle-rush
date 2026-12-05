package com.example

import com.example.data.model.AnimationStyle
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.LineageType
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PhysicalMutation
import com.example.data.model.Puffle
import com.example.data.model.PuffleGenetics
import com.example.data.model.PuffleMutations
import com.example.data.model.PuffleState
import com.example.data.model.PuffleStats
import com.example.data.model.RareMutation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuffleDataClassTest {

    @Test
    fun puffleStructureStoresGeneticsMutationsAndCurrentStatsCleanly() {
        val puffle = Puffle(
            id = "puf-bluey-1",
            ownerId = "user-42",
            name = "Bluey",
            speciesId = "blue_sprite_puffle",
            genetics = PuffleGenetics(
                lineageType = LineageType.TRIBRID,
                generation = 3L,
                parentNames = listOf("Frosty", "Pearl", "Star"),
                primaryColorHex = "#0EA5E9",
                secondaryColorHex = "#BAE6FD",
                customTintHex = "#38BDF8",
                finishStyle = FinishStyle.COSMIC,
                animationStyle = AnimationStyle.HYPER_SPIN,
                eyeStyle = EyeStyle.ANIME_SPARKLE,
                dominantGenes = listOf("ELEM_OCEAN", "COL_AZURE", "ABL_OCEAN"),
                recessiveGenes = listOf("ELEM_COSMIC", "MUT_PEARL"),
                inheritedAbilities = listOf(PetAbility.OCEAN_SURGE, PetAbility.COIN_MAGNET)
            ),
            mutations = PuffleMutations(
                physicalMutations = listOf(PhysicalMutation.OCEAN_FINS, PhysicalMutation.CRYSTAL_WINGS),
                rareMutation = RareMutation.AURORA_SERAPH,
                mutationPotential = 88L
            ),
            stats = PuffleStats(
                hunger = 90L,
                hygiene = 85L,
                happiness = 95L,
                energy = 92L,
                level = 5L,
                xp = 60L
            ),
            isFavorite = true
        )

        assertEquals("#38BDF8", puffle.genetics.effectiveColorHex)
        assertTrue(puffle.genetics.isHybridOrTribrid)
        assertTrue(puffle.mutations.hasRareMutation)
        assertEquals(3, puffle.mutations.totalMutationCount)
        assertEquals(90L, puffle.stats.wellbeingScore)
        assertEquals("Radiant", puffle.moodLabel)
        assertFalse(puffle.assetModel.hasSideTriangles)

        // Round-trip via PetRecord preserves genetics, mutations, and stats
        val record: PetRecord = puffle.toPetRecord()
        val restored: Puffle = record.toPuffle()
        assertEquals(puffle.id, restored.id)
        assertEquals(puffle.name, restored.name)
        assertEquals(puffle.genetics.lineageType, restored.genetics.lineageType)
        assertEquals(puffle.genetics.generation, restored.genetics.generation)
        assertEquals(puffle.genetics.dominantGenes, restored.genetics.dominantGenes)
        assertEquals(puffle.genetics.recessiveGenes, restored.genetics.recessiveGenes)
        assertEquals(puffle.mutations.physicalMutations, restored.mutations.physicalMutations)
        assertEquals(puffle.mutations.rareMutation, restored.mutations.rareMutation)
        assertEquals(puffle.mutations.mutationPotential, restored.mutations.mutationPotential)
        assertEquals(puffle.stats.hunger, restored.stats.hunger)
        assertEquals(puffle.stats.hygiene, restored.stats.hygiene)
        assertEquals(puffle.stats.happiness, restored.stats.happiness)
        assertEquals(puffle.stats.level, restored.stats.level)
        assertEquals(puffle.stats.xp, restored.stats.xp)
    }

    @Test
    fun puffleStatsApplyCareDeltaDecayAndLevelUpProperly() {
        val initial = PuffleStats(
            hunger = 40L,
            hygiene = 50L,
            happiness = 30L,
            energy = 25L,
            level = 2L,
            xp = 80L
        )
        assertTrue(initial.isBored)
        assertTrue(initial.isTired)

        val fedAndLeveled = initial.applyCareDelta(
            hungerDelta = 35L,
            hygieneDelta = 10L,
            happinessDelta = 25L,
            energyDelta = 20L,
            xpGain = 45L
        )
        assertEquals(75L, fedAndLeveled.hunger)
        assertEquals(60L, fedAndLeveled.hygiene)
        assertEquals(55L, fedAndLeveled.happiness)
        assertEquals(45L, fedAndLeveled.energy)
        assertEquals(3L, fedAndLeveled.level)
        assertEquals(25L, fedAndLeveled.xp)

        val decayed = fedAndLeveled.withDecay(hungerDecay = 100L, hygieneDecay = 20L)
        assertEquals(0L, decayed.hunger)
        assertEquals(40L, decayed.hygiene)
        assertTrue(decayed.isHungry)
    }

    @Test
    fun puffleStateFromPetExposesStructuredPuffleInstance() {
        val pet = PetRecord(
            id = "pet-sim-1",
            userId = "u1",
            name = "Mochi",
            speciesId = "shrine_kitsune_puffle",
            physicalMutations = listOf(PhysicalMutation.SHRINE_PETALS.name),
            rareMutationId = RareMutation.SAKURA_NEBULA.name,
            abilities = listOf(PetAbility.SHRINE_BLESSING.name),
            hunger = 80L,
            hygiene = 70L,
            happiness = 90L
        )
        val state = PuffleState.fromPet(pet, hungerDecay = 10L)
        assertEquals(70L, state.puffle.stats.hunger)
        assertEquals(listOf(PhysicalMutation.SHRINE_PETALS), state.puffle.mutations.physicalMutations)
        assertEquals(RareMutation.SAKURA_NEBULA, state.puffle.mutations.rareMutation)
        assertEquals(listOf(PetAbility.SHRINE_BLESSING), state.puffle.genetics.inheritedAbilities)
    }
}
