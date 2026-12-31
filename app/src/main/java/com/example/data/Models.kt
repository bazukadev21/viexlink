package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val FOUNDER_ADMIN_EMAIL = "bazukadev21@gmail.com"

enum class VexBadge(
    val key: String,
    val label: String,
    val description: String,
    val rarityLabel: String = "INSIGNIA VEXLINK",
    val isLimitedEdition: Boolean = false,
) {
    FOUNDER_CEO(
        key = "FOUNDER_CEO",
        label = "FOUNDER / CEO",
        description = "Exclusiva del fundador y administrador oficial verificado de VexLink.",
        rarityLabel = "ÚNICA · FUNDADOR",
        isLimitedEdition = true,
    ),
    COLABORADOR_OFICIAL(
        key = "COLABORADOR_OFICIAL",
        label = "Colaborador Oficial",
        description = "Otorgada exclusivamente por el Fundador a aliados oficiales de la comunidad.",
        rarityLabel = "EXCLUSIVA · STAFF",
        isLimitedEdition = true,
    ),
    FIN_DE_ANO_2026(
        key = "FIN_DE_ANO_2026",
        label = "Fin de Año 2026",
        description = "Etiqueta exclusiva de regalo solo para quienes celebraron el Fin de Año 2026 y recibieron el 2027 en VexLink. Edición limitada irrepetible.",
        rarityLabel = "EDICIÓN LIMITADA · 2026",
        isLimitedEdition = true,
    ),
    CREADOR_CONTENIDO(
        key = "CREADOR_CONTENIDO",
        label = "Creador de Contenido",
        description = "Para creadores de videos, reseñas y directos en TikTok o YouTube.",
        rarityLabel = "CREADOR DESTACADO",
    ),
    VERIFICADO(
        key = "VERIFICADO",
        label = "Verificado",
        description = "Identidad y cuenta conectada y verificada con Google.",
        rarityLabel = "VERIFICACIÓN",
    ),
    AFILIADO(
        key = "AFILIADO",
        label = "Afiliado",
        description = "Participa activamente apoyando con reseñas en la comunidad.",
        rarityLabel = "COMUNIDAD",
    ),
    CREATOR_APK(
        key = "CREATOR_APK",
        label = "Creator APK",
        description = "Publica compilaciones, proyectos y apps propias en VexLink.",
        rarityLabel = "DESARROLLADOR",
    ),
    BETA_TESTER(
        key = "BETA_TESTER",
        label = "Beta Tester",
        description = "Prueba builds, instala APKs y ayuda a mejorar la tienda.",
        rarityLabel = "TESTER",
    ),
    TOP_CREADOR(
        key = "TOP_CREADOR",
        label = "Top Creador",
        description = "Se desbloquea al alcanzar 300 XP o publicar 2 apps.",
        rarityLabel = "LOGRO ÉPICO",
    ),
    APK_INNOVATOR(
        key = "APK_INNOVATOR",
        label = "APK Innovator",
        description = "Genera un proyecto innovador usando APK Studio con IA.",
        rarityLabel = "INNOVACIÓN IA",
    );

    companion object {
        fun fromKey(raw: String): VexBadge? = entries.firstOrNull { it.key == raw }
        val allKeys: List<String> = entries.map { it.key }
        val founderProtectedKeys: Set<String> = setOf(FOUNDER_CEO.key, COLABORADOR_OFICIAL.key)
        val publicKeys: List<String> = entries.filter { it.key !in founderProtectedKeys }.map { it.key }
        val adminAssignableBadges: List<VexBadge> = entries.filter { it != FOUNDER_CEO }
    }
}

data class BadgeMission(
    val badge: VexBadge,
    val missionText: String,
    val xpReward: Int,
    val vxReward: Int,
    val targetProgress: Int,
)

