package com.example.domain

/**
 * One date-seeded reward modifier per day, so every keeper rolls the same daily challenge
 * without needing a server or a connection.
 */
enum class DailyModifier(
    val title: String,
    val blurb: String,
    val scoreMultiplier: Float,
    val coinMultiplier: Float
) {
    SCORE_STORM(
        title = "Score Storm",
        blurb = "every score reward pays 1.5x today",
        scoreMultiplier = 1.5f,
        coinMultiplier = 1f
    ),
    GOLDEN_HOUR(
        title = "Golden Hour",
        blurb = "every coin reward pays 2x today",
        scoreMultiplier = 1f,
        coinMultiplier = 2f
    ),
    TREASURE_TIDE(
        title = "Treasure Tide",
        blurb = "score and coins both pay 1.25x today",
        scoreMultiplier = 1.25f,
        coinMultiplier = 1.25f
    );

    companion object {
        /** Wraps around so the challenge rotates forever, including for negative day numbers. */
        fun forDay(day: Long): DailyModifier {
            val size = entries.size
            val index = ((day % size) + size) % size
            return entries[index.toInt()]
        }
    }
}

/**
 * Deterministic daily-challenge calendar. Day 0 is the Unix epoch (UTC).
 */
object DailyChallenge {
    const val MILLIS_PER_DAY = 86_400_000L

    fun dayFor(epochMillis: Long): Long = Math.floorDiv(epochMillis, MILLIS_PER_DAY)

    fun todayDay(nowMillis: Long = System.currentTimeMillis()): Long = dayFor(nowMillis)
}
