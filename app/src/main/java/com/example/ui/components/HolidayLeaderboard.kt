package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HolidayCrimson
import com.example.ui.theme.HolidayGold
import com.example.ui.theme.HolidayNight
import com.example.ui.theme.HolidayPine
import com.example.ui.theme.HolidaySnow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexTextSecondary
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class HolidayCountdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val totalMinutesLeft: Long,
    val isArrived: Boolean,
    val targetTitle: String,
    val currentClockLabel: String,
    val exactMinutesLabel: String,
)

/**
 * Wall-clock-synchronized exact real-time countdown.
 * Snaps every tick to the exact top of the next real second (zero drift).
 */
@Composable
fun rememberHolidayCountdown(): HolidayCountdown {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            val current = System.currentTimeMillis()
            nowMillis = current
            val delayToNextSecond = (1000L - (current % 1000L)).coerceIn(50L, 1000L)
            delay(delayToNextSecond)
        }
    }

    val clockFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val numFormatter = remember { NumberFormat.getIntegerInstance(Locale.getDefault()) }

    return remember(nowMillis) {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH)
        val day = now.get(Calendar.DAY_OF_MONTH)

        val target = Calendar.getInstance()
        val targetTitle: String
        val isNewYearDay = month == Calendar.JANUARY && day == 1

        if (isNewYearDay) {
            target.set(year, Calendar.JANUARY, 1, 0, 0, 0)
            target.set(Calendar.MILLISECOND, 0)
            targetTitle = "¡Feliz $year!"
        } else if (month == Calendar.DECEMBER && day >= 26) {
            target.set(year + 1, Calendar.JANUARY, 1, 0, 0, 0)
            target.set(Calendar.MILLISECOND, 0)
            targetTitle = "Año Nuevo ${year + 1}"
        } else {
            target.set(year, Calendar.DECEMBER, 25, 0, 0, 0)
            target.set(Calendar.MILLISECOND, 0)
            if (target.timeInMillis <= nowMillis) {
                target.set(year + 1, Calendar.DECEMBER, 25, 0, 0, 0)
            }
            targetTitle = "Especial Navidad"
        }

        val diffMillis = (target.timeInMillis - nowMillis).coerceAtLeast(0L)
        val isArrived = isNewYearDay || diffMillis == 0L
        val diffSec = diffMillis / 1000L
        val days = diffSec / 86_400L
        val hours = (diffSec % 86_400L) / 3_600L
        val minutes = (diffSec % 3_600L) / 60L
        val seconds = diffSec % 60L
        val totalMinutesLeft = if (diffMillis == 0L) 0L else ((diffMillis + 59_999L) / 60_000L)

        val exactMinutesLabel = when {
            isArrived -> "¡Llegó el gran momento!"
            totalMinutesLeft <= 1L -> "¡Falta menos de 1 minuto!"
            totalMinutesLeft < 60L -> "¡Faltan ${numFormatter.format(totalMinutesLeft)} minutos exactos!"
            else -> "Faltan ${numFormatter.format(totalMinutesLeft)} min exactos"
        }

        HolidayCountdown(
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            totalMinutesLeft = totalMinutesLeft,
            isArrived = isArrived,
            targetTitle = targetTitle,
            currentClockLabel = clockFormatter.format(Date(nowMillis)),
            exactMinutesLabel = exactMinutesLabel,
        )
    }
}

private data class SnowflakeSpec(
    val xFraction: Float,
    val phaseOffset: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val driftDp: Float,
    val isGoldDust: Boolean = false,
)

private val HOLIDAY_SNOWFLAKES = listOf(
    SnowflakeSpec(0.05f, 0.08f, 2.3f, 1.0f, 6f),
    SnowflakeSpec(0.12f, 0.52f, 1.6f, 0.8f, 4f, isGoldDust = true),
    SnowflakeSpec(0.20f, 0.22f, 2.6f, 1.1f, 8f),
    SnowflakeSpec(0.31f, 0.77f, 1.8f, 0.9f, 5f, isGoldDust = true),
    SnowflakeSpec(0.41f, 0.34f, 2.2f, 1.2f, 7f),
    SnowflakeSpec(0.51f, 0.91f, 1.5f, 0.75f, 4f, isGoldDust = true),
    SnowflakeSpec(0.61f, 0.16f, 2.5f, 1.05f, 6f),
    SnowflakeSpec(0.71f, 0.63f, 1.9f, 0.85f, 5f),
    SnowflakeSpec(0.81f, 0.41f, 2.3f, 1.15f, 7f, isGoldDust = true),
    SnowflakeSpec(0.90f, 0.83f, 1.7f, 0.9f, 3f),
    SnowflakeSpec(0.96f, 0.29f, 2.1f, 1.0f, 4f, isGoldDust = true),
    SnowflakeSpec(0.26f, 0.02f, 1.4f, 0.7f, 3f),
    SnowflakeSpec(0.47f, 0.66f, 1.6f, 0.95f, 5f),
    SnowflakeSpec(0.67f, 0.49f, 1.7f, 0.95f, 4f, isGoldDust = true),
    SnowflakeSpec(0.86f, 0.14f, 1.5f, 0.82f, 4f),
)

