package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.VexAvatarEffect
import com.example.data.VexAvatarFrame
import com.example.data.VexSettingsState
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
 * Centered circular Discord-style avatar frame overlay.
 * Uses requiredSize + subtle per-frame offsets so clicks pass straight through
 * and every frame wraps the avatar without clipping or covering the face.
 */
@Composable
fun AvatarFrameOverlay(
    frame: VexAvatarFrame,
    avatarSize: Dp,
    modifier: Modifier = Modifier,
) {
    if (frame == VexAvatarFrame.NONE || frame.drawableRes == 0) return
    val frameSize = avatarSize * frame.frameScale
    Image(
        painter = painterResource(id = frame.drawableRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .requiredSize(frameSize)
            .offset(
                x = avatarSize * frame.xOffsetFraction,
                y = avatarSize * frame.yOffsetFraction,
            ),
    )
}

/**
 * Compact avatar wrapper used in Feed cards, comments, and headers.
 */
@Composable
fun FramedAvatar(
    name: String,
    photoBase64: String = "",
    photoUrl: String = "",
    frame: VexAvatarFrame = VexAvatarFrame.NONE,
    size: Dp = 36.dp,
    ringWidth: Dp = 1.dp,
    modifier: Modifier = Modifier,
) {
    val containerSize = if (frame == VexAvatarFrame.NONE) size else size + 10.dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(containerSize),
    ) {
        AvatarImage(
            name = name,
            photoBase64 = photoBase64,
            photoUrl = photoUrl,
            size = size,
            ringWidth = if (frame == VexAvatarFrame.NONE) ringWidth else 0.dp,
        )
        AvatarFrameOverlay(frame = frame, avatarSize = size)
    }
}

/**
 * Clean 2-column grid of all 6 Discord-style Avatar Decorations with live preview
 * around the user's real avatar, lock status, exact missing requirement text,
 * and instant Equip / Remove controls.
 */
@Composable
fun AvatarDecorationsSection(
    displayName: String,
    photoBase64: String,
    photoUrl: String,
    settings: VexSettingsState,
    equippedFrame: VexAvatarFrame,
    onSelectFrame: (VexAvatarFrame) -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlockedCount = VexAvatarFrame.collectibles.count { settings.isFrameUnlocked(it) }
    val rows = VexAvatarFrame.collectibles.chunked(2)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_avatar_frames_card"),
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
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Decoraciones de Avatar",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                        )
                    }
                    Text(
                        text = "Marcos estilo Discord visibles en Perfil, Feed y reseñas",
                        style = MaterialTheme.typography.bodySmall,
                        color = VexTextMuted,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NeonCyan.copy(alpha = 0.14f),
                    border = BorderStroke(0.7.dp, NeonCyan.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "$unlockedCount/${VexAvatarFrame.collectibles.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NeonCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Optional quick button to remove active frame
            if (equippedFrame != VexAvatarFrame.NONE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(VexObsidian)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "Activo: ${equippedFrame.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(equippedFrame.accentHex),
                    )
                    Text(
                        text = "Quitar marco",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = VexTextSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectFrame(VexAvatarFrame.NONE) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("avatar_frame_remove_button"),
                    )
                }
            }

            rows.forEach { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    rowItems.forEach { frame ->
                        val unlocked = settings.isFrameUnlocked(frame)
                        val isSelected = frame == equippedFrame
                        val accent = Color(frame.accentHex)

                        AvatarFrameGridTile(
                            frame = frame,
                            displayName = displayName,
                            photoBase64 = photoBase64,
                            photoUrl = photoUrl,
                            unlocked = unlocked,
                            isSelected = isSelected,
                            accent = accent,
                            onClick = {
                                if (unlocked) {
                                    onSelectFrame(if (isSelected) VexAvatarFrame.NONE else frame)
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarFrameGridTile(
    frame: VexAvatarFrame,
    displayName: String,
    photoBase64: String,
    photoUrl: String,
    unlocked: Boolean,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) accent.copy(alpha = 0.1f) else VexObsidian,
        border = BorderStroke(
            width = if (isSelected) 1.4.dp else 0.7.dp,
            color = when {
                isSelected -> accent
                unlocked && frame.isLegendary -> FounderGoldBright.copy(alpha = 0.55f)
                else -> VexOutline
            },
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("avatar_frame_tile_${frame.key}"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(82.dp)
                    .fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.alpha(if (unlocked) 1f else 0.45f),
                ) {
                    DecoratedAvatar(
                        name = displayName,
                        photoBase64 = photoBase64,
                        photoUrl = photoUrl,
                        effect = VexAvatarEffect.NONE,
                        frame = frame,
                        size = 52.dp,
                        animate = false,
                    )
                }
                if (!unlocked) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VexObsidian.copy(alpha = 0.88f),
                        border = BorderStroke(0.7.dp, VexOutline),
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Marco bloqueado",
                            tint = VexTextMuted,
                            modifier = Modifier
                                .padding(5.dp)
                                .size(13.dp),
                        )
                    }
                } else if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Marco equipado",
                        tint = NeonEmerald,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(18.dp),
                    )
                } else if (frame.isLegendary) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Legendario",
                        tint = FounderGoldBright,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = frame.label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (unlocked) VexTextPrimary else VexTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (unlocked) frame.subtitle else "Te falta: ${frame.requirementText}",
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) VexTextMuted else accent.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.height(32.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = when {
                    isSelected -> accent.copy(alpha = 0.22f)
                    unlocked -> VexSurfaceHigh
                    else -> VexSurface
                },
                border = BorderStroke(
                    width = 0.7.dp,
                    color = if (isSelected) accent else VexOutline,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = when {
                        isSelected -> "Quitar"
                        unlocked -> "Equipar"
                        else -> "Bloqueado"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = when {
                        isSelected -> accent
                        unlocked -> VexTextPrimary
                        else -> VexTextMuted
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
        }
    }
}
