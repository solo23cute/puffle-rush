package com.example.ui.screens

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.viewmodel.PuffleViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val PLINKO_PREFS = "plinko_progress"
private const val KEY_CHERRY = "cherry_blossoms"

private fun readCherryBlossoms(ctx: android.content.Context): Long =
    ctx.getSharedPreferences(PLINKO_PREFS, android.content.Context.MODE_PRIVATE)
        .getLong(KEY_CHERRY, 0L)

private fun writeCherryBlossoms(ctx: android.content.Context, value: Long) {
    ctx.getSharedPreferences(PLINKO_PREFS, android.content.Context.MODE_PRIVATE)
        .edit().putLong(KEY_CHERRY, value).apply()
}

private data class PlinkoSlot(
    val label: String,
    val color: Color,
    val reward: PlinkoReward
)

private sealed class PlinkoReward {
    data class CherryBlossoms(val amount: Int) : PlinkoReward()
    data class Coins(val amount: Long) : PlinkoReward()
    data object MysteryPuffle : PlinkoReward()
    data class SpeciesEgg(val speciesId: String) : PlinkoReward()
}

@Composable
fun PlinkoScreen(
    profile: UserProfile,
    viewModel: PuffleViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var cherryBlossoms by remember { mutableStateOf(readCherryBlossoms(context)) }
    val scope = rememberCoroutineScope()

    val rows = 8
    val slotCount = 9
    val slots = remember {
        listOf(
            PlinkoSlot("5 🌸", Color(0xFFFFB7C5), PlinkoReward.CherryBlossoms(5)),
            PlinkoSlot("10c", GoldCoin, PlinkoReward.Coins(10)),
            PlinkoSlot("3 🌸", Color(0xFFFFB7C5), PlinkoReward.CherryBlossoms(3)),
            PlinkoSlot("Mystery Puffle", Color(0xFFA78BFA), PlinkoReward.MysteryPuffle),
            PlinkoSlot("20 🌸", Color(0xFFFF6B9D), PlinkoReward.CherryBlossoms(20)),
            PlinkoSlot("Species Egg", MintGlow, PlinkoReward.SpeciesEgg("frost_puffle")),
            PlinkoSlot("8 🌸", Color(0xFFFFB7C5), PlinkoReward.CherryBlossoms(8)),
            PlinkoSlot("15c", GoldCoin, PlinkoReward.Coins(15)),
            PlinkoSlot("2 🌸", Color(0xFFFFB7C5), PlinkoReward.CherryBlossoms(2))
        )
    }

    // Ball animation state
    var dropping by remember { mutableStateOf(false) }
    var ballRow by remember { mutableIntStateOf(0) }
    var ballCol by remember { mutableIntStateOf(4) } // center
    var lastResult by remember { mutableStateOf<String?>(null) }
    val ballY = remember { Animatable(0f) }

    fun dropBall() {
        if (dropping) return
        dropping = true
        lastResult = null
        scope.launch {
            ballRow = 0
            ballCol = 4
            ballY.snapTo(0f)
            // descend rows
            for (r in 1..rows) {
                delay(180)
                // random left/right
                ballCol = (ballCol + if (kotlin.random.Random.nextBoolean()) 1 else 0).coerceIn(0, slotCount - 1)
                // keep within plausible range
                ballRow = r
                ballY.animateTo(r.toFloat(), tween(160))
            }
            delay(120)
            val slotIndex = ballCol.coerceIn(0, slotCount - 1)
            val slot = slots[slotIndex]
            // award
            when (val r = slot.reward) {
                is PlinkoReward.CherryBlossoms -> {
                    cherryBlossoms += r.amount
                    writeCherryBlossoms(context, cherryBlossoms)
                    lastResult = "You won ${r.amount} Cherry Blossoms! 🌸"
                }
                is PlinkoReward.Coins -> {
                    viewModel.completeQuestReward(
                        profile = profile,
                        questTitle = "Plinko",
                        rewardCoins = r.amount,
                        rewardRp = 0L,
                        rewardEggSpeciesId = null
                    )
                    lastResult = "You won ${r.amount} Coins! 🪙"
                }
                PlinkoReward.MysteryPuffle -> {
                    viewModel.rollCapsuleUnlockPet(profile, coinCost = 0L)
                    lastResult = "Mystery Puffle roll! 🎉"
                }
                is PlinkoReward.SpeciesEgg -> {
                    viewModel.buySpeciesEgg(profile, r.speciesId)
                    lastResult = "Species Egg! 🥚"
                }
            }
            delay(600)
            dropping = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1030))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("← Back", color = Color.White) }
            Text("Plinko", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            Surface(color = Color(0xFFFFB7C5).copy(alpha = 0.25f), shape = RoundedCornerShape(50)) {
                Text(
                    text = "🌸 $cherryBlossoms",
                    color = Color(0xFFFFB7C5),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pegRadius = 6f
                val rowSpacing = h / (rows + 2)
                val colSpacing = w / (slotCount + 1)
                // draw pegs
                for (r in 0 until rows) {
                    val colsInRow = r + 2
                    val startX = (w - (colsInRow - 1) * colSpacing) / 2f
                    for (c in 0 until colsInRow) {
                        val x = startX + c * colSpacing
                        val y = (r + 1) * rowSpacing
                        drawCircle(color = Color.White.copy(alpha = 0.7f), radius = pegRadius, center = Offset(x, y))
                    }
                }
                // draw ball
                if (dropping || ballRow > 0) {
                    val r = ballRow.toFloat()
                    val colSpacing2 = w / (slotCount + 1)
                    // approximate x based on col
                    val x = (ballCol + 1) * colSpacing2
                    val y = r * rowSpacing + 20f
                    drawCircle(color = GoldCoin, radius = 12f, center = Offset(x, y))
                }
            }
        }

        // Slots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            slots.forEach { slot ->
                Surface(
                    color = slot.color.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .padding(horizontal = 2.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = slot.label,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        lastResult?.let {
            Text(it, color = MintGlow, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = { dropBall() },
            enabled = !dropping,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (dropping) "Dropping..." else "Drop Ball")
        }
    }
}
