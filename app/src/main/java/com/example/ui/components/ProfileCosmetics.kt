package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.VexAvatarEffect
import com.example.data.VexAvatarFrame
import com.example.data.VexBanner
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.FounderOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurfaceHigh
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compact VexCoins (VX) balance pill badge.
 */
@Composable
fun VexCoinsPill(
    coins: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = FounderGoldBright.copy(alpha = 0.14f),
        border = androidx.compose.foundation.BorderStroke(0.8.dp, FounderGoldBright.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Diamond,
                contentDescription = "VexCoins",
                tint = FounderGoldBright,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "$coins VX",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = FounderGoldBright,
            )
        }
    }
}

/**
 * Matte & animated Discord-style profile banner rendered purely with Compose Canvas & gradients.
 */
@Composable
fun ProfileBannerCanvas(
    banner: VexBanner,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val phase = if (animate && banner != VexBanner.OBSIDIAN) {
        val transition = rememberInfiniteTransition(label = "banner_${banner.key}")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "banner_phase",
        )
        value
    } else {
        0.35f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val wave = sin(phase * 2f * PI.toFloat())
        val waveCos = cos(phase * 2f * PI.toFloat())

        when (banner) {
            VexBanner.OBSIDIAN -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF151923), Color(0xFF0E1118)),
                        start = Offset.Zero,
                        end = Offset(w, h),
                    )
                )
            }
            VexBanner.AURORA -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0B1C30), Color(0xFF142A4A), Color(0xFF1E1A3D)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(w * (0.28f + wave * 0.14f), h * 0.25f),
                        radius = w * 0.55f,
                    ),
                    radius = w * 0.55f,
                    center = Offset(w * (0.28f + wave * 0.14f), h * 0.25f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonViolet.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(w * (0.78f - waveCos * 0.1f), h * 0.7f),
                        radius = w * 0.48f,
                    ),
                    radius = w * 0.48f,
                    center = Offset(w * (0.78f - waveCos * 0.1f), h * 0.7f),
                )
            }
            VexBanner.NEBULA -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF1B102E), Color(0xFF281642), Color(0xFF131326)),
                        start = Offset.Zero,
                        end = Offset(w, h),
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFB388FF).copy(alpha = 0.36f), Color.Transparent),
                        center = Offset(w * (0.5f + wave * 0.2f), h * (0.4f + waveCos * 0.15f)),
                        radius = w * 0.52f,
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * (0.5f + wave * 0.2f), h * (0.4f + waveCos * 0.15f)),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE076B8).copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(w * (0.22f - wave * 0.08f), h * 0.72f),
                        radius = w * 0.4f,
                    ),
                    radius = w * 0.4f,
                    center = Offset(w * (0.22f - wave * 0.08f), h * 0.72f),
                )
            }
            VexBanner.EMERALD_PULSE -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0A1D1B), Color(0xFF0F2625), Color(0xFF0B1218)),
                        start = Offset.Zero,
                        end = Offset(w, h),
                    )
                )
                // Subtle cyber grid lines
                val gridStep = 28.dp.toPx()
                var x = 0f
                while (x < w) {
                    drawLine(
                        color = NeonEmerald.copy(alpha = 0.08f),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1f,
                    )
                    x += gridStep
                }
                var y = 0f
                while (y < h) {
                    drawLine(
                        color = NeonEmerald.copy(alpha = 0.06f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f,
                    )
                    y += gridStep
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonEmerald.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(w * (0.35f + wave * 0.25f), h * 0.5f),
                        radius = w * 0.5f,
                    ),
                    radius = w * 0.5f,
                    center = Offset(w * (0.35f + wave * 0.25f), h * 0.5f),
                )
            }
            VexBanner.GOLD_THRONE -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF221A10), Color(0xFF271B36), Color(0xFF141219)),
                        start = Offset.Zero,
                        end = Offset(w, h),
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FounderGoldBright.copy(alpha = 0.36f), Color.Transparent),
                        center = Offset(w * (0.25f + wave * 0.16f), h * 0.3f),
                        radius = w * 0.5f,
                    ),
                    radius = w * 0.5f,
                    center = Offset(w * (0.25f + wave * 0.16f), h * 0.3f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FounderOrange.copy(alpha = 0.3f), Color.Transparent),
                        center = Offset(w * (0.76f - wave * 0.12f), h * 0.65f),
                        radius = w * 0.45f,
                    ),
                    radius = w * 0.45f,
                    center = Offset(w * (0.76f - wave * 0.12f), h * 0.65f),
                )
            }
            VexBanner.SUPERNOVA -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0E1428), Color(0xFF231338), Color(0xFF12212E)),
                        start = Offset.Zero,
                        end = Offset(w, h),
                    )
                )
                val colors = listOf(NeonCyan, NeonViolet, FounderGoldBright)
                colors.forEachIndexed { idx, tint ->
                    val cx = w * (0.22f + idx * 0.28f + sin((phase + idx * 0.33f) * 2f * PI.toFloat()) * 0.12f)
                    val cy = h * (0.42f + cos((phase + idx * 0.33f) * 2f * PI.toFloat()) * 0.22f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(tint.copy(alpha = 0.3f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = w * 0.42f,
                        ),
                        radius = w * 0.42f,
                        center = Offset(cx, cy),
                    )
                }
            }
        }
        // Subtle bottom fade into card background
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xAA0A0C10)),
                startY = h * 0.55f,
                endY = h,
            )
        )
    }
}

