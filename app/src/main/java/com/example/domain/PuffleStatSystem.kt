package com.example.domain

import com.example.data.catalog.GameCatalog
import com.example.data.catalog.SpeciesDefinition
import com.example.data.model.FinishStyle
import com.example.data.model.LineageType
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PuffleRarity
import com.example.data.model.PuffleStats
import com.example.data.model.TrainingLevels
import com.example.data.model.TrainingTrack
import kotlin.math.roundToInt

/**
 * Turns a species + whatever the player has done to it into the thirteen stats the UI and the
 * runner use. Everything is deterministic: the same Puffle always rolls the same numbers, and a
 * rarer Puffle is never weaker than a common one on average.
 */
object PuffleStatSystem {

    private const val BASE = 34
    private const val PER_TIER = 5

    /** Element archetypes: small, readable deltas so two puffles of one rarity still feel different. */
    private data class ElementProfile(
        val speed: Int = 0,
        val jump: Int = 0,
        val dash: Int = 0,
        val luck: Int = 0,
        val coinBonus: Int = 0,
        val xpBonus: Int = 0,
        val itemFind: Int = 0,
        val criticalRush: Int = 0,
        val magnetStrength: Int = 0,
        val defense: Int = 0,
        val energy: Int = 0,
        val glideTime: Int = 0,
        val boostDuration: Int = 0
    )

    private val elements: Map<String, ElementProfile> = mapOf(
        "Ice" to ElementProfile(speed = 2, jump = 4, defense = 8, glideTime = 6),
        "Fire" to ElementProfile(speed = 8, jump = 2, dash = 10, defense = -4, boostDuration = 7),
        "Water" to ElementProfile(speed = 2, magnetStrength = 8, glideTime = 8, energy = 6),
        "Candy" to ElementProfile(luck = 10, coinBonus = 18, criticalRush = 4, defense = -2),
        "Earth" to ElementProfile(jump = 2, defense = 10, energy = 8, speed = -2),
        "Radiation" to ElementProfile(speed = 4, criticalRush = 12, itemFind = 6, defense = -4),
        "Crystal" to ElementProfile(luck = 4, itemFind = 10, defense = 8),
        "Lightning" to ElementProfile(speed = 10, jump = 2, dash = 8, criticalRush = 6),
        "Nature" to ElementProfile(defense = 6, energy = 10, itemFind = 6),
        "Shadow" to ElementProfile(luck = 4, coinBonus = 6, itemFind = 8, criticalRush = 8),
        "Cosmic" to ElementProfile(luck = 8, xpBonus = 16, magnetStrength = 4, glideTime = 4),
        "Light" to ElementProfile(luck = 6, xpBonus = 12, criticalRush = 6),
        "Creation" to ElementProfile(
            speed = 6, jump = 6, dash = 6, luck = 6, itemFind = 6, criticalRush = 6,
            magnetStrength = 6, defense = 6, energy = 6, glideTime = 6, boostDuration = 6
        )
    )

    /** Species rarity is a pure function of how deep in the catalog it sits. */
    fun rarityOf(species: SpeciesDefinition): PuffleRarity = when {
        species.eggCostCoins >= 700L -> PuffleRarity.DIVINE
        species.eggCostCoins >= 500L -> PuffleRarity.MYTHIC
        species.eggCostCoins >= 340L -> PuffleRarity.LEGENDARY
        species.eggCostCoins >= 260L -> PuffleRarity.EPIC
        species.eggCostCoins >= 200L -> PuffleRarity.RARE
        species.eggCostCoins >= 150L -> PuffleRarity.UNCOMMON
        else -> PuffleRarity.COMMON
    }

    fun speciesRarity(speciesId: String): PuffleRarity = rarityOf(GameCatalog.getSpecies(speciesId))

    /**
     * A Puffle's own rarity: its species floor raised by lineage, finish, mutations and any rare
     * mutation, which is exactly what the older rarity label reported.
     */
    fun rarityOf(pet: PetRecord): PuffleRarity {
        val label = GameCatalog.computeRarityLabel(
            lineageType = pet.lineageType,
            finish = pet.finishEnum,
            mutationCount = pet.physicalMutations.size,
            hasRareMutation = pet.rareMutationId != null
        )
        return PuffleRarity.maxOf(speciesRarity(pet.speciesId), PuffleRarity.fromLabel(label))
    }

