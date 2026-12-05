package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.PetRecord
import com.example.data.model.PowerJuice
import com.example.ui.model.PuffleState
import com.example.data.model.SanctuaryLevel
import com.example.data.model.UserProfile
import com.example.domain.DailyModifier
import com.example.domain.GeneticsEngine
import com.example.domain.PowerUpKind
import com.example.domain.TrailStyle
import com.example.ui.components.BurstStyle
import com.example.ui.components.ParticleBus
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism
import com.example.ui.viewmodel.CareAction

@Composable
internal fun RolloHubCareAndUnlockStrip(
    profile: UserProfile,
    pets: List<PetRecord>,
    activePet: PetRecord,
    puffleState: PuffleState,
    petWellCaredFor: Boolean,
    currentLevel: SanctuaryLevel,
    clearedLevels: Set<Int>,
    activeJuices: Set<PowerJuice>,
    selectedTrail: TrailStyle,
    bestDistance: Long,
    onSelectLevel: (Int) -> Unit,
    onTogglePowerJuice: (PowerJuice) -> Unit,
    onSelectTrail: (TrailStyle) -> Unit,
    onSelectPet: (String) -> Unit,
    onCareAction: (PetRecord, CareAction) -> Unit,
    onCrackMysteryCapsule: () -> Unit,
    onEnterSanctuary: () -> Unit,
    onOpenShop: (() -> Unit)? = null,
    onOpenPlinko: (() -> Unit)? = null
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Switch Pet + Interlevel Sanctuary Portal + Capsule Unlock Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(pets, key = { it.id }) { pet ->
                        val selected = pet.id == activePet.id
                        Surface(
                            onClick = {
                                SoundEngine.playSpeciesVoice(pet.speciesId)
                                onSelectPet(pet.id)
                            },
                            color = if (selected) CyanPulse.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (selected) CyanPulse else Color.Transparent),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(48.dp).testTag("rollo_pet_${pet.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PuffleAvatarCanvas(pet = pet, modifier = Modifier.size(30.dp).clip(CircleShape))
                                Text(pet.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        SoundEngine.play(SoundEffect.DASH_BURST)
                        (onOpenShop ?: onEnterSanctuary)()
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("roll_to_sanctuary_button")
                ) {
                    if (onOpenShop != null) {
                        Icon(Icons.Filled.Storefront, contentDescription = "Open Puffle Shop", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Shop", maxLines = 1)
                    } else {
                        Icon(Icons.Filled.Pets, contentDescription = "Roll to Interlevel Sanctuary", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Levels", maxLines = 1)
                    }
                }

                if (onOpenPlinko != null) {
                    OutlinedButton(
                        onClick = {
                            SoundEngine.play(SoundEffect.DASH_BURST)
                            onOpenPlinko()
                        },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.height(48.dp).testTag("open_plinko_button")
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = "Open Plinko", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Plinko", maxLines = 1)
                    }
                }

                Button(
                    onClick = {
                        SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                        ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.78f, 0.22f)
                        onCrackMysteryCapsule()
                    },
                    enabled = profile.coins >= 100L,
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrism, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.height(48.dp).testTag("rollo_crack_capsule_button")
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = "Unlock Pet Capsule", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("100c", maxLines = 1)
                }
            }

            // Starting Biome Level Switcher (Endless progression starts from chosen Level)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(GameCatalog.sanctuaryLevels, key = { it.levelNumber }) { lvl ->
                    val selected = lvl.levelNumber == currentLevel.levelNumber
                    val cleared = lvl.levelNumber in clearedLevels
                    val lvlColor = Color(GeneticsEngine.parseHexSafe(lvl.hillTopHex))
                    FilterChip(
                        selected = selected,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            onSelectLevel(lvl.levelNumber)
                        },
                        leadingIcon = if (cleared) {
                            {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "Cleared",
                                    tint = MintGlow,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else null,
                        label = {
                            Text(
                                "Lv.${lvl.levelNumber} ${lvl.title}",
                                maxLines = 1,
                                color = if (selected) lvlColor else Color.Unspecified
                            )
                        },
                        modifier = Modifier.testTag("rollo_level_chip_${lvl.levelNumber}")
                    )
                }
            }

            // Shared Power Juices Bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Icon(
                        Icons.Filled.LocalDrink,
                        contentDescription = "Power Juices",
                        tint = GoldCoin,
                        modifier = Modifier.size(16.dp)
                    )
                }
                items(PowerJuice.entries, key = { it.name }) { juice ->
                    val active = juice in activeJuices
                    val jColor = Color(GeneticsEngine.parseHexSafe(juice.accentHex))
                    FilterChip(
                        selected = active,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            onTogglePowerJuice(juice)
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(jColor)
                            )
                        },
                        label = { Text(juice.label, maxLines = 1) },
                        modifier = Modifier.testTag("rollo_juice_${juice.name}")
                    )
                }
            }

            // Rolling Trail Style Picker
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TrailPreview(
                            trail = selectedTrail,
                            modifier = Modifier
                                .width(54.dp)
                                .height(16.dp)
                                .testTag("rollo_trail_preview")
                        )
                        Text(
                            "TRAILS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyanPulse
                        )
                    }
                }
                items(TrailStyle.entries, key = { it.name }) { trail ->
                    val active = trail == selectedTrail
                    val unlocked = trail.isUnlocked(bestDistance)
                    val trailColor = Color(GeneticsEngine.parseHexSafe(trail.colorHexes.first()))
                    FilterChip(
                        selected = active,
                        enabled = unlocked,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            onSelectTrail(trail)
                        },
                        leadingIcon = if (unlocked) {
                            {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(trailColor)
                                )
                            }
                        } else {
                            {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = "Unlocks at ${trail.unlockDistanceMeters}m",
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        },
                        label = {
                            Text(
                                if (unlocked) trail.label else "${trail.label} ${trail.unlockDistanceMeters}m",
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("rollo_trail_${trail.name}")
                    )
                }
            }

            // Live Care Meters & Quick Care Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniCarePill("Food ${puffleState.hunger}%", CoralPop, Icons.Filled.Restaurant, "rollo_care_feed", Modifier.weight(1f)) {
                    SoundEngine.play(SoundEffect.CARE_FEED)
                    ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.2f, 0.28f)
                    onCareAction(activePet, CareAction.FEED)
                }
                MiniCarePill("Bath ${puffleState.hygiene}%", CyanPulse, Icons.Filled.WaterDrop, "rollo_care_clean", Modifier.weight(1f)) {
                    SoundEngine.play(SoundEffect.CARE_BATH)
                    ParticleBus.emit(BurstStyle.FROST_BLAST, 0.5f, 0.28f)
                    onCareAction(activePet, CareAction.CLEAN)
                }
                MiniCarePill("Fun ${puffleState.happiness}%", MintGlow, Icons.Filled.Favorite, "rollo_care_play", Modifier.weight(1f)) {
                    SoundEngine.play(SoundEffect.CARE_PLAY)
                    ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.8f, 0.28f)
                    onCareAction(activePet, CareAction.PLAY)
                }
            }

            Text(
                text = if (petWellCaredFor) {
                    "Mood: ${puffleState.moodLabel} (${puffleState.overallWellbeing}%) • +28% Start Speed Bonus!"
                } else {
                    "Mood: ${puffleState.moodLabel} (${puffleState.overallWellbeing}%) • Tap Food / Bath / Fun to boost Speed!"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (petWellCaredFor) MintGlow else GoldCoin
            )
        }
    }
}

