package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.SpeciesSprites
import com.example.data.model.AnimationStyle
import com.example.data.model.EggRecord
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetRecord
import com.example.data.model.PhysicalMutation
import com.example.data.model.PuffleAssetModel
import com.example.data.model.PuffleCreatureStyle
import com.example.data.model.PuffleTuftStyle
import com.example.data.model.RareMutation
import com.example.domain.GeneticsEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PuffleAvatarCanvas(
    pet: PetRecord,
    modifier: Modifier = Modifier,
    rollAngleDegrees: Float = 0f,
    isRollingMode: Boolean = false,
    externalSquashX: Float = 1f,
    externalSquashY: Float = 1f
) {
    val transition = rememberInfiniteTransition(label = "puffle_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    val assetModel = SpeciesSprites.forPet(pet)
    val primaryColor = Color(GeneticsEngine.parseHexSafe(assetModel.primaryHex))
    val secondaryColor = Color(GeneticsEngine.parseHexSafe(assetModel.secondaryHex))
    val cheekHighlightColor = Color(GeneticsEngine.parseHexSafe(assetModel.cheekHighlightHex))

    Canvas(modifier = modifier) {
        val minDim = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = minDim * 0.295f

        val tallSilhouette = assetModel.creatureStyle in TALL_SILHOUETTE_STYLES
        val hatHeadroom = pet.equippedHatId.isNotBlank()
        // Tall families dip and hatted pets only sway, so ear, horn and hat tips never clip.
        val bobAmount = when {
            tallSilhouette -> 0.10f
            hatHeadroom -> 0.05f
            else -> 0.20f
        }
        val bob = abs(sin(phase)) * radius * bobAmount
        val animOffsetY = if (isRollingMode) 0f else when (pet.animationEnum) {
            AnimationStyle.BOUNCY -> if (tallSilhouette) bob else -bob
            AnimationStyle.FLOATING -> sin(phase) * radius * 0.14f
            AnimationStyle.HYPER_SPIN -> sin(phase * 2f) * radius * 0.08f
            AnimationStyle.WOBBLE -> cos(phase) * radius * 0.06f
            AnimationStyle.PULSE_AURA -> sin(phase) * radius * 0.05f
        }
        val squashX = if (isRollingMode) 1f else when (pet.animationEnum) {
            AnimationStyle.BOUNCY -> 1f + cos(phase * 2f) * 0.055f
            AnimationStyle.WOBBLE -> 1f + sin(phase * 2f) * 0.08f
            else -> 1f
        }
        val squashY = if (isRollingMode) 1f else 2f - squashX
        val tiltAngle = if (isRollingMode) rollAngleDegrees else when (pet.animationEnum) {
            AnimationStyle.HYPER_SPIN -> sin(phase * 2f) * 9f
            AnimationStyle.WOBBLE -> cos(phase) * 6f
            else -> 0f
        }

        // Soft ambient drop shadow when standing in Sanctuary/Studio
        if (!isRollingMode) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.40f), Color.Transparent),
                    center = Offset(center.x, center.y + radius * 1.15f),
                    radius = radius * 1.1f
                ),
                topLeft = Offset(center.x - radius * 0.95f, center.y + radius * 0.96f),
                size = Size(radius * 1.9f, radius * 0.42f)
            )
        }

        val puffleCenter = Offset(center.x, center.y + animOffsetY)

        // Rare Mutation Aura behind fur
        pet.rareMutationEnum?.let { rare ->
            val auraColor = Color(GeneticsEngine.parseHexSafe(rare.auraHex))
            val pulseR = radius * (1.42f + shimmer * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor.copy(alpha = 0.48f), Color.Transparent),
                    center = puffleCenter,
                    radius = pulseR
                ),
                radius = pulseR,
                center = puffleCenter
            )
            if (rare == RareMutation.SOLAR_ECLIPSE || rare == RareMutation.AURORA_SERAPH) {
                drawCircle(
                    color = auraColor.copy(alpha = 0.65f),
                    radius = radius * 1.28f,
                    center = puffleCenter,
                    style = Stroke(width = radius * 0.06f)
                )
            }
        }

        scale(scaleX = externalSquashX, scaleY = externalSquashY, pivot = puffleCenter) {
            rotate(degrees = tiltAngle, pivot = puffleCenter) {
                scale(scaleX = squashX, scaleY = squashY, pivot = puffleCenter) {
                // Back physical mutations (crystal wings, flame tail, cloud ears, spikes)
                drawBackMutations(
                    mutations = pet.mutationEnums,
                    center = puffleCenter,
                    radius = radius,
                    primary = primaryColor,
                    secondary = secondaryColor,
                    shimmer = shimmer
                )

                drawCreatureBack(
                    style = assetModel.creatureStyle,
                    center = puffleCenter,
                    radius = radius,
                    primary = primaryColor,
                    secondary = secondaryColor,
                    phase = phase
                )

                // Equipped Cape behind fur
                if (pet.equippedOutfitId == "outfit_cape") {
                    val capePath = Path().apply {
                        moveTo(puffleCenter.x - radius * 0.65f, puffleCenter.y)
                        lineTo(puffleCenter.x - radius * 1.22f, puffleCenter.y + radius * 1.08f)
                        lineTo(puffleCenter.x + radius * 1.22f, puffleCenter.y + radius * 1.08f)
                        lineTo(puffleCenter.x + radius * 0.65f, puffleCenter.y)
                        close()
                    }
                    drawPath(capePath, color = Color(0xFFDC2626))
                }

                // 1. Lush Painted Multi-Layer Outer Fur Plumes (Iconic App Icon + Club Penguin Puffball!)
                // Creature families keep the smooth round body so their ears/horns/frills stay legible.
                if (assetModel.creatureStyle == PuffleCreatureStyle.NONE) {
                    drawRadiatingFurMane(
                        center = puffleCenter,
                        radius = radius,
                        primary = primaryColor,
                        secondary = secondaryColor,
                        shimmer = shimmer
                    )
                }

                // 2. Classic Club Penguin Plump Puffball Core with Luminous Finish
                val corePath = buildSoftPlumpCorePath(puffleCenter, radius)
                clipPath(corePath) {
                    drawBodyWithFinish(
                        finish = pet.finishEnum,
                        center = puffleCenter,
                        radius = radius * 1.15f,
                        primary = primaryColor,
                        secondary = secondaryColor,
                        shimmer = shimmer,
                        phase = phase
                    )
                    drawCoatPattern(
                        style = assetModel.creatureStyle,
                        center = puffleCenter,
                        radius = radius,
                        primary = primaryColor,
                        secondary = secondaryColor
                    )
                    // Deep plush bottom fur shading + warm painterly rim bounce
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, lerp(primaryColor, Color(0xFF1E103B), 0.58f).copy(alpha = 0.65f))
                        ),
                        topLeft = Offset(puffleCenter.x - radius * 1.1f, puffleCenter.y + radius * 0.15f),
                        size = Size(radius * 2.2f, radius * 1.05f)
                    )
                    // Soft glowing center face fur patch
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                lerp(primaryColor, Color.White, 0.36f).copy(alpha = 0.72f),
                                Color.Transparent
                            ),
                            center = Offset(puffleCenter.x, puffleCenter.y + radius * 0.05f),
                            radius = radius * 0.78f
                        ),
                        radius = radius * 0.78f,
                        center = Offset(puffleCenter.x, puffleCenter.y + radius * 0.05f)
                    )
                }

                // 3. Sweeping Layered Club Penguin Top Fur Crest + Brow Plumes (Classic Round Silhouette, Zero Side Triangles)
                // Creature families get a smooth crown instead so their ears, horns and frills read clearly.
                if (assetModel.creatureStyle == PuffleCreatureStyle.NONE) {
                    drawIconStyleSweepingCrest(
                        center = puffleCenter,
                        radius = radius,
                        primary = primaryColor,
                        secondary = secondaryColor,
                        tuftStyle = assetModel.tuftStyle,
                        crestCount = assetModel.crestCount,
                        shimmer = shimmer,
                        phase = phase,
                        isRollingMode = isRollingMode
                    )
                }

                // Front Outfit Overlay (Hoodie, Scarf, Cyber Vest, Slurp Suit)
                drawEquippedOutfit(pet.equippedOutfitId, puffleCenter, radius)

                // Tall-eared/antlered families wear hats under their silhouette so horns still show.
                val tallHeaded = assetModel.creatureStyle in TALL_HEADED_STYLES
                if (tallHeaded) {
                    drawEquippedHat(
                        pet.equippedHatId,
                        puffleCenter,
                        radius,
                        phase
                    )
                }

                drawCreatureFeatures(
                    style = assetModel.creatureStyle,
                    center = puffleCenter,
                    radius = radius,
                    primary = primaryColor,
                    secondary = secondaryColor,
                    phase = phase,
                    hasHat = pet.equippedHatId.isNotBlank()
                )

                // 4. Iconic Club Penguin Big Glossy Cosmic-Gem Eyes, Cute Eyebrows & `:3` Smile
                drawIconClubPenguinFace(
                    eyeStyle = assetModel.eyeStyle,
                    center = puffleCenter,
                    radius = radius,
                    primary = primaryColor,
                    secondary = secondaryColor,
                    cheekHighlight = cheekHighlightColor,
                    shimmer = shimmer,
                    isHappy = pet.happiness >= 45L || isRollingMode
                )

                drawCreatureAccents(
                    style = assetModel.creatureStyle,
                    center = puffleCenter,
                    radius = radius,
                    phase = phase
                )

                // 5. Golden Forehead Puff Star Crest (signature App Icon touch when no hat covers it)
                if (pet.equippedHatId.isBlank()) {
                    drawCrestStarGem(
                        center = Offset(puffleCenter.x, puffleCenter.y - radius * 0.78f),
                        starRadius = radius * 0.24f,
                        glowAlpha = 0.35f + shimmer * 0.2f
                    )
                }

                // Front Physical Mutations (Horns, Halo, Crown, Antenna, Spikes)
                drawFrontMutations(
                    mutations = pet.mutationEnums,
                    center = puffleCenter,
                    radius = radius,
                    primary = primaryColor,
                    secondary = secondaryColor,
                    phase = phase,
                    hasHat = pet.equippedHatId.isNotBlank()
                )

                // Equipped Hat & Accessory
                drawEquippedAccessory(pet.equippedAccessoryId, puffleCenter, radius, phase)
                if (!tallHeaded) {
                    drawEquippedHat(
                        pet.equippedHatId,
                        puffleCenter,
                        radius,
                        phase
                    )
                }
                }
            }
        }
    }
}

