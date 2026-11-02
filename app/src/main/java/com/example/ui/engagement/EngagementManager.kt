package com.example.ui.engagement

import android.content.Context
import android.content.SharedPreferences
import java.util.concurrent.TimeUnit

/**
 * Snapshot of app usage and engagement metrics collected locally.
 */
data class AppUsageStats(
    val launchCount: Int,
    val rescuedCount: Int,
    val itemsAddedCount: Int,
    val recipesCookedCount: Int,
    val daysSinceInstall: Int,
    val hasRated: Boolean,
    val hasShared: Boolean,
    val neverRate: Boolean,
    val ratingDismissCount: Int,
    val shareDismissCount: Int,
    val updateDismissCount: Int,
    val lastDismissedUpdateVersion: String?,
    val isSupporter: Boolean = false,
    val supporterTier: String? = null,
    val operationsCount: Int = 0
)

/**
 * Types of auto popup suggestions evaluated by [EngagementManager].
 */
enum class SuggestionType {
    NONE,
    UPDATE,
    RATE,
    SHARE,
    DONATE
}

/**
 * Manages app usage metrics and intelligently orchestrates auto popup suggestions
 * (Update, Rate, and Share) so they appear at optimal milestones without annoying the user.
 */
class EngagementManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("shelflife_engagement_prefs", Context.MODE_PRIVATE)

    // In-memory guard: strictly at most ONE auto popup suggestion per app session/process
    @Volatile
    private var sessionPromptShown: Boolean = false

    companion object {
        // App Usage Keys
        private const val KEY_FIRST_INSTALL_TIME = "key_first_install_time"
        private const val KEY_LAUNCH_COUNT = "key_launch_count"
        private const val KEY_RESCUED_COUNT = "key_rescued_count"
        private const val KEY_ITEMS_ADDED_COUNT = "key_items_added_count"
        private const val KEY_RECIPES_COOKED_COUNT = "key_recipes_cooked_count"

        // Global Anti-Nagging Guard
        private const val KEY_LAST_ANY_POPUP_TIMESTAMP = "key_last_any_popup_timestamp"

        // Rating Keys
        private const val KEY_LAST_RATING_PROMPT = "key_last_rating_prompt"
        private const val KEY_HAS_RATED = "key_has_rated"
        private const val KEY_RATING_DISMISS_COUNT = "key_rating_dismiss_count"
        private const val KEY_NEVER_RATE = "key_never_rate"

        // Share Keys
        private const val KEY_LAST_SHARE_PROMPT = "key_last_share_prompt"
        private const val KEY_HAS_SHARED = "key_has_shared"
        private const val KEY_SHARE_DISMISS_COUNT = "key_share_dismiss_count"

        // Update Keys
        private const val KEY_LAST_UPDATE_PROMPT = "key_last_update_prompt"
        private const val KEY_UPDATE_DISMISS_COUNT = "key_update_dismiss_count"
        private const val KEY_DISMISSED_UPDATE_VERSION = "key_dismissed_update_version"
        private const val KEY_LATEST_AVAILABLE_VERSION = "key_latest_available_version"

        // Donation & Supporter Keys
        private const val KEY_IS_SUPPORTER = "key_is_supporter"
        private const val KEY_SUPPORTER_TIER = "key_supporter_tier"
        private const val KEY_OPERATIONS_COUNT = "key_operations_count"
        private const val KEY_LAST_DONATION_POPUP = "key_last_donation_popup"
        private const val KEY_LAST_DONATION_BANNER_DISMISS = "key_last_donation_banner_dismiss"
        private const val KEY_LAST_MILESTONE_CELEBRATED = "key_last_milestone_celebrated"

        // Strict Anti-Nagging Cooldowns & Limits (Never bother users repeatedly)
        val GLOBAL_COOLDOWN_MS = TimeUnit.DAYS.toMillis(7)       // At least 7 days between ANY auto popup
        val COOLDOWN_DAYS_RATING = TimeUnit.DAYS.toMillis(14)    // 14 days between rating prompts
        val COOLDOWN_DAYS_SHARE = TimeUnit.DAYS.toMillis(14)     // 14 days between share prompts
        val COOLDOWN_DAYS_UPDATE = TimeUnit.DAYS.toMillis(7)     // 7 days between update prompts
        val COOLDOWN_DONATION_BANNER_MS = TimeUnit.DAYS.toMillis(14) // 14 days banner dismissal cooldown
        val COOLDOWN_DONATION_POPUP_MS = TimeUnit.DAYS.toMillis(30)  // 30 days between auto donation popups

        const val MAX_RATING_DISMISSALS = 2                      // Respect user intent: stop after 2 dismissals
        const val MAX_SHARE_DISMISSALS = 2
        const val MAX_UPDATE_DISMISSALS = 3
        const val MIN_LAUNCHES_BEFORE_AUTO_POPUP = 2

        const val MIN_OPERATIONS_FOR_BANNER = 3
        const val MIN_LAUNCHES_FOR_BANNER = 3
        const val MIN_DAYS_FOR_BANNER = 2
        const val MIN_OPERATIONS_FOR_AUTO_POPUP = 7
    }

    // ==========================================
    // Usage Tracking
    // ==========================================

    fun recordLaunch() {
        val now = System.currentTimeMillis()
        if (prefs.getLong(KEY_FIRST_INSTALL_TIME, 0L) == 0L) {
            prefs.edit().putLong(KEY_FIRST_INSTALL_TIME, now).apply()
        }
        val current = prefs.getInt(KEY_LAUNCH_COUNT, 0)
        prefs.edit().putInt(KEY_LAUNCH_COUNT, current + 1).apply()
    }

    fun recordRescuedItem() {
        val current = prefs.getInt(KEY_RESCUED_COUNT, 0)
        prefs.edit().putInt(KEY_RESCUED_COUNT, current + 1).apply()
    }

    fun recordItemAdded() {
        val current = prefs.getInt(KEY_ITEMS_ADDED_COUNT, 0)
        prefs.edit().putInt(KEY_ITEMS_ADDED_COUNT, current + 1).apply()
    }

    fun recordRecipeCooked() {
        val current = prefs.getInt(KEY_RECIPES_COOKED_COUNT, 0)
        prefs.edit().putInt(KEY_RECIPES_COOKED_COUNT, current + 1).apply()
        recordSuccessfulOperation()
    }

    fun recordSuccessfulOperation(): Int? {
        val current = prefs.getInt(KEY_OPERATIONS_COUNT, 0) + 1
        prefs.edit().putInt(KEY_OPERATIONS_COUNT, current).apply()

        // Check celebratory milestones: 5, 10, 25, 50 operations
        val lastMilestone = prefs.getInt(KEY_LAST_MILESTONE_CELEBRATED, 0)
        val milestone = when {
            current >= 50 && lastMilestone < 50 -> 50
            current >= 25 && lastMilestone < 25 -> 25
            current >= 10 && lastMilestone < 10 -> 10
            current >= 5 && lastMilestone < 5 -> 5
            else -> null
        }
        return milestone
    }

    fun onMilestoneCelebrated(milestone: Int) {
        prefs.edit().putInt(KEY_LAST_MILESTONE_CELEBRATED, milestone).apply()
    }

    /**
     * Inspect usage metrics collected so far.
     */
    fun getUsageStats(): AppUsageStats {
        val firstInstall = prefs.getLong(KEY_FIRST_INSTALL_TIME, System.currentTimeMillis())
        val days = ((System.currentTimeMillis() - firstInstall) / TimeUnit.DAYS.toMillis(1)).toInt().coerceAtLeast(0)
        return AppUsageStats(
            launchCount = prefs.getInt(KEY_LAUNCH_COUNT, 0),
            rescuedCount = prefs.getInt(KEY_RESCUED_COUNT, 0),
            itemsAddedCount = prefs.getInt(KEY_ITEMS_ADDED_COUNT, 0),
            recipesCookedCount = prefs.getInt(KEY_RECIPES_COOKED_COUNT, 0),
            daysSinceInstall = days,
            hasRated = prefs.getBoolean(KEY_HAS_RATED, false),
            hasShared = prefs.getBoolean(KEY_HAS_SHARED, false),
            neverRate = prefs.getBoolean(KEY_NEVER_RATE, false),
            ratingDismissCount = prefs.getInt(KEY_RATING_DISMISS_COUNT, 0),
            shareDismissCount = prefs.getInt(KEY_SHARE_DISMISS_COUNT, 0),
            updateDismissCount = prefs.getInt(KEY_UPDATE_DISMISS_COUNT, 0),
            lastDismissedUpdateVersion = prefs.getString(KEY_DISMISSED_UPDATE_VERSION, null),
            isSupporter = prefs.getBoolean(KEY_IS_SUPPORTER, false),
            supporterTier = prefs.getString(KEY_SUPPORTER_TIER, null),
            operationsCount = prefs.getInt(KEY_OPERATIONS_COUNT, 0)
        )
    }

    // ==========================================
    // Smart Timing & Optimization Engine
    // ==========================================

    /**
     * Evaluates whether an auto popup suggestion is qualified right now.
     * Enforces:
     * 1. At most 1 suggestion per app session.
     * 2. Global cooldown between ANY suggestion (at least 7 days).
     * 3. NEVER interrupt users with Rate, Share, or Donation on app launch/startup.
     * 4. Priority order: Update -> Rate -> Share -> Donate.
     */
    fun checkNextAutoSuggestion(
        currentVersion: String,
        latestVersion: String? = getLatestAvailableVersion(),
        isAppStart: Boolean = false
    ): SuggestionType {
        // Rule 1: Never interrupt more than once in the same session
        if (sessionPromptShown) return SuggestionType.NONE

        // Rule 2: Don't bother users on their initial exploratory launches
        val launches = prefs.getInt(KEY_LAUNCH_COUNT, 0)
        if (launches < MIN_LAUNCHES_BEFORE_AUTO_POPUP) return SuggestionType.NONE

        // Rule 3: Enforce global cooldown across all auto popups (7 days)
        val lastAnyPopup = prefs.getLong(KEY_LAST_ANY_POPUP_TIMESTAMP, 0L)
        val now = System.currentTimeMillis()
        if (now - lastAnyPopup < GLOBAL_COOLDOWN_MS) return SuggestionType.NONE

        // Priority 1: Check for App Update
        if (!latestVersion.isNullOrBlank() && shouldShowUpdatePrompt(currentVersion, latestVersion, isManual = false)) {
            return SuggestionType.UPDATE
        }

        // Rule 4: NEVER show Rate App, Share App, or Donation on app launch/cold start!
        // These are strictly reserved for joyful milestone moments (e.g. after rescuing an item)
        if (isAppStart) {
            return SuggestionType.NONE
        }

        // Priority 2: Check for Rating suggestion (positive sentiment moment)
        if (shouldShowRatingPrompt(isManual = false)) {
            return SuggestionType.RATE
        }

        // Priority 3: Check for Share suggestion (community impact milestone)
        if (shouldShowSharePrompt(isManual = false)) {
            return SuggestionType.SHARE
        }

        // Priority 4: Check for Support / Donation suggestion
        if (shouldShowAutoDonationPrompt(isAppStart = false)) {
            return SuggestionType.DONATE
        }

        return SuggestionType.NONE
    }

    /**
     * Mark that a suggestion was displayed to the user.
     * Locks the session guard and updates the global cooldown timer.
     */
    fun markSuggestionShown(type: SuggestionType, targetVersion: String? = null) {
        sessionPromptShown = true
        val now = System.currentTimeMillis()
        val editor = prefs.edit().putLong(KEY_LAST_ANY_POPUP_TIMESTAMP, now)

        when (type) {
            SuggestionType.UPDATE -> {
                editor.putLong(KEY_LAST_UPDATE_PROMPT, now)
            }
            SuggestionType.RATE -> {
                editor.putLong(KEY_LAST_RATING_PROMPT, now)
            }
            SuggestionType.SHARE -> {
                editor.putLong(KEY_LAST_SHARE_PROMPT, now)
            }
            SuggestionType.DONATE -> {
                editor.putLong(KEY_LAST_DONATION_POPUP, now)
            }
            SuggestionType.NONE -> Unit
        }
        editor.apply()
    }

    // ==========================================
    // Donation & Supporter Logic
    // ==========================================

    fun isSupporter(): Boolean = prefs.getBoolean(KEY_IS_SUPPORTER, false)

    fun getSupporterTier(): String? = prefs.getString(KEY_SUPPORTER_TIER, null)

    fun onUserDonated(tierName: String) {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putBoolean(KEY_IS_SUPPORTER, true)
            .putString(KEY_SUPPORTER_TIER, tierName)
            .putLong(KEY_LAST_DONATION_POPUP, now)
            .putLong(KEY_LAST_ANY_POPUP_TIMESTAMP, now)
            .apply()
    }

    fun shouldShowDonationBanner(): Boolean {
        if (isSupporter()) return false
        val days = getUsageStats().daysSinceInstall
        val launches = prefs.getInt(KEY_LAUNCH_COUNT, 0)
        val operations = prefs.getInt(KEY_OPERATIONS_COUNT, 0)

        if (days < MIN_DAYS_FOR_BANNER || launches < MIN_LAUNCHES_FOR_BANNER || operations < MIN_OPERATIONS_FOR_BANNER) {
            return false
        }

        val lastDismiss = prefs.getLong(KEY_LAST_DONATION_BANNER_DISMISS, 0L)
        val now = System.currentTimeMillis()
        if (now - lastDismiss < COOLDOWN_DONATION_BANNER_MS) {
            return false
        }

        return true
    }

    fun onDismissDonationBanner() {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putLong(KEY_LAST_DONATION_BANNER_DISMISS, now)
            .apply()
    }

    fun shouldShowAutoDonationPrompt(isAppStart: Boolean = false): Boolean {
        if (isAppStart) return false
        if (isSupporter()) return false
        val operations = prefs.getInt(KEY_OPERATIONS_COUNT, 0)
        if (operations < MIN_OPERATIONS_FOR_AUTO_POPUP) return false

        val lastPrompt = prefs.getLong(KEY_LAST_DONATION_POPUP, 0L)
        val now = System.currentTimeMillis()
        if (now - lastPrompt < COOLDOWN_DONATION_POPUP_MS) return false

        return true
    }

    fun onDismissAutoDonationPrompt() {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putLong(KEY_LAST_DONATION_POPUP, now)
            .putLong(KEY_LAST_ANY_POPUP_TIMESTAMP, now)
            .apply()
    }

    // ==========================================
    // Specific Suggestion Criteria
    // ==========================================

    /**
     * Evaluates rating prompt eligibility.
     */
    fun shouldShowRatingPrompt(isManual: Boolean = false): Boolean {
        if (prefs.getBoolean(KEY_HAS_RATED, false)) return false
        if (prefs.getBoolean(KEY_NEVER_RATE, false)) return false

        val dismissCount = prefs.getInt(KEY_RATING_DISMISS_COUNT, 0)
        if (dismissCount >= MAX_RATING_DISMISSALS) return false

        if (!isManual) {
            val launches = prefs.getInt(KEY_LAUNCH_COUNT, 0)
            val rescued = prefs.getInt(KEY_RESCUED_COUNT, 0)
            val added = prefs.getInt(KEY_ITEMS_ADDED_COUNT, 0)

            // Value threshold: user has rescued >= 2 items, added >= 5 items, or launched >= 4 times
            val hasMetValueThreshold = rescued >= 2 || added >= 5 || launches >= 4
            if (!hasMetValueThreshold) return false

            val lastPrompt = prefs.getLong(KEY_LAST_RATING_PROMPT, 0L)
            val now = System.currentTimeMillis()
            if (now - lastPrompt < COOLDOWN_DAYS_RATING) return false
        }

        return true
    }

    fun markRatingPromptShown() {
        markSuggestionShown(SuggestionType.RATE)
    }

    fun onUserRated() {
        prefs.edit().putBoolean(KEY_HAS_RATED, true).apply()
    }

    fun onUserDismissedRating(neverAskAgain: Boolean) {
        val dismissCount = prefs.getInt(KEY_RATING_DISMISS_COUNT, 0)
        val now = System.currentTimeMillis()
        prefs.edit()
            .putInt(KEY_RATING_DISMISS_COUNT, dismissCount + 1)
            .putBoolean(KEY_NEVER_RATE, neverAskAgain)
            .putLong(KEY_LAST_RATING_PROMPT, now)
            .putLong(KEY_LAST_ANY_POPUP_TIMESTAMP, now)
            .apply()
    }

    /**
     * Evaluates share prompt eligibility.
     */
    fun shouldShowSharePrompt(isManual: Boolean = false): Boolean {
        if (prefs.getBoolean(KEY_HAS_SHARED, false)) return false

        val dismissCount = prefs.getInt(KEY_SHARE_DISMISS_COUNT, 0)
        if (dismissCount >= MAX_SHARE_DISMISSALS) return false

        if (!isManual) {
            val rescued = prefs.getInt(KEY_RESCUED_COUNT, 0)
            val launches = prefs.getInt(KEY_LAUNCH_COUNT, 0)

            // Impact milestone: user rescued >= 4 items, or rescued >= 2 with >= 6 launches
            val hasMetMilestone = rescued >= 4 || (rescued >= 2 && launches >= 6)
            if (!hasMetMilestone) return false

            val lastPrompt = prefs.getLong(KEY_LAST_SHARE_PROMPT, 0L)
            val now = System.currentTimeMillis()
            if (now - lastPrompt < COOLDOWN_DAYS_SHARE) return false
        }

        return true
    }

    fun markSharePromptShown() {
        markSuggestionShown(SuggestionType.SHARE)
    }

    fun onUserShared() {
        prefs.edit().putBoolean(KEY_HAS_SHARED, true).apply()
    }

    fun onUserDismissedShare() {
        val dismissCount = prefs.getInt(KEY_SHARE_DISMISS_COUNT, 0)
        val now = System.currentTimeMillis()
        prefs.edit()
            .putInt(KEY_SHARE_DISMISS_COUNT, dismissCount + 1)
            .putLong(KEY_LAST_SHARE_PROMPT, now)
            .putLong(KEY_LAST_ANY_POPUP_TIMESTAMP, now)
            .apply()
    }

    /**
     * Evaluates update prompt eligibility.
     */
    fun shouldShowUpdatePrompt(
        currentVersion: String,
        latestVersion: String,
        isManual: Boolean = false
    ): Boolean {
        if (latestVersion.isBlank()) return false
        if (!isNewerVersion(currentVersion, latestVersion)) return false

        if (!isManual) {
            // If the user already dismissed this specific version, do not nag them again for it
            val dismissedVersion = prefs.getString(KEY_DISMISSED_UPDATE_VERSION, null)
            if (dismissedVersion == latestVersion) return false

            val dismissCount = prefs.getInt(KEY_UPDATE_DISMISS_COUNT, 0)
            if (dismissCount >= MAX_UPDATE_DISMISSALS) return false

            val lastPrompt = prefs.getLong(KEY_LAST_UPDATE_PROMPT, 0L)
            val now = System.currentTimeMillis()
            if (now - lastPrompt < COOLDOWN_DAYS_UPDATE) return false
        }

        return true
    }

    fun onUserDismissedUpdate(latestVersion: String) {
        val dismissCount = prefs.getInt(KEY_UPDATE_DISMISS_COUNT, 0)
        val now = System.currentTimeMillis()
        prefs.edit()
            .putString(KEY_DISMISSED_UPDATE_VERSION, latestVersion)
            .putInt(KEY_UPDATE_DISMISS_COUNT, dismissCount + 1)
            .putLong(KEY_LAST_UPDATE_PROMPT, now)
            .putLong(KEY_LAST_ANY_POPUP_TIMESTAMP, now)
            .apply()
    }

    fun onUserUpdated(latestVersion: String) {
        prefs.edit()
            .putString(KEY_DISMISSED_UPDATE_VERSION, latestVersion)
            .putLong(KEY_LAST_UPDATE_PROMPT, System.currentTimeMillis())
            .apply()
    }

    // ==========================================
    // Remote Version Configuration & Helpers
    // ==========================================

    fun getLatestAvailableVersion(): String? {
        return prefs.getString(KEY_LATEST_AVAILABLE_VERSION, null)
    }

    fun setLatestAvailableVersion(version: String?) {
        prefs.edit().putString(KEY_LATEST_AVAILABLE_VERSION, version).apply()
    }

    fun resetSessionPrompt() {
        sessionPromptShown = false
    }

    /**
     * Compares semantic version strings (e.g., "1.1" > "1.0", "1.0.1" > "1.0").
     */
    fun isNewerVersion(current: String, latest: String): Boolean {
        try {
            val currParts = current.split(".").mapNotNull { it.trim().toIntOrNull() }
            val latestParts = latest.split(".").mapNotNull { it.trim().toIntOrNull() }
            if (currParts.isEmpty() || latestParts.isEmpty()) {
                return current != latest
            }
            val maxLen = maxOf(currParts.size, latestParts.size)
            for (i in 0 until maxLen) {
                val c = currParts.getOrElse(i) { 0 }
                val l = latestParts.getOrElse(i) { 0 }
                if (l > c) return true
                if (l < c) return false
            }
            return false
        } catch (_: Exception) {
            return current != latest
        }
    }
}