@Composable
private fun TrailPreview(trail: TrailStyle, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "${trail.label} trail preview"
        }
    ) {
        val colors = trail.colorHexes.map { Color(GeneticsEngine.parseHexSafe(it)) }
        colors.forEachIndexed { idx, color ->
            val fraction = (idx + 1f) / (colors.size + 1f)
            drawCircle(
                color = color,
                radius = size.height * (0.12f + 0.22f * fraction),
                center = Offset(size.width * fraction, size.height / 2f)
            )
        }
    }
}

@Composable
private fun MiniCarePill(
    label: String,
    accent: Color,
    icon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(48.dp).testTag(tag)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
        }
    }
}

/**
 * End-of-run breakdown: the four things a keeper earned this run plus whether the distance
 * beat the stored career record. Values come from the same [RolloProgress.RunRecord] that is saved.
 */
@Composable
internal fun RolloRunSummaryCard(summary: RolloRunSummary) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (summary.isNewBestDistance) GoldCoin.copy(alpha = 0.75f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth().testTag("rollo_run_summary")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "RUN SUMMARY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyanPulse
                )
                if (summary.isNewBestDistance) {
                    Surface(
                        color = GoldCoin.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            "NEW PERSONAL BEST",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldCoin,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RunSummaryStat("Distance", "${summary.distanceMeters}m", CyanPulse, Modifier.weight(1f))
                RunSummaryStat("Score", "%,d".format(summary.score), GoldCoin, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RunSummaryStat("Blossoms", "+${summary.coinsCollected}", MintGlow, Modifier.weight(1f))
                RunSummaryStat("Capsules", "${summary.capsulesCaught}", VioletPrism, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RunSummaryStat("Near misses", "${summary.nearMisses}", MintGlow, Modifier.weight(1f))
                RunSummaryStat("Best combo", "${summary.bestCombo}x", GoldCoin, Modifier.weight(1f))
            }
            summary.killedBy?.let { cause ->
                Text(
                    "Cause: ${cause.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }}",
                    color = CoralPop,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                "Mutator: ${summary.mutator}",
                color = Color(0xFF94A3B8),
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                if (summary.isNewBestDistance) {
                    "Career best: ${summary.bestDistanceMeters}m — you just set it!"
                } else {
                    "Career best: ${summary.bestDistanceMeters}m"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RunSummaryStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Career bests, today's daily challenge, comfort toggles and the first-run tips card.
 * Shown only between runs so it never competes with the arena.
 */
@Composable
internal fun RolloCareerStrip(
    bestDistanceMeters: Long,
    bestScore: Long,
    totalRuns: Int,
    dailyModifier: DailyModifier,
    dailyDone: Boolean,
    dailyStreak: Int = 0,
    reduceMotion: Boolean,
    hapticsEnabled: Boolean,
    tipsSeen: Boolean,
    onToggleReduceMotion: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onDismissTips: () -> Unit,
    onOpenOrbGuide: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Career line and orb guide share one row.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "CAREER",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyanPulse
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${bestDistanceMeters}m • ${"%,d".format(bestScore)} pts • $totalRuns runs",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onOpenOrbGuide,
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.testTag("rollo_orb_guide")
                ) {
                    Text("Orbs", style = MaterialTheme.typography.labelSmall)
                }
            }

            // Daily challenge as one compact line instead of its own card.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (dailyDone) "DAILY ✓" else "DAILY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (dailyDone) MintGlow else GoldCoin
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${dailyModifier.title}: ${dailyModifier.blurb}",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).testTag("rollo_daily_challenge")
                )
                if (dailyStreak > 1) {
                    Text(
                        "$dailyStreak-day streak",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MintGlow,
                        modifier = Modifier.testTag("rollo_daily_streak")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = reduceMotion,
                    onClick = { onToggleReduceMotion(!reduceMotion) },
                    label = { Text("Reduce motion", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    border = BorderStroke(1.dp, if (reduceMotion) CyanPulse else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("rollo_reduce_motion")
                )
                FilterChip(
                    selected = hapticsEnabled,
                    onClick = { onToggleHaptics(!hapticsEnabled) },
                    label = { Text("Haptics", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    border = BorderStroke(1.dp, if (hapticsEnabled) MintGlow else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("rollo_haptics")
                )
            }

            if (!tipsSeen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tap right to jump (twice = double hop), hold left to dive, swipe down to slide, bounce the gate to bank.",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).testTag("rollo_first_run_tips")
                    )
                    TextButton(
                        onClick = onDismissTips,
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.testTag("rollo_tips_dismiss")
                    ) {
                        Text("Got it", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
internal fun OrbGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Got it") }
        },
        title = { Text("Power-Up Orbs") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PowerUpKind.entries.forEach { kind ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            kind.hudLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(GeneticsEngine.parseHexSafe(kind.accentHex))
                        )
                        Text(
                            "${kind.label} — ${kind.shortEffect}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    )
}
