package com.example.domain

/**
 * Cosmetic rolling trails the keeper can switch between before a run.
 * Ordered from the classic spectrum to single-hue styles, each unlocked by a career best distance.
 */
enum class TrailStyle(
    val label: String,
    val colorHexes: List<String>,
    val unlockDistanceMeters: Long
) {
    SPECTRUM(
        "Spectrum",
        listOf("#FB7185", "#FACC15", "#34D399", "#22D3EE", "#A855F7"),
        unlockDistanceMeters = 0L
    ),
    COMET(
        "Comet",
        listOf("#FEF9C3", "#FDE047", "#F59E0B", "#B45309"),
        unlockDistanceMeters = 200L
    ),
    FROST(
        "Frost",
        listOf("#F0F9FF", "#BAE6FD", "#7DD3FC", "#38BDF8"),
        unlockDistanceMeters = 400L
    ),
    EMBER(
        "Ember",
        listOf("#FEF08A", "#FB923C", "#F43F5E", "#7F1D1D"),
        unlockDistanceMeters = 600L
    ),
    SAKURA(
        "Sakura",
        listOf("#FCE7F3", "#F9A8D4", "#F472B6", "#C084FC"),
        unlockDistanceMeters = 900L
    ),
    TOXIC(
        "Toxic",
        listOf("#ECFCCB", "#A3E635", "#4ADE80", "#0D9488"),
        unlockDistanceMeters = 1200L
    ),
    COSMIC(
        "Cosmic",
        listOf("#EDE9FE", "#C4B5FD", "#818CF8", "#4338CA"),
        unlockDistanceMeters = 1500L
    );

    fun isUnlocked(bestDistanceMeters: Long): Boolean = bestDistanceMeters >= unlockDistanceMeters

    companion object {
        fun fromName(raw: String?): TrailStyle =
            entries.firstOrNull { it.name == raw } ?: SPECTRUM
    }
}