    fun statsForSpecies(
        species: SpeciesDefinition,
        rarity: PuffleRarity = rarityOf(species)
    ): PuffleStats {
        val base = BASE + rarity.tier * PER_TIER
        val e = elements[species.element] ?: ElementProfile()
        return PuffleStats(
            speed = PuffleStats.core(base + 4 + e.speed),
            jump = PuffleStats.core(base + 2 + e.jump),
            dash = PuffleStats.core(base + e.dash),
            luck = PuffleStats.core(base - 6 + e.luck),
            coinBonus = PuffleStats.bonus(10 + rarity.tier * 8 + e.coinBonus),
            xpBonus = PuffleStats.bonus(8 + rarity.tier * 6 + e.xpBonus),
            itemFind = PuffleStats.core(base - 4 + e.itemFind),
            criticalRush = PuffleStats.core(base - 6 + e.criticalRush),
            magnetStrength = PuffleStats.core(base - 2 + e.magnetStrength),
            defense = PuffleStats.core(base + e.defense),
            energy = PuffleStats.core(base + 2 + e.energy),
            glideTime = PuffleStats.core(base - 4 + e.glideTime),
            boostDuration = PuffleStats.core(base - 2 + e.boostDuration)
        )
    }

    fun statsFor(
        pet: PetRecord,
        training: TrainingLevels = TrainingLevels()
    ): PuffleStats = statsForSpecies(
        species = GameCatalog.getSpecies(pet.speciesId),
        rarity = rarityOf(pet)
    ).plus(finishBonus(pet.finishEnum))
        .plus(abilityBonus(pet.abilityEnums))
        .plus(mutationBonus(pet.physicalMutations.size, pet.rareMutationId != null))
        .plus(lineageBonus(pet.lineageEnum))
        .plus(trainingBonus(training))

    /** Keeper training raises every Puffle, so it is added after the pet's own bonuses. */
    private fun trainingBonus(training: TrainingLevels): Bonus = Bonus(
        speed = training.levelOf(TrainingTrack.SPEED) * TrainingTrack.SPEED.perLevel,
        jump = training.levelOf(TrainingTrack.JUMP) * TrainingTrack.JUMP.perLevel,
        luck = training.levelOf(TrainingTrack.LUCK) * TrainingTrack.LUCK.perLevel,
        coinBonus = training.levelOf(TrainingTrack.COIN_BONUS) * TrainingTrack.COIN_BONUS.perLevel,
        magnetStrength = training.levelOf(TrainingTrack.MAGNET) * TrainingTrack.MAGNET.perLevel
    )

    private data class Bonus(
        val speed: Int = 0,
        val jump: Int = 0,
        val dash: Int = 0,
        val luck: Int = 0,
        val coinBonus: Int = 0,
        val xpBonus: Int = 0,
        val itemFind: Int = 0,
        val criticalRush: Int = 0,
        val magnetStrength: Int = 0,
        val defense: Int = 0,
        val energy: Int = 0,
        val glideTime: Int = 0,
        val boostDuration: Int = 0
    ) {
        operator fun plus(other: Bonus): Bonus = Bonus(
            speed = speed + other.speed,
            jump = jump + other.jump,
            dash = dash + other.dash,
            luck = luck + other.luck,
            coinBonus = coinBonus + other.coinBonus,
            xpBonus = xpBonus + other.xpBonus,
            itemFind = itemFind + other.itemFind,
            criticalRush = criticalRush + other.criticalRush,
            magnetStrength = magnetStrength + other.magnetStrength,
            defense = defense + other.defense,
            energy = energy + other.energy,
            glideTime = glideTime + other.glideTime,
            boostDuration = boostDuration + other.boostDuration
        )
    }

    private fun PuffleStats.plus(bonus: Bonus): PuffleStats = PuffleStats(
        speed = PuffleStats.core(speed + bonus.speed),
        jump = PuffleStats.core(jump + bonus.jump),
        dash = PuffleStats.core(dash + bonus.dash),
        luck = PuffleStats.core(luck + bonus.luck),
        coinBonus = PuffleStats.bonus(coinBonus + bonus.coinBonus),
        xpBonus = PuffleStats.bonus(xpBonus + bonus.xpBonus),
        itemFind = PuffleStats.core(itemFind + bonus.itemFind),
        criticalRush = PuffleStats.core(criticalRush + bonus.criticalRush),
        magnetStrength = PuffleStats.core(magnetStrength + bonus.magnetStrength),
        defense = PuffleStats.core(defense + bonus.defense),
        energy = PuffleStats.core(energy + bonus.energy),
        glideTime = PuffleStats.core(glideTime + bonus.glideTime),
        boostDuration = PuffleStats.core(boostDuration + bonus.boostDuration)
    )

