package com.example.ui.components

import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.ComplicationProvider
import com.example.model.ComplicationSlotId
import com.example.model.DialStyle
import com.example.model.ResolvedWatchPalette
import com.example.model.WatchFaceUiState
import com.example.model.WeatherCondition
import com.example.model.formatTelemetry
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.AlertCrimson
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val YINYANG_TILT_DEG = 14f

@Composable
fun YinYangWatchFace(
    state: WatchFaceUiState,
    onSlotTapped: (ComplicationSlotId) -> Unit,
    onCenterTapped: () -> Unit,
    onCrownTapped: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val cinzelTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.cinzel) ?: Typeface.SERIF
    }
    val jakartaTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
    }
    val groteskTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.space_grotesk) ?: Typeface.SANS_SERIF
    }

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.useLiveClock, state.isAmbientMode, state.showSeconds) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            val frameDelay = when {
                !state.useLiveClock -> 500L
                state.isAmbientMode -> 1000L
                state.showSeconds -> 33L
                else -> 500L
            }
            delay(frameDelay)
        }
    }

    val targetPalette = state.resolvedPalette
    val animYang by animateColorAsState(targetPalette.yangSurface, tween(320), label = "yang")
    val animYin by animateColorAsState(targetPalette.yinSurface, tween(320), label = "yin")
    val animOnYang by animateColorAsState(targetPalette.onYangInk, tween(320), label = "onYang")
    val animOnYin by animateColorAsState(targetPalette.onYinInk, tween(320), label = "onYin")
    val animAccent by animateColorAsState(targetPalette.accent, tween(320), label = "accent")
    val animBezelOuter by animateColorAsState(targetPalette.bezelOuter, tween(320), label = "bezelOut")
    val animBezelInner by animateColorAsState(targetPalette.bezelInner, tween(320), label = "bezelIn")
    val animHandLight by animateColorAsState(targetPalette.handLight, tween(320), label = "handLight")
    val animHandShadow by animateColorAsState(targetPalette.handShadow, tween(320), label = "handShadow")

    val animatedPalette = ResolvedWatchPalette(
        id = targetPalette.id,
        displayName = targetPalette.displayName,
        yangSurface = animYang,
        yinSurface = animYin,
        onYangInk = animOnYang,
        onYinInk = animOnYin,
        accent = animAccent,
        bezelOuter = animBezelOuter,
        bezelInner = animBezelInner,
        handLight = animHandLight,
        handShadow = animHandShadow,
        yangHex = targetPalette.yangHex,
        yinHex = targetPalette.yinHex,
        accentHex = targetPalette.accentHex
    )

    val ambientProgress by animateFloatAsState(
        targetValue = if (state.isAmbientMode) 1f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "ambientTransition"
    )

    val guideAlpha by animateFloatAsState(
        targetValue = if (state.showSlotGuides || state.activePickerSlot != null) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "slotGuideAlpha"
    )

    val timeSnapshot = remember(currentTimeMillis, state.useLiveClock, state.use24Hour) {
        computeClockSnapshot(currentTimeMillis, state.useLiveClock, state.use24Hour)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("yinyang_watch_face_canvas")
            .semantics {
                contentDescription = "ChronoPulse Wear OS 6 Yin-Yang watch face displaying ${timeSnapshot.digitalTime} in ${animatedPalette.displayName} theme"
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(state.slotAssignments) {
                    detectTapGestures { tap ->
                        val minDim = size.width.coerceAtMost(size.height).toFloat()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dialRadius = minDim * 0.42f

                        // 1. Hardware crown at ~2 o'clock (toggle Ambient AOD)
                        val crownAngleRad = Math.toRadians(-36.0)
                        val crownCenter = Offset(
                            center.x + (dialRadius * 1.15f) * cos(crownAngleRad).toFloat(),
                            center.y + (dialRadius * 1.15f) * sin(crownAngleRad).toFloat()
                        )
                        if (hypot(tap.x - crownCenter.x, tap.y - crownCenter.y) <= dialRadius * 0.22f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCrownTapped()
                            return@detectTapGestures
                        }

                        // 2. Center pinion zone (tap center to cycle theme colors!)
                        if (hypot(tap.x - center.x, tap.y - center.y) <= dialRadius * 0.22f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCenterTapped()
                            return@detectTapGestures
                        }

                        // 3. Customizable complication slots
                        val hitSlot = hitTestComplicationSlot(tap, center, dialRadius)
                        if (hitSlot != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSlotTapped(hitSlot)
                        }
                    }
                }
        ) {
            val minDim = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val dialRadius = minDim * 0.42f
            val bezelOuterRadius = minDim * 0.482f

            // 1. Ambient Halo behind hardware casing
            if (ambientProgress < 0.95f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            animatedPalette.accent.copy(alpha = 0.20f * (1f - ambientProgress)),
                            Color.Transparent
                        ),
                        center = center,
                        radius = minDim * 0.52f
                    ),
                    radius = minDim * 0.52f,
                    center = center
                )
            }

            // 2. Hardware Crown Button at ~2 o'clock
            drawHardwareCrown(
                center = center,
                bezelOuterRadius = bezelOuterRadius,
                palette = animatedPalette,
                isAmbient = state.isAmbientMode
            )

            // 3. Brushed Metallic Bezel
            drawMetallicBezel(
                center = center,
                bezelOuterRadius = bezelOuterRadius,
                dialRadius = dialRadius,
                palette = animatedPalette
            )

            // 4. Clipped Circular Dial Interior
            val dialClip = Path().apply {
                addOval(
                    Rect(
                        left = center.x - dialRadius,
                        top = center.y - dialRadius,
                        right = center.x + dialRadius,
                        bottom = center.y + dialRadius
                    )
                )
            }

            clipPath(dialClip) {
                drawYinYangDial(
                    center = center,
                    radius = dialRadius,
                    palette = animatedPalette,
                    ambientProgress = ambientProgress
                )

                drawOuterMinuteTicks(
                    center = center,
                    radius = dialRadius,
                    palette = animatedPalette,
                    ambientProgress = ambientProgress
                )

                drawRomanNumerals(
                    center = center,
                    radius = dialRadius,
                    palette = animatedPalette,
                    ambientProgress = ambientProgress,
                    typeface = cinzelTypeface
                )

                if (state.showDigital) {
                    drawUpperDigitalCluster(
                        center = center,
                        radius = dialRadius,
                        snapshot = timeSnapshot,
                        state = state,
                        palette = animatedPalette,
                        ambientProgress = ambientProgress,
                        dateTypeface = jakartaTypeface,
                        timeTypeface = groteskTypeface
                    )
                }

                drawSlot1TopRightWhiteArc(
                    center = center,
                    radius = dialRadius,
                    state = state,
                    palette = animatedPalette,
                    ambientProgress = ambientProgress,
                    guideAlpha = guideAlpha,
                    typeface = jakartaTypeface
                )

                drawSlot2InnerArc(
                    center = center,
                    radius = dialRadius,
                    state = state,
                    palette = animatedPalette,
                    ambientProgress = ambientProgress,
                    guideAlpha = guideAlpha,
                    typeface = jakartaTypeface
                )

                drawSlot3RightField(
                    center = center,
                    radius = dialRadius,
                    state = state,
                    palette = animatedPalette,
                    ambientProgress = ambientProgress,
                    guideAlpha = guideAlpha,
                    typeface = jakartaTypeface
                )

                drawSlot4LowerLobe(
                    center = center,
                    radius = dialRadius,
                    state = state,
                    palette = animatedPalette,
                    ambientProgress = ambientProgress,
                    guideAlpha = guideAlpha,
                    valueTypeface = groteskTypeface,
                    labelTypeface = jakartaTypeface
                )

                // Center tap-to-cycle theme guide ring when slot guides are active
                if (guideAlpha > 0.02f && state.activePickerSlot == null) {
                    drawCircle(
                        color = animatedPalette.accent.copy(alpha = 0.55f * guideAlpha),
                        radius = dialRadius * 0.17f,
                        center = center,
                        style = Stroke(
                            width = 2.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                        )
                    )
                }

                drawAnalogHands(
                    center = center,
                    radius = dialRadius,
                    snapshot = timeSnapshot,
                    state = state,
                    palette = animatedPalette,
                    ambientProgress = ambientProgress
                )

                if (ambientProgress < 0.9f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.86f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.28f * (1f - ambientProgress))
                            ),
                            center = center,
                            radius = dialRadius
                        ),
                        radius = dialRadius,
                        center = center
                    )
                }
            }
        }
    }
}

