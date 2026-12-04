package com.example.domain

import kotlin.math.max
import kotlin.random.Random

/**
 * Temporary buffs that spawn as collectible orbs during Rollo Rush runs.
 * Unlike Power Juices (which the keeper equips before a run), these are picked up mid-run
 * and expire on their own timer.
 */
enum class PowerUpKind(
    val label: String,
    val hudLabel: String,
    val shortEffect: String,
    val durationSeconds: Float,
    val accentHex: String
) {
    SPEED_SURGE(
        label = "Speed Surge",
        hudLabel = "SPEED",
        shortEffect = "Roll speed +60% while the surge lasts",
        durationSeconds = 6f,
        accentHex = "#FB7185"
    ),
    COIN_MAGNET(
        label = "Coin Magnet",
        hudLabel = "MAGNET",
        shortEffect = "Coins and gems fly straight into your Puffle",
        durationSeconds = 8f,
        accentHex = "#FACC15"
    ),
    STAR_SHIELD(
        label = "Star Shield",
        hudLabel = "SHIELD",
        shortEffect = "Obstacles smash apart instead of ending the run",
        durationSeconds = 5f,
        accentHex = "#22D3EE"
    ),
    SCORE_PRISM(
        label = "Score Prism",
        hudLabel = "2X",
        shortEffect = "All score rewards double: rings, capsules, slides, smashes & gates",
        durationSeconds = 7f,
        accentHex = "#A855F7"
    ),
    SUPER_BOUNCE(
        label = "Super Bounce",
        hudLabel = "BOUNCE",
        shortEffect = "Higher jumps and floaty air time",
        durationSeconds = 7f,
        accentHex = "#34D399"
    ),
    GOLD_RUSH(
        label = "Gold Rush",
        hudLabel = "GOLD",
        shortEffect = "All coin rewards double: rings, capsules, slides & gate bonuses",
        durationSeconds = 7f,
        accentHex = "#F97316"
    )
}

data class PowerUpSpawn(
    val kind: PowerUpKind,
    val normX: Float,
    val heightPx: Float,
    val atDistanceMeters: Long
)

/**
 * Distance-driven spawn cadence for power-up orbs. The first orb appears after
 * [firstSpawnMeters], then roughly every [minGapMeters]..[maxGapMeters] meters after that so the
 * player never gets a wall of buffs or a long buff-less stretch.
 *
 * Kinds are drawn from a shuffled bag containing every kind, so with one shared cadence
 * each buff type is guaranteed to appear before any kind repeats.
 */
class PowerUpSpawner(
    private val random: Random = Random.Default,
    private val firstSpawnMeters: Long = FIRST_SPAWN_METERS,
    private val minGapMeters: Long = MIN_GAP_METERS,
    private val maxGapMeters: Long = MAX_GAP_METERS
) {
    companion object {
        const val FIRST_SPAWN_METERS = 100L
        const val MIN_GAP_METERS = 210L
        const val MAX_GAP_METERS = 300L
    }

    private val bag = mutableListOf<PowerUpKind>()
    init {
        require(minGapMeters > 0L) { "minGapMeters must be positive" }
        require(maxGapMeters >= minGapMeters) { "maxGapMeters must be >= minGapMeters" }
        require(firstSpawnMeters >= 0L) { "firstSpawnMeters must be non-negative" }
    }

    var nextSpawnDistanceMeters: Long = firstSpawnMeters
        private set

    var spawnedCount: Int = 0
        private set

    fun reset() {
        nextSpawnDistanceMeters = firstSpawnMeters
        spawnedCount = 0
        bag.clear()
    }

    private fun nextKind(): PowerUpKind {
        if (bag.isEmpty()) {
            bag.addAll(PowerUpKind.entries)
            bag.shuffle(random)
        }
        return bag.removeAt(bag.lastIndex)
    }

    /**
     * Returns the orb to spawn once the run has covered enough distance, or null.
     * Safe to call every frame: it only fires when the next spawn threshold is crossed.
     */
    fun poll(distanceMeters: Long): PowerUpSpawn? {
        if (distanceMeters < nextSpawnDistanceMeters) return null
        val spawn = PowerUpSpawn(
            kind = nextKind(),
            normX = 1.08f + random.nextFloat() * 0.08f,
            heightPx = 70f + random.nextFloat() * 90f,
            atDistanceMeters = nextSpawnDistanceMeters
        )
        spawnedCount++
        nextSpawnDistanceMeters += minGapMeters + random.nextLong(maxGapMeters - minGapMeters + 1L)
        return spawn
    }
}

