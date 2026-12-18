package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

enum class ComplicationSlotId(
    val wffSlotId: Int,
    val title: String,
    val shortLabel: String,
    val positionHint: String,
    val isCurvedArc: Boolean,
    val isOnLightSurface: Boolean,
    val supportedTypesLabel: String
) {
    LOWER_LEFT_ARC(
        wffSlotId = 1,
        title = "Top-Right White Arc",
        shortLabel = "Top-Right",
        positionHint = "Inside top-right white curve",
        isCurvedArc = true,
        isOnLightSurface = true,
        supportedTypesLabel = "SHORT_TEXT · GOAL_PROGRESS · RANGED_VALUE · EMPTY"
    ),
    LOWER_CENTER_ARC(
        wffSlotId = 2,
        title = "Inner Yin-Yang Arc",
        shortLabel = "Inner Arc",
        positionHint = "Lower-center dark curve",
        isCurvedArc = true,
        isOnLightSurface = false,
        supportedTypesLabel = "SHORT_TEXT · RANGED_VALUE · GOAL_PROGRESS · EMPTY"
    ),
    RIGHT_FIELD(
        wffSlotId = 3,
        title = "Right Field (3 o'clock)",
        shortLabel = "3 o'clock",
        positionHint = "Dark field beside III",
        isCurvedArc = false,
        isOnLightSurface = false,
        supportedTypesLabel = "WEATHER · SHORT_TEXT · SMALL_IMAGE · EMPTY"
    ),
    LOWER_LOBE(
        wffSlotId = 4,
        title = "Lower Lobe (6 o'clock)",
        shortLabel = "6 o'clock",
        positionHint = "Dark lobe above VI",
        isCurvedArc = false,
        isOnLightSurface = false,
        supportedTypesLabel = "SHORT_TEXT · RANGED_VALUE · GOAL_PROGRESS · EMPTY"
    )
}

enum class ComplicationProvider(
    val displayName: String,
    val subtitle: String,
    val wffSystemProvider: String,
    val wffDefaultType: String
) {
    STEPS(
        displayName = "Steps",
        subtitle = "Daily step count & goal progress",
        wffSystemProvider = "STEP_COUNT",
        wffDefaultType = "GOAL_PROGRESS"
    ),
    BATTERY(
        displayName = "Battery",
        subtitle = "Watch battery percentage & level",
        wffSystemProvider = "WATCH_BATTERY",
        wffDefaultType = "RANGED_VALUE"
    ),
    WEATHER(
        displayName = "Weather",
        subtitle = "Live conditions & temperature",
        wffSystemProvider = "WEATHER",
        wffDefaultType = "SHORT_TEXT"
    ),
    HEART_RATE(
        displayName = "Heart Rate",
        subtitle = "Current pulse in BPM",
        wffSystemProvider = "HEART_RATE",
        wffDefaultType = "SHORT_TEXT"
    ),
    UV_INDEX(
        displayName = "UV Index",
        subtitle = "Solar UV intensity scale",
        wffSystemProvider = "DAY_AND_DATE",
        wffDefaultType = "RANGED_VALUE"
    ),
    SUNRISE_SUNSET(
        displayName = "Sunrise / Sunset",
        subtitle = "Next golden hour event",
        wffSystemProvider = "SUNRISE_SUNSET",
        wffDefaultType = "SHORT_TEXT"
    ),
    CALORIES(
        displayName = "Active Calories",
        subtitle = "Daily active energy burned",
        wffSystemProvider = "STEP_COUNT",
        wffDefaultType = "GOAL_PROGRESS"
    ),
    NEXT_EVENT(
        displayName = "Next Event",
        subtitle = "Upcoming calendar schedule",
        wffSystemProvider = "NEXT_EVENT",
        wffDefaultType = "SHORT_TEXT"
    ),
    WORLD_CLOCK(
        displayName = "World Clock",
        subtitle = "Secondary reference timezone",
        wffSystemProvider = "WORLD_CLOCK",
        wffDefaultType = "SHORT_TEXT"
    ),
    EMPTY(
        displayName = "Empty (Hidden)",
        subtitle = "Keep this slot clean and minimal",
        wffSystemProvider = "STEP_COUNT",
        wffDefaultType = "EMPTY"
    )
}

