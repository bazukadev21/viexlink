package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

sealed interface DirectDownloadResult {
    data class Success(val apkFile: File, val fileName: String) : DirectDownloadResult
    data class RequiresExternalPage(val url: String, val platformName: String) : DirectDownloadResult
    data class Error(val message: String) : DirectDownloadResult
}

/**
 * Real in-app APK downloader and native Android package installer helper.
 * Downloads binaries directly to cacheDir/apks/ with byte-level progress, verifies
 * ZIP/APK magic bytes, handles Android's unknown-app-sources permission toggle, and
 * launches the native system installer via FileProvider without leaving to a browser.
 */
object ApkDirectInstaller {

    private const val MAX_REDIRECTS = 6
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 40_000

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                context.packageManager.canRequestPackageInstalls()
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}"),
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun convertToDirectDownloadUrl(rawUrl: String): String {
        val url = rawUrl.trim()
        val lower = url.lowercase()

        // Dropbox share link -> force direct binary download
        if (lower.contains("dropbox.com")) {
            return when {
                lower.contains("dl=0") -> url.replace(Regex("dl=0", RegexOption.IGNORE_CASE), "dl=1")
                lower.contains("dl=1") -> url
                url.contains("?") -> "$url&dl=1"
                else -> "$url?dl=1"
            }
        }

        // Google Drive file share link -> direct download endpoint
        val driveFileMatch = Regex("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)").find(url)
        if (driveFileMatch != null) {
            val fileId = driveFileMatch.groupValues[1]
            return "https://drive.google.com/uc?export=download&confirm=t&id=$fileId"
        }

        // GitHub blob link -> raw download link
        if (lower.contains("github.com/") && lower.contains("/blob/")) {
            return url.replace("github.com/", "raw.githubusercontent.com/").replace("/blob/", "/")
        }

        return url
    }

    fun buildSafeFileName(title: String, version: String, originalName: String): String {
        val raw = originalName.trim().ifBlank { "$title-v$version.apk" }
        val clean = raw.replace(Regex("[^a-zA-Z0-9._\\-]"), "_").trim('_').ifBlank { "vexlink_app.apk" }
        return if (clean.lowercase().endsWith(".apk")) clean.take(90) else "${clean.take(80)}.apk"
    }

    private fun getApkCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "apks")
        if (!dir.exists()) dir.mkdirs()
        // Keep cache lean: remove stale APKs older than 6 hours
        val cutoff = System.currentTimeMillis() - (6L * 60L * 60L * 1000L)
        dir.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoff) file.delete()
        }
        return dir
    }

    suspend fun downloadApkWithProgress(
        context: Context,
        rawUrl: String,
        fileName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long, bytesPerSec: Long) -> Unit,
    ): DirectDownloadResult = withContext(Dispatchers.IO) {
        val cleanUrl = rawUrl.trim()
        if (cleanUrl.isBlank() || !(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://"))) {
            return@withContext DirectDownloadResult.Error("Esta app aún no tiene un enlace directo de descarga (.apk).")
        }

        val platformName = detectDownloadSource(cleanUrl, fileName).platformName
        var currentUrl = convertToDirectDownloadUrl(cleanUrl)
        val lowerOriginal = cleanUrl.lowercase()

        // MediaFire & MEGA web pages require JS/CAPTCHA — go cleanly to fallback choice
        if ((lowerOriginal.contains("mediafire.com/file") || lowerOriginal.contains("mega.nz/file")) &&
            !ApkDownloadHelper.isDirectDownloadUrl(lowerOriginal)
        ) {
            return@withContext DirectDownloadResult.RequiresExternalPage(cleanUrl, platformName)
        }

        val targetFile = File(getApkCacheDir(context), fileName)
        var connection: HttpURLConnection? = null
        try {
            var redirects = 0
            while (redirects < MAX_REDIRECTS) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "VexLink-Android-Installer/1.0")
                    setRequestProperty("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
                }
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) {
                        return@withContext DirectDownloadResult.RequiresExternalPage(cleanUrl, platformName)
                    }
                    currentUrl = URL(URL(currentUrl), location).toString()
                    redirects++
                    continue
                }
                connection = conn
                break
            }

            val conn = connection
                ?: return@withContext DirectDownloadResult.Error("Demasiadas redirecciones al intentar descargar el APK.")

            if (conn.responseCode !in 200..299) {
                return@withContext DirectDownloadResult.RequiresExternalPage(cleanUrl, platformName)
            }

            val contentType = conn.contentType?.lowercase().orEmpty()
            if (contentType.contains("text/html")) {
                // Handle Google Drive virus-scan confirmation HTML page for large APKs
                if (currentUrl.contains("drive.google.com") || currentUrl.contains("drive.usercontent.google.com")) {
                    val html = try {
                        conn.inputStream.bufferedReader().use { it.readText().take(65_536) }
                    } catch (_: Exception) {
                        ""
                    }
                    val uuidMatch = Regex("name=\"uuid\"\\s+value=\"([^\"]+)\"").find(html)
                    val idMatch = Regex("name=\"id\"\\s+value=\"([^\"]+)\"").find(html)
                        ?: Regex("[?&]id=([a-zA-Z0-9_-]+)").find(currentUrl)
                    val actionMatch = Regex("action=\"(https://[^\"]+)\"").find(html)
                    if (idMatch != null) {
                        val base = actionMatch?.groupValues?.get(1) ?: "https://drive.usercontent.google.com/download"
                        val uuidPart = if (uuidMatch != null) "&uuid=${uuidMatch.groupValues[1]}" else ""
                        val confirmedUrl = "$base?id=${idMatch.groupValues[1]}&export=download&confirm=t$uuidPart"
                        conn.disconnect()
                        return@withContext downloadConfirmedUrl(targetFile, fileName, confirmedUrl, cleanUrl, platformName, onProgress)
                    }
                }
                return@withContext DirectDownloadResult.RequiresExternalPage(cleanUrl, platformName)
            }

            return@withContext streamConnectionToFile(conn, targetFile, fileName, cleanUrl, platformName, onProgress)
        } catch (e: Exception) {
            targetFile.delete()
            DirectDownloadResult.Error(
                "Error al descargar el APK: ${e.localizedMessage ?: "revisa tu conexión a internet"}."
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun downloadConfirmedUrl(
        targetFile: File,
        fileName: String,
        confirmedUrl: String,
        fallbackUrl: String,
        platformName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long, bytesPerSec: Long) -> Unit,
    ): DirectDownloadResult {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(confirmedUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", "VexLink-Android-Installer/1.1")
            }
            if (conn.responseCode !in 200..299 || conn.contentType?.lowercase()?.contains("text/html") == true) {
                DirectDownloadResult.RequiresExternalPage(fallbackUrl, platformName)
            } else {
                streamConnectionToFile(conn, targetFile, fileName, fallbackUrl, platformName, onProgress)
            }
        } catch (_: Exception) {
            targetFile.delete()
            DirectDownloadResult.RequiresExternalPage(fallbackUrl, platformName)
        } finally {
            conn?.disconnect()
        }
    }

    private fun streamConnectionToFile(
        conn: HttpURLConnection,
        targetFile: File,
        fileName: String,
        fallbackUrl: String,
        platformName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long, bytesPerSec: Long) -> Unit,
    ): DirectDownloadResult {
        val totalBytes = conn.contentLengthLong.coerceAtLeast(-1L)
        val startTime = System.currentTimeMillis()
        var downloaded = 0L
        var lastReport = 0L
        val firstFour = ByteArray(4)
        var firstFourCount = 0

        conn.inputStream.use { input ->
            FileOutputStream(targetFile).use { output ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    if (firstFourCount < 4) {
                        val toCopy = minOf(4 - firstFourCount, read)
                        System.arraycopy(buffer, 0, firstFour, firstFourCount, toCopy)
                        firstFourCount += toCopy
                    }
                    output.write(buffer, 0, read)
                    downloaded += read

                    val now = System.currentTimeMillis()
                    if (now - lastReport >= 100L || (totalBytes > 0 && downloaded >= totalBytes)) {
                        val elapsedSec = ((now - startTime).coerceAtLeast(1L)) / 1000.0
                        val speed = (downloaded / elapsedSec).toLong()
                        onProgress(downloaded, totalBytes, speed)
                        lastReport = now
                    }
                }
                output.flush()
            }
        }

        val isZipBinary = firstFourCount >= 4 &&
            firstFour[0] == 0x50.toByte() &&
            firstFour[1] == 0x4B.toByte()
        if (!isZipBinary) {
            targetFile.delete()
            return DirectDownloadResult.RequiresExternalPage(fallbackUrl, platformName)
        }

        return DirectDownloadResult.Success(targetFile, fileName)
    }

    data class ApkArchiveInfo(
        val appLabel: String,
        val packageName: String,
        val versionName: String,
    )

    @Suppress("DEPRECATION")
    fun readApkArchiveInfo(context: Context, apkFile: File): ApkArchiveInfo? = try {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
                apkFile.absolutePath,
                android.content.pm.PackageManager.PackageInfoFlags.of(0),
            )
        } else {
            pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
        }
        if (info?.packageName.isNullOrBlank()) null
        else {
            info.applicationInfo?.sourceDir = apkFile.absolutePath
            info.applicationInfo?.publicSourceDir = apkFile.absolutePath
            val label = info.applicationInfo?.let { pm.getApplicationLabel(it).toString() }.orEmpty()
            ApkArchiveInfo(
                appLabel = label.ifBlank { info.packageName },
                packageName = info.packageName,
                versionName = info.versionName.orEmpty().ifBlank { "1.0" },
            )
        }
    } catch (_: Exception) {
        null
    }

    suspend fun copyUriToApkCache(
        context: Context,
        uri: Uri,
        fallbackName: String = "app_seleccionada.apk",
        onProgress: (Long, Long) -> Unit = { _, _ -> },
    ): DirectDownloadResult = withContext(Dispatchers.IO) {
        val (name, _) = ImageUtils.readDocumentMetadata(context, uri)
        val safeName = buildSafeFileName(fallbackName, "1", name.ifBlank { fallbackName })
        val targetFile = File(getApkCacheDir(context), safeName)
        try {
            val total = try {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
            } catch (_: Exception) {
                -1L
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var copied = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        onProgress(copied, total)
                    }
                    output.flush()
                }
            } ?: return@withContext DirectDownloadResult.Error("No se pudo abrir el archivo APK seleccionado.")

            DirectDownloadResult.Success(targetFile, safeName)
        } catch (e: Exception) {
            targetFile.delete()
            DirectDownloadResult.Error("No se pudo leer el archivo APK local.")
        }
    }

    fun launchSystemInstaller(context: Context, apkFile: File): Boolean {
        return try {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun formatBytes(bytes: Long): String = when {
        bytes <= 0L -> "0 MB"
        bytes >= 1024L * 1024L -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format("%.0f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}
