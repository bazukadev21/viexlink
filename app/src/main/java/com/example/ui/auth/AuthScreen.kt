package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import java.security.MessageDigest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import coil.compose.AsyncImage
import com.example.R
import com.example.data.VexBadge
import com.example.ui.components.BadgeChip
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexTextSecondary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName,
    )
    if (resId == 0) return null
    return try {
        context.getString(resId).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    val auth = com.example.getFirebaseAuthOrNull(context) ?: run {
        onUnauthenticated()
        return
    }
    if (auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run { onUnauthenticated(); return }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

@Suppress("DEPRECATION")
private fun getAppSigningSha1(context: Context): String {
    return try {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo?.apkContentsSigners
        } else {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
        }
        val bytes = signatures?.firstOrNull()?.toByteArray() ?: return "N/A"
        val digest = MessageDigest.getInstance("SHA-1").digest(bytes)
        digest.joinToString(":") { "%02X".format(it) }
    } catch (_: Exception) {
        "N/A"
    }
}

private suspend fun finishFirebaseGoogleSignIn(
    credentialManager: CredentialManager,
    activity: Activity,
    request: GetCredentialRequest,
): Result<Unit> {
    val cred = credentialManager.getCredential(activity, request).credential
    if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val idToken = GoogleIdTokenCredential.createFrom(cred.data).idToken
        if (idToken.isBlank()) {
            return Result.failure(IllegalStateException("Google no devolvió un token válido."))
        }
        val auth = com.example.getFirebaseAuthOrNull(activity)
            ?: return Result.failure(
                IllegalStateException(
                    "Este APK no incluye app/google-services.json. Sube el archivo o el secret GOOGLE_SERVICES_JSON en GitHub para activar Google Sign-In."
                )
            )
        val authResult = auth
            .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
            .await()
        if (authResult.user == null && auth.currentUser == null) {
            return Result.failure(IllegalStateException("No se pudo confirmar tu sesión en Firebase."))
        }
        return Result.success(Unit)
    }
    return Result.failure(IllegalStateException("Tipo de credencial inesperado (${cred.type})."))
}

private fun friendlyAuthError(context: Context, e: Throwable): String {
    val sha1 = getAppSigningSha1(context)
    val raw = e.message.orEmpty()
    Log.e("Auth", "Google Sign-In error (${e::class.java.simpleName}): $raw | SHA-1=$sha1", e)
    return when {
        e is FirebaseNetworkException ->
            "Sin conexión a internet. Revisa tus datos o Wi-Fi e inténtalo de nuevo."
        e is FirebaseAuthException ->
            "Error de Firebase (${e.errorCode}): ${e.localizedMessage ?: "verifica la configuración de Google Auth"}."
        e is GetCredentialInterruptedException ->
            "El inicio de sesión se interrumpió. Vuelve a intentarlo."
        e is GetCredentialProviderConfigurationException || e is GetCredentialUnsupportedException ->
            "Este teléfono necesita actualizar Google Play Services para iniciar sesión con Google."
        raw.contains("10") || raw.contains("DEVELOPER_ERROR", ignoreCase = true) ||
            raw.contains("reauth", ignoreCase = true) ||
            raw.contains("not authorized", ignoreCase = true) ->
            "Firma SHA-1 no autorizada en Firebase.\nAgrega este SHA-1 en Firebase Console:\n$sha1"
        e is NoCredentialException ->
            "Google rechazó o no encontró una credencial lista.\nSi instalaste el APK manualmente, agrega este SHA-1 en Firebase:\n$sha1"
        e is GetCredentialCustomException ->
            "Google Auth devolvió un error (${e.type}). Si el APK fue firmado con otra clave, agrega SHA-1:\n$sha1"
        else ->
            "No se pudo completar el inicio con Google: ${e.localizedMessage ?: e::class.java.simpleName}"
    }
}

/**
 * Browser-based Firebase Google Sign-In fallback via OAuthProvider.
 * Works reliably on Xiaomi/HyperOS, Huawei, and sideloaded APKs even when
 * Android Credential Manager silently cancels or returns Play Services errors.
 */
