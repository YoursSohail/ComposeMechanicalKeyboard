package com.yourssohail.composemechanicalkeyboard.ui.keyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RgbControls(
    settings: RgbSettings,
    onSettingsChange: (RgbSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color.hsv(settings.hue, 0.9f, settings.brightness.coerceAtLeast(0.5f))
    val sliderColors = SliderDefaults.colors(
        thumbColor = accent,
        activeTrackColor = accent.copy(alpha = 0.9f),
        inactiveTrackColor = Color(0xFF33333C),
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141419)),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "RGB",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
                Spacer(Modifier.width(8.dp))
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    RgbMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.mode == mode,
                            onClick = { onSettingsChange(settings.copy(mode = mode)) },
                            label = {
                                Text(mode.label, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.22f),
                                selectedLabelColor = accent,
                                containerColor = Color(0xFF202028),
                                labelColor = Color(0xFF9A9AA6),
                            ),
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1.25f)) {
                    Text(
                        text = "HUE ${settings.hue.toInt()}°",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9A9AA6),
                    )
                    HueStrip(
                        hue = settings.hue,
                        onHueChange = { onSettingsChange(settings.copy(hue = it)) },
                    )
                    Slider(
                        value = settings.hue,
                        valueRange = 0f..360f,
                        onValueChange = { onSettingsChange(settings.copy(hue = it)) },
                        colors = sliderColors,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "BRIGHT ${(settings.brightness * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9A9AA6),
                    )
                    Slider(
                        value = settings.brightness,
                        valueRange = 0f..1f,
                        onValueChange = { onSettingsChange(settings.copy(brightness = it)) },
                        colors = sliderColors,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "SPEED ${"%.1f".format(settings.speed)}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9A9AA6),
                    )
                    Slider(
                        value = settings.speed,
                        valueRange = 0.25f..3f,
                        onValueChange = { onSettingsChange(settings.copy(speed = it)) },
                        colors = sliderColors,
                    )
                }
            }

            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "COLORS",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9A9AA6),
                )
                Spacer(Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0f, 28f, 52f, 130f, 190f, 265f, 320f).forEach { swatchHue ->
                        val swatch = Color.hsv(swatchHue, 0.9f, 1f)
                        val selected = abs(settings.hue - swatchHue) < 6f
                        Box(
                            Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .then(
                                    if (selected) {
                                        Modifier.border(BorderStroke(2.dp, Color.White), CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { onSettingsChange(settings.copy(hue = swatchHue)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HueStrip(
    hue: Float,
    onHueChange: (Float) -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp)),
    ) {
        Canvas(
            Modifier
                .matchParentSize()
                .pointerInput(hue) {
                    detectTapGestures { position ->
                        onHueChange((position.x / size.width.toFloat() * 360f).coerceIn(0f, 360f))
                    }
                },
        ) {
            val segment = 3f
            var x = 0f
            while (x < size.width) {
                val width = min(segment, size.width - x)
                drawRect(
                    color = Color.hsv(x / size.width.toFloat() * 360f, 0.9f, 1f),
                    topLeft = Offset(x, 0f),
                    size = Size(width, size.height.toFloat()),
                )
                x += segment
            }
            val markerX = hue / 360f * size.width
            drawRect(
                color = Color.White,
                topLeft = Offset(markerX - 1f, 0f),
                size = Size(2f, size.height.toFloat()),
            )
        }
    }
}