/**
 * Immutable countdown state for all active power-ups. Ticking returns a new value so the
 * caller can hold it in Compose state and recompose the HUD.
 */
data class PowerUpTimers(
    private val remaining: Map<PowerUpKind, Float> = emptyMap()
) {
    val activeKinds: List<PowerUpKind>
        get() = PowerUpKind.entries.filter { isActive(it) }

    fun isActive(kind: PowerUpKind): Boolean = remainingSeconds(kind) > 0f

    fun remainingSeconds(kind: PowerUpKind): Float = (remaining[kind] ?: 0f).coerceAtLeast(0f)

    /** Starts [kind], or refreshes it to a full [durationSeconds] if it is already running. */
    fun activate(kind: PowerUpKind, durationSeconds: Float = kind.durationSeconds): PowerUpTimers {
        if (durationSeconds <= 0f) return this
        return copy(remaining = remaining + (kind to max(remainingSeconds(kind), durationSeconds)))
    }

    /** Advances every timer by [dtSeconds], dropping any that reached zero. */
    fun tick(dtSeconds: Float): PowerUpTimers {
        if (remaining.isEmpty() || dtSeconds <= 0f) return this
        val next = remaining
            .mapValues { (_, seconds) -> seconds - dtSeconds }
            .filterValues { it > 0f }
        return if (next.isEmpty()) PowerUpTimers() else copy(remaining = next)
    }
}

/** Everything the coin magnet buff changes while it is running. */
data class CoinMagnetProfile(
    val rangeX: Float,
    val rangeY: Float,
    val pullRate: Float
)

/** Tunable numbers for how the temporary buffs change run physics. */
object PowerUpEffects {
    const val SPEED_MULTIPLIER = 1.6f
    const val COIN_MAGNET_RANGE_X = 0.32f
    const val COIN_MAGNET_RANGE_Y = 175f
    const val COIN_MAGNET_PULL_RATE = 13f
    const val INVINCIBLE_SMASH_SCORE = 90L
    const val REWARD_MULTIPLIER = 2L
    private val REWARD_KINDS = setOf(PowerUpKind.SCORE_PRISM, PowerUpKind.GOLD_RUSH)
    const val SUPER_BOUNCE_JUMP_MULTIPLIER = 1.35f
    const val SUPER_BOUNCE_GRAVITY_MULTIPLIER = 0.55f

    fun speedMultiplier(timers: PowerUpTimers): Float =
        if (timers.isActive(PowerUpKind.SPEED_SURGE)) SPEED_MULTIPLIER else 1f

    /** Null when the magnet buff is not running, so callers have a single source of truth. */
    fun coinMagnetProfile(timers: PowerUpTimers): CoinMagnetProfile? =
        if (timers.isActive(PowerUpKind.COIN_MAGNET)) {
            CoinMagnetProfile(COIN_MAGNET_RANGE_X, COIN_MAGNET_RANGE_Y, COIN_MAGNET_PULL_RATE)
        } else {
            null
        }

    fun isInvincible(timers: PowerUpTimers): Boolean = timers.isActive(PowerUpKind.STAR_SHIELD)

    /**
     * The single reward-multiplier path shared by both reward orbs. Score Prism doubles every
     * score award and Gold Rush doubles every coin award, but neither touches the other's payout.
     */
    fun rewardMultiplier(timers: PowerUpTimers, kind: PowerUpKind): Long =
        if (kind in REWARD_KINDS && timers.isActive(kind)) REWARD_MULTIPLIER else 1L

    /** Applies the Score Prism buff to any base score award, whatever its source. */
    fun scoreAward(baseScore: Long, timers: PowerUpTimers): Long =
        baseScore * rewardMultiplier(timers, PowerUpKind.SCORE_PRISM)

    /** Applies the Gold Rush buff to any base coin award, whatever its source. */
    fun coinAward(baseCoins: Long, timers: PowerUpTimers): Long =
        baseCoins * rewardMultiplier(timers, PowerUpKind.GOLD_RUSH)

    fun jumpMultiplier(timers: PowerUpTimers): Float =
        if (timers.isActive(PowerUpKind.SUPER_BOUNCE)) SUPER_BOUNCE_JUMP_MULTIPLIER else 1f

    fun gravityMultiplier(timers: PowerUpTimers): Float =
        if (timers.isActive(PowerUpKind.SUPER_BOUNCE)) SUPER_BOUNCE_GRAVITY_MULTIPLIER else 1f
}
