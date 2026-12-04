package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.HollowQuest
import com.example.data.model.AnimationStyle
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetAbility
import com.example.data.model.PetRecord
import com.example.data.model.PuffleState
import com.example.data.model.UserProfile
import com.example.domain.GeneticsEngine
import com.example.ui.components.BurstStyle
import com.example.ui.components.HollowBiome
import com.example.ui.components.HollowSeason
import com.example.ui.components.HollowWeather
import com.example.ui.components.ParticleBus
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.components.PufflePhysicsPlayground
import com.example.ui.components.PuffleCareDashboard
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism
import com.example.ui.viewmodel.CareAction

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SanctuaryScreen(
    profile: UserProfile,
    pets: List<PetRecord>,
    activePet: PetRecord?,
    puffleState: PuffleState,
    currentBiome: HollowBiome,
    currentSeason: HollowSeason,
    currentWeather: HollowWeather,
    onBiomeChange: (HollowBiome) -> Unit,
    onSeasonChange: (HollowSeason) -> Unit,
    onWeatherChange: (HollowWeather) -> Unit,
    onSelectPet: (String) -> Unit,
    onCareAction: (PetRecord, CareAction) -> Unit,
    onTogglePeriodicUpdates: () -> Unit,
    onToggleAbility: (PetRecord, PetAbility) -> Unit,
    onToggleFavorite: (PetRecord) -> Unit,
    onCreateCustomPet: (String, String, String, FinishStyle, EyeStyle, AnimationStyle) -> Unit,
    onCompleteQuest: (HollowQuest) -> Unit,
    onPlayRolloRush: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLoreDialog by remember { mutableStateOf(false) }
    var showAbilitiesDialog by remember { mutableStateOf(false) }
    var showCreatorForge by remember { mutableStateOf(false) }
    var showQuestsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
            // Biome & Weather World Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HollowBiome.entries.forEach { biome ->
                    FilterChip(
                        selected = biome == currentBiome,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.3f, 0.2f)
                            onBiomeChange(biome)
                        },
                        label = { Text(biome.label, maxLines = 1) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.WbSunny,
                    contentDescription = "Weather selector",
                    tint = GoldCoin,
                    modifier = Modifier.size(18.dp)
                )
                HollowWeather.entries.forEach { weather ->
                    FilterChip(
                        selected = weather == currentWeather,
                        onClick = {
                            onWeatherChange(weather)
                            when (weather) {
                                HollowWeather.STARFALL_NIGHT -> SoundEngine.play(SoundEffect.WEATHER_STARFALL)
                                HollowWeather.NEON_STORM, HollowWeather.ATOMIC_CANDY_STORM -> SoundEngine.play(SoundEffect.WEATHER_THUNDER)
                                else -> SoundEngine.play(SoundEffect.UI_CLICK)
                            }
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.5f, 0.15f)
                        },
                        label = { Text(weather.label, maxLines = 1) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFlorist,
                    contentDescription = "Season selector",
                    tint = MintGlow,
                    modifier = Modifier.size(18.dp)
                )
                HollowSeason.entries.forEach { season ->
                    FilterChip(
                        selected = season == currentSeason,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.4f, 0.2f)
                            onSeasonChange(season)
                        },
                        label = { Text(season.label, maxLines = 1) }
                    )
                }
            }
            Text(
                text = "${currentBiome.label}: ${currentBiome.ambienceLabel} • ${currentSeason.bonusDesc}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (activePet == null) {
                EmptySanctuaryCard(onCreateClick = { showCreatorForge = true })
            } else {
                val rarityLabel = GameCatalog.computeRarityLabel(
                    lineageType = activePet.lineageType,
                    finish = activePet.finishEnum,
                    mutationCount = activePet.physicalMutations.size,
                    hasRareMutation = activePet.rareMutationId != null
                )
                val speciesSpec = GameCatalog.getSpecies(activePet.speciesId)
                val biomeColor = Color(GeneticsEngine.parseHexSafe(currentBiome.skyTintHex))

                // Habitat Stage Card
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(255.dp)
                            .background(biomeColor)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sanctuary_backdrop),
                            contentDescription = "${currentBiome.label} habitat backdrop",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.55f)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            biomeColor.copy(alpha = 0.3f),
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )

                        // Physics-based Rolling & Bouncing Puffle Playground
                        PufflePhysicsPlayground(
                            pet = activePet,
                            puffleSizeDp = 122.dp,
                            hillAccentColor = rarityColor(rarityLabel),
                            hillBaseColor = biomeColor,
                            waveAmplitudeDp = 14.dp,
                            floorPaddingBottomDp = 16.dp,
                            onPuffleTapped = {
                                SoundEngine.playSpeciesVoice(activePet.speciesId)
                                ParticleBus.emit(
                                    if (rarityLabel == "Creator-Class") BurstStyle.CREATOR_STORM else BurstStyle.SPARKLE_CLICK,
                                    0.5f,
                                    0.36f
                                )
                            },
                            modifier = Modifier.fillMaxSize()
                        ) { bodyState ->
                            Surface(
                                color = Color.Black.copy(alpha = 0.42f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 12.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = "Tap or fling to roll & bounce • Bounces: ${bodyState.bounceCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.90f),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Top badges row & action buttons above playground layer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BadgePill(text = rarityLabel, color = rarityColor(rarityLabel))
                                    BadgePill(
                                        text = "Gen ${activePet.generation} • ${activePet.lineageEnum.label}",
                                        color = CyanPulse
                                    )
                                }
                                val lifeStage = lifeStageLabel(activePet.level)
                                Text(
                                    text = "${activePet.name} • Lv.${activePet.level} ($lifeStage)",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${speciesSpec.name} • ${speciesSpec.element} • ${activePet.finishEnum.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_CLICK)
                                        onToggleFavorite(activePet)
                                    },
                                    modifier = Modifier.testTag("favorite_pet_button")
                                ) {
                                    Icon(
                                        imageVector = if (activePet.favoriteFlag) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Toggle favorite",
                                        tint = if (activePet.favoriteFlag) CoralPop else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                                        showLoreDialog = true
                                    },
                                    modifier = Modifier.testTag("pet_lore_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = "Inspect pet lore and DNA",
                                        tint = GoldCoin
                                    )
                                }
                            }
                        }
                    }

                    // Clean Material 3 Game Care Dashboard + Actions
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PuffleCareDashboard(
                            puffleState = puffleState,
                            onCareAction = { action -> onCareAction(activePet, action) },
                            onTogglePeriodicUpdates = onTogglePeriodicUpdates
                        )

                        // Quick Rollo Rush Launch + Abilities
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    SoundEngine.play(SoundEffect.UI_CONFIRM)
                                    onPlayRolloRush()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(50.dp)
                                    .testTag("launch_rollo_rush_button")
                            ) {
                                Icon(Icons.Filled.SportsEsports, contentDescription = "Play Rollo Rush")
                                Spacer(Modifier.width(8.dp))
                                Text("Rollo Rush!", style = MaterialTheme.typography.titleMedium)
                            }

                            OutlinedButton(
                                onClick = {
                                    SoundEngine.play(SoundEffect.UI_CLICK)
                                    showAbilitiesDialog = true
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("manage_abilities_button")
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = "Abilities", tint = GoldCoin)
                                Spacer(Modifier.width(6.dp))
                                Text("Powers (${activePet.abilities.size})")
                            }
                        }

                        // Active Abilities Chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activePet.abilityEnums.forEach { ability ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "⚡ ${ability.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldCoin,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            activePet.rareMutationEnum?.let { rare ->
                                Surface(
                                    color = VioletPrism.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, VioletPrism)
                                ) {
                                    Text(
                                        text = "★ ${rare.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pet Collection, Quests & Creator Forge Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Puffles (${pets.size})",
                    style = MaterialTheme.typography.titleLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            showQuestsDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("open_quests_button")
                    ) {
                        Icon(Icons.Filled.Explore, contentDescription = "Quests and Boss Raids", tint = GoldCoin)
                        Spacer(Modifier.width(4.dp))
                        Text("Quests")
                    }
                    OutlinedButton(
                        onClick = {
                            SoundEngine.play(SoundEffect.CREATOR_HARMONICS)
                            ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.5f, 0.5f)
                            showCreatorForge = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("open_creator_forge_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Creator Forge")
                        Spacer(Modifier.width(4.dp))
                        Text("Forge")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(pets, key = { it.id }) { pet ->
                    val isSelected = pet.id == activePet?.id
                    Card(
                        onClick = {
                            SoundEngine.playSpeciesVoice(pet.speciesId)
                            onSelectPet(pet.id)
                        },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) CyanPulse else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .width(118.dp)
                            .testTag("pet_card_${pet.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PuffleAvatarCanvas(
                                pet = pet,
                                modifier = Modifier.size(68.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = pet.name,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Lv.${pet.level} • ${pet.lineageEnum.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLoreDialog && activePet != null) {
        PetLoreDnaDialog(
            pet = activePet,
            onDismiss = {
                SoundEngine.play(SoundEffect.UI_CANCEL)
                showLoreDialog = false
            }
        )
    }

    if (showAbilitiesDialog && activePet != null) {
        AbilityManagerDialog(
            pet = activePet,
            coins = profile.coins,
            onToggleAbility = { ab ->
                SoundEngine.play(SoundEffect.ABILITY_SUGAR_NOVA)
                ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.5f, 0.4f)
                onToggleAbility(activePet, ab)
            },
            onDismiss = { showAbilitiesDialog = false }
        )
    }

    if (showCreatorForge) {
        CreatorForgeDialog(
            profile = profile,
            onCreate = { name, sp, hex, fin, eye, anim ->
                SoundEngine.play(SoundEffect.CREATOR_HARMONICS)
                ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.5f, 0.5f)
                onCreateCustomPet(name, sp, hex, fin, eye, anim)
                showCreatorForge = false
            },
            onDismiss = {
                SoundEngine.play(SoundEffect.UI_CANCEL)
                showCreatorForge = false
            }
        )
    }

    if (showQuestsDialog) {
        QuestsAndBossesDialog(
            activePet = activePet,
            onCompleteQuest = { quest ->
                if (quest.isBossRaid) {
                    SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                    ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.5f, 0.45f)
                } else {
                    SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                    ParticleBus.emit(BurstStyle.FIREWORKS, 0.5f, 0.45f)
                }
                onCompleteQuest(quest)
                showQuestsDialog = false
            },
            onDismiss = {
                SoundEngine.play(SoundEffect.UI_CANCEL)
                showQuestsDialog = false
            }
        )
    }
}

@Composable
private fun BadgePill(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.22f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private fun rarityColor(rarity: String): Color = when (rarity) {
    "Creator-Class" -> Color(0xFFF472B6)
    "Mythic" -> Color(0xFFA855F7)
    "Legendary" -> Color(0xFFFACC15)
    "Epic" -> Color(0xFF38BDF8)
    "Rare" -> Color(0xFF34D399)
    else -> Color(0xFF94A3B8)
}

@Composable
private fun EmptySanctuaryCard(onCreateClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Welcome to Sprite Hollow!", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(
                "Create a custom Puffle in the Creator Forge or hatch an egg from your Hatchery.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Button(onClick = onCreateClick, modifier = Modifier.height(48.dp)) {
                Text("Open Creator Forge")
            }
        }
    }
}

