package com.example

import com.example.data.catalog.GameCatalog
import com.example.data.model.FinishStyle
import com.example.data.model.PetRecord
import com.example.data.model.PuffleRarity
import com.example.domain.PuffleStatSystem
import com.example.domain.StatEffects
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuffleStatsTest {

    private val frost = GameCatalog.getSpecies("frost_puffle")
    private val creator = GameCatalog.getSpecies("creator_puffle")

    @Test
    fun everySpeciesRollsStatsInsideTheirOwnCaps() {
        GameCatalog.speciesList.forEach { species ->
            val stats = PuffleStatSystem.statsForSpecies(species)
            stats.lines.forEach { line ->
                assertTrue(
                    "${species.id}.${line.key} = ${line.value} outside 0..${line.max}",
                    line.value in 0..line.max
                )
            }
        }
    }

    @Test
    fun speciesRarityFollowsCatalogCost() {
        assertEquals(PuffleRarity.COMMON, PuffleStatSystem.rarityOf(frost))
        assertEquals(PuffleRarity.DIVINE, PuffleStatSystem.rarityOf(creator))
        assertEquals(PuffleRarity.COMMON, PuffleStatSystem.speciesRarity("frost_puffle"))
        assertEquals(PuffleRarity.DIVINE, PuffleStatSystem.speciesRarity("creator_puffle"))
    }

    @Test
    fun higherRarityIsAlwaysStronger() {
        val common = PuffleStatSystem.statsForSpecies(frost, PuffleRarity.COMMON)
        val legendary = PuffleStatSystem.statsForSpecies(frost, PuffleRarity.LEGENDARY)
        val divine = PuffleStatSystem.statsForSpecies(frost, PuffleRarity.DIVINE)

        assertTrue(legendary.power > common.power)
        assertTrue(divine.power > legendary.power)
        assertTrue(divine.coinBonus > common.coinBonus)
        assertTrue(divine.xpBonus > common.xpBonus)
    }

    @Test
    fun aCosmicFinishRaisesAPetAboveItsBaseRarity() {
        val plain = PetRecord(speciesId = "frost_puffle")
        val cosmic = PetRecord(speciesId = "frost_puffle", finishStyle = FinishStyle.COSMIC.name)

        assertEquals(PuffleRarity.COMMON, PuffleStatSystem.rarityOf(plain))
        assertEquals(PuffleRarity.MYTHIC, PuffleStatSystem.rarityOf(cosmic))
        assertTrue(PuffleStatSystem.statsFor(cosmic).luck > PuffleStatSystem.statsFor(plain).luck)
    }

    @Test
    fun abilitiesAndMutationsMoveStatsInTheRightDirection() {
        val bare = PetRecord(speciesId = "frost_puffle")
        val loaded = PetRecord(
            speciesId = "frost_puffle",
            abilities = listOf("COIN_MAGNET", "HASTE_PAWS"),
            physicalMutations = listOf("CLOUD_EARS", "FROST_SPIKES")
        )

        val bareStats = PuffleStatSystem.statsFor(bare)
        val loadedStats = PuffleStatSystem.statsFor(loaded)

        assertTrue(loadedStats.speed > bareStats.speed)
        assertTrue(loadedStats.magnetStrength > bareStats.magnetStrength)
        assertTrue(loadedStats.defense > bareStats.defense)
    }

    @Test
    fun statEffectsStayReadable() {
        val weak = PuffleStatSystem.statsForSpecies(frost, PuffleRarity.COMMON)
        val strong = PuffleStatSystem.statsForSpecies(creator, PuffleRarity.DIVINE)

        assertTrue(StatEffects.speedMultiplier(strong) > StatEffects.speedMultiplier(weak))
        assertTrue(StatEffects.jumpMultiplier(strong) > 1f)
        assertTrue(StatEffects.dashCooldownMultiplier(strong) < StatEffects.dashCooldownMultiplier(weak))
        assertTrue(StatEffects.magnetRangeMultiplier(strong) > 1f)
        assertTrue(StatEffects.glideGravityMultiplier(strong) >= 0.70f)
    }

    @Test
    fun coinBonusScalesPayouts() {
        val stats = PuffleStatSystem.statsForSpecies(frost, PuffleRarity.COMMON)
        val expected = (100L * (1f + stats.coinBonus / 100f)).toLong()

        assertEquals(expected, StatEffects.coins(100L, stats))
        assertTrue(StatEffects.coinMultiplier(stats) >= 1f)
    }
}
