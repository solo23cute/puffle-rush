package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SanctuaryLevel
import com.example.domain.GeneticsEngine
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrism

/** Shared surface ingredients so every Rollo screen reads as one product. */
val GamePanelTop = Color(0xFF241D4A)
val GamePanelBottom = Color(0xFF16112F)
val HairlineStroke = Color(0x22FFFFFF)

fun gameHex(hex: String): Color = Color(GeneticsEngine.parseHexSafe(hex))

/** Accent that identifies a level's biome everywhere it appears. */
fun SanctuaryLevel.biomeAccent(): Color = gameHex(ridgeAccentHex)

fun SanctuaryLevel.biomeGround(): Color = gameHex(hillTopHex)

/**
 * The standard content card: deep violet glass, hairline edge, optional biome accent.
 * Every list row, hero block and stat sheet uses it so spacing and corner radii stay in sync.
 */
@Composable
fun GamePanel(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    padding: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    var panelModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(Brush.verticalGradient(listOf(GamePanelTop, GamePanelBottom)))
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    accent?.copy(alpha = 0.62f) ?: HairlineStroke,
                    accent?.copy(alpha = 0.16f) ?: Color(0x0DFFFFFF)
                )
            ),
            shape = shape
        )
    if (onClick != null) {
        panelModifier = panelModifier.clickable { onClick() }
    }
    Column(modifier = panelModifier.padding(padding), content = content)
}

/** All-caps micro type used for eyebrows and stat labels. */
@Composable
fun MicroLabel(
    text: String,
    color: Color = TextSecondary,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/** Compact capsule readout: wallet balances, goals, rewards, status. */
@Composable
fun MetaPill(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = false
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(accent.copy(alpha = if (filled) 0.90f else 0.16f))
            .border(1.dp, accent.copy(alpha = if (filled) 1f else 0.42f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (filled) Color(0xFF120B26) else accent,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
            fontWeight = FontWeight.Bold,
            color = if (filled) Color(0xFF120B26) else accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Slim rounded meter used for gate progress, biome progress and care values. */
@Composable
fun TrackBar(
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    trackColor: Color = Color(0x33FFFFFF)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
    ) {
        drawRoundRect(color = trackColor, cornerRadius = CornerRadius(size.height / 2f))
        val filled = (progress.coerceIn(0f, 1f)) * size.width
        if (filled > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(accent, lerp(accent, Color.White, 0.35f))),
                size = Size(filled.coerceAtLeast(size.height), size.height),
                cornerRadius = CornerRadius(size.height / 2f)
            )
        }
    }
}

/** The one primary call-to-action: gradient face, hairline highlight, spring press. */
@Composable
fun GamePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = CyanPulse,
    enabled: Boolean = true,
    height: Dp = 58.dp,
    icon: ImageVector? = null,
    eyebrow: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pressScale(interaction, pressedScale = 0.97f)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        accent,
                        lerp(accent, VioletPrism, 0.55f)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.26f), shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 18.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF120B26),
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                if (eyebrow != null) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                        color = Color(0xCC120B26),
                        maxLines = 1
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF120B26),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Round translucent control used for back/navigation. */
@Composable
fun GameIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, HairlineStroke, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun GameBackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    GameIconButton(
        icon = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = "Back",
        onClick = onClick,
        modifier = modifier
    )
}

/** Section heading with an eyebrow line and optional trailing content. */
@Composable
fun GameSectionHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    accent: Color = CyanPulse,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            MicroLabel(eyebrow, color = accent)
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) trailing()
    }
}

/** Level number chip: filled when the level is the current selection. */
@Composable
fun LevelBadge(
    levelNumber: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = false
) {
    Box(
        modifier = modifier
            .size(46.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(if (filled) accent else accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = if (filled) 1f else 0.5f), RoundedCornerShape(15.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LV",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 1.sp),
                color = if (filled) Color(0xFF120B26) else accent.copy(alpha = 0.85f)
            )
            Text(
                text = levelNumber.toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (filled) Color(0xFF120B26) else TextPrimary
            )
        }
    }
}

