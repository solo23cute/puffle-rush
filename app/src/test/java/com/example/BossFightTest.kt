package com.example

import com.example.domain.BossFight
import com.example.domain.BossKind
import com.example.domain.BossRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BossFightTest {

    @Test
    fun everyThirdGateIsABossGate() {
        assertFalse(BossRules.shouldSpawn(0))
        assertFalse(BossRules.shouldSpawn(1))
        assertFalse(BossRules.shouldSpawn(2))
        assertTrue(BossRules.shouldSpawn(3))
        assertFalse(BossRules.shouldSpawn(4))
        assertTrue(BossRules.shouldSpawn(6))
        assertTrue(BossRules.shouldSpawn(9))
    }

    @Test
    fun bossRotationFollowsTheGateSchedule() {
        assertEquals(BossKind.KING_BOAR, BossRules.bossFor(3))
        assertEquals(BossKind.MECHA_CRAB, BossRules.bossFor(6))
        assertEquals(BossKind.CANDY_DRAGON, BossRules.bossFor(9))
        assertEquals(BossKind.VOID_SERPENT, BossRules.bossFor(12))
        assertEquals(BossKind.SPRITE_TITAN, BossRules.bossFor(15))
        assertEquals(BossKind.KING_BOAR, BossRules.bossFor(18))
    }

    @Test
    fun threeOrbsOpenTheWeakPointAndExtraOrbsAreWasted() {
        val fight = BossFight(BossKind.KING_BOAR, 300f)
        assertFalse(fight.weakPointOpen)
        assertTrue(fight.collectOrb())
        assertTrue(fight.collectOrb())
        assertFalse(fight.weakPointOpen)
        assertEquals(2, fight.orbs)
        assertTrue(fight.collectOrb())
        assertTrue(fight.weakPointOpen)
        assertEquals(0, fight.orbs)
        assertFalse(fight.collectOrb())
        assertEquals(0, fight.orbs)
    }

    @Test
    fun dashOnlyLandsWhileTheWeakPointIsOpen() {
        val fight = BossFight(BossKind.MECHA_CRAB, 500f)
        assertFalse(fight.dash())
        assertEquals(fight.maxHealth, fight.health)

        repeat(3) { fight.collectOrb() }
        assertTrue(fight.dash())
        assertEquals(50, fight.health)
        assertFalse(fight.weakPointOpen)
        assertFalse(fight.dash())
        assertEquals(50, fight.health)
    }

    @Test
    fun weakPointClosesOnItsOwn() {
        val fight = BossFight(BossKind.CANDY_DRAGON, 800f)
        repeat(3) { fight.collectOrb() }
        fight.tick(3.9f)
        assertTrue(fight.weakPointOpen)
        fight.tick(0.2f)
        assertFalse(fight.weakPointOpen)
        assertFalse(fight.dash())
    }

    @Test
    fun twoWeakPointWindowsDefeatTheBoss() {
        val fight = BossFight(BossKind.VOID_SERPENT, 1200f)
        repeat(3) { fight.collectOrb() }
        fight.dash()
        assertFalse(fight.defeated)

        repeat(3) { fight.collectOrb() }
        fight.dash()
        assertTrue(fight.defeated)
        assertEquals(0, fight.health)
        assertFalse(fight.collectOrb())
        assertFalse(fight.dash())
    }
}