val BADGE_MISSIONS: List<BadgeMission> = listOf(
    BadgeMission(
        badge = VexBadge.BETA_TESTER,
        missionText = "Descarga o instala tu primer APK",
        xpReward = 40,
        vxReward = 35,
        targetProgress = 1,
    ),
    BadgeMission(
        badge = VexBadge.AFILIADO,
        missionText = "Deja tu primera reseña en la comunidad",
        xpReward = 50,
        vxReward = 40,
        targetProgress = 1,
    ),
    BadgeMission(
        badge = VexBadge.CREATOR_APK,
        missionText = "Publica tu primera app en VexLink",
        xpReward = 80,
        vxReward = 60,
        targetProgress = 1,
    ),
    BadgeMission(
        badge = VexBadge.APK_INNOVATOR,
        missionText = "Genera un proyecto en APK Studio (IA)",
        xpReward = 100,
        vxReward = 80,
        targetProgress = 1,
    ),
    BadgeMission(
        badge = VexBadge.VERIFICADO,
        missionText = "Conecta Google y completa tu biografía",
        xpReward = 60,
        vxReward = 50,
        targetProgress = 1,
    ),
    BadgeMission(
        badge = VexBadge.TOP_CREADOR,
        missionText = "Alcanza 300 XP o publica 2 apps",
        xpReward = 120,
        vxReward = 100,
        targetProgress = 300,
    ),
)

enum class VexBanner(val key: String, val label: String, val costVx: Int, val subtitle: String) {
    OBSIDIAN("obsidian", "Obsidiana Mate", 0, "Clásico oscuro minimalista"),
    AURORA("aurora", "Aurora Cian", 80, "Destello diagonal azul e índigo"),
    NEBULA("nebula", "Nebulosa Violeta", 120, "Ondas violetas en movimiento"),
    EMERALD_PULSE("emerald_pulse", "Pulso Esmeralda", 150, "Rejilla cyber con onda verde"),
    GOLD_THRONE("gold_throne", "Trono Dorado", 250, "Oro y violeta de colección"),
    SUPERNOVA("supernova", "Supernova Cyber", 300, "Aura cósmica animada");

    companion object {
        fun fromKey(raw: String): VexBanner = entries.firstOrNull { it.key == raw } ?: OBSIDIAN
    }
}

enum class VexAvatarEffect(val key: String, val label: String, val costVx: Int, val subtitle: String) {
    NONE("none", "Ninguno", 0, "Borde clásico limpio"),
    NEON_RING("neon_ring", "Anillo Neón", 90, "Aro luminoso giratorio"),
    STAR_ORBIT("star_orbit", "Órbita Estelar", 140, "Partículas orbitando tu avatar"),
    PLASMA_AURA("plasma_aura", "Aura Plasma", 180, "Pulso eléctrico de energía"),
    CYBER_GLITCH("cyber_glitch", "Glitch Cyber", 220, "Segmentos tech rotativos"),
    FOUNDER_CROWN("founder_crown", "Corona Dorada", 280, "Halo dorado brillante con chispas");

    companion object {
        fun fromKey(raw: String): VexAvatarEffect = entries.firstOrNull { it.key == raw } ?: NONE
    }
}

enum class VexNameplate(
    val key: String,
    val label: String,
    val subtitle: String,
    val accentHex: Long,
    val requirementText: String = "Siempre disponible",
    val isFounderExclusive: Boolean = false,
) {
    NONE("none", "Clásico", "Sin placa de nombre", 0xFF8A94A6L, "Siempre disponible"),
    CYBER_TECH_RED("cyber_tech_red", "Cyber Tech", "Placa geométrica roja/negra", 0xFFFF1E2DL, "Publica 1 post en tu perfil"),
    CYBER_TECH_CYAN("cyber_tech_cyan", "Cyber Neón", "Placa geométrica cian eléctrica", 0xFF00F0FFL, "Descarga 2 APKs o alcanza 100 XP"),
    GALAXY("galaxy", "Galaxia Cósmica", "Planeta, anillos y nebulosa", 0xFF9C7CFFL, "Deja 2 reseñas o vincula TikTok / YouTube"),
    BLUE_FIRE("blue_fire", "Aura Fuego Azul", "Llamas azules con chispas", 0xFF00B8FFL, "Alcanza racha de 3 días o 250 XP"),
    FOUNDER_PRISM(
        key = "founder_prism",
        label = "Trono Prismático",
        subtitle = "Holograma cósmico exclusivo",
        accentHex = 0xFFFFD700L,
        requirementText = "Exclusivo del Fundador de VexLink",
        isFounderExclusive = true,
    );

    companion object {
        fun fromKey(raw: String): VexNameplate = entries.firstOrNull { it.key == raw } ?: NONE
        val selectableStyles: List<VexNameplate> = entries
        val allKeys: Set<String> = entries.map { it.key }.toSet()
    }
}

