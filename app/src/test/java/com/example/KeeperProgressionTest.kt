package com.example

import com.example.data.catalog.GameCatalog
import com.example.data.model.KeeperProgress
import com.example.data.model.KeeperLevels
import com.example.data.model.PetRecord
import com.example.data.model.TrainingLevels
import com.example.data.model.TrainingTrack
import com.example.domain.PuffleStatSystem
import com.example.domain.StatEffects
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeeperProgressionTest {

    @Test
    fun aFreshKeeperStartsAtLevelOne() {
        val keeper = KeeperProgress(0L)

        assertEquals(1, keeper.level)
        assertEquals(0, keeper.totalSkillPoints)
        assertEquals(0f, keeper.levelProgress, 0.0001f)
        assertEquals(KeeperLevels.xpForNext(1), keeper.xpForNextLevel)
    }

    @Test
    fun levelsFollowTheXpCurve() {
        assertEquals(1, KeeperLevels.levelForXp(0L))
        assertEquals(1, KeeperLevels.levelForXp(199L))
        assertEquals(2, KeeperLevels.levelForXp(200L))
        assertEquals(2, KeeperLevels.levelForXp(519L))
        assertEquals(3, KeeperLevels.levelForXp(520L))
        assertEquals(520L, KeeperLevels.totalXpToReach(3))
        assertEquals(320L, KeeperLevels.xpForNext(2))
    }

    @Test
    fun eachLevelGrantsOneSkillPoint() {
        val keeper = KeeperProgress(520L)

        assertEquals(3, keeper.level)
        assertEquals(2, keeper.totalSkillPoints)
        assertEquals(2, keeper.skillPointsAvailable(TrainingLevels()))
        assertEquals(1, keeper.skillPointsAvailable(TrainingLevels(speed = 1)))
        assertEquals(0, keeper.skillPointsAvailable(TrainingLevels(speed = 1, jump = 1)))
    }

    @Test
    fun aLevelNeverShowsNegativeProgress() {
        val keeper = KeeperProgress(KeeperLevels.totalXpToReach(4))

        assertEquals(4, keeper.level)
        assertEquals(0L, keeper.xpIntoLevel)
        assertTrue(keeper.levelProgress in 0f..1f)
    }

    @Test
    fun trainingStopsAtTheTrackCap() {
        val maxed = TrainingLevels().withLevel(TrainingTrack.SPEED, 99)

        assertEquals(TrainingTrack.SPEED.maxLevel, maxed.speed)
        assertTrue(maxed.isMaxed(TrainingTrack.SPEED))
        assertEquals(TrainingTrack.SPEED.maxLevel, maxed.upgraded(TrainingTrack.SPEED).speed)
        assertEquals(0, maxed.withLevel(TrainingTrack.SPEED, -4).speed)
    }

    @Test
    fun trainingRaisesStatsForEveryPuffle() {
        val pet = PetRecord(speciesId = "frost_puffle")
        val base = PuffleStatSystem.statsFor(pet)
        val trained = PuffleStatSystem.statsFor(
            pet,
            TrainingLevels(speed = 3, jump = 2, luck = 1, coinBonus = 2, magnet = 3)
        )

        assertEquals(base.speed + 6, trained.speed)
        assertEquals(base.jump + 4, trained.jump)
        assertEquals(base.luck + 2, trained.luck)
        assertEquals(base.coinBonus + 10, trained.coinBonus)
        assertEquals((base.magnetStrength + 12).coerceAtMost(100), trained.magnetStrength)
        assertEquals(base.defense, trained.defense)
        assertTrue(trained.power > base.power)
        assertTrue(StatEffects.magnetRangeMultiplier(trained) > StatEffects.magnetRangeMultiplier(base))
    }

    @Test
    fun aRunPaysXpForDistanceCoinsAndDodges() {
        assertEquals(170L, KeeperLevels.xpForRun(coinsCollected = 100L, distanceMeters = 1200L, hazardsDodged = 5))
        assertEquals(10L, KeeperLevels.xpForRun(coinsCollected = 0L, distanceMeters = 0L, hazardsDodged = 0))
        assertTrue(
            KeeperLevels.xpForRun(50L, 800L, 3) >
                KeeperLevels.xpForRun(20L, 800L, 3)
        )
    }

    @Test
    fun trainingIsSharedAcrossSpecies() {
        val frost = GameCatalog.getSpecies("frost_puffle")
        val creator = GameCatalog.getSpecies("creator_puffle")
        val levels = TrainingLevels(speed = 4)

        val frostGain = PuffleStatSystem.statsForSpecies(frost).let { base ->
            PuffleStatSystem.statsFor(PetRecord(speciesId = "frost_puffle"), levels).speed - base.speed
        }
        val creatorGain = PuffleStatSystem.statsForSpecies(creator).let { base ->
            PuffleStatSystem.statsFor(PetRecord(speciesId = "creator_puffle"), levels).speed - base.speed
        }

        assertEquals(frostGain, creatorGain)
    }
}
