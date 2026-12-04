package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Defines the classic Club Penguin puffball top-crest style.
 * All styles preserve smooth rounded left/right fur contours with zero side triangles.
 */
enum class PuffleTuftStyle(val label: String) {
    CLASSIC_SWEEP("Classic Top Sweep"),
    CURLY_CLOUD("Fluffy Cloud Tuft"),
    FLAME_SWIRL("Blazing Top Crest"),
    CRYSTAL_PLUME("Prism Hair Plume"),
    SWIRL_CREST("Candy Swirl Crest"),
    COSMIC_CROWN("Starfall Crown Tuft")
}

/**
 * Holds visual sprite metadata and classic Club Penguin style configuration for a Puffle species.
 * Side triangles are explicitly disallowed (`hasSideTriangles = false`) to keep the authentic
 * rounded puffball silhouette with expressive top-tuft plumes and glossy eyes.
 */
data class PuffleAssetModel(
    val speciesId: String,
    val spriteKey: String,
    val displayName: String,
    val primaryHex: String,
    val secondaryHex: String,
    val cheekHighlightHex: String,
    val tuftStyle: PuffleTuftStyle,
    val crestCount: Int = 4,
    val finishStyle: FinishStyle = FinishStyle.GLOSSY,
    val eyeStyle: EyeStyle = EyeStyle.STARRY,
    val hasSideTriangles: Boolean = false,
    @DrawableRes val badgeDrawableResId: Int = R.drawable.ic_puffle_icon
) {
    val isClassicRoundStyle: Boolean
        get() = !hasSideTriangles && crestCount in 3..6

    companion object {
        val defaultAsset: PuffleAssetModel = PuffleAssetModel(
            speciesId = "frost_puffle",
            spriteKey = "sprite_puffle_frostberry",
            displayName = "Frostberry Puff",
            primaryHex = "#38BDF8",
            secondaryHex = "#E0F2FE",
            cheekHighlightHex = "#F9A8D4",
            tuftStyle = PuffleTuftStyle.CLASSIC_SWEEP,
            crestCount = 4,
            finishStyle = FinishStyle.IRIDESCENT,
            eyeStyle = EyeStyle.STARRY,
            hasSideTriangles = false
        )

        val spriteRegistry: Map<String, PuffleAssetModel> = listOf(
            defaultAsset,
            PuffleAssetModel(
                speciesId = "ember_puffle",
                spriteKey = "sprite_puffle_ember",
                displayName = "Lava Cinnamon Puff",
                primaryHex = "#FB7185",
                secondaryHex = "#FDE047",
                cheekHighlightHex = "#FCA5A5",
                tuftStyle = PuffleTuftStyle.FLAME_SWIRL,
                crestCount = 5,
                finishStyle = FinishStyle.GLOSSY,
                eyeStyle = EyeStyle.FIERY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "slime_sprite",
                spriteKey = "sprite_puffle_slime",
                displayName = "Bubbleberry Slurp",
                primaryHex = "#06B6D4",
                secondaryHex = "#67E8F9",
                cheekHighlightHex = "#A5F3FC",
                tuftStyle = PuffleTuftStyle.CURLY_CLOUD,
                crestCount = 4,
                finishStyle = FinishStyle.SLIME_GLOW,
                eyeStyle = EyeStyle.ANIME_SPARKLE,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "cotton_candy_puffle",
                spriteKey = "sprite_puffle_cotton_candy",
                displayName = "Pink Cotton Candy",
                primaryHex = "#F472B6",
                secondaryHex = "#93C5FD",
                cheekHighlightHex = "#FBCFE8",
                tuftStyle = PuffleTuftStyle.CURLY_CLOUD,
                crestCount = 4,
                finishStyle = FinishStyle.MATTE,
                eyeStyle = EyeStyle.ANIME_SPARKLE,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "chocolate_puffle",
                spriteKey = "sprite_puffle_chocolate",
                displayName = "Dark Truffle Puff",
                primaryHex = "#78350F",
                secondaryHex = "#FDE68A",
                cheekHighlightHex = "#FDBA74",
                tuftStyle = PuffleTuftStyle.CLASSIC_SWEEP,
                crestCount = 4,
                finishStyle = FinishStyle.GLOSSY,
                eyeStyle = EyeStyle.SLEEPY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "radioactive_puffle",
                spriteKey = "sprite_puffle_radioactive",
                displayName = "Radioactive Cotton",
                primaryHex = "#22C55E",
                secondaryHex = "#A3E635",
                cheekHighlightHex = "#BEF264",
                tuftStyle = PuffleTuftStyle.FLAME_SWIRL,
                crestCount = 5,
                finishStyle = FinishStyle.SLIME_GLOW,
                eyeStyle = EyeStyle.FIERY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "rock_candy_puffle",
                spriteKey = "sprite_puffle_rock_candy",
                displayName = "Rock Candy Geode",
                primaryHex = "#E879F9",
                secondaryHex = "#38BDF8",
                cheekHighlightHex = "#F0ABFC",
                tuftStyle = PuffleTuftStyle.CRYSTAL_PLUME,
                crestCount = 5,
                finishStyle = FinishStyle.CRYSTAL,
                eyeStyle = EyeStyle.STARRY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "lollipop_swirl",
                spriteKey = "sprite_puffle_lollipop",
                displayName = "Hypnotic Lollipop",
                primaryHex = "#EC4899",
                secondaryHex = "#FACC15",
                cheekHighlightHex = "#F9A8D4",
                tuftStyle = PuffleTuftStyle.SWIRL_CREST,
                crestCount = 5,
                finishStyle = FinishStyle.HOLOGRAPHIC,
                eyeStyle = EyeStyle.DIZZY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "caramel_puff",
                spriteKey = "sprite_puffle_caramel",
                displayName = "Golden Caramel",
                primaryHex = "#F59E0B",
                secondaryHex = "#FEF3C7",
                cheekHighlightHex = "#FDE68A",
                tuftStyle = PuffleTuftStyle.CLASSIC_SWEEP,
                crestCount = 4,
                finishStyle = FinishStyle.GLOSSY,
                eyeStyle = EyeStyle.ANIME_SPARKLE,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "gummy_shark",
                spriteKey = "sprite_puffle_gummy_shark",
                displayName = "Rainbow Gummy Shark",
                primaryHex = "#3B82F6",
                secondaryHex = "#F472B6",
                cheekHighlightHex = "#93C5FD",
                tuftStyle = PuffleTuftStyle.SWIRL_CREST,
                crestCount = 4,
                finishStyle = FinishStyle.SLIME_GLOW,
                eyeStyle = EyeStyle.STARRY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "thunder_gummy",
                spriteKey = "sprite_puffle_thunder_gummy",
                displayName = "Thunder Gummy Zap",
                primaryHex = "#FACC15",
                secondaryHex = "#38BDF8",
                cheekHighlightHex = "#FEF08A",
                tuftStyle = PuffleTuftStyle.FLAME_SWIRL,
                crestCount = 5,
                finishStyle = FinishStyle.METALLIC,
                eyeStyle = EyeStyle.CYBER_VISOR,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "mossmallow_puff",
                spriteKey = "sprite_puffle_mossmallow",
                displayName = "Mossmallow Bloom",
                primaryHex = "#10B981",
                secondaryHex = "#A7F3D0",
                cheekHighlightHex = "#6EE7B7",
                tuftStyle = PuffleTuftStyle.CURLY_CLOUD,
                crestCount = 4,
                finishStyle = FinishStyle.MATTE,
                eyeStyle = EyeStyle.SLEEPY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "phantom_cotton",
                spriteKey = "sprite_puffle_phantom",
                displayName = "Phantom Marshmallow",
                primaryHex = "#4C1D95",
                secondaryHex = "#F43F5E",
                cheekHighlightHex = "#FDA4AF",
                tuftStyle = PuffleTuftStyle.COSMIC_CROWN,
                crestCount = 5,
                finishStyle = FinishStyle.IRIDESCENT,
                eyeStyle = EyeStyle.FIERY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "cosmic_star",
                spriteKey = "sprite_puffle_cosmic",
                displayName = "Cosmic Galaxy Puff",
                primaryHex = "#A855F7",
                secondaryHex = "#FDE047",
                cheekHighlightHex = "#E9D5FF",
                tuftStyle = PuffleTuftStyle.COSMIC_CROWN,
                crestCount = 5,
                finishStyle = FinishStyle.COSMIC,
                eyeStyle = EyeStyle.STARRY,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "aurora_dragon",
                spriteKey = "sprite_puffle_aurora_dragon",
                displayName = "Dragon Candy Puff",
                primaryHex = "#14B8A6",
                secondaryHex = "#FBBF24",
                cheekHighlightHex = "#99F6E4",
                tuftStyle = PuffleTuftStyle.CRYSTAL_PLUME,
                crestCount = 6,
                finishStyle = FinishStyle.COSMIC,
                eyeStyle = EyeStyle.ANIME_SPARKLE,
                hasSideTriangles = false
            ),
            PuffleAssetModel(
                speciesId = "creator_puffle",
                spriteKey = "sprite_puffle_creator",
                displayName = "Creator Puffle",
                primaryHex = "#6366F1",
                secondaryHex = "#FDE047",
                cheekHighlightHex = "#FDE68A",
                tuftStyle = PuffleTuftStyle.COSMIC_CROWN,
                crestCount = 6,
                finishStyle = FinishStyle.HOLOGRAPHIC,
                eyeStyle = EyeStyle.ANIME_SPARKLE,
                hasSideTriangles = false
            )
        ).associateBy { it.speciesId }

        fun forSpecies(speciesId: String): PuffleAssetModel =
            (spriteRegistry[speciesId] ?: defaultAsset).copy(hasSideTriangles = false)

        fun forPet(pet: PetRecord): PuffleAssetModel {
            val base = forSpecies(pet.speciesId)
            return base.copy(
                displayName = pet.name.ifBlank { base.displayName },
                primaryHex = pet.effectiveBodyHex,
                secondaryHex = pet.secondaryColorHex,
                finishStyle = pet.finishEnum,
                eyeStyle = pet.eyeEnum,
                hasSideTriangles = false
            )
        }

        fun allSpeciesAssets(): List<PuffleAssetModel> = spriteRegistry.values.toList()
    }
}