private data class ClockSnapshot(
    val hourAngleDeg: Float,
    val minuteAngleDeg: Float,
    val secondAngleDeg: Float,
    val dateLabel: String,
    val digitalTime: String
)

private fun computeClockSnapshot(
    timeMillis: Long,
    useLiveClock: Boolean,
    use24Hour: Boolean
): ClockSnapshot {
    if (!useLiveClock) {
        val hourAngle = (10f + 8f / 60f) * 30f
        val minuteAngle = (8f + 28f / 60f) * 6f
        val secondAngle = 28f * 6f
        return ClockSnapshot(
            hourAngleDeg = hourAngle,
            minuteAngleDeg = minuteAngle,
            secondAngleDeg = secondAngle,
            dateLabel = "FRI 6 FEB",
            digitalTime = "10:08"
        )
    }

    val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val hour12 = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)
    val millis = cal.get(Calendar.MILLISECOND)

    val preciseSecond = second + millis / 1000f
    val preciseMinute = minute + preciseSecond / 60f
    val preciseHour = (hour12 % 12) + preciseMinute / 60f

    val dayOfWeek = cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.US)
        ?.uppercase(Locale.US) ?: "FRI"
    val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
    val month = cal.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.US)
        ?.uppercase(Locale.US) ?: "FEB"

    val displayHour = if (use24Hour) {
        hour24
    } else {
        if (hour12 == 0) 12 else hour12
    }
    val formattedTime = String.format(Locale.US, "%d:%02d", displayHour, minute)

    return ClockSnapshot(
        hourAngleDeg = preciseHour * 30f,
        minuteAngleDeg = preciseMinute * 6f,
        secondAngleDeg = preciseSecond * 6f,
        dateLabel = "$dayOfWeek $dayOfMonth $month",
        digitalTime = formattedTime
    )
}

private fun upperLobeCenter(center: Offset, radius: Float): Offset {
    val rad = Math.toRadians(YINYANG_TILT_DEG.toDouble())
    return Offset(
        x = center.x + (radius * 0.5f) * sin(rad).toFloat(),
        y = center.y - (radius * 0.5f) * cos(rad).toFloat()
    )
}

private fun lowerLobeCenter(center: Offset, radius: Float): Offset {
    val rad = Math.toRadians(YINYANG_TILT_DEG.toDouble())
    return Offset(
        x = center.x - (radius * 0.5f) * sin(rad).toFloat(),
        y = center.y + (radius * 0.5f) * cos(rad).toFloat()
    )
}

