package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ComplicationProvider
import com.example.model.ComplicationSlotId
import com.example.model.WatchFaceUiState
import com.example.model.WeatherCondition
import com.example.model.formatTelemetry
import com.example.ui.components.icon
import kotlin.math.roundToInt

@Composable
fun StudioControlsPanel(
    state: WatchFaceUiState,
    onSlotSelected: (ComplicationSlotId) -> Unit,
    onStepsChange: (Int) -> Unit,
    onBatteryChange: (Int) -> Unit,
    onWeatherConditionChange: (WeatherCondition) -> Unit,
    onTempChange: (Int) -> Unit,
    onToggleCelsius: (Boolean) -> Unit,
    onHeartRateChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var sandboxExpanded by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Customizable Complication Slots (2x2 Grid)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Customizable Complication Slots",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap to swap",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            val slots = ComplicationSlotId.entries
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SlotCard(
                    slotId = slots[0],
                    provider = state.slotAssignments[slots[0]] ?: ComplicationProvider.STEPS,
                    state = state,
                    onClick = { onSlotSelected(slots[0]) },
                    modifier = Modifier.weight(1f)
                )
                SlotCard(
                    slotId = slots[1],
                    provider = state.slotAssignments[slots[1]] ?: ComplicationProvider.BATTERY,
                    state = state,
                    onClick = { onSlotSelected(slots[1]) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SlotCard(
                    slotId = slots[2],
                    provider = state.slotAssignments[slots[2]] ?: ComplicationProvider.WEATHER,
                    state = state,
                    onClick = { onSlotSelected(slots[2]) },
                    modifier = Modifier.weight(1f)
                )
                SlotCard(
                    slotId = slots[3],
                    provider = state.slotAssignments[slots[3]] ?: ComplicationProvider.HEART_RATE,
                    state = state,
                    onClick = { onSlotSelected(slots[3]) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section 2: Interactive Complication Data Sandbox (Steps, Battery, Weather, Heart Rate)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { sandboxExpanded = !sandboxExpanded },
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("toggle_sandbox_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = null,
                                tint = state.resolvedPalette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.sandbox_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Test Steps, Battery, Weather & BPM live on dial",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = if (sandboxExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = if (sandboxExpanded) "Collapse simulator" else "Expand simulator",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(visible = sandboxExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Steps slider
                        TelemetrySliderRow(
                            label = "Steps Progress",
                            valueLabel = "${state.telemetry.steps} / ${state.telemetry.stepGoal}",
                            value = state.telemetry.steps.toFloat(),
                            range = 0f..15000f,
                            accent = state.resolvedPalette.accent,
                            testTag = "slider_steps",
                            onValueChange = { onStepsChange(it.roundToInt()) }
                        )

                        // Battery slider
                        TelemetrySliderRow(
                            label = "Watch Battery",
                            valueLabel = "${state.telemetry.batteryPercent}%",
                            value = state.telemetry.batteryPercent.toFloat(),
                            range = 1f..100f,
                            accent = state.resolvedPalette.accent,
                            testTag = "slider_battery",
                            onValueChange = { onBatteryChange(it.roundToInt()) }
                        )

                        // Weather condition selector + temperature
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Weather Conditions",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FilterChip(
                                    selected = state.telemetry.useCelsius,
                                    onClick = { onToggleCelsius(!state.telemetry.useCelsius) },
                                    label = {
                                        Text(
                                            text = if (state.telemetry.useCelsius) "Unit: °C" else "Unit: °F",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.testTag("toggle_temp_unit_chip")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WeatherCondition.entries.forEach { condition ->
                                    val selected = state.telemetry.weatherCondition == condition
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onWeatherConditionChange(condition) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = condition.icon(),
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text(condition.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("weather_chip_${condition.name.lowercase()}")
                                    )
                                }
                            }

                            TelemetrySliderRow(
                                label = "Temperature",
                                valueLabel = "${state.telemetry.displayTemp}${state.telemetry.tempUnit}",
                                value = state.telemetry.temperatureF.toFloat(),
                                range = 10f..110f,
                                accent = state.resolvedPalette.accent,
                                testTag = "slider_temperature",
                                onValueChange = { onTempChange(it.roundToInt()) }
                            )
                        }

                        // Heart rate slider
                        TelemetrySliderRow(
                            label = "Heart Rate",
                            valueLabel = "${state.telemetry.heartRateBpm} BPM",
                            value = state.telemetry.heartRateBpm.toFloat(),
                            range = 48f..175f,
                            accent = state.resolvedPalette.accent,
                            testTag = "slider_heart_rate",
                            onValueChange = { onHeartRateChange(it.roundToInt()) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotCard(
    slotId: ComplicationSlotId,
    provider: ComplicationProvider,
    state: WatchFaceUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatted = provider.formatTelemetry(state.telemetry)
    val valueSummary = when {
        provider == ComplicationProvider.EMPTY -> "Hidden"
        slotId.isCurvedArc -> formatted.curvedText
        else -> "${formatted.primaryText} ${formatted.secondaryText}".trim()
    }
    val isActive = state.activePickerSlot == slotId

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) state.resolvedPalette.accent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .heightIn(min = 84.dp)
            .testTag("slot_card_${slotId.wffSlotId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = provider.icon(),
                        contentDescription = null,
                        tint = state.resolvedPalette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = slotId.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.SwapHoriz,
                    contentDescription = "Swap ${slotId.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = provider.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = valueSummary,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TelemetrySliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: androidx.compose.ui.graphics.Color,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}
