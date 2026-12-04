package com.example

import com.example.data.model.EggType
import com.example.data.model.LineageType
import com.example.data.model.RareMutation
import com.example.domain.GeneticsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
class GeneticsEngineTest {

    @Test
    fun breedingTwoDifferentSpeciesProducesHybridWithBlendedTraits() {
        val frost = GeneticsEngine.createStarterPet("u1", "frost_puffle", "Pip")
        val blaze = GeneticsEngine.createStarterPet("u1", "ember_puffle", "Sparky")

        val preview = GeneticsEngine.previewBreeding(listOf(frost, blaze))
        assertNotNull(preview)
        assertEquals(LineageType.HYBRID, preview!!.lineageType)
        assertTrue(preview.blendedPrimaryHex.startsWith("#"))
        assertTrue(preview.hiddenCarrierGenes.isNotEmpty())

        val egg = GeneticsEngine.breedOffspringEgg("u1", listOf(frost, blaze), Random(1234))
        assertEquals(EggType.HYBRID_BREED.name, egg.eggType)
        assertEquals(LineageType.HYBRID.name, egg.lineageType)
        assertEquals(2L, egg.generation)
        assertTrue(egg.abilities.isNotEmpty())
        assertTrue(egg.physicalMutations.isNotEmpty())
    }

    @Test
    fun breedingThreeDistinctSpeciesDetectsTribridRareCombo() {
        val frost = GeneticsEngine.createStarterPet("u1", "frost_puffle", "Pip")
        val blaze = GeneticsEngine.createStarterPet("u1", "ember_puffle", "Sparky")
        val shadow = GeneticsEngine.createStarterPet("u1", "phantom_cotton", "Shade")

        val combos = GeneticsEngine.evaluateMatchingRareCombos(listOf(frost, blaze, shadow))
        assertTrue(RareMutation.HYPER_TRIBRID_APEX in combos)
        assertTrue(RareMutation.SOLAR_ECLIPSE in combos)

        val egg = GeneticsEngine.breedOffspringEgg("u1", listOf(frost, blaze, shadow), Random(7))
        assertEquals(EggType.TRIBRID_BREED.name, egg.eggType)
        assertEquals(LineageType.TRIBRID.name, egg.lineageType)
        assertEquals(listOf("Pip", "Sparky", "Shade"), egg.parentNames)
    }
}
