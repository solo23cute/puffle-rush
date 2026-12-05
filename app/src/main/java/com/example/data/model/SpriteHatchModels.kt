package com.example.data.model

import kotlin.random.Random

/**
 * Egg tiers for the Sprite Puffle Rush collection loop, matching the design spec.
 * Higher tiers cost more and roll rarer pets, with a small chance to upgrade
 * into the next tier.
 */
enum class SpriteEggTier(
    val label: String,
    val costCoins: Long,
    val costGems: Long
) {
    MEADOW("Meadow Egg", 100L, 0L),
    FOREST("Forest Egg", 500L, 5L),
    CRYSTAL("Crystal Egg", 2_000L, 25L),
    CANDY("Candy Egg", 5_000L, 50L),
    GALAXY("Galaxy Egg", 10_000L, 100L),
    DIVINE("Divine Egg", 25_000L, 250L),
    SECRET("Secret Egg", 0L, 1_000L);

    fun next(): SpriteEggTier? = entries.getOrNull(ordinal + 1)
}

data class SpritePet(
    val id: String,
    val name: String,
    val tier: SpriteEggTier,
    val bonus: String,
    val colorHex: String
)

object SpritePetRoster {
    val pets: List<SpritePet> = listOf(
        // Meadow Egg
        SpritePet("leaf_puffle", "Leaf Puffle", SpriteEggTier.MEADOW, "Coin +5%", "#4ADE80"),
        SpritePet("grass_puffle", "Grass Puffle", SpriteEggTier.MEADOW, "Speed +3%", "#22C55E"),
        SpritePet("bloom_puffle", "Bloom Puffle", SpriteEggTier.MEADOW, "XP +5%", "#86EFAC"),
        // Forest Egg
        SpritePet("acorn_puffle", "Acorn Puffle", SpriteEggTier.FOREST, "Coin +10%", "#8B5E3C"),
        SpritePet("pine_puffle", "Pine Puffle", SpriteEggTier.FOREST, "Shield +10%", "#16A34A"),
        SpritePet("fairy_puffle", "Fairy Puffle", SpriteEggTier.FOREST, "Luck +10%", "#C4B5FD"),
        // Crystal Egg
        SpritePet("crystal_puffle", "Crystal Puffle", SpriteEggTier.CRYSTAL, "Gem +10%", "#A5F3FC"),
        SpritePet("diamond_puffle", "Diamond Puffle", SpriteEggTier.CRYSTAL, "Coin +15%", "#E0F2FE"),
        SpritePet("prism_puffle", "Prism Puffle", SpriteEggTier.CRYSTAL, "Score +15%", "#F9A8D4"),
        // Candy Egg
        SpritePet("candy_puffle", "Candy Puffle", SpriteEggTier.CANDY, "Coin +20%", "#F9A8D4"),
        SpritePet("gumdrop_puffle", "Gumdrop Puffle", SpriteEggTier.CANDY, "Speed +15%", "#FB7185"),
        SpritePet("lollipop_puffle", "Lollipop Puffle", SpriteEggTier.CANDY, "Gem +20%", "#FDE047"),
        // Galaxy Egg
        SpritePet("star_puffle", "Star Puffle", SpriteEggTier.GALAXY, "All stats +20%", "#FDE047"),
        SpritePet("nebula_puffle", "Nebula Puffle", SpriteEggTier.GALAXY, "Score x2", "#8B5CF6"),
        SpritePet("cosmic_puffle", "Cosmic Puffle", SpriteEggTier.GALAXY, "Boost +25%", "#C084FC"),
        // Divine Egg
        SpritePet("angel_puffle", "Angel Puffle", SpriteEggTier.DIVINE, "Invincibility +5s", "#E0E7FF"),
        SpritePet("celestial_puffle", "Celestial Puffle", SpriteEggTier.DIVINE, "Coin +50%", "#FDE047"),
        SpritePet("sunlight_puffle", "Sunlight Puffle", SpriteEggTier.DIVINE, "All stats +50%", "#FDBA74"),
        // Secret Egg
        SpritePet("void_puffle", "Void Puffle", SpriteEggTier.SECRET, "Cosmic aura", "#1F2937"),
        SpritePet("omega_puffle", "Omega Puffle", SpriteEggTier.SECRET, "Omega power", "#22D3EE"),
        SpritePet("creator_puffle", "Creator Puffle", SpriteEggTier.SECRET, "Creator spark", "#F472B6")
    )

    fun forTier(tier: SpriteEggTier): List<SpritePet> =
        pets.filter { it.tier == tier }

    fun hatch(tier: SpriteEggTier, rng: Random = Random.Default): SpritePet {
        val rolledTier = SpriteHatchOdds.rollTier(tier, rng)
        val pool = forTier(rolledTier).ifEmpty { forTier(tier) }
        return pool.random(rng)
    }
}

object SpriteHatchOdds {
    fun rollTier(selected: SpriteEggTier, rng: Random = Random.Default): SpriteEggTier {
        val upgradeChance = when (selected) {
            SpriteEggTier.MEADOW -> 0.12
            SpriteEggTier.FOREST -> 0.08
            SpriteEggTier.CRYSTAL -> 0.05
            SpriteEggTier.CANDY -> 0.04
            SpriteEggTier.GALAXY -> 0.03
            SpriteEggTier.DIVINE -> 0.02
            SpriteEggTier.SECRET -> 0.0
        }
        val next = selected.next()
        return if (next != null && rng.nextDouble() < upgradeChance) next else selected
    }
}