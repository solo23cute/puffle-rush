package com.example.ui.screens

internal val rolloutLanes = listOf(-1, 0, 1)

internal fun hazardKindForBiome(biome: String, roll: Float): RolloHazardKind {
    val table: List<Pair<Float, RolloHazardKind>> = when (biome) {
        "Forest" -> listOf(0.20f to RolloHazardKind.CRATE, 0.36f to RolloHazardKind.SPIKE, 0.50f to RolloHazardKind.ENEMY, 0.72f to RolloHazardKind.BOUNCE, 0.86f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Crystal" -> listOf(0.18f to RolloHazardKind.CRATE, 0.52f to RolloHazardKind.SPIKE, 0.66f to RolloHazardKind.ENEMY, 0.78f to RolloHazardKind.BOUNCE, 0.88f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Desert" -> listOf(0.42f to RolloHazardKind.CRATE, 0.58f to RolloHazardKind.SPIKE, 0.72f to RolloHazardKind.ENEMY, 0.86f to RolloHazardKind.BOUNCE, 0.93f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Snow" -> listOf(0.30f to RolloHazardKind.CRATE, 0.55f to RolloHazardKind.SPIKE, 0.68f to RolloHazardKind.ENEMY, 0.82f to RolloHazardKind.BOUNCE, 0.90f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Ocean" -> listOf(0.22f to RolloHazardKind.CRATE, 0.40f to RolloHazardKind.SPIKE, 0.58f to RolloHazardKind.ENEMY, 0.74f to RolloHazardKind.BOUNCE, 0.86f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        "Neon" -> listOf(0.20f to RolloHazardKind.CRATE, 0.38f to RolloHazardKind.SPIKE, 0.60f to RolloHazardKind.ENEMY, 0.76f to RolloHazardKind.BOUNCE, 0.88f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
        else -> listOf(0.25f to RolloHazardKind.CRATE, 0.45f to RolloHazardKind.SPIKE, 0.62f to RolloHazardKind.ENEMY, 0.75f to RolloHazardKind.BOUNCE, 0.88f to RolloHazardKind.SLIME, 1f to RolloHazardKind.OVERHEAD)
    }
    return table.firstOrNull { roll < it.first }?.second ?: table.last().second
}

internal fun hazardLaneForSpawn(lastLane: Int, random: kotlin.random.Random = kotlin.random.Random.Default): Int {
    val candidates = rolloutLanes.filter { it != lastLane }
    return candidates[random.nextInt(candidates.size)]
}

internal fun hazardSpawnIntervalMeters(speed: Float, difficulty: Float = 0f): Float =
    ((0.55f + speed * 0.30f) * (1f - difficulty.coerceIn(0f, 0.35f))).coerceIn(0.55f, 0.95f)

internal fun nightAmount(phase: Float): Float =
    ((1f - kotlin.math.cos(phase * 2f * kotlin.math.PI.toFloat())) / 2f).coerceIn(0f, 1f)

private const val NEAR_MISS_ENGAGE_WINDOW = 0.12f

internal fun isNearMissEngaged(laneMatches: Boolean, distanceX: Float, window: Float = NEAR_MISS_ENGAGE_WINDOW): Boolean =
    laneMatches && kotlin.math.abs(distanceX) < window

internal fun shouldAwardNearMiss(
    laneMatches: Boolean,
    engaged: Boolean,
    alreadyPassed: Boolean,
    smashed: Boolean,
    behindPlayer: Boolean
): Boolean = !alreadyPassed && !smashed && laneMatches && engaged && behindPlayer
