package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DailyRewardResult(
    val xpGained: Int,
    val coinsGained: Int,
)

data class MissionUnlockResult(
    val badge: VexBadge,
    val xpGained: Int,
    val coinsGained: Int,
)

const val FOUNDER_UNLIMITED_XP = 999_999

fun formatXpLabel(xp: Int): String = when {
    xp >= FOUNDER_UNLIMITED_XP -> "∞ XP"
    xp >= 1_000_000 -> String.format(Locale.US, "%.1fM XP", xp / 1_000_000.0)
    xp >= 10_000 -> String.format(Locale.US, "%.1fk XP", xp / 1_000.0)
    else -> "$xp XP"
}

data class VexSettingsState(
    val compactFeed: Boolean = false,
    val autoOpenLinks: Boolean = false,
    val enableAnimations: Boolean = true,
    val lowEndMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val edgeLightsEnabled: Boolean = false,
    val hasSeenNewYearFarewell2027: Boolean = false,
    val totalXp: Int = 0,
    val vexCoins: Int = 0,
    val streakDays: Int = 0,
    val claimedToday: Boolean = false,
    val lastRewardXp: Int = 0,
    val lastRewardCoins: Int = 0,
    val equippedBannerKey: String = VexBanner.OBSIDIAN.key,
    val equippedEffectKey: String = VexAvatarEffect.NONE.key,
    val equippedAvatarFrameKey: String = VexAvatarFrame.NONE.key,
    val equippedNameplateKey: String = VexNameplate.NONE.key,
    val ownedBannerKeys: Set<String> = setOf(VexBanner.OBSIDIAN.key),
    val ownedEffectKeys: Set<String> = setOf(VexAvatarEffect.NONE.key),
    val unlockedAvatarFrameKeys: Set<String> = setOf(VexAvatarFrame.NONE.key),
    val unlockedNameplateKeys: Set<String> = setOf(VexNameplate.NONE.key),
    val unlockedBadgeKeys: Set<String> = emptySet(),
    val welcomeGiftUnlocked: Boolean = false,
    val hasUploadedAvatarPhoto: Boolean = false,
    val installsCompletedCount: Int = 0,
    val publishedCompletedCount: Int = 0,
    val reviewsCompletedCount: Int = 0,
    val studioBuildsCount: Int = 0,
    val postsCreatedCount: Int = 0,
    val likedAppIds: Set<String> = emptySet(),
    val followingUserIds: Set<String> = emptySet(),
    val likedPostIds: Set<String> = emptySet(),
    val tiktokUrl: String = "",
    val youtubeUrl: String = "",
) {
    /** Actual runtime flag for animations: automatically OFF in Low-End Performance Mode. */
    val effectiveAnimations: Boolean get() = enableAnimations && !lowEndMode

    /** Effective compact feed: compact mode is automatically turned ON in Low-End Mode. */
    val effectiveCompactFeed: Boolean get() = compactFeed || lowEndMode

    val hasUnlimitedXp: Boolean get() = totalXp >= FOUNDER_UNLIMITED_XP

    fun isFrameUnlocked(frame: VexAvatarFrame): Boolean =
        frame == VexAvatarFrame.NONE || frame.key in unlockedAvatarFrameKeys

    fun isNameplateUnlocked(nameplate: VexNameplate, isFounderVerified: Boolean): Boolean = when {
        nameplate == VexNameplate.NONE -> true
        nameplate == VexNameplate.FOUNDER_PRISM -> isFounderVerified
        else -> nameplate.key in unlockedNameplateKeys
    }
}

/**
 * Device-wide preferences live in [DEVICE_PREFS_NAME] (performance mode, animations, notifications).
 * All user identity, cosmetics, frames, nameplates, banners, XP, VexCoins, badges, streak,
 * likes and posts live strictly inside an isolated per-account SharedPreferences file so
 * creating a new account or switching accounts NEVER leaks the previous account's icon or style.
 */