/** A big stat block (career best, run score, wallet) with label above and note below. */
@Composable
fun RecordTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    note: String? = null
) {
    Column(modifier = modifier) {
        MicroLabel(label, color = TextSecondary)
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (note != null) {
            Text(
                text = note,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Square navigation tile used on the lobby for Worlds / Shop / Keeper. */
@Composable
fun GameNavTile(
    icon: ImageVector,
    title: String,
    caption: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.20f), GamePanelBottom)))
            .border(1.dp, accent.copy(alpha = 0.38f), shape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Biome art: every world gets a silhouette of its own so 14 levels never read as recolours.
// ---------------------------------------------------------------------------------------------

private enum class BiomeMotif { CANDY, COCOA, NEON, CRYSTAL, RAINBOW, FROST, VOLCANO, CLOUD, COSMIC, CANE, AURORA, BAYOU, DUNE, COMET }

private fun motifFor(biomeId: String): BiomeMotif = when (biomeId) {
    "LOLLIPOP_MEADOWS" -> BiomeMotif.CANDY
    "CHOCOLATE_FOREST" -> BiomeMotif.COCOA
    "NEON_SWAMPS" -> BiomeMotif.NEON
    "CRYSTAL_CANYON" -> BiomeMotif.CRYSTAL
    "RAINBOW_HIGHLANDS" -> BiomeMotif.RAINBOW
    "FROSTING_PEAKS" -> BiomeMotif.FROST
    "MOLTEN_FUDGE_VOLCANO" -> BiomeMotif.VOLCANO
    "MARSHMALLOW_SKYLANDS" -> BiomeMotif.CLOUD
    "COSMIC_EXPANSE" -> BiomeMotif.COSMIC
    "CANDY_CANE_CAVERNS" -> BiomeMotif.CANE
    "AURORA_TUNDRA" -> BiomeMotif.AURORA
    "BUBBLEGUM_BAYOU" -> BiomeMotif.BAYOU
    "OBSIDIAN_OASIS" -> BiomeMotif.DUNE
    else -> BiomeMotif.COMET
}

/**
 * The full hero surface for a world: atmospheric sky, biome silhouette and a bottom scrim that
 * keeps any overlaid text readable.
 */
@Composable
fun BiomeStage(
    level: SanctuaryLevel,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    scrim: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(gameHex(level.skyTopHex), gameHex(level.skyBottomHex))
                )
            )
            .border(1.dp, level.biomeAccent().copy(alpha = 0.40f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBiomeMotif(
                motif = motifFor(level.biomeId),
                accent = level.biomeAccent(),
                ground = level.biomeGround(),
                groundDeep = gameHex(level.hillBottomHex)
            )
        }
        if (scrim) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.35f to Color.Transparent,
                            0.78f to Color.Black.copy(alpha = 0.30f),
                            1f to Color.Black.copy(alpha = 0.66f)
                        )
                    )
            )
        }
        content()
    }
}

/** Silhouette only, for card thumbnails sitting on their own gradient. */
@Composable
fun BiomeArt(
    level: SanctuaryLevel,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawBiomeMotif(
            motif = motifFor(level.biomeId),
            accent = level.biomeAccent(),
            ground = level.biomeGround(),
            groundDeep = gameHex(level.hillBottomHex)
        )
    }
}