@Composable
private fun PetLoreDnaDialog(pet: PetRecord, onDismiss: () -> Unit) {
    val spec = GameCatalog.getSpecies(pet.speciesId)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${pet.name} • Lore & Genome") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${spec.name} (${spec.originRealm})", style = MaterialTheme.typography.titleMedium, color = CyanPulse)
                Text(
                    "Family: ${spec.family} • Element: ${spec.element} • Bloodline: ${spec.bloodline}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MintGlow
                )
                Text(
                    "Stage: ${lifeStageLabel(pet.level)} (Lv.${pet.level}) • Personality: ${spec.personality} • Favorite Food: ${spec.favoriteFood}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(spec.loreStory, style = MaterialTheme.typography.bodyMedium)
                if (pet.customLoreNote.isNotBlank()) {
                    Text("Keeper's Note: ${pet.customLoreNote}", style = MaterialTheme.typography.bodyMedium, color = GoldCoin)
                }
                if (pet.parentNames.isNotEmpty()) {
                    Text("Lineage Parents: ${pet.parentNames.joinToString(" × ")} (Gen ${pet.generation})", style = MaterialTheme.typography.labelLarge)
                }
                Text("Dominant Genes:", style = MaterialTheme.typography.labelLarge, color = MintGlow)
                Text(
                    pet.dominantGenes.joinToString(", ") { GeneticsEngine.describeGeneCode(it) },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Hidden Recessive Carrier Genes:", style = MaterialTheme.typography.labelLarge, color = VioletPrism)
                Text(
                    pet.recessiveGenes.joinToString(", ") { GeneticsEngine.describeGeneCode(it) },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Physical Mutations: ${pet.mutationEnums.joinToString { it.label }.ifBlank { "None" }}", style = MaterialTheme.typography.bodyMedium)
                pet.rareMutationEnum?.let { rare ->
                    Text("Rare Mutation — ${rare.title}: ${rare.lore}", style = MaterialTheme.typography.bodyMedium, color = GoldCoin)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun AbilityManagerDialog(
    pet: PetRecord,
    coins: Long,
    onToggleAbility: (PetAbility) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Powers & Abilities (${pet.abilities.size}/6)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Equip up to 6 abilities for Rollo Rush! Learning a new power costs 40 Coins (Balance: $coins).",
                    style = MaterialTheme.typography.bodyMedium
                )
                PetAbility.entries.forEach { ability ->
                    val active = ability.name in pet.abilities
                    Surface(
                        onClick = { onToggleAbility(ability) },
                        color = if (active) CyanPulse.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (active) CyanPulse else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ability.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(ability.rollyEffect, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (active) {
                                Icon(Icons.Filled.Check, contentDescription = "Active", tint = CyanPulse)
                            } else {
                                Text("40c", style = MaterialTheme.typography.labelSmall, color = GoldCoin)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreatorForgeDialog(
    profile: UserProfile,
    onCreate: (String, String, String, FinishStyle, EyeStyle, AnimationStyle) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedSpeciesId by remember { mutableStateOf(profile.unlockedSpecies.firstOrNull() ?: "frost_puffle") }
    var selectedColorHex by remember { mutableStateOf(GameCatalog.colorSwatches.first().hex) }
    var selectedFinish by remember { mutableStateOf(FinishStyle.HOLOGRAPHIC) }
    var selectedEye by remember { mutableStateOf(EyeStyle.STARRY) }
    var selectedAnim by remember { mutableStateOf(AnimationStyle.BOUNCY) }

    val previewPet = remember(name, selectedSpeciesId, selectedColorHex, selectedFinish, selectedEye, selectedAnim) {
        GeneticsEngine.createStarterPet("preview", selectedSpeciesId, name.ifBlank { "New Puff" }).copy(
            primaryColorHex = selectedColorHex,
            finishStyle = selectedFinish.name,
            eyeStyle = selectedEye.name,
            animationStyle = selectedAnim.name
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Creator Forge (100 Coins)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PuffleAvatarCanvas(pet = previewPet, modifier = Modifier.size(110.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("Puffle Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Unlocked Species", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    profile.unlockedSpecies.forEach { spId ->
                        val spec = GameCatalog.getSpecies(spId)
                        FilterChip(
                            selected = selectedSpeciesId == spId,
                            onClick = { selectedSpeciesId = spId },
                            label = { Text(spec.name) }
                        )
                    }
                }
                Text("Color Coat", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameCatalog.colorSwatches.forEach { swatch ->
                        val c = Color(GeneticsEngine.parseHexSafe(swatch.hex))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (selectedColorHex == swatch.hex) 3.dp else 1.dp,
                                    color = if (selectedColorHex == swatch.hex) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = swatch.hex }
                        )
                    }
                }
                Text("Sprite Finish", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FinishStyle.entries.forEach { fin ->
                        FilterChip(
                            selected = selectedFinish == fin,
                            onClick = { selectedFinish = fin },
                            label = { Text(fin.label) }
                        )
                    }
                }
                Text("Eyes & Animation", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EyeStyle.entries.forEach { eye ->
                        FilterChip(
                            selected = selectedEye == eye,
                            onClick = { selectedEye = eye },
                            label = { Text(eye.label) }
                        )
                    }
                    AnimationStyle.entries.forEach { anim ->
                        FilterChip(
                            selected = selectedAnim == anim,
                            onClick = { selectedAnim = anim },
                            label = { Text(anim.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, selectedSpeciesId, selectedColorHex, selectedFinish, selectedEye, selectedAnim) },
                enabled = profile.coins >= 100L
            ) {
                Text("Forge (100c)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun lifeStageLabel(level: Long): String = when {
    level >= 21L -> "Ancient"
    level >= 11L -> "Elder"
    level >= 6L -> "Adult"
    level >= 3L -> "Teen"
    else -> "Baby"
}

@Composable
private fun QuestsAndBossesDialog(
    activePet: PetRecord?,
    onCompleteQuest: (HollowQuest) -> Unit,
    onDismiss: () -> Unit
) {
    val petLevel = activePet?.level ?: 0L
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sprite Hollow Quests & Bosses") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (activePet != null) {
                        "Active Champion: ${activePet.name} (Lv.${activePet.level})"
                    } else {
                        "Select or create a Puffle to embark on quests!"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanPulse
                )
                GameCatalog.questsList.forEach { quest ->
                    val eligible = activePet != null && petLevel >= quest.requiredLevel
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (quest.isBossRaid) CoralPop.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (quest.isBossRaid) CoralPop else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = quest.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (quest.isBossRaid) CoralPop else GoldCoin
                            )
                            Text(quest.description, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Reward: ${quest.rewardLabel} • Req: Lv.${quest.requiredLevel}+",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintGlow
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { onCompleteQuest(quest) },
                                enabled = eligible,
                                modifier = Modifier.fillMaxWidth().height(44.dp).testTag("claim_${quest.id}")
                            ) {
                                Text(
                                    when {
                                        activePet == null -> "Need Active Puffle"
                                        !eligible -> "Reach Lv.${quest.requiredLevel}"
                                        quest.isBossRaid -> "Challenge Boss Raid!"
                                        else -> "Complete Quest"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
