package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.PetRecord
import com.example.data.model.KeeperProgress
import com.example.data.model.PowerJuice
import com.example.data.model.TrainingLevels
import com.example.data.model.TrainingTrack
import com.example.data.model.UserProfile
import com.example.domain.TrailStyle
import com.example.ui.PuffleTab
import com.example.ui.components.GameBackButton
import com.example.ui.components.GameNavTile
import com.example.ui.components.GamePanel
import com.example.ui.components.GamePrimaryButton
import com.example.ui.components.GameSectionHeader
import com.example.ui.components.MetaPill
import com.example.ui.components.MicroLabel
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.components.TrackBar
import com.example.ui.components.gameHex
import com.example.ui.components.pressScale
import com.example.ui.model.PuffleState
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrism
import com.example.ui.viewmodel.CareAction

private enum class ShopSection(val label: String) {
    UPGRADES("Training"),
    JUICES("Juices"),
    TRAILS("Trails"),
    CAPSULES("Capsules"),
    CARE("Care")
}

private const val CAPSULE_COST = 100L

/**
 * The shop as its own page: wallet header, one category at a time, and every purchase sits on a
 * full-width card with a single clear action.
 */
@Composable
fun RolloShopScreen(
    profile: UserProfile,
    activePet: PetRecord?,
    puffleState: PuffleState,
    activeJuices: Set<PowerJuice>,
    selectedTrail: TrailStyle,
    bestDistanceMeters: Long,
    training: TrainingLevels = TrainingLevels(),
    keeper: KeeperProgress = KeeperProgress(0L),
    onTogglePowerJuice: (PowerJuice) -> Unit,
    onTrain: (TrainingTrack) -> Unit = {},
    onSelectTrail: (TrailStyle) -> Unit,
    onCrackMysteryCapsule: () -> Unit,
    onCareAction: (CareAction) -> Unit,
    onOpenKeeperTab: ((PuffleTab) -> Unit)?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var section by remember { mutableStateOf(ShopSection.JUICES) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameBackButton(onClick = onBack, modifier = Modifier.testTag("shop_back_to_rollo"))
                Column(modifier = Modifier.weight(1f)) {
                    MicroLabel("Keeper shop", color = GoldCoin)
                    Text(
                        text = "Shop",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    MetaPill(
                        text = "${profile.coins}",
                        accent = GoldCoin,
                        icon = Icons.Filled.Toll
                    )
                    Spacer(Modifier.height(4.dp))
                    MetaPill(
                        text = "${profile.researchPoints} RP",
                        accent = MintGlow,
                        icon = Icons.Filled.Science
                    )
                }
            }

            ShopSectionTabs(
                selected = section,
                onSelect = {
                    SoundEngine.play(SoundEffect.UI_CLICK)
                    section = it
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (section) {
                    ShopSection.UPGRADES -> TrainingSection(
                        keeper = keeper,
                        training = training,
                        onTrain = onTrain
                    )
                    ShopSection.JUICES -> JuiceLocker(
                        activeJuices = activeJuices,
                        coins = profile.coins,
                        onToggle = onTogglePowerJuice
                    )
                    ShopSection.TRAILS -> TrailLocker(
                        selectedTrail = selectedTrail,
                        bestDistanceMeters = bestDistanceMeters,
                        onSelect = onSelectTrail
                    )
                    ShopSection.CAPSULES -> CapsuleShelf(
                        coins = profile.coins,
                        activePet = activePet,
                        unlockedSpeciesCount = profile.unlockedSpecies.count { id ->
                            GameCatalog.speciesList.any { it.id == id }
                        },
                        totalSpeciesCount = GameCatalog.speciesList.size,
                        onCrack = onCrackMysteryCapsule
                    )
                    ShopSection.CARE -> CareCounter(
                        pet = activePet,
                        puffleState = puffleState,
                        coins = profile.coins,
                        onCareAction = onCareAction
                    )
                }

                if (onOpenKeeperTab != null) {
                    Spacer(Modifier.height(4.dp))
                    GameSectionHeader(
                        eyebrow = "Keeper doors",
                        title = "Beyond the shop",
                        accent = CyanPulse
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameNavTile(
                            icon = Icons.Filled.Pets,
                            title = "Care",
                            caption = "World & mood",
                            accent = MintGlow,
                            onClick = { onOpenKeeperTab(PuffleTab.SANCTUARY) },
                            modifier = Modifier.weight(1f).testTag("shop_door_sanctuary")
                        )
                        GameNavTile(
                            icon = Icons.Filled.Egg,
                            title = "Hatch",
                            caption = "Eggs & breeding",
                            accent = CoralPop,
                            onClick = { onOpenKeeperTab(PuffleTab.BREEDING) },
                            modifier = Modifier.weight(1f).testTag("shop_door_breeding")
                        )
                        GameNavTile(
                            icon = Icons.Filled.Checkroom,
                            title = "Style",
                            caption = "Wardrobe & lab",
                            accent = VioletPrism,
                            onClick = { onOpenKeeperTab(PuffleTab.STUDIO) },
                            modifier = Modifier.weight(1f).testTag("shop_door_studio")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopSectionTabs(
    selected: ShopSection,
    onSelect: (ShopSection) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        contentPadding = PaddingValues(end = 4.dp)
    ) {
        items(ShopSection.entries, key = { it.name }) { item ->
            val active = item == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (active) GoldCoin.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.07f)
                    )
                    .clickable { onSelect(item) }
                    .testTag("shop_tab_${item.name.lowercase()}")
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (active) Color(0xFF120B26) else TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TrainingSection(
    keeper: KeeperProgress,
    training: TrainingLevels,
    onTrain: (TrainingTrack) -> Unit
) {
    val available = keeper.skillPointsAvailable(training)

    GameSectionHeader(
        eyebrow = "Keeper training",
        title = "Upgrades",
        accent = GoldCoin,
        trailing = { MetaPill(text = "$available skill points", accent = GoldCoin, filled = available > 0) }
    )
    Text(
        text = "Every run pays XP for distance, coins and dodged obstacles. Each keeper level grants one skill point, and each training level spends one on every Puffle.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )

    GamePanel(accent = GoldCoin.copy(alpha = 0.45f), padding = 13.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                MicroLabel("Keeper level", color = GoldCoin)
                Text(
                    text = "Level ${keeper.level}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                TrackBar(progress = keeper.levelProgress, accent = GoldCoin, height = 7.dp)
                MicroLabel(
                    text = "${keeper.xpIntoLevel}/${keeper.xpForNextLevel} XP to Lv ${keeper.level + 1}",
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$available",
                    style = MaterialTheme.typography.displaySmall,
                    color = if (available > 0) GoldCoin else TextSecondary
                )
                MicroLabel("Skill points", color = TextSecondary)
            }
        }
    }

    TrainingTrack.entries.forEach { track ->
        val level = training.levelOf(track)
        val maxed = training.isMaxed(track)
        val accent = gameHex(track.accentHex)
        val canTrain = !maxed && available > 0
        GamePanel(accent = if (level > 0) accent else null, padding = 12.dp) {
            Row(
                modifier = Modifier.testTag("training_${track.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (track) {
                            TrainingTrack.SPEED -> Icons.Filled.Bolt
                            TrainingTrack.JUMP -> Icons.Filled.ArrowUpward
                            TrainingTrack.LUCK -> Icons.Filled.Star
                            TrainingTrack.COIN_BONUS -> Icons.Filled.Toll
                            TrainingTrack.MAGNET -> Icons.Filled.Explore
                        },
                        contentDescription = track.label,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = track.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        MicroLabel(
                            text = "Lv $level/${track.maxLevel}",
                            color = if (maxed) MintGlow else TextSecondary
                        )
                    }
                    TrackBar(
                        progress = level.toFloat() / track.maxLevel.toFloat(),
                        accent = accent,
                        height = 4.dp
                    )
                    Text(
                        text = if (maxed) "Fully trained" else track.effectLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            when {
                                maxed -> MintGlow.copy(alpha = 0.16f)
                                canTrain -> accent.copy(alpha = 0.90f)
                                else -> Color.White.copy(alpha = 0.06f)
                            }
                        )
                        .clickable(enabled = canTrain) { onTrain(track) }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                        .testTag("train_${track.name.lowercase()}_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = when {
                            maxed -> "MAX"
                            canTrain -> "Train · 1 SP"
                            else -> "No SP"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            maxed -> MintGlow
                            canTrain -> Color(0xFF120B26)
                            else -> TextSecondary.copy(alpha = 0.7f)
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun JuiceLocker(
    activeJuices: Set<PowerJuice>,
    coins: Long,
    onToggle: (PowerJuice) -> Unit
) {
    GameSectionHeader(
        eyebrow = "Pre-run loadout",
        title = "Power juices",
        accent = CoralPop,
        trailing = { MetaPill(text = "${activeJuices.size}/${PowerJuice.entries.size} equipped", accent = CoralPop) }
    )
    Text(
        text = "Juices are free to equip and last the whole run. Stack all four for a Rainbow Fever start.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )
    PowerJuice.entries.forEach { juice ->
        val accent = gameHex(juice.accentHex)
        val equipped = juice in activeJuices
        GamePanel(
            accent = if (equipped) accent else null,
            padding = 12.dp,
            onClick = {
                SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                onToggle(juice)
            }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalDrink,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = juice.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = juice.shortEffect,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                EquipPill(equipped = equipped, accent = accent)
            }
        }
    }
    Text(
        text = "Coins: $coins. Juices cost nothing — earn coins from runs to spend on trails and capsules.",
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary.copy(alpha = 0.8f)
    )
}

@Composable
private fun TrailLocker(
    selectedTrail: TrailStyle,
    bestDistanceMeters: Long,
    onSelect: (TrailStyle) -> Unit
) {
    GameSectionHeader(
        eyebrow = "Cosmetic locker",
        title = "Trails",
        accent = CyanPulse,
        trailing = { MetaPill(text = "Best ${bestDistanceMeters}m", accent = CyanPulse) }
    )
    Text(
        text = "Trails unlock with your career best distance, so every run you finish brings the next one closer.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )
    TrailStyle.entries.forEach { trail ->
        val accent = gameHex(trail.colorHexes.first())
        val unlocked = trail.isUnlocked(bestDistanceMeters)
        val equipped = trail == selectedTrail
        val remaining = (trail.unlockDistanceMeters - bestDistanceMeters).coerceAtLeast(0L)
        GamePanel(
            accent = if (equipped) accent else null,
            padding = 12.dp,
            onClick = {
                if (unlocked) {
                    SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                    onSelect(trail)
                }
            }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                TrailSwatch(trail = trail, modifier = Modifier.size(46.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = trail.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1
                        )
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = TextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    if (unlocked) {
                        MicroLabel(
                            text = if (trail.unlockDistanceMeters == 0L) "Starter trail" else "Unlocked at ${trail.unlockDistanceMeters}m",
                            color = TextSecondary
                        )
                    } else {
                        TrackBar(
                            progress = bestDistanceMeters.toFloat() / trail.unlockDistanceMeters.toFloat(),
                            accent = accent
                        )
                        MicroLabel(text = "${remaining}m to unlock", color = accent.copy(alpha = 0.9f))
                    }
                }
                EquipPill(equipped = equipped, accent = accent, enabled = unlocked, lockedLabel = "Locked")
            }
        }
    }
}

@Composable
private fun CapsuleShelf(
    coins: Long,
    activePet: PetRecord?,
    unlockedSpeciesCount: Int,
    totalSpeciesCount: Int,
    onCrack: () -> Unit
) {
    val affordable = coins >= CAPSULE_COST
    GameSectionHeader(
        eyebrow = "One-shot unlocks",
        title = "Pet capsules",
        accent = VioletPrism,
        trailing = { MetaPill(text = "$unlockedSpeciesCount/$totalSpeciesCount species", accent = VioletPrism) }
    )
    GamePanel(accent = VioletPrism, padding = 0.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(VioletPrism.copy(alpha = 0.42f), Color(0xFF1B1038))
                    )
                )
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
                    MetaPill(text = "Mystery capsule", accent = VioletPrism, icon = Icons.Filled.CardGiftcard)
                    MetaPill(text = "${CAPSULE_COST}c", accent = GoldCoin, icon = Icons.Filled.Toll)
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "New Puffle inside",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "Cracks open a random Puffle you don't own yet and adds it straight to your Sanctuary.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 3
                        )
                    }
                    if (activePet != null) {
                        PuffleAvatarCanvas(pet = activePet, modifier = Modifier.size(58.dp))
                    }
                }
            }
        }
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GamePrimaryButton(
                text = if (affordable) "Crack capsule" else "Need ${CAPSULE_COST - coins}c more",
                eyebrow = if (affordable) "Spend ${CAPSULE_COST} coins" else "Keep rolling for coins",
                icon = Icons.Filled.CardGiftcard,
                accent = if (affordable) VioletPrism else Color(0xFF6B5B95),
                enabled = affordable,
                height = 54.dp,
                onClick = onCrack,
                modifier = Modifier.testTag("shop_crack_capsule")
            )
            Text(
                text = "Wallet: $coins coins",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun CareCounter(
    pet: PetRecord?,
    puffleState: PuffleState,
    coins: Long,
    onCareAction: (CareAction) -> Unit
) {
    GameSectionHeader(
        eyebrow = "Comfort counter",
        title = "Care",
        accent = MintGlow,
        trailing = { MetaPill(text = "${puffleState.overallWellbeing}% mood", accent = MintGlow) }
    )
    Text(
        text = if (pet != null) {
            "Keep ${pet.name} above 50% on all three meters for a +28% start-speed bonus on every run."
        } else {
            "Hatch a Puffle to start caring for it between runs."
        },
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )
    CareMeterRow(
        label = "Food",
        value = puffleState.hunger,
        accent = CoralPop,
        icon = Icons.Filled.Restaurant,
        reward = CareAction.FEED.coinReward,
        enabled = pet != null,
        tag = "shop_care_feed"
    ) { onCareAction(CareAction.FEED) }
    CareMeterRow(
        label = "Bath",
        value = puffleState.hygiene,
        accent = CyanPulse,
        icon = Icons.Filled.WaterDrop,
        reward = CareAction.CLEAN.coinReward,
        enabled = pet != null,
        tag = "shop_care_clean"
    ) { onCareAction(CareAction.CLEAN) }
    CareMeterRow(
        label = "Fun",
        value = puffleState.happiness,
        accent = MintGlow,
        icon = Icons.Filled.Favorite,
        reward = CareAction.PLAY.coinReward,
        enabled = pet != null,
        tag = "shop_care_play"
    ) { onCareAction(CareAction.PLAY) }
    Text(
        text = "Care is paid from your coin balance. Wallet: $coins coins.",
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary.copy(alpha = 0.8f)
    )
}

@Composable
private fun CareMeterRow(
    label: String,
    value: Long,
    accent: Color,
    icon: ImageVector,
    reward: Long,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    GamePanel(
        accent = if (value < 50L) accent else null,
        padding = 12.dp,
        onClick = if (enabled) onClick else null
    ) {
        Row(
            modifier = Modifier.testTag(tag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(21.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    MicroLabel(
                        text = if (value < 50L) "$value% · low" else "$value%",
                        color = if (value < 50L) accent else TextSecondary
                    )
                }
                TrackBar(progress = value / 100f, accent = accent)
            }
            MetaPill(text = "+${reward}c", accent = GoldCoin)
        }
    }
}

@Composable
private fun EquipPill(
    equipped: Boolean,
    accent: Color,
    enabled: Boolean = true,
    lockedLabel: String = "Locked"
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                when {
                    equipped -> accent.copy(alpha = 0.92f)
                    enabled -> accent.copy(alpha = 0.14f)
                    else -> Color.White.copy(alpha = 0.06f)
                }
            )
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (equipped) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color(0xFF120B26),
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = when {
                equipped -> "Equipped"
                enabled -> "Equip"
                else -> lockedLabel
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = when {
                equipped -> Color(0xFF120B26)
                enabled -> accent
                else -> TextSecondary.copy(alpha = 0.7f)
            },
            maxLines = 1
        )
    }
}

@Composable
private fun TrailSwatch(trail: TrailStyle, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White.copy(alpha = 0.06f))
    ) {
        val colors = trail.colorHexes.map { gameHex(it) }
        val radius = size.minDimension * 0.15f
        val gap = (size.width - radius * 2f) / (colors.size).coerceAtLeast(1)
        colors.forEachIndexed { index, color ->
            drawCircle(
                color = color,
                radius = radius,
                center = androidx.compose.ui.geometry.Offset(
                    radius + gap * index,
                    size.height / 2f
                )
            )
        }
    }
}