    private fun finishBonus(finish: FinishStyle): Bonus = when (finish) {
        FinishStyle.MATTE -> Bonus()
        FinishStyle.GLOSSY -> Bonus(speed = 1, coinBonus = 2)
        FinishStyle.METALLIC -> Bonus(defense = 6, itemFind = 4)
        FinishStyle.IRIDESCENT -> Bonus(luck = 4, glideTime = 4)
        FinishStyle.HOLOGRAPHIC -> Bonus(speed = 5, criticalRush = 5)
        FinishStyle.CRYSTAL -> Bonus(defense = 8, itemFind = 6)
        FinishStyle.COSMIC -> Bonus(luck = 8, xpBonus = 8)
        FinishStyle.SLIME_GLOW -> Bonus(glideTime = 6, energy = 4)
    }

    private fun abilityBonus(abilities: List<PetAbility>): Bonus = abilities.fold(Bonus()) { acc, ability ->
        acc + when (ability) {
            PetAbility.COIN_MAGNET -> Bonus(magnetStrength = 15)
            PetAbility.TURBO_ROLL -> Bonus(dash = 10, speed = 4)
            PetAbility.SHIELD_BUBBLE -> Bonus(defense = 12)
            PetAbility.DOUBLE_BOUNCE -> Bonus(jump = 8)
            PetAbility.FROST_TRAIL -> Bonus(glideTime = 8, defense = 2)
            PetAbility.STAR_BURST -> Bonus(criticalRush = 10)
            PetAbility.PRISM_MULTIPLIER -> Bonus(coinBonus = 12)
            PetAbility.GRAVITY_GLIDE -> Bonus(glideTime = 14)
            PetAbility.LUCKY_CHARM -> Bonus(luck = 12, coinBonus = 6)
            PetAbility.AIR_ACE -> Bonus(jump = 10)
            PetAbility.HASTE_PAWS -> Bonus(speed = 8)
            PetAbility.OCEAN_SURGE -> Bonus(glideTime = 6, defense = 6)
            PetAbility.PORTAL_WARP -> Bonus(luck = 6, xpBonus = 6)
            PetAbility.PHOENIX_REBOUND -> Bonus(defense = 8, energy = 6)
        }
    }

    private fun mutationBonus(mutationCount: Int, hasRareMutation: Boolean): Bonus {
        val base = Bonus(
            defense = mutationCount * 2,
            itemFind = mutationCount * 2,
            energy = mutationCount
        )
        return if (hasRareMutation) base + Bonus(luck = 6, itemFind = 6, coinBonus = 4) else base
    }

    private fun lineageBonus(lineage: LineageType): Bonus = when (lineage) {
        LineageType.PURE -> Bonus()
        LineageType.HYBRID -> Bonus(speed = 2, jump = 2, dash = 2)
        LineageType.TRIBRID -> Bonus(speed = 4, jump = 4, dash = 4, energy = 2)
    }
}

/**
 * How the thirteen stats change the endless run. Kept separate from the stat maths so the
 * runner and the UI preview can share exactly one tuning table.
 */
object StatEffects {
    const val MIN_SPEED_MULTIPLIER = 0.94f
    const val MAX_SPEED_MULTIPLIER = 1.10f

    fun speedMultiplier(stats: PuffleStats): Float = 0.94f + stats.speed / 100f * 0.16f

    fun jumpMultiplier(stats: PuffleStats): Float = 0.94f + stats.jump / 100f * 0.14f

    fun dashCooldownMultiplier(stats: PuffleStats): Float = 1.10f - stats.dash / 100f * 0.28f

    fun magnetRangeMultiplier(stats: PuffleStats): Float =
        0.85f + stats.magnetStrength / 100f * 0.50f

    fun glideGravityMultiplier(stats: PuffleStats): Float =
        (1.08f - stats.glideTime / 100f * 0.36f).coerceIn(0.70f, 1.08f)

    fun coinMultiplier(stats: PuffleStats): Float = 1f + stats.coinBonus / 100f

    fun xpMultiplier(stats: PuffleStats): Float = 1f + stats.xpBonus / 100f

    fun boostSeconds(baseSeconds: Float, stats: PuffleStats): Float =
        baseSeconds * (0.90f + stats.boostDuration / 100f * 0.35f)

    /** Coins after the Puffle's coin bonus, rounded so the HUD never shows fractions. */
    fun coins(base: Long, stats: PuffleStats): Long =
        (base * coinMultiplier(stats)).roundToInt().toLong()
}
