package com.example.domain

/**
 * Cosmetic rolling trails the keeper can switch between before a run.
 * Ordered from the classic spectrum to single-hue styles, each unlocked by a career best distance.
 */
enum class TrailStyle(
    val label: String,
    val colorHexes: List<String>,
    val unlockDistanceMeters: Long,
    val description: String,
    val coinCost: Long,
    val wardrobeId: String
) {
    AURORA_STREAM(
        "Aurora Stream",
        listOf("#A7F3D0", "#67E8F9", "#C4B5FD", "#F0ABFC"),
        unlockDistanceMeters = 0L,
        description = "A flowing aurora ribbon with soft shifting colors.",
        coinCost = 0L,
        wardrobeId = "trail_aurora_stream"
    ),
    SPECTRUM(
        "Spectrum",
        listOf("#FB7185", "#FACC15", "#34D399", "#22D3EE", "#A855F7"),
        unlockDistanceMeters = 0L,
        description = "A bright rainbow ribbon for every realm.",
        coinCost = 0L,
        wardrobeId = "trail_spectrum"
    ),
    COMET(
        "Comet",
        listOf("#FEF9C3", "#FDE047", "#F59E0B", "#B45309"),
        unlockDistanceMeters = 200L,
        description = "A warm comet tail with golden sparks.",
        coinCost = 100L,
        wardrobeId = "trail_comet"
    ),
    FROST(
        "Frost",
        listOf("#F0F9FF", "#BAE6FD", "#7DD3FC", "#38BDF8"),
        unlockDistanceMeters = 400L,
        description = "A cool icy ribbon with frosted shimmer.",
        coinCost = 150L,
        wardrobeId = "trail_frost"
    ),
    EMBER(
        "Ember",
        listOf("#FEF08A", "#FB923C", "#F43F5E", "#7F1D1D"),
        unlockDistanceMeters = 600L,
        description = "A fiery orange trail with ember glow.",
        coinCost = 200L,
        wardrobeId = "trail_ember"
    ),
    SAKURA(
        "Sakura",
        listOf("#FCE7F3", "#F9A8D4", "#F472B6", "#C084FC"),
        unlockDistanceMeters = 900L,
        description = "Soft pink petals swirl behind your Puffle.",
        coinCost = 250L,
        wardrobeId = "trail_sakura"
    ),
    TOXIC(
        "Toxic",
        listOf("#ECFCCB", "#A3E635", "#4ADE80", "#0D9488"),
        unlockDistanceMeters = 1200L,
        description = "A neon green trail with a toxic glow.",
        coinCost = 300L,
        wardrobeId = "trail_toxic"
    ),
    COSMIC(
        "Cosmic",
        listOf("#EDE9FE", "#C4B5FD", "#818CF8", "#4338CA"),
        unlockDistanceMeters = 1500L,
        description = "A cosmic ribbon dusted with starlight.",
        coinCost = 400L,
        wardrobeId = "trail_cosmic"
    );

    fun isUnlocked(bestDistanceMeters: Long): Boolean = bestDistanceMeters >= unlockDistanceMeters

    companion object {
        fun fromName(raw: String?): TrailStyle =
            entries.firstOrNull { it.name == raw } ?: SPECTRUM
    }
}