private fun buildSoftPlumpCorePath(center: Offset, radius: Float): Path {
    val cx = center.x
    val cy = center.y
    return Path().apply {
        moveTo(cx, cy - radius * 0.96f)
        cubicTo(
            cx + radius * 0.86f, cy - radius * 0.96f,
            cx + radius * 1.04f, cy - radius * 0.22f,
            cx + radius * 0.98f, cy + radius * 0.36f
        )
        cubicTo(
            cx + radius * 0.92f, cy + radius * 0.92f,
            cx + radius * 0.42f, cy + radius * 1.00f,
            cx, cy + radius * 0.98f
        )
        cubicTo(
            cx - radius * 0.42f, cy + radius * 1.00f,
            cx - radius * 0.92f, cy + radius * 0.92f,
            cx - radius * 0.98f, cy + radius * 0.36f
        )
        cubicTo(
            cx - radius * 1.04f, cy - radius * 0.22f,
            cx - radius * 0.86f, cy - radius * 0.96f,
            cx, cy - radius * 0.96f
        )
        close()
    }
}

private fun DrawScope.drawRadiatingFurMane(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    shimmer: Float
) {
    val deepShadow = lerp(primary, Color(0xFF1A0F3B), 0.62f)
    val warmCoral = lerp(secondary, Color(0xFFFB7185), 0.35f)
    val brightTip = lerp(primary, Color.White, 0.52f)

    // Back dark fur depth halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(deepShadow.copy(alpha = 0.72f), Color.Transparent),
            center = center,
            radius = radius * 1.32f
        ),
        radius = radius * 1.32f,
        center = center
    )

    // Layer 1: Outer lush soft-curved fur tufts around the Puffball (soft rounded tips on sides, no spiky side triangles!)
    val outerCount = 24
    for (i in 0 until outerCount) {
        val deg = (i * 360f / outerCount)
        val rad = deg * (PI.toFloat() / 180f)
        val isTopArea = sin(rad) < -0.35f
        val lengthFactor = if (isTopArea) 1.24f else 1.14f
        val tipAccent = when (i % 3) {
            0 -> lerp(brightTip, secondary, 0.4f)
            1 -> warmCoral
            else -> lerp(primary, secondary, 0.65f)
        }
        if (isTopArea) {
            drawFeatherPlume(
                center = center,
                angleDeg = deg + 90f,
                baseDist = radius * 0.56f,
                tipDist = radius * (lengthFactor + (i % 2) * 0.06f),
                halfWidth = radius * 0.22f,
                curveSkew = if (cos(rad) >= 0f) 0.14f else -0.14f,
                baseColor = deepShadow,
                tipColor = tipAccent
            )
        } else {
            val puffCenter = Offset(
                center.x + cos(rad) * radius * 0.88f,
                center.y + sin(rad) * radius * 0.86f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tipAccent, deepShadow),
                    center = puffCenter,
                    radius = radius * 0.34f
                ),
                radius = radius * 0.30f,
                center = puffCenter
            )
        }
    }

    // Layer 2: Mid-tier glowing soft fur tufts overlapping the base for plush 3D depth
    val midCount = 16
    for (i in 0 until midCount) {
        val deg = (i * 360f / midCount) + 11f
        val rad = deg * (PI.toFloat() / 180f)
        val tipCol = if (i % 2 == 0) lerp(primary, Color.White, 0.42f + shimmer * 0.1f) else lerp(secondary, warmCoral, 0.3f)
        val puffCenter = Offset(
            center.x + cos(rad) * radius * 0.78f,
            center.y + sin(rad) * radius * 0.76f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tipCol, lerp(primary, deepShadow, 0.35f)),
                center = puffCenter,
                radius = radius * 0.32f
            ),
            radius = radius * 0.28f,
            center = puffCenter
        )
    }
}

private fun DrawScope.drawIconStyleSweepingCrest(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    tuftStyle: PuffleTuftStyle,
    crestCount: Int,
    shimmer: Float,
    phase: Float,
    isRollingMode: Boolean
) {
    val sway = if (isRollingMode) 0f else sin(phase * 1.5f) * 3.5f
    val deepTone = lerp(primary, Color(0xFF1E103B), 0.52f)
    val brightCrest = lerp(primary, Color.White, 0.58f)
    val violetHint = lerp(secondary, Color(0xFFC084FC), 0.45f)

    // Sweeping Club Penguin top hair locks driven by species asset model (only top crown, zero side triangles)
    val baseCrests = listOf(
        Triple(-26f, 1.30f, lerp(secondary, brightCrest, 0.5f)),
        Triple(-8f, 1.44f, brightCrest),
        Triple(12f, 1.38f, lerp(primary, secondary, 0.55f)),
        Triple(28f, 1.24f, violetHint),
        Triple(-16f, 1.34f, lerp(brightCrest, secondary, 0.35f)),
        Triple(4f, 1.48f, brightCrest)
    ).take(crestCount.coerceIn(3, 6))

    val skewAmount = when (tuftStyle) {
        PuffleTuftStyle.CURLY_CLOUD -> 0.28f
        PuffleTuftStyle.FLAME_SWIRL -> 0.14f
        PuffleTuftStyle.SWIRL_CREST -> 0.30f
        else -> 0.22f
    }

    baseCrests.forEachIndexed { idx, (angle, lenMult, tipCol) ->
        if (tuftStyle == PuffleTuftStyle.CURLY_CLOUD && idx % 2 == 1) {
            val rad = (angle - 90f) * (PI.toFloat() / 180f)
            drawCircle(
                brush = Brush.radialGradient(listOf(tipCol, primary)),
                radius = radius * 0.24f,
                center = Offset(
                    center.x + cos(rad) * radius * 0.96f,
                    center.y + sin(rad) * radius * 1.02f
                )
            )
        } else {
            drawFeatherPlume(
                center = Offset(center.x, center.y - radius * 0.10f),
                angleDeg = angle + sway * (0.6f + idx * 0.15f),
                baseDist = radius * 0.52f,
                tipDist = radius * lenMult,
                halfWidth = radius * 0.24f,
                curveSkew = skewAmount,
                baseColor = deepTone,
                tipColor = tipCol
            )
        }
    }

    // Lush inner forehead eyebrow fur plumes framing the soft round face (sides stay smoothly rounded!)
    val faceFrameAngles = listOf(-38f, -20f, 20f, 38f)
    faceFrameAngles.forEachIndexed { idx, deg ->
        val tipCol = lerp(primary, Color.White, 0.46f + (idx % 2) * 0.12f)
        drawFeatherPlume(
            center = center,
            angleDeg = deg,
            baseDist = radius * 0.52f,
            tipDist = radius * (0.94f + (idx % 2) * 0.08f),
            halfWidth = radius * 0.16f,
            curveSkew = if (deg < 0f) -0.16f else 0.16f,
            baseColor = primary.copy(alpha = 0.72f),
            tipColor = tipCol.copy(alpha = 0.92f)
        )
    }

    // Little glowing specular sparkles tucked on fur tips like the app icon
    val gleamSpots = listOf(
        Offset(-0.48f, -0.64f),
        Offset(0.50f, -0.58f),
        Offset(-0.62f, -0.20f),
        Offset(0.64f, -0.16f)
    )
    gleamSpots.forEachIndexed { idx, rel ->
        val a = 0.35f + 0.45f * abs(sin(shimmer * PI.toFloat() + idx))
        drawCircle(
            color = Color.White.copy(alpha = a),
            radius = radius * 0.032f,
            center = Offset(center.x + rel.x * radius, center.y + rel.y * radius)
        )
    }
}

