package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VexNameplate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Discord Nitro-style animated nameplate wrapper framing a creator's username
 * in Feed cards, Comments, Profile hero, and Cosmetics preview.
 * Inspired directly by attached reference images:
 * - Cyber Tech (red/black & neon cyan angular mecha crest)
 * - Galaxia Cósmica (planet + rings + violet/cyan nebula drawable + twinkling stars)
 * - Aura Fuego Azul (electric blue flame banner + rising sparks animation)
 */
@Composable
fun NameplateFrame(
    nameplate: VexNameplate,
    animate: Boolean = true,
    compact: Boolean = false,
    horizontalPadding: Dp = if (compact) 10.dp else 14.dp,
    verticalPadding: Dp = if (compact) 4.dp else 6.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    if (nameplate == VexNameplate.NONE) {
        Box(modifier = modifier, content = content)
        return
    }

    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "nameplate_${nameplate.key}")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "nameplate_phase",
        )
        value
    } else {
        0.35f
    }

    val shape = when (nameplate) {
        VexNameplate.CYBER_TECH_RED, VexNameplate.CYBER_TECH_CYAN -> RoundedCornerShape(
            topStart = 4.dp,
            topEnd = 10.dp,
            bottomEnd = 4.dp,
            bottomStart = 10.dp,
        )
        VexNameplate.GALAXY -> RoundedCornerShape(12.dp)
        VexNameplate.BLUE_FIRE -> RoundedCornerShape(10.dp)
        VexNameplate.FOUNDER_PRISM -> RoundedCornerShape(14.dp)
        VexNameplate.NONE -> RoundedCornerShape(0.dp)
    }

    val borderBrush = when (nameplate) {
        VexNameplate.CYBER_TECH_RED -> Brush.horizontalGradient(
            listOf(Color(0xFFFF1744), Color(0xFF6B0A18), Color(0xFFFF5252))
        )
        VexNameplate.CYBER_TECH_CYAN -> Brush.horizontalGradient(
            listOf(NeonCyan, Color(0xFF0A4B6B), Color(0xFF18FFFF))
        )
        VexNameplate.GALAXY -> Brush.horizontalGradient(
            listOf(Color(0xFF80D8FF), NeonViolet, Color(0xFFE076B8))
        )
        VexNameplate.BLUE_FIRE -> Brush.horizontalGradient(
            listOf(Color(0xFF00E5FF), Color(0xFF2979FF), Color(0xFF00B0FF))
        )
        VexNameplate.FOUNDER_PRISM -> Brush.linearGradient(
            colors = listOf(Color(0xFFFFD700), Color(0xFFFF00E5), Color(0xFF00F0FF), Color(0xFFFF6D00), Color(0xFFFFD700)),
            start = Offset(phase * 280f - 100f, 0f),
            end = Offset(phase * 280f + 160f, 40f),
        )
        VexNameplate.NONE -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .clip(shape)
            .border(width = if (compact) 0.9.dp else 1.2.dp, brush = borderBrush, shape = shape),
    ) {
        // Artwork / Vector Background
        when (nameplate) {
            VexNameplate.CYBER_TECH_RED, VexNameplate.CYBER_TECH_CYAN -> {
                val accent = if (nameplate == VexNameplate.CYBER_TECH_RED) Color(0xFFFF1E2D) else NeonCyan
                val accentDark = if (nameplate == VexNameplate.CYBER_TECH_RED) Color(0xFF170B0D) else Color(0xFF08141A)
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height

                    // Dark obsidian chassis
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0D0F14), accentDark, Color(0xFF0A0C10))
                        )
                    )
                    // Sharp angular left blade crest (signature of attached image 2)
                    val blade = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.24f, 0f)
                        lineTo(w * 0.14f, h * 0.55f)
                        lineTo(w * 0.18f, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = blade, color = accent.copy(alpha = 0.88f))

                    // Inner black chevron slash
                    val innerSlash = Path().apply {
                        moveTo(w * 0.04f, h * 0.16f)
                        lineTo(w * 0.16f, h * 0.16f)
                        lineTo(w * 0.09f, h * 0.65f)
                        lineTo(w * 0.03f, h * 0.65f)
                        close()
                    }
                    drawPath(path = innerSlash, color = Color(0xFF0A0B0E).copy(alpha = 0.72f))

                    // Top sharp tech rail bar
                    val topBar = Path().apply {
                        moveTo(w * 0.52f, 0f)
                        lineTo(w * 0.86f, 0f)
                        lineTo(w * 0.82f, h * 0.16f)
                        lineTo(w * 0.56f, h * 0.16f)
                        close()
                    }
                    drawPath(path = topBar, color = accent.copy(alpha = 0.9f))

                    // Bottom right notch ticks
                    for (i in 0 until 3) {
                        val tx = w - (10.dp.toPx() + i * 5.dp.toPx())
                        drawLine(
                            color = accent.copy(alpha = 0.75f),
                            start = Offset(tx, h * 0.76f),
                            end = Offset(tx - 2.dp.toPx(), h),
                            strokeWidth = 2.dp.toPx(),
                        )
                    }

                    // Animated diagonal sheen sweep
                    val sweepX = w * (phase * 1.6f - 0.3f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(sweepX, 0f),
                        end = Offset(sweepX - h * 0.6f, h),
                        strokeWidth = 10.dp.toPx(),
                    )
                }
            }

            VexNameplate.GALAXY -> {
                Image(
                    painter = painterResource(id = R.drawable.plate_galaxy),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0x6616112B),
                                    Color(0x99120D24),
                                    Color(0x6616112B),
                                )
                            )
                        )
                )
                // Subtle animated twinkling star dust
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 0 until 5) {
                        val sx = w * ((i * 0.21f + 0.12f))
                        val sy = h * (if (i % 2 == 0) 0.28f else 0.72f)
                        val twinkle = 0.25f + 0.65f * (0.5f + 0.5f * sin((phase + i * 0.22f) * 2f * PI.toFloat()))
                        drawCircle(
                            color = Color.White.copy(alpha = twinkle),
                            radius = (1.3f + (i % 2) * 0.8f).dp.toPx(),
                            center = Offset(sx, sy),
                        )
                    }
                }
            }

            VexNameplate.BLUE_FIRE -> {
                Image(
                    painter = painterResource(id = R.drawable.plate_blue_fire),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0x88021226),
                                    Color(0x66041B38),
                                    Color(0x88021226),
                                )
                            )
                        )
                )
                // Rising electric-blue fire spark particles
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 0 until 6) {
                        val t = (phase + i * 0.17f) % 1f
                        val px = w * (0.1f + i * 0.16f) + sin(t * 2f * PI.toFloat()) * 4.dp.toPx()
                        val py = h * (1f - t)
                        val alpha = (1f - t) * 0.9f
                        drawCircle(
                            color = if (i % 2 == 0) Color(0xFF00F0FF).copy(alpha = alpha) else Color(0xFF448AFF).copy(alpha = alpha),
                            radius = (1.6f + (1f - t) * 1.1f).dp.toPx(),
                            center = Offset(px, py),
                        )
                    }
                    // Subtle glowing rim pulse
                    val rimAlpha = 0.25f + 0.25f * sin(phase * 2f * PI.toFloat())
                    drawLine(
                        color = Color(0xFF00F0FF).copy(alpha = rimAlpha),
                        start = Offset(0f, h - 1.dp.toPx()),
                        end = Offset(w, h - 1.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            VexNameplate.FOUNDER_PRISM -> {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1F1206),
                                Color(0xFF42124D),
                                Color(0xFF0A2E3F),
                                Color(0xFF4A2C0A),
                                Color(0xFF1F1206),
                            ),
                            start = Offset(phase * w * 1.4f - w * 0.4f, 0f),
                            end = Offset(phase * w * 1.4f + w * 0.7f, h),
                        )
                    )
                    // Holographic gold & cyan diagonal laser streaks
                    val sweepX = w * (phase * 1.7f - 0.35f)
                    drawLine(
                        color = Color(0xFFFFD700).copy(alpha = 0.42f),
                        start = Offset(sweepX, 0f),
                        end = Offset(sweepX - h * 0.65f, h),
                        strokeWidth = 10.dp.toPx(),
                    )
                    drawLine(
                        color = Color(0xFF00F0FF).copy(alpha = 0.28f),
                        start = Offset(sweepX + 22.dp.toPx(), 0f),
                        end = Offset(sweepX + 22.dp.toPx() - h * 0.65f, h),
                        strokeWidth = 5.dp.toPx(),
                    )
                    // Orbiting prism sparks
                    for (i in 0 until 6) {
                        val t = (phase + i * 0.16f) % 1f
                        val sx = w * (0.08f + i * 0.16f)
                        val sy = h * (0.2f + 0.6f * (0.5f + 0.5f * sin(t * 2f * PI.toFloat())))
                        val c = when (i % 3) {
                            0 -> Color(0xFFFFD700)
                            1 -> Color(0xFFFF00E5)
                            else -> Color(0xFF00F0FF)
                        }
                        drawCircle(color = c.copy(alpha = 0.85f), radius = 1.8.dp.toPx(), center = Offset(sx, sy))
                    }
                }
            }

            VexNameplate.NONE -> Unit
        }

        // Foreground username / badge slot
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.padding(
                start = if (nameplate == VexNameplate.CYBER_TECH_RED || nameplate == VexNameplate.CYBER_TECH_CYAN) {
                    horizontalPadding + 10.dp
                } else {
                    horizontalPadding
                },
                end = horizontalPadding,
                top = verticalPadding,
                bottom = verticalPadding,
            ),
            content = content,
        )
    }
}

