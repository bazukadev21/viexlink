package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.data.VexAvatarEffect
import com.example.data.VexBanner
import com.example.data.VexNameplate
import com.example.data.VexSettingsState
import com.example.ui.components.DecoratedAvatar
import com.example.ui.components.NameplateFrame
import com.example.ui.components.NameplateHeroBackdrop
import com.example.ui.components.ProfileBannerCanvas
import com.example.ui.components.VexCoinsPill
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary

/**
 * Discord-style Cosmetics Shop powered purely by VexCoins (VX) earned in Daily Rewards.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CosmeticsShopSheet(
    profile: UserProfile?,
    settings: VexSettingsState,
    onDismiss: () -> Unit,
    onSelectBanner: (VexBanner) -> Unit,
    onSelectEffect: (VexAvatarEffect) -> Unit,
    onSelectNameplate: (VexNameplate) -> Unit = {},
    isFounderVerified: Boolean = false,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableIntStateOf(0) } // 0 = Placas, 1 = Banners, 2 = Efectos

    val activeBanner = VexBanner.fromKey(settings.equippedBannerKey)
    val activeEffect = VexAvatarEffect.fromKey(settings.equippedEffectKey)
    val activeNameplate = VexNameplate.fromKey(settings.equippedNameplateKey)
    val displayName = profile?.displayName?.ifBlank { "Creador VexLink" } ?: "Creador VexLink"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VexObsidian,
        contentColor = VexTextPrimary,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = FounderGoldBright,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Tienda de Estilo",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = VexTextPrimary,
                    )
                }
                VexCoinsPill(coins = settings.vexCoins, modifier = Modifier.testTag("shop_vexcoins_pill"))
            }

            // Live Profile Preview Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VexSurface,
                border = BorderStroke(0.8.dp, VexOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (activeNameplate != VexNameplate.NONE) {
                        NameplateHeroBackdrop(
                            nameplate = activeNameplate,
                            animate = settings.effectiveAnimations,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                        )
                    } else {
                        ProfileBannerCanvas(
                            banner = activeBanner,
                            animate = settings.effectiveAnimations,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 56.dp, bottom = 14.dp),
                    ) {
                        DecoratedAvatar(
                            name = displayName,
                            photoBase64 = profile?.photoBase64.orEmpty(),
                            photoUrl = profile?.photoUrl.orEmpty(),
                            effect = activeEffect,
                            size = 64.dp,
                            animate = settings.effectiveAnimations,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.weight(1f).padding(bottom = 4.dp),
                        ) {
                            NameplateFrame(
                                nameplate = activeNameplate,
                                animate = settings.effectiveAnimations,
                                compact = true,
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VexTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "${activeNameplate.label} · ${activeEffect.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Text(
                text = "Gana VexCoins (VX) reclamando tu recompensa diaria en Inicio.",
                style = MaterialTheme.typography.bodySmall,
                color = VexTextMuted,
            )

            // Tab Switcher
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Placas", "Banners", "Efectos").forEachIndexed { idx, label ->
                    val selected = tab == idx
                    FilterChip(
                        selected = selected,
                        onClick = { tab = idx },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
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
                        modifier = Modifier.testTag("shop_tab_$idx"),
                    )
                }
            }

            if (tab == 0) {
                VexNameplate.selectableStyles
                    .filter { !it.isFounderExclusive || isFounderVerified }
                    .forEach { plate ->
                    val equipped = settings.equippedNameplateKey == plate.key
                    val unlocked = plate == VexNameplate.NONE ||
                        (plate.isFounderExclusive && isFounderVerified) ||
                        plate.key in settings.unlockedNameplateKeys
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VexSurface,
                        border = BorderStroke(
                            width = if (equipped) 1.4.dp else 0.8.dp,
                            color = if (equipped) androidx.compose.ui.graphics.Color(plate.accentHex) else VexOutline,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectNameplate(plate) }
                            .testTag("shop_nameplate_${plate.key}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                NameplateFrame(
                                    nameplate = plate,
                                    animate = settings.effectiveAnimations,
                                    compact = true,
                                ) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VexTextPrimary,
                                    )
                                }
                                Text(
                                    text = if (unlocked) {
                                        "${plate.label} · ${plate.subtitle}"
                                    } else {
                                        "Misión: ${plate.requirementText}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) VexTextMuted else FounderGoldBright,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            if (unlocked) {
                                CosmeticActionChip(
                                    owned = true,
                                    equipped = equipped,
                                    costVx = 0,
                                    canAfford = true,
                                )
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = VexSurfaceHigh,
                                    border = BorderStroke(0.8.dp, VexOutline),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Bloqueado",
                                            tint = VexTextMuted,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Misión",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = VexTextMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (tab == 1) {
                VexBanner.entries.forEach { banner ->
                    val owned = banner.key in settings.ownedBannerKeys
                    val equipped = settings.equippedBannerKey == banner.key
                    val canAfford = settings.vexCoins >= banner.costVx

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VexSurface,
                        border = BorderStroke(
                            width = if (equipped) 1.4.dp else 0.8.dp,
                            color = if (equipped) NeonCyan else VexOutline,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectBanner(banner) }
                            .testTag("shop_banner_${banner.key}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            ProfileBannerCanvas(
                                banner = banner,
                                animate = settings.effectiveAnimations,
                                modifier = Modifier
                                    .width(74.dp)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = banner.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = VexTextPrimary,
                                )
                                Text(
                                    text = banner.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            CosmeticActionChip(
                                owned = owned,
                                equipped = equipped,
                                costVx = banner.costVx,
                                canAfford = canAfford,
                            )
                        }
                    }
                }
            } else {
                VexAvatarEffect.entries.forEach { effect ->
                    val owned = effect.key in settings.ownedEffectKeys
                    val equipped = settings.equippedEffectKey == effect.key
                    val canAfford = settings.vexCoins >= effect.costVx

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VexSurface,
                        border = BorderStroke(
                            width = if (equipped) 1.4.dp else 0.8.dp,
                            color = if (equipped) NeonCyan else VexOutline,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectEffect(effect) }
                            .testTag("shop_effect_${effect.key}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            DecoratedAvatar(
                                name = displayName,
                                photoBase64 = profile?.photoBase64.orEmpty(),
                                photoUrl = profile?.photoUrl.orEmpty(),
                                effect = effect,
                                size = 40.dp,
                                animate = settings.effectiveAnimations,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = effect.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = VexTextPrimary,
                                )
                                Text(
                                    text = effect.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            CosmeticActionChip(
                                owned = owned,
                                equipped = equipped,
                                costVx = effect.costVx,
                                canAfford = canAfford,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CosmeticActionChip(
    owned: Boolean,
    equipped: Boolean,
    costVx: Int,
    canAfford: Boolean,
) {
    when {
        equipped -> {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NeonEmerald.copy(alpha = 0.16f),
                border = BorderStroke(0.8.dp, NeonEmerald.copy(alpha = 0.45f)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("En uso", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = NeonEmerald)
                }
            }
        }
        owned -> {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = VexSurfaceHigh,
                border = BorderStroke(0.8.dp, VexOutline),
            ) {
                Text(
                    text = "Equipar",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = VexTextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        else -> {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (canAfford) FounderGoldBright.copy(alpha = 0.18f) else VexSurfaceHigh,
                border = BorderStroke(0.8.dp, if (canAfford) FounderGoldBright.copy(alpha = 0.5f) else VexOutline),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = if (canAfford) Icons.Rounded.Diamond else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (canAfford) FounderGoldBright else VexTextMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$costVx VX",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (canAfford) FounderGoldBright else VexTextMuted,
                    )
                }
            }
        }
    }
}
