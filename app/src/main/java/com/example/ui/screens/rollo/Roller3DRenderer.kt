package com.example.ui.screens.rollo

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.data.model.PetRecord
import com.example.data.catalog.SpeciesSprites
import com.example.data.model.PuffleAssetModel
import com.example.data.model.SanctuaryLevel
import com.example.data.model.SpecialEventType
import com.example.domain.TrailStyle
import com.example.domain.GeneticsEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class RollerBiomePalette(
    val skyTop: Color,
    val skyHorizon: Color,
    val oceanDeep: Color,
    val oceanShallow: Color,
    val grassLight: Color,
    val grassDark: Color,
    val cliffBase: Color,
    val cliffBand: Color
) {
    companion object {
        fun forLevel(level: SanctuaryLevel, activeEvent: SpecialEventType?): RollerBiomePalette {
            val base = when (level.levelNumber) {
                2 -> RollerBiomePalette( // Chocolate Forest - lush sunlit turquoise + warm moss
                    skyTop = Color(0xFF0284C7),
                    skyHorizon = Color(0xFFBAE6FD),
                    oceanDeep = Color(0xFF0284C7),
                    oceanShallow = Color(0xFF22D3EE),
                    grassLight = Color(0xFF74C34C),
                    grassDark = Color(0xFF5FA83A),
                    cliffBase = Color(0xFF6B5344),
                    cliffBand = Color(0xFF523D30)
                )
                4, 9 -> RollerBiomePalette( // Crystal Canyon / Cosmic Expanse
                    skyTop = Color(0xFF1D4ED8),
                    skyHorizon = Color(0xFFA5F3FC),
                    oceanDeep = Color(0xFF0369A1),
                    oceanShallow = Color(0xFF38BDF8),
                    grassLight = Color(0xFF5EEAD4),
                    grassDark = Color(0xFF2DD4BF),
                    cliffBase = Color(0xFF5B6073),
                    cliffBand = Color(0xFF424759)
                )
                6 -> RollerBiomePalette( // Frosting Peaks
                    skyTop = Color(0xFF0369A1),
                    skyHorizon = Color(0xFFE0F2FE),
                    oceanDeep = Color(0xFF0284C7),
                    oceanShallow = Color(0xFF67E8F9),
                    grassLight = Color(0xFF86EFAC),
                    grassDark = Color(0xFF4ADE80),
                    cliffBase = Color(0xFF64748B),
                    cliffBand = Color(0xFF475569)
                )
                7, 12 -> RollerBiomePalette( // Golden Sky Palace / Volcano
                    skyTop = Color(0xFF0284C7),
                    skyHorizon = Color(0xFFFDE68A),
                    oceanDeep = Color(0xFF0891B2),
                    oceanShallow = Color(0xFF22D3EE),
                    grassLight = Color(0xFF84CC16),
                    grassDark = Color(0xFF65A30D),
                    cliffBase = Color(0xFF646B75),
                    cliffBand = Color(0xFF4B515B)
                )
                else -> RollerBiomePalette( // Iconic Roller Rush Azure Sky + Emerald Islands + Turquoise Ocean
                    skyTop = Color(0xFF0077EC),
                    skyHorizon = Color(0xFF8AE2FF),
                    oceanDeep = Color(0xFF0492C2),
                    oceanShallow = Color(0xFF2CE3F5),
                    grassLight = Color(0xFF70C94B),
                    grassDark = Color(0xFF5DB63D),
                    cliffBase = Color(0xFF5B636E),
                    cliffBand = Color(0xFF464D56)
                )
            }
            return when (activeEvent) {
                SpecialEventType.GOLDEN_ISLAND -> base.copy(
                    skyHorizon = Color(0xFFFEF08A),
                    grassLight = Color(0xFFA3E635),
                    grassDark = Color(0xFF84CC16)
                )
                SpecialEventType.RAINBOW_BRIDGE -> base.copy(
                    skyHorizon = Color(0xFFFBCFE8)
                )
                SpecialEventType.TREASURE_CAVE -> base.copy(
                    skyTop = Color(0xFF312E81),
                    skyHorizon = Color(0xFFA5B4FC)
                )
                else -> base
            }
        }
    }
}

@Composable
fun Roller3DCanvas(
    world: Roller3DWorldState,
    activePet: PetRecord,
    level: SanctuaryLevel,
    selectedTrail: TrailStyle,
    runnerState: RunnerState,
    framePulse: Long,
    modifier: Modifier = Modifier
) {
    // framePulse read ensures smooth 60fps recomposition of the Canvas
    val tick = framePulse
    val assetModel = SpeciesSprites.forPet(activePet)
    val palette = RollerBiomePalette.forLevel(level, world.activeEvent)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.42f
        val time = world.worldTime + (tick and 0L).toFloat()

        // 1. Sky & Volumetric God Rays
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.skyTop, lerp(palette.skyTop, palette.skyHorizon, 0.55f), palette.skyHorizon),
                startY = 0f,
                endY = horizonY + 12f
            ),
            topLeft = Offset.Zero,
            size = Size(w, horizonY + 14f)
        )
        drawGodRays(w, horizonY, time)

        // 2. Crystal-Turquoise Ocean with animated wave caustics
        drawCrystalOcean(w, h, horizonY, world.playerZ, time, palette)

        // 3. Distant atmospheric horizon landmarks (huge cliff arch + round stone pillar from screenshots)
        drawHorizonSilhouettes(w, h, horizonY, world.camX, world.playerZ, palette)

        // 4. Painter-sorted 3D Floating Islands (back to front)
        val sortedChunks = world.chunks.sortedByDescending { it.zEnd }
        for (chunk in sortedChunks) {
            drawFloatingIslandChunk(chunk, world, w, h, palette, time)
        }

        // 5. Collectibles & Cyan Jump Pads sorted back-to-front
        val activePickups = world.pickups.filter { !it.collected }.sortedByDescending { it.z }
        for (pickup in activePickups) {
            drawTrackPickup(pickup, world, w, h, palette, time)
        }

        // 6. Hazards sorted back-to-front
        val activeHazards = world.hazards.filter { !it.smashed }.sortedByDescending { it.z }
        for (hz in activeHazards) {
            drawTrackHazard(hz, world, w, h, palette)
        }

        // 7. Character Trail & Grass Wake
        drawTrailWake(world, selectedTrail, w, h)

        // 8. Water splash rings if touching ocean
        if (world.waterSplashTimer > 0f) {
            drawWaterSplash(world, w, h)
        }

        // 9. Rolling 3D Tumbling Puffle Mascot
        drawTumblingPuffle3D(world, activePet, assetModel, runnerState, w, h, time)

        // 10. Collection Burst Rings
        drawBurstEffects(world, w, h)

        // 11. Speed lines when dashing or Speed Surge is active
        if (runnerState == RunnerState.RUNNING && (world.dashTimer > 0f || world.timedPowerUps.isSpeedBoosted)) {
            drawSpeedLines(w, h, time)
        }
    }
}

