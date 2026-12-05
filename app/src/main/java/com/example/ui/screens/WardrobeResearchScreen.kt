package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.SpeciesColorPresets
import com.example.data.catalog.WardrobeSlot
import com.example.data.model.AnimationStyle
import com.example.data.model.EyeStyle
import com.example.data.model.FinishStyle
import com.example.data.model.PetRecord
import com.example.data.model.TrailStyle
import com.example.data.model.UserProfile
import com.example.domain.GeneticsEngine
import com.example.ui.components.BurstStyle
import com.example.ui.components.CoatSwatch
import com.example.ui.components.ParticleBus
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardrobeResearchScreen(
    profile: UserProfile,
    activePet: PetRecord?,
    onBuyAndEquipItem: (PetRecord, String) -> Unit,
    onClearSlot: (PetRecord, WardrobeSlot) -> Unit,
    onCustomizeAppearance: (
        pet: PetRecord,
        name: String,
        tintHex: String?,
        finish: FinishStyle,
        eye: EyeStyle,
        anim: AnimationStyle,
        loreNote: String
    ) -> Unit,
    onUnlockSpecies: (String) -> Unit,
    selectedTrail: TrailStyle = TrailStyle.AURORA_STREAM,
    onResetTrail: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = {
                        SoundEngine.play(SoundEffect.UI_CLICK)
                        selectedTab = 0
                    },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    icon = { Icon(Icons.Filled.Checkroom, contentDescription = null) },
                    modifier = Modifier.testTag("tab_wardrobe_studio")
                ) {
                    Text("Style & Shop")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = {
                        SoundEngine.play(SoundEffect.UI_CLICK)
                        selectedTab = 1
                    },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Filled.Science, contentDescription = null) },
                    modifier = Modifier.testTag("tab_research_codex")
                ) {
                    Text("Research & Lore")
                }
            }

            Spacer(Modifier.height(12.dp))

            if (selectedTab == 0) {
                WardrobeStyleContent(
                    profile = profile,
                    activePet = activePet,
                    selectedTrail = selectedTrail,
                    onBuyAndEquipItem = onBuyAndEquipItem,
                    onClearSlot = onClearSlot,
                    onResetTrail = onResetTrail,
                    onCustomizeAppearance = onCustomizeAppearance
                )
            } else {
                ResearchCodexContent(
                    profile = profile,
                    onUnlockSpecies = onUnlockSpecies
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WardrobeStyleContent(
    profile: UserProfile,
    activePet: PetRecord?,
    selectedTrail: TrailStyle,
    onBuyAndEquipItem: (PetRecord, String) -> Unit,
    onClearSlot: (PetRecord, WardrobeSlot) -> Unit,
    onResetTrail: () -> Unit,
    onCustomizeAppearance: (PetRecord, String, String?, FinishStyle, EyeStyle, AnimationStyle, String) -> Unit
) {
    if (activePet == null) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Text("Hatch or create a Puffle first to customize its style!", modifier = Modifier.padding(16.dp))
        }
        return
    }

    var selectedSlot by remember { mutableStateOf(WardrobeSlot.HAT) }
    var draftName by remember(activePet.id) { mutableStateOf(activePet.name) }
    var draftLore by remember(activePet.id) { mutableStateOf(activePet.customLoreNote) }
    var draftTint by remember(activePet.id, activePet.customTintHex) { mutableStateOf(activePet.customTintHex) }
    var draftFinish by remember(activePet.id, activePet.finishStyle) { mutableStateOf(activePet.finishEnum) }
    var draftEye by remember(activePet.id, activePet.eyeStyle) { mutableStateOf(activePet.eyeEnum) }
    var draftAnim by remember(activePet.id, activePet.animationStyle) { mutableStateOf(activePet.animationEnum) }
    val speciesCoats = remember(activePet.speciesId) { SpeciesColorPresets.forSpecies(activePet.speciesId) }

    val previewPet = activePet.copy(
        name = draftName.ifBlank { activePet.name },
        customTintHex = draftTint,
        finishStyle = draftFinish.name,
        eyeStyle = draftEye.name,
        animationStyle = draftAnim.name
    )

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PuffleAvatarCanvas(pet = previewPet, modifier = Modifier.size(150.dp))
            Text("Styling ${activePet.name} • Balance: ${profile.coins} Coins", style = MaterialTheme.typography.titleMedium, color = GoldCoin)

            // Clothing & Accessories Shop
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WardrobeSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = {
                                SoundEngine.play(SoundEffect.UI_CLICK)
                                selectedSlot = slot
                            },
                            label = { Text(slot.label) }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_CANCEL)
                            if (selectedSlot == WardrobeSlot.TRAIL) onResetTrail()
                            else onClearSlot(activePet, selectedSlot)
                        },
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(if (selectedSlot == WardrobeSlot.TRAIL) "Reset" else "Unequip")
                    }
                }

            val itemsForSlot = remember(selectedSlot) {
                GameCatalog.wardrobeItems.filter { it.slot == selectedSlot }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsForSlot.forEach { item ->
                    val owned = item.id in profile.unlockedOutfits || item.coinCost == 0L
                    val equipped = when (item.slot) {
                        WardrobeSlot.HAT -> activePet.equippedHatId == item.id
                        WardrobeSlot.OUTFIT -> activePet.equippedOutfitId == item.id
                        WardrobeSlot.ACCESSORY -> activePet.equippedAccessoryId == item.id
                        WardrobeSlot.TRAIL -> selectedTrail.wardrobeId == item.id
                    }
                    Surface(
                        onClick = {
                            SoundEngine.play(if (owned) SoundEffect.UI_CLICK else SoundEffect.UNLOCK_BELLS)
                            ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.5f, 0.35f)
                            onBuyAndEquipItem(activePet, item.id)
                        },
                        color = if (equipped) CyanPulse.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (equipped) CyanPulse else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth().testTag("wardrobe_item_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape)
                                        .background(Color(GeneticsEngine.parseHexSafe(item.primaryHex)))
                                        .border(2.dp, Color(GeneticsEngine.parseHexSafe(item.accentHex)), CircleShape)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(item.name, style = MaterialTheme.typography.labelLarge)
                                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (equipped) {
                                Icon(Icons.Filled.Check, contentDescription = "Equipped", tint = CyanPulse)
                            } else if (owned) {
                                Text("Equip", style = MaterialTheme.typography.labelLarge, color = MintGlow)
                            } else {
                                Text("${item.coinCost}c", style = MaterialTheme.typography.labelLarge, color = GoldCoin)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text("Colors, Sprite Finishes & Styles", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))

            // Species coat presets: creature families that ship several reference variants.
            if (speciesCoats.isNotEmpty()) {
                Text(
                    "${GameCatalog.getSpecies(activePet.speciesId).name} Coats",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    speciesCoats.forEach { preset ->
                        CoatSwatch(
                            swatch = preset,
                            selected = draftTint == preset.hex,
                            onSelect = { picked ->
                                SoundEngine.play(SoundEffect.UI_CLICK)
                                draftTint = picked.hex
                            }
                        )
                    }
                }
            }

            // Color Swatches
            Text(
                "All Colors",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start)
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = draftTint == null,
                    onClick = { draftTint = null },
                    label = { Text("Natural Gene") }
                )
                GameCatalog.colorSwatches.forEach { swatch ->
                    CoatSwatch(
                        swatch = swatch,
                        selected = draftTint == swatch.hex,
                        onSelect = { picked ->
                            SoundEngine.play(SoundEffect.UI_CLICK)
                            draftTint = picked.hex
                        }
                    )
                }
            }

            // Finishes
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                FinishStyle.entries.forEach { fin ->
                    FilterChip(
                        selected = draftFinish == fin,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_HOVER_CHIME)
                            draftFinish = fin
                        },
                        label = { Text(fin.label) }
                    )
                }
            }

            // Eye & Animation styles
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                EyeStyle.entries.forEach { eye ->
                    FilterChip(
                        selected = draftEye == eye,
                        onClick = { draftEye = eye },
                        label = { Text(eye.label) }
                    )
                }
                AnimationStyle.entries.forEach { anim ->
                    FilterChip(
                        selected = draftAnim == anim,
                        onClick = { draftAnim = anim },
                        label = { Text(anim.label) }
                    )
                }
            }

            OutlinedTextField(
                value = draftName,
                onValueChange = { if (it.length <= 28) draftName = it },
                label = { Text("Pet Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = draftLore,
                onValueChange = { if (it.length <= 160) draftLore = it },
                label = { Text("Custom Lore Memory") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    SoundEngine.play(SoundEffect.UI_CONFIRM)
                    ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.5f, 0.35f)
                    onCustomizeAppearance(activePet, draftName, draftTint, draftFinish, draftEye, draftAnim, draftLore)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_pet_style_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = "Save Style")
                Spacer(Modifier.width(8.dp))
                Text("Save Style & Coat", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun ResearchCodexContent(
    profile: UserProfile,
    onUnlockSpecies: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    "Species Research Lab • ${profile.researchPoints} RP Available",
                    style = MaterialTheme.typography.titleMedium,
                    color = MintGlow
                )
                Text(
                    "Earn Research Points (RP) by caring for Puffles and running Rollo Rush! Unlocking a species grants its full lore and a free Research Egg.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        GameCatalog.speciesList.forEach { spec ->
            val unlocked = spec.id in profile.unlockedSpecies
            val samplePet = remember(spec.id) { GeneticsEngine.createStarterPet("codex", spec.id, spec.name) }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (unlocked) MintGlow.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PuffleAvatarCanvas(pet = samplePet, modifier = Modifier.size(72.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(spec.name, style = MaterialTheme.typography.titleMedium)
                            Surface(color = VioletPrism.copy(alpha = 0.25f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    spec.inspirationTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            "${spec.family} • ${spec.element} • ${spec.bloodline}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPulse
                        )
                        Text(
                            "Habitat: ${spec.originRealm} • Fav Food: ${spec.favoriteFood}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintGlow
                        )
                        Text(spec.loreStory, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "Powers: ${spec.startingAbilities.joinToString { it.label }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldCoin
                        )
                        if (!unlocked) {
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                                    ParticleBus.emit(BurstStyle.FIREWORKS, 0.5f, 0.45f)
                                    onUnlockSpecies(spec.id)
                                },
                                enabled = profile.researchPoints >= spec.researchCostRp,
                                modifier = Modifier.height(42.dp).testTag("research_unlock_${spec.id}")
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Research (${spec.researchCostRp} RP)")
                            }
                        } else {
                            Text("✓ Unlocked in Codex", style = MaterialTheme.typography.labelLarge, color = MintGlow)
                        }
                    }
                }
            }
        }

        // Rare Mutation Grimoire
        Text("Rare Mutation Breeding Recipes", style = MaterialTheme.typography.titleLarge)
        GameCatalog.rareComboRecipes.forEach { recipe ->
            val discovered = recipe.mutation.name in profile.discoveredMutations
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (discovered) GoldCoin.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (discovered) GoldCoin else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("★ ${recipe.mutation.title}", style = MaterialTheme.typography.titleMedium, color = GoldCoin)
                        Text(
                            if (discovered) "DISCOVERED" else "SECRET",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (discovered) MintGlow else CoralPop
                        )
                    }
                    Text(recipe.mutation.lore, style = MaterialTheme.typography.bodyMedium)
                    Text("Recipe Hint: ${recipe.hint}", style = MaterialTheme.typography.labelSmall, color = CyanPulse)
                    Text("Grants Power: ${recipe.mutation.bonusAbility.label}", style = MaterialTheme.typography.labelSmall, color = MintGlow)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
