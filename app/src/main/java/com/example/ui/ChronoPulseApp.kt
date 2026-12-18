package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.ComplicationProvider
import com.example.model.ComplicationSlotId
import com.example.model.WatchFaceUiState
import com.example.ui.components.ComplicationPickerSheet
import com.example.ui.components.YinYangWatchFace
import com.example.ui.screens.StudioControlsPanel
import com.example.ui.screens.StyleControlsPanel
import com.example.ui.screens.WffSpecPanel
import com.example.ui.theme.ChronoPulseTheme
import com.example.viewmodel.WatchFaceStudioViewModel
import kotlinx.coroutines.launch

private enum class StudioDestination(
    val labelRes: Int
) {
    STUDIO(R.string.nav_studio),
    STYLE(R.string.nav_style),
    WFF_SPEC(R.string.nav_wff_spec)
}

@Composable
fun ChronoPulseApp(
    viewModel: WatchFaceStudioViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val resolvedPalette = state.resolvedPalette
    var currentTab by rememberSaveable { mutableStateOf(StudioDestination.STUDIO) }
    var isFullScreenWrist by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = isFullScreenWrist || currentTab != StudioDestination.STUDIO) {
        if (isFullScreenWrist) {
            isFullScreenWrist = false
        } else {
            currentTab = StudioDestination.STUDIO
        }
    }

    ChronoPulseTheme(
        accentColor = resolvedPalette.accent,
        yinTint = resolvedPalette.yinSurface
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 720.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            StudioDestination.entries.forEach { destination ->
                                val selected = currentTab == destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = destination },
                                    icon = {
                                        Icon(
                                            imageVector = destinationIcon(destination, selected),
                                            contentDescription = stringResource(destination.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(destination.labelRes)) },
                                    modifier = Modifier.testTag("nav_${destination.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                if (isExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            StudioDestination.entries.forEach { destination ->
                                val selected = currentTab == destination
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = destination },
                                    icon = {
                                        Icon(
                                            imageVector = destinationIcon(destination, selected),
                                            contentDescription = stringResource(destination.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(destination.labelRes)) },
                                    modifier = Modifier.testTag("rail_${destination.name.lowercase()}")
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(0.46f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            WatchFaceStage(
                                state = state,
                                onSlotTapped = viewModel::openSlotPicker,
                                onCenterTapped = viewModel::cycleThemeColor,
                                onCrownTapped = viewModel::toggleAmbientMode,
                                onToggleAmbient = viewModel::toggleAmbientMode,
                                onToggleGuides = viewModel::toggleSlotGuides,
                                onToggleCompare = viewModel::toggleReferenceCompare,
                                onToggleLiveClock = { viewModel.toggleLiveClock(!state.useLiveClock) }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(top = 24.dp, end = 24.dp, bottom = 24.dp)
                        ) {
                            ActiveTabContent(
                                currentTab = currentTab,
                                state = state,
                                viewModel = viewModel,
                                onOpenFullScreen = { isFullScreenWrist = true },
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StudioHeader(
                            state = state,
                            onOpenFullScreen = { isFullScreenWrist = true }
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        WatchFaceStage(
                            state = state,
                            onSlotTapped = viewModel::openSlotPicker,
                            onCenterTapped = viewModel::cycleThemeColor,
                            onCrownTapped = viewModel::toggleAmbientMode,
                            onToggleAmbient = viewModel::toggleAmbientMode,
                            onToggleGuides = viewModel::toggleSlotGuides,
                            onToggleCompare = viewModel::toggleReferenceCompare,
                            onToggleLiveClock = { viewModel.toggleLiveClock(!state.useLiveClock) },
                            modifier = Modifier.widthIn(max = 380.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        ActiveTabContent(
                            currentTab = currentTab,
                            state = state,
                            viewModel = viewModel,
                            onOpenFullScreen = { isFullScreenWrist = true },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                            modifier = Modifier.widthIn(max = 600.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            if (isFullScreenWrist) {
                FullScreenWristOverlay(
                    state = state,
                    onSlotTapped = viewModel::openSlotPicker,
                    onCenterTapped = viewModel::cycleThemeColor,
                    onCrownTapped = viewModel::toggleAmbientMode,
                    onToggleAmbient = viewModel::toggleAmbientMode,
                    onExit = { isFullScreenWrist = false }
                )
            }
        }

        val pickerSlot = state.activePickerSlot
        if (pickerSlot != null) {
            ComplicationPickerSheet(
                slotId = pickerSlot,
                currentProvider = state.slotAssignments[pickerSlot] ?: ComplicationProvider.EMPTY,
                telemetry = state.telemetry,
                onSelectProvider = { provider ->
                    viewModel.assignComplication(pickerSlot, provider)
                },
                onDismiss = viewModel::dismissSlotPicker
            )
        }
    }
}

@Composable
private fun StudioHeader(
    state: WatchFaceUiState,
    onOpenFullScreen: () -> Unit
) {
    val activeAccent = state.resolvedPalette.accent
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${state.resolvedPalette.displayName} · Wear OS 6",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = if (state.isAmbientMode) {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(
                    1.dp,
                    if (state.isAmbientMode) MaterialTheme.colorScheme.outline else activeAccent.copy(alpha = 0.6f)
                )
            ) {
                Text(
                    text = if (state.isAmbientMode) "WFF v4 · AOD" else "WFF v4 · LIVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.isAmbientMode) MaterialTheme.colorScheme.onSurfaceVariant else activeAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            IconButton(
                onClick = onOpenFullScreen,
                modifier = Modifier.testTag("header_fullscreen_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Fullscreen,
                    contentDescription = "Open full-screen Wear OS 6 wrist preview",
                    tint = activeAccent
                )
            }
        }
    }
}

@Composable
private fun FullScreenWristOverlay(
    state: WatchFaceUiState,
    onSlotTapped: (ComplicationSlotId) -> Unit,
    onCenterTapped: () -> Unit,
    onCrownTapped: () -> Unit,
    onToggleAmbient: () -> Unit,
    onExit: () -> Unit
) {
    val activeAccent = state.resolvedPalette.accent
    Surface(
        color = Color.Black,
        modifier = Modifier
            .fillMaxSize()
            .testTag("fullscreen_wrist_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Wear OS 6 · ${state.resolvedPalette.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.65f)
                )
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("exit_fullscreen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Exit full-screen wrist preview",
                        tint = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp),
                contentAlignment = Alignment.Center
            ) {
                YinYangWatchFace(
                    state = state,
                    onSlotTapped = onSlotTapped,
                    onCenterTapped = onCenterTapped,
                    onCrownTapped = onCrownTapped,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = state.isAmbientMode,
                    onClick = onToggleAmbient,
                    leadingIcon = {
                        Icon(
                            imageVector = if (state.isAmbientMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (state.isAmbientMode) "Ambient AOD" else "Interactive") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = activeAccent.copy(alpha = 0.25f),
                        selectedLabelColor = activeAccent
                    )
                )
                FilterChip(
                    selected = false,
                    onClick = onCenterTapped,
                    label = { Text("Next Theme") }
                )
            }
        }
    }
}

@Composable
private fun WatchFaceStage(
    state: WatchFaceUiState,
    onSlotTapped: (ComplicationSlotId) -> Unit,
    onCenterTapped: () -> Unit,
    onCrownTapped: () -> Unit,
    onToggleAmbient: () -> Unit,
    onToggleGuides: () -> Unit,
    onToggleCompare: () -> Unit,
    onToggleLiveClock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent = state.resolvedPalette.accent

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 310.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeAccent.copy(alpha = if (state.isAmbientMode) 0.04f else 0.16f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = state.showReferenceCompare,
                label = "watchOrReference"
            ) { showingReference ->
                if (showingReference) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.preview_watchface),
                            contentDescription = stringResource(R.string.cd_reference_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .testTag("reference_photo_preview")
                        )
                    }
                } else {
                    YinYangWatchFace(
                        state = state,
                        onSlotTapped = onSlotTapped,
                        onCenterTapped = onCenterTapped,
                        onCrownTapped = onCrownTapped,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Transient theme cycle badge overlaid cleanly near bottom edge of watch stage
            this@Column.AnimatedVisibility(
                visible = state.themeCycleToast != null,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut() + scaleOut(targetScale = 0.92f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.8f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.testTag("theme_cycle_toast")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(activeAccent)
                        )
                        Text(
                            text = state.themeCycleToast.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (state.showReferenceCompare) {
                "Showing your reference photo — tap Photo again to return to live dial"
            } else {
                "Tap center to cycle theme colors · Tap any slot to swap"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = state.isAmbientMode,
                onClick = onToggleAmbient,
                leadingIcon = {
                    Icon(
                        imageVector = if (state.isAmbientMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = if (state.isAmbientMode) "AOD On" else "AOD",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("chip_ambient_mode")
            )

            FilterChip(
                selected = state.showSlotGuides,
                onClick = onToggleGuides,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.CenterFocusWeak,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = "Slots",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                modifier = Modifier.testTag("chip_slot_guides")
            )

            FilterChip(
                selected = !state.useLiveClock,
                onClick = onToggleLiveClock,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = if (state.useLiveClock) "Live" else "10:08",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                modifier = Modifier.testTag("chip_clock_pose")
            )

            FilterChip(
                selected = state.showReferenceCompare,
                onClick = onToggleCompare,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Compare,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = "Photo",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                modifier = Modifier.testTag("chip_reference_photo")
            )
        }
    }
}

@Composable
private fun ActiveTabContent(
    currentTab: StudioDestination,
    state: WatchFaceUiState,
    viewModel: WatchFaceStudioViewModel,
    onOpenFullScreen: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = currentTab,
        label = "studioTabContent",
        modifier = modifier
    ) { tab ->
        when (tab) {
            StudioDestination.STUDIO -> StudioControlsPanel(
                state = state,
                onSlotSelected = viewModel::openSlotPicker,
                onStepsChange = viewModel::updateSteps,
                onBatteryChange = viewModel::updateBattery,
                onWeatherConditionChange = viewModel::updateWeatherCondition,
                onTempChange = viewModel::updateTemperatureF,
                onToggleCelsius = viewModel::toggleCelsius,
                onHeartRateChange = viewModel::updateHeartRate
            )

            StudioDestination.STYLE -> StyleControlsPanel(
                state = state,
                onSelectFlavor = viewModel::applyFlavor,
                onSelectPalette = viewModel::selectPalette,
                onUpdateCustomYang = viewModel::updateCustomYang,
                onUpdateCustomYin = viewModel::updateCustomYin,
                onUpdateCustomAccent = viewModel::updateCustomAccent,
                onUpdateCustomHandFinish = viewModel::updateCustomHandFinish,
                onInvertCustomHalves = viewModel::invertCustomHalves,
                onSeedCustomFromPreset = viewModel::seedCustomFromCurrentPreset,
                onSelectDialStyle = viewModel::selectDialStyle,
                onToggleSeconds = viewModel::toggleSeconds,
                onToggleDigital = viewModel::toggleDigitalClock,
                onToggleArcProgress = viewModel::toggleArcProgress,
                onToggle24Hour = viewModel::toggle24Hour,
                onToggleLiveClock = viewModel::toggleLiveClock,
                onResetDefaults = viewModel::resetToPhotoDefaults
            )

            StudioDestination.WFF_SPEC -> WffSpecPanel(
                state = state,
                onOpenFullScreen = onOpenFullScreen,
                onShowMessage = onShowMessage
            )
        }
    }
}

private fun destinationIcon(destination: StudioDestination, selected: Boolean) = when (destination) {
    StudioDestination.STUDIO -> if (selected) Icons.Filled.Watch else Icons.Outlined.Watch
    StudioDestination.STYLE -> if (selected) Icons.Filled.Palette else Icons.Outlined.Palette
    StudioDestination.WFF_SPEC -> if (selected) Icons.Filled.Code else Icons.Outlined.Code
}
