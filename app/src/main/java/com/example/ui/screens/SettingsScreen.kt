package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.AppReleaseInfo
import com.example.data.VexSettingsState
import com.example.data.formatXpLabel
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.VexLogoMark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.theme.FounderGoldBright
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
 * Functional matte-dark settings screen backed by VexPreferences.
 */
@Composable
fun SettingsScreen(
    settings: VexSettingsState,
    isFounderVerified: Boolean = false,
    latestRelease: AppReleaseInfo? = null,
    isCheckingUpdates: Boolean = false,
    updateStatusMessage: String? = null,
    lastLiveSyncMillis: Long = 0L,
    onBack: () -> Unit,
    onOpenFounderPanel: () -> Unit = {},
    onToggleCompactFeed: (Boolean) -> Unit,
    onToggleAutoOpenLinks: (Boolean) -> Unit,
    onToggleAnimations: (Boolean) -> Unit,
    onToggleEdgeLights: (Boolean) -> Unit = {},
    onToggleLowEndMode: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit = {},
    onResetPreferences: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    var confirmReset by remember { mutableStateOf(false) }
    val release = latestRelease
    val hasUpdate = release != null && release.versionCode > BuildConfig.VERSION_CODE
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Minimal Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = VexTextPrimary,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Ajustes",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = VexTextPrimary,
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.weight(1f),
        ) {
            // Branding / About Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        VexLogoMark(size = 48.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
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
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE}) · Tienda de APKs & creadores",
                                style = MaterialTheme.typography.bodySmall,
                                color = VexTextSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VexSurfaceHigh,
                            border = BorderStroke(0.7.dp, VexOutline),
                        ) {
                            Text(
                                text = formatXpLabel(settings.totalXp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (settings.hasUnlimitedXp) FounderGoldBright else NeonCyan,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Exclusive Founder Command Center (strictly visible ONLY to verified bazukadev21@gmail.com)
            if (isFounderVerified) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VexSurface,
                        border = BorderStroke(
                            width = 1.3.dp,
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(FounderGoldBright, androidx.compose.ui.graphics.Color(0xFFFF00E5), NeonCyan)
                            ),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenFounderPanel)
                            .testTag("settings_open_founder_panel"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = "Panel de Fundador",
                                tint = FounderGoldBright,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Panel de Fundador",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = FounderGoldBright,
                                )
                                Text(
                                    text = "Tu badge exclusivo, efecto cósmico, dar badges y suspender cuentas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextSecondary,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Abrir",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = NeonCyan,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            // Preferences Group
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Preferencias",
                        style = MaterialTheme.typography.labelLarge,
                        color = VexTextMuted,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VexSurface,
                        border = BorderStroke(0.8.dp, VexOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            SettingSwitchRow(
                                icon = Icons.Outlined.ViewAgenda,
                                title = "Vista compacta del feed",
                                subtitle = "Muestra más APKs por pantalla sin capturas grandes",
                                checked = settings.compactFeed,
                                onCheckedChange = onToggleCompactFeed,
                                testTag = "setting_compact_feed",
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = VexOutline, modifier = Modifier.padding(horizontal = 16.dp))
                            SettingSwitchRow(
                                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                                title = "Abrir enlaces automáticamente",
                                subtitle = "Abre MediaFire, Drive o MEGA al completar la descarga",
                                checked = settings.autoOpenLinks,
                                onCheckedChange = onToggleAutoOpenLinks,
                                testTag = "setting_auto_open_links",
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = VexOutline, modifier = Modifier.padding(horizontal = 16.dp))
                            SettingSwitchRow(
                                icon = Icons.Outlined.Animation,
                                title = "Animaciones en badges",
                                subtitle = "Brillo sutil en insignias verificadas y FOUNDER / CEO",
                                checked = settings.enableAnimations,
                                onCheckedChange = onToggleAnimations,
                                testTag = "setting_animations",
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = VexOutline, modifier = Modifier.padding(horizontal = 16.dp))
                            SettingSwitchRow(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "Luces LED en los bordes",
                                subtitle = "Tira LED RGB animada en los bordes (apagada por defecto)",
                                checked = settings.edgeLightsEnabled,
                                onCheckedChange = onToggleEdgeLights,
                                testTag = "setting_edge_lights",
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = VexOutline, modifier = Modifier.padding(horizontal = 16.dp))
                            SettingSwitchRow(
                                icon = Icons.Outlined.Notifications,
                                title = "Avisos de nuevos APKs",
                                subtitle = "Recibe alertas cuando otros creadores publiquen",
                                checked = settings.notificationsEnabled,
                                onCheckedChange = onToggleNotifications,
                                testTag = "setting_notifications",
                            )
                        }
                    }
                }
            }

            // Functional Low-End Device Performance Mode
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                    ) {
                        Text(
                            text = "Rendimiento (Gama Baja)",
                            style = MaterialTheme.typography.labelLarge,
                            color = VexTextMuted,
                        )
                        if (settings.lowEndMode) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NeonEmerald.copy(alpha = 0.14f),
                                border = BorderStroke(0.6.dp, NeonEmerald.copy(alpha = 0.5f)),
                            ) {
                                Text(
                                    text = "Activo · Fluido",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NeonEmerald,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VexSurface,
                        border = BorderStroke(
                            width = if (settings.lowEndMode) 1.1.dp else 0.8.dp,
                            color = if (settings.lowEndMode) NeonEmerald.copy(alpha = 0.6f) else VexOutline,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            SettingSwitchRow(
                                icon = Icons.Rounded.Speed,
                                title = "Modo bajos recursos",
                                subtitle = "Desactiva animaciones pesadas, orbes neón y reduce carga visual para ahorrar RAM y batería",
                                checked = settings.lowEndMode,
                                onCheckedChange = onToggleLowEndMode,
                                testTag = "setting_low_end_mode",
                            )
                            if (settings.lowEndMode) {
                                Text(
                                    text = "Optimización activa: efectos en pausa, vista compacta y transiciones ligeras.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonEmerald,
                                    modifier = Modifier.padding(start = 50.dp, end = 16.dp, bottom = 14.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Real-Time App Updates Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Actualizaciones de la app",
                        style = MaterialTheme.typography.labelLarge,
                        color = VexTextMuted,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VexSurface,
                        border = BorderStroke(
                            width = if (hasUpdate) 1.1.dp else 0.8.dp,
                            color = if (hasUpdate) NeonEmerald.copy(alpha = 0.6f) else VexOutline,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_updates_card"),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = "Actualizaciones",
                                    tint = if (hasUpdate) NeonEmerald else NeonCyan,
                                    modifier = Modifier.size(22.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = if (hasUpdate) {
                                                "¡Nueva versión v${release.versionName} disponible!"
                                            } else {
                                                "Versión instalada: v${BuildConfig.VERSION_NAME}"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (hasUpdate) NeonEmerald else VexTextPrimary,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (lastLiveSyncMillis > 0L) {
                                            LivePulseBadge(
                                                label = "EN VIVO",
                                                animate = settings.effectiveAnimations,
                                            )
                                        }
                                    }
                                    val liveSyncText = remember(lastLiveSyncMillis) {
                                        if (lastLiveSyncMillis > 0L) {
                                            val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                                            "Actualización en tiempo real activa · Sync ${fmt.format(Date(lastLiveSyncMillis))}"
                                        } else {
                                            "Comprobación en tiempo real conectada a la nube."
                                        }
                                    }
                                    Text(
                                        text = when {
                                            hasUpdate && release.notes.isNotBlank() -> release.notes
                                            !updateStatusMessage.isNullOrBlank() -> updateStatusMessage
                                            else -> liveSyncText
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VexTextSecondary,
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Button(
                                    onClick = onCheckForUpdates,
                                    enabled = !isCheckingUpdates,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VexSurfaceHigh,
                                        contentColor = VexTextPrimary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("setting_check_updates_button"),
                                ) {
                                    if (isCheckingUpdates) {
                                        CircularProgressIndicator(
                                            color = NeonCyan,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    } else {
                                        Text(
                                            text = "Buscar actualizaciones",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (hasUpdate && release.downloadUrl.isNotBlank()) {
                                    Button(
                                        onClick = {
                                            try {
                                                uriHandler.openUri(release.downloadUrl)
                                            } catch (_: Exception) {
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonEmerald,
                                            contentColor = VexObsidian,
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("setting_download_update_button"),
                                    ) {
                                        Text(
                                            "Actualizar",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Data / Reset Group
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Almacenamiento local",
                        style = MaterialTheme.typography.labelLarge,
                        color = VexTextMuted,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = VexSurface,
                        border = BorderStroke(0.8.dp, VexOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { confirmReset = true }
                            .testTag("setting_reset_local"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Restablecer ajustes",
                                tint = NeonRose,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Restablecer ajustes y racha",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NeonRose,
                                )
                                Text(
                                    text = "Devuelve las preferencias y XP local a valores iniciales",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Build info
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "Compilación en la nube",
                            style = MaterialTheme.typography.titleSmall,
                            color = VexTextPrimary,
                        )
                        Text(
                            text = "Workflow listo en .github/workflows/build-apk.yml para generar app-debug.apk automáticamente desde GitHub Actions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = VexSurface,
            title = { Text("¿Restablecer ajustes?", color = VexTextPrimary) },
            text = {
                Text(
                    text = "Se reiniciarán tus preferencias, racha diaria, XP y VexCoins locales en este dispositivo.",
                    color = VexTextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetPreferences()
                    },
                    modifier = Modifier.testTag("setting_reset_confirm"),
                ) {
                    Text("Sí, restablecer", color = NeonRose, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Cancelar", color = VexTextSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VexTextSecondary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = VexTextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = VexTextSecondary,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VexObsidian,
                checkedTrackColor = VexTextPrimary,
                uncheckedThumbColor = VexTextMuted,
                uncheckedTrackColor = VexSurfaceHigh,
            ),
        )
    }
}
