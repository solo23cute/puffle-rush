package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class PuffleState(
    val petId: String = "",
    val name: String = "Puffle",
    val speciesId: String = "frost_puffle",
    val assetModel: PuffleAssetModel = PuffleAssetModel.forSpecies("frost_puffle"),
    val hunger: Long = 80L,
    val happiness: Long = 85L,
    val hygiene: Long = 80L,
    val level: Long = 1L,
    val xp: Long = 0L,
    val moodLabel: String = "Radiant",
    val moodSummary: String = "Well cared for and ready to roll!",
    val overallWellbeing: Long = 82L,
    val isPeriodicUpdatesActive: Boolean = true,
    val tickCount: Long = 0L
) {
    val isHungry: Boolean get() = hunger < 40L
    val isDirty: Boolean get() = hygiene < 40L
    val isBored: Boolean get() = happiness < 40L

    companion object {
        fun fromPet(
            pet: PetRecord,
            hungerDecay: Long = 0L,
            hygieneDecay: Long = 0L,
            happinessDecay: Long = 0L,
            isPeriodicActive: Boolean = true,
            tickCount: Long = 0L
        ): PuffleState {
            val h = (pet.hunger - hungerDecay).coerceIn(0L, 100L)
            val hy = (pet.hygiene - hygieneDecay).coerceIn(0L, 100L)
            val ha = (pet.happiness - happinessDecay).coerceIn(0L, 100L)
            val avg = ((h + hy + ha) / 3L).coerceIn(0L, 100L)
            val (label, summary) = when {
                h < 35L -> "Hungry" to "${pet.name} craves a sweet berry snack!"
                hy < 35L -> "Messy Fur" to "${pet.name} needs a sparkling bubble bath!"
                ha < 35L -> "Bored" to "Play or roll in Rollo Rush to cheer ${pet.name} up!"
                avg >= 80L -> "Radiant" to "${pet.name} is bursting with Sprite Hollow joy!"
                avg >= 55L -> "Content" to "${pet.name} is cozy and ready for adventure."
                else -> "Needs Care" to "Give ${pet.name} food, a bath, or playtime!"
            }
            return PuffleState(
                petId = pet.id,
                name = pet.name,
                speciesId = pet.speciesId,
                assetModel = PuffleAssetModel.forPet(pet),
                hunger = h,
                happiness = ha,
                hygiene = hy,
                level = pet.level,
                xp = pet.xp,
                moodLabel = label,
                moodSummary = summary,
                overallWellbeing = avg,
                isPeriodicUpdatesActive = isPeriodicActive,
                tickCount = tickCount
            )
        }
    }
}

enum class FinishStyle(val label: String, val badge: String, val description: String) {
    MATTE("Velvet Matte", "Classic", "Soft cozy Club-style plush fur"),
    GLOSSY("Candy Gloss", "Shiny", "High-shine vinyl sprite sheen"),
    METALLIC("Chrome Alloy", "Foil", "Reflective liquid-metal luster"),
    IRIDESCENT("Aurora Pearl", "Rare", "Color-shifting northern lights coat"),
    HOLOGRAPHIC("Holo-Foil", "Epic", "Prismatic arcade scanline shimmer"),
    CRYSTAL("Faceted Gem", "Epic", "Refractive quartz shard geometry"),
    COSMIC("Nebula Starfield", "Mythic", "Animated starlight inside deep space fur"),
    SLIME_GLOW("Slurp Glow", "Sprite", "Bioluminescent neon gel with floating bubbles");

    companion object {
        fun fromRaw(raw: String?): FinishStyle =
            entries.firstOrNull { it.name == raw } ?: GLOSSY
    }
}

enum class AnimationStyle(val label: String) {
    BOUNCY("Bouncy Hop"),
    FLOATING("Zero-G Float"),
    HYPER_SPIN("Hyper Spin"),
    WOBBLE("Jelly Wobble"),
    PULSE_AURA("Pulse Aura");

    companion object {
        fun fromRaw(raw: String?): AnimationStyle =
            entries.firstOrNull { it.name == raw } ?: BOUNCY
    }
}

enum class EyeStyle(val label: String) {
    STARRY("Starry Wide"),
    SLEEPY("Cozy Chill"),
    CYBER_VISOR("Cyber Visor"),
    ANIME_SPARKLE("Anime Sparkle"),
    FIERY("Blaze Gaze"),
    DIZZY("Arcade Spiral");

    companion object {
        fun fromRaw(raw: String?): EyeStyle =
            entries.firstOrNull { it.name == raw } ?: STARRY
    }
}

enum class LineageType(val label: String) {
    PURE("Purebred"),
    HYBRID("Hybrid"),
    TRIBRID("Tri-Brid");

