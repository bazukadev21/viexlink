package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ImageUtils
import com.example.data.OfficialCatalog
import com.example.data.VexApp
import com.example.data.VexAvatarFrame
import com.example.data.VexNameplate
import com.example.data.detectDownloadSource
import com.example.data.resolvePresetBanner
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary

fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000L -> String.format(java.util.Locale.US, "%.1fM", count / 1_000_000.0)
    count >= 1_000L -> String.format(java.util.Locale.US, "%.1fk", count / 1_000.0)
    else -> count.toString()
}

@Composable
fun AppIconBox(
    app: VexApp,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier,
) {
    val iconBitmap = remember(app.iconBase64) {
        if (app.iconBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(app.iconBase64)?.asImageBitmap() else null
    }
    val presetRes = remember(app.presetBannerKey) { resolvePresetBanner(app.presetBannerKey) }
    val previewPainter = if (LocalInspectionMode.current && presetRes != null) {
        painterResource(presetRes)
    } else null

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(VexSurfaceHigh)
            .border(0.7.dp, VexOutline, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        when {
            iconBitmap != null -> {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = "Ícono de ${app.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            presetRes != null -> {
                AsyncImage(
                    model = presetRes,
                    contentDescription = "Ícono de ${app.title}",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.Android,
                    contentDescription = "APK",
                    tint = VexTextSecondary,
                    modifier = Modifier.size(size * 0.5f),
                )
            }
        }
    }
}

/**
 * Official-store-style minimal matte card:
 * 1. Clean creator header (avatar + name + 1 main compact badge)
 * 2. Pure horizontal screenshot carousel (NO text or overlays on images)
 * 3. App icon + title + 2-line description + modern 'Obtener' button
 */
@Composable
fun AppFeedCard(
    app: VexApp,
    isInstalled: Boolean,
    isLiked: Boolean,
    likeCount: Long,
    installProgress: Float?,
    reviewCountDisplay: Long = app.reviewCount,
    animateBadges: Boolean = true,
    authorNameplate: VexNameplate = VexNameplate.NONE,
    authorAvatarFrame: VexAvatarFrame = VexAvatarFrame.NONE,
    onCardClick: () -> Unit,
    onInstallClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCreatorClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val showcase = remember(app.id) { OfficialCatalog.showcaseMeta[app.id] }
    val bannerBitmap = remember(app.bannerBase64) {
        if (app.bannerBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(app.bannerBase64)?.asImageBitmap() else null
    }
    val hasBase64Shots = app.screenshotsBase64.isNotEmpty()
    val presetShotResIds = remember(app.id, app.presetBannerKey) {
        showcase?.screenshotResIds
            ?: listOfNotNull(resolvePresetBanner(app.presetBannerKey))
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (pressed) 0.99f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_press_scale",
    )

    val likeScale by animateFloatAsState(
        targetValue = if (isLiked) 1.16f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 480f),
        label = "like_bounce",
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = modifier
            .fillMaxWidth()
            .scale(cardScale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onCardClick,
            )
            .testTag("app_card_${app.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 1. Clean Creator Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (onCreatorClick != null) Modifier.clickable(onClick = onCreatorClick) else Modifier
                        )
                        .padding(vertical = 2.dp, horizontal = 2.dp)
                        .testTag("app_creator_${app.id}"),
                ) {
                    FramedAvatar(
                        name = app.authorName,
                        photoBase64 = app.authorPhotoBase64,
                        frame = authorAvatarFrame,
                        size = 34.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            NameplateFrame(
                                nameplate = authorNameplate,
                                animate = animateBadges,
                                compact = true,
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                Text(
                                    text = app.authorName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (authorNameplate != VexNameplate.NONE) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = VexTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            BadgeListRow(
                                badgeKeys = app.authorBadges,
                                maxVisible = 1,
                                compact = true,
                                animate = animateBadges,
                            )
                        }
                        val source = remember(app.apkUrl, app.apkFileName) {
                            detectDownloadSource(app.apkUrl, app.apkFileName)
                        }
                        Text(
                            text = "${app.category} · v${app.version} · ${source.platformName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${formatCompactCount(app.downloadCount)} dl",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextMuted,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // 2. Custom App Banner (if uploaded) or Clean Screenshot Carousel
            if (bannerBitmap != null || hasBase64Shots || presetShotResIds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                if (bannerBitmap != null && !hasBase64Shots) {
                    Image(
                        bitmap = bannerBitmap,
                        contentDescription = "Banner de ${app.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(0.6.dp, VexOutline, RoundedCornerShape(14.dp)),
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (bannerBitmap != null) {
                            item(key = "banner_${app.id}") {
                                Image(
                                    bitmap = bannerBitmap,
                                    contentDescription = "Banner de ${app.title}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(268.dp)
                                        .height(142.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(0.6.dp, VexOutline, RoundedCornerShape(14.dp)),
                                )
                            }
                        }
                        if (hasBase64Shots) {
                            items(app.screenshotsBase64) { shot ->
                                val bmp = remember(shot) { ImageUtils.decodeBase64ToBitmap(shot)?.asImageBitmap() }
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = "Captura de ${app.title}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .width(244.dp)
                                            .height(142.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(0.6.dp, VexOutline, RoundedCornerShape(14.dp)),
                                    )
                                }
                            }
                        } else if (bannerBitmap == null) {
                            items(presetShotResIds) { resId ->
                                val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
                                AsyncImage(
                                    model = resId,
                                    contentDescription = "Captura de ${app.title}",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(244.dp)
                                        .height(142.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(0.6.dp, VexOutline, RoundedCornerShape(14.dp)),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. App Icon + Title + 2-Line Description + Modern 'Obtener' Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppIconBox(app = app, size = 52.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = VexTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = app.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = VexTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                InstallButton(
                    isInstalled = isInstalled,
                    progress = installProgress,
                    onClick = onInstallClick,
                    testTag = "install_button_${app.id}",
                )
            }

            // Quiet Install Progress Bar
            if (installProgress != null) {
                val animatedProgress by animateFloatAsState(
                    targetValue = installProgress.coerceIn(0f, 1f),
                    animationSpec = spring(stiffness = 280f),
                    label = "install_progress",
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = NeonCyan,
                    trackColor = VexSurfaceHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (animatedProgress < 0.85f) "Descargando ${app.apkSizeLabel.ifBlank { "APK" }} · ${(animatedProgress * 100).toInt()}%" else "Instalando...",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quiet Social Footer Row (unboxed, clean icons)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onLikeClick)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                        .testTag("like_button_${app.id}"),
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Me gusta",
                        tint = if (isLiked) NeonRose else VexTextMuted,
                        modifier = Modifier
                            .size(16.dp)
                            .scale(likeScale),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = formatCompactCount(likeCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLiked) NeonRose else VexTextMuted,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Valoración",
                        tint = NeonAmber,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (app.ratingAvg > 0) String.format(java.util.Locale.US, "%.1f", app.ratingAvg) else "Nuevo",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexTextSecondary,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Reseñas",
                        tint = VexTextMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = reviewCountDisplay.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = VexTextMuted,
                    )
                }
            }
        }
    }
}

@Composable
fun InstallButton(
    isInstalled: Boolean,
    progress: Float?,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        progress != null -> VexSurfaceHigh
        isInstalled -> NeonEmerald.copy(alpha = 0.14f)
        else -> VexTextPrimary
    }
    val contentColor = when {
        progress != null -> VexTextSecondary
        isInstalled -> NeonEmerald
        else -> VexObsidian
    }
    Button(
        onClick = onClick,
        enabled = progress == null,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        border = if (isInstalled && progress == null) BorderStroke(0.8.dp, NeonEmerald.copy(alpha = 0.35f)) else null,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
    ) {
        when {
            progress != null -> {
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                )
            }
            isInstalled -> {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Instalado",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                )
            }
            else -> {
                Text(
                    "Obtener",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