private fun hitTestComplicationSlot(
    tap: Offset,
    center: Offset,
    radius: Float
): ComplicationSlotId? {
    val upperCenter = upperLobeCenter(center, radius)
    val lowerCenter = lowerLobeCenter(center, radius)

    // Slot 1: Top-right inside the white Yin-Yang curve
    val udx = tap.x - upperCenter.x
    val udy = tap.y - upperCenter.y
    val upperDist = hypot(udx, udy)
    if (udx > radius * 0.06f && tap.y < center.y - radius * 0.14f && upperDist in (radius * 0.20f)..(radius * 0.54f)) {
        return ComplicationSlotId.LOWER_LEFT_ARC
    }

    // Slot 3: Right field beside III
    val slot3Center = Offset(center.x + radius * 0.44f, center.y - radius * 0.04f)
    if (hypot(tap.x - slot3Center.x, tap.y - slot3Center.y) <= radius * 0.25f) {
        return ComplicationSlotId.RIGHT_FIELD
    }

    // Slot 4: Lower dark lobe center (6 o'clock)
    val slot4Center = Offset(center.x + radius * 0.08f, center.y + radius * 0.42f)
    if (hypot(tap.x - slot4Center.x, tap.y - slot4Center.y) <= radius * 0.23f) {
        return ComplicationSlotId.LOWER_LOBE
    }

    // Slot 2: Lower-center inner dark Yin-Yang S-curve arc
    val dx = tap.x - lowerCenter.x
    val dy = tap.y - lowerCenter.y
    val dist = hypot(dx, dy)
    if (dx < radius * 0.10f && tap.y > center.y - radius * 0.08f && dist in (radius * 0.22f)..(radius * 0.54f)) {
        return ComplicationSlotId.LOWER_CENTER_ARC
    }

    return null
}

private fun DrawScope.drawHardwareCrown(
    center: Offset,
    bezelOuterRadius: Float,
    palette: ResolvedWatchPalette,
    isAmbient: Boolean
) {
    rotate(degrees = 54f, pivot = center) {
        val crownWidth = bezelOuterRadius * 0.14f
        val crownHeight = bezelOuterRadius * 0.065f
        val crownTop = center.y - bezelOuterRadius - crownHeight * 0.72f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    palette.bezelInner,
                    if (isAmbient) palette.accent.copy(alpha = 0.7f) else lerp(palette.bezelOuter, Color.White, 0.42f),
                    palette.bezelInner
                ),
                startX = center.x - crownWidth / 2f,
                endX = center.x + crownWidth / 2f
            ),
            topLeft = Offset(center.x - crownWidth / 2f, crownTop),
            size = Size(crownWidth, crownHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
        )
    }
}

private fun DrawScope.drawMetallicBezel(
    center: Offset,
    bezelOuterRadius: Float,
    dialRadius: Float,
    palette: ResolvedWatchPalette
) {
    val highlight = lerp(palette.bezelOuter, Color.White, 0.35f)
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                palette.bezelInner,
                palette.bezelOuter,
                highlight,
                palette.bezelInner,
                palette.bezelOuter,
                lerp(palette.bezelOuter, palette.accent, 0.22f),
                palette.bezelInner
            ),
            center = center
        ),
        radius = bezelOuterRadius,
        center = center
    )

    val midRadius = (bezelOuterRadius + dialRadius) / 2f
    drawCircle(
        color = Color(0xFF0E1116),
        radius = dialRadius + (bezelOuterRadius - dialRadius) * 0.28f,
        center = center
    )

    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.30f),
                Color.Transparent,
                Color.Black.copy(alpha = 0.55f)
            ),
            start = Offset(center.x - bezelOuterRadius, center.y - bezelOuterRadius),
            end = Offset(center.x + bezelOuterRadius, center.y + bezelOuterRadius)
        ),
        radius = bezelOuterRadius - 1.5f,
        center = center,
        style = Stroke(width = 2.5f)
    )

    drawCircle(
        color = palette.accent.copy(alpha = 0.14f),
        radius = midRadius,
        center = center,
        style = Stroke(width = 1.1f)
    )
}

private fun DrawScope.drawYinYangDial(
    center: Offset,
    radius: Float,
    palette: ResolvedWatchPalette,
    ambientProgress: Float
) {
    val yinColor = lerp(palette.yinSurface, Color.Black, ambientProgress)
    val yangColor = lerp(palette.yangSurface, Color.Black, ambientProgress)

    drawCircle(
        color = yinColor,
        radius = radius,
        center = center
    )

    val yangPath = Path().apply {
        arcTo(
            rect = Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius),
            startAngleDegrees = 90f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )
        arcTo(
            rect = Rect(center.x - radius / 2f, center.y - radius, center.x + radius / 2f, center.y),
            startAngleDegrees = -90f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )
        arcTo(
            rect = Rect(center.x - radius / 2f, center.y, center.x + radius / 2f, center.y + radius),
            startAngleDegrees = -90f,
            sweepAngleDegrees = -180f,
            forceMoveTo = false
        )
        close()
    }

    rotate(degrees = YINYANG_TILT_DEG, pivot = center) {
        if (ambientProgress < 0.99f) {
            drawPath(
                path = yangPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        yangColor,
                        lerp(yangColor, Color.Black, 0.08f * (1f - ambientProgress))
                    ),
                    center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                    radius = radius * 1.45f
                )
            )
        }

        if (ambientProgress > 0.02f) {
            val sCurve = Path().apply {
                arcTo(
                    rect = Rect(center.x - radius / 2f, center.y - radius, center.x + radius / 2f, center.y),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = true
                )
                arcTo(
                    rect = Rect(center.x - radius / 2f, center.y, center.x + radius / 2f, center.y + radius),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false
                )
            }
            drawPath(
                path = sCurve,
                color = palette.accent.copy(alpha = 0.30f * ambientProgress),
                style = Stroke(width = 1.6f)
            )
            drawCircle(
                color = palette.onYinInk.copy(alpha = 0.22f * ambientProgress),
                radius = radius - 2f,
                center = center,
                style = Stroke(width = 1.5f)
            )
        }
    }
}

