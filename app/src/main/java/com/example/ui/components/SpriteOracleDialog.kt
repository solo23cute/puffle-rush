package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ai.OracleUiState
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.model.PetRecord
import com.example.data.model.SanctuaryLevel
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.theme.VioletPrism

@Composable
fun SpriteOracleDialog(
    uiState: OracleUiState,
    activePet: PetRecord?,
    currentLevel: SanctuaryLevel,
    onAskQuestion: (String) -> Unit,
    onDivineProphecy: () -> Unit,
    onDismiss: () -> Unit
) {
    var questionText by remember { mutableStateOf("") }
    var lastActionWasProphecy by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, CyanPulse.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = VioletPrism.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Sprite Oracle",
                                tint = GoldCoin,
                                modifier = Modifier.padding(8.dp).size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Sprite Oracle",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Lv.${currentLevel.levelNumber} ${currentLevel.title} • ${activePet?.name ?: "Bluey"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanPulse
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_CANCEL)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("oracle_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Sprite Oracle")
                    }
                }

                // Quick Prophecy Card trigger + quick fantasy prompts
                Button(
                    onClick = {
                        SoundEngine.play(SoundEffect.UNLOCK_BELLS)
                        lastActionWasProphecy = true
                        onDivineProphecy()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("oracle_prophecy_button")
                ) {
                    Icon(Icons.Filled.Psychology, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Divine Island Prophecy Card")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickPrompts = listOf(
                        "Best Event Strategy" to "How should my Puffle play Rainbow Bridge, Coin Storm, and Boss Encounter events?",
                        "Secret Breeding Hint" to "Which species pairs unlock the rarest mutations in Sprite Hollow?",
                        "Blue Sprite Lore" to "Tell a short joyful story about Blue Sprite Puffles surfing above the turquoise ocean."
                    )
                    quickPrompts.forEach { (chipLabel, fullQuestion) ->
                        AssistChip(
                            onClick = {
                                SoundEngine.play(SoundEffect.UI_CLICK)
                                lastActionWasProphecy = false
                                questionText = fullQuestion
                                onAskQuestion(fullQuestion)
                            },
                            label = { Text(chipLabel) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { if (it.length <= 220) questionText = it },
                        label = { Text("Ask about biomes, events, or Puffles...") },
                        maxLines = 2,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("oracle_question_input")
                    )
                    Button(
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_CONFIRM)
                            lastActionWasProphecy = false
                            onAskQuestion(questionText)
                        },
                        enabled = questionText.isNotBlank() && uiState !is OracleUiState.Loading,
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("oracle_ask_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Ask Oracle")
                    }
                }

                when (uiState) {
                    is OracleUiState.Idle -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tap \"Divine Island Prophecy Card\" or ask any question to receive live Gemini wisdom for your rolling Puffle adventure!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    is OracleUiState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(color = CyanPulse, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Gazing into the Crystal Ocean...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    is OracleUiState.Streaming -> {
                        Surface(
                            color = CyanPulse.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.text,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    is OracleUiState.Success -> {
                        val prophecy = uiState.prophecy
                        if (prophecy != null) {
                            Surface(
                                color = VioletPrism.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, GoldCoin.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "★ ${prophecy.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldCoin
                                    )
                                    Text(
                                        text = prophecy.prophecy,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.Explore, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Biome: ${prophecy.recommendedBiome}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CyanPulse
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = MintGlow, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Power-Up: ${prophecy.recommendedPowerUp}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MintGlow
                                        )
                                    }
                                    Text(
                                        text = "Secret Hint: ${prophecy.luckyComboHint}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = MintGlow.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MintGlow.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    is OracleUiState.Error -> {
                        Surface(
                            color = CoralPop.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CoralPop),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = CoralPop)
                                    Text(
                                        text = "Oracle Connection Issue",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CoralPop
                                    )
                                }
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (lastActionWasProphecy) onDivineProphecy()
                                        else if (questionText.isNotBlank()) onAskQuestion(questionText)
                                        else onDivineProphecy()
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
