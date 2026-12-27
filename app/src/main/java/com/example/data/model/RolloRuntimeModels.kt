package com.example.data.model

/**
 * Time-limited arcade boosts used by the Rollo 3D runner.
 * Durations are kept in seconds so the simulation can advance them with its frame delta.
 */
enum class ArcadePowerUpType(
    val label: String,
    val accentHex: String,
    val durationSec: Float
) {
    COIN_MAGNET("Coin Magnet", "#22D3EE", 12f),
    SPEED_SURGE("Speed Surge", "#FB923C", 8f),
    INVINCIBILITY_STAR("Invincibility Star", "#FACC15", 7f)
}

/** World events that temporarily change the run and its reward pattern. */
enum class SpecialEventType(
    val label: String,
    val accentHex: String,
    val durationSec: Float
) {
    COIN_STORM("Coin Storm", "#FACC15", 18f),
    GOLDEN_ISLAND("Golden Island", "#F59E0B", 20f),
    TREASURE_CAVE("Treasure Cave", "#A78BFA", 18f),
    CRYSTAL_RUSH("Crystal Rush", "#67E8F9", 18f),
    RAINBOW_BRIDGE("Rainbow Bridge", "#F472B6", 16f),
    MYTHIC_EGG_EVENT("Mythic Egg", "#C084FC", 14f),
    ANCIENT_SHRINE("Ancient Shrine", "#FDE68A", 16f),
    SPRITE_PORTAL("Sprite Portal", "#34D399", 12f),
    BOSS_ENCOUNTER("Boss Encounter", "#FB7185", 20f)
}

/**
 * Immutable timer state. Each tick returns a new value, which makes it safe to
 * keep inside the engine's deterministic frame update.
 */
data class TimedPowerUpState(
    val timers: Map<ArcadePowerUpType, Float> = emptyMap()
) {
    val isMagnetActive: Boolean
        get() = isActive(ArcadePowerUpType.COIN_MAGNET)

    val isInvincible: Boolean
        get() = isActive(ArcadePowerUpType.INVINCIBILITY_STAR)

    val isSpeedBoosted: Boolean
        get() = isActive(ArcadePowerUpType.SPEED_SURGE)

    val speedMultiplier: Float
        get() = if (isSpeedBoosted) 1.45f else 1f

    fun isActive(type: ArcadePowerUpType): Boolean =
        (timers[type] ?: 0f) > 0f

    fun remainingSeconds(type: ArcadePowerUpType): Float =
        (timers[type] ?: 0f).coerceAtLeast(0f)

    fun activate(type: ArcadePowerUpType): TimedPowerUpState =
        copy(timers = timers + (type to type.durationSec))

    fun tick(deltaSeconds: Float): TimedPowerUpState {
        val delta = deltaSeconds.coerceAtLeast(0f)
        val next = timers.mapNotNull { (type, remaining) ->
            val value = (remaining - delta).coerceAtLeast(0f)
            if (value > 0f) type to value else null
        }.toMap()
        return if (next == timers) this else copy(timers = next)
    }
}
