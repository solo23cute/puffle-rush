package com.example

import com.example.data.catalog.GameCatalog
import com.example.data.catalog.SpeciesSprites
import com.example.data.catalog.SpeciesColorPresets
import com.example.data.model.PuffleCreatureStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeciesColorPresetsTest {

    private val hexPattern = Regex("^#[0-9A-Fa-f]{6}$")

    @Test
    fun everyPresetFamilyIsACatalogSpecies() {
        SpeciesColorPresets.bySpecies().keys.forEach { speciesId ->
            assertTrue("$speciesId missing from catalog", GameCatalog.speciesList.any { it.id == speciesId })
            val isCreatureFamily = SpeciesSprites.forSpecies(speciesId).creatureStyle != PuffleCreatureStyle.NONE
            assertTrue(
                "$speciesId should be a creature family or the launcher-icon mascot",
                isCreatureFamily || speciesId == "icon_puffle"
            )
        }
    }

    @Test
    fun presetsMatchTheReferenceSheetRoster() {
        val expected = mapOf(
            "cat_puff" to 7,
            "dog_puff" to 4,
            "dragon_puff" to 4,
            "crystal_puff" to 4,
            "ghost_puff" to 4,
            "raccoon_puff" to 7,
            "deer_puff" to 7,
            "rabbit_puff" to 7,
            "unicorn_puff" to 4,
            "alien_puff" to 5,
            "snowman_puff" to 2,
            "trex_puff" to 7,
            "triceratops_puff" to 7,
            "stegosaurus_puff" to 7,
            "border_collie_puff" to 4,
            "icon_puffle" to 6
        )
        assertEquals(expected, SpeciesColorPresets.bySpecies().mapValues { it.value.size })
    }

    @Test
    fun presetsUseValidUniqueHexesAndNames() {
        SpeciesColorPresets.bySpecies().forEach { (speciesId, presets) ->
            presets.forEach { preset ->
                assertTrue("${preset.name} on $speciesId is not a valid hex: ${preset.hex}", hexPattern.matches(preset.hex))
                assertTrue("${preset.name} on $speciesId should be named as a Puffle", preset.name.endsWith("Puffle"))
            }
            assertEquals("duplicate hexes on $speciesId", presets.size, presets.map { it.hex.uppercase() }.distinct().size)
            assertEquals("duplicate names on $speciesId", presets.size, presets.map { it.name }.distinct().size)
        }
    }

    @Test
    fun firstVariantIsTheSpeciesNaturalCoat() {
        SpeciesColorPresets.bySpecies().forEach { (speciesId, presets) ->
            assertEquals(
                "$speciesId natural coat changed",
                SpeciesSprites.forSpecies(speciesId).primaryHex.uppercase(),
                presets.first().hex.uppercase()
            )
        }
    }

    @Test
    fun speciesWithoutPresetsFallBackToTheGlobalSwatches() {
        assertTrue(SpeciesColorPresets.forSpecies("frost_puffle").isEmpty())
        assertTrue(SpeciesColorPresets.forSpecies("cat_puff").isNotEmpty())
    }
}
