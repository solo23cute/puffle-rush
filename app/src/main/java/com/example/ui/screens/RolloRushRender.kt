package com.example.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.model.PowerJuice
import com.example.domain.GeneticsEngine
import com.example.domain.PowerUpKind
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** Cherry blossom palette per biome for AAA-grade pickup rendering. */
private fun cherryBlossomPalette(biome: String): Triple<Color, Color, Color> {
    // petal, center, shadow
    return when (biome) {
        "Forest" -> Triple(Color(0xFFFFB7C5), Color(0xFFFFF1F2), Color(0xFF9D174D))
        "Crystal" -> Triple(Color(0xFFC4B5FD), Color(0xFFEDE9FE), Color(0xFF5B21B6))
        "Desert" -> Triple(Color(0xFFFDBA74), Color(0xFFFFF7ED), Color(0xFF9A3412))
        "Snow" -> Triple(Color(0xFFFCE7F3), Color(0xFFFFFFFF), Color(0xFF9D174D))
        "Ocean" -> Triple(Color(0xFFFCA5A5), Color(0xFFFFF1F2), Color(0xFF9F1239))
        "Neon" -> Triple(Color(0xFFF472B6), Color(0xFFFDF2F8), Color(0xFF831843))
        else -> Triple(Color(0xFFFFB7C5), Color(0xFFFFF1F2), Color(0xFF9D174D))
    }
}

/** Draws a high-quality cherry blossom pickup aligned to the arena canvas. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCherryBlossom(
    cx: Float,
    cy: Float,
    biome: String,
    worldScroll: Float
) {
    val (petalColor, centerColor, shadowColor) = cherryBlossomPalette(biome)
    val sway = sin((worldScroll * 3.0f + cx * 0.01f).toDouble()).toFloat() * 2f
    // drop shadow
    drawCircle(shadowColor.copy(alpha = 0.28f), 15f, Offset(cx + 2f, cy + 3f))
    // 5 petals
    for (i in 0 until 5) {
        rotate(degrees = i * 72f + sway, pivot = Offset(cx, cy)) {
            val petal = Path().apply {
                moveTo(cx, cy - 3f)
                cubicTo(cx - 9f, cy - 16f, cx - 4f, cy - 24f, cx, cy - 22f)
                cubicTo(cx + 4f, cy - 24f, cx + 9f, cy - 16f, cx, cy - 3f)
                close()
            }
            drawPath(petal, petalColor)
            drawPath(petal, Color.White.copy(alpha = 0.35f), style = Stroke(width = 1f))
        }
    }
    // center
    drawCircle(centerColor, 5.5f, Offset(cx, cy))
    drawCircle(shadowColor.copy(alpha = 0.6f), 2.5f, Offset(cx, cy))
    // stamens
    for (i in 0 until 5) {
        val ang = (i * 72f + 36f) * (PI.toFloat() / 180f)
        val sx = cx + kotlin.math.cos(ang) * 7f
        val sy = cy + kotlin.math.sin(ang) * 7f
        drawCircle(Color(0xFFFBBF24), 1.6f, Offset(sx, sy))
    }
}

/** Everything the arena Canvas needs to draw one frame. */
internal data class RolloArenaRenderState(
    val runnerState: RunnerState,
    val worldScroll: Float,
    val playerNormY: Float,
    val rollMomentum: Float,
    val feverTimer: Float,
    val dashTimer: Float,
    val reduceMotion: Boolean,
    val dayNightPhase: Float,
    val currentZone: RolloZoneTheme,
    val hazards: List<RolloHazard>,
    val pickups: List<RolloPickup>,
    val trailPoints: List<Pair<Float, Float>>,
    val groundBaseY: Float,
    val hillHeightPx: (Float, Float) -> Float,
    val widthPx: Float,
    val metersToGate: Long,
    val isPowerSpeedSurge: Boolean,
    val trailPalette: List<androidx.compose.ui.graphics.Color>
)

