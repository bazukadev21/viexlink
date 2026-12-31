package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.APP_CATEGORIES
import com.example.data.ApkSecurityReport
import com.example.data.ApkSecurityScanner
import com.example.data.ImageUtils
import com.example.data.detectDownloadSource
import com.example.ui.components.ApkSecurityScanDialog
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceGlass
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublishScreen(
    isPublishing: Boolean,
    isGeneratingAi: Boolean,
    onGenerateAiDescription: (
        title: String,
        version: String,
        category: String,
        onPartial: (String) -> Unit,
        onError: (String) -> Unit,
    ) -> Unit,
    onClose: () -> Unit,
    onPublish: (
        title: String,
        version: String,
        category: String,
        description: String,
        apkUrl: String,
        apkFileName: String,
        apkSizeLabel: String,
        iconBase64: String?,
        bannerBase64: String?,
        screenshotsBase64: List<String>,
        presetBannerKey: String,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val publishCategories = remember { APP_CATEGORIES.filter { it != "Todas" } }

    var title by remember { mutableStateOf("") }
    var version by remember { mutableStateOf("1.0.0") }
    var category by remember { mutableStateOf(publishCategories.first()) }
    var description by remember { mutableStateOf("") }
    var apkUrl by remember { mutableStateOf("") }
    var apkFileName by remember { mutableStateOf("") }
    var apkSizeLabel by remember { mutableStateOf("") }
    var selectedApkUri by remember { mutableStateOf<Uri?>(null) }
    var iconBase64 by remember { mutableStateOf<String?>(null) }
    var bannerBase64 by remember { mutableStateOf<String?>(null) }
    var selectedPresetBanner by remember { mutableStateOf("hyperlauncher") }
    val screenshots = remember { mutableStateListOf<String>() }
    var validationError by remember { mutableStateOf<String?>(null) }

    // VexShield pre-publish security scan state
    var showSecurityDialog by remember { mutableStateOf(false) }
    var isScanningApk by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }
    var scanStatusLabel by remember { mutableStateOf("Iniciando análisis…") }
    var scanReport by remember { mutableStateOf<ApkSecurityReport?>(null) }
    var pendingPublishAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun startSecurityVerification(
        localUri: Uri?,
        urlToScan: String,
        displayName: String,
        publishAction: () -> Unit,
    ) {
        pendingPublishAction = publishAction
        scanReport = null
        scanProgress = 0.08f
        scanStatusLabel = "Preparando inspección de seguridad…"
        isScanningApk = true
        showSecurityDialog = true

        scope.launch {
            scanProgress = 0.25f
            scanStatusLabel = "Comprobando cabecera e integridad…"
            delay(380L)

            scanProgress = 0.55f
            scanStatusLabel = if (localUri != null) {
                "Analizando estructura interna y permisos del APK…"
            } else {
                "Evaluando origen, protocolo y patrones del enlace…"
            }
            val result = if (localUri != null) {
                ApkSecurityScanner.scanLocalApk(context, localUri, displayName)
            } else if (urlToScan.isNotBlank()) {
                ApkSecurityScanner.scanExternalUrl(urlToScan, displayName)
            } else {
                ApkSecurityScanner.scanExternalUrl("https://vexlink.app/$displayName", displayName)
            }
            delay(420L)

            scanProgress = 0.85f
            scanStatusLabel = "Generando informe VexShield…"
            delay(340L)

            scanProgress = 1f
            scanReport = result
            isScanningApk = false
        }
    }

    // Zero-permission Android Photo Picker for App Icon
    val iconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = ImageUtils.uriToBase64Thumbnail(context, uri, maxDimensionPx = 200, jpegQuality = 76)
                if (b64 != null) iconBase64 = b64
            }
        }
    }

    // Zero-permission Android Photo Picker for 16:9 App Banner
    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = ImageUtils.uriToBase64Thumbnail(context, uri, maxDimensionPx = 640, jpegQuality = 72)
                if (b64 != null) bannerBase64 = b64
            }
        }
    }

    // Zero-permission Android Photo Picker for Screenshots (up to 3)
    val screenshotPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val remaining = (3 - screenshots.size).coerceAtLeast(0)
                uris.take(remaining).forEach { uri ->
                    val b64 = ImageUtils.uriToBase64Thumbnail(context, uri, maxDimensionPx = 420, jpegQuality = 68)
                    if (b64 != null) screenshots.add(b64)
                }
            }
        }
    }

    // Zero-permission Storage Access Framework picker for .apk file
    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedApkUri = uri
            val (name, sizeLabel) = ImageUtils.readDocumentMetadata(context, uri)
            apkFileName = name
            apkSizeLabel = sizeLabel
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = VexSurface,
        unfocusedContainerColor = VexSurface,
        focusedBorderColor = NeonCyan,
        unfocusedBorderColor = VexOutline,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        cursorColor = NeonCyan,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Header bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("publish_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar publicador", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = "Publicar APK",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Comparte tu build con la comunidad VexLink",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            // App Icon Picker + Quick Metadata Row
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VexSurface,
                border = BorderStroke(1.dp, VexOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp),
                ) {
                    val iconBmp = remember(iconBase64) {
                        iconBase64?.let { ImageUtils.decodeBase64ToBitmap(it)?.asImageBitmap() }
                    }
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(listOf(NeonCyan, NeonViolet)),
                                shape = RoundedCornerShape(18.dp),
                            )
                            .background(VexSurfaceHigh)
                            .clickable {
                                iconPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("publish_icon_picker"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (iconBmp != null) {
                            Image(
                                bitmap = iconBmp,
                                contentDescription = "Ícono seleccionado",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = "Subir ícono",
                                tint = NeonCyan,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ícono de la app",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (iconBase64 != null) "Ícono listo · toca para cambiar" else "Toca el recuadro para elegir desde galería",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                        )
                    }
                }
            }

            // 16:9 App Banner Picker with live preview & built-in presets
            val bannerBmp = remember(bannerBase64) {
                bannerBase64?.let { ImageUtils.decodeBase64ToBitmap(it)?.asImageBitmap() }
            }
            val iconPreviewBmp = remember(iconBase64) {
                iconBase64?.let { ImageUtils.decodeBase64ToBitmap(it)?.asImageBitmap() }
            }
            val presetBannerRes = when (selectedPresetBanner) {
                "soundpulse" -> R.drawable.img_app_soundpulse
                "netshield" -> R.drawable.img_app_netshield
                else -> R.drawable.img_app_hyperlauncher
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VexSurface,
                border = BorderStroke(1.dp, VexOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Banner de la app (16:9)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (bannerBmp != null) "Banner personalizado listo" else "Sube una portada para destacar tu APK en el inicio",
                                style = MaterialTheme.typography.bodySmall,
                                color = VexTextSecondary,
                            )
                        }
                        if (bannerBase64 != null) {
                            IconButton(
                                onClick = { bannerBase64 = null },
                                modifier = Modifier.testTag("publish_banner_clear_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Quitar banner personalizado",
                                    tint = NeonRose,
                                )
                            }
                        }
                    }

                    // Live 16:9 Preview Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 1.dp,
                                color = if (bannerBmp != null) NeonCyan.copy(alpha = 0.65f) else VexOutline,
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable {
                                bannerPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("publish_banner_preview"),
                    ) {
                        if (bannerBmp != null) {
                            Image(
                                bitmap = bannerBmp,
                                contentDescription = "Vista previa del banner personalizado",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Image(
                                painter = painterResource(presetBannerRes),
                                contentDescription = "Vista previa del banner de plantilla",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                                    )
                                ),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VexSurfaceHigh)
                                    .border(0.8.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (iconPreviewBmp != null) {
                                    Image(
                                        bitmap = iconPreviewBmp,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Android,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title.trim().ifBlank { "Tu aplicación" },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "$category · v${version.trim().ifBlank { "1.0.0" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedButton(
                            onClick = {
                                bannerPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.9.dp, NeonCyan.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("publish_banner_upload_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (bannerBase64 != null) "Cambiar" else "Subir banner",
                                color = NeonCyan,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                        listOf(
                            "hyperlauncher" to "Cyber",
                            "soundpulse" to "Audio",
                            "netshield" to "Escudo",
                        ).forEach { (key, label) ->
                            val isSelected = bannerBase64 == null && selectedPresetBanner == key
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    bannerBase64 = null
                                    selectedPresetBanner = key
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = VexSurfaceHigh,
                                    labelColor = VexTextSecondary,
                                    selectedContainerColor = NeonViolet.copy(alpha = 0.25f),
                                    selectedLabelColor = NeonCyan,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = VexOutline,
                                    selectedBorderColor = NeonCyan,
                                ),
                                modifier = Modifier.testTag("publish_banner_preset_$key"),
                            )
                        }
                    }
                }
            }

            // Title & Version
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(60); validationError = null },
                    label = { Text("Título *") },
                    placeholder = { Text("Ej. NovaShell") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1.7f)
                        .testTag("publish_title_input"),
                )
                OutlinedTextField(
                    value = version,
                    onValueChange = { version = it.take(24) },
                    label = { Text("Versión") },
                    placeholder = { Text("1.0.0") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("publish_version_input"),
                )
            }

            // Category chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    publishCategories.forEach { cat ->
                        val selected = category == cat
                        FilterChip(
                            selected = selected,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = VexSurface,
                                labelColor = VexTextSecondary,
                                selectedContainerColor = NeonViolet.copy(alpha = 0.25f),
                                selectedLabelColor = NeonCyan,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = VexOutline,
                                selectedBorderColor = NeonCyan,
                            ),
                        )
                    }
                }
            }

            // Description + AI Generator Button
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Descripción *",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VexSurfaceHigh,
                        border = BorderStroke(
                            width = 0.8.dp,
                            brush = Brush.linearGradient(
                                listOf(NeonCyan.copy(alpha = 0.55f), NeonViolet.copy(alpha = 0.55f))
                            ),
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = !isGeneratingAi && !isPublishing) {
                                val cleanTitle = title.trim()
                                if (cleanTitle.length < 2) {
                                    validationError = "Escribe primero el título para generar la descripción con IA."
                                } else {
                                    validationError = null
                                    onGenerateAiDescription(
                                        cleanTitle,
                                        version.trim().ifBlank { "1.0.0" },
                                        category,
                                        { partial -> description = partial.take(1200) },
                                        { err -> validationError = err },
                                    )
                                }
                            }
                            .testTag("publish_generate_ai_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            if (isGeneratingAi) {
                                CircularProgressIndicator(
                                    color = NeonCyan,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(14.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Generar con IA",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isGeneratingAi) "Mejorando..." else "Mejorar descripción con IA",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = NeonCyan,
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(1200); validationError = null },
                    placeholder = { Text("Explica qué hace tu APK, novedades y requisitos...") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_description_input"),
                )
            }

            // Screenshots Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Capturas de pantalla (${screenshots.size}/3)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (screenshots.size < 3) {
                        OutlinedButton(
                            onClick = {
                                screenshotPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("publish_screenshots_button"),
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Galería", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                if (screenshots.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(screenshots) { index, shot ->
                            val bmp = remember(shot) { ImageUtils.decodeBase64ToBitmap(shot)?.asImageBitmap() }
                            Box(
                                modifier = Modifier
                                    .width(170.dp)
                                    .height(104.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, VexOutline, RoundedCornerShape(14.dp)),
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = "Captura ${index + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                IconButton(
                                    onClick = { screenshots.removeAt(index) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(VexObsidian.copy(alpha = 0.65f)),
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Quitar captura",
                                        tint = NeonRose,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Download Link (REQUIRED so every phone downloads & installs the REAL app) + Optional local APK pre-scanner
            val detectedSource = remember(apkUrl, apkFileName) {
                detectDownloadSource(apkUrl, apkFileName)
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VexSurface,
                border = BorderStroke(0.8.dp, VexOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = "Enlace real de descarga *",
                        style = MaterialTheme.typography.titleSmall,
                        color = VexTextPrimary,
                    )
                    Text(
                        text = "Obligatorio para que otros dispositivos descarguen e instalen ESTA app real y no otro archivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VexTextSecondary,
                    )

                    OutlinedTextField(
                        value = apkUrl,
                        onValueChange = { apkUrl = it.take(500); validationError = null },
                        label = { Text("GitHub Releases, Drive, Dropbox o URL .apk *") },
                        placeholder = { Text("https://github.com/usuario/repo/releases/latest/download/app.apk", color = VexTextMuted) },
                        leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, tint = NeonCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("publish_apk_url_input"),
                    )

                    if (apkUrl.trim().isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = NeonCyan.copy(alpha = 0.1f),
                            border = BorderStroke(0.6.dp, NeonCyan.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("publish_detected_platform_badge"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = detectedSource.badgeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = NeonCyan,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Tip: con GitHub Releases, Dropbox o Drive la app se descarga e instala directo dentro de VexLink.",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexTextMuted,
                    )

                    // Optional local APK file pre-scanner
                    OutlinedButton(
                        onClick = {
                            apkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream", "*/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.8.dp, NeonEmerald.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("publish_apk_file_button"),
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (apkFileName.isBlank()) "Pre-escanear tu .apk local (opcional)" else "Cambiar .apk pre-escaneado",
                            color = NeonEmerald,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }

                    if (apkFileName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexSurfaceHigh,
                            border = BorderStroke(0.6.dp, VexOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Android, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = apkFileName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = VexTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${apkSizeLabel.ifBlank { "Tamaño desconocido" }} · Se escaneará con VexShield",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexTextSecondary,
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        selectedApkUri = null
                                        apkFileName = ""
                                        apkSizeLabel = ""
                                    },
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Quitar archivo", tint = VexTextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (!validationError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = validationError ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanDesc = description.trim()
                    val cleanUrl = apkUrl.trim()
                    when {
                        cleanTitle.length < 2 -> validationError = "Escribe un título de al menos 2 caracteres."
                        cleanDesc.length < 5 -> validationError = "Escribe una descripción de al menos 5 caracteres."
                        !(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) ->
                            validationError = "Pega un enlace de descarga real (https://...) de GitHub Releases, Drive, Dropbox o MediaFire para que los usuarios puedan instalar tu app."
                        else -> {
                            validationError = null
                            val cleanVersion = version.trim().ifBlank { "1.0.0" }
                            val resolvedFileName = apkFileName.ifBlank {
                                "${cleanTitle.lowercase().replace(" ", "-")}-$cleanVersion.apk"
                            }
                            val resolvedPresetKey = if (bannerBase64 == null) selectedPresetBanner else ""
                            val publishCallback: () -> Unit = {
                                onPublish(
                                    cleanTitle,
                                    cleanVersion,
                                    category,
                                    cleanDesc,
                                    cleanUrl,
                                    resolvedFileName,
                                    apkSizeLabel.ifBlank { "12.0 MB" },
                                    iconBase64,
                                    bannerBase64,
                                    screenshots.toList(),
                                    resolvedPresetKey,
                                )
                            }
                            startSecurityVerification(
                                localUri = selectedApkUri,
                                urlToScan = cleanUrl,
                                displayName = resolvedFileName,
                                publishAction = publishCallback,
                            )
                        }
                    }
                },
                enabled = !isPublishing,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = VexObsidian,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_submit_button"),
            ) {
                if (isPublishing) {
                    CircularProgressIndicator(color = VexObsidian, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Publicando...", style = MaterialTheme.typography.titleSmall)
                } else {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Publicar en VexLink",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = NeonEmerald,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Protegido con VexShield · Verificamos cada APK antes de publicar",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextMuted,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showSecurityDialog) {
        ApkSecurityScanDialog(
            isScanning = isScanningApk,
            scanProgress = scanProgress,
            scanStatusLabel = scanStatusLabel,
            report = scanReport,
            onCancel = {
                showSecurityDialog = false
                isScanningApk = false
                pendingPublishAction = null
            },
            onConfirmPublish = {
                val action = pendingPublishAction
                showSecurityDialog = false
                pendingPublishAction = null
                action?.invoke()
            },
        )
    }
}
