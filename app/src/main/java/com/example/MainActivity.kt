package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import com.example.data.ApkDownloadHelper
import com.example.data.ApkDownloadOutcome
import com.example.data.FOUNDER_ADMIN_EMAIL
import com.example.data.MissionUnlockResult
import com.example.data.OfficialCatalog
import com.example.data.UiState
import com.example.data.VexAvatarFrame
import com.example.data.VexBadge
import com.example.data.VexNameplate
import com.example.data.VexPreferences
import com.example.data.VexRepository
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.VexSurface
import com.example.ui.theme.VexTextSecondary
import com.example.ui.VexViewModel
import com.example.ui.auth.signOutFromVexLink
import com.example.data.VexApp
import com.example.ui.components.ApkDirectInstallOverlay
import com.example.ui.components.CreatePostSheet
import com.example.ui.components.GuestSignInModal
import com.example.ui.components.HolidayEdgeLightsBorderOverlay
import com.example.ui.components.NewYearFarewellFullScreenOverlay
import com.example.ui.components.shareVexLinkInvite
import com.example.ui.components.PublishChoiceSheet
import com.example.ui.components.StreakProgressModal
import com.example.ui.components.VexBottomNavBar
import com.example.ui.components.VexTab
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.ApkStudioScreen
import com.example.ui.screens.AppDetailSheet
import com.example.ui.screens.CosmeticsShopSheet
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FounderAdminScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PublicProfileScreen
import com.example.ui.screens.PublishScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.VexLinkTheme
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexSurfaceHigh
import com.example.ui.theme.VexTextPrimary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check before any UI/ViewModel/AI Logic calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            VexLinkTheme {
                VexLinkAppRoot()
            }
        }
    }
}

