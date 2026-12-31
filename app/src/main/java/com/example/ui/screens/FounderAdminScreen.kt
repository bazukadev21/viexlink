package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AppReleaseInfo
import com.example.data.FOUNDER_UNLIMITED_XP
import com.example.data.StoreAnnouncement
import com.example.data.StreakLevel
import com.example.data.UserProfile
import com.example.data.VexApp
import com.example.data.VexAvatarEffect
import com.example.data.VexAvatarFrame
import com.example.data.VexBadge
import com.example.data.VexNameplate
import com.example.data.formatXpLabel
import com.example.ui.components.AppIconBox
import com.example.ui.components.BadgeChip
import com.example.ui.components.DecoratedAvatar
import com.example.ui.components.FramedAvatar
import com.example.ui.components.NameplateFrame
import com.example.ui.components.NameplateHeroBackdrop
import com.example.ui.components.StreakFlameIcon
import com.example.ui.components.badgeStyle
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.FounderDeep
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

private enum class FounderTab(val label: String) {
    ACCOUNT("Mi Cuenta"),
    COMMUNITY("Comunidad"),
    STORE("Tienda"),
}

/**
 * Exclusive Founder Admin Command Center — strictly visible & reachable only when
 * authenticated with the verified Founder email (bazukadev21@gmail.com).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FounderAdminScreen(
    myProfile: UserProfile?,
    currentXp: Int,
    currentCoins: Int,
    currentStreak: Int,
    cloudCreators: List<UserProfile>,
    communityApps: List<VexApp>,
    announcement: StoreAnnouncement?,
    latestRelease: AppReleaseInfo? = null,
    animateEffects: Boolean,
    onBack: () -> Unit,
    onToggleOwnFounderBadge: (Boolean) -> Unit,
    onActivateCosmicShowcase: () -> Unit,
    onUnlockAllOwnCosmetics: () -> Unit,
    onSetOwnXpAndCoins: (newXp: Int, newCoins: Int, message: String) -> Unit,
    onSetOwnStreak: (streakDays: Int) -> Unit,
    onToggleCreatorBadge: (UserProfile, VexBadge) -> Unit,
    onGrantCreatorBoost: (UserProfile, addXp: Long, addCoins: Long, setStreak: Long?, label: String) -> Unit,
    onSetCreatorSuspended: (UserProfile, Boolean) -> Unit,
    onOpenCreatorProfile: (UserProfile) -> Unit,
    onSaveAnnouncement: (title: String, message: String, active: Boolean) -> Unit,
    onPublishReleaseUpdate: (versionCode: Int, versionName: String, notes: String, downloadUrl: String) -> Unit = { _, _, _, _ -> },
    onToggleAppFeatured: (VexApp) -> Unit,
    onDeleteAnyApp: (VexApp) -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableStateOf(FounderTab.ACCOUNT) }
    var searchQuery by remember { mutableStateOf("") }
    var appSearchQuery by remember { mutableStateOf("") }
    var customXpInput by remember { mutableStateOf("") }
    var customStreakInput by remember { mutableStateOf("") }
    var announcementTitle by remember(announcement?.title) { mutableStateOf(announcement?.title.orEmpty()) }
    var announcementMessage by remember(announcement?.message) { mutableStateOf(announcement?.message.orEmpty()) }
    var announcementActive by remember(announcement?.active) { mutableStateOf(announcement?.active == true) }
    var releaseVersionCodeInput by remember(latestRelease?.versionCode) {
        mutableStateOf(
            maxOf(latestRelease?.versionCode ?: BuildConfig.VERSION_CODE, BuildConfig.VERSION_CODE).toString()
        )
    }
    var releaseVersionNameInput by remember(latestRelease?.versionName) {
        mutableStateOf(
            latestRelease?.versionName?.takeIf { it.isNotBlank() } ?: BuildConfig.VERSION_NAME
        )
    }
    var releaseUrlInput by remember(latestRelease?.downloadUrl) {
        mutableStateOf(latestRelease?.downloadUrl.orEmpty())
    }
    var releaseNotesInput by remember(latestRelease?.notes) {
        mutableStateOf(
            latestRelease?.notes?.takeIf { it.isNotBlank() }
                ?: "Banner 16:9 al subir APKs e instalador directo corregido."
        )
    }
    var releaseError by remember { mutableStateOf<String?>(null) }
    var pendingSuspendTarget by remember { mutableStateOf<UserProfile?>(null) }
    var pendingDeleteApp by remember { mutableStateOf<VexApp?>(null) }

    val ownFounderActive = myProfile?.badges?.contains(VexBadge.FOUNDER_CEO.key) == true
    val hasUnlimitedXp = currentXp >= FOUNDER_UNLIMITED_XP
    val filteredCreators = remember(cloudCreators, searchQuery, myProfile?.userId) {
        val q = searchQuery.trim().lowercase()
        cloudCreators
            .filter { it.userId != myProfile?.userId }
            .filter {
                if (q.isEmpty()) true
                else it.displayName.lowercase().contains(q) ||
                    it.resolvedPublicId.lowercase().contains(q) ||
                    it.userId.lowercase().contains(q)
            }
    }
    val filteredApps = remember(communityApps, appSearchQuery) {
        val q = appSearchQuery.trim().lowercase()
        if (q.isEmpty()) communityApps
        else communityApps.filter {
            it.title.lowercase().contains(q) ||
                it.authorName.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Golden Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("founder_panel_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = VexTextPrimary,
                )
            }
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = FounderGoldBright,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Panel de Fundador",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = FounderGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Exclusivo · Control total en la nube",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Mobile-friendly 3-Tab Switcher
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            FounderTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) FounderGoldBright else VexSurface,
                    border = BorderStroke(0.9.dp, if (selected) FounderGoldBright else VexOutline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { selectedTab = tab }
                        .testTag("founder_tab_${tab.name.lowercase()}"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Text(
                            text = tab.label,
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            when (selectedTab) {
                FounderTab.ACCOUNT -> {
                    // 1. Identity Showcase Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = VexSurface,
                            border = BorderStroke(
                                width = 1.4.dp,
                                brush = Brush.linearGradient(
                                    listOf(FounderGoldBright, Color(0xFFFF00E5), NeonCyan, FounderGoldBright)
                                ),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    NameplateHeroBackdrop(
                                        nameplate = VexNameplate.FOUNDER_PRISM,
                                        animate = animateEffects,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                                    )
                                    DecoratedAvatar(
                                        name = myProfile?.displayName ?: "Fundador",
                                        photoBase64 = myProfile?.photoBase64.orEmpty(),
                                        photoUrl = myProfile?.photoUrl.orEmpty(),
                                        effect = VexAvatarEffect.FOUNDER_CROWN,
                                        frame = VexAvatarFrame.fromKey(myProfile?.avatarFrameKey.orEmpty()),
                                        size = 72.dp,
                                        animate = animateEffects,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(top = 42.dp),
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(16.dp),
                                ) {
                                    NameplateFrame(
                                        nameplate = VexNameplate.FOUNDER_PRISM,
                                        animate = animateEffects,
                                        compact = false,
                                    ) {
                                        Text(
                                            text = myProfile?.displayName?.ifBlank { "Fundador" } ?: "Fundador",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFFFFF8D6),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    BadgeChip(badge = VexBadge.FOUNDER_CEO, compact = false, animate = animateEffects)

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(FounderDeep.copy(alpha = 0.55f))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Badge FOUNDER / CEO",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = FounderGoldBright,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = if (ownFounderActive) "Visible en tu perfil y feed" else "Oculto por ahora",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = VexTextSecondary,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Switch(
                                            checked = ownFounderActive,
                                            onCheckedChange = onToggleOwnFounderBadge,
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = VexObsidian,
                                                checkedTrackColor = FounderGoldBright,
                                                uncheckedThumbColor = VexTextMuted,
                                                uncheckedTrackColor = VexSurfaceHigh,
                                            ),
                                            modifier = Modifier.testTag("founder_toggle_own_badge"),
                                        )
                                    }

                                    Button(
                                        onClick = onActivateCosmicShowcase,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = FounderGoldBright,
                                            contentColor = VexObsidian,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("founder_activate_cosmic_showcase"),
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Activar efecto cósmico en 1 click",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onUnlockAllOwnCosmetics,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("founder_unlock_all_cosmetics"),
                                    ) {
                                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Desbloquear todos mis estilos",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = NeonCyan,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Unlimited XP & VexCoins Controller (Fixed squeezed Row!)
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = VexSurface,
                            border = BorderStroke(
                                width = 1.2.dp,
                                brush = Brush.linearGradient(listOf(NeonCyan, FounderGoldBright, NeonCyan)),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(16.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "XP Ilimitado y Monedas",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = VexTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "Sincronizado en la nube",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexTextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    if (hasUnlimitedXp) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = FounderGoldBright.copy(alpha = 0.2f),
                                            border = BorderStroke(0.8.dp, FounderGoldBright),
                                        ) {
                                            Text(
                                                text = "∞ ACTIVO",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = FounderGoldBright,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = VexObsidian,
                                        border = BorderStroke(0.7.dp, NeonCyan.copy(alpha = 0.45f)),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("XP Actual", style = MaterialTheme.typography.labelSmall, color = VexTextMuted, maxLines = 1)
                                            Text(
                                                text = formatXpLabel(currentXp),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (hasUnlimitedXp) FounderGoldBright else NeonCyan,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = VexObsidian,
                                        border = BorderStroke(0.7.dp, FounderGoldBright.copy(alpha = 0.45f)),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("VexCoins", style = MaterialTheme.typography.labelSmall, color = VexTextMuted, maxLines = 1)
                                            Text(
                                                text = if (currentCoins >= FOUNDER_UNLIMITED_XP) "∞ VX" else "$currentCoins VX",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = FounderGoldBright,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (hasUnlimitedXp) {
                                            onSetOwnXpAndCoins(0, currentCoins, "XP restablecido a 0")
                                        } else {
                                            onSetOwnXpAndCoins(
                                                FOUNDER_UNLIMITED_XP,
                                                maxOf(currentCoins, FOUNDER_UNLIMITED_XP),
                                                "¡XP y VexCoins Ilimitados activados!",
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (hasUnlimitedXp) VexSurfaceHigh else NeonCyan,
                                        contentColor = if (hasUnlimitedXp) VexTextPrimary else VexObsidian,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("founder_unlimited_xp_button"),
                                ) {
                                    Icon(
                                        imageVector = if (hasUnlimitedXp) Icons.Rounded.RestartAlt else Icons.Rounded.AllInclusive,
                                        contentDescription = null,
                                        modifier = Modifier.size(19.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (hasUnlimitedXp) "Quitar XP ilimitado" else "Activar XP y VX ilimitados",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    listOf(1_000, 10_000, 100_000).forEach { bonus ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = VexSurfaceHigh,
                                            border = BorderStroke(0.8.dp, NeonCyan.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .clickable {
                                                    val next = (currentXp + bonus).coerceAtMost(999_999_999)
                                                    onSetOwnXpAndCoins(next, currentCoins, "+$bonus XP añadidos")
                                                }
                                                .testTag("founder_add_xp_$bonus"),
                                        ) {
                                            Text(
                                                text = "+${bonus / 1000}k XP",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = NeonCyan,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = VexSurfaceHigh,
                                        border = BorderStroke(0.8.dp, FounderGoldBright.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .clickable {
                                                val nextCoins = (currentCoins + 50_000).coerceAtMost(999_999_999)
                                                onSetOwnXpAndCoins(currentXp, nextCoins, "+50,000 VX añadidos")
                                            }
                                            .testTag("founder_add_vx_50k"),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        ) {
                                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = FounderGoldBright, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "+50k VX",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = FounderGoldBright,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    OutlinedTextField(
                                        value = customXpInput,
                                        onValueChange = { raw -> customXpInput = raw.filter(Char::isDigit).take(9) },
                                        placeholder = { Text("Cantidad de XP", color = VexTextMuted, maxLines = 1) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = VexObsidian,
                                            unfocusedContainerColor = VexObsidian,
                                            focusedBorderColor = FounderGoldBright,
                                            unfocusedBorderColor = VexOutline,
                                            focusedTextColor = VexTextPrimary,
                                            unfocusedTextColor = VexTextPrimary,
                                            cursorColor = FounderGoldBright,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("founder_custom_xp_input"),
                                    )
                                    Button(
                                        onClick = {
                                            val value = customXpInput.toIntOrNull()
                                            if (value != null) {
                                                onSetOwnXpAndCoins(value, currentCoins, "XP establecido en ${formatXpLabel(value)}")
                                                customXpInput = ""
                                            }
                                        },
                                        enabled = customXpInput.toIntOrNull() != null,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = FounderGoldBright,
                                            contentColor = VexObsidian,
                                        ),
                                        modifier = Modifier
                                            .height(54.dp)
                                            .testTag("founder_apply_custom_xp"),
                                    ) {
                                        Text(
                                            "Aplicar",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Streak Flame Controller
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = VexSurface,
                            border = BorderStroke(0.9.dp, VexOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(16.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    StreakFlameIcon(
                                        level = StreakLevel.forDays(currentStreak),
                                        size = 28.dp,
                                        animate = animateEffects,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Controlador de Racha",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = VexTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Actual: $currentStreak días · Nivel ${StreakLevel.forDays(currentStreak).level}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    listOf(7, 14, 30, 60, 100, 365).forEach { days ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (currentStreak == days) FounderGoldBright.copy(alpha = 0.2f) else VexSurfaceHigh,
                                            border = BorderStroke(
                                                0.8.dp,
                                                if (currentStreak == days) FounderGoldBright else VexOutline,
                                            ),
                                            modifier = Modifier
                                                .clickable { onSetOwnStreak(days) }
                                                .testTag("founder_streak_$days"),
                                        ) {
                                            Text(
                                                text = "$days d",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (currentStreak == days) FounderGoldBright else VexTextPrimary,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            )
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    OutlinedTextField(
                                        value = customStreakInput,
                                        onValueChange = { raw -> customStreakInput = raw.filter(Char::isDigit).take(4) },
                                        placeholder = { Text("Días de racha", color = VexTextMuted, maxLines = 1) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = VexObsidian,
                                            unfocusedContainerColor = VexObsidian,
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = VexOutline,
                                            focusedTextColor = VexTextPrimary,
                                            unfocusedTextColor = VexTextPrimary,
                                            cursorColor = NeonCyan,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Button(
                                        onClick = {
                                            val value = customStreakInput.toIntOrNull()
                                            if (value != null) {
                                                onSetOwnStreak(value)
                                                customStreakInput = ""
                                            }
                                        },
                                        enabled = customStreakInput.toIntOrNull() != null,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonCyan,
                                            contentColor = VexObsidian,
                                        ),
                                        modifier = Modifier.height(54.dp),
                                    ) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "Fijar",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                FounderTab.COMMUNITY -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Creadores registrados (${filteredCreators.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexTextPrimary,
                            )
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Buscar por ID (VX-...) o nombre", color = VexTextMuted, maxLines = 1) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = FounderGoldBright) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar", tint = VexTextSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = VexSurface,
                                    unfocusedContainerColor = VexSurface,
                                    focusedBorderColor = FounderGoldBright,
                                    unfocusedBorderColor = VexOutline,
                                    focusedTextColor = VexTextPrimary,
                                    unfocusedTextColor = VexTextPrimary,
                                    cursorColor = FounderGoldBright,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("founder_search_creator_input"),
                            )
                        }
                    }

                    if (filteredCreators.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VexSurface,
                                border = BorderStroke(0.8.dp, VexOutline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (searchQuery.isBlank()) {
                                        "Aún no hay otros usuarios registrados con Google."
                                    } else {
                                        "No se encontró ningún creador para \"$searchQuery\"."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextMuted,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(filteredCreators, key = { it.userId }) { user ->
                            AdminCreatorCard(
                                user = user,
                                onOpenProfile = { onOpenCreatorProfile(user) },
                                onToggleBadge = { badge -> onToggleCreatorBadge(user, badge) },
                                onGrantBoost = { addXp, addCoins, setStreak, label ->
                                    onGrantCreatorBoost(user, addXp, addCoins, setStreak, label)
                                },
                                onRequestSuspendToggle = { pendingSuspendTarget = user },
                            )
                        }
                    }
                }

                FounderTab.STORE -> {
                    // One-Tap Live OTA Update Launcher (no Firebase Console needed!)
                    item {
                        val fieldColors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = VexObsidian,
                            unfocusedContainerColor = VexObsidian,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = VexOutline,
                            focusedTextColor = VexTextPrimary,
                            unfocusedTextColor = VexTextPrimary,
                            cursorColor = NeonCyan,
                        )
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = VexSurface,
                            border = BorderStroke(1.2.dp, NeonCyan.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(16.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SystemUpdate,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Enviar actualización en vivo",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = NeonCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (latestRelease != null) {
                                                "En vivo: v${latestRelease.versionName} (build ${latestRelease.versionCode}) · Tu app: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})"
                                            } else {
                                                "Tu app: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE}) · Sin aviso activo"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexTextSecondary,
                                            maxLines = 2,
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    OutlinedTextField(
                                        value = releaseVersionNameInput,
                                        onValueChange = { releaseVersionNameInput = it.take(16); releaseError = null },
                                        label = { Text("Versión", maxLines = 1) },
                                        placeholder = { Text("1.1", color = VexTextMuted) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("founder_release_version_name"),
                                    )
                                    OutlinedTextField(
                                        value = releaseVersionCodeInput,
                                        onValueChange = { releaseVersionCodeInput = it.filter(Char::isDigit).take(6); releaseError = null },
                                        label = { Text("Build #", maxLines = 1) },
                                        placeholder = { Text("2", color = VexTextMuted) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .testTag("founder_release_version_code"),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val current = releaseVersionCodeInput.toIntOrNull() ?: BuildConfig.VERSION_CODE
                                            releaseVersionCodeInput = (current + 1).toString()
                                            releaseError = null
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(0.9.dp, NeonCyan.copy(alpha = 0.6f)),
                                        modifier = Modifier.height(52.dp),
                                    ) {
                                        Text("+1", color = NeonCyan, fontWeight = FontWeight.Bold)
                                    }
                                }

                                OutlinedTextField(
                                    value = releaseUrlInput,
                                    onValueChange = { releaseUrlInput = it.take(500); releaseError = null },
                                    label = { Text("Enlace del APK (GitHub Release)", maxLines = 1) },
                                    placeholder = { Text("https://github.com/.../VexLink-latest.apk", color = VexTextMuted) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("founder_release_url_input"),
                                )

                                OutlinedTextField(
                                    value = releaseNotesInput,
                                    onValueChange = { releaseNotesInput = it.take(400) },
                                    label = { Text("Novedades para el aviso", maxLines = 1) },
                                    minLines = 2,
                                    maxLines = 3,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("founder_release_notes_input"),
                                )

                                if (!releaseError.isNullOrBlank()) {
                                    Text(
                                        text = releaseError.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonRose,
                                    )
                                }

                                Button(
                                    onClick = {
                                        val code = releaseVersionCodeInput.toIntOrNull() ?: 0
                                        val name = releaseVersionNameInput.trim()
                                        val url = releaseUrlInput.trim()
                                        when {
                                            code < 1 -> releaseError = "Pon un número de build válido (ej. 2)."
                                            name.isEmpty() -> releaseError = "Escribe el nombre de versión (ej. 1.1)."
                                            !(url.startsWith("https://") || url.startsWith("http://")) ->
                                                releaseError = "Pega el enlace https:// del archivo VexLink-latest.apk."
                                            else -> {
                                                releaseError = null
                                                onPublishReleaseUpdate(code, name, releaseNotesInput, url)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonCyan,
                                        contentColor = VexObsidian,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("founder_publish_release_button"),
                                ) {
                                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Enviar actualización a todos",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }

                    // Live Global Announcement Banner Editor
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = VexSurface,
                            border = BorderStroke(1.dp, FounderGoldBright.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(16.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = FounderGoldBright, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Anuncio en Inicio",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = FounderGoldBright,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "Visible para todos los usuarios",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexTextMuted,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Switch(
                                        checked = announcementActive,
                                        onCheckedChange = { announcementActive = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = VexObsidian,
                                            checkedTrackColor = FounderGoldBright,
                                            uncheckedThumbColor = VexTextMuted,
                                            uncheckedTrackColor = VexSurfaceHigh,
                                        ),
                                        modifier = Modifier.testTag("founder_announcement_switch"),
                                    )
                                }

                                OutlinedTextField(
                                    value = announcementTitle,
                                    onValueChange = { announcementTitle = it.take(60) },
                                    label = { Text("Título", maxLines = 1) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = VexObsidian,
                                        unfocusedContainerColor = VexObsidian,
                                        focusedBorderColor = FounderGoldBright,
                                        unfocusedBorderColor = VexOutline,
                                        focusedTextColor = VexTextPrimary,
                                        unfocusedTextColor = VexTextPrimary,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                OutlinedTextField(
                                    value = announcementMessage,
                                    onValueChange = { announcementMessage = it.take(240) },
                                    label = { Text("Mensaje para la comunidad", maxLines = 1) },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = VexObsidian,
                                        unfocusedContainerColor = VexObsidian,
                                        focusedBorderColor = FounderGoldBright,
                                        unfocusedBorderColor = VexOutline,
                                        focusedTextColor = VexTextPrimary,
                                        unfocusedTextColor = VexTextPrimary,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Button(
                                    onClick = { onSaveAnnouncement(announcementTitle, announcementMessage, announcementActive) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FounderGoldBright,
                                        contentColor = VexObsidian,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("founder_publish_announcement"),
                                ) {
                                    Text(
                                        text = if (announcementActive) "Publicar anuncio global" else "Guardar y ocultar anuncio",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }

                    // APK Moderation List
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Moderación de APKs (${filteredApps.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexTextPrimary,
                            )
                            OutlinedTextField(
                                value = appSearchQuery,
                                onValueChange = { appSearchQuery = it },
                                placeholder = { Text("Filtrar APK o autor", color = VexTextMuted, maxLines = 1) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCyan) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = VexSurface,
                                    unfocusedContainerColor = VexSurface,
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = VexOutline,
                                    focusedTextColor = VexTextPrimary,
                                    unfocusedTextColor = VexTextPrimary,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    if (filteredApps.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VexSurface,
                                border = BorderStroke(0.8.dp, VexOutline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "No hay APKs publicados aún para moderar.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextMuted,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(filteredApps, key = { "mod_${it.id}" }) { app ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VexSurface,
                                border = BorderStroke(
                                    0.9.dp,
                                    if (app.featured) FounderGoldBright.copy(alpha = 0.7f) else VexOutline,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(14.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        AppIconBox(app = app, size = 44.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = VexTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${app.authorName} · ${formatCompactCount(app.downloadCount)} dl",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        OutlinedButton(
                                            onClick = { onToggleAppFeatured(app) },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(0.9.dp, if (app.featured) FounderGoldBright else VexOutline),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = if (app.featured) FounderGoldBright else VexTextSecondary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (app.featured) "Destacada" else "Destacar",
                                                color = if (app.featured) FounderGoldBright else VexTextPrimary,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { pendingDeleteApp = app },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(0.9.dp, NeonRose.copy(alpha = 0.7f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = null,
                                                tint = NeonRose,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Eliminar",
                                                color = NeonRose,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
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
            }
        }
    }

    val target = pendingSuspendTarget
    if (target != null) {
        val willSuspend = !target.suspended
        AlertDialog(
            onDismissRequest = { pendingSuspendTarget = null },
            containerColor = VexSurface,
            title = {
                Text(
                    text = if (willSuspend) "¿Suspender a ${target.displayName}?" else "¿Reactivar a ${target.displayName}?",
                    color = if (willSuspend) NeonRose else NeonEmerald,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = if (willSuspend) {
                        "La cuenta ${target.resolvedPublicId} mostrará estado suspendido en la comunidad."
                    } else {
                        "La cuenta ${target.resolvedPublicId} volverá a mostrarse activa en VexLink."
                    },
                    color = VexTextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingSuspendTarget = null
                        onSetCreatorSuspended(target, willSuspend)
                    },
                ) {
                    Text(
                        text = if (willSuspend) "Sí, suspender" else "Sí, reactivar",
                        color = if (willSuspend) NeonRose else NeonEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSuspendTarget = null }) {
                    Text("Cancelar", color = VexTextSecondary)
                }
            },
        )
    }

    val appToDelete = pendingDeleteApp
    if (appToDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteApp = null },
            containerColor = VexSurface,
            title = {
                Text("¿Eliminar ${appToDelete.title}?", color = NeonRose, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Se eliminará permanentemente de la tienda para todos los usuarios.",
                    color = VexTextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteApp = null
                        onDeleteAnyApp(appToDelete)
                    },
                ) {
                    Text("Sí, eliminar", color = NeonRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteApp = null }) {
                    Text("Cancelar", color = VexTextSecondary)
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminCreatorCard(
    user: UserProfile,
    onOpenProfile: () -> Unit,
    onToggleBadge: (VexBadge) -> Unit,
    onGrantBoost: (addXp: Long, addCoins: Long, setStreak: Long?, label: String) -> Unit,
    onRequestSuspendToggle: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VexSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (user.suspended) NeonRose.copy(alpha = 0.6f) else VexOutline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("founder_creator_card_${user.userId}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenProfile),
            ) {
                FramedAvatar(
                    name = user.displayName,
                    photoBase64 = user.photoBase64,
                    photoUrl = user.photoUrl,
                    frame = VexAvatarFrame.fromKey(user.avatarFrameKey),
                    size = 44.dp,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.displayName.ifBlank { "Creador VexLink" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = VexTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "ID: ${user.resolvedPublicId} · ${formatXpLabel(user.totalXp.toInt())}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = NeonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (user.suspended) NeonRose.copy(alpha = 0.16f) else NeonEmerald.copy(alpha = 0.14f),
                    border = BorderStroke(
                        0.7.dp,
                        if (user.suspended) NeonRose else NeonEmerald.copy(alpha = 0.65f),
                    ),
                ) {
                    Text(
                        text = if (user.suspended) "Suspendido" else "Activo",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (user.suspended) NeonRose else NeonEmerald,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            // Assignable Badges Chips
            Text(
                text = "Toca para dar o quitar badges",
                style = MaterialTheme.typography.labelSmall,
                color = VexTextMuted,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VexBadge.adminAssignableBadges.forEach { badge ->
                    val hasBadge = badge.key in user.badges
                    val style = badgeStyle(badge)
                    FilterChip(
                        selected = hasBadge,
                        onClick = { onToggleBadge(badge) },
                        leadingIcon = {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = null,
                                tint = if (hasBadge) style.color else VexTextMuted,
                                modifier = Modifier.size(14.dp),
                            )
                        },
                        label = {
                            Text(
                                text = badge.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (hasBadge) FontWeight.Bold else FontWeight.Normal,
                                ),
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = VexObsidian,
                            labelColor = VexTextSecondary,
                            selectedContainerColor = style.color.copy(alpha = 0.2f),
                            selectedLabelColor = style.color,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = hasBadge,
                            borderColor = VexOutline,
                            selectedBorderColor = style.color,
                        ),
                    )
                }
            }

            // Quick Founder Boost Actions
            Text(
                text = "Regalar progreso rápido",
                style = MaterialTheme.typography.labelSmall,
                color = VexTextMuted,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VexSurfaceHigh,
                    border = BorderStroke(0.7.dp, NeonCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable { onGrantBoost(10_000L, 0L, null, "+10k XP") },
                ) {
                    Text(
                        text = "+10k XP",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NeonCyan,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VexSurfaceHigh,
                    border = BorderStroke(0.7.dp, FounderGoldBright.copy(alpha = 0.55f)),
                    modifier = Modifier.clickable { onGrantBoost(0L, 5_000L, null, "+5k VX") },
                ) {
                    Text(
                        text = "+5k VX",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = FounderGoldBright,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VexSurfaceHigh,
                    border = BorderStroke(0.7.dp, NeonEmerald.copy(alpha = 0.55f)),
                    modifier = Modifier.clickable { onGrantBoost(0L, 0L, 30L, "Racha 30d") },
                ) {
                    Text(
                        text = "Racha 30d",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NeonEmerald,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }
            }

            // Suspend / Reactivate Action
            OutlinedButton(
                onClick = onRequestSuspendToggle,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    0.9.dp,
                    if (user.suspended) NeonEmerald.copy(alpha = 0.7f) else NeonRose.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("founder_suspend_${user.userId}"),
            ) {
                Icon(
                    imageVector = if (user.suspended) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                    contentDescription = null,
                    tint = if (user.suspended) NeonEmerald else NeonRose,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (user.suspended) "Reactivar cuenta" else "Suspender cuenta",
                    color = if (user.suspended) NeonEmerald else NeonRose,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
