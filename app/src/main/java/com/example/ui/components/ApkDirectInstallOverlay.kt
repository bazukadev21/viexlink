package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.ApkDirectInstaller
import com.example.data.ApkSafetyLevel
import com.example.data.ApkSecurityReport
import com.example.data.ApkSecurityScanner
import com.example.data.DirectDownloadResult
import com.example.data.VexApp
import com.example.ui.theme.NeonAmber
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private sealed interface InstallerPhase {
    data object Downloading : InstallerPhase
    data object Verifying : InstallerPhase
    data class SafetyWarning(val file: File, val report: ApkSecurityReport) : InstallerPhase
    data class NeedInstallPermission(val file: File, val report: ApkSecurityReport) : InstallerPhase
    data class LaunchingInstaller(val file: File) : InstallerPhase
    data class CompletedPrompt(val fileName: String, val archiveInfo: ApkDirectInstaller.ApkArchiveInfo? = null) : InstallerPhase
    data class MissingDownloadUrl(val appTitle: String) : InstallerPhase
    data class ExternalPageNeeded(val url: String, val platformName: String) : InstallerPhase
    data class Error(val message: String, val fallbackUrl: String = "") : InstallerPhase
}

/**
 * Real-time direct in-app APK installer overlay.
 * Downloads APKs directly into VexLink's private cache with byte-level animated progress,
 * scans the binary with VexShield, requests Android's "install unknown apps" permission when
 * needed (auto-resuming on return), and opens Android's native Package Installer via FileProvider.
 */
