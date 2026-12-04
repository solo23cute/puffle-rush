package com.example.domain

/** The bosses that rotate through the gate schedule, original to Puffle Rush. */
enum class BossKind(
    val title: String,
    val maxHealth: Int,
    val bodyArgb: Int,
    val accentArgb: Int
) {
    KING_BOAR("King Boar", 100, 0xFFB45309.toInt(), 0xFFFDE047.toInt()),
    MECHA_CRAB("Mecha Crab", 100, 0xFF64748B.toInt(), 0xFF22D3EE.toInt()),
    CANDY_DRAGON("Candy Dragon", 100, 0xFFEC4899.toInt(), 0xFFFDE68A.toInt()),
    VOID_SERPENT("Void Serpent", 100, 0xFF6D28D9.toInt(), 0xFFA78BFA.toInt()),
    SPRITE_TITAN("Sprite Titan", 100, 0xFF15803D.toInt(), 0xFF86EFAC.toInt())
}

/**
 * One boss encounter. Collect energy orbs to open the weak point, then dash while it is open.
 * Pure state so the encounter can be tested without the runner screen.
 */
class BossFight(val kind: BossKind, val zoneMeters: Float) {
    var health: Int = kind.maxHealth
        private set
    var orbs: Int = 0
        private set
    var weakTimer: Float = 0f
        private set
    var defeated: Boolean = false
        private set

    val maxHealth: Int get() = kind.maxHealth
    val weakPointOpen: Boolean get() = weakTimer > 0f

    /** Returns true when the orb counted; collecting during the weak window does nothing. */
    fun collectOrb(): Boolean {
        if (defeated || weakPointOpen) return false
        orbs += 1
        if (orbs >= BossRules.ORBS_TO_CHARGE) {
            orbs = 0
            weakTimer = BossRules.WEAK_SECONDS
        }
        return true
    }

    fun tick(dt: Float) {
        if (weakTimer > 0f) weakTimer = (weakTimer - dt).coerceAtLeast(0f)
    }

    /** Returns true when the dash landed on an open weak point. */
    fun dash(): Boolean {
        if (defeated || !weakPointOpen) return false
        health = (health - BossRules.DASH_DAMAGE).coerceAtLeast(0)
        weakTimer = 0f
        if (health == 0) defeated = true
        return true
    }
}

object BossRules {
    const val ORBS_TO_CHARGE = 3
    const val WEAK_SECONDS = 4f
    const val DASH_DAMAGE = 50
    const val BOSS_EVERY_GATES = 3

    /** True when the gate being cleared is a boss gate: every third one. */
    fun shouldSpawn(gateNumber: Int): Boolean =
        gateNumber > 0 && gateNumber % BOSS_EVERY_GATES == 0

    fun bossFor(gateNumber: Int): BossKind {
        val index = ((gateNumber / BOSS_EVERY_GATES) - 1).coerceAtLeast(0)
        return BossKind.entries[index % BossKind.entries.size]
    }
}
