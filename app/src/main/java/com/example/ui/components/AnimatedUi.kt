package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AuroraDeepBg
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** The colours that travel around every animated frame and title. */
val AuroraCycle: List<Color> = listOf(CyanPulse, VioletPrism, CoralPop, MintGlow, GoldCoin, CyanPulse)

private const val TAU = (2.0 * PI).toFloat()

/**
 * Living aurora background: drifting colour blooms plus rising sparkles. Purely decorative and
 * cheap (one Canvas), so it can sit behind a whole screen.
 */
@Composable
fun AuroraBackdrop(
    modifier: Modifier = Modifier,
    baseColor: Color = AuroraDeepBg,
    content: @Composable BoxScope.() -> Unit
) {
    val phase by rememberInfiniteTransition(label = "aurora_backdrop").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 18_000, easing = LinearEasing)),
        label = "aurora_backdrop_phase"
    )
    Box(modifier = modifier.fillMaxSize().background(baseColor)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            fun bloom(cx: Float, cy: Float, radius: Float, color: Color) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.50f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = radius
                    ),
                    radius = radius,
                    center = Offset(cx, cy)
                )
            }

            bloom(w * (0.25f + 0.12f * sin(phase * TAU)), h * 0.14f, w * 0.90f, VioletPrism)
            bloom(w * (0.84f + 0.10f * sin(phase * TAU + 2.1f)), h * 0.36f, w * 0.70f, CyanPulse)
            bloom(w * (0.32f + 0.16f * sin(phase * TAU + 4.2f)), h * 0.90f, w * 0.95f, CoralPop)
            bloom(w * (0.68f + 0.10f * sin(phase * TAU + 5.4f)), h * 0.68f, w * 0.60f, MintGlow)

            repeat(28) { i ->
                val column = ((i * 37 + 11) % 100) / 100f
                val speed = 0.35f + (i % 6) * 0.09f
                val rise = (phase * speed * 4f + i * 0.137f) % 1f
                val twinkle = 0.18f + 0.72f * abs(sin((phase * 6.5f + i * 0.5f) * TAU))
                val radius = (1.1f + (i % 3) * 0.8f) * density
                drawCircle(
                    color = Color.White.copy(alpha = twinkle),
                    radius = radius,
                    center = Offset(column * w, h * (1f - rise))
                )
            }
        }
        content()
    }
}

/** A slow light sweep that travels around a rounded frame, plus a soft matching glow. */
fun Modifier.auroraFrame(
    cornerRadius: Dp = 20.dp,
    strokeWidth: Dp = 1.6.dp,
    colors: List<Color> = AuroraCycle,
    sweepMillis: Int = 5_200
): Modifier = composed {
    val phase by rememberInfiniteTransition(label = "aurora_frame").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = sweepMillis, easing = LinearEasing)),
        label = "aurora_frame_phase"
    )
    drawWithContent {
        drawContent()
        val radius = cornerRadius.toPx()
        val band = size.width * 1.4f
        val startX = -band + phase * (size.width + band * 2f)
        val brush = Brush.linearGradient(
            colors = colors,
            start = Offset(startX, 0f),
            end = Offset(startX + band, size.height)
        )
        drawRoundRect(
            brush = brush,
            cornerRadius = CornerRadius(radius),
            style = Stroke(width = strokeWidth.toPx() * 2.4f),
            alpha = 0.22f
        )
        drawRoundRect(
            brush = brush,
            cornerRadius = CornerRadius(radius),
            style = Stroke(width = strokeWidth.toPx())
        )
    }
}

/** Fades, lifts and scales a block into place; give each sibling a higher [index] to stagger it. */
@Composable
fun Modifier.revealOnEnter(
    entered: Boolean,
    index: Int = 0,
    distance: Dp = 22.dp,
    durationMillis: Int = 520
): Modifier {
    val progress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(
            durationMillis = durationMillis,
            delayMillis = index * 85,
            easing = FastOutSlowInEasing
        ),
        label = "reveal_$index"
    )
    return graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * distance.toPx()
        val scale = 0.96f + 0.04f * progress
        scaleX = scale
        scaleY = scale
    }
}

/** Gentle idle float, used for mascots. */
@Composable
fun Modifier.idleBob(amplitude: Dp = 8.dp, periodMillis: Int = 2_600, tiltDegrees: Float = 2.2f): Modifier {
    val phase by rememberInfiniteTransition(label = "idle_bob").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = periodMillis, easing = LinearEasing)),
        label = "idle_bob_phase"
    )
    return graphicsLayer {
        translationY = sin(phase * TAU) * amplitude.toPx()
        rotationZ = sin(phase * TAU + 0.8f) * tiltDegrees
    }
}

/** Animated gradient brush for headline text. */
@Composable
fun rememberAuroraBrush(speedMillis: Int = 4_200): Brush {
    val phase by rememberInfiniteTransition(label = "aurora_brush").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = speedMillis, easing = LinearEasing)),
        label = "aurora_brush_phase"
    )
    val shift = -260f + phase * 980f
    return Brush.linearGradient(
        colors = AuroraCycle,
        start = Offset(shift, 0f),
        end = Offset(shift + 640f, 380f)
    )
}

/** Press-to-squash feedback for any interactive surface. */
@Composable
fun Modifier.pressScale(interaction: MutableInteractionSource, pressedScale: Float = 0.955f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 900f),
        label = "press_scale"
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Primary call-to-action: springs when pressed and carries a periodic light sweep across the
 * button face, so the main action always reads as alive.
 */
@Composable
fun SpringyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    shape: Shape = RoundedCornerShape(18.dp),
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    shimmer: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "button_press"
    )
    val sweep by rememberInfiniteTransition(label = "button_sweep").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_600, delayMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "button_sweep_phase"
    )
    Box(modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            colors = colors,
            interactionSource = interaction,
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .drawWithContent {
                    drawContent()
                    if (shimmer && enabled) {
                        val band = size.width * 0.42f
                        val x = -band + sweep * (size.width + band * 2f)
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.26f),
                                    Color.Transparent
                                ),
                                start = Offset(x, 0f),
                                end = Offset(x + band, size.height)
                            )
                        )
                    }
                },
            content = content
        )
    }
}
