package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.APP_CATEGORIES
import com.example.data.AppReview
import com.example.data.ImageUtils
import com.example.data.OfficialCatalog
import com.example.data.StreakLevel
import com.example.data.UiState
import com.example.data.UserInstall
import com.example.data.UserProfile
import com.example.data.VexApp
import com.example.data.VexAvatarFrame
import com.example.data.VexBadge
import com.example.data.VexNameplate
import com.example.data.VexSettingsState
import com.example.data.detectDownloadSource
import com.example.data.resolvePresetBanner
import com.example.data.showcaseAvatarFrameForAuthor
import com.example.data.showcaseNameplateForAuthor
import androidx.compose.material.icons.rounded.Campaign
import com.example.data.StoreAnnouncement
import com.example.ui.components.AppFeedCard
import com.example.ui.components.AppIconBox
import com.example.ui.components.BadgeListRow
import com.example.ui.components.FramedAvatar
import com.example.ui.components.HolidayLeaderboardTeaserCard
import com.example.ui.components.HolidaySeasonMessageCard
import com.example.ui.components.InstallButton
import com.example.ui.components.InviteFriendsCard
import com.example.ui.components.StreakFlameIcon
import com.example.ui.components.StreakPill
import com.example.ui.components.UpcomingUpdatesCalendarCard
import com.example.ui.components.VexCoinsPill
import com.example.ui.components.VexLogoMark
import com.example.ui.components.formatCompactCount
import com.example.ui.components.rememberIsChristmasSeason
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.FounderOrange
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexOutlineBright
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary

private enum class HomeSort(val label: String) {
    RECENT("Recientes"),
    DOWNLOADS("Descargas"),
    TOP("Top"),
}

