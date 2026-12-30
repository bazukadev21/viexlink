package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OfficialCatalog
import com.example.data.UiState
import com.example.data.UserInstall
import com.example.data.UserProfile
import com.example.data.VexApp
import com.example.data.VexAvatarFrame
import com.example.data.VexNameplate
import com.example.data.showcaseAvatarFrameForAuthor
import com.example.data.showcaseNameplateForAuthor
import com.example.ui.components.AppIconBox
import com.example.ui.components.BadgeListRow
import com.example.ui.components.FramedAvatar
import com.example.ui.components.InstallButton
import com.example.ui.components.NameplateFrame
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceGlass
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary

@Composable
fun ExploreScreen(
    creatorsState: UiState<List<UserProfile>>,
    communityAppsState: UiState<List<VexApp>>,
    localCommunityApps: List<VexApp>,
    installs: List<UserInstall>,
    installProgress: Map<String, Float>,
    onOpenApp: (VexApp) -> Unit,
    onInstallApp: (VexApp) -> Unit,
    onCreatorClick: (userId: String, name: String, badges: List<String>, photoBase64: String) -> Unit,
    onOpenApkStudio: () -> Unit,
    currentUserId: String = "",
    creatorNameplates: Map<String, String> = emptyMap(),
    creatorAvatarFrames: Map<String, String> = emptyMap(),
    myNameplate: VexNameplate = VexNameplate.NONE,
    myAvatarFrame: VexAvatarFrame = VexAvatarFrame.NONE,
    animateBadges: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var sortPopular by remember { mutableStateOf(false) }
    val installedIds = remember(installs) { installs.map { it.appId }.toSet() }
    val cloudCreators = (creatorsState as? UiState.Success)?.data.orEmpty()
    val allCreators = remember(cloudCreators) {
        (cloudCreators + OfficialCatalog.creators).distinctBy { it.userId }
    }
    val cloudApps = (communityAppsState as? UiState.Success)?.data.orEmpty()
    val allApps = remember(cloudApps, localCommunityApps) {
        (localCommunityApps + cloudApps + OfficialCatalog.featuredApps).distinctBy { it.id }
    }

    val matchedCreators = remember(allCreators, query) {
        val q = query.trim().lowercase().removePrefix("#")
        if (q.isEmpty()) emptyList()
        else allCreators.filter {
            it.resolvedPublicId.lowercase().contains(q) ||
                it.displayName.lowercase().contains(q) ||
                it.userId.lowercase().contains(q)
        }
    }

    val results = remember(allApps, query, sortPopular) {
        val q = query.trim().lowercase()
        val matched = if (q.isEmpty()) allApps
        else allApps.filter {
            it.title.lowercase().contains(q) ||
                it.category.lowercase().contains(q) ||
                it.authorName.lowercase().contains(q) ||
                it.description.lowercase().contains(q)
        }
        if (sortPopular) matched.sortedByDescending { it.downloadCount } else matched
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Explorar",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${allCreators.size} creadores · ${allApps.size} APKs disponibles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VexTextSecondary,
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar app, creador o ID (VX-...)...", color = VexTextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCyan) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda", tint = VexTextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = VexSurfaceGlass,
                    unfocusedContainerColor = VexSurfaceGlass,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = VexOutline,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = NeonCyan,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explore_search_input"),
            )
        }

        // Instant matching creator profiles when searching by name or VX- ID
        if (matchedCreators.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Perfiles encontrados (${matchedCreators.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = NeonCyan,
                    )
                    matchedCreators.take(5).forEach { creator ->
                        val resolvedFrame = when {
                            creator.userId == currentUserId -> myAvatarFrame
                            creator.avatarFrameKey.isNotBlank() && creator.avatarFrameKey != VexAvatarFrame.NONE.key ->
                                VexAvatarFrame.fromKey(creator.avatarFrameKey)
                            creatorAvatarFrames.containsKey(creator.userId) ->
                                VexAvatarFrame.fromKey(creatorAvatarFrames[creator.userId].orEmpty())
                            else -> showcaseAvatarFrameForAuthor(creator.userId)
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = VexSurface,
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCreatorClick(creator.userId, creator.displayName, creator.badges, creator.photoBase64)
                                }
                                .testTag("explore_search_creator_${creator.userId}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                FramedAvatar(
                                    name = creator.displayName,
                                    photoBase64 = creator.photoBase64,
                                    photoUrl = creator.photoUrl,
                                    frame = resolvedFrame,
                                    size = 44.dp,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = creator.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VexTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "ID: ${creator.resolvedPublicId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan,
                                    )
                                }
                                BadgeListRow(
                                    badgeKeys = creator.badges,
                                    maxVisible = 1,
                                    compact = true,
                                    animate = animateBadges,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Banner -> VexLink APK Studio (AI Converter)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VexSurface,
                border = BorderStroke(
                    width = 1.dp,
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(NeonCyan.copy(alpha = 0.7f), NeonViolet.copy(alpha = 0.7f))
                    ),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenApkStudio)
                    .testTag("explore_apk_studio_banner"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(28.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VexLink APK Studio · IA ✨",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                        )
                        Text(
                            text = "Convierte tu web, ZIP o HTML a un paquete listo para GitHub Actions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                        )
                    }
                    Text(
                        text = "Abrir",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = NeonCyan,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Top 7 Creators Showcase
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Creadores",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (allCreators.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = VexSurface,
                        border = BorderStroke(0.8.dp, VexOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explore_creators_empty"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = NeonCyan.copy(alpha = 0.85f),
                                modifier = Modifier.size(26.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Comunidad real, sin bots",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = VexTextPrimary,
                                )
                                Text(
                                    text = "Los creadores aparecerán aquí cuando se unan y publiquen su perfil.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextSecondary,
                                )
                            }
                        }
                    }
                } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(allCreators, key = { it.userId }) { creator ->
                        val resolvedPlate = when {
                            creator.userId == currentUserId -> myNameplate
                            creator.nameplateKey.isNotBlank() && creator.nameplateKey != VexNameplate.NONE.key ->
                                VexNameplate.fromKey(creator.nameplateKey)
                            creatorNameplates.containsKey(creator.userId) ->
                                VexNameplate.fromKey(creatorNameplates[creator.userId].orEmpty())
                            else -> showcaseNameplateForAuthor(creator.userId)
                        }
                        val resolvedFrame = when {
                            creator.userId == currentUserId -> myAvatarFrame
                            creator.avatarFrameKey.isNotBlank() && creator.avatarFrameKey != VexAvatarFrame.NONE.key ->
                                VexAvatarFrame.fromKey(creator.avatarFrameKey)
                            creatorAvatarFrames.containsKey(creator.userId) ->
                                VexAvatarFrame.fromKey(creatorAvatarFrames[creator.userId].orEmpty())
                            else -> showcaseAvatarFrameForAuthor(creator.userId)
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = VexSurface,
                            border = BorderStroke(0.8.dp, VexOutline),
                            modifier = Modifier
                                .width(172.dp)
                                .clickable {
                                    onCreatorClick(creator.userId, creator.displayName, creator.badges, creator.photoBase64)
                                }
                                .testTag("explore_creator_${creator.userId}"),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp),
                            ) {
                                FramedAvatar(
                                    name = creator.displayName,
                                    photoBase64 = creator.photoBase64,
                                    photoUrl = creator.photoUrl,
                                    frame = resolvedFrame,
                                    size = 56.dp,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                NameplateFrame(
                                    nameplate = resolvedPlate,
                                    animate = animateBadges,
                                    compact = true,
                                ) {
                                    Text(
                                        text = creator.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                BadgeListRow(
                                    badgeKeys = creator.badges,
                                    maxVisible = 1,
                                    compact = true,
                                    animate = animateBadges,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = creator.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${creator.publishedCount} APKs · ${formatCompactCount(creator.downloadsCount)} dl",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                )
                            }
                        }
                    }
                }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (query.isBlank()) "Catálogo (${results.size})" else "Resultados (${results.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !sortPopular,
                        onClick = { sortPopular = false },
                        label = {
                            Text(
                                text = "Recientes",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (!sortPopular) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                maxLines = 1,
                                softWrap = false,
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
                            selected = !sortPopular,
                            borderColor = VexOutline,
                            selectedBorderColor = VexTextPrimary,
                        ),
                        modifier = Modifier.testTag("explore_sort_recent"),
                    )
                    FilterChip(
                        selected = sortPopular,
                        onClick = { sortPopular = true },
                        label = {
                            Text(
                                text = "Populares",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (sortPopular) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                maxLines = 1,
                                softWrap = false,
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
                            selected = sortPopular,
                            borderColor = VexOutline,
                            selectedBorderColor = VexTextPrimary,
                        ),
                        modifier = Modifier.testTag("explore_sort_popular"),
                    )
                }
            }
        }

        if (results.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (query.isBlank()) {
                            "Aún no hay APKs publicados en la comunidad. ¡Sé el primero en subir el tuyo!"
                        } else {
                            "No se encontraron APKs para \"$query\"."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = VexTextSecondary,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(results, key = { it.id }) { app ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenApp(app) }
                        .testTag("explore_item_${app.id}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        AppIconBox(app = app, size = 56.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.clickable {
                                    onCreatorClick(app.authorId, app.authorName, app.authorBadges, app.authorPhotoBase64)
                                },
                            ) {
                                Text(
                                    text = "${app.authorName} · ${app.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                BadgeListRow(
                                    badgeKeys = app.authorBadges,
                                    maxVisible = 1,
                                    compact = true,
                                    animate = animateBadges,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(shape = RoundedCornerShape(6.dp), color = VexSurfaceHigh) {
                                    Text(
                                        text = "v${app.version}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = if (app.ratingAvg > 0) String.format(java.util.Locale.US, "%.1f", app.ratingAvg) else "Nuevo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Icon(Icons.Rounded.Shield, contentDescription = "Verificado IA", tint = NeonEmerald, modifier = Modifier.size(13.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        InstallButton(
                            isInstalled = app.id in installedIds,
                            progress = installProgress[app.id],
                            onClick = { onInstallApp(app) },
                            testTag = "explore_install_${app.id}",
                        )
                    }
                }
            }
        }
    }
}
