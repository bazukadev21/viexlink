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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.StreakLevel
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary

/**
 * 6-stage evolving vector streak flame matching the attached gradient flame reference:
 * Level 1: Warm yellow/orange teardrop
 * Level 2: Orange/fuchsia curved flame
 * Level 3: Intense magenta multi-tongue flame
 * Level 4: Bright magma taller flame
 * Level 5: Electric blue/violet plasma flame
 * Level 6: Neon cyan/turquoise pulsing legendary flame
 */
@Composable
fun StreakFlameIcon(
    level: StreakLevel,
    size: Dp = 24.dp,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val shouldPulse = animate && level.level >= 4
    val transition = rememberInfiniteTransition(label = "streak_flame_${level.level}")
    val pulseScale by transition.animateFloat(
        initialValue = if (level == StreakLevel.LEVEL_6) 0.94f else 0.97f,
        targetValue = if (level == StreakLevel.LEVEL_6) 1.09f else 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (level == StreakLevel.LEVEL_6) 950 else 1500,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flame_pulse_scale",
    )
    val flickerPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flame_flicker",
    )

    val outerColors = when (level) {
        StreakLevel.LEVEL_1 -> listOf(Color(0xFFFFEE58), Color(0xFFFF9800), Color(0xFFFF2F92))
        StreakLevel.LEVEL_2 -> listOf(Color(0xFFFFE57F), Color(0xFFFF6D00), Color(0xFFE91E63))
        StreakLevel.LEVEL_3 -> listOf(Color(0xFFFFEB3B), Color(0xFFFF3D57), Color(0xFFD500F9))
        StreakLevel.LEVEL_4 -> listOf(Color(0xFFFFF176), Color(0xFFFF5252), Color(0xFFE040FB))
        StreakLevel.LEVEL_5 -> listOf(Color(0xFF90CAF9), Color(0xFF651FFF), Color(0xFFE040FB))
        StreakLevel.LEVEL_6 -> listOf(Color(0xFFA7FFEB), Color(0xFF00E5FF), Color(0xFF00BFA5))
    }

    val coreColors = when (level) {
        StreakLevel.LEVEL_1 -> listOf(Color(0xFFFFFFFF), Color(0xFFFFF59D))
        StreakLevel.LEVEL_2 -> listOf(Color(0xFFFFFFFF), Color(0xFFFFCC80))
        StreakLevel.LEVEL_3 -> listOf(Color(0xFFFFFFFF), Color(0xFFFFE082))
        StreakLevel.LEVEL_4 -> listOf(Color(0xFFFFFFFF), Color(0xFFFFAB91))
        StreakLevel.LEVEL_5 -> listOf(Color(0xFFFFFFFF), Color(0xFF80D8FF))
        StreakLevel.LEVEL_6 -> listOf(Color(0xFFFFFFFF), Color(0xFF64FFDA))
    }

    val auraColor = outerColors.last()
    val scaleFactor = if (shouldPulse) pulseScale else 1f
    val tipSway = if (animate) (flickerPhase - 0.5f) * 0.05f else 0f

    Canvas(
        modifier = modifier
            .size(size)
            .scale(scaleFactor),
    ) {
        val w = this.size.width
        val h = this.size.height

        // Ambient glow behind higher-level flames
        if (level.level >= 3) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        auraColor.copy(alpha = if (level == StreakLevel.LEVEL_6) 0.45f else 0.25f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.58f),
                    radius = w * 0.56f,
                ),
                radius = w * 0.56f,
                center = Offset(w * 0.5f, h * 0.58f),
            )
        }

        // Outer flame silhouette evolves across all 6 levels
        val outerPath = when (level) {
            StreakLevel.LEVEL_1 -> Path().apply {
                moveTo(w * 0.50f, h * 0.90f)
                cubicTo(w * 0.18f, h * 0.90f, w * 0.16f, h * 0.52f, w * (0.58f + tipSway), h * 0.10f)
                cubicTo(w * 0.72f, h * 0.36f, w * 0.84f, h * 0.56f, w * 0.80f, h * 0.74f)
                cubicTo(w * 0.76f, h * 0.86f, w * 0.64f, h * 0.90f, w * 0.50f, h * 0.90f)
                close()
            }
            StreakLevel.LEVEL_2 -> Path().apply {
                moveTo(w * 0.50f, h * 0.91f)
                cubicTo(w * 0.15f, h * 0.90f, w * 0.14f, h * 0.48f, w * (0.56f + tipSway), h * 0.10f)
                cubicTo(w * 0.58f, h * 0.26f, w * 0.62f, h * 0.34f, w * 0.72f, h * 0.30f)
                cubicTo(w * 0.88f, h * 0.44f, w * 0.88f, h * 0.74f, w * 0.74f, h * 0.86f)
                cubicTo(w * 0.66f, h * 0.90f, w * 0.58f, h * 0.91f, w * 0.50f, h * 0.91f)
                close()
            }
            else -> Path().apply {
                val topY = if (level.level >= 4) 0.06f else 0.09f
                moveTo(w * 0.50f, h * 0.92f)
                cubicTo(w * 0.14f, h * 0.91f, w * 0.10f, h * 0.58f, w * 0.24f, h * 0.36f)
                cubicTo(w * 0.30f, h * 0.28f, w * 0.36f, h * 0.34f, w * 0.38f, h * 0.40f)
                cubicTo(w * 0.42f, h * 0.24f, w * (0.52f + tipSway), h * topY, w * (0.58f + tipSway), h * topY)
                cubicTo(w * 0.58f, h * 0.24f, w * 0.66f, h * 0.28f, w * 0.74f, h * 0.22f)
                cubicTo(w * 0.84f, h * 0.36f, w * 0.80f, h * 0.46f, w * 0.88f, h * 0.54f)
                cubicTo(w * 0.90f, h * 0.76f, w * 0.74f, h * 0.92f, w * 0.50f, h * 0.92f)
                close()
            }
        }

        // Crisp dark outline like the badge sheet
        drawPath(
            path = outerPath,
            color = Color(0xFF06070B),
            style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            path = outerPath,
            brush = Brush.verticalGradient(
                colors = outerColors.reversed(),
                startY = h * 0.08f,
                endY = h * 0.92f,
            ),
        )

        // Glowing inner core evolves from teardrop to crown flame
        val innerPath = when (level) {
            StreakLevel.LEVEL_1 -> Path().apply {
                moveTo(w * 0.50f, h * 0.80f)
                cubicTo(w * 0.34f, h * 0.79f, w * 0.34f, h * 0.58f, w * 0.52f, h * 0.40f)
                cubicTo(w * 0.64f, h * 0.56f, w * 0.66f, h * 0.78f, w * 0.50f, h * 0.80f)
                close()
            }
            StreakLevel.LEVEL_2 -> Path().apply {
                moveTo(w * 0.50f, h * 0.81f)
                cubicTo(w * 0.32f, h * 0.80f, w * 0.32f, h * 0.56f, w * 0.48f, h * 0.42f)
                cubicTo(w * 0.48f, h * 0.54f, w * 0.56f, h * 0.58f, w * 0.66f, h * 0.56f)
                cubicTo(w * 0.68f, h * 0.72f, w * 0.62f, h * 0.81f, w * 0.50f, h * 0.81f)
                close()
            }
            else -> Path().apply {
                moveTo(w * 0.50f, h * 0.83f)
                cubicTo(w * 0.34f, h * 0.82f, w * 0.28f, h * 0.68f, w * 0.36f, h * 0.56f)
                lineTo(w * 0.44f, h * 0.64f)
                lineTo(w * (0.50f + tipSway * 0.6f), h * 0.44f)
                lineTo(w * 0.57f, h * 0.62f)
                lineTo(w * 0.66f, h * 0.54f)
                cubicTo(w * 0.72f, h * 0.68f, w * 0.66f, h * 0.82f, w * 0.50f, h * 0.83f)
                close()
            }
        }
        drawPath(
            path = innerPath,
            brush = Brush.verticalGradient(
                colors = coreColors,
                startY = h * 0.42f,
                endY = h * 0.84f,
            ),
        )
    }
}

