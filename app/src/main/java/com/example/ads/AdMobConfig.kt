package com.example.ads

import com.example.BuildConfig

enum class AdFormat {
    ADAPTIVE_BANNER,
    NATIVE
}

enum class BannerStyle {
    ANCHORED,
    INLINE
}

/**
 * Centralized registry of every eligible ad placement in Home Reset.
 * Placements are chosen strictly around screen structure, content density, and user flow
 * (never inferred from reading history, tool inputs, or personal interests).
 */
enum class AdPlacement(
    val placementName: String,
    val screenName: String,
    val format: AdFormat,
    val bannerStyle: BannerStyle? = null
) {
    HOME_MID_BANNER(
        placementName = "home_mid_inline_banner",
        screenName = "Home — Mid Feed",
        format = AdFormat.ADAPTIVE_BANNER,
        bannerStyle = BannerStyle.INLINE
    ),
    HOME_FEED_NATIVE(
        placementName = "home_feed_native",
        screenName = "Home — End of Feed",
        format = AdFormat.NATIVE
    ),
    CHAPTER_01_MID_BANNER(
        placementName = "chapter_01_mid_inline_banner",
        screenName = "Chapter 01 — Section Break",
        format = AdFormat.ADAPTIVE_BANNER,
        bannerStyle = BannerStyle.INLINE
    ),
    CHAPTER_01_END_NATIVE(
        placementName = "chapter_01_end_native",
        screenName = "Chapter 01 — Ending",
        format = AdFormat.NATIVE
    ),
    CHAPTER_02_MID_BANNER(
        placementName = "chapter_02_mid_inline_banner",
        screenName = "Chapter 02 — Section Break",
        format = AdFormat.ADAPTIVE_BANNER,
        bannerStyle = BannerStyle.INLINE
    ),
    CHAPTER_02_END_NATIVE(
        placementName = "chapter_02_end_native",
        screenName = "Chapter 02 — Ending",
        format = AdFormat.NATIVE
    ),
    CHAPTER_03_MID_BANNER(
        placementName = "chapter_03_mid_inline_banner",
        screenName = "Chapter 03 — Section Break",
        format = AdFormat.ADAPTIVE_BANNER,
        bannerStyle = BannerStyle.INLINE
    ),
    CHAPTER_03_END_NATIVE(
        placementName = "chapter_03_end_native",
        screenName = "Chapter 03 — Ending",
        format = AdFormat.NATIVE
    ),
    CHAPTER_04_MID_BANNER(
        placementName = "chapter_04_mid_inline_banner",
        screenName = "Chapter 04 — Section Break",
        format = AdFormat.ADAPTIVE_BANNER,
        bannerStyle = BannerStyle.INLINE
    ),
    CHAPTER_04_END_NATIVE(
        placementName = "chapter_04_end_native",
        screenName = "Chapter 04 — Ending",
        format = AdFormat.NATIVE
    ),
    CHAPTER_05_MID_BANNER(
        placementName = "chapter_05_mid_inline_banner",
        screenName = "Chapter 05 — Section Break",
        format = AdFormat.ADAPTIVE_BANNER,
        bannerStyle = BannerStyle.INLINE
    ),
    CHAPTER_05_END_NATIVE(
        placementName = "chapter_05_end_native",
        screenName = "Chapter 05 — Ending",
        format = AdFormat.NATIVE
    ),
    CHAPTER_06_END_NATIVE(
        placementName = "chapter_06_end_native",
        screenName = "Chapter 06 — Ending",
        format = AdFormat.NATIVE
    ),
    CHAPTER_07_MID_BANNER(
        placementName = "chapter_07_mid_inline_banner",
        screenName = "Chapter 07 — Section Break",
        format = AdFormat.ADAPTIVE_BANNER,
        bannerStyle = BannerStyle.INLINE
    ),
    CHAPTER_07_END_NATIVE(
        placementName = "chapter_07_end_native",
        screenName = "Chapter 07 — Ending",
        format = AdFormat.NATIVE
    ),
    CHAPTER_08_END_NATIVE(
        placementName = "chapter_08_end_native",
        screenName = "Chapter 08 — Ending",
        format = AdFormat.NATIVE
    ),
    SESSION_SUMMARY_NATIVE(
        placementName = "session_summary_native",
        screenName = "Reset Studio — Session Summary",
        format = AdFormat.NATIVE
    ),
    PROGRESS_JOURNAL_NATIVE(
        placementName = "progress_journal_native",
        screenName = "My Progress — Populated Journal",
        format = AdFormat.NATIVE
    ),
    PROGRESS_BOTTOM_BANNER(
        placementName = "progress_bottom_banner",
        screenName = "My Progress — Bottom Anchored",
        format = AdFormat.ADAPTIVE_BANNER,
        bannerStyle = BannerStyle.ANCHORED
    )
}

