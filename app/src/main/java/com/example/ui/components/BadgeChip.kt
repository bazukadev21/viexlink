package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.VexBadge
import com.example.ui.theme.FounderDeep
import com.example.ui.theme.FounderGold
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.FounderOrange
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonVioletBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class BadgeStyle(
    val color: Color,
    val secondaryColor: Color,
    val textColor: Color,
    val deepFill: Color,
    val icon: ImageVector,
)

fun badgeStyle(badge: VexBadge): BadgeStyle = when (badge) {
    VexBadge.FOUNDER_CEO -> BadgeStyle(
        color = FounderGoldBright,
        secondaryColor = Color(0xFFFF00E5),
        textColor = Color(0xFFFFF8D6),
        deepFill = FounderDeep,
        icon = Icons.Rounded.WorkspacePremium,
    )
    VexBadge.COLABORADOR_OFICIAL -> BadgeStyle(
        color = Color(0xFFFF2E63),
        secondaryColor = Color(0xFF00F0FF),
        textColor = Color(0xFFFFE4EC),
        deepFill = Color(0xFF240B1B),
        icon = Icons.Rounded.Shield,
    )
    VexBadge.FIN_DE_ANO_2026 -> BadgeStyle(
        color = Color(0xFFFFE57F),
        secondaryColor = Color(0xFF00F0FF),
        textColor = Color(0xFFFFFBE6),
        deepFill = Color(0xFF2B1C06),
        icon = Icons.Rounded.Celebration,
    )
    VexBadge.CREADOR_CONTENIDO -> BadgeStyle(
        color = Color(0xFFFF3DF0),
        secondaryColor = Color(0xFF00F0FF),
        textColor = Color(0xFFFDF2FF),
        deepFill = Color(0xFF1F0D2E),
        icon = Icons.Rounded.MovieFilter,
    )
    VexBadge.VERIFICADO -> BadgeStyle(
        color = NeonCyan,
        secondaryColor = Color(0xFF38BDF8),
        textColor = Color(0xFFE6FCFF),
        deepFill = Color(0xFF0A222E),
        icon = Icons.Rounded.Verified,
    )
    VexBadge.TOP_CREADOR -> BadgeStyle(
        color = NeonAmber,
        secondaryColor = Color(0xFFFF6D00),
        textColor = Color(0xFFFFF0C2),
        deepFill = Color(0xFF281B09),
        icon = Icons.Rounded.AutoAwesome,
    )
    VexBadge.CREATOR_APK -> BadgeStyle(
        color = NeonVioletBright,
        secondaryColor = Color(0xFFF472B6),
        textColor = Color(0xFFF3E8FF),
        deepFill = Color(0xFF1F1233),
        icon = Icons.Rounded.Code,
    )
    VexBadge.APK_INNOVATOR -> BadgeStyle(
        color = Color(0xFF38BDF8),
        secondaryColor = Color(0xFF818CF8),
        textColor = Color(0xFFE0F2FE),
        deepFill = Color(0xFF0E1D33),
        icon = Icons.Rounded.RocketLaunch,
    )
    VexBadge.AFILIADO -> BadgeStyle(
        color = NeonEmerald,
        secondaryColor = FounderGoldBright,
        textColor = Color(0xFFD1FAE5),
        deepFill = Color(0xFF07261C),
        icon = Icons.Rounded.Handshake,
    )
    VexBadge.BETA_TESTER -> BadgeStyle(
        color = Color(0xFF7DD3FC),
        secondaryColor = Color(0xFF2DD4BF),
        textColor = Color(0xFFE0F7FA),
        deepFill = Color(0xFF0D202A),
        icon = Icons.Rounded.Science,
    )
}

private fun badgePriority(badge: VexBadge): Int = when (badge) {
    VexBadge.FOUNDER_CEO -> 0
    VexBadge.COLABORADOR_OFICIAL -> 1
    VexBadge.FIN_DE_ANO_2026 -> 2
    VexBadge.CREADOR_CONTENIDO -> 3
    VexBadge.VERIFICADO -> 4
    else -> 5
}

