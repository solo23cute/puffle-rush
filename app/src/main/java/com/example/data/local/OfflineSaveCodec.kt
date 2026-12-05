package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.EggRecord
import com.example.data.model.PetRecord
import com.example.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists the offline (downloadable) build's session so coins, pets, eggs and cleared levels
 * survive a process restart. Stored as a single JSON blob in SharedPreferences; a corrupt or
 * missing blob simply falls back to the seeded defaults.
 */
data class OfflineSave(
    val profile: UserProfile,
    val pets: List<PetRecord>,
    val eggs: List<EggRecord>,
    val clearedLevels: Set<Int>,
    val activePetId: String,
    val currentLevelNumber: Int
)

object OfflineSaveStore {
    const val PREFS_NAME = "rollo_offline_save"
    const val KEY_JSON = "offline_save_json"
    // Seeded baseline granted to a fresh offline profile; only coins/RP earned above
    // this baseline are migrated on sign-in, so the seed is never granted twice.
    const val SEED_COINS = 300L
    const val SEED_RESEARCH_POINTS = 50L
    private const val VERSION = 1

    fun load(preferences: SharedPreferences): OfflineSave? {
        val raw = preferences.getString(KEY_JSON, null) ?: return null
        return try {
            decode(raw)
        } catch (e: Exception) {
            null
        }
    }

