package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.engagement.EngagementManager
import com.example.ui.engagement.SuggestionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DonationEngagementTest {

    private lateinit var context: Context
    private lateinit var engagementManager: EngagementManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val prefs = context.getSharedPreferences("shelflife_engagement_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        engagementManager = EngagementManager(context)
    }

    @Test
    fun testBannerSatisfactionSafeguard_newUsersNeverSeeDonationBanner() {
        // Brand new user: 0 operations, 1 launch, 0 days
        engagementManager.recordLaunch()
        assertFalse(engagementManager.shouldShowDonationBanner())

        // 3 operations completed, but only 1 launch and fresh install
        engagementManager.recordSuccessfulOperation()
        engagementManager.recordSuccessfulOperation()
        engagementManager.recordSuccessfulOperation()
        assertFalse(engagementManager.shouldShowDonationBanner())
    }

    @Test
    fun testBannerQualifiesWhenSatisfactionCriteriaMet() {
        // Setup: 3 operations, 3 launches, 2+ days since install
        repeat(3) { engagementManager.recordLaunch() }
        repeat(3) { engagementManager.recordSuccessfulOperation() }

        // Artificially age the install timestamp by 3 days
        val prefs = context.getSharedPreferences("shelflife_engagement_prefs", Context.MODE_PRIVATE)
        val threeDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(3)
        prefs.edit().putLong("key_first_install_time", threeDaysAgo).commit()

        assertTrue(engagementManager.shouldShowDonationBanner())
    }

    @Test
    fun testBannerDismissCooldown_silencedFor14Days() {
        repeat(3) { engagementManager.recordLaunch() }
        repeat(3) { engagementManager.recordSuccessfulOperation() }
        val prefs = context.getSharedPreferences("shelflife_engagement_prefs", Context.MODE_PRIVATE)
        val threeDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(3)
        prefs.edit().putLong("key_first_install_time", threeDaysAgo).commit()

        assertTrue(engagementManager.shouldShowDonationBanner())

        // User dismisses banner
        engagementManager.onDismissDonationBanner()
        assertFalse(engagementManager.shouldShowDonationBanner())

        // After 10 days (still within 14-day cooldown), banner remains silenced
        val tenDaysAgoDismiss = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(10)
        prefs.edit().putLong("key_last_donation_banner_dismiss", tenDaysAgoDismiss).commit()
        assertFalse(engagementManager.shouldShowDonationBanner())

        // After 15 days, banner is eligible again
        val fifteenDaysAgoDismiss = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(15)
        prefs.edit().putLong("key_last_donation_banner_dismiss", fifteenDaysAgoDismiss).commit()
        assertTrue(engagementManager.shouldShowDonationBanner())
    }

    @Test
    fun testAutoDonationPromptTriggerAndCooldown() {
        // Needs 7+ successful operations
        repeat(6) { engagementManager.recordSuccessfulOperation() }
        assertFalse(engagementManager.shouldShowAutoDonationPrompt())

        // 7th operation qualifies
        engagementManager.recordSuccessfulOperation()
        assertTrue(engagementManager.shouldShowAutoDonationPrompt())

        // Dismissal triggers 30-day cooldown
        engagementManager.onDismissAutoDonationPrompt()
        assertFalse(engagementManager.shouldShowAutoDonationPrompt())
    }

    @Test
    fun testSupporterStatusPermanentlyDisablesAllDonationPrompts() {
        repeat(10) { engagementManager.recordSuccessfulOperation() }
        repeat(5) { engagementManager.recordLaunch() }
        val prefs = context.getSharedPreferences("shelflife_engagement_prefs", Context.MODE_PRIVATE)
        val fiveDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(5)
        prefs.edit().putLong("key_first_install_time", fiveDaysAgo).commit()

        assertTrue(engagementManager.shouldShowDonationBanner())
        assertTrue(engagementManager.shouldShowAutoDonationPrompt())

        // User donates via Google Play or other channel
        engagementManager.onUserDonated("Food Hero ($9.99)")

        assertTrue(engagementManager.isSupporter())
        assertEquals("Food Hero ($9.99)", engagementManager.getSupporterTier())

        // All donation prompts permanently disabled
        assertFalse(engagementManager.shouldShowDonationBanner())
        assertFalse(engagementManager.shouldShowAutoDonationPrompt())

        // Also verify SuggestionType.DONATE is never returned in checkNextAutoSuggestion
        val suggestion = engagementManager.checkNextAutoSuggestion(currentVersion = "1.0", isAppStart = false)
        assertFalse(suggestion == SuggestionType.DONATE)
    }

    @Test
    fun testMilestoneAchievementTriggers() {
        // Milestone triggers: 5, 10, 25, 50
        assertNull(engagementManager.recordSuccessfulOperation()) // 1
        assertNull(engagementManager.recordSuccessfulOperation()) // 2
        assertNull(engagementManager.recordSuccessfulOperation()) // 3
        assertNull(engagementManager.recordSuccessfulOperation()) // 4

        val milestone5 = engagementManager.recordSuccessfulOperation() // 5
        assertEquals(5, milestone5)
        engagementManager.onMilestoneCelebrated(5)

        // Subsequent operations before next milestone return null
        assertNull(engagementManager.recordSuccessfulOperation()) // 6
        assertNull(engagementManager.recordSuccessfulOperation()) // 7
        assertNull(engagementManager.recordSuccessfulOperation()) // 8
        assertNull(engagementManager.recordSuccessfulOperation()) // 9

        val milestone10 = engagementManager.recordSuccessfulOperation() // 10
        assertEquals(10, milestone10)
        engagementManager.onMilestoneCelebrated(10)

        // Operations up to 24 return null
        repeat(14) { assertNull(engagementManager.recordSuccessfulOperation()) } // 11..24

        val milestone25 = engagementManager.recordSuccessfulOperation() // 25
        assertEquals(25, milestone25)
    }
}
