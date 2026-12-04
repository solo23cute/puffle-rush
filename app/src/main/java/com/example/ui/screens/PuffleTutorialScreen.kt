package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GamePrimaryButton
import com.example.ui.components.MicroLabel
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrism
import kotlin.math.abs

private data class TutorialStep(val title: String, val body: String, val arrow: String)

private val tutorialSteps = listOf(
    TutorialStep("Swipe Left", "Move to the left lane.", "←"),
    TutorialStep("Swipe Right", "Move to the right lane.", "→"),
    TutorialStep("Swipe Up", "Jump over rocks, spikes and obstacles.", "↑"),
    TutorialStep("Collect Coins", "Coins unlock new Puffles and upgrades.", ""),
    TutorialStep("Fill Your Boost Meter", "Collect coins to charge your Boost.", ""),
    TutorialStep("Tap BOOST", "Get a speed burst and grab more coins.", "")
)

/**
 * Full-screen first-run tutorial. Large targets, one idea per page, and a Skip control so it can
 * never get in the way; the last page starts the run.
 */
@Composable
fun PuffleTutorialScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(0) }
    val lastStep = tutorialSteps.lastIndex + 1
    val motion = rememberInfiniteTransition(label = "tutorialMotion")
    val wave by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "wave"
    )
    val hand by motion.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "hand"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF111B33), Color(0xFF1E2C52), Color(0xFF0A1020))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MicroLabel("PUFFLE RUSH", color = Color(0xFFFDE047))
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("tutorial_skip")
                ) {
                    Text("Skip", style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.85f))
                }
            }

            Spacer(Modifier.height(6.dp))

            if (step == lastStep) {
                FinalTutorialPage(wave = wave)
            } else {
                TutorialStepPage(step = step, wave = wave, hand = hand)
            }

            Spacer(Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                for (index in 0..lastStep) {
                    Box(
                        modifier = Modifier
                            .size(if (index == step) 20.dp else 9.dp, 9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (index == step) Color(0xFFFDE047) else Color.White.copy(alpha = 0.28f))
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            GamePrimaryButton(
                text = if (step == lastStep) "▶ START RUN" else "NEXT",
                onClick = {
                    if (step == lastStep) onFinish() else step += 1
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(if (step == lastStep) "tutorial_start" else "tutorial_next"),
                height = 62.dp
            )

            Text(
                text = "Swipe ← → to move · swipe ↑ to jump",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun TutorialStepPage(step: Int, wave: Float, hand: Float) {
    val info = tutorialSteps[step]
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = info.title,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Text(
            text = info.body,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.82f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, start = 8.dp, end = 8.dp)
        )
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0B1224)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val puffBlue = Color(0xFF3B82F6)
                val puffLight = Color(0xFFBFDBFE)
                when (step) {
                    0, 1 -> {
                        for (lane in -1..1) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.10f),
                                topLeft = Offset(cx + lane * 68f - 2f, 24f),
                                size = Size(4f, size.height - 48f),
                                cornerRadius = CornerRadius(2f)
                            )
                        }
                        val shuffle = if (step == 0) -hand * 52f else hand * 52f
                        drawCircle(puffBlue, 34f, Offset(cx + shuffle, cy + 18f))
                        drawCircle(puffLight, 12f, Offset(cx + shuffle - 9f, cy + 8f))
                        drawCircle(puffLight, 12f, Offset(cx + shuffle + 9f, cy + 8f))
                    }
                    2 -> {
                        drawRect(
                            color = Color(0xFF64748B),
                            topLeft = Offset(cx - 42f, cy + 44f),
                            size = Size(84f, 34f)
                        )
                        drawCircle(puffBlue, 34f, Offset(cx, cy + 18f - wave * 78f))
                        drawCircle(puffLight, 12f, Offset(cx - 9f, cy + 8f - wave * 78f))
                        drawCircle(puffLight, 12f, Offset(cx + 9f, cy + 8f - wave * 78f))
                    }
                    3 -> {
                        repeat(3) { index ->
                            val bob = abs(wave - 0.5f) * 34f
                            val x = cx + (index - 1) * 58f
                            drawCircle(GoldCoin, 21f, Offset(x, cy - bob))
                            drawCircle(Color(0xFFFDE68A), 8f, Offset(x - 6f, cy - 6f - bob))
                        }
                    }
                    4 -> {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.12f),
                            topLeft = Offset(cx - 108f, cy - 12f),
                            size = Size(216f, 24f),
                            cornerRadius = CornerRadius(12f)
                        )
                        drawRoundRect(
                            color = Color(0xFFFDE047),
                            topLeft = Offset(cx - 108f, cy - 12f),
                            size = Size(216f * (0.2f + wave * 0.8f), 24f),
                            cornerRadius = CornerRadius(12f)
                        )
                    }
                    else -> {
                        drawCircle(VioletPrism.copy(alpha = 0.18f), 72f + wave * 12f, Offset(cx, cy))
                        drawCircle(Color(0xFFFDE047).copy(alpha = 0.22f), 58f + wave * 8f, Offset(cx, cy))
                        drawCircle(GoldCoin, 48f, Offset(cx, cy))
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.92f),
                            topLeft = Offset(cx - 30f, cy - 6f),
                            size = Size(60f, 12f),
                            cornerRadius = CornerRadius(6f)
                        )
                    }
                }
                val handX = cx + if (step <= 1) hand * 66f else 0f
                val handY = cy + if (step == 2) 74f - wave * 34f else 46f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = Offset(handX - 9f, handY),
                    size = Size(18f, 34f),
                    cornerRadius = CornerRadius(9f)
                )
            }
            if (info.arrow.isNotEmpty()) {
                Text(
                    text = info.arrow,
                    fontSize = 76.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                )
            }
            if (step == 5) {
                Text(
                    text = "BOOST",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF10131F)
                )
            }
        }
    }
}

@Composable
private fun FinalTutorialPage(wave: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "You're Ready!",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0B1224)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(CyanPulse.copy(alpha = 0.20f), 76f + wave * 12f, Offset(cx, cy))
                drawCircle(GoldCoin, 52f, Offset(cx, cy))
                val r = 26f
                for (index in 0 until 10) {
                    val angle = -1.5707964f + index * 0.62831855f
                    val radius = if (index % 2 == 0) r else r * 0.45f
                    val x = cx + kotlin.math.cos(angle) * radius
                    val y = cy + kotlin.math.sin(angle) * radius
                    if (index == 0) {
                        // Star path kept simple: a ring of dots reads as a celebration badge.
                    }
                    drawCircle(Color.White.copy(alpha = 0.9f), 4f, Offset(x, y))
                }
            }
        }
        Text(
            text = "Run, collect coins, unlock Puffles, and beat your high score!",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.82f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp, start = 8.dp, end = 8.dp)
        )
    }
}