/**
 * Discord-style decorated avatar container with animated frames, plasma pulses,
 * orbiting sparkles, cyber glitch segments, or golden founder halo.
 */
@Composable
fun DecoratedAvatar(
    name: String,
    photoBase64: String = "",
    photoUrl: String = "",
    effect: VexAvatarEffect = VexAvatarEffect.NONE,
    frame: VexAvatarFrame = VexAvatarFrame.NONE,
    size: Dp = 84.dp,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val angle = if (animate && effect != VexAvatarEffect.NONE) {
        val transition = rememberInfiniteTransition(label = "avatar_effect_${effect.key}")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "avatar_rot",
        )
        rot
    } else {
        42f
    }

    val outerSize = size + when {
        frame != VexAvatarFrame.NONE -> 28.dp
        effect != VexAvatarEffect.NONE -> 14.dp
        else -> 0.dp
    }
    val pulse = 0.5f + 0.5f * sin(angle * (PI.toFloat() / 180f) * 2f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(outerSize),
    ) {
        if (effect != VexAvatarEffect.NONE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = (this.size.minDimension / 2f) - 2.dp.toPx()
                val strokeW = 2.6.dp.toPx()
                val center = Offset(this.size.width / 2f, this.size.height / 2f)

                when (effect) {
                    VexAvatarEffect.NEON_RING -> {
                        rotate(degrees = angle) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(NeonCyan, NeonViolet, NeonEmerald, NeonCyan)
                                ),
                                radius = radius,
                                style = Stroke(width = strokeW),
                            )
                        }
                    }
                    VexAvatarEffect.STAR_ORBIT -> {
                        drawCircle(
                            color = NeonCyan.copy(alpha = 0.25f),
                            radius = radius - 1.dp.toPx(),
                            style = Stroke(width = 1.4.dp.toPx()),
                        )
                        for (i in 0 until 3) {
                            val rad = (angle + i * 120f) * (PI.toFloat() / 180f)
                            val dotCenter = Offset(
                                x = center.x + cos(rad) * radius,
                                y = center.y + sin(rad) * radius,
                            )
                            val dotColor = when (i) {
                                0 -> NeonCyan
                                1 -> FounderGoldBright
                                else -> NeonViolet
                            }
                            drawCircle(color = dotColor.copy(alpha = 0.35f), radius = 6.dp.toPx(), center = dotCenter)
                            drawCircle(color = dotColor, radius = 3.dp.toPx(), center = dotCenter)
                        }
                    }
                    VexAvatarEffect.PLASMA_AURA -> {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    NeonViolet.copy(alpha = 0.16f + pulse * 0.2f),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = radius + 4.dp.toPx(),
                            ),
                            radius = radius + 4.dp.toPx(),
                        )
                        rotate(degrees = -angle) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(NeonViolet, Color(0xFFE076B8), NeonCyan, NeonViolet)
                                ),
                                radius = radius - 1.dp.toPx(),
                                style = Stroke(width = strokeW + (pulse * 0.8f)),
                            )
                        }
                    }
                    VexAvatarEffect.CYBER_GLITCH -> {
                        rotate(degrees = angle) {
                            for (i in 0 until 4) {
                                drawArc(
                                    color = if (i % 2 == 0) NeonEmerald else NeonCyan,
                                    startAngle = i * 90f + 10f,
                                    sweepAngle = 56f,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                                )
                            }
                        }
                    }
                    VexAvatarEffect.FOUNDER_CROWN -> {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    FounderGoldBright.copy(alpha = 0.18f + pulse * 0.18f),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = radius + 4.dp.toPx(),
                            ),
                            radius = radius + 4.dp.toPx(),
                        )
                        rotate(degrees = angle * 0.7f) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(FounderGoldBright, FounderOrange, Color(0xFFFFE59E), FounderGoldBright)
                                ),
                                radius = radius - 1.dp.toPx(),
                                style = Stroke(width = strokeW + 0.6.dp.toPx()),
                            )
                        }
                        for (i in 0 until 2) {
                            val rad = (angle + i * 180f) * (PI.toFloat() / 180f)
                            val sparkCenter = Offset(
                                x = center.x + cos(rad) * radius,
                                y = center.y + sin(rad) * radius,
                            )
                            drawCircle(color = FounderGoldBright, radius = 3.2.dp.toPx(), center = sparkCenter)
                        }
                    }
                    VexAvatarEffect.NONE -> Unit
                }
            }
        }

        AvatarImage(
            name = name,
            photoBase64 = photoBase64,
            photoUrl = photoUrl,
            size = size,
            ringWidth = if (effect == VexAvatarEffect.NONE && frame == VexAvatarFrame.NONE) 1.5.dp else 0.dp,
            accentColors = if (effect == VexAvatarEffect.NONE && frame == VexAvatarFrame.NONE) listOf(VexOutline, VexOutline) else listOf(Color.Transparent, Color.Transparent),
            modifier = Modifier
                .clip(CircleShape)
                .background(VexSurfaceHigh)
                .border(2.dp, Color(0xFF13161F), CircleShape),
        )

        AvatarFrameOverlay(frame = frame, avatarSize = size)
    }
}
