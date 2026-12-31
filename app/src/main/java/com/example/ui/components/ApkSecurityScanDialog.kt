package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ApkSafetyLevel
import com.example.data.ApkSecurityReport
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

/**
 * Animated pre-publish security verification dialog (VexShield).
 * Shown to every user uploading an APK or external download link.
 * Forces an explicit commitment checkbox whenever risks/warnings are detected,
 * and blocks disguised non-APK executables entirely.
 */
@Composable
fun ApkSecurityScanDialog(
    isScanning: Boolean,
    scanProgress: Float,
    scanStatusLabel: String,
    report: ApkSecurityReport?,
    onCancel: () -> Unit,
    onConfirmPublish: () -> Unit,
) {
    var acceptedCommitment by remember(report) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isScanning) onCancel() },
        properties = DialogProperties(
            dismissOnBackPress = !isScanning,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VexSurface,
            border = BorderStroke(
                width = 1.dp,
                color = when {
                    isScanning -> NeonCyan.copy(alpha = 0.5f)
                    report?.level == ApkSafetyLevel.SAFE -> NeonEmerald.copy(alpha = 0.55f)
                    report?.level == ApkSafetyLevel.WARNING -> NeonAmber.copy(alpha = 0.6f)
                    report?.level == ApkSafetyLevel.HIGH_RISK -> NeonRose.copy(alpha = 0.65f)
                    else -> VexOutline
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("apk_security_scan_dialog"),
        ) {
            if (isScanning || report == null) {
                ScanningBody(
                    progress = scanProgress,
                    statusLabel = scanStatusLabel,
                )
            } else {
                ScanResultBody(
                    report = report,
                    acceptedCommitment = acceptedCommitment,
                    onToggleCommitment = { acceptedCommitment = it },
                    onCancel = onCancel,
                    onConfirmPublish = onConfirmPublish,
                )
            }
        }
    }
}