private fun DrawScope.drawFeatherPlume(
    center: Offset,
    angleDeg: Float,
    baseDist: Float,
    tipDist: Float,
    halfWidth: Float,
    curveSkew: Float,
    baseColor: Color,
    tipColor: Color
) {
    rotate(degrees = angleDeg, pivot = center) {
        val baseY = center.y - baseDist
        val tipY = center.y - tipDist
        val midY = (baseY + tipY) * 0.5f
        val tipX = center.x + (tipDist - baseDist) * curveSkew

        val plume = Path().apply {
            moveTo(center.x - halfWidth, baseY)
            quadraticTo(center.x - halfWidth * 0.72f, midY, tipX, tipY)
            quadraticTo(center.x + halfWidth * 0.85f, midY, center.x + halfWidth, baseY)
            close()
        }
        drawPath(
            path = plume,
            brush = Brush.verticalGradient(
                colors = listOf(tipColor, lerp(baseColor, tipColor, 0.45f), baseColor),
                startY = tipY,
                endY = baseY
            )
        )
        // Fine sunlit fur rim strand on one edge
        drawLine(
            color = Color.White.copy(alpha = 0.30f),
            start = Offset(center.x - halfWidth * 0.35f, midY),
            end = Offset(tipX, tipY),
            strokeWidth = (halfWidth * 0.14f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCrestStarGem(
    center: Offset,
    starRadius: Float,
    glowAlpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFDE047).copy(alpha = glowAlpha), Color.Transparent),
            center = center,
            radius = starRadius * 1.9f
        ),
        radius = starRadius * 1.9f,
        center = center
    )
    val starPath = Path().apply {
        val points = 5
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) starRadius else starRadius * 0.48f
            val a = (-PI / 2.0 + i * PI / points).toFloat()
            val px = center.x + cos(a) * r
            val py = center.y + sin(a) * r
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(
        path = starPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFF59E0B)),
            startY = center.y - starRadius,
            endY = center.y + starRadius
        )
    )
    drawPath(
        path = starPath,
        color = Color(0xFFB45309),
        style = Stroke(width = (starRadius * 0.16f).coerceAtLeast(1.5f), join = StrokeJoin.Round)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.72f),
        radius = starRadius * 0.16f,
        center = Offset(center.x - starRadius * 0.22f, center.y - starRadius * 0.28f)
    )
}

private fun DrawScope.drawIconClubPenguinFace(
    eyeStyle: EyeStyle,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    cheekHighlight: Color,
    shimmer: Float,
    isHappy: Boolean
) {
    val ink = Color(0xFF1F1638)
    val eyeY = center.y - radius * 0.04f
    // Closely spaced large round-oval Club Penguin eyes!
    val eyeOffsetX = radius * 0.30f
    val eyeR = radius * 0.235f
    val browColor = lerp(primary, Color(0xFF2E1065), 0.45f)

    // Soft cute pill-shaped eyebrows above the eyes (just like ic_puffle_icon.jpg!)
    listOf(-1f, 1f).forEach { sign ->
        rotate(degrees = sign * 14f, pivot = Offset(center.x + sign * eyeOffsetX, eyeY - eyeR * 1.42f)) {
            drawOval(
                color = browColor,
                topLeft = Offset(center.x + sign * eyeOffsetX - radius * 0.08f, eyeY - eyeR * 1.50f),
                size = Size(radius * 0.16f, radius * 0.075f)
            )
        }
    }

    when (eyeStyle) {
        EyeStyle.CYBER_VISOR -> {
            drawRoundRect(
                color = Color(0xFF09090B),
                topLeft = Offset(center.x - radius * 0.62f, eyeY - eyeR * 0.72f),
                size = Size(radius * 1.24f, eyeR * 1.44f),
                cornerRadius = CornerRadius(eyeR * 0.72f, eyeR * 0.72f)
            )
            drawRoundRect(
                color = Color(0xFF38BDF8),
                topLeft = Offset(center.x - radius * 0.62f, eyeY - eyeR * 0.72f),
                size = Size(radius * 1.24f, eyeR * 1.44f),
                cornerRadius = CornerRadius(eyeR * 0.72f, eyeR * 0.72f),
                style = Stroke(width = radius * 0.04f)
            )
            drawLine(
                color = Color(0xFF22D3EE),
                start = Offset(center.x - radius * 0.45f, eyeY),
                end = Offset(center.x + radius * 0.45f, eyeY),
                strokeWidth = radius * 0.10f,
                cap = StrokeCap.Round
            )
        }
        EyeStyle.SLEEPY -> {
            listOf(-eyeOffsetX, eyeOffsetX).forEach { dx ->
                val cx = center.x + dx
                drawCircle(Color.White, eyeR, Offset(cx, eyeY))
                drawCircle(ink.copy(alpha = 0.7f), eyeR, Offset(cx, eyeY), style = Stroke(width = radius * 0.04f))
                drawArc(
                    color = ink,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - eyeR * 0.68f, eyeY - eyeR * 0.18f),
                    size = Size(eyeR * 1.36f, eyeR * 0.85f),
                    style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round)
                )
            }
        }
        EyeStyle.DIZZY -> {
            listOf(-1f, 1f).forEach { sign ->
                val cx = center.x + sign * eyeOffsetX
                drawCircle(Color.White, eyeR, Offset(cx, eyeY))
                drawCircle(ink.copy(alpha = 0.7f), eyeR, Offset(cx, eyeY), style = Stroke(width = radius * 0.04f))
                drawCircle(Color(0xFF6366F1), eyeR * 0.68f, Offset(cx, eyeY), style = Stroke(width = 3.5f))
                drawCircle(ink, eyeR * 0.34f, Offset(cx + shimmer * 3f * sign, eyeY))
            }
        }
        EyeStyle.FIERY, EyeStyle.ANIME_SPARKLE, EyeStyle.STARRY -> {
            val isFiery = eyeStyle == EyeStyle.FIERY
            val irisMid = if (isFiery) Color(0xFFEF4444) else Color(0xFF38BDF8)
            val irisWarm = if (isFiery) Color(0xFFFDE047) else lerp(secondary, Color(0xFFFBBF24), 0.35f)
            listOf(-1f, 1f).forEach { sign ->
                val cx = center.x + sign * eyeOffsetX
                val eyeCenter = Offset(cx, eyeY)

                // Soft outer fur eye-socket shadow & glossy white sclera rim
                drawCircle(Color(0xFF1E103B).copy(alpha = 0.25f), eyeR * 1.07f, Offset(cx, eyeY + radius * 0.02f))
                drawCircle(Color.White, eyeR, eyeCenter)
                drawCircle(ink.copy(alpha = 0.82f), eyeR, eyeCenter, style = Stroke(width = radius * 0.042f))

                // Deep Galaxy/Gem Iris gradient (exact app icon look!)
                val irisR = eyeR * 0.80f
                val irisCenter = Offset(cx - sign * radius * 0.025f, eyeY + radius * 0.01f)
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF140C2E), irisMid, irisWarm),
                        startY = irisCenter.y - irisR,
                        endY = irisCenter.y + irisR
                    ),
                    radius = irisR,
                    center = irisCenter
                )
                // Dark pupil center
                drawCircle(
                    color = Color(0xFF0E0822),
                    radius = irisR * 0.54f,
                    center = irisCenter
                )
                // Tiny cosmic star specks inside lower iris (app icon signature!)
                drawCircle(Color.White.copy(alpha = 0.9f), irisR * 0.07f, Offset(irisCenter.x - irisR * 0.36f, irisCenter.y + irisR * 0.42f))
                drawCircle(Color(0xFFFDE047).copy(alpha = 0.9f), irisR * 0.06f, Offset(irisCenter.x + irisR * 0.32f, irisCenter.y + irisR * 0.46f))
                drawCircle(Color.White.copy(alpha = 0.85f), irisR * 0.055f, Offset(irisCenter.x + irisR * 0.46f, irisCenter.y - irisR * 0.08f))

                // Big juicy glossy catchlights!
                drawCircle(
                    color = Color.White,
                    radius = irisR * 0.31f,
                    center = Offset(irisCenter.x - irisR * 0.28f, irisCenter.y - irisR * 0.32f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f),
                    radius = irisR * 0.14f,
                    center = Offset(irisCenter.x + irisR * 0.32f, irisCenter.y + irisR * 0.26f)
                )
            }
        }
    }

    // Glowing airbrushed cheeks driven by PuffleAssetModel cheekHighlight
    listOf(-0.56f, 0.56f).forEach { relX ->
        val cheekCenter = Offset(center.x + relX * radius, center.y + radius * 0.22f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(cheekHighlight.copy(alpha = 0.56f), Color.Transparent),
                center = cheekCenter,
                radius = radius * 0.24f
            ),
            radius = radius * 0.24f,
            center = cheekCenter
        )
    }

    // Cute tiny glossy nose + Classic Club Penguin `:3` / happy grin!
    val noseY = center.y + radius * 0.16f
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFF6B21A8), Color(0xFF2E1065))),
        topLeft = Offset(center.x - radius * 0.07f, noseY - radius * 0.045f),
        size = Size(radius * 0.14f, radius * 0.09f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = radius * 0.022f,
        center = Offset(center.x - radius * 0.02f, noseY - radius * 0.015f)
    )

    val mouthY = center.y + radius * 0.24f
    val smileStroke = Stroke(width = radius * 0.052f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Sweet `:3` twin curves (signature app icon + cute Puffle charm)
    drawArc(
        color = ink,
        startAngle = 10f,
        sweepAngle = 155f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.19f, mouthY - radius * 0.04f),
        size = Size(radius * 0.19f, radius * 0.14f),
        style = smileStroke
    )
    drawArc(
        color = ink,
        startAngle = 15f,
        sweepAngle = 155f,
        useCenter = false,
        topLeft = Offset(center.x, mouthY - radius * 0.04f),
        size = Size(radius * 0.19f, radius * 0.14f),
        style = smileStroke
    )
    if (isHappy) {
        drawArc(
            color = Color(0xFFFB7185),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = true,
            topLeft = Offset(center.x - radius * 0.09f, mouthY + radius * 0.05f),
            size = Size(radius * 0.18f, radius * 0.14f)
        )
    }
}

