package com.example.data.model

import kotlin.random.Random

/**
 * Lightweight egg-hatching model for the Sprite Puffle Rush collection loop.
 * Tiers mirror the Sprite Puffle Rush design: higher tiers cost more and roll
 * rarer pets, with a small chance to upgrade into the next tier.
 */
enum class SpriteEggTier(
    val label: String,
    val costCoins: Long,
    val costGems: Long
) {
    COMMON("Common Egg", 100L, 0L),
    RARE("Rare Egg", 500L, 5L),
    EPIC("Epic Egg", 2_000L, 25L),
    LEGENDARY("Legendary Egg", 10_000L, 100L),
    MYTHIC("Mythic Egg", 50_000L, 500L),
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
        SpritePet("grass_puffle", "Grass Puffle", SpriteEggTier.COMMON, "Coin +5%", "#4ADE80"),
        SpritePet("sky_puffle", "Sky Puffle", SpriteEggTier.COMMON, "Speed +3%", "#7DD3FC"),
        SpritePet("forest_puffle", "Forest Puffle", SpriteEggTier.COMMON, "XP +5%", "#22C55E"),
        SpritePet("crystal_puffle", "Crystal Puffle", SpriteEggTier.RARE, "Gem +10%", "#A5F3FC"),
        SpritePet("candy_puffle", "Candy Puffle", SpriteEggTier.RARE, "Coin +15%", "#F9A8D4"),
        SpritePet("water_puffle", "Water Puffle", SpriteEggTier.RARE, "Shield +10%", "#38BDF8"),
        SpritePet("dragon_puffle", "Dragon Puffle", SpriteEggTier.EPIC, "Boost +20%", "#F97316"),
        SpritePet("lightning_puffle", "Lightning Puffle", SpriteEggTier.EPIC, "Speed +20%", "#FACC15"),
        SpritePet("shadow_puffle", "Shadow Puffle", SpriteEggTier.EPIC, "Luck +20%", "#6B7280"),
        SpritePet("galaxy_puffle", "Galaxy Puffle", SpriteEggTier.LEGENDARY, "All stats +25%", "#8B5CF6"),
        SpritePet("divine_puffle", "Divine Puffle", SpriteEggTier.LEGENDARY, "Coin +50%", "#FDE047"),
        SpritePet("rainbow_puffle", "Rainbow Puffle", SpriteEggTier.LEGENDARY, "Gem +50%", "#F472B6"),
        SpritePet("cosmic_puffle", "Cosmic Puffle", SpriteEggTier.MYTHIC, "Score x2", "#C084FC"),
        SpritePet("celestial_puffle", "Celestial Puffle", SpriteEggTier.MYTHIC, "Invincibility +5s", "#E0E7FF"),
        SpritePet("ancient_spirit_puffle", "Ancient Spirit Puffle", SpriteEggTier.MYTHIC, "All stats +50%", "#A78BFA"),
        SpritePet("void_emperor_puffle", "Void Emperor Puffle", SpriteEggTier.SECRET, "Cosmic aura", "#1F2937"),
        SpritePet("ultra_nova_puffle", "Ultra Nova Puffle", SpriteEggTier.SECRET, "Nova burst", "#FB7185"),
        SpritePet("omega_puffle", "Omega Puffle", SpriteEggTier.SECRET, "Omega power", "#22D3EE")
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
    /**
     * Chance to upgrade the selected tier into the next one. Higher tiers have
     * a smaller upgrade chance. Secret eggs never upgrade.
     */
    fun rollTier(selected: SpriteEggTier, rng: Random = Random.Default): SpriteEggTier {
        val upgradeChance = when (selected) {
            SpriteEggTier.COMMON -> 0.12
            SpriteEggTier.RARE -> 0.08
            SpriteEggTier.EPIC -> 0.05
            SpriteEggTier.LEGENDARY -> 0.03
            SpriteEggTier.MYTHIC -> 0.01
            SpriteEggTier.SECRET -> 0.0
        }
        val next = selected.next()
        return if (next != null && rng.nextDouble() < upgradeChance) next else selected
    }
}
