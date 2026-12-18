package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ComplicationProvider
import com.example.model.ComplicationSlotId
import com.example.model.CustomColorMix
import com.example.model.DialStyle
import com.example.model.HandFinish
import com.example.model.SimulatedTelemetry
import com.example.model.WatchFaceUiState
import com.example.model.WatchFlavor
import com.example.model.WatchPalette
import com.example.model.WeatherCondition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.watchFaceDataStore by preferencesDataStore(name = "chronopulse_watchface_prefs")

class WatchFacePreferencesRepository(private val context: Context) {

    private object Keys {
        val SLOT_1 = stringPreferencesKey("slot_1")
        val SLOT_2 = stringPreferencesKey("slot_2")
        val SLOT_3 = stringPreferencesKey("slot_3")
        val SLOT_4 = stringPreferencesKey("slot_4")
        val PALETTE = stringPreferencesKey("palette")
        val USE_CUSTOM_PALETTE = booleanPreferencesKey("use_custom_palette")
        val HAS_CUSTOMIZED_MIX = booleanPreferencesKey("has_customized_mix")
        val CUSTOM_YANG_ARGB = intPreferencesKey("custom_yang_argb")
        val CUSTOM_YIN_ARGB = intPreferencesKey("custom_yin_argb")
        val CUSTOM_ACCENT_ARGB = intPreferencesKey("custom_accent_argb")
        val CUSTOM_HAND_FINISH = stringPreferencesKey("custom_hand_finish")
        val DIAL_STYLE = stringPreferencesKey("dial_style")
        val FLAVOR = stringPreferencesKey("flavor")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_DIGITAL = booleanPreferencesKey("show_digital")
        val SHOW_ARC_PROGRESS = booleanPreferencesKey("show_arc_progress")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val USE_LIVE_CLOCK = booleanPreferencesKey("use_live_clock")
        val STEPS = intPreferencesKey("sim_steps")
        val BATTERY = intPreferencesKey("sim_battery")
        val WEATHER_CONDITION = stringPreferencesKey("sim_weather_condition")
        val TEMP_F = intPreferencesKey("sim_temp_f")
        val USE_CELSIUS = booleanPreferencesKey("sim_use_celsius")
        val HEART_RATE = intPreferencesKey("sim_heart_rate")
        val UV_INDEX = intPreferencesKey("sim_uv_index")
    }

    val savedStateFlow: Flow<WatchFaceUiState> = context.watchFaceDataStore.data.map { prefs ->
        val slotAssignments = mapOf(
            ComplicationSlotId.LOWER_LEFT_ARC to prefs.enumOrDefault(Keys.SLOT_1, ComplicationProvider.STEPS),
            ComplicationSlotId.LOWER_CENTER_ARC to prefs.enumOrDefault(Keys.SLOT_2, ComplicationProvider.BATTERY),
            ComplicationSlotId.RIGHT_FIELD to prefs.enumOrDefault(Keys.SLOT_3, ComplicationProvider.WEATHER),
            ComplicationSlotId.LOWER_LOBE to prefs.enumOrDefault(Keys.SLOT_4, ComplicationProvider.HEART_RATE)
        )
        val flavorName = prefs[Keys.FLAVOR]
        val activeFlavor = if (flavorName == null) {
            WatchFlavor.YINYANG_PHOTO
        } else if (flavorName == "CUSTOM") {
            null
        } else {
            runCatching { WatchFlavor.valueOf(flavorName) }.getOrNull()
        }

        val defaultMix = CustomColorMix()
        val customMix = CustomColorMix(
            yangArgb = prefs[Keys.CUSTOM_YANG_ARGB] ?: defaultMix.yangArgb,
            yinArgb = prefs[Keys.CUSTOM_YIN_ARGB] ?: defaultMix.yinArgb,
            accentArgb = prefs[Keys.CUSTOM_ACCENT_ARGB] ?: defaultMix.accentArgb,
            handFinish = prefs.enumOrDefault(Keys.CUSTOM_HAND_FINISH, HandFinish.BRUSHED_SILVER)
        )

        WatchFaceUiState(
            slotAssignments = slotAssignments,
            palette = prefs.enumOrDefault(Keys.PALETTE, WatchPalette.YINYANG_CLASSIC),
            useCustomPalette = prefs[Keys.USE_CUSTOM_PALETTE] ?: false,
            hasCustomizedMix = prefs[Keys.HAS_CUSTOMIZED_MIX] ?: false,
            customMix = customMix,
            dialStyle = prefs.enumOrDefault(Keys.DIAL_STYLE, DialStyle.HYBRID),
            activeFlavor = activeFlavor,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            showDigital = prefs[Keys.SHOW_DIGITAL] ?: true,
            showArcProgress = prefs[Keys.SHOW_ARC_PROGRESS] ?: false,
            use24Hour = prefs[Keys.USE_24_HOUR] ?: false,
            useLiveClock = prefs[Keys.USE_LIVE_CLOCK] ?: true,
            telemetry = SimulatedTelemetry(
                steps = prefs[Keys.STEPS] ?: 8833,
                batteryPercent = prefs[Keys.BATTERY] ?: 85,
                weatherCondition = prefs.enumOrDefault(Keys.WEATHER_CONDITION, WeatherCondition.PARTLY_CLOUDY),
                temperatureF = prefs[Keys.TEMP_F] ?: 72,
                useCelsius = prefs[Keys.USE_CELSIUS] ?: false,
                heartRateBpm = prefs[Keys.HEART_RATE] ?: 72,
                uvIndex = prefs[Keys.UV_INDEX] ?: 4
            )
        )
    }

