package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CreatorPost
import com.example.data.ImageUtils
import com.example.data.UserProfile
import com.example.data.VexApp
import com.example.data.VexAvatarEffect
import com.example.data.VexAvatarFrame
import com.example.data.VexBadge
import com.example.data.VexBanner
import com.example.data.VexNameplate
import com.example.data.VexSettingsState
import com.example.data.detectDownloadSource
import com.example.data.resolvePresetBanner
import com.example.ui.components.AppIconBox
import com.example.ui.components.BadgeChip
import com.example.ui.components.CreatorPostCard
import com.example.ui.components.DecoratedAvatar
import com.example.ui.components.NameplateFrame
import com.example.ui.components.NameplateHeroBackdrop
import com.example.ui.components.ProfileBannerCanvas
import com.example.ui.components.SocialLinksRow
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.FounderGoldBright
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

/**
 * Ultra-clean Profile screen showing only the creator's hero identity, badges,
 * clickable TikTok / YouTube buttons, Edit Profile action, and published apps.
 * All customization, frames, nameplates, missions, and social link editing live
 * strictly inside the dedicated EditProfileScreen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    myApps: List<VexApp>,
    myPosts: List<CreatorPost>,
    likedPostIds: Set<String>,
    isLocalAccount: Boolean,
    isFounderVerified: Boolean,
    settings: VexSettingsState,
    onSettingsClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onConnectGoogleClick: () -> Unit,
    onCreatePostClick: () -> Unit,
    onToggleLikePost: (CreatorPost) -> Unit,
    onDeletePost: (CreatorPost) -> Unit,
    onOpenApp: (VexApp) -> Unit,
    onSignOut: () -> Unit,
    onSocialError: (String) -> Unit = {},
    onCopyId: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = remember(context) { context.getSystemService(ClipboardManager::class.java) }
    val displayedName = profile?.displayName?.ifBlank { "Creador VexLink" } ?: "Creador VexLink"
    val displayedPublicId = profile?.resolvedPublicId ?: "VX-GUEST"
    val displayedBio = profile?.bio.orEmpty().trim()
    val earnedBadgeKeys = remember(settings.unlockedBadgeKeys, profile?.badges, isFounderVerified) {
        buildSet {
            addAll(settings.unlockedBadgeKeys)
            profile?.badges?.filter { it != VexBadge.FOUNDER_CEO.key }?.let(::addAll)
            if (isFounderVerified) add(VexBadge.FOUNDER_CEO.key)
        }
    }
    val displayedBadges = remember(profile?.badges, earnedBadgeKeys, isFounderVerified) {
        val visible = profile?.badges?.filter { it in earnedBadgeKeys }.orEmpty()
        buildList {
            if (isFounderVerified && VexBadge.FOUNDER_CEO.key !in visible) add(VexBadge.FOUNDER_CEO.key)
            addAll(visible)
        }.distinct()
    }
    val effectiveTiktok = profile?.tiktokUrl?.ifBlank { settings.tiktokUrl } ?: settings.tiktokUrl
    val effectiveYoutube = profile?.youtubeUrl?.ifBlank { settings.youtubeUrl } ?: settings.youtubeUrl
    val activeBanner = VexBanner.fromKey(settings.equippedBannerKey)
    val activeEffect = VexAvatarEffect.fromKey(settings.equippedEffectKey)
    val activeFrame = VexAvatarFrame.fromKey(settings.equippedAvatarFrameKey)
    val activeNameplate = VexNameplate.fromKey(settings.equippedNameplateKey)
    val totalDownloads = remember(myApps, profile?.downloadsCount) {
        myApps.sumOf { it.downloadCount }.coerceAtLeast(profile?.downloadsCount ?: 0L)
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        // Minimal Top Bar
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Perfil",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.testTag("profile_settings_button"),
                    ) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = "Ajustes",
                            tint = VexTextSecondary,
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("profile_sign_out_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = if (isLocalAccount) "Salir a Modo Invitado" else "Cerrar sesión",
                            tint = NeonRose,
                        )
                    }
                }
            }
        }

        if (isLocalAccount) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudUpload,
                                contentDescription = null,
                                tint = FounderGoldBright,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Cuenta local activa",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FounderGoldBright,
                                )
                                Text(
                                    text = "Conecta Google para sincronizar en la nube.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextSecondary,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onConnectGoogleClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = VexObsidian,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_connect_google_button"),
                        ) {
                            Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                "Google",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }

        // Clean Hero Identity Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = VexSurface,
                border = BorderStroke(0.8.dp, VexOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (activeNameplate != VexNameplate.NONE) {
                            NameplateHeroBackdrop(
                                nameplate = activeNameplate,
                                animate = settings.effectiveAnimations,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(108.dp)
                                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                            )
                        } else {
                            ProfileBannerCanvas(
                                banner = activeBanner,
                                animate = settings.effectiveAnimations,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(108.dp)
                                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                            )
                        }

                        DecoratedAvatar(
                            name = displayedName,
                            photoBase64 = profile?.photoBase64.orEmpty(),
                            photoUrl = profile?.photoUrl.orEmpty(),
                            effect = activeEffect,
                            frame = activeFrame,
                            size = 86.dp,
                            animate = settings.effectiveAnimations,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(top = 50.dp)
                                .clickable(onClick = onEditProfileClick)
                                .testTag("profile_avatar_hero"),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            NameplateFrame(
                                nameplate = activeNameplate,
                                animate = settings.effectiveAnimations,
                                compact = false,
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                Text(
                                    text = displayedName,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = VexTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = onEditProfileClick,
                                modifier = Modifier.testTag("profile_edit_pencil_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Editar perfil",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }

                        // Copyable unique Creator ID pill
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VexObsidian.copy(alpha = 0.72f),
                            border = BorderStroke(0.7.dp, NeonCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clickable {
                                    clipboard?.setPrimaryClip(ClipData.newPlainText("VexLink ID", displayedPublicId))
                                    onCopyId(displayedPublicId)
                                }
                                .testTag("profile_copy_id_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = "ID: $displayedPublicId",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = NeonCyan,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copiar ID",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        }

                        if (profile?.suspended == true) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NeonRose.copy(alpha = 0.16f),
                                border = BorderStroke(0.8.dp, NeonRose),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                ) {
                                    Icon(Icons.Rounded.Block, contentDescription = null, tint = NeonRose, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "Cuenta suspendida",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeonRose,
                                    )
                                }
                            }
                        }

                        if (displayedBio.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = displayedBio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = VexTextSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (displayedBadges.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                displayedBadges
                                    .mapNotNull { VexBadge.fromKey(it) }
                                    .sortedBy { if (it == VexBadge.FOUNDER_CEO) 0 else 1 }
                                    .forEach { badge ->
                                        BadgeChip(badge = badge, compact = false, animate = settings.effectiveAnimations)
                                    }
                            }
                        }

                        if (effectiveTiktok.isNotBlank() || effectiveYoutube.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            SocialLinksRow(
                                tiktokUrl = effectiveTiktok,
                                youtubeUrl = effectiveYoutube,
                                animate = settings.effectiveAnimations,
                                onOpenError = onSocialError,
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(VexSurfaceHigh)
                                .padding(vertical = 11.dp),
                        ) {
                            ProfileStat(value = myApps.size.toString(), label = "Apps", color = NeonCyan)
                            ProfileStat(value = myPosts.size.toString(), label = "Posts", color = FounderGoldBright)
                            ProfileStat(value = formatCompactCount(totalDownloads), label = "Descargas", color = NeonEmerald)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = onEditProfileClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.9.dp, VexOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_edit_button"),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = VexTextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Editar perfil", color = VexTextPrimary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Creator Posts Section (keeps profile lively even with 0 APKs, no promo banners)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Posts (${myPosts.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = VexTextPrimary,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NeonCyan.copy(alpha = 0.14f),
                    border = BorderStroke(0.9.dp, NeonCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .clickable(onClick = onCreatePostClick)
                        .testTag("profile_new_post_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Nuevo post",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = NeonCyan,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        if (myPosts.isEmpty()) {
            item {
                Text(
                    text = "Sin posts aún.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VexTextMuted,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
            }
        } else {
            items(myPosts, key = { "cpost_${it.id}" }) { post ->
                CreatorPostCard(
                    post = post,
                    authorPhotoUrl = profile?.photoUrl.orEmpty(),
                    authorNameplate = activeNameplate,
                    authorAvatarFrame = activeFrame,
                    isLiked = post.id in likedPostIds,
                    canDelete = true,
                    animate = settings.effectiveAnimations,
                    onToggleLike = { onToggleLikePost(post) },
                    onDelete = { onDeletePost(post) },
                )
            }
        }

        // Published Apps (clean list, no "Publica tu APK" promo banner)
        if (myApps.isNotEmpty()) {
            item {
                Text(
                    text = "Apps publicadas (${myApps.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = VexTextPrimary,
                )
            }
            items(myApps, key = { "post_${it.id}" }) { app ->
                ProfileAppCard(
                    app = app,
                    onClick = { onOpenApp(app) },
                )
            }
        }
    }
}

@Composable
private fun ProfileAppCard(
    app: VexApp,
    onClick: () -> Unit,
) {
    val customBannerBmp = remember(app.bannerBase64) {
        if (app.bannerBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(app.bannerBase64)?.asImageBitmap() else null
    }
    val bannerRes = remember(app.presetBannerKey) {
        resolvePresetBanner(app.presetBannerKey) ?: R.drawable.img_auth_hero
    }
    val source = remember(app.apkUrl, app.apkFileName) {
        detectDownloadSource(app.apkUrl, app.apkFileName)
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(bannerRes) else null

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("profile_post_card_${app.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            ) {
                if (customBannerBmp != null) {
                    Image(
                        bitmap = customBannerBmp,
                        contentDescription = app.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    AsyncImage(
                        model = bannerRes,
                        contentDescription = app.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    VexObsidian.copy(alpha = 0.85f),
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VexObsidian.copy(alpha = 0.78f),
                    border = BorderStroke(0.6.dp, VexOutline),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                ) {
                    Text(
                        text = app.category,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = NeonCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(12.dp),
                ) {
                    AppIconBox(app = app, size = 48.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "v${app.version} · ${source.platformName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                if (app.description.isNotBlank()) {
                    Text(
                        text = app.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = VexTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(15.dp))
                        Text(
                            text = "${formatCompactCount(app.downloadCount)} dl",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextPrimary,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(15.dp))
                        Text(
                            text = if (app.ratingAvg > 0) String.format(java.util.Locale.US, "%.1f", app.ratingAvg) else "Nuevo",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextPrimary,
                        )
                    }
                    Text(
                        text = "${app.reviewCount} reseñas",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexTextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    color: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = VexTextSecondary,
        )
    }
}
