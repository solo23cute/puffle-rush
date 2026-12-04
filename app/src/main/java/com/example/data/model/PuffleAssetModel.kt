package com.example.data.model

/**
 * Optional creature silhouette layered over the classic round puffball: ears, horns, antlers,
 * frills, plates and markings that make a species read as its animal family.
 */
enum class PuffleCreatureStyle(val label: String) {
    NONE(""),
    CAT("Cat"),
    DOG("Dog"),
    DRAGON("Dragon"),
    CRYSTAL("Crystal"),
    GHOST("Ghost"),
    RACCOON("Raccoon"),
    DEER("Deer"),
    RABBIT("Rabbit"),
    UNICORN("Unicorn"),
    ALIEN("Alien"),
    SNOWMAN("Snowman"),
    TREX("T-Rex"),
    TRICERATOPS("Triceratops"),
    STEGOSAURUS("Stegosaurus"),
    BORDER_COLLIE("Border Collie")
}

enum class PuffleTuftStyle(val label: String) {
    CLASSIC_SWEEP("Classic Top Sweep"),
    CURLY_CLOUD("Fluffy Cloud Tuft"),
    FLAME_SWIRL("Blazing Top Crest"),
    CRYSTAL_PLUME("Prism Hair Plume"),
    SWIRL_CREST("Candy Swirl Crest"),
    COSMIC_CROWN("Starfall Crown Tuft")
}

/**
 * Sprite data for one species. Built by `SpeciesSprites` from the species catalog, which stays the
 * single source of truth for names, coats, finishes and eyes.
 */
data class PuffleAssetModel(
    val speciesId: String,
    val displayName: String,
    val primaryHex: String,
    val secondaryHex: String,
    val cheekHighlightHex: String,
    val tuftStyle: PuffleTuftStyle = PuffleTuftStyle.CLASSIC_SWEEP,
    val crestCount: Int = 4,
    val finishStyle: FinishStyle = FinishStyle.GLOSSY,
    val eyeStyle: EyeStyle = EyeStyle.STARRY,
    val creatureStyle: PuffleCreatureStyle = PuffleCreatureStyle.NONE
)