object BookChapterPlacements {
    /**
     * Long chapters (3 prose sections: 01, 02, 03, 04, 05, 07) receive an inline banner
     * at the natural break after Section 2. Shorter 2-section chapters (06, 08) omit
     * the mid-chapter ad so editorial prose remains predominant.
     */
    fun midBannerFor(chapterId: Int): AdPlacement? = when (chapterId) {
        1 -> AdPlacement.CHAPTER_01_MID_BANNER
        2 -> AdPlacement.CHAPTER_02_MID_BANNER
        3 -> AdPlacement.CHAPTER_03_MID_BANNER
        4 -> AdPlacement.CHAPTER_04_MID_BANNER
        5 -> AdPlacement.CHAPTER_05_MID_BANNER
        7 -> AdPlacement.CHAPTER_07_MID_BANNER
        else -> null
    }

    fun endNativeFor(chapterId: Int): AdPlacement? = when (chapterId) {
        1 -> AdPlacement.CHAPTER_01_END_NATIVE
        2 -> AdPlacement.CHAPTER_02_END_NATIVE
        3 -> AdPlacement.CHAPTER_03_END_NATIVE
        4 -> AdPlacement.CHAPTER_04_END_NATIVE
        5 -> AdPlacement.CHAPTER_05_END_NATIVE
        6 -> AdPlacement.CHAPTER_06_END_NATIVE
        7 -> AdPlacement.CHAPTER_07_END_NATIVE
        8 -> AdPlacement.CHAPTER_08_END_NATIVE
        else -> null
    }
}

data class PlatformAdIds(
    val appId: String,
    val unitIds: Map<AdPlacement, String>
)

/**
 * Centralized AdMob configuration with strict Test vs Production separation.
 * - Debug and QA builds ALWAYS resolve to Google's official Android sample/demo IDs.
 * - Phase 1 keeps BuildConfig.ADMOB_USE_TEST_ADS = true across both build types.
 * - Both Google demo Native Advanced (image) and Native Video unit IDs are wired in test mode
 *   so QA can verify image and video native creatives through the same MediaView component.
 * - In Phase 2 production mode, any missing, malformed, or accidentally left demo ID
 *   returns null so ads fail closed and never serve misconfigured traffic.
 */
object AdMobConfig {

    const val GOOGLE_TEST_PUBLISHER_PREFIX = "ca-app-pub-3940256099942544"
    const val GOOGLE_TEST_ADAPTIVE_BANNER_UNIT = "ca-app-pub-3940256099942544/9214589741"
    const val GOOGLE_TEST_NATIVE_IMAGE_UNIT = "ca-app-pub-3940256099942544/2247696110"
    const val GOOGLE_TEST_NATIVE_VIDEO_UNIT = "ca-app-pub-3940256099942544/1044960115"

    private val APP_ID_REGEX = Regex("""^ca-app-pub-\d{16}~\d{10}$""")
    private val AD_UNIT_ID_REGEX = Regex("""^ca-app-pub-\d{16}/\d{10}$""")

