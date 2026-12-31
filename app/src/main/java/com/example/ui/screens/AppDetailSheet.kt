package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ApkDownloadHelper
import com.example.data.AppReview
import com.example.data.ImageUtils
import com.example.data.OfficialCatalog
import com.example.data.VexApp
import com.example.data.VexAvatarFrame
import com.example.data.VexNameplate
import com.example.data.detectDownloadSource
import com.example.data.resolvePresetBanner
import com.example.data.showcaseAvatarFrameForAuthor
import com.example.data.showcaseNameplateForAuthor
import com.example.ui.components.AppIconBox
import com.example.ui.components.BadgeListRow
import com.example.ui.components.FramedAvatar
import com.example.ui.components.NameplateFrame
import com.example.ui.components.InstallButton
import com.example.ui.components.shareVexApk
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceGlass
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailSheet(
    app: VexApp,
    currentUserId: String,
    isGuest: Boolean,
    isInstalled: Boolean,
    isLiked: Boolean,
    likeCount: Long,
    installProgress: Float?,
    reviews: List<AppReview>,
    onDismiss: () -> Unit,
    onInstallClick: () -> Unit,
    onLikeClick: () -> Unit,
    onRequireSignIn: (String) -> Unit,
    onSubmitReview: (rating: Int, comment: String, onDone: () -> Unit) -> Unit,
    onDeleteApp: (String) -> Unit,
    onCreatorClick: (userId: String, name: String, badges: List<String>, photoBase64: String) -> Unit,
    currentUserNameplate: VexNameplate = VexNameplate.NONE,
    creatorNameplates: Map<String, String> = emptyMap(),
    currentUserAvatarFrame: VexAvatarFrame = VexAvatarFrame.NONE,
    creatorAvatarFrames: Map<String, String> = emptyMap(),
    animateEffects: Boolean = true,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val clipboard = remember(context) { context.getSystemService(ClipboardManager::class.java) }
    val scrollState = rememberScrollState()

    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    val isOwner = !isGuest && app.authorId == currentUserId

    val showcaseMeta = remember(app.id) { OfficialCatalog.showcaseMeta[app.id] }
    val presetRes = remember(app.presetBannerKey) { resolvePresetBanner(app.presetBannerKey) }
    val previewPainter = if (LocalInspectionMode.current && presetRes != null) painterResource(presetRes) else null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VexObsidian,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(start = 18.dp, end = 18.dp, bottom = 28.dp),
        ) {
            // Top App Summary Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppIconBox(app = app, size = 68.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "v${app.version} · ${app.category} · ${app.apkSizeLabel.ifBlank { "APK" }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                    )
                    val downloadSource = remember(app.apkUrl, app.apkFileName) {
                        detectDownloadSource(app.apkUrl, app.apkFileName)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = NeonCyan.copy(alpha = 0.1f),
                            border = BorderStroke(0.6.dp, NeonCyan.copy(alpha = 0.35f)),
                        ) {
                            Text(
                                text = downloadSource.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        if (showcaseMeta?.aiVerified != false) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NeonEmerald.copy(alpha = 0.1f),
                                border = BorderStroke(0.6.dp, NeonEmerald.copy(alpha = 0.35f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = "Verificado por IA",
                                        tint = NeonEmerald,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Seguro",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonEmerald,
                                    )
                                }
                            }
                        }
                    }
                }
                if (isOwner) {
                    IconButton(
                        onClick = { onDeleteApp(app.id) },
                        modifier = Modifier.testTag("detail_delete_app_button"),
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar publicación",
                            tint = NeonRose,
                        )
                    }
                }
            }

            // Creator card with badges (clickable -> opens public profile)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = VexSurface,
                border = BorderStroke(1.dp, VexOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onCreatorClick(app.authorId, app.authorName, app.authorBadges, app.authorPhotoBase64)
                    }
                    .testTag("detail_creator_card"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp),
                ) {
                    val authorFrame = when {
                        app.authorId == currentUserId -> currentUserAvatarFrame
                        creatorAvatarFrames.containsKey(app.authorId) -> VexAvatarFrame.fromKey(creatorAvatarFrames[app.authorId].orEmpty())
                        else -> showcaseAvatarFrameForAuthor(app.authorId)
                    }
                    FramedAvatar(
                        name = app.authorName,
                        photoBase64 = app.authorPhotoBase64,
                        frame = authorFrame,
                        size = 40.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.authorName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        BadgeListRow(badgeKeys = app.authorBadges, maxVisible = 3, compact = true)
                    }
                }
            }

            // Install & Download CTA + Like + Share / External Link
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                InstallButton(
                    isInstalled = isInstalled,
                    progress = installProgress,
                    onClick = onInstallClick,
                    testTag = "detail_install_button",
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = onLikeClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        0.8.dp,
                        if (isLiked) NeonRose.copy(alpha = 0.65f) else VexOutline,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("detail_like_button"),
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Me gusta",
                        tint = if (isLiked) NeonRose else VexTextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = formatCompactCount(likeCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isLiked) NeonRose else VexTextSecondary,
                    )
                }
                IconButton(
                    onClick = { shareVexApk(context, app) },
                    modifier = Modifier.testTag("detail_share_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Compartir APK",
                        tint = VexTextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (app.apkUrl.startsWith("https://") || app.apkUrl.startsWith("http://")) {
                    IconButton(
                        onClick = {
                            clipboard?.setPrimaryClip(ClipData.newPlainText("APK URL", app.apkUrl))
                            Toast.makeText(context, "Enlace copiado", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("detail_copy_link_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copiar enlace",
                            tint = VexTextSecondary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            try {
                                uriHandler.openUri(app.apkUrl)
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.testTag("detail_open_link_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Abrir enlace externo",
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Release Metadata Strip (useful technical details + direct Downloads shortcut)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf("Android 8.0+", "ARM64", app.apkSizeLabel.ifBlank { "APK" }).forEach { spec ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VexSurface,
                        border = BorderStroke(0.7.dp, VexOutline),
                    ) {
                        Text(
                            text = spec,
                            style = MaterialTheme.typography.labelSmall,
                            color = VexTextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (isInstalled || app.apkUrl.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = NeonEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(0.7.dp, NeonEmerald.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clickable {
                                val opened = ApkDownloadHelper.openSystemDownloads(context)
                                if (!opened) {
                                    Toast.makeText(context, "Abre la app Descargas de tu celular", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .testTag("detail_open_downloads_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DownloadDone,
                                contentDescription = "Abrir Descargas",
                                tint = NeonEmerald,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Descargas",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = NeonEmerald,
                            )
                        }
                    }
                }
            }

            if (installProgress != null) {
                val animated by animateFloatAsState(
                    targetValue = installProgress.coerceIn(0f, 1f),
                    animationSpec = spring(stiffness = 280f),
                    label = "detail_progress",
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (animated < 0.85f) "Descargando ${app.apkFileName.ifBlank { "paquete APK" }}..." else "Preparando instalador...",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                        )
                        Text(
                            text = "${(animated * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonEmerald,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animated },
                        color = NeonCyan,
                        trackColor = VexSurfaceHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )
                }
            }

            val customBannerBmp = remember(app.bannerBase64) {
                if (app.bannerBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(app.bannerBase64)?.asImageBitmap() else null
            }
            if (customBannerBmp != null) {
                Image(
                    bitmap = customBannerBmp,
                    contentDescription = "Banner de ${app.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, VexOutline, RoundedCornerShape(16.dp)),
                )
            }

            // Screenshots (Base64 uploads or swipeable Showcase Drawables) or Preset Banner
            if (app.screenshotsBase64.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Capturas de pantalla",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(app.screenshotsBase64) { shot ->
                            val bmp = remember(shot) { ImageUtils.decodeBase64ToBitmap(shot)?.asImageBitmap() }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "Captura de ${app.title}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(240.dp)
                                        .height(148.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, VexOutline, RoundedCornerShape(16.dp)),
                                )
                            }
                        }
                    }
                }
            } else if (!showcaseMeta?.screenshotResIds.isNullOrEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Capturas de pantalla",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(showcaseMeta.screenshotResIds) { resId ->
                            val painter = if (LocalInspectionMode.current) painterResource(resId) else null
                            AsyncImage(
                                model = resId,
                                contentDescription = "Captura de ${app.title}",
                                placeholder = painter,
                                error = painter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(248.dp)
                                    .height(148.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, VexOutline, RoundedCornerShape(16.dp)),
                            )
                        }
                    }
                }
            } else if (presetRes != null) {
                AsyncImage(
                    model = presetRes,
                    contentDescription = "Banner de ${app.title}",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, VexOutline, RoundedCornerShape(16.dp)),
                )
            }

            // Description
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Acerca de esta app",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = app.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VexTextSecondary,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Text(
                        text = "${app.downloadCount} descargas",
                        style = MaterialTheme.typography.labelMedium,
                        color = VexTextMuted,
                    )
                    if (app.apkFileName.isNotBlank()) {
                        Text(
                            text = app.apkFileName,
                            style = MaterialTheme.typography.labelMedium,
                            color = VexTextMuted,
                        )
                    }
                }
            }

            // Review Composer (Guest-gated cleanly)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VexSurfaceGlass,
                border = BorderStroke(1.dp, VexOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isGuest) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "¿Probaste este APK?",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Inicia sesión para dejar tu reseña y calificación.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VexTextSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { onRequireSignIn("Dejar una reseña") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = VexObsidian,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("review_guest_signin_button"),
                        ) {
                            Text("Entrar", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = "Deja tu reseña",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (star in 1..5) {
                                IconButton(
                                    onClick = { rating = star },
                                    modifier = Modifier.testTag("review_star_$star"),
                                ) {
                                    Icon(
                                        imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                        contentDescription = "$star estrellas",
                                        tint = if (star <= rating) NeonAmber else VexTextMuted,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it.take(600) },
                            placeholder = { Text("¿Qué te pareció este APK?", color = VexTextMuted) },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = VexObsidian,
                                unfocusedContainerColor = VexObsidian,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = VexOutline,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = NeonCyan,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("review_comment_input"),
                        )
                        Button(
                            onClick = {
                                onSubmitReview(rating, comment) {
                                    comment = ""
                                    rating = 5
                                }
                            },
                            enabled = comment.trim().isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = VexObsidian,
                            ),
                            modifier = Modifier
                                .align(Alignment.End)
                                .height(48.dp)
                                .testTag("review_submit_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publicar opinión", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            // Community Reviews List
            Text(
                text = "Opiniones de la comunidad (${reviews.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (reviews.isEmpty()) {
                Text(
                    text = "Sé el primero en opinar sobre este APK.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VexTextMuted,
                )
            } else {
                reviews.forEach { review ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VexSurface,
                        border = BorderStroke(0.8.dp, VexOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onCreatorClick(review.authorId, review.authorName, review.authorBadges, review.authorPhotoBase64)
                                    }
                                    .padding(vertical = 2.dp),
                            ) {
                                val reviewFrame = when {
                                    review.authorId == currentUserId -> currentUserAvatarFrame
                                    creatorAvatarFrames.containsKey(review.authorId) -> VexAvatarFrame.fromKey(creatorAvatarFrames[review.authorId].orEmpty())
                                    else -> showcaseAvatarFrameForAuthor(review.authorId)
                                }
                                FramedAvatar(
                                    name = review.authorName,
                                    photoBase64 = review.authorPhotoBase64,
                                    frame = reviewFrame,
                                    size = 34.dp,
                                    ringWidth = 1.dp,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    val reviewPlate = when {
                                        review.authorId == currentUserId -> currentUserNameplate
                                        creatorNameplates.containsKey(review.authorId) -> VexNameplate.fromKey(creatorNameplates[review.authorId].orEmpty())
                                        else -> showcaseNameplateForAuthor(review.authorId)
                                    }
                                    NameplateFrame(
                                        nameplate = reviewPlate,
                                        animate = animateEffects,
                                        compact = true,
                                    ) {
                                        Text(
                                            text = review.authorName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = if (reviewPlate != VexNameplate.NONE) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    BadgeListRow(badgeKeys = review.authorBadges, maxVisible = 2, compact = true, animate = animateEffects)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${review.rating}.0",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            Text(
                                text = review.comment,
                                style = MaterialTheme.typography.bodySmall,
                                color = VexTextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
