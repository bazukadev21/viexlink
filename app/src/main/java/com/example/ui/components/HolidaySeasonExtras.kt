package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VexApp
import com.example.ui.theme.FounderGoldBright
import com.example.ui.theme.HolidayCrimson
import com.example.ui.theme.HolidayGold
import com.example.ui.theme.HolidayNight
import com.example.ui.theme.HolidayPine
import com.example.ui.theme.HolidaySnow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonVioletBright
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextPrimary
import com.example.ui.theme.VexTextSecondary
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Returns true strictly during the Christmas/New Year countdown window (December 1..31).
 * Automatically turns false on January 1 at 12:00:00 AM.
 */
@Composable
fun rememberIsChristmasSeason(): Boolean {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }
    return remember(nowMillis) {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        cal.get(Calendar.MONTH) == Calendar.DECEMBER && cal.get(Calendar.DAY_OF_MONTH) <= 31
    }
}

fun shareVexLinkInvite(context: Context, publicId: String = "") {
    val cleanId = publicId.trim()
    val message = buildString {
        append("¡Únete a VexLink! 🚀\n")
        append("Descubre, publica y comparte APKs reales con creadores de la comunidad.\n")
        if (cleanId.isNotBlank() && cleanId != "VX-GUEST") {
            append("Búscame con mi ID: $cleanId\n")
        }
        append("¡Reclama también tu etiqueta exclusiva Fin de Año 2026!")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Te invito a VexLink")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(intent, "Invitar amigos a VexLink"))
}

fun shareVexApk(context: Context, app: VexApp) {
    val message = buildString {
        append("¡Mira esta app en VexLink! 🔥\n")
        append("${app.title} v${app.version} por ${app.authorName}\n")
        if (app.apkUrl.isNotBlank()) append("${app.apkUrl}\n")
        else if (app.apkFileName.isNotBlank()) append("Archivo: ${app.apkFileName}\n")
        append("Descárgala y compite en el Top APKs de VexLink.")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Compartir ${app.title}")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir ${app.title}"))
}

/**
 * Cute Christmas snow-cap and tiny glowing holly berry overlay for featured buttons.
 * Automatically disappears on Jan 1 at 12:00 AM.
 */
@Composable
fun FestiveButtonSnowCap(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Smooth fluffy snow cap across the top edge
        val snowPath = Path().apply {
            moveTo(0f, h * 0.65f)
            quadraticTo(w * 0.14f, 0f, w * 0.3f, h * 0.42f)
            quadraticTo(w * 0.5f, -h * 0.08f, w * 0.72f, h * 0.38f)
            quadraticTo(w * 0.88f, 0f, w, h * 0.6f)
            lineTo(w, h)
            quadraticTo(w * 0.75f, h * 0.56f, w * 0.52f, h * 0.88f)
            quadraticTo(w * 0.28f, h * 0.54f, 0f, h * 0.92f)
            close()
        }
        drawPath(path = snowPath, color = HolidaySnow.copy(alpha = 0.95f))

        // Tiny festive holly leaf & red berry on the right corner
        val bx = w * 0.82f
        val by = h * 0.48f
        drawCircle(color = HolidayPine, radius = 3.2.dp.toPx(), center = Offset(bx - 3.dp.toPx(), by + 1.dp.toPx()))
        drawCircle(color = HolidayCrimson, radius = 2.4.dp.toPx(), center = Offset(bx, by))
        drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 0.8.dp.toPx(), center = Offset(bx - 0.7.dp.toPx(), by - 0.7.dp.toPx()))
    }
}

private data class RoadmapEvent(
    val monthTag: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
)

private val UPCOMING_UPDATES = listOf(
    RoadmapEvent(
        monthTag = "ENE 2027",
        title = "Chat entre usuarios",
        subtitle = "Mensajes y grupos en vivo",
        icon = Icons.Rounded.Forum,
        accent = NeonCyan,
    ),
    RoadmapEvent(
        monthTag = "ENE 2027",
        title = "Retos y premios",
        subtitle = "Torneos de creadores APK",
        icon = Icons.Rounded.EmojiEvents,
        accent = HolidayGold,
    ),
    RoadmapEvent(
        monthTag = "FEB 2027",
        title = "Sincronización Pro",
        subtitle = "Respaldo rápido en la nube",
        icon = Icons.Rounded.CloudSync,
        accent = NeonEmerald,
    ),
    RoadmapEvent(
        monthTag = "FEB 2027",
        title = "Nuevos efectos",
        subtitle = "Marcos, placas y animaciones",
        icon = Icons.Rounded.AutoAwesome,
        accent = NeonVioletBright,
    ),
)