    /**
     * Official Google Mobile Ads SDK Android sample App ID & demo ad unit IDs.
     * Reference: https://developers.google.com/admob/android/test-ads
     */
    val androidTestIds: PlatformAdIds = PlatformAdIds(
        appId = "ca-app-pub-3940256099942544~3347511713",
        unitIds = mapOf(
            AdPlacement.HOME_MID_BANNER to GOOGLE_TEST_ADAPTIVE_BANNER_UNIT,
            AdPlacement.HOME_FEED_NATIVE to GOOGLE_TEST_NATIVE_IMAGE_UNIT,
            AdPlacement.CHAPTER_01_MID_BANNER to GOOGLE_TEST_ADAPTIVE_BANNER_UNIT,
            AdPlacement.CHAPTER_01_END_NATIVE to GOOGLE_TEST_NATIVE_IMAGE_UNIT,
            AdPlacement.CHAPTER_02_MID_BANNER to GOOGLE_TEST_ADAPTIVE_BANNER_UNIT,
            AdPlacement.CHAPTER_02_END_NATIVE to GOOGLE_TEST_NATIVE_VIDEO_UNIT,
            AdPlacement.CHAPTER_03_MID_BANNER to GOOGLE_TEST_ADAPTIVE_BANNER_UNIT,
            AdPlacement.CHAPTER_03_END_NATIVE to GOOGLE_TEST_NATIVE_IMAGE_UNIT,
            AdPlacement.CHAPTER_04_MID_BANNER to GOOGLE_TEST_ADAPTIVE_BANNER_UNIT,
            AdPlacement.CHAPTER_04_END_NATIVE to GOOGLE_TEST_NATIVE_VIDEO_UNIT,
            AdPlacement.CHAPTER_05_MID_BANNER to GOOGLE_TEST_ADAPTIVE_BANNER_UNIT,
            AdPlacement.CHAPTER_05_END_NATIVE to GOOGLE_TEST_NATIVE_IMAGE_UNIT,
            AdPlacement.CHAPTER_06_END_NATIVE to GOOGLE_TEST_NATIVE_VIDEO_UNIT,
            AdPlacement.CHAPTER_07_MID_BANNER to GOOGLE_TEST_ADAPTIVE_BANNER_UNIT,
            AdPlacement.CHAPTER_07_END_NATIVE to GOOGLE_TEST_NATIVE_IMAGE_UNIT,
            AdPlacement.CHAPTER_08_END_NATIVE to GOOGLE_TEST_NATIVE_VIDEO_UNIT,
            AdPlacement.SESSION_SUMMARY_NATIVE to GOOGLE_TEST_NATIVE_VIDEO_UNIT,
            AdPlacement.PROGRESS_JOURNAL_NATIVE to GOOGLE_TEST_NATIVE_IMAGE_UNIT,
            AdPlacement.PROGRESS_BOTTOM_BANNER to GOOGLE_TEST_ADAPTIVE_BANNER_UNIT
        )
    )

    /**
     * Phase 2 Production Android AdMob IDs (intentionally empty during Phase 1 QA).
     * Populate only after Phase 1 sign-off with real AdMob App ID and Ad Unit IDs.
     */
    val androidProductionIds: PlatformAdIds = PlatformAdIds(
        appId = "",
        unitIds = AdPlacement.entries.associateWith { "" }
    )

    fun isTestMode(
        isDebugBuild: Boolean = BuildConfig.DEBUG,
        forceTestAds: Boolean = BuildConfig.ADMOB_USE_TEST_ADS
    ): Boolean = isDebugBuild || forceTestAds

    fun isValidProductionAppId(appId: String): Boolean {
        val trimmed = appId.trim()
        return APP_ID_REGEX.matches(trimmed) && !trimmed.startsWith(GOOGLE_TEST_PUBLISHER_PREFIX)
    }

    fun isValidProductionUnitId(unitId: String): Boolean {
        val trimmed = unitId.trim()
        return AD_UNIT_ID_REGEX.matches(trimmed) && !trimmed.startsWith(GOOGLE_TEST_PUBLISHER_PREFIX)
    }

    /**
     * Resolves the ad unit ID for [placement] safely.
     * Returns null when production mode is active but the production App ID or Unit ID is missing/invalid.
     */
    fun resolveUnitId(
        placement: AdPlacement,
        isDebugBuild: Boolean = BuildConfig.DEBUG,
        forceTestAds: Boolean = BuildConfig.ADMOB_USE_TEST_ADS,
        productionIds: PlatformAdIds = androidProductionIds
    ): String? {
        if (isTestMode(isDebugBuild = isDebugBuild, forceTestAds = forceTestAds)) {
            return androidTestIds.unitIds[placement]
        }
        if (!isValidProductionAppId(productionIds.appId)) {
            return null
        }
        val candidate = productionIds.unitIds[placement]?.trim().orEmpty()
        if (!isValidProductionUnitId(candidate)) {
            return null
        }
        return candidate
    }

    /**
     * Evaluates whether ad requests are currently permitted.
     * - Production mode: strictly requires UMP consentInfoCanRequestAds == true.
     * - Phase 1 test mode: allows Google demo ads when UMP has no portal config for the sample App ID.
     */
    fun evaluateAdPermission(
        consentInfoCanRequestAds: Boolean,
        isTestMode: Boolean,
        allowTestFallback: Boolean
    ): Boolean = consentInfoCanRequestAds || (isTestMode && allowTestFallback)
}