enum class StreakLevel(
    val level: Int,
    val title: String,
    val minDays: Int,
    val daysLabel: String,
    val subtitle: String,
    val accentHex: Long,
) {
    LEVEL_1(1, "Chispa Inicial", 1, "1–2 días", "Llama cálida amarilla/naranja", 0xFFFFB74DL),
    LEVEL_2(2, "Llama Activa", 3, "3–6 días", "Llama naranja/fucsia", 0xFFFF7043L),
    LEVEL_3(3, "Fuego Intenso", 7, "7–13 días", "Fuego intenso magenta", 0xFFFF3D81L),
    LEVEL_4(4, "Magma Brillante", 14, "14–29 días", "Magma brillante pulsante", 0xFFE040FBL),
    LEVEL_5(5, "Plasma Cósmico", 30, "30–59 días", "Plasma azul/violeta", 0xFF7C4DFFL),
    LEVEL_6(6, "Racha Legendaria", 60, "60+ días", "Llama neón cian/turquesa", 0xFF00F0FFL);

    companion object {
        fun forDays(days: Int): StreakLevel = when {
            days >= 60 -> LEVEL_6
            days >= 30 -> LEVEL_5
            days >= 14 -> LEVEL_4
            days >= 7 -> LEVEL_3
            days >= 3 -> LEVEL_2
            else -> LEVEL_1
        }
    }
}

enum class VexAvatarFrame(
    val key: String,
    val label: String,
    val subtitle: String,
    val requirementText: String,
    @DrawableRes val drawableRes: Int,
    val accentHex: Long,
    val frameScale: Float = 1.36f,
    val xOffsetFraction: Float = 0f,
    val yOffsetFraction: Float = 0f,
    val isLegendary: Boolean = false,
) {
    NONE(
        key = "none",
        label = "Sin marco",
        subtitle = "Avatar clásico limpio",
        requirementText = "Siempre disponible",
        drawableRes = 0,
        accentHex = 0xFF8A94A6L,
    ),
    SNOWMAN(
        key = "snowman",
        label = "Muñeco de Nieve",
        subtitle = "Regalo de bienvenida",
        requirementText = "Inicia sesión por primera vez",
        drawableRes = R.drawable.frame_snowman,
        accentHex = 0xFF4FC3F7L,
        frameScale = 1.38f,
        xOffsetFraction = -0.04f,
        yOffsetFraction = 0.01f,
    ),
    STAR_ORBIT(
        key = "star_orbit",
        label = "Órbita Estelar",
        subtitle = "Púrpura y cian cósmico",
        requirementText = "Sube tu foto y escribe tu biografía",
        drawableRes = R.drawable.frame_star_orbit,
        accentHex = 0xFFBA68C8L,
        frameScale = 1.34f,
    ),
    CRIMSON_STAR(
        key = "crimson_star",
        label = "Núcleo Estelar",
        subtitle = "Rojo carmesí y dorado",
        requirementText = "Deja 3 reseñas en apps del feed",
        drawableRes = R.drawable.frame_crimson_star,
        accentHex = 0xFFFF5252L,
        frameScale = 1.34f,
    ),
    THORNS(
        key = "thorns",
        label = "Corona de Espinas",
        subtitle = "Acero metálico forjado",
        requirementText = "Alcanza una racha diaria de 7 días",
        drawableRes = R.drawable.frame_thorns,
        accentHex = 0xFFB0BEC5L,
        frameScale = 1.38f,
    ),
    GOTHIC_WINGS(
        key = "gothic_wings",
        label = "Alas Góticas",
        subtitle = "Orbe púrpura y plumas",
        requirementText = "Publica 1 APK o usa APK Studio IA",
        drawableRes = R.drawable.frame_gothic_wings,
        accentHex = 0xFFCE93D8L,
        frameScale = 1.42f,
        xOffsetFraction = -0.03f,
        yOffsetFraction = 0.01f,
    ),
    DRAGON(
        key = "dragon",
        label = "Dragón Ouroboros",
        subtitle = "Marco carmesí legendario",
        requirementText = "Consigue 3 insignias o Nivel 5 (400 XP)",
        drawableRes = R.drawable.frame_dragon,
        accentHex = 0xFFFF1744L,
        frameScale = 1.44f,
        yOffsetFraction = -0.06f,
        isLegendary = true,
    );

    companion object {
        fun fromKey(raw: String): VexAvatarFrame = entries.firstOrNull { it.key == raw } ?: NONE
        val collectibles: List<VexAvatarFrame> = entries.filter { it != NONE }
        val allKeys: Set<String> = entries.map { it.key }.toSet()
    }
}

