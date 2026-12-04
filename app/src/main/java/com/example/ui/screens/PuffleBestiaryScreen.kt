package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.GameCatalog
import com.example.data.catalog.SpeciesDefinition
import com.example.data.model.PetRecord
import com.example.data.model.PuffleRarity
import com.example.data.model.PuffleStatLine
import com.example.data.model.UserProfile
import com.example.domain.PuffleStatSystem
import com.example.ui.components.GameBackButton
import com.example.ui.components.GamePanel
import com.example.ui.components.GameSectionHeader
import com.example.ui.components.MetaPill
import com.example.ui.components.MicroLabel
import com.example.ui.components.PuffleAvatarCanvas
import com.example.ui.components.TrackBar
import com.example.ui.components.gameHex
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * The Puffle roster: the active Puffle's full thirteen-stat sheet on top, then every species in
 * the catalog with its rarity, element and discovery state.
 */
@Composable
fun PuffleBestiaryScreen(
    profile: UserProfile,
    activePet: PetRecord?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ownedCount = GameCatalog.speciesList.count { it.id in profile.unlockedSpecies }
    val roster = GameCatalog.speciesList.sortedByDescending { PuffleStatSystem.rarityOf(it).tier }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameBackButton(onClick = onBack, modifier = Modifier.testTag("bestiary_back_button"))
                Column(modifier = Modifier.weight(1f)) {
                    MicroLabel("Collection", color = MintGlow)
                    Text(
                        text = "Puffles",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
                MetaPill(
                    text = "$ownedCount/${GameCatalog.speciesList.size}",
                    accent = if (ownedCount >= GameCatalog.speciesList.size) MintGlow else CyanPulse
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activePet != null) {
                    ActivePuffleSheet(pet = activePet)
                } else {
                    GamePanel(accent = CyanPulse.copy(alpha = 0.4f)) {
                        Text(
                            text = "No active Puffle yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Hatch or create a Puffle in Hatch & Breed to see its stats here.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                GameSectionHeader(
                    eyebrow = "Sprite Hollow roster",
                    title = "All species",
                    accent = MintGlow,
                    trailing = { MetaPill(text = "13 stats", accent = MintGlow) }
                )

                roster.forEach { species ->
                    SpeciesRow(
                        species = species,
                        owned = species.id in profile.unlockedSpecies
                    )
                }

                Text(
                    text = "Rarity follows the species' place in the catalog; lineage, finishes, mutations and abilities raise a Puffle above its base tier.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun ActivePuffleSheet(pet: PetRecord) {
    val rarity = PuffleStatSystem.rarityOf(pet)
    val stats = PuffleStatSystem.statsFor(pet)
    val accent = gameHex(rarity.accentHex)
    val species = GameCatalog.getSpecies(pet.speciesId)

    GamePanel(accent = accent, padding = 0.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.38f), Color(0xFF191233))
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    MicroLabel(species.element + " · " + pet.lineageEnum.label, color = Color.White.copy(alpha = 0.8f))
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = species.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 1
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetaPill(text = rarity.label, accent = accent, filled = true)
                        MetaPill(text = "Power ${stats.power}", accent = Color.White)
                        MetaPill(
                            text = "+${stats.coinBonus}% coins",
                            accent = GoldCoin
                        )
                    }
                }
                PuffleAvatarCanvas(pet = pet, modifier = Modifier.size(92.dp))
            }
        }

        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MicroLabel("Stat sheet", color = accent, modifier = Modifier.weight(1f))
                MicroLabel("Speed ${stats.speed} · Jump ${stats.jump}", color = TextSecondary)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    stats.lines.take(7).forEach { StatBar(it, accent) }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    stats.lines.drop(7).forEach { StatBar(it, accent) }
                }
            }
            if (pet.abilityEnums.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                MicroLabel("Abilities", color = TextSecondary)
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    pet.abilityEnums.take(4).forEach { ability ->
                        MetaPill(text = ability.label, accent = CyanPulse)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBar(line: PuffleStatLine, accent: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = line.label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
            Text(
                text = "${line.value}${line.suffix}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(3.dp))
        TrackBar(
            progress = line.value.toFloat() / line.max.toFloat(),
            accent = accent,
            height = 4.dp
        )
    }
}

@Composable
private fun SpeciesRow(species: SpeciesDefinition, owned: Boolean) {
    val rarity = PuffleStatSystem.rarityOf(species)
    val stats = PuffleStatSystem.statsForSpecies(species, rarity)
    val accent = gameHex(rarity.accentHex)

    GamePanel(
        accent = if (owned) accent else null,
        padding = 10.dp
    ) {
        Row(
            modifier = Modifier.testTag("bestiary_species_${species.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            SpeciesBall(species = species, modifier = Modifier.size(44.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = species.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (owned) TextPrimary else TextPrimary.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    MetaPill(text = rarity.label, accent = accent)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    MicroLabel(species.element, color = TextSecondary)
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary.copy(alpha = 0.5f)
                    )
                    MetaPill(text = "Spd ${stats.speed} · Luck ${stats.luck}", accent = TextSecondary)
                }
            }
            if (owned) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "In your Sanctuary",
                    tint = MintGlow,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Not yet discovered",
                        tint = TextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(13.dp)
                    )
                    Icon(
                        imageVector = Icons.Filled.Toll,
                        contentDescription = null,
                        tint = GoldCoin.copy(alpha = 0.8f),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${species.eggCostCoins}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

/** A tiny sprite-hollow ball in the species' own colours, used instead of full art in lists. */
@Composable
private fun SpeciesBall(species: SpeciesDefinition, modifier: Modifier = Modifier) {
    val primary = gameHex(species.defaultPrimaryHex)
    val secondary = gameHex(species.defaultSecondaryHex)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
    ) {
        val radius = size.minDimension * 0.34f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary, primary),
                center = center,
                radius = radius * 1.3f
            ),
            radius = radius,
            center = center
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = radius * 0.22f,
            center = Offset(center.x - radius * 0.35f, center.y - radius * 0.38f)
        )
        drawCircle(
            color = primary.copy(alpha = 0.9f),
            radius = radius * 0.16f,
            center = Offset(center.x + radius * 0.28f, center.y + radius * 0.22f)
        )
    }
}
