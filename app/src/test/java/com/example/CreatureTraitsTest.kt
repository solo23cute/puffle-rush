package com.example

import com.example.data.catalog.CreatureTraits
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.SpeciesColorPresets
import com.example.domain.GeneticsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatureTraitsTest {

    private val creatureFamilies = listOf(
        "cat_puff", "dog_puff", "border_collie_puff", "dragon_puff", "crystal_puff",
        "ghost_puff", "raccoon_puff", "deer_puff", "rabbit_puff", "unicorn_puff",
        "alien_puff", "snowman_puff", "trex_puff", "triceratops_puff", "stegosaurus_puff",
        "icon_puffle"
    )

    @Test
    fun everyCreatureFamilyHasTraitAndHomeBiome() {
        creatureFamilies.forEach { speciesId ->
            assertTrue("$speciesId needs a trait", CreatureTraits.hasTrait(speciesId))
            val trait = CreatureTraits.forSpecies(speciesId)
            assertTrue("$speciesId needs a title", trait.title.isNotBlank())
            assertTrue("$speciesId needs a blurb", trait.blurb.isNotBlank())
            assertTrue("$speciesId needs a home biome", trait.homeBiomeId.isNotBlank())
        }
        assertFalse(CreatureTraits.hasTrait("frost_puffle"))
    }

    @Test
    fun familyBonusesApplyToCareRewards() {
        assertEquals(19L, CreatureTraits.boostedCoins(18L, "dog_puff"))
        assertEquals(18L, CreatureTraits.boostedCoins(18L, "frost_puffle"))
        assertEquals(6L, CreatureTraits.boostedResearch(6L, "crystal_puff"))
        assertEquals(16L, CreatureTraits.boostedXp(14L, "cat_puff"))
        assertEquals(30L, CreatureTraits.boostedHappiness(24L, "ghost_puff"))
    }

    @Test
    fun slowFamiliesDecayLessButNeverZero() {
        assertEquals(1L, CreatureTraits.hungerDecayStep(2L, "deer_puff"))
        assertEquals(2L, CreatureTraits.hungerDecayStep(2L, "dog_puff"))
        assertEquals(1L, CreatureTraits.hygieneDecayStep(1L, "triceratops_puff"))
        assertEquals(2L, CreatureTraits.hygieneDecayStep(2L, "dog_puff"))
    }

    @Test
    fun homeBiomeGrantsLevelBonus() {
        assertTrue(CreatureTraits.matchesBiome("dragon_puff", "MOLTEN_FUDGE_VOLCANO"))
        assertFalse(CreatureTraits.matchesBiome("dragon_puff", "CRYSTAL_CANYON"))
        assertEquals(1.15f, CreatureTraits.biomeRewardMultiplier("dragon_puff", "MOLTEN_FUDGE_VOLCANO"))
        assertEquals(1f, CreatureTraits.biomeRewardMultiplier(null, "MOLTEN_FUDGE_VOLCANO"))
    }

    @Test
    fun collectingEveryCoatMasteredTheFamily() {
        val catPresets = SpeciesColorPresets.forSpecies("cat_puff")
        assertTrue(catPresets.isNotEmpty())

        val userId = "test-user"
        val cats = catPresets.mapIndexed { index, swatch ->
            GeneticsEngine.createStarterPet(userId, "cat_puff", "Cat $index")
                .copy(id = "cat-$index", customTintHex = swatch.hex)
        }

        val mastered = CreatureTraits.masteredSpecies(cats)
        assertTrue("cat_puff should be mastered", "cat_puff" in mastered)
        assertEquals(
            CreatureTraits.MASTERY_COIN_BONUS_PER_FAMILY,
            CreatureTraits.masteryCoinBonus(cats)
        )

        val partial = cats.dropLast(1)
        assertFalse("cat_puff is not mastered with a coat missing", "cat_puff" in CreatureTraits.masteredSpecies(partial))
        assertEquals(0L, CreatureTraits.masteryCoinBonus(partial))
    }

    @Test
    fun masteryBonusStacksOnTopOfFamilyCareBonus() {
        val userId = "test-user"
        val cats = SpeciesColorPresets.forSpecies("cat_puff").mapIndexed { index, swatch ->
            GeneticsEngine.createStarterPet(userId, "cat_puff", "Cat $index")
                .copy(id = "cat-$index", customTintHex = swatch.hex)
        }
        // Cat has no coin trait, so mastery adds its flat coin per mastered family.
        assertEquals(20L, CreatureTraits.careCoins(20L, emptyList(), "cat_puff"))
        assertEquals(21L, CreatureTraits.careCoins(20L, cats, "cat_puff"))
        // Dog's 10% coin trait stacks with mastery.
        assertEquals(20L, CreatureTraits.careCoins(18L, cats, "dog_puff"))
    }

    @Test
    fun careCoinsAlwaysUsesTheSharedMasteryRule() {
        val userId = "test-user"
        val pets = SpeciesColorPresets.forSpecies("cat_puff").mapIndexed { index, swatch ->
            GeneticsEngine.createStarterPet(userId, "cat_puff", "Cat $index")
                .copy(id = "cat-$index", customTintHex = swatch.hex)
        } + GeneticsEngine.createStarterPet(userId, "dog_puff", "Rex").copy(id = "dog-0")

        listOf(0L, 7L, 18L, 25L, 80L).forEach { base ->
            listOf("cat_puff", "dog_puff", "dragon_puff", "frost_puffle").forEach { speciesId ->
                assertEquals(
                    CreatureTraits.boostedCoins(base, speciesId) + CreatureTraits.masteryCoinBonus(pets),
                    CreatureTraits.careCoins(base, pets, speciesId)
                )
            }
        }
    }

    @Test
    fun everyTraitedSpeciesStillExistsInCatalog() {
        val catalogIds = GameCatalog.speciesList.map { it.id }.toSet()
        creatureFamilies.forEach { assertTrue("$it missing from catalog", it in catalogIds) }
    }
}
