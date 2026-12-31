package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.rounded.Language
import androidx.credentials.CredentialManager
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.onGoogleWebSignInClicked
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonRose
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Luxury iPhone-dark style Welcome & Sign-In sheet with animated subtle tech grid,
 * drifting ambient orbs, pulsing VexLink logo halo, segmented Google Cloud / Modo Local tabs,
 * and instant guest exploration.
 * Note: Cloud sign-in uses real Jetpack Credential Manager Google Sign-In exclusively.
 */
@Composable
fun GuestSignInModal(
    reasonLabel: String = "",
    lowEndMode: Boolean = false,
    onDismiss: () -> Unit,
    onGoogleAuthSuccess: () -> Unit,
    onCreateLocalProfile: (displayName: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Google Cloud, 1 = Crear cuenta
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var localName by remember { mutableStateOf("") }

    val phase: Float
    val haloScale: Float
    if (lowEndMode) {
        phase = 0f
        haloScale = 1f
    } else {
        val transition = rememberInfiniteTransition(label = "login_ambient")
        val animPhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orb_phase",
        )
        val animScale by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "halo_scale",
        )
        phase = animPhase
        haloScale = animScale
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD905070C))
                .clickable(enabled = false) {}
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            // Subtle luxury ambient glow behind the card
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF0E1118),
                border = BorderStroke(0.9.dp, Color(0x22FFFFFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("guest_signin_modal"),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (!lowEndMode) {
                        // Subtle animated tech grid + floating cyan & violet ambient orbs
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(30.dp)),
                        ) {
                            val w = size.width
                            val h = size.height
                            val step = 30.dp.toPx()
                            var x = 0f
                            while (x < w) {
                                drawLine(
                                    color = Color(0x0AFFFFFF),
                                    start = Offset(x, 0f),
                                    end = Offset(x, h),
                                    strokeWidth = 1f,
                                )
                                x += step
                            }
                            var y = 0f
                            while (y < h) {
                                drawLine(
                                    color = Color(0x08FFFFFF),
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = 1f,
                                )
                                y += step
                            }
                            val ox1 = w * (0.18f + sin(phase * 2f * PI.toFloat()) * 0.08f)
                            val oy1 = h * (0.14f + cos(phase * 2f * PI.toFloat()) * 0.05f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF00F0FF).copy(alpha = 0.22f), Color.Transparent),
                                    center = Offset(ox1, oy1),
                                    radius = w * 0.65f,
                                ),
                                radius = w * 0.65f,
                                center = Offset(ox1, oy1),
                            )
                            val ox2 = w * (0.86f - cos(phase * 2f * PI.toFloat()) * 0.08f)
                            val oy2 = h * (0.28f + sin(phase * 2f * PI.toFloat()) * 0.06f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF8A2BE2).copy(alpha = 0.24f), Color.Transparent),
                                    center = Offset(ox2, oy2),
                                    radius = w * 0.6f,
                                ),
                                radius = w * 0.6f,
                                center = Offset(ox2, oy2),
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 20.dp),
                    ) {
                        // Top bar with subtle iOS drag handle + close button
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .width(38.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0x33FFFFFF)),
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .testTag("modal_close_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Cerrar",
                                    tint = VexTextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Centered pulsing halo logo
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .scale(haloScale)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                NeonCyan.copy(alpha = 0.28f),
                                                NeonViolet.copy(alpha = 0.14f),
                                                Color.Transparent,
                                            )
                                        )
                                    ),
                            )
                            VexLogoMark(
                                size = 66.dp,
                                floating = !lowEndMode,
                                showNeonGlow = !lowEndMode,
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Bienvenido a VexLink",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (reasonLabel.isNotBlank()) {
                                "Inicia sesión para $reasonLabel, sumar XP y ganar insignias reales."
                            } else {
                                "Tu tienda de APKs y estudio creador en una experiencia oscura de alto nivel."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = VexTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // iPhone-style segmented control
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF171B26))
                                .padding(4.dp),
                        ) {
                            listOf("Iniciar Sesión", "Crear cuenta").forEachIndexed { idx, label ->
                                val active = selectedTab == idx
                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (active) Color(0xFF242A3B) else Color.Transparent,
                                    border = if (active) BorderStroke(0.6.dp, Color(0x22FFFFFF)) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .clickable {
                                            errorMessage = null
                                            selectedTab = idx
                                        }
                                        .testTag("login_segment_$idx"),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        color = if (active) VexTextPrimary else VexTextMuted,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        if (!errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NeonRose.copy(alpha = 0.14f),
                                border = BorderStroke(0.7.dp, NeonRose.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = errorMessage.orEmpty(),
                                        color = NeonRose,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "login_tab_content",
                        ) { tab ->
                            if (tab == 0) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Button(
                                        onClick = {
                                            errorMessage = null
                                            isLoading = true
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isLoading = false
                                                    onGoogleAuthSuccess()
                                                },
                                                onAuthError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = { isLoading = false },
                                            )
                                        },
                                        enabled = !isLoading,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = VexTextPrimary,
                                            contentColor = VexObsidian,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("modal_google_signin_button"),
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                color = VexObsidian,
                                                strokeWidth = 2.4.dp,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text("Conectando...", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.AccountCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(22.dp),
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Continuar con Google",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            errorMessage = null
                                            isLoading = true
                                            onGoogleWebSignInClicked(
                                                context = context,
                                                onAuthSuccess = {
                                                    isLoading = false
                                                    onGoogleAuthSuccess()
                                                },
                                                onAuthError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = { isLoading = false },
                                            )
                                        },
                                        enabled = !isLoading,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(0.9.dp, NeonCyan.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("modal_google_web_signin_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Language,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Entrar con Google (Navegador)",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = NeonCyan,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            errorMessage = null
                                            isLoading = true
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isLoading = false
                                                    onGoogleAuthSuccess()
                                                },
                                                onAuthError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = { isLoading = false },
                                                forceAccountChooser = true,
                                            )
                                        },
                                        enabled = !isLoading,
                                        modifier = Modifier.testTag("modal_create_or_switch_google_button"),
                                    ) {
                                        Text(
                                            text = "Cambiar o agregar otra cuenta de Google",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = VexTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(VexSurface)
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CloudDone,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Cada cuenta guarda su propio estilo, marcos, placas, XP y badges en la nube sin mezclarse.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexTextSecondary,
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    OutlinedTextField(
                                        value = localName,
                                        onValueChange = { localName = it.take(40) },
                                        placeholder = { Text("Ej. AlexDev", color = VexTextMuted) },
                                        label = { Text("Nombre de creador") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Person,
                                                contentDescription = null,
                                                tint = NeonCyan,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = VexSurface,
                                            unfocusedContainerColor = VexSurface,
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = VexOutline,
                                            focusedTextColor = VexTextPrimary,
                                            unfocusedTextColor = VexTextPrimary,
                                            cursorColor = NeonCyan,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("modal_local_name_input"),
                                    )

                                    Button(
                                        onClick = {
                                            val clean = localName.trim().ifBlank { "Creador VexLink" }
                                            onCreateLocalProfile(clean)
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonCyan,
                                            contentColor = VexObsidian,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("modal_local_create_confirm"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Crear nueva cuenta",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        )
                                    }

                                    Text(
                                        text = "Tu nueva cuenta inicia desde cero: sin marcos, sin placas ni insignias de cuentas anteriores.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexTextMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("modal_continue_guest_button"),
                        ) {
                            Text(
                                text = "Seguir explorando como invitado",
                                color = VexTextSecondary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
