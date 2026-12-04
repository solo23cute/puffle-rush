package com.example.data.catalog

import com.example.data.model.AnimationStyle
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetAbility
import com.example.data.model.PhysicalMutation
import com.example.data.model.PowerJuice
import com.example.data.model.RareMutation
import com.example.data.model.SanctuaryLevel

data class SpeciesDefinition(
    val id: String,
    val name: String,
    val family: String,
    val element: String,
    val personality: String,
    val bloodline: String,
    val favoriteFood: String,
    val originRealm: String,
    val inspirationTag: String,
    val loreStory: String,
    val defaultPrimaryHex: String,
    val defaultSecondaryHex: String,
    val defaultFinish: FinishStyle,
    val defaultAnimation: AnimationStyle,
    val defaultEyeStyle: EyeStyle,
    val startingMutations: List<PhysicalMutation>,
    val startingAbilities: List<PetAbility>,
    val defaultDominantGenes: List<String>,
    val defaultRecessiveGenes: List<String>,
    val researchCostRp: Long,
    val eggCostCoins: Long,
    val isStarter: Boolean = false
)

enum class WardrobeSlot(val label: String) {
    HAT("Hats"),
    OUTFIT("Outfits"),
    ACCESSORY("Gear")
}

data class WardrobeItem(
    val id: String,
    val name: String,
    val slot: WardrobeSlot,
    val coinCost: Long,
    val primaryHex: String,
    val accentHex: String,
    val description: String
)

data class ColorSwatch(
    val name: String,
    val hex: String
)

data class RareComboRecipe(
    val mutation: RareMutation,
    val hint: String
)

data class HollowQuest(
    val id: String,
    val title: String,
    val description: String,
    val rewardLabel: String,
    val rewardCoins: Long,
    val rewardRp: Long,
    val rewardEggSpeciesId: String? = null,
    val requiredLevel: Long = 1L,
    val isBossRaid: Boolean = false
)

object GameCatalog {

