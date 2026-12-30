package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VexBadge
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
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Non-interactive continuous addressable RGB LED light strip hugging all four screen edges.
 * Features an outer ambient neon diffusion halo, saturated RGB strip, bright inner filament core,
 * and subtle sweeping micro-LED sheen. Disabled by default until enabled in Ajustes.
 */
@Composable
fun HolidayEdgeLightsBorderOverlay(
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val phase: Float
    if (animate) {
        val transition = rememberInfiniteTransition(label = "led_strip_fx")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "led_strip_phase",
        )
        phase = p
    } else {
        phase = 0.15f
    }

    val rgbPalette = remember {
        listOf(
            Color(0xFF00F0FF), // electric cyan
            Color(0xFFFF2E63), // vivid magenta-red
            Color(0xFFFFD700), // champagne gold
            Color(0xFF10B981), // emerald neon
            Color(0xFF8B5CF6), // ultraviolet
            Color(0xFF00F0FF), // loop seam
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val inset = 2.5.dp.toPx()
        val rectTopLeft = Offset(inset, inset)
        val rectSize = Size(w - inset * 2f, h - inset * 2f)
        val corner = CornerRadius(24.dp.toPx(), 24.dp.toPx())

        val shift = phase * 2f * PI.toFloat()
        val start = Offset(
            x = w * 0.5f + cos(shift) * w * 0.7f,
            y = h * 0.5f + sin(shift) * h * 0.7f,
        )
        val end = Offset(
            x = w * 0.5f - cos(shift) * w * 0.7f,
            y = h * 0.5f - sin(shift) * h * 0.7f,
        )

        val stripBrush = Brush.linearGradient(
            colors = rgbPalette,
            start = start,
            end = end,
        )

        // 1. Wide soft ambient diffusion glow
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = rgbPalette.map { it.copy(alpha = 0.16f) },
                start = start,
                end = end,
            ),
            topLeft = rectTopLeft,
            size = rectSize,
            cornerRadius = corner,
            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
        )

        // 2. Mid saturated neon LED tube
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = rgbPalette.map { it.copy(alpha = 0.42f) },
                start = start,
                end = end,
            ),
            topLeft = rectTopLeft,
            size = rectSize,
            cornerRadius = corner,
            style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round),
        )

        // 3. Sharp vivid LED strip core
        drawRoundRect(
            brush = stripBrush,
            topLeft = rectTopLeft,
            size = rectSize,
            cornerRadius = corner,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
        )

        // 4. Thin incandescent white center highlight (gives authentic LED strip feel)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.52f),
            topLeft = rectTopLeft,
            size = rectSize,
            cornerRadius = corner,
            style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

/**
 * Upgraded Holiday Hero Card with bold gradient typography, subtle sparkle accents,
 * auto-transition at Jan 1 00:00 AM, and an interactive Exclusive New Year 2026 Gift Badge claim dynamic.
 */