fun onGoogleWebSignInClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity() ?: run {
        onAuthError("No se pudo abrir el navegador de Google. Cierra el diálogo e inténtalo otra vez.")
        return
    }
    val auth = com.example.getFirebaseAuthOrNull(context) ?: run {
        onAuthError("Este APK no tiene configuración de Firebase (falta app/google-services.json al compilar).")
        return
    }
    scope.launch {
        try {
            val pending = auth.pendingAuthResult
            val result = if (pending != null) {
                pending.await()
            } else {
                val provider = OAuthProvider.newBuilder("google.com")
                    .addCustomParameter("prompt", "select_account")
                    .build()
                auth.startActivityForSignInWithProvider(activity, provider).await()
            }
            if (result.user != null || auth.currentUser != null) {
                onAuthSuccess()
            } else {
                onAuthError("No se pudo confirmar tu sesión con Google.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthUserCollisionException) {
            onAuthError("Ese correo ya está vinculado con otro método de inicio de sesión.")
        } catch (e: FirebaseAuthException) {
            val code = e.errorCode.uppercase()
            if (code == "ERROR_WEB_CONTEXT_CANCELED" || code == "ERROR_USER_CANCELLED") {
                onAuthCancelled()
            } else {
                onAuthError(friendlyAuthError(context, e))
            }
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase()
            if (msg.contains("canceled by the user") || msg.contains("cancelled by the user")) {
                onAuthCancelled()
            } else {
                onAuthError(friendlyAuthError(context, e))
            }
        }
    }
}

private fun isGenuineUserCancellation(e: GetCredentialCancellationException): Boolean {
    val msg = e.message.orEmpty().trim().lowercase()
    if (msg.isEmpty()) return true
    val failureKeywords = listOf(
        "28444", "developer", "reauth", "failed", "error", "token",
        "not authorized", "unauthorized", "config", "caller", "signature",
        "sha", "mismatch", "10:", "10]", "code 10", "blocked", "denied",
    )
    if (failureKeywords.any { msg.contains(it) }) return false
    return msg.contains("user cancel") ||
        msg.contains("canceled by the user") ||
        msg.contains("cancelled by the user") ||
        msg.contains("activity is cancelled") ||
        msg.contains("activity is canceled") ||
        msg.contains("dismiss")
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
    forceAccountChooser: Boolean = false,
) {
    val activity = context.findActivity() ?: run {
        onAuthError("No se pudo abrir la ventana de Google. Cierra el diálogo e inténtalo otra vez.")
        return
    }
    if (com.example.getFirebaseAuthOrNull(context) == null) {
        onAuthError("Este APK no tiene configuración de Firebase (falta app/google-services.json al compilar).")
        return
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onAuthError("Falta la configuración de Google Sign-In (google-services.json / default_web_client_id).")
        return
    }
    scope.launch {
        try {
            if (forceAccountChooser) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "clearCredentialState skipped: ${e.message}")
                }
            }
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val primaryRequest = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val result = try {
                finishFirebaseGoogleSignIn(credentialManager, activity, primaryRequest)
            } catch (e: NoCredentialException) {
                Log.w("Auth", "Primary GetSignInWithGoogleOption had NoCredentialException; retrying with GetGoogleIdOption")
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                finishFirebaseGoogleSignIn(credentialManager, activity, fallbackRequest)
            }
            result
                .onSuccess { onAuthSuccess() }
                .onFailure { onAuthError(friendlyAuthError(context, it)) }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled/interrupted: ${e.message}", e)
            if (isGenuineUserCancellation(e)) {
                onAuthCancelled()
            } else {
                val sha1 = getAppSigningSha1(context)
                onAuthError(
                    "Google Play Services cerró la ventana con error (${e.message ?: "cancelación inesperada"}).\n" +
                        "Toca 'Entrar con Google (Navegador)' abajo para entrar al instante.\nSHA-1: $sha1"
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialException) {
            onAuthError(friendlyAuthError(context, e))
        } catch (e: Exception) {
            onAuthError(friendlyAuthError(context, e))
        }
    }
}

fun signOutFromVexLink(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    Firebase.auth.signOut()
                } catch (e: Exception) {
                    Log.w("Auth", "Firebase signOut skipped: ${e.message}")
                }
                onSignOutComplete()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val heroPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_auth_hero) else null
    val iconPainter = if (LocalInspectionMode.current) painterResource(R.drawable.app_icon_foreground) else null

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { /* keep sign-in UI visible */ },
            scope = scope,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VexObsidian)
    ) {
        // Atmospheric top hero artwork
        AsyncImage(
            model = R.drawable.img_auth_hero,
            contentDescription = "Banner de VexLink",
            placeholder = heroPainter,
            error = heroPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .align(Alignment.TopCenter),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            VexObsidian.copy(alpha = 0.6f),
                            VexObsidian,
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            // Glowing brand prism logo
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(NeonCyan, NeonViolet)),
                        shape = RoundedCornerShape(24.dp),
                    )
                    .background(VexSurface),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.app_icon_foreground,
                    contentDescription = "Logo de VexLink",
                    placeholder = iconPainter,
                    error = iconPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "VexLink",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tienda de APKs y red social de creadores",
                style = MaterialTheme.typography.bodyLarge,
                color = NeonCyan,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Publica tus compilaciones, gana insignias verificadas y conecta con una comunidad que reseña e instala al instante.",
                style = MaterialTheme.typography.bodyMedium,
                color = VexTextSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Preview badge strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                VexBadge.entries.forEach { badge ->
                    BadgeChip(badge = badge, compact = true)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Feature highlight pills
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VexSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, VexOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    HighlightStat(Icons.Rounded.RocketLaunch, "Publica APKs", NeonCyan)
                    HighlightStat(Icons.Rounded.VerifiedUser, "Badges Reales", NeonViolet)
                    HighlightStat(Icons.Rounded.CloudDone, "Sync en Nube", MaterialTheme.colorScheme.tertiary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        },
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = VexObsidian,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("google_sign_in_button"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = VexObsidian,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Conectando...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Continuar con Google",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Perfil seguro · Reseñas y APKs sincronizados en tiempo real",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HighlightStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