    val speciesList: List<SpeciesDefinition> = listOf(
        SpeciesDefinition(
            id = "frost_puffle",
            name = "Frostberry Puff",
            family = "Ice & Snow",
            element = "Ice",
            personality = "Loyal",
            bloodline = "Ancient Candy",
            favoriteFood = "Peppermint Flakes",
            originRealm = "Frosting Peaks",
            inspirationTag = "Club Classic",
            loreStory = "Born beneath shimmering northern lights, Frostberry Puffs slide down glacier hills and invented Rollo Rush by curling into snowballs.",
            defaultPrimaryHex = "#38BDF8",
            defaultSecondaryHex = "#E0F2FE",
            defaultFinish = FinishStyle.IRIDESCENT,
            defaultAnimation = AnimationStyle.BOUNCY,
            defaultEyeStyle = EyeStyle.STARRY,
            startingMutations = listOf(PhysicalMutation.CLOUD_EARS),
            startingAbilities = listOf(PetAbility.FROST_TRAIL, PetAbility.COIN_MAGNET),
            defaultDominantGenes = listOf("ELEM_ICE", "FUR_COTTON", "COL_CYAN", "FIN_IRID", "PERS_LOYAL", "SIZE_NORMAL", "MUT_EARS", "ABL_FROST"),
            defaultRecessiveGenes = listOf("ELEM_COSMIC", "FUR_CRYSTAL", "COL_VIOLET", "FIN_CRYSTAL", "PERS_CURIOUS", "SIZE_SMALL", "MUT_WINGS", "ABL_GLIDE"),
            researchCostRp = 0L,
            eggCostCoins = 120L,
            isStarter = true
        ),
        SpeciesDefinition(
            id = "ember_puffle",
            name = "Lava Cinnamon Puff",
            family = "Fire Candy",
            element = "Fire",
            personality = "Brave",
            bloodline = "Ancient Candy",
            favoriteFood = "Molten Cinnamon",
            originRealm = "Molten Fudge Volcano",
            inspirationTag = "Volcanic Sprite",
            loreStory = "Forged from spicy cinnamon magma and arcade turbo sparks. Whenever a countdown chimes, its tuft blazes and it rockets across hills.",
            defaultPrimaryHex = "#FB7185",
            defaultSecondaryHex = "#FDE047",
            defaultFinish = FinishStyle.GLOSSY,
            defaultAnimation = AnimationStyle.HYPER_SPIN,
            defaultEyeStyle = EyeStyle.FIERY,
            startingMutations = listOf(PhysicalMutation.FLAME_TAIL),
            startingAbilities = listOf(PetAbility.TURBO_ROLL, PetAbility.DOUBLE_BOUNCE),
            defaultDominantGenes = listOf("ELEM_FIRE", "FUR_GUMMY", "COL_CORAL", "FIN_GLOSSY", "PERS_BRAVE", "SIZE_NORMAL", "MUT_TAIL", "ABL_TURBO"),
            defaultRecessiveGenes = listOf("ELEM_LIGHT", "FUR_METALLIC", "COL_GOLD", "FIN_METALLIC", "PERS_PLAYFUL", "SIZE_GIANT", "MUT_HORNS", "ABL_STAR"),
            researchCostRp = 0L,
            eggCostCoins = 120L,
            isStarter = true
        ),
        SpeciesDefinition(
            id = "slime_sprite",
            name = "Bubbleberry Slurp",
            family = "Gummy & Water",
            element = "Water",
            personality = "Playful",
            bloodline = "Royal Sugar",
            favoriteFood = "Sugar Bubbles",
            originRealm = "Lollipop Meadows",
            inspirationTag = "Island Sprite",
            loreStory = "Bubbling up from fizzy soda springs, Bubbleberry Slurps carry soothing neon aura inside glossy coats and bounce sky-high.",
            defaultPrimaryHex = "#06B6D4",
            defaultSecondaryHex = "#67E8F9",
            defaultFinish = FinishStyle.SLIME_GLOW,
            defaultAnimation = AnimationStyle.WOBBLE,
            defaultEyeStyle = EyeStyle.ANIME_SPARKLE,
            startingMutations = listOf(PhysicalMutation.CLOUD_EARS),
            startingAbilities = listOf(PetAbility.SHIELD_BUBBLE, PetAbility.COIN_MAGNET),
            defaultDominantGenes = listOf("ELEM_WATER", "FUR_GUMMY", "COL_AQUA", "FIN_SLIME", "PERS_PLAYFUL", "SIZE_SMALL", "MUT_EARS", "ABL_SHIELD"),
            defaultRecessiveGenes = listOf("ELEM_CANDY", "FUR_SPARKLY", "COL_MINT", "FIN_HOLO", "PERS_SOCIAL", "SIZE_TINY", "MUT_HALO", "ABL_PRISM"),
            researchCostRp = 0L,
            eggCostCoins = 140L,
            isStarter = true
        ),
        SpeciesDefinition(
            id = "cotton_candy_puffle",
            name = "Pink Cotton Candy",
            family = "Cotton Candy",
            element = "Candy",
            personality = "Social",
            bloodline = "Royal Sugar",
            favoriteFood = "Sugar Clouds",
            originRealm = "Lollipop Meadows",
            inspirationTag = "Sugar Cloud",
            loreStory = "Spun from warm carnival clouds in Lollipop Meadows, Cotton Candy Puffs purr softly like fizzing soda and adore Marshmallow Rabbits.",
            defaultPrimaryHex = "#F472B6",
            defaultSecondaryHex = "#93C5FD",
            defaultFinish = FinishStyle.MATTE,
            defaultAnimation = AnimationStyle.BOUNCY,
            defaultEyeStyle = EyeStyle.ANIME_SPARKLE,
            startingMutations = listOf(PhysicalMutation.CLOUD_EARS),
            startingAbilities = listOf(PetAbility.DOUBLE_BOUNCE, PetAbility.COIN_MAGNET),
            defaultDominantGenes = listOf("ELEM_CANDY", "FUR_COTTON", "COL_ROSE", "FIN_MATTE", "PERS_SOCIAL", "SIZE_SMALL", "MUT_EARS", "ABL_BOUNCE"),
            defaultRecessiveGenes = listOf("ELEM_RADIATION", "FUR_NEBULA", "COL_CYAN", "FIN_IRID", "PERS_CURIOUS", "SIZE_NORMAL", "MUT_WINGS", "ABL_STAR"),
            researchCostRp = 20L,
            eggCostCoins = 150L
        ),
        SpeciesDefinition(
            id = "chocolate_puffle",
            name = "Dark Truffle Puff",
            family = "Chocolate",
            element = "Earth",
            personality = "Cozy",
            bloodline = "Ancient Candy",
            favoriteFood = "Cocoa Nibs",
            originRealm = "Chocolate Forest",
            inspirationTag = "Cocoa Guardian",
            loreStory = "Raised beside the Molten Cocoa Rivers of Chocolate Forest, Dark Truffle Puffs conjure Chocolate Shields and Sweet Armor.",
            defaultPrimaryHex = "#78350F",
            defaultSecondaryHex = "#FDE68A",
            defaultFinish = FinishStyle.GLOSSY,
            defaultAnimation = AnimationStyle.WOBBLE,
            defaultEyeStyle = EyeStyle.SLEEPY,
            startingMutations = listOf(PhysicalMutation.CLOUD_EARS),
            startingAbilities = listOf(PetAbility.SHIELD_BUBBLE, PetAbility.COIN_MAGNET),
            defaultDominantGenes = listOf("ELEM_EARTH", "FUR_MARSHMALLOW", "COL_GOLD", "FIN_GLOSSY", "PERS_LAZY", "SIZE_GIANT", "MUT_EARS", "ABL_SHIELD"),
            defaultRecessiveGenes = listOf("ELEM_ICE", "FUR_FROSTED", "COL_MINT", "FIN_MATTE", "PERS_LOYAL", "SIZE_NORMAL", "MUT_SPIKES", "ABL_FROST"),
            researchCostRp = 25L,
            eggCostCoins = 170L
        ),
        SpeciesDefinition(
            id = "radioactive_puffle",
            name = "Radioactive Cotton",
            family = "Cotton Candy",
            element = "Radiation",
            personality = "Mischievous",
            bloodline = "Void Bloodline",
            favoriteFood = "Glowberries",
            originRealm = "Neon Swamp",
            inspirationTag = "Reactor Sprite",
            loreStory = "A legendary mutant born in the Neon Swamps. Its chest hums with Reactor Core energy, unleashing Mutation Waves during Neon Storms.",
            defaultPrimaryHex = "#22C55E",
            defaultSecondaryHex = "#A3E635",
            defaultFinish = FinishStyle.SLIME_GLOW,
            defaultAnimation = AnimationStyle.PULSE_AURA,
            defaultEyeStyle = EyeStyle.FIERY,
            startingMutations = listOf(PhysicalMutation.MECHA_ANTENNA, PhysicalMutation.PIXEL_HALO),
            startingAbilities = listOf(PetAbility.TURBO_ROLL, PetAbility.STAR_BURST),
            defaultDominantGenes = listOf("ELEM_RADIATION", "FUR_COTTON", "COL_LIME", "FIN_SLIME", "PERS_MISCHIEVOUS", "SIZE_NORMAL", "MUT_ANTENNA", "ABL_TURBO"),
            defaultRecessiveGenes = listOf("ELEM_COSMIC", "FUR_NEBULA", "COL_GOLD", "FIN_COSMIC", "PERS_BRAVE", "SIZE_GIANT", "MUT_CROWN", "ABL_SHIELD"),
            researchCostRp = 55L,
            eggCostCoins = 280L
        ),
        SpeciesDefinition(
            id = "rock_candy_puffle",
            name = "Rock Candy Geode",
            family = "Hard Candy",
            element = "Crystal",
            personality = "Brave",
            bloodline = "Ancient Candy",
            favoriteFood = "Sugar Quartz",
            originRealm = "Crystal Candy Canyon",
            inspirationTag = "Crystal Knight",
            loreStory = "Forged inside glittering sugar caves, Rock Candy Puffs fire Crystal Barrages and shatter obstacles with Glass Candy Armor.",
            defaultPrimaryHex = "#E879F9",
            defaultSecondaryHex = "#38BDF8",
            defaultFinish = FinishStyle.CRYSTAL,
            defaultAnimation = AnimationStyle.WOBBLE,
            defaultEyeStyle = EyeStyle.STARRY,
            startingMutations = listOf(PhysicalMutation.FROST_SPIKES, PhysicalMutation.STAR_HORNS),
            startingAbilities = listOf(PetAbility.SHIELD_BUBBLE, PetAbility.PRISM_MULTIPLIER),
            defaultDominantGenes = listOf("ELEM_CRYSTAL", "FUR_CRYSTAL", "COL_MAGENTA", "FIN_CRYSTAL", "PERS_BRAVE", "SIZE_NORMAL", "MUT_SPIKES", "ABL_SHIELD"),
            defaultRecessiveGenes = listOf("ELEM_COSMIC", "FUR_SPARKLY", "COL_AQUA", "FIN_HOLO", "PERS_CURIOUS", "SIZE_TITANIC", "MUT_HORNS", "ABL_PRISM"),
            researchCostRp = 40L,
            eggCostCoins = 220L
        ),
        SpeciesDefinition(
            id = "lollipop_swirl",
            name = "Hypnotic Lollipop",
            family = "Lollipop",
            element = "Candy",
            personality = "Curious",
            bloodline = "Royal Sugar",
            favoriteFood = "Swirl Drops",
            originRealm = "Lollipop Meadows",
            inspirationTag = "Arcade Cyclone",
            loreStory = "Spinning faster than a rainbow pinwheel, Hypnotic Lollipops unleash Candy Cyclones and Mind Bubbles on the Rollo Rush track.",
            defaultPrimaryHex = "#EC4899",
            defaultSecondaryHex = "#FACC15",
            defaultFinish = FinishStyle.HOLOGRAPHIC,
            defaultAnimation = AnimationStyle.HYPER_SPIN,
            defaultEyeStyle = EyeStyle.DIZZY,
            startingMutations = listOf(PhysicalMutation.PIXEL_HALO),
            startingAbilities = listOf(PetAbility.PRISM_MULTIPLIER, PetAbility.TURBO_ROLL),
            defaultDominantGenes = listOf("ELEM_CANDY", "FUR_SPARKLY", "COL_MAGENTA", "FIN_HOLO", "PERS_CURIOUS", "SIZE_SMALL", "MUT_HALO", "ABL_PRISM"),
            defaultRecessiveGenes = listOf("ELEM_SHADOW", "FUR_NEBULA", "COL_VIOLET", "FIN_COSMIC", "PERS_MISCHIEVOUS", "SIZE_NORMAL", "MUT_WINGS", "ABL_BOUNCE"),
            researchCostRp = 35L,
            eggCostCoins = 200L
        ),
        SpeciesDefinition(
            id = "caramel_puff",
            name = "Golden Caramel",
            family = "Caramel",
            element = "Earth",
            personality = "Loyal",
            bloodline = "Royal Sugar",
            favoriteFood = "Salted Butterscotch",
            originRealm = "Molten Fudge Volcano",
            inspirationTag = "Sticky Titan",
            loreStory = "Warm, gooey, and surprisingly heroic! Golden Caramel Puffs trap goblins in Sticky Traps and stack golden Sweet Walls.",
            defaultPrimaryHex = "#F59E0B",
            defaultSecondaryHex = "#FEF3C7",
            defaultFinish = FinishStyle.GLOSSY,
            defaultAnimation = AnimationStyle.WOBBLE,
            defaultEyeStyle = EyeStyle.ANIME_SPARKLE,
            startingMutations = listOf(PhysicalMutation.CLOUD_EARS),
            startingAbilities = listOf(PetAbility.COIN_MAGNET, PetAbility.SHIELD_BUBBLE),
            defaultDominantGenes = listOf("ELEM_EARTH", "FUR_GUMMY", "COL_GOLD", "FIN_GLOSSY", "PERS_LOYAL", "SIZE_GIANT", "MUT_EARS", "ABL_MAGNET"),
            defaultRecessiveGenes = listOf("ELEM_FIRE", "FUR_METALLIC", "COL_CORAL", "FIN_METALLIC", "PERS_PLAYFUL", "SIZE_NORMAL", "MUT_CROWN", "ABL_STAR"),
            researchCostRp = 30L,
            eggCostCoins = 190L
        ),
        SpeciesDefinition(
            id = "gummy_shark",
            name = "Rainbow Gummy Shark",
            family = "Gummy",
            element = "Water",
            personality = "Playful",
            bloodline = "Ancient Candy",
            favoriteFood = "Sour Worms",
            originRealm = "Rainbow Sugar Highlands",
            inspirationTag = "Stretch Bouncer",
            loreStory = "A bouncy translucent gummy shark-puff who leaps off rainbow waterfalls with Stretch Body and Bounce Slam!",
            defaultPrimaryHex = "#3B82F6",
            defaultSecondaryHex = "#F472B6",
            defaultFinish = FinishStyle.SLIME_GLOW,
            defaultAnimation = AnimationStyle.BOUNCY,
            defaultEyeStyle = EyeStyle.STARRY,
            startingMutations = listOf(PhysicalMutation.FROST_SPIKES, PhysicalMutation.FLAME_TAIL),
            startingAbilities = listOf(PetAbility.DOUBLE_BOUNCE, PetAbility.SHIELD_BUBBLE),
            defaultDominantGenes = listOf("ELEM_WATER", "FUR_GUMMY", "COL_CYAN", "FIN_SLIME", "PERS_PLAYFUL", "SIZE_NORMAL", "MUT_SPIKES", "ABL_BOUNCE"),
            defaultRecessiveGenes = listOf("ELEM_LIGHTNING", "FUR_CRYSTAL", "COL_ROSE", "FIN_IRID", "PERS_BRAVE", "SIZE_GIANT", "MUT_WINGS", "ABL_TURBO"),
            researchCostRp = 45L,
            eggCostCoins = 240L
        ),
        SpeciesDefinition(
            id = "thunder_gummy",
            name = "Thunder Gummy Zap",
            family = "Electric",
            element = "Lightning",
            personality = "Curious",
            bloodline = "Ancient Candy",
            favoriteFood = "Plasma Pop Rocks",
            originRealm = "Crystal Candy Canyon",
            inspirationTag = "Volt Runner",
            loreStory = "Charged by Chocolate Thunderstorms, Thunder Gummy dashes at Mach speed and converts barriers into plasma sparks.",
            defaultPrimaryHex = "#FACC15",
            defaultSecondaryHex = "#38BDF8",
            defaultFinish = FinishStyle.METALLIC,
            defaultAnimation = AnimationStyle.HYPER_SPIN,
            defaultEyeStyle = EyeStyle.CYBER_VISOR,
            startingMutations = listOf(PhysicalMutation.MECHA_ANTENNA, PhysicalMutation.STAR_HORNS),
            startingAbilities = listOf(PetAbility.TURBO_ROLL, PetAbility.STAR_BURST),
            defaultDominantGenes = listOf("ELEM_LIGHTNING", "FUR_METALLIC", "COL_GOLD", "FIN_METALLIC", "PERS_CURIOUS", "SIZE_SMALL", "MUT_ANTENNA", "ABL_TURBO"),
            defaultRecessiveGenes = listOf("ELEM_NATURE", "FUR_SPARKLY", "COL_EMERALD", "FIN_HOLO", "PERS_BRAVE", "SIZE_NORMAL", "MUT_HORNS", "ABL_PRISM"),
            researchCostRp = 50L,
            eggCostCoins = 260L
        ),
        SpeciesDefinition(
            id = "mossmallow_puff",
            name = "Mossmallow Bloom",
            family = "Nature & Marshmallow",
            element = "Nature",
            personality = "Cozy",
            bloodline = "Ancient Candy",
            favoriteFood = "Marshmallow Moss",
            originRealm = "Marshmallow Skylands",
            inspirationTag = "Woodland Puff",
            loreStory = "A gentle forest marshmallow dusted with sweet emerald clover. Where it hops, sugar flowers bloom in Spring Frosting.",
            defaultPrimaryHex = "#10B981",
            defaultSecondaryHex = "#A7F3D0",
            defaultFinish = FinishStyle.MATTE,
            defaultAnimation = AnimationStyle.BOUNCY,
            defaultEyeStyle = EyeStyle.SLEEPY,
            startingMutations = listOf(PhysicalMutation.CLOUD_EARS),
            startingAbilities = listOf(PetAbility.DOUBLE_BOUNCE, PetAbility.GRAVITY_GLIDE),
            defaultDominantGenes = listOf("ELEM_NATURE", "FUR_MARSHMALLOW", "COL_EMERALD", "FIN_MATTE", "PERS_LOYAL", "SIZE_NORMAL", "MUT_EARS", "ABL_GLIDE"),
            defaultRecessiveGenes = listOf("ELEM_LIGHT", "FUR_COTTON", "COL_MINT", "FIN_IRID", "PERS_SOCIAL", "SIZE_TINY", "MUT_CROWN", "ABL_MAGNET"),
            researchCostRp = 30L,
            eggCostCoins = 180L
        ),
        SpeciesDefinition(
            id = "phantom_cotton",
            name = "Phantom Marshmallow",
            family = "Ghost Candy",
            element = "Shadow",
            personality = "Mischievous",
            bloodline = "Void Bloodline",
            favoriteFood = "Moonlight Taffy",
            originRealm = "Cosmic Expanse",
            inspirationTag = "Spectral Sprite",
            loreStory = "A mischievous haunted marshmallow who giggles through walls during Candy Eclipses and phases effortlessly over spikes.",
            defaultPrimaryHex = "#4C1D95",
            defaultSecondaryHex = "#F43F5E",
            defaultFinish = FinishStyle.IRIDESCENT,
            defaultAnimation = AnimationStyle.FLOATING,
            defaultEyeStyle = EyeStyle.FIERY,
            startingMutations = listOf(PhysicalMutation.STAR_HORNS, PhysicalMutation.FLAME_TAIL),
            startingAbilities = listOf(PetAbility.GRAVITY_GLIDE, PetAbility.STAR_BURST),
            defaultDominantGenes = listOf("ELEM_SHADOW", "FUR_MARSHMALLOW", "COL_INDIGO", "FIN_IRID", "PERS_MISCHIEVOUS", "SIZE_SMALL", "MUT_HORNS", "ABL_GLIDE"),
            defaultRecessiveGenes = listOf("ELEM_CANDY", "FUR_NEBULA", "COL_CRIMSON", "FIN_COSMIC", "PERS_CURIOUS", "SIZE_NORMAL", "MUT_WINGS", "ABL_BOUNCE"),
            researchCostRp = 65L,
            eggCostCoins = 310L
        ),
        SpeciesDefinition(
            id = "cosmic_star",
            name = "Cosmic Galaxy Puff",
            family = "Cosmic",
            element = "Cosmic",
            personality = "Curious",
            bloodline = "Cosmic Line",
            favoriteFood = "Starfall Sprinkles",
            originRealm = "Cosmic Expanse",
            inspirationTag = "Galaxy Legend",
            loreStory = "Born when Starfall Night illuminates Rainbow Highlands. Carries Living Constellations and bends gravity with Black Hole Puff!",
            defaultPrimaryHex = "#A855F7",
            defaultSecondaryHex = "#FDE047",
            defaultFinish = FinishStyle.COSMIC,
            defaultAnimation = AnimationStyle.FLOATING,
            defaultEyeStyle = EyeStyle.STARRY,
            startingMutations = listOf(PhysicalMutation.NEBULA_CROWN, PhysicalMutation.CRYSTAL_WINGS),
            startingAbilities = listOf(PetAbility.GRAVITY_GLIDE, PetAbility.STAR_BURST, PetAbility.PRISM_MULTIPLIER),
            defaultDominantGenes = listOf("ELEM_COSMIC", "FUR_NEBULA", "COL_VIOLET", "FIN_COSMIC", "PERS_CURIOUS", "SIZE_NORMAL", "MUT_CROWN", "ABL_GLIDE"),
            defaultRecessiveGenes = listOf("ELEM_CRYSTAL", "FUR_SPARKLY", "COL_GOLD", "FIN_IRID", "PERS_LOYAL", "SIZE_GIANT", "MUT_WINGS", "ABL_STAR"),
            researchCostRp = 85L,
            eggCostCoins = 360L
        ),
        SpeciesDefinition(
            id = "aurora_dragon",
            name = "Dragon Candy Puff",
            family = "Mythic Dragon",
            element = "Fire",
            personality = "Brave",
            bloodline = "Celestial Line",
            favoriteFood = "Crystal Honeycomb",
            originRealm = "Marshmallow Skylands",
            inspirationTag = "Sugarflame Dragon",
            loreStory = "A royal winged dragon-puff wielding Fire and Crystal magic. Its Sugarflame Breath lights up the Marshmallow Skylands.",
            defaultPrimaryHex = "#14B8A6",
            defaultSecondaryHex = "#FBBF24",
            defaultFinish = FinishStyle.COSMIC,
            defaultAnimation = AnimationStyle.FLOATING,
            defaultEyeStyle = EyeStyle.ANIME_SPARKLE,
            startingMutations = listOf(PhysicalMutation.CRYSTAL_WINGS, PhysicalMutation.NEBULA_CROWN, PhysicalMutation.STAR_HORNS),
            startingAbilities = listOf(PetAbility.GRAVITY_GLIDE, PetAbility.PRISM_MULTIPLIER, PetAbility.TURBO_ROLL),
            defaultDominantGenes = listOf("ELEM_FIRE", "FUR_CRYSTAL", "COL_TEAL", "FIN_COSMIC", "PERS_BRAVE", "SIZE_GIANT", "MUT_CROWN", "ABL_PRISM"),
            defaultRecessiveGenes = listOf("ELEM_LIGHT", "FUR_NEBULA", "COL_GOLD", "FIN_IRID", "PERS_LOYAL", "SIZE_TITANIC", "MUT_WINGS", "ABL_GLIDE"),
            researchCostRp = 120L,
            eggCostCoins = 450L
        ),
        SpeciesDefinition(
            id = "creator_puffle",
            name = "Creator Puffle",
            family = "Creator Class",
            element = "Creation",
            personality = "Wise",
            bloodline = "Creator Line",
            favoriteFood = "Endless Star-Sweets",
            originRealm = "Hidden Realm of Endless Sweets",
            inspirationTag = "6-Star Mythic",
            loreStory = "The rarest creature in all of Sprite Hollow! Wields All Elements and Reality Candy Warp, shimmering with living galaxies and dimensional fractures.",
            defaultPrimaryHex = "#6366F1",
            defaultSecondaryHex = "#FDE047",
            defaultFinish = FinishStyle.HOLOGRAPHIC,
            defaultAnimation = AnimationStyle.PULSE_AURA,
            defaultEyeStyle = EyeStyle.ANIME_SPARKLE,
            startingMutations = listOf(PhysicalMutation.NEBULA_CROWN, PhysicalMutation.CRYSTAL_WINGS, PhysicalMutation.PIXEL_HALO, PhysicalMutation.STAR_HORNS),
            startingAbilities = listOf(PetAbility.PRISM_MULTIPLIER, PetAbility.STAR_BURST, PetAbility.GRAVITY_GLIDE, PetAbility.SHIELD_BUBBLE, PetAbility.TURBO_ROLL),
            defaultDominantGenes = listOf("ELEM_CREATION", "FUR_NEBULA", "COL_VOID", "FIN_HOLO", "PERS_LOYAL", "SIZE_TITANIC", "MUT_CROWN", "ABL_PRISM"),
            defaultRecessiveGenes = listOf("ELEM_COSMIC", "FUR_CRYSTAL", "COL_GOLD", "FIN_COSMIC", "PERS_BRAVE", "SIZE_GIANT", "MUT_WINGS", "ABL_STAR"),
            researchCostRp = 220L,
            eggCostCoins = 750L
        )
    )