private fun DrawScope.drawOuterMinuteTicks(
    center: Offset,
    radius: Float,
    palette: ResolvedWatchPalette,
    ambientProgress: Float
) {
    val outerR = radius * 0.985f
    val innerMinorR = radius * 0.945f
    val innerMajorR = radius * 0.93f
    val ambientInk = Color(0xFFD5DCE6)

    for (i in 0 until 60) {
        val deg = i * 6f
        val isMajor = i % 5 == 0
        if (ambientProgress > 0.7f && !isMajor) continue

        val onLightSide = deg >= (180f + YINYANG_TILT_DEG) || deg <= YINYANG_TILT_DEG
        val baseInk = if (onLightSide) {
            lerp(palette.onYangInk, ambientInk, ambientProgress)
        } else {
            lerp(palette.onYinInk, ambientInk, ambientProgress)
        }

        val alpha = if (isMajor) 0.48f else 0.24f
        val rad = Math.toRadians((deg - 90f).toDouble())
        val startR = if (isMajor) innerMajorR else innerMinorR

        drawLine(
            color = baseInk.copy(alpha = alpha * (1f - ambientProgress * 0.45f)),
            start = Offset(center.x + startR * cos(rad).toFloat(), center.y + startR * sin(rad).toFloat()),
            end = Offset(center.x + outerR * cos(rad).toFloat(), center.y + outerR * sin(rad).toFloat()),
            strokeWidth = if (isMajor) 2.2f else 1.2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRomanNumerals(
    center: Offset,
    radius: Float,
    palette: ResolvedWatchPalette,
    ambientProgress: Float,
    typeface: Typeface
) {
    val numerals = listOf("XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI")
    val numeralRadius = radius * 0.845f
    val ambientInk = Color(0xFFDCE2EC).copy(alpha = 0.74f)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textAlign = Paint.Align.CENTER
        textSize = radius * 0.132f
        letterSpacing = 0.03f
    }

    numerals.forEachIndexed { index, text ->
        val hourDeg = index * 30f
        val isOnLightSide = index == 0 || index >= 7
        val activeColor = if (isOnLightSide) {
            lerp(palette.onYangInk, ambientInk, ambientProgress)
        } else {
            lerp(palette.onYinInk.copy(alpha = 0.95f), ambientInk, ambientProgress)
        }
        paint.color = activeColor.toArgb()

        val rad = Math.toRadians((hourDeg - 90f).toDouble())
        val x = center.x + numeralRadius * cos(rad).toFloat()
        val y = center.y + numeralRadius * sin(rad).toFloat()

        val rotationDeg = when (index) {
            0 -> 0f
            6 -> 0f
            in 1..5 -> hourDeg
            else -> hourDeg - 360f
        }

        val nativeCanvas = drawContext.canvas.nativeCanvas
        nativeCanvas.save()
        nativeCanvas.translate(x, y)
        nativeCanvas.rotate(rotationDeg)
        val baseline = -(paint.descent() + paint.ascent()) / 2f
        nativeCanvas.drawText(text, 0f, baseline, paint)
        nativeCanvas.restore()
    }
}

private fun DrawScope.drawUpperDigitalCluster(
    center: Offset,
    radius: Float,
    snapshot: ClockSnapshot,
    state: WatchFaceUiState,
    palette: ResolvedWatchPalette,
    ambientProgress: Float,
    dateTypeface: Typeface,
    timeTypeface: Typeface
) {
    val isDigitalFocus = state.dialStyle == DialStyle.DIGITAL
    val clusterX = center.x - radius * 0.13f
    val dateY = center.y - radius * (if (isDigitalFocus) 0.51f else 0.50f)
    val timeY = center.y - radius * (if (isDigitalFocus) 0.29f else 0.32f)

    val inkColor = lerp(
        palette.onYangInk,
        Color(0xFFE2E8F0).copy(alpha = 0.85f),
        ambientProgress
    )

    val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = dateTypeface
        textAlign = Paint.Align.CENTER
        textSize = radius * 0.092f
        color = inkColor.copy(alpha = 0.88f).toArgb()
        letterSpacing = 0.06f
    }

    val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = timeTypeface
        textAlign = Paint.Align.CENTER
        textSize = radius * (if (isDigitalFocus) 0.255f else 0.21f)
        color = inkColor.toArgb()
        letterSpacing = 0.02f
    }

    val nativeCanvas = drawContext.canvas.nativeCanvas
    nativeCanvas.drawText(snapshot.dateLabel, clusterX, dateY, datePaint)
    nativeCanvas.drawText(snapshot.digitalTime, clusterX, timeY, timePaint)
}

