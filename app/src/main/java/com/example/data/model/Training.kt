package com.example.data.model

/**
 * The four keeper training tracks. One training level costs one skill point and raises the
 * matching Puffle stat for every Puffle in the sanctuary.
 */
enum class TrainingTrack(
    val label: String,
    val effectLabel: String,
    val accentHex: String,
    val maxLevel: Int,
    val perLevel: Int
) {
    SPEED("Speed", "+2 speed per level", "#38BDF8", maxLevel = 12, perLevel = 2),
    JUMP("Jump", "+2 jump per level", "#34D399", maxLevel = 12, perLevel = 2),
    LUCK("Luck", "+2 luck per level", "#FACC15", maxLevel = 12, perLevel = 2),
    COIN_BONUS("Coin bonus", "+5% coins per level", "#FB7185", maxLevel = 12, perLevel = 5),
    MAGNET("Magnet", "+4 magnet range per level", "#22D3EE", maxLevel = 12, perLevel = 4);

    companion object {
        fun fromName(raw: String?): TrainingTrack? = entries.firstOrNull { it.name == raw }
    }
}

/** How many levels the keeper has bought in each track. */
data class TrainingLevels(
    val speed: Int = 0,
    val jump: Int = 0,
    val luck: Int = 0,
    val coinBonus: Int = 0,
    val magnet: Int = 0
) {
    fun levelOf(track: TrainingTrack): Int = when (track) {
        TrainingTrack.SPEED -> speed
        TrainingTrack.JUMP -> jump
        TrainingTrack.LUCK -> luck
        TrainingTrack.COIN_BONUS -> coinBonus
        TrainingTrack.MAGNET -> magnet
    }.coerceIn(0, track.maxLevel)

    fun withLevel(track: TrainingTrack, level: Int): TrainingLevels {
        val safe = level.coerceIn(0, track.maxLevel)
        return when (track) {
            TrainingTrack.SPEED -> copy(speed = safe)
            TrainingTrack.JUMP -> copy(jump = safe)
            TrainingTrack.LUCK -> copy(luck = safe)
            TrainingTrack.COIN_BONUS -> copy(coinBonus = safe)
            TrainingTrack.MAGNET -> copy(magnet = safe)
        }
    }

    fun upgraded(track: TrainingTrack): TrainingLevels = withLevel(track, levelOf(track) + 1)

    fun isMaxed(track: TrainingTrack): Boolean = levelOf(track) >= track.maxLevel

    val totalLevels: Int get() = speed + jump + luck + coinBonus + magnet

    val maxTotalLevels: Int get() = TrainingTrack.entries.sumOf { it.maxLevel }
}

/**
 * Keeper level maths. XP comes from every finished run, each level grants one skill point, and
 * every training level spends one.
 */
data class KeeperProgress(val xp: Long) {
    val level: Int get() = KeeperLevels.levelForXp(xp)

    val xpIntoLevel: Long get() = xp - KeeperLevels.totalXpToReach(level)

    val xpForNextLevel: Long get() = KeeperLevels.xpForNext(level)

    val levelProgress: Float
        get() = (xpIntoLevel.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)

    val totalSkillPoints: Int get() = (level - 1).coerceAtLeast(0)

    fun skillPointsAvailable(training: TrainingLevels): Int =
        (totalSkillPoints - training.totalLevels).coerceAtLeast(0)
}

object KeeperLevels {
    const val BASE_XP = 200L
    const val STEP_XP = 120L
    const val MAX_LEVEL = 99

    fun xpForNext(level: Int): Long = BASE_XP + (level.coerceAtLeast(1) - 1) * STEP_XP

    fun totalXpToReach(level: Int): Long {
        var total = 0L
        for (current in 1 until level.coerceAtLeast(1)) total += xpForNext(current)
        return total
    }

    fun levelForXp(xp: Long): Int {
        var remaining = xp.coerceAtLeast(0L)
        var level = 1
        while (level < MAX_LEVEL && remaining >= xpForNext(level)) {
            remaining -= xpForNext(level)
            level++
        }
        return level
    }

    /** Distance, coins and dodged obstacles all pay XP; every run pays at least a little. */
    fun xpForRun(coinsCollected: Long, distanceMeters: Long, hazardsDodged: Int): Long =
        (coinsCollected / 2L + distanceMeters / 12L + hazardsDodged.toLong() * 4L)
            .coerceAtLeast(10L)
}
