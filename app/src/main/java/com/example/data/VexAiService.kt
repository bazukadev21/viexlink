package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "VexAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

/**
 * Generates high-converting Spanish APK descriptions via Firebase AI Logic (Gemini)
 * with lazy model initialization and split-timeout failover.
 */
object VexAiService {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateApkDescriptionStream(
        title: String,
        version: String,
        category: String,
        onPartial: (String) -> Unit,
    ): Result<String> = try {
        val cleanTitle = title.trim().ifBlank { "Nueva App Android" }
        val cleanCategory = category.trim().ifBlank { "Utilidades" }
        val cleanVersion = version.trim().ifBlank { "1.0.0" }
        val prompt = """
            Redacta en español una descripción atractiva, moderna y profesional para publicar una app Android llamada "$cleanTitle" (versión $cleanVersion) en la tienda de creadores VexLink.
            Categoría: $cleanCategory.
            Estilo: directo, tech, viral (tipo Product Hunt / Google Play), sin emojis excesivos, sin markdown ni títulos con #.
            Estructura: 1 frase gancho inicial + 3 líneas breves con beneficios clave. Máximo 90 palabras.
        """.trimIndent()

        val result = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString().trim()
        }

        if (result.isBlank()) {
            Result.failure(IllegalStateException("El modelo devolvió una respuesta vacía."))
        } else {
            Result.success(result.take(1200))
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "AI description generation timed out", e)
        Result.failure(Exception("La generación tardó demasiado. Intenta de nuevo."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "AI description generation failed", e)
        Result.failure(e)
    }

    suspend fun generateStudioAppSummary(
        appName: String,
        sourceType: String,
        sourceHint: String,
        category: String,
    ): Result<String> = try {
        val cleanName = appName.trim().ifBlank { "VexApp Studio" }
        val cleanHint = sourceHint.trim().take(180).ifBlank { "Proyecto móvil" }
        val prompt = """
            Actúa como arquitecto Android senior de VexLink APK Studio.
            El usuario está convirtiendo su proyecto "$cleanName" (origen: $sourceType, detalle: "$cleanHint", categoría: $category) en un APK Android listo para compilar en GitHub Actions.
            Redacta en español una descripción profesional y atractiva para publicarla en la tienda (máximo 70 palabras, sin markdown, sin #, sin emojis excesivos), seguida de una línea que empiece con "RESUMEN_TECNICO: " explicando brevemente cómo empaquetará la vista Web/Android y los recursos.
        """.trimIndent()

        val result = runWithFallback { model ->
            val response = model.generateContent(prompt)
            response.text?.trim().orEmpty()
        }
        if (result.isBlank()) {
            Result.failure(IllegalStateException("No se recibió respuesta de la IA."))
        } else {
            Result.success(result.take(1100))
        }
    } catch (e: TimeoutCancellationException) {
        Result.failure(Exception("El análisis con IA tardó demasiado. Intenta de nuevo."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Studio AI generation failed", e)
        Result.failure(e)
    }
}
