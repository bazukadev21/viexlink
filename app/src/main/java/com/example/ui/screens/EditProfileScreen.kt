package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BADGE_MISSIONS
import com.example.data.BadgeMission
import com.example.data.ImageUtils
import com.example.data.UserProfile
import com.example.data.VexAvatarEffect
import com.example.data.VexAvatarFrame
import com.example.data.VexBadge
import com.example.data.VexBanner
import com.example.data.VexNameplate
import com.example.data.VexSettingsState
import com.example.ui.components.AvatarDecorationsSection
import com.example.ui.components.BadgeChip
import com.example.ui.components.DecoratedAvatar
import com.example.ui.components.NameplateFrame
import com.example.ui.components.NameplateHeroBackdrop
import com.example.ui.components.ProfileBannerCanvas
import com.example.ui.components.SocialLinksRow
import com.example.ui.components.SocialPlatform
import com.example.ui.components.StreakPill
import com.example.ui.components.TikTokLogoMark
import com.example.ui.components.VexCoinsPill
import com.example.ui.components.YouTubeLogoMark
import com.example.ui.components.badgeStyle
import com.example.ui.components.detectSocialLink
import com.example.ui.theme.FounderDeep
import com.example.ui.theme.FounderGold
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
import kotlinx.coroutines.launch

private val EDIT_BIO_EMOJIS = listOf(
    "🚀", "🔥", "💻", "🎮", "🎨", "⚡", "🛡️", "✨", "🎧", "📱", "👑", "🌙"
)

private val EDIT_BIO_TEMPLATES = listOf(
    "Desarrollador Android & APKs",
    "Creador de utilidades minimalistas",
    "Beta tester y cazador de bugs",
    "Diseño AMOLED y fluidez 120Hz",
)

