package com.example.domain

import android.graphics.Color
import com.example.data.catalog.GameCatalog
import com.example.data.model.AnimationStyle
import com.example.data.model.EggRecord
import com.example.data.model.EggType
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.LineageType
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PhysicalMutation
import com.example.data.model.RareMutation
import kotlin.math.roundToInt
import kotlin.random.Random

data class BreedingPreview(
    val lineageType: LineageType,
    val blendedPrimaryHex: String,
    val blendedSecondaryHex: String,
    val possibleFinishes: List<FinishStyle>,
    val possibleMutations: List<PhysicalMutation>,
    val possibleAbilities: List<PetAbility>,
    val hiddenCarrierGenes: List<String>,
    val rareMutationChancePercent: Int,
    val potentialRareMutations: List<RareMutation>
)

object GeneticsEngine {

    private val geneColorMap: Map<String, String> = mapOf(
        "COL_CYAN" to "#38BDF8",
        "COL_VIOLET" to "#A855F7",
        "COL_CORAL" to "#FB7185",
        "COL_GOLD" to "#FACC15",
        "COL_AQUA" to "#06B6D4",
        "COL_MINT" to "#34D399",
        "COL_LIME" to "#22C55E",
        "COL_EMERALD" to "#10B981",
        "COL_INDIGO" to "#4C1D95",
        "COL_CRIMSON" to "#F43F5E",
        "COL_ROSE" to "#F472B6",
        "COL_MAGENTA" to "#EC4899",
        "COL_TEAL" to "#14B8A6",
        "COL_VOID" to "#312E81"
    )

    private val geneFinishMap: Map<String, FinishStyle> = mapOf(
        "FIN_MATTE" to FinishStyle.MATTE,
        "FIN_GLOSSY" to FinishStyle.GLOSSY,
        "FIN_METALLIC" to FinishStyle.METALLIC,
        "FIN_IRID" to FinishStyle.IRIDESCENT,
        "FIN_HOLO" to FinishStyle.HOLOGRAPHIC,
        "FIN_CRYSTAL" to FinishStyle.CRYSTAL,
        "FIN_COSMIC" to FinishStyle.COSMIC,
        "FIN_SLIME" to FinishStyle.SLIME_GLOW
    )

    private val geneMutationMap: Map<String, PhysicalMutation> =
        PhysicalMutation.entries.associateBy { it.geneCode }

    private val geneAbilityMap: Map<String, PetAbility> =
        PetAbility.entries.associateBy { it.geneCode }

    fun createStarterPet(
        userId: String,
        speciesId: String,
        customName: String,
        isFavorite: Boolean = false
    ): PetRecord {
        val spec = GameCatalog.getSpecies(speciesId)
        return PetRecord(
            userId = userId,
            name = customName,
            speciesId = spec.id,
            lineageType = LineageType.PURE.name,
            generation = 1L,
            parentNames = emptyList(),
            primaryColorHex = spec.defaultPrimaryHex,
            secondaryColorHex = spec.defaultSecondaryHex,
            customTintHex = null,
            finishStyle = spec.defaultFinish.name,
            animationStyle = spec.defaultAnimation.name,
            eyeStyle = spec.defaultEyeStyle.name,
            physicalMutations = spec.startingMutations.map { it.name },
            rareMutationId = null,
            dominantGenes = spec.defaultDominantGenes,
            recessiveGenes = spec.defaultRecessiveGenes,
            mutationPotential = 25L,
            abilities = spec.startingAbilities.map { it.name },
            hunger = 82L,
            hygiene = 88L,
            happiness = 92L,
            xp = 0L,
            level = 1L,
            equippedHatId = "",
            equippedOutfitId = "",
            equippedAccessoryId = "",
            customLoreNote = "",
            favoriteFlag = isFavorite
        )
    }