/**
 * Sleek horizontal calendar of upcoming VexLink updates shown at the top of Home.
 */
@Composable
fun UpcomingUpdatesCalendarCard(
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    val pulse = if (animate) {
        val t = rememberInfiniteTransition(label = "roadmap_pulse")
        val p by t.animateFloat(
            initialValue = 0.65f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "roadmap_pulse_val",
        )
        p
    } else 0.85f

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VexSurface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(NeonCyan.copy(alpha = 0.55f), HolidayGold.copy(alpha = pulse * 0.7f), NeonVioletBright.copy(alpha = 0.55f))
            ),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_updates_calendar"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                    .testTag("home_updates_calendar_toggle"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Calendario de actualizaciones",
                    tint = NeonCyan,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Próximas actualizaciones",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = VexTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NeonCyan.copy(alpha = 0.14f),
                    border = BorderStroke(0.7.dp, NeonCyan.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = if (expanded) "Ocultar" else "2027",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                        ),
                        color = NeonCyan,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("home_updates_calendar_chevron"),
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Minimizar calendario" else "Expandir calendario",
                        tint = VexTextSecondary,
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                LazyRow(
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 12.dp, top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                items(UPCOMING_UPDATES, key = { "${it.monthTag}_${it.title}" }) { item ->
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = VexSurfaceHigh,
                        border = BorderStroke(0.8.dp, item.accent.copy(alpha = 0.42f)),
                        modifier = Modifier.width(156.dp),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = item.accent.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = item.monthTag,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.4.sp,
                                        ),
                                        color = item.accent,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = item.accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = VexTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

/**
 * Festive Share & Invite Friends card with native Android share chooser.
 * Decorated with a snow cap on the CTA button during December (auto-removed Jan 1 00:00 AM).
 */
@Composable
fun InviteFriendsCard(
    publicId: String,
    animate: Boolean,
    isChristmasSeason: Boolean,
    onInviteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VexSurface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                if (isChristmasSeason) {
                    listOf(HolidayCrimson.copy(alpha = 0.7f), HolidayGold.copy(alpha = 0.8f), HolidayPine.copy(alpha = 0.7f))
                } else {
                    listOf(NeonCyan.copy(alpha = 0.6f), NeonEmerald.copy(alpha = 0.6f))
                }
            ),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_invite_friends_card"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(HolidayGold.copy(alpha = 0.24f), NeonCyan.copy(alpha = 0.2f))
                        )
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.GroupAdd,
                    contentDescription = "Invitar amigos",
                    tint = HolidayGold,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Invita y comparte APKs",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = VexTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (publicId.isNotBlank() && publicId != "VX-GUEST") {
                        "Comparte tu ID $publicId con amigos"
                    } else {
                        "Envía la invitación por WhatsApp o redes"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = VexTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(contentAlignment = Alignment.TopCenter) {
                Button(
                    onClick = onInviteClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isChristmasSeason) HolidayCrimson else NeonCyan,
                        contentColor = if (isChristmasSeason) HolidaySnow else VexObsidian,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_invite_button"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Invitar",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                if (isChristmasSeason && animate) {
                    FestiveButtonSnowCap(
                        visible = true,
                        modifier = Modifier
                            .width(86.dp)
                            .height(12.dp),
                    )
                }
            }
        }
    }
}

private data class FireworkBurst(
    val xFraction: Float,
    val yFraction: Float,
    val color: Color,
    val phaseOffset: Float,
)

private val FIREWORK_BURSTS = listOf(
    FireworkBurst(0.22f, 0.24f, HolidayGold, 0.0f),
    FireworkBurst(0.78f, 0.2f, NeonCyan, 0.33f),
    FireworkBurst(0.50f, 0.16f, Color(0xFFFF4081), 0.66f),
    FireworkBurst(0.18f, 0.68f, NeonEmerald, 0.45f),
    FireworkBurst(0.84f, 0.72f, FounderGoldBright, 0.18f),
)