    companion object {
        fun fromRaw(raw: String?): LineageType =
            entries.firstOrNull { it.name == raw } ?: PURE
    }
}

enum class EggType(val label: String) {
    WILD("Wild Egg"),
    RESEARCH("Research Egg"),
    HYBRID_BREED("Hybrid Egg"),
    TRIBRID_BREED("Tri-Brid Egg");

    companion object {
        fun fromRaw(raw: String?): EggType =
            entries.firstOrNull { it.name == raw } ?: WILD
    }
}

enum class PhysicalMutation(val label: String, val geneCode: String, val description: String) {
    STAR_HORNS("Star Horns", "MUT_HORNS", "Twin crystalline starlight horns"),
    CRYSTAL_WINGS("Crystal Wings", "MUT_WINGS", "Translucent prism sprite wings"),
    PIXEL_HALO("Pixel Halo", "MUT_HALO", "Floating 8-bit arcade crown ring"),
    FLAME_TAIL("Flame Plume", "MUT_TAIL", "Radiant comet-sparkle tail tuft"),
    CLOUD_EARS("Cloud Ears", "MUT_EARS", "Fluffy nimbus ear puffs"),
    MECHA_ANTENNA("Mecha Antenna", "MUT_ANTENNA", "Glowing cyber telemetry dish"),
    NEBULA_CROWN("Nebula Crest", "MUT_CROWN", "Floating orbital galaxy gems"),
    FROST_SPIKES("Frost Spikes", "MUT_SPIKES", "Icicle crystal dorsal ridge");