enum class WeatherCondition(
    val label: String,
    val shortCode: String,
    val wffCode: Int
) {
    PARTLY_CLOUDY("Partly Cloudy", "Partly", 12),
    CLEAR_SUNNY("Clear Sunny", "Sunny", 1),
    RAIN("Light Rain", "Rain", 9),
    THUNDERSTORM("Thunderstorm", "Storm", 15),
    SNOW("Snow Showers", "Snow", 13),
    CLEAR_NIGHT("Clear Night", "Clear", 2)
}

enum class DialStyle(
    val displayName: String,
    val wffId: String,
    val description: String
) {
    HYBRID("Hybrid", "hybrid", "Faceted analog hands + upper lobe digital clock"),
    ANALOG("Classic Analog", "analog", "Pure Roman numeral analog horology"),
    DIGITAL("Digital Focus", "digital", "Prominent digital readout with subtle skeleton hands")
}

enum class HandFinish(
    val displayName: String,
    val lightFacet: Color,
    val shadowFacet: Color
) {
    BRUSHED_SILVER("Silver", Color(0xFFECEFF4), Color(0xFF7D8592)),
    WARM_GOLD("Gold", Color(0xFFF8E1A6), Color(0xFFA68136)),
    ROSE_COPPER("Rose", Color(0xFFF3C6B4), Color(0xFF9C5E4A)),
    GUNMETAL("Gunmetal", Color(0xFF9DA6B4), Color(0xFF3E4551)),
    MATCH_ACCENT("Accent", Color(0xFFFFFFFF), Color(0xFF6B7280));

    fun resolveLight(accent: Color): Color =
        if (this == MATCH_ACCENT) lerp(accent, Color.White, 0.35f) else lightFacet

    fun resolveShadow(accent: Color): Color =
        if (this == MATCH_ACCENT) lerp(accent, Color.Black, 0.42f) else shadowFacet
}

data class ResolvedWatchPalette(
    val id: String,
    val displayName: String,
    val yangSurface: Color,
    val yinSurface: Color,
    val onYangInk: Color,
    val onYinInk: Color,
    val accent: Color,
    val bezelOuter: Color,
    val bezelInner: Color,
    val handLight: Color,
    val handShadow: Color,
    val yangHex: String,
    val yinHex: String,
    val accentHex: String
)

