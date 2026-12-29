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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.VexApp
import com.example.ui.components.AppIconBox
import com.example.ui.components.InstallButton
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary

/**
 * Tab 4 (Guardados): Clean matte list of liked/saved APKs and installed APKs.
 */
@Composable
fun ActivityScreen(
    communityAppsState: UiState<List<VexApp>>,
    localCommunityApps: List<VexApp>,
    likedAppIds: Set<String>,
    installs: List<UserInstall>,
    installProgress: Map<String, Float>,
    onOpenApp: (VexApp) -> Unit,
    onInstallApp: (VexApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Guardados, 1 = Instalados
    val installedIds = remember(installs) { installs.map { it.appId }.toSet() }
    val cloudApps = (communityAppsState as? UiState.Success)?.data.orEmpty()
    val allApps = remember(cloudApps, localCommunityApps) {
        (localCommunityApps + cloudApps + OfficialCatalog.featuredApps).distinctBy { it.id }
    }
    val savedApps = remember(allApps, likedAppIds) {
        allApps.filter { it.id in likedAppIds }
    }
    val installedApps = remember(allApps, installedIds) {
        allApps.filter { it.id in installedIds }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Guardados",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = VexTextPrimary,
                )
                Text(
                    text = "Tus APKs favoritos e historial de descargas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VexTextSecondary,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Favoritos (${savedApps.size})", "Instalados (${installs.size})").forEachIndexed { idx, label ->
                    val selected = selectedSection == idx
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSection = idx },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                ),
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
                        modifier = Modifier.testTag("saved_filter_$idx"),
                    )
                }
            }
        }

        if (selectedSection == 0) {
            if (savedApps.isEmpty()) {
                item {
                    EmptySavedCard(
                        icon = Icons.Outlined.BookmarkBorder,
                        title = "Aún no tienes favoritos",
                        subtitle = "Toca el ícono de corazón en cualquier APK del feed para guardarlo aquí.",
                    )
                }
            } else {
                items(savedApps, key = { "saved_${it.id}" }) { app ->
                    CompactAppRow(
                        app = app,
                        isInstalled = app.id in installedIds,
                        progress = installProgress[app.id],
                        onClick = { onOpenApp(app) },
                        onInstall = { onInstallApp(app) },
                    )
                }
            }
        } else {
            if (installs.isEmpty()) {
                item {
                    EmptySavedCard(
                        icon = Icons.Outlined.DownloadDone,
                        title = "Sin descargas aún",
                        subtitle = "Pulsa 'Obtener' en cualquier app para verla aquí.",
                    )
                }
            } else if (installedApps.isNotEmpty()) {
                items(installedApps, key = { "inst_${it.id}" }) { app ->
                    CompactAppRow(
                        app = app,
                        isInstalled = true,
                        progress = installProgress[app.id],
                        onClick = { onOpenApp(app) },
                        onInstall = { onInstallApp(app) },
                    )
                }
            } else {
                items(installs, key = { it.appId }) { record ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VexSurface,
                        border = BorderStroke(0.8.dp, VexOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DownloadDone,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.appTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = VexTextPrimary,
                                )
                                Text(
                                    text = "v${record.version}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexTextMuted,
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
private fun CompactAppRow(
    app: VexApp,
    isInstalled: Boolean,
    progress: Float?,
    onClick: () -> Unit,
    onInstall: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${app.authorName} · v${app.version}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            InstallButton(
                isInstalled = isInstalled,
                progress = progress,
                onClick = onInstall,
                testTag = "saved_install_${app.id}",
            )
        }
    }
}

@Composable
private fun EmptySavedCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VexTextMuted,
                modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = VexTextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = VexTextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
