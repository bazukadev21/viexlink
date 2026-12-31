package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VexRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para continuar.")

    fun isCurrentUserFounderAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(FOUNDER_ADMIN_EMAIL, ignoreCase = true)
    }

    private fun sanitizeBadgesForCurrentUser(badges: List<String>): List<String> {
        val allowed = if (isCurrentUserFounderAdmin()) VexBadge.allKeys else VexBadge.publicKeys
        return badges.filter { it in allowed }.distinct().take(10)
    }

    private fun logStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String?) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    fun observeMyProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeCreators(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .whereEqualTo("publicProfile", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.publishedCount * 100L + it.downloadsCount }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeCommunityApps(): Flow<List<VexApp>> = flow {
        val uid = requireUserId()
        val path = "apps"
        emitAll(
            db.collection("apps")
                .whereEqualTo("status", "active")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VexApp::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeInstalls(userId: String): Flow<List<UserInstall>> = flow {
        val path = "users/$userId/installs"
        emitAll(
            db.collection("users").document(userId).collection("installs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserInstall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.installedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeReviews(appId: String): Flow<List<AppReview>> = flow {
        val uid = requireUserId()
        val path = "apps/$appId/reviews"
        emitAll(
            db.collection("apps").document(appId).collection("reviews")
                .whereEqualTo("appId", appId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AppReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeLatestRelease(): Flow<AppReleaseInfo?> = flow {
        val uid = requireUserId()
        val path = "app_meta/release"
        emitAll(
            db.collection("app_meta").document("release")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else AppReleaseInfo(
                        versionCode = (snapshot.getLong("versionCode") ?: 1L).toInt(),
                        versionName = snapshot.getString("versionName").orEmpty().ifBlank { "1.0" },
                        notes = snapshot.getString("notes").orEmpty(),
                        downloadUrl = snapshot.getString("downloadUrl").orEmpty(),
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, uid)
                    emit(null)
                }
        )
    }

    fun observeAnnouncement(): Flow<StoreAnnouncement?> = flow {
        val uid = requireUserId()
        val path = "app_meta/announcement"
        emitAll(
            db.collection("app_meta").document("announcement")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else StoreAnnouncement(
                        title = snapshot.getString("title").orEmpty(),
                        message = snapshot.getString("message").orEmpty(),
                        active = snapshot.getBoolean("active") == true,
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, uid)
                    emit(null)
                }
        )
    }

    suspend fun fetchLatestRelease(): Result<AppReleaseInfo?> {
        val path = "app_meta/release"
        return try {
            requireUserId()
            val snapshot = db.collection("app_meta").document("release").get().await()
            if (!snapshot.exists()) {
                Result.success(null)
            } else {
                Result.success(
                    AppReleaseInfo(
                        versionCode = (snapshot.getLong("versionCode") ?: 1L).toInt(),
                        versionName = snapshot.getString("versionName").orEmpty().ifBlank { "1.0" },
                        notes = snapshot.getString("notes").orEmpty(),
                        downloadUrl = snapshot.getString("downloadUrl").orEmpty(),
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun ensureUserProfile(
        displayNameFallback: String,
        photoUrlFallback: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sesión no iniciada."))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val cleanName = displayNameFallback.trim().ifBlank { "Creador VexLink" }.take(50)
                val initialBadges = if (isCurrentUserFounderAdmin()) {
                    listOf(VexBadge.FOUNDER_CEO.key)
                } else {
                    emptyList()
                }
                val payload = mapOf(
                    "userId" to uid,
                    "publicId" to generatePublicId(uid),
                    "displayName" to cleanName,
                    "bio" to "Explorando y creando APKs en VexLink.",
                    "photoUrl" to photoUrlFallback.take(500).ifBlank { null },
                    "bannerKey" to VexBanner.OBSIDIAN.key,
                    "avatarEffectKey" to VexAvatarEffect.NONE.key,
                    "badges" to initialBadges,
                    "publicProfile" to true,
                    "suspended" to false,
                    "publishedCount" to 0L,
                    "downloadsCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else if (snap.getString("publicId").isNullOrBlank()) {
                docRef.update(
                    mapOf(
                        "publicId" to generatePublicId(uid),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String,
        bio: String,
        photoBase64: String?,
        badges: List<String>,
        bannerKey: String? = null,
        avatarEffectKey: String? = null,
        tiktokUrl: String? = null,
        youtubeUrl: String? = null,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanName = displayName.trim().take(50)
        require(cleanName.isNotEmpty()) { "El nombre no puede estar vacío." }
        val cleanBio = bio.trim().take(240)
        val validBadges = sanitizeBadgesForCurrentUser(badges)
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "bio" to cleanBio,
                "badges" to validBadges,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (!photoBase64.isNullOrBlank()) {
                updates["photoBase64"] = photoBase64.take(120000)
            }
            if (!bannerKey.isNullOrBlank() && VexBanner.entries.any { it.key == bannerKey }) {
                updates["bannerKey"] = bannerKey
            }
            if (!avatarEffectKey.isNullOrBlank() && VexAvatarEffect.entries.any { it.key == avatarEffectKey }) {
                updates["avatarEffectKey"] = avatarEffectKey
            }
            if (tiktokUrl != null) {
                updates["tiktokUrl"] = tiktokUrl.trim().take(240)
            }
            if (youtubeUrl != null) {
                updates["youtubeUrl"] = youtubeUrl.trim().take(240)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCosmetics(
        bannerKey: String,
        avatarEffectKey: String,
        nameplateKey: String? = null,
        avatarFrameKey: String? = null,
        ownedBannerKeys: Set<String>? = null,
        ownedEffectKeys: Set<String>? = null,
        unlockedFrameKeys: Set<String>? = null,
        unlockedNameplateKeys: Set<String>? = null,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val safeBanner = VexBanner.fromKey(bannerKey).key
        val safeEffect = VexAvatarEffect.fromKey(avatarEffectKey).key
        val isFounder = isCurrentUserFounderAdmin()
        val path = "users/$uid"
        return try {
            val payload = mutableMapOf<String, Any>(
                "bannerKey" to safeBanner,
                "avatarEffectKey" to safeEffect,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (nameplateKey != null) {
                val requested = VexNameplate.fromKey(nameplateKey)
                val safePlate = if (requested.isFounderExclusive && !isFounder) {
                    VexNameplate.NONE
                } else requested
                payload["nameplateKey"] = safePlate.key
            }
            if (avatarFrameKey != null) {
                payload["avatarFrameKey"] = VexAvatarFrame.fromKey(avatarFrameKey).key
            }
            if (ownedBannerKeys != null) {
                payload["ownedBannerKeys"] = ownedBannerKeys
                    .filter { key -> VexBanner.entries.any { it.key == key } }
                    .distinct().take(12)
            }
            if (ownedEffectKeys != null) {
                payload["ownedEffectKeys"] = ownedEffectKeys
                    .filter { key -> VexAvatarEffect.entries.any { it.key == key } }
                    .distinct().take(12)
            }
            if (unlockedFrameKeys != null) {
                payload["unlockedFrameKeys"] = unlockedFrameKeys
                    .filter { it in VexAvatarFrame.allKeys }
                    .distinct().take(12)
            }
            if (unlockedNameplateKeys != null) {
                payload["unlockedNameplateKeys"] = unlockedNameplateKeys
                    .filter { it in VexNameplate.allKeys }
                    .filter { it != VexNameplate.FOUNDER_PRISM.key || isFounder }
                    .distinct().take(12)
            }
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncProgression(
        totalXp: Int,
        vexCoins: Int,
        streakDays: Int,
        unlockedBadgeKeys: Set<String>,
        unlockedFrameKeys: Set<String>,
        unlockedNameplateKeys: Set<String>,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val isFounder = isCurrentUserFounderAdmin()
        val path = "users/$uid"
        return try {
            val safeBadges = unlockedBadgeKeys.filter { it in VexBadge.publicKeys }.distinct().take(12)
            val safeFrames = unlockedFrameKeys.filter { it in VexAvatarFrame.allKeys }.distinct().take(12)
            val safePlates = unlockedNameplateKeys
                .filter { it in VexNameplate.allKeys }
                .filter { it != VexNameplate.FOUNDER_PRISM.key || isFounder }
                .distinct().take(12)
            db.collection("users").document(uid).update(
                mapOf(
                    "totalXp" to totalXp.coerceIn(0, 999_999_999).toLong(),
                    "vexCoins" to vexCoins.coerceIn(0, 999_999_999).toLong(),
                    "streakDays" to streakDays.coerceIn(0, 10_000).toLong(),
                    "unlockedBadgeKeys" to safeBadges,
                    "unlockedFrameKeys" to safeFrames,
                    "unlockedNameplateKeys" to safePlates,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetOwnXpAndCoins(totalXp: Int, vexCoins: Int): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Solo el Fundador verificado puede ajustar XP ilimitado."))
        }
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sesión no iniciada."))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "totalXp" to totalXp.coerceIn(0, 999_999_999).toLong(),
                    "vexCoins" to vexCoins.coerceIn(0, 999_999_999).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncEarnedBadges(badges: List<String>): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val merged = buildList {
            if (isCurrentUserFounderAdmin()) add(VexBadge.FOUNDER_CEO.key)
            addAll(badges)
        }
        val safeBadges = sanitizeBadgesForCurrentUser(merged)
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "badges" to safeBadges,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishApp(
        profile: UserProfile,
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
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanTitle = title.trim().take(60)
        val cleanVersion = version.trim().ifBlank { "1.0.0" }.take(24)
        val cleanCategory = category.trim().ifBlank { "Utilidades" }.take(30)
        val cleanDesc = description.trim().take(1200)
        if (cleanTitle.length < 2) return Result.failure(IllegalArgumentException("El título debe tener al menos 2 caracteres."))
        if (cleanDesc.length < 5) return Result.failure(IllegalArgumentException("Añade una descripción de al menos 5 caracteres."))

        val docRef = db.collection("apps").document()
        val path = docRef.path
        return try {
            val badges = sanitizeBadgesForCurrentUser(profile.badges + VexBadge.CREATOR_APK.key)
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to profile.displayName.ifBlank { "Creador VexLink" }.take(50),
                "authorPhotoBase64" to profile.photoBase64.ifBlank { null }?.take(120000),
                "authorBadges" to badges,
                "title" to cleanTitle,
                "version" to cleanVersion,
                "category" to cleanCategory,
                "description" to cleanDesc,
                "apkUrl" to apkUrl.trim().take(500).ifBlank { null },
                "apkFileName" to apkFileName.trim().take(120).ifBlank { null },
                "apkSizeLabel" to apkSizeLabel.trim().take(30).ifBlank { null },
                "iconBase64" to iconBase64?.take(120000)?.ifBlank { null },
                "bannerBase64" to bannerBase64?.take(180000)?.ifBlank { null },
                "screenshotsBase64" to screenshotsBase64.take(3).filter { it.isNotBlank() && it.length <= 180000 },
                "presetBannerKey" to presetBannerKey.take(40).ifBlank { null },
                "downloadCount" to 0L,
                "ratingAvg" to 0.0,
                "reviewCount" to 0L,
                "featured" to false,
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }

            docRef.set(payload).await()

            // Increment creator's published count and auto-award CREATOR_APK badge
            try {
                db.collection("users").document(uid).update(
                    mapOf(
                        "publishedCount" to FieldValue.increment(1),
                        "badges" to badges,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            }

            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteApp(appId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "apps/$appId"
        return try {
            db.collection("apps").document(appId).delete().await()
            try {
                db.collection("users").document(uid).update(
                    mapOf(
                        "publishedCount" to FieldValue.increment(-1),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } catch (_: Exception) {
                // Keep delete successful even if counter clamp rejects
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun recordInstall(app: VexApp): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val installPath = "users/$uid/installs/${app.id}"
        return try {
            val installRef = db.collection("users").document(uid).collection("installs").document(app.id)
            installRef.set(
                mapOf(
                    "userId" to uid,
                    "appId" to app.id,
                    "appTitle" to app.title.take(80),
                    "version" to app.version.take(30),
                    "installedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            if (!app.official) {
                try {
                    db.collection("apps").document(app.id).update(
                        mapOf(
                            "downloadCount" to FieldValue.increment(1),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.UPDATE, "apps/${app.id}")
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, installPath)
            Result.failure(e)
        }
    }

    suspend fun addReview(
        app: VexApp,
        profile: UserProfile,
        rating: Int,
        comment: String,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanComment = comment.trim().take(600)
        if (cleanComment.isEmpty()) return Result.failure(IllegalArgumentException("Escribe tu opinión antes de publicar."))
        val safeRating = rating.coerceIn(1, 5)
        val reviewRef = db.collection("apps").document(app.id).collection("reviews").document()
        val path = reviewRef.path
        return try {
            val badges = sanitizeBadgesForCurrentUser(profile.badges)
            val payload = mapOf(
                "appId" to app.id,
                "authorId" to uid,
                "authorName" to profile.displayName.ifBlank { "Creador VexLink" }.take(50),
                "authorPhotoBase64" to profile.photoBase64.ifBlank { null }?.take(120000),
                "authorBadges" to badges,
                "rating" to safeRating.toLong(),
                "comment" to cleanComment,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            reviewRef.set(payload).await()

            val newCount = app.reviewCount + 1L
            val newAvg = ((app.ratingAvg * app.reviewCount) + safeRating.toDouble()) / newCount.toDouble()
            try {
                db.collection("apps").document(app.id).update(
                    mapOf(
                        "ratingAvg" to newAvg.coerceIn(0.0, 5.0),
                        "reviewCount" to FieldValue.increment(1),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, "apps/${app.id}")
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserPosts(userId: String): Flow<List<CreatorPost>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/posts"
        emitAll(
            db.collection("users").document(userId).collection("posts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CreatorPost::class.java)
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    emit(emptyList())
                }
        )
    }

    suspend fun createPost(
        profile: UserProfile,
        tag: String,
        text: String,
        imageBase64: String?,
    ): Result<CreatorPost> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanTag = tag.trim().ifBlank { "Update" }.take(24)
        val cleanText = text.trim().take(500)
        if (cleanText.isEmpty()) {
            return Result.failure(IllegalArgumentException("Escribe algo antes de publicar."))
        }
        val docRef = db.collection("users").document(uid).collection("posts").document()
        val now = System.currentTimeMillis()
        val badges = sanitizeBadgesForCurrentUser(profile.badges)
        val safeAuthorPhoto = profile.photoBase64.takeIf { it.isNotBlank() }?.take(120000)
        val safeImage = imageBase64?.takeIf { it.isNotBlank() }?.take(180000)
        val payload = mapOf(
            "authorId" to uid,
            "authorName" to profile.displayName.ifBlank { "Creador VexLink" }.take(50),
            "authorPhotoBase64" to safeAuthorPhoto,
            "authorBadges" to badges,
            "tag" to cleanTag,
            "text" to cleanText,
            "imageBase64" to safeImage,
            "likesCount" to 0L,
            "createdAtMillis" to now,
        ).filterValues { it != null }

        return try {
            docRef.set(payload).await()
            Result.success(
                CreatorPost(
                    id = docRef.id,
                    authorId = uid,
                    authorName = profile.displayName.ifBlank { "Creador VexLink" }.take(50),
                    authorPhotoBase64 = safeAuthorPhoto.orEmpty(),
                    authorBadges = badges,
                    tag = cleanTag,
                    text = cleanText,
                    imageBase64 = safeImage.orEmpty(),
                    likesCount = 0L,
                    createdAtMillis = now,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid/posts/$postId"
        return try {
            db.collection("users").document(uid).collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserBadges(targetUserId: String, badges: List<String>): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Solo el Fundador verificado puede administrar insignias."))
        }
        val cleanTarget = targetUserId.trim()
        if (cleanTarget.isEmpty()) return Result.failure(IllegalArgumentException("ID inválido."))
        val safeBadges = badges.filter { it in VexBadge.allKeys }.distinct().take(10)
        val path = "users/$cleanTarget"
        return try {
            db.collection("users").document(cleanTarget).update(
                mapOf(
                    "badges" to safeBadges,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserSuspended(targetUserId: String, suspended: Boolean): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Solo el Fundador verificado puede suspender cuentas."))
        }
        val cleanTarget = targetUserId.trim()
        if (cleanTarget.isEmpty()) return Result.failure(IllegalArgumentException("ID inválido."))
        val path = "users/$cleanTarget"
        return try {
            db.collection("users").document(cleanTarget).update(
                mapOf(
                    "suspended" to suspended,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminApplyFounderShowcase(currentBadges: List<String>): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Acción exclusiva del Fundador verificado."))
        }
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sesión no iniciada."))
        val nextBadges = (listOf(VexBadge.FOUNDER_CEO.key) + currentBadges).filter { it in VexBadge.allKeys }.distinct().take(10)
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "badges" to nextBadges,
                    "bannerKey" to VexBanner.GOLD_THRONE.key,
                    "avatarEffectKey" to VexAvatarEffect.FOUNDER_CROWN.key,
                    "nameplateKey" to VexNameplate.FOUNDER_PRISM.key,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetOwnStreak(streakDays: Int): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Acción exclusiva del Fundador verificado."))
        }
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sesión no iniciada."))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "streakDays" to streakDays.coerceIn(0, 10_000).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUnlockAllOwnCosmetics(): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Acción exclusiva del Fundador verificado."))
        }
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sesión no iniciada."))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "ownedBannerKeys" to VexBanner.entries.map { it.key },
                    "ownedEffectKeys" to VexAvatarEffect.entries.map { it.key },
                    "unlockedFrameKeys" to VexAvatarFrame.allKeys.toList(),
                    "unlockedNameplateKeys" to VexNameplate.allKeys.toList(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminGrantUserBoost(
        targetUserId: String,
        newXp: Long? = null,
        newCoins: Long? = null,
        newStreak: Long? = null,
    ): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Acción exclusiva del Fundador verificado."))
        }
        val cleanTarget = targetUserId.trim()
        if (cleanTarget.isEmpty()) return Result.failure(IllegalArgumentException("ID inválido."))
        val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        if (newXp != null) updates["totalXp"] = newXp.coerceIn(0L, 999_999_999L)
        if (newCoins != null) updates["vexCoins"] = newCoins.coerceIn(0L, 999_999_999L)
        if (newStreak != null) updates["streakDays"] = newStreak.coerceIn(0L, 10_000L)
        val path = "users/$cleanTarget"
        return try {
            db.collection("users").document(cleanTarget).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveAnnouncement(title: String, message: String, active: Boolean): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Solo el Fundador verificado puede publicar anuncios."))
        }
        val path = "app_meta/announcement"
        return try {
            db.collection("app_meta").document("announcement").set(
                mapOf(
                    "title" to title.trim().take(60),
                    "message" to message.trim().take(240),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminPublishReleaseUpdate(
        versionCode: Int,
        versionName: String,
        notes: String,
        downloadUrl: String,
    ): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Solo el Fundador verificado puede lanzar actualizaciones."))
        }
        val cleanUrl = downloadUrl.trim()
        val cleanName = versionName.trim().take(24)
        if (versionCode < 1 || cleanName.isEmpty() || !(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://"))) {
            return Result.failure(IllegalArgumentException("Completa versión y enlace https:// válido del APK."))
        }
        val path = "app_meta/release"
        return try {
            db.collection("app_meta").document("release").set(
                mapOf(
                    "versionCode" to versionCode.toLong(),
                    "versionName" to cleanName,
                    "notes" to notes.trim().take(400),
                    "downloadUrl" to cleanUrl.take(500),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleAppFeatured(appId: String, featured: Boolean): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Solo el Fundador verificado puede destacar APKs."))
        }
        val path = "apps/$appId"
        return try {
            db.collection("apps").document(appId).update(
                mapOf(
                    "featured" to featured,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteAnyApp(appId: String): Result<Unit> {
        if (!isCurrentUserFounderAdmin()) {
            return Result.failure(SecurityException("Solo el Fundador verificado puede eliminar APKs."))
        }
        val path = "apps/$appId"
        return try {
            db.collection("apps").document(appId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