data class AppReleaseInfo(
    val versionCode: Int = 1,
    val versionName: String = "1.0",
    val notes: String = "",
    val downloadUrl: String = "",
)

data class StoreAnnouncement(
    val title: String = "",
    val message: String = "",
    val active: Boolean = false,
)

fun showcaseNameplateForAuthor(@Suppress("UNUSED_PARAMETER") authorId: String): VexNameplate =
    VexNameplate.NONE

fun showcaseAvatarFrameForAuthor(@Suppress("UNUSED_PARAMETER") authorId: String): VexAvatarFrame =
    VexAvatarFrame.NONE

val APP_CATEGORIES = listOf(
    "Todas",
    "Personalización",
    "Utilidades",
    "Audio & Video",
    "Seguridad",
    "Juegos",
    "Productividad",
)

private const val PUBLIC_ID_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

fun generatePublicId(seed: String): String {
    val clean = seed.trim()
    val hash = clean.fold(2166136261uL) { acc, ch ->
        (acc xor ch.code.toULong()) * 16777619uL
    }
    val sb = StringBuilder("VX-")
    var v = hash
    repeat(5) {
        val idx = (v % PUBLIC_ID_CHARS.length.toULong()).toInt()
        sb.append(PUBLIC_ID_CHARS[idx])
        v = (v / PUBLIC_ID_CHARS.length.toULong()) xor (v shl 7)
    }
    return sb.toString()
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val publicId: String = "",
    val displayName: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val photoBase64: String = "",
    val bannerKey: String = VexBanner.OBSIDIAN.key,
    val avatarEffectKey: String = VexAvatarEffect.NONE.key,
    val avatarFrameKey: String = VexAvatarFrame.NONE.key,
    val nameplateKey: String = VexNameplate.NONE.key,
    val tiktokUrl: String = "",
    val youtubeUrl: String = "",
    val badges: List<String> = emptyList(),
    val ownedBannerKeys: List<String> = emptyList(),
    val ownedEffectKeys: List<String> = emptyList(),
    val unlockedFrameKeys: List<String> = emptyList(),
    val unlockedNameplateKeys: List<String> = emptyList(),
    val unlockedBadgeKeys: List<String> = emptyList(),
    val totalXp: Long = 0L,
    val vexCoins: Long = 0L,
    val streakDays: Long = 0L,
    val publicProfile: Boolean = true,
    val suspended: Boolean = false,
    val publishedCount: Long = 0L,
    val downloadsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val resolvedPublicId: String get() = publicId.ifBlank {
        if (userId.isBlank()) "VX-GUEST" else generatePublicId(userId)
    }
}