private fun DrawScope.drawSlot1TopRightWhiteArc(
    center: Offset,
    radius: Float,
    state: WatchFaceUiState,
    palette: ResolvedWatchPalette,
    ambientProgress: Float,
    guideAlpha: Float,
    typeface: Typeface
) {
    val provider = state.slotAssignments[ComplicationSlotId.LOWER_LEFT_ARC] ?: ComplicationProvider.STEPS
    val formatted = provider.formatTelemetry(state.telemetry)
    val upperCenter = upperLobeCenter(center, radius)
    val arcRadius = radius * 0.415f
    val isSelected = state.activePickerSlot == ComplicationSlotId.LOWER_LEFT_ARC

    if (guideAlpha > 0.02f || isSelected) {
        drawArc(
            color = palette.accent.copy(alpha = if (isSelected) 0.95f else 0.55f * guideAlpha),
            startAngle = -64f,
            sweepAngle = 114f,
            useCenter = false,
            topLeft = Offset(upperCenter.x - arcRadius, upperCenter.y - arcRadius),
            size = Size(arcRadius * 2f, arcRadius * 2f),
            style = Stroke(
                width = if (isSelected) 4.5f else 2.2f,
                cap = StrokeCap.Round,
                pathEffect = if (isSelected) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        )
    }

    if (provider == ComplicationProvider.EMPTY) return

    if (state.showArcProgress && formatted.progressFraction != null) {
        val trackR = arcRadius - radius * 0.056f
        val trackInk = lerp(palette.onYangInk, Color(0xFFD5DCE6), ambientProgress)
        drawArc(
            color = trackInk.copy(alpha = 0.14f),
            startAngle = -56f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = Offset(upperCenter.x - trackR, upperCenter.y - trackR),
            size = Size(trackR * 2f, trackR * 2f),
            style = Stroke(width = radius * 0.02f, cap = StrokeCap.Round)
        )
        drawArc(
            color = if (formatted.isAlert) AlertCrimson else palette.accent,
            startAngle = -56f,
            sweepAngle = 98f * formatted.progressFraction,
            useCenter = false,
            topLeft = Offset(upperCenter.x - trackR, upperCenter.y - trackR),
            size = Size(trackR * 2f, trackR * 2f),
            style = Stroke(width = radius * 0.02f, cap = StrokeCap.Round)
        )
    }

    val textColor = when {
        formatted.isAlert && ambientProgress < 0.5f -> AlertCrimson
        else -> lerp(palette.onYangInk, Color(0xFFD5DCE6).copy(alpha = 0.74f), ambientProgress)
    }

    drawCurvedText(
        text = formatted.curvedText,
        arcCenter = upperCenter,
        arcRadius = arcRadius,
        startAngleDeg = -66f,
        sweepAngleDeg = 122f,
        textSizePx = radius * 0.075f,
        color = textColor,
        typeface = typeface
    )
}

private fun DrawScope.drawSlot2InnerArc(
    center: Offset,
    radius: Float,
    state: WatchFaceUiState,
    palette: ResolvedWatchPalette,
    ambientProgress: Float,
    guideAlpha: Float,
    typeface: Typeface
) {
    val provider = state.slotAssignments[ComplicationSlotId.LOWER_CENTER_ARC] ?: ComplicationProvider.BATTERY
    val formatted = provider.formatTelemetry(state.telemetry)
    val lowerCenter = lowerLobeCenter(center, radius)
    val arcRadius = radius * 0.415f
    val isSelected = state.activePickerSlot == ComplicationSlotId.LOWER_CENTER_ARC

    if (guideAlpha > 0.02f || isSelected) {
        drawArc(
            color = palette.accent.copy(alpha = if (isSelected) 0.95f else 0.55f * guideAlpha),
            startAngle = 116f,
            sweepAngle = 112f,
            useCenter = false,
            topLeft = Offset(lowerCenter.x - arcRadius, lowerCenter.y - arcRadius),
            size = Size(arcRadius * 2f, arcRadius * 2f),
            style = Stroke(
                width = if (isSelected) 4.5f else 2.2f,
                cap = StrokeCap.Round,
                pathEffect = if (isSelected) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        )
    }

    if (provider == ComplicationProvider.EMPTY) return

    if (state.showArcProgress && formatted.progressFraction != null) {
        val trackR = arcRadius - radius * 0.055f
        val trackInk = lerp(palette.onYinInk, Color(0xFFD5DCE6), ambientProgress)
        drawArc(
            color = trackInk.copy(alpha = 0.14f),
            startAngle = 122f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(lowerCenter.x - trackR, lowerCenter.y - trackR),
            size = Size(trackR * 2f, trackR * 2f),
            style = Stroke(width = radius * 0.02f, cap = StrokeCap.Round)
        )
        val gaugeColor = if (formatted.isAlert) AlertAmber else palette.accent
        drawArc(
            color = gaugeColor.copy(alpha = lerpFloat(0.95f, 0.55f, ambientProgress)),
            startAngle = 122f,
            sweepAngle = 100f * formatted.progressFraction,
            useCenter = false,
            topLeft = Offset(lowerCenter.x - trackR, lowerCenter.y - trackR),
            size = Size(trackR * 2f, trackR * 2f),
            style = Stroke(width = radius * 0.02f, cap = StrokeCap.Round)
        )
    }

    val textColor = when {
        formatted.isAlert && ambientProgress < 0.5f -> AlertAmber
        else -> lerp(palette.onYinInk.copy(alpha = 0.78f), Color(0xFFD5DCE6).copy(alpha = 0.60f), ambientProgress)
    }

    drawCurvedText(
        text = formatted.curvedText,
        arcCenter = lowerCenter,
        arcRadius = arcRadius,
        startAngleDeg = 112f,
        sweepAngleDeg = 120f,
        textSizePx = radius * 0.072f,
        color = textColor,
        typeface = typeface
    )
}

private fun DrawScope.drawSlot3RightField(
    center: Offset,
    radius: Float,
    state: WatchFaceUiState,
    palette: ResolvedWatchPalette,
    ambientProgress: Float,
    guideAlpha: Float,
    typeface: Typeface
) {
    val provider = state.slotAssignments[ComplicationSlotId.RIGHT_FIELD] ?: ComplicationProvider.WEATHER
    val formatted = provider.formatTelemetry(state.telemetry)
    val slotCenter = Offset(center.x + radius * 0.44f, center.y - radius * 0.04f)
    val isSelected = state.activePickerSlot == ComplicationSlotId.RIGHT_FIELD

    if (guideAlpha > 0.02f || isSelected) {
        drawCircle(
            color = palette.accent.copy(alpha = if (isSelected) 0.95f else 0.55f * guideAlpha),
            radius = radius * 0.21f,
            center = slotCenter,
            style = Stroke(
                width = if (isSelected) 4f else 2f,
                pathEffect = if (isSelected) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        )
    }

    if (provider == ComplicationProvider.EMPTY) return

    val ink = when {
        formatted.isAlert && ambientProgress < 0.5f -> AlertAmber
        else -> lerp(palette.onYinInk.copy(alpha = 0.95f), Color(0xFFD5DCE6).copy(alpha = 0.72f), ambientProgress)
    }

    if (provider == ComplicationProvider.WEATHER) {
        val iconCenter = Offset(slotCenter.x - radius * 0.095f, slotCenter.y + radius * 0.02f)
        drawWeatherGlyph(
            center = iconCenter,
            glyphRadius = radius * 0.088f,
            condition = state.telemetry.weatherCondition,
            ink = ink,
            accent = palette.accent,
            surfaceBg = lerp(palette.yinSurface, Color.Black, ambientProgress),
            ambientProgress = ambientProgress
        )

        val tempPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textAlign = Paint.Align.LEFT
            textSize = radius * 0.125f
            color = ink.toArgb()
        }
        val nativeCanvas = drawContext.canvas.nativeCanvas
        nativeCanvas.drawText(formatted.primaryText, slotCenter.x + radius * 0.025f, slotCenter.y + radius * 0.01f, tempPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
            textSize = radius * 0.052f
            color = ink.copy(alpha = 0.58f).toArgb()
            letterSpacing = 0.08f
        }
        nativeCanvas.drawText(
            formatted.secondaryText,
            slotCenter.x + radius * 0.02f,
            slotCenter.y + radius * 0.135f,
            subPaint
        )
    } else {
        if (formatted.progressFraction != null) {
            drawCircle(
                color = ink.copy(alpha = 0.14f),
                radius = radius * 0.165f,
                center = slotCenter,
                style = Stroke(width = radius * 0.018f)
            )
            drawArc(
                color = if (formatted.isAlert) AlertAmber else palette.accent.copy(
                    alpha = lerpFloat(0.9f, 0.55f, ambientProgress)
                ),
                startAngle = -90f,
                sweepAngle = 360f * formatted.progressFraction,
                useCenter = false,
                topLeft = Offset(slotCenter.x - radius * 0.165f, slotCenter.y - radius * 0.165f),
                size = Size(radius * 0.33f, radius * 0.33f),
                style = Stroke(width = radius * 0.018f, cap = StrokeCap.Round)
            )
        }

        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
            textSize = radius * 0.105f
            color = ink.toArgb()
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
            textSize = radius * 0.056f
            color = ink.copy(alpha = 0.65f).toArgb()
            letterSpacing = 0.08f
        }
        val nativeCanvas = drawContext.canvas.nativeCanvas
        nativeCanvas.drawText(formatted.primaryText, slotCenter.x, slotCenter.y + radius * 0.01f, valuePaint)
        nativeCanvas.drawText(formatted.secondaryText, slotCenter.x, slotCenter.y + radius * 0.095f, labelPaint)
    }
}

private fun DrawScope.drawSlot4LowerLobe(
    center: Offset,
    radius: Float,
    state: WatchFaceUiState,
    palette: ResolvedWatchPalette,
    ambientProgress: Float,
    guideAlpha: Float,
    valueTypeface: Typeface,
    labelTypeface: Typeface
) {
    val provider = state.slotAssignments[ComplicationSlotId.LOWER_LOBE] ?: ComplicationProvider.HEART_RATE
    val formatted = provider.formatTelemetry(state.telemetry)
    val slotCenter = Offset(center.x + radius * 0.085f, center.y + radius * 0.42f)
    val isSelected = state.activePickerSlot == ComplicationSlotId.LOWER_LOBE

    if (guideAlpha > 0.02f || isSelected) {
        drawCircle(
            color = palette.accent.copy(alpha = if (isSelected) 0.95f else 0.55f * guideAlpha),
            radius = radius * 0.21f,
            center = slotCenter,
            style = Stroke(
                width = if (isSelected) 4f else 2f,
                pathEffect = if (isSelected) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        )
    }

    if (provider == ComplicationProvider.EMPTY) return

    val ink = when {
        formatted.isAlert && ambientProgress < 0.5f -> AlertCrimson
        else -> lerp(palette.onYinInk.copy(alpha = 0.92f), Color(0xFFD5DCE6).copy(alpha = 0.68f), ambientProgress)
    }

    if (state.showArcProgress && formatted.progressFraction != null) {
        val ringR = radius * 0.175f
        drawCircle(
            color = ink.copy(alpha = 0.12f),
            radius = ringR,
            center = slotCenter,
            style = Stroke(width = radius * 0.016f)
        )
        drawArc(
            color = if (formatted.isAlert) AlertCrimson else palette.accent.copy(
                alpha = lerpFloat(0.88f, 0.5f, ambientProgress)
            ),
            startAngle = -90f,
            sweepAngle = 360f * formatted.progressFraction,
            useCenter = false,
            topLeft = Offset(slotCenter.x - ringR, slotCenter.y - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = radius * 0.016f, cap = StrokeCap.Round)
        )
    }

    val nativeCanvas = drawContext.canvas.nativeCanvas
    if (provider == ComplicationProvider.WEATHER) {
        drawWeatherGlyph(
            center = Offset(slotCenter.x, slotCenter.y - radius * 0.055f),
            glyphRadius = radius * 0.072f,
            condition = state.telemetry.weatherCondition,
            ink = ink,
            accent = palette.accent,
            surfaceBg = lerp(palette.yinSurface, Color.Black, ambientProgress),
            ambientProgress = ambientProgress
        )
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = valueTypeface
            textAlign = Paint.Align.CENTER
            textSize = radius * 0.105f
            color = ink.toArgb()
        }
        nativeCanvas.drawText(formatted.primaryText, slotCenter.x, slotCenter.y + radius * 0.105f, valPaint)
    } else {
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = valueTypeface
            textAlign = Paint.Align.CENTER
            textSize = radius * 0.122f
            color = ink.toArgb()
        }
        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = labelTypeface
            textAlign = Paint.Align.CENTER
            textSize = radius * 0.078f
            color = ink.copy(alpha = 0.78f).toArgb()
            letterSpacing = 0.07f
        }
        nativeCanvas.drawText(formatted.primaryText, slotCenter.x, slotCenter.y - radius * 0.005f, valPaint)
        nativeCanvas.drawText(formatted.secondaryText, slotCenter.x, slotCenter.y + radius * 0.098f, unitPaint)
    }
}