@Composable
fun EggAvatarCanvas(
    egg: EggRecord,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "egg_anim")
    val wobble by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (egg.hatchReadyFlag) 280 else 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble"
    )
    val glow by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val primary = Color(GeneticsEngine.parseHexSafe(egg.primaryColorHex))
    val secondary = Color(GeneticsEngine.parseHexSafe(egg.secondaryColorHex))

    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.34f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = glow), Color.Transparent),
                center = c,
                radius = r * 1.6f
            ),
            radius = r * 1.6f,
            center = c
        )

        rotate(degrees = wobble, pivot = Offset(c.x, c.y + r * 0.8f)) {
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(secondary, primary, lerp(primary, Color(0xFF1E103B), 0.35f)),
                    start = Offset(c.x - r, c.y - r),
                    end = Offset(c.x + r, c.y + r)
                ),
                topLeft = Offset(c.x - r * 0.78f, c.y - r),
                size = Size(r * 1.56f, r * 1.95f)
            )
            // Specular highlight
            drawOval(
                color = Color.White.copy(alpha = 0.50f),
                topLeft = Offset(c.x - r * 0.48f, c.y - r * 0.72f),
                size = Size(r * 0.34f, r * 0.62f)
            )
            // Genetic Spot Markings
            drawCircle(color = secondary.copy(alpha = 0.75f), radius = r * 0.18f, center = Offset(c.x + r * 0.26f, c.y - r * 0.15f))
            drawCircle(color = secondary.copy(alpha = 0.65f), radius = r * 0.14f, center = Offset(c.x - r * 0.25f, c.y + r * 0.35f))

            if (egg.hatchReadyFlag) {
                val crack = Path().apply {
                    moveTo(c.x - r * 0.4f, c.y)
                    lineTo(c.x - r * 0.12f, c.y - r * 0.15f)
                    lineTo(c.x + r * 0.1f, c.y + r * 0.08f)
                    lineTo(c.x + r * 0.38f, c.y - r * 0.12f)
                }
                drawPath(crack, color = Color.White, style = Stroke(width = r * 0.08f))
            }
        }
    }
}

private fun DrawScope.drawBodyWithFinish(
    finish: FinishStyle,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    shimmer: Float,
    phase: Float
) {
    when (finish) {
        FinishStyle.MATTE -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lerp(primary, Color.White, 0.25f), primary),
                    center = Offset(center.x - radius * 0.2f, center.y - radius * 0.25f),
                    radius = radius * 1.2f
                ),
                radius = radius,
                center = center
            )
        }
        FinishStyle.GLOSSY -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.72f), primary, lerp(primary, Color(0xFF1E103B), 0.22f)),
                    center = Offset(center.x - radius * 0.3f, center.y - radius * 0.35f),
                    radius = radius * 1.3f
                ),
                radius = radius,
                center = center
            )
            drawOval(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(center.x - radius * 0.55f, center.y - radius * 0.72f),
                size = Size(radius * 0.55f, radius * 0.24f)
            )
        }
        FinishStyle.METALLIC -> {
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.75f),
                        Color.White,
                        primary,
                        Color(0xFF1E293B).copy(alpha = 0.6f),
                        secondary
                    ),
                    start = Offset(center.x - radius, center.y - radius),
                    end = Offset(center.x + radius, center.y + radius)
                ),
                radius = radius,
                center = center
            )
        }
        FinishStyle.IRIDESCENT -> {
            val shift = shimmer * radius * 0.7f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(primary, Color(0xFF67E8F9), Color(0xFFF472B6), secondary, primary),
                    start = Offset(center.x - radius + shift, center.y - radius),
                    end = Offset(center.x + radius, center.y + radius - shift)
                ),
                radius = radius,
                center = center
            )
        }
        FinishStyle.HOLOGRAPHIC -> {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(primary, Color(0xFF22D3EE), Color(0xFFFDE047), Color(0xFFEC4899), primary),
                    center = center
                ),
                radius = radius,
                center = center
            )
            for (i in -3..3) {
                val y = center.y + i * radius * 0.22f
                drawLine(
                    color = Color.White.copy(alpha = 0.24f),
                    start = Offset(center.x - radius * 0.75f, y),
                    end = Offset(center.x + radius * 0.75f, y),
                    strokeWidth = 2.5f
                )
            }
        }
        FinishStyle.CRYSTAL -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.75f), primary, secondary),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            val facet = Path().apply {
                moveTo(center.x, center.y - radius * 0.9f)
                lineTo(center.x + radius * 0.7f, center.y - radius * 0.2f)
                lineTo(center.x + radius * 0.35f, center.y + radius * 0.75f)
                lineTo(center.x - radius * 0.45f, center.y + radius * 0.65f)
                lineTo(center.x - radius * 0.75f, center.y - radius * 0.15f)
                close()
            }
            drawPath(facet, color = Color.White.copy(alpha = 0.36f), style = Stroke(width = 3f))
        }
        FinishStyle.COSMIC -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF312E81), primary, Color(0xFF0F172A)),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            val stars = listOf(
                Offset(-0.42f, -0.35f),
                Offset(0.38f, -0.45f),
                Offset(-0.25f, 0.42f),
                Offset(0.45f, 0.25f),
                Offset(0.05f, -0.58f)
            )
            stars.forEachIndexed { idx, rel ->
                val a = 0.4f + 0.6f * abs(sin(phase + idx))
                drawCircle(
                    color = Color(0xFFFDE047).copy(alpha = a),
                    radius = radius * 0.05f,
                    center = Offset(center.x + rel.x * radius, center.y + rel.y * radius)
                )
            }
        }
        FinishStyle.SLIME_GLOW -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondary.copy(alpha = 0.85f), primary.copy(alpha = 0.92f)),
                    center = Offset(center.x, center.y - radius * 0.2f),
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            val bY1 = center.y + radius * (0.35f - shimmer * 0.55f)
            val bY2 = center.y + radius * (0.5f - (1f - shimmer) * 0.65f)
            drawCircle(Color.White.copy(alpha = 0.48f), radius * 0.10f, Offset(center.x - radius * 0.38f, bY1))
            drawCircle(Color.White.copy(alpha = 0.42f), radius * 0.07f, Offset(center.x + radius * 0.42f, bY2))
        }
    }
}

