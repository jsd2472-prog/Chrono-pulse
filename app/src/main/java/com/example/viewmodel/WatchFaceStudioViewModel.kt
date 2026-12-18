package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WatchFacePreferencesRepository
import com.example.model.ComplicationProvider
import com.example.model.ComplicationSlotId
import com.example.model.CustomColorMix
import com.example.model.DialStyle
import com.example.model.HandFinish
import com.example.model.WatchFaceUiState
import com.example.model.WatchFlavor
import com.example.model.WatchPalette
import com.example.model.WeatherCondition
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WatchFaceStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WatchFacePreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(WatchFaceUiState())
    val uiState: StateFlow<WatchFaceUiState> = _uiState.asStateFlow()

    private var toastDismissJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = repository.savedStateFlow.first()
            _uiState.value = saved
        }
    }

    private fun updateAndPersist(transform: (WatchFaceUiState) -> WatchFaceUiState) {
        _uiState.update(transform)
        val snapshot = _uiState.value
        viewModelScope.launch {
            repository.saveState(snapshot)
        }
    }

    private fun showThemeToast(label: String) {
        toastDismissJob?.cancel()
        _uiState.update { it.copy(themeCycleToast = label) }
        toastDismissJob = viewModelScope.launch {
            delay(1700L)
            _uiState.update { it.copy(themeCycleToast = null) }
        }
    }

    fun openSlotPicker(slotId: ComplicationSlotId) {
        _uiState.update { it.copy(activePickerSlot = slotId) }
    }

    fun dismissSlotPicker() {
        _uiState.update { it.copy(activePickerSlot = null) }
    }

    fun assignComplication(slotId: ComplicationSlotId, provider: ComplicationProvider) {
        updateAndPersist { current ->
            val updatedSlots = current.slotAssignments.toMutableMap().apply {
                this[slotId] = provider
            }
            current.copy(
                slotAssignments = updatedSlots,
                activeFlavor = null,
                activePickerSlot = null
            )
        }
    }

    fun applyFlavor(flavor: WatchFlavor) {
        updateAndPersist { current ->
            current.copy(
                activeFlavor = flavor,
                palette = flavor.palette,
                useCustomPalette = false,
                dialStyle = flavor.dialStyle,
                showSeconds = flavor.showSeconds,
                showDigital = flavor.showDigital,
                showArcProgress = flavor.showArcProgress,
                slotAssignments = flavor.slotAssignments
            )
        }
        showThemeToast("${flavor.displayName} · ${flavor.palette.displayName}")
    }

    fun selectPalette(palette: WatchPalette) {
        updateAndPersist {
            it.copy(
                palette = palette,
                useCustomPalette = false,
                activeFlavor = null
            )
        }
        val idx = WatchPalette.entries.indexOf(palette) + 1
        showThemeToast("${palette.displayName} · $idx/${WatchPalette.entries.size}")
    }

    fun enableCustomPalette() {
        updateAndPersist { current ->
            val mix = if (current.hasCustomizedMix) {
                current.customMix
            } else {
                CustomColorMix.fromPreset(current.palette)
            }
            current.copy(
                useCustomPalette = true,
                hasCustomizedMix = true,
                customMix = mix,
                activeFlavor = null
            )
        }
        showThemeToast("Custom Color Mix")
    }

    fun seedCustomFromCurrentPreset() {
        updateAndPersist { current ->
            current.copy(
                useCustomPalette = true,
                hasCustomizedMix = true,
                customMix = CustomColorMix.fromPreset(current.palette),
                activeFlavor = null
            )
        }
        showThemeToast("Seeded Custom from ${uiState.value.palette.shortName}")
    }

    fun updateCustomYang(argb: Int) {
        updateAndPersist { current ->
            current.copy(
                useCustomPalette = true,
                hasCustomizedMix = true,
                customMix = current.customMix.copy(yangArgb = argb),
                activeFlavor = null
            )
        }
    }

    fun updateCustomYin(argb: Int) {
        updateAndPersist { current ->
            current.copy(
                useCustomPalette = true,
                hasCustomizedMix = true,
                customMix = current.customMix.copy(yinArgb = argb),
                activeFlavor = null
            )
        }
    }

    fun updateCustomAccent(argb: Int) {
        updateAndPersist { current ->
            current.copy(
                useCustomPalette = true,
                hasCustomizedMix = true,
                customMix = current.customMix.copy(accentArgb = argb),
                activeFlavor = null
            )
        }
    }

    fun updateCustomHandFinish(finish: HandFinish) {
        updateAndPersist { current ->
            current.copy(
                useCustomPalette = true,
                hasCustomizedMix = true,
                customMix = current.customMix.copy(handFinish = finish),
                activeFlavor = null
            )
        }
    }

    fun invertCustomHalves() {
        updateAndPersist { current ->
            val base = if (current.useCustomPalette) {
                current.customMix
            } else {
                CustomColorMix.fromPreset(current.palette)
            }
            current.copy(
                useCustomPalette = true,
                hasCustomizedMix = true,
                customMix = base.copy(yangArgb = base.yinArgb, yinArgb = base.yangArgb),
                activeFlavor = null
            )
        }
        showThemeToast("Yin & Yang Halves Inverted")
    }

    fun cycleThemeColor() {
        val current = _uiState.value
        val presets = WatchPalette.entries
        val total = if (current.hasCustomizedMix) presets.size + 1 else presets.size

        if (current.useCustomPalette) {
            val first = presets.first()
            updateAndPersist {
                it.copy(palette = first, useCustomPalette = false, activeFlavor = null)
            }
            showThemeToast("${first.displayName} · 1/$total")
        } else {
            val currentIdx = presets.indexOf(current.palette)
            val nextIdx = currentIdx + 1
            if (nextIdx < presets.size) {
                val next = presets[nextIdx]
                updateAndPersist {
                    it.copy(palette = next, useCustomPalette = false, activeFlavor = null)
                }
                showThemeToast("${next.displayName} · ${nextIdx + 1}/$total")
            } else if (current.hasCustomizedMix) {
                updateAndPersist {
                    it.copy(useCustomPalette = true, activeFlavor = null)
                }
                showThemeToast("Custom Mix · $total/$total")
            } else {
                val first = presets.first()
                updateAndPersist {
                    it.copy(palette = first, useCustomPalette = false, activeFlavor = null)
                }
                showThemeToast("${first.displayName} · 1/$total")
            }
        }
    }

    fun selectDialStyle(dialStyle: DialStyle) {
        updateAndPersist { current ->
            current.copy(
                dialStyle = dialStyle,
                showDigital = dialStyle != DialStyle.ANALOG,
                activeFlavor = null
            )
        }
    }

    fun toggleSeconds(enabled: Boolean) {
        updateAndPersist { it.copy(showSeconds = enabled, activeFlavor = null) }
    }

    fun toggleDigitalClock(enabled: Boolean) {
        updateAndPersist { it.copy(showDigital = enabled, activeFlavor = null) }
    }

    fun toggleArcProgress(enabled: Boolean) {
        updateAndPersist { it.copy(showArcProgress = enabled, activeFlavor = null) }
    }

    fun toggle24Hour(enabled: Boolean) {
        updateAndPersist { it.copy(use24Hour = enabled) }
    }

    fun toggleLiveClock(live: Boolean) {
        updateAndPersist { it.copy(useLiveClock = live) }
    }

    fun toggleAmbientMode() {
        _uiState.update { it.copy(isAmbientMode = !it.isAmbientMode) }
    }

    fun toggleReferenceCompare() {
        _uiState.update { it.copy(showReferenceCompare = !it.showReferenceCompare) }
    }

    fun toggleSlotGuides() {
        _uiState.update { it.copy(showSlotGuides = !it.showSlotGuides) }
    }

    fun updateSteps(steps: Int) {
        updateAndPersist { it.copy(telemetry = it.telemetry.copy(steps = steps.coerceIn(0, 15000))) }
    }

    fun updateBattery(percent: Int) {
        updateAndPersist { it.copy(telemetry = it.telemetry.copy(batteryPercent = percent.coerceIn(1, 100))) }
    }

    fun updateWeatherCondition(condition: WeatherCondition) {
        updateAndPersist { it.copy(telemetry = it.telemetry.copy(weatherCondition = condition)) }
    }

    fun updateTemperatureF(tempF: Int) {
        updateAndPersist { it.copy(telemetry = it.telemetry.copy(temperatureF = tempF.coerceIn(10, 110))) }
    }

    fun toggleCelsius(useCelsius: Boolean) {
        updateAndPersist { it.copy(telemetry = it.telemetry.copy(useCelsius = useCelsius)) }
    }

    fun updateHeartRate(bpm: Int) {
        updateAndPersist { it.copy(telemetry = it.telemetry.copy(heartRateBpm = bpm.coerceIn(48, 175))) }
    }

    fun resetToPhotoDefaults() {
        updateAndPersist {
            WatchFaceUiState(
                isAmbientMode = false,
                showReferenceCompare = false,
                showSlotGuides = false
            )
        }
        showThemeToast("Reset to Yin-Yang Classic")
    }
}
