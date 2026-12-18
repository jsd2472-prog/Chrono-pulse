package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DialStyle
import com.example.model.HandFinish
import com.example.model.WatchFaceUiState
import com.example.model.WatchFlavor
import com.example.model.WatchPalette
import com.example.ui.components.CustomColorMixerCard

@Composable
fun StyleControlsPanel(
    state: WatchFaceUiState,
    onSelectFlavor: (WatchFlavor) -> Unit,
    onSelectPalette: (WatchPalette) -> Unit,
    onUpdateCustomYang: (Int) -> Unit,
    onUpdateCustomYin: (Int) -> Unit,
    onUpdateCustomAccent: (Int) -> Unit,
    onUpdateCustomHandFinish: (HandFinish) -> Unit,
    onInvertCustomHalves: () -> Unit,
    onSeedCustomFromPreset: () -> Unit,
    onSelectDialStyle: (DialStyle) -> Unit,
    onToggleSeconds: (Boolean) -> Unit,
    onToggleDigital: (Boolean) -> Unit,
    onToggleArcProgress: (Boolean) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleLiveClock: (Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent = state.resolvedPalette.accent

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Section 1: 8 Curated Horology Yin-Yang Palettes (4x2 Grid)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Horology Color Themes",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = state.resolvedPalette.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = activeAccent
                )
            }

            WatchPalette.entries.chunked(4).forEach { rowPalettes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPalettes.forEach { palette ->
                        val selected = !state.useCustomPalette && state.palette == palette
                        Surface(
                            onClick = { onSelectPalette(palette) },
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(
                                width = if (selected) 1.8.dp else 1.dp,
                                color = if (selected) palette.accent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 76.dp)
                                .testTag("palette_option_${palette.wffId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                YinYangSwatch(
                                    yang = palette.yangSurface,
                                    yin = palette.yinSurface,
                                    accent = palette.accent,
                                    sizeDp = 30
                                )
                                Text(
                                    text = palette.shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Interactive Custom Color Mixer
        CustomColorMixerCard(
            customMix = state.customMix,
            isCustomActive = state.useCustomPalette,
            activeAccent = activeAccent,
            onUpdateYang = onUpdateCustomYang,
            onUpdateYin = onUpdateCustomYin,
            onUpdateAccent = onUpdateCustomAccent,
            onUpdateHandFinish = onUpdateCustomHandFinish,
            onInvertHalves = onInvertCustomHalves,
            onSeedFromPreset = onSeedCustomFromPreset
        )

        // Section 3: Wear OS 6 Preset Flavors
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Wear OS 6 Style Flavors",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WatchFlavor.entries.forEach { flavor ->
                    val isSelected = !state.useCustomPalette && state.activeFlavor == flavor
                    Surface(
                        onClick = { onSelectFlavor(flavor) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) flavor.palette.accent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .width(164.dp)
                            .heightIn(min = 96.dp)
                            .testTag("flavor_card_${flavor.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YinYangSwatch(
                                    yang = flavor.palette.yangSurface,
                                    yin = flavor.palette.yinSurface,
                                    accent = flavor.palette.accent,
                                    sizeDp = 28
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Active flavor",
                                        tint = flavor.palette.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = flavor.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = flavor.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        // Section 4: Dial Style
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Dial Layout",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DialStyle.entries.forEach { dialStyle ->
                    val selected = state.dialStyle == dialStyle
                    Surface(
                        onClick = { onSelectDialStyle(dialStyle) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) activeAccent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("dial_style_${dialStyle.wffId}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dialStyle.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Section 5: Horology Toggles
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StyleSwitchRow(
                    title = "Sweeping Second Hand",
                    subtitle = "15Hz smooth sweep (auto-hidden in Ambient AOD)",
                    checked = state.showSeconds,
                    accent = activeAccent,
                    testTag = "switch_seconds",
                    onCheckedChange = onToggleSeconds
                )
                StyleSwitchRow(
                    title = "Upper Lobe Digital Clock",
                    subtitle = "Date & digital time nestled under XII",
                    checked = state.showDigital,
                    accent = activeAccent,
                    testTag = "switch_digital",
                    onCheckedChange = onToggleDigital
                )
                StyleSwitchRow(
                    title = "Curved Goal Progress Gauges",
                    subtitle = "Render WFF v4 progress arcs beside complications",
                    checked = state.showArcProgress,
                    accent = activeAccent,
                    testTag = "switch_arc_progress",
                    onCheckedChange = onToggleArcProgress
                )
                StyleSwitchRow(
                    title = "24-Hour Digital Format",
                    subtitle = "Use HH:mm instead of 12-hour clock",
                    checked = state.use24Hour,
                    accent = activeAccent,
                    testTag = "switch_24_hour",
                    onCheckedChange = onToggle24Hour
                )
                StyleSwitchRow(
                    title = "Live System Clock",
                    subtitle = "Turn off to preview classic 10:08 FRI 6 FEB photo pose",
                    checked = state.useLiveClock,
                    accent = activeAccent,
                    testTag = "switch_live_clock",
                    onCheckedChange = onToggleLiveClock
                )
            }
        }

        OutlinedButton(
            onClick = onResetDefaults,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("reset_defaults_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.action_reset_defaults))
        }
    }
}

@Composable
private fun StyleSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = accent
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun YinYangSwatch(
    yang: Color,
    yin: Color,
    accent: Color,
    sizeDp: Int
) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val r = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(color = yin, radius = r)
        val yangPath = Path().apply {
            arcTo(Rect(cx - r, cy - r, cx + r, cy + r), 90f, 180f, false)
            arcTo(Rect(cx - r / 2f, cy - r, cx + r / 2f, cy), -90f, 180f, false)
            arcTo(Rect(cx - r / 2f, cy, cx + r / 2f, cy + r), -90f, -180f, false)
            close()
        }
        drawPath(path = yangPath, color = yang)
        drawCircle(color = accent, radius = r * 0.18f, center = Offset(cx, cy + r * 0.5f))
    }
}