enum class WatchPalette(
    val wffId: String,
    val displayName: String,
    val shortName: String,
    val yangSurface: Color,
    val yinSurface: Color,
    val onYangInk: Color,
    val onYinInk: Color,
    val accent: Color,
    val bezelOuter: Color,
    val bezelInner: Color,
    val handLight: Color,
    val handShadow: Color,
    val yangHex: String,
    val yinHex: String,
    val accentHex: String
) {
    YINYANG_CLASSIC(
        wffId = "classic",
        displayName = "Yin-Yang Classic",
        shortName = "Classic",
        yangSurface = Color(0xFFF0EDE5),
        yinSurface = Color(0xFF111316),
        onYangInk = Color(0xFF181A1F),
        onYinInk = Color(0xFFF0EDE5),
        accent = Color(0xFFD9C082),
        bezelOuter = Color(0xFF494E57),
        bezelInner = Color(0xFF23272E),
        handLight = Color(0xFFECEFF4),
        handShadow = Color(0xFF7D8592),
        yangHex = "#FFF0EDE5",
        yinHex = "#FF111316",
        accentHex = "#FFD9C082"
    ),
    OBSIDIAN_GOLD(
        wffId = "obsidian_gold",
        displayName = "Obsidian & Gold",
        shortName = "Gold",
        yangSurface = Color(0xFFF5EAD6),
        yinSurface = Color(0xFF0D0E12),
        onYangInk = Color(0xFF1F1A11),
        onYinInk = Color(0xFFF5E6C4),
        accent = Color(0xFFE7BA54),
        bezelOuter = Color(0xFF6B5A38),
        bezelInner = Color(0xFF282217),
        handLight = Color(0xFFF8E1A6),
        handShadow = Color(0xFFA68136),
        yangHex = "#FFF5EAD6",
        yinHex = "#FF0D0E12",
        accentHex = "#FFE7BA54"
    ),
    TITANIUM_VOLT(
        wffId = "slate_volt",
        displayName = "Titanium & Volt",
        shortName = "Volt",
        yangSurface = Color(0xFFE7EDF5),
        yinSurface = Color(0xFF0B0E14),
        onYangInk = Color(0xFF111824),
        onYinInk = Color(0xFFE7EDF5),
        accent = Color(0xFFC8FF2E),
        bezelOuter = Color(0xFF3E4A59),
        bezelInner = Color(0xFF1C232D),
        handLight = Color(0xFFF1F5F9),
        handShadow = Color(0xFF64748B),
        yangHex = "#FFE7EDF5",
        yinHex = "#FF0B0E14",
        accentHex = "#FFC8FF2E"
    ),
    MIDNIGHT_SAPPHIRE(
        wffId = "midnight_sapphire",
        displayName = "Midnight Sapphire",
        shortName = "Sapphire",
        yangSurface = Color(0xFFEAF2FB),
        yinSurface = Color(0xFF091326),
        onYangInk = Color(0xFF0E1B33),
        onYinInk = Color(0xFFEAF2FB),
        accent = Color(0xFF38BDF8),
        bezelOuter = Color(0xFF355070),
        bezelInner = Color(0xFF16253D),
        handLight = Color(0xFFE0F2FE),
        handShadow = Color(0xFF5A7FA3),
        yangHex = "#FFEAF2FB",
        yinHex = "#FF091326",
        accentHex = "#FF38BDF8"
    ),
    EMERALD_HOROLOGY(
        wffId = "emerald_horology",
        displayName = "Emerald Horology",
        shortName = "Emerald",
        yangSurface = Color(0xFFF2F0E6),
        yinSurface = Color(0xFF0B2219),
        onYangInk = Color(0xFF0E2118),
        onYinInk = Color(0xFFECF6F0),
        accent = Color(0xFF34D399),
        bezelOuter = Color(0xFF2F5949),
        bezelInner = Color(0xFF132C22),
        handLight = Color(0xFFE9F5EE),
        handShadow = Color(0xFF5D8A76),
        yangHex = "#FFF2F0E6",
        yinHex = "#FF0B2219",
        accentHex = "#FF34D399"
    ),
    CRIMSON_CHRONO(
        wffId = "crimson_chrono",
        displayName = "Crimson Chrono",
        shortName = "Crimson",
        yangSurface = Color(0xFFECEEF2),
        yinSurface = Color(0xFF101014),
        onYangInk = Color(0xFF16161B),
        onYinInk = Color(0xFFF3F4F6),
        accent = Color(0xFFFF3B5C),
        bezelOuter = Color(0xFF57363E),
        bezelInner = Color(0xFF24161A),
        handLight = Color(0xFFF1F3F7),
        handShadow = Color(0xFF7B808C),
        yangHex = "#FFECEEF2",
        yinHex = "#FF101014",
        accentHex = "#FFFF3B5C"
    ),
    TERRACOTTA_CLAY(
        wffId = "terracotta_clay",
        displayName = "Terracotta Clay",
        shortName = "Terracotta",
        yangSurface = Color(0xFFF6E9DC),
        yinSurface = Color(0xFF1B1310),
        onYangInk = Color(0xFF281A14),
        onYinInk = Color(0xFFF7ECE1),
        accent = Color(0xFFF97316),
        bezelOuter = Color(0xFF6E4B3A),
        bezelInner = Color(0xFF2B1C16),
        handLight = Color(0xFFF6D6C2),
        handShadow = Color(0xFF9B684E),
        yangHex = "#FFF6E9DC",
        yinHex = "#FF1B1310",
        accentHex = "#FFF97316"
    ),
    AMETHYST_DUSK(
        wffId = "amethyst_dusk",
        displayName = "Amethyst Dusk",
        shortName = "Amethyst",
        yangSurface = Color(0xFFEFEBF7),
        yinSurface = Color(0xFF120E1E),
        onYangInk = Color(0xFF1B142B),
        onYinInk = Color(0xFFF1EDF9),
        accent = Color(0xFFA78BFA),
        bezelOuter = Color(0xFF4D426E),
        bezelInner = Color(0xFF201A33),
        handLight = Color(0xFFEEE8FB),
        handShadow = Color(0xFF7B6EA3),
        yangHex = "#FFEFEBF7",
        yinHex = "#FF120E1E",
        accentHex = "#FFA78BFA"
    );

    fun toResolved(): ResolvedWatchPalette = ResolvedWatchPalette(
        id = wffId,
        displayName = displayName,
        yangSurface = yangSurface,
        yinSurface = yinSurface,
        onYangInk = onYangInk,
        onYinInk = onYinInk,
        accent = accent,
        bezelOuter = bezelOuter,
        bezelInner = bezelInner,
        handLight = handLight,
        handShadow = handShadow,
        yangHex = yangHex,
        yinHex = yinHex,
        accentHex = accentHex
    )
}