@Composable
fun BadgeChip(
    badge: VexBadge,
    compact: Boolean = false,
    animate: Boolean = true,
    enableInfoDialog: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var showInfoDialog by remember { mutableStateOf(false) }

    if (showInfoDialog && enableInfoDialog) {
        BadgeInfoDialog(
            badge = badge,
            animate = animate,
            onDismiss = { showInfoDialog = false },
        )
    }

    val tapModifier = if (enableInfoDialog) {
        modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { showInfoDialog = true },
        )
    } else modifier

    when (badge) {
        VexBadge.FOUNDER_CEO -> {
            FounderCeoAnimatedBadge(compact = compact, animate = animate, modifier = tapModifier)
            return
        }
        VexBadge.COLABORADOR_OFICIAL -> {
            ColaboradorOficialAnimatedBadge(compact = compact, animate = animate, modifier = tapModifier)
            return
        }
        VexBadge.FIN_DE_ANO_2026 -> {
            FinDeAno2026AnimatedBadge(compact = compact, animate = animate, modifier = tapModifier)
            return
        }
        VexBadge.CREADOR_CONTENIDO -> {
            CreadorContenidoAnimatedBadge(compact = compact, animate = animate, modifier = tapModifier)
            return
        }
        else -> Unit
    }

    val style = badgeStyle(badge)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "badge_press",
    )

    val isFeatured = badge == VexBadge.VERIFICADO || badge == VexBadge.TOP_CREADOR ||
        badge == VexBadge.APK_INNOVATOR || badge == VexBadge.AFILIADO

    val sheenProgress = if (animate) {
        val transition = rememberInfiniteTransition(label = "badge_sheen_${badge.key}")
        val anim by transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (badge) {
                        VexBadge.VERIFICADO -> 2200
                        VexBadge.AFILIADO -> 2350
                        VexBadge.TOP_CREADOR -> 2600
                        VexBadge.APK_INNOVATOR -> 2800
                        else -> 3400
                    },
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sheen_progress_${badge.key}",
        )
        anim
    } else 0.5f

    val pulse = if (animate) {
        val transition = rememberInfiniteTransition(label = "badge_pulse_${badge.key}")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isFeatured) 1400 else 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse_${badge.key}",
        )
        anim
    } else 0.5f

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            style.color.copy(alpha = 0.42f),
            style.secondaryColor.copy(alpha = 0.9f),
            Color.White.copy(alpha = if (badge == VexBadge.VERIFICADO || badge == VexBadge.AFILIADO) 0.95f else 0.68f),
            style.color.copy(alpha = 0.95f),
            style.secondaryColor.copy(alpha = 0.42f),
        ),
        start = Offset(sheenProgress * 180f - 80f, 0f),
        end = Offset(sheenProgress * 180f + 80f, 48f),
    )

    val fillBrush = Brush.linearGradient(
        colors = listOf(
            style.deepFill.copy(alpha = 0.94f),
            style.color.copy(alpha = if (isFeatured) 0.28f else 0.18f),
            style.deepFill.copy(alpha = 0.94f),
        ),
        start = Offset(0f, 0f),
        end = Offset(140f, 52f),
    )

    Box(
        modifier = modifier
            .scale(scale)
            .drawBehind {
                if (isFeatured && animate) {
                    val glowAlpha = 0.18f + (pulse * 0.2f)
                    drawRoundRect(
                        color = style.color.copy(alpha = glowAlpha),
                        topLeft = Offset(-3.dp.toPx(), -2.dp.toPx()),
                        size = Size(size.width + 6.dp.toPx(), size.height + 4.dp.toPx()),
                        cornerRadius = CornerRadius(size.height, size.height),
                    )
                }
            }
            .clip(RoundedCornerShape(999.dp))
            .background(fillBrush)
            .border(
                width = if (badge == VexBadge.VERIFICADO || badge == VexBadge.AFILIADO) 1.2.dp else 0.95.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(999.dp),
            )
            .drawWithContent {
                drawContent()
                if (animate) {
                    val streakX = size.width * sheenProgress
                    val streakW = size.height * 0.72f
                    val path = Path().apply {
                        moveTo(streakX - streakW, size.height)
                        lineTo(streakX, 0f)
                        lineTo(streakX + streakW * 0.65f, 0f)
                        lineTo(streakX - streakW * 0.35f, size.height)
                        close()
                    }
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = if (isFeatured) 0.26f else 0.14f),
                    )
                    if (badge == VexBadge.AFILIADO) {
                        drawCircle(
                            color = FounderGoldBright.copy(alpha = 0.4f + pulse * 0.55f),
                            radius = (1.1f + pulse * 0.9f).dp.toPx(),
                            center = Offset(size.width - 7.dp.toPx(), 5.5.dp.toPx()),
                        )
                    }
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enableInfoDialog,
                onClick = { showInfoDialog = true },
            )
            .padding(
                horizontal = if (compact) 8.dp else 11.dp,
                vertical = if (compact) 3.dp else 5.5.dp,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 3.5.dp else 5.dp),
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = badge.label,
                tint = if (badge == VexBadge.VERIFICADO) Color(0xFFB3F8FF) else style.color,
                modifier = Modifier
                    .size(if (compact) 12.dp else 14.5.dp)
                    .graphicsLayer {
                        val iconScale = when (badge) {
                            VexBadge.VERIFICADO, VexBadge.TOP_CREADOR, VexBadge.AFILIADO -> 0.94f + (pulse * 0.18f)
                            else -> 0.97f + (pulse * 0.08f)
                        }
                        scaleX = iconScale
                        scaleY = iconScale
                        if (badge == VexBadge.APK_INNOVATOR && animate) {
                            translationY = -(pulse * 1.4.dp.toPx())
                        }
                    },
            )
            Text(
                text = badge.label,
                color = style.textColor,
                style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium)
                    .copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * COSMIC THRONE EDITION — Out-of-this-world animated FOUNDER / CEO crown badge.
 * Double diamond sheen streaks, prism-gold holographic rim, orbiting star sparks,
 * layered radiant aura halo, and breathing crown icon.
 */
