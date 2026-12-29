package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorPost
import com.example.data.ImageUtils
import com.example.data.VexAvatarFrame
import com.example.data.VexNameplate
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary
import kotlinx.coroutines.launch

val CREATOR_POST_TAGS: List<String> = listOf(
    "Update",
    "Lanzamiento",
    "Beta",
    "Idea",
    "Tip",
)

private fun postTagColor(tag: String): Color = when (tag.lowercase()) {
    "lanzamiento" -> NeonCyan
    "update" -> NeonEmerald
    "beta" -> FounderGoldBright
    "idea" -> NeonViolet
    "tip" -> Color(0xFF60A5FA)
    else -> NeonCyan
}

fun formatRelativePostTime(timestampMillis: Long): String {
    val diffMs = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    val hours = diffMs / 3_600_000L
    val days = diffMs / 86_400_000L
    return when {
        mins < 1L -> "ahora"
        mins < 60L -> "hace ${mins}m"
        hours < 24L -> "hace ${hours}h"
        days < 30L -> "hace ${days}d"
        else -> "hace ${days / 30L} mes"
    }
}

@Composable
fun CreatorPostCard(
    post: CreatorPost,
    authorPhotoUrl: String = "",
    authorNameplate: VexNameplate = VexNameplate.NONE,
    authorAvatarFrame: VexAvatarFrame = VexAvatarFrame.NONE,
    isLiked: Boolean,
    canDelete: Boolean,
    animate: Boolean = true,
    onAuthorClick: (() -> Unit)? = null,
    onToggleLike: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val tagAccent = remember(post.tag) { postTagColor(post.tag) }
    val timeLabel = remember(post.createdAtMillis) { formatRelativePostTime(post.createdAtMillis) }
    val postBitmap = remember(post.imageBase64) {
        if (post.imageBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(post.imageBase64) else null
    }
    val heartColor by animateColorAsState(
        targetValue = if (isLiked) NeonRose else VexTextSecondary,
        label = "post_heart_color",
    )
    val heartScale by animateFloatAsState(
        targetValue = if (isLiked) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "post_heart_scale",
    )
    val displayLikes = (post.likesCount + if (isLiked) 1L else 0L).coerceAtLeast(0L)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("creator_post_card_${post.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            // Header: Avatar + Nameplate + Badges + Time + Tag
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (onAuthorClick != null) Modifier.clickable(onClick = onAuthorClick)
                            else Modifier
                        ),
                ) {
                    FramedAvatar(
                        name = post.authorName.ifBlank { "Creador" },
                        photoBase64 = post.authorPhotoBase64,
                        photoUrl = authorPhotoUrl,
                        frame = authorAvatarFrame,
                        size = 38.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            NameplateFrame(
                                nameplate = authorNameplate,
                                animate = animate,
                                compact = true,
                            ) {
                                Text(
                                    text = post.authorName.ifBlank { "Creador" },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = VexTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "· $timeLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexTextMuted,
                                maxLines = 1,
                            )
                        }
                        if (post.authorBadges.isNotEmpty()) {
                            BadgeListRow(
                                badgeKeys = post.authorBadges,
                                maxVisible = 2,
                                compact = true,
                                animate = animate,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = tagAccent.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, tagAccent.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = post.tag,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = tagAccent,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            // Post Body
            Text(
                text = post.text,
                style = MaterialTheme.typography.bodyMedium,
                color = VexTextPrimary,
            )

            // Optional Image Attachment
            if (postBitmap != null) {
                Image(
                    bitmap = postBitmap.asImageBitmap(),
                    contentDescription = "Imagen del post de ${post.authorName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 230.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(VexSurfaceHigh),
                )
            }

            // Footer Actions (48.dp touch targets)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleLike)
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .testTag("post_like_button_${post.id}"),
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isLiked) "Quitar me gusta" else "Me gusta",
                        tint = heartColor,
                        modifier = Modifier
                            .size(19.dp)
                            .scale(heartScale),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatCompactCount(displayLikes),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = if (isLiked) NeonRose else VexTextSecondary,
                    )
                }

                if (canDelete && onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("post_delete_button_${post.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar post",
                            tint = VexTextMuted,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreatePostSheet(
    isPublishing: Boolean,
    onDismiss: () -> Unit,
    onPublish: (tag: String, text: String, imageBase64: String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedTag by remember { mutableStateOf(CREATOR_POST_TAGS.first()) }
    var text by remember { mutableStateOf("") }
    var imageBase64 by remember { mutableStateOf<String?>(null) }
    var isProcessingImage by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessingImage = true
                imageBase64 = ImageUtils.uriToBase64Thumbnail(
                    context = context,
                    uri = uri,
                    maxDimensionPx = 640,
                    jpegQuality = 72,
                )?.takeIf { it.length <= 170_000 }
                isProcessingImage = false
            }
        }
    }

    val previewBitmap = remember(imageBase64) {
        imageBase64?.let { ImageUtils.decodeBase64ToBitmap(it) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VexObsidian,
        contentColor = VexTextPrimary,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            Text(
                text = "Nuevo post",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = VexTextPrimary,
            )

            // Tag Selector
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CREATOR_POST_TAGS.forEach { tag ->
                    val selected = tag == selectedTag
                    val accent = postTagColor(tag)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) accent.copy(alpha = 0.2f) else VexSurface,
                        border = BorderStroke(
                            width = if (selected) 1.2.dp else 0.8.dp,
                            color = if (selected) accent else VexOutline,
                        ),
                        modifier = Modifier
                            .clickable { selectedTag = tag }
                            .testTag("create_post_tag_${tag.lowercase()}"),
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) accent else VexTextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // Text Composer
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 500) text = it },
                placeholder = {
                    Text(
                        "Comparte un avance, idea o lanzamiento...",
                        color = VexTextMuted,
                    )
                },
                supportingText = {
                    Text(
                        "${text.length}/500",
                        color = if (text.length >= 460) NeonRose else VexTextMuted,
                    )
                },
                minLines = 4,
                maxLines = 7,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = VexSurface,
                    unfocusedContainerColor = VexSurface,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = VexOutline,
                    focusedTextColor = VexTextPrimary,
                    unfocusedTextColor = VexTextPrimary,
                    cursorColor = NeonCyan,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_post_text_input"),
            )

            // Attached Image Preview
            if (previewBitmap != null) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Vista previa de imagen adjunta",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                    Surface(
                        shape = CircleShape,
                        color = VexObsidian.copy(alpha = 0.85f),
                        border = BorderStroke(0.8.dp, VexOutline),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(48.dp)
                            .clickable { imageBase64 = null }
                            .testTag("create_post_remove_image"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Quitar imagen",
                                tint = VexTextPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            // Bottom Action Row: Photo Picker + Publish Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isProcessingImage && !isPublishing,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.9.dp, VexOutline),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("create_post_pick_image"),
                ) {
                    if (isProcessingImage) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = NeonCyan,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Foto", color = VexTextPrimary)
                }

                Button(
                    onClick = { onPublish(selectedTag, text, imageBase64) },
                    enabled = text.isNotBlank() && !isPublishing && !isProcessingImage,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = VexObsidian,
                        disabledContainerColor = VexSurfaceHigh,
                        disabledContentColor = VexTextMuted,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("create_post_publish_button"),
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = VexObsidian,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Publicar",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}