data class CustomColorMix(
    val yangArgb: Int = 0xFFF2ECE1.toInt(),
    val yinArgb: Int = 0xFF101824.toInt(),
    val accentArgb: Int = 0xFF34D399.toInt(),
    val handFinish: HandFinish = HandFinish.BRUSHED_SILVER
) {
    fun toResolved(): ResolvedWatchPalette {
        val yang = Color(yangArgb)
        val yin = Color(yinArgb)
        val accent = Color(accentArgb)
        val onYang = if (yang.luminance() > 0.42f) Color(0xFF14171C) else Color(0xFFF3F5F8)
        val onYin = if (yin.luminance() > 0.42f) Color(0xFF14171C) else Color(0xFFF3F5F8)
        val bezelOuter = lerp(yin, accent, 0.28f).let { lerp(it, Color(0xFF6B7280), 0.35f) }
        val bezelInner = lerp(yin, Color.Black, 0.22f)
        return ResolvedWatchPalette(
            id = "custom",
            displayName = "Custom Mix",
            yangSurface = yang,
            yinSurface = yin,
            onYangInk = onYang,
            onYinInk = onYin,
            accent = accent,
            bezelOuter = bezelOuter,
            bezelInner = bezelInner,
            handLight = handFinish.resolveLight(accent),
            handShadow = handFinish.resolveShadow(accent),
            yangHex = yang.toWffHex(),
            yinHex = yin.toWffHex(),
            accentHex = accent.toWffHex()
        )
    }

    companion object {
        fun fromPreset(palette: WatchPalette): CustomColorMix = CustomColorMix(
            yangArgb = palette.yangSurface.toArgb(),
            yinArgb = palette.yinSurface.toArgb(),
            accentArgb = palette.accent.toArgb(),
            handFinish = when (palette) {
                WatchPalette.OBSIDIAN_GOLD -> HandFinish.WARM_GOLD
                WatchPalette.TERRACOTTA_CLAY -> HandFinish.ROSE_COPPER
                else -> HandFinish.BRUSHED_SILVER
            }
        )
    }
}

fun Color.toWffHex(): String {
    return String.format("#%08X", this.toArgb())
}

fun Color.toRgbHex(): String {
    return String.format("#%06X", this.toArgb() and 0xFFFFFF)
}

