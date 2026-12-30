package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserInstall
import com.example.data.VexApp
import com.example.ui.components.AppIconBox
import com.example.ui.components.HolidayCountdownRow
import com.example.ui.components.HolidaySnowAndLightsOverlay
import com.example.ui.components.InstallButton
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.components.rememberHolidayCountdown
import com.example.ui.theme.HolidayCrimson
import com.example.ui.theme.HolidayGold
import com.example.ui.theme.HolidayNight
import com.example.ui.theme.HolidayPine
import com.example.ui.theme.HolidaySnow
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary
import java.util.Locale

private enum class LeaderboardSort(val label: String) {
    DOWNLOADS("Descargas"),
    RATING("Valoradas"),
    TRENDING("Tendencia"),
}

private const val MIN_APPS_FOR_LIVE_LEADERBOARD = 3

@Composable
fun LeaderboardScreen(
    allApps: List<VexApp>,
    installs: List<UserInstall>,
    installProgress: Map<String, Float>,
    animateEffects: Boolean,
    onBack: () -> Unit,
    onOpenApp: (VexApp) -> Unit,
    onInstallApp: (VexApp) -> Unit,
    onPublishClick: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var sortMode by remember { mutableStateOf(LeaderboardSort.DOWNLOADS) }
    val countdown = rememberHolidayCountdown()
    val installedIds = remember(installs) { installs.map { it.appId }.toSet() }
    val isUnlocked = allApps.size >= MIN_APPS_FOR_LIVE_LEADERBOARD
    val progress = (allApps.size.toFloat() / MIN_APPS_FOR_LIVE_LEADERBOARD.toFloat()).coerceIn(0f, 1f)

    val rankedApps = remember(allApps, sortMode) {
        when (sortMode) {
            LeaderboardSort.DOWNLOADS -> allApps.sortedByDescending { it.downloadCount }
            LeaderboardSort.RATING -> allApps.sortedWith(
                compareByDescending<VexApp> { it.ratingAvg }.thenByDescending { it.reviewCount }
            )
            LeaderboardSort.TRENDING -> allApps.sortedByDescending {
                it.downloadCount * 1.5 + it.ratingAvg * 40.0 + it.reviewCount * 8.0
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(HolidayNight, VexObsidian, VexObsidian)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        HolidaySnowAndLightsOverlay(
            animate = animateEffects,
            showLights = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("leaderboard_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = HolidaySnow,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = HolidayGold,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tabla de Clasificación",
                        style = TextStyle(
                            brush = Brush.horizontalGradient(
                                listOf(Color.White, HolidayGold, NeonCyan)
                            ),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isUnlocked) "Actualización en tiempo real" else "Especial ${countdown.targetTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HolidayGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                LivePulseBadge(label = "EN VIVO", animate = animateEffects)
            }

            // Sort Tabs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                LeaderboardSort.entries.forEach { mode ->
                    val selected = mode == sortMode
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) HolidayGold else VexSurface.copy(alpha = 0.85f),
                        border = BorderStroke(0.9.dp, if (selected) HolidayGold else VexOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { sortMode = mode }
                            .testTag("leaderboard_tab_${mode.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                ),
                                color = if (selected) VexObsidian else VexTextSecondary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // Animated Christmas Countdown Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = HolidayNight.copy(alpha = 0.94f),
                        border = BorderStroke(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                listOf(HolidayCrimson, HolidayGold, HolidayPine)
                            ),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(18.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isUnlocked) HolidayPine.copy(alpha = 0.25f) else HolidayCrimson.copy(alpha = 0.22f),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isUnlocked) HolidayPine else HolidayCrimson.copy(alpha = 0.8f),
                                ),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = HolidayGold,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = if (isUnlocked) "Temporada activa" else "Próxima apertura · ${countdown.targetTitle}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = HolidaySnow,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }

                            HolidayCountdownRow(countdown = countdown, compact = false)

                            // Exact real-time clock + exact remaining minutes
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${countdown.currentClockLabel} · ${countdown.exactMinutesLabel}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = HolidayGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            // Prominent Prize & Participation Callout
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Black.copy(alpha = 0.36f),
                                border = BorderStroke(0.9.dp, HolidayGold.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = HolidayGold,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = if (isUnlocked) {
                                            "¡El podio está en vivo! Publica tu APK para competir por premios exclusivos, medallas y el puesto #1."
                                        } else {
                                            "¡Publica tu APK para participar por premios! El ranking se abre en tiempo real al llegar a $MIN_APPS_FOR_LIVE_LEADERBOARD APKs."
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = HolidaySnow.copy(alpha = 0.92f),
                                    )
                                }
                            }

                            if (!isUnlocked) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "APKs necesarios para abrir el ranking",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = HolidaySnow.copy(alpha = 0.85f),
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${allApps.size} / $MIN_APPS_FOR_LIVE_LEADERBOARD",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = HolidayGold,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = HolidayGold,
                                        trackColor = VexObsidian,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                    )
                                }
                            }
                            Button(
                                onClick = onPublishClick,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HolidayGold,
                                    contentColor = VexObsidian,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("leaderboard_publish_cta"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUnlocked) "Publicar mi APK y competir" else "Publicar mi APK para premios",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                // Podium Preview (real apps placed in order; open slots shown cleanly)
                item {
                    PodiumSection(
                        topApps = rankedApps.take(3),
                        onOpenApp = onOpenApp,
                    )
                }

                // Ranked List
                if (rankedApps.isNotEmpty()) {
                    item {
                        Text(
                            text = if (isUnlocked) "Clasificación completa" else "APKs participantes (${rankedApps.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = HolidaySnow,
                        )
                    }
                    val listApps = if (isUnlocked) rankedApps.drop(3) else rankedApps
                    itemsIndexed(listApps, key = { _, app -> "rank_${app.id}" }) { index, app ->
                        val rank = if (isUnlocked) index + 4 else index + 1
                        RankedAppRow(
                            rank = rank,
                            app = app,
                            isInstalled = app.id in installedIds,
                            progress = installProgress[app.id],
                            onClick = { onOpenApp(app) },
                            onInstall = { onInstallApp(app) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumSection(
    topApps: List<VexApp>,
    onOpenApp: (VexApp) -> Unit,
) {
    val first = topApps.getOrNull(0)
    val second = topApps.getOrNull(1)
    val third = topApps.getOrNull(2)

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        PodiumSlot(
            rank = 2,
            app = second,
            accent = Color(0xFFD0DCEB),
            heightDp = 128,
            onClick = { second?.let(onOpenApp) },
            modifier = Modifier.weight(1f),
        )
        PodiumSlot(
            rank = 1,
            app = first,
            accent = HolidayGold,
            heightDp = 152,
            onClick = { first?.let(onOpenApp) },
            modifier = Modifier.weight(1.12f),
        )
        PodiumSlot(
            rank = 3,
            app = third,
            accent = Color(0xFFD8925A),
            heightDp = 116,
            onClick = { third?.let(onOpenApp) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PodiumSlot(
    rank: Int,
    app: VexApp?,
    accent: Color,
    heightDp: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VexSurface,
        border = BorderStroke(
            width = if (rank == 1) 1.4.dp else 0.9.dp,
            color = accent.copy(alpha = if (app != null) 0.85f else 0.35f),
        ),
        modifier = modifier
            .height(heightDp.dp)
            .clip(RoundedCornerShape(18.dp))
            .then(if (app != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (app != null) {
                AppIconBox(app = app, size = if (rank == 1) 46.dp else 38.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = app.title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = VexTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${formatCompactCount(app.downloadCount)} dl",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    softWrap = false,
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(if (rank == 1) 42.dp else 36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VexSurfaceHigh),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Puesto disponible",
                        tint = VexTextMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Disponible",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextMuted,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun RankedAppRow(
    rank: Int,
    app: VexApp,
    isInstalled: Boolean,
    progress: Float?,
    onClick: () -> Unit,
    onInstall: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("leaderboard_row_${app.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = HolidayGold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.width(30.dp),
            )
            AppIconBox(app = app, size = 44.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = VexTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(13.dp))
                        Text(
                            text = formatCompactCount(app.downloadCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextSecondary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(13.dp))
                        Text(
                            text = if (app.ratingAvg > 0) String.format(Locale.US, "%.1f", app.ratingAvg) else "Nuevo",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextSecondary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            InstallButton(
                isInstalled = isInstalled,
                progress = progress,
                onClick = onInstall,
                testTag = "leaderboard_install_${app.id}",
            )
        }
    }
}
