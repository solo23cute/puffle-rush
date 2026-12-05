package com.example.ui.screens

import androidx.compose.ui.graphics.Color
import com.example.data.model.PowerJuice
import com.example.data.model.SanctuaryLevel
import com.example.domain.PowerUpKind

internal enum class RunnerState { READY, ELEVATOR, RUNNING, PAUSED, FINISHED }

internal const val ELEVATOR_DURATION = 1.2f
internal const val ELEVATOR_HEIGHT = 220f
internal const val ELEVATOR_PLATFORM_HALF = 34f
internal const val ELEVATOR_PLATFORM_HEIGHT = 8f
internal const val ELEVATOR_PLATFORM_BASE = 4f
internal const val ELEVATOR_PLATFORM_Y_OFFSET = 26f

internal enum class PickupKind {
    COIN,
    STAR_GEM,
    BERRY_FOOD,
    SOAP_BUBBLE,
    HAPPY_STAR,
    SKY_RING,
    JELLY_SPRING,
    PET_CAPSULE,
    POWER_JUICE,
    ROLL_CHARGE,
    POWER_UP
}

internal data class RolloZoneTheme(
    val name: String,
    val biomeName: String,
    val skyTop: Color,
    val skyBottom: Color,
    val mountainColor: Color,
    val hillTop: Color,
    val hillBottom: Color,
    val ridgeAccent: Color
)

internal fun levelToZoneTheme(level: SanctuaryLevel, lap: Int): RolloZoneTheme {
    // Biome pack: distinct palettes per level band (Meadow / Forest / Crystal / Candy / Desert / Ocean / Snow / Neon)
    val biome = when (level.levelNumber) {
        in 1..2 -> 0   // Meadow
        in 3..4 -> 1   // Forest
        in 5..6 -> 2   // Crystal
        in 7..8 -> 3   // Candy
        in 9..10 -> 4  // Desert
        in 11..12 -> 5 // Ocean
        in 13..14 -> 6 // Snow
        else -> 7      // Neon
    }
    val biomeName = when (biome) {
        0 -> "Meadow"; 1 -> "Forest"; 2 -> "Crystal"; 3 -> "Candy"
        4 -> "Desert"; 5 -> "Ocean"; 6 -> "Snow"; else -> "Neon"
    }
    val palette = when (biome) {
        0 -> listOf(Color(0xFFE0F2FE), Color(0xFFFCE7F3), Color(0xFFC4B5FD), Color(0xFFA7F3D0), Color(0xFFFDE68A), Color(0xFFF9A8D4))
        1 -> listOf(Color(0xFFD1FAE5), Color(0xFFDCFCE7), Color(0xFF6EE7B7), Color(0xFF34D399), Color(0xFFA7F3D0), Color(0xFF6EE7B7))
        2 -> listOf(Color(0xFFEDE9FE), Color(0xFFDDD6FE), Color(0xFFA78BFA), Color(0xFFC4B5FD), Color(0xFFE9D5FF), Color(0xFFC084FC))
        3 -> listOf(Color(0xFFFCE7F3), Color(0xFFFDF2F8), Color(0xFFF9A8D4), Color(0xFFFBCFE8), Color(0xFFFDE68A), Color(0xFFF472B6))
        4 -> listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFFBBF24), Color(0xFFFDE68A), Color(0xFFF97316))
        5 -> listOf(Color(0xFFDBEAFE), Color(0xFFBFDBFE), Color(0xFF60A5FA), Color(0xFF38BDF8), Color(0xFF7DD3FC), Color(0xFF0EA5E9))
        6 -> listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFFE0F2FE), Color(0xFFF8FAFC), Color(0xFF93C5FD))
        else -> listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF8B5CF6), Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFFF472B6))
    }
    val skyTop = palette[0]
    val skyBottom = palette[1]
    val mountain = palette[2]
    val hillTop = palette[3]
    val hillBottom = palette[4]
    val ridge = palette[5]
    return RolloZoneTheme(
        name = if (lap > 1) "Lv.${level.levelNumber} ${level.title} (Lap $lap)" else "Lv.${level.levelNumber}: ${level.title}",
        biomeName = biomeName,
        skyTop = skyTop,
        skyBottom = skyBottom,
        mountainColor = mountain.copy(alpha = 0.62f),
        hillTop = hillTop,
        hillBottom = hillBottom,
        ridgeAccent = ridge
    )
}

internal data class RolloPickup(
    var x: Float,
    var y: Float,
    val kind: PickupKind,
    val speciesRewardId: String? = null,
    val juiceReward: PowerJuice? = null,
    val powerUp: PowerUpKind? = null,
    var collected: Boolean = false
)

internal enum class RolloHazardKind { CRATE, SPIKE, ENEMY, BOUNCE, SLIME, OVERHEAD }

internal data class RolloHazard(
    var x: Float,
    var width: Float,
    var height: Float,
    val kind: RolloHazardKind,
    val lane: Int = 0,
    var smashed: Boolean = false,
    var passed: Boolean = false,
    var engaged: Boolean = false
)

internal data class FloatingCallout(
    val id: Long,
    val text: String,
    val color: Color,
    var normX: Float,
    var normY: Float,
    var life: Float = 1.0f
)

internal enum class RunMutator(
    val label: String,
    val scoreMultiplier: Float,
    val coinMultiplier: Float
) {
    NONE("Standard", 1f, 1f),
    DOUBLE_SCORE("Double Score", 2f, 1f),
    DOUBLE_COINS("Double Coins", 1f, 2f),
    RISKY("Risky Run", 1.5f, 1.5f)
}

internal data class RolloRunSummary(
    val distanceMeters: Long,
    val score: Long,
    val coinsCollected: Long,
    val capsulesCaught: Int,
    val nearMisses: Int = 0,
    val bestCombo: Int = 0,
    val killedBy: RolloHazardKind? = null,
    val mutator: String = RunMutator.NONE.label,
    val isNewBestDistance: Boolean,
    val bestDistanceMeters: Long
)