/**
 * Compact clickable streak pill for Header and Profile screen.
 */
@Composable
fun StreakPill(
    streakDays: Int,
    animate: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val level = StreakLevel.forDays(streakDays)
    val accentColor = Color(level.accentHex)
    val iconSize = (18 + (level.level - 1) * 1.3f).dp

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.50f)),
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag("streak_pill"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
        ) {
            StreakFlameIcon(level = level, size = iconSize, animate = animate)
            Text(
                text = if (streakDays > 0) "$streakDays" else "0",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/**
 * Interactive modal displaying current streak level, progress bar, and all 6 unlockable flames.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreakProgressModal(
    streakDays: Int,
    animate: Boolean,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentLevel = StreakLevel.forDays(streakDays)
    val nextLevel = StreakLevel.entries.firstOrNull { it.level == currentLevel.level + 1 }
    val currentAccent = Color(currentLevel.accentHex)

    val progressFraction = if (nextLevel == null) {
        1f
    } else {
        val span = (nextLevel.minDays - currentLevel.minDays).coerceAtLeast(1)
        ((streakDays - currentLevel.minDays).coerceAtLeast(0).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VexObsidian,
        contentColor = VexTextPrimary,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 30.dp),
        ) {
            // Current Streak Hero Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VexSurface,
                border = BorderStroke(1.dp, currentAccent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(18.dp),
                ) {
                    StreakFlameIcon(level = currentLevel, size = 64.dp, animate = animate)
                    Text(
                        text = if (streakDays > 0) "$streakDays ${if (streakDays == 1) "día" else "días"} de racha" else "Inicia tu racha hoy",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = VexTextPrimary,
                    )
                    Text(
                        text = "Nivel ${currentLevel.level} · ${currentLevel.title}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = currentAccent,
                    )
                    if (nextLevel != null) {
                        val remaining = (nextLevel.minDays - streakDays).coerceAtLeast(1)
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            color = currentAccent,
                            trackColor = VexSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                        Text(
                            text = "Faltan $remaining ${if (remaining == 1) "día" else "días"} para ${nextLevel.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextSecondary,
                        )
                    } else {
                        Text(
                            text = "¡Has alcanzado la Racha Legendaria máxima!",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                        )
                    }
                }
            }

            Text(
                text = "Niveles de Llama (6 etapas)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = VexTextPrimary,
            )

            StreakLevel.entries.forEach { lvl ->
                val unlocked = streakDays >= lvl.minDays || (lvl == StreakLevel.LEVEL_1 && streakDays >= 1)
                val isCurrent = lvl == currentLevel && streakDays > 0
                val accent = Color(lvl.accentHex)

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCurrent) accent.copy(alpha = 0.10f) else VexSurface,
                    border = BorderStroke(
                        width = if (isCurrent) 1.2.dp else 0.7.dp,
                        color = if (isCurrent) accent else VexOutline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("streak_level_row_${lvl.level}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (unlocked) accent.copy(alpha = 0.14f) else VexSurfaceHigh),
                        ) {
                            StreakFlameIcon(
                                level = lvl,
                                size = (28 + (lvl.level - 1) * 2).dp,
                                animate = animate && unlocked,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Nivel ${lvl.level} · ${lvl.title}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (unlocked) accent else VexTextPrimary,
                                )
                            }
                            Text(
                                text = "${lvl.daysLabel} · ${lvl.subtitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexTextSecondary,
                            )
                        }
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                            contentDescription = if (unlocked) "Desbloqueado" else "Bloqueado",
                            tint = if (unlocked) NeonEmerald else VexTextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