    companion object {
        fun fromRaw(raw: String?): PhysicalMutation? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class PetAbility(val label: String, val geneCode: String, val rollyEffect: String) {
    COIN_MAGNET("Coin Magnet", "ABL_MAGNET", "Pulls nearby coins straight to you in Rollo Rush"),
    TURBO_ROLL("Turbo Roll", "ABL_TURBO", "Boosts dash speed and recharges Dash 40% faster"),
    SHIELD_BUBBLE("Slurp Shield", "ABL_SHIELD", "Generates a protective bubble that absorbs hazard hits"),
    DOUBLE_BOUNCE("Double Bounce", "ABL_BOUNCE", "Allows a second mid-air spring jump in Rollo Rush"),
    FROST_TRAIL("Frost Trail", "ABL_FROST", "Slows incoming hazards by 15% with icy sparkle trails"),
    STAR_BURST("Star Burst", "ABL_STAR", "Dash bursts convert nearby spikes into bonus Star Coins"),
    PRISM_MULTIPLIER("Prism 2x", "ABL_PRISM", "Doubles coin value & score combo multiplier"),
    GRAVITY_GLIDE("Aero Glide", "ABL_GLIDE", "Hold jump to glide gracefully across wide gaps");

    companion object {
        fun fromRaw(raw: String?): PetAbility? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class RareMutation(
    val label: String,
    val title: String,
    val lore: String,
    val bonusAbility: PetAbility,
    val auraHex: String
) {
    SOLAR_ECLIPSE(
        label = "Solar Eclipse",
        title = "Eclipse Corona Mutation",
        lore = "Born only when fiery flare genes collide with shadow or cosmic lineages. A blazing ring orbits a velvet void core.",
        bonusAbility = PetAbility.STAR_BURST,
        auraHex = "#F59E0B"
    ),
    GLITCH_PRISM(
        label = "Glitch Prism",
        title = "Arcade Glitch Matrix",
        lore = "Emerges when cybernetic bit-code fuses with holographic or crystal genomes, fracturing reality into rainbow scanlines.",
        bonusAbility = PetAbility.PRISM_MULTIPLIER,
        auraHex = "#22D3EE"
    ),
    AURORA_SERAPH(
        label = "Aurora Seraph",
        title = "Northern Lights Seraph",
        lore = "A rare harmony of polar frost and celestial starlight, sprouting luminous aurora plumes that defy gravity.",
        bonusAbility = PetAbility.GRAVITY_GLIDE,
        auraHex = "#34D399"
    ),
    SLURP_OVERDRIVE(
        label = "Slurp Overdrive",
        title = "Hyper-Slurp Reactor",
        lore = "Triggered when Slurp Sprite plasma merges with high-voltage ember or mecha DNA, creating an indestructible bounce shield.",
        bonusAbility = PetAbility.SHIELD_BUBBLE,
        auraHex = "#06B6D4"
    ),
    SAKURA_NEBULA(
        label = "Sakura Nebula",
        title = "Spirit Blossom Halo",
        lore = "A mythic fusion of spirit-fox petals and galaxy stardust, showering every leap in luminous cherry blossoms.",
        bonusAbility = PetAbility.DOUBLE_BOUNCE,
        auraHex = "#F472B6"
    ),
    HYPER_TRIBRID_APEX(
        label = "Tri-Brid Apex",
        title = "Tri-Brid Apex Crown",
        lore = "The pinnacle of triple-species gene splicing! Only possible when three distinct lineages harmonize in the Tri-Brid Chamber.",
        bonusAbility = PetAbility.TURBO_ROLL,
        auraHex = "#A855F7"
    );

    companion object {
        fun fromRaw(raw: String?): RareMutation? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class PowerJuice(
    val label: String,
    val shortEffect: String,
    val accentHex: String,
    val bonusTag: String
) {
    TURBO_BERRY(
        label = "Turbo Berry",
        shortEffect = "Boosts roll speed +30% and fills Fever fast",
        accentHex = "#FB7185",
        bonusTag = "+Speed & Fever"
    ),
    SLURP_SHIELD(
        label = "Slurp Shield",
        shortEffect = "Wraps your Puffle in a bouncy hazard-blocking bubble",
        accentHex = "#22D3EE",
        bonusTag = "Bounce Shield"
    ),
    MAGNET_NECTAR(
        label = "Magnet Nectar",
        shortEffect = "Pulls coins, gems, and care drops straight to your Puffle",
        accentHex = "#FACC15",
        bonusTag = "Coin Magnet"
    ),
    PRISM_STAR(
        label = "Prism Star",
        shortEffect = "2x Coin/Score multiplier plus super-spring bounce height",
        accentHex = "#A855F7",
        bonusTag = "2x & Super Bounce"
    )
}

data class SanctuaryLevel(
    val levelNumber: Int,
    val biomeId: String,
    val title: String,
    val subtitle: String,
    val goalMeters: Long,
    val rewardCoins: Long,
    val rewardRp: Long,
    val featuredJuice: PowerJuice,
    val skyTopHex: String,
    val skyBottomHex: String,
    val hillTopHex: String,
    val hillBottomHex: String,
    val ridgeAccentHex: String
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Puffle Keeper",
    val coins: Long = 300L,
    val researchPoints: Long = 50L,
    val bestRolloScore: Long = 0L,
    val totalRuns: Long = 0L,
    val unlockedSpecies: List<String> = listOf("frost_puffle", "ember_puffle", "slime_sprite"),
    val unlockedOutfits: List<String> = listOf("hat_beanie", "acc_bowtie"),
    val discoveredMutations: List<String> = emptyList(),
    val starterSeeded: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "displayName" to displayName.take(60).ifBlank { "Puffle Keeper" },
        "coins" to coins.coerceIn(0L, 1_000_000_000L),
        "researchPoints" to researchPoints.coerceIn(0L, 1_000_000L),
        "bestRolloScore" to bestRolloScore.coerceIn(0L, 1_000_000_000L),
        "totalRuns" to totalRuns.coerceIn(0L, 1_000_000L),
        "unlockedSpecies" to unlockedSpecies.take(40),
        "unlockedOutfits" to unlockedOutfits.take(60),
        "discoveredMutations" to discoveredMutations.take(60),
        "starterSeeded" to starterSeeded,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PetRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Puffle",
    val speciesId: String = "frost_puffle",
    val lineageType: String = LineageType.PURE.name,
    val generation: Long = 1L,
    val parentNames: List<String> = emptyList(),
    val primaryColorHex: String = "#38BDF8",
    val secondaryColorHex: String = "#E0F2FE",
    val customTintHex: String? = null,
    val finishStyle: String = FinishStyle.GLOSSY.name,
    val animationStyle: String = AnimationStyle.BOUNCY.name,
    val eyeStyle: String = EyeStyle.STARRY.name,
    val physicalMutations: List<String> = emptyList(),
    val rareMutationId: String? = null,
    val dominantGenes: List<String> = emptyList(),
    val recessiveGenes: List<String> = emptyList(),
    val mutationPotential: Long = 20L,
    val abilities: List<String> = emptyList(),
    val hunger: Long = 85L,
    val hygiene: Long = 90L,
    val happiness: Long = 90L,
    val xp: Long = 0L,
    val level: Long = 1L,
    val equippedHatId: String = "",
    val equippedOutfitId: String = "",
    val equippedAccessoryId: String = "",
    val customLoreNote: String = "",
    val favoriteFlag: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val effectiveBodyHex: String get() = customTintHex ?: primaryColorHex
    val finishEnum: FinishStyle get() = FinishStyle.fromRaw(finishStyle)
    val animationEnum: AnimationStyle get() = AnimationStyle.fromRaw(animationStyle)
    val eyeEnum: EyeStyle get() = EyeStyle.fromRaw(eyeStyle)
    val lineageEnum: LineageType get() = LineageType.fromRaw(lineageType)
    val rareMutationEnum: RareMutation? get() = RareMutation.fromRaw(rareMutationId)
    val mutationEnums: List<PhysicalMutation> get() = physicalMutations.mapNotNull { PhysicalMutation.fromRaw(it) }
    val abilityEnums: List<PetAbility> get() = abilities.mapNotNull { PetAbility.fromRaw(it) }

    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "name" to name.take(32).ifBlank { "Puffle" },
        "speciesId" to speciesId.take(40),
        "lineageType" to LineageType.fromRaw(lineageType).name,
        "generation" to generation.coerceIn(1L, 999L),
        "parentNames" to parentNames.take(4),
        "primaryColorHex" to primaryColorHex,
        "secondaryColorHex" to secondaryColorHex,
        "customTintHex" to customTintHex,
        "finishStyle" to FinishStyle.fromRaw(finishStyle).name,
        "animationStyle" to AnimationStyle.fromRaw(animationStyle).name,
        "eyeStyle" to EyeStyle.fromRaw(eyeStyle).name,
        "physicalMutations" to physicalMutations.take(6),
        "rareMutationId" to rareMutationId?.take(40)?.ifBlank { null },
        "dominantGenes" to dominantGenes.take(8),
        "recessiveGenes" to recessiveGenes.take(8),
        "mutationPotential" to mutationPotential.coerceIn(0L, 100L),
        "abilities" to abilities.take(6),
        "hunger" to hunger.coerceIn(0L, 100L),
        "hygiene" to hygiene.coerceIn(0L, 100L),
        "happiness" to happiness.coerceIn(0L, 100L),
        "xp" to xp.coerceIn(0L, 100_000L),
        "level" to level.coerceIn(1L, 100L),
        "equippedHatId" to equippedHatId.take(40),
        "equippedOutfitId" to equippedOutfitId.take(40),
        "equippedAccessoryId" to equippedAccessoryId.take(40),
        "customLoreNote" to customLoreNote.take(200),
        "favoriteFlag" to favoriteFlag,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class EggRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eggName: String = "Mystery Egg",
    val eggType: String = EggType.WILD.name,
    val previewSpeciesId: String = "frost_puffle",
    val lineageType: String = LineageType.PURE.name,
    val generation: Long = 1L,
    val parentNames: List<String> = emptyList(),
    val primaryColorHex: String = "#38BDF8",
    val secondaryColorHex: String = "#E0F2FE",
    val finishStyle: String = FinishStyle.GLOSSY.name,
    val animationStyle: String = AnimationStyle.BOUNCY.name,
    val eyeStyle: String = EyeStyle.STARRY.name,
    val physicalMutations: List<String> = emptyList(),
    val rareMutationId: String? = null,
    val dominantGenes: List<String> = emptyList(),
    val recessiveGenes: List<String> = emptyList(),
    val mutationPotential: Long = 20L,
    val abilities: List<String> = emptyList(),
    val tapsRemaining: Long = 5L,
    val hatchReadyFlag: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val finishEnum: FinishStyle get() = FinishStyle.fromRaw(finishStyle)
    val rareMutationEnum: RareMutation? get() = RareMutation.fromRaw(rareMutationId)

    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "eggName" to eggName.take(40).ifBlank { "Mystery Egg" },
        "eggType" to EggType.fromRaw(eggType).name,
        "previewSpeciesId" to previewSpeciesId.take(40),
        "lineageType" to LineageType.fromRaw(lineageType).name,
        "generation" to generation.coerceIn(1L, 999L),
        "parentNames" to parentNames.take(4),
        "primaryColorHex" to primaryColorHex,
        "secondaryColorHex" to secondaryColorHex,
        "finishStyle" to FinishStyle.fromRaw(finishStyle).name,
        "animationStyle" to AnimationStyle.fromRaw(animationStyle).name,
        "eyeStyle" to EyeStyle.fromRaw(eyeStyle).name,
        "physicalMutations" to physicalMutations.take(6),
        "rareMutationId" to rareMutationId?.take(40)?.ifBlank { null },
        "dominantGenes" to dominantGenes.take(8),
        "recessiveGenes" to recessiveGenes.take(8),
        "mutationPotential" to mutationPotential.coerceIn(0L, 100L),
        "abilities" to abilities.take(6),
        "tapsRemaining" to tapsRemaining.coerceIn(0L, 20L),
        "hatchReadyFlag" to hatchReadyFlag,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>
}