@Composable
fun FounderCeoAnimatedBadge(
    compact: Boolean = false,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "founder_cosmic_phase")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "founder_phase",
        )
        anim
    } else 0.4f

    val pulse = if (animate) {
        val transition = rememberInfiniteTransition(label = "founder_cosmic_pulse")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "founder_pulse_val",
        )
        anim
    } else 0.6f

    val sweep = phase * 1.9f - 0.45f

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            FounderGoldBright,
            Color(0xFFFF6D00),
            Color(0xFFFF00E5),
            Color(0xFF00F0FF),
            Color.White,
            FounderGoldBright,
        ),
        start = Offset(sweep * 260f - 100f, 0f),
        end = Offset(sweep * 260f + 120f, 54f),
    )

    val fillBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1A0E06),
            Color(0xFF52310E),
            Color(0xFF3E1340),
            Color(0xFF0B2E38),
            Color(0xFF52310E),
            Color(0xFF1A0E06),
        ),
        start = Offset(sweep * 220f - 110f, 0f),
        end = Offset(sweep * 220f + 110f, 56f),
    )

    Box(
        modifier = modifier
            .drawBehind {
                if (animate) {
                    val outerAlpha = 0.24f + pulse * 0.26f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                FounderGoldBright.copy(alpha = outerAlpha),
                                Color(0xFFFF00E5).copy(alpha = outerAlpha * 0.85f),
                                Color(0xFF00F0FF).copy(alpha = outerAlpha),
                                FounderGoldBright.copy(alpha = outerAlpha),
                            )
                        ),
                        topLeft = Offset(-5.dp.toPx(), -4.dp.toPx()),
                        size = Size(size.width + 10.dp.toPx(), size.height + 8.dp.toPx()),
                        cornerRadius = CornerRadius(size.height, size.height),
                    )
                    // Inner hot gold rim glow
                    drawRoundRect(
                        color = FounderGoldBright.copy(alpha = 0.30f + pulse * 0.25f),
                        topLeft = Offset(-2.dp.toPx(), -1.5.dp.toPx()),
                        size = Size(size.width + 4.dp.toPx(), size.height + 3.dp.toPx()),
                        cornerRadius = CornerRadius(size.height, size.height),
                    )
                }
            }
            .clip(RoundedCornerShape(999.dp))
            .background(fillBrush)
            .border(
                width = 1.6.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(999.dp),
            )
            .drawWithContent {
                drawContent()
                if (animate) {
                    // Dual holographic diamond light streaks
                    val streakX = size.width * sweep
                    val streakW = size.height * 0.8f
                    val p1 = Path().apply {
                        moveTo(streakX - streakW, size.height)
                        lineTo(streakX, 0f)
                        lineTo(streakX + streakW * 0.55f, 0f)
                        lineTo(streakX - streakW * 0.45f, size.height)
                        close()
                    }
                    drawPath(p1, color = Color(0xFFFFF8DC).copy(alpha = 0.36f))

                    val streak2 = size.width * ((sweep + 0.55f) % 1.9f - 0.3f)
                    val p2 = Path().apply {
                        moveTo(streak2 - streakW * 0.5f, size.height)
                        lineTo(streak2, 0f)
                        lineTo(streak2 + streakW * 0.28f, 0f)
                        lineTo(streak2 - streakW * 0.22f, size.height)
                        close()
                    }
                    drawPath(p2, color = Color(0xFF00F0FF).copy(alpha = 0.26f))

                    // Orbiting cosmic sparkle dots along edge
                    val angle = phase * 2f * PI.toFloat()
                    for (i in 0 until 3) {
                        val a = angle + i * (2f * PI.toFloat() / 3f)
                        val sx = size.width * (0.5f + 0.46f * cos(a))
                        val sy = size.height * (0.5f + 0.38f * sin(a))
                        val sparkColor = when (i) {
                            0 -> Color.White
                            1 -> FounderGoldBright
                            else -> Color(0xFF00F0FF)
                        }
                        drawCircle(
                            color = sparkColor.copy(alpha = 0.55f + pulse * 0.45f),
                            radius = (1.1f + pulse * 1.1f).dp.toPx(),
                            center = Offset(sx, sy),
                        )
                    }
                }
            }
            .padding(
                horizontal = if (compact) 9.5.dp else 14.dp,
                vertical = if (compact) 3.8.dp else 6.5.dp,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = "Founder CEO",
                tint = FounderGoldBright,
                modifier = Modifier
                    .size(if (compact) 13.5.dp else 16.dp)
                    .graphicsLayer {
                        val s = 0.94f + pulse * 0.24f
                        scaleX = s
                        scaleY = s
                        rotationZ = if (animate) sin(phase * 2f * PI.toFloat()) * 8f else 0f
                    },
            )
            Text(
                text = "FOUNDER / CEO",
                color = Color(0xFFFFF8D6),
                style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium)
                    .copy(fontWeight = FontWeight.Black),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Crazy-animated exclusive badge for Official Collaborators (granted strictly by Founder).
 */