    val questsList: List<HollowQuest> = listOf(
        HollowQuest(
            id = "quest_marshmallow_prince",
            title = "The Missing Marshmallow Prince",
            description = "Rescue Prince Puff from the Chocolate Goblins in Chocolate Forest by raising a Puff to Lv.2!",
            rewardLabel = "+250 Candy Coins & +30 RP",
            rewardCoins = 250L,
            rewardRp = 30L,
            requiredLevel = 2L
        ),
        HollowQuest(
            id = "quest_radioactive_cleanup",
            title = "Radioactive Cleanup",
            description = "Purify Nuclear Candy Waste in the Neon Swamps to earn a rare Radioactive Cotton Candy Egg!",
            rewardLabel = "Radioactive Egg + 150 Coins",
            rewardCoins = 150L,
            rewardRp = 25L,
            rewardEggSpeciesId = "radioactive_puffle",
            requiredLevel = 1L
        ),
        HollowQuest(
            id = "quest_rainbow_bridge",
            title = "Rainbow Bridge Repair",
            description = "Gather Rainbow Crystal Pieces across Crystal Canyon to restore the Rainbow Highlands bridge!",
            rewardLabel = "Rainbow Gummy Egg + 60 RP",
            rewardCoins = 180L,
            rewardRp = 60L,
            rewardEggSpeciesId = "gummy_shark",
            requiredLevel = 2L
        ),
        HollowQuest(
            id = "quest_galaxy_expedition",
            title = "Galaxy Sugar Expedition",
            description = "Chart the floating Marshmallow Skylands and discover starlight creatures!",
            rewardLabel = "Cosmic Galaxy Egg + 300 Coins",
            rewardCoins = 300L,
            rewardRp = 75L,
            rewardEggSpeciesId = "cosmic_star",
            requiredLevel = 3L
        ),
        HollowQuest(
            id = "boss_candy_eclipse",
            title = "World Boss: The Devourer of Sweets",
            description = "Challenge the ancient Candy Eclipse boss with your active Puffle's abilities!",
            rewardLabel = "500 Coins, 100 RP & Dragon Egg!",
            rewardCoins = 500L,
            rewardRp = 100L,
            rewardEggSpeciesId = "aurora_dragon",
            requiredLevel = 2L,
            isBossRaid = true
        )
    )

