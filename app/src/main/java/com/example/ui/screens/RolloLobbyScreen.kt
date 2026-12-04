package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.PetRecord
import com.example.data.model.SanctuaryLevel
import com.example.data.model.TrainingLevels
import com.example.data.model.UserProfile
import com.example.domain.DailyModifier
import com.example.domain.GeneticsEngine
import com.example.domain.PowerUpKind
import com.example.domain.PuffleStatSystem
import com.example.domain.TrailStyle
import com.example.ui.components.BiomeStage
import com.example.ui.components.GameNavTile
import com.example.ui.components.GamePanel
import com.example.ui.components.GamePrimaryButton
import com.example.ui.components.LevelBadge
import com.example.ui.components.MetaPill
import com.example.ui.components.MicroLabel
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.components.RecordTile
import com.example.ui.components.TrackBar
import com.example.ui.components.biomeAccent
import com.example.ui.components.gameHex
import com.example.ui.components.idleBob
import com.example.ui.model.PuffleState
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrism
import com.example.ui.viewmodel.CareAction

/**
 * The between-run home screen: one hero world, one primary Roll button, three doors (Worlds,
 * Shop, Keeper) and the care career summary underneath. Everything else lives on its own page.
 */
@Composable
fun RolloLobbyScreen(
    profile: UserProfile,
    pets: List<PetRecord>,
    activePet: PetRecord,
    puffleState: PuffleState,
    currentLevel: SanctuaryLevel,
    clearedLevels: Set<Int>,
    bestDistanceMeters: Long,
    bestScore: Long,
    totalRuns: Int,
    keeperLevel: Int = 1,
    skillPoints: Int = 0,
    training: TrainingLevels = TrainingLevels(),
    selectedTrail: TrailStyle,
    dailyModifier: DailyModifier,
    dailyDone: Boolean,
    reduceMotion: Boolean,
    hapticsEnabled: Boolean,
    tipsSeen: Boolean,
    petWellCaredFor: Boolean,
    onPlay: () -> Unit,
    onOpenWorlds: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenPuffles: () -> Unit,
    onOpenKeeper: () -> Unit,
    onOpenHatch: () -> Unit = {},
    onSelectPet: (String) -> Unit,
    onCareAction: (PetRecord, CareAction) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onDismissTips: () -> Unit,
    onReplayTutorial: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accent = currentLevel.biomeAccent()
    val rarity = PuffleStatSystem.rarityOf(activePet)
    val rarityAccent = gameHex(rarity.accentHex)
    val stats = remember(activePet, training) { PuffleStatSystem.statsFor(activePet, training) }
    var showOrbGuide by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Brand + wallet
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    MicroLabel(
                        text = if (skillPoints > 0) {
                            "Keeper Lv $keeperLevel · $skillPoints SP to spend"
                        } else {
                            "Keeper Lv $keeperLevel · endless runner"
                        },
                        color = if (skillPoints > 0) GoldCoin else accent
                    )
                    Text(
                        text = "Rollo Rush",
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MetaPill(
                        text = "${profile.coins}",
                        accent = GoldCoin,
                        icon = Icons.Filled.Toll,
                        modifier = Modifier.testTag("lobby_coins")
                    )
                    MetaPill(
                        text = "${profile.researchPoints} RP",
                        accent = MintGlow,
                        icon = Icons.Filled.Science
                    )
                }
            }

            // Hero world
            BiomeStage(
                level = currentLevel,
                modifier = Modifier.fillMaxWidth().height(236.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            LevelBadge(
                                levelNumber = currentLevel.levelNumber,
                                accent = accent,
                                filled = true
                            )
                            Column {
                                MicroLabel(
                                    "World ${currentLevel.levelNumber} of ${GameCatalog.sanctuaryLevels.size}",
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                                MetaPill(
                                    text = "${clearedLevels.size} cleared",
                                    accent = MintGlow,
                                    icon = Icons.Filled.CheckCircle
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            MetaPill(
                                text = "${rarity.label} · Power ${stats.power}",
                                accent = rarityAccent,
                                filled = true
                            )
                            MetaPill(
                                text = "Best ${bestDistanceMeters}m",
                                accent = GoldCoin,
                                icon = Icons.Filled.Toll
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentLevel.title,
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentLevel.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MetaPill(text = "${currentLevel.goalMeters}m gate", accent = Color.White)
                                MetaPill(text = "+${currentLevel.rewardCoins}c", accent = GoldCoin)
                            }
                        }
                        PuffleAvatarCanvas(
                            pet = activePet,
                            modifier = Modifier
                                .size(84.dp)
                                .idleBob(amplitude = 6.dp, tiltDegrees = 3f)
                        )
                    }
                }
            }

            GamePrimaryButton(
                text = "Roll ${currentLevel.title}",
                eyebrow = "Lv ${currentLevel.levelNumber} · endless · gate ${currentLevel.goalMeters}m",
                icon = Icons.Filled.PlayArrow,
                accent = accent,
                onClick = onPlay,
                modifier = Modifier.testTag("start_rollo_run_button")
            )

            // Four doors out of the lobby, two per row so captions never crush on a small phone
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameNavTile(
                    icon = Icons.Filled.Public,
                    title = "Worlds",
                    caption = "${clearedLevels.size}/${GameCatalog.sanctuaryLevels.size} biomes",
                    accent = accent,
                    onClick = onOpenWorlds,
                    modifier = Modifier.weight(1f).testTag("lobby_worlds")
                )
                GameNavTile(
                    icon = Icons.Filled.Storefront,
                    title = "Shop",
                    caption = "${profile.coins}c wallet",
                    accent = GoldCoin,
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f).testTag("lobby_shop")
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameNavTile(
                    icon = Icons.Filled.Pets,
                    title = "Puffles",
                    caption = "Roster · stats",
                    accent = rarityAccent,
                    onClick = onOpenPuffles,
                    modifier = Modifier.weight(1f).testTag("lobby_puffles")
                )
                GameNavTile(
                    icon = Icons.Filled.Favorite,
                    title = "Keeper",
                    caption = "Care & lab",
                    accent = VioletPrism,
                    onClick = onOpenKeeper,
                    modifier = Modifier.weight(1f).testTag("roll_to_sanctuary_button")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameNavTile(
                    icon = Icons.Filled.Egg,
                    title = "Hatch",
                    caption = "Eggs · roster",
                    accent = GoldCoin,
                    onClick = onOpenHatch,
                    modifier = Modifier.weight(1f).testTag("lobby_hatch")
                )
                Spacer(Modifier.weight(1f))
            }

            // What this Puffle actually rolls with
            GamePanel(padding = 12.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RecordTile(
                        label = "Speed",
                        value = "${stats.speed}",
                        accent = CyanPulse,
                        modifier = Modifier.weight(1f)
                    )
                    RecordTile(
                        label = "Jump",
                        value = "${stats.jump}",
                        accent = MintGlow,
                        modifier = Modifier.weight(1f)
                    )
                    RecordTile(
                        label = "Luck",
                        value = "${stats.luck}",
                        accent = GoldCoin,
                        modifier = Modifier.weight(1f)
                    )
                    RecordTile(
                        label = "Coins",
                        value = "+${stats.coinBonus}%",
                        accent = rarityAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Pet switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MicroLabel("Your Puffle", color = TextSecondary, modifier = Modifier.weight(1f))
                MicroLabel("${pets.size} in sanctuary", color = TextSecondary.copy(alpha = 0.7f))
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(pets, key = { it.id }) { pet ->
                    val selected = pet.id == activePet.id
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) accent.copy(alpha = 0.20f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .then(
                                if (selected) {
                                    Modifier.background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.24f), Color.Transparent)))
                                } else Modifier
                            )
                            .clickable {
                                SoundEngine.playSpeciesVoice(pet.speciesId)
                                onSelectPet(pet.id)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("rollo_pet_${pet.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        PuffleAvatarCanvas(
                            pet = pet,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        )
                        Column {
                            Text(
                                text = pet.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selected) {
                                MicroLabel("Active", color = accent)
                            }
                        }
                    }
                }
            }

            // Care counter
            GamePanel(accent = if (petWellCaredFor) MintGlow.copy(alpha = 0.5f) else null, padding = 13.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MicroLabel("Care meters", color = MintGlow, modifier = Modifier.weight(1f))
                    MetaPill(
                        text = "${puffleState.moodLabel} · ${puffleState.overallWellbeing}%",
                        accent = if (petWellCaredFor) MintGlow else GoldCoin
                    )
                }
                Spacer(Modifier.height(9.dp))
                CareMeter(
                    label = "Food",
                    value = puffleState.hunger,
                    accent = CoralPop,
                    icon = Icons.Filled.Restaurant,
                    reward = CareAction.FEED.coinReward,
                    onClick = {
                        SoundEngine.play(SoundEffect.CARE_FEED)
                        onCareAction(activePet, CareAction.FEED)
                    }
                )
                Spacer(Modifier.height(8.dp))
                CareMeter(
                    label = "Bath",
                    value = puffleState.hygiene,
                    accent = CyanPulse,
                    icon = Icons.Filled.WaterDrop,
                    reward = CareAction.CLEAN.coinReward,
                    onClick = {
                        SoundEngine.play(SoundEffect.CARE_BATH)
                        onCareAction(activePet, CareAction.CLEAN)
                    }
                )
                Spacer(Modifier.height(8.dp))
                CareMeter(
                    label = "Fun",
                    value = puffleState.happiness,
                    accent = MintGlow,
                    icon = Icons.Filled.Favorite,
                    reward = CareAction.PLAY.coinReward,
                    onClick = {
                        SoundEngine.play(SoundEffect.CARE_PLAY)
                        onCareAction(activePet, CareAction.PLAY)
                    }
                )
                Spacer(Modifier.height(9.dp))
                MicroLabel(
                    text = if (petWellCaredFor) {
                        "Well cared for · +28% start speed on your next run"
                    } else {
                        "Keep every meter above 50% for a +28% start-speed bonus"
                    },
                    color = if (petWellCaredFor) MintGlow else TextSecondary.copy(alpha = 0.85f)
                )
            }

            // Career, daily challenge and comfort
            GamePanel(padding = 13.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecordTile(
                        label = "Career best",
                        value = "${bestDistanceMeters}m",
                        accent = CyanPulse,
                        note = "$totalRuns runs",
                        modifier = Modifier.weight(1f)
                    )
                    RecordTile(
                        label = "Best score",
                        value = "%,d".format(bestScore),
                        accent = GoldCoin,
                        note = "all-time",
                        modifier = Modifier.weight(1f)
                    )
                    RecordTile(
                        label = "Daily",
                        value = if (dailyDone) "Done" else "Open",
                        accent = if (dailyDone) MintGlow else CoralPop,
                        note = dailyModifier.title,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MicroLabel(
                        text = "${dailyModifier.title}: ${dailyModifier.blurb}",
                        color = TextSecondary,
                        modifier = Modifier.weight(1f).testTag("rollo_daily_challenge")
                    )
                    TogglePill(
                        text = "Calm",
                        selected = reduceMotion,
                        accent = CyanPulse,
                        tag = "rollo_reduce_motion"
                    ) { onToggleReduceMotion(!reduceMotion) }
                    TogglePill(
                        text = "Haptics",
                        selected = hapticsEnabled,
                        accent = VioletPrism,
                        tag = "rollo_haptics"
                    ) { onToggleHaptics(!hapticsEnabled) }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!tipsSeen) {
                        Text(
                            text = "Swipe left / right to move, swipe up to jump, tap BOOST when it is ready.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 2,
                            modifier = Modifier.weight(1f).testTag("rollo_first_run_tips")
                        )
                        TextButton(
                            onClick = onDismissTips,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.testTag("rollo_tips_dismiss")
                        ) {
                            Text("Got it", style = MaterialTheme.typography.labelSmall)
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    TextButton(
                        onClick = onReplayTutorial,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.testTag("rollo_tutorial_replay")
                    ) {
                        Text("Tutorial", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(
                        onClick = { showOrbGuide = true },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.testTag("rollo_orb_guide")
                    ) {
                        Text("Power-up guide", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }
    }

    if (showOrbGuide) {
        PowerUpGuideDialog(onDismiss = { showOrbGuide = false })
    }
}

@Composable
private fun CareMeter(
    label: String,
    value: Long,
    accent: Color,
    icon: ImageVector,
    reward: Long,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = if (value < 50L) 0.075f else 0.045f))
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 8.dp)
            .testTag("rollo_care_${label.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                MicroLabel(
                    text = "$value%",
                    color = if (value < 50L) accent else TextSecondary
                )
            }
            TrackBar(progress = value / 100f, accent = accent, height = 5.dp)
        }
        MetaPill(text = "+${reward}c", accent = GoldCoin)
    }
}

@Composable
private fun TogglePill(
    text: String,
    selected: Boolean,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f))
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 5.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (selected) accent else TextSecondary.copy(alpha = 0.5f))
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) accent else TextSecondary,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun PowerUpGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Got it") }
        },
        title = { Text("Power-up orbs") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                PowerUpKind.entries.forEach { kind ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = kind.hudLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(GeneticsEngine.parseHexSafe(kind.accentHex))
                        )
                        Text(
                            text = "${kind.label} — ${kind.shortEffect}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    )
}
