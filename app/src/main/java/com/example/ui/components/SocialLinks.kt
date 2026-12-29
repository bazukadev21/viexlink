package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VexTextPrimary

enum class SocialPlatform(val label: String) {
    TIKTOK("TikTok"),
    YOUTUBE("YouTube"),
}

data class ParsedSocialLink(
    val platform: SocialPlatform,
    val normalizedUrl: String,
    val handle: String,
)

private val TIKTOK_CYAN = Color(0xFF25F4EE)
private val TIKTOK_PINK = Color(0xFFFE2C55)
private val YOUTUBE_RED = Color(0xFFFF0033)
private val YOUTUBE_CORAL = Color(0xFFFF5252)

/**
 * Safely parses and normalizes a TikTok or YouTube URL (or bare @handle when preferredPlatform is supplied).
 * Strictly enforces safe https:// TikTok/YouTube hosts so links can be stored and opened securely.
 */
fun detectSocialLink(
    rawInput: String,
    preferredPlatform: SocialPlatform? = null,
): ParsedSocialLink? {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return null

    // Handle plain @username or username when user is inside a specific platform field
    if (!trimmed.contains(".") && !trimmed.contains("/") && preferredPlatform != null) {
        val cleanHandle = trimmed.removePrefix("@").replace(Regex("[^a-zA-Z0-9._-]"), "").take(40)
        if (cleanHandle.isEmpty()) return null
        return when (preferredPlatform) {
            SocialPlatform.TIKTOK -> ParsedSocialLink(
                platform = SocialPlatform.TIKTOK,
                normalizedUrl = "https://www.tiktok.com/@$cleanHandle",
                handle = "@$cleanHandle",
            )
            SocialPlatform.YOUTUBE -> ParsedSocialLink(
                platform = SocialPlatform.YOUTUBE,
                normalizedUrl = "https://www.youtube.com/@$cleanHandle",
                handle = "@$cleanHandle",
            )
        }
    }

    val withScheme = when {
        trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.substring(7)
        else -> "https://$trimmed"
    }
    val lower = withScheme.lowercase()
    val hostPart = lower.removePrefix("https://").substringBefore("/").substringBefore("?")
    val pathPart = withScheme.removePrefix("https://").substringAfter("/", "").substringBefore("?").substringBefore("#")

    val isTikTok = hostPart == "tiktok.com" ||
        hostPart == "www.tiktok.com" ||
        hostPart == "m.tiktok.com" ||
        hostPart == "vm.tiktok.com" ||
        hostPart == "vt.tiktok.com"

    val isYouTube = hostPart == "youtube.com" ||
        hostPart == "www.youtube.com" ||
        hostPart == "m.youtube.com" ||
        hostPart == "youtu.be"

    return when {
        isTikTok -> {
            val segment = pathPart.split("/").firstOrNull { it.isNotBlank() }.orEmpty()
            val handle = when {
                segment.startsWith("@") && segment.length > 1 -> segment
                hostPart.startsWith("vm.") || hostPart.startsWith("vt.") -> "TikTok"
                segment.isNotBlank() -> "@${segment.removePrefix("@")}"
                else -> "TikTok"
            }.take(32)
            ParsedSocialLink(
                platform = SocialPlatform.TIKTOK,
                normalizedUrl = withScheme.take(240),
                handle = handle,
            )
        }
        isYouTube -> {
            val parts = pathPart.split("/").filter { it.isNotBlank() }
            val handle = when {
                parts.isNotEmpty() && parts[0].startsWith("@") -> parts[0]
                parts.size >= 2 && (parts[0].equals("c", true) || parts[0].equals("user", true)) -> "@${parts[1]}"
                parts.size >= 2 && parts[0].equals("channel", true) -> "Canal YT"
                hostPart == "youtu.be" -> "YouTube"
                parts.isNotEmpty() -> "@${parts[0].removePrefix("@")}"
                else -> "YouTube"
            }.take(32)
            ParsedSocialLink(
                platform = SocialPlatform.YOUTUBE,
                normalizedUrl = withScheme.take(240),
                handle = handle,
            )
        }
        else -> null
    }
}