    fun computeRarityLabel(
        lineageType: String,
        finish: FinishStyle,
        mutationCount: Int,
        hasRareMutation: Boolean
    ): String {
        return when {
            lineageType == "TRIBRID" && hasRareMutation -> "Creator-Class"
            hasRareMutation || finish == FinishStyle.COSMIC -> "Mythic"
            lineageType == "TRIBRID" || finish == FinishStyle.HOLOGRAPHIC || mutationCount >= 3 -> "Legendary"
            lineageType == "HYBRID" || finish == FinishStyle.CRYSTAL || finish == FinishStyle.IRIDESCENT -> "Epic"
            mutationCount >= 2 || finish == FinishStyle.METALLIC || finish == FinishStyle.SLIME_GLOW -> "Rare"
            else -> "Common"
        }
    }

    private val speciesMap: Map<String, SpeciesDefinition> = speciesList.associateBy { it.id }

    fun getSpecies(speciesId: String): SpeciesDefinition {
        speciesMap[speciesId]?.let { return it }
        val parts = speciesId.split("_x_")
        if (parts.isNotEmpty()) {
            speciesMap[parts.first()]?.let { base ->
                return base.copy(
                    id = speciesId,
                    name = if (parts.size >= 3) "Tri-Brid ${base.name.substringBefore(" ")}" else "Hybrid ${base.name.substringBefore(" ")}",
                    loreStory = "A custom-bred multi-lineage Puffle carrying blended heritage from ${parts.joinToString(" + ") { getSpeciesNameOnly(it) }}."
                )
            }
        }
        return speciesList.first()
    }

