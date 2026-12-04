package com.example.data.catalog

import com.example.data.model.PetRecord

/**
 * Per-family identity: a named signature trait with a small, deterministic care bonus, a home
 * biome for level affinity, and a coat-mastery reward for collecting every preset of a family.
 *
 * Kept in the catalog package so both the UI and the care pipeline can read it without the model
 * layer depending on catalog data.
 */
data class CreatureTrait(
    val speciesId: String,
    val title: String,
    val blurb: String,
    val coinBonusPercent: Long = 0L,
    val rpBonusPercent: Long = 0L,
    val xpBonusPercent: Long = 0L,
    val happinessCareBonus: Long = 0L,
    /** 100 = normal decay, 70 = hunger falls 30% slower. */
    val hungerDecayPercent: Long = 100L,
    val hygieneDecayPercent: Long = 100L,
    /** HollowBiome name, or blank when the species has no home biome. */
    val homeBiomeId: String = ""
)

object CreatureTraits {

    /** Reward for matching a level's biome with the active pet's home biome. */
    const val HOME_BIOME_BONUS_PERCENT: Long = 15L

    /** Flat coins added to a care reward for each mastered family. */
    const val MASTERY_COIN_BONUS_PER_FAMILY: Long = 1L
    const val MASTERY_COIN_BONUS_CAP: Long = 20L

    private val neutral = CreatureTrait(
        speciesId = "",
        title = "Wild Coat",
        blurb = "A sweet classic Puffle with no family trait."
    )

    private val traits: Map<String, CreatureTrait> = listOf(
        CreatureTrait(
            speciesId = "cat_puff",
            title = "Nine Lives",
            blurb = "Cats soak up 15% more XP from every care action.",
            xpBonusPercent = 15L,
            homeBiomeId = "LOLLIPOP_MEADOWS"
        ),
        CreatureTrait(
            speciesId = "dog_puff",
            title = "Loyal Heart",
            blurb = "Dogs bring home 10% more coins from care.",
            coinBonusPercent = 10L,
            homeBiomeId = "MARSHMALLOW_SKYLANDS"
        ),
        CreatureTrait(
            speciesId = "border_collie_puff",
            title = "Herding Instinct",
            blurb = "Collies earn 12% more XP and never lose the flock.",
            xpBonusPercent = 12L,
            homeBiomeId = "AURORA_TUNDRA"
        ),
        CreatureTrait(
            speciesId = "dragon_puff",
            title = "Hoard Instinct",
            blurb = "Dragons stash 12% extra coins from every care action.",
            coinBonusPercent = 12L,
            homeBiomeId = "MOLTEN_FUDGE_VOLCANO"
        ),
        CreatureTrait(
            speciesId = "crystal_puff",
            title = "Prism Focus",
            blurb = "Crystals refract 15% more Research Points.",
            rpBonusPercent = 15L,
            homeBiomeId = "CRYSTAL_CANYON"
        ),
        CreatureTrait(
            speciesId = "ghost_puff",
            title = "Playful Haunt",
            blurb = "Ghosts gain +6 happiness from every care action.",
            happinessCareBonus = 6L,
            homeBiomeId = "NEON_SWAMPS"
        ),
        CreatureTrait(
            speciesId = "raccoon_puff",
            title = "Scavenger Pockets",
            blurb = "Raccoons find 10% more coins in the couch cushions.",
            coinBonusPercent = 10L,
            homeBiomeId = "CHOCOLATE_FOREST"
        ),
        CreatureTrait(
            speciesId = "deer_puff",
            title = "Forest Calm",
            blurb = "Deer hunger falls 30% slower than other families.",
            hungerDecayPercent = 70L,
            homeBiomeId = "RAINBOW_HIGHLANDS"
        ),
        CreatureTrait(
            speciesId = "rabbit_puff",
            title = "Quick Nibble",
            blurb = "Rabbits learn 12% faster from care.",
            xpBonusPercent = 12L,
            homeBiomeId = "LOLLIPOP_MEADOWS"
        ),
        CreatureTrait(
            speciesId = "unicorn_puff",
            title = "Radiant Aura",
            blurb = "Unicorns gain +8 happiness whenever they are cared for.",
            happinessCareBonus = 8L,
            homeBiomeId = "RAINBOW_HIGHLANDS"
        ),
        CreatureTrait(
            speciesId = "alien_puff",
            title = "Cosmic Insight",
            blurb = "Aliens decode 15% more Research Points.",
            rpBonusPercent = 15L,
            homeBiomeId = "COSMIC_EXPANSE"
        ),
        CreatureTrait(
            speciesId = "snowman_puff",
            title = "Frost Preservation",
            blurb = "Snowmen hunger falls 40% slower in the warm sanctuary.",
            hungerDecayPercent = 60L,
            homeBiomeId = "FROSTING_PEAKS"
        ),
        CreatureTrait(
            speciesId = "trex_puff",
            title = "Apex Appetite",
            blurb = "T-Rexes turn every snack into 10% more coins.",
            coinBonusPercent = 10L,
            homeBiomeId = "MOLTEN_FUDGE_VOLCANO"
        ),
        CreatureTrait(
            speciesId = "triceratops_puff",
            title = "Sturdy Hide",
            blurb = "Triceratops hygiene falls 30% slower.",
            hygieneDecayPercent = 70L,
            homeBiomeId = "CHOCOLATE_FOREST"
        ),
        CreatureTrait(
            speciesId = "stegosaurus_puff",
            title = "Sun Plates",
            blurb = "Stegosaurus plates store 10% more Research Points.",
            rpBonusPercent = 10L,
            homeBiomeId = "NEON_SWAMPS"
        ),
        CreatureTrait(
            speciesId = "icon_puffle",
            title = "Showcase Sparkle",
            blurb = "The mascot earns 8% more coins just for showing up.",
            coinBonusPercent = 8L,
            homeBiomeId = "STARLIGHT_SUMMIT"
        )
    ).associateBy { it.speciesId }