class VexPreferences(
    private val context: Context,
    initialAccountKey: String = "guest",
) {
    private val appContext = context.applicationContext
    private val devicePrefs: SharedPreferences =
        appContext.getSharedPreferences(DEVICE_PREFS_NAME, Context.MODE_PRIVATE)
    private var currentAccountKey: String = sanitizeAccountKey(initialAccountKey)
    private var acctPrefs: SharedPreferences = openAccountPrefs(currentAccountKey)

    private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<VexSettingsState> = _state.asStateFlow()

    private fun openAccountPrefs(key: String): SharedPreferences =
        appContext.getSharedPreferences("${ACCOUNT_PREFS_PREFIX}${sanitizeAccountKey(key)}", Context.MODE_PRIVATE)

    private fun todayKey(): String = dayFormat.format(Date())

    private fun yesterdayKey(): String = dayFormat.format(Date(System.currentTimeMillis() - 86_400_000L))

    /**
     * Switches the active isolated account store immediately.
     * New accounts start 100% clean with default style, no frame, no nameplate, and 0 XP.
     */
    fun switchAccount(accountKey: String) {
        val clean = sanitizeAccountKey(accountKey)
        if (clean == currentAccountKey) return
        currentAccountKey = clean
        acctPrefs = openAccountPrefs(clean)
        _state.value = loadState()
    }

    /**
     * Restores and merges a signed-in user's saved cloud styles, unlocks, XP, coins, and streak
     * from Firestore into this user's isolated account store so switching devices or signing back in
     * preserves everything faithfully.
     */
    fun hydrateFromCloudProfile(profile: UserProfile, isFounderVerified: Boolean) {
        if (profile.userId.isBlank()) return
        val current = _state.value

        val ownedBanners = (current.ownedBannerKeys + profile.ownedBannerKeys + VexBanner.OBSIDIAN.key + profile.bannerKey)
            .filter { key -> VexBanner.entries.any { it.key == key } }
            .toSet()
        val ownedEffects = (current.ownedEffectKeys + profile.ownedEffectKeys + VexAvatarEffect.NONE.key + profile.avatarEffectKey)
            .filter { key -> VexAvatarEffect.entries.any { it.key == key } }
            .toSet()
        val unlockedFrames = (current.unlockedAvatarFrameKeys + profile.unlockedFrameKeys + VexAvatarFrame.NONE.key + profile.avatarFrameKey)
            .filter { it in VexAvatarFrame.allKeys }
            .toSet()
        val unlockedPlates = (current.unlockedNameplateKeys + profile.unlockedNameplateKeys + VexNameplate.NONE.key + profile.nameplateKey)
            .filter { it in VexNameplate.allKeys }
            .filter { it != VexNameplate.FOUNDER_PRISM.key || isFounderVerified }
            .toSet()
        val unlockedBadges = (current.unlockedBadgeKeys + profile.unlockedBadgeKeys + profile.badges.filter { it in VexBadge.publicKeys })
            .filter { it in VexBadge.publicKeys }
            .toSet()

        val equippedBanner = if (profile.bannerKey in ownedBanners && profile.bannerKey.isNotBlank()) {
            profile.bannerKey
        } else current.equippedBannerKey
        val equippedEffect = if (profile.avatarEffectKey in ownedEffects && profile.avatarEffectKey.isNotBlank()) {
            profile.avatarEffectKey
        } else current.equippedEffectKey
        val equippedFrame = if (profile.avatarFrameKey in unlockedFrames && profile.avatarFrameKey.isNotBlank()) {
            profile.avatarFrameKey
        } else current.equippedAvatarFrameKey
        val rawPlate = VexNameplate.fromKey(profile.nameplateKey)
        val equippedPlate = when {
            rawPlate.isFounderExclusive && !isFounderVerified -> VexNameplate.NONE.key
            rawPlate.key in unlockedPlates && profile.nameplateKey.isNotBlank() -> rawPlate.key
            else -> current.equippedNameplateKey
        }

        val mergedXp = maxOf(current.totalXp, profile.totalXp.coerceIn(0L, 999_999_999L).toInt())
        val mergedCoins = maxOf(current.vexCoins, profile.vexCoins.coerceIn(0L, 999_999_999L).toInt())
        val mergedStreak = maxOf(current.streakDays, profile.streakDays.coerceIn(0L, 10_000L).toInt())
        val mergedTiktok = profile.tiktokUrl.ifBlank { current.tiktokUrl }
        val mergedYoutube = profile.youtubeUrl.ifBlank { current.youtubeUrl }

        acctPrefs.edit {
            putStringSet(KEY_OWNED_BANNERS, ownedBanners)
            putStringSet(KEY_OWNED_EFFECTS, ownedEffects)
            putStringSet(KEY_UNLOCKED_FRAMES, unlockedFrames)
            putStringSet(KEY_UNLOCKED_NAMEPLATES, unlockedPlates)
            putStringSet(KEY_UNLOCKED_BADGES, unlockedBadges)
            putString(KEY_EQUIPPED_BANNER, equippedBanner)
            putString(KEY_EQUIPPED_EFFECT, equippedEffect)
            putString(KEY_EQUIPPED_AVATAR_FRAME, equippedFrame)
            putString(KEY_EQUIPPED_NAMEPLATE, equippedPlate)
            putInt(KEY_TOTAL_XP, mergedXp)
            putInt(KEY_VEX_COINS, mergedCoins)
            putInt(KEY_STREAK_DAYS, mergedStreak)
            putString(KEY_TIKTOK_URL, mergedTiktok)
            putString(KEY_YOUTUBE_URL, mergedYoutube)
        }

        _state.value = current.copy(
            ownedBannerKeys = ownedBanners,
            ownedEffectKeys = ownedEffects,
            unlockedAvatarFrameKeys = unlockedFrames,
            unlockedNameplateKeys = unlockedPlates,
            unlockedBadgeKeys = unlockedBadges,
            equippedBannerKey = equippedBanner,
            equippedEffectKey = equippedEffect,
            equippedAvatarFrameKey = equippedFrame,
            equippedNameplateKey = equippedPlate,
            totalXp = mergedXp,
            vexCoins = mergedCoins,
            streakDays = mergedStreak,
            tiktokUrl = mergedTiktok,
            youtubeUrl = mergedYoutube,
        )
    }

    private fun loadState(): VexSettingsState {
        val today = todayKey()
        val lastClaim = acctPrefs.getString(KEY_LAST_CLAIM_DAY, "") ?: ""
        val claimedToday = lastClaim == today
        val rawStreak = acctPrefs.getInt(KEY_STREAK_DAYS, 0)
        val activeStreak = if (claimedToday || lastClaim == yesterdayKey()) rawStreak else 0

        val ownedBanners = (acctPrefs.getStringSet(KEY_OWNED_BANNERS, null)?.toSet() ?: emptySet()) + VexBanner.OBSIDIAN.key
        val ownedEffects = (acctPrefs.getStringSet(KEY_OWNED_EFFECTS, null)?.toSet() ?: emptySet()) + VexAvatarEffect.NONE.key
        val unlockedFrames = ((acctPrefs.getStringSet(KEY_UNLOCKED_FRAMES, null)?.toSet() ?: emptySet()) + VexAvatarFrame.NONE.key)
            .filter { it in VexAvatarFrame.allKeys }
            .toSet()
        val unlockedBadges = (acctPrefs.getStringSet(KEY_UNLOCKED_BADGES, null)?.toSet() ?: emptySet())
            .filter { it in VexBadge.publicKeys }
            .toSet()
        val unlockedPlates = ((acctPrefs.getStringSet(KEY_UNLOCKED_NAMEPLATES, null)?.toSet() ?: emptySet()) + VexNameplate.NONE.key)
            .filter { it in VexNameplate.allKeys }
            .toSet()
        val likedIds = acctPrefs.getStringSet(KEY_LIKED_APP_IDS, null)?.toSet() ?: emptySet()
        val bannerKey = acctPrefs.getString(KEY_EQUIPPED_BANNER, VexBanner.OBSIDIAN.key) ?: VexBanner.OBSIDIAN.key
        val effectKey = acctPrefs.getString(KEY_EQUIPPED_EFFECT, VexAvatarEffect.NONE.key) ?: VexAvatarEffect.NONE.key
        val rawFrameKey = acctPrefs.getString(KEY_EQUIPPED_AVATAR_FRAME, VexAvatarFrame.NONE.key) ?: VexAvatarFrame.NONE.key
        val safeFrameKey = if (rawFrameKey in unlockedFrames) rawFrameKey else VexAvatarFrame.NONE.key
        val rawNameplateKey = acctPrefs.getString(KEY_EQUIPPED_NAMEPLATE, VexNameplate.NONE.key) ?: VexNameplate.NONE.key
        val safeNameplateKey = if (rawNameplateKey in unlockedPlates) rawNameplateKey else VexNameplate.NONE.key

        return VexSettingsState(
            compactFeed = devicePrefs.getBoolean(KEY_COMPACT_FEED, false),
            autoOpenLinks = devicePrefs.getBoolean(KEY_AUTO_OPEN_LINKS, false),
            enableAnimations = devicePrefs.getBoolean(KEY_ENABLE_ANIMATIONS, true),
            lowEndMode = devicePrefs.getBoolean(KEY_LOW_END_MODE, false),
            notificationsEnabled = devicePrefs.getBoolean(KEY_NOTIFICATIONS, true),
            edgeLightsEnabled = devicePrefs.getBoolean(KEY_EDGE_LIGHTS, false),
            hasSeenNewYearFarewell2027 = devicePrefs.getBoolean(KEY_SEEN_FAREWELL_2027, false),
            totalXp = acctPrefs.getInt(KEY_TOTAL_XP, 0),
            vexCoins = acctPrefs.getInt(KEY_VEX_COINS, 0),
            streakDays = activeStreak,
            claimedToday = claimedToday,
            lastRewardXp = acctPrefs.getInt(KEY_LAST_REWARD_XP, 0),
            lastRewardCoins = acctPrefs.getInt(KEY_LAST_REWARD_COINS, 0),
            equippedBannerKey = if (bannerKey in ownedBanners) bannerKey else VexBanner.OBSIDIAN.key,
            equippedEffectKey = if (effectKey in ownedEffects) effectKey else VexAvatarEffect.NONE.key,
            equippedAvatarFrameKey = safeFrameKey,
            equippedNameplateKey = VexNameplate.fromKey(safeNameplateKey).key,
            ownedBannerKeys = ownedBanners,
            ownedEffectKeys = ownedEffects,
            unlockedAvatarFrameKeys = unlockedFrames,
            unlockedNameplateKeys = unlockedPlates,
            unlockedBadgeKeys = unlockedBadges,
            welcomeGiftUnlocked = acctPrefs.getBoolean(KEY_WELCOME_GIFT_UNLOCKED, false),
            hasUploadedAvatarPhoto = acctPrefs.getBoolean(KEY_HAS_UPLOADED_AVATAR_PHOTO, false),
            installsCompletedCount = acctPrefs.getInt(KEY_INSTALLS_COUNT, 0),
            publishedCompletedCount = acctPrefs.getInt(KEY_PUBLISHED_COUNT, 0),
            reviewsCompletedCount = acctPrefs.getInt(KEY_REVIEWS_COUNT, 0),
            studioBuildsCount = acctPrefs.getInt(KEY_STUDIO_BUILDS_COUNT, 0),
            postsCreatedCount = acctPrefs.getInt(KEY_POSTS_CREATED_COUNT, 0),
            likedAppIds = likedIds,
            followingUserIds = acctPrefs.getStringSet(KEY_FOLLOWING_USER_IDS, null)?.toSet() ?: emptySet(),
            likedPostIds = acctPrefs.getStringSet(KEY_LIKED_POST_IDS, null)?.toSet() ?: emptySet(),
            tiktokUrl = acctPrefs.getString(KEY_TIKTOK_URL, "") ?: "",
            youtubeUrl = acctPrefs.getString(KEY_YOUTUBE_URL, "") ?: "",
        )
    }

    // --- Device-level Settings ---

    fun setCompactFeed(enabled: Boolean) {
        devicePrefs.edit { putBoolean(KEY_COMPACT_FEED, enabled) }
        _state.value = _state.value.copy(compactFeed = enabled)
    }

    fun setAutoOpenLinks(enabled: Boolean) {
        devicePrefs.edit { putBoolean(KEY_AUTO_OPEN_LINKS, enabled) }
        _state.value = _state.value.copy(autoOpenLinks = enabled)
    }

    fun setEnableAnimations(enabled: Boolean) {
        devicePrefs.edit { putBoolean(KEY_ENABLE_ANIMATIONS, enabled) }
        _state.value = _state.value.copy(enableAnimations = enabled)
    }

    fun setLowEndMode(enabled: Boolean) {
        devicePrefs.edit {
            putBoolean(KEY_LOW_END_MODE, enabled)
            if (enabled) {
                putBoolean(KEY_COMPACT_FEED, true)
            }
        }
        _state.value = _state.value.copy(
            lowEndMode = enabled,
            compactFeed = if (enabled) true else _state.value.compactFeed,
        )
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        devicePrefs.edit { putBoolean(KEY_NOTIFICATIONS, enabled) }
        _state.value = _state.value.copy(notificationsEnabled = enabled)
    }

    fun setEdgeLightsEnabled(enabled: Boolean) {
        devicePrefs.edit { putBoolean(KEY_EDGE_LIGHTS, enabled) }
        _state.value = _state.value.copy(edgeLightsEnabled = enabled)
    }

    fun markNewYearFarewell2027Seen() {
        devicePrefs.edit { putBoolean(KEY_SEEN_FAREWELL_2027, true) }
        _state.value = _state.value.copy(hasSeenNewYearFarewell2027 = true)
    }

    // --- Per-Account Social & Likes ---

    fun setSocialLinks(tiktokUrl: String, youtubeUrl: String) {
        val cleanTiktok = tiktokUrl.trim().take(240)
        val cleanYoutube = youtubeUrl.trim().take(240)
        acctPrefs.edit {
            putString(KEY_TIKTOK_URL, cleanTiktok)
            putString(KEY_YOUTUBE_URL, cleanYoutube)
        }
        _state.value = _state.value.copy(
            tiktokUrl = cleanTiktok,
            youtubeUrl = cleanYoutube,
        )
    }

    fun toggleLikedAppId(appId: String): Set<String> {
        val current = _state.value.likedAppIds
        val updated = if (appId in current) current - appId else current + appId
        acctPrefs.edit { putStringSet(KEY_LIKED_APP_IDS, updated) }
        _state.value = _state.value.copy(likedAppIds = updated)
        return updated
    }

    fun toggleFollowUser(userId: String): Boolean {
        val current = _state.value.followingUserIds
        val nowFollowing = userId !in current
        val updated = if (nowFollowing) current + userId else current - userId
        acctPrefs.edit { putStringSet(KEY_FOLLOWING_USER_IDS, updated) }
        _state.value = _state.value.copy(followingUserIds = updated)
        return nowFollowing
    }

    fun toggleLikedPostId(postId: String): Boolean {
        val current = _state.value.likedPostIds
        val nowLiked = postId !in current
        val updated = if (nowLiked) current + postId else current - postId
        acctPrefs.edit { putStringSet(KEY_LIKED_POST_IDS, updated) }
        _state.value = _state.value.copy(likedPostIds = updated)
        return nowLiked
    }

    fun loadLocalPosts(): List<CreatorPost> {
        val raw = acctPrefs.getString(KEY_LOCAL_POSTS_JSON, null) ?: return emptyList()
        return try {
            val arr = org.json.JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val badgesArr = obj.optJSONArray("badges")
                    val badges = buildList {
                        if (badgesArr != null) {
                            for (j in 0 until badgesArr.length()) {
                                add(badgesArr.optString(j))
                            }
                        }
                    }
                    add(
                        CreatorPost(
                            id = obj.optString("id"),
                            authorId = obj.optString("authorId"),
                            authorName = obj.optString("authorName"),
                            authorPhotoBase64 = obj.optString("authorPhotoBase64"),
                            authorBadges = badges,
                            tag = obj.optString("tag", "Update"),
                            text = obj.optString("text"),
                            imageBase64 = obj.optString("imageBase64"),
                            likesCount = obj.optLong("likesCount", 0L),
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveLocalPosts(posts: List<CreatorPost>) {
        val arr = org.json.JSONArray()
        posts.take(40).forEach { post ->
            val obj = org.json.JSONObject().apply {
                put("id", post.id)
                put("authorId", post.authorId)
                put("authorName", post.authorName)
                put("authorPhotoBase64", post.authorPhotoBase64)
                put("badges", org.json.JSONArray(post.authorBadges))
                put("tag", post.tag)
                put("text", post.text)
                put("imageBase64", post.imageBase64)
                put("likesCount", post.likesCount)
                put("createdAtMillis", post.createdAtMillis)
            }
            arr.put(obj)
        }
        acctPrefs.edit { putString(KEY_LOCAL_POSTS_JSON, arr.toString()) }
    }

    // --- Rewards, XP, Coins & Missions (per-account) ---

    fun claimDailyReward(): DailyRewardResult? {
        val today = todayKey()
        val current = _state.value
        if (current.claimedToday) return null

        val lastClaim = acctPrefs.getString(KEY_LAST_CLAIM_DAY, "") ?: ""
        val newStreak = if (lastClaim == yesterdayKey()) current.streakDays + 1 else 1
        val rewardXp = 50 + ((newStreak - 1).coerceAtMost(6) * 25)
        val rewardCoins = 60 + ((newStreak - 1).coerceAtMost(6) * 15)
        val newTotalXp = (current.totalXp + rewardXp).coerceAtLeast(0)
        val newCoins = (current.vexCoins + rewardCoins).coerceAtLeast(0)

        acctPrefs.edit {
            putString(KEY_LAST_CLAIM_DAY, today)
            putInt(KEY_STREAK_DAYS, newStreak)
            putInt(KEY_TOTAL_XP, newTotalXp)
            putInt(KEY_VEX_COINS, newCoins)
            putInt(KEY_LAST_REWARD_XP, rewardXp)
            putInt(KEY_LAST_REWARD_COINS, rewardCoins)
        }

        _state.value = current.copy(
            totalXp = newTotalXp,
            vexCoins = newCoins,
            streakDays = newStreak,
            claimedToday = true,
            lastRewardXp = rewardXp,
            lastRewardCoins = rewardCoins,
        )
        evaluateTopCreatorUnlock()
        return DailyRewardResult(rewardXp, rewardCoins)
    }

    private fun grantBonusAndBadge(
        badge: VexBadge,
        actionXp: Int,
        actionVx: Int,
    ): MissionUnlockResult? {
        val current = _state.value
        val newlyUnlocked = badge.key !in current.unlockedBadgeKeys && badge != VexBadge.FOUNDER_CEO
        val mission = BADGE_MISSIONS.firstOrNull { it.badge == badge }
        val totalXpGain = actionXp + (if (newlyUnlocked) mission?.xpReward ?: 0 else 0)
        val totalVxGain = actionVx + (if (newlyUnlocked) mission?.vxReward ?: 0 else 0)
        val newBadges = if (newlyUnlocked) current.unlockedBadgeKeys + badge.key else current.unlockedBadgeKeys
        val newTotalXp = (current.totalXp + totalXpGain).coerceAtLeast(0)
        val newCoins = (current.vexCoins + totalVxGain).coerceAtLeast(0)

        acctPrefs.edit {
            putInt(KEY_TOTAL_XP, newTotalXp)
            putInt(KEY_VEX_COINS, newCoins)
            putStringSet(KEY_UNLOCKED_BADGES, newBadges)
        }

        _state.value = current.copy(
            totalXp = newTotalXp,
            vexCoins = newCoins,
            unlockedBadgeKeys = newBadges,
        )
        return if (newlyUnlocked) {
            MissionUnlockResult(badge, mission?.xpReward ?: 0, mission?.vxReward ?: 0)
        } else null
    }

    fun evaluateTopCreatorUnlock(): MissionUnlockResult? {
        val current = _state.value
        if (VexBadge.TOP_CREADOR.key in current.unlockedBadgeKeys) return null
        if (current.totalXp >= 300 || current.publishedCompletedCount >= 2) {
            return grantBonusAndBadge(VexBadge.TOP_CREADOR, actionXp = 0, actionVx = 0)
        }
        return null
    }

    fun evaluateVerifiedUnlock(isGoogleSignedIn: Boolean, bio: String): MissionUnlockResult? {
        if (!isGoogleSignedIn || bio.trim().length < 8) return null
        return grantBonusAndBadge(VexBadge.VERIFICADO, actionXp = 0, actionVx = 0)
    }

    fun recordInstallReward(): List<MissionUnlockResult> {
        val nextCount = _state.value.installsCompletedCount + 1
        acctPrefs.edit { putInt(KEY_INSTALLS_COUNT, nextCount) }
        _state.value = _state.value.copy(installsCompletedCount = nextCount)
        val unlocked = mutableListOf<MissionUnlockResult>()
        grantBonusAndBadge(VexBadge.BETA_TESTER, actionXp = 15, actionVx = 10)?.let(unlocked::add)
        evaluateTopCreatorUnlock()?.let(unlocked::add)
        return unlocked
    }

    fun recordPublishReward(): List<MissionUnlockResult> {
        val nextCount = _state.value.publishedCompletedCount + 1
        acctPrefs.edit { putInt(KEY_PUBLISHED_COUNT, nextCount) }
        _state.value = _state.value.copy(publishedCompletedCount = nextCount)
        val unlocked = mutableListOf<MissionUnlockResult>()
        grantBonusAndBadge(VexBadge.CREATOR_APK, actionXp = 30, actionVx = 25)?.let(unlocked::add)
        evaluateTopCreatorUnlock()?.let(unlocked::add)
        return unlocked
    }

    fun recordReviewReward(): List<MissionUnlockResult> {
        val nextCount = _state.value.reviewsCompletedCount + 1
        acctPrefs.edit { putInt(KEY_REVIEWS_COUNT, nextCount) }
        _state.value = _state.value.copy(reviewsCompletedCount = nextCount)
        val unlocked = mutableListOf<MissionUnlockResult>()
        grantBonusAndBadge(VexBadge.AFILIADO, actionXp = 20, actionVx = 15)?.let(unlocked::add)
        evaluateTopCreatorUnlock()?.let(unlocked::add)
        return unlocked
    }

    fun recordStudioBuildReward(): List<MissionUnlockResult> {
        val nextCount = _state.value.studioBuildsCount + 1
        acctPrefs.edit { putInt(KEY_STUDIO_BUILDS_COUNT, nextCount) }
        _state.value = _state.value.copy(studioBuildsCount = nextCount)
        val unlocked = mutableListOf<MissionUnlockResult>()
        grantBonusAndBadge(VexBadge.APK_INNOVATOR, actionXp = 40, actionVx = 30)?.let(unlocked::add)
        evaluateTopCreatorUnlock()?.let(unlocked::add)
        return unlocked
    }

    // --- Cosmetics (strictly per-account) ---

    fun purchaseOrEquipBanner(banner: VexBanner): Boolean {
        val current = _state.value
        if (banner.key in current.ownedBannerKeys) {
            equipBanner(banner.key)
            return true
        }
        if (current.vexCoins < banner.costVx) return false
        val newCoins = current.vexCoins - banner.costVx
        val newOwned = current.ownedBannerKeys + banner.key
        acctPrefs.edit {
            putInt(KEY_VEX_COINS, newCoins)
            putStringSet(KEY_OWNED_BANNERS, newOwned)
            putString(KEY_EQUIPPED_BANNER, banner.key)
        }
        _state.value = current.copy(
            vexCoins = newCoins,
            ownedBannerKeys = newOwned,
            equippedBannerKey = banner.key,
        )
        return true
    }

    fun equipBanner(bannerKey: String) {
        val current = _state.value
        if (bannerKey !in current.ownedBannerKeys) return
        acctPrefs.edit { putString(KEY_EQUIPPED_BANNER, bannerKey) }
        _state.value = current.copy(equippedBannerKey = bannerKey)
    }

    fun purchaseOrEquipEffect(effect: VexAvatarEffect): Boolean {
        val current = _state.value
        if (effect.key in current.ownedEffectKeys) {
            equipEffect(effect.key)
            return true
        }
        if (current.vexCoins < effect.costVx) return false
        val newCoins = current.vexCoins - effect.costVx
        val newOwned = current.ownedEffectKeys + effect.key
        acctPrefs.edit {
            putInt(KEY_VEX_COINS, newCoins)
            putStringSet(KEY_OWNED_EFFECTS, newOwned)
            putString(KEY_EQUIPPED_EFFECT, effect.key)
        }
        _state.value = current.copy(
            vexCoins = newCoins,
            ownedEffectKeys = newOwned,
            equippedEffectKey = effect.key,
        )
        return true
    }

    fun equipEffect(effectKey: String) {
        val current = _state.value
        if (effectKey !in current.ownedEffectKeys) return
        acctPrefs.edit { putString(KEY_EQUIPPED_EFFECT, effectKey) }
        _state.value = current.copy(equippedEffectKey = effectKey)
    }

    fun equipNameplate(nameplate: VexNameplate) {
        val current = _state.value
        val newUnlocked = current.unlockedNameplateKeys + nameplate.key
        acctPrefs.edit {
            putStringSet(KEY_UNLOCKED_NAMEPLATES, newUnlocked)
            putString(KEY_EQUIPPED_NAMEPLATE, nameplate.key)
        }
        _state.value = current.copy(
            unlockedNameplateKeys = newUnlocked,
            equippedNameplateKey = nameplate.key,
        )
    }

    fun equipAvatarFrame(frame: VexAvatarFrame): Boolean {
        val current = _state.value
        if (!current.isFrameUnlocked(frame)) return false
        acctPrefs.edit { putString(KEY_EQUIPPED_AVATAR_FRAME, frame.key) }
        _state.value = current.copy(equippedAvatarFrameKey = frame.key)
        return true
    }

    fun unlockWelcomeGiftIfNeeded(): Boolean {
        val current = _state.value
        if (current.welcomeGiftUnlocked && VexAvatarFrame.SNOWMAN.key in current.unlockedAvatarFrameKeys) {
            return false
        }
        val newFrames = current.unlockedAvatarFrameKeys + VexAvatarFrame.SNOWMAN.key
        acctPrefs.edit {
            putBoolean(KEY_WELCOME_GIFT_UNLOCKED, true)
            putStringSet(KEY_UNLOCKED_FRAMES, newFrames)
        }
        _state.value = current.copy(
            welcomeGiftUnlocked = true,
            unlockedAvatarFrameKeys = newFrames,
        )
        return true
    }

    /**
     * Claims the exclusive limited-edition Fin de Año 2026 gift badge once per account,
     * awarding a celebratory +100 XP and +100 VX bonus on the first claim.
     */
    fun claimNewYear2026Badge(): Boolean {
        val current = _state.value
        val key = VexBadge.FIN_DE_ANO_2026.key
        if (key in current.unlockedBadgeKeys) return false
        val newBadges = current.unlockedBadgeKeys + key
        val newXp = (current.totalXp + 100).coerceAtLeast(0)
        val newCoins = (current.vexCoins + 100).coerceAtLeast(0)
        acctPrefs.edit {
            putStringSet(KEY_UNLOCKED_BADGES, newBadges)
            putInt(KEY_TOTAL_XP, newXp)
            putInt(KEY_VEX_COINS, newCoins)
        }
        _state.value = current.copy(
            unlockedBadgeKeys = newBadges,
            totalXp = newXp,
            vexCoins = newCoins,
        )
        return true
    }

    fun markAvatarPhotoUploaded() {
        acctPrefs.edit { putBoolean(KEY_HAS_UPLOADED_AVATAR_PHOTO, true) }
        _state.value = _state.value.copy(hasUploadedAvatarPhoto = true)
    }

    fun evaluateAvatarFrameUnlocks(
        hasPhoto: Boolean,
        hasBio: Boolean,
        earnedBadgeCount: Int,
    ): List<VexAvatarFrame> {
        val current = _state.value
        val newFrames = current.unlockedAvatarFrameKeys.toMutableSet()
        val newlyUnlocked = mutableListOf<VexAvatarFrame>()

        fun unlock(frame: VexAvatarFrame) {
            if (frame.key !in newFrames) {
                newFrames.add(frame.key)
                newlyUnlocked.add(frame)
            }
        }

        if (current.welcomeGiftUnlocked) unlock(VexAvatarFrame.SNOWMAN)
        if ((hasPhoto || current.hasUploadedAvatarPhoto) && hasBio) unlock(VexAvatarFrame.STAR_ORBIT)
        if (current.reviewsCompletedCount >= 3) unlock(VexAvatarFrame.CRIMSON_STAR)
        if (current.streakDays >= 7) unlock(VexAvatarFrame.THORNS)
        if (current.publishedCompletedCount >= 1 || current.studioBuildsCount >= 1) unlock(VexAvatarFrame.GOTHIC_WINGS)
        if (earnedBadgeCount >= 3 || current.totalXp >= 400) unlock(VexAvatarFrame.DRAGON)

        if (newlyUnlocked.isNotEmpty()) {
            acctPrefs.edit { putStringSet(KEY_UNLOCKED_FRAMES, newFrames) }
            _state.value = current.copy(unlockedAvatarFrameKeys = newFrames)
        }
        return newlyUnlocked
    }

    fun recordPostCreatedReward(isFounderVerified: Boolean = false): List<VexNameplate> {
        val current = _state.value
        val newPosts = current.postsCreatedCount + 1
        val newXp = (current.totalXp + 20).coerceAtLeast(0)
        val newCoins = (current.vexCoins + 15).coerceAtLeast(0)
        acctPrefs.edit {
            putInt(KEY_POSTS_CREATED_COUNT, newPosts)
            putInt(KEY_TOTAL_XP, newXp)
            putInt(KEY_VEX_COINS, newCoins)
        }
        _state.value = current.copy(
            postsCreatedCount = newPosts,
            totalXp = newXp,
            vexCoins = newCoins,
        )
        return evaluateNameplateUnlocks(
            hasSocialLinks = current.tiktokUrl.isNotBlank() || current.youtubeUrl.isNotBlank(),
            isFounderVerified = isFounderVerified,
        )
    }

    fun evaluateNameplateUnlocks(
        hasSocialLinks: Boolean,
        isFounderVerified: Boolean,
    ): List<VexNameplate> {
        val current = _state.value
        val newPlates = current.unlockedNameplateKeys.toMutableSet()
        val newlyUnlocked = mutableListOf<VexNameplate>()

        fun unlock(plate: VexNameplate) {
            if (plate.key !in newPlates) {
                newPlates.add(plate.key)
                newlyUnlocked.add(plate)
            }
        }

        if (current.postsCreatedCount >= 1) unlock(VexNameplate.CYBER_TECH_RED)
        if (current.installsCompletedCount >= 2 || current.totalXp >= 100) unlock(VexNameplate.CYBER_TECH_CYAN)
        if (current.reviewsCompletedCount >= 2 || hasSocialLinks) unlock(VexNameplate.GALAXY)
        if (current.streakDays >= 3 || current.totalXp >= 250) unlock(VexNameplate.BLUE_FIRE)
        if (isFounderVerified) unlock(VexNameplate.FOUNDER_PRISM)

        if (newlyUnlocked.isNotEmpty()) {
            acctPrefs.edit { putStringSet(KEY_UNLOCKED_NAMEPLATES, newPlates) }
            _state.value = current.copy(unlockedNameplateKeys = newPlates)
        }
        return newlyUnlocked
    }

    // --- Exclusive Founder Controls (strictly gated by caller isFounderVerified) ---

    fun unlockFounderShowcaseLocally() {
        val current = _state.value
        val newPlates = current.unlockedNameplateKeys + VexNameplate.FOUNDER_PRISM.key
        val newEffects = current.ownedEffectKeys + VexAvatarEffect.FOUNDER_CROWN.key
        val newBanners = current.ownedBannerKeys + VexBanner.GOLD_THRONE.key
        acctPrefs.edit {
            putStringSet(KEY_UNLOCKED_NAMEPLATES, newPlates)
            putStringSet(KEY_OWNED_EFFECTS, newEffects)
            putStringSet(KEY_OWNED_BANNERS, newBanners)
            putString(KEY_EQUIPPED_NAMEPLATE, VexNameplate.FOUNDER_PRISM.key)
            putString(KEY_EQUIPPED_EFFECT, VexAvatarEffect.FOUNDER_CROWN.key)
            putString(KEY_EQUIPPED_BANNER, VexBanner.GOLD_THRONE.key)
        }
        _state.value = current.copy(
            unlockedNameplateKeys = newPlates,
            ownedEffectKeys = newEffects,
            ownedBannerKeys = newBanners,
            equippedNameplateKey = VexNameplate.FOUNDER_PRISM.key,
            equippedEffectKey = VexAvatarEffect.FOUNDER_CROWN.key,
            equippedBannerKey = VexBanner.GOLD_THRONE.key,
        )
    }

    fun founderSetXpAndCoins(newXp: Int, newCoins: Int? = null) {
        val safeXp = newXp.coerceIn(0, 999_999_999)
        val current = _state.value
        val safeCoins = (newCoins ?: current.vexCoins).coerceIn(0, 999_999_999)
        acctPrefs.edit {
            putInt(KEY_TOTAL_XP, safeXp)
            putInt(KEY_VEX_COINS, safeCoins)
        }
        _state.value = current.copy(
            totalXp = safeXp,
            vexCoins = safeCoins,
        )
    }

    fun founderSetStreak(streakDays: Int) {
        val safeDays = streakDays.coerceIn(0, 10_000)
        val current = _state.value
        acctPrefs.edit {
            putInt(KEY_STREAK_DAYS, safeDays)
            if (safeDays > 0) {
                putString(KEY_LAST_CLAIM_DAY, todayKey())
            }
        }
        _state.value = current.copy(
            streakDays = safeDays,
            claimedToday = if (safeDays > 0) true else current.claimedToday,
        )
    }

    fun founderUnlockAllCosmetics() {
        val current = _state.value
        val allBanners = VexBanner.entries.map { it.key }.toSet()
        val allEffects = VexAvatarEffect.entries.map { it.key }.toSet()
        val allFrames = VexAvatarFrame.allKeys
        val allPlates = VexNameplate.allKeys
        acctPrefs.edit {
            putStringSet(KEY_OWNED_BANNERS, allBanners)
            putStringSet(KEY_OWNED_EFFECTS, allEffects)
            putStringSet(KEY_UNLOCKED_FRAMES, allFrames)
            putStringSet(KEY_UNLOCKED_NAMEPLATES, allPlates)
        }
        _state.value = current.copy(
            ownedBannerKeys = allBanners,
            ownedEffectKeys = allEffects,
            unlockedAvatarFrameKeys = allFrames,
            unlockedNameplateKeys = allPlates,
        )
    }

    fun resetLocalPreferences() {
        acctPrefs.edit { clear() }
        devicePrefs.edit { clear() }
        _state.value = loadState()
    }

    private companion object {
        const val DEVICE_PREFS_NAME = "vexlink_device_prefs"
        const val ACCOUNT_PREFS_PREFIX = "vexlink_acct_"

        fun sanitizeAccountKey(raw: String): String {
            val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            return cleaned.ifBlank { "guest" }.take(64)
        }

        // Device-scoped keys
        const val KEY_COMPACT_FEED = "compact_feed"
        const val KEY_AUTO_OPEN_LINKS = "auto_open_links"
        const val KEY_ENABLE_ANIMATIONS = "enable_animations"
        const val KEY_LOW_END_MODE = "low_end_mode"
        const val KEY_NOTIFICATIONS = "notifications_enabled"
        const val KEY_EDGE_LIGHTS = "edge_lights_enabled"
        const val KEY_SEEN_FAREWELL_2027 = "seen_farewell_2027"

        // Account-scoped keys
        const val KEY_TOTAL_XP = "total_xp"
        const val KEY_VEX_COINS = "vex_coins"
        const val KEY_STREAK_DAYS = "streak_days"
        const val KEY_LAST_CLAIM_DAY = "last_claim_day"
        const val KEY_LAST_REWARD_XP = "last_reward_xp"
        const val KEY_LAST_REWARD_COINS = "last_reward_coins"
        const val KEY_OWNED_BANNERS = "owned_banner_keys"
        const val KEY_OWNED_EFFECTS = "owned_effect_keys"
        const val KEY_UNLOCKED_FRAMES = "unlocked_avatar_frame_keys"
        const val KEY_UNLOCKED_NAMEPLATES = "unlocked_nameplate_keys"
        const val KEY_EQUIPPED_BANNER = "equipped_banner_key"
        const val KEY_EQUIPPED_EFFECT = "equipped_effect_key"
        const val KEY_EQUIPPED_AVATAR_FRAME = "equipped_avatar_frame_key"
        const val KEY_EQUIPPED_NAMEPLATE = "equipped_nameplate_key"
        const val KEY_UNLOCKED_BADGES = "unlocked_badge_keys"
        const val KEY_WELCOME_GIFT_UNLOCKED = "welcome_gift_unlocked"
        const val KEY_HAS_UPLOADED_AVATAR_PHOTO = "has_uploaded_avatar_photo"
        const val KEY_INSTALLS_COUNT = "installs_completed_count"
        const val KEY_PUBLISHED_COUNT = "published_completed_count"
        const val KEY_REVIEWS_COUNT = "reviews_completed_count"
        const val KEY_STUDIO_BUILDS_COUNT = "studio_builds_count"
        const val KEY_POSTS_CREATED_COUNT = "posts_created_count"
        const val KEY_LIKED_APP_IDS = "liked_app_ids"
        const val KEY_FOLLOWING_USER_IDS = "following_user_ids"
        const val KEY_LIKED_POST_IDS = "liked_post_ids"
        const val KEY_LOCAL_POSTS_JSON = "local_posts_json"
        const val KEY_TIKTOK_URL = "tiktok_url"
        const val KEY_YOUTUBE_URL = "youtube_url"
    }
}