/** Draws the rolling arena: sky, hills, hazards, pickups, elevator and trail. */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRolloArena(rs: RolloArenaRenderState) {
                    val na = if (rs.feverTimer > 0f) 0f else nightAmount(rs.dayNightPhase)
                    // Twinkling sky stars & rolling clouds
                    for (s in 0..10) {
                        val sx = ((s * 0.19f + 0.08f - (rs.worldScroll * 0.04f) % 1f) + 1f) % 1f * size.width
                        val sy = (0.10f + (s % 4) * 0.08f) * size.height
                        val starAlpha = (0.30f + 0.55f * nightAmount(rs.dayNightPhase)).coerceIn(0.2f, 0.85f)
                        drawCircle(Color.White.copy(alpha = starAlpha), radius = if (s % 2 == 0) 2.5f else 1.5f, center = Offset(sx, sy))
                    }
                    val cloudScreenY = rs.groundBaseY - 210f
                    if (cloudScreenY > -40f) {
                        for (c in 0..4) {
                            val cx = (((c * 0.28f - (rs.worldScroll * 0.14f) % 1.4f) + 1.4f) % 1.4f - 0.2f) * size.width
                            val cy = cloudScreenY + (c % 2) * 26f
                            drawOval(
                                color = Color.White.copy(alpha = 0.22f),
                                topLeft = Offset(cx - 55f, cy - 18f),
                                size = Size(110f, 36f)
                            )
                            drawCircle(Color.White.copy(alpha = 0.22f), 22f, Offset(cx - 18f, cy - 12f))
                            drawCircle(Color.White.copy(alpha = 0.22f), 26f, Offset(cx + 16f, cy - 10f))
                        }
                    }

                    // Aurora parallax mountains background
                    val mountainPath = Path().apply {
                        moveTo(0f, rs.groundBaseY)
                        for (s in 0..9) {
                            val mx = s * (size.width / 9f)
                            val my = rs.groundBaseY - 78f - abs(sin((s + rs.worldScroll * 0.26f).toDouble())).toFloat() * 76f
                            lineTo(mx, my)
                        }
                        lineTo(size.width, rs.groundBaseY)
                        close()
                    }
                    drawPath(mountainPath, color = lerp(rs.currentZone.mountainColor, Color(0xFF1E1B4B), na).copy(alpha = 0.78f))

                    // Rolling Candy-Snow Hills Foreground
                    val hillPath = Path().apply {
                        moveTo(0f, size.height)
                        val steps = 36
                        for (i in 0..steps) {
                            val nx = i.toFloat() / steps
                            val px = nx * size.width
                            val py = rs.groundBaseY + rs.hillHeightPx(rs.worldScroll, nx)
                            lineTo(px, py)
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(
                        hillPath,
                        brush = Brush.verticalGradient(
                            if (rs.feverTimer > 0f) listOf(Color(0xFFF472B6), Color(0xFF7C3AED))
                            else listOf(
                                lerp(rs.currentZone.hillTop, Color(0xFF1E3A8A), na),
                                lerp(rs.currentZone.hillBottom, Color(0xFF312E81), na)
                            )
                        )
                    )
                    val crestPath = Path().apply {
                        val steps = 36
                        for (i in 0..steps) {
                            val nx = i.toFloat() / steps
                            val px = nx * size.width
                            val py = rs.groundBaseY + rs.hillHeightPx(rs.worldScroll, nx)
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                    }
                    drawPath(
                        crestPath,
                        color = if (rs.feverTimer > 0f) GoldCoin else lerp(rs.currentZone.ridgeAccent, Color(0xFF818CF8), na),
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )

                    // Checkered End-of-Level Bounce Gate (approaching within last 90m before endless bounce-over!)
                    if (rs.runnerState == RunnerState.RUNNING && rs.metersToGate in 0L..90L) {
                        val gateNormX = 0.22f + (rs.metersToGate / 90f) * 0.88f
                        val gx = gateNormX * size.width
                        val gy = rs.groundBaseY + rs.hillHeightPx(rs.worldScroll, gateNormX.coerceIn(0f, 1f))
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(GoldCoin, Color(0xFFEC4899), rs.currentZone.ridgeAccent)
                            ),
                            topLeft = Offset(gx - 11f, gy - 148f),
                            size = Size(22f, 148f)
                        )
                        drawCircle(
                            color = GoldCoin,
                            radius = 22f,
                            center = Offset(gx, gy - 156f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 28f,
                            center = Offset(gx, gy - 156f),
                            style = Stroke(width = 3.5f)
                        )
                    }

                    // Arcade Speed Lines
                    if (rs.runnerState == RunnerState.RUNNING && (rs.rollMomentum > 1.45f || rs.dashTimer > 0f || rs.feverTimer > 0f || rs.isPowerSpeedSurge)) {
                        val lineCount = if (rs.feverTimer > 0f || rs.dashTimer > 0f || rs.isPowerSpeedSurge) 9 else 5
                        for (l in 0 until lineCount) {
                            val ly = (0.14f + l * 0.09f) * size.height
                            val lx = ((l * 0.27f - (rs.worldScroll * 1.9f) % 1f) + 1f) % 1f * size.width
                            drawLine(
                                color = Color.White.copy(alpha = 0.24f),
                                start = Offset(lx, ly),
                                end = Offset(lx + 72f, ly),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Elevator platform during descent into the mini-game
                    if (rs.runnerState == RunnerState.ELEVATOR) {
                        val px = 0.22f * size.width
                        val py = rs.groundBaseY + rs.hillHeightPx(rs.worldScroll, 0.22f) - rs.playerNormY - ELEVATOR_PLATFORM_Y_OFFSET
                        drawRect(
                            color = Color(0xFF94A3B8).copy(alpha = 0.85f),
                            topLeft = Offset(px - ELEVATOR_PLATFORM_HALF, py + ELEVATOR_PLATFORM_Y_OFFSET),
                            size = Size(ELEVATOR_PLATFORM_HALF * 2f, ELEVATOR_PLATFORM_HEIGHT)
                        )
                        drawRect(
                            color = Color(0xFF64748B),
                            topLeft = Offset(px - ELEVATOR_PLATFORM_HALF, py + ELEVATOR_PLATFORM_Y_OFFSET + ELEVATOR_PLATFORM_HEIGHT),
                            size = Size(ELEVATOR_PLATFORM_HALF * 2f, ELEVATOR_PLATFORM_BASE)
                        )
                    }

                    // Rainbow Speed Trail behind Puffle
                    rs.trailPoints.forEachIndexed { idx, (tx, ty) ->
                        val alpha = ((1f - idx / 16f) * if (rs.feverTimer > 0f) 0.80f else 0.48f).coerceIn(0f, 1f)
                        val ptColor = if (rs.feverTimer > 0f) {
                            listOf(CoralPop, GoldCoin, MintGlow, CyanPulse, VioletPrism)[idx % 5]
                        } else {
                            rs.trailPalette[idx % rs.trailPalette.size]
                        }
                        drawCircle(
                            color = ptColor.copy(alpha = alpha),
                            radius = (19f - idx * 1.0f).coerceAtLeast(4f),
                            center = Offset(tx * size.width, rs.groundBaseY + rs.hillHeightPx(rs.worldScroll, tx) - ty - 26f)
                        )
                    }

                    // Pickups: Coins, Power Juices, Roll Charges, Care Items, Springs, Sky Rings & Capsules
                    rs.pickups.forEach { item ->
                        val cx = item.x * size.width
                        val cy = rs.groundBaseY + rs.hillHeightPx(rs.worldScroll, item.x) - item.y - 26f
                        when (item.kind) {
                            PickupKind.COIN -> {
                                drawCherryBlossom(cx, cy, rs.currentZone.biomeName, rs.worldScroll)
                            }
                            PickupKind.STAR_GEM -> {
                                drawCircle(Color(0xFFF472B6), 17f, Offset(cx, cy))
                                drawCircle(Color.White.copy(alpha = 0.72f), 6f, Offset(cx - 4f, cy - 4f))
                            }
                            PickupKind.POWER_UP -> {
                                val pKind = item.powerUp ?: PowerUpKind.SPEED_SURGE
                                val pCol = Color(GeneticsEngine.parseHexSafe(pKind.accentHex))
                                val pulse = 0.5f + 0.5f * sin((rs.worldScroll * 6.0f).toDouble()).toFloat()
                                drawCircle(pCol.copy(alpha = 0.20f + pulse * 0.18f), 31f + pulse * 5f, Offset(cx, cy))
                                drawCircle(pCol, 19f, Offset(cx, cy))
                                drawCircle(Color.White.copy(alpha = 0.85f), 19f, Offset(cx, cy), style = Stroke(width = 3f))
                                when (pKind) {
                                    PowerUpKind.SPEED_SURGE -> {
                                        val bolt = Path().apply {
                                            moveTo(cx + 3f, cy - 13f)
                                            lineTo(cx - 8f, cy + 1f)
                                            lineTo(cx - 1f, cy + 1f)
                                            lineTo(cx - 4f, cy + 13f)
                                            lineTo(cx + 9f, cy - 3f)
                                            lineTo(cx + 1f, cy - 3f)
                                            close()
                                        }
                                        drawPath(bolt, Color(0xFF0B1020))
                                    }
                                    PowerUpKind.COIN_MAGNET -> {
                                        drawArc(
                                            color = Color(0xFF0B1020),
                                            startAngle = 180f,
                                            sweepAngle = 180f,
                                            useCenter = false,
                                            topLeft = Offset(cx - 11f, cy - 10f),
                                            size = Size(22f, 22f),
                                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                                        )
                                        drawRect(
                                            color = Color(0xFF0B1020),
                                            topLeft = Offset(cx - 11f, cy),
                                            size = Size(6f, 9f)
                                        )
                                        drawRect(
                                            color = Color(0xFF0B1020),
                                            topLeft = Offset(cx + 5f, cy),
                                            size = Size(6f, 9f)
                                        )
                                    }
                                    PowerUpKind.STAR_SHIELD -> {
                                        val star = Path().apply {
                                            for (sIdx in 0 until 10) {
                                                val angleRad = (-90f + sIdx * 36f) * PI.toFloat() / 180f
                                                val radius = if (sIdx % 2 == 0) 12.5f else 5.4f
                                                val sx = cx + radius * kotlin.math.cos(angleRad)
                                                val sy = cy + radius * sin(angleRad)
                                                if (sIdx == 0) moveTo(sx, sy) else lineTo(sx, sy)
                                            }
                                            close()
                                        }
                                        drawPath(star, Color(0xFF0B1020))
                                    }
                                    PowerUpKind.SCORE_PRISM -> {
                                        val diamond = Path().apply {
                                            moveTo(cx, cy - 13f)
                                            lineTo(cx + 10f, cy)
                                            lineTo(cx, cy + 13f)
                                            lineTo(cx - 10f, cy)
                                            close()
                                        }
                                        drawPath(diamond, Color(0xFF0B1020))
                                        drawCircle(Color(0xFFA855F7), 4f, Offset(cx, cy))
                                    }
                                    PowerUpKind.GOLD_RUSH -> {
                                        drawCircle(Color(0xFF0B1020), 7f, Offset(cx - 5f, cy + 5f))
                                        drawCircle(Color(0xFFFBBF24), 5f, Offset(cx + 5f, cy - 4f))
                                        drawCircle(
                                            Color(0xFF0B1020),
                                            5f,
                                            Offset(cx + 5f, cy - 4f),
                                            style = Stroke(width = 2f)
                                        )
                                    }
                                    PowerUpKind.SUPER_BOUNCE -> {
                                        for (chevron in 0..1) {
                                            val chevronY = cy + 1f + chevron * 9f
                                            val chevronPath = Path().apply {
                                                moveTo(cx - 9f, chevronY)
                                                lineTo(cx, chevronY - 9f)
                                                lineTo(cx + 9f, chevronY)
                                            }
                                            drawPath(
                                                chevronPath,
                                                Color(0xFF0B1020),
                                                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                                            )
                                        }
                                    }
                                }
                            }
                            PickupKind.POWER_JUICE -> {
                                val jCol = Color(GeneticsEngine.parseHexSafe((item.juiceReward ?: PowerJuice.TURBO_BERRY).accentHex))
                                drawCircle(jCol.copy(alpha = 0.34f), 26f, Offset(cx, cy))
                                drawRoundRect(
                                    color = jCol,
                                    topLeft = Offset(cx - 12f, cy - 17f),
                                    size = Size(24f, 32f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                                )
                                drawRect(
                                    color = Color.White,
                                    topLeft = Offset(cx - 6f, cy - 22f),
                                    size = Size(12f, 6f)
                                )
                                drawCircle(Color.White.copy(alpha = 0.85f), 4f, Offset(cx - 4f, cy - 5f))
                            }
                            PickupKind.ROLL_CHARGE -> {
                                drawCircle(CyanPulse.copy(alpha = 0.36f), 24f, Offset(cx, cy))
                                drawCircle(CyanPulse, 16f, Offset(cx, cy), style = Stroke(width = 5f))
                                drawCircle(GoldCoin, 9f, Offset(cx, cy))
                            }
                            PickupKind.SKY_RING -> {
                                drawOval(
                                    color = GoldCoin,
                                    topLeft = Offset(cx - 18f, cy - 30f),
                                    size = Size(36f, 60f),
                                    style = Stroke(width = 7f)
                                )
                                drawOval(
                                    color = CyanPulse.copy(alpha = 0.65f),
                                    topLeft = Offset(cx - 12f, cy - 23f),
                                    size = Size(24f, 46f),
                                    style = Stroke(width = 3f)
                                )
                            }
                            PickupKind.JELLY_SPRING -> {
                                val baseHy = rs.groundBaseY + rs.hillHeightPx(rs.worldScroll, item.x)
                                drawOval(
                                    color = Color(0xFFF472B6),
                                    topLeft = Offset(cx - 24f, baseHy - 22f),
                                    size = Size(48f, 24f)
                                )
                                drawOval(
                                    color = Color.White.copy(alpha = 0.55f),
                                    topLeft = Offset(cx - 16f, baseHy - 18f),
                                    size = Size(20f, 8f)
                                )
                            }
                            PickupKind.BERRY_FOOD -> {
                                drawCircle(CoralPop, 16f, Offset(cx, cy))
                                drawCircle(MintGlow, 6f, Offset(cx, cy - 15f))
                            }
                            PickupKind.SOAP_BUBBLE -> {
                                drawCircle(CyanPulse.copy(alpha = 0.45f), 17f, Offset(cx, cy))
                                drawCircle(Color.White, 17f, Offset(cx, cy), style = Stroke(width = 3f))
                            }
                            PickupKind.HAPPY_STAR -> {
                                drawCircle(MintGlow, 17f, Offset(cx, cy))
                                drawCircle(Color.White, 7f, Offset(cx, cy))
                            }
                            PickupKind.PET_CAPSULE -> {
                                drawCircle(VioletPrism, 23f, Offset(cx, cy))
                                drawArc(
                                    color = GoldCoin,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = true,
                                    topLeft = Offset(cx - 23f, cy - 23f),
                                    size = Size(46f, 46f)
                                )
                                drawCircle(Color.White, 23f, Offset(cx, cy), style = Stroke(width = 3.5f))
                                drawCircle(Color.White, 7f, Offset(cx, cy))
                            }
                        }
                    }

                    // Subtle lane indicators for readability
                    for (l in -1..1) {
                        val lx = (0.22f + l * 0.18f) * size.width
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = Offset(lx, 0f),
                            end = Offset(lx, size.height),
                            strokeWidth = 2f
                        )
                    }

                    // Hazards (Spikes & Breakable Candy Crates)
                    rs.hazards.forEach { hz ->
                        val hx = hz.x * size.width + hz.lane * size.width * 0.18f
                        val hy = rs.groundBaseY + rs.hillHeightPx(rs.worldScroll, hz.x)
                        when (hz.kind) {
                            RolloHazardKind.CRATE -> {
                                drawRect(
                                    color = Color(0xFFC4B5FD),
                                    topLeft = Offset(hx - 24f, hy - hz.height),
                                    size = Size(48f, hz.height)
                                )
                                drawRect(
                                    color = Color.White.copy(alpha = 0.60f),
                                    topLeft = Offset(hx - 24f, hy - hz.height),
                                    size = Size(48f, hz.height),
                                    style = Stroke(width = 3f)
                                )
                                drawLine(
                                    color = Color(0xFFFDE047).copy(alpha = 0.8f),
                                    start = Offset(hx - 20f, hy - hz.height + 4f),
                                    end = Offset(hx + 20f, hy - 4f),
                                    strokeWidth = 3f
                                )
                            }
                            RolloHazardKind.SPIKE -> {
                                val spike = Path().apply {
                                    moveTo(hx - 21f, hy)
                                    lineTo(hx, hy - hz.height)
                                    lineTo(hx + 21f, hy)
                                    close()
                                }
                                drawPath(spike, color = Color(0xFFF9A8D4))
                                drawPath(spike, color = Color.White.copy(alpha = 0.35f), style = Stroke(width = 2f))
                            }
                            RolloHazardKind.ENEMY -> {
                                drawRoundRect(
                                    color = Color(0xFFFF8A8A),
                                    topLeft = Offset(hx - 22f, hy - hz.height),
                                    size = Size(44f, hz.height),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                                )
                                drawCircle(Color.White, 6f, Offset(hx - 8f, hy - hz.height + 12f))
                                drawCircle(Color(0xFF3B2F5C), 3f, Offset(hx - 8f, hy - hz.height + 12f))
                            }
                            RolloHazardKind.BOUNCE -> {
                                drawRoundRect(
                                    color = Color(0xFF7DD3A8),
                                    topLeft = Offset(hx - 26f, hy - hz.height),
                                    size = Size(52f, hz.height),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.7f),
                                    start = Offset(hx - 18f, hy - hz.height + 6f),
                                    end = Offset(hx + 18f, hy - hz.height + 6f),
                                    strokeWidth = 3f
                                )
                            }
                            RolloHazardKind.SLIME -> {
                                drawRoundRect(
                                    color = Color(0xFF86EFAC).copy(alpha = 0.85f),
                                    topLeft = Offset(hx - 24f, hy - hz.height),
                                    size = Size(48f, hz.height),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f)
                                )
                                drawCircle(
                                    color = Color(0xFF22C55E).copy(alpha = 0.6f),
                                    radius = 6f,
                                    center = Offset(hx, hy - hz.height / 2f)
                                )
                            }
                            RolloHazardKind.OVERHEAD -> {
                                // Hanging bar you must slide under
                                drawRoundRect(
                                    color = Color(0xFFFBBF24).copy(alpha = 0.85f),
                                    topLeft = Offset(hx - 40f, hy - hz.height),
                                    size = Size(80f, 14f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.5f),
                                    start = Offset(hx - 36f, hy - hz.height + 7f),
                                    end = Offset(hx + 36f, hy - hz.height + 7f),
                                    strokeWidth = 2f
                                )
                                // Slide telegraph: pulse a downward chevron while approaching
                                if (hx < rs.widthPx * 0.92f) {
                                    val pulse = if (rs.reduceMotion) 0.6f else (0.45f + 0.35f * abs(sin(rs.worldScroll * 5f + hx)))
                                    val warnY = hy - hz.height - 20f
                                    val warn = Path().apply {
                                        moveTo(hx - 12f, warnY - 10f)
                                        lineTo(hx + 12f, warnY - 10f)
                                        lineTo(hx, warnY + 2f)
                                        close()
                                    }
                                    drawPath(warn, color = Color(0xFFFDE68A).copy(alpha = pulse))
                                }
                            }
                        }
                    }
}