private data class StarSparkSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val color: Color,
)

private val HOLIDAY_STARS = listOf(
    StarSparkSpec(0.10f, 0.24f, 4.2f, 0.0f, HolidayGold),
    StarSparkSpec(0.88f, 0.22f, 4.6f, 0.35f, Color.White),
    StarSparkSpec(0.76f, 0.68f, 3.8f, 0.6f, NeonCyan),
    StarSparkSpec(0.18f, 0.78f, 3.4f, 0.82f, HolidayGold),
    StarSparkSpec(0.52f, 0.19f, 3.6f, 0.18f, Color(0xFFFFD5E5)),
)

@Composable
fun HolidaySnowAndLightsOverlay(
    animate: Boolean,
    showLights: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val progress: Float
    val twinkle: Float
    if (animate) {
        val transition = rememberInfiniteTransition(label = "holiday_fx")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "snow_fall",
        )
        val t by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "lights_twinkle",
        )
        progress = p
        twinkle = t
    } else {
        progress = 0.3f
        twinkle = 0.35f
    }

    val bulbColors = remember {
        listOf(HolidayCrimson, HolidayGold, HolidayPine, NeonCyan, HolidaySnow, HolidayGold, HolidayCrimson)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Twinkling 4-point decorative star sparkles
        HOLIDAY_STARS.forEach { star ->
            val pulse = 0.45f + 0.55f * (0.5f + 0.5f * cos(twinkle * 2.0 * PI + star.phaseOffset * 6.28).toFloat())
            val cx = star.xFraction * w
            val cy = star.yFraction * h
            val r = star.radiusDp.dp.toPx() * (0.72f + 0.4f * pulse)
            val inner = r * 0.24f
            val path = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + inner, cy - inner)
                lineTo(cx + r, cy)
                lineTo(cx + inner, cy + inner)
                lineTo(cx, cy + r)
                lineTo(cx - inner, cy + inner)
                lineTo(cx - r, cy)
                lineTo(cx - inner, cy - inner)
                close()
            }
            drawCircle(
                color = star.color.copy(alpha = 0.16f * pulse),
                radius = r * 1.4f,
                center = Offset(cx, cy),
            )
            drawPath(path = path, color = star.color.copy(alpha = 0.45f + 0.45f * pulse))
        }

        // Falling snowflakes & golden stardust confetti
        HOLIDAY_SNOWFLAKES.forEachIndexed { idx, flake ->
            val yFrac = (flake.phaseOffset + progress * flake.speedFactor) % 1f
            val drift = sin(progress * 2.0 * PI + idx).toFloat() * flake.driftDp.dp.toPx()
            val x = (flake.xFraction * w + drift).coerceIn(4f, w - 4f)
            val y = yFrac * h
            val alpha = if (yFrac > 0.85f) (1f - yFrac) / 0.15f else 0.78f
            val color = if (flake.isGoldDust) HolidayGold else HolidaySnow
            drawCircle(
                color = color.copy(alpha = (alpha * 0.22f).coerceIn(0f, 0.26f)),
                radius = (flake.radiusDp * 1.9f).dp.toPx(),
                center = Offset(x, y),
            )
            drawCircle(
                color = color.copy(alpha = alpha.coerceIn(0f, 0.84f)),
                radius = flake.radiusDp.dp.toPx(),
                center = Offset(x, y),
            )
        }

        // Top Christmas string lights garland with dual halo glow + warm white filament
        if (showLights) {
            val bulbCount = 11
            val wireYTop = 4.dp.toPx()
            val sagDepth = 10.dp.toPx()
            val wirePath = Path().apply {
                moveTo(0f, wireYTop)
                var prevX = 0f
                for (i in 1..2) {
                    val segEnd = w * (i / 2f)
                    val ctrlX = (prevX + segEnd) / 2f
                    quadraticTo(ctrlX, wireYTop + sagDepth * 1.4f, segEnd, wireYTop)
                    prevX = segEnd
                }
            }
            drawPath(
                path = wirePath,
                color = Color(0xFF28423A).copy(alpha = 0.88f),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
            )

            for (i in 0 until bulbCount) {
                val frac = (i + 0.5f) / bulbCount.toFloat()
                val segT = if (frac <= 0.5f) frac * 2f else (frac - 0.5f) * 2f
                val bx = frac * w
                val by = wireYTop + 4f * segT * (1f - segT) * sagDepth * 0.72f + 2.dp.toPx()
                val bulbColor = bulbColors[i % bulbColors.size]
                val pulse = 0.5f + 0.5f * cos(twinkle * 2.0 * PI + i * 0.85).toFloat()

                // Wide outer glow
                drawCircle(
                    color = bulbColor.copy(alpha = 0.16f + 0.24f * pulse),
                    radius = 8.5.dp.toPx(),
                    center = Offset(bx, by + 2.dp.toPx()),
                )
                // Bulb glass
                drawCircle(
                    color = bulbColor.copy(alpha = (0.72f + 0.28f * pulse).coerceIn(0f, 1f)),
                    radius = 2.8.dp.toPx(),
                    center = Offset(bx, by + 2.dp.toPx()),
                )
                // Crisp white core
                drawCircle(
                    color = Color.White.copy(alpha = 0.48f + 0.44f * pulse),
                    radius = 1.15.dp.toPx(),
                    center = Offset(bx, by + 2.dp.toPx()),
                )
            }
        }
    }
}

