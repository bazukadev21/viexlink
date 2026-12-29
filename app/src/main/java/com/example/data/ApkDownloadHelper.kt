package com.example.data

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment

sealed interface ApkDownloadOutcome {
    data class DirectDownloadStarted(val downloadId: Long, val fileName: String) : ApkDownloadOutcome
    data class ExternalLinkOpened(val platformName: String) : ApkDownloadOutcome
    data object MetadataOnlyLocal : ApkDownloadOutcome
    data class Error(val message: String) : ApkDownloadOutcome
}

/**
 * Handles real in-app direct APK downloads via Android DownloadManager
 * (zero runtime storage permission on Android 10–16) and gracefully opens
 * cloud mirror pages or system Downloads so users can install directly.
 */
object ApkDownloadHelper {

    fun startAppDownload(context: Context, app: VexApp): ApkDownloadOutcome {
        val url = app.apkUrl.trim()
        if (url.isBlank() || !(url.startsWith("https://") || url.startsWith("http://"))) {
            return ApkDownloadOutcome.MetadataOnlyLocal
        }

        val lower = url.lowercase()
        val isDirectBinary = isDirectDownloadUrl(lower)

        return if (isDirectBinary) {
            enqueueSystemDownload(context, url, buildSafeFileName(app))
        } else {
            openExternalUrl(context, url, detectDownloadSource(url, app.apkFileName).platformName)
        }
    }

    fun isDirectDownloadUrl(lowerUrl: String): Boolean {
        val pathOnly = lowerUrl.substringBefore('?').substringBefore('#')
        return pathOnly.endsWith(".apk") ||
            pathOnly.endsWith(".xapk") ||
            pathOnly.endsWith(".apkm") ||
            pathOnly.endsWith(".zip") ||
            lowerUrl.contains("/releases/download/") ||
            lowerUrl.contains("dl=1") ||
            lowerUrl.contains("export=download") ||
            lowerUrl.contains("download=1")
    }

    private fun buildSafeFileName(app: VexApp): String {
        val raw = app.apkFileName.trim().ifBlank { "${app.title}-v${app.version}.apk" }
        val sanitized = raw
            .replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
            .trim('_')
            .ifBlank { "vexlink_app.apk" }
        return if (sanitized.lowercase().let { it.endsWith(".apk") || it.endsWith(".zip") || it.endsWith(".xapk") }) {
            sanitized.take(90)
        } else {
            "${sanitized.take(80)}.apk"
        }
    }

    private fun enqueueSystemDownload(
        context: Context,
        url: String,
        fileName: String,
    ): ApkDownloadOutcome {
        return try {
            val dm = context.getSystemService(DownloadManager::class.java)
                ?: return openExternalUrl(context, url, "Navegador")
            val mimeType = when {
                fileName.lowercase().endsWith(".zip") -> "application/zip"
                else -> "application/vnd.android.package-archive"
            }
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(fileName)
                .setDescription("Descargando desde VexLink")
                .setMimeType(mimeType)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val id = dm.enqueue(request)
            ApkDownloadOutcome.DirectDownloadStarted(id, fileName)
        } catch (e: Exception) {
            openExternalUrl(context, url, "Navegador")
        }
    }

    private fun openExternalUrl(
        context: Context,
        url: String,
        platformName: String,
    ): ApkDownloadOutcome {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ApkDownloadOutcome.ExternalLinkOpened(platformName)
        } catch (e: Exception) {
            ApkDownloadOutcome.Error("No se pudo abrir el enlace de descarga.")
        }
    }

    fun openSystemDownloads(context: Context): Boolean {
        return try {
            val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
