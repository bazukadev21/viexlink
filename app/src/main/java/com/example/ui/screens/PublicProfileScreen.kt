package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorPost
import com.example.data.UserProfile
import com.example.data.VexApp
import com.example.data.VexAvatarEffect
import com.example.data.VexAvatarFrame
import com.example.data.VexBadge
import com.example.data.VexBanner
import com.example.data.VexNameplate
import com.example.data.showcaseAvatarFrameForAuthor
import com.example.data.showcaseNameplateForAuthor
import com.example.ui.components.AppIconBox
import com.example.ui.components.BadgeChip
import com.example.ui.components.CreatorPostCard
import com.example.ui.components.DecoratedAvatar
import com.example.ui.components.InstallButton
import com.example.ui.components.NameplateFrame
import com.example.ui.components.NameplateHeroBackdrop
import com.example.ui.components.ProfileBannerCanvas
import com.example.ui.components.SocialLinksRow
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary

private enum class PublicProfileTab(val label: String) {
    POSTS("Posts"),
    APPS("Apps"),
}

private fun baseFollowersForCreator(): Long = 0L

/**
 * Full-screen public profile viewer for inspecting any creator/user on VexLink.
 * Shows banner/nameplate, avatar frame, super-animated badges, clickable TikTok/YouTube,
 * persistent Follow button, stats, and a Posts | Apps timeline.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicProfileScreen(
    creator: UserProfile,
    publishedApps: List<VexApp>,
    creatorPosts: List<CreatorPost>,
    isOwnProfile: Boolean,
    isFollowing: Boolean,
    likedPostIds: Set<String>,
    installedIds: Set<String>,
    installProgress: Map<String, Float>,
    animateEffects: Boolean = true,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleLikePost: (CreatorPost) -> Unit,
    onOpenApp: (VexApp) -> Unit,
    onInstallApp: (VexApp) -> Unit,
    onSocialError: (String) -> Unit = {},
    onCopyId: (String) -> Unit = {},
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val clipboard = remember(context) { context.getSystemService(ClipboardManager::class.java) }

    var selectedTab by remember(creator.userId) {
        mutableStateOf(if (creatorPosts.isNotEmpty() || publishedApps.isEmpty()) PublicProfileTab.POSTS else PublicProfileTab.APPS)
    }

    val banner = VexBanner.fromKey(creator.bannerKey)
    val effect = VexAvatarEffect.fromKey(creator.avatarEffectKey)
    val resolvedPlate = if (creator.nameplateKey.isNotBlank() && creator.nameplateKey != VexNameplate.NONE.key) {
        VexNameplate.fromKey(creator.nameplateKey)
    } else {
        showcaseNameplateForAuthor(creator.userId)
    }
    val resolvedFrame = if (creator.avatarFrameKey.isNotBlank() && creator.avatarFrameKey != VexAvatarFrame.NONE.key) {
        VexAvatarFrame.fromKey(creator.avatarFrameKey)
    } else {
        showcaseAvatarFrameForAuthor(creator.userId)
    }

    val totalDownloads = publishedApps.sumOf { it.downloadCount }.coerceAtLeast(creator.downloadsCount)
    val followerCount = remember(isFollowing) {
        baseFollowersForCreator() + if (isFollowing) 1L else 0L
    }

    val followContainer by animateColorAsState(
        targetValue = if (isFollowing) VexSurfaceHigh else NeonCyan,
        label = "follow_bg",
    )
    val followContent by animateColorAsState(
        targetValue = if (isFollowing) NeonCyan else VexObsidian,
        label = "follow_fg",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Top App Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("public_profile_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = VexTextPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = creator.displayName.ifBlank { "Creador VexLink" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = VexTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Perfil público",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextMuted,
                )
            }
            if (!isOwnProfile) {
                Button(
                    onClick = onToggleFollow,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = followContainer,
                        contentColor = followContent,
                    ),
                    border = if (isFollowing) BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)) else null,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .height(48.dp)
                        .testTag("public_profile_follow_button"),
                ) {
                    Icon(
                        imageVector = if (isFollowing) Icons.Rounded.Check else Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFollowing) "Siguiendo" else "Seguir",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Hero Identity Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("public_profile_card"),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (resolvedPlate != VexNameplate.NONE) {
                                NameplateHeroBackdrop(
                                    nameplate = resolvedPlate,
                                    animate = animateEffects,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(112.dp)
                                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                                )
                            } else {
                                ProfileBannerCanvas(
                                    banner = banner,
                                    animate = animateEffects,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(112.dp)
                                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                                )
                            }

                            DecoratedAvatar(
                                name = creator.displayName,
                                photoBase64 = creator.photoBase64,
                                photoUrl = creator.photoUrl,
                                effect = effect,
                                frame = resolvedFrame,
                                size = 86.dp,
                                animate = animateEffects,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(top = 56.dp),
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 18.dp),
                        ) {
                            NameplateFrame(
                                nameplate = resolvedPlate,
                                animate = animateEffects,
                                compact = false,
                            ) {
                                Text(
                                    text = creator.displayName,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = VexTextPrimary,
                                    textAlign = TextAlign.Center,
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = VexObsidian.copy(alpha = 0.72f),
                                border = BorderStroke(0.7.dp, NeonCyan.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clickable {
                                        clipboard?.setPrimaryClip(ClipData.newPlainText("VexLink ID", creator.resolvedPublicId))
                                        onCopyId(creator.resolvedPublicId)
                                    }
                                    .testTag("public_profile_copy_id"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        text = "ID: ${creator.resolvedPublicId}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = NeonCyan,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copiar ID",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }

                            if (creator.suspended) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = com.example.ui.theme.NeonRose.copy(alpha = 0.16f),
                                    border = BorderStroke(0.8.dp, com.example.ui.theme.NeonRose),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.Block,
                                            contentDescription = null,
                                            tint = com.example.ui.theme.NeonRose,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = "Cuenta suspendida",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = com.example.ui.theme.NeonRose,
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = creator.bio.ifBlank { "Creador de la comunidad VexLink." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = VexTextSecondary,
                                textAlign = TextAlign.Center,
                            )

                            if (creator.badges.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    creator.badges
                                        .mapNotNull { VexBadge.fromKey(it) }
                                        .sortedBy { if (it == VexBadge.FOUNDER_CEO) 0 else 1 }
                                        .forEach { badge ->
                                            BadgeChip(badge = badge, compact = false, animate = animateEffects)
                                        }
                                }
                            }

                            if (creator.tiktokUrl.isNotBlank() || creator.youtubeUrl.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                SocialLinksRow(
                                    tiktokUrl = creator.tiktokUrl,
                                    youtubeUrl = creator.youtubeUrl,
                                    animate = animateEffects,
                                    onOpenError = onSocialError,
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(VexSurfaceHigh)
                                    .padding(vertical = 11.dp),
                            ) {
                                PublicStat(value = publishedApps.size.toString(), label = "Apps", color = NeonCyan)
                                PublicStat(value = creatorPosts.size.toString(), label = "Posts", color = FounderGoldBright)
                                PublicStat(value = formatCompactCount(totalDownloads), label = "Descargas", color = NeonEmerald)
                                PublicStat(value = formatCompactCount(followerCount), label = "Seguidores", color = NeonAmber)
                            }
                        }
                    }
                }
            }

            // Clean Posts | Apps Switcher
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    PublicProfileTab.entries.forEach { tab ->
                        val active = tab == selectedTab
                        val count = if (tab == PublicProfileTab.POSTS) creatorPosts.size else publishedApps.size
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) NeonCyan.copy(alpha = 0.16f) else VexSurface,
                            border = BorderStroke(
                                width = if (active) 1.2.dp else 0.8.dp,
                                color = if (active) NeonCyan else VexOutline,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { selectedTab = tab }
                                .testTag("public_profile_tab_${tab.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${tab.label} ($count)",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (active) NeonCyan else VexTextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Tab Content
            if (selectedTab == PublicProfileTab.POSTS) {
                if (creatorPosts.isEmpty()) {
                    item {
                        Text(
                            text = "Este creador aún no ha publicado posts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextMuted,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                } else {
                    items(creatorPosts, key = { "pub_post_${it.id}" }) { post ->
                        CreatorPostCard(
                            post = post,
                            authorPhotoUrl = creator.photoUrl,
                            authorNameplate = resolvedPlate,
                            authorAvatarFrame = resolvedFrame,
                            isLiked = post.id in likedPostIds,
                            canDelete = false,
                            animate = animateEffects,
                            onToggleLike = { onToggleLikePost(post) },
                        )
                    }
                }
            } else {
                if (publishedApps.isEmpty()) {
                    item {
                        Text(
                            text = "Este creador aún no tiene APKs publicados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextMuted,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                } else {
                    items(publishedApps, key = { "pub_app_${it.id}" }) { app ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = VexSurface,
                            border = BorderStroke(0.8.dp, VexOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenApp(app) }
                                .testTag("public_profile_app_${app.id}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                AppIconBox(app = app, size = 50.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = VexTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "v${app.version} · ${app.category} · ${formatCompactCount(app.downloadCount)} dl",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                InstallButton(
                                    isInstalled = app.id in installedIds,
                                    progress = installProgress[app.id],
                                    onClick = { onInstallApp(app) },
                                    testTag = "public_profile_install_${app.id}",
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicStat(
    value: String,
    label: String,
    color: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = VexTextSecondary,
        )
    }
}
