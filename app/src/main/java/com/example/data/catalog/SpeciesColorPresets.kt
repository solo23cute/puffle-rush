package com.example.data.catalog

/**
 * Coat variants for each creature family, matching the 15-creature reference sheet so a Black Cat,
 * Golden Retriever or Red Dragon can be picked without adding a new species. Every preset is a
 * plain [ColorSwatch]: the styling screen feeds it through `customTintHex` and the Creator Forge
 * through `primaryColorHex`, so genes are untouched and the variants stay interchangeable with the
 * global swatch list. The first entry of each family is its natural coat.
 */
object SpeciesColorPresets {

    private val presetsBySpecies: Map<String, List<ColorSwatch>> = mapOf(
        "cat_puff" to listOf(
            ColorSwatch("Cat Puffle", "#E5E7EB"),
            ColorSwatch("Black Cat Puffle", "#374151"),
            ColorSwatch("Orange Tabby Cat Puffle", "#F59E0B"),
            ColorSwatch("Munchkin Cat Puffle", "#C08A5A"),
            ColorSwatch("Russian Blue Cat Puffle", "#94A3B8"),
            ColorSwatch("Siamese Cat Puffle", "#F3E3D3"),
            ColorSwatch("Calico Cat Puffle", "#F9D9B0")
        ),
        "dog_puff" to listOf(
            ColorSwatch("Dog Puffle", "#D6A56B"),
            ColorSwatch("Black Dog Puffle", "#374151"),
            ColorSwatch("Golden Retriever Puffle", "#F5B942"),
            ColorSwatch("Husky Puffle", "#E2E8F0")
        ),
        "dragon_puff" to listOf(
            ColorSwatch("Dragon Puffle", "#38BDF8"),
            ColorSwatch("Blue Dragon Puffle", "#60A5FA"),
            ColorSwatch("Green Dragon Puffle", "#4ADE80"),
            ColorSwatch("Red Dragon Puffle", "#EF4444")
        ),
        "crystal_puff" to listOf(
            ColorSwatch("Crystal Puffle", "#7DD3FC"),
            ColorSwatch("Blue Crystal Puffle", "#3B82F6"),
            ColorSwatch("Purple Crystal Puffle", "#A78BFA"),
            ColorSwatch("Pink Crystal Puffle", "#F9A8D4")
        ),
        "ghost_puff" to listOf(
            ColorSwatch("Ghost Puffle", "#E9D5FF"),
            ColorSwatch("White Ghost Puffle", "#F8FAFC"),
            ColorSwatch("Purple Ghost Puffle", "#A855F7"),
            ColorSwatch("Green Ghost Puffle", "#86EFAC")
        ),
        "raccoon_puff" to listOf(
            ColorSwatch("Raccoon Puffle", "#94A3B8"),
            ColorSwatch("Green Raccoon Puffle", "#4ADE80"),
            ColorSwatch("Orange Raccoon Puffle", "#F97316"),
            ColorSwatch("Pink Raccoon Puffle", "#F472B6"),
            ColorSwatch("Blue Raccoon Puffle", "#60A5FA"),
            ColorSwatch("White Raccoon Puffle", "#F8FAFC"),
            ColorSwatch("Purple Raccoon Puffle", "#A855F7")
        ),
        "deer_puff" to listOf(
            ColorSwatch("Deer Puffle", "#D6B48C"),
            ColorSwatch("Blue Deer Puffle", "#60A5FA"),
            ColorSwatch("Black Deer Puffle", "#374151"),
            ColorSwatch("Red Deer Puffle", "#EF4444"),
            ColorSwatch("Purple Deer Puffle", "#A855F7"),
            ColorSwatch("White Deer Puffle", "#F8FAFC"),
            ColorSwatch("Green Deer Puffle", "#4ADE80")
        ),
        "rabbit_puff" to listOf(
            ColorSwatch("Rabbit Puffle", "#FBCFE8"),
            ColorSwatch("Green Rabbit Puffle", "#4ADE80"),
            ColorSwatch("White Rabbit Puffle", "#F8FAFC"),
            ColorSwatch("Red Rabbit Puffle", "#EF4444"),
            ColorSwatch("Blue Rabbit Puffle", "#60A5FA"),
            ColorSwatch("Black Rabbit Puffle", "#374151"),
            ColorSwatch("Orange Rabbit Puffle", "#F97316")
        ),
        "unicorn_puff" to listOf(
            ColorSwatch("Unicorn Puffle", "#F5F3FF"),
            ColorSwatch("Black Unicorn Puffle", "#374151"),
            ColorSwatch("White Unicorn Puffle", "#F8FAFC"),
            ColorSwatch("Pink Unicorn Puffle", "#F472B6")
        ),
        "alien_puff" to listOf(
            ColorSwatch("Alien Puffle", "#86EFAC"),
            ColorSwatch("Purple Alien Puffle", "#A855F7"),
            ColorSwatch("Blue Alien Puffle", "#60A5FA"),
            ColorSwatch("Orange Alien Puffle", "#F97316"),
            ColorSwatch("Yellow Alien Puffle", "#FACC15")
        ),
        "snowman_puff" to listOf(
            ColorSwatch("Snowman Puffle", "#F8FAFC"),
            ColorSwatch("Blue Snowman Puffle", "#BFDBFE")
        ),
        "trex_puff" to listOf(
            ColorSwatch("T-Rex Puffle", "#FCA5A5"),
            ColorSwatch("Green T-Rex Puffle", "#4ADE80"),
            ColorSwatch("Blue T-Rex Puffle", "#60A5FA"),
            ColorSwatch("Red T-Rex Puffle", "#EF4444"),
            ColorSwatch("Yellow T-Rex Puffle", "#FACC15"),
            ColorSwatch("Purple T-Rex Puffle", "#A855F7"),
            ColorSwatch("Orange T-Rex Puffle", "#F97316")
        ),
        "triceratops_puff" to listOf(
            ColorSwatch("Triceratops Puffle", "#FDBA74"),
            ColorSwatch("Green Triceratops Puffle", "#4ADE80"),
            ColorSwatch("Blue Triceratops Puffle", "#60A5FA"),
            ColorSwatch("Red Triceratops Puffle", "#EF4444"),
            ColorSwatch("Yellow Triceratops Puffle", "#FACC15"),
            ColorSwatch("Purple Triceratops Puffle", "#A855F7"),
            ColorSwatch("Orange Triceratops Puffle", "#F97316")
        ),
        "stegosaurus_puff" to listOf(
            ColorSwatch("Stegosaurus Puffle", "#A3E635"),
            ColorSwatch("Green Stegosaurus Puffle", "#22C55E"),
            ColorSwatch("Blue Stegosaurus Puffle", "#60A5FA"),
            ColorSwatch("Red Stegosaurus Puffle", "#EF4444"),
            ColorSwatch("Yellow Stegosaurus Puffle", "#FACC15"),
            ColorSwatch("Purple Stegosaurus Puffle", "#A855F7"),
            ColorSwatch("Orange Stegosaurus Puffle", "#F97316")
        ),
        "border_collie_puff" to listOf(
            ColorSwatch("Border Collie Puffle", "#F8FAFC"),
            ColorSwatch("Black Border Collie Puffle", "#374151"),
            ColorSwatch("White Border Collie Puffle", "#FFFFFF"),
            ColorSwatch("Brown Border Collie Puffle", "#8B5E3C")
        ),
        // The launcher-icon mascot, available in its own coat colors.
        "icon_puffle" to listOf(
            ColorSwatch("Icon Puffle", "#5EEAD4"),
            ColorSwatch("Blue Icon Puffle", "#38BDF8"),
            ColorSwatch("Purple Icon Puffle", "#A855F7"),
            ColorSwatch("Pink Icon Puffle", "#F472B6"),
            ColorSwatch("Gold Icon Puffle", "#FACC15"),
            ColorSwatch("Midnight Icon Puffle", "#334155")
        )
    )

    /** Coat presets for one species, empty for species that only use the global swatch list. */
    fun forSpecies(speciesId: String): List<ColorSwatch> = presetsBySpecies[speciesId].orEmpty()

    fun bySpecies(): Map<String, List<ColorSwatch>> = presetsBySpecies
}