    fun createEggFromSpecies(
        userId: String,
        speciesId: String,
        eggType: EggType
    ): EggRecord {
        val spec = GameCatalog.getSpecies(speciesId)
        val rng = Random.Default
        // Slight natural genetic variation when hatching a wild or research egg
        val rolledFinish = if (rng.nextFloat() < 0.25f) {
            spec.defaultRecessiveGenes.firstNotNullOfOrNull { geneFinishMap[it] } ?: spec.defaultFinish
        } else {
            spec.defaultFinish
        }
        val extraMutation = if (rng.nextFloat() < 0.30f) {
            spec.defaultRecessiveGenes.firstNotNullOfOrNull { geneMutationMap[it] }
        } else null
        val muts = (spec.startingMutations + listOfNotNull(extraMutation)).distinct().take(4)

        return EggRecord(
            userId = userId,
            eggName = "${spec.name} Egg",
            eggType = eggType.name,
            previewSpeciesId = spec.id,
            lineageType = LineageType.PURE.name,
            generation = 1L,
            parentNames = emptyList(),
            primaryColorHex = spec.defaultPrimaryHex,
            secondaryColorHex = spec.defaultSecondaryHex,
            finishStyle = rolledFinish.name,
            animationStyle = spec.defaultAnimation.name,
            eyeStyle = spec.defaultEyeStyle.name,
            physicalMutations = muts.map { it.name },
            rareMutationId = null,
            dominantGenes = spec.defaultDominantGenes,
            recessiveGenes = spec.defaultRecessiveGenes,
            mutationPotential = 30L,
            abilities = spec.startingAbilities.map { it.name },
            tapsRemaining = 5L,
            hatchReadyFlag = false
        )
    }

    fun previewBreeding(parents: List<PetRecord>): BreedingPreview? {
        if (parents.size < 2) return null
        val distinctBaseSpecies = parents.flatMap { it.speciesId.split("_x_") }.distinct()
        val lineage = when {
            parents.size >= 3 || distinctBaseSpecies.size >= 3 -> LineageType.TRIBRID
            distinctBaseSpecies.size == 2 -> LineageType.HYBRID
            else -> LineageType.PURE
        }

        val blendedPrimary = blendHexColors(parents.map { it.effectiveBodyHex })
        val blendedSecondary = blendHexColors(parents.map { it.secondaryColorHex })

        val parentFinishes = parents.map { it.finishEnum }
        val hiddenFinishes = parents.flatMap { it.recessiveGenes }.mapNotNull { geneFinishMap[it] }
        val possibleFinishes = (parentFinishes + hiddenFinishes).distinct()

        val parentMuts = parents.flatMap { it.mutationEnums }
        val hiddenMuts = parents.flatMap { it.recessiveGenes }.mapNotNull { geneMutationMap[it] }
        val possibleMuts = (parentMuts + hiddenMuts).distinct()

        val parentAbils = parents.flatMap { it.abilityEnums }
        val hiddenAbils = parents.flatMap { it.recessiveGenes }.mapNotNull { geneAbilityMap[it] }
        val possibleAbils = (parentAbils + hiddenAbils).distinct()

        val hiddenCarriers = parents.flatMap { it.recessiveGenes }.distinct()
        val rareMatches = evaluateMatchingRareCombos(parents)
        val avgPotential = parents.map { it.mutationPotential }.average().roundToInt()
        val chance = when {
            parents.size >= 3 && distinctBaseSpecies.size >= 3 -> (55 + avgPotential / 3).coerceAtMost(95)
            rareMatches.isNotEmpty() -> (38 + avgPotential / 3).coerceAtMost(85)
            else -> (12 + avgPotential / 4).coerceAtMost(45)
        }

        return BreedingPreview(
            lineageType = lineage,
            blendedPrimaryHex = blendedPrimary,
            blendedSecondaryHex = blendedSecondary,
            possibleFinishes = possibleFinishes,
            possibleMutations = possibleMuts,
            possibleAbilities = possibleAbils,
            hiddenCarrierGenes = hiddenCarriers,
            rareMutationChancePercent = chance,
            potentialRareMutations = rareMatches
        )
    }

