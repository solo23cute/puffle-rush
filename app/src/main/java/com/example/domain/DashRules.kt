package com.example.domain

/** Dash meter and burst rules for the 3D runner. */
object DashRules {
    const val MAX = 100f
    const val COIN_GAIN = 2f
    const val BOSS_GAIN = 35f
    const val MILESTONE_GAIN = 12f
    const val MILESTONE_METERS = 250f
    const val SPEED_MULTIPLIER = 2.1f
    const val CHARGE_SECONDS = 0.9f

    fun gain(meter: Float, amount: Float): Float = (meter + amount).coerceIn(0f, MAX)

    fun isFull(meter: Float): Boolean = meter >= MAX - 0.001f

    fun spend(meter: Float): Float = if (isFull(meter)) 0f else meter

    /** A tap dash lasts 1.1 s; holding the charge up to 0.9 s stretches it to 2 s. */
    fun dashDuration(holdSeconds: Float): Float =
        1.1f + (holdSeconds / CHARGE_SECONDS).coerceIn(0f, 1f) * 0.9f
}