@Composable
fun TikTokLogoMark(
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun drawNote(offsetX: Float, offsetY: Float, color: Color) {
            val noteStroke = w * 0.145f
            val stemX = w * 0.56f + offsetX
            val stemTop = h * 0.16f + offsetY
            val stemBottom = h * 0.67f + offsetY
            val circleRadius = w * 0.165f

            drawPath(
                path = Path().apply {
                    moveTo(stemX, stemTop)
                    lineTo(stemX, stemBottom)
                    moveTo(stemX, stemTop + noteStroke * 0.25f)
                    cubicTo(
                        stemX + w * 0.08f, stemTop + h * 0.17f,
                        stemX + w * 0.22f, stemTop + h * 0.21f,
                        stemX + w * 0.28f, stemTop + h * 0.20f,
                    )
                },
                color = color,
                style = Stroke(width = noteStroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawArc(
                color = color,
                startAngle = -55f,
                sweepAngle = 295f,
                useCenter = false,
                topLeft = Offset(stemX - circleRadius * 2.02f, stemBottom - circleRadius * 1.1f),
                size = Size(circleRadius * 2f, circleRadius * 2f),
                style = Stroke(width = noteStroke, cap = StrokeCap.Round),
            )
        }

        drawNote(offsetX = -w * 0.045f, offsetY = -h * 0.03f, color = TIKTOK_CYAN)
        drawNote(offsetX = w * 0.045f, offsetY = h * 0.03f, color = TIKTOK_PINK)
        drawNote(offsetX = 0f, offsetY = 0f, color = Color.White)
    }
}

@Composable
fun YouTubeLogoMark(
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val rectTop = h * 0.16f
        val rectHeight = h * 0.68f
        drawRoundRect(
            color = YOUTUBE_RED,
            topLeft = Offset(0f, rectTop),
            size = Size(w, rectHeight),
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
        )
        drawPath(
            path = Path().apply {
                moveTo(w * 0.40f, h * 0.34f)
                lineTo(w * 0.40f, h * 0.66f)
                lineTo(w * 0.69f, h * 0.50f)
                close()
            },
            color = Color.White,
        )
    }
}

@Composable
fun SocialLinkButton(
    link: ParsedSocialLink,
    animate: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "social_press_${link.platform.name}",
    )

    val sweep = if (animate) {
        val transition = rememberInfiniteTransition(label = "social_sheen_${link.platform.name}")
        val offset by transition.animateFloat(
            initialValue = -60f,
            targetValue = 260f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "social_offset_${link.platform.name}",
        )
        offset
    } else 80f

    val borderBrush = when (link.platform) {
        SocialPlatform.TIKTOK -> Brush.linearGradient(
            colors = listOf(
                TIKTOK_CYAN.copy(alpha = 0.4f),
                TIKTOK_CYAN.copy(alpha = 0.95f),
                Color.White.copy(alpha = 0.72f),
                TIKTOK_PINK.copy(alpha = 0.95f),
                TIKTOK_PINK.copy(alpha = 0.4f),
            ),
            start = Offset(sweep - 80f, 0f),
            end = Offset(sweep + 80f, 44f),
        )
        SocialPlatform.YOUTUBE -> Brush.linearGradient(
            colors = listOf(
                YOUTUBE_RED.copy(alpha = 0.4f),
                Color.White.copy(alpha = 0.78f),
                YOUTUBE_CORAL.copy(alpha = 0.95f),
                YOUTUBE_RED.copy(alpha = 0.4f),
            ),
            start = Offset(sweep - 80f, 0f),
            end = Offset(sweep + 80f, 44f),
        )
    }

    val bgBrush = when (link.platform) {
        SocialPlatform.TIKTOK -> Brush.linearGradient(
            colors = listOf(Color(0xFF0C1519), Color(0xFF170D14)),
        )
        SocialPlatform.YOUTUBE -> Brush.linearGradient(
            colors = listOf(Color(0xFF230B10), Color(0xFF160B0F)),
        )
    }

    val accent = if (link.platform == SocialPlatform.TIKTOK) TIKTOK_CYAN else YOUTUBE_CORAL

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(bgBrush)
            .border(width = 1.dp, brush = borderBrush, shape = RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = accent),
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("social_button_${link.platform.name.lowercase()}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (link.platform) {
                SocialPlatform.TIKTOK -> TikTokLogoMark(size = 20.dp)
                SocialPlatform.YOUTUBE -> YouTubeLogoMark(size = 21.dp)
            }
            Text(
                text = link.handle,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = VexTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "Abrir ${link.platform.label}",
                tint = accent.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialLinksRow(
    tiktokUrl: String,
    youtubeUrl: String,
    animate: Boolean = true,
    onOpenError: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val tiktok = remember(tiktokUrl) { detectSocialLink(tiktokUrl, SocialPlatform.TIKTOK) }
    val youtube = remember(youtubeUrl) { detectSocialLink(youtubeUrl, SocialPlatform.YOUTUBE) }

    AnimatedVisibility(
        visible = tiktok != null || youtube != null,
        enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.92f),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier,
        ) {
            if (tiktok != null) {
                SocialLinkButton(
                    link = tiktok,
                    animate = animate,
                    onClick = {
                        try {
                            uriHandler.openUri(tiktok.normalizedUrl)
                        } catch (_: Exception) {
                            onOpenError("No se pudo abrir TikTok.")
                        }
                    },
                )
            }
            if (youtube != null) {
                SocialLinkButton(
                    link = youtube,
                    animate = animate,
                    onClick = {
                        try {
                            uriHandler.openUri(youtube.normalizedUrl)
                        } catch (_: Exception) {
                            onOpenError("No se pudo abrir YouTube.")
                        }
                    },
                )
            }
        }
    }
}