private fun DrawScope.drawBackMutations(
    mutations: List<PhysicalMutation>,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    shimmer: Float
) {
    if (PhysicalMutation.CRYSTAL_WINGS in mutations) {
        // Soft rounded prism-wing glow orbs instead of sharp side triangles
        val floatY = shimmer * radius * 0.12f
        listOf(-1f, 1f).forEach { dir ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.72f), secondary.copy(alpha = 0.45f), Color.Transparent)
                ),
                radius = radius * 0.36f,
                center = Offset(center.x + dir * radius * 1.05f, center.y - radius * 0.25f - floatY)
            )
        }
    }
    if (PhysicalMutation.CLOUD_EARS in mutations) {
        listOf(-1f, 1f).forEach { dir ->
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.95f), secondary)),
                radius = radius * 0.28f,
                center = Offset(center.x + dir * radius * 0.78f, center.y - radius * 0.78f)
            )
        }
    }
    if (PhysicalMutation.FLAME_TAIL in mutations) {
        // Warm glowing ember wisps behind top-back instead of a triangle on the side
        val drift = shimmer * radius * 0.12f
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B).copy(alpha = 0.65f), Color.Transparent)),
            radius = radius * 0.26f,
            center = Offset(center.x + radius * 0.55f, center.y - radius * 0.92f - drift)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFB7185), Color.Transparent)),
            radius = radius * 0.18f,
            center = Offset(center.x - radius * 0.52f, center.y - radius * 0.90f - (radius * 0.12f - drift))
        )
    }
    if (PhysicalMutation.FROST_SPIKES in mutations) {
        listOf(-0.45f, 0f, 0.45f).forEach { angle ->
            val spike = Path().apply {
                moveTo(center.x + angle * radius - radius * 0.14f, center.y - radius * 0.92f)
                lineTo(center.x + angle * radius, center.y - radius * 1.44f)
                lineTo(center.x + angle * radius + radius * 0.14f, center.y - radius * 0.92f)
                close()
            }
            drawPath(spike, color = primary.copy(alpha = 0.9f))
        }
    }
}

private fun DrawScope.drawFrontMutations(
    mutations: List<PhysicalMutation>,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    phase: Float,
    hasHat: Boolean = false
) {
    if (PhysicalMutation.STAR_HORNS in mutations) {
        listOf(-1f, 1f).forEach { dir ->
            val horn = Path().apply {
                moveTo(center.x + dir * radius * 0.38f, center.y - radius * 0.92f)
                lineTo(center.x + dir * radius * 0.66f, center.y - radius * 1.40f)
                lineTo(center.x + dir * radius * 0.58f, center.y - radius * 0.82f)
                close()
            }
            drawPath(horn, color = Color(0xFFFACC15))
        }
    }
    if (PhysicalMutation.PIXEL_HALO in mutations && !hasHat) {
        drawOval(
            color = Color(0xFF22D3EE),
            topLeft = Offset(center.x - radius * 0.55f, center.y - radius * 1.50f + sin(phase) * 4f),
            size = Size(radius * 1.1f, radius * 0.25f),
            style = Stroke(width = radius * 0.085f)
        )
    }
    if (PhysicalMutation.MECHA_ANTENNA in mutations) {
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(center.x, center.y - radius * 0.96f),
            end = Offset(center.x, center.y - radius * 1.52f),
            strokeWidth = 5f
        )
        drawCircle(Color(0xFF22C55E), radius * 0.12f, Offset(center.x, center.y - radius * 1.55f))
    }
    if (PhysicalMutation.NEBULA_CROWN in mutations) {
        for (i in 0..2) {
            val a = phase + i * (2f * PI.toFloat() / 3f)
            val gx = center.x + cos(a) * radius * 0.65f
            val gy = center.y - radius * 1.32f + sin(a) * radius * 0.14f
            drawCircle(secondary, radius * 0.10f, Offset(gx, gy))
        }
    }
}