    fun breedOffspringEgg(
        userId: String,
        parents: List<PetRecord>,
        rng: Random = Random.Default
    ): EggRecord {
        require(parents.size in 2..3) { "Breeding requires 2 or 3 parent pets." }
        val distinctBaseSpecies = parents.flatMap { it.speciesId.split("_x_") }.distinct()
        val lineage = when {
            parents.size >= 3 || distinctBaseSpecies.size >= 3 -> LineageType.TRIBRID
            distinctBaseSpecies.size == 2 -> LineageType.HYBRID
            else -> LineageType.PURE
        }
        val maxGen = parents.maxOf { it.generation } + 1L
        val combinedSpeciesId = distinctBaseSpecies.take(3).joinToString("_x_")

        // 1. Mix Colors via RGB/HSV interpolation + hidden recessive color activation (25% Punnett pop)
        val mixedPrimary = blendHexColors(parents.map { it.effectiveBodyHex }, jitter = true, rng = rng)
        val mixedSecondary = blendHexColors(parents.map { it.secondaryColorHex }, jitter = true, rng = rng)
        val recessiveColors = parents.flatMap { it.recessiveGenes }.mapNotNull { geneColorMap[it] }
        val finalPrimary = if (recessiveColors.isNotEmpty() && rng.nextFloat() < 0.25f) {
            blendHexColors(listOf(mixedPrimary, recessiveColors.random(rng)), jitter = false, rng = rng)
        } else {
            mixedPrimary
        }

        // 2. Dominant vs Recessive Gene Recombination
        val domPool = parents.flatMap { it.dominantGenes }.distinct().toMutableList()
        val recPool = parents.flatMap { it.recessiveGenes }.distinct().toMutableList()

        // Chance for a hidden recessive allele to jump to dominant expression!
        val newDominant = mutableListOf<String>()
        val newRecessive = mutableListOf<String>()
        val allPrefixes = listOf("COL_", "FIN_", "MUT_", "ABL_")
        allPrefixes.forEach { prefix ->
            val domCandidates = domPool.filter { it.startsWith(prefix) }
            val recCandidates = recPool.filter { it.startsWith(prefix) }
            val emergeRecessive = recCandidates.isNotEmpty() && rng.nextFloat() < 0.28f
            val chosenDom = when {
                emergeRecessive -> recCandidates.random(rng)
                domCandidates.isNotEmpty() -> domCandidates.random(rng)
                else -> null
            }
            if (chosenDom != null) newDominant.add(chosenDom)
            val carrier = (domCandidates + recCandidates).filter { it != chosenDom }
            if (carrier.isNotEmpty()) newRecessive.add(carrier.random(rng))
        }

        // 3. Finish Style Inheritance (prefers higher-tier finishes + recessive surprise)
        val parentFinishes = parents.map { it.finishEnum }
        val hiddenFinish = newDominant.firstNotNullOfOrNull { geneFinishMap[it] }
        val chosenFinish = when {
            hiddenFinish != null && rng.nextFloat() < 0.40f -> hiddenFinish
            rng.nextFloat() < 0.18f && parents.size >= 3 -> FinishStyle.COSMIC
            else -> parentFinishes.maxByOrNull { finishRarityRank(it) + rng.nextInt(0, 3) } ?: FinishStyle.GLOSSY
        }

        // 4. Eye & Animation Style Inheritance
        val chosenEye = parents.map { it.eyeEnum }.random(rng)
        val chosenAnimation = parents.map { it.animationEnum }.random(rng)

        // 5. Physical Mutations Mixing (inherit 1-4 from parents + hidden recessive)
        val mutCandidates = (
            parents.flatMap { it.mutationEnums } +
                newDominant.mapNotNull { geneMutationMap[it] } +
                parents.flatMap { it.recessiveGenes }.mapNotNull { geneMutationMap[it] }
            ).distinct()
        val mutTargetCount = if (lineage == LineageType.TRIBRID) 4 else 3
        val inheritedMutations = mutCandidates.shuffled(rng).take(mutTargetCount.coerceAtMost(mutCandidates.size)).toMutableList()
        if (inheritedMutations.isEmpty()) {
            inheritedMutations.add(PhysicalMutation.entries.random(rng))
        }

        // 6. Rare Combination Mutation Check!
        val rareCombos = evaluateMatchingRareCombos(parents)
        val avgPotential = parents.map { it.mutationPotential }.average().roundToInt()
        val rollThreshold = when {
            parents.size >= 3 && distinctBaseSpecies.size >= 3 -> 0.72f
            rareCombos.isNotEmpty() -> (0.42f + avgPotential / 250f).coerceAtMost(0.85f)
            else -> (0.12f + avgPotential / 400f).coerceAtMost(0.35f)
        }
        val rareMutation: RareMutation? = if (rareCombos.isNotEmpty() && rng.nextFloat() < rollThreshold) {
            rareCombos.random(rng)
        } else {
            null
        }

        // 7. Abilities Inheritance + Rare Mutation Bonus Ability
        val abilityCandidates = (
            parents.flatMap { it.abilityEnums } +
                newDominant.mapNotNull { geneAbilityMap[it] }
            ).distinct().toMutableList()
        if (rareMutation != null && rareMutation.bonusAbility !in abilityCandidates) {
            abilityCandidates.add(0, rareMutation.bonusAbility)
        }
        val maxAbilCount = when (lineage) {
            LineageType.TRIBRID -> 5
            LineageType.HYBRID -> 4
            LineageType.PURE -> 3
        }
        val inheritedAbilities = abilityCandidates.shuffled(rng).take(maxAbilCount.coerceAtMost(6)).distinct()

        val eggType = if (lineage == LineageType.TRIBRID) EggType.TRIBRID_BREED else EggType.HYBRID_BREED
        val eggTitle = when {
            rareMutation != null -> "${rareMutation.label} ${lineage.label} Egg"
            lineage == LineageType.TRIBRID -> "Tri-Brid Splice Egg"
            else -> "${parents.first().name} × ${parents[1].name} Egg"
        }.take(40)

        val newPotential = ((avgPotential + 12 + if (lineage == LineageType.TRIBRID) 15 else 0)).coerceIn(10, 100).toLong()

        return EggRecord(
            userId = userId,
            eggName = eggTitle,
            eggType = eggType.name,
            previewSpeciesId = combinedSpeciesId.take(40),
            lineageType = lineage.name,
            generation = maxGen.coerceAtMost(999L),
            parentNames = parents.map { it.name }.take(4),
            primaryColorHex = finalPrimary,
            secondaryColorHex = mixedSecondary,
            finishStyle = chosenFinish.name,
            animationStyle = chosenAnimation.name,
            eyeStyle = chosenEye.name,
            physicalMutations = inheritedMutations.map { it.name }.take(6),
            rareMutationId = rareMutation?.name,
            dominantGenes = newDominant.take(8),
            recessiveGenes = newRecessive.take(8),
            mutationPotential = newPotential,
            abilities = inheritedAbilities.map { it.name }.take(6),
            tapsRemaining = if (lineage == LineageType.TRIBRID) 7L else 5L,
            hatchReadyFlag = false
        )
    }

