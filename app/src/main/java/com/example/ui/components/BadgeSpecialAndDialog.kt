package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.VexBadge
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.HolidayCrimson
import com.example.ui.theme.HolidayGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Limited-edition animated gift badge for New Year 2026 -> 2027.
 * Champagne gold, diamond white, aurora cyan, and festive ruby shimmer with orbiting sparks.
 */
@Composable
fun FinDeAno2026AnimatedBadge(
    compact: Boolean = false,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "ny2026_phase")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "ny2026_phase_val",
        )
        anim
    } else 0.4f

    val pulse = if (animate) {
        val transition = rememberInfiniteTransition(label = "ny2026_pulse")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "ny2026_pulse_val",
        )
        anim
    } else 0.65f

    val sweep = phase * 1.9f - 0.45f

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFE57F),
            Color.White,
            Color(0xFF00F0FF),
            Color(0xFFFF4081),
            Color(0xFFFFD700),
            Color(0xFFFFE57F),
        ),
        start = Offset(sweep * 260f - 100f, 0f),
        end = Offset(sweep * 260f + 120f, 52f),
    )

    val fillBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1F1607),
            Color(0xFF4F340B),
            Color(0xFF3E1025),
            Color(0xFF0A2E3A),
            Color(0xFF47300C),
            Color(0xFF1F1607),
        ),
        start = Offset(sweep * 210f - 105f, 0f),
        end = Offset(sweep * 210f + 105f, 54f),
    )

    Box(
        modifier = modifier
            .drawBehind {
                if (animate) {
                    val outerAlpha = 0.24f + pulse * 0.28f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFFE57F).copy(alpha = outerAlpha),
                                Color(0xFFFF4081).copy(alpha = outerAlpha * 0.85f),
                                Color(0xFF00F0FF).copy(alpha = outerAlpha),
                                Color(0xFFFFE57F).copy(alpha = outerAlpha),
                            )
                        ),
                        topLeft = Offset(-4.5.dp.toPx(), -3.5.dp.toPx()),
                        size = Size(size.width + 9.dp.toPx(), size.height + 7.dp.toPx()),
                        cornerRadius = CornerRadius(size.height, size.height),
                    )
                    drawRoundRect(
                        color = Color(0xFFFFE57F).copy(alpha = 0.28f + pulse * 0.24f),
                        topLeft = Offset(-1.8.dp.toPx(), -1.5.dp.toPx()),
                        size = Size(size.width + 3.6.dp.toPx(), size.height + 3.dp.toPx()),
                        cornerRadius = CornerRadius(size.height, size.height),
                    )
                }
            }
            .clip(RoundedCornerShape(999.dp))
            .background(fillBrush)
            .border(width = 1.5.dp, brush = borderBrush, shape = RoundedCornerShape(999.dp))
            .drawWithContent {
                drawContent()
                if (animate) {
                    val streakX = size.width * sweep
                    val streakW = size.height * 0.78f
                    val p1 = Path().apply {
                        moveTo(streakX - streakW, size.height)
                        lineTo(streakX, 0f)
                        lineTo(streakX + streakW * 0.55f, 0f)
                        lineTo(streakX - streakW * 0.45f, size.height)
                        close()
                    }
                    drawPath(p1, color = Color.White.copy(alpha = 0.36f))

                    val streak2 = size.width * ((sweep + 0.52f) % 1.9f - 0.3f)
                    val p2 = Path().apply {
                        moveTo(streak2 - streakW * 0.5f, size.height)
                        lineTo(streak2, 0f)
                        lineTo(streak2 + streakW * 0.26f, 0f)
                        lineTo(streak2 - streakW * 0.24f, size.height)
                        close()
                    }
                    drawPath(p2, color = Color(0xFFFFE57F).copy(alpha = 0.32f))

                    val angle = phase * 2f * PI.toFloat()
                    for (i in 0 until 4) {
                        val a = angle + i * (PI.toFloat() / 2f)
                        val sx = size.width * (0.5f + 0.46f * cos(a))
                        val sy = size.height * (0.5f + 0.39f * sin(a))
                        val sparkColor = when (i) {
                            0 -> Color.White
                            1 -> Color(0xFFFFE57F)
                            2 -> Color(0xFF00F0FF)
                            else -> Color(0xFFFF75A0)
                        }
                        val sr = (1.0f + pulse * 1.15f).dp.toPx()
                        drawCircle(
                            color = sparkColor.copy(alpha = 0.6f + pulse * 0.4f),
                            radius = sr,
                            center = Offset(sx, sy),
                        )
                    }
                }
            }
            .padding(
                horizontal = if (compact) 9.dp else 13.dp,
                vertical = if (compact) 3.6.dp else 6.2.dp,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 5.5.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Celebration,
                contentDescription = "Fin de Año 2026",
                tint = Color(0xFFFFE57F),
                modifier = Modifier
                    .size(if (compact) 13.dp else 15.5.dp)
                    .graphicsLayer {
                        val s = 0.94f + pulse * 0.22f
                        scaleX = s
                        scaleY = s
                        rotationZ = if (animate) sin(phase * 2f * PI.toFloat()) * 10f else 0f
                    },
            )
            Text(
                text = "Fin de Año 2026",
                color = Color(0xFFFFFBE6),
                style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium)
                    .copy(fontWeight = FontWeight.Black, letterSpacing = 0.2.sp),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Sleek dark tap-to-inspect dialog shown when any user taps a badge.
 * Displays a glowing badge preview, rarity pill, bold title, and exclusivity description.
 */
@Composable
fun BadgeInfoDialog(
    badge: VexBadge,
    animate: Boolean = true,
    onDismiss: () -> Unit,
) {
    val style = badgeStyle(badge)
    val accentA = if (badge == VexBadge.FIN_DE_ANO_2026) HolidayGold else style.color
    val accentB = if (badge == VexBadge.FIN_DE_ANO_2026) NeonCyan else style.secondaryColor

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = VexSurface,
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    if (badge == VexBadge.FIN_DE_ANO_2026) {
                        listOf(HolidayGold, Color.White, NeonCyan, HolidayCrimson, HolidayGold)
                    } else {
                        listOf(accentA, accentB, accentA)
                    }
                ),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("badge_info_dialog"),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    accentA.copy(alpha = 0.16f),
                                    VexSurface,
                                    VexObsidian,
                                )
                            )
                        )
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentA.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, accentA.copy(alpha = 0.65f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = accentA,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = badge.rarityLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                ),
                                color = accentA,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    BadgeChip(
                        badge = badge,
                        compact = false,
                        animate = animate,
                        enableInfoDialog = false,
                    )

                    Text(
                        text = badge.label,
                        style = TextStyle(
                            brush = Brush.horizontalGradient(
                                listOf(Color.White, accentA, accentB)
                            ),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.3).sp,
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )

                    Text(
                        text = badge.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VexTextSecondary,
                        textAlign = TextAlign.Center,
                    )

                    if (badge.isLimitedEdition) {
                        Text(
                            text = if (badge == VexBadge.FIN_DE_ANO_2026) {
                                "Se conserva para siempre en tu perfil."
                            } else {
                                "Etiqueta especial protegida en VexLink."
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (badge == VexBadge.FIN_DE_ANO_2026) FounderGoldBright else VexTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentA,
                            contentColor = VexObsidian,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("badge_info_dismiss_button"),
                    ) {
                        Text(
                            text = "Cerrar",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}
