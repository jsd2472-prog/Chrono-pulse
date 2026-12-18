package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

private val ChronoPulseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ChronoPulseTheme(
    accentColor: Color = ChampagneGold,
    yinTint: Color = ObsidianBg,
    content: @Composable () -> Unit
) {
    val animAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 320),
        label = "studioAccent"
    )
    val animBg by animateColorAsState(
        targetValue = lerp(ObsidianBg, yinTint, 0.22f),
        animationSpec = tween(durationMillis = 320),
        label = "studioBg"
    )
    val animSurface by animateColorAsState(
        targetValue = lerp(TitaniumSurface, yinTint, 0.18f),
        animationSpec = tween(durationMillis = 320),
        label = "studioSurface"
    )
    val animContainer by animateColorAsState(
        targetValue = lerp(GraphiteCard, animAccent, 0.20f),
        animationSpec = tween(durationMillis = 320),
        label = "studioPrimaryContainer"
    )

    val onPrimaryColor = if (animAccent.luminance() > 0.42f) Color(0xFF101318) else Color(0xFFF7F9FC)
    val onContainerColor = lerp(animAccent, Color.White, 0.65f)
    val secondaryColor = lerp(animAccent, SapphireCyan, 0.35f)

    val dynamicScheme = darkColorScheme(
        primary = animAccent,
        onPrimary = onPrimaryColor,
        primaryContainer = animContainer,
        onPrimaryContainer = onContainerColor,
        secondary = secondaryColor,
        onSecondary = if (secondaryColor.luminance() > 0.42f) Color(0xFF0A141A) else Color.White,
        secondaryContainer = lerp(GraphiteCard, secondaryColor, 0.18f),
        onSecondaryContainer = lerp(secondaryColor, Color.White, 0.65f),
        tertiary = ElectricVolt,
        onTertiary = Color(0xFF141B02),
        background = animBg,
        onBackground = PearlInk,
        surface = animSurface,
        onSurface = PearlInk,
        surfaceVariant = GraphiteCard,
        onSurfaceVariant = SteelMuted,
        surfaceContainer = animSurface,
        surfaceContainerHigh = lerp(GraphiteCard, yinTint, 0.14f),
        surfaceContainerHighest = lerp(GraphiteCardHigh, yinTint, 0.12f),
        outline = HairlineBorder,
        outlineVariant = lerp(Color(0xFF212833), animAccent, 0.08f),
        error = AlertCrimson,
        onError = Color.White
    )

    MaterialTheme(
        colorScheme = dynamicScheme,
        typography = Typography,
        shapes = ChronoPulseShapes,
        content = content
    )
}
