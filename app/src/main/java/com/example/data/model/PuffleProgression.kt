package com.example.data.model

/**
 * Collection rarities, ordered from the everyday Puffles to the secret ones.
 * The colour is the single source of truth for every rarity badge in the UI.
 */
enum class PuffleRarity(
    val label: String,
    val tier: Int,
    val accentHex: String,
    val glowHex: String
) {
    COMMON("Common", 0, "#94A3B8", "#CBD5E1"),
    UNCOMMON("Uncommon", 1, "#34D399", "#6EE7B7"),
    RARE("Rare", 2, "#38BDF8", "#7DD3FC"),
    EPIC("Epic", 3, "#A855F7", "#D8B4FE"),
    LEGENDARY("Legendary", 4, "#FACC15", "#FDE047"),
    MYTHIC("Mythic", 5, "#F87171", "#FCA5A5"),
    DIVINE("Divine", 6, "#F0ABFC", "#F5D0FE"),
    SECRET("Secret", 7, "#22D3EE", "#A5F3FC");

    /** Divine and Secret badges use a moving rainbow face instead of a flat colour. */
    val isRainbow: Boolean get() = this == DIVINE || this == SECRET

    companion object {
        fun fromTier(tier: Int): PuffleRarity =
            entries.firstOrNull { it.tier == tier } ?: COMMON

        fun maxOf(a: PuffleRarity, b: PuffleRarity): PuffleRarity =
            if (a.tier >= b.tier) a else b

        /** Maps the older string labels (from [com.example.data.catalog.GameCatalog]) onto tiers. */
        fun fromLabel(label: String?): PuffleRarity = when (label) {
            "Uncommon" -> UNCOMMON
            "Rare" -> RARE
            "Epic" -> EPIC
            "Legendary" -> LEGENDARY
            "Mythic" -> MYTHIC
            "Divine", "Creator-Class" -> DIVINE
            "Secret" -> SECRET
            else -> COMMON
        }
    }
}

/** One labelled stat line, ready to draw as a bar. */
data class PuffleStatLine(
    val key: String,
    val label: String,
    val value: Int,
    val max: Int,
    val suffix: String = ""
)

/**
 * The thirteen stats every Puffle rolls with. Core stats are 0-100; coin and XP
 * bonuses are percentages and can exceed 100 on the top rarities.
 */
data class PuffleStats(
    val speed: Int,
    val jump: Int,
    val dash: Int,
    val luck: Int,
    val coinBonus: Int,
    val xpBonus: Int,
    val itemFind: Int,
    val criticalRush: Int,
    val magnetStrength: Int,
    val defense: Int,
    val energy: Int,
    val glideTime: Int,
    val boostDuration: Int
) {
    /** A single "how strong is this Puffle" number for sorting and badges. */
    val power: Int
        get() = (speed + jump + dash + luck + itemFind + criticalRush +
            magnetStrength + defense + energy + glideTime + boostDuration) / 11

    val lines: List<PuffleStatLine>
        get() = listOf(
            PuffleStatLine("speed", "Speed", speed, MAX_STAT),
            PuffleStatLine("jump", "Jump", jump, MAX_STAT),
            PuffleStatLine("dash", "Dash", dash, MAX_STAT),
            PuffleStatLine("luck", "Luck", luck, MAX_STAT),
            PuffleStatLine("coinBonus", "Coin bonus", coinBonus, MAX_BONUS, "%"),
            PuffleStatLine("xpBonus", "XP bonus", xpBonus, MAX_BONUS, "%"),
            PuffleStatLine("itemFind", "Item find", itemFind, MAX_STAT),
            PuffleStatLine("criticalRush", "Critical rush", criticalRush, MAX_STAT),
            PuffleStatLine("magnetStrength", "Magnet", magnetStrength, MAX_STAT),
            PuffleStatLine("defense", "Defense", defense, MAX_STAT),
            PuffleStatLine("energy", "Energy", energy, MAX_STAT),
            PuffleStatLine("glideTime", "Glide", glideTime, MAX_STAT),
            PuffleStatLine("boostDuration", "Boost", boostDuration, MAX_STAT)
        )

    companion object {
        const val MIN_STAT = 5
        const val MAX_STAT = 100
        const val MAX_BONUS = 150

        fun core(value: Int): Int = value.coerceIn(MIN_STAT, MAX_STAT)

        fun bonus(value: Int): Int = value.coerceIn(0, MAX_BONUS)
    }
}
