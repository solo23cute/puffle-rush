package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.model.EggRecord
import com.example.data.model.PetRecord
import com.example.data.model.UserProfile
import com.example.domain.GeneticsEngine
import com.example.ui.components.BurstStyle
import com.example.ui.components.EggAvatarCanvas
import com.example.ui.components.ParticleBus
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreedingHatcheryScreen(
    profile: UserProfile,
    pets: List<PetRecord>,
    eggs: List<EggRecord>,
    onTapEgg: (EggRecord) -> Unit,
    onHatchEgg: (EggRecord, String) -> Unit,
    onBreedParents: (List<PetRecord>) -> Unit,
    onBuySpeciesEgg: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tribridMode by remember { mutableStateOf(false) }
    val selectedParentIds = remember { mutableStateListOf<String>() }
    var eggPendingHatch by remember { mutableStateOf<EggRecord?>(null) }
    var hatchNameInput by remember { mutableStateOf("") }

    val maxParents = if (tribridMode) 3 else 2
    val selectedParents = remember(selectedParentIds.toList(), pets) {
        selectedParentIds.mapNotNull { id -> pets.firstOrNull { it.id == id } }
    }
    val preview = remember(selectedParents) { GeneticsEngine.previewBreeding(selectedParents) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
            // Hatchery Hero Banner
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(128.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hatchery_incubator),
                        contentDescription = "Crystal Hatchery Incubator",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.62f)
                    )
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                                    Color.Transparent
                                )
                            )
                        )
                    )
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart).padding(16.dp)
                    ) {
                        Text("Hatchery & Gene Splicer", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Tap eggs to warm & hatch, or splice 2–3 parents to mix colors, mutations & hidden powers!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Incubator Eggs Section
            Text("Incubator (${eggs.size})", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))

            if (eggs.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No eggs incubating! Breed parents below or adopt a Wild Egg.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    eggs.forEach { egg ->
                        Card(
                            onClick = {
                                if (egg.hatchReadyFlag || egg.tapsRemaining <= 0L) {
                                    SoundEngine.play(SoundEffect.UI_CONFIRM)
                                    hatchNameInput = egg.eggName.removeSuffix(" Egg").take(24)
                                    eggPendingHatch = egg
                                } else {
                                    SoundEngine.play(SoundEffect.EGG_TAP)
                                    ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.5f, 0.35f)
                                    onTapEgg(egg)
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.5.dp,
                                if (egg.hatchReadyFlag) MintGlow else CyanPulse.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.width(164.dp).testTag("egg_card_${egg.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                EggAvatarCanvas(egg = egg, modifier = Modifier.size(86.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(egg.eggName, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                Text(
                                    text = "${egg.lineageType} • ${egg.finishEnum.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanPulse,
                                    maxLines = 1
                                )
                                egg.rareMutationEnum?.let { rare ->
                                    Text(
                                        text = "★ ${rare.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldCoin,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    color = if (egg.hatchReadyFlag) MintGlow else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (egg.hatchReadyFlag || egg.tapsRemaining <= 0L) "TAP TO HATCH!"
                                        else "Warm Egg (${egg.tapsRemaining} taps)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (egg.hatchReadyFlag) Color(0xFF042F24) else Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Breeding Lab Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Biotech, contentDescription = "Genetics Lab", tint = VioletPrism)
                    Spacer(Modifier.width(6.dp))
                    Text("Genetics & Breeding Lab", style = MaterialTheme.typography.titleLarge)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !tribridMode,
                        onClick = {
                            tribridMode = false
                            while (selectedParentIds.size > 2) selectedParentIds.removeAt(selectedParentIds.lastIndex)
                        },
                        label = { Text("2P Hybrid") }
                    )
                    FilterChip(
                        selected = tribridMode,
                        onClick = { tribridMode = true },
                        label = { Text("3P Tri-Brid") }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Pick $maxParents parents (${selectedParents.size}/$maxParents selected) to preview hidden genes & rare combo mutations:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pets.forEach { pet ->
                    val chosen = pet.id in selectedParentIds
                    Card(
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_CLICK)
                            if (chosen) {
                                selectedParentIds.remove(pet.id)
                            } else {
                                if (selectedParentIds.size >= maxParents) {
                                    selectedParentIds.removeAt(0)
                                }
                                selectedParentIds.add(pet.id)
                            }
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = if (chosen) VioletPrism.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.5.dp, if (chosen) VioletPrism else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.width(114.dp).testTag("breed_parent_${pet.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PuffleAvatarCanvas(pet = pet, modifier = Modifier.size(60.dp))
                            Text(pet.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            Text(pet.finishEnum.label, style = MaterialTheme.typography.labelSmall, color = CyanPulse, maxLines = 1)
                        }
                    }
                }
            }

            if (preview != null) {
                Spacer(Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "DNA Forecast: ${preview.lineageType.label}",
                                style = MaterialTheme.typography.titleMedium,
                                color = VioletPrism
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Blended:", style = MaterialTheme.typography.labelSmall)
                                Box(
                                    modifier = Modifier.size(20.dp).clip(CircleShape)
                                        .background(Color(GeneticsEngine.parseHexSafe(preview.blendedPrimaryHex)))
                                        .border(1.dp, Color.White, CircleShape)
                                )
                                Box(
                                    modifier = Modifier.size(20.dp).clip(CircleShape)
                                        .background(Color(GeneticsEngine.parseHexSafe(preview.blendedSecondaryHex)))
                                        .border(1.dp, Color.White, CircleShape)
                                )
                            }
                        }

                        Text(
                            "Possible Finishes: ${preview.possibleFinishes.joinToString { it.label }}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "Possible Mutations: ${preview.possibleMutations.joinToString { it.label }.ifBlank { "Random Trait" }}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "Abilities Pool: ${preview.possibleAbilities.joinToString { it.label }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MintGlow
                        )
                        Text(
                            "Hidden Recessive Carriers: ${preview.hiddenCarrierGenes.joinToString { GeneticsEngine.describeGeneCode(it) }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (preview.potentialRareMutations.isNotEmpty()) {
                            Surface(
                                color = GoldCoin.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GoldCoin)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        "★ RARE MUTATION MATCH (${preview.rareMutationChancePercent}% chance!)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldCoin
                                    )
                                    Text(
                                        preview.potentialRareMutations.joinToString { "${it.label} (+${it.bonusAbility.label})" },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        val breedCost = if (tribridMode) 90L else 50L
                        Button(
                            onClick = {
                                SoundEngine.play(SoundEffect.BREED_VORTEX)
                                ParticleBus.emit(BurstStyle.RAINBOW_VORTEX, 0.5f, 0.5f)
                                onBreedParents(selectedParents)
                                selectedParentIds.clear()
                            },
                            enabled = selectedParents.size == maxParents && profile.coins >= breedCost,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("breed_splice_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = "Breed Egg")
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (tribridMode) "Tri-Brid Splice ($breedCost Coins)"
                                else "Breed Hybrid Egg ($breedCost Coins)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Quick Wild Egg Adoption
            Text("Adopt Wild & Unlocked Eggs", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 18.dp)
            ) {
                profile.unlockedSpecies.forEach { spId ->
                    val spec = GameCatalog.getSpecies(spId)
                    Surface(
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_CLICK)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.5f, 0.6f)
                            onBuySpeciesEgg(spId)
                        },
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Egg, contentDescription = spec.name, tint = GoldCoin, modifier = Modifier.size(18.dp))
                            Text("${spec.name} (${spec.eggCostCoins}c)", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    eggPendingHatch?.let { egg ->
        AlertDialog(
            onDismissRequest = { eggPendingHatch = null },
            title = { Text("Hatch Your New Puffle!") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EggAvatarCanvas(egg = egg, modifier = Modifier.size(96.dp))
                    Text("${egg.eggName} • ${egg.finishEnum.label}", style = MaterialTheme.typography.labelLarge, color = CyanPulse)
                    egg.rareMutationEnum?.let { rare ->
                        Text("★ Rare Mutation Unlocked: ${rare.title}!", style = MaterialTheme.typography.labelLarge, color = GoldCoin)
                    }
                    OutlinedTextField(
                        value = hatchNameInput,
                        onValueChange = { if (it.length <= 24) hatchNameInput = it },
                        label = { Text("Name your new Puffle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (egg.rareMutationId != null || egg.lineageType == "TRIBRID") {
                            SoundEngine.play(SoundEffect.LEGENDARY_CHOIR)
                            ParticleBus.emit(BurstStyle.CREATOR_STORM, 0.5f, 0.45f)
                        } else {
                            SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                            ParticleBus.emit(BurstStyle.FIREWORKS, 0.5f, 0.45f)
                        }
                        onHatchEgg(egg, hatchNameInput)
                        eggPendingHatch = null
                    },
                    modifier = Modifier.testTag("confirm_hatch_button")
                ) {
                    Text("Hatch!")
                }
            },
            dismissButton = {
                TextButton(onClick = { eggPendingHatch = null }) { Text("Cancel") }
            }
        )
    }
}