@Composable
private fun VexLinkAppRoot() {
    val context = LocalContext.current
    val firebaseAuth = remember(context) { getFirebaseAuthOrNull(context) }
    var currentUser by remember(firebaseAuth) { mutableStateOf(firebaseAuth?.currentUser) }

    DisposableEffect(firebaseAuth) {
        if (firebaseAuth == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            firebaseAuth.addAuthStateListener(listener)
            onDispose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    // Enter directly in Guest Mode when signed out; scope ViewModel cleanly per auth session
    key(currentUser?.uid ?: "guest") {
        VexLinkMainShell(cloudUser = currentUser)
    }
}

@Composable
private fun VexLinkMainShell(cloudUser: FirebaseUser?) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val cloudUid = cloudUser?.uid
    val sessionKey = cloudUid ?: "guest"
    val vexPreferences = remember(context, sessionKey) {
        VexPreferences(context.applicationContext, initialAccountKey = sessionKey)
    }

    val viewModel: VexViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = if (!cloudUid.isNullOrBlank()) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    VexRepository(FirebaseFirestore.getInstance(databaseId))
                } else {
                    null
                }
                VexViewModel(
                    repository = repo,
                    cloudUserId = cloudUid,
                    initialDisplayName = cloudUser?.displayName ?: "Creador VexLink",
                    initialPhotoUrl = cloudUser?.photoUrl?.toString().orEmpty(),
                )
            }
        }
    )

    val settings by vexPreferences.state.collectAsStateWithLifecycle()
    val cloudProfileState by viewModel.cloudProfileState.collectAsStateWithLifecycle()
    val localProfile by viewModel.localProfile.collectAsStateWithLifecycle()
    val creatorsState by viewModel.creatorsState.collectAsStateWithLifecycle()
    val communityAppsState by viewModel.communityAppsState.collectAsStateWithLifecycle()
    val localCommunityApps by viewModel.localCommunityApps.collectAsStateWithLifecycle()
    val cloudInstallsState by viewModel.cloudInstallsState.collectAsStateWithLifecycle()
    val localInstalls by viewModel.localInstalls.collectAsStateWithLifecycle()
    val localPosts by viewModel.localPosts.collectAsStateWithLifecycle()
    val myCloudPosts by viewModel.myCloudPostsState.collectAsStateWithLifecycle()
    val selectedCreatorPosts by viewModel.selectedCreatorPostsState.collectAsStateWithLifecycle()
    val isPublishingPost by viewModel.isPublishingPost.collectAsStateWithLifecycle()
    val likedAppIds = settings.likedAppIds
    val likedPostIds = settings.likedPostIds
    val followingUserIds = settings.followingUserIds
    val installProgress by viewModel.installProgress.collectAsStateWithLifecycle()
    val officialReviews by viewModel.officialReviews.collectAsStateWithLifecycle()
    val selectedApp by viewModel.selectedApp.collectAsStateWithLifecycle()
    val selectedCreator by viewModel.selectedCreator.collectAsStateWithLifecycle()
    val activeReviewsState by viewModel.activeReviewsState.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val isPublishing by viewModel.isPublishing.collectAsStateWithLifecycle()
    val isSavingProfile by viewModel.isSavingProfile.collectAsStateWithLifecycle()
    val isGeneratingAi by viewModel.isGeneratingAi.collectAsStateWithLifecycle()
    val latestRelease by viewModel.releaseInfoState.collectAsStateWithLifecycle()
    val announcement by viewModel.announcementState.collectAsStateWithLifecycle()
    val isCheckingUpdates by viewModel.isCheckingUpdates.collectAsStateWithLifecycle()
    val updateStatusMessage by viewModel.updateStatusMessage.collectAsStateWithLifecycle()
    val lastLiveSyncMillis by viewModel.lastLiveSyncMillis.collectAsStateWithLifecycle()
    var showFarewellPreview by remember { mutableStateOf(false) }
    var activeInstallApp by remember { mutableStateOf<VexApp?>(null) }

    LaunchedEffect(vexPreferences) {
        viewModel.setInitialLocalPosts(vexPreferences.loadLocalPosts())
    }

    var selectedTab by remember { mutableStateOf(VexTab.HOME) }
    var showPublishChoice by remember { mutableStateOf(false) }
    var showPublisher by remember { mutableStateOf(false) }
    var showApkStudio by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showFounderPanel by remember { mutableStateOf(false) }
    var showLeaderboard by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showCreatePost by remember { mutableStateOf(false) }
    var showCosmeticsShop by remember { mutableStateOf(false) }
    var showStreakModal by remember { mutableStateOf(false) }
    var guestModalReason by remember { mutableStateOf<String?>(null) }
    var dismissedUpdateVersion by remember { mutableStateOf<Int?>(null) }

    val creatorNameplates = remember(creatorsState) {
        (creatorsState as? UiState.Success)?.data
            ?.associate { it.userId to it.nameplateKey }
            .orEmpty()
    }
    val creatorAvatarFrames = remember(creatorsState) {
        (creatorsState as? UiState.Success)?.data
            ?.associate { it.userId to it.avatarFrameKey }
            .orEmpty()
    }
    val myNameplate = VexNameplate.fromKey(settings.equippedNameplateKey)
    val myAvatarFrame = VexAvatarFrame.fromKey(settings.equippedAvatarFrameKey)
    val effectiveAnimations = settings.effectiveAnimations

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun handleSelectNameplate(plate: VexNameplate) {
        val founderCheck = cloudUser != null &&
            cloudUser.isEmailVerified &&
            cloudUser.email.equals(FOUNDER_ADMIN_EMAIL, ignoreCase = true)
        if (!vexPreferences.state.value.isNameplateUnlocked(plate, founderCheck)) {
            scope.launch {
                snackbarHostState.showSnackbar("Misión pendiente: ${plate.requirementText}")
            }
            return
        }
        vexPreferences.equipNameplate(plate)
        val snap = vexPreferences.state.value
        viewModel.syncCosmetics(
            bannerKey = snap.equippedBannerKey,
            avatarEffectKey = snap.equippedEffectKey,
            nameplateKey = plate.key,
            avatarFrameKey = snap.equippedAvatarFrameKey,
            ownedBannerKeys = snap.ownedBannerKeys,
            ownedEffectKeys = snap.ownedEffectKeys,
            unlockedFrameKeys = snap.unlockedAvatarFrameKeys,
            unlockedNameplateKeys = snap.unlockedNameplateKeys,
        )
        scope.launch {
            snackbarHostState.showSnackbar("Placa equipada: ${plate.label}")
        }
    }

    fun handleSelectAvatarFrame(frame: VexAvatarFrame) {
        val ok = vexPreferences.equipAvatarFrame(frame)
        if (!ok) {
            scope.launch {
                snackbarHostState.showSnackbar("Te falta: ${frame.requirementText}")
            }
            return
        }
        val snap = vexPreferences.state.value
        viewModel.syncCosmetics(
            bannerKey = snap.equippedBannerKey,
            avatarEffectKey = snap.equippedEffectKey,
            nameplateKey = snap.equippedNameplateKey,
            avatarFrameKey = frame.key,
            ownedBannerKeys = snap.ownedBannerKeys,
            ownedEffectKeys = snap.ownedEffectKeys,
            unlockedFrameKeys = snap.unlockedAvatarFrameKeys,
            unlockedNameplateKeys = snap.unlockedNameplateKeys,
        )
        scope.launch {
            val msg = if (frame == VexAvatarFrame.NONE) "Marco quitado" else "Marco equipado: ${frame.label}"
            snackbarHostState.showSnackbar(msg)
        }
    }

    val cloudProfile = (cloudProfileState as? UiState.Success)?.data
    val profile = cloudProfile ?: localProfile
    val isGuest = cloudUid == null && localProfile == null
    val isLocalAccount = cloudUid == null && localProfile != null
    val isCloudFounderAdmin = cloudUser != null &&
        cloudUser.isEmailVerified &&
        cloudUser.email.equals(FOUNDER_ADMIN_EMAIL, ignoreCase = true)
    // FOUNDER / CEO is strictly automatic for the verified admin email — no secret keys!
    val isFounderVerified = isCloudFounderAdmin
    val effectiveUserId = cloudUid ?: localProfile?.userId ?: "guest"

    // Restore saved styles, banners, effects, frames, nameplates, XP & coins from Firestore on sign-in
    LaunchedEffect(cloudUid, cloudProfile?.updatedAt, isFounderVerified) {
        if (cloudUid != null && cloudProfile != null) {
            vexPreferences.hydrateFromCloudProfile(cloudProfile, isFounderVerified)
        }
    }

    // Sync any newly earned local mission badges + exclusive FOUNDER / CEO when verified admin signs in
    LaunchedEffect(cloudUid, cloudProfile?.badges, settings.unlockedBadgeKeys, isFounderVerified) {
        if (cloudUid != null && cloudProfile != null) {
            val missingPublic = settings.unlockedBadgeKeys.any {
                it in VexBadge.publicKeys && it !in cloudProfile.badges
            }
            val missingFounder = isFounderVerified && VexBadge.FOUNDER_CEO.key !in cloudProfile.badges
            if (missingPublic || missingFounder) {
                viewModel.syncEarnedBadges(settings.unlockedBadgeKeys)
            }
        }
    }

    // Auto-unlock Marco 4 (Muñeco de Nieve) as a welcome gift on first Google Sign-In
    LaunchedEffect(cloudUid) {
        if (cloudUid != null) {
            val gifted = vexPreferences.unlockWelcomeGiftIfNeeded()
            if (gifted) {
                snackbarHostState.showSnackbar("¡Regalo de bienvenida desbloqueado! Marco Muñeco de Nieve")
            }
        }
    }

    // Evaluate VERIFICADO mission automatically once Google is connected with a complete bio
    LaunchedEffect(cloudUid, cloudProfile?.bio) {
        if (cloudUid != null && cloudProfile != null && cloudProfile.bio.isNotBlank()) {
            val unlocked = vexPreferences.evaluateVerifiedUnlock(true, cloudProfile.bio)
            if (unlocked != null) {
                viewModel.syncEarnedBadges(vexPreferences.state.value.unlockedBadgeKeys)
                snackbarHostState.showSnackbar(
                    "¡Insignia desbloqueada! ${unlocked.badge.label} (+${unlocked.xpGained} XP · +${unlocked.coinsGained} VX)"
                )
            }
        }
    }

    fun checkFrameUnlocks() {
        val p = profile
        val hasPhoto = !p?.photoBase64.isNullOrBlank() || !p?.photoUrl.isNullOrBlank() || vexPreferences.state.value.hasUploadedAvatarPhoto
        val hasBio = (p?.bio?.trim()?.length ?: 0) >= 6
        val badgeCount = buildSet {
            addAll(vexPreferences.state.value.unlockedBadgeKeys)
            p?.badges?.filter { it != VexBadge.FOUNDER_CEO.key }?.let(::addAll)
            if (isFounderVerified) add(VexBadge.FOUNDER_CEO.key)
        }.size
        val unlockedFrames = vexPreferences.evaluateAvatarFrameUnlocks(
            hasPhoto = hasPhoto,
            hasBio = hasBio,
            earnedBadgeCount = badgeCount,
        )
        if (unlockedFrames.isNotEmpty()) {
            scope.launch {
                val names = unlockedFrames.joinToString { it.label }
                snackbarHostState.showSnackbar("¡Marco desbloqueado! $names")
            }
        }
    }

    // Automatically check frame unlocks whenever key progression metrics change
    LaunchedEffect(
        profile?.photoBase64,
        profile?.photoUrl,
        profile?.bio,
        settings.hasUploadedAvatarPhoto,
        settings.reviewsCompletedCount,
        settings.streakDays,
        settings.publishedCompletedCount,
        settings.studioBuildsCount,
        settings.unlockedBadgeKeys,
        settings.totalXp,
        isFounderVerified,
    ) {
        if (!isGuest) {
            checkFrameUnlocks()
            val hasLinks = !profile?.tiktokUrl.isNullOrBlank() ||
                !profile?.youtubeUrl.isNullOrBlank() ||
                settings.tiktokUrl.isNotBlank() ||
                settings.youtubeUrl.isNotBlank()
            val newPlates = vexPreferences.evaluateNameplateUnlocks(
                hasSocialLinks = hasLinks,
                isFounderVerified = isFounderVerified,
            )
            if (newPlates.isNotEmpty()) {
                val names = newPlates.joinToString { it.label }
                snackbarHostState.showSnackbar("¡Estilo de nombre desbloqueado! $names")
            }
        }
    }

    // Keep cloud progression (XP, VexCoins, streak, unlocked sets) in sync for signed-in Google accounts
    LaunchedEffect(
        cloudUid,
        settings.totalXp,
        settings.vexCoins,
        settings.streakDays,
        settings.unlockedBadgeKeys,
        settings.unlockedAvatarFrameKeys,
        settings.unlockedNameplateKeys,
    ) {
        if (cloudUid != null && cloudProfile != null) {
            viewModel.syncProgression(
                totalXp = settings.totalXp,
                vexCoins = settings.vexCoins,
                streakDays = settings.streakDays,
                unlockedBadgeKeys = settings.unlockedBadgeKeys,
                unlockedFrameKeys = settings.unlockedAvatarFrameKeys,
                unlockedNameplateKeys = settings.unlockedNameplateKeys,
            )
        }
    }

    val installs = if (cloudUid != null) {
        (cloudInstallsState as? UiState.Success)?.data.orEmpty()
    } else {
        localInstalls
    }
    val installedIds = remember(installs) { installs.map { it.appId }.toSet() }
    val cloudApps = (communityAppsState as? UiState.Success)?.data.orEmpty()
    val allApps = remember(localCommunityApps, cloudApps) {
        (localCommunityApps + cloudApps + OfficialCatalog.featuredApps).distinctBy { it.id }
    }
    val myApps = remember(allApps, effectiveUserId) {
        allApps.filter { it.authorId == effectiveUserId }
    }
    val myPosts = remember(cloudUid, myCloudPosts, localPosts) {
        if (cloudUid != null) myCloudPosts else localPosts
    }

    fun requireAccount(reason: String, action: () -> Unit) {
        if (isGuest) guestModalReason = reason else action()
    }

    fun announceUnlocks(unlocked: List<MissionUnlockResult>) {
        if (unlocked.isEmpty()) return
        viewModel.syncEarnedBadges(vexPreferences.state.value.unlockedBadgeKeys)
        val first = unlocked.first()
        val label = if (unlocked.size == 1) {
            "¡Insignia desbloqueada! ${first.badge.label} (+${first.xpGained} XP · +${first.coinsGained} VX)"
        } else {
            "¡Desbloqueaste ${unlocked.size} insignias nuevas! (${unlocked.joinToString { it.badge.label }})"
        }
        scope.launch {
            snackbarHostState.showSnackbar(label)
        }
    }

    fun handleInstall(app: VexApp) {
        activeInstallApp = app
    }

    BackHandler(enabled = showLeaderboard || showFounderPanel || showCreatePost || showApkStudio || showPublisher || showSettings || showEditProfile || showPublishChoice || selectedCreator != null || selectedTab != VexTab.HOME) {
        when {
            showCreatePost -> showCreatePost = false
            showPublishChoice -> showPublishChoice = false
            showLeaderboard -> showLeaderboard = false
            showFounderPanel -> showFounderPanel = false
            showApkStudio -> showApkStudio = false
            showPublisher -> showPublisher = false
            showSettings -> showSettings = false
            showEditProfile -> showEditProfile = false
            selectedCreator != null -> viewModel.closeCreatorProfile()
            else -> selectedTab = VexTab.HOME
        }
    }

    if (showLeaderboard) {
        Box(modifier = Modifier.fillMaxSize()) {
            LeaderboardScreen(
                allApps = allApps,
                installs = installs,
                installProgress = installProgress,
                animateEffects = effectiveAnimations,
                onBack = { showLeaderboard = false },
                onOpenApp = viewModel::openAppDetail,
                onInstallApp = ::handleInstall,
                onPublishClick = {
                    showLeaderboard = false
                    requireAccount("Publicar o crear un APK") { showPublishChoice = true }
                },
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 16.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = VexSurfaceHigh,
                    contentColor = VexTextPrimary,
                    actionColor = NeonCyan,
                )
            }
        }
        return
    }

    if (showFounderPanel && isFounderVerified) {
        val cloudCreators = (creatorsState as? UiState.Success)?.data.orEmpty()
        Box(modifier = Modifier.fillMaxSize()) {
            FounderAdminScreen(
                myProfile = profile,
                currentXp = settings.totalXp,
                currentCoins = settings.vexCoins,
                currentStreak = settings.streakDays,
                cloudCreators = cloudCreators,
                communityApps = cloudApps,
                announcement = announcement,
                latestRelease = latestRelease,
                animateEffects = effectiveAnimations,
                onBack = { showFounderPanel = false },
                onToggleOwnFounderBadge = { enable ->
                    viewModel.adminToggleOwnFounderBadge(enable)
                },
                onActivateCosmicShowcase = {
                    viewModel.adminActivateFounderShowcase {
                        vexPreferences.unlockFounderShowcaseLocally()
                    }
                },
                onUnlockAllOwnCosmetics = {
                    viewModel.adminUnlockAllOwnCosmetics {
                        vexPreferences.founderUnlockAllCosmetics()
                    }
                },
                onSetOwnXpAndCoins = { newXp, newCoins, message ->
                    viewModel.adminSetOwnXpAndCoins(newXp, newCoins, message) {
                        vexPreferences.founderSetXpAndCoins(newXp, newCoins)
                    }
                },
                onSetOwnStreak = { streakDays ->
                    viewModel.adminSetOwnStreak(streakDays) {
                        vexPreferences.founderSetStreak(streakDays)
                    }
                },
                onToggleCreatorBadge = { user, badge ->
                    viewModel.adminToggleUserBadge(user, badge)
                },
                onGrantCreatorBoost = { user, addXp, addCoins, setStreak, label ->
                    viewModel.adminGrantUserBoost(user, addXp, addCoins, setStreak, label)
                },
                onSetCreatorSuspended = { user, suspend ->
                    viewModel.adminSetUserSuspended(user, suspend)
                },
                onOpenCreatorProfile = { user ->
                    showFounderPanel = false
                    viewModel.openCreatorProfile(user.userId, user.displayName, user.badges, user.photoBase64)
                },
                onSaveAnnouncement = { title, message, active ->
                    viewModel.adminSaveAnnouncement(title, message, active)
                },
                onPublishReleaseUpdate = { versionCode, versionName, notes, downloadUrl ->
                    viewModel.adminPublishReleaseUpdate(versionCode, versionName, notes, downloadUrl)
                },
                onToggleAppFeatured = { app ->
                    viewModel.adminToggleAppFeatured(app)
                },
                onDeleteAnyApp = { app ->
                    viewModel.adminDeleteAnyApp(app)
                },
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 16.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = VexSurfaceHigh,
                    contentColor = VexTextPrimary,
                    actionColor = NeonCyan,
                )
            }
        }
        return
    }

    if (showEditProfile) {
        val earnedKeys = buildSet {
            addAll(settings.unlockedBadgeKeys)
            profile?.badges?.filter { it != VexBadge.FOUNDER_CEO.key }?.let(::addAll)
            if (isFounderVerified) add(VexBadge.FOUNDER_CEO.key)
        }
        val initialDisplayed = buildList {
            val visible = profile?.badges?.filter { it in earnedKeys }.orEmpty()
            if (isFounderVerified && VexBadge.FOUNDER_CEO.key !in visible) add(VexBadge.FOUNDER_CEO.key)
            addAll(visible)
        }.distinct()
        Box(modifier = Modifier.fillMaxSize()) {
            EditProfileScreen(
                profile = profile,
                settings = settings,
                earnedBadgeKeys = earnedKeys,
                initialBadges = initialDisplayed,
                isGoogleConnected = !isLocalAccount,
                isFounderVerified = isFounderVerified,
                isSaving = isSavingProfile,
                onBack = { showEditProfile = false },
                onOpenCosmeticsShop = { showCosmeticsShop = true },
                onStreakClick = { showStreakModal = true },
                onPhotoUploaded = { vexPreferences.markAvatarPhotoUploaded() },
                onSelectAvatarFrame = ::handleSelectAvatarFrame,
                onSelectNameplate = ::handleSelectNameplate,
                onSave = { name, bio, photoBase64, badges, tiktokUrl, youtubeUrl, onSuccess ->
                    vexPreferences.setSocialLinks(tiktokUrl, youtubeUrl)
                    val allowedUnlocked = vexPreferences.state.value.unlockedBadgeKeys +
                        profile?.badges?.filter { it in VexBadge.publicKeys }.orEmpty()
                    viewModel.saveProfile(
                        displayName = name,
                        bio = bio,
                        photoBase64 = photoBase64,
                        badges = badges,
                        allowedUnlockedKeys = allowedUnlocked,
                        tiktokUrl = tiktokUrl,
                        youtubeUrl = youtubeUrl,
                        onSuccess = {
                            val unlocked = vexPreferences.evaluateVerifiedUnlock(cloudUid != null, bio)
                            if (unlocked != null) announceUnlocks(listOf(unlocked))
                            onSuccess()
                        },
                    )
                },
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 16.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = VexSurfaceHigh,
                    contentColor = VexTextPrimary,
                    actionColor = NeonCyan,
                )
            }
            if (showCosmeticsShop) {
                CosmeticsShopSheet(
                    profile = profile,
                    settings = settings,
                    isFounderVerified = isFounderVerified,
                    onDismiss = { showCosmeticsShop = false },
                    onSelectBanner = { banner ->
                        val ok = vexPreferences.purchaseOrEquipBanner(banner)
                        if (ok) {
                            val snap = vexPreferences.state.value
                            viewModel.syncCosmetics(
                                bannerKey = banner.key,
                                avatarEffectKey = snap.equippedEffectKey,
                                ownedBannerKeys = snap.ownedBannerKeys,
                                ownedEffectKeys = snap.ownedEffectKeys,
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar("Banner equipado: ${banner.label}")
                            }
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Necesitas ${banner.costVx} VX. ¡Reclama tu recompensa diaria!")
                            }
                        }
                    },
                    onSelectEffect = { effect ->
                        val ok = vexPreferences.purchaseOrEquipEffect(effect)
                        if (ok) {
                            val snap = vexPreferences.state.value
                            viewModel.syncCosmetics(
                                bannerKey = snap.equippedBannerKey,
                                avatarEffectKey = effect.key,
                                ownedBannerKeys = snap.ownedBannerKeys,
                                ownedEffectKeys = snap.ownedEffectKeys,
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar("Efecto equipado: ${effect.label}")
                            }
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Necesitas ${effect.costVx} VX. ¡Reclama tu recompensa diaria!")
                            }
                        }
                    },
                    onSelectNameplate = ::handleSelectNameplate,
                )
            }
            if (showStreakModal) {
                StreakProgressModal(
                    streakDays = settings.streakDays,
                    animate = effectiveAnimations,
                    onDismiss = { showStreakModal = false },
                )
            }
        }
        return
    }

    if (showSettings) {
        Box(modifier = Modifier.fillMaxSize()) {
            SettingsScreen(
                settings = settings,
                isFounderVerified = isFounderVerified,
                latestRelease = latestRelease,
                isCheckingUpdates = isCheckingUpdates,
                updateStatusMessage = updateStatusMessage,
                lastLiveSyncMillis = lastLiveSyncMillis,
                onBack = { showSettings = false },
                onOpenFounderPanel = {
                    if (isFounderVerified) {
                        showSettings = false
                        showFounderPanel = true
                    }
                },
                onToggleCompactFeed = vexPreferences::setCompactFeed,
                onToggleAutoOpenLinks = vexPreferences::setAutoOpenLinks,
                onToggleAnimations = vexPreferences::setEnableAnimations,
                onToggleEdgeLights = { enabled ->
                    vexPreferences.setEdgeLightsEnabled(enabled)
                    scope.launch {
                        val msg = if (enabled) "Luces LED RGB activadas en los bordes" else "Luces LED desactivadas"
                        snackbarHostState.showSnackbar(msg)
                    }
                },
                onToggleLowEndMode = { enabled ->
                    vexPreferences.setLowEndMode(enabled)
                    scope.launch {
                        val msg = if (enabled) {
                            "Modo bajos recursos activado · Ahorro de RAM y batería"
                        } else {
                            "Modo bajos recursos desactivado"
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                },
                onToggleNotifications = vexPreferences::setNotificationsEnabled,
                onCheckForUpdates = { viewModel.checkForUpdatesNow() },
                onResetPreferences = {
                    vexPreferences.resetLocalPreferences()
                    scope.launch {
                        snackbarHostState.showSnackbar("Ajustes y racha restablecidos")
                    }
                },
            )
            if (settings.edgeLightsEnabled) {
                HolidayEdgeLightsBorderOverlay(
                    animate = effectiveAnimations,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }
        }
        return
    }

    if (showApkStudio) {
        ApkStudioScreen(
            isPublishing = isPublishing,
            onBack = { showApkStudio = false },
            onBuildCompleted = {
                val unlocked = vexPreferences.recordStudioBuildReward()
                announceUnlocks(unlocked)
            },
            onPublishGeneratedApp = { title, version, category, description, apkUrl, apkFileName, apkSizeLabel, iconBase64 ->
                viewModel.publishApp(
                    title = title,
                    version = version,
                    category = category,
                    description = description,
                    apkUrl = apkUrl,
                    apkFileName = apkFileName,
                    apkSizeLabel = apkSizeLabel,
                    iconBase64 = iconBase64,
                    screenshotsBase64 = emptyList(),
                    presetBannerKey = "hyperlauncher",
                    onPublished = {
                        val unlocked = vexPreferences.recordPublishReward()
                        announceUnlocks(unlocked)
                        showApkStudio = false
                        selectedTab = VexTab.HOME
                    },
                )
            },
        )
        return
    }

    if (showPublisher) {
        PublishScreen(
            isPublishing = isPublishing,
            isGeneratingAi = isGeneratingAi,
            onGenerateAiDescription = viewModel::generateAiDescription,
            onClose = { showPublisher = false },
            onPublish = { title, version, category, description, apkUrl, apkFileName, apkSizeLabel, iconBase64, bannerBase64, screenshotsBase64, presetBannerKey ->
                viewModel.publishApp(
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
                    onPublished = {
                        val unlocked = vexPreferences.recordPublishReward()
                        announceUnlocks(unlocked)
                        showPublisher = false
                        selectedTab = VexTab.HOME
                    },
                )
            },
        )
        return
    }

    Scaffold(
        containerColor = VexObsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 86.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = VexSurfaceHigh,
                    contentColor = VexTextPrimary,
                    actionColor = NeonCyan,
                )
            }
        },
        bottomBar = {
            VexBottomNavBar(
                selectedTab = selectedTab,
                onSelectTab = { tab ->
                    if (tab == VexTab.PROFILE && isGuest) {
                        guestModalReason = "Acceder a tu perfil"
                    } else {
                        selectedTab = tab
                    }
                },
                onPublishClick = {
                    requireAccount("Publicar o crear un APK") { showPublishChoice = true }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VexObsidian)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            AnimatedContent(
                targetState = selectedTab,
                label = "vex_tab_transition",
            ) { tab ->
                when (tab) {
                    VexTab.HOME -> HomeScreen(
                        profile = profile,
                        isGuest = isGuest,
                        settings = settings,
                        communityAppsState = communityAppsState,
                        localCommunityApps = localCommunityApps,
                        installs = installs,
                        likedAppIds = likedAppIds,
                        installProgress = installProgress,
                        officialReviews = officialReviews,
                        selectedCategory = selectedCategory,
                        onSelectCategory = viewModel::selectCategory,
                        onOpenApp = viewModel::openAppDetail,
                        onInstallApp = ::handleInstall,
                        onLikeClick = { app ->
                            requireAccount("Dar like") { vexPreferences.toggleLikedAppId(app.id) }
                        },
                        onCreatorClick = viewModel::openCreatorProfile,
                        onClaimDailyReward = {
                            val reward = vexPreferences.claimDailyReward()
                            if (reward != null) {
                                val topUnlock = vexPreferences.evaluateTopCreatorUnlock()
                                if (topUnlock != null) {
                                    announceUnlocks(listOf(topUnlock))
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("¡Recompensa! +${reward.xpGained} XP · +${reward.coinsGained} VX")
                                    }
                                }
                            }
                        },
                        onSearchClick = { selectedTab = VexTab.EXPLORE },
                        onSettingsClick = { showSettings = true },
                        onSignInClick = { guestModalReason = "Iniciar sesión" },
                        onProfileClick = {
                            requireAccount("Ver tu perfil") { selectedTab = VexTab.PROFILE }
                        },
                        currentUserId = effectiveUserId,
                        creatorNameplates = creatorNameplates,
                        creatorAvatarFrames = creatorAvatarFrames,
                        onStreakClick = { showStreakModal = true },
                        onLeaderboardClick = { showLeaderboard = true },
                        onClaimNewYearBadge = {
                            requireAccount("Reclamar la etiqueta exclusiva Fin de Año 2026") {
                                val claimedNow = vexPreferences.claimNewYear2026Badge()
                                if (claimedNow) {
                                    viewModel.syncEarnedBadges(vexPreferences.state.value.unlockedBadgeKeys)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("¡Reclamaste Fin de Año 2026! +100 XP · +100 VX")
                                    }
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Ya tienes la etiqueta exclusiva Fin de Año 2026 en tu perfil")
                                    }
                                }
                            }
                        },
                        onInviteFriends = {
                            shareVexLinkInvite(context, profile?.resolvedPublicId.orEmpty())
                        },
                        onPreviewFarewell = {
                            showFarewellPreview = true
                        },
                        announcement = announcement,
                    )
                    VexTab.EXPLORE -> ExploreScreen(
                        creatorsState = creatorsState,
                        communityAppsState = communityAppsState,
                        localCommunityApps = localCommunityApps,
                        installs = installs,
                        installProgress = installProgress,
                        onOpenApp = viewModel::openAppDetail,
                        onInstallApp = ::handleInstall,
                        onCreatorClick = viewModel::openCreatorProfile,
                        onOpenApkStudio = {
                            requireAccount("Usar VexLink APK Studio IA") { showApkStudio = true }
                        },
                        currentUserId = effectiveUserId,
                        creatorNameplates = creatorNameplates,
                        creatorAvatarFrames = creatorAvatarFrames,
                        myNameplate = myNameplate,
                        myAvatarFrame = myAvatarFrame,
                        animateBadges = effectiveAnimations,
                    )
                    VexTab.SAVED -> ActivityScreen(
                        communityAppsState = communityAppsState,
                        localCommunityApps = localCommunityApps,
                        likedAppIds = likedAppIds,
                        installs = installs,
                        installProgress = installProgress,
                        onOpenApp = viewModel::openAppDetail,
                        onInstallApp = ::handleInstall,
                    )
                    VexTab.PROFILE -> ProfileScreen(
                        profile = profile,
                        myApps = myApps,
                        myPosts = myPosts,
                        likedPostIds = likedPostIds,
                        isLocalAccount = isLocalAccount,
                        isFounderVerified = isFounderVerified,
                        settings = settings,
                        onSettingsClick = { showSettings = true },
                        onEditProfileClick = { showEditProfile = true },
                        onConnectGoogleClick = { guestModalReason = "Conectar con Google" },
                        onCreatePostClick = { showCreatePost = true },
                        onToggleLikePost = { post ->
                            vexPreferences.toggleLikedPostId(post.id)
                        },
                        onDeletePost = { post ->
                            viewModel.deleteCreatorPost(post) { updated ->
                                vexPreferences.saveLocalPosts(updated)
                            }
                        },
                        onOpenApp = viewModel::openAppDetail,
                        onSignOut = {
                            if (cloudUid != null) {
                                signOutFromVexLink(credentialManager, scope)
                            } else {
                                viewModel.clearLocalProfile()
                                vexPreferences.switchAccount("guest")
                                selectedTab = VexTab.HOME
                            }
                        },
                        onSocialError = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        onCopyId = { id ->
                            scope.launch { snackbarHostState.showSnackbar("ID copiado: $id") }
                        },
                    )
                }
            }
            if (settings.edgeLightsEnabled) {
                HolidayEdgeLightsBorderOverlay(animate = effectiveAnimations)
            }
        }
    }

    val detailApp = selectedApp
    if (detailApp != null) {
        val currentReviews = if (detailApp.official || detailApp.id.startsWith("local_")) {
            officialReviews[detailApp.id].orEmpty()
        } else {
            (activeReviewsState as? UiState.Success)?.data.orEmpty()
        }
        val baseLikes = OfficialCatalog.showcaseMeta[detailApp.id]?.baseLikes ?: 0L
        val isLiked = detailApp.id in likedAppIds
        AppDetailSheet(
            app = detailApp,
            currentUserId = effectiveUserId,
            isGuest = isGuest,
            isInstalled = detailApp.id in installedIds,
            isLiked = isLiked,
            likeCount = baseLikes + (if (isLiked) 1L else 0L),
            installProgress = installProgress[detailApp.id],
            reviews = currentReviews,
            onDismiss = viewModel::closeAppDetail,
            onInstallClick = { handleInstall(detailApp) },
            onLikeClick = {
                requireAccount("Dar like") { vexPreferences.toggleLikedAppId(detailApp.id) }
            },
            onRequireSignIn = { reason -> guestModalReason = reason },
            onSubmitReview = { rating, comment, onDone ->
                viewModel.submitReview(detailApp, rating, comment) {
                    val unlocked = vexPreferences.recordReviewReward()
                    announceUnlocks(unlocked)
                    onDone()
                }
            },
            onDeleteApp = viewModel::deleteApp,
            onCreatorClick = { uid, name, badges, photo ->
                viewModel.openCreatorProfile(uid, name, badges, photo)
            },
            currentUserNameplate = myNameplate,
            creatorNameplates = creatorNameplates,
            currentUserAvatarFrame = myAvatarFrame,
            creatorAvatarFrames = creatorAvatarFrames,
            animateEffects = effectiveAnimations,
        )
    }

    val viewingCreator = selectedCreator
    if (viewingCreator != null) {
        val creatorApps = remember(allApps, viewingCreator.userId) {
            allApps.filter { it.authorId == viewingCreator.userId }
        }
        val creatorPosts = remember(viewingCreator.userId, effectiveUserId, myPosts, selectedCreatorPosts) {
            if (viewingCreator.userId == effectiveUserId) myPosts else selectedCreatorPosts
        }
        val isOwnCreatorProfile = viewingCreator.userId == effectiveUserId
        val isFollowingCreator = viewingCreator.userId in followingUserIds
        Box(modifier = Modifier.fillMaxSize()) {
            PublicProfileScreen(
                creator = viewingCreator,
                publishedApps = creatorApps,
                creatorPosts = creatorPosts,
                isOwnProfile = isOwnCreatorProfile,
                isFollowing = isFollowingCreator,
                likedPostIds = likedPostIds,
                installedIds = installedIds,
                installProgress = installProgress,
                animateEffects = effectiveAnimations,
                onBack = viewModel::closeCreatorProfile,
                onToggleFollow = {
                    val nowFollowing = vexPreferences.toggleFollowUser(viewingCreator.userId)
                    scope.launch {
                        val msg = if (nowFollowing) {
                            "Siguiendo a ${viewingCreator.displayName}"
                        } else {
                            "Dejaste de seguir a ${viewingCreator.displayName}"
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                },
                onToggleLikePost = { post ->
                    requireAccount("Dar me gusta a un post") {
                        vexPreferences.toggleLikedPostId(post.id)
                    }
                },
                onOpenApp = { app ->
                    viewModel.openAppDetail(app)
                },
                onInstallApp = ::handleInstall,
                onSocialError = { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                },
                onCopyId = { id ->
                    scope.launch { snackbarHostState.showSnackbar("ID copiado: $id") }
                },
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 16.dp),
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = VexSurfaceHigh,
                    contentColor = VexTextPrimary,
                    actionColor = NeonCyan,
                )
            }
        }
    }

    if (showCreatePost) {
        CreatePostSheet(
            isPublishing = isPublishingPost,
            onDismiss = { showCreatePost = false },
            onPublish = { tag, text, imageBase64 ->
                viewModel.publishCreatorPost(
                    tag = tag,
                    text = text,
                    imageBase64 = imageBase64,
                    onLocalPostsChanged = { updated ->
                        vexPreferences.saveLocalPosts(updated)
                    },
                    onSaved = {
                        showCreatePost = false
                        val plates = vexPreferences.recordPostCreatedReward(isFounderVerified = isFounderVerified)
                        if (plates.isNotEmpty()) {
                            scope.launch {
                                snackbarHostState.showSnackbar("¡Estilo desbloqueado! ${plates.joinToString { it.label }}")
                            }
                        }
                    },
                )
            },
        )
    }

    if (showCosmeticsShop) {
        CosmeticsShopSheet(
            profile = profile,
            settings = settings,
            isFounderVerified = isFounderVerified,
            onDismiss = { showCosmeticsShop = false },
            onSelectBanner = { banner ->
                val ok = vexPreferences.purchaseOrEquipBanner(banner)
                if (ok) {
                    val snap = vexPreferences.state.value
                    viewModel.syncCosmetics(
                        bannerKey = banner.key,
                        avatarEffectKey = snap.equippedEffectKey,
                        ownedBannerKeys = snap.ownedBannerKeys,
                        ownedEffectKeys = snap.ownedEffectKeys,
                    )
                    scope.launch {
                        snackbarHostState.showSnackbar("Banner equipado: ${banner.label}")
                    }
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("Necesitas ${banner.costVx} VX. ¡Reclama tu recompensa diaria!")
                    }
                }
            },
            onSelectEffect = { effect ->
                val ok = vexPreferences.purchaseOrEquipEffect(effect)
                if (ok) {
                    val snap = vexPreferences.state.value
                    viewModel.syncCosmetics(
                        bannerKey = snap.equippedBannerKey,
                        avatarEffectKey = effect.key,
                        ownedBannerKeys = snap.ownedBannerKeys,
                        ownedEffectKeys = snap.ownedEffectKeys,
                    )
                    scope.launch {
                        snackbarHostState.showSnackbar("Efecto equipado: ${effect.label}")
                    }
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("Necesitas ${effect.costVx} VX. ¡Reclama tu recompensa diaria!")
                    }
                }
            },
            onSelectNameplate = ::handleSelectNameplate,
        )
    }

    if (showStreakModal) {
        StreakProgressModal(
            streakDays = settings.streakDays,
            animate = effectiveAnimations,
            onDismiss = { showStreakModal = false },
        )
    }

    if (showPublishChoice) {
        PublishChoiceSheet(
            onDismiss = { showPublishChoice = false },
            onPublishExistingApk = {
                showPublishChoice = false
                showPublisher = true
            },
            onOpenApkStudioAi = {
                showPublishChoice = false
                showApkStudio = true
            },
        )
    }

    val reason = guestModalReason
    if (reason != null) {
        GuestSignInModal(
            reasonLabel = reason,
            lowEndMode = settings.lowEndMode,
            onDismiss = { guestModalReason = null },
            onGoogleAuthSuccess = {
                val gifted = vexPreferences.unlockWelcomeGiftIfNeeded()
                if (gifted) {
                    scope.launch {
                        snackbarHostState.showSnackbar("¡Regalo de bienvenida desbloqueado! Marco Muñeco de Nieve")
                    }
                }
                guestModalReason = null
            },
            onCreateLocalProfile = { displayName ->
                viewModel.createInstantLocalProfile(displayName) { newAccountKey ->
                    vexPreferences.switchAccount(newAccountKey)
                }
                val gifted = vexPreferences.unlockWelcomeGiftIfNeeded()
                if (gifted) {
                    scope.launch {
                        snackbarHostState.showSnackbar("¡Regalo de bienvenida desbloqueado! Marco Muñeco de Nieve")
                    }
                }
                guestModalReason = null
            },
        )
    }

    // Real-time update available banner dialog when remote versionCode > BuildConfig.VERSION_CODE
    val pendingRelease = latestRelease
    if (pendingRelease != null &&
        pendingRelease.versionCode > BuildConfig.VERSION_CODE &&
        dismissedUpdateVersion != pendingRelease.versionCode
    ) {
        AlertDialog(
            onDismissRequest = { dismissedUpdateVersion = pendingRelease.versionCode },
            containerColor = VexSurface,
            title = {
                Text(
                    text = "¡Actualización v${pendingRelease.versionName} disponible!",
                    color = NeonEmerald,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = pendingRelease.notes.ifBlank {
                        "Hay una nueva versión de VexLink con mejoras visuales y de rendimiento."
                    },
                    color = VexTextSecondary,
                )
            },
            confirmButton = {
                if (pendingRelease.downloadUrl.isNotBlank()) {
                    TextButton(
                        onClick = {
                            dismissedUpdateVersion = pendingRelease.versionCode
                            activeInstallApp = VexApp(
                                id = "vexlink_update_${pendingRelease.versionCode}",
                                title = "VexLink",
                                version = pendingRelease.versionName,
                                category = "Utilidades",
                                description = pendingRelease.notes,
                                apkUrl = pendingRelease.downloadUrl,
                                apkFileName = "VexLink-v${pendingRelease.versionName}.apk",
                                apkSizeLabel = "Actualización",
                            )
                        },
                    ) {
                        Text("Actualizar ahora", color = NeonEmerald, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { dismissedUpdateVersion = pendingRelease.versionCode }) {
                        Text("Entendido", color = NeonCyan, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { dismissedUpdateVersion = pendingRelease.versionCode }) {
                    Text("Más tarde", color = VexTextSecondary)
                }
            },
        )
    }

    val farewellCal = remember { java.util.Calendar.getInstance() }
    val isJan2027OrLater = farewellCal.get(java.util.Calendar.YEAR) >= 2027 &&
        farewellCal.get(java.util.Calendar.MONTH) == java.util.Calendar.JANUARY
    val shouldShowFarewell = showFarewellPreview || (isJan2027OrLater && !settings.hasSeenNewYearFarewell2027)
    if (shouldShowFarewell) {
        val displayYear = if (farewellCal.get(java.util.Calendar.YEAR) >= 2027) {
            farewellCal.get(java.util.Calendar.YEAR)
        } else 2027
        NewYearFarewellFullScreenOverlay(
            year = displayYear,
            animate = effectiveAnimations,
            onContinue = {
                showFarewellPreview = false
                if (isJan2027OrLater) {
                    vexPreferences.markNewYearFarewell2027Seen()
                }
                val claimed = vexPreferences.claimNewYear2026Badge()
                if (claimed) {
                    viewModel.syncEarnedBadges(vexPreferences.state.value.unlockedBadgeKeys)
                    scope.launch {
                        snackbarHostState.showSnackbar("¡Feliz $displayYear! Recibiste Fin de Año 2026 (+100 XP · +100 VX)")
                    }
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("¡Que este $displayYear sea de muchas bendiciones!")
                    }
                }
            },
        )
    }

    val installingApp = activeInstallApp
    if (installingApp != null) {
        ApkDirectInstallOverlay(
            app = installingApp,
            onDismiss = { activeInstallApp = null },
            onInstalledTriggered = { installed ->
                if (!installed.id.startsWith("vexlink_update_")) {
                    viewModel.startInstall(installed)
                    val unlocked = vexPreferences.recordInstallReward()
                    announceUnlocks(unlocked)
                }
            },
        )
    }
}