@Composable
fun HolidaySeasonMessageCard(
    animate: Boolean,
    hasClaimedNewYearBadge: Boolean = false,
    onClaimNewYearBadge: () -> Unit = {},
    onPreviewFarewell: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val cal = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val isChristmasNewYearWindow = month == Calendar.DECEMBER && day <= 31

    val borderBrush = Brush.linearGradient(
        if (isChristmasNewYearWindow) {
            listOf(HolidayGold, HolidayCrimson, NeonCyan, HolidayPine, HolidayGold)
        } else {
            listOf(HolidayGold, NeonEmerald, NeonCyan, HolidayGold)
        }
    )

    val bgBrush = Brush.linearGradient(
        if (isChristmasNewYearWindow) {
            listOf(
                Color(0xFF280D1B),
                HolidayNight,
                Color(0xFF0A2426),
            )
        } else {
            listOf(
                Color(0xFF1F1909),
                HolidayNight,
                Color(0xFF0A2622),
            )
        }
    )

    val titleGradient = Brush.horizontalGradient(
        if (isChristmasNewYearWindow) {
            listOf(Color(0xFFFFF8D6), HolidayGold, Color(0xFFFF9A9E), Color(0xFF9BF6FF))
        } else {
            listOf(Color(0xFFFFF8D6), HolidayGold, NeonEmerald)
        }
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = HolidayNight,
        border = BorderStroke(width = 1.4.dp, brush = borderBrush),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .testTag(if (isChristmasNewYearWindow) "home_holiday_greeting_card" else "home_new_year_blessing_card"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(bgBrush)
            )
            HolidaySnowAndLightsOverlay(
                animate = animate,
                showLights = expanded && isChristmasNewYearWindow,
                modifier = Modifier.matchParentSize(),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Sleek always-compact toggle header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                        .testTag("home_holiday_greeting_toggle"),
                ) {
                    Icon(
                        imageVector = if (isChristmasNewYearWindow) Icons.Rounded.Celebration else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = HolidayGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (isChristmasNewYearWindow) {
                            "¡Feliz Navidad y Año Nuevo!"
                        } else {
                            "¡Bienvenido $year!"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = HolidaySnow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (!hasClaimedNewYearBadge) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = HolidayGold.copy(alpha = 0.22f),
                            border = BorderStroke(0.7.dp, HolidayGold.copy(alpha = 0.8f)),
                        ) {
                            Text(
                                text = "Regalo",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                ),
                                color = HolidayGold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.testTag("home_holiday_greeting_chevron"),
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Minimizar saludo" else "Abrir saludo y regalo",
                            tint = HolidaySnow.copy(alpha = 0.85f),
                        )
                    }
                }

                AnimatedVisibility(visible = expanded) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = HolidayGold.copy(alpha = 0.2f),
                                border = BorderStroke(0.8.dp, HolidayGold.copy(alpha = 0.78f)),
                            ) {
                                Text(
                                    text = if (isChristmasNewYearWindow) "FIN DE AÑO $year" else "BIENVENIDO $year",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.8.sp,
                                    ),
                                    color = HolidayGold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (isChristmasNewYearWindow) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = NeonCyan.copy(alpha = 0.14f),
                                    border = BorderStroke(0.7.dp, NeonCyan.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(onClick = onPreviewFarewell)
                                        .testTag("preview_new_year_farewell_button"),
                                ) {
                                    Text(
                                        text = "Ver sorpresa",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeonCyan,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isChristmasNewYearWindow) {
                                    "¡Feliz Navidad y Año Nuevo!"
                                } else {
                                    "¡Que este $year sea de bendiciones!"
                                },
                                style = TextStyle(
                                    brush = titleGradient,
                                    fontSize = 22.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.5).sp,
                                ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isChristmasNewYearWindow) {
                            "Gracias por ser parte de VexLink. ¡Reclama tu etiqueta exclusiva de regalo antes de que termine la temporada!"
                        } else {
                            "Te deseamos salud, paz, metas cumplidas y grandes proyectos. ¡Sigue creando sin límites!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isChristmasNewYearWindow) HolidaySnow.copy(alpha = 0.9f) else VexTextSecondary,
                    )
                }

                HorizontalDivider(
                    thickness = 0.7.dp,
                    color = HolidayGold.copy(alpha = 0.28f),
                )

                // Exclusive Gift Badge Claim Dynamic
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.34f),
                    border = BorderStroke(
                        width = 0.9.dp,
                        color = if (hasClaimedNewYearBadge) NeonEmerald.copy(alpha = 0.5f) else HolidayGold.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            BadgeChip(
                                badge = VexBadge.FIN_DE_ANO_2026,
                                compact = true,
                                animate = animate,
                            )
                            Text(
                                text = if (hasClaimedNewYearBadge) {
                                    "Tócala para ver su historia"
                                } else {
                                    "Regalo único · +100 XP y +100 VX"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = HolidaySnow.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (hasClaimedNewYearBadge) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NeonEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(0.8.dp, NeonEmerald.copy(alpha = 0.65f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Etiqueta reclamada",
                                        tint = NeonEmerald,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "En tu perfil",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeonEmerald,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        } else {
                            Box(contentAlignment = Alignment.TopCenter) {
                                Button(
                                    onClick = onClaimNewYearBadge,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = HolidayGold,
                                        contentColor = VexObsidian,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("claim_new_year_badge_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.size(5.dp))
                                    Text(
                                        text = "Reclamar",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                if (isChristmasNewYearWindow && animate) {
                                    FestiveButtonSnowCap(
                                        visible = true,
                                        modifier = Modifier
                                            .width(98.dp)
                                            .height(11.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}
}