    fun getSpeciesNameOnly(speciesId: String): String =
        speciesMap[speciesId]?.name ?: speciesId.replace('_', ' ').replaceFirstChar { it.uppercase() }

    val wardrobeItems: List<WardrobeItem> = listOf(
        WardrobeItem("hat_beanie", "Cozy Beanie", WardrobeSlot.HAT, 0L, "#F43F5E", "#FFE4E6", "Warm winter knit beanie"),
        WardrobeItem("hat_propeller", "Propeller Cap", WardrobeSlot.HAT, 120L, "#3B82F6", "#FACC15", "Classic Club-style spinning beanie!"),
        WardrobeItem("hat_crown", "Royal Crown", WardrobeSlot.HAT, 280L, "#FBBF24", "#EC4899", "Royal Sugar Line sovereign crown"),
        WardrobeItem("hat_wizard", "Star Wizard Hat", WardrobeSlot.HAT, 220L, "#6366F1", "#FDE047", "Enchanted cosmos pointed hat"),
        WardrobeItem("hat_headphones", "Neon DJ Phones", WardrobeSlot.HAT, 250L, "#1E293B", "#22D3EE", "Pulsing arcade beat headset"),
        WardrobeItem("hat_halo", "Aurora Halo", WardrobeSlot.HAT, 350L, "#34D399", "#E0F2FE", "Floating northern-lights ring"),

        WardrobeItem("outfit_hoodie", "Galaxy Hoodie", WardrobeSlot.OUTFIT, 180L, "#7C3AED", "#38BDF8", "Comfy cosmic zip-up pullover"),
        WardrobeItem("outfit_ninja", "Shinobi Scarf", WardrobeSlot.OUTFIT, 210L, "#1E1B4B", "#EF4444", "Flowing crimson stealth wrap"),
        WardrobeItem("outfit_cape", "Hero Cape", WardrobeSlot.OUTFIT, 260L, "#DC2626", "#FACC15", "Dramatic fluttering champion cape"),
        WardrobeItem("outfit_cyber", "Mecha Vest", WardrobeSlot.OUTFIT, 320L, "#0F172A", "#22C55E", "Armored neon circuit plating"),
        WardrobeItem("outfit_slurp", "Slurp Suit", WardrobeSlot.OUTFIT, 300L, "#0891B2", "#67E8F9", "Bubbling bio-gel battle suit"),

        WardrobeItem("acc_bowtie", "Dapper Bowtie", WardrobeSlot.ACCESSORY, 0L, "#EC4899", "#FDF2F8", "Snazzy crimson-pink bowtie"),
        WardrobeItem("acc_shades", "Pixel Shades", WardrobeSlot.ACCESSORY, 140L, "#09090B", "#22D3EE", "Deal-with-it neon arcade shades"),
        WardrobeItem("acc_bell", "Golden Jingle", WardrobeSlot.ACCESSORY, 160L, "#F59E0B", "#FEF3C7", "Lucky chime collar bell"),
        WardrobeItem("acc_jetpack", "Sprite Thruster", WardrobeSlot.ACCESSORY, 360L, "#64748B", "#FB7185", "Mini twin rocket pack"),
        WardrobeItem("acc_orbit", "Orbiting Stars", WardrobeSlot.ACCESSORY, 420L, "#FDE047", "#A855F7", "Three tiny moons orbiting your pet")
    )

