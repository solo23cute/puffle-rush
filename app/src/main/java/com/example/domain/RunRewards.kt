package com.example.domain

/**
 * Coin payout for a finished run: what the Puffle picked up plus a distance bonus, so a long
 * clean run always pays even when the coin trails are missed.
 */
object RunRewards {
    /** One bonus coin for every ten metres rolled. */
    const val DISTANCE_METERS_PER_BONUS_COIN = 10L

    /** Even a very short run pays something. */
    const val MIN_RUN_COINS = 12L

    fun distanceBonusCoins(distanceMeters: Long): Long =
        distanceMeters.coerceAtLeast(0L) / DISTANCE_METERS_PER_BONUS_COIN

    fun coinsEarned(coinsCollected: Long, distanceMeters: Long): Long =
        (coinsCollected.coerceAtLeast(0L) + distanceBonusCoins(distanceMeters))
            .coerceAtLeast(MIN_RUN_COINS)
}
