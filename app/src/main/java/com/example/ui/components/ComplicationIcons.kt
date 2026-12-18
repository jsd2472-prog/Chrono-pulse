package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.ComplicationProvider
import com.example.model.WeatherCondition

fun ComplicationProvider.icon(): ImageVector = when (this) {
    ComplicationProvider.STEPS -> Icons.Outlined.DirectionsWalk
    ComplicationProvider.BATTERY -> Icons.Outlined.BatteryChargingFull
    ComplicationProvider.WEATHER -> Icons.Outlined.WbCloudy
    ComplicationProvider.HEART_RATE -> Icons.Outlined.FavoriteBorder
    ComplicationProvider.UV_INDEX -> Icons.Outlined.WbSunny
    ComplicationProvider.SUNRISE_SUNSET -> Icons.Outlined.WbTwilight
    ComplicationProvider.CALORIES -> Icons.Outlined.LocalFireDepartment
    ComplicationProvider.NEXT_EVENT -> Icons.Outlined.Event
    ComplicationProvider.WORLD_CLOCK -> Icons.Outlined.Public
    ComplicationProvider.EMPTY -> Icons.Outlined.Block
}

fun WeatherCondition.icon(): ImageVector = when (this) {
    WeatherCondition.PARTLY_CLOUDY -> Icons.Outlined.WbCloudy
    WeatherCondition.CLEAR_SUNNY -> Icons.Outlined.WbSunny
    WeatherCondition.RAIN -> Icons.Outlined.WaterDrop
    WeatherCondition.THUNDERSTORM -> Icons.Outlined.Thunderstorm
    WeatherCondition.SNOW -> Icons.Outlined.AcUnit
    WeatherCondition.CLEAR_NIGHT -> Icons.Outlined.NightsStay
}