@Composable
fun LivePulseBadge(
    label: String = "EN VIVO",
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val pulse = if (animate) {
        val transition = rememberInfiniteTransition(label = "live_dot_fx")
        val a by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "live_dot_alpha",
        )
        a
    } else 1f

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = NeonEmerald.copy(alpha = 0.16f),
        border = BorderStroke(0.75.dp, NeonEmerald.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.5.dp)
                    .clip(CircleShape)
                    .background(NeonEmerald.copy(alpha = pulse))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp,
                ),
                color = NeonEmerald,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun HolidayCountdownRow(
    countdown: HolidayCountdown,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        CountdownTile(
            value = String.format(Locale.US, "%02d", countdown.days),
            label = "DÍAS",
            accent = HolidayCrimson,
            compact = compact,
            modifier = Modifier.weight(1f),
        )
        CountdownTile(
            value = String.format(Locale.US, "%02d", countdown.hours),
            label = "HRS",
            accent = HolidayGold,
            compact = compact,
            modifier = Modifier.weight(1f),
        )
        CountdownTile(
            value = String.format(Locale.US, "%02d", countdown.minutes),
            label = "MIN",
            accent = HolidayPine,
            compact = compact,
            modifier = Modifier.weight(1f),
        )
        CountdownTile(
            value = String.format(Locale.US, "%02d", countdown.seconds),
            label = "SEG",
            accent = NeonCyan,
            compact = compact,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CountdownTile(
    value: String,
    label: String,
    accent: Color,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
        color = VexObsidian.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.62f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(
                vertical = if (compact) 7.dp else 12.dp,
                horizontal = 4.dp,
            ),
        ) {
            Text(
                text = value,
                style = if (compact) {
                    MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    )
                } else {
                    MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                    )
                },
                color = HolidaySnow,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.sp else 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp,
                ),
                color = accent,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun HolidayLeaderboardTeaserCard(
    appCount: Int,
    minRequired: Int = 3,
    animate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countdown = rememberHolidayCountdown()
    val unlocked = appCount >= minRequired
    val missingCount = (minRequired - appCount).coerceAtLeast(0)
    val progress = (appCount.toFloat() / minRequired.toFloat()).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = HolidayNight,
        border = BorderStroke(
            width = 1.3.dp,
            brush = Brush.linearGradient(
                listOf(HolidayGold, HolidayCrimson, NeonCyan, HolidayPine, HolidayGold)
            ),
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_holiday_leaderboard_card"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                HolidayPine.copy(alpha = 0.22f),
                                HolidayNight,
                                HolidayCrimson.copy(alpha = 0.18f),
                            )
                        )
                    )
            )
            HolidaySnowAndLightsOverlay(
                animate = animate,
                showLights = true,
                modifier = Modifier.matchParentSize(),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 14.dp),
            ) {
                // Header row with exact live clock & pulsing EN VIVO badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HolidayGold.copy(alpha = 0.2f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Tabla Top APKs",
                            tint = HolidayGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (unlocked) "Top APKs en Vivo" else "Top APKs · ${countdown.targetTitle}",
                            style = TextStyle(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.White, HolidayGold, NeonCyan)
                                ),
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "Hora real ${countdown.currentClockLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = HolidaySnow.copy(alpha = 0.8f),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                    LivePulseBadge(
                        label = "EN VIVO",
                        animate = animate,
                    )
                }

                // Exact wall-clock countdown tiles
                HolidayCountdownRow(countdown = countdown, compact = true)

                // Exact remaining minutes callout + action chip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = countdown.exactMinutesLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = HolidayGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = HolidayGold.copy(alpha = 0.2f),
                        border = BorderStroke(0.75.dp, HolidayGold.copy(alpha = 0.72f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "Ver ranking",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = HolidayGold,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = HolidayGold,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }

                // Prize & Publish motivation banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.34f),
                    border = BorderStroke(0.8.dp, HolidayGold.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = HolidayGold,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            text = if (unlocked) {
                                "¡Podio activo! Sube tu APK y participa por premios y el #1"
                            } else {
                                "¡Publica tu APK para premios! Faltan $missingCount para abrir el podio"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = HolidaySnow.copy(alpha = 0.92f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (!unlocked) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = HolidayGold,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "Progreso de desbloqueo en tiempo real",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HolidaySnow.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$appCount / $minRequired APKs",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = HolidayGold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = HolidayGold,
                            trackColor = VexObsidian.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }
                }
            }
        }
    }
}
