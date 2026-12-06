package com.example

import com.example.ads.AdFormat
import com.example.ads.AdMobConfig
import com.example.ads.AdPlacement
import com.example.ads.BannerStyle
import com.example.ads.BookChapterPlacements
import com.example.ads.PlatformAdIds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdMobConfigTest {

    @Test
    fun debugBuildsAlwaysResolveOfficialGoogleTestIds() {
        val fakeProd = PlatformAdIds(
            appId = "ca-app-pub-1234567890123456~1234567890",
            unitIds = AdPlacement.entries.associateWithIndexed { index ->
                "ca-app-pub-1234567890123456/${1000000000L + index}"
            }
        )

        AdPlacement.entries.forEach { placement ->
            val resolved = AdMobConfig.resolveUnitId(
                placement = placement,
                isDebugBuild = true,
                forceTestAds = false,
                productionIds = fakeProd
            )
            assertNotNull("Debug build must resolve test unit ID for $placement", resolved)
            assertTrue(
                "Debug build must always use Google test publisher ID",
                resolved!!.startsWith(AdMobConfig.GOOGLE_TEST_PUBLISHER_PREFIX)
            )
            assertEquals(AdMobConfig.androidTestIds.unitIds[placement], resolved)
        }
    }

    @Test
    fun phaseOneTestIdsCoverBothFormatsAndNativeImageAndVideoUnits() {
        // Exactly two ad formats: ADAPTIVE_BANNER and NATIVE
        assertEquals(
            setOf(AdFormat.ADAPTIVE_BANNER, AdFormat.NATIVE),
            AdPlacement.entries.map { it.format }.toSet()
        )

        // All Adaptive Banners (both Inline and Anchored) use Google's adaptive banner demo unit
        AdPlacement.entries.filter { it.format == AdFormat.ADAPTIVE_BANNER }.forEach { banner ->
            assertNotNull(banner.bannerStyle)
            assertEquals(
                AdMobConfig.GOOGLE_TEST_ADAPTIVE_BANNER_UNIT,
                AdMobConfig.androidTestIds.unitIds[banner]
            )
        }
        assertEquals(BannerStyle.INLINE, AdPlacement.HOME_MID_BANNER.bannerStyle)
        assertEquals(BannerStyle.ANCHORED, AdPlacement.PROGRESS_BOTTOM_BANNER.bannerStyle)

        // Native slots cover both Native Image and Native Video Google demo units
        val nativeTestUnits = AdPlacement.entries
            .filter { it.format == AdFormat.NATIVE }
            .mapNotNull { AdMobConfig.androidTestIds.unitIds[it] }
            .toSet()
        assertTrue(nativeTestUnits.contains(AdMobConfig.GOOGLE_TEST_NATIVE_IMAGE_UNIT))
        assertTrue(nativeTestUnits.contains(AdMobConfig.GOOGLE_TEST_NATIVE_VIDEO_UNIT))
        assertEquals(
            AdMobConfig.GOOGLE_TEST_NATIVE_IMAGE_UNIT,
            AdMobConfig.androidTestIds.unitIds[AdPlacement.HOME_FEED_NATIVE]
        )
        assertEquals(
            AdMobConfig.GOOGLE_TEST_NATIVE_VIDEO_UNIT,
            AdMobConfig.androidTestIds.unitIds[AdPlacement.SESSION_SUMMARY_NATIVE]
        )
    }

    @Test
    fun chapterPlacementsEvaluateEachChapterByLength() {
        // Longer 3-section chapters get both mid-chapter inline banner and chapter-ending native
        listOf(1, 2, 3, 4, 5, 7).forEach { id ->
            assertNotNull("Chapter $id should have mid banner", BookChapterPlacements.midBannerFor(id))
            assertNotNull("Chapter $id should have end native", BookChapterPlacements.endNativeFor(id))
        }
        // Shorter 2-section chapters (06, 08) omit mid-chapter ad while keeping separated ending native
        listOf(6, 8).forEach { id ->
            assertNull("Chapter $id should exclude mid banner", BookChapterPlacements.midBannerFor(id))
            assertNotNull("Chapter $id should have end native", BookChapterPlacements.endNativeFor(id))
        }
    }

    @Test
    fun missingOrDemoProductionIdsFailClosedAndReturnNull() {
        // Phase 1 default empty production IDs must fail closed in non-test mode
        AdPlacement.entries.forEach { placement ->
            val resolved = AdMobConfig.resolveUnitId(
                placement = placement,
                isDebugBuild = false,
                forceTestAds = false,
                productionIds = AdMobConfig.androidProductionIds
            )
            assertNull("Missing production IDs must never fall back to live or test traffic", resolved)
        }

        // Accidentally pasting Google's demo IDs into production config must also fail closed
        AdPlacement.entries.forEach { placement ->
            val resolved = AdMobConfig.resolveUnitId(
                placement = placement,
                isDebugBuild = false,
                forceTestAds = false,
                productionIds = AdMobConfig.androidTestIds
            )
            assertNull("Demo IDs must be rejected in production mode", resolved)
        }
    }

    @Test
    fun validProductionIdsResolveOnlyWhenProductionModeIsActive() {
        val validProd = PlatformAdIds(
            appId = "ca-app-pub-1234567890123456~1234567890",
            unitIds = AdPlacement.entries.associateWithIndexed { index ->
                "ca-app-pub-1234567890123456/${2000000000L + index}"
            }
        )

        assertFalse(AdMobConfig.isTestMode(isDebugBuild = false, forceTestAds = false))
        AdPlacement.entries.forEachIndexed { index, placement ->
            assertEquals(
                "ca-app-pub-1234567890123456/${2000000000L + index}",
                AdMobConfig.resolveUnitId(
                    placement = placement,
                    isDebugBuild = false,
                    forceTestAds = false,
                    productionIds = validProd
                )
            )
        }
    }

    @Test
    fun consentEvaluationAllowsSampleTestFallbackOnlyInTestMode() {
        assertTrue(
            AdMobConfig.evaluateAdPermission(
                consentInfoCanRequestAds = false,
                isTestMode = true,
                allowTestFallback = true
            )
        )
        assertFalse(
            AdMobConfig.evaluateAdPermission(
                consentInfoCanRequestAds = false,
                isTestMode = false,
                allowTestFallback = true
            )
        )
        assertTrue(
            AdMobConfig.evaluateAdPermission(
                consentInfoCanRequestAds = true,
                isTestMode = false,
                allowTestFallback = false
            )
        )
    }

    private fun <K, V> Iterable<K>.associateWithIndexed(transform: (Int) -> V): Map<K, V> {
        val map = LinkedHashMap<K, V>()
        forEachIndexed { index, key -> map[key] = transform(index) }
        return map
    }
}
