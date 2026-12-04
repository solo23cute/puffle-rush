package com.example

import com.example.data.catalog.GameCatalog
import com.example.data.catalog.SpeciesSprites
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PhysicalMutation
import com.example.data.model.PuffleCreatureStyle
import com.example.ui.model.PuffleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuffleAssetModelTest {

    @Test
    fun spriteRegistryMirrorsTheSpeciesCatalog() {
        val catalogIds = GameCatalog.speciesList.map { it.id }
        assertEquals("Every catalog species needs sprite data", catalogIds.toSet(), SpeciesSprites.bySpeciesId.keys)

        catalogIds.forEach { speciesId ->
            val spec = GameCatalog.getSpecies(speciesId)
            val asset = SpeciesSprites.forSpecies(speciesId)
            assertEquals(spec.name, asset.displayName)
            assertEquals(spec.defaultPrimaryHex, asset.primaryHex)
            assertEquals(spec.defaultSecondaryHex, asset.secondaryHex)
            assertEquals(spec.defaultFinish, asset.finishStyle)
            assertEquals(spec.defaultEyeStyle, asset.eyeStyle)
            assertTrue("$speciesId cheek color", asset.cheekHighlightHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
        }
    }

    @Test
    fun expandedRosterHasUniquePlayableSpeciesAndAbilities() {
        val ids = GameCatalog.speciesList.map { it.id }
        assertEquals("Species IDs must stay unique", ids.size, ids.toSet().size)
        assertTrue("Roster should keep growing", ids.size >= 22)

        GameCatalog.speciesList.forEach { spec ->
            assertTrue("${spec.name} needs a rollable ability", spec.startingAbilities.size >= 2)
            assertTrue("${spec.name} primary color", spec.defaultPrimaryHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
            assertTrue("${spec.name} secondary color", spec.defaultSecondaryHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
        }

        assertEquals(
            "Ability gene codes must stay unique",
            PetAbility.entries.size,
            PetAbility.entries.map { it.geneCode }.toSet().size
        )
        assertTrue("Expected at least 11 abilities", PetAbility.entries.size >= 11)
    }

    @Test
    fun creatureFamiliesRenderWithTheirOwnSilhouetteStyles() {
        val creatureAssets = SpeciesSprites.all()
            .filter { it.creatureStyle != PuffleCreatureStyle.NONE }

        assertEquals(15, creatureAssets.size)
        assertEquals(
            "Each creature family needs a distinct silhouette",
            creatureAssets.size,
            creatureAssets.map { it.creatureStyle }.toSet().size
        )

        listOf("frost_puffle", "ember_puffle", "slime_sprite", "cosmic_star").forEach { classicId ->
            assertEquals(PuffleCreatureStyle.NONE, SpeciesSprites.forSpecies(classicId).creatureStyle)
        }
    }

    @Test
    fun creatureFamiliesDoNotStartWithMutationsThatRedrawTheirSilhouette() {
        val silhouetteRedraws = setOf(
            PhysicalMutation.CLOUD_EARS,
            PhysicalMutation.STAR_HORNS,
            PhysicalMutation.FROST_SPIKES,
            PhysicalMutation.CRYSTAL_WINGS,
            PhysicalMutation.MECHA_ANTENNA
        )
        val allowedAddOns = setOf(PhysicalMutation.PIXEL_HALO, PhysicalMutation.FLAME_TAIL)
        assertTrue(
            "Allowed add-on mutations must not be in the forbidden set",
            silhouetteRedraws.intersect(allowedAddOns).isEmpty()
        )

        val creatureIds = SpeciesSprites.all()
            .filter { it.creatureStyle != PuffleCreatureStyle.NONE }
            .map { it.speciesId }
        assertEquals(15, creatureIds.size)

        creatureIds.forEach { speciesId ->
            val spec = GameCatalog.getSpecies(speciesId)
            val redraws = spec.startingMutations.filter { it in silhouetteRedraws }
            assertTrue(
                "${spec.name} starts with ${redraws.joinToString { it.label }}, which redraws its own silhouette",
                redraws.isEmpty()
            )
        }

        // PIXEL_HALO and FLAME_TAIL add something the silhouette does not draw, so they stay in use.
        val mutationsInUse = creatureIds
            .flatMap { GameCatalog.getSpecies(it).startingMutations }
            .toSet()
        assertTrue(
            "Expected PIXEL_HALO to remain allowed on creature families",
            PhysicalMutation.PIXEL_HALO in mutationsInUse
        )
        assertTrue(
            "Expected FLAME_TAIL to remain allowed on creature families",
            PhysicalMutation.FLAME_TAIL in mutationsInUse
        )
    }

    @Test
    fun puffleStateResolvesAssetModelWithPetGeneticOverrides() {
        val customPet = PetRecord(
            id = "pet-cosmo",
            name = "Nova",
            speciesId = "cosmic_star",
            primaryColorHex = "#EC4899",
            secondaryColorHex = "#38BDF8",
            finishStyle = FinishStyle.COSMIC.name,
            eyeStyle = EyeStyle.ANIME_SPARKLE.name
        )

        val state = PuffleState.fromPet(customPet)

        assertEquals("cosmic_star", state.assetModel.speciesId)
        assertEquals("Nova", state.assetModel.displayName)
        assertEquals("#EC4899", state.assetModel.primaryHex)
        assertEquals("#38BDF8", state.assetModel.secondaryHex)
        assertEquals(FinishStyle.COSMIC, state.assetModel.finishStyle)
        assertEquals(EyeStyle.ANIME_SPARKLE, state.assetModel.eyeStyle)
    }
}