@Composable
private fun ScanningBody(
    progress: Float,
    statusLabel: String,
) {
    val infinite = rememberInfiniteTransition(label = "vex_shield_scan")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
        label = "sweep",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            tween(780, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(220),
        label = "scan_progress",
    )

    val steps = listOf(
        "Comprobando cabecera e integridad del archivo",
        "Revisando estructura APK y firma digital",
        "Buscando permisos críticos y ejecutables ocultos",
        "Evaluando origen y reputación del enlace",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(110.dp),
        ) {
            Canvas(modifier = Modifier.size(106.dp)) {
                drawArc(
                    color = VexSurfaceHigh,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(NeonCyan, NeonViolet, NeonEmerald, NeonCyan)),
                    startAngle = sweepAngle,
                    sweepAngle = 220f,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size((66 * pulse).dp)
                    .clip(CircleShape)
                    .background(NeonCyan.copy(alpha = 0.14f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "Verificando seguridad",
                    tint = NeonCyan,
                    modifier = Modifier.size(34.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Verificando archivo con VexShield",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = VexTextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = statusLabel,
            style = MaterialTheme.typography.bodySmall,
            color = NeonCyan,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Análisis estático local",
                style = MaterialTheme.typography.labelSmall,
                color = VexTextMuted,
            )
            Text(
                text = "${(animatedProgress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = NeonCyan,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            color = NeonCyan,
            trackColor = VexSurfaceHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
        )

        Spacer(modifier = Modifier.height(16.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            steps.forEachIndexed { idx, label ->
                val threshold = (idx + 1) * 0.25f
                val done = animatedProgress >= threshold - 0.02f
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = if (done) NeonEmerald else VexTextMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (done) VexTextPrimary else VexTextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanResultBody(
    report: ApkSecurityReport,
    acceptedCommitment: Boolean,
    onToggleCommitment: (Boolean) -> Unit,
    onCancel: () -> Unit,
    onConfirmPublish: () -> Unit,
) {
    val accent = when (report.level) {
        ApkSafetyLevel.SAFE -> NeonEmerald
        ApkSafetyLevel.WARNING -> NeonAmber
        ApkSafetyLevel.HIGH_RISK -> NeonRose
    }
    val icon = when (report.level) {
        ApkSafetyLevel.SAFE -> Icons.Rounded.VerifiedUser
        ApkSafetyLevel.WARNING -> Icons.Rounded.GppMaybe
        ApkSafetyLevel.HIGH_RISK -> if (report.blockUpload) Icons.Rounded.Block else Icons.Rounded.GppBad
    }
    val headline = when {
        report.blockUpload -> "Archivo bloqueado por seguridad"
        report.level == ApkSafetyLevel.SAFE -> "Archivo verificado como seguro"
        report.level == ApkSafetyLevel.WARNING -> "Advertencia de seguridad detectada"
        else -> "¡Alerta de riesgo alto detectada!"
    }
    val needsCommitment = report.level != ApkSafetyLevel.SAFE && !report.blockUpload

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = report.level.label,
                    tint = accent,
                    modifier = Modifier.size(30.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
                Text(
                    text = "${report.targetLabel} · Puntuación ${report.score}/100",
                    style = MaterialTheme.typography.bodySmall,
                    color = VexTextSecondary,
                )
                if (!report.sha256Short.isNullOrBlank()) {
                    Text(
                        text = "SHA-256: ${report.sha256Short}…",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexTextMuted,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (report.findings.isNotEmpty()) {
            Text(
                text = "Hallazgos detectados",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = VexTextPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                report.findings.forEach { finding ->
                    val fColor = if (finding.severity == ApkSafetyLevel.HIGH_RISK) NeonRose else NeonAmber
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = fColor.copy(alpha = 0.10f),
                        border = BorderStroke(0.8.dp, fColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = fColor,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = finding.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = fColor,
                                )
                                Text(
                                    text = finding.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexTextSecondary,
                                    lineHeight = 16.sp,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (report.passedChecks.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                report.passedChecks.take(4).forEach { check ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = NeonEmerald,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = check,
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (report.blockUpload) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NeonRose.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, NeonRose.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Por seguridad de la comunidad, VexLink bloqueó esta subida porque el archivo no es un APK legítimo o contiene un ejecutable peligroso. Cambia el archivo o el enlace por un .apk válido.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VexTextPrimary,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else if (needsCommitment) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1F1711),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleCommitment(!acceptedCommitment) }
                    .testTag("security_commitment_card"),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Advertencia y compromiso obligatorio",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Publicar malware, spyware o archivos engañosos en VexLink puede dañar los teléfonos de otros usuarios y causar la suspensión permanente de tu cuenta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VexTextSecondary,
                        lineHeight = 16.sp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Checkbox(
                            checked = acceptedCommitment,
                            onCheckedChange = onToggleCommitment,
                            colors = CheckboxDefaults.colors(
                                checkedColor = accent,
                                uncheckedColor = VexTextMuted,
                                checkmarkColor = VexObsidian,
                            ),
                            modifier = Modifier.testTag("security_commitment_checkbox"),
                        )
                        Text(
                            text = "Me comprometo bajo mi responsabilidad a que este archivo/enlace es seguro y no daña ningún dispositivo.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                        )
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VexSurfaceHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Nota: VexShield realiza una revisión estática local. Android Play Protect volverá a analizar el APK al instalarlo.",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextMuted,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VexOutline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("security_scan_cancel_button"),
            ) {
                Text(
                    text = if (report.blockUpload) "Cambiar archivo" else "Cancelar",
                    color = VexTextPrimary,
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            if (!report.blockUpload) {
                val canProceed = !needsCommitment || acceptedCommitment
                Button(
                    onClick = onConfirmPublish,
                    enabled = canProceed,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (report.level == ApkSafetyLevel.SAFE) NeonEmerald else accent,
                        contentColor = VexObsidian,
                        disabledContainerColor = VexSurfaceHigh,
                        disabledContentColor = VexTextMuted,
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("security_scan_confirm_button"),
                ) {
                    Text(
                        text = if (report.level == ApkSafetyLevel.SAFE) "Publicar seguro" else "Acepto y publicar",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}