@Composable
fun HomeScreen(
    profile: UserProfile?,
    isGuest: Boolean,
    settings: VexSettingsState,
    communityAppsState: UiState<List<VexApp>>,
    localCommunityApps: List<VexApp>,
    installs: List<UserInstall>,
    likedAppIds: Set<String>,
    installProgress: Map<String, Float>,
    officialReviews: Map<String, List<AppReview>>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onOpenApp: (VexApp) -> Unit,
    onInstallApp: (VexApp) -> Unit,
    onLikeClick: (VexApp) -> Unit,
    onCreatorClick: (userId: String, name: String, badges: List<String>, photoBase64: String) -> Unit,
    onClaimDailyReward: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignInClick: () -> Unit,
    onProfileClick: () -> Unit,
    currentUserId: String = "",
    creatorNameplates: Map<String, String> = emptyMap(),
    creatorAvatarFrames: Map<String, String> = emptyMap(),
    onStreakClick: () -> Unit = {},
    onLeaderboardClick: () -> Unit = {},
    onClaimNewYearBadge: () -> Unit = {},
    onInviteFriends: () -> Unit = {},
    onPreviewFarewell: () -> Unit = {},
    announcement: StoreAnnouncement? = null,
    modifier: Modifier = Modifier,
) {
    val isChristmasSeason = rememberIsChristmasSeason()
    var selectedSort by remember { mutableStateOf(HomeSort.RECENT) }
    val installedIds = remember(installs) { installs.map { it.appId }.toSet() }
    val cloudApps = (communityAppsState as? UiState.Success)?.data.orEmpty()
    val allApps = remember(cloudApps, localCommunityApps) {
        (localCommunityApps + cloudApps + OfficialCatalog.featuredApps).distinctBy { it.id }
    }
    val trendingApps = remember(allApps) {
        allApps.filter { it.featured }.ifEmpty { allApps.take(3) }
    }
    val filteredApps = remember(allApps, selectedCategory, selectedSort, likedAppIds) {
        val byCategory = if (selectedCategory == "Todas") allApps
        else allApps.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        when (selectedSort) {
            HomeSort.RECENT -> byCategory.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            HomeSort.DOWNLOADS -> byCategory.sortedByDescending { it.downloadCount }
            HomeSort.TOP -> byCategory.sortedByDescending { app ->
                val baseLikes = OfficialCatalog.showcaseMeta[app.id]?.baseLikes ?: 0L
                val likeBonus = if (app.id in likedAppIds) 1L else 0L
                app.ratingAvg * 100.0 + (baseLikes + likeBonus) * 5.0 + app.downloadCount * 0.1
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        // Minimalist Top Bar adapted cleanly for compact phones (360dp+)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    VexLogoMark(size = 32.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VexLink",
                        style = TextStyle(
                            brush = Brush.horizontalGradient(
                                listOf(Color.White, NeonCyan, FounderGoldBright)
                            ),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.4).sp,
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    StreakPill(
                        streakDays = settings.streakDays,
                        animate = settings.effectiveAnimations,
                        onClick = onStreakClick,
                    )
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("home_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Buscar APKs",
                            tint = VexTextSecondary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.testTag("home_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Ajustes",
                            tint = VexTextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (isGuest) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VexSurfaceHigh,
                            border = BorderStroke(0.8.dp, VexOutlineBright),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onSignInClick)
                                .testTag("home_sign_in_button"),
                        ) {
                            Text(
                                text = "Entrar",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = VexTextPrimary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            )
                        }
                    } else {
                        FramedAvatar(
                            name = profile?.displayName ?: "V",
                            photoBase64 = profile?.photoBase64.orEmpty(),
                            photoUrl = profile?.photoUrl.orEmpty(),
                            frame = VexAvatarFrame.fromKey(settings.equippedAvatarFrameKey),
                            size = 34.dp,
                            modifier = Modifier
                                .clickable(onClick = onProfileClick)
                                .testTag("home_profile_avatar"),
                        )
                    }
                }
            }
        }

        // Live Founder Announcement Banner (when active)
        if (announcement != null && announcement.active && announcement.message.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexSurface,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(FounderGoldBright.copy(alpha = 0.7f), NeonCyan.copy(alpha = 0.55f))
                        ),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_founder_announcement"),
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(FounderGoldBright.copy(alpha = 0.16f)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = "Anuncio oficial",
                                tint = FounderGoldBright,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            if (announcement.title.isNotBlank()) {
                                Text(
                                    text = announcement.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = FounderGoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = announcement.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = VexTextPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Upcoming Updates Roadmap Calendar at the top of Home
        item {
            UpcomingUpdatesCalendarCard(animate = settings.effectiveAnimations)
        }

        // Date-aware Festive Greeting (Dec 30-31 -> auto switches to New Year blessing Jan 1 00:00)
        item {
            HolidaySeasonMessageCard(
                animate = settings.effectiveAnimations,
                hasClaimedNewYearBadge = VexBadge.FIN_DE_ANO_2026.key in settings.unlockedBadgeKeys,
                onClaimNewYearBadge = onClaimNewYearBadge,
                onPreviewFarewell = onPreviewFarewell,
            )
        }

        // Festive Christmas Countdown + Top APKs Leaderboard Teaser
        item {
            HolidayLeaderboardTeaserCard(
                appCount = allApps.size,
                minRequired = 3,
                animate = settings.effectiveAnimations,
                onClick = onLeaderboardClick,
            )
        }

        // Invite Friends & Share APKs card (Christmas-decorated button until Dec 31 12 AM)
        item {
            InviteFriendsCard(
                publicId = profile?.resolvedPublicId.orEmpty(),
                animate = settings.effectiveAnimations,
                isChristmasSeason = isChristmasSeason,
                onInviteClick = onInviteFriends,
            )
        }

        // Daily Welcome / Check-in Reward Card (compact & animated, collapses quietly when claimed)
        item {
            DailyRewardCard(
                settings = settings,
                onClaim = onClaimDailyReward,
                onStreakClick = onStreakClick,
            )
        }

        // Clean Featured Carousel
        if (!settings.effectiveCompactFeed && trendingApps.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Destacadas",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = VexTextPrimary,
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(trendingApps, key = { "trend_${it.id}" }) { app ->
                            val customBannerBmp = remember(app.bannerBase64) {
                                if (app.bannerBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(app.bannerBase64)?.asImageBitmap() else null
                            }
                            val bannerRes = remember(app.presetBannerKey) {
                                resolvePresetBanner(app.presetBannerKey) ?: R.drawable.img_auth_hero
                            }
                            val previewPainter = if (LocalInspectionMode.current) painterResource(bannerRes) else null
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VexSurface,
                                border = BorderStroke(0.8.dp, VexOutline),
                                modifier = Modifier
                                    .width(276.dp)
                                    .height(132.dp)
                                    .clickable { onOpenApp(app) }
                                    .testTag("trending_card_${app.id}"),
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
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
                                                    colors = listOf(
                                                        VexObsidian.copy(alpha = 0.25f),
                                                        VexObsidian.copy(alpha = 0.92f),
                                                    )
                                                )
                                            )
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                    ) {
                                        AppIconBox(app = app, size = 44.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = VexTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${app.authorName} · ${formatCompactCount(app.downloadCount)} dl",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Calm Category Filter Row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(APP_CATEGORIES) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        label = {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = VexSurface,
                            labelColor = VexTextSecondary,
                            selectedContainerColor = VexTextPrimary,
                            selectedLabelColor = VexObsidian,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = VexOutline,
                            selectedBorderColor = VexTextPrimary,
                        ),
                        modifier = Modifier.testTag("category_chip_$category"),
                    )
                }
            }
        }

        // Clean Feed Section Header + Sort Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (selectedCategory == "Todas") "Novedades" else selectedCategory,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = VexTextPrimary,
                    )
                    Text(
                        text = "${filteredApps.size} ${if (filteredApps.size == 1) "app" else "apps"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = VexTextMuted,
                    )
                }
                if (filteredApps.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HomeSort.entries.forEach { sort ->
                            val selected = sort == selectedSort
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSort = sort },
                                label = {
                                    Text(
                                        text = sort.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                shape = RoundedCornerShape(999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = VexSurface,
                                    labelColor = VexTextSecondary,
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.16f),
                                    selectedLabelColor = NeonCyan,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = VexOutline,
                                    selectedBorderColor = NeonCyan.copy(alpha = 0.55f),
                                ),
                                modifier = Modifier.testTag("home_sort_${sort.name.lowercase()}"),
                            )
                        }
                    }
                }
            }
        }

        // Feed Cards (Full store cards or Compact list rows depending on user Setting!)
        items(filteredApps, key = { it.id }) { app ->
            val reviewCountDisplay = if (app.official) {
                officialReviews[app.id]?.size?.toLong() ?: app.reviewCount
            } else {
                app.reviewCount
            }
            val baseLikes = OfficialCatalog.showcaseMeta[app.id]?.baseLikes ?: 0L
            val isLiked = app.id in likedAppIds
            val displayLikes = baseLikes + (if (isLiked) 1L else 0L)

            if (settings.effectiveCompactFeed) {
                val resolvedNameplate = when {
                    app.authorId == currentUserId -> VexNameplate.fromKey(settings.equippedNameplateKey)
                    creatorNameplates.containsKey(app.authorId) -> VexNameplate.fromKey(creatorNameplates[app.authorId].orEmpty())
                    else -> showcaseNameplateForAuthor(app.authorId)
                }
                val resolvedFrame = when {
                    app.authorId == currentUserId -> VexAvatarFrame.fromKey(settings.equippedAvatarFrameKey)
                    creatorAvatarFrames.containsKey(app.authorId) -> VexAvatarFrame.fromKey(creatorAvatarFrames[app.authorId].orEmpty())
                    else -> showcaseAvatarFrameForAuthor(app.authorId)
                }
                CompactFeedCard(
                    app = app,
                    isInstalled = app.id in installedIds,
                    progress = installProgress[app.id],
                    animateBadges = settings.effectiveAnimations,
                    authorNameplate = resolvedNameplate,
                    authorAvatarFrame = resolvedFrame,
                    onClick = { onOpenApp(app) },
                    onInstall = { onInstallApp(app) },
                    onCreatorClick = {
                        onCreatorClick(app.authorId, app.authorName, app.authorBadges, app.authorPhotoBase64)
                    },
                )
            } else {
                val resolvedNameplate = when {
                    app.authorId == currentUserId -> VexNameplate.fromKey(settings.equippedNameplateKey)
                    creatorNameplates.containsKey(app.authorId) -> VexNameplate.fromKey(creatorNameplates[app.authorId].orEmpty())
                    else -> showcaseNameplateForAuthor(app.authorId)
                }
                val resolvedFrame = when {
                    app.authorId == currentUserId -> VexAvatarFrame.fromKey(settings.equippedAvatarFrameKey)
                    creatorAvatarFrames.containsKey(app.authorId) -> VexAvatarFrame.fromKey(creatorAvatarFrames[app.authorId].orEmpty())
                    else -> showcaseAvatarFrameForAuthor(app.authorId)
                }
                AppFeedCard(
                    app = app,
                    isInstalled = app.id in installedIds,
                    isLiked = isLiked,
                    likeCount = displayLikes,
                    installProgress = installProgress[app.id],
                    reviewCountDisplay = reviewCountDisplay,
                    animateBadges = settings.effectiveAnimations,
                    authorNameplate = resolvedNameplate,
                    authorAvatarFrame = resolvedFrame,
                    onCardClick = { onOpenApp(app) },
                    onInstallClick = { onInstallApp(app) },
                    onLikeClick = { onLikeClick(app) },
                    onCreatorClick = {
                        onCreatorClick(app.authorId, app.authorName, app.authorBadges, app.authorPhotoBase64)
                    },
                )
            }
        }

        if (filteredApps.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_empty_state"),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = NeonCyan.copy(alpha = 0.85f),
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = if (selectedCategory == "Todas") {
                                "Sin APKs por ahora"
                            } else {
                                "Nada en $selectedCategory todavía"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Aquí solo aparecen apps reales de la comunidad. ¡Sé el primero en publicar con el botón +!",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // Quiet creator prompt footer
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VexSurface,
                border = BorderStroke(0.8.dp, VexOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(18.dp),
                ) {
                    Text(
                        text = "¿Creaste una app?",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = VexTextPrimary,
                    )
                    Text(
                        text = "Toca el botón + abajo para subir tu .apk directo o compartir un enlace de MediaFire, Drive o MEGA.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VexTextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyRewardCard(
    settings: VexSettingsState,
    onClaim: () -> Unit,
    onStreakClick: () -> Unit = {},
) {
    val nextXp = 50 + (settings.streakDays.coerceAtMost(6) * 25)
    val nextCoins = 60 + (settings.streakDays.coerceAtMost(6) * 15)
    val scale by animateFloatAsState(
        targetValue = if (settings.claimedToday) 1f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "reward_scale",
    )

    AnimatedVisibility(visible = !settings.claimedToday) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = VexSurface,
            border = BorderStroke(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    listOf(FounderGoldBright.copy(alpha = 0.45f), FounderOrange.copy(alpha = 0.35f))
                ),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .testTag("daily_reward_card"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FounderGoldBright.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "Recompensa diaria",
                            tint = FounderGoldBright,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Recompensa · +$nextXp XP · +$nextCoins VX",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onStreakClick),
                        ) {
                            StreakFlameIcon(
                                level = StreakLevel.forDays(settings.streakDays),
                                size = 16.dp,
                                animate = settings.effectiveAnimations,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (settings.streakDays > 0) "Racha ${settings.streakDays}d · Nivel ${StreakLevel.forDays(settings.streakDays).level}" else "Inicia tu racha hoy",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexTextSecondary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onClaim,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FounderGoldBright,
                        contentColor = VexObsidian,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("claim_daily_reward_button"),
                ) {
                    Text(
                        text = "Reclamar",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }

    // Quiet single-line confirmation strip once claimed today
    AnimatedVisibility(visible = settings.claimedToday) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(VexSurface)
                .clickable(onClick = onStreakClick)
                .padding(horizontal = 14.dp, vertical = 9.dp),
        ) {
            StreakFlameIcon(
                level = StreakLevel.forDays(settings.streakDays),
                size = 20.dp,
                animate = settings.effectiveAnimations,
            )
            Text(
                text = "Racha ${settings.streakDays}d · ${StreakLevel.forDays(settings.streakDays).title} · ${com.example.data.formatXpLabel(settings.totalXp)}",
                style = MaterialTheme.typography.labelSmall,
                color = VexTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            VexCoinsPill(coins = settings.vexCoins)
        }
    }
}

@Composable
private fun CompactFeedCard(
    app: VexApp,
    isInstalled: Boolean,
    progress: Float?,
    animateBadges: Boolean,
    authorNameplate: VexNameplate = VexNameplate.NONE,
    authorAvatarFrame: VexAvatarFrame = VexAvatarFrame.NONE,
    onClick: () -> Unit,
    onInstall: () -> Unit,
    onCreatorClick: () -> Unit,
) {
    val source = remember(app.apkUrl, app.apkFileName) {
        detectDownloadSource(app.apkUrl, app.apkFileName)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("compact_app_card_${app.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp),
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
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onCreatorClick),
                ) {
                    FramedAvatar(
                        name = app.authorName,
                        photoBase64 = app.authorPhotoBase64,
                        photoUrl = "",
                        frame = authorAvatarFrame,
                        size = 20.dp,
                    )
                    com.example.ui.components.NameplateFrame(
                        nameplate = authorNameplate,
                        animate = animateBadges,
                        compact = true,
                    ) {
                        Text(
                            text = "${app.authorName} · ${source.platformName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BadgeListRow(badgeKeys = app.authorBadges, maxVisible = 1, compact = true, animate = animateBadges)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            InstallButton(
                isInstalled = isInstalled,
                progress = progress,
                onClick = onInstall,
                testTag = "compact_install_${app.id}",
            )
        }
    }
}
