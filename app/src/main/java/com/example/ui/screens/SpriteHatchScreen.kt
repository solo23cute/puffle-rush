package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SpriteEggTier
import com.example.data.model.SpritePet
import com.example.data.model.SpritePetRoster
import kotlin.random.Random

@Composable
fun SpriteHatchScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    var selectedTier by remember { mutableStateOf(SpriteEggTier.MEADOW) }
    val owned = remember { mutableStateListOf<SpritePet>() }
    var lastHatched by remember { mutableStateOf<SpritePet?>(null) }
    var showResult by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Sprite Hatch", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = onBack, modifier = Modifier.testTag("hatch_back")) { Text("Back") }
        }

        Text(
            "Pick an egg tier, then hatch to grow your Sprite Puffle roster.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SpriteEggTier.entries.forEach { tier ->
                OutlinedButton(
                    onClick = { selectedTier = tier },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(tier.label.removeSuffix(" Egg"), maxLines = 1)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(selectedTier.label, style = MaterialTheme.typography.titleLarge)
                Text("Cost: ${selectedTier.costCoins} coins + ${selectedTier.costGems} gems")
                Button(
                    onClick = {
                        val pet = SpritePetRoster.hatch(selectedTier, Random.Default)
                        owned.add(pet)
                        lastHatched = pet
                        showResult = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hatch_button")
                ) {
                    Icon(Icons.Filled.Egg, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Hatch ${selectedTier.label}")
                }
            }
        }

        Text("Roster (${owned.size})", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(owned) { pet ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(android.graphics.Color.parseColor(pet.colorHex)), RoundedCornerShape(16.dp))
                        )
                        Column {
                            Text(pet.name, fontWeight = FontWeight.SemiBold)
                            Text("${pet.tier.label} · ${pet.bonus}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    if (showResult && lastHatched != null) {
        AlertDialog(
            onDismissRequest = { showResult = false },
            confirmButton = { TextButton(onClick = { showResult = false }) { Text("OK") } },
            title = { Text("Hatched!") },
            text = { Text("${lastHatched!!.name} (${lastHatched!!.tier.label}) — ${lastHatched!!.bonus}") }
        )
    }
}
