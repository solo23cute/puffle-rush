package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.model.PetRecord
import com.example.data.model.SanctuaryLevel
import com.example.ui.components.BiomeArt
import com.example.ui.components.BiomeStage
import com.example.ui.components.GameBackButton
import com.example.ui.components.GamePanel
import com.example.ui.components.GamePrimaryButton
import com.example.ui.components.GameSectionHeader
import com.example.ui.components.HairlineStroke
import com.example.ui.components.LevelBadge
import com.example.ui.components.MetaPill
import com.example.ui.components.MicroLabel
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.components.biomeAccent
import com.example.ui.components.idleBob
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrism

/**
 * The world map: every endless biome as a selectable world. Selection is explicit (tap a world,
 * then press Roll), so the player always knows which level the next endless run starts in.
 */
@Composable
fun RolloWorldMapScreen(
    levels: List<SanctuaryLevel>,
    selectedLevel: SanctuaryLevel,
    clearedLevels: Set<Int>,
    bestDistanceMeters: Long,
    activePet: PetRecord?,
    onSelectLevel: (Int) -> Unit,
    onPlay: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = selectedLevel.biomeAccent()
    val chapters = levels.groupBy { chapterFor(it.levelNumber) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameBackButton(onClick = onBack, modifier = Modifier.testTag("world_back_button"))
                Column(modifier = Modifier.weight(1f)) {
                    MicroLabel("Rollo Rush", color = accent)
                    Text(
                        text = "Worlds",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
                MetaPill(
                    text = "${clearedLevels.size}/${levels.size} cleared",
                    accent = if (clearedLevels.size >= levels.size) MintGlow else CyanPulse
                )
            }
        }

        LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SelectedWorldHero(
                    level = selectedLevel,
                    cleared = selectedLevel.levelNumber in clearedLevels,
                    bestDistanceMeters = bestDistanceMeters,
                    pet = activePet,
                    onPlay = onPlay
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                GameSectionHeader(
                    eyebrow = "Endless campaign",
                    title = "Choose a world",
                    accent = accent,
                    trailing = {
                        MetaPill(text = "${levels.size} biomes", accent = VioletPrism)
                    }
                )
            }

            chapters.forEach { (chapter, chapterLevels) ->
                item(key = "chapter_$chapter") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MicroLabel(chapter, color = TextSecondary)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(HairlineStroke)
                        )
                        MicroLabel(
                            text = "Lv ${chapterLevels.first().levelNumber}–${chapterLevels.last().levelNumber}",
                            color = TextSecondary.copy(alpha = 0.7f)
                        )
                    }
                }
                items(chapterLevels, key = { it.levelNumber }) { level ->
                    WorldRow(
                        level = level,
                        selected = level.levelNumber == selectedLevel.levelNumber,
                        cleared = level.levelNumber in clearedLevels,
                        onSelect = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            onSelectLevel(level.levelNumber)
                        }
                    )
                }
            }

            item {
                GamePanel(accent = VioletPrism.copy(alpha = 0.5f), padding = 14.dp) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AllInclusive,
                            contentDescription = null,
                            tint = VioletPrism,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "The campaign never ends",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Beat Lv ${levels.size} and the worlds loop into Lap 2, then 3, adding +60m to every bounce gate each lap.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 3
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedWorldHero(
    level: SanctuaryLevel,
    cleared: Boolean,
    bestDistanceMeters: Long,
    pet: PetRecord?,
    onPlay: () -> Unit
) {
    val accent = level.biomeAccent()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BiomeStage(
            level = level,
            modifier = Modifier
                .fillMaxWidth()
                .height(214.dp)
                .testTag("world_hero_${level.levelNumber}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LevelBadge(
                            levelNumber = level.levelNumber,
                            accent = accent,
                            filled = true
                        )
                        Column {
                            MicroLabel("Selected world", color = Color.White.copy(alpha = 0.75f))
                            Text(
                                text = "Chapter ${romanChapter(level.levelNumber)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                    if (cleared) {
                        MetaPill(
                            text = "Cleared",
                            accent = MintGlow,
                            icon = Icons.Filled.CheckCircle
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = level.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = level.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetaPill(text = "${level.goalMeters}m gate", accent = Color.White)
                            MetaPill(
                                text = "+${level.rewardCoins}c",
                                accent = GoldCoin,
                                icon = Icons.Filled.Toll
                            )
                            MetaPill(text = level.featuredJuice.label, accent = accent)
                        }
                    }
                    if (pet != null) {
                        PuffleAvatarCanvas(
                            pet = pet,
                            modifier = Modifier
                                .size(78.dp)
                                .idleBob(amplitude = 5.dp, tiltDegrees = 3f)
                        )
                    }
                }
            }
        }

        GamePrimaryButton(
            text = "Roll ${level.title}",
            eyebrow = "Start at Lv ${level.levelNumber} · best ${bestDistanceMeters}m",
            icon = Icons.Filled.PlayArrow,
            accent = accent,
            onClick = onPlay,
            modifier = Modifier.testTag("world_play_button")
        )
    }
}

@Composable
private fun WorldRow(
    level: SanctuaryLevel,
    selected: Boolean,
    cleared: Boolean,
    onSelect: () -> Unit
) {
    val accent = level.biomeAccent()
    GamePanel(
        accent = if (selected) accent else null,
        padding = 10.dp,
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier.testTag("world_level_${level.levelNumber}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(com.example.domain.GeneticsEngine.parseHexSafe(level.skyTopHex)),
                                Color(com.example.domain.GeneticsEngine.parseHexSafe(level.hillBottomHex))
                            )
                        )
                    )
                    .then(
                        if (selected) {
                            Modifier.background(accent.copy(alpha = 0.10f))
                        } else Modifier
                    )
            ) {
                BiomeArt(level = level, modifier = Modifier.fillMaxSize())
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Lv ${level.levelNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Text(
                        text = level.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (cleared) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Cleared",
                            tint = MintGlow,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = level.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    MetaPill(text = "${level.goalMeters}m", accent = Color.White.copy(alpha = 0.86f))
                    MetaPill(text = "+${level.rewardCoins}c", accent = GoldCoin)
                    MetaPill(text = level.featuredJuice.label, accent = accent)
                }
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Flag,
                    contentDescription = "Selected world",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun chapterFor(levelNumber: Int): String = when (levelNumber) {
    in 1..4 -> "Chapter I · Sugar Coast"
    in 5..7 -> "Chapter II · Wild Currents"
    in 8..10 -> "Chapter III · Sky & Void"
    else -> "Chapter IV · Edge Worlds"
}

private fun romanChapter(levelNumber: Int): String = when (levelNumber) {
    in 1..4 -> "I"
    in 5..7 -> "II"
    in 8..10 -> "III"
    else -> "IV"
}