@Composable
fun ApkDirectInstallOverlay(
    app: VexApp,
    standaloneLocalMode: Boolean = false,
    onDismiss: () -> Unit,
    onInstalledTriggered: (VexApp) -> Unit = {},
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var phase by remember(app.id) { mutableStateOf<InstallerPhase>(InstallerPhase.Downloading) }
    var progress by remember(app.id) { mutableFloatStateOf(0f) }
    var downloadedBytes by remember(app.id) { mutableLongStateOf(0L) }
    var totalBytes by remember(app.id) { mutableLongStateOf(-1L) }
    var speedBytesPerSec by remember(app.id) { mutableLongStateOf(0L) }
    var acceptedRisk by remember(app.id) { mutableStateOf(false) }

    val safeFileName = remember(app.id, app.apkFileName, app.title, app.version) {
        ApkDirectInstaller.buildSafeFileName(app.title, app.version, app.apkFileName)
    }

    fun proceedToInstall(file: File, report: ApkSecurityReport) {
        if (!ApkDirectInstaller.canInstallPackages(context)) {
            phase = InstallerPhase.NeedInstallPermission(file, report)
            return
        }
        val archiveInfo = ApkDirectInstaller.readApkArchiveInfo(context, file)
        phase = InstallerPhase.LaunchingInstaller(file)
        val launched = ApkDirectInstaller.launchSystemInstaller(context, file)
        if (launched) {
            onInstalledTriggered(app)
            phase = InstallerPhase.CompletedPrompt(file.name, archiveInfo)
        } else {
            phase = InstallerPhase.Error(
                "Android no pudo abrir el instalador para este paquete. Verifica que sea un APK compatible.",
                fallbackUrl = app.apkUrl,
            )
        }
    }

    suspend fun verifyAndInstall(file: File, displayName: String) {
        phase = InstallerPhase.Verifying
        progress = 0.92f
        val report = ApkSecurityScanner.scanApkFile(file, displayName)
        delay(550L)
        progress = 1f
        if (report.level == ApkSafetyLevel.SAFE) {
            proceedToInstall(file, report)
        } else {
            acceptedRisk = false
            phase = InstallerPhase.SafetyWarning(file, report)
        }
    }

    // Allows user to pick an APK already downloaded on their phone and install it right inside VexLink
    val localApkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                phase = InstallerPhase.Downloading
                progress = 0.1f
                when (val result = ApkDirectInstaller.copyUriToApkCache(
                    context = context,
                    uri = uri,
                    fallbackName = safeFileName,
                    onProgress = { copied, total ->
                        downloadedBytes = copied
                        totalBytes = total
                        progress = if (total > 0) (copied.toFloat() / total.toFloat()).coerceIn(0.1f, 0.88f) else 0.5f
                    },
                )) {
                    is DirectDownloadResult.Success -> verifyAndInstall(result.apkFile, result.fileName)
                    is DirectDownloadResult.Error -> phase = InstallerPhase.Error(result.message, app.apkUrl)
                    is DirectDownloadResult.RequiresExternalPage -> Unit
                }
            }
        }
    }

    // Auto-resume installation as soon as the user enables "Permitir desde esta fuente" in Android Settings
    DisposableEffect(lifecycleOwner, phase) {
        val observer = LifecycleEventObserver { _, event ->
            val current = phase
            if (event == Lifecycle.Event.ON_RESUME && current is InstallerPhase.NeedInstallPermission) {
                if (ApkDirectInstaller.canInstallPackages(context)) {
                    proceedToInstall(current.file, current.report)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Kick off direct download automatically when overlay opens
    LaunchedEffect(app.id, app.apkUrl, standaloneLocalMode) {
        if (standaloneLocalMode) {
            phase = InstallerPhase.ExternalPageNeeded(url = "", platformName = "Archivo local")
            return@LaunchedEffect
        }
        if (app.apkUrl.isBlank()) {
            // Never trick users into picking an unrelated file from their phone for a store app
            phase = InstallerPhase.MissingDownloadUrl(app.title)
            return@LaunchedEffect
        }
        phase = InstallerPhase.Downloading
        progress = 0.05f
        val result = ApkDirectInstaller.downloadApkWithProgress(
            context = context,
            rawUrl = app.apkUrl,
            fileName = safeFileName,
            onProgress = { dl, total, speed ->
                downloadedBytes = dl
                totalBytes = total
                speedBytesPerSec = speed
                progress = if (total > 0) (dl.toFloat() / total.toFloat()).coerceIn(0.05f, 0.88f) else 0.45f
            },
        )
        when (result) {
            is DirectDownloadResult.Success -> verifyAndInstall(result.apkFile, result.fileName)
            is DirectDownloadResult.RequiresExternalPage -> {
                phase = InstallerPhase.ExternalPageNeeded(result.url, result.platformName)
            }
            is DirectDownloadResult.Error -> {
                phase = InstallerPhase.Error(result.message, app.apkUrl)
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (phase !is InstallerPhase.Downloading && phase !is InstallerPhase.Verifying) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = phase !is InstallerPhase.Downloading && phase !is InstallerPhase.Verifying,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VexSurface,
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("apk_direct_installer_overlay"),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NeonCyan.copy(alpha = 0.14f)),
                        ) {
                            Icon(Icons.Rounded.Android, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Instalador VexLink",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = VexTextPrimary,
                            )
                            Text(
                                text = "${app.title} · v${app.version}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                                maxLines = 1,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("installer_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar instalador", tint = VexTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4-Step indicator strip
                val activeStep = when (phase) {
                    is InstallerPhase.Downloading -> 0
                    is InstallerPhase.Verifying, is InstallerPhase.SafetyWarning -> 1
                    is InstallerPhase.NeedInstallPermission -> 2
                    is InstallerPhase.LaunchingInstaller, is InstallerPhase.CompletedPrompt -> 3
                    else -> 0
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf("Descarga", "Escaneo", "Permiso", "Instalar").forEachIndexed { idx, label ->
                        val active = idx <= activeStep && phase !is InstallerPhase.Error
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) NeonCyan.copy(alpha = 0.16f) else VexSurfaceHigh,
                            border = BorderStroke(0.7.dp, if (active) NeonCyan.copy(alpha = 0.6f) else VexOutline),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (idx == activeStep) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (active) NeonCyan else VexTextMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 5.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                when (val current = phase) {
                    is InstallerPhase.Downloading, is InstallerPhase.Verifying, is InstallerPhase.LaunchingInstaller -> {
                        val infinite = rememberInfiniteTransition(label = "installer_ring")
                        val rotation by infinite.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
                            label = "ring_rot",
                        )
                        val pulse by infinite.animateFloat(
                            initialValue = 0.9f,
                            targetValue = 1.07f,
                            animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                            label = "ring_pulse",
                        )
                        val animProgress by animateFloatAsState(
                            targetValue = progress.coerceIn(0f, 1f),
                            animationSpec = tween(220),
                            label = "inst_prog",
                        )
                        val isVerifying = current is InstallerPhase.Verifying
                        val color = if (isVerifying) NeonEmerald else NeonCyan

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(118.dp),
                        ) {
                            Canvas(modifier = Modifier.size(114.dp)) {
                                drawArc(
                                    color = VexSurfaceHigh,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(NeonCyan, NeonViolet, NeonEmerald, NeonCyan)),
                                    startAngle = if (totalBytes > 0 && !isVerifying) -90f else rotation,
                                    sweepAngle = if (totalBytes > 0 && !isVerifying) (animProgress * 360f).coerceAtLeast(18f) else 190f,
                                    useCenter = false,
                                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = when (current) {
                                        is InstallerPhase.Verifying -> Icons.Rounded.Shield
                                        is InstallerPhase.LaunchingInstaller -> Icons.Rounded.InstallMobile
                                        else -> Icons.Rounded.Download
                                    },
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size((28 * pulse).dp),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${(animProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VexTextPrimary,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = when (current) {
                                is InstallerPhase.Verifying -> "Analizando seguridad del APK…"
                                is InstallerPhase.LaunchingInstaller -> "Abriendo instalador de Android…"
                                else -> "Descargando directo a tu celular…"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = VexTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val detail = when {
                            isVerifying -> "Verificando firma, manifiesto y permisos con VexShield"
                            totalBytes > 0L -> "${ApkDirectInstaller.formatBytes(downloadedBytes)} / ${ApkDirectInstaller.formatBytes(totalBytes)} · ${ApkDirectInstaller.formatBytes(speedBytesPerSec)}/s"
                            downloadedBytes > 0L -> "${ApkDirectInstaller.formatBytes(downloadedBytes)} recibidos…"
                            else -> "Conectando al servidor…"
                        }
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { animProgress },
                            color = color,
                            trackColor = VexSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }

                    is InstallerPhase.SafetyWarning -> {
                        val accent = if (current.report.level == ApkSafetyLevel.HIGH_RISK) NeonRose else NeonAmber
                        Icon(
                            imageVector = Icons.Rounded.GppMaybe,
                            contentDescription = "Advertencia",
                            tint = accent,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Advertencia antes de instalar",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        current.report.findings.forEach { finding ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = accent.copy(alpha = 0.1f),
                                border = BorderStroke(0.7.dp, accent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.padding(10.dp),
                                ) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(finding.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent)
                                        Text(finding.detail, style = MaterialTheme.typography.bodySmall, color = VexTextSecondary)
                                    }
                                }
                            }
                        }

                        if (!current.report.blockUpload) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexSurfaceHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { acceptedRisk = !acceptedRisk },
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                                    Checkbox(
                                        checked = acceptedRisk,
                                        onCheckedChange = { acceptedRisk = it },
                                        colors = CheckboxDefaults.colors(checkedColor = accent, checkmarkColor = VexObsidian),
                                    )
                                    Text(
                                        text = "Entiendo el riesgo y deseo instalar este APK bajo mi propia responsabilidad.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VexTextPrimary,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    current.file.delete()
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Text("Cancelar", color = VexTextPrimary)
                            }
                            if (!current.report.blockUpload) {
                                Button(
                                    onClick = { proceedToInstall(current.file, current.report) },
                                    enabled = acceptedRisk,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = VexObsidian),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(48.dp),
                                ) {
                                    Text("Instalar igual", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    is InstallerPhase.NeedInstallPermission -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(NeonAmber.copy(alpha = 0.16f)),
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Permite instalar apps desde VexLink",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = VexTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Android pide tu permiso una sola vez para instalar APKs directo sin salir al navegador. Activa \"Permitir desde esta fuente\" y regresa: la instalación seguirá sola.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { ApkDirectInstaller.openUnknownSourcesSettings(context) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonAmber, contentColor = VexObsidian),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("installer_grant_permission_button"),
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Conceder permiso ahora", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("Más tarde", color = VexTextSecondary)
                        }
                    }

                    is InstallerPhase.CompletedPrompt -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(NeonEmerald.copy(alpha = 0.16f)),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(38.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Instalador listo en tu pantalla",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeonEmerald,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (current.archiveInfo != null) {
                                "Confirma \"Instalar\" en Android para instalar ${current.archiveInfo.appLabel} v${current.archiveInfo.versionName} (${current.archiveInfo.packageName})."
                            } else {
                                "Confirma \"Instalar\" en la ventana de Android para completar ${current.fileName} en tu celular."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = VexObsidian),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("Listo", fontWeight = FontWeight.Bold)
                        }
                    }

                    is InstallerPhase.MissingDownloadUrl -> {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Sin enlace de descarga",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeonAmber,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "El creador de «${current.appTitle}» aún no agregó un enlace directo (GitHub Releases, Dropbox o Google Drive) para descargar el APK real a otros celulares.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = VexObsidian),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("Entendido", fontWeight = FontWeight.Bold)
                        }
                    }

                    is InstallerPhase.ExternalPageNeeded -> {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (current.url.isBlank()) "Instala un APK desde tu celular" else "${current.platformName} usa descarga web",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = VexTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (current.url.isBlank()) {
                                "Elige el archivo .apk guardado en tu teléfono y VexLink lo verificará con VexShield e instalará directo."
                            } else {
                                "1) Descarga ${app.title} desde ${current.platformName}. 2) Cuando termine, pulsa \"Instalar APK ya descargado\" y elige ese archivo para verificarlo e instalarlo aquí mismo."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (current.url.isNotBlank()) {
                            Button(
                                onClick = {
                                    try {
                                        uriHandler.openUri(current.url)
                                    } catch (_: Exception) {
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = VexObsidian),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("1. Descargar desde ${current.platformName}", fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    localApkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream", "*/*"))
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("installer_pick_local_apk_button"),
                            ) {
                                Icon(Icons.Rounded.InstallMobile, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("2. Instalar APK ya descargado", color = NeonEmerald, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    localApkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream", "*/*"))
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = VexObsidian),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("installer_pick_local_apk_button"),
                            ) {
                                Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Elegir archivo .apk", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is InstallerPhase.Error -> {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = NeonRose, modifier = Modifier.size(46.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No se pudo instalar directo",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeonRose,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = current.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                localApkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream", "*/*"))
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = VexObsidian),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("Elegir APK local", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
