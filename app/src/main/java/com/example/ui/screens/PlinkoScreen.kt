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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.viewmodel.PuffleViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PlinkoSlot(
    val label: String,
    val color: Color,
    val reward: PlinkoReward
)

private const val PLINKO_PREFS = "plinko_progress"
private const val KEY_DROP_COUNTER = "drop_counter"

private sealed class PlinkoReward {
    data class CherryBlossoms(val amount: Int) : PlinkoReward()
    data object MysteryPuffle : PlinkoReward()
    data class SpeciesEgg(val speciesId: String) : PlinkoReward()
}

@Composable
fun PlinkoScreen(
    profile: UserProfile,
    viewModel: PuffleViewModel,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val rows = 8
    val slotCount = 9
    val slots = remember {
        listOf(
            PlinkoSlot("5 🌸", Color(0xFFFFB7C5), PlinkoReward.CherryBlossoms(5)),
            PlinkoSlot("10 🌸", GoldCoin, PlinkoReward.CherryBlossoms(10)),
            PlinkoSlot("3 🌸", Color(0xFFFFB7C5), PlinkoReward.CherryBlossoms(3)),
            PlinkoSlot("Mystery Puffle", Color(0xFFA78BFA), PlinkoReward.MysteryPuffle),
            PlinkoSlot("20 🌸", Color(0xFFFF6B9D), PlinkoReward.CherryBlossoms(20)),
            PlinkoSlot("Species Egg", MintGlow, PlinkoReward.SpeciesEgg("frost_puffle")),
            PlinkoSlot("8 🌸", Color(0xFFFFB7C5), PlinkoReward.CherryBlossoms(8)),
            PlinkoSlot("15 🌸", GoldCoin, PlinkoReward.CherryBlossoms(15)),
            PlinkoSlot("2 🌸", Color(0xFFFFB7C5), PlinkoReward.CherryBlossoms(2))
        )
    }

    // Ball descent state: gap index at current row (0..row), final 0..rows (= slot index)
    var dropping by remember { mutableStateOf(false) }
    var ballRow by remember { mutableIntStateOf(0) }   // 0..rows
    var ballGap by remember { mutableIntStateOf(0) }    // gap index within row
    var lastResult by remember { mutableStateOf<String?>(null) }
    // Deterministic gating: a free pet/egg is granted every 4th drop.
    var dropCount by remember { mutableIntStateOf(0) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var freeDropCounter by remember { mutableIntStateOf(
        ctx.getSharedPreferences(PLINKO_PREFS, android.content.Context.MODE_PRIVATE)
            .getInt(KEY_DROP_COUNTER, 0)
    ) }
    val ballY = remember { Animatable(0f) }
    val ballX = remember { Animatable(0.5f) } // normalized 0..1

    fun gapX(row: Int, gap: Int, width: Float): Float {
        // pegs in this row: row+2, spanning (row+1)*pegSpacing centered
        val pegSpacing = width / slotCount
        val startX = (width - (row + 1) * pegSpacing) / 2f
        return startX + (gap + 0.5f) * pegSpacing
    }

    fun dropBall() {
        if (dropping) return
        dropping = true
        lastResult = null
        scope.launch {
            ballRow = 0
            ballGap = 0
            ballY.snapTo(0f)
            ballX.snapTo(gapX(0, 0, 1f)) // placeholder; will fix in canvas using width
            // We'll store normalized positions instead; recompute in canvas via row/gap
            for (r in 1..rows) {
                delay(180)
                // binary tree: gap either stays or +1
                ballGap = ballGap + if (kotlin.random.Random.nextBoolean()) 1 else 0
                ballGap = ballGap.coerceIn(0, r)
                ballRow = r
                ballY.animateTo(r.toFloat(), tween(160))
            }
            delay(120)
            dropCount++
            freeDropCounter++
            ctx.getSharedPreferences(PLINKO_PREFS, android.content.Context.MODE_PRIVATE)
                .edit().putInt(KEY_DROP_COUNTER, freeDropCounter).apply()
            val slotIndex = ballGap.coerceIn(0, slotCount - 1)
            val slot = slots[slotIndex]
            when (val r = slot.reward) {
                is PlinkoReward.CherryBlossoms -> {
                    viewModel.completeQuestReward(
                        profile = profile,
                        questTitle = "Plinko",
                        rewardCoins = r.amount.toLong(),
                        rewardRp = 0L,
                        rewardEggSpeciesId = null
                    )
                    lastResult = "You won ${r.amount} 🌸!"
                }
                PlinkoReward.MysteryPuffle -> {
                    if (PlinkoRules.shouldGrantFreeReward(freeDropCounter)) {
                        viewModel.rollCapsuleUnlockPet(profile, coinCost = 0L)
                        lastResult = "Mystery Puffle roll! (every 4th drop) 🎉"
                    } else {
                        viewModel.completeQuestReward(profile, "Plinko", 5L, 0L, null)
                        lastResult = "Consolation: 5 🌸 (free reward every 4th drop)"
                    }
                }
                is PlinkoReward.SpeciesEgg -> {
                    if (PlinkoRules.shouldGrantFreeReward(freeDropCounter)) {
                        viewModel.grantPlinkoEgg(profile, r.speciesId)
                        lastResult = "Species Egg! (every 4th drop) 🥚"
                    } else {
                        viewModel.completeQuestReward(profile, "Plinko", 5L, 0L, null)
                        lastResult = "Consolation: 5 🌸 (free reward every 4th drop)"
                    }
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
                    text = "🌸 ${profile.coins}",
                    color = Color(0xFFFFB7C5),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pegRadius = 5f
                val rowSpacing = h / (rows + 2)
                val pegSpacing = w / slotCount
                // draw pegs
                for (r in 0 until rows) {
                    val pegCount = r + 2
                    val startX = (w - (pegCount - 1) * pegSpacing) / 2f
                    for (i in 0 until pegCount) {
                        val x = startX + i * pegSpacing
                        val y = (r + 1) * rowSpacing
                        drawCircle(color = Color.White.copy(alpha = 0.7f), radius = pegRadius, center = Offset(x, y))
                    }
                }
                // draw ball aligned to current gap
                if (dropping || ballRow > 0) {
                    val r = ballRow
                    val pegCount = r + 2
                    val startX = (w - (pegCount - 1) * pegSpacing) / 2f
                    // gap g between peg g and g+1
                    val x = startX + ballGap * pegSpacing + pegSpacing / 2f
                    val y = (r + 1) * rowSpacing + 4f
                    drawCircle(color = GoldCoin, radius = 11f, center = Offset(x, y))
                }
            }
        }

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

        Text(
            "Free pet/egg reward every 4th drop.",
            color = Color(0xFF94A3B8),
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = { dropBall() },
            enabled = !dropping,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (dropping) "Dropping..." else "Drop Ball")
        }

        Spacer(Modifier.height(8.dp))
        Text("Spend 🌸", style = MaterialTheme.typography.titleSmall, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = { viewModel.buySpeciesEgg(profile, "frost_puffle") },
            enabled = profile.coins >= 50L,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buy Frost Puffle Egg (50 🌸)")
        }
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = { viewModel.rollCapsuleUnlockPet(profile, coinCost = 100L) },
            enabled = profile.coins >= 100L,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buy Mystery Pet Capsule (100 🌸)")
        }
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = { viewModel.buyResearchPoints(profile, 25L, 75L) },
            enabled = profile.coins >= 75L,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buy 25 RP (75 🌸)")
        }
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = { viewModel.unlockCosmetic(profile, "acc_sparkle_trail", 150L) },
            enabled = profile.coins >= 150L,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Unlock Sparkle Trail (150 🌸)")
        }
    }
}
