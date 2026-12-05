package com.example.data.local

import com.example.data.model.PowerJuice
import com.example.domain.PowerUpKind
import com.example.ui.screens.PickupKind
import com.example.ui.screens.RolloHazard
import com.example.ui.screens.RolloHazardKind
import com.example.ui.screens.RolloPickup
import org.json.JSONArray
import org.json.JSONObject

/**
 * Point-in-time copy of an in-progress Rollo Rush run, written when the app is
 * paused/stopped and read back after a process kill. Transient presentation
 * state (trail, callouts, particles) is deliberately left out and rebuilt.
 */
internal data class RolloRunSnapshot(
    val petId: String,
    val levelNumber: Int,
    val stageLevelNumber: Int,
    val endlessLap: Int,
    val levelStartMeters: Long,
    val nextLevelGoalMeters: Long,
    val nextMilestoneMeters: Long,
    val worldScroll: Float,
    val distanceMeters: Long,
    val playerNormY: Float,
    val playerLane: Int,
    val playerVelY: Float,
    val rollMomentum: Float,
    val feverCharge: Float,
    val feverTimer: Float,
    val jumpsUsed: Int,
    val rollAngle: Float,
    val dashTimer: Float,
    val dashCooldown: Float,
    val bonusRolls: Int,
    val shieldReady: Boolean,
    val shieldRecharge: Float,
    val powerUpsCollected: Int,
    val perfectCombo: Int,
    val nearMisses: Int,
    val maxAirThisJump: Float,
    val cameraElevation: Float,
    val dayNightPhase: Float,
    val elevatorTimer: Float,
    val isSliding: Boolean,
    val slideTimer: Float,
    val score: Long,
    val lastLostPoints: Long,
    val coinsCollected: Long,
    val hungerGained: Long,
    val hygieneGained: Long,
    val happinessGained: Long,
    val levelsClearedInRun: Int,
    val statusBanner: String,
    val caughtCapsuleSpecies: List<String>,
    val hazards: List<RolloHazard> = emptyList(),
    val pickups: List<RolloPickup> = emptyList()
)

internal object RolloRunSnapshotCodec {
    private const val VERSION = 1

    fun encode(snapshot: RolloRunSnapshot): String = JSONObject().apply {
        put("v", VERSION)
        put("petId", snapshot.petId)
        put("level", snapshot.levelNumber)
        put("stage", snapshot.stageLevelNumber)
        put("lap", snapshot.endlessLap)
        put("levelStart", snapshot.levelStartMeters)
        put("levelGoal", snapshot.nextLevelGoalMeters)
        put("nextMilestone", snapshot.nextMilestoneMeters)
        put("worldScroll", snapshot.worldScroll.toDouble())
        put("distance", snapshot.distanceMeters)
        put("playerY", snapshot.playerNormY.toDouble())
        put("playerLane", snapshot.playerLane)
        put("playerVelY", snapshot.playerVelY.toDouble())
        put("rollMomentum", snapshot.rollMomentum.toDouble())
        put("feverCharge", snapshot.feverCharge.toDouble())
        put("feverTimer", snapshot.feverTimer.toDouble())
        put("jumpsUsed", snapshot.jumpsUsed)
        put("rollAngle", snapshot.rollAngle.toDouble())
        put("dashTimer", snapshot.dashTimer.toDouble())
        put("dashCooldown", snapshot.dashCooldown.toDouble())
        put("bonusRolls", snapshot.bonusRolls)
        put("shieldReady", snapshot.shieldReady)
        put("shieldRecharge", snapshot.shieldRecharge.toDouble())
        put("powerUpsCollected", snapshot.powerUpsCollected)
        put("perfectCombo", snapshot.perfectCombo)
        put("nearMisses", snapshot.nearMisses)
        put("maxAir", snapshot.maxAirThisJump.toDouble())
        put("cameraElevation", snapshot.cameraElevation.toDouble())
        put("dayNight", snapshot.dayNightPhase.toDouble())
        put("elevatorTimer", snapshot.elevatorTimer.toDouble())
        put("isSliding", snapshot.isSliding)
        put("slideTimer", snapshot.slideTimer.toDouble())
        put("score", snapshot.score)
        put("lastLostPoints", snapshot.lastLostPoints)
        put("coins", snapshot.coinsCollected)
        put("hunger", snapshot.hungerGained)
        put("hygiene", snapshot.hygieneGained)
        put("happiness", snapshot.happinessGained)
        put("levelsCleared", snapshot.levelsClearedInRun)
        put("banner", snapshot.statusBanner)
        put("species", JSONArray(snapshot.caughtCapsuleSpecies))
        put("hazards", JSONArray().apply {
            snapshot.hazards.forEach { put(encodeHazard(it)) }
        })
        put("pickups", JSONArray().apply {
            snapshot.pickups.forEach { put(encodePickup(it)) }
        })
    }.toString()

