package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ColorSwatch
import com.example.domain.GeneticsEngine

/**
 * The single swatch circle used by both color rows, so species presets look and behave exactly
 * like the global palette.
 */
@Composable
fun CoatSwatch(
    swatch: ColorSwatch,
    selected: Boolean,
    onSelect: (ColorSwatch) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(GeneticsEngine.parseHexSafe(swatch.hex)))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Color.White else Color.Transparent,
                shape = CircleShape
            )
            .clickable { onSelect(swatch) }
            .semantics { contentDescription = swatch.name }
    )
}