    fun forSpecies(speciesId: String): CreatureTrait = traits[speciesId] ?: neutral

    fun hasTrait(speciesId: String): Boolean = speciesId in traits

    fun homeBiomeId(speciesId: String): String = forSpecies(speciesId).homeBiomeId

    fun matchesBiome(speciesId: String?, biomeName: String): Boolean {
        if (speciesId == null) return false
        val home = homeBiomeId(speciesId)
        return home.isNotEmpty() && home == biomeName
    }

    fun boostedCoins(base: Long, speciesId: String): Long =
        base + base * forSpecies(speciesId).coinBonusPercent / 100L

    fun boostedResearch(base: Long, speciesId: String): Long =
        base + base * forSpecies(speciesId).rpBonusPercent / 100L

    fun boostedXp(base: Long, speciesId: String): Long =
        base + base * forSpecies(speciesId).xpBonusPercent / 100L

    fun boostedHappiness(base: Long, speciesId: String): Long =
        base + forSpecies(speciesId).happinessCareBonus

    fun hungerDecayStep(base: Long, speciesId: String): Long =
        (base * forSpecies(speciesId).hungerDecayPercent / 100L).coerceAtLeast(1L)

    fun hygieneDecayStep(base: Long, speciesId: String): Long =
        (base * forSpecies(speciesId).hygieneDecayPercent / 100L).coerceAtLeast(1L)

    /** Level-clear coins/RP when the active pet is fighting in its home biome. */
    fun biomeRewardMultiplier(speciesId: String?, biomeName: String): Float =
        if (matchesBiome(speciesId, biomeName)) {
            1f + HOME_BIOME_BONUS_PERCENT / 100f
        } else {
            1f
        }

    /**
     * A family is mastered when its owner has hatched every coat preset of that species.
     * Coats live on pets, so mastery is derived rather than stored.
     */
    fun masteredSpecies(pets: List<PetRecord>): List<String> {
        if (pets.isEmpty()) return emptyList()
        val ownedCoatKeys = pets.map { it.effectiveBodyHex.uppercase() }.toSet()
        return SpeciesColorPresets.bySpecies().keys.filter { speciesId ->
            val presets = SpeciesColorPresets.forSpecies(speciesId)
            presets.isNotEmpty() && presets.all { it.hex.uppercase() in ownedCoatKeys }
        }
    }

    /** The single mastery rule: flat coins per mastered family, shared by every reward path. */
    fun masteryCoinBonus(pets: List<PetRecord>): Long =
        (masteredSpecies(pets).size * MASTERY_COIN_BONUS_PER_FAMILY).coerceAtMost(MASTERY_COIN_BONUS_CAP)

    /** Coins for a care action: family trait bonus plus [masteryCoinBonus]. */
    fun careCoins(base: Long, pets: List<PetRecord>, speciesId: String): Long =
        boostedCoins(base, speciesId) + masteryCoinBonus(pets)
}
