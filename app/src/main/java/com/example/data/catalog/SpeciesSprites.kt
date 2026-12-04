package com.example.data.catalog

import com.example.data.model.PetRecord
import com.example.data.model.PuffleAssetModel
import com.example.data.model.PuffleCreatureStyle
import com.example.data.model.PuffleTuftStyle

/**
 * Builds the sprite for every catalog species, so the catalog stays the single source of truth for
 * names, coats, finishes and eyes. This lives in the catalog package because it reads
 * [GameCatalog]; the model package only owns the [PuffleAssetModel] data type.
 */
object SpeciesSprites {

    private const val FALLBACK_SPECIES_ID = "frost_puffle"

    /** Sprite-only overrides; every other field comes from the catalog species. */
    private data class SpeciesSkin(
        val cheekHex: String,
        val tuftStyle: PuffleTuftStyle = PuffleTuftStyle.CLASSIC_SWEEP,
        val crestCount: Int = 4,
        val creatureStyle: PuffleCreatureStyle = PuffleCreatureStyle.NONE
    )

    private val skins: Map<String, SpeciesSkin> = mapOf(
        "frost_puffle" to SpeciesSkin("#F9A8D4", PuffleTuftStyle.CLASSIC_SWEEP, 4),
        "ember_puffle" to SpeciesSkin("#FCA5A5", PuffleTuftStyle.FLAME_SWIRL, 5),
        "slime_sprite" to SpeciesSkin("#A5F3FC", PuffleTuftStyle.CURLY_CLOUD, 4),
        "cotton_candy_puffle" to SpeciesSkin("#FBCFE8", PuffleTuftStyle.CURLY_CLOUD, 4),
        "chocolate_puffle" to SpeciesSkin("#FDBA74", PuffleTuftStyle.CLASSIC_SWEEP, 4),
        "radioactive_puffle" to SpeciesSkin("#BEF264", PuffleTuftStyle.FLAME_SWIRL, 5),
        "rock_candy_puffle" to SpeciesSkin("#F0ABFC", PuffleTuftStyle.CRYSTAL_PLUME, 5),
        "lollipop_swirl" to SpeciesSkin("#F9A8D4", PuffleTuftStyle.SWIRL_CREST, 5),
        "caramel_puff" to SpeciesSkin("#FDE68A", PuffleTuftStyle.CLASSIC_SWEEP, 4),
        "gummy_shark" to SpeciesSkin("#93C5FD", PuffleTuftStyle.SWIRL_CREST, 4),
        "thunder_gummy" to SpeciesSkin("#FEF08A", PuffleTuftStyle.FLAME_SWIRL, 5),
        "mossmallow_puff" to SpeciesSkin("#6EE7B7", PuffleTuftStyle.CURLY_CLOUD, 4),
        "phantom_cotton" to SpeciesSkin("#FDA4AF", PuffleTuftStyle.COSMIC_CROWN, 5),
        "cosmic_star" to SpeciesSkin("#E9D5FF", PuffleTuftStyle.COSMIC_CROWN, 5),
        "aurora_dragon" to SpeciesSkin("#99F6E4", PuffleTuftStyle.CRYSTAL_PLUME, 6),
        "creator_puffle" to SpeciesSkin("#FDE68A", PuffleTuftStyle.COSMIC_CROWN, 6),
        "crystal_koi" to SpeciesSkin("#A5F3FC", PuffleTuftStyle.CRYSTAL_PLUME, 5),
        "neon_gecko" to SpeciesSkin("#D9F99D", PuffleTuftStyle.FLAME_SWIRL, 4),
        "honey_panda" to SpeciesSkin("#FDE68A", PuffleTuftStyle.CLASSIC_SWEEP, 4),
        "prism_bunny" to SpeciesSkin("#FBCFE8", PuffleTuftStyle.CRYSTAL_PLUME, 5),
        "shadow_bat" to SpeciesSkin("#FDA4AF", PuffleTuftStyle.CURLY_CLOUD, 4),
        "coral_otter" to SpeciesSkin("#FDBA74", PuffleTuftStyle.SWIRL_CREST, 4),
        // Creature families draw their own ears/horns/plates, so they carry no candy tuft.
        "cat_puff" to SpeciesSkin("#F9A8D4", creatureStyle = PuffleCreatureStyle.CAT),
        "dog_puff" to SpeciesSkin("#FDBA74", creatureStyle = PuffleCreatureStyle.DOG),
        "dragon_puff" to SpeciesSkin("#7DD3FC", creatureStyle = PuffleCreatureStyle.DRAGON),
        "crystal_puff" to SpeciesSkin("#C4B5FD", creatureStyle = PuffleCreatureStyle.CRYSTAL),
        "ghost_puff" to SpeciesSkin("#D8B4FE", creatureStyle = PuffleCreatureStyle.GHOST),
        "raccoon_puff" to SpeciesSkin("#E2E8F0", creatureStyle = PuffleCreatureStyle.RACCOON),
        "deer_puff" to SpeciesSkin("#FCD34D", creatureStyle = PuffleCreatureStyle.DEER),
        "rabbit_puff" to SpeciesSkin("#F9A8D4", creatureStyle = PuffleCreatureStyle.RABBIT),
        "unicorn_puff" to SpeciesSkin("#FBCFE8", creatureStyle = PuffleCreatureStyle.UNICORN),
        "alien_puff" to SpeciesSkin("#BBF7D0", creatureStyle = PuffleCreatureStyle.ALIEN),
        "snowman_puff" to SpeciesSkin("#FCA5A5", creatureStyle = PuffleCreatureStyle.SNOWMAN),
        "trex_puff" to SpeciesSkin("#FDA4AF", creatureStyle = PuffleCreatureStyle.TREX),
        "triceratops_puff" to SpeciesSkin("#FDBA74", creatureStyle = PuffleCreatureStyle.TRICERATOPS),
        "stegosaurus_puff" to SpeciesSkin("#BEF264", creatureStyle = PuffleCreatureStyle.STEGOSAURUS),
        "border_collie_puff" to SpeciesSkin("#E2E8F0", creatureStyle = PuffleCreatureStyle.BORDER_COLLIE),
        "icon_puffle" to SpeciesSkin("#F9A8D4", PuffleTuftStyle.COSMIC_CROWN, 5)
    )

    val bySpeciesId: Map<String, PuffleAssetModel> = GameCatalog.speciesList.associate { spec ->
        val skin = skins.getValue(spec.id)
        spec.id to PuffleAssetModel(
            speciesId = spec.id,
            displayName = spec.name,
            primaryHex = spec.defaultPrimaryHex,
            secondaryHex = spec.defaultSecondaryHex,
            cheekHighlightHex = skin.cheekHex,
            tuftStyle = skin.tuftStyle,
            crestCount = skin.crestCount,
            finishStyle = spec.defaultFinish,
            eyeStyle = spec.defaultEyeStyle,
            creatureStyle = skin.creatureStyle
        )
    }

    fun forSpecies(speciesId: String): PuffleAssetModel =
        bySpeciesId[speciesId] ?: bySpeciesId.getValue(FALLBACK_SPECIES_ID)

    fun forPet(pet: PetRecord): PuffleAssetModel {
        val base = forSpecies(pet.speciesId)
        return base.copy(
            displayName = pet.name.ifBlank { base.displayName },
            primaryHex = pet.effectiveBodyHex,
            secondaryHex = pet.secondaryColorHex,
            finishStyle = pet.finishEnum,
            eyeStyle = pet.eyeEnum
        )
    }

    fun all(): List<PuffleAssetModel> = bySpeciesId.values.toList()
}
