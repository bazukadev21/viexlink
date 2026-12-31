package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.zip.ZipInputStream

enum class ApkSafetyLevel(val label: String) {
    SAFE("Seguro"),
    WARNING("Precaución"),
    HIGH_RISK("Riesgo alto"),
}

data class SecurityFinding(
    val severity: ApkSafetyLevel,
    val title: String,
    val detail: String,
)

data class ApkSecurityReport(
    val level: ApkSafetyLevel,
    val score: Int,
    val targetLabel: String,
    val sha256Short: String? = null,
    val findings: List<SecurityFinding>,
    val passedChecks: List<String>,
    val blockUpload: Boolean = false,
)

/**
 * On-device static safety scanner for uploaded APKs and download URLs.
 * Checks file magic bytes, ZIP/APK structure, signature entries, high-risk manifest
 * permission strings, nested executables, deceptive keywords, and URL reputation heuristics.
 * Note: heuristic static inspection only — does not replace Google Play Protect.
 */
object ApkSecurityScanner {

    private const val MAX_ZIP_ENTRIES = 6000
    private const val MAX_MANIFEST_READ_BYTES = 512 * 1024
    private const val MAX_HASH_BYTES = 96L * 1024L * 1024L

    private val SUSPICIOUS_HOSTS = setOf(
        "bit.ly", "tinyurl.com", "cutt.ly", "is.gd", "shorturl.at",
        "rb.gy", "tiny.cc", "t.co", "adf.ly", "shorte.st", "ouo.io",
    )

    private val TRUSTED_HOSTS = listOf(
        "github.com",
        "githubusercontent.com",
        "firebasestorage.googleapis.com",
        "storage.googleapis.com",
        "drive.google.com",
        "dropbox.com",
        "mediafire.com",
        "mega.nz",
        "itch.io",
        "gitlab.com",
    )

    private val DANGEROUS_EXTENSIONS = listOf(
        ".exe", ".msi", ".bat", ".cmd", ".scr", ".vbs", ".ps1",
        ".sh", ".dmg", ".js", ".hta", ".pif", ".jar", ".php",
    )

    private val SUSPICIOUS_KEYWORDS = listOf(
        "stealer", "trojan", "malware", "keylogger", "ransomware",
        "spyware", "rat_", "whatsapp_spy", "bank_login", "phishing",
        "robux_gen", "free_diamonds", "hack_account", "keygen", "cracked_rat",
    )

    private val HIGH_RISK_PERMISSIONS = listOf(
        "BIND_ACCESSIBILITY_SERVICE" to "Servicio de Accesibilidad (puede controlar la pantalla)",
        "SEND_SMS" to "Envío automático de SMS (posible fraude o spam)",
        "READ_SMS" to "Lectura de mensajes SMS (códigos bancarios/OTP)",
        "RECEIVE_SMS" to "Intercepción de SMS entrantes",
        "READ_CALL_LOG" to "Acceso al historial de llamadas",
        "BIND_DEVICE_ADMIN" to "Privilegios de administrador del dispositivo",
        "SYSTEM_ALERT_WINDOW" to "Dibujar ventanas sobre otras aplicaciones",
    )

    private val MEDIUM_RISK_PERMISSIONS = listOf(
        "REQUEST_INSTALL_PACKAGES" to "Puede solicitar instalar otras apps",
        "MANAGE_EXTERNAL_STORAGE" to "Acceso amplio a archivos del teléfono",
        "READ_CONTACTS" to "Acceso a la lista de contactos",
        "RECORD_AUDIO" to "Grabación de micrófono",
        "QUERY_ALL_PACKAGES" to "Consulta todas las apps instaladas",
    )

    private val IPV4_REGEX = Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")