/**
 * Full-width animated Discord-style hero banner used when a user equips
 * Galaxy, Blue Fire, or Cyber Tech nameplate styles on their Profile.
 */
@Composable
fun NameplateHeroBackdrop(
    nameplate: VexNameplate,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "hero_plate_${nameplate.key}")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "hero_plate_phase",
        )
        value
    } else {
        0.3f
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (nameplate) {
            VexNameplate.GALAXY -> {
                Image(
                    painter = painterResource(id = R.drawable.plate_galaxy),
                    contentDescription = "Banner Galaxia Cósmica",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 0 until 8) {
                        val sx = w * (0.08f + i * 0.12f)
                        val sy = h * (0.18f + (i % 3) * 0.25f)
                        val tw = 0.2f + 0.7f * (0.5f + 0.5f * cos((phase + i * 0.19f) * 2f * PI.toFloat()))
                        drawCircle(Color.White.copy(alpha = tw), radius = (1.4f + (i % 2)).dp.toPx(), center = Offset(sx, sy))
                    }
                    drawRect(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0A0C10)),
                            startY = h * 0.55f,
                            endY = h,
                        )
                    )
                }
            }
            VexNameplate.BLUE_FIRE -> {
                Image(
                    painter = painterResource(id = R.drawable.plate_blue_fire),
                    contentDescription = "Banner Aura de Fuego Azul",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 0 until 10) {
                        val t = (phase + i * 0.11f) % 1f
                        val px = w * (0.06f + i * 0.095f) + sin(t * 2f * PI.toFloat()) * 6.dp.toPx()
                        val py = h * (1f - t)
                        drawCircle(
                            color = Color(0xFF00F0FF).copy(alpha = (1f - t) * 0.78f),
                            radius = (1.8f + (1f - t) * 1.4f).dp.toPx(),
                            center = Offset(px, py),
                        )
                    }
                    drawRect(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0A0C10)),
                            startY = h * 0.55f,
                            endY = h,
                        )
                    )
                }
            }
            VexNameplate.CYBER_TECH_RED, VexNameplate.CYBER_TECH_CYAN -> {
                val accent = if (nameplate == VexNameplate.CYBER_TECH_RED) Color(0xFFFF1E2D) else NeonCyan
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0C0D12), accent.copy(alpha = 0.22f), Color(0xFF0A0C10))
                        )
                    )
                    // Sharp geometric background blades
                    val leftTri = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.36f, 0f)
                        lineTo(w * 0.16f, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(leftTri, color = accent.copy(alpha = 0.24f))
                    drawLine(
                        color = accent.copy(alpha = 0.65f),
                        start = Offset(w * 0.36f, 0f),
                        end = Offset(w * 0.16f, h),
                        strokeWidth = 2.dp.toPx(),
                    )
                    // Diagonal tech sweep
                    val sx = w * (phase * 1.5f - 0.25f)
                    drawLine(
                        color = accent.copy(alpha = 0.28f),
                        start = Offset(sx, 0f),
                        end = Offset(sx - h * 0.7f, h),
                        strokeWidth = 18.dp.toPx(),
                    )
                    drawRect(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0A0C10)),
                            startY = h * 0.55f,
                            endY = h,
                        )
                    )
                }
            }
            VexNameplate.FOUNDER_PRISM -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF140D05),
                                Color(0xFF42210B),
                                Color(0xFF3E0F4E),
                                Color(0xFF063142),
                                Color(0xFF140D05),
                            ),
                            start = Offset(phase * w * 1.3f - w * 0.3f, 0f),
                            end = Offset(phase * w * 1.3f + w * 0.8f, h),
                        )
                    )
                    // Radiant energy beams
                    val sx = w * (phase * 1.5f - 0.25f)
                    drawLine(
                        color = Color(0xFFFFD700).copy(alpha = 0.32f),
                        start = Offset(sx, 0f),
                        end = Offset(sx - h * 0.8f, h),
                        strokeWidth = 22.dp.toPx(),
                    )
                    drawLine(
                        color = Color(0xFFFF00E5).copy(alpha = 0.20f),
                        start = Offset(sx + 48.dp.toPx(), 0f),
                        end = Offset(sx + 48.dp.toPx() - h * 0.8f, h),
                        strokeWidth = 14.dp.toPx(),
                    )
                    for (i in 0 until 14) {
                        val t = (phase + i * 0.08f) % 1f
                        val px = w * (0.04f + i * 0.07f) + sin(t * 2f * PI.toFloat()) * 6.dp.toPx()
                        val py = h * (1f - t)
                        val sparkColor = when (i % 3) {
                            0 -> Color(0xFFFFD700)
                            1 -> Color(0xFFFF00E5)
                            else -> Color(0xFF00F0FF)
                        }
                        drawCircle(
                            color = sparkColor.copy(alpha = (1f - t) * 0.9f),
                            radius = (1.6f + (1f - t) * 1.6f).dp.toPx(),
                            center = Offset(px, py),
                        )
                    }
                    drawRect(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0A0C10)),
                            startY = h * 0.55f,
                            endY = h,
                        )
                    )
                }
            }
            VexNameplate.NONE -> Unit
        }
    }
}
