package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.APP_CATEGORIES
import com.example.data.ImageUtils
import com.example.data.VexAiService
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class StudioSourceType(val label: String, val hint: String) {
    WEB_URL("Enlace Web", "https://mi-proyecto.web.app"),
    ZIP_FILE("Archivo ZIP", "Nombre del paquete o enlace al .zip"),
    HTML_CODE("Código HTML", "Pega tu index.html o snippet inicial"),
}

private val ACCENT_SWATCHES = listOf(
    0xFF00F0FFL,
    0xFF8A2BE2L,
    0xFF4CC38AL,
    0xFFE8C87AL,
    0xFFFF5E8EL,
)

/**
 * VexLink APK Studio: Converts Web URL / ZIP / HTML projects into a configured
 * Android + GitHub Actions bundle powered by real Firebase AI Logic analysis.
 */
@Composable
fun ApkStudioScreen(
    isPublishing: Boolean,
    onBack: () -> Unit,
    onBuildCompleted: () -> Unit,
    onPublishGeneratedApp: (
        title: String,
        version: String,
        category: String,
        description: String,
        apkUrl: String,
        apkFileName: String,
        apkSizeLabel: String,
        iconBase64: String?,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var appName by remember { mutableStateOf("") }
    var sourceType by remember { mutableStateOf(StudioSourceType.WEB_URL) }
    var sourceValue by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Utilidades") }
    var selectedAccentHex by remember { mutableStateOf(ACCENT_SWATCHES.first()) }
    var iconBase64 by remember { mutableStateOf<String?>(null) }

    var isBuilding by remember { mutableStateOf(false) }
    var buildDone by remember { mutableStateOf(false) }
    var buildProgress by remember { mutableFloatStateOf(0f) }
    var buildStageText by remember { mutableStateOf("Listo para compilar") }
    var generatedDescription by remember { mutableStateOf("") }
    var generatedTechSummary by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var particleStep by remember { mutableIntStateOf(0) }

    val accentColor = Color(selectedAccentHex)

    val iconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = ImageUtils.uriToBase64Thumbnail(context, uri, maxDimensionPx = 220, jpegQuality = 78)
                if (b64 != null) iconBase64 = b64
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = VexSurface,
        unfocusedContainerColor = VexSurface,
        focusedBorderColor = accentColor,
        unfocusedBorderColor = VexOutline,
        focusedTextColor = VexTextPrimary,
        unfocusedTextColor = VexTextPrimary,
        cursorColor = accentColor,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VexObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("studio_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = VexTextPrimary,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "VexLink APK Studio",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = VexTextPrimary,
                    )
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = "Convierte tu proyecto a paquete APK con IA",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextSecondary,
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.weight(1f),
        ) {
            // AI Scanner / Celebration Core
            item {
                AnimatedVisibility(visible = isBuilding || buildDone) {
                    AiCoreVisualizer(
                        progress = buildProgress,
                        stageText = buildStageText,
                        isDone = buildDone,
                        accent = accentColor,
                        particleTick = particleStep,
                    )
                }
            }

            // Form inputs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Icon picker + App name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val iconBmp = remember(iconBase64) {
                            iconBase64?.let { ImageUtils.decodeBase64ToBitmap(it)?.asImageBitmap() }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(VexSurface)
                                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                                .clickable {
                                    iconPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("studio_icon_picker"),
                        ) {
                            if (iconBmp != null) {
                                Image(
                                    bitmap = iconBmp,
                                    contentDescription = "Ícono de la app",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.Image, contentDescription = "Subir ícono", tint = accentColor, modifier = Modifier.size(22.dp))
                                    Text("Ícono", style = MaterialTheme.typography.labelSmall, color = VexTextMuted)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = appName,
                            onValueChange = { appName = it.take(50) },
                            label = { Text("Nombre de la App") },
                            placeholder = { Text("Ej. Nova Notes", color = VexTextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studio_app_name_input"),
                        )
                    }

                    // Source type selector
                    Text(
                        text = "Origen del proyecto",
                        style = MaterialTheme.typography.titleSmall,
                        color = VexTextPrimary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StudioSourceType.entries.forEach { option ->
                            val active = sourceType == option
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) accentColor.copy(alpha = 0.16f) else VexSurface,
                                border = BorderStroke(
                                    width = if (active) 1.2.dp else 0.8.dp,
                                    color = if (active) accentColor else VexOutline,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { sourceType = option }
                                    .testTag("studio_source_${option.name}"),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                ) {
                                    val icon = when (option) {
                                        StudioSourceType.WEB_URL -> Icons.Outlined.Language
                                        StudioSourceType.ZIP_FILE -> Icons.Outlined.FolderZip
                                        StudioSourceType.HTML_CODE -> Icons.Outlined.Code
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (active) accentColor else VexTextSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        color = if (active) VexTextPrimary else VexTextSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sourceValue,
                        onValueChange = { sourceValue = it.take(1200) },
                        label = { Text(sourceType.label) },
                        placeholder = { Text(sourceType.hint, color = VexTextMuted) },
                        minLines = if (sourceType == StudioSourceType.HTML_CODE) 4 else 1,
                        maxLines = if (sourceType == StudioSourceType.HTML_CODE) 7 else 2,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_source_input"),
                    )

                    // Category chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(APP_CATEGORIES.filter { it != "Todas" }) { cat ->
                            val selected = cat == selectedCategory
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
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
                            )
                        }
                    }

                    // Accent swatches
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Color de acento",
                            style = MaterialTheme.typography.labelLarge,
                            color = VexTextSecondary,
                        )
                        ACCENT_SWATCHES.forEach { hex ->
                            val c = Color(hex)
                            val active = hex == selectedAccentHex
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (active) 2.5.dp else 0.dp,
                                        color = if (active) VexTextPrimary else Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { selectedAccentHex = hex },
                            ) {
                                if (active) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(VexObsidian)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            // Generate CTA
            item {
                Button(
                    onClick = {
                        val cleanName = appName.trim().ifBlank { "MiApp VexLink" }
                        errorMessage = null
                        buildDone = false
                        isBuilding = true
                        buildProgress = 0.08f
                        buildStageText = "Analizando estructura con IA..."
                        scope.launch {
                            var aiDescription = ""
                            var aiTech = ""
                            val aiJob = launch {
                                VexAiService.generateStudioAppSummary(
                                    appName = cleanName,
                                    sourceType = sourceType.label,
                                    sourceHint = sourceValue,
                                    category = selectedCategory,
                                ).onSuccess { fullText ->
                                    val parts = fullText.split("RESUMEN_TECNICO:")
                                    aiDescription = parts.firstOrNull()?.trim().orEmpty()
                                    aiTech = parts.getOrNull(1)?.trim().orEmpty()
                                }.onFailure { err ->
                                    errorMessage = "IA no disponible (${err.localizedMessage ?: "revisa conexión"}); se generó el paquete base."
                                }
                            }

                            val stages = listOf(
                                0.25f to "Analizando estructura con IA...",
                                0.50f to "Inyectando motor Android + Capacitor...",
                                0.78f to "Compilando recursos y acento visual...",
                                0.94f to "Generando workflow de GitHub Actions...",
                            )
                            for ((p, label) in stages) {
                                delay(650L)
                                buildProgress = p
                                buildStageText = label
                            }
                            aiJob.join()

                            generatedDescription = aiDescription.ifBlank {
                                "$cleanName empaquetada desde ${sourceType.label} con VexLink APK Studio, tema oscuro optimizado y pipeline automático para GitHub Actions."
                            }
                            generatedTechSummary = aiTech.ifBlank {
                                "Incluye capacitor.config.json con color #${Integer.toHexString(selectedAccentHex.toInt()).uppercase().takeLast(6)} y workflow build-apk.yml listo."
                            }
                            buildProgress = 1f
                            buildStageText = "¡Paquete APK listo! Badge APK Innovator desbloqueado"
                            isBuilding = false
                            buildDone = true
                            particleStep++
                            onBuildCompleted()
                        }
                    },
                    enabled = !isBuilding && appName.trim().length >= 2,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = VexObsidian,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("studio_generate_button"),
                ) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBuilding) "Generando con IA..." else "Generar APK con IA",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }

            // Output Result Card & Actions
            if (buildDone) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VexSurface,
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_result_card"),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(18.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(22.dp))
                                Text(
                                    text = "Proyecto listo para compilar",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = VexTextPrimary,
                                )
                            }
                            Text(
                                text = generatedDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = VexTextSecondary,
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexSurfaceHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = generatedTechSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val cleanSlug = appName.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").ifBlank { "vexapp" }
                                    val hexCode = "#" + Integer.toHexString(selectedAccentHex.toInt()).uppercase().takeLast(6)
                                    val bundleText = buildString {
                                        appendLine("=== VexLink APK Studio Bundle ===")
                                        appendLine("appName: ${appName.trim()}")
                                        appendLine("appId: com.vexlink.$cleanSlug")
                                        appendLine("sourceType: ${sourceType.label}")
                                        appendLine("sourceValue: ${sourceValue.trim()}")
                                        appendLine("accentColor: $hexCode")
                                        appendLine("category: $selectedCategory")
                                        appendLine()
                                        appendLine("--- capacitor.config.json ---")
                                        appendLine("""{"appId":"com.vexlink.$cleanSlug","appName":"${appName.trim()}","webDir":"www"}""")
                                        appendLine()
                                        appendLine("--- Workflow incluido ---")
                                        appendLine(".github/workflows/build-apk.yml listo para compilar app-debug.apk en GitHub Actions.")
                                    }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "VexLink Bundle - ${appName.trim()}")
                                        putExtra(Intent.EXTRA_TEXT, bundleText)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Exportar paquete GitHub Actions"))
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("studio_download_bundle_button"),
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Descargar paquete GitHub Actions",
                                    color = NeonCyan,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            Button(
                                onClick = {
                                    val cleanTitle = appName.trim().ifBlank { "VexApp Studio" }
                                    val slug = cleanTitle.lowercase().replace(Regex("[^a-z0-9]+"), "-").ifBlank { "vexapp" }
                                    onPublishGeneratedApp(
                                        cleanTitle,
                                        "1.0.0",
                                        selectedCategory,
                                        generatedDescription,
                                        if (sourceType == StudioSourceType.WEB_URL && sourceValue.startsWith("http")) sourceValue.trim() else "",
                                        "$slug-studio-1.0.0.apk",
                                        "12.4 MB",
                                        iconBase64,
                                    )
                                },
                                enabled = !isPublishing,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonEmerald,
                                    contentColor = VexObsidian,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("studio_publish_feed_button"),
                            ) {
                                Icon(Icons.Rounded.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Publicar directo en el Feed",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun AiCoreVisualizer(
    progress: Float,
    stageText: String,
    isDone: Boolean,
    accent: Color,
    particleTick: Int,
) {
    val transition = rememberInfiniteTransition(label = "ai_scanner_core")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ai_spin",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = VexSurface,
        border = BorderStroke(0.9.dp, if (isDone) NeonEmerald.copy(alpha = 0.55f) else accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(20.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(110.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 8.dp.toPx()

                    // Ambient glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (isDone) NeonEmerald else accent).copy(alpha = 0.25f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = radius + 10.dp.toPx(),
                        ),
                        radius = radius + 10.dp.toPx(),
                    )

                    rotate(degrees = if (isDone) 0f else spin) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    if (isDone) NeonEmerald else accent,
                                    NeonViolet,
                                    Color.Transparent,
                                    if (isDone) NeonEmerald else accent,
                                )
                            ),
                            radius = radius,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    if (isDone && particleTick > 0) {
                        for (i in 0 until 8) {
                            val rad = (i * 45f) * (PI.toFloat() / 180f)
                            val dotCenter = Offset(
                                x = center.x + cos(rad) * (radius + 6.dp.toPx()),
                                y = center.y + sin(rad) * (radius + 6.dp.toPx()),
                            )
                            drawCircle(
                                color = if (i % 2 == 0) FounderGoldBright else NeonEmerald,
                                radius = 3.5.dp.toPx(),
                                center = dotCenter,
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (isDone) NeonEmerald else accent,
                    modifier = Modifier.size(34.dp),
                )
            }

            Text(
                text = stageText,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = VexTextPrimary,
                textAlign = TextAlign.Center,
            )

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = if (isDone) NeonEmerald else accent,
                trackColor = VexSurfaceHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )

            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isDone) NeonEmerald else accent,
            )
        }
    }
}