    private val wardrobeMap = wardrobeItems.associateBy { it.id }

    fun getWardrobeItem(id: String): WardrobeItem? = wardrobeMap[id]

    val colorSwatches: List<ColorSwatch> = listOf(
        ColorSwatch("Frost Cyan", "#38BDF8"),
        ColorSwatch("Coral Blaze", "#FB7185"),
        ColorSwatch("Slurp Aqua", "#06B6D4"),
        ColorSwatch("Neon Lime", "#22C55E"),
        ColorSwatch("Nebula Violet", "#A855F7"),
        ColorSwatch("Solar Gold", "#FACC15"),
        ColorSwatch("Sakura Pink", "#F472B6"),
        ColorSwatch("Dark Truffle", "#78350F"),
        ColorSwatch("Midnight", "#312E81"),
        ColorSwatch("Crimson", "#EF4444"),
        ColorSwatch("Cloud White", "#F1F5F9"),
        ColorSwatch("Caramel", "#F59E0B")
    )

    val rareComboRecipes: List<RareComboRecipe> = listOf(
        RareComboRecipe(
            RareMutation.SOLAR_ECLIPSE,
            "Breed Lava/Thunder Puff with Phantom Marshmallow, Cosmic Galaxy, or Creator Puffle"
        ),
        RareComboRecipe(
            RareMutation.GLITCH_PRISM,
            "Breed Radioactive/Thunder/Lollipop with Rock Candy Geode or Holographic/Crystal finish"
        ),
        RareComboRecipe(
            RareMutation.AURORA_SERAPH,
            "Breed Frostberry/Dragon Candy with Cosmic Galaxy or Cosmic/Iridescent finish"
        ),
        RareComboRecipe(
            RareMutation.SLURP_OVERDRIVE,
            "Breed Bubbleberry Slurp / Radioactive Cotton with Lava Cinnamon or Thunder Gummy"
        ),
        RareComboRecipe(
            RareMutation.SAKURA_NEBULA,
            "Breed Pink Cotton Candy / Mossmallow with Cosmic Galaxy, Dragon Candy, or Slurp"
        ),
        RareComboRecipe(
            RareMutation.HYPER_TRIBRID_APEX,
            "Perform a 3-Parent Tri-Brid Splice combining 3 distinct species!"
        )
    )

