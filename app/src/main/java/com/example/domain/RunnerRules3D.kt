package com.example.domain

/** Pure slide, blade and combo rules for the 3D runner, kept out of the composable so they can be tested. */
object RunnerRules3D {
    const val SLIDE_SECONDS = 0.6f
    const val BLADE_CLEAR_HEIGHT = 1.3f
    const val COMBO_WINDOW = 2.4f
    const val COMBO_STEP = 10
    const val MAX_COMBO_MULTIPLIER = 5L

    fun slideTimerAfter(timer: Float, dt: Float): Float = (timer - dt).coerceAtLeast(0f)

    /** Sliding from the ground keeps the current fall speed; sliding in the air slams the Puffle down. */
    fun slideFallVelocity(playerY: Float, velY: Float): Float = if (playerY > 0.05f) -18f else velY

    /** A blade is cleared by sliding or by jumping above it. */
    fun bladeHits(sliding: Float, playerY: Float): Boolean =
        sliding <= 0.02f && playerY < BLADE_CLEAR_HEIGHT

    fun comboMultiplier(combo: Int): Long =
        (1L + combo / COMBO_STEP).coerceAtMost(MAX_COMBO_MULTIPLIER)

    fun comboTimerAfter(timer: Float, dt: Float): Float = (timer - dt).coerceAtLeast(0f)

    fun comboAfterPickup(combo: Int): Int = combo + 1

    fun comboAfterDamage(): Int = 0
}
