package com.example

import com.example.data.catalog.GameCatalog
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetRecord
import com.example.data.model.PuffleAssetModel
import com.example.data.model.PuffleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuffleAssetModelTest {

    @Test
    fun allCatalogSpeciesHaveClassicRoundAssetModelsWithoutSideTriangles() {
        val catalogIds = GameCatalog.speciesList.map { it.id }
        assertTrue(catalogIds.isNotEmpty())

        catalogIds.forEach { speciesId ->
            val asset = PuffleAssetModel.forSpecies(speciesId)
            assertEquals(speciesId, asset.speciesId)
            assertFalse("Side triangles must stay disabled for $speciesId", asset.hasSideTriangles)
            assertTrue("Expected classic round puffball silhouette for $speciesId", asset.isClassicRoundStyle)
            assertTrue(asset.spriteKey.startsWith("sprite_puffle_"))
        }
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
        assertFalse(state.assetModel.hasSideTriangles)
    }
}
