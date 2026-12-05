package com.example.ui.screens.rollo

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.ArcadePowerUpType
import com.example.data.model.PetRecord
import com.example.data.model.PowerJuice
import com.example.data.model.PuffleState
import com.example.data.model.SanctuaryLevel
import com.example.data.model.SpecialEventType
import com.example.data.model.TimedPowerUpState
import com.example.data.model.TrailStyle
import com.example.data.model.UserProfile
import com.example.domain.GeneticsEngine
import com.example.ui.components.BurstStyle
import com.example.ui.components.ParticleBus
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism
import com.example.ui.viewmodel.CareAction
import kotlin.math.roundToInt

enum class CarouselSection(val label: String) {
    PUFFLES("Puffles"),
    WORLDS("Worlds"),
    TRAILS("Trails"),
    JUICES_CARE("Power & Care")
}

@Composable
fun RollerTopHud(
    runnerState: RunnerState,
    currentLevel: SanctuaryLevel,
    endlessLap: Int,
    distanceMeters: Long,
    levelStartMeters: Long,
    nextLevelGoalMeters: Long,
    score: Long,
    bestScore: Long,
    runCoins: Long,
    totalCoins: Long,
    timedPowerUps: TimedPowerUpState,
    activeEvent: SpecialEventType?,
    activeEventTimer: Float,
    shieldReady: Boolean,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val levelProgress = ((distanceMeters - levelStartMeters).toFloat() /
        (nextLevelGoalMeters - levelStartMeters).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Signature Roller Rush Cyan Pause Button + Biome Tag
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onTogglePause,
                    color = Color(0xFF22D3EE),
                    contentColor = Color(0xFF082F49),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(3.dp, Color.White),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(48.dp).testTag("rollo_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (runnerState == RunnerState.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = if (runnerState == RunnerState.PAUSED) "Resume run" else "Pause run",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Surface(
                    color = Color(0xFF091E3A).copy(alpha = 0.62f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(
                            text = if (endlessLap > 1) "Lv.${currentLevel.levelNumber} ${currentLevel.title} (x$endlessLap)"
                            else "Lv.${currentLevel.levelNumber} ${currentLevel.title}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                        if (runnerState == RunnerState.RUNNING) {
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier.width(105.dp).height(4.dp).clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF67E8F9),
                                trackColor = Color.White.copy(alpha = 0.25f)
                            )
                        }
                    }
                }
            }

            // Right: Bold Outlined Score + Crown Best + Purple Diamond Gems (matching screenshots)
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (runnerState == RunnerState.READY) "${bestScore}" else "${distanceMeters}m • $score",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        shadow = Shadow(color = Color(0xFF0A244D), offset = Offset(1.5f, 2f), blurRadius = 4f)
                    ),
                    color = Color.White
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFF091E3A).copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.EmojiEvents,
                                contentDescription = "Best Score",
                                tint = GoldCoin,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$bestScore",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFF2E1065).copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0xFFC084FC).copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(Color(0xFFA855F7), RoundedCornerShape(2.dp))
                                    .border(1.dp, Color.White, RoundedCornerShape(2.dp))
                            )
                            Text(
                                text = if (runnerState == RunnerState.RUNNING) "+$runCoins" else "$totalCoins",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Active Timed Power-Ups, Shield & Rare Special Events
        if (runnerState == RunnerState.RUNNING &&
            (timedPowerUps.timers.isNotEmpty() || activeEvent != null || shieldReady)
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                activeEvent?.let { ev ->
                    item(key = "ev") {
                        val evCol = Color(GeneticsEngine.parseHexSafe(ev.accentHex))
                        Surface(
                            color = evCol.copy(alpha = 0.28f),
                            border = BorderStroke(1.2.dp, evCol),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("active_event_hud")
                        ) {
                            Text(
                                text = "★ ${ev.label} ${"%.0f".format(activeEventTimer)}s",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                if (shieldReady) {
                    item(key = "shield") {
                        Surface(
                            color = Color(0xFF082F49).copy(alpha = 0.78f),
                            border = BorderStroke(1.2.dp, CyanPulse),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Slurp Shield Ready",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyanPulse,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                items(ArcadePowerUpType.entries.filter { timedPowerUps.isActive(it) }, key = { it.name }) { pType ->
                    val rem = timedPowerUps.remainingSeconds(pType)
                    val pCol = Color(GeneticsEngine.parseHexSafe(pType.accentHex))
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        border = BorderStroke(1.2.dp, pCol),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("timed_powerup_hud_${pType.name}")
                    ) {
                        Text(
                            text = "${pType.label.substringBefore(" ")} ${"%.1f".format(rem)}s",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = pCol,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceFingerRingOverlay(
    puffleCenterNormX: Float,
    puffleCenterNormY: Float,
    maxWidthPx: Float,
    maxHeightPx: Float
) {
    val infinite = rememberInfiniteTransition(label = "ring_pulse")
    val ringScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "ring_scale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        val cx = maxWidthPx * puffleCenterNormX
        val cy = maxHeightPx * puffleCenterNormY

        // Glowing white touch ring surrounding the Puffle exactly like the screenshots
        Box(
            modifier = Modifier
                .offset { IntOffset((cx - 72f).roundToInt(), (cy - 72f).roundToInt()) }
                .size(118.dp)
                .scale(ringScale)
                .border(BorderStroke(4.5.dp, Color.White.copy(alpha = 0.92f)), CircleShape)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 86.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Place finger here",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    shadow = Shadow(color = Color(0xFF0A244D), offset = Offset(0f, 3f), blurRadius = 6f)
                ),
                color = Color.White,
                modifier = Modifier.testTag("place_finger_prompt")
            )
            Text(
                text = "Drag left & right to steer • Tap or swipe up to jump",
                style = MaterialTheme.typography.labelMedium.copy(
                    shadow = Shadow(color = Color(0xFF0A244D), offset = Offset(0f, 2f), blurRadius = 4f)
                ),
                color = Color(0xFFE0F2FE)
            )
        }
    }
}

@Composable
fun RollerBottomActionBar(
    runnerState: RunnerState,
    hasDoubleBounce: Boolean,
    dashCooldown: Float,
    bonusRolls: Int,
    onJump: () -> Unit,
    onDash: () -> Unit,
    onBankRun: () -> Unit,
    onOpenSection: (CarouselSection) -> Unit,
    onOpenOracle: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (runnerState == RunnerState.RUNNING) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedButton(
                onClick = onBankRun,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFF091E3A).copy(alpha = 0.58f),
                    contentColor = Color.White
                ),
                modifier = Modifier.height(48.dp).testTag("rollo_bank_button")
            ) {
                Text("Bank Run", fontWeight = FontWeight.Bold)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDash,
                    enabled = dashCooldown <= 0f || bonusRolls > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VioletPrism.copy(alpha = 0.90f),
                        contentColor = Color.White
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier.height(54.dp).testTag("rollo_dash_button")
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = "Turbo Roll")
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = when {
                            dashCooldown <= 0f -> "TURBO"
                            bonusRolls > 0 -> "ROLL ($bonusRolls)"
                            else -> "${"%.1f".format(dashCooldown)}s"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onJump,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0EA5E9).copy(alpha = 0.92f),
                        contentColor = Color.White
                    ),
                    shape = CircleShape,
                    border = BorderStroke(2.dp, Color.White),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    modifier = Modifier.height(56.dp).testTag("rollo_jump_button")
                ) {
                    Icon(Icons.Filled.KeyboardDoubleArrowUp, contentDescription = "Jump")
                    Spacer(Modifier.width(4.dp))
                    Text(if (hasDoubleBounce) "JUMP x2" else "JUMP", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    } else if (runnerState == RunnerState.READY) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { onOpenSection(CarouselSection.PUFFLES) },
                color = Color(0xFF091E3A).copy(alpha = 0.78f),
                border = BorderStroke(1.5.dp, Color(0xFF67E8F9)),
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1.1f).height(48.dp).testTag("open_puffles_carousel_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Pets, contentDescription = "Puffles and Worlds", tint = Color(0xFF67E8F9), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Puffles & Worlds", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Surface(
                onClick = { onOpenSection(CarouselSection.JUICES_CARE) },
                color = Color(0xFF091E3A).copy(alpha = 0.78f),
                border = BorderStroke(1.5.dp, GoldCoin),
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f).height(48.dp).testTag("open_care_juices_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = "Power-Ups and Care", tint = GoldCoin, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Power & Care", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Surface(
                onClick = onOpenOracle,
                color = Color(0xFF2E1065).copy(alpha = 0.85f),
                border = BorderStroke(1.5.dp, Color(0xFFC084FC)),
                shape = CircleShape,
                modifier = Modifier.size(48.dp).testTag("rollo_open_oracle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Sprite Oracle", tint = GoldCoin, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun RollerPauseOrFinishDialog(
    runnerState: RunnerState,
    currentLevel: SanctuaryLevel,
    distanceMeters: Long,
    score: Long,
    lastLostPoints: Long,
    fellInWater: Boolean,
    coinsCollected: Long,
    levelsClearedInRun: Int,
    hungerGained: Long,
    hygieneGained: Long,
    happinessGained: Long,
    caughtCapsuleSpecies: List<String>,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenPuffles: () -> Unit,
    onOpenSanctuary: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF041124).copy(alpha = 0.62f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
            border = BorderStroke(2.dp, CyanPulse),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.padding(20.dp).widthIn(max = 390.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (runnerState == RunnerState.PAUSED) {
                        "Game Paused • Lv.${currentLevel.levelNumber}"
                    } else {
                        "Run Complete!"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )

                if (runnerState == RunnerState.FINISHED) {
                    if (lastLostPoints > 0L) {
                        Text(
                            text = if (fellInWater) {
                                "Ocean Splash! Lost -$lastLostPoints pts"
                            } else {
                                "Obstacle Hit! Lost -$lastLostPoints pts"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CoralPop
                        )
                    }
                    Text(
                        text = "Score: $score (${distanceMeters}m • $levelsClearedInRun Gates) • +${coinsCollected.coerceAtLeast(12L)} Gems",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldCoin,
                        textAlign = TextAlign.Center
                    )
                    if (hungerGained > 0 || hygieneGained > 0 || happinessGained > 0) {
                        Text(
                            text = "In-Run Care: +$hungerGained Hunger, +$hygieneGained Bath, +$happinessGained Joy",
                            style = MaterialTheme.typography.labelLarge,
                            color = MintGlow,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (caughtCapsuleSpecies.isNotEmpty()) {
                        val names = caughtCapsuleSpecies.distinct().joinToString { GameCatalog.getSpecies(it).name }
                        Text(
                            text = "CAPSULE UNLOCK: $names!",
                            style = MaterialTheme.typography.titleSmall,
                            color = VioletPrism,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Text(
                        text = "Exploring ${currentLevel.title} • ${distanceMeters}m • $score pts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (runnerState == RunnerState.PAUSED) {
                    Button(
                        onClick = onResume,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("resume_rollo_run_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Resume")
                        Spacer(Modifier.width(6.dp))
                        Text("Resume Run", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (runnerState == RunnerState.PAUSED) MaterialTheme.colorScheme.secondaryContainer else CyanPulse,
                        contentColor = if (runnerState == RunnerState.PAUSED) Color.White else Color(0xFF062536)
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_rollo_run_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Play Again")
                    Spacer(Modifier.width(6.dp))
                    Text(if (runnerState == RunnerState.PAUSED) "Restart Run" else "Roll Again!", fontWeight = FontWeight.ExtraBold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenPuffles,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Puffles & Trails", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenSanctuary,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("roll_to_sanctuary_button")
                    ) {
                        Text("Sanctuary", maxLines = 1)
                    }
                }
            }
        }
    }
}

/**
 * Screenshot #4-inspired Puffles, Worlds, Trails & Power-Ups/Care showcase dialog!
 */
@Composable
fun RollerCollectionModal(
    initialSection: CarouselSection,
    profile: UserProfile,
    pets: List<PetRecord>,
    activePet: PetRecord,
    puffleState: PuffleState,
    currentLevel: SanctuaryLevel,
    clearedLevels: Set<Int>,
    activeJuices: Set<PowerJuice>,
    selectedTrail: TrailStyle,
    onSelectLevel: (Int) -> Unit,
    onTogglePowerJuice: (PowerJuice) -> Unit,
    onSelectPet: (String) -> Unit,
    onSelectTrail: (TrailStyle) -> Unit,
    onCareAction: (PetRecord, CareAction) -> Unit,
    onCrackMysteryCapsule: () -> Unit,
    onDismiss: () -> Unit
) {
    var section by remember { mutableStateOf(initialSection) }
    var carouselIndex by remember(pets.size, activePet.id) {
        mutableIntStateOf(pets.indexOfFirst { it.id == activePet.id }.coerceAtLeast(0))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0077EC), Color(0xFF67E8F9), Color(0xFF0891B2))
                    )
                )
        ) {
            // Sunny 3D Floating Island Stage Backdrop (like Screenshot #4!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Ocean sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF2CE3F5), Color(0xFF0492C2)),
                        startY = h * 0.44f,
                        endY = h
                    ),
                    topLeft = Offset(0f, h * 0.44f),
                    size = Size(w, h * 0.56f)
                )
                // Distant cliff silhouette
                drawRect(
                    color = Color(0xFF93C5FD).copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.68f, h * 0.25f),
                    size = Size(w * 0.14f, h * 0.20f)
                )
                // Foreground grass island cliff pedestal
                val cliffPath = Path().apply {
                    moveTo(w * 0.08f, h * 0.62f)
                    lineTo(w * 0.92f, h * 0.62f)
                    lineTo(w * 0.85f, h * 0.84f)
                    lineTo(w * 0.15f, h * 0.84f)
                    close()
                }
                drawPath(cliffPath, Color(0xFF555E68))
                drawOval(
                    color = Color(0xFF67C446),
                    topLeft = Offset(w * 0.06f, h * 0.54f),
                    size = Size(w * 0.88f, h * 0.14f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header: < Back | Title | Purple Diamond Gem Pill
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onDismiss,
                            color = Color(0xFF22D3EE),
                            contentColor = Color(0xFF082F49),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(3.dp, Color.White),
                            modifier = Modifier.size(48.dp).testTag("close_carousel_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Game")
                            }
                        }

                        Text(
                            text = section.label,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                shadow = Shadow(color = Color(0xFF082F49), offset = Offset(0f, 3f), blurRadius = 6f)
                            ),
                            color = Color.White
                        )

                        Surface(
                            color = Color(0xFF2E1065).copy(alpha = 0.78f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, Color(0xFFC084FC))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color(0xFFA855F7), RoundedCornerShape(2.dp))
                                        .border(1.dp, Color.White, RoundedCornerShape(2.dp))
                                )
                                Text(
                                    text = "${profile.coins}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(CarouselSection.entries) { item ->
                            FilterChip(
                                selected = section == item,
                                onClick = {
                                    SoundEngine.play(SoundEffect.UI_CLICK)
                                    section = item
                                },
                                label = { Text(item.label, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }

                // Body by Section
                when (section) {
                    CarouselSection.PUFFLES -> {
                        val shownPet = pets.getOrNull(carouselIndex) ?: activePet
                        val isEquipped = shownPet.id == activePet.id

                        Column(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_CLICK)
                                        carouselIndex = if (carouselIndex > 0) carouselIndex - 1 else (pets.size - 1).coerceAtLeast(0)
                                    },
                                    color = Color(0xFF22D3EE),
                                    contentColor = Color(0xFF082F49),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(3.dp, Color.White),
                                    modifier = Modifier.size(52.dp).testTag("carousel_prev_puffle")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Puffle")
                                    }
                                }

                                PuffleAvatarCanvas(
                                    pet = shownPet,
                                    modifier = Modifier.size(190.dp)
                                )

                                Surface(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_CLICK)
                                        carouselIndex = if (carouselIndex < pets.size - 1) carouselIndex + 1 else 0
                                    },
                                    color = Color(0xFF22D3EE),
                                    contentColor = Color(0xFF082F49),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(3.dp, Color.White),
                                    modifier = Modifier.size(52.dp).testTag("carousel_next_puffle")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Puffle")
                                    }
                                }
                            }

                            Text(
                                text = shownPet.name,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    shadow = Shadow(color = Color(0xFF082F49), offset = Offset(0f, 2f), blurRadius = 5f)
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "${GameCatalog.getSpecies(shownPet.speciesId).name} • Lv.${shownPet.level} • ${carouselIndex + 1} / ${pets.size} (Unlocked ${profile.unlockedSpecies.size}/${GameCatalog.speciesList.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFE0F2FE)
                            )
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(shownPet.abilityEnums) { ab ->
                                    Surface(
                                        color = Color(0xFF091E3A).copy(alpha = 0.72f),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, Color(0xFF67E8F9))
                                    ) {
                                        Text(
                                            text = ab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    SoundEngine.playSpeciesVoice(shownPet.speciesId)
                                    onSelectPet(shownPet.id)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEquipped) MintGlow else Color(0xFF22D3EE),
                                    contentColor = Color(0xFF082F49)
                                ),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("rollo_pet_${shownPet.id}")
                            ) {
                                Text(
                                    text = if (isEquipped) "Equipped — Ready to Roll!" else "Select ${shownPet.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Button(
                                onClick = {
                                    SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                                    ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.5f, 0.45f)
                                    onCrackMysteryCapsule()
                                },
                                enabled = profile.coins >= 100L,
                                colors = ButtonDefaults.buttonColors(containerColor = VioletPrism, contentColor = Color.White),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("rollo_crack_capsule_button")
                            ) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = "Unlock Puffle Capsule")
                                Spacer(Modifier.width(8.dp))
                                Text("Unlock New Puffle Capsule (100c)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    CarouselSection.WORLDS -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(GameCatalog.sanctuaryLevels, key = { it.levelNumber }) { lvl ->
                                val selected = lvl.levelNumber == currentLevel.levelNumber
                                val cleared = lvl.levelNumber in clearedLevels
                                Card(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                                        onSelectLevel(lvl.levelNumber)
                                        onDismiss()
                                    },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) Color(0xFF0E7490) else Color(0xFF091E3A).copy(alpha = 0.84f)
                                    ),
                                    border = BorderStroke(1.5.dp, if (selected) Color.White else Color(0xFF38BDF8).copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth().testTag("rollo_level_chip_${lvl.levelNumber}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Level ${lvl.levelNumber}: ${lvl.title}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "${lvl.subtitle} • Goal ${lvl.goalMeters}m • +${lvl.rewardCoins}c",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFBAE6FD)
                                            )
                                        }
                                        if (cleared) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = "Cleared", tint = MintGlow)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CarouselSection.TRAILS -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(TrailStyle.entries, key = { it.name }) { trail ->
                                val active = trail == selectedTrail
                                val owned = trail.coinCost == 0L || trail.wardrobeId in profile.unlockedOutfits
                                val col = Color(GeneticsEngine.parseHexSafe(trail.colorHexes.first()))
                                Card(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_CLICK)
                                        onSelectTrail(trail)
                                    },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (active) Color(0xFF0E7490) else Color(0xFF091E3A).copy(alpha = 0.84f)
                                    ),
                                    border = BorderStroke(1.5.dp, if (active) Color.White else col.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth().testTag("trail_card_${trail.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(trail.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text(trail.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFBAE6FD))
                                        }
                                        Surface(
                                            color = if (active) MintGlow else col,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = when {
                                                    active -> "Equipped"
                                                    owned -> "Equip"
                                                    else -> "${trail.coinCost}c"
                                                },
                                                color = Color(0xFF082F49),
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelLarge,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CarouselSection.JUICES_CARE -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF091E3A).copy(alpha = 0.88f)),
                                    border = BorderStroke(1.dp, Color(0xFF38BDF8))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Care for ${activePet.name} (${puffleState.moodLabel} ${puffleState.overallWellbeing}%)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CarePillButton("Food ${puffleState.hunger}%", CoralPop, Icons.Filled.Restaurant, "rollo_care_feed", Modifier.weight(1f)) {
                                                SoundEngine.play(SoundEffect.CARE_FEED)
                                                onCareAction(activePet, CareAction.FEED)
                                            }
                                            CarePillButton("Bath ${puffleState.hygiene}%", CyanPulse, Icons.Filled.WaterDrop, "rollo_care_clean", Modifier.weight(1f)) {
                                                SoundEngine.play(SoundEffect.CARE_BATH)
                                                onCareAction(activePet, CareAction.CLEAN)
                                            }
                                            CarePillButton("Fun ${puffleState.happiness}%", MintGlow, Icons.Filled.Favorite, "rollo_care_play", Modifier.weight(1f)) {
                                                SoundEngine.play(SoundEffect.CARE_PLAY)
                                                onCareAction(activePet, CareAction.PLAY)
                                            }
                                        }
                                    }
                                }
                            }
                            items(PowerJuice.entries, key = { it.name }) { juice ->
                                val active = juice in activeJuices
                                val jColor = Color(GeneticsEngine.parseHexSafe(juice.accentHex))
                                Card(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                                        onTogglePowerJuice(juice)
                                    },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (active) jColor.copy(alpha = 0.25f) else Color(0xFF091E3A).copy(alpha = 0.86f)
                                    ),
                                    border = BorderStroke(1.5.dp, if (active) jColor else Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth().testTag("rollo_juice_${juice.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(juice.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text(juice.shortEffect, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE0F2FE))
                                        }
                                        Text(
                                            text = if (active) "ACTIVE" else "EQUIP",
                                            color = if (active) jColor else Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CarePillButton(
    label: String,
    accent: Color,
    icon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = accent.copy(alpha = 0.22f),
        border = BorderStroke(1.2.dp, accent),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(50.dp).testTag(tag)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
        }
    }
}