/**
 * Dedicated full-screen "Editar perfil" page holding ALL profile editing, social links
 * (TikTok & YouTube with auto-detection), badges/missions, 6 avatar frames, nameplates,
 * and banner/effects shop shortcut so the main Profile screen stays ultra-clean.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(
    profile: UserProfile?,
    settings: VexSettingsState,
    earnedBadgeKeys: Set<String>,
    initialBadges: List<String>,
    isGoogleConnected: Boolean,
    isFounderVerified: Boolean,
    isSaving: Boolean,
    onBack: () -> Unit,
    onOpenCosmeticsShop: () -> Unit,
    onStreakClick: () -> Unit,
    onPhotoUploaded: () -> Unit,
    onSelectAvatarFrame: (VexAvatarFrame) -> Unit,
    onSelectNameplate: (VexNameplate) -> Unit,
    onSave: (
        name: String,
        bio: String,
        photoBase64: String?,
        badges: List<String>,
        tiktokUrl: String,
        youtubeUrl: String,
        onSuccess: () -> Unit,
    ) -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var draftName by remember(profile) { mutableStateOf(profile?.displayName?.ifBlank { "Creador VexLink" } ?: "Creador VexLink") }
    var draftBio by remember(profile) { mutableStateOf(profile?.bio.orEmpty()) }
    var draftPhotoBase64 by remember { mutableStateOf<String?>(null) }
    var smartSocialInput by remember { mutableStateOf("") }
    var draftTiktokRaw by remember(profile?.tiktokUrl, settings.tiktokUrl) {
        mutableStateOf(profile?.tiktokUrl?.ifBlank { settings.tiktokUrl } ?: settings.tiktokUrl)
    }
    var draftYoutubeRaw by remember(profile?.youtubeUrl, settings.youtubeUrl) {
        mutableStateOf(profile?.youtubeUrl?.ifBlank { settings.youtubeUrl } ?: settings.youtubeUrl)
    }
    val draftBadges = remember(initialBadges) {
        mutableStateListOf<String>().apply { addAll(initialBadges) }
    }

    val parsedTiktok = remember(draftTiktokRaw) { detectSocialLink(draftTiktokRaw, SocialPlatform.TIKTOK) }
    val parsedYoutube = remember(draftYoutubeRaw) { detectSocialLink(draftYoutubeRaw, SocialPlatform.YOUTUBE) }
    val smartDetected = remember(smartSocialInput) { detectSocialLink(smartSocialInput, null) }

    val activeBanner = VexBanner.fromKey(settings.equippedBannerKey)
    val activeEffect = VexAvatarEffect.fromKey(settings.equippedEffectKey)
    val activeFrame = VexAvatarFrame.fromKey(settings.equippedAvatarFrameKey)
    val activeNameplate = VexNameplate.fromKey(settings.equippedNameplateKey)

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = ImageUtils.uriToBase64Thumbnail(context, uri, maxDimensionPx = 220, jpegQuality = 78)
                if (b64 != null) {
                    draftPhotoBase64 = b64
                    onPhotoUploaded()
                }
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = VexObsidian,
        unfocusedContainerColor = VexObsidian,
        focusedBorderColor = NeonCyan,
        unfocusedBorderColor = VexOutline,
        focusedTextColor = VexTextPrimary,
        unfocusedTextColor = VexTextPrimary,
        cursorColor = NeonCyan,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Dedicated Page Top Bar
        Surface(
            color = VexObsidian,
            border = BorderStroke(0.5.dp, VexOutline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("edit_profile_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver al perfil",
                            tint = VexTextPrimary,
                        )
                    }
                    Text(
                        text = "Editar perfil",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VexTextPrimary,
                    )
                }

                Button(
                    onClick = {
                        val cleanName = draftName.trim()
                        if (cleanName.isNotEmpty()) {
                            onSave(
                                cleanName,
                                draftBio.trim(),
                                draftPhotoBase64,
                                draftBadges.toList(),
                                parsedTiktok?.normalizedUrl.orEmpty(),
                                parsedYoutube?.normalizedUrl.orEmpty(),
                                onBack,
                            )
                        }
                    },
                    enabled = !isSaving && draftName.trim().isNotEmpty(),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = VexObsidian,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("edit_profile_save_top_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = VexObsidian,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Text(
                            text = "Guardar",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Live Hero Preview Card (Banner + Avatar + Frame + Nameplate + Bio + Social Buttons)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (activeNameplate != VexNameplate.NONE) {
                                NameplateHeroBackdrop(
                                    nameplate = activeNameplate,
                                    animate = settings.effectiveAnimations,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                                )
                            } else {
                                ProfileBannerCanvas(
                                    banner = activeBanner,
                                    animate = settings.effectiveAnimations,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                                )
                            }

                            // Streak + VX shortcut pills inside Edit Profile
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp),
                            ) {
                                StreakPill(
                                    streakDays = settings.streakDays,
                                    animate = settings.effectiveAnimations,
                                    onClick = onStreakClick,
                                )
                                VexCoinsPill(
                                    coins = settings.vexCoins,
                                    modifier = Modifier
                                        .clickable(onClick = onOpenCosmeticsShop)
                                        .testTag("edit_profile_vexcoins_pill"),
                                )
                            }

                            Box(
                                contentAlignment = Alignment.BottomEnd,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(top = 46.dp),
                            ) {
                                DecoratedAvatar(
                                    name = draftName.ifBlank { "V" },
                                    photoBase64 = draftPhotoBase64 ?: profile?.photoBase64.orEmpty(),
                                    photoUrl = profile?.photoUrl.orEmpty(),
                                    effect = activeEffect,
                                    frame = activeFrame,
                                    size = 78.dp,
                                    animate = settings.effectiveAnimations,
                                    modifier = Modifier
                                        .clickable {
                                            avatarPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("edit_profile_avatar_picker"),
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(NeonCyan)
                                        .border(2.dp, VexSurface, CircleShape),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = "Cambiar foto de perfil",
                                        tint = VexObsidian,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        NameplateFrame(
                            nameplate = activeNameplate,
                            animate = settings.effectiveAnimations,
                            compact = false,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            Text(
                                text = draftName.ifBlank { "Creador VexLink" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexTextPrimary,
                                textAlign = TextAlign.Center,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = draftBio.ifBlank { "Tu biografía aparecerá aquí" },
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                        if (parsedTiktok != null || parsedYoutube != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SocialLinksRow(
                                tiktokUrl = parsedTiktok?.normalizedUrl.orEmpty(),
                                youtubeUrl = parsedYoutube?.normalizedUrl.orEmpty(),
                                animate = settings.effectiveAnimations,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onOpenCosmeticsShop,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FounderGoldBright,
                                contentColor = VexObsidian,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                                .height(48.dp)
                                .testTag("edit_profile_cosmetics_shop_button"),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tienda de banners y efectos (${settings.vexCoins} VX)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                }
            }

            // Name & Professional Bio
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = "Identidad",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                        )
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it.take(50) },
                            label = { Text("Nombre de creador") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_name_input"),
                        )

                        OutlinedTextField(
                            value = draftBio,
                            onValueChange = { draftBio = it.take(240) },
                            label = { Text("Biografía") },
                            placeholder = { Text("Cuéntale a la comunidad qué apps creas...", color = VexTextMuted) },
                            supportingText = {
                                Text(
                                    text = "${draftBio.length}/240",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexTextMuted,
                                )
                            },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_bio_input"),
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(EDIT_BIO_EMOJIS) { emoji ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = VexObsidian,
                                    border = BorderStroke(0.7.dp, VexOutline),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (draftBio.length + emoji.length <= 240) {
                                                draftBio = if (draftBio.isEmpty() || draftBio.endsWith(" ")) {
                                                    draftBio + emoji
                                                } else {
                                                    "$draftBio $emoji"
                                                }
                                            }
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = emoji, fontSize = 18.sp)
                                    }
                                }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(EDIT_BIO_TEMPLATES) { template ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = VexSurfaceHigh,
                                    border = BorderStroke(0.7.dp, VexOutline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { draftBio = template },
                                ) {
                                    Text(
                                        text = template,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexTextSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Social Links Section (TikTok & YouTube with smart auto-detection!)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_social_card"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Redes sociales",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = VexTextPrimary,
                            )
                            Text(
                                text = "Pega tu link de TikTok o YouTube y se detecta automáticamente con su logo y @usuario.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VexTextMuted,
                            )
                        }

                        // Smart Auto-Detect URL Input
                        OutlinedTextField(
                            value = smartSocialInput,
                            onValueChange = { value ->
                                smartSocialInput = value
                                val detected = detectSocialLink(value, null)
                                if (detected != null) {
                                    when (detected.platform) {
                                        SocialPlatform.TIKTOK -> draftTiktokRaw = detected.normalizedUrl
                                        SocialPlatform.YOUTUBE -> draftYoutubeRaw = detected.normalizedUrl
                                    }
                                }
                            },
                            label = { Text("Detección rápida (pega cualquier URL)") },
                            placeholder = { Text("https://tiktok.com/@tuusuario o youtube.com/@canal", color = VexTextMuted) },
                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, tint = NeonCyan) },
                            trailingIcon = {
                                if (smartSocialInput.isNotEmpty()) {
                                    IconButton(onClick = { smartSocialInput = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Limpiar enlace", tint = VexTextSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("social_auto_detect_input"),
                        )

                        AnimatedVisibility(
                            visible = smartDetected != null,
                            enter = fadeIn() + scaleIn(initialScale = 0.94f),
                        ) {
                            if (smartDetected != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NeonEmerald.copy(alpha = 0.1f))
                                        .border(0.7.dp, NeonEmerald.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Detectado ${smartDetected.platform.label}: ${smartDetected.handle}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = NeonEmerald,
                                    )
                                }
                            }
                        }

                        // Dedicated TikTok field
                        OutlinedTextField(
                            value = draftTiktokRaw,
                            onValueChange = { draftTiktokRaw = it.take(240) },
                            label = { Text("TikTok (@usuario o link)") },
                            placeholder = { Text("https://www.tiktok.com/@tuusuario", color = VexTextMuted) },
                            leadingIcon = { TikTokLogoMark(size = 20.dp) },
                            trailingIcon = {
                                if (draftTiktokRaw.isNotEmpty()) {
                                    IconButton(onClick = { draftTiktokRaw = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Quitar TikTok", tint = VexTextSecondary)
                                    }
                                }
                            },
                            supportingText = {
                                val text = when {
                                    draftTiktokRaw.isBlank() -> "Opcional"
                                    parsedTiktok != null -> "Botón listo: ${parsedTiktok.handle}"
                                    else -> "Usa un enlace tiktok.com/... o @usuario"
                                }
                                Text(
                                    text = text,
                                    color = if (parsedTiktok != null) NeonEmerald else VexTextMuted,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("social_tiktok_input"),
                        )

                        // Dedicated YouTube field
                        OutlinedTextField(
                            value = draftYoutubeRaw,
                            onValueChange = { draftYoutubeRaw = it.take(240) },
                            label = { Text("YouTube (@canal o link)") },
                            placeholder = { Text("https://www.youtube.com/@tucanal", color = VexTextMuted) },
                            leadingIcon = { YouTubeLogoMark(size = 20.dp) },
                            trailingIcon = {
                                if (draftYoutubeRaw.isNotEmpty()) {
                                    IconButton(onClick = { draftYoutubeRaw = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Quitar YouTube", tint = VexTextSecondary)
                                    }
                                }
                            },
                            supportingText = {
                                val text = when {
                                    draftYoutubeRaw.isBlank() -> "Opcional"
                                    parsedYoutube != null -> "Botón listo: ${parsedYoutube.handle}"
                                    else -> "Usa un enlace youtube.com/... o @canal"
                                }
                                Text(
                                    text = text,
                                    color = if (parsedYoutube != null) NeonEmerald else VexTextMuted,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("social_youtube_input"),
                        )

                        // Live animated brand buttons preview
                        if (parsedTiktok != null || parsedYoutube != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(VexObsidian)
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = "Vista previa de tus botones",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexTextMuted,
                                )
                                SocialLinksRow(
                                    tiktokUrl = parsedTiktok?.normalizedUrl.orEmpty(),
                                    youtubeUrl = parsedYoutube?.normalizedUrl.orEmpty(),
                                    animate = settings.effectiveAnimations,
                                )
                            }
                        }
                    }
                }
            }

            // Unlocked / Locked Badges Selector
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = "Insignias visibles (${draftBadges.size}/${earnedBadgeKeys.size} desbloqueadas)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            VexBadge.entries
                                .filter { it.key !in VexBadge.founderProtectedKeys || it.key in earnedBadgeKeys }
                                .sortedBy { if (it == VexBadge.FOUNDER_CEO) 0 else if (it == VexBadge.COLABORADOR_OFICIAL) 1 else if (it.key in earnedBadgeKeys) 2 else 3 }
                                .forEach { badge ->
                                    val unlocked = badge.key in earnedBadgeKeys
                                    val selected = unlocked && badge.key in draftBadges
                                    val isFounder = badge == VexBadge.FOUNDER_CEO
                                    val style = badgeStyle(badge)

                                    if (unlocked) {
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                if (selected) draftBadges.remove(badge.key)
                                                else if (draftBadges.size < 9) draftBadges.add(badge.key)
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = style.icon,
                                                    contentDescription = null,
                                                    tint = if (selected) style.color else if (isFounder) FounderGold else VexTextMuted,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = badge.label,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (isFounder) FontWeight.ExtraBold else FontWeight.Medium
                                                    ),
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = if (isFounder) FounderDeep.copy(alpha = 0.55f) else VexObsidian,
                                                labelColor = if (isFounder) FounderGoldBright else VexTextSecondary,
                                                selectedContainerColor = if (isFounder) FounderDeep else style.color.copy(alpha = 0.2f),
                                                selectedLabelColor = style.color,
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = selected,
                                                borderColor = if (isFounder) FounderGold.copy(alpha = 0.55f) else VexOutline,
                                                selectedBorderColor = style.color,
                                            ),
                                            modifier = Modifier.testTag("badge_toggle_${badge.key}"),
                                        )
                                    } else {
                                        val hint = BADGE_MISSIONS.firstOrNull { it.badge == badge }?.missionText ?: badge.description
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = VexObsidian.copy(alpha = 0.65f),
                                            border = BorderStroke(0.6.dp, VexOutline),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = "Bloqueada: $hint",
                                                    tint = VexTextMuted,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Text(
                                                    text = badge.label,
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

            // 6 Circular Discord-Style Avatar Decorations
            item {
                AvatarDecorationsSection(
                    displayName = draftName.ifBlank { "Creador VexLink" },
                    photoBase64 = draftPhotoBase64 ?: profile?.photoBase64.orEmpty(),
                    photoUrl = profile?.photoUrl.orEmpty(),
                    settings = settings,
                    equippedFrame = activeFrame,
                    onSelectFrame = onSelectAvatarFrame,
                )
            }

            // Discord-Style Nameplates / Titles Selector
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VexSurface,
                    border = BorderStroke(0.8.dp, VexOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = FounderGoldBright,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Placas / Títulos estilo Discord",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = VexTextPrimary,
                            )
                        }

                        VexNameplate.selectableStyles
                            .filter { !it.isFounderExclusive || isFounderVerified }
                            .forEach { plate ->
                            val isUnlocked = settings.isNameplateUnlocked(plate, isFounderVerified)
                            val isSelected = isUnlocked && plate == activeNameplate
                            val accent = Color(plate.accentHex)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) accent.copy(alpha = 0.08f) else VexObsidian,
                                border = BorderStroke(
                                    width = if (isSelected) 1.3.dp else 0.7.dp,
                                    color = if (isSelected) accent else VexOutline,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectNameplate(plate) }
                                    .testTag("edit_nameplate_option_${plate.key}"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        NameplateFrame(
                                            nameplate = plate,
                                            animate = settings.effectiveAnimations && isUnlocked,
                                            compact = true,
                                        ) {
                                            Text(
                                                text = draftName.ifBlank { "Creador VexLink" },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isUnlocked) VexTextPrimary else VexTextMuted,
                                            )
                                        }
                                        Text(
                                            text = if (isUnlocked) {
                                                "${plate.label} · ${plate.subtitle}"
                                            } else {
                                                "Misión: ${plate.requirementText}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isUnlocked) VexTextMuted else accent.copy(alpha = 0.85f),
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = when {
                                            isSelected -> accent.copy(alpha = 0.2f)
                                            !isUnlocked -> VexSurfaceHigh.copy(alpha = 0.55f)
                                            else -> VexSurfaceHigh
                                        },
                                        border = BorderStroke(0.7.dp, if (isSelected) accent else VexOutline),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        ) {
                                            if (!isUnlocked) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = "Bloqueado",
                                                    tint = VexTextMuted,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                            }
                                            Text(
                                                text = when {
                                                    isSelected -> "Activa"
                                                    !isUnlocked -> "Bloqueada"
                                                    else -> "Usar"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (isSelected) accent else VexTextSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Full Badge Missions Progress (lives cleanly inside Edit Profile)
            item {
                EditProfileBadgeMissionsCard(
                    settings = settings,
                    earnedBadgeKeys = earnedBadgeKeys,
                    isGoogleConnected = isGoogleConnected,
                    hasValidBio = draftBio.trim().length >= 8,
                    isFounderVerified = isFounderVerified,
                )
            }

            // Bottom Save / Cancel Buttons
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VexOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("Cancelar", color = VexTextSecondary)
                    }
                    Button(
                        onClick = {
                            val cleanName = draftName.trim()
                            if (cleanName.isNotEmpty()) {
                                onSave(
                                    cleanName,
                                    draftBio.trim(),
                                    draftPhotoBase64,
                                    draftBadges.toList(),
                                    parsedTiktok?.normalizedUrl.orEmpty(),
                                    parsedYoutube?.normalizedUrl.orEmpty(),
                                    onBack,
                                )
                            }
                        },
                        enabled = !isSaving && draftName.trim().isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = VexObsidian,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_save_button"),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = VexObsidian,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Guardar cambios", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProfileBadgeMissionsCard(
    settings: VexSettingsState,
    earnedBadgeKeys: Set<String>,
    isGoogleConnected: Boolean,
    hasValidBio: Boolean,
    isFounderVerified: Boolean,
) {
    val unlockedMissionCount = BADGE_MISSIONS.count { it.badge.key in earnedBadgeKeys }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VexSurface,
        border = BorderStroke(0.8.dp, VexOutline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_missions_card"),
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
                Column {
                    Text(
                        text = "Misiones e Insignias",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = VexTextPrimary,
                    )
                    Text(
                        text = "Completa acciones para desbloquear badges, XP y VX",
                        style = MaterialTheme.typography.bodySmall,
                        color = VexTextMuted,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NeonCyan.copy(alpha = 0.14f),
                    border = BorderStroke(0.7.dp, NeonCyan.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "$unlockedMissionCount/${BADGE_MISSIONS.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NeonCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            if (isFounderVerified) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FounderDeep.copy(alpha = 0.55f),
                    border = BorderStroke(0.9.dp, FounderGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cuenta Oficial de Fundador",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = FounderGoldBright,
                            )
                            Text(
                                text = "Insignia exclusiva verificada por correo.",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexTextSecondary,
                            )
                        }
                        BadgeChip(
                            badge = VexBadge.FOUNDER_CEO,
                            compact = true,
                            animate = settings.effectiveAnimations,
                        )
                    }
                }
            }

            BADGE_MISSIONS.forEach { mission ->
                val unlocked = mission.badge.key in earnedBadgeKeys
                val (currentVal, maxVal, progressText) = editMissionProgress(
                    mission = mission,
                    settings = settings,
                    unlocked = unlocked,
                    isGoogleConnected = isGoogleConnected,
                    hasValidBio = hasValidBio,
                )
                val fraction = if (unlocked) 1f else (currentVal.toFloat() / maxVal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                val style = badgeStyle(mission.badge)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (unlocked) style.color.copy(alpha = 0.09f) else VexObsidian,
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = if (unlocked) style.color.copy(alpha = 0.45f) else VexOutline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mission_row_${mission.badge.key}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (unlocked) style.color.copy(alpha = 0.2f)
                                    else VexSurfaceHigh
                                ),
                        ) {
                            Icon(
                                imageVector = if (unlocked) style.icon else Icons.Rounded.Lock,
                                contentDescription = if (unlocked) "Insignia desbloqueada" else "Insignia bloqueada",
                                tint = if (unlocked) style.color else VexTextMuted,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = mission.badge.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (unlocked) style.color else VexTextPrimary,
                                )
                                if (unlocked) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Completado",
                                        tint = NeonEmerald,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                            Text(
                                text = mission.missionText,
                                style = MaterialTheme.typography.labelSmall,
                                color = VexTextSecondary,
                            )
                            LinearProgressIndicator(
                                progress = { fraction },
                                color = if (unlocked) style.color else NeonCyan.copy(alpha = 0.7f),
                                trackColor = VexSurfaceHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                            )
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = progressText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexTextMuted,
                                )
                                Text(
                                    text = if (unlocked) "Obtenida" else "+${mission.xpReward} XP · +${mission.vxReward} VX",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (unlocked) NeonEmerald else FounderGoldBright,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun editMissionProgress(
    mission: BadgeMission,
    settings: VexSettingsState,
    unlocked: Boolean,
    isGoogleConnected: Boolean,
    hasValidBio: Boolean,
): Triple<Int, Int, String> {
    if (unlocked) return Triple(1, 1, "Completada")
    return when (mission.badge) {
        VexBadge.BETA_TESTER -> Triple(settings.installsCompletedCount.coerceAtMost(1), 1, "${settings.installsCompletedCount.coerceAtMost(1)}/1 APK")
        VexBadge.AFILIADO -> Triple(settings.reviewsCompletedCount.coerceAtMost(1), 1, "${settings.reviewsCompletedCount.coerceAtMost(1)}/1 reseña")
        VexBadge.CREATOR_APK -> Triple(settings.publishedCompletedCount.coerceAtMost(1), 1, "${settings.publishedCompletedCount.coerceAtMost(1)}/1 app")
        VexBadge.APK_INNOVATOR -> Triple(settings.studioBuildsCount.coerceAtMost(1), 1, "${settings.studioBuildsCount.coerceAtMost(1)}/1 build IA")
        VexBadge.VERIFICADO -> {
            val done = (if (isGoogleConnected) 1 else 0) + (if (hasValidBio) 1 else 0)
            Triple(done, 2, "$done/2 pasos")
        }
        VexBadge.TOP_CREADOR -> Triple(
            settings.totalXp.coerceAtMost(300),
            300,
            "${settings.totalXp.coerceAtMost(300)}/300 XP · ${settings.publishedCompletedCount}/2 apps",
        )
        VexBadge.FOUNDER_CEO -> Triple(1, 1, "Exclusiva")
        VexBadge.COLABORADOR_OFICIAL -> Triple(0, 1, "Asignada por Fundador")
        VexBadge.FIN_DE_ANO_2026 -> Triple(0, 1, "Regalo en Inicio")
        VexBadge.CREADOR_CONTENIDO -> Triple(0, 1, "Asignada por Fundador")
    }
}