enum class WatchFlavor(
    val wffId: String,
    val displayName: String,
    val tagline: String,
    val palette: WatchPalette,
    val dialStyle: DialStyle,
    val showSeconds: Boolean,
    val showDigital: Boolean,
    val showArcProgress: Boolean,
    val slotAssignments: Map<ComplicationSlotId, ComplicationProvider>
) {
    YINYANG_PHOTO(
        wffId = "flavor_classic",
        displayName = "Yin-Yang Classic",
        tagline = "Faithful to your reference photo",
        palette = WatchPalette.YINYANG_CLASSIC,
        dialStyle = DialStyle.HYBRID,
        showSeconds = true,
        showDigital = true,
        showArcProgress = false,
        slotAssignments = mapOf(
            ComplicationSlotId.LOWER_LEFT_ARC to ComplicationProvider.STEPS,
            ComplicationSlotId.LOWER_CENTER_ARC to ComplicationProvider.BATTERY,
            ComplicationSlotId.RIGHT_FIELD to ComplicationProvider.WEATHER,
            ComplicationSlotId.LOWER_LOBE to ComplicationProvider.HEART_RATE
        )
    ),
    ACTIVE_CHRONO(
        wffId = "flavor_fitness",
        displayName = "Active Chrono",
        tagline = "Volt accents + progress arcs",
        palette = WatchPalette.TITANIUM_VOLT,
        dialStyle = DialStyle.HYBRID,
        showSeconds = true,
        showDigital = true,
        showArcProgress = true,
        slotAssignments = mapOf(
            ComplicationSlotId.LOWER_LEFT_ARC to ComplicationProvider.STEPS,
            ComplicationSlotId.LOWER_CENTER_ARC to ComplicationProvider.CALORIES,
            ComplicationSlotId.RIGHT_FIELD to ComplicationProvider.BATTERY,
            ComplicationSlotId.LOWER_LOBE to ComplicationProvider.HEART_RATE
        )
    ),
    LUXE_HOROLOGY(
        wffId = "flavor_gold",
        displayName = "Luxe Horology",
        tagline = "Warm gold & solar telemetry",
        palette = WatchPalette.OBSIDIAN_GOLD,
        dialStyle = DialStyle.ANALOG,
        showSeconds = true,
        showDigital = false,
        showArcProgress = false,
        slotAssignments = mapOf(
            ComplicationSlotId.LOWER_LEFT_ARC to ComplicationProvider.SUNRISE_SUNSET,
            ComplicationSlotId.LOWER_CENTER_ARC to ComplicationProvider.BATTERY,
            ComplicationSlotId.RIGHT_FIELD to ComplicationProvider.WEATHER,
            ComplicationSlotId.LOWER_LOBE to ComplicationProvider.WORLD_CLOCK
        )
    ),
    EMERALD_ZEN(
        wffId = "flavor_minimal",
        displayName = "Emerald Zen",
        tagline = "Racing green + clean digital",
        palette = WatchPalette.EMERALD_HOROLOGY,
        dialStyle = DialStyle.DIGITAL,
        showSeconds = false,
        showDigital = true,
        showArcProgress = true,
        slotAssignments = mapOf(
            ComplicationSlotId.LOWER_LEFT_ARC to ComplicationProvider.STEPS,
            ComplicationSlotId.LOWER_CENTER_ARC to ComplicationProvider.EMPTY,
            ComplicationSlotId.RIGHT_FIELD to ComplicationProvider.WEATHER,
            ComplicationSlotId.LOWER_LOBE to ComplicationProvider.BATTERY
        )
    )
}

data class SimulatedTelemetry(
    val steps: Int = 8833,
    val stepGoal: Int = 10000,
    val batteryPercent: Int = 85,
    val weatherCondition: WeatherCondition = WeatherCondition.PARTLY_CLOUDY,
    val temperatureF: Int = 72,
    val useCelsius: Boolean = false,
    val heartRateBpm: Int = 72,
    val uvIndex: Int = 4,
    val sunriseTime: String = "6:42 AM",
    val activeCalories: Int = 540,
    val calorieGoal: Int = 750,
    val nextEventTime: String = "2:30 PM",
    val nextEventTitle: String = "SYNC",
    val worldClockCity: String = "TYO",
    val worldClockTime: String = "03:08"
) {
    val displayTemp: Int
        get() = if (useCelsius) ((temperatureF - 32) * 5) / 9 else temperatureF

    val tempUnit: String
        get() = if (useCelsius) "°C" else "°"
}

data class ComplicationFormattedData(
    val curvedText: String,
    val primaryText: String,
    val secondaryText: String,
    val progressFraction: Float?,
    val isAlert: Boolean = false
)

