package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet

/**
 * Official VexLink emblem featuring the black cat peeking inside a dark window
 * with neon gradient contour and window control buttons (from user reference art).
 */
@Composable
fun VexLogoMark(
    size: Dp = 36.dp,
    floating: Boolean = false,
    showNeonGlow: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val floatOffsetY: Dp
    val glowAlpha: Float

    if (floating || showNeonGlow) {
        val transition = rememberInfiniteTransition(label = "vex_logo_anim")
        val y by transition.animateFloat(
            initialValue = -3.5f,
            targetValue = 3.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "vex_logo_float_y",
        )
        val alpha by transition.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.65f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "vex_logo_glow_alpha",
        )
        floatOffsetY = if (floating) y.dp else 0.dp
        glowAlpha = if (showNeonGlow) alpha else 0f
    } else {
        floatOffsetY = 0.dp
        glowAlpha = 0f
    }

    val shape = RoundedCornerShape(size * 0.26f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .offset(y = floatOffsetY)
            .size(size),
    ) {
        if (showNeonGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = 16.dp,
                        shape = shape,
                        ambientColor = NeonCyan.copy(alpha = glowAlpha),
                        spotColor = NeonViolet.copy(alpha = glowAlpha),
                    )
                    .background(Color.Transparent, shape),
            )
        }
        Image(
            painter = painterResource(id = R.drawable.vexlink_logo_clean),
            contentDescription = "Logotipo oficial de VexLink",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(Color(0xFF0B1324))
                .border(
                    width = if (showNeonGlow) 1.3.dp else 0.9.dp,
                    brush = if (showNeonGlow) {
                        Brush.linearGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = glowAlpha),
                                Color(0xFFFFA726).copy(alpha = glowAlpha * 0.9f),
                                NeonViolet.copy(alpha = glowAlpha),
                            )
                        )
                    } else {
                        Brush.linearGradient(listOf(Color(0x33FFFFFF), Color(0x22FFFFFF)))
                    },
                    shape = shape,
                ),
        )
    }
}