    fun load(context: Context): OfflineSave? =
        load(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))

    fun save(preferences: SharedPreferences, save: OfflineSave) {
        preferences.edit().putString(KEY_JSON, encode(save)).apply()
    }

    fun save(context: Context, save: OfflineSave) =
        save(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE), save)

    fun clear(preferences: SharedPreferences) {
        preferences.edit().remove(KEY_JSON).apply()
    }

    fun encode(save: OfflineSave): String {
        val root = JSONObject()
        root.put("version", VERSION)
        root.put("profile", profileToJson(save.profile))
        val pets = JSONArray()
        save.pets.forEach { pets.put(petToJson(it)) }
        root.put("pets", pets)
        val eggs = JSONArray()
        save.eggs.forEach { eggs.put(eggToJson(it)) }
        root.put("eggs", eggs)
        val cleared = JSONArray()
        save.clearedLevels.forEach { cleared.put(it) }
        root.put("clearedLevels", cleared)
        root.put("activePetId", save.activePetId)
        root.put("currentLevelNumber", save.currentLevelNumber)
        return root.toString()
    }

    fun decode(raw: String): OfflineSave {
        val root = JSONObject(raw)
        val profile = jsonToProfile(root.getJSONObject("profile"))
        val petsArr = root.getJSONArray("pets")
        val pets = (0 until petsArr.length()).map { jsonToPet(petsArr.getJSONObject(it)) }
        val eggsArr = root.getJSONArray("eggs")
        val eggs = (0 until eggsArr.length()).map { jsonToEgg(eggsArr.getJSONObject(it)) }
        val clearedArr = root.getJSONArray("clearedLevels")
        val cleared = (0 until clearedArr.length()).map { clearedArr.getInt(it) }.toSet()
        return OfflineSave(
            profile = profile,
            pets = pets,
            eggs = eggs,
            clearedLevels = cleared,
            activePetId = root.optString("activePetId", pets.firstOrNull()?.id ?: ""),
            currentLevelNumber = root.optInt("currentLevelNumber", 1)
        )
    }

    // ---- UserProfile ----
    private fun profileToJson(p: UserProfile): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("userId", p.userId)
        put("displayName", p.displayName)
        put("coins", p.coins)
        put("researchPoints", p.researchPoints)
        put("bestRolloScore", p.bestRolloScore)
        put("totalRuns", p.totalRuns)
        put("unlockedSpecies", JSONArray(p.unlockedSpecies))
        put("unlockedOutfits", JSONArray(p.unlockedOutfits))
        put("discoveredMutations", JSONArray(p.discoveredMutations))
        put("starterSeeded", p.starterSeeded)
    }

    private fun jsonToProfile(o: JSONObject): UserProfile = UserProfile(
        id = o.optString("id", ""),
        userId = o.optString("userId", ""),
        displayName = o.optString("displayName", "Puffle Keeper"),
        coins = o.optLong("coins", 300L),
        researchPoints = o.optLong("researchPoints", 50L),
        bestRolloScore = o.optLong("bestRolloScore", 0L),
        totalRuns = o.optLong("totalRuns", 0L),
        unlockedSpecies = jsonArrayToStringList(o.optJSONArray("unlockedSpecies")),
        unlockedOutfits = jsonArrayToStringList(o.optJSONArray("unlockedOutfits")),
        discoveredMutations = jsonArrayToStringList(o.optJSONArray("discoveredMutations")),
        starterSeeded = o.optBoolean("starterSeeded", false)
    )

    // ---- PetRecord ----
    private fun petToJson(p: PetRecord): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("userId", p.userId)
        put("name", p.name)
        put("speciesId", p.speciesId)
        put("lineageType", p.lineageType)
        put("generation", p.generation)
        put("parentNames", JSONArray(p.parentNames))
        put("primaryColorHex", p.primaryColorHex)
        put("secondaryColorHex", p.secondaryColorHex)
        put("customTintHex", p.customTintHex ?: JSONObject.NULL)
        put("finishStyle", p.finishStyle)
        put("animationStyle", p.animationStyle)
        put("eyeStyle", p.eyeStyle)
        put("physicalMutations", JSONArray(p.physicalMutations))
        put("rareMutationId", p.rareMutationId ?: JSONObject.NULL)
        put("dominantGenes", JSONArray(p.dominantGenes))
        put("recessiveGenes", JSONArray(p.recessiveGenes))
        put("mutationPotential", p.mutationPotential)
        put("abilities", JSONArray(p.abilities))
        put("hunger", p.hunger)
        put("hygiene", p.hygiene)
        put("happiness", p.happiness)
        put("xp", p.xp)
        put("level", p.level)
        put("equippedHatId", p.equippedHatId)
        put("equippedOutfitId", p.equippedOutfitId)
        put("equippedAccessoryId", p.equippedAccessoryId)
        put("customLoreNote", p.customLoreNote)
        put("favoriteFlag", p.favoriteFlag)
    }

    private fun jsonToPet(o: JSONObject): PetRecord = PetRecord(
        id = o.optString("id", ""),
        userId = o.optString("userId", ""),
        name = o.optString("name", "Puffle"),
        speciesId = o.optString("speciesId", "frost_puffle"),
        lineageType = o.optString("lineageType", "PURE"),
        generation = o.optLong("generation", 1L),
        parentNames = jsonArrayToStringList(o.optJSONArray("parentNames")),
        primaryColorHex = o.optString("primaryColorHex", "#38BDF8"),
        secondaryColorHex = o.optString("secondaryColorHex", "#E0F2FE"),
        customTintHex = if (o.isNull("customTintHex")) null else o.optString("customTintHex", null),
        finishStyle = o.optString("finishStyle", "GLOSSY"),
        animationStyle = o.optString("animationStyle", "BOUNCY"),
        eyeStyle = o.optString("eyeStyle", "STARRY"),
        physicalMutations = jsonArrayToStringList(o.optJSONArray("physicalMutations")),
        rareMutationId = if (o.isNull("rareMutationId")) null else o.optString("rareMutationId", null),
        dominantGenes = jsonArrayToStringList(o.optJSONArray("dominantGenes")),
        recessiveGenes = jsonArrayToStringList(o.optJSONArray("recessiveGenes")),
        mutationPotential = o.optLong("mutationPotential", 20L),
        abilities = jsonArrayToStringList(o.optJSONArray("abilities")),
        hunger = o.optLong("hunger", 85L),
        hygiene = o.optLong("hygiene", 90L),
        happiness = o.optLong("happiness", 90L),
        xp = o.optLong("xp", 0L),
        level = o.optLong("level", 1L),
        equippedHatId = o.optString("equippedHatId", ""),
        equippedOutfitId = o.optString("equippedOutfitId", ""),
        equippedAccessoryId = o.optString("equippedAccessoryId", ""),
        customLoreNote = o.optString("customLoreNote", ""),
        favoriteFlag = o.optBoolean("favoriteFlag", false)
    )

    // ---- EggRecord ----
    private fun eggToJson(e: EggRecord): JSONObject = JSONObject().apply {
        put("id", e.id)
        put("userId", e.userId)
        put("eggName", e.eggName)
        put("eggType", e.eggType)
        put("previewSpeciesId", e.previewSpeciesId)
        put("lineageType", e.lineageType)
        put("generation", e.generation)
        put("parentNames", JSONArray(e.parentNames))
        put("primaryColorHex", e.primaryColorHex)
        put("secondaryColorHex", e.secondaryColorHex)
        put("finishStyle", e.finishStyle)
        put("animationStyle", e.animationStyle)
        put("eyeStyle", e.eyeStyle)
        put("physicalMutations", JSONArray(e.physicalMutations))
        put("rareMutationId", e.rareMutationId ?: JSONObject.NULL)
        put("dominantGenes", JSONArray(e.dominantGenes))
        put("recessiveGenes", JSONArray(e.recessiveGenes))
        put("mutationPotential", e.mutationPotential)
        put("abilities", JSONArray(e.abilities))
        put("tapsRemaining", e.tapsRemaining)
        put("hatchReadyFlag", e.hatchReadyFlag)
    }

    private fun jsonToEgg(o: JSONObject): EggRecord = EggRecord(
        id = o.optString("id", ""),
        userId = o.optString("userId", ""),
        eggName = o.optString("eggName", "Mystery Egg"),
        eggType = o.optString("eggType", "WILD"),
        previewSpeciesId = o.optString("previewSpeciesId", "frost_puffle"),
        lineageType = o.optString("lineageType", "PURE"),
        generation = o.optLong("generation", 1L),
        parentNames = jsonArrayToStringList(o.optJSONArray("parentNames")),
        primaryColorHex = o.optString("primaryColorHex", "#38BDF8"),
        secondaryColorHex = o.optString("secondaryColorHex", "#E0F2FE"),
        finishStyle = o.optString("finishStyle", "GLOSSY"),
        animationStyle = o.optString("animationStyle", "BOUNCY"),
        eyeStyle = o.optString("eyeStyle", "STARRY"),
        physicalMutations = jsonArrayToStringList(o.optJSONArray("physicalMutations")),
        rareMutationId = if (o.isNull("rareMutationId")) null else o.optString("rareMutationId", null),
        dominantGenes = jsonArrayToStringList(o.optJSONArray("dominantGenes")),
        recessiveGenes = jsonArrayToStringList(o.optJSONArray("recessiveGenes")),
        mutationPotential = o.optLong("mutationPotential", 20L),
        abilities = jsonArrayToStringList(o.optJSONArray("abilities")),
        tapsRemaining = o.optLong("tapsRemaining", 5L),
        hatchReadyFlag = o.optBoolean("hatchReadyFlag", false)
    )

    private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { arr.getString(it) }
    }
}