private fun DrawScope.drawEquippedOutfit(outfitId: String, center: Offset, radius: Float) {
    val item = GameCatalog.getWardrobeItem(outfitId) ?: return
    val pColor = Color(GeneticsEngine.parseHexSafe(item.primaryHex))
    val aColor = Color(GeneticsEngine.parseHexSafe(item.accentHex))
    when (outfitId) {
        "outfit_ninja" -> {
            drawRoundRect(
                color = aColor,
                topLeft = Offset(center.x - radius * 0.88f, center.y + radius * 0.44f),
                size = Size(radius * 1.76f, radius * 0.34f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
        "outfit_hoodie", "outfit_cyber", "outfit_slurp" -> {
            drawArc(
                color = pColor.copy(alpha = 0.88f),
                startAngle = 12f,
                sweepAngle = 156f,
                useCenter = true,
                topLeft = Offset(center.x - radius * 0.98f, center.y + radius * 0.02f),
                size = Size(radius * 1.96f, radius * 1.10f)
            )
            drawLine(
                color = aColor,
                start = Offset(center.x, center.y + radius * 0.56f),
                end = Offset(center.x, center.y + radius * 0.98f),
                strokeWidth = 4f
            )
        }
    }
}

private fun DrawScope.drawEquippedAccessory(accId: String, center: Offset, radius: Float, phase: Float) {
    val item = GameCatalog.getWardrobeItem(accId) ?: return
    val pColor = Color(GeneticsEngine.parseHexSafe(item.primaryHex))
    val aColor = Color(GeneticsEngine.parseHexSafe(item.accentHex))
    when (accId) {
        "acc_shades" -> {
            val y = center.y - radius * 0.18f
            drawRect(pColor, Offset(center.x - radius * 0.62f, y), Size(radius * 0.52f, radius * 0.28f))
            drawRect(pColor, Offset(center.x + radius * 0.10f, y), Size(radius * 0.52f, radius * 0.28f))
            drawLine(aColor, Offset(center.x - radius * 0.10f, y + radius * 0.1f), Offset(center.x + radius * 0.10f, y + radius * 0.1f), 4f)
        }
        "acc_bowtie" -> {
            val y = center.y + radius * 0.58f
            val bow = Path().apply {
                moveTo(center.x, y)
                lineTo(center.x - radius * 0.34f, y - radius * 0.18f)
                lineTo(center.x - radius * 0.34f, y + radius * 0.18f)
                close()
                moveTo(center.x, y)
                lineTo(center.x + radius * 0.34f, y - radius * 0.18f)
                lineTo(center.x + radius * 0.34f, y + radius * 0.18f)
                close()
            }
            drawPath(bow, color = pColor)
            drawCircle(aColor, radius * 0.08f, Offset(center.x, y))
        }
        "acc_bell" -> {
            drawCircle(pColor, radius * 0.16f, Offset(center.x, center.y + radius * 0.66f))
            drawCircle(aColor, radius * 0.05f, Offset(center.x - 3f, center.y + radius * 0.62f))
        }
        "acc_orbit" -> {
            for (i in 0..2) {
                val a = phase + i * 2.1f
                drawCircle(
                    color = if (i % 2 == 0) pColor else aColor,
                    radius = radius * 0.09f,
                    center = Offset(center.x + cos(a) * radius * 1.25f, center.y + sin(a) * radius * 0.55f)
                )
            }
        }
    }
}

private fun DrawScope.drawEquippedHat(
    hatId: String,
    center: Offset,
    radius: Float,
    phase: Float
) {
    val item = GameCatalog.getWardrobeItem(hatId) ?: return
    val pColor = Color(GeneticsEngine.parseHexSafe(item.primaryHex))
    val aColor = Color(GeneticsEngine.parseHexSafe(item.accentHex))
    // Every family seats its hat on the same head line; features drawn after it stay visible.
    val topY = center.y - radius * 0.96f
    when (hatId) {
        "hat_beanie" -> {
            drawArc(pColor, 180f, 180f, true, Offset(center.x - radius * 0.58f, topY - radius * 0.35f), Size(radius * 1.16f, radius * 0.72f))
            drawCircle(aColor, radius * 0.15f, Offset(center.x, topY - radius * 0.40f))
        }
        "hat_propeller" -> {
            drawArc(pColor, 180f, 180f, true, Offset(center.x - radius * 0.58f, topY - radius * 0.32f), Size(radius * 1.16f, radius * 0.68f))
            val spinW = radius * (0.25f + 0.55f * abs(cos(phase * 3f)))
            drawLine(aColor, Offset(center.x - spinW, topY - radius * 0.42f), Offset(center.x + spinW, topY - radius * 0.42f), strokeWidth = radius * 0.17f)
        }
        "hat_crown" -> {
            val crown = Path().apply {
                moveTo(center.x - radius * 0.45f, topY + radius * 0.17f)
                lineTo(center.x - radius * 0.52f, topY - radius * 0.45f)
                lineTo(center.x - radius * 0.2f, topY - radius * 0.2f)
                lineTo(center.x, topY - radius * 0.58f)
                lineTo(center.x + radius * 0.2f, topY - radius * 0.2f)
                lineTo(center.x + radius * 0.52f, topY - radius * 0.45f)
                lineTo(center.x + radius * 0.45f, topY + radius * 0.17f)
                close()
            }
            drawPath(crown, color = pColor)
            drawCircle(aColor, radius * 0.08f, Offset(center.x, topY - radius * 0.15f))
        }
        "hat_wizard" -> {
            val brim = Offset(center.x - radius * 0.7f, topY - radius * 0.08f)
            drawOval(pColor, brim, Size(radius * 1.4f, radius * 0.24f))
            val cone = Path().apply {
                moveTo(center.x - radius * 0.45f, topY)
                lineTo(center.x + radius * 0.12f, topY - radius * 0.66f)
                lineTo(center.x + radius * 0.45f, topY)
                close()
            }
            drawPath(cone, color = pColor)
            drawCircle(aColor, radius * 0.10f, Offset(center.x, topY - radius * 0.42f))
        }
        "hat_headphones" -> {
            drawArc(pColor, 185f, 170f, false, Offset(center.x - radius * 1.04f, center.y - radius * 1.06f), Size(radius * 2.08f, radius * 1.7f), style = Stroke(width = radius * 0.14f))
            drawCircle(aColor, radius * 0.22f, Offset(center.x - radius * 0.98f, center.y - radius * 0.06f))
            drawCircle(aColor, radius * 0.22f, Offset(center.x + radius * 0.98f, center.y - radius * 0.06f))
        }
        "hat_halo" -> {
            drawOval(
                color = pColor,
                topLeft = Offset(center.x - radius * 0.62f, topY - radius * 0.52f),
                size = Size(radius * 1.24f, radius * 0.28f),
                style = Stroke(width = radius * 0.10f)
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Creature silhouettes: ears, horns, antlers, frills, plates and markings layered over the
// classic round puffball so cat/dino/ghost families read at a glance.
// ---------------------------------------------------------------------------------------------

/** Families whose ears/horns/antlers should render above an equipped hat. */
private val TALL_HEADED_STYLES = setOf(
    PuffleCreatureStyle.DEER,
    PuffleCreatureStyle.DRAGON,
    PuffleCreatureStyle.TRICERATOPS,
    PuffleCreatureStyle.ALIEN,
    PuffleCreatureStyle.TREX,
    PuffleCreatureStyle.STEGOSAURUS
)

/** Families whose ears, horns or shards already reach the top of the canvas. */
private val TALL_SILHOUETTE_STYLES = TALL_HEADED_STYLES + setOf(
    PuffleCreatureStyle.RABBIT,
    PuffleCreatureStyle.UNICORN,
    PuffleCreatureStyle.CRYSTAL
)

/**
 * Marks that belong to a family's coat rather than a color preset: tabby stripes, masks, spots,
 * dino banding and gem facets. Drawn inside the body clip so they never leak past the silhouette.
 */
private fun DrawScope.drawCoatPattern(
    style: PuffleCreatureStyle,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color
) {
    if (style == PuffleCreatureStyle.NONE) return
    val ink = lerp(secondary, Color(0xFF0F172A), 0.40f)
    val light = lerp(primary, Color.White, 0.55f)
    when (style) {
        PuffleCreatureStyle.CAT -> {
            // Tabby temple stripes, angled away from the eyes.
            listOf(-1f, 1f).forEach { side ->
                listOf(-0.52f, -0.36f, -0.20f).forEach { y ->
                    drawLine(
                        color = ink.copy(alpha = 0.45f),
                        start = Offset(center.x + side * radius * 0.58f, center.y + radius * y),
                        end = Offset(center.x + side * radius * 0.84f, center.y + radius * (y - 0.13f)),
                        strokeWidth = radius * 0.055f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        PuffleCreatureStyle.DOG -> {
            drawCircle(
                color = ink.copy(alpha = 0.32f),
                radius = radius * 0.30f,
                center = Offset(center.x - radius * 0.52f, center.y - radius * 0.10f)
            )
        }
        PuffleCreatureStyle.BORDER_COLLIE -> {
            drawOval(
                color = light.copy(alpha = 0.55f),
                topLeft = Offset(center.x - radius * 0.38f, center.y + radius * 0.34f),
                size = Size(radius * 0.76f, radius * 0.80f)
            )
        }
        PuffleCreatureStyle.RACCOON -> {
            drawOval(
                color = light.copy(alpha = 0.40f),
                topLeft = Offset(center.x - radius * 0.30f, center.y - radius * 0.74f),
                size = Size(radius * 0.60f, radius * 0.36f)
            )
        }
        PuffleCreatureStyle.DEER -> {
            listOf(
                -0.52f to -0.18f, 0.52f to -0.18f,
                -0.40f to 0.22f, 0.40f to 0.22f,
                -0.20f to -0.46f, 0.20f to -0.46f
            ).forEach { (x, y) ->
                drawCircle(
                    color = light.copy(alpha = 0.85f),
                    radius = radius * 0.075f,
                    center = Offset(center.x + radius * x, center.y + radius * y)
                )
            }
        }
        PuffleCreatureStyle.RABBIT -> {
            drawOval(
                color = light.copy(alpha = 0.50f),
                topLeft = Offset(center.x - radius * 0.44f, center.y + radius * 0.40f),
                size = Size(radius * 0.88f, radius * 0.72f)
            )
        }
        PuffleCreatureStyle.UNICORN -> {
            listOf(-0.44f to -0.06f, 0.44f to -0.06f, 0f to -0.52f).forEach { (x, y) ->
                drawCircle(
                    color = Color(0xFFFDE68A).copy(alpha = 0.80f),
                    radius = radius * 0.055f,
                    center = Offset(center.x + radius * x, center.y + radius * y)
                )
            }
        }
        PuffleCreatureStyle.DRAGON -> {
            listOf(-0.30f, 0f, 0.30f).forEach { x ->
                drawLine(
                    color = ink.copy(alpha = 0.45f),
                    start = Offset(center.x + radius * (x - 0.10f), center.y - radius * 0.66f),
                    end = Offset(center.x + radius * (x + 0.10f), center.y - radius * 0.44f),
                    strokeWidth = radius * 0.06f,
                    cap = StrokeCap.Round
                )
            }
        }
        PuffleCreatureStyle.CRYSTAL -> {
            listOf(-0.34f to -0.62f, 0.34f to -0.62f, 0f to 0.30f).forEach { (x, y) ->
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(center.x, center.y - radius * 0.20f),
                    end = Offset(center.x + radius * x, center.y + radius * y),
                    strokeWidth = radius * 0.035f
                )
            }
        }
        PuffleCreatureStyle.ALIEN -> {
            listOf(-0.56f to 0.20f, 0.56f to 0.20f).forEach { (x, y) ->
                drawCircle(
                    color = ink.copy(alpha = 0.35f),
                    radius = radius * 0.10f,
                    center = Offset(center.x + radius * x, center.y + radius * y)
                )
            }
        }
        PuffleCreatureStyle.TREX, PuffleCreatureStyle.STEGOSAURUS -> {
            listOf(-0.62f, -0.36f, 0.36f, 0.62f).forEach { x ->
                drawLine(
                    color = ink.copy(alpha = 0.40f),
                    start = Offset(center.x + radius * x, center.y - radius * 0.30f),
                    end = Offset(center.x + radius * x, center.y + radius * 0.26f),
                    strokeWidth = radius * 0.06f,
                    cap = StrokeCap.Round
                )
            }
        }
        PuffleCreatureStyle.TRICERATOPS -> {
            drawOval(
                color = ink.copy(alpha = 0.28f),
                topLeft = Offset(center.x - radius * 0.56f, center.y + radius * 0.10f),
                size = Size(radius * 1.12f, radius * 0.52f)
            )
        }
        PuffleCreatureStyle.SNOWMAN -> {
            listOf(0.18f, 0.34f, 0.50f).forEach { y ->
                drawCircle(
                    color = Color(0xFF0F172A).copy(alpha = 0.55f),
                    radius = radius * 0.045f,
                    center = Offset(center.x, center.y + radius * y)
                )
            }
        }
        PuffleCreatureStyle.GHOST, PuffleCreatureStyle.NONE -> Unit
    }
}


private fun DrawScope.drawCreatureBack(
    style: PuffleCreatureStyle,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    phase: Float
) {
    when (style) {
        PuffleCreatureStyle.DRAGON -> {
            rotate(degrees = sin(phase * 2f) * 3.5f, pivot = center) {
            listOf(-1f, 1f).forEach { side ->
                val wing = Path().apply {
                    moveTo(center.x + side * radius * 0.5f, center.y - radius * 0.1f)
                    lineTo(center.x + side * radius * 1.2f, center.y - radius * 0.8f)
                    lineTo(center.x + side * radius * 1.1f, center.y + radius * 0.35f)
                    close()
                }
                drawPath(wing, secondary.copy(alpha = 0.7f))
            }
            }
        }
        PuffleCreatureStyle.GHOST -> {
            // Sheet hem that hangs below the body; the old curve stayed behind the fur.
            val mist = Path().apply {
                moveTo(center.x - radius * 0.72f, center.y + radius * 0.45f)
                quadraticTo(center.x - radius * 0.5f, center.y + radius * 1.3f, center.x - radius * 0.24f, center.y + radius * 1.08f)
                quadraticTo(center.x, center.y + radius * 1.42f, center.x + radius * 0.24f, center.y + radius * 1.08f)
                quadraticTo(center.x + radius * 0.5f, center.y + radius * 1.3f, center.x + radius * 0.72f, center.y + radius * 0.45f)
                close()
            }
            translate(left = sin(phase * 1.3f) * radius * 0.05f) {
                drawPath(mist, primary.copy(alpha = 0.55f))
            }
        }
        PuffleCreatureStyle.CRYSTAL -> {
            listOf(-0.55f to 1.35f, 0f to 1.62f, 0.55f to 1.3f).forEachIndexed { index, (x, height) ->
                val shard = Path().apply {
                    moveTo(center.x + x * radius, center.y - radius * 0.55f)
                    lineTo(center.x + (x + 0.16f) * radius, center.y - radius * height)
                    lineTo(center.x + (x + 0.32f) * radius, center.y - radius * 0.55f)
                    close()
                }
                drawPath(
                    shard,
                    if (index % 2 == 0) {
                        secondary.copy(alpha = 0.62f + 0.24f * sin(phase * 3f + index))
                    } else {
                        Color.White.copy(alpha = 0.42f + 0.24f * sin(phase * 3f + index + 1f))
                    }
                )
            }
        }
        PuffleCreatureStyle.TREX -> {
            // Three dorsal spikes over the crown; the old row sat behind the body and never showed.
            listOf(-0.36f to -1.30f, 0f to -1.42f, 0.36f to -1.30f).forEach { (x, tipY) ->
                val spike = Path().apply {
                    moveTo(center.x + (x - 0.13f) * radius, center.y - radius * 0.9f)
                    lineTo(center.x + x * radius, center.y + radius * tipY)
                    lineTo(center.x + (x + 0.13f) * radius, center.y - radius * 0.9f)
                    close()
                }
                drawPath(spike, secondary.copy(alpha = 0.9f))
            }
        }
        PuffleCreatureStyle.TRICERATOPS -> {
            // Wide fan that clears the head on both sides and above the crown. The old curve
            // peaked inside the body outline, so the frill was hidden behind the fur on small
            // roster tiles instead of reading as a frill.
            val rim = (0..16).map { step ->
                val deg = 14f + step * (152f / 16f)
                val rad = deg * (PI.toFloat() / 180f)
                Offset(
                    center.x + cos(rad) * radius * 1.42f,
                    center.y - sin(rad) * radius * 1.32f
                )
            }
            val frill = Path().apply {
                moveTo(rim.first().x, rim.first().y)
                for (i in 1 until rim.size - 1) {
                    val midX = (rim[i].x + rim[i + 1].x) * 0.5f
                    val midY = (rim[i].y + rim[i + 1].y) * 0.5f
                    quadraticTo(rim[i].x, rim[i].y, midX, midY)
                }
                lineTo(rim.last().x, rim.last().y)
                quadraticTo(center.x, center.y + radius * 0.34f, rim.first().x, rim.first().y)
                close()
            }
            drawPath(frill, secondary.copy(alpha = 0.6f))
            drawPath(
                frill,
                lerp(secondary, Color.White, 0.35f).copy(alpha = 0.55f),
                style = Stroke(width = radius * 0.04f)
            )
            // Scallops sit on the rim and point outward so the bumpy frill edge survives small sizes.
            listOf(34f, 62f, 90f, 118f, 146f).forEach { deg ->
                val rad = deg * (PI.toFloat() / 180f)
                val dirX = cos(rad)
                val dirY = -sin(rad)
                val baseX = center.x + dirX * radius * 1.36f
                val baseY = center.y + dirY * radius * 1.28f
                val tipX = center.x + dirX * radius * 1.58f
                val tipY = center.y + dirY * radius * 1.5f
                val tanX = -dirY * radius * 0.12f
                val tanY = dirX * radius * 0.12f
                drawPath(
                    Path().apply {
                        moveTo(baseX + tanX, baseY + tanY)
                        lineTo(tipX, tipY)
                        lineTo(baseX - tanX, baseY - tanY)
                        close()
                    },
                    secondary.copy(alpha = 0.88f)
                )
            }
        }
        PuffleCreatureStyle.STEGOSAURUS -> {
            // A tall ridge that rides the crown of the body outline and leans out over the
            // shoulders. The plates used to poke out by a sliver, which disappeared at 24-32 dp.
            listOf(
                Triple(-0.72f, -0.68f, -1.16f),
                Triple(-0.38f, -0.88f, -1.38f),
                Triple(0.00f, -0.94f, -1.52f),
                Triple(0.38f, -0.88f, -1.38f),
                Triple(0.72f, -0.68f, -1.16f)
            ).forEachIndexed { index, (xFactor, baseFactor, tipFactor) ->
                val plateBob = sin(phase * 2f + index) * radius * 0.02f
                val baseX = center.x + radius * xFactor
                val baseY = center.y + radius * baseFactor + plateBob
                val halfWidth = radius * if (index == 2) 0.22f else 0.19f
                val tipX = center.x + radius * (xFactor * 1.1f)
                val tipY = center.y + radius * tipFactor + plateBob
                val plate = Path().apply {
                    moveTo(baseX - halfWidth, baseY)
                    quadraticTo(baseX - halfWidth * 0.45f, (baseY + tipY) * 0.5f, tipX, tipY)
                    quadraticTo(baseX + halfWidth * 0.45f, (baseY + tipY) * 0.5f, baseX + halfWidth, baseY)
                    close()
                }
                drawPath(plate, secondary.copy(alpha = 0.9f))
                drawPath(
                    plate,
                    lerp(secondary, Color.White, 0.45f).copy(alpha = 0.55f),
                    style = Stroke(width = radius * 0.035f)
                )
            }
        }
        else -> Unit
    }
}

private fun DrawScope.drawCreatureFeatures(
    style: PuffleCreatureStyle,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    phase: Float,
    hasHat: Boolean = false
) {
    val innerEar = Color(0xFFF9A8D4)
    when (style) {
        PuffleCreatureStyle.CAT -> {
            rotate(degrees = sin(phase * 2.2f) * 3.5f, pivot = Offset(center.x, center.y - radius * 0.3f)) {
                drawEar(center, radius, -1f, -0.18f, 0.55f, 0.42f, primary, innerEar)
                drawEar(center, radius, 1f, 0.18f, 0.55f, 0.42f, primary, innerEar)
            }
        }
        PuffleCreatureStyle.RACCOON -> {
            drawEar(center, radius, -1f, -0.35f, 0.4f, 0.5f, primary, innerEar)
            drawEar(center, radius, 1f, 0.35f, 0.4f, 0.5f, primary, innerEar)
            // Bandit mask sits under the eyes so they stay glossy on top.
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.3f),
                size = Size(radius * 1.56f, radius * 0.42f),
                cornerRadius = CornerRadius(radius * 0.21f, radius * 0.21f)
            )
        }
        PuffleCreatureStyle.DOG -> {
            translate(top = sin(phase * 2f) * radius * 0.035f) {
                drawFloppyEar(center, radius, -1f, 0.95f, 0.55f, primary, innerEar)
                drawFloppyEar(center, radius, 1f, 0.95f, 0.55f, primary, innerEar)
            }
        }
        PuffleCreatureStyle.BORDER_COLLIE -> {
            drawFloppyEar(center, radius, -1f, 0.75f, 0.5f, primary, innerEar)
            drawFloppyEar(center, radius, 1f, 0.75f, 0.5f, primary, innerEar)
            val blaze = Path().apply {
                moveTo(center.x - radius * 0.16f, center.y - radius * 0.95f)
                quadraticTo(center.x - radius * 0.05f, center.y - radius * 0.2f, center.x, center.y + radius * 0.05f)
                quadraticTo(center.x + radius * 0.05f, center.y - radius * 0.2f, center.x + radius * 0.16f, center.y - radius * 0.95f)
                close()
            }
            drawPath(blaze, Color(0xFFF8FAFC).copy(alpha = 0.35f))
        }
        PuffleCreatureStyle.DRAGON -> {
            drawHorn(center, radius, -1f, secondary)
            drawHorn(center, radius, 1f, secondary)
        }
        PuffleCreatureStyle.RABBIT -> {
            rotate(degrees = sin(phase * 2f + 0.4f) * 3f, pivot = Offset(center.x, center.y - radius * 0.25f)) {
                drawTallEar(center, radius, -1f, -0.12f, primary, innerEar)
                drawTallEar(center, radius, 1f, 0.12f, primary, innerEar)
            }
        }
        PuffleCreatureStyle.DEER -> {
            drawAntlers(center, radius, -1f, secondary)
            drawAntlers(center, radius, 1f, secondary)
            drawEar(center, radius, -1f, -0.9f, 0.28f, 0.3f, primary, innerEar)
            drawEar(center, radius, 1f, 0.9f, 0.28f, 0.3f, primary, innerEar)
        }
        PuffleCreatureStyle.UNICORN -> {
            drawEar(center, radius, -1f, -0.3f, 0.35f, 0.3f, primary, innerEar)
            drawEar(center, radius, 1f, 0.3f, 0.35f, 0.3f, primary, innerEar)
            if (!hasHat) {
                drawUnicornHorn(center, radius)
            }
        }
        PuffleCreatureStyle.ALIEN -> {
            rotate(degrees = sin(phase * 2.4f) * 5f, pivot = Offset(center.x, center.y - radius * 0.5f)) {
                drawAntenna(center, radius, -1f, secondary)
                drawAntenna(center, radius, 1f, secondary)
            }
        }
        PuffleCreatureStyle.SNOWMAN -> {
            drawRoundRect(
                color = secondary,
                topLeft = Offset(center.x - radius * 0.85f, center.y + radius * 0.42f),
                size = Size(radius * 1.7f, radius * 0.3f),
                cornerRadius = CornerRadius(radius * 0.15f, radius * 0.15f)
            )
            val scarfTail = Path().apply {
                moveTo(center.x + radius * 0.55f, center.y + radius * 0.65f)
                lineTo(center.x + radius * 0.95f, center.y + radius * 1.05f)
                lineTo(center.x + radius * 0.6f, center.y + radius * 0.95f)
                close()
            }
            drawPath(scarfTail, secondary)
        }
        PuffleCreatureStyle.TRICERATOPS -> {
            drawHorn(center, radius, -1f, secondary)
            drawHorn(center, radius, 1f, secondary)
        }
        else -> Unit
    }
}

private fun DrawScope.drawCreatureAccents(
    style: PuffleCreatureStyle,
    center: Offset,
    radius: Float,
    phase: Float
) {
    when (style) {
        PuffleCreatureStyle.CAT, PuffleCreatureStyle.RACCOON -> {
            listOf(-1f, 1f).forEach { side ->
                for (i in 0..2) {
                    val y = center.y + radius * (0.06f + i * 0.1f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.75f),
                        start = Offset(center.x + side * radius * 0.52f, y),
                        end = Offset(center.x + side * radius * 1.05f, y + radius * (0.05f - i * 0.05f)),
                        strokeWidth = radius * 0.025f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        PuffleCreatureStyle.SNOWMAN -> {
            val carrot = Path().apply {
                moveTo(center.x - radius * 0.05f, center.y + radius * 0.16f)
                lineTo(center.x + radius * 0.38f, center.y + radius * 0.22f)
                lineTo(center.x - radius * 0.05f, center.y + radius * 0.28f)
                close()
            }
            drawPath(carrot, Color(0xFFFB923C))
        }
        PuffleCreatureStyle.TREX -> {
            listOf(-1f, 1f).forEach { side ->
                val arm = Path().apply {
                    moveTo(center.x + side * radius * 0.9f, center.y + radius * 0.3f)
                    lineTo(center.x + side * radius * 1.18f, center.y + radius * 0.46f)
                    lineTo(center.x + side * radius * 1.0f, center.y + radius * 0.56f)
                    close()
                }
                drawPath(arm, Color(0xFF0F172A).copy(alpha = 0.35f))
            }
        }
        PuffleCreatureStyle.TRICERATOPS -> {
            val noseHorn = Path().apply {
                moveTo(center.x - radius * 0.06f, center.y + radius * 0.06f)
                lineTo(center.x + radius * 0.06f, center.y - radius * 0.3f)
                lineTo(center.x + radius * 0.16f, center.y + radius * 0.06f)
                close()
            }
            drawPath(noseHorn, Color(0xFFFDE68A))
        }
        else -> Unit
    }
}

private fun DrawScope.drawEar(
    center: Offset,
    radius: Float,
    side: Float,
    tiltDegrees: Float,
    lengthFactor: Float,
    widthFactor: Float,
    outer: Color,
    inner: Color
) {
    rotate(degrees = tiltDegrees * side, pivot = Offset(center.x, center.y - radius * 0.4f)) {
        val baseX = center.x + side * radius * 0.5f
        val baseY = center.y - radius * 0.72f
        val tipY = center.y - radius * (0.72f + lengthFactor)
        val tipX = baseX + side * radius * 0.24f
        val ear = Path().apply {
            moveTo(baseX - radius * widthFactor * 0.5f, baseY)
            quadraticTo(baseX - radius * widthFactor * 0.35f, tipY, tipX, tipY)
            quadraticTo(baseX + radius * widthFactor * 0.35f, tipY, baseX + radius * widthFactor * 0.5f, baseY)
            close()
        }
        drawPath(ear, outer)
        drawPath(ear, inner.copy(alpha = 0.6f), style = Stroke(width = radius * 0.03f))
    }
}

private fun DrawScope.drawFloppyEar(
    center: Offset,
    radius: Float,
    side: Float,
    lengthFactor: Float,
    widthFactor: Float,
    outer: Color,
    inner: Color
) {
    rotate(degrees = side * -22f, pivot = Offset(center.x, center.y - radius * 0.5f)) {
        val earX = center.x + side * radius * 0.62f
        val earY = center.y - radius * 0.08f
        drawOval(
            color = outer,
            topLeft = Offset(earX - radius * widthFactor * 0.5f, earY - radius * lengthFactor * 0.5f),
            size = Size(radius * widthFactor, radius * lengthFactor)
        )
        drawOval(
            color = inner.copy(alpha = 0.5f),
            topLeft = Offset(earX - radius * widthFactor * 0.3f, earY - radius * lengthFactor * 0.35f),
            size = Size(radius * widthFactor * 0.6f, radius * lengthFactor * 0.7f)
        )
    }
}

private fun DrawScope.drawTallEar(
    center: Offset,
    radius: Float,
    side: Float,
    tilt: Float,
    outer: Color,
    inner: Color
) {
    rotate(degrees = tilt * side * 40f, pivot = Offset(center.x, center.y - radius * 0.5f)) {
        val earX = center.x + side * radius * 0.33f
        val earY = center.y - radius * 1.02f
        drawOval(
            color = outer,
            topLeft = Offset(earX - radius * 0.22f, earY - radius * 0.62f),
            size = Size(radius * 0.44f, radius * 1.24f)
        )
        drawOval(
            color = inner.copy(alpha = 0.7f),
            topLeft = Offset(earX - radius * 0.12f, earY - radius * 0.48f),
            size = Size(radius * 0.24f, radius * 0.96f)
        )
    }
}

private fun DrawScope.drawHorn(center: Offset, radius: Float, side: Float, color: Color) {
    val horn = Path().apply {
        moveTo(center.x + side * radius * 0.3f, center.y - radius * 0.78f)
        lineTo(center.x + side * radius * 0.62f, center.y - radius * 1.5f)
        lineTo(center.x + side * radius * 0.5f, center.y - radius * 0.72f)
        close()
    }
    drawPath(horn, color)
}

private fun DrawScope.drawUnicornHorn(center: Offset, radius: Float) {
    val horn = Path().apply {
        moveTo(center.x - radius * 0.14f, center.y - radius * 0.8f)
        lineTo(center.x, center.y - radius * 1.62f)
        lineTo(center.x + radius * 0.14f, center.y - radius * 0.8f)
        close()
    }
    drawPath(horn, Color(0xFFFBBF24))
    for (i in 0..2) {
        val y = center.y - radius * (0.95f + i * 0.2f)
        drawLine(
            color = Color.White.copy(alpha = 0.65f),
            start = Offset(center.x - radius * (0.09f - i * 0.02f), y),
            end = Offset(center.x + radius * (0.09f - i * 0.02f), y - radius * 0.05f),
            strokeWidth = radius * 0.035f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawAntlers(center: Offset, radius: Float, side: Float, color: Color) {
    drawLine(
        color = color,
        start = Offset(center.x + side * radius * 0.32f, center.y - radius * 0.78f),
        end = Offset(center.x + side * radius * 0.55f, center.y - radius * 1.55f),
        strokeWidth = radius * 0.07f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(center.x + side * radius * 0.4f, center.y - radius * 1.05f),
        end = Offset(center.x + side * radius * 0.82f, center.y - radius * 1.2f),
        strokeWidth = radius * 0.055f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(center.x + side * radius * 0.47f, center.y - radius * 1.28f),
        end = Offset(center.x + side * radius * 0.76f, center.y - radius * 1.48f),
        strokeWidth = radius * 0.05f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawAntenna(center: Offset, radius: Float, side: Float, color: Color) {
    val start = Offset(center.x + side * radius * 0.25f, center.y - radius * 0.85f)
    val end = Offset(center.x + side * radius * 0.45f, center.y - radius * 1.45f)
    drawLine(color.copy(alpha = 0.85f), start, end, strokeWidth = radius * 0.05f, cap = StrokeCap.Round)
    drawCircle(color, radius * 0.1f, end)
}