private fun DrawScope.drawWeatherGlyph(
    center: Offset,
    glyphRadius: Float,
    condition: WeatherCondition,
    ink: Color,
    accent: Color,
    surfaceBg: Color,
    ambientProgress: Float
) {
    val sunColor = lerp(accent, ink, ambientProgress)
    when (condition) {
        WeatherCondition.PARTLY_CLOUDY -> {
            val sunCenter = Offset(center.x - glyphRadius * 0.34f, center.y - glyphRadius * 0.28f)
            val sunR = glyphRadius * 0.44f
            drawCircle(color = sunColor, radius = sunR, center = sunCenter)
            for (ray in 0 until 8) {
                val angle = Math.toRadians(ray * 45.0)
                drawLine(
                    color = sunColor,
                    start = Offset(
                        sunCenter.x + (sunR * 1.25f) * cos(angle).toFloat(),
                        sunCenter.y + (sunR * 1.25f) * sin(angle).toFloat()
                    ),
                    end = Offset(
                        sunCenter.x + (sunR * 1.65f) * cos(angle).toFloat(),
                        sunCenter.y + (sunR * 1.65f) * sin(angle).toFloat()
                    ),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
            }
            drawCloudShape(
                center = Offset(center.x + glyphRadius * 0.15f, center.y + glyphRadius * 0.22f),
                width = glyphRadius * 1.38f,
                color = ink,
                outlineColor = surfaceBg
            )
        }
        WeatherCondition.CLEAR_SUNNY -> {
            val sunR = glyphRadius * 0.52f
            drawCircle(color = sunColor, radius = sunR, center = center)
            for (ray in 0 until 8) {
                val angle = Math.toRadians(ray * 45.0)
                drawLine(
                    color = sunColor,
                    start = Offset(
                        center.x + (sunR * 1.3f) * cos(angle).toFloat(),
                        center.y + (sunR * 1.3f) * sin(angle).toFloat()
                    ),
                    end = Offset(
                        center.x + (sunR * 1.75f) * cos(angle).toFloat(),
                        center.y + (sunR * 1.75f) * sin(angle).toFloat()
                    ),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }
        WeatherCondition.RAIN -> {
            drawCloudShape(
                center = Offset(center.x, center.y - glyphRadius * 0.12f),
                width = glyphRadius * 1.42f,
                color = ink,
                outlineColor = surfaceBg
            )
            val dropColor = lerp(Color(0xFF38BDF8), ink, ambientProgress)
            for (dx in listOf(-0.35f, 0f, 0.35f)) {
                drawLine(
                    color = dropColor,
                    start = Offset(center.x + glyphRadius * dx, center.y + glyphRadius * 0.32f),
                    end = Offset(center.x + glyphRadius * (dx - 0.12f), center.y + glyphRadius * 0.72f),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round
                )
            }
        }
        WeatherCondition.THUNDERSTORM -> {
            drawCloudShape(
                center = Offset(center.x, center.y - glyphRadius * 0.16f),
                width = glyphRadius * 1.42f,
                color = ink.copy(alpha = 0.88f),
                outlineColor = surfaceBg
            )
            val bolt = Path().apply {
                moveTo(center.x + glyphRadius * 0.05f, center.y + glyphRadius * 0.12f)
                lineTo(center.x - glyphRadius * 0.18f, center.y + glyphRadius * 0.48f)
                lineTo(center.x + glyphRadius * 0.04f, center.y + glyphRadius * 0.48f)
                lineTo(center.x - glyphRadius * 0.12f, center.y + glyphRadius * 0.88f)
                lineTo(center.x + glyphRadius * 0.25f, center.y + glyphRadius * 0.36f)
                lineTo(center.x + glyphRadius * 0.04f, center.y + glyphRadius * 0.36f)
                close()
            }
            drawPath(path = bolt, color = lerp(AlertAmber, ink, ambientProgress))
        }
        WeatherCondition.SNOW -> {
            drawCloudShape(
                center = Offset(center.x, center.y - glyphRadius * 0.15f),
                width = glyphRadius * 1.4f,
                color = ink,
                outlineColor = surfaceBg
            )
            for (dx in listOf(-0.36f, 0f, 0.36f)) {
                drawCircle(
                    color = ink,
                    radius = glyphRadius * 0.11f,
                    center = Offset(center.x + glyphRadius * dx, center.y + glyphRadius * 0.52f)
                )
            }
        }
        WeatherCondition.CLEAR_NIGHT -> {
            val moonR = glyphRadius * 0.65f
            drawCircle(color = ink, radius = moonR, center = center)
            drawCircle(
                color = surfaceBg,
                radius = moonR * 0.82f,
                center = Offset(center.x + moonR * 0.42f, center.y - moonR * 0.24f)
            )
            drawCircle(
                color = sunColor,
                radius = glyphRadius * 0.11f,
                center = Offset(center.x + glyphRadius * 0.52f, center.y - glyphRadius * 0.42f)
            )
        }
    }
}

private fun DrawScope.drawCloudShape(
    center: Offset,
    width: Float,
    color: Color,
    outlineColor: Color
) {
    val h = width * 0.48f
    val cloudPath = Path().apply {
        addOval(Rect(center.x - width * 0.46f, center.y - h * 0.25f, center.x - width * 0.02f, center.y + h * 0.55f))
        addOval(Rect(center.x - width * 0.26f, center.y - h * 0.62f, center.x + width * 0.28f, center.y + h * 0.45f))
        addOval(Rect(center.x + width * 0.04f, center.y - h * 0.22f, center.x + width * 0.48f, center.y + h * 0.55f))
        addRect(Rect(center.x - width * 0.28f, center.y + h * 0.12f, center.x + width * 0.28f, center.y + h * 0.55f))
    }
    drawPath(path = cloudPath, color = outlineColor, style = Stroke(width = 3.2f))
    drawPath(path = cloudPath, color = color)
}

private fun DrawScope.drawCurvedText(
    text: String,
    arcCenter: Offset,
    arcRadius: Float,
    startAngleDeg: Float,
    sweepAngleDeg: Float,
    textSizePx: Float,
    color: Color,
    typeface: Typeface
) {
    val path = AndroidPath().apply {
        val oval = RectF(
            arcCenter.x - arcRadius,
            arcCenter.y - arcRadius,
            arcCenter.x + arcRadius,
            arcCenter.y + arcRadius
        )
        addArc(oval, startAngleDeg, sweepAngleDeg)
    }

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = textSizePx
        textAlign = Paint.Align.CENTER
        this.color = color.toArgb()
        letterSpacing = 0.08f
    }

    drawContext.canvas.nativeCanvas.drawTextOnPath(text, path, 0f, textSizePx * 0.34f, paint)
}

private fun DrawScope.drawAnalogHands(
    center: Offset,
    radius: Float,
    snapshot: ClockSnapshot,
    state: WatchFaceUiState,
    palette: ResolvedWatchPalette,
    ambientProgress: Float
) {
    val isDigitalFocus = state.dialStyle == DialStyle.DIGITAL
    val handAlpha = if (isDigitalFocus) 0.42f else 1f
    val shadowOffset = Offset(3.5f, 4.5f)
    val ambientOutline = Color(0xFFE2E8F0).copy(alpha = 0.85f)

    val hourLength = radius * 0.54f
    val hourTail = radius * 0.12f
    val hourHalfWidth = radius * 0.044f

    rotate(degrees = snapshot.hourAngleDeg, pivot = center) {
        val leftFacet = Path().apply {
            moveTo(center.x, center.y - hourLength)
            lineTo(center.x - hourHalfWidth, center.y)
            lineTo(center.x, center.y + hourTail)
            close()
        }
        val rightFacet = Path().apply {
            moveTo(center.x, center.y - hourLength)
            lineTo(center.x + hourHalfWidth, center.y)
            lineTo(center.x, center.y + hourTail)
            close()
        }
        val fullHand = Path().apply {
            moveTo(center.x, center.y - hourLength)
            lineTo(center.x - hourHalfWidth, center.y)
            lineTo(center.x, center.y + hourTail)
            lineTo(center.x + hourHalfWidth, center.y)
            close()
        }

        if (ambientProgress < 0.75f) {
            drawPath(
                path = fullHand,
                color = Color.Black.copy(alpha = 0.35f * (1f - ambientProgress) * handAlpha)
            )
            drawPath(
                path = leftFacet,
                color = palette.handLight.copy(alpha = (1f - ambientProgress) * handAlpha)
            )
            drawPath(
                path = rightFacet,
                color = palette.handShadow.copy(alpha = (1f - ambientProgress) * handAlpha)
            )
        }
        drawPath(
            path = fullHand,
            color = lerp(Color(0xFF22262E), ambientOutline, ambientProgress).copy(alpha = handAlpha),
            style = Stroke(width = lerpFloat(1.3f, 2.2f, ambientProgress))
        )
    }

    val minLength = radius * 0.79f
    val minTail = radius * 0.14f
    val minHalfWidth = radius * 0.036f

    rotate(degrees = snapshot.minuteAngleDeg, pivot = center) {
        val leftFacet = Path().apply {
            moveTo(center.x, center.y - minLength)
            lineTo(center.x - minHalfWidth, center.y)
            lineTo(center.x, center.y + minTail)
            close()
        }
        val rightFacet = Path().apply {
            moveTo(center.x, center.y - minLength)
            lineTo(center.x + minHalfWidth, center.y)
            lineTo(center.x, center.y + minTail)
            close()
        }
        val fullHand = Path().apply {
            moveTo(center.x, center.y - minLength)
            lineTo(center.x - minHalfWidth, center.y)
            lineTo(center.x, center.y + minTail)
            lineTo(center.x + minHalfWidth, center.y)
            close()
        }

        if (ambientProgress < 0.75f) {
            drawPath(
                path = leftFacet,
                color = palette.handLight.copy(alpha = (1f - ambientProgress) * handAlpha)
            )
            drawPath(
                path = rightFacet,
                color = palette.handShadow.copy(alpha = (1f - ambientProgress) * handAlpha)
            )
        }
        drawPath(
            path = fullHand,
            color = lerp(Color(0xFF22262E), ambientOutline, ambientProgress).copy(alpha = handAlpha),
            style = Stroke(width = lerpFloat(1.2f, 2.1f, ambientProgress))
        )
    }

    if (state.showSeconds && ambientProgress < 0.96f) {
        val secAlpha = (1f - ambientProgress) * (if (isDigitalFocus) 0.5f else 1f)
        rotate(degrees = snapshot.secondAngleDeg, pivot = center) {
            drawLine(
                color = Color.Black.copy(alpha = 0.25f * secAlpha),
                start = Offset(center.x + shadowOffset.x * 0.4f, center.y + radius * 0.22f),
                end = Offset(center.x + shadowOffset.x * 0.4f, center.y - radius * 0.86f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = palette.handLight.copy(alpha = secAlpha),
                start = Offset(center.x, center.y + radius * 0.22f),
                end = Offset(center.x, center.y - radius * 0.86f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = palette.accent.copy(alpha = 0.92f * secAlpha),
                start = Offset(center.x, center.y - radius * 0.68f),
                end = Offset(center.x, center.y - radius * 0.86f),
                strokeWidth = 2.8f,
                cap = StrokeCap.Round
            )
        }
    }

    // Polished Center Pinion Cap (tap target for theme cycling!)
    drawCircle(
        color = lerp(palette.handLight, Color(0xFFD5DCE6), ambientProgress),
        radius = radius * 0.056f,
        center = center
    )
    drawCircle(
        color = lerp(palette.accent, Color.Black, ambientProgress),
        radius = radius * 0.026f,
        center = center
    )
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}