@Composable
fun ColaboradorOficialAnimatedBadge(
    compact: Boolean = false,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val phase = if (animate) {
        val t = rememberInfiniteTransition(label = "colab_phase")
        val a by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "colab_phase_val",
        )
        a
    } else 0.35f

    val pulse = if (animate) {
        val t = rememberInfiniteTransition(label = "colab_pulse")
        val a by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "colab_pulse_val",
        )
        a
    } else 0.5f

    val sweep = phase * 1.8f - 0.4f
    val borderBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFF2E63), Color(0xFFFFD700), Color(0xFF00F0FF), Color(0xFFFF2E63)),
        start = Offset(sweep * 220f - 80f, 0f),
        end = Offset(sweep * 220f + 90f, 48f),
    )

    Box(
        modifier = modifier
            .drawBehind {
                if (animate) {
                    val alpha = 0.2f + pulse * 0.22f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFFFF2E63).copy(alpha = alpha), Color(0xFF00F0FF).copy(alpha = alpha))
                        ),
                        topLeft = Offset(-4.dp.toPx(), -3.dp.toPx()),
                        size = Size(size.width + 8.dp.toPx(), size.height + 6.dp.toPx()),
                        cornerRadius = CornerRadius(size.height, size.height),
                    )
                }
            }
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF2B0A1E), Color(0xFF3A1030), Color(0xFF0B2736))
                )
            )
            .border(width = 1.4.dp, brush = borderBrush, shape = RoundedCornerShape(999.dp))
            .drawWithContent {
                drawContent()
                if (animate) {
                    val sx = size.width * sweep
                    val sw = size.height * 0.7f
                    val path = Path().apply {
                        moveTo(sx - sw, size.height)
                        lineTo(sx, 0f)
                        lineTo(sx + sw * 0.6f, 0f)
                        lineTo(sx - sw * 0.4f, size.height)
                        close()
                    }
                    drawPath(path, color = Color.White.copy(alpha = 0.3f))
                    drawCircle(
                        color = Color(0xFF00F0FF).copy(alpha = 0.45f + pulse * 0.5f),
                        radius = (1.2f + pulse * 1f).dp.toPx(),
                        center = Offset(size.width - 7.dp.toPx(), 6.dp.toPx()),
                    )
                }
            }
            .padding(
                horizontal = if (compact) 8.5.dp else 12.dp,
                vertical = if (compact) 3.2.dp else 5.8.dp,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 3.5.dp else 5.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "Colaborador Oficial",
                tint = Color(0xFFFFD700),
                modifier = Modifier
                    .size(if (compact) 12.5.dp else 15.dp)
                    .graphicsLayer {
                        val s = 0.94f + pulse * 0.2f
                        scaleX = s
                        scaleY = s
                        rotationZ = if (animate) cos(phase * 2f * PI.toFloat()) * 6f else 0f
                    },
            )
            Text(
                text = "Colaborador Oficial",
                color = Color(0xFFFFECF2),
                style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium)
                    .copy(fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Crazy-animated neon badge for Content Creators (TikTok / YouTube / streamers).
 */
@Composable
fun CreadorContenidoAnimatedBadge(
    compact: Boolean = false,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val phase = if (animate) {
        val t = rememberInfiniteTransition(label = "creator_phase")
        val a by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart),
            label = "creator_phase_val",
        )
        a
    } else 0.35f

    val pulse = if (animate) {
        val t = rememberInfiniteTransition(label = "creator_pulse")
        val a by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "creator_pulse_val",
        )
        a
    } else 0.5f

    val sweep = phase * 1.85f - 0.42f
    val borderBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFF3DF0), Color(0xFF7C4DFF), Color(0xFF00F0FF), Color(0xFFFF3DF0)),
        start = Offset(sweep * 220f - 80f, 0f),
        end = Offset(sweep * 220f + 90f, 48f),
    )

    Box(
        modifier = modifier
            .drawBehind {
                if (animate) {
                    val alpha = 0.2f + pulse * 0.24f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFFFF3DF0).copy(alpha = alpha), Color(0xFF00F0FF).copy(alpha = alpha))
                        ),
                        topLeft = Offset(-3.5.dp.toPx(), -2.5.dp.toPx()),
                        size = Size(size.width + 7.dp.toPx(), size.height + 5.dp.toPx()),
                        cornerRadius = CornerRadius(size.height, size.height),
                    )
                }
            }
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF280B38), Color(0xFF1A103D), Color(0xFF082D3B))
                )
            )
            .border(width = 1.3.dp, brush = borderBrush, shape = RoundedCornerShape(999.dp))
            .drawWithContent {
                drawContent()
                if (animate) {
                    val sx = size.width * sweep
                    val sw = size.height * 0.65f
                    val path = Path().apply {
                        moveTo(sx - sw, size.height)
                        lineTo(sx, 0f)
                        lineTo(sx + sw * 0.55f, 0f)
                        lineTo(sx - sw * 0.45f, size.height)
                        close()
                    }
                    drawPath(path, color = Color(0xFFE0FFFF).copy(alpha = 0.28f))
                }
            }
            .padding(
                horizontal = if (compact) 8.5.dp else 12.dp,
                vertical = if (compact) 3.2.dp else 5.8.dp,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 3.5.dp else 5.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MovieFilter,
                contentDescription = "Creador de Contenido",
                tint = Color(0xFF67E8F9),
                modifier = Modifier
                    .size(if (compact) 12.5.dp else 15.dp)
                    .graphicsLayer {
                        val s = 0.94f + pulse * 0.18f
                        scaleX = s
                        scaleY = s
                        translationY = if (animate) -(pulse * 1.1.dp.toPx()) else 0f
                    },
            )
            Text(
                text = "Creador de Contenido",
                color = Color(0xFFFCE7FF),
                style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium)
                    .copy(fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun BadgeListRow(
    badgeKeys: List<String>,
    maxVisible: Int = 2,
    compact: Boolean = true,
    animate: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val parsed = badgeKeys
        .mapNotNull { VexBadge.fromKey(it) }
        .sortedBy(::badgePriority)
        .take(maxVisible)
    if (parsed.isEmpty()) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        parsed.forEach { badge ->
            BadgeChip(badge = badge, compact = compact, animate = animate)
        }
    }
}