    val sanctuaryLevels: List<SanctuaryLevel> = listOf(
        SanctuaryLevel(
            levelNumber = 1,
            biomeId = "LOLLIPOP_MEADOWS",
            title = "Lollipop Meadows",
            subtitle = "Sweet beginner slopes & sugar clouds",
            goalMeters = 140L,
            rewardCoins = 45L,
            rewardRp = 15L,
            featuredJuice = PowerJuice.TURBO_BERRY,
            skyTopHex = "#150C38",
            skyBottomHex = "#282F7A",
            hillTopHex = "#38BDF8",
            hillBottomHex = "#1D4ED8",
            ridgeAccentHex = "#F9A8D4"
        ),
        SanctuaryLevel(
            levelNumber = 2,
            biomeId = "CHOCOLATE_FOREST",
            title = "Chocolate Forest",
            subtitle = "Rich cocoa hills & caramel drops",
            goalMeters = 200L,
            rewardCoins = 60L,
            rewardRp = 18L,
            featuredJuice = PowerJuice.MAGNET_NECTAR,
            skyTopHex = "#26120E",
            skyBottomHex = "#78350F",
            hillTopHex = "#F59E0B",
            hillBottomHex = "#92400E",
            ridgeAccentHex = "#FDE68A"
        ),
        SanctuaryLevel(
            levelNumber = 3,
            biomeId = "NEON_SWAMPS",
            title = "Neon Swamp",
            subtitle = "Glowing slime ramps & reactor fizz",
            goalMeters = 260L,
            rewardCoins = 75L,
            rewardRp = 22L,
            featuredJuice = PowerJuice.SLURP_SHIELD,
            skyTopHex = "#06231C",
            skyBottomHex = "#164E63",
            hillTopHex = "#4ADE80",
            hillBottomHex = "#047857",
            ridgeAccentHex = "#A3E635"
        ),
        SanctuaryLevel(
            levelNumber = 4,
            biomeId = "CRYSTAL_CANYON",
            title = "Crystal Canyon",
            subtitle = "Gemstone ridges & prism caverns",
            goalMeters = 320L,
            rewardCoins = 90L,
            rewardRp = 25L,
            featuredJuice = PowerJuice.PRISM_STAR,
            skyTopHex = "#170B3B",
            skyBottomHex = "#4C1D95",
            hillTopHex = "#E879F9",
            hillBottomHex = "#6D28D9",
            ridgeAccentHex = "#67E8F9"
        ),
        SanctuaryLevel(
            levelNumber = 5,
            biomeId = "RAINBOW_HIGHLANDS",
            title = "Rainbow Highlands",
            subtitle = "Floating falls & gravity arcs",
            goalMeters = 380L,
            rewardCoins = 105L,
            rewardRp = 28L,
            featuredJuice = PowerJuice.TURBO_BERRY,
            skyTopHex = "#2A0C4E",
            skyBottomHex = "#1D4ED8",
            hillTopHex = "#F472B6",
            hillBottomHex = "#7C3AED",
            ridgeAccentHex = "#FDE047"
        ),
        SanctuaryLevel(
            levelNumber = 6,
            biomeId = "FROSTING_PEAKS",
            title = "Frosting Peaks",
            subtitle = "Peppermint glaciers & snow crests",
            goalMeters = 450L,
            rewardCoins = 120L,
            rewardRp = 32L,
            featuredJuice = PowerJuice.SLURP_SHIELD,
            skyTopHex = "#0B1D36",
            skyBottomHex = "#1E40AF",
            hillTopHex = "#E0F2FE",
            hillBottomHex = "#0284C7",
            ridgeAccentHex = "#7DD3FC"
        ),
        SanctuaryLevel(
            levelNumber = 7,
            biomeId = "MOLTEN_FUDGE_VOLCANO",
            title = "Fudge Volcano",
            subtitle = "Hot caramel lava & ember launches",
            goalMeters = 520L,
            rewardCoins = 135L,
            rewardRp = 36L,
            featuredJuice = PowerJuice.TURBO_BERRY,
            skyTopHex = "#2F0E12",
            skyBottomHex = "#991B1B",
            hillTopHex = "#FB7185",
            hillBottomHex = "#B45309",
            ridgeAccentHex = "#FACC15"
        ),
        SanctuaryLevel(
            levelNumber = 8,
            biomeId = "MARSHMALLOW_SKYLANDS",
            title = "Skylands",
            subtitle = "Whipped cloud islands & sky rings",
            goalMeters = 600L,
            rewardCoins = 150L,
            rewardRp = 42L,
            featuredJuice = PowerJuice.MAGNET_NECTAR,
            skyTopHex = "#1E1B4B",
            skyBottomHex = "#4338CA",
            hillTopHex = "#C4B5FD",
            hillBottomHex = "#6366F1",
            ridgeAccentHex = "#F8FAFC"
        ),
        SanctuaryLevel(
            levelNumber = 9,
            biomeId = "COSMIC_EXPANSE",
            title = "Cosmic Expanse",
            subtitle = "Starfall void & dimensional finale",
            goalMeters = 700L,
            rewardCoins = 180L,
            rewardRp = 50L,
            featuredJuice = PowerJuice.PRISM_STAR,
            skyTopHex = "#060414",
            skyBottomHex = "#1E1B4B",
            hillTopHex = "#A855F7",
            hillBottomHex = "#312E81",
            ridgeAccentHex = "#FDE047"
        )
    )

    fun getLevel(levelNumber: Int): SanctuaryLevel =
        sanctuaryLevels.firstOrNull { it.levelNumber == levelNumber } ?: sanctuaryLevels.first()

    fun getLevelForBiome(biomeId: String): SanctuaryLevel =
        sanctuaryLevels.firstOrNull { it.biomeId == biomeId } ?: sanctuaryLevels.first()
}
