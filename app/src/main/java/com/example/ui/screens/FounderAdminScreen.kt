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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FOUNDER_UNLIMITED_XP
import com.example.data.UserProfile
import com.example.data.VexAvatarEffect
import com.example.data.VexAvatarFrame
import com.example.data.VexBadge
import com.example.data.VexNameplate
import com.example.data.formatXpLabel
import com.example.ui.components.BadgeChip
import com.example.ui.components.DecoratedAvatar
import com.example.ui.components.FramedAvatar
import com.example.ui.components.NameplateFrame
import com.example.ui.components.NameplateHeroBackdrop
import com.example.ui.components.badgeStyle
import com.example.ui.theme.FounderDeep
import com.example.ui.theme.FounderGold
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
 * Exclusive Founder Admin Command Center — strictly visible & reachable only when
 * authenticated with the verified Founder email (bazukadev21@gmail.com).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FounderAdminScreen(
    myProfile: UserProfile?,
    currentXp: Int,
    currentCoins: Int,
    cloudCreators: List<UserProfile>,
    animateEffects: Boolean,
    onBack: () -> Unit,
    onToggleOwnFounderBadge: (Boolean) -> Unit,
    onActivateCosmicShowcase: () -> Unit,
    onSetOwnXpAndCoins: (newXp: Int, newCoins: Int, message: String) -> Unit,
    onToggleCreatorBadge: (UserProfile, VexBadge) -> Unit,
    onSetCreatorSuspended: (UserProfile, Boolean) -> Unit,
    onOpenCreatorProfile: (UserProfile) -> Unit,
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var customXpInput by remember { mutableStateOf("") }
    var pendingSuspendTarget by remember { mutableStateOf<UserProfile?>(null) }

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
                )
                Text(
                    text = "Control exclusivo · Badges y cuentas",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextSecondary,
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // 1. One-Click Founder Identity Showcase Card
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
                                    )
                                    Text(
                                        text = if (ownFounderActive) "Visible en tu perfil y feed" else "Oculto por ahora",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VexTextSecondary,
                                    )
                                }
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
                                )
                            }
                        }
                    }
                }
            }

            // 1.5. Exclusive Founder Unlimited XP & Coins Controller
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = VexSurface,
                    border = BorderStroke(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            listOf(NeonCyan, FounderGoldBright, NeonCyan)
                        ),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "XP Ilimitado y Monedas",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexTextPrimary,
                                    )
                                    Text(
                                        text = "Ajuste exclusivo sincronizado en la nube",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexTextMuted,
                                    )
                                }
                            }
                            if (hasUnlimitedXp) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = FounderGoldBright.copy(alpha = 0.2f),
                                    border = BorderStroke(0.8.dp, FounderGoldBright),
                                ) {
                                    Text(
                                        text = "∞ ACTIVO",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = FounderGoldBright,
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
                                    Text("XP Actual", style = MaterialTheme.typography.labelSmall, color = VexTextMuted)
                                    Text(
                                        text = formatXpLabel(currentXp),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (hasUnlimitedXp) FounderGoldBright else NeonCyan,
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
                                    Text("VexCoins (VX)", style = MaterialTheme.typography.labelSmall, color = VexTextMuted)
                                    Text(
                                        text = if (currentCoins >= FOUNDER_UNLIMITED_XP) "∞ VX" else "$currentCoins VX",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = FounderGoldBright,
                                    )
                                }
                            }
                        }

                        // Primary One-Tap Unlimited XP Button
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
                                text = if (hasUnlimitedXp) "Quitar XP ilimitado (Resetear)" else "Activar XP y VX ilimitados (∞)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            )
                        }

                        // Quick Boost Chips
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
                                    )
                                }
                            }
                        }

                        // Custom XP amount input
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = customXpInput,
                                onValueChange = { raw -> customXpInput = raw.filter(Char::isDigit).take(9) },
                                placeholder = { Text("Cantidad exacta de XP", color = VexTextMuted) },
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
                                Text("Aplicar", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }

            // 2. Creator Moderation Search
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
                        placeholder = { Text("Buscar por ID (VX-...) o nombre", color = VexTextMuted) },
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
                        animateEffects = animateEffects,
                        onOpenProfile = { onOpenCreatorProfile(user) },
                        onToggleBadge = { badge -> onToggleCreatorBadge(user, badge) },
                        onRequestSuspendToggle = { pendingSuspendTarget = user },
                    )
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminCreatorCard(
    user: UserProfile,
    animateEffects: Boolean,
    onOpenProfile: () -> Unit,
    onToggleBadge: (VexBadge) -> Unit,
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
                        text = "ID: ${user.resolvedPublicId}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = NeonCyan,
                    )
                }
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
                )
            }
        }
    }
}