private fun DrawScope.drawGodRays(w: Float, horizonY: Float, time: Float) {
    val sway = sin(time * 0.45f) * w * 0.03f
    for (i in 0..3) {
        val xTop = w * (0.22f + i * 0.21f) + sway
        val rayPath = Path().apply {
            moveTo(xTop - w * 0.04f, 0f)
            lineTo(xTop + w * 0.05f, 0f)
            lineTo(xTop + w * 0.16f, horizonY)
            lineTo(xTop - w * 0.10f, horizonY)
            close()
        }
        drawPath(
            path = rayPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.11f), Color.Transparent),
                startY = 0f,
                endY = horizonY
            )
        )
    }
}

private fun DrawScope.drawCrystalOcean(
    w: Float,
    h: Float,
    horizonY: Float,
    playerZ: Float,
    time: Float,
    palette: RollerBiomePalette
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.skyHorizon.copy(alpha = 0.92f),
                palette.oceanShallow,
                palette.oceanDeep
            ),
            startY = horizonY - 4f,
            endY = h
        ),
        topLeft = Offset(0f, horizonY - 4f),
        size = Size(w, h - horizonY + 8f)
    )

    // Animated caustic water ribbons sweeping toward camera
    val bands = 14
    for (i in 0 until bands) {
        val tBase = (i.toFloat() / bands)
        val scrollT = (tBase + (playerZ * 0.035f + time * 0.06f)) % 1.0f
        val perspectiveT = scrollT * scrollT
        val y = horizonY + 8f + perspectiveT * (h - horizonY)
        val alpha = (0.10f + perspectiveT * 0.22f).coerceIn(0.05f, 0.34f)
        val waveThickness = 2f + perspectiveT * 10f
        val wavePath = Path()
        val steps = 8
        for (s in 0..steps) {
            val sx = (s.toFloat() / steps) * w
            val sy = y + sin(sx * 0.018f + time * 2.1f + i * 1.4f) * (3f + perspectiveT * 9f)
            if (s == 0) wavePath.moveTo(sx, sy) else wavePath.lineTo(sx, sy)
        }
        drawPath(
            path = wavePath,
            color = Color(0xFFA5F3FC).copy(alpha = alpha),
            style = Stroke(width = waveThickness, cap = StrokeCap.Round)
        )
    }

    // Diagonal bright turquoise ocean shimmer streaks
    for (s in 0..7) {
        val sx = ((s * 0.17f + sin(time * 0.2f + s) * 0.04f) * w)
        val sy = horizonY + h * (0.12f + (s % 4) * 0.11f)
        drawOval(
            color = Color(0xFF67E8F9).copy(alpha = 0.16f),
            topLeft = Offset(sx - 46f, sy),
            size = Size(92f, 14f)
        )
    }
}