    fun decode(raw: String?): RolloRunSnapshot? {
        if (raw.isNullOrBlank()) return null
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return null
        if (json.optInt("v") != VERSION) return null
        return runCatching {
            RolloRunSnapshot(
                petId = json.getString("petId"),
                levelNumber = json.getInt("level"),
                stageLevelNumber = json.getInt("stage"),
                endlessLap = json.getInt("lap"),
                levelStartMeters = json.getLong("levelStart"),
                nextLevelGoalMeters = json.getLong("levelGoal"),
                nextMilestoneMeters = json.getLong("nextMilestone"),
                worldScroll = json.getDouble("worldScroll").toFloat(),
                distanceMeters = json.getLong("distance"),
                playerNormY = json.getDouble("playerY").toFloat(),
                playerLane = json.getInt("playerLane"),
                playerVelY = json.getDouble("playerVelY").toFloat(),
                rollMomentum = json.getDouble("rollMomentum").toFloat(),
                feverCharge = json.getDouble("feverCharge").toFloat(),
                feverTimer = json.getDouble("feverTimer").toFloat(),
                jumpsUsed = json.getInt("jumpsUsed"),
                rollAngle = json.getDouble("rollAngle").toFloat(),
                dashTimer = json.getDouble("dashTimer").toFloat(),
                dashCooldown = json.getDouble("dashCooldown").toFloat(),
                bonusRolls = json.getInt("bonusRolls"),
                shieldReady = json.getBoolean("shieldReady"),
                shieldRecharge = json.getDouble("shieldRecharge").toFloat(),
                powerUpsCollected = json.getInt("powerUpsCollected"),
                perfectCombo = json.getInt("perfectCombo"),
                nearMisses = json.getInt("nearMisses"),
                maxAirThisJump = json.getDouble("maxAir").toFloat(),
                cameraElevation = json.getDouble("cameraElevation").toFloat(),
                dayNightPhase = json.getDouble("dayNight").toFloat(),
                elevatorTimer = json.getDouble("elevatorTimer").toFloat(),
                isSliding = json.getBoolean("isSliding"),
                slideTimer = json.getDouble("slideTimer").toFloat(),
                score = json.getLong("score"),
                lastLostPoints = json.getLong("lastLostPoints"),
                coinsCollected = json.getLong("coins"),
                hungerGained = json.getLong("hunger"),
                hygieneGained = json.getLong("hygiene"),
                happinessGained = json.getLong("happiness"),
                levelsClearedInRun = json.getInt("levelsCleared"),
                statusBanner = json.getString("banner"),
                caughtCapsuleSpecies = json.optJSONArray("species").toStringList(),
                hazards = json.optJSONArray("hazards").toObjectList(::decodeHazard),
                pickups = json.optJSONArray("pickups").toObjectList(::decodePickup)
            )
        }.getOrNull()
    }

    private fun encodeHazard(hazard: RolloHazard): JSONObject = JSONObject().apply {
        put("x", hazard.x.toDouble())
        put("w", hazard.width.toDouble())
        put("h", hazard.height.toDouble())
        put("k", hazard.kind.name)
        put("l", hazard.lane)
        put("s", hazard.smashed)
        put("p", hazard.passed)
        put("e", hazard.engaged)
    }

    private fun decodeHazard(json: JSONObject): RolloHazard = RolloHazard(
        x = json.getDouble("x").toFloat(),
        width = json.getDouble("w").toFloat(),
        height = json.getDouble("h").toFloat(),
        kind = RolloHazardKind.valueOf(json.getString("k")),
        lane = json.getInt("l"),
        smashed = json.getBoolean("s"),
        passed = json.getBoolean("p"),
        engaged = json.getBoolean("e")
    )

    private fun encodePickup(pickup: RolloPickup): JSONObject = JSONObject().apply {
        put("x", pickup.x.toDouble())
        put("y", pickup.y.toDouble())
        put("k", pickup.kind.name)
        pickup.speciesRewardId?.let { put("sr", it) }
        pickup.juiceReward?.let { put("j", it.name) }
        pickup.powerUp?.let { put("pu", it.name) }
        put("c", pickup.collected)
    }

    private fun decodePickup(json: JSONObject): RolloPickup = RolloPickup(
        x = json.getDouble("x").toFloat(),
        y = json.getDouble("y").toFloat(),
        kind = PickupKind.valueOf(json.getString("k")),
        speciesRewardId = json.optString("sr").takeIf { it.isNotEmpty() },
        juiceReward = json.optString("j").takeIf { it.isNotEmpty() }?.let(PowerJuice::valueOf),
        powerUp = json.optString("pu").takeIf { it.isNotEmpty() }?.let(PowerUpKind::valueOf),
        collected = json.getBoolean("c")
    )

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).map { getString(it) }
    }

    private fun <T> JSONArray?.toObjectList(decode: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        return (0 until length()).map { decode(getJSONObject(it)) }
    }
}