private fun DrawScope.drawBiomeMotif(
    motif: BiomeMotif,
    accent: Color,
    ground: Color,
    groundDeep: Color
) {
    val w = size.width
    val h = size.height
    val baseY = h * 0.78f
    val horizon = h * 0.62f

    fun hill(top: Float, alpha: Float, color: Color = ground) {
        val path = Path().apply {
            moveTo(0f, h)
            lineTo(0f, baseY + top)
            quadraticTo(w * 0.25f, baseY + top - h * 0.09f, w * 0.5f, baseY + top)
            quadraticTo(w * 0.78f, baseY + top + h * 0.08f, w, baseY + top - h * 0.02f)
            lineTo(w, h)
            close()
        }
        drawPath(path, color.copy(alpha = alpha))
    }

    fun peak(cx: Float, width: Float, height: Float, color: Color) {
        val path = Path().apply {
            moveTo(cx - width / 2f, baseY)
            lineTo(cx, baseY - height)
            lineTo(cx + width / 2f, baseY)
            close()
        }
        drawPath(path, color)
    }

    fun sparkle(x: Float, y: Float, radius: Float, color: Color, alpha: Float) {
        drawCircle(color.copy(alpha = alpha), radius, Offset(x, y))
    }

    when (motif) {
        BiomeMotif.CANDY -> {
            hill(-h * 0.02f, 0.55f, ground.copy(alpha = 0.55f))
            hill(h * 0.05f, 0.85f, ground)
            // Lollipop stand
            repeat(3) { i ->
                val cx = w * (0.18f + i * 0.31f)
                val cy = horizon - h * (0.10f + i % 2 * 0.06f)
                val r = h * 0.085f
                drawLine(Color.White.copy(alpha = 0.55f), Offset(cx, cy), Offset(cx, baseY + h * 0.02f), 4f)
                drawCircle(accent, r, Offset(cx, cy))
                drawCircle(Color.White.copy(alpha = 0.85f), r * 0.55f, Offset(cx, cy))
                drawCircle(groundDeep.copy(alpha = 0.65f), r * 0.24f, Offset(cx, cy))
            }
            repeat(9) { i ->
                sparkle(w * (0.06f + i * 0.11f), horizon - h * (0.20f + (i % 3) * 0.05f), h * 0.008f, Color.White, 0.55f)
            }
        }
        BiomeMotif.COCOA -> {
            hill(-h * 0.01f, 0.5f, ground.copy(alpha = 0.45f))
            repeat(4) { i ->
                val cx = w * (0.13f + i * 0.24f)
                val trunkTop = horizon - h * 0.02f
                drawRect(
                    color = groundDeep.copy(alpha = 0.85f),
                    topLeft = Offset(cx - w * 0.012f, trunkTop),
                    size = Size(w * 0.024f, h * 0.18f)
                )
                repeat(3) { tier ->
                    val ty = trunkTop - tier * h * 0.055f
                    val tw = w * (0.13f - tier * 0.028f)
                    val path = Path().apply {
                        moveTo(cx - tw, ty)
                        lineTo(cx, ty - h * 0.11f)
                        lineTo(cx + tw, ty)
                        close()
                    }
                    drawPath(path, if (tier == 2) accent.copy(alpha = 0.9f) else ground.copy(alpha = 0.95f - tier * 0.15f))
                }
            }
            hill(h * 0.055f, 0.9f, ground.copy(alpha = 0.9f))
        }
        BiomeMotif.NEON -> {
            hill(-h * 0.04f, 0.5f, ground.copy(alpha = 0.35f))
            repeat(6) { i ->
                val bw = w * 0.05f
                val bh = h * (0.10f + (i % 3) * 0.09f)
                val x = w * (0.08f + i * 0.16f)
                drawRect(
                    color = Color.Black.copy(alpha = 0.35f),
                    topLeft = Offset(x, baseY - bh),
                    size = Size(bw, bh)
                )
                drawLine(
                    color = accent.copy(alpha = 0.95f),
                    start = Offset(x, baseY - bh),
                    end = Offset(x, baseY),
                    strokeWidth = 3f
                )
                sparkle(x + bw / 2f, baseY - bh, h * 0.016f, accent, 0.75f)
            }
            repeat(5) { i ->
                val r = h * (0.012f + (i % 3) * 0.006f)
                sparkle(w * (0.12f + i * 0.19f), horizon - h * (0.16f + (i % 4) * 0.05f), r, Color.White, 0.4f)
            }
            hill(h * 0.045f, 0.85f, groundDeep.copy(alpha = 0.7f))
        }
        BiomeMotif.CRYSTAL -> {
            peak(w * 0.24f, w * 0.42f, h * 0.44f, groundDeep.copy(alpha = 0.55f))
            peak(w * 0.66f, w * 0.50f, h * 0.56f, groundDeep.copy(alpha = 0.42f))
            repeat(3) { i ->
                val cx = w * (0.16f + i * 0.32f)
                val top = horizon - h * (0.06f + i % 2 * 0.05f)
                val path = Path().apply {
                    moveTo(cx, top - h * 0.12f)
                    lineTo(cx + w * 0.045f, top)
                    lineTo(cx, top + h * 0.05f)
                    lineTo(cx - w * 0.045f, top)
                    close()
                }
                drawPath(path, accent.copy(alpha = 0.88f))
                drawPath(path, Color.White.copy(alpha = 0.45f), style = Stroke(width = 2f))
            }
            hill(h * 0.03f, 0.9f, ground)
        }
        BiomeMotif.RAINBOW -> {
            val colors = listOf(accent, Color(0xFFFDE047), ground, CyanPulse)
            colors.forEachIndexed { idx, color ->
                val inset = w * (0.05f + idx * 0.055f)
                drawArc(
                    color = color.copy(alpha = 0.75f),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(inset, horizon - h * 0.48f + idx * h * 0.02f),
                    size = Size(w - inset * 2f, h * 0.92f),
                    style = Stroke(width = h * 0.035f, cap = StrokeCap.Round)
                )
            }
            hill(h * 0.055f, 0.9f, ground)
            repeat(4) { i ->
                sparkle(w * (0.1f + i * 0.26f), horizon - h * 0.30f, h * 0.012f, Color.White, 0.6f)
            }
        }
        BiomeMotif.FROST -> {
            peak(w * 0.20f, w * 0.46f, h * 0.50f, groundDeep.copy(alpha = 0.55f))
            peak(w * 0.58f, w * 0.56f, h * 0.62f, groundDeep.copy(alpha = 0.40f))
            peak(w * 0.86f, w * 0.34f, h * 0.36f, groundDeep.copy(alpha = 0.30f))
            repeat(3) { i ->
                val cx = w * (0.20f + i * 0.32f)
                val capTop = baseY - h * (0.50f - i * 0.06f)
                val path = Path().apply {
                    moveTo(cx, baseY - h * (0.50f + i * 0.02f))
                    lineTo(cx + w * 0.05f, capTop + h * 0.10f)
                    lineTo(cx - w * 0.05f, capTop + h * 0.10f)
                    close()
                }
                drawPath(path, Color.White.copy(alpha = 0.75f))
            }
            repeat(6) { i ->
                val x = w * (0.08f + i * 0.16f)
                val y = horizon - h * (0.22f + (i % 4) * 0.07f)
                val r = h * 0.012f
                drawLine(Color.White.copy(alpha = 0.65f), Offset(x - r, y), Offset(x + r, y), 2.5f)
                drawLine(Color.White.copy(alpha = 0.65f), Offset(x, y - r), Offset(x, y + r), 2.5f)
            }
            hill(0f, 0.92f, ground)
        }
        BiomeMotif.VOLCANO -> {
            val cone = Path().apply {
                moveTo(w * 0.10f, baseY)
                lineTo(w * 0.44f, baseY - h * 0.56f)
                lineTo(w * 0.56f, baseY - h * 0.56f)
                lineTo(w * 0.90f, baseY)
                close()
            }
            drawPath(cone, groundDeep.copy(alpha = 0.95f))
            drawPath(cone, Color.White.copy(alpha = 0.10f), style = Stroke(width = 2f))
            drawOval(
                color = accent.copy(alpha = 0.95f),
                topLeft = Offset(w * 0.44f, baseY - h * 0.59f),
                size = Size(w * 0.12f, h * 0.05f)
            )
            sparkle(w * 0.5f, baseY - h * 0.66f, w * 0.10f, accent.copy(alpha = 0.35f), 0.5f)
            repeat(3) { i ->
                val path = Path().apply {
                    moveTo(w * (0.46f + i * 0.03f), baseY - h * 0.52f)
                    quadraticTo(
                        w * (0.42f - i * 0.05f),
                        baseY - h * 0.34f,
                        w * (0.34f - i * 0.04f),
                        baseY - h * 0.12f
                    )
                }
                drawPath(path, accent.copy(alpha = 0.85f), style = Stroke(width = 4f, cap = StrokeCap.Round))
            }
            hill(h * 0.04f, 0.92f, ground)
        }
        BiomeMotif.CLOUD -> {
            repeat(4) { i ->
                val cx = w * (0.16f + i * 0.24f)
                val cy = horizon - h * (0.16f + (i % 3) * 0.10f)
                val r = h * (0.06f + (i % 2) * 0.02f)
                drawCircle(Color.White.copy(alpha = 0.20f), r, Offset(cx, cy))
                drawCircle(Color.White.copy(alpha = 0.20f), r * 0.75f, Offset(cx + r * 0.9f, cy + r * 0.2f))
                drawCircle(Color.White.copy(alpha = 0.20f), r * 0.65f, Offset(cx - r * 0.85f, cy + r * 0.25f))
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.16f),
                    topLeft = Offset(cx - r * 1.4f, cy),
                    size = Size(r * 2.9f, r * 0.75f),
                    cornerRadius = CornerRadius(r * 0.4f)
                )
            }
            hill(h * 0.02f, 0.9f, ground)
            sparkle(w * 0.84f, horizon - h * 0.44f, h * 0.045f, GoldCoin.copy(alpha = 0.75f), 0.9f)
        }
        BiomeMotif.COSMIC -> {
            repeat(18) { i ->
                val x = ((i * 53) % 100) / 100f * w
                val y = ((i * 31) % 60) / 100f * h
                sparkle(x, y, h * (0.004f + (i % 3) * 0.003f), Color.White, 0.55f)
            }
            val px = w * 0.70f
            val py = horizon - h * 0.22f
            drawCircle(accent.copy(alpha = 0.85f), h * 0.12f, Offset(px, py))
            drawCircle(groundDeep.copy(alpha = 0.55f), h * 0.12f, Offset(px - h * 0.02f, py - h * 0.015f))
            drawOval(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(px - h * 0.20f, py - h * 0.035f),
                size = Size(h * 0.40f, h * 0.070f),
                style = Stroke(width = 3f)
            )
            hill(h * 0.02f, 0.85f, groundDeep.copy(alpha = 0.8f))
        }
        BiomeMotif.CANE -> {
            repeat(3) { i ->
                val x = w * (0.16f + i * 0.30f)
                val top = horizon - h * (0.20f + (i % 2) * 0.10f)
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.90f),
                    topLeft = Offset(x - w * 0.028f, top),
                    size = Size(w * 0.056f, baseY - top + h * 0.06f),
                    cornerRadius = CornerRadius(w * 0.028f)
                )
                var y = top + h * 0.03f
                var diagonal = 0
                while (y < baseY) {
                    val dir = if (diagonal % 2 == 0) 1f else -1f
                    drawLine(
                        color = accent.copy(alpha = 0.80f),
                        start = Offset(x - w * 0.028f, y),
                        end = Offset(x + w * 0.028f, y + h * 0.02f * dir),
                        strokeWidth = 4f
                    )
                    y += h * 0.045f
                    diagonal++
                }
            }
            hill(h * 0.04f, 0.9f, groundDeep.copy(alpha = 0.85f))
        }
        BiomeMotif.AURORA -> {
            repeat(3) { band ->
                val path = Path().apply {
                    moveTo(0f, horizon - h * (0.18f + band * 0.10f))
                    cubicTo(
                        w * 0.30f, horizon - h * (0.50f + band * 0.05f),
                        w * 0.66f, horizon - h * (0.02f + band * 0.06f),
                        w, horizon - h * (0.34f + band * 0.08f)
                    )
                }
                val color = listOf(accent, CyanPulse, MintGlow)[band % 3]
                drawPath(path, color.copy(alpha = 0.42f), style = Stroke(width = h * 0.05f, cap = StrokeCap.Round))
                drawPath(path, Color.White.copy(alpha = 0.22f), style = Stroke(width = h * 0.014f, cap = StrokeCap.Round))
            }
            repeat(7) { i ->
                sparkle(w * (0.05f + i * 0.14f), h * (0.12f + (i % 4) * 0.07f), h * 0.006f, Color.White, 0.6f)
            }
            hill(h * 0.03f, 0.9f, ground)
        }
        BiomeMotif.BAYOU -> {
            hill(-h * 0.02f, 0.35f, ground.copy(alpha = 0.4f))
            repeat(5) { i ->
                val cx = w * (0.12f + i * 0.19f)
                val r = h * (0.02f + (i % 3) * 0.016f)
                drawCircle(accent.copy(alpha = 0.55f), r, Offset(cx, horizon - h * (0.10f + (i % 4) * 0.06f)))
                drawCircle(Color.White.copy(alpha = 0.45f), r, Offset(cx, horizon - h * (0.10f + (i % 4) * 0.06f)), style = Stroke(width = 2f))
            }
            repeat(4) { i ->
                val x = w * (0.20f + i * 0.22f)
                drawLine(groundDeep.copy(alpha = 0.9f), Offset(x, baseY), Offset(x - w * 0.01f, baseY - h * 0.16f), 4f)
                drawCircle(accent.copy(alpha = 0.8f), h * 0.018f, Offset(x - w * 0.01f, baseY - h * 0.17f))
            }
            hill(h * 0.05f, 0.92f, ground)
        }
        BiomeMotif.DUNE -> {
            sparkle(w * 0.74f, horizon - h * 0.24f, h * 0.10f, GoldCoin.copy(alpha = 0.85f), 0.9f)
            hill(h * 0.02f, 0.45f, ground.copy(alpha = 0.45f))
            hill(h * 0.075f, 0.85f, ground)
            repeat(3) { i ->
                val path = Path().apply {
                    moveTo(0f, baseY + h * (0.10f + i * 0.05f))
                    quadraticTo(w * 0.5f, baseY - h * (0.06f - i * 0.03f), w, baseY + h * (0.13f + i * 0.04f))
                }
                drawPath(path, groundDeep.copy(alpha = 0.35f), style = Stroke(width = 3f))
            }
        }
        BiomeMotif.COMET -> {
            peak(w * 0.30f, w * 0.60f, h * 0.52f, groundDeep.copy(alpha = 0.65f))
            repeat(14) { i ->
                sparkle(((i * 41) % 100) / 100f * w, ((i * 23) % 55) / 100f * h, h * 0.0045f, Color.White, 0.55f)
            }
            val tail = Path().apply {
                moveTo(w * 0.72f, h * 0.16f)
                lineTo(w * 0.98f, h * 0.28f)
            }
            drawPath(
                path = tail,
                brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.9f), Color.Transparent)),
                style = Stroke(width = h * 0.02f, cap = StrokeCap.Round)
            )
            sparkle(w * 0.72f, h * 0.16f, h * 0.028f, accent, 0.95f)
            hill(h * 0.03f, 0.9f, ground)
        }
    }
}