/**
 * Spectacular full-screen End-of-Season farewell & New Year gift surprise overlay.
 * Appears automatically on Jan 1 at 12:00 AM (and can be previewed from Home).
 */
@Composable
fun NewYearFarewellFullScreenOverlay(
    year: Int,
    animate: Boolean,
    onContinue: () -> Unit,
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    val cardScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.86f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "farewell_scale",
    )

    val phase = if (animate) {
        val t = rememberInfiniteTransition(label = "farewell_fx")
        val p by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
            label = "farewell_phase",
        )
        p
    } else 0.4f

    val pulse = if (animate) {
        val t = rememberInfiniteTransition(label = "farewell_pulse")
        val p by t.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "farewell_pulse_val",
        )
        p
    } else 1f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0618),
                        HolidayNight,
                        Color(0xFF04070D),
                    )
                )
            )
            .clickable(enabled = false, onClick = {})
            .testTag("new_year_farewell_overlay"),
    ) {
        // Fireworks + golden confetti rain canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            FIREWORK_BURSTS.forEach { burst ->
                val localP = (phase + burst.phaseOffset) % 1f
                val cx = burst.xFraction * w
                val cy = burst.yFraction * h
                val radius = localP * 88.dp.toPx()
                val alpha = (1f - localP).coerceIn(0f, 1f)
                val rayCount = 14
                for (i in 0 until rayCount) {
                    val angle = i * (2f * PI.toFloat() / rayCount)
                    val sx = cx + cos(angle) * (radius * 0.25f)
                    val sy = cy + sin(angle) * (radius * 0.25f)
                    val ex = cx + cos(angle) * radius
                    val ey = cy + sin(angle) * radius
                    drawLine(
                        color = burst.color.copy(alpha = alpha * 0.85f),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = (2.6f * (1f - localP * 0.5f)).dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.9f),
                        radius = 2.dp.toPx(),
                        center = Offset(ex, ey),
                    )
                }
            }

            // Falling golden confetti dots
            val confettiCount = 24
            for (i in 0 until confettiCount) {
                val fracX = ((i * 37) % 100) / 100f
                val fracY = ((phase + i * 0.13f) % 1f)
                val drift = sin(phase * 2f * PI.toFloat() + i) * 14.dp.toPx()
                val color = when (i % 4) {
                    0 -> HolidayGold
                    1 -> NeonCyan
                    2 -> Color(0xFFFF6B9E)
                    else -> Color.White
                }
                drawCircle(
                    color = color.copy(alpha = 0.72f),
                    radius = (1.8f + (i % 3) * 0.8f).dp.toPx(),
                    center = Offset((fracX * w + drift).coerceIn(6f, w - 6f), fracY * h),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .scale(cardScale)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = HolidayGold.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, HolidayGold.copy(alpha = 0.78f)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = HolidayGold,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "GRACIAS ${year - 1} · BIENVENIDO $year",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.9.sp,
                        ),
                        color = HolidayGold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            // Glowing floating gift icon
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(pulse)
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                HolidayGold.copy(alpha = 0.42f),
                                HolidayCrimson.copy(alpha = 0.18f),
                                Color.Transparent,
                            )
                        )
                    ),
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF281A05),
                    border = BorderStroke(
                        2.dp,
                        Brush.linearGradient(listOf(HolidayGold, Color.White, NeonCyan, HolidayGold)),
                    ),
                    modifier = Modifier.size(78.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "Regalo de Año Nuevo",
                            tint = FounderGoldBright,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }
            }

            Text(
                text = "¡La temporada\nse ha ido!",
                style = TextStyle(
                    brush = Brush.horizontalGradient(
                        listOf(Color.White, HolidayGold, NeonCyan, Color(0xFFFF9A9E))
                    ),
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.8).sp,
                ),
                textAlign = TextAlign.Center,
            )

            Text(
                text = "Gracias por celebrar cada momento en VexLink. Que este $year sea un año lleno de salud, paz, metas cumplidas y grandes bendiciones para ti y los tuyos. ¡Nunca dejes de creer en lo que construyes!",
                style = MaterialTheme.typography.bodyMedium,
                color = HolidaySnow.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HolidayGold,
                    contentColor = VexObsidian,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("new_year_farewell_continue_button"),
            ) {
                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "¡A empezar el $year!",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
