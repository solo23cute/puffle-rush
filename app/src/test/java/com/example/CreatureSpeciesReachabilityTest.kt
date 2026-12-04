package com.example

import com.example.data.catalog.GameCatalog
import com.example.data.catalog.SpeciesSprites
import com.example.data.model.EggType
import com.example.data.model.PuffleCreatureStyle
import com.example.ui.model.PuffleState
import com.example.data.model.UserProfile
import com.example.domain.GeneticsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards that every creature silhouette in the art registry is real content: present in the
 * species catalog, priced for the Research Codex and the egg shop, and hatchable into a pet that
 * still renders its own family. The creature list is derived from [SpeciesSprites] so a new
 * silhouette without catalog wiring fails here.
 */
class CreatureSpeciesReachabilityTest {

    private val creatureSpecies = SpeciesSprites.all()
        .filter { it.creatureStyle != PuffleCreatureStyle.NONE }

    @Test
    fun allCreatureFamiliesAreCatalogSpeciesWithResearchAndEggPrices() {
        assertEquals("creature families in the art registry", 15, creatureSpecies.size)

        creatureSpecies.forEach { asset ->
            val spec = GameCatalog.getSpecies(asset.speciesId)
            assertEquals("${asset.speciesId} is missing from the species catalog", asset.speciesId, spec.id)
            assertTrue("${spec.name} needs a Research Codex price", spec.researchCostRp > 0L)
            assertTrue("${spec.name} needs an egg shop price", spec.eggCostCoins > 0L)
            assertFalse("${spec.name} should be earned, not a starter", spec.isStarter)
        }
    }

    @Test
    fun creatureFamiliesStartLockedSoResearchEggsAndCapsulesCanMintThem() {
        val freshProfile = UserProfile()
        creatureSpecies.forEach { asset ->
            assertFalse(
                "${asset.speciesId} is already unlocked on a new profile, so its research row is dead",
                asset.speciesId in freshProfile.unlockedSpecies
            )
        }
        // Every acquisition path in the app picks from GameCatalog.speciesList, so catalog
        // membership (asserted above) is what makes research unlocks, egg adoption and capsules work.
        val catalogIds = GameCatalog.speciesList.map { it.id }
        creatureSpecies.forEach { asset ->
            assertTrue("${asset.speciesId} unreachable from the species list", asset.speciesId in catalogIds)
        }
    }

    @Test
    fun researchEggHatchesIntoTheSameCreatureFamilyAndRendersItsArt() {
        creatureSpecies.forEach { asset ->
            val egg = GeneticsEngine.createEggFromSpecies("user-1", asset.speciesId, EggType.RESEARCH)
            assertEquals("${asset.speciesId} research egg changed species", asset.speciesId, egg.previewSpeciesId)

            val pet = GeneticsEngine.hatchEggToPet(egg, "Hatchling")
            assertEquals("${asset.speciesId} hatched as the wrong species", asset.speciesId, pet.speciesId)
            assertEquals(
                "${asset.speciesId} lost its silhouette after hatching",
                asset.creatureStyle,
                SpeciesSprites.forPet(pet).creatureStyle
            )
            assertEquals(
                "${asset.speciesId} roster tile lost its silhouette",
                asset.creatureStyle,
                PuffleState.fromPet(pet).assetModel.creatureStyle
            )
        }
    }

    @Test
    fun eggShopRoundTripKeepsTheCreatureFamilyAndName() {
        creatureSpecies.forEach { asset ->
            val spec = GameCatalog.getSpecies(asset.speciesId)
            val egg = GeneticsEngine.createEggFromSpecies("user-1", asset.speciesId, EggType.WILD)
            assertEquals("${asset.speciesId} egg name", "${spec.name} Egg", egg.eggName)

            val pet = GeneticsEngine.hatchEggToPet(egg, "Wildling")
            assertEquals("${asset.speciesId} egg shop hatch changed species", asset.speciesId, pet.speciesId)
        }
    }
}