    suspend fun saveState(state: WatchFaceUiState) {
        context.watchFaceDataStore.edit { prefs ->
            prefs[Keys.SLOT_1] = (state.slotAssignments[ComplicationSlotId.LOWER_LEFT_ARC] ?: ComplicationProvider.STEPS).name
            prefs[Keys.SLOT_2] = (state.slotAssignments[ComplicationSlotId.LOWER_CENTER_ARC] ?: ComplicationProvider.BATTERY).name
            prefs[Keys.SLOT_3] = (state.slotAssignments[ComplicationSlotId.RIGHT_FIELD] ?: ComplicationProvider.WEATHER).name
            prefs[Keys.SLOT_4] = (state.slotAssignments[ComplicationSlotId.LOWER_LOBE] ?: ComplicationProvider.HEART_RATE).name
            prefs[Keys.PALETTE] = state.palette.name
            prefs[Keys.USE_CUSTOM_PALETTE] = state.useCustomPalette
            prefs[Keys.HAS_CUSTOMIZED_MIX] = state.hasCustomizedMix
            prefs[Keys.CUSTOM_YANG_ARGB] = state.customMix.yangArgb
            prefs[Keys.CUSTOM_YIN_ARGB] = state.customMix.yinArgb
            prefs[Keys.CUSTOM_ACCENT_ARGB] = state.customMix.accentArgb
            prefs[Keys.CUSTOM_HAND_FINISH] = state.customMix.handFinish.name
            prefs[Keys.DIAL_STYLE] = state.dialStyle.name
            prefs[Keys.FLAVOR] = state.activeFlavor?.name ?: "CUSTOM"
            prefs[Keys.SHOW_SECONDS] = state.showSeconds
            prefs[Keys.SHOW_DIGITAL] = state.showDigital
            prefs[Keys.SHOW_ARC_PROGRESS] = state.showArcProgress
            prefs[Keys.USE_24_HOUR] = state.use24Hour
            prefs[Keys.USE_LIVE_CLOCK] = state.useLiveClock
            prefs[Keys.STEPS] = state.telemetry.steps
            prefs[Keys.BATTERY] = state.telemetry.batteryPercent
            prefs[Keys.WEATHER_CONDITION] = state.telemetry.weatherCondition.name
            prefs[Keys.TEMP_F] = state.telemetry.temperatureF
            prefs[Keys.USE_CELSIUS] = state.telemetry.useCelsius
            prefs[Keys.HEART_RATE] = state.telemetry.heartRateBpm
            prefs[Keys.UV_INDEX] = state.telemetry.uvIndex
        }
    }

    private inline fun <reified T : Enum<T>> Preferences.enumOrDefault(
        key: Preferences.Key<String>,
        default: T
    ): T {
        val raw = this[key] ?: return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