@Keep
@IgnoreExtraProperties
data class UserInstall(
    @DocumentId val id: String = "",
    val userId: String = "",
    val appId: String = "",
    val appTitle: String = "",
    val version: String = "",
    @ServerTimestamp val installedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VexApp(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoBase64: String = "",
    val authorBadges: List<String> = emptyList(),
    val title: String = "",
    val version: String = "",
    val category: String = "",
    val description: String = "",
    val apkUrl: String = "",
    val apkFileName: String = "",
    val apkSizeLabel: String = "",
    val iconBase64: String = "",
    val bannerBase64: String = "",
    val screenshotsBase64: List<String> = emptyList(),
    val presetBannerKey: String = "",
    val downloadCount: Long = 0L,
    val ratingAvg: Double = 0.0,
    val reviewCount: Long = 0L,
    val featured: Boolean = false,
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val official: Boolean get() = authorId.startsWith("official_")
}

@Keep
@IgnoreExtraProperties
data class AppReview(
    @DocumentId val id: String = "",
    val appId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoBase64: String = "",
    val authorBadges: List<String> = emptyList(),
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CreatorPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoBase64: String = "",
    val authorBadges: List<String> = emptyList(),
    val tag: String = "Update",
    val text: String = "",
    val imageBase64: String = "",
    val likesCount: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ShowcaseMeta(
    val screenshotResIds: List<Int>,
    val baseLikes: Long,
    val aiVerified: Boolean = true,
    val tagline: String,
    val accentHex: Long,
)

data class DownloadSource(
    val platformName: String,
    val badgeLabel: String,
    val isExternalLink: Boolean,
)

fun detectDownloadSource(apkUrl: String, apkFileName: String = ""): DownloadSource {
    val url = apkUrl.trim().lowercase()
    return when {
        url.contains("mediafire.com") -> DownloadSource(
            platformName = "MediaFire",
            badgeLabel = "Descarga vía MediaFire",
            isExternalLink = true,
        )
        url.contains("drive.google.com") || url.contains("docs.google.com") -> DownloadSource(
            platformName = "Drive",
            badgeLabel = "Descarga vía Google Drive",
            isExternalLink = true,
        )
        url.contains("mega.nz") || url.contains("mega.co.nz") -> DownloadSource(
            platformName = "MEGA",
            badgeLabel = "Descarga vía MEGA",
            isExternalLink = true,
        )
        url.contains("github.com") -> DownloadSource(
            platformName = "GitHub",
            badgeLabel = "Descarga vía GitHub",
            isExternalLink = true,
        )
        url.startsWith("http://") || url.startsWith("https://") -> DownloadSource(
            platformName = "Enlace",
            badgeLabel = "Descarga externa",
            isExternalLink = true,
        )
        else -> DownloadSource(
            platformName = "APK",
            badgeLabel = if (apkFileName.isNotBlank()) "Archivo .apk directo" else "Archivo .apk",
            isExternalLink = false,
        )
    }
}

@DrawableRes
fun resolvePresetBanner(key: String): Int? = when (key) {
    "hyperlauncher" -> R.drawable.img_app_hyperlauncher
    "soundpulse" -> R.drawable.img_app_soundpulse
    "netshield" -> R.drawable.img_app_netshield
    "hero" -> R.drawable.img_auth_hero
    else -> null
}

/**
 * Empty catalog container retained for optional editorial curation.
 * VexLink runs with zero bot accounts and zero inflated follower/like counters.
 */
object OfficialCatalog {
    val creators: List<UserProfile> = emptyList()
    val showcaseMeta: Map<String, ShowcaseMeta> = emptyMap()
    val featuredApps: List<VexApp> = emptyList()
    val starterReviews: Map<String, List<AppReview>> = emptyMap()
    val simulatedPosts: List<VexApp> = emptyList()
    val simulatedComments: List<Triple<String, String, String>> = emptyList()
    val creatorPosts: List<CreatorPost> = emptyList()
}
