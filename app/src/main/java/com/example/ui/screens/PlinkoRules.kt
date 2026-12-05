package com.example.ui.screens

/**
 * Pure, testable rules for the Plinko mini-game: deterministic free-reward
 * gating and affordability checks for spend sinks.
 */
object PlinkoRules {
    const val FREE_REWARD_INTERVAL = 4
    const val CONSOLATION_COINS = 5L

    /** True when the given 1-based drop count earns a free pet/egg reward. */
    fun shouldGrantFreeReward(dropCount: Int): Boolean =
        dropCount > 0 && dropCount % FREE_REWARD_INTERVAL == 0

    /** True when the player can afford the given cost. */
    fun canAfford(coins: Long, cost: Long): Boolean = coins >= cost
}