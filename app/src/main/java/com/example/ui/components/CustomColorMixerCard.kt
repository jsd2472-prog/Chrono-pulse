package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.InvertColors
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.example.model.CustomColorMix
import com.example.model.HandFinish
import com.example.model.toRgbHex

private enum class MixerLayer(val label: String) {
    YANG("Light Half"),
    YIN("Dark Half"),
    ACCENT("Accent"),
    HANDS("Hands")
}

private val yangSwatches = listOf(
    Color(0xFFF0EDE5),
    Color(0xFFF5EAD6),
    Color(0xFFE7EDF5),
    Color(0xFFF6E9DC),
    Color(0xFFEFEBF7),
    Color(0xFFE4F2EC),
    Color(0xFFD8DEE9),
    Color(0xFF222731)
)

private val yinSwatches = listOf(
    Color(0xFF111316),
    Color(0xFF091326),
    Color(0xFF0B2219),
    Color(0xFF1B1310),
    Color(0xFF120E1E),
    Color(0xFF1F1117),
    Color(0xFF161D26),
    Color(0xFFF0EDE5)
)

private val accentSwatches = listOf(
    Color(0xFFD9C082),
    Color(0xFFE7BA54),
    Color(0xFFC8FF2E),
    Color(0xFF38BDF8),
    Color(0xFF34D399),
    Color(0xFFFF3B5C),
    Color(0xFFF97316),
    Color(0xFFA78BFA)
)

@Composable
fun CustomColorMixerCard(
    customMix: CustomColorMix,
    isCustomActive: Boolean,
    activeAccent: Color,
    onUpdateYang: (Int) -> Unit,
    onUpdateYin: (Int) -> Unit,
    onUpdateAccent: (Int) -> Unit,
    onUpdateHandFinish: (HandFinish) -> Unit,
    onInvertHalves: () -> Unit,
    onSeedFromPreset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLayer by rememberSaveable { mutableStateOf(MixerLayer.ACCENT) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            width = if (isCustomActive) 1.5.dp else 1.dp,
            color = if (isCustomActive) activeAccent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("custom_color_mixer_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = activeAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Custom Color Mixer",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Auto-contrasts numerals & syncs studio + WFF XML",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isCustomActive) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Target Layer Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MixerLayer.entries.forEach { layer ->
                    val selected = selectedLayer == layer
                    FilterChip(
                        selected = selected,
                        onClick = { selectedLayer = layer },
                        label = {
                            Text(
                                text = layer.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("mixer_layer_${layer.name.lowercase()}")
                    )
                }
            }

            if (selectedLayer == MixerLayer.HANDS) {
                // Metallic Hand Finish Picker
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Faceted Metallic Hand Finish",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HandFinish.entries.forEach { finish ->
                            val selected = customMix.handFinish == finish && isCustomActive
                            val lightCol = finish.resolveLight(Color(customMix.accentArgb))
                            val darkCol = finish.resolveShadow(Color(customMix.accentArgb))
                            Surface(
                                onClick = { onUpdateHandFinish(finish) },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) activeAccent else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("hand_finish_${finish.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(listOf(lightCol, darkCol))
                                            )
                                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    )
                                    Text(
                                        text = finish.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val activeArgb = when (selectedLayer) {
                    MixerLayer.YANG -> customMix.yangArgb
                    MixerLayer.YIN -> customMix.yinArgb
                    MixerLayer.ACCENT -> customMix.accentArgb
                    MixerLayer.HANDS -> customMix.accentArgb
                }
                val activeColor = Color(activeArgb)
                val swatches = when (selectedLayer) {
                    MixerLayer.YANG -> yangSwatches
                    MixerLayer.YIN -> yinSwatches
                    MixerLayer.ACCENT -> accentSwatches
                    MixerLayer.HANDS -> accentSwatches
                }
                val onColorUpdated: (Int) -> Unit = when (selectedLayer) {
                    MixerLayer.YANG -> onUpdateYang
                    MixerLayer.YIN -> onUpdateYin
                    MixerLayer.ACCENT -> onUpdateAccent
                    MixerLayer.HANDS -> onUpdateAccent
                }

                val hsl = remember(activeArgb) {
                    FloatArray(3).also { ColorUtils.colorToHSL(activeArgb, it) }
                }

                // Quick Swatches Row + Hex Readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${selectedLayer.label} Color",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(activeColor)
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            )
                            Text(
                                text = activeColor.toRgbHex(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    swatches.forEachIndexed { idx, swatchColor ->
                        val isMatch = swatchColor.toArgb() == activeArgb
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (isMatch) 2.5.dp else 1.dp,
                                    color = if (isMatch) activeAccent else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { onColorUpdated(swatchColor.toArgb()) }
                                .testTag("mixer_swatch_${selectedLayer.name.lowercase()}_$idx")
                        )
                    }
                }

                // Hue Slider with Rainbow Track Preview
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hue", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${hsl[0].toInt()}°", style = MaterialTheme.typography.labelMedium, color = activeAccent)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFFF3B30),
                                        Color(0xFFFFCC00),
                                        Color(0xFF34C759),
                                        Color(0xFF32ADE6),
                                        Color(0xFF5856D6),
                                        Color(0xFFFF2D55),
                                        Color(0xFFFF3B30)
                                    )
                                )
                            )
                    )
                    Slider(
                        value = hsl[0],
                        onValueChange = { newHue ->
                            val updated = floatArrayOf(newHue, hsl[1].coerceAtLeast(0.12f), hsl[2])
                            onColorUpdated(hslToArgb(updated))
                        },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = activeColor,
                            activeTrackColor = activeAccent,
                            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mixer_hue_slider")
                    )
                }

                // Saturation & Lightness Sliders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Saturation", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${(hsl[1] * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = activeAccent)
                        }
                        Slider(
                            value = hsl[1],
                            onValueChange = { newSat ->
                                onColorUpdated(hslToArgb(floatArrayOf(hsl[0], newSat, hsl[2])))
                            },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = activeAccent,
                                activeTrackColor = activeAccent,
                                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.testTag("mixer_sat_slider")
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Lightness", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${(hsl[2] * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = activeAccent)
                        }
                        Slider(
                            value = hsl[2],
                            onValueChange = { newLight ->
                                onColorUpdated(hslToArgb(floatArrayOf(hsl[0], hsl[1], newLight)))
                            },
                            valueRange = 0.04f..0.97f,
                            colors = SliderDefaults.colors(
                                thumbColor = activeAccent,
                                activeTrackColor = activeAccent,
                                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.testTag("mixer_light_slider")
                        )
                    }
                }
            }

            // Bottom Mixer Actions: Invert Halves & Seed from Preset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onInvertHalves,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("invert_halves_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.InvertColors,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Invert Halves")
                }

                OutlinedButton(
                    onClick = onSeedFromPreset,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("seed_from_preset_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("From Preset")
                }
            }
        }
    }
}

private fun hslToArgb(hsl: FloatArray): Int {
    val raw = ColorUtils.HSLToColor(hsl)
    return AndroidColor.argb(255, AndroidColor.red(raw), AndroidColor.green(raw), AndroidColor.blue(raw))
}