    fun hatchEggToPet(egg: EggRecord, customPetName: String): PetRecord {
        return PetRecord(
            userId = egg.userId,
            name = customPetName.take(32).ifBlank { egg.eggName.removeSuffix(" Egg").take(32) },
            speciesId = egg.previewSpeciesId,
            lineageType = egg.lineageType,
            generation = egg.generation,
            parentNames = egg.parentNames,
            primaryColorHex = egg.primaryColorHex,
            secondaryColorHex = egg.secondaryColorHex,
            customTintHex = null,
            finishStyle = egg.finishStyle,
            animationStyle = egg.animationStyle,
            eyeStyle = egg.eyeStyle,
            physicalMutations = egg.physicalMutations,
            rareMutationId = egg.rareMutationId,
            dominantGenes = egg.dominantGenes,
            recessiveGenes = egg.recessiveGenes,
            mutationPotential = egg.mutationPotential,
            abilities = egg.abilities,
            hunger = 90L,
            hygiene = 95L,
            happiness = 100L,
            xp = 0L,
            level = 1L,
            equippedHatId = "",
            equippedOutfitId = "",
            equippedAccessoryId = "",
            customLoreNote = if (egg.rareMutationId != null) {
                "Hatched with rare ${RareMutation.fromRaw(egg.rareMutationId)?.label ?: ""} genes!"
            } else {
                ""
            },
            favoriteFlag = egg.rareMutationId != null
        )
    }

