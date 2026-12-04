package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.data.catalog.CreatureTraits
import com.example.audio.SoundEngine
import com.example.ui.model.PuffleState
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintGlow
import com.example.ui.viewmodel.CareAction

@Composable
fun PuffleCareDashboard(
    puffleState: PuffleState,
    onCareAction: (CareAction) -> Unit,
    onTogglePeriodicUpdates: () -> Unit,
    modifier: Modifier = Modifier,
    /** Award shown on each care button, from the same rule used to pay it out. */
    coinPreview: (CareAction) -> Long = { it.coinReward }
) {
    val moodColor = when {
        puffleState.overallWellbeing >= 80L -> MintGlow
        puffleState.overallWellbeing >= 50L -> GoldCoin
        else -> CoralPop
    }

    val animatedWellbeing by animateFloatAsState(
        targetValue = (puffleState.overallWellbeing / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wellbeing_anim"
    )

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        modifier = modifier
            .fillMaxWidth()
            .auroraFrame(cornerRadius = 18.dp)
            .testTag("puffle_care_dashboard")
    ) {
        Surface(
            color = Color.Transparent,
            border = BorderStroke(1.2.dp, moodColor.copy(alpha = 0.45f)),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Wellbeing Gauge + Mood Summary + Live Periodic Ticker Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(56.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { animatedWellbeing },
                            color = moodColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 6.dp,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "${puffleState.overallWellbeing}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = moodColor
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${puffleState.name} Vitals",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(
                                        puffleState.moodLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = moodColor
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = moodColor.copy(alpha = 0.16f)
                                ),
                                border = BorderStroke(1.dp, moodColor.copy(alpha = 0.5f)),
                                modifier = Modifier.height(26.dp)
                            )
                        }
                        val styleLabel = puffleState.assetModel.creatureStyle.label
                            .ifBlank { puffleState.assetModel.tuftStyle.label }
                        val trait = CreatureTraits.forSpecies(puffleState.speciesId)
                        Text(
                            text = "$styleLabel • ${trait.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = trait.blurb,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FilterChip(
                        selected = puffleState.isPeriodicUpdatesActive,
                        onClick = {
                            SoundEngine.play(SoundEffect.UI_CLICK)
                            onTogglePeriodicUpdates()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (puffleState.isPeriodicUpdatesActive) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (puffleState.isPeriodicUpdatesActive) "Pause periodic stat updates" else "Resume periodic stat updates",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (puffleState.isPeriodicUpdatesActive) "Live #${puffleState.tickCount}" else "Paused",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("toggle_periodic_ticker_chip")
                    )
                }

                // Material 3 Animated Stat Gauges: Hunger, Happiness, Hygiene
                PuffleStatBarRow(
                    label = "Hunger",
                    value = puffleState.hunger,
                    isLowAlert = puffleState.isHungry,
                    alertText = "Hungry!",
                    icon = Icons.Filled.Restaurant,
                    barColor = CoralPop
                )
                PuffleStatBarRow(
                    label = "Happiness",
                    value = puffleState.happiness,
                    isLowAlert = puffleState.isBored,
                    alertText = "Bored!",
                    icon = Icons.Filled.Favorite,
                    barColor = MintGlow
                )
                PuffleStatBarRow(
                    label = "Hygiene",
                    value = puffleState.hygiene,
                    isLowAlert = puffleState.isDirty,
                    alertText = "Messy!",
                    icon = Icons.Filled.WaterDrop,
                    barColor = CyanPulse
                )

                // Material 3 Interactive Care Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardCareButton(
                        coins = coinPreview(CareAction.FEED),
                        action = CareAction.FEED,
                        icon = Icons.Filled.Restaurant,
                        accent = CoralPop,
                        testTag = "feed_pet_button",
                        modifier = Modifier.weight(1f)
                    ) {
                        SoundEngine.play(SoundEffect.CARE_FEED)
                        ParticleBus.emit(BurstStyle.SPARKLE_CLICK, 0.25f, 0.55f)
                        onCareAction(CareAction.FEED)
                    }
                    DashboardCareButton(
                        coins = coinPreview(CareAction.CLEAN),
                        action = CareAction.CLEAN,
                        icon = Icons.Filled.Bathtub,
                        accent = CyanPulse,
                        testTag = "clean_pet_button",
                        modifier = Modifier.weight(1f)
                    ) {
                        SoundEngine.play(SoundEffect.CARE_BATH)
                        ParticleBus.emit(BurstStyle.FROST_BLAST, 0.5f, 0.55f)
                        onCareAction(CareAction.CLEAN)
                    }
                    DashboardCareButton(
                        coins = coinPreview(CareAction.PLAY),
                        action = CareAction.PLAY,
                        icon = Icons.Filled.AutoAwesome,
                        accent = MintGlow,
                        testTag = "play_pet_button",
                        modifier = Modifier.weight(1f)
                    ) {
                        SoundEngine.play(SoundEffect.CARE_PLAY)
                        ParticleBus.emit(BurstStyle.SUGAR_NOVA, 0.75f, 0.55f)
                        onCareAction(CareAction.PLAY)
                    }
                }
            }
        }
    }
}

@Composable
private fun PuffleStatBarRow(
    label: String,
    value: Long,
    isLowAlert: Boolean,
    alertText: String,
    icon: ImageVector,
    barColor: Color
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (value / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "stat_$label"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = label, tint = barColor, modifier = Modifier.size(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.width(78.dp)
        )
        LinearProgressIndicator(
            progress = { animatedProgress },
            color = if (isLowAlert) CoralPop else barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .weight(1f)
                .height(11.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Text(
            text = if (isLowAlert) "$value% • $alertText" else "$value%",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isLowAlert) FontWeight.Bold else FontWeight.Normal,
            color = if (isLowAlert) CoralPop else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(if (isLowAlert) 74.dp else 40.dp)
        )
    }
}

@Composable
private fun DashboardCareButton(
    coins: Long,
    action: CareAction,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = accent.copy(alpha = 0.22f),
            contentColor = accent
        ),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        modifier = modifier
            .height(58.dp)
            .testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = action.label, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(2.dp))
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "+${coins}c",
                style = MaterialTheme.typography.labelSmall,
                color = GoldCoin
            )
        }
    }
}