    suspend fun scanLocalApk(
        context: Context,
        uri: Uri,
        displayName: String,
    ): ApkSecurityReport = withContext(Dispatchers.IO) {
        val findings = mutableListOf<SecurityFinding>()
        val passed = mutableListOf<String>()
        var blockUpload = false

        checkFileNameHeuristics(displayName, findings, passed)

        val sha256Short = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                computeSha256Prefix(stream)
            }
        } catch (_: Exception) {
            null
        }

        val streamResult = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                inspectZipArchive(stream, findings, passed)
            } ?: run {
                findings.add(
                    SecurityFinding(
                        ApkSafetyLevel.WARNING,
                        "No se pudo leer el contenido",
                        "Android no permitió inspeccionar los bytes internos del archivo. Verifica que sea un .apk válido.",
                    )
                )
                false
            }
        } catch (e: Exception) {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "Archivo dañado o no válido",
                    "No se pudo abrir como paquete Android (.apk). Puede estar corrupto o disfrazado.",
                )
            )
            blockUpload = true
            false
        }

        if (!streamResult && findings.any { it.title == "No es un paquete APK válido" }) {
            blockUpload = true
        }

        buildReport(
            targetLabel = displayName.ifBlank { "Archivo local" },
            sha256Short = sha256Short,
            findings = findings,
            passed = passed,
            blockUpload = blockUpload,
        )
    }

    suspend fun scanApkFile(
        file: File,
        displayName: String = file.name,
    ): ApkSecurityReport = withContext(Dispatchers.IO) {
        val findings = mutableListOf<SecurityFinding>()
        val passed = mutableListOf<String>()
        var blockUpload = false

        checkFileNameHeuristics(displayName, findings, passed)

        val sha256Short = try {
            FileInputStream(file).use { computeSha256Prefix(it) }
        } catch (_: Exception) {
            null
        }

        val ok = try {
            FileInputStream(file).use { inspectZipArchive(it, findings, passed) }
        } catch (_: Exception) {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "Paquete APK corrupto",
                    "El archivo descargado no se pudo leer como APK válido.",
                )
            )
            blockUpload = true
            false
        }

        if (!ok && findings.any { it.title == "No es un paquete APK válido" }) {
            blockUpload = true
        }

        buildReport(
            targetLabel = displayName,
            sha256Short = sha256Short,
            findings = findings,
            passed = passed,
            blockUpload = blockUpload,
        )
    }

    suspend fun scanExternalUrl(
        rawUrl: String,
        displayName: String = "",
    ): ApkSecurityReport = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        val findings = mutableListOf<SecurityFinding>()
        val passed = mutableListOf<String>()
        var blockUpload = false

        val parsed = try {
            URI(url)
        } catch (_: Exception) {
            null
        }
        val scheme = parsed?.scheme?.lowercase().orEmpty()
        val host = parsed?.host?.lowercase().orEmpty().removePrefix("www.")
        val lowerUrl = url.lowercase()

        if (scheme == "https") {
            passed.add("Conexión cifrada HTTPS verificada")
        } else {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.WARNING,
                    "Enlace sin cifrado HTTPS",
                    "El enlace usa http:// y podría ser alterado en redes públicas. Se recomienda HTTPS.",
                )
            )
        }

        if (host.isNotBlank()) {
            when {
                IPV4_REGEX.matches(host) -> findings.add(
                    SecurityFinding(
                        ApkSafetyLevel.HIGH_RISK,
                        "Servidor por dirección IP",
                        "Los enlaces directos a direcciones IP ($host) suelen asociarse con descargas no verificadas o malware.",
                    )
                )
                host in SUSPICIOUS_HOSTS -> findings.add(
                    SecurityFinding(
                        ApkSafetyLevel.WARNING,
                        "Enlace acortado",
                        "El acortador $host oculta el destino real de descarga. Usa un enlace directo para mayor seguridad.",
                    )
                )
                TRUSTED_HOSTS.any { host == it || host.endsWith(".$it") } -> {
                    passed.add("Alojado en plataforma conocida ($host)")
                }
                else -> findings.add(
                    SecurityFinding(
                        ApkSafetyLevel.WARNING,
                        "Dominio externo no reconocido",
                        "El servidor $host no está en la lista habitual de repositorios conocidos. Revisa que sea confiable.",
                    )
                )
            }
        }

        val pathOnly = lowerUrl.substringBefore('?').substringBefore('#')
        val matchedExt = DANGEROUS_EXTENSIONS.firstOrNull { pathOnly.endsWith(it) }
        if (matchedExt != null) {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "Tipo de archivo peligroso ($matchedExt)",
                    "El enlace apunta a un ejecutable o script ($matchedExt) en lugar de un paquete Android (.apk).",
                )
            )
            blockUpload = true
        } else {
            passed.add("Sin extensiones ejecutables peligrosas en el enlace")
        }

        val hitKeyword = SUSPICIOUS_KEYWORDS.firstOrNull { lowerUrl.contains(it) }
        if (hitKeyword != null) {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "Patrón sospechoso detectado",
                    "La URL contiene un término común en archivos maliciosos o engañosos (\"$hitKeyword\").",
                )
            )
        } else {
            passed.add("Sin palabras clave de riesgo en el enlace")
        }

        if (displayName.isNotBlank()) {
            checkFileNameHeuristics(displayName, findings, passed)
        }

        buildReport(
            targetLabel = if (host.isNotBlank()) host else url.take(40),
            sha256Short = null,
            findings = findings,
            passed = passed,
            blockUpload = blockUpload,
        )
    }

    private fun checkFileNameHeuristics(
        name: String,
        findings: MutableList<SecurityFinding>,
        passed: MutableList<String>,
    ) {
        val lower = name.lowercase().trim()
        if (lower.isBlank()) return

        val hasDoubleExt = Regex("\\.apk\\.(exe|bat|cmd|sh|js|scr|vbs|zip)$").containsMatchIn(lower)
        val matchedExt = DANGEROUS_EXTENSIONS.firstOrNull { lower.endsWith(it) }
        when {
            hasDoubleExt || matchedExt != null -> findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "Extensión de archivo no segura",
                    "El nombre \"$name\" no corresponde a un APK legítimo de Android.",
                )
            )
            lower.endsWith(".apk") || lower.endsWith(".xapk") || lower.endsWith(".apkm") ->
                passed.add("Formato de nombre Android correcto (${lower.substringAfterLast('.')})")
        }

        val hitKeyword = SUSPICIOUS_KEYWORDS.firstOrNull { lower.contains(it) }
        if (hitKeyword != null) {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "Nombre de archivo riesgoso",
                    "Se detectó un término asociado con malware o estafas (\"$hitKeyword\").",
                )
            )
        }
    }

    private fun inspectZipArchive(
        inputStream: InputStream,
        findings: MutableList<SecurityFinding>,
        passed: MutableList<String>,
    ): Boolean {
        val buffered = BufferedInputStream(inputStream)
        buffered.mark(8)
        val header = ByteArray(4)
        val read = buffered.read(header)
        buffered.reset()
        val isZip = read >= 4 &&
            header[0] == 0x50.toByte() &&
            header[1] == 0x4B.toByte() &&
            (header[2] == 0x03.toByte() || header[2] == 0x05.toByte())
        if (!isZip) {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "No es un paquete APK válido",
                    "La cabecera binaria del archivo no coincide con un APK/ZIP real. Podría ser HTML, un script o un archivo falso.",
                )
            )
            return false
        }
        passed.add("Cabecera binaria APK/ZIP auténtica")

        var hasManifest = false
        var hasDex = false
        var hasSignature = false
        var entryCount = 0
        val embeddedBinaries = mutableListOf<String>()
        var manifestBytes: ByteArray? = null

        ZipInputStream(buffered).use { zis ->
            var entry = zis.nextEntry
            while (entry != null && entryCount < MAX_ZIP_ENTRIES) {
                entryCount++
                val entryName = entry.name
                val lower = entryName.lowercase()

                when {
                    lower == "androidmanifest.xml" -> {
                        hasManifest = true
                        manifestBytes = readLimited(zis, MAX_MANIFEST_READ_BYTES)
                    }
                    lower.endsWith(".dex") -> hasDex = true
                    lower.startsWith("meta-inf/") &&
                        (lower.endsWith(".rsa") || lower.endsWith(".dsa") || lower.endsWith(".ec") || lower.endsWith(".sf")) -> {
                        hasSignature = true
                    }
                    DANGEROUS_EXTENSIONS.any { lower.endsWith(it) } -> {
                        if (embeddedBinaries.size < 3) embeddedBinaries.add(entryName.substringAfterLast('/'))
                    }
                    lower.endsWith(".apk") && (lower.startsWith("assets/") || lower.startsWith("res/raw/")) -> {
                        if (embeddedBinaries.size < 3) embeddedBinaries.add(entryName.substringAfterLast('/'))
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        if (!hasManifest) {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "Falta AndroidManifest.xml",
                    "El archivo no contiene el manifiesto obligatorio de Android. No es un APK instalable estándar.",
                )
            )
        } else {
            passed.add("AndroidManifest.xml encontrado")
        }

        if (hasDex) {
            passed.add("Código Dalvik/DEX válido presente")
        } else {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.WARNING,
                    "Sin archivos .dex detectados",
                    "Un APK normal suele incluir código classes.dex; podría ser un paquete split (.xapk) o incompleto.",
                )
            )
        }

        if (hasSignature) {
            passed.add("Certificado de firma detectado (META-INF)")
        } else {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.WARNING,
                    "APK sin firma detectada (v1)",
                    "Puede estar firmado solo con v2/v3 o sin firmar. Android verificará la firma al instalar.",
                )
            )
        }

        if (embeddedBinaries.isNotEmpty()) {
            findings.add(
                SecurityFinding(
                    ApkSafetyLevel.HIGH_RISK,
                    "Archivos ejecutables ocultos dentro del APK",
                    "Se detectaron archivos incrustados sospechosos: ${embeddedBinaries.joinToString(", ")}.",
                )
            )
        } else {
            passed.add("Sin ejecutables ocultos ni APKs anidados")
        }

        manifestBytes?.let { bytes ->
            val ascii = String(bytes, StandardCharsets.ISO_8859_1)
            val utf16 = try {
                String(bytes, StandardCharsets.UTF_16LE)
            } catch (_: Exception) {
                ""
            }
            val haystack = "$ascii\n$utf16"

            val foundHigh = HIGH_RISK_PERMISSIONS.filter { (perm, _) -> haystack.contains(perm) }
            val foundMed = MEDIUM_RISK_PERMISSIONS.filter { (perm, _) -> haystack.contains(perm) }

            if (foundHigh.isNotEmpty()) {
                findings.add(
                    SecurityFinding(
                        ApkSafetyLevel.HIGH_RISK,
                        "Permisos de alto riesgo (${foundHigh.size})",
                        foundHigh.joinToString(" · ") { it.second },
                    )
                )
            } else {
                passed.add("Sin permisos críticos (SMS, accesibilidad o admin)")
            }

            if (foundMed.isNotEmpty()) {
                findings.add(
                    SecurityFinding(
                        ApkSafetyLevel.WARNING,
                        "Permisos sensibles detectados (${foundMed.size})",
                        foundMed.joinToString(" · ") { it.second },
                    )
                )
            }
        }

        return hasManifest
    }

    private fun readLimited(stream: InputStream, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (total < maxBytes) {
            val n = stream.read(buf, 0, minOf(buf.size, maxBytes - total))
            if (n <= 0) break
            out.write(buf, 0, n)
            total += n
        }
        return out.toByteArray()
    }

    private fun computeSha256Prefix(stream: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(16 * 1024)
        var readTotal = 0L
        while (readTotal < MAX_HASH_BYTES) {
            val n = stream.read(buf)
            if (n <= 0) break
            digest.update(buf, 0, n)
            readTotal += n
        }
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return hex.take(16).uppercase()
    }

    private fun buildReport(
        targetLabel: String,
        sha256Short: String?,
        findings: List<SecurityFinding>,
        passed: List<String>,
        blockUpload: Boolean,
    ): ApkSecurityReport {
        val highCount = findings.count { it.severity == ApkSafetyLevel.HIGH_RISK }
        val warnCount = findings.count { it.severity == ApkSafetyLevel.WARNING }
        val score = (100 - (highCount * 38) - (warnCount * 15)).coerceIn(8, 100)
        val level = when {
            highCount > 0 || score < 55 -> ApkSafetyLevel.HIGH_RISK
            warnCount > 0 || score < 85 -> ApkSafetyLevel.WARNING
            else -> ApkSafetyLevel.SAFE
        }
        return ApkSecurityReport(
            level = level,
            score = score,
            targetLabel = targetLabel,
            sha256Short = sha256Short,
            findings = findings,
            passedChecks = passed,
            blockUpload = blockUpload,
        )
    }
}