    fun evaluateMatchingRareCombos(parents: List<PetRecord>): List<RareMutation> {
        val baseIds = parents.flatMap { it.speciesId.split("_x_") }.toSet()
        val finishes = parents.map { it.finishEnum }.toSet()
        val results = mutableListOf<RareMutation>()

        if (parents.size >= 3 && baseIds.size >= 3) {
            results.add(RareMutation.HYPER_TRIBRID_APEX)
        }
        val hasFireOrVolt = baseIds.any { it in setOf("ember_puffle", "thunder_gummy", "aurora_dragon") }
        val hasShadowOrCosmic = baseIds.any { it in setOf("phantom_cotton", "cosmic_star", "creator_puffle") }
        if (hasFireOrVolt && hasShadowOrCosmic) {
            results.add(RareMutation.SOLAR_ECLIPSE)
        }
        val hasRadOrTech = baseIds.any { it in setOf("radioactive_puffle", "thunder_gummy", "lollipop_swirl", "creator_puffle") }
        val hasCrystalOrHolo = baseIds.contains("rock_candy_puffle") ||
            FinishStyle.HOLOGRAPHIC in finishes ||
            FinishStyle.CRYSTAL in finishes
        if (hasRadOrTech && hasCrystalOrHolo) {
            results.add(RareMutation.GLITCH_PRISM)
        }
        val hasFrostOrDragon = baseIds.any { it in setOf("frost_puffle", "aurora_dragon") }
        val hasCosmicOrIrid = baseIds.contains("cosmic_star") ||
            FinishStyle.COSMIC in finishes ||
            FinishStyle.IRIDESCENT in finishes
        if (hasFrostOrDragon && hasCosmicOrIrid) {
            results.add(RareMutation.AURORA_SERAPH)
        }
        if (baseIds.any { it in setOf("slime_sprite", "radioactive_puffle", "gummy_shark") } &&
            (hasFireOrVolt || baseIds.contains("radioactive_puffle"))
        ) {
            results.add(RareMutation.SLURP_OVERDRIVE)
        }
        if (baseIds.any { it in setOf("cotton_candy_puffle", "mossmallow_puff") } &&
            (baseIds.contains("cosmic_star") || baseIds.contains("aurora_dragon") || baseIds.contains("slime_sprite"))
        ) {
            results.add(RareMutation.SAKURA_NEBULA)
        }
        return results.distinct()
    }

    private fun finishRarityRank(finish: FinishStyle): Int = when (finish) {
        FinishStyle.MATTE -> 1
        FinishStyle.GLOSSY -> 2
        FinishStyle.METALLIC -> 3
        FinishStyle.SLIME_GLOW -> 4
        FinishStyle.IRIDESCENT -> 5
        FinishStyle.CRYSTAL -> 6
        FinishStyle.HOLOGRAPHIC -> 7
        FinishStyle.COSMIC -> 8
    }

    fun blendHexColors(
        hexList: List<String>,
        jitter: Boolean = false,
        rng: Random = Random.Default
    ): String {
        if (hexList.isEmpty()) return "#38BDF8"
        val parsed = hexList.map { parseHexSafe(it) }
        var rSum = 0f
        var gSum = 0f
        var bSum = 0f
        parsed.forEach { colorInt ->
            rSum += Color.red(colorInt)
            gSum += Color.green(colorInt)
            bSum += Color.blue(colorInt)
        }
        val r = rSum / parsed.size
        val g = gSum / parsed.size
        val b = bSum / parsed.size

        val hsv = FloatArray(3)
        Color.RGBToHSV(r.roundToInt().coerceIn(0, 255), g.roundToInt().coerceIn(0, 255), b.roundToInt().coerceIn(0, 255), hsv)
        hsv[1] = (hsv[1] * 1.15f).coerceIn(0.35f, 0.96f)
        hsv[2] = (hsv[2] * 1.05f).coerceIn(0.45f, 0.98f)
        if (jitter) {
            hsv[0] = (hsv[0] + rng.nextFloat() * 24f - 12f + 360f) % 360f
        }
        val vibrant = Color.HSVToColor(hsv)
        return String.format("#%06X", 0xFFFFFF and vibrant)
    }

    fun parseHexSafe(hex: String): Int {
        return try {
            Color.parseColor(hex)
        } catch (_: Exception) {
            Color.parseColor("#38BDF8")
        }
    }

    fun describeGeneCode(geneCode: String): String {
        geneColorMap[geneCode]?.let { return "Color: ${geneCode.removePrefix("COL_")}" }
        geneFinishMap[geneCode]?.let { return "Finish: ${it.label}" }
        geneMutationMap[geneCode]?.let { return "Mutation: ${it.label}" }
        geneAbilityMap[geneCode]?.let { return "Power: ${it.label}" }
        return when {
            geneCode.startsWith("ELEM_") -> "Element: ${geneCode.removePrefix("ELEM_")}"
            geneCode.startsWith("FUR_") -> "Fur: ${geneCode.removePrefix("FUR_")}"
            geneCode.startsWith("PERS_") -> "Personality: ${geneCode.removePrefix("PERS_")}"
            geneCode.startsWith("SIZE_") -> "Size: ${geneCode.removePrefix("SIZE_")}"
            else -> geneCode
        }
    }
}