fun ComplicationProvider.formatTelemetry(telemetry: SimulatedTelemetry): ComplicationFormattedData {
    return when (this) {
        ComplicationProvider.STEPS -> ComplicationFormattedData(
            curvedText = "${telemetry.steps} STEPS",
            primaryText = "${telemetry.steps}",
            secondaryText = "STEPS",
            progressFraction = (telemetry.steps.toFloat() / telemetry.stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
        )
        ComplicationProvider.BATTERY -> ComplicationFormattedData(
            curvedText = "${telemetry.batteryPercent}% BATTERY",
            primaryText = "${telemetry.batteryPercent}%",
            secondaryText = "BATT",
            progressFraction = (telemetry.batteryPercent / 100f).coerceIn(0f, 1f),
            isAlert = telemetry.batteryPercent <= 20
        )
        ComplicationProvider.WEATHER -> ComplicationFormattedData(
            curvedText = "${telemetry.displayTemp}${telemetry.tempUnit} ${telemetry.weatherCondition.shortCode.uppercase()}",
            primaryText = "${telemetry.displayTemp}${telemetry.tempUnit}",
            secondaryText = telemetry.weatherCondition.shortCode.uppercase(),
            progressFraction = null
        )
        ComplicationProvider.HEART_RATE -> ComplicationFormattedData(
            curvedText = "${telemetry.heartRateBpm} BPM",
            primaryText = "${telemetry.heartRateBpm}",
            secondaryText = "BPM",
            progressFraction = ((telemetry.heartRateBpm - 45f) / 135f).coerceIn(0f, 1f),
            isAlert = telemetry.heartRateBpm >= 140
        )
        ComplicationProvider.UV_INDEX -> ComplicationFormattedData(
            curvedText = "UV ${telemetry.uvIndex} MOD",
            primaryText = "UV ${telemetry.uvIndex}",
            secondaryText = when {
                telemetry.uvIndex <= 2 -> "LOW"
                telemetry.uvIndex <= 5 -> "MOD"
                telemetry.uvIndex <= 7 -> "HIGH"
                else -> "EXTREME"
            },
            progressFraction = (telemetry.uvIndex / 11f).coerceIn(0f, 1f),
            isAlert = telemetry.uvIndex >= 8
        )
        ComplicationProvider.SUNRISE_SUNSET -> ComplicationFormattedData(
            curvedText = "SUN ${telemetry.sunriseTime}",
            primaryText = telemetry.sunriseTime.substringBefore(" "),
            secondaryText = "SUNRISE",
            progressFraction = null
        )
        ComplicationProvider.CALORIES -> ComplicationFormattedData(
            curvedText = "${telemetry.activeCalories} KCAL",
            primaryText = "${telemetry.activeCalories}",
            secondaryText = "KCAL",
            progressFraction = (telemetry.activeCalories.toFloat() / telemetry.calorieGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
        )
        ComplicationProvider.NEXT_EVENT -> ComplicationFormattedData(
            curvedText = "${telemetry.nextEventTime} ${telemetry.nextEventTitle}",
            primaryText = telemetry.nextEventTime.substringBefore(" "),
            secondaryText = telemetry.nextEventTitle,
            progressFraction = null
        )
        ComplicationProvider.WORLD_CLOCK -> ComplicationFormattedData(
            curvedText = "${telemetry.worldClockCity} ${telemetry.worldClockTime}",
            primaryText = telemetry.worldClockTime,
            secondaryText = telemetry.worldClockCity,
            progressFraction = null
        )
        ComplicationProvider.EMPTY -> ComplicationFormattedData(
            curvedText = "",
            primaryText = "",
            secondaryText = "",
            progressFraction = null
        )
    }
}

data class WatchFaceUiState(
    val slotAssignments: Map<ComplicationSlotId, ComplicationProvider> = WatchFlavor.YINYANG_PHOTO.slotAssignments,
    val palette: WatchPalette = WatchPalette.YINYANG_CLASSIC,
    val useCustomPalette: Boolean = false,
    val hasCustomizedMix: Boolean = false,
    val customMix: CustomColorMix = CustomColorMix(),
    val dialStyle: DialStyle = DialStyle.HYBRID,
    val activeFlavor: WatchFlavor? = WatchFlavor.YINYANG_PHOTO,
    val showSeconds: Boolean = true,
    val showDigital: Boolean = true,
    val showArcProgress: Boolean = false,
    val use24Hour: Boolean = false,
    val useLiveClock: Boolean = true,
    val isAmbientMode: Boolean = false,
    val showReferenceCompare: Boolean = false,
    val showSlotGuides: Boolean = false,
    val activePickerSlot: ComplicationSlotId? = null,
    val themeCycleToast: String? = null,
    val telemetry: SimulatedTelemetry = SimulatedTelemetry()
) {
    val resolvedPalette: ResolvedWatchPalette
        get() = if (useCustomPalette) customMix.toResolved() else palette.toResolved()
}