private fun DrawScope.drawHorizonSilhouettes(
    w: Float,
    h: Float,
    horizonY: Float,
    camX: Float,
    playerZ: Float,
    palette: RollerBiomePalette
) {
    val fogTint = lerp(palette.cliffBase, palette.skyHorizon, 0.62f)
    val parallaxX = -camX * 8f
    val bob = sin(playerZ * 0.05f) * 3f

    // Distant arch island (left-center)
    val archCenterX = w * 0.39f + parallaxX
    val archTopY = horizonY - h * 0.115f + bob
    val archW = w * 0.20f
    val archH = h * 0.13f
    val archPath = Path().apply {
        moveTo(archCenterX - archW * 0.5f, horizonY + 4f)
        lineTo(archCenterX - archW * 0.52f, archTopY)
        lineTo(archCenterX + archW * 0.52f, archTopY)
        lineTo(archCenterX + archW * 0.5f, horizonY + 4f)
        lineTo(archCenterX + archW * 0.16f, horizonY + 4f)
        lineTo(archCenterX + archW * 0.14f, archTopY + archH * 0.44f)
        quadraticTo(
            archCenterX,
            archTopY + archH * 0.22f,
            archCenterX - archW * 0.14f,
            archTopY + archH * 0.44f
        )
        lineTo(archCenterX - archW * 0.16f, horizonY + 4f)
        close()
    }
    drawPath(archPath, color = fogTint.copy(alpha = 0.58f))

    // Distant circular tower cliff (right-center)
    val pillarX = w * 0.55f + parallaxX
    val pillarW = w * 0.095f
    val pillarH = h * 0.145f
    drawRoundRect(
        color = fogTint.copy(alpha = 0.68f),
        topLeft = Offset(pillarX - pillarW * 0.5f, horizonY - pillarH + bob),
        size = Size(pillarW, pillarH + 6f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    // Grass cap on distant tower
    drawOval(
        color = lerp(palette.grassDark, palette.skyHorizon, 0.55f).copy(alpha = 0.72f),
        topLeft = Offset(pillarX - pillarW * 0.52f, horizonY - pillarH + bob - 4f),
        size = Size(pillarW * 1.04f, 10f)
    )
}

private fun DrawScope.drawFloatingIslandChunk(
    chunk: IslandChunk3D,
    world: Roller3DWorldState,
    w: Float,
    h: Float,
    palette: RollerBiomePalette,
    time: Float
) {
    // Draw side island first if behind or flanking
    chunk.sideIsland?.let { side ->
        drawIslandBox(
            centerX = side.centerX,
            halfWidth = side.halfWidth,
            zStart = side.zStart,
            zEnd = side.zEnd,
            surfaceY = side.surfaceY,
            cliffDepth = 3.4f,
            world = world,
            w = w,
            h = h,
            palette = palette,
            hasVines = false,
            hasLeftFence = false,
            hasRightFence = false,
            props = side.props,
            time = time
        )
    }

    drawIslandBox(
        centerX = chunk.centerX,
        halfWidth = chunk.halfWidth,
        zStart = chunk.zStart,
        zEnd = chunk.zEnd,
        surfaceY = chunk.surfaceY,
        cliffDepth = chunk.cliffDepth,
        world = world,
        w = w,
        h = h,
        palette = palette,
        hasVines = false,
        hasLeftFence = chunk.hasLeftFence,
        hasRightFence = chunk.hasRightFence,
        props = chunk.props,
        time = time
    )

    // Upper elevated cliff plateau on top of main island
    chunk.upperDeck?.let { deck ->
        drawIslandBox(
            centerX = deck.centerX,
            halfWidth = deck.halfWidth,
            zStart = deck.zStart,
            zEnd = deck.zEnd,
            surfaceY = deck.surfaceY,
            cliffDepth = (deck.surfaceY - chunk.surfaceY).coerceAtLeast(1.1f),
            world = world,
            w = w,
            h = h,
            palette = palette,
            hasVines = deck.hasVines,
            hasLeftFence = false,
            hasRightFence = false,
            props = emptyList(),
            time = time
        )
    }
}

private fun DrawScope.drawIslandBox(
    centerX: Float,
    halfWidth: Float,
    zStart: Float,
    zEnd: Float,
    surfaceY: Float,
    cliffDepth: Float,
    world: Roller3DWorldState,
    w: Float,
    h: Float,
    palette: RollerBiomePalette,
    hasVines: Boolean,
    hasLeftFence: Boolean,
    hasRightFence: Boolean,
    props: List<IslandProp3D>,
    time: Float
) {
    val camZ = world.camZ
    val visibleZStart = max(zStart, camZ + RollerProjection.NEAR_CLIP)
    val visibleZEnd = min(zEnd, camZ + RollerProjection.HORIZON_Z)
    if (visibleZEnd <= visibleZStart) return

    val pFrontL = RollerProjection.project(centerX - halfWidth, surfaceY, visibleZStart, world.camX, world.camY, camZ, w, h) ?: return
    val pFrontR = RollerProjection.project(centerX + halfWidth, surfaceY, visibleZStart, world.camX, world.camY, camZ, w, h) ?: return
    val pBackL = RollerProjection.project(centerX - halfWidth, surfaceY, visibleZEnd, world.camX, world.camY, camZ, w, h) ?: return
    val pBackR = RollerProjection.project(centerX + halfWidth, surfaceY, visibleZEnd, world.camX, world.camY, camZ, w, h) ?: return

    val bottomY = surfaceY - cliffDepth
    val bFrontL = RollerProjection.project(centerX - halfWidth, bottomY, visibleZStart, world.camX, world.camY, camZ, w, h)
    val bFrontR = RollerProjection.project(centerX + halfWidth, bottomY, visibleZStart, world.camX, world.camY, camZ, w, h)
    val bBackL = RollerProjection.project(centerX - halfWidth, bottomY, visibleZEnd, world.camX, world.camY, camZ, w, h)
    val bBackR = RollerProjection.project(centerX + halfWidth, bottomY, visibleZEnd, world.camX, world.camY, camZ, w, h)

    val avgFog = ((pFrontL.fogFactor + pBackL.fogFactor) * 0.5f).coerceIn(0f, 0.85f)
    val cliffCol = lerp(palette.cliffBase, palette.skyHorizon, avgFog)
    val cliffDarkCol = lerp(palette.cliffBand, palette.skyHorizon, avgFog)

    // Left or Right side cliff walls (if visible from camera X)
    if (world.camX < centerX - halfWidth + 0.35f && bFrontL != null && bBackL != null) {
        val leftWall = Path().apply {
            moveTo(pFrontL.screenX, pFrontL.screenY)
            lineTo(pBackL.screenX, pBackL.screenY)
            lineTo(bBackL.screenX, bBackL.screenY)
            lineTo(bFrontL.screenX, bFrontL.screenY)
            close()
        }
        drawPath(leftWall, color = lerp(cliffDarkCol, Color.Black, 0.14f))
        drawCliffStrataLines(pFrontL, pBackL, bFrontL, bBackL, cliffDarkCol)
    }
    if (world.camX > centerX + halfWidth - 0.35f && bFrontR != null && bBackR != null) {
        val rightWall = Path().apply {
            moveTo(pFrontR.screenX, pFrontR.screenY)
            lineTo(pBackR.screenX, pBackR.screenY)
            lineTo(bBackR.screenX, bBackR.screenY)
            lineTo(bFrontR.screenX, bFrontR.screenY)
            close()
        }
        drawPath(rightWall, color = lerp(cliffDarkCol, Color.Black, 0.18f))
        drawCliffStrataLines(pFrontR, pBackR, bFrontR, bBackR, cliffDarkCol)
    }

    // Front-facing cliff wall (always visible when island edge is ahead of camera)
    if (bFrontL != null && bFrontR != null) {
        val frontWall = Path().apply {
            moveTo(pFrontL.screenX, pFrontL.screenY)
            lineTo(pFrontR.screenX, pFrontR.screenY)
            lineTo(bFrontR.screenX, bFrontR.screenY)
            lineTo(bFrontL.screenX, bFrontL.screenY)
            close()
        }
        drawPath(frontWall, color = cliffCol)
        drawCliffStrataLines(pFrontL, pFrontR, bFrontL, bFrontR, cliffDarkCol)

        // Hanging green vines on elevated cliff faces!
        if (hasVines) {
            val vineColor = lerp(palette.grassDark, palette.skyHorizon, avgFog)
            val vineLeaf = lerp(palette.grassLight, palette.skyHorizon, avgFog)
            for (v in 0..4) {
                val frac = 0.18f + v * 0.16f
                val vx = pFrontL.screenX + (pFrontR.screenX - pFrontL.screenX) * frac
                val topY = pFrontL.screenY + 3f
                val vineLen = (bFrontL.screenY - pFrontL.screenY) * (0.42f + (v % 3) * 0.16f)
                drawLine(
                    color = vineColor,
                    start = Offset(vx, topY),
                    end = Offset(vx + sin(time * 2f + v) * 3f, topY + vineLen),
                    strokeWidth = (pFrontL.scale * 0.045f).coerceIn(2f, 6f),
                    cap = StrokeCap.Round
                )
                for (leafIdx in 1..3) {
                    val ly = topY + vineLen * (leafIdx / 3.4f)
                    val r = (pFrontL.scale * 0.075f).coerceIn(2.5f, 8f)
                    drawCircle(color = vineLeaf, radius = r, center = Offset(vx + (if (leafIdx % 2 == 0) r else -r) * 0.7f, ly))
                }
            }
        }
    }

    // Top striped emerald grass deck (split into longitudinal stripes for authentic Roller Rush lawn look)
    val stripeCount = 6
    val grassL = lerp(palette.grassLight, palette.skyHorizon, avgFog)
    val grassD = lerp(palette.grassDark, palette.skyHorizon, avgFog)

    for (s in 0 until stripeCount) {
        val t0 = s.toFloat() / stripeCount
        val t1 = (s + 1).toFloat() / stripeCount
        val flX = pFrontL.screenX + (pFrontR.screenX - pFrontL.screenX) * t0
        val frX = pFrontL.screenX + (pFrontR.screenX - pFrontL.screenX) * t1
        val blX = pBackL.screenX + (pBackR.screenX - pBackL.screenX) * t0
        val brX = pBackL.screenX + (pBackR.screenX - pBackL.screenX) * t1

        val quad = Path().apply {
            moveTo(flX, pFrontL.screenY)
            lineTo(frX, pFrontR.screenY)
            lineTo(brX, pBackR.screenY)
            lineTo(blX, pBackL.screenY)
            close()
        }
        drawPath(quad, color = if (s % 2 == 0) grassL else grassD)
    }

    // Crisp dark green turf lip along front cliff edge
    drawLine(
        color = lerp(Color(0xFF3E8E26), palette.skyHorizon, avgFog),
        start = Offset(pFrontL.screenX, pFrontL.screenY + 1f),
        end = Offset(pFrontR.screenX, pFrontR.screenY + 1f),
        strokeWidth = (pFrontL.scale * 0.07f).coerceIn(2.5f, 8f),
        cap = StrokeCap.Round
    )

    // Optional wooden fences on edges
    if (hasLeftFence) {
        drawFenceEdge(centerX - halfWidth + 0.1f, surfaceY, visibleZStart, visibleZEnd, world, w, h, avgFog, palette)
    }
    if (hasRightFence) {
        drawFenceEdge(centerX + halfWidth - 0.1f, surfaceY, visibleZStart, visibleZEnd, world, w, h, avgFog, palette)
    }

    // Props sorted back-to-front
    val visibleProps = props.filter { it.z in visibleZStart..visibleZEnd }.sortedByDescending { it.z }
    for (prop in visibleProps) {
        drawIslandProp(centerX + prop.localX, surfaceY, prop.z, prop, world, w, h, palette, time)
    }
}

private fun DrawScope.drawCliffStrataLines(
    tl: ProjectedPoint,
    tr: ProjectedPoint,
    bl: ProjectedPoint,
    br: ProjectedPoint,
    bandColor: Color
) {
    val bands = 5
    for (b in 1 until bands) {
        val f = b.toFloat() / bands
        val lx = tl.screenX + (bl.screenX - tl.screenX) * f
        val ly = tl.screenY + (bl.screenY - tl.screenY) * f
        val rx = tr.screenX + (br.screenX - tr.screenX) * f
        val ry = tr.screenY + (br.screenY - tr.screenY) * f
        drawLine(
            color = bandColor.copy(alpha = 0.68f),
            start = Offset(lx, ly),
            end = Offset(rx, ry),
            strokeWidth = (tl.scale * 0.045f).coerceIn(1.2f, 4.5f)
        )
    }
}

private fun DrawScope.drawFenceEdge(
    fx: Float,
    surfaceY: Float,
    zStart: Float,
    zEnd: Float,
    world: Roller3DWorldState,
    w: Float,
    h: Float,
    fog: Float,
    palette: RollerBiomePalette
) {
    val postCol = lerp(Color(0xFF92400E), palette.skyHorizon, fog)
    val railCol = lerp(Color(0xFFB45309), palette.skyHorizon, fog)
    val b0 = RollerProjection.project(fx, surfaceY, zStart + 0.5f, world.camX, world.camY, world.camZ, w, h) ?: return
    val t0 = RollerProjection.project(fx, surfaceY + 0.45f, zStart + 0.5f, world.camX, world.camY, world.camZ, w, h) ?: return
    val b1 = RollerProjection.project(fx, surfaceY, zEnd - 0.5f, world.camX, world.camY, world.camZ, w, h) ?: return
    val t1 = RollerProjection.project(fx, surfaceY + 0.45f, zEnd - 0.5f, world.camX, world.camY, world.camZ, w, h) ?: return

    drawLine(railCol, Offset(t0.screenX, t0.screenY), Offset(t1.screenX, t1.screenY), strokeWidth = (b0.scale * 0.05f).coerceIn(2f, 5f))
    drawLine(postCol, Offset(b0.screenX, b0.screenY), Offset(t0.screenX, t0.screenY), strokeWidth = (b0.scale * 0.06f).coerceIn(2f, 6f))
    drawLine(postCol, Offset(b1.screenX, b1.screenY), Offset(t1.screenX, t1.screenY), strokeWidth = (b1.scale * 0.06f).coerceIn(2f, 6f))
}

private fun DrawScope.drawIslandProp(
    wx: Float,
    wy: Float,
    wz: Float,
    prop: IslandProp3D,
    world: Roller3DWorldState,
    w: Float,
    h: Float,
    palette: RollerBiomePalette,
    time: Float
) {
    val base = RollerProjection.project(wx, wy, wz, world.camX, world.camY, world.camZ, w, h) ?: return
    val s = base.scale * prop.scale
    val fog = base.fogFactor.coerceIn(0f, 0.85f)

    // Soft tree/prop shadow on grass
    drawOval(
        color = Color.Black.copy(alpha = 0.16f * (1f - fog)),
        topLeft = Offset(base.screenX - s * 0.25f, base.screenY - s * 0.06f),
        size = Size(s * 0.50f, s * 0.14f)
    )

    when (prop.kind) {
        IslandPropKind.PALM_TREE -> {
            val top = RollerProjection.project(wx + 0.10f, wy + 1.45f * prop.scale, wz, world.camX, world.camY, world.camZ, w, h) ?: return
            val trunkCol = lerp(Color(0xFF785A43), palette.skyHorizon, fog)
            val frondCol = lerp(Color(0xFF84CC16), palette.skyHorizon, fog)
            val frondDark = lerp(Color(0xFF4D7C0F), palette.skyHorizon, fog)
            val trunkPath = Path().apply {
                moveTo(base.screenX - s * 0.06f, base.screenY)
                quadraticTo(base.screenX, (base.screenY + top.screenY) * 0.5f, top.screenX - s * 0.03f, top.screenY)
                lineTo(top.screenX + s * 0.03f, top.screenY)
                quadraticTo(base.screenX + s * 0.04f, (base.screenY + top.screenY) * 0.5f, base.screenX + s * 0.06f, base.screenY)
                close()
            }
            drawPath(trunkPath, trunkCol)
            // Fanning palm fronds
            val sway = sin(time * 2.2f + wz) * 4f
            for (f in 0..4) {
                val angle = -165f + f * 42f + sway
                val rad = angle * PI.toFloat() / 180f
                val fx = top.screenX + cos(rad) * s * 0.55f
                val fy = top.screenY + sin(rad) * s * 0.25f + abs(cos(rad)) * s * 0.12f
                drawLine(
                    color = if (f % 2 == 0) frondCol else frondDark,
                    start = Offset(top.screenX, top.screenY),
                    end = Offset(fx, fy),
                    strokeWidth = (s * 0.085f).coerceIn(2f, 9f),
                    cap = StrokeCap.Round
                )
            }
        }
        IslandPropKind.ROUND_TREE -> {
            val top = RollerProjection.project(wx, wy + 1.0f * prop.scale, wz, world.camX, world.camY, world.camZ, w, h) ?: return
            val trunkCol = lerp(Color(0xFF785A43), palette.skyHorizon, fog)
            val leafCol = lerp(Color(0xFF65C43F), palette.skyHorizon, fog)
            val leafHi = lerp(Color(0xFFA3E635), palette.skyHorizon, fog)
            drawLine(
                color = trunkCol,
                start = Offset(base.screenX, base.screenY),
                end = Offset(top.screenX, top.screenY),
                strokeWidth = (s * 0.09f).coerceIn(2f, 10f),
                cap = StrokeCap.Round
            )
            val r = s * 0.30f
            drawCircle(leafCol, radius = r, center = Offset(top.screenX, top.screenY))
            drawCircle(leafHi, radius = r * 0.58f, center = Offset(top.screenX - r * 0.22f, top.screenY - r * 0.25f))
        }
        IslandPropKind.FLOWER_BUSH -> {
            val bushCol = lerp(Color(0xFF22C55E), palette.skyHorizon, fog)
            val petalCol = lerp(Color(0xFFF472B6), palette.skyHorizon, fog)
            val r = s * 0.18f
            drawCircle(bushCol, radius = r, center = Offset(base.screenX, base.screenY - r * 0.5f))
            drawCircle(petalCol, radius = r * 0.26f, center = Offset(base.screenX - r * 0.35f, base.screenY - r * 0.8f))
            drawCircle(Color(0xFFFDE047), radius = r * 0.22f, center = Offset(base.screenX + r * 0.3f, base.screenY - r * 0.65f))
        }
        IslandPropKind.GLOW_MUSHROOM -> {
            val stem = lerp(Color(0xFFF8FAFC), palette.skyHorizon, fog)
            val cap = lerp(Color(0xFFC084FC), palette.skyHorizon, fog)
            val r = s * 0.16f
            drawLine(stem, Offset(base.screenX, base.screenY), Offset(base.screenX, base.screenY - r * 1.1f), strokeWidth = (r * 0.45f).coerceAtLeast(2f))
            drawArc(
                color = cap,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(base.screenX - r, base.screenY - r * 1.9f),
                size = Size(r * 2f, r * 1.5f)
            )
        }
        IslandPropKind.CRYSTAL_CLUSTER -> {
            val crysCol = lerp(Color(0xFF38BDF8), palette.skyHorizon, fog)
            val crysHi = lerp(Color(0xFFE0F2FE), palette.skyHorizon, fog)
            val r = s * 0.22f
            val path = Path().apply {
                moveTo(base.screenX - r * 0.6f, base.screenY)
                lineTo(base.screenX - r * 0.2f, base.screenY - r * 1.8f)
                lineTo(base.screenX + r * 0.4f, base.screenY - r * 1.2f)
                lineTo(base.screenX + r * 0.6f, base.screenY)
                close()
            }
            drawPath(path, crysCol)
            drawCircle(crysHi, radius = r * 0.22f, center = Offset(base.screenX, base.screenY - r * 1.1f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawTrackPickup(
    pickup: TrackPickup3D,
    world: Roller3DWorldState,
    w: Float,
    h: Float,
    palette: RollerBiomePalette,
    time: Float
) {
    if (pickup.kind == PickupKind3D.JUMP_PAD) {
        val p = RollerProjection.project(pickup.x, pickup.y, pickup.z, world.camX, world.camY, world.camZ, w, h) ?: return
        val r = (p.scale * 0.46f).coerceIn(8f, 64f)
        val pulse = 0.85f + sin(time * 7f) * 0.15f
        // Glowing cyan pad oval inlaid flat on the grass
        drawOval(
            color = Color(0xFF06B6D4).copy(alpha = 0.45f * pulse),
            topLeft = Offset(p.screenX - r * 1.25f, p.screenY - r * 0.48f),
            size = Size(r * 2.5f, r * 0.96f)
        )
        drawOval(
            color = Color(0xFF0EA5E9),
            topLeft = Offset(p.screenX - r, p.screenY - r * 0.36f),
            size = Size(r * 2f, r * 0.72f)
        )
        drawOval(
            color = Color(0xFF67E8F9),
            topLeft = Offset(p.screenX - r, p.screenY - r * 0.36f),
            size = Size(r * 2f, r * 0.72f),
            style = Stroke(width = (r * 0.14f).coerceAtLeast(2f))
        )
        // Double forward chevrons >>
        for (c in 0..1) {
            val cy = p.screenY + r * 0.08f - c * r * 0.22f
            val chev = Path().apply {
                moveTo(p.screenX - r * 0.42f, cy + r * 0.12f)
                lineTo(p.screenX, cy - r * 0.12f)
                lineTo(p.screenX + r * 0.42f, cy + r * 0.12f)
            }
            drawPath(
                chev,
                color = Color.White,
                style = Stroke(width = (r * 0.14f).coerceAtLeast(2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        return
    }

    val bob = sin(time * 4.2f + pickup.z) * 0.09f
    val p = RollerProjection.project(pickup.x, pickup.y + bob, pickup.z, world.camX, world.camY, world.camZ, w, h) ?: return
    val r = (p.scale * 0.23f).coerceIn(5f, 40f)
    val fog = p.fogFactor.coerceIn(0f, 0.78f)

    // Ground shadow directly beneath pickup
    RollerProjection.project(pickup.x, pickup.y - 0.40f, pickup.z, world.camX, world.camY, world.camZ, w, h)?.let { sh ->
        drawOval(
            color = Color.Black.copy(alpha = 0.22f * (1f - fog)),
            topLeft = Offset(sh.screenX - r * 0.7f, sh.screenY - r * 0.18f),
            size = Size(r * 1.4f, r * 0.36f)
        )
    }

    when (pickup.kind) {
        PickupKind3D.ROLLO_GEM -> {
            // Iconic Purple Diamond Gem from screenshots!
            val gemCol = lerp(Color(0xFF7C3AED), palette.skyHorizon, fog)
            val gemCore = lerp(Color(0xFFC084FC), palette.skyHorizon, fog)
            val spin = abs(cos(time * 2.8f + pickup.z * 0.6f)).coerceAtLeast(0.35f)
            val path = Path().apply {
                moveTo(p.screenX, p.screenY - r * 1.25f)
                lineTo(p.screenX + r * 0.92f * spin, p.screenY)
                lineTo(p.screenX, p.screenY + r * 1.25f)
                lineTo(p.screenX - r * 0.92f * spin, p.screenY)
                close()
            }
            drawPath(path, gemCol)
            drawPath(path, Color.White.copy(alpha = 0.85f * (1f - fog)), style = Stroke(width = (r * 0.16f).coerceAtLeast(1.4f)))
            drawCircle(gemCore, radius = r * 0.36f * spin, center = Offset(p.screenX, p.screenY - r * 0.15f))
        }
        PickupKind3D.GOLD_COIN -> {
            val spin = abs(cos(time * 4f + pickup.z)).coerceAtLeast(0.32f)
            drawOval(
                color = lerp(Color(0xFFF59E0B), palette.skyHorizon, fog),
                topLeft = Offset(p.screenX - r * spin, p.screenY - r),
                size = Size(r * 2f * spin, r * 2f)
            )
            drawOval(
                color = lerp(Color(0xFFFDE047), palette.skyHorizon, fog),
                topLeft = Offset(p.screenX - r * 0.68f * spin, p.screenY - r * 0.68f),
                size = Size(r * 1.36f * spin, r * 1.36f)
            )
        }
        PickupKind3D.TIMED_POWERUP -> {
            val col = Color(GeneticsEngine.parseHexSafe(pickup.timedPowerUpReward?.accentHex ?: "#22D3EE"))
            drawCircle(col.copy(alpha = 0.28f), radius = r * 1.55f, center = Offset(p.screenX, p.screenY))
            drawCircle(col, radius = r * 1.05f, center = Offset(p.screenX, p.screenY))
            drawCircle(Color.White, radius = r * 1.05f, center = Offset(p.screenX, p.screenY), style = Stroke(width = (r * 0.18f).coerceAtLeast(1.5f)))
            drawCircle(Color.White, radius = r * 0.42f, center = Offset(p.screenX, p.screenY))
        }
        PickupKind3D.PET_CAPSULE -> {
            drawCircle(Color(0xFFC084FC).copy(alpha = 0.32f), radius = r * 1.6f, center = Offset(p.screenX, p.screenY))
            drawArc(
                color = Color(0xFFA855F7),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(p.screenX - r * 1.05f, p.screenY - r * 1.05f),
                size = Size(r * 2.1f, r * 2.1f)
            )
            drawArc(
                color = Color(0xFFF8FAFC),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(p.screenX - r * 1.05f, p.screenY - r * 1.05f),
                size = Size(r * 2.1f, r * 2.1f)
            )
            drawCircle(Color(0xFFFACC15), radius = r * 0.35f, center = Offset(p.screenX, p.screenY))
        }
        PickupKind3D.EVENT_PORTAL -> {
            val evCol = Color(GeneticsEngine.parseHexSafe(pickup.specialEventReward?.accentHex ?: "#38BDF8"))
            drawCircle(evCol.copy(alpha = 0.35f), radius = r * 1.9f, center = Offset(p.screenX, p.screenY))
            drawCircle(evCol, radius = r * 1.35f, center = Offset(p.screenX, p.screenY), style = Stroke(width = (r * 0.3f).coerceAtLeast(2f)))
            drawCircle(Color.White, radius = r * 0.55f, center = Offset(p.screenX, p.screenY))
        }
        PickupKind3D.POWER_JUICE -> {
            val jCol = Color(GeneticsEngine.parseHexSafe(pickup.juiceReward?.accentHex ?: "#FB7185"))
            drawRoundRect(
                color = jCol,
                topLeft = Offset(p.screenX - r * 0.72f, p.screenY - r),
                size = Size(r * 1.44f, r * 1.9f),
                cornerRadius = CornerRadius(r * 0.45f, r * 0.45f)
            )
            drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.35f, center = Offset(p.screenX, p.screenY - r * 0.25f))
        }
        PickupKind3D.BERRY_FOOD -> {
            drawCircle(Color(0xFFFB7185), radius = r * 0.95f, center = Offset(p.screenX, p.screenY))
            drawCircle(Color(0xFF4ADE80), radius = r * 0.36f, center = Offset(p.screenX, p.screenY - r * 0.95f))
        }
        PickupKind3D.SOAP_BUBBLE -> {
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.42f), radius = r * 1.05f, center = Offset(p.screenX, p.screenY))
            drawCircle(Color.White, radius = r * 1.05f, center = Offset(p.screenX, p.screenY), style = Stroke(width = (r * 0.16f).coerceAtLeast(1.5f)))
        }
        PickupKind3D.HAPPY_STAR -> {
            drawCircle(Color(0xFF34D399), radius = r * 0.95f, center = Offset(p.screenX, p.screenY))
            drawCircle(Color(0xFFFEF08A), radius = r * 0.45f, center = Offset(p.screenX, p.screenY))
        }
        else -> Unit
    }
}

private fun DrawScope.drawTrackHazard(
    hz: TrackHazard3D,
    world: Roller3DWorldState,
    w: Float,
    h: Float,
    palette: RollerBiomePalette
) {
    val base = RollerProjection.project(hz.x, hz.y, hz.z, world.camX, world.camY, world.camZ, w, h) ?: return
    val top = RollerProjection.project(hz.x, hz.y + hz.height, hz.z, world.camX, world.camY, world.camZ, w, h) ?: return
    val fog = base.fogFactor.coerceIn(0f, 0.80f)
    val hwPx = (base.scale * hz.halfWidth).coerceIn(6f, 90f)
    val hPx = max(8f, base.screenY - top.screenY)

    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.24f * (1f - fog)),
        topLeft = Offset(base.screenX - hwPx * 1.05f, base.screenY - hPx * 0.10f),
        size = Size(hwPx * 2.1f, hPx * 0.22f)
    )

    when (hz.kind) {
        HazardKind3D.BOULDER -> {
            val rock = lerp(Color(0xFFCBD5E1), palette.skyHorizon, fog)
            val rockShade = lerp(Color(0xFF64748B), palette.skyHorizon, fog)
            val path = Path().apply {
                moveTo(base.screenX - hwPx, base.screenY)
                lineTo(base.screenX - hwPx * 0.72f, top.screenY + hPx * 0.12f)
                lineTo(base.screenX + hwPx * 0.15f, top.screenY)
                lineTo(base.screenX + hwPx * 0.95f, top.screenY + hPx * 0.24f)
                lineTo(base.screenX + hwPx, base.screenY)
                close()
            }
            drawPath(path, rock)
            drawPath(path, rockShade, style = Stroke(width = (base.scale * 0.04f).coerceAtLeast(1.5f)))
        }
        HazardKind3D.CRATE -> {
            val crateCol = lerp(Color(0xFFD97706), palette.skyHorizon, fog)
            val trimCol = lerp(Color(0xFF78350F), palette.skyHorizon, fog)
            drawRoundRect(
                color = crateCol,
                topLeft = Offset(base.screenX - hwPx, top.screenY),
                size = Size(hwPx * 2f, hPx),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = trimCol,
                topLeft = Offset(base.screenX - hwPx, top.screenY),
                size = Size(hwPx * 2f, hPx),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = (base.scale * 0.05f).coerceAtLeast(2f))
            )
            drawLine(trimCol, Offset(base.screenX - hwPx, top.screenY), Offset(base.screenX + hwPx, base.screenY), strokeWidth = 2.5f)
            drawLine(trimCol, Offset(base.screenX + hwPx, top.screenY), Offset(base.screenX - hwPx, base.screenY), strokeWidth = 2.5f)
        }
        HazardKind3D.WOOD_FENCE -> {
            val wood = lerp(Color(0xFFB45309), palette.skyHorizon, fog)
            val darkWood = lerp(Color(0xFF78350F), palette.skyHorizon, fog)
            drawRoundRect(
                color = wood,
                topLeft = Offset(base.screenX - hwPx, top.screenY + hPx * 0.18f),
                size = Size(hwPx * 2f, hPx * 0.24f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = darkWood,
                topLeft = Offset(base.screenX - hwPx * 0.85f, top.screenY),
                size = Size(hwPx * 0.22f, hPx),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = darkWood,
                topLeft = Offset(base.screenX + hwPx * 0.63f, top.screenY),
                size = Size(hwPx * 0.22f, hPx),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        HazardKind3D.SPIKE_CRYSTAL -> {
            val spikeCol = lerp(Color(0xFFF43F5E), palette.skyHorizon, fog)
            val path = Path().apply {
                moveTo(base.screenX - hwPx, base.screenY)
                lineTo(base.screenX - hwPx * 0.45f, top.screenY + hPx * 0.25f)
                lineTo(base.screenX, top.screenY)
                lineTo(base.screenX + hwPx * 0.45f, top.screenY + hPx * 0.22f)
                lineTo(base.screenX + hwPx, base.screenY)
                close()
            }
            drawPath(path, spikeCol)
            drawPath(path, Color(0xFFFFE4E6), style = Stroke(width = 2f))
        }
    }
}

private fun DrawScope.drawTrailWake(
    world: Roller3DWorldState,
    selectedTrail: TrailStyle,
    w: Float,
    h: Float
) {
    val trailColors = selectedTrail.colorHexes.map { Color(GeneticsEngine.parseHexSafe(it)) }
    val nodes = world.trailNodes
    if (nodes.size < 2) return
    for (i in 0 until nodes.size) {
        val node = nodes[i]
        val proj = RollerProjection.project(node.x, node.y, node.z, world.camX, world.camY, world.camZ, w, h) ?: continue
        val alpha = (1f - node.age / 0.65f).coerceIn(0f, 0.72f)
        val col = trailColors[i % trailColors.size]
        val r = (proj.scale * 0.16f * (1f - node.age)).coerceIn(2f, 22f)
        drawCircle(
            color = col.copy(alpha = alpha * 0.55f),
            radius = r * 1.4f,
            center = Offset(proj.screenX, proj.screenY)
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha * 0.45f),
            radius = r * 0.5f,
            center = Offset(proj.screenX, proj.screenY)
        )
    }
}

private fun DrawScope.drawWaterSplash(world: Roller3DWorldState, w: Float, h: Float) {
    val p = RollerProjection.project(
        world.playerX,
        RollerProjection.BASE_OCEAN_Y + 0.65f,
        world.playerZ,
        world.camX,
        world.camY,
        world.camZ,
        w,
        h
    ) ?: return
    val ringProgress = 1f - world.waterSplashTimer
    val r = p.scale * (0.45f + ringProgress * 1.35f)
    drawOval(
        color = Color.White.copy(alpha = world.waterSplashTimer.coerceIn(0f, 0.85f)),
        topLeft = Offset(p.screenX - r, p.screenY - r * 0.35f),
        size = Size(r * 2f, r * 0.7f),
        style = Stroke(width = 5f)
    )
}

private fun DrawScope.drawTumblingPuffle3D(
    world: Roller3DWorldState,
    activePet: PetRecord,
    assetModel: PuffleAssetModel,
    runnerState: RunnerState,
    w: Float,
    h: Float,
    time: Float
) {
    val playerPos = RollerProjection.project(
        world.playerX,
        world.playerY,
        world.playerZ,
        world.camX,
        world.camY,
        world.camZ,
        w,
        h
    ) ?: return

    val radius = (playerPos.scale * 0.44f).coerceIn(18f, 92f)
    val primary = Color(GeneticsEngine.parseHexSafe(assetModel.primaryHex))
    val secondary = Color(GeneticsEngine.parseHexSafe(assetModel.secondaryHex))
    val cheek = Color(GeneticsEngine.parseHexSafe(assetModel.cheekHighlightHex))

    // Ambient shadow directly on island ground beneath Puffle
    val groundY = world.groundHeightAt(world.playerX, world.playerZ, world.playerY)
    if (groundY != null) {
        RollerProjection.project(world.playerX, groundY + 0.02f, world.playerZ, world.camX, world.camY, world.camZ, w, h)?.let { sh ->
            val heightGap = (world.playerY - groundY - 0.42f).coerceAtLeast(0f)
            val shadowScale = (1f / (1f + heightGap * 0.45f)).coerceIn(0.35f, 1.0f)
            val sr = radius * shadowScale
            drawOval(
                color = Color.Black.copy(alpha = 0.28f * shadowScale),
                topLeft = Offset(sh.screenX - sr * 1.05f, sh.screenY - sr * 0.26f),
                size = Size(sr * 2.1f, sr * 0.52f)
            )
        }
    }

    val center = Offset(playerPos.screenX, playerPos.screenY)
    val rx = radius * world.playerSquashX
    val ry = radius * world.playerSquashY

    // Starlight Invincibility / Slurp Shield Aura
    if (world.timedPowerUps.isInvincible) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFDE047).copy(alpha = 0.52f), Color(0xFF22D3EE).copy(alpha = 0.28f), Color.Transparent),
                center = center,
                radius = radius * 1.75f
            ),
            radius = radius * 1.75f,
            center = center
        )
    }
    if (world.shieldReady) {
        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = 0.22f),
            radius = radius * 1.38f,
            center = center
        )
        drawCircle(
            color = Color(0xFF67E8F9),
            radius = radius * 1.38f,
            center = center,
            style = Stroke(width = 3.5f)
        )
    }

    // Tumbling 3D somersault orientation from rollAngleDeg
    val rollRad = if (runnerState == RunnerState.RUNNING) world.rollAngleDeg * PI.toFloat() / 180f else 0f
    val cosRoll = cos(rollRad)
    val sinRoll = sin(rollRad)

    // Back feet when Puffle tumbles upside-down (authentic Roller Rush cute feet flip!)
    if (runnerState != RunnerState.READY && cosRoll < 0.2f) {
        val footY = center.y - ry * (0.45f - cosRoll * 0.35f)
        drawOval(Color(0xFF334155), topLeft = Offset(center.x - rx * 0.52f, footY), size = Size(rx * 0.36f, ry * 0.24f))
        drawOval(Color(0xFF334155), topLeft = Offset(center.x + rx * 0.16f, footY), size = Size(rx * 0.36f, ry * 0.24f))
    } else {
        // Tiny standing feet peeking underneath when upright/ready
        drawOval(Color(0xFF334155), topLeft = Offset(center.x - rx * 0.48f, center.y + ry * 0.78f), size = Size(rx * 0.34f, ry * 0.22f))
        drawOval(Color(0xFF334155), topLeft = Offset(center.x + rx * 0.14f, center.y + ry * 0.78f), size = Size(rx * 0.34f, ry * 0.22f))
    }

    // Classic Club Penguin smooth round puffball body (zero side triangles) with 3D rim shading
    val lobeCount = 14
    for (i in 0 until lobeCount) {
        val a = (i.toFloat() / lobeCount) * 2f * PI.toFloat() + sin(time * 3f) * 0.03f
        val px = center.x + cos(a) * rx * 0.84f
        val py = center.y + sin(a) * ry * 0.82f
        val puffCol = if (sin(a) > 0.35f) lerp(primary, Color(0xFF0F172A), 0.30f) else primary
        drawCircle(color = puffCol, radius = rx * 0.30f, center = Offset(px, py))
    }

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(lerp(primary, Color.White, 0.32f), primary, lerp(primary, Color(0xFF0F172A), 0.42f)),
            center = Offset(center.x - rx * 0.22f, center.y - ry * 0.32f),
            radius = rx * 1.4f
        ),
        topLeft = Offset(center.x - rx, center.y - ry * 0.96f),
        size = Size(rx * 2f, ry * 1.92f)
    )

    // Subtle sunlit rim highlight
    drawArc(
        color = Color.White.copy(alpha = 0.42f),
        startAngle = 205f,
        sweepAngle = 115f,
        useCenter = false,
        topLeft = Offset(center.x - rx * 0.9f, center.y - ry * 0.88f),
        size = Size(rx * 1.8f, ry * 1.75f),
        style = Stroke(width = (rx * 0.08f).coerceAtLeast(2f), cap = StrokeCap.Round)
    )

    // Fluffy Club Penguin top hair crest + cute leaf sprout orbiting around the tumbling sphere!
    val crestY = center.y - ry * (0.78f * cosRoll)
    val crestScaleY = abs(cosRoll).coerceAtLeast(0.28f)
    if (cosRoll > -0.65f) {
        // Fluffy hair tuft
        for (c in -1..1) {
            drawOval(
                color = lerp(secondary, primary, 0.35f),
                topLeft = Offset(center.x + c * rx * 0.24f - rx * 0.18f, crestY - ry * 0.32f * crestScaleY),
                size = Size(rx * 0.36f, ry * 0.40f * crestScaleY)
            )
        }
        // Adorable green leaf sprout bouncing on top (honoring both Visual Art Prompt & screenshots!)
        val leafBounce = sin(time * 7f) * 4f
        rotate(degrees = sin(time * 4f) * 8f, pivot = Offset(center.x, crestY)) {
            drawOval(
                color = Color(0xFF65A30D),
                topLeft = Offset(center.x - rx * 0.42f, crestY - ry * 0.28f + leafBounce),
                size = Size(rx * 0.40f, ry * 0.24f)
            )
            drawOval(
                color = Color(0xFF84CC16),
                topLeft = Offset(center.x + rx * 0.04f, crestY - ry * 0.30f + leafBounce),
                size = Size(rx * 0.40f, ry * 0.24f)
            )
            drawOval(
                color = Color(0xFFA3E635),
                topLeft = Offset(center.x - rx * 0.16f, crestY - ry * 0.48f + leafBounce),
                size = Size(rx * 0.32f, ry * 0.30f)
            )
        }
    }

    // Face eyes peek cleanly on the forward-facing phase of the roll (never upside-down clip!)
    if (sinRoll > 0.22f && runnerState == RunnerState.RUNNING) {
        val eyeY = center.y + ry * (0.35f - sinRoll * 0.45f)
        val eyeRadiusX = rx * 0.17f
        val eyeRadiusY = ry * 0.22f
        drawOval(cheek.copy(alpha = 0.45f), topLeft = Offset(center.x - rx * 0.62f, eyeY + eyeRadiusY * 0.4f), size = Size(rx * 0.24f, ry * 0.14f))
        drawOval(cheek.copy(alpha = 0.45f), topLeft = Offset(center.x + rx * 0.38f, eyeY + eyeRadiusY * 0.4f), size = Size(rx * 0.24f, ry * 0.14f))

        // Left & Right glossy eyes
        drawOval(Color.White, topLeft = Offset(center.x - rx * 0.38f - eyeRadiusX, eyeY - eyeRadiusY), size = Size(eyeRadiusX * 2f, eyeRadiusY * 2f))
        drawOval(Color.White, topLeft = Offset(center.x + rx * 0.38f - eyeRadiusX, eyeY - eyeRadiusY), size = Size(eyeRadiusX * 2f, eyeRadiusY * 2f))
        drawCircle(Color(0xFF0F172A), radius = eyeRadiusX * 0.62f, center = Offset(center.x - rx * 0.35f, eyeY))
        drawCircle(Color(0xFF0F172A), radius = eyeRadiusX * 0.62f, center = Offset(center.x + rx * 0.35f, eyeY))
        drawCircle(Color.White, radius = eyeRadiusX * 0.24f, center = Offset(center.x - rx * 0.39f, eyeY - eyeRadiusY * 0.26f))
        drawCircle(Color.White, radius = eyeRadiusX * 0.24f, center = Offset(center.x + rx * 0.31f, eyeY - eyeRadiusY * 0.26f))
    }

    // If Pet wears a crown or visor, tint a sparkly crown badge cleanly
    if (activePet.equippedHatId == "hat_crown") {
        drawCircle(Color(0xFFFACC15), radius = rx * 0.16f, center = Offset(center.x, crestY - ry * 0.2f))
    }
}

private fun DrawScope.drawBurstEffects(world: Roller3DWorldState, w: Float, h: Float) {
    for (burst in world.bursts) {
        val p = RollerProjection.project(burst.x, burst.y, burst.z, world.camX, world.camY, world.camZ, w, h) ?: continue
        val col = Color(burst.colorArgb)
        val radius = p.scale * (0.28f + (1f - burst.life) * 0.85f)
        drawCircle(
            color = col.copy(alpha = burst.life.coerceIn(0f, 0.85f)),
            radius = radius,
            center = Offset(p.screenX, p.screenY),
            style = Stroke(width = (3.5f * burst.life).coerceAtLeast(1f))
        )
    }
}

private fun DrawScope.drawSpeedLines(w: Float, h: Float, time: Float) {
    for (i in 0..9) {
        val angle = (i * 36f + (time * 120f) % 36f) * PI.toFloat() / 180f
        val innerR = w * 0.34f
        val outerR = w * 0.68f
        val cx = w * 0.5f
        val cy = h * 0.55f
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(cx + cos(angle) * innerR, cy + sin(angle) * innerR),
            end = Offset(cx + cos(angle) * outerR, cy + sin(angle) * outerR),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
    }
}
