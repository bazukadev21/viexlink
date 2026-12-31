package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppReleaseInfo
import com.example.data.AppReview
import com.example.data.CreatorPost
import com.example.data.OfficialCatalog
import com.example.data.StoreAnnouncement
import com.example.data.UiState
import com.example.data.UserInstall
import com.example.data.UserProfile
import com.example.data.VexAiService
import com.example.data.VexApp
import com.example.data.VexBadge
import com.example.data.VexRepository
import com.example.BuildConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VexViewModel(
    private val repository: VexRepository?,
    val cloudUserId: String?,
    initialDisplayName: String,
    initialPhotoUrl: String,
) : ViewModel() {

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    // Download progress per appId: 0f..1f while installing
    private val _installProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val installProgress: StateFlow<Map<String, Float>> = _installProgress.asStateFlow()

    // Local guest/demo profile when user creates an instant local account
    private val _localProfile = MutableStateFlow<UserProfile?>(null)
    val localProfile: StateFlow<UserProfile?> = _localProfile.asStateFlow()

    // Locally published APKs (for instant local account) + simulated community drops
    private val _localCommunityApps = MutableStateFlow<List<VexApp>>(emptyList())
    val localCommunityApps: StateFlow<List<VexApp>> = _localCommunityApps.asStateFlow()

    // Locally tracked installs so Guests can install freely right on launch
    private val _localInstalls = MutableStateFlow<List<UserInstall>>(emptyList())
    val localInstalls: StateFlow<List<UserInstall>> = _localInstalls.asStateFlow()

    // Locally stored creator posts (offline/local accounts)
    private val _localPosts = MutableStateFlow<List<CreatorPost>>(emptyList())
    val localPosts: StateFlow<List<CreatorPost>> = _localPosts.asStateFlow()

    private val _isPublishingPost = MutableStateFlow(false)
    val isPublishingPost: StateFlow<Boolean> = _isPublishingPost.asStateFlow()

    // Liked app IDs + dynamic count deltas
    private val _likedAppIds = MutableStateFlow<Set<String>>(emptySet())
    val likedAppIds: StateFlow<Set<String>> = _likedAppIds.asStateFlow()

    // Reviews for official / local / simulated apps
    private val _officialReviews = MutableStateFlow(OfficialCatalog.starterReviews)
    val officialReviews: StateFlow<Map<String, List<AppReview>>> = _officialReviews.asStateFlow()

    // Track simulation index so button adds varied live community updates
    private var simPostIndex = 0
    private var simCommentIndex = 0

    private val _selectedApp = MutableStateFlow<VexApp?>(null)
    val selectedApp: StateFlow<VexApp?> = _selectedApp.asStateFlow()

    private val _selectedCreator = MutableStateFlow<UserProfile?>(null)
    val selectedCreator: StateFlow<UserProfile?> = _selectedCreator.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Todas")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private val _isGeneratingAi = MutableStateFlow(false)
    val isGeneratingAi: StateFlow<Boolean> = _isGeneratingAi.asStateFlow()

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    private val _updateStatusMessage = MutableStateFlow<String?>(null)
    val updateStatusMessage: StateFlow<String?> = _updateStatusMessage.asStateFlow()

    private val _manualReleaseCheck = MutableStateFlow<AppReleaseInfo?>(null)

    private val _lastLiveSyncMillis = MutableStateFlow(0L)
    val lastLiveSyncMillis: StateFlow<Long> = _lastLiveSyncMillis.asStateFlow()

    val releaseInfoState: StateFlow<AppReleaseInfo?> =
        if (repository != null && !cloudUserId.isNullOrBlank()) {
            combine(
                repository.observeLatestRelease().catch { emit(null) },
                _manualReleaseCheck,
            ) { live, manual ->
                when {
                    live == null -> manual
                    manual == null -> live
                    manual.versionCode > live.versionCode -> manual
                    else -> live
                }
            }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
        } else {
            _manualReleaseCheck.asStateFlow()
        }

    val announcementState: StateFlow<StoreAnnouncement?> =
        if (repository != null && !cloudUserId.isNullOrBlank()) {
            repository.observeAnnouncement()
                .catch { emit(null) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, null)
        } else {
            MutableStateFlow<StoreAnnouncement?>(null).asStateFlow()
        }

    // Firestore streams — strictly gated behind cloudUserId != null
    val cloudProfileState: StateFlow<UiState<UserProfile?>> =
        if (repository != null && !cloudUserId.isNullOrBlank()) {
            repository.observeMyProfile(cloudUserId)
                .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .catch { error -> emitUnwrappedError("profile", error) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)
        } else {
            MutableStateFlow<UiState<UserProfile?>>(UiState.Success(null)).asStateFlow()
        }

    val creatorsState: StateFlow<UiState<List<UserProfile>>> =
        if (repository != null && !cloudUserId.isNullOrBlank()) {
            repository.observeCreators()
                .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
                .catch { error -> emitUnwrappedError("creators", error) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))
        } else {
            MutableStateFlow<UiState<List<UserProfile>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val communityAppsState: StateFlow<UiState<List<VexApp>>> =
        if (repository != null && !cloudUserId.isNullOrBlank()) {
            repository.observeCommunityApps()
                .map<List<VexApp>, UiState<List<VexApp>>> { list ->
                    _lastLiveSyncMillis.value = System.currentTimeMillis()
                    UiState.Success(list)
                }
                .catch { error -> emitUnwrappedError("apps", error) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Success(emptyList()))
        } else {
            MutableStateFlow<UiState<List<VexApp>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val cloudInstallsState: StateFlow<UiState<List<UserInstall>>> =
        if (repository != null && !cloudUserId.isNullOrBlank()) {
            repository.observeInstalls(cloudUserId)
                .map<List<UserInstall>, UiState<List<UserInstall>>> { UiState.Success(it) }
                .catch { error -> emitUnwrappedError("installs", error) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))
        } else {
            MutableStateFlow<UiState<List<UserInstall>>>(UiState.Success(emptyList())).asStateFlow()
        }

    val activeReviewsState: StateFlow<UiState<List<AppReview>>> = _selectedApp
        .flatMapLatest { app ->
            if (app == null || app.official || app.id.startsWith("local_") || repository == null || cloudUserId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeReviews(app.id)
                    .map<List<AppReview>, UiState<List<AppReview>>> { UiState.Success(it) }
                    .catch { error -> emitUnwrappedError("reviews", error) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

    val myCloudPostsState: StateFlow<List<CreatorPost>> =
        if (repository != null && !cloudUserId.isNullOrBlank()) {
            repository.observeUserPosts(cloudUserId)
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
        } else {
            MutableStateFlow<List<CreatorPost>>(emptyList()).asStateFlow()
        }

    val selectedCreatorPostsState: StateFlow<List<CreatorPost>> = _selectedCreator
        .flatMapLatest { creator ->
            if (creator == null) {
                flowOf(emptyList())
            } else if (creator.userId.startsWith("official_") || repository == null || cloudUserId.isNullOrBlank()) {
                flowOf(OfficialCatalog.creatorPosts.filter { it.authorId == creator.userId })
            } else {
                repository.observeUserPosts(creator.userId)
                    .catch { emit(emptyList()) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    init {
        if (repository != null && !cloudUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repository.ensureUserProfile(initialDisplayName, initialPhotoUrl)
                    .onFailure { Log.w(TAG, "Profile bootstrap failed: ${it.message}") }
            }
        }
    }

    fun hasActiveAccount(): Boolean = !cloudUserId.isNullOrBlank() || _localProfile.value != null

    fun createInstantLocalProfile(
        displayName: String,
        onAccountKeyCreated: (String) -> Unit = {},
    ) {
        val cleanName = displayName.trim().ifBlank { "Creador VexLink" }
        val uniqueId = "local_${System.currentTimeMillis()}"
        onAccountKeyCreated(uniqueId)
        _localPosts.value = emptyList()
        _localInstalls.value = emptyList()
        _localProfile.value = UserProfile(
            id = uniqueId,
            userId = uniqueId,
            displayName = cleanName,
            bio = "Explorando y creando APKs en VexLink.",
            bannerKey = com.example.data.VexBanner.OBSIDIAN.key,
            avatarEffectKey = com.example.data.VexAvatarEffect.NONE.key,
            avatarFrameKey = com.example.data.VexAvatarFrame.NONE.key,
            nameplateKey = com.example.data.VexNameplate.NONE.key,
            badges = emptyList(),
            publishedCount = 0,
            downloadsCount = 0,
        )
        _toastMessage.tryEmit("¡Cuenta nueva creada para $cleanName! Empiezas desde cero.")
    }

    fun clearLocalProfile() {
        _localProfile.value = null
        _toastMessage.tryEmit("Volviste al Modo Invitado")
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun openAppDetail(app: VexApp) {
        _selectedApp.value = app
    }

    fun closeAppDetail() {
        _selectedApp.value = null
    }

    fun openCreatorProfile(
        userId: String,
        fallbackName: String,
        fallbackBadges: List<String>,
        fallbackPhotoBase64: String,
    ) {
        val cloudCreators = (creatorsState.value as? UiState.Success)?.data.orEmpty()
        val myProfile = currentProfileOrNull()
        val match = when {
            myProfile != null && myProfile.userId == userId -> myProfile
            else -> (cloudCreators + OfficialCatalog.creators).firstOrNull { it.userId == userId }
        }
        _selectedCreator.value = match ?: UserProfile(
            id = userId,
            userId = userId,
            displayName = fallbackName.ifBlank { "Creador VexLink" },
            bio = "Creador de la comunidad VexLink.",
            photoBase64 = fallbackPhotoBase64,
            badges = fallbackBadges,
        )
    }

    fun closeCreatorProfile() {
        _selectedCreator.value = null
    }

    fun syncCosmetics(
        bannerKey: String,
        avatarEffectKey: String,
        nameplateKey: String? = null,
        avatarFrameKey: String? = null,
        ownedBannerKeys: Set<String>? = null,
        ownedEffectKeys: Set<String>? = null,
        unlockedFrameKeys: Set<String>? = null,
        unlockedNameplateKeys: Set<String>? = null,
    ) {
        if (repository == null || cloudUserId.isNullOrBlank()) {
            _localProfile.update { current ->
                current?.copy(
                    bannerKey = bannerKey,
                    avatarEffectKey = avatarEffectKey,
                    nameplateKey = nameplateKey ?: current.nameplateKey,
                    avatarFrameKey = avatarFrameKey ?: current.avatarFrameKey,
                )
            }
            return
        }
        viewModelScope.launch {
            repository.updateCosmetics(
                bannerKey = bannerKey,
                avatarEffectKey = avatarEffectKey,
                nameplateKey = nameplateKey,
                avatarFrameKey = avatarFrameKey,
                ownedBannerKeys = ownedBannerKeys,
                ownedEffectKeys = ownedEffectKeys,
                unlockedFrameKeys = unlockedFrameKeys,
                unlockedNameplateKeys = unlockedNameplateKeys,
            )
        }
    }

    fun syncProgression(
        totalXp: Int,
        vexCoins: Int,
        streakDays: Int,
        unlockedBadgeKeys: Set<String>,
        unlockedFrameKeys: Set<String>,
        unlockedNameplateKeys: Set<String>,
    ) {
        val repo = repository ?: return
        if (cloudUserId.isNullOrBlank()) return
        viewModelScope.launch {
            repo.syncProgression(
                totalXp = totalXp,
                vexCoins = vexCoins,
                streakDays = streakDays,
                unlockedBadgeKeys = unlockedBadgeKeys,
                unlockedFrameKeys = unlockedFrameKeys,
                unlockedNameplateKeys = unlockedNameplateKeys,
            )
        }
    }

    fun checkForUpdatesNow() {
        if (_isCheckingUpdates.value) return
        if (repository == null || cloudUserId.isNullOrBlank()) {
            _updateStatusMessage.value = "Estás en la última versión (v${BuildConfig.VERSION_NAME}). Conecta Google para comprobar actualizaciones en la nube."
            _toastMessage.tryEmit("Estás en la última versión (v${BuildConfig.VERSION_NAME})")
            return
        }
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            try {
                repository.fetchLatestRelease()
                    .onSuccess { remote ->
                        if (remote != null && remote.versionCode > BuildConfig.VERSION_CODE) {
                            _manualReleaseCheck.value = remote
                            _updateStatusMessage.value = "Disponible v${remote.versionName}: ${remote.notes.ifBlank { "Mejoras y novedades." }}"
                            _toastMessage.tryEmit("¡Actualización v${remote.versionName} disponible!")
                        } else {
                            _updateStatusMessage.value = "Estás en la última versión (v${BuildConfig.VERSION_NAME})."
                            _toastMessage.tryEmit("Estás en la última versión")
                        }
                    }
                    .onFailure {
                        _updateStatusMessage.value = "No se pudo consultar ahora. Estás en v${BuildConfig.VERSION_NAME}."
                        _toastMessage.tryEmit("Sin respuesta del servidor de actualizaciones")
                    }
            } finally {
                _isCheckingUpdates.value = false
            }
        }
    }

    fun syncEarnedBadges(unlockedBadgeKeys: Set<String>) {
        val cleanUnlocked = unlockedBadgeKeys.filter { it in VexBadge.publicKeys }
        if (repository == null || cloudUserId.isNullOrBlank()) {
            _localProfile.update { current ->
                current?.copy(badges = (current.badges + cleanUnlocked).distinct().take(10))
            }
            return
        }
        val currentBadges = currentProfileOrNull()?.badges.orEmpty()
        val merged = (currentBadges + cleanUnlocked).distinct().take(10)
        viewModelScope.launch {
            repository.syncEarnedBadges(merged)
        }
    }

    fun currentProfileOrNull(): UserProfile? {
        val cloud = (cloudProfileState.value as? UiState.Success)?.data
        return cloud ?: _localProfile.value
    }

    fun effectiveUserId(): String = cloudUserId ?: _localProfile.value?.userId ?: "guest"

    fun toggleLike(appId: String) {
        _likedAppIds.update { set ->
            if (appId in set) set - appId else set + appId
        }
    }

    fun simulateCommunityActivity() {
        val posts = OfficialCatalog.simulatedPosts
        val comments = OfficialCatalog.simulatedComments
        if (simPostIndex < posts.size) {
            val nextApp = posts[simPostIndex]
            simPostIndex++
            _localCommunityApps.update { list -> listOf(nextApp) + list.filterNot { it.id == nextApp.id } }
            _toastMessage.tryEmit("Nuevo lanzamiento: ${nextApp.title} por ${nextApp.authorName}")
        } else if (comments.isNotEmpty()) {
            val (appId, author, text) = comments[simCommentIndex % comments.size]
            simCommentIndex++
            val review = AppReview(
                id = "sim_${System.currentTimeMillis()}",
                appId = appId,
                authorId = "official_sim_$simCommentIndex",
                authorName = author,
                authorBadges = listOf(VexBadge.VERIFICADO.key, VexBadge.BETA_TESTER.key),
                rating = 5L,
                comment = text,
            )
            _officialReviews.update { current ->
                current + (appId to (listOf(review) + current[appId].orEmpty()))
            }
            _toastMessage.tryEmit("$author comentó en la comunidad")
        }
    }

    fun startInstall(app: VexApp) {
        if (_installProgress.value.containsKey(app.id)) return
        viewModelScope.launch {
            try {
                val steps = 22
                for (i in 1..steps) {
                    _installProgress.update { it + (app.id to (i.toFloat() / steps.toFloat())) }
                    delay(50L)
                }
                if (repository != null && !cloudUserId.isNullOrBlank()) {
                    repository.recordInstall(app)
                        .onSuccess {
                            _toastMessage.tryEmit("${app.title} v${app.version} lista para instalar")
                        }
                        .onFailure {
                            _toastMessage.tryEmit("No se pudo registrar: ${it.localizedMessage ?: "error"}")
                        }
                } else {
                    val install = UserInstall(
                        id = app.id,
                        userId = effectiveUserId(),
                        appId = app.id,
                        appTitle = app.title,
                        version = app.version,
                    )
                    _localInstalls.update { list -> listOf(install) + list.filterNot { it.appId == app.id } }
                    _toastMessage.tryEmit("${app.title} v${app.version} lista para instalar")
                }
            } finally {
                delay(240L)
                _installProgress.update { it - app.id }
            }
        }
    }

    fun generateAiDescription(
        title: String,
        version: String,
        category: String,
        onPartial: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        if (_isGeneratingAi.value) return
        viewModelScope.launch {
            _isGeneratingAi.value = true
            try {
                VexAiService.generateApkDescriptionStream(
                    title = title,
                    version = version,
                    category = category,
                    onPartial = onPartial,
                ).onSuccess {
                    _toastMessage.tryEmit("Descripción generada con IA")
                }.onFailure { err ->
                    val msg = err.localizedMessage ?: "No se pudo generar con IA."
                    onError(msg)
                    _toastMessage.tryEmit(msg)
                }
            } finally {
                _isGeneratingAi.value = false
            }
        }
    }

    fun saveProfile(
        displayName: String,
        bio: String,
        photoBase64: String?,
        badges: List<String>,
        allowedUnlockedKeys: Set<String>,
        tiktokUrl: String? = null,
        youtubeUrl: String? = null,
        onSuccess: () -> Unit = {},
    ) {
        if (_isSavingProfile.value) return
        val allowedPublic = allowedUnlockedKeys.filter { it in VexBadge.publicKeys }.toSet()
        if (repository == null || cloudUserId.isNullOrBlank()) {
            val current = _localProfile.value ?: return
            _localProfile.value = current.copy(
                displayName = displayName.trim().take(50),
                bio = bio.trim().take(240),
                photoBase64 = if (!photoBase64.isNullOrBlank()) photoBase64 else current.photoBase64,
                badges = badges.filter { it in allowedPublic }.distinct().take(7),
                tiktokUrl = tiktokUrl?.trim()?.take(240) ?: current.tiktokUrl,
                youtubeUrl = youtubeUrl?.trim()?.take(240) ?: current.youtubeUrl,
            )
            _toastMessage.tryEmit("Perfil local actualizado")
            onSuccess()
            return
        }

        val isFounder = repository.isCurrentUserFounderAdmin()
        val existingProtected = currentProfileOrNull()?.badges.orEmpty().filter { it in VexBadge.founderProtectedKeys }
        val safeBadges = buildList {
            if (isFounder && VexBadge.FOUNDER_CEO.key in badges) add(VexBadge.FOUNDER_CEO.key)
            addAll(existingProtected.filter { it != VexBadge.FOUNDER_CEO.key })
            addAll(badges.filter { it in allowedPublic })
        }.distinct().take(10)

        viewModelScope.launch {
            _isSavingProfile.value = true
            try {
                repository.updateProfile(
                    displayName = displayName,
                    bio = bio,
                    photoBase64 = photoBase64,
                    badges = safeBadges,
                    tiktokUrl = tiktokUrl,
                    youtubeUrl = youtubeUrl,
                )
                    .onSuccess {
                        _toastMessage.tryEmit("Perfil actualizado correctamente")
                        onSuccess()
                    }
                    .onFailure {
                        _toastMessage.tryEmit(it.localizedMessage ?: "Error al guardar el perfil")
                    }
            } finally {
                _isSavingProfile.value = false
            }
        }
    }

    fun publishApp(
        title: String,
        version: String,
        category: String,
        description: String,
        apkUrl: String,
        apkFileName: String,
        apkSizeLabel: String,
        iconBase64: String?,
        bannerBase64: String? = null,
        screenshotsBase64: List<String>,
        presetBannerKey: String,
        onPublished: () -> Unit,
    ) {
        if (_isPublishing.value) return
        val profile = currentProfileOrNull() ?: return

        if (repository == null || cloudUserId.isNullOrBlank()) {
            val localApp = VexApp(
                id = "local_${System.currentTimeMillis()}",
                authorId = profile.userId,
                authorName = profile.displayName,
                authorPhotoBase64 = profile.photoBase64,
                authorBadges = profile.badges,
                title = title.trim().take(60),
                version = version.trim().ifBlank { "1.0.0" }.take(24),
                category = category,
                description = description.trim().take(1200),
                apkUrl = apkUrl.trim(),
                apkFileName = apkFileName,
                apkSizeLabel = apkSizeLabel,
                iconBase64 = iconBase64.orEmpty(),
                bannerBase64 = bannerBase64.orEmpty(),
                screenshotsBase64 = screenshotsBase64.take(3),
                presetBannerKey = presetBannerKey,
                downloadCount = 1L,
                ratingAvg = 5.0,
                reviewCount = 0L,
                featured = true,
                status = "active",
            )
            _localCommunityApps.update { listOf(localApp) + it }
            _localProfile.update { it?.copy(publishedCount = it.publishedCount + 1) }
            _toastMessage.tryEmit("APK publicado en tu feed local")
            onPublished()
            return
        }

        viewModelScope.launch {
            _isPublishing.value = true
            try {
                repository.publishApp(
                    profile = profile,
                    title = title,
                    version = version,
                    category = category,
                    description = description,
                    apkUrl = apkUrl,
                    apkFileName = apkFileName,
                    apkSizeLabel = apkSizeLabel,
                    iconBase64 = iconBase64,
                    bannerBase64 = bannerBase64,
                    screenshotsBase64 = screenshotsBase64,
                    presetBannerKey = presetBannerKey,
                ).onSuccess {
                    _toastMessage.tryEmit("APK publicado en VexLink")
                    onPublished()
                }.onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo publicar el APK")
                }
            } finally {
                _isPublishing.value = false
            }
        }
    }

    fun deleteApp(appId: String) {
        if (appId.startsWith("local_") || repository == null || cloudUserId.isNullOrBlank()) {
            _localCommunityApps.update { list -> list.filterNot { it.id == appId } }
            if (_selectedApp.value?.id == appId) _selectedApp.value = null
            _toastMessage.tryEmit("Publicación eliminada")
            return
        }
        viewModelScope.launch {
            repository.deleteApp(appId)
                .onSuccess {
                    if (_selectedApp.value?.id == appId) _selectedApp.value = null
                    _toastMessage.tryEmit("Publicación eliminada")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo eliminar")
                }
        }
    }

    fun submitReview(app: VexApp, rating: Int, comment: String, onDone: () -> Unit) {
        val cleanComment = comment.trim()
        if (cleanComment.isEmpty()) {
            _toastMessage.tryEmit("Escribe un comentario para enviar tu reseña")
            return
        }
        val profile = currentProfileOrNull() ?: return
        if (app.official || app.id.startsWith("local_") || repository == null || cloudUserId.isNullOrBlank()) {
            val newReview = AppReview(
                id = "local_rev_${System.currentTimeMillis()}",
                appId = app.id,
                authorId = profile.userId,
                authorName = profile.displayName.ifBlank { "Creador VexLink" },
                authorPhotoBase64 = profile.photoBase64,
                authorBadges = profile.badges,
                rating = rating.coerceIn(1, 5).toLong(),
                comment = cleanComment,
            )
            _officialReviews.update { current ->
                current + (app.id to (listOf(newReview) + current[app.id].orEmpty()))
            }
            _toastMessage.tryEmit("Reseña agregada a ${app.title}")
            onDone()
            return
        }

        viewModelScope.launch {
            repository.addReview(app, profile, rating, cleanComment)
                .onSuccess {
                    _toastMessage.tryEmit("Reseña publicada")
                    onDone()
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo enviar la reseña")
                }
        }
    }

    fun setInitialLocalPosts(posts: List<CreatorPost>) {
        _localPosts.value = posts
    }

    fun publishCreatorPost(
        tag: String,
        text: String,
        imageBase64: String?,
        onLocalPostsChanged: (List<CreatorPost>) -> Unit,
        onSaved: () -> Unit,
    ) {
        if (_isPublishingPost.value) return
        val cleanText = text.trim().take(500)
        if (cleanText.isEmpty()) {
            _toastMessage.tryEmit("Escribe un mensaje antes de publicar")
            return
        }
        val profile = currentProfileOrNull() ?: return
        val cleanTag = tag.trim().ifBlank { "Update" }.take(24)

        if (repository == null || cloudUserId.isNullOrBlank()) {
            val newPost = CreatorPost(
                id = "lpost_${System.currentTimeMillis()}",
                authorId = profile.userId,
                authorName = profile.displayName.ifBlank { "Creador VexLink" },
                authorPhotoBase64 = profile.photoBase64,
                authorBadges = profile.badges,
                tag = cleanTag,
                text = cleanText,
                imageBase64 = imageBase64.orEmpty(),
                likesCount = 0L,
                createdAtMillis = System.currentTimeMillis(),
            )
            val updated = listOf(newPost) + _localPosts.value
            _localPosts.value = updated
            onLocalPostsChanged(updated)
            _toastMessage.tryEmit("Post publicado en tu perfil")
            onSaved()
            return
        }

        viewModelScope.launch {
            _isPublishingPost.value = true
            try {
                repository.createPost(profile, cleanTag, cleanText, imageBase64)
                    .onSuccess {
                        _toastMessage.tryEmit("Post publicado en tu perfil")
                        onSaved()
                    }
                    .onFailure {
                        _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo publicar el post")
                    }
            } finally {
                _isPublishingPost.value = false
            }
        }
    }

    fun deleteCreatorPost(
        post: CreatorPost,
        onLocalPostsChanged: (List<CreatorPost>) -> Unit,
    ) {
        if (post.id.startsWith("lpost_") || repository == null || cloudUserId.isNullOrBlank()) {
            val updated = _localPosts.value.filterNot { it.id == post.id }
            _localPosts.value = updated
            onLocalPostsChanged(updated)
            _toastMessage.tryEmit("Post eliminado")
            return
        }
        viewModelScope.launch {
            repository.deletePost(post.id)
                .onSuccess { _toastMessage.tryEmit("Post eliminado") }
                .onFailure { _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo eliminar") }
        }
    }

    fun adminToggleUserBadge(target: UserProfile, badge: VexBadge) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        val next = if (badge.key in target.badges) {
            target.badges - badge.key
        } else {
            (target.badges + badge.key).distinct().take(10)
        }
        viewModelScope.launch {
            repo.adminUpdateUserBadges(target.userId, next)
                .onSuccess {
                    val verb = if (badge.key in next) "otorgado" else "retirado"
                    _toastMessage.tryEmit("${badge.label} $verb a ${target.displayName}")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo actualizar insignia")
                }
        }
    }

    fun adminSetUserSuspended(target: UserProfile, suspend: Boolean) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        viewModelScope.launch {
            repo.adminSetUserSuspended(target.userId, suspend)
                .onSuccess {
                    val msg = if (suspend) "${target.displayName} ha sido suspendido" else "${target.displayName} fue reactivado"
                    _toastMessage.tryEmit(msg)
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo cambiar el estado")
                }
        }
    }

    fun adminToggleOwnFounderBadge(enable: Boolean) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        val profile = currentProfileOrNull() ?: return
        val next = if (enable) {
            (listOf(VexBadge.FOUNDER_CEO.key) + profile.badges).distinct().take(10)
        } else {
            profile.badges - VexBadge.FOUNDER_CEO.key
        }
        viewModelScope.launch {
            repo.adminUpdateUserBadges(profile.userId, next)
                .onSuccess {
                    _toastMessage.tryEmit(if (enable) "Badge FOUNDER / CEO activado en tu perfil" else "Badge FOUNDER / CEO ocultado")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo actualizar tu badge")
                }
        }
    }

    fun adminActivateFounderShowcase(onLocalApplied: () -> Unit) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        val currentBadges = currentProfileOrNull()?.badges.orEmpty()
        viewModelScope.launch {
            repo.adminApplyFounderShowcase(currentBadges)
                .onSuccess {
                    onLocalApplied()
                    _toastMessage.tryEmit("¡Aura Cósmica Extrema + Trono Prismático activados!")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo activar el efecto")
                }
        }
    }

    fun adminSetOwnXpAndCoins(
        newXp: Int,
        newCoins: Int,
        message: String,
        onLocalApplied: () -> Unit,
    ) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        val safeXp = newXp.coerceIn(0, 999_999_999)
        val safeCoins = newCoins.coerceIn(0, 999_999_999)
        viewModelScope.launch {
            repo.adminSetOwnXpAndCoins(safeXp, safeCoins)
                .onSuccess {
                    onLocalApplied()
                    _toastMessage.tryEmit(message)
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo actualizar el XP")
                }
        }
    }

    fun adminSetOwnStreak(streakDays: Int, onLocalApplied: () -> Unit) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        val safeDays = streakDays.coerceIn(0, 10_000)
        viewModelScope.launch {
            repo.adminSetOwnStreak(safeDays)
                .onSuccess {
                    onLocalApplied()
                    _toastMessage.tryEmit("Racha establecida en $safeDays días")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo actualizar la racha")
                }
        }
    }

    fun adminUnlockAllOwnCosmetics(onLocalApplied: () -> Unit) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        viewModelScope.launch {
            repo.adminUnlockAllOwnCosmetics()
                .onSuccess {
                    onLocalApplied()
                    _toastMessage.tryEmit("¡Todos tus marcos, banners, efectos y placas desbloqueados!")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudieron desbloquear cosméticos")
                }
        }
    }

    fun adminGrantUserBoost(
        target: UserProfile,
        addXp: Long = 0L,
        addCoins: Long = 0L,
        setStreak: Long? = null,
        label: String,
    ) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        val nextXp = if (addXp != 0L) (target.totalXp + addXp).coerceIn(0L, 999_999_999L) else null
        val nextCoins = if (addCoins != 0L) (target.vexCoins + addCoins).coerceIn(0L, 999_999_999L) else null
        viewModelScope.launch {
            repo.adminGrantUserBoost(target.userId, nextXp, nextCoins, setStreak)
                .onSuccess {
                    _toastMessage.tryEmit("$label aplicado a ${target.displayName}")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo aplicar mejora")
                }
        }
    }

    fun adminSaveAnnouncement(title: String, message: String, active: Boolean) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        viewModelScope.launch {
            repo.adminSaveAnnouncement(title, message, active)
                .onSuccess {
                    _toastMessage.tryEmit(if (active) "Anuncio publicado en Inicio" else "Anuncio desactivado")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo guardar el anuncio")
                }
        }
    }

    fun adminPublishReleaseUpdate(
        versionCode: Int,
        versionName: String,
        notes: String,
        downloadUrl: String,
    ) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        viewModelScope.launch {
            repo.adminPublishReleaseUpdate(versionCode, versionName, notes, downloadUrl)
                .onSuccess {
                    _toastMessage.tryEmit("¡Actualización v$versionName (build $versionCode) enviada a todos!")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo lanzar la actualización")
                }
        }
    }

    fun adminToggleAppFeatured(app: VexApp) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        val next = !app.featured
        viewModelScope.launch {
            repo.adminToggleAppFeatured(app.id, next)
                .onSuccess {
                    _toastMessage.tryEmit(if (next) "${app.title} ahora está destacada" else "${app.title} ya no está destacada")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo actualizar la app")
                }
        }
    }

    fun adminDeleteAnyApp(app: VexApp) {
        val repo = repository ?: return
        if (!repo.isCurrentUserFounderAdmin()) return
        viewModelScope.launch {
            repo.adminDeleteAnyApp(app.id)
                .onSuccess {
                    if (_selectedApp.value?.id == app.id) _selectedApp.value = null
                    _toastMessage.tryEmit("${app.title} eliminada por moderación")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.localizedMessage ?: "No se pudo eliminar la app")
                }
        }
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<UiState<T>>.emitUnwrappedError(
        stream: String,
        error: Throwable,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $stream", rootError)
        emit(UiState.Error(rootError.localizedMessage ?: "Error cargando $stream"))
    }

    private companion object {
        const val TAG = "VexViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
