package com.example.ads

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.LocalHomeResetColors
import com.google.android.gms.ads.nativead.AdChoicesView
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAdView
import kotlin.math.roundToInt

/**
 * Renders a visually distinct standard AdMob Native Ad card bound to Google's official [NativeAdView]
 * and [MediaView], supporting both image and video creatives at their natural aspect ratio.
 *
 * - Loads lazily only when [canLoad] is true, [placement] approaches visibility, and consent/SDK are ready.
 * - Enforces Google's >= 120dp minimum media dimension for Native Video while clamping height on
 *   landscape screens so attribution, AdChoices, headline, media controls, and CTA stay visible.
 * - Binds [MediaView.setMediaContent] and [NativeAdView.setNativeAd] only when the NativeAd instance
 *   changes, preventing playing video ads from restarting during unrelated recompositions.
 * - Collapses placeholders immediately on offline, no-fill, or error states.
 */
@Composable
fun NativeAdSlot(
    placement: AdPlacement,
    modifier: Modifier = Modifier,
    availableHeight: Dp = 700.dp,
    canLoad: Boolean = true,
    releaseOnDispose: Boolean = false,
    reserveSpaceWhileLoading: Boolean = false
) {
    if (placement.format != AdFormat.NATIVE) return

    val context = LocalContext.current
    val activity = context as? Activity
    val canRequestAds by AdMobManager.canRequestAds.collectAsStateWithLifecycle()
    val isSdkInitialized by AdMobManager.isSdkInitialized.collectAsStateWithLifecycle()
    val nativeAds by AdMobManager.nativeAds.collectAsStateWithLifecycle()
    val failedPlacements by AdMobManager.failedNativePlacements.collectAsStateWithLifecycle()

    LaunchedEffect(placement, canLoad, canRequestAds, isSdkInitialized) {
        if (canLoad && canRequestAds && isSdkInitialized) {
            AdMobManager.requestNativeAdIfNeeded(context, placement)
        }
    }

    if (releaseOnDispose) {
        DisposableEffect(placement) {
            onDispose {
                if (activity?.isChangingConfigurations != true) {
                    AdMobManager.releaseNativeAd(placement)
                }
            }
        }
    }

    val ext = LocalHomeResetColors.current
    val nativeAd = nativeAds[placement]
    if (nativeAd == null) {
        val isFailed = placement in failedPlacements
        if (
            reserveSpaceWhileLoading &&
            !isFailed &&
            canLoad &&
            canRequestAds &&
            isSdkInitialized &&
            AdMobManager.isNetworkAvailable(context)
        ) {
            val placeholderHeight = if (availableHeight < 460.dp) 168.dp else 220.dp
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .height(placeholderHeight)
                    .testTag("native_ad_placeholder_${placement.placementName}"),
                shape = RoundedCornerShape(12.dp),
                color = ext.linenSurface,
                border = BorderStroke(1.dp, ext.terracotta.copy(alpha = 0.18f)),
                tonalElevation = 0.dp
            ) {
                Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    Text(
                        text = "SPONSORED",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedInk.copy(alpha = 0.7f)
                    )
                }
            }
        }
        return
    }

    val headlineColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val mutedColor = ext.mutedInk.toArgb()
    val accentColor = ext.terracotta.toArgb()
    val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val availableCardWidthDp = maxWidth.value.coerceAtLeast(200f)
        val mediaMaxWidthDp = (availableCardWidthDp - 32f).coerceAtLeast(124f)
        val isShortViewport = availableHeight < 460.dp

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("native_ad_slot_${placement.placementName}"),
            shape = RoundedCornerShape(12.dp),
            color = ext.linenSurface,
            border = BorderStroke(1.dp, ext.terracotta.copy(alpha = 0.28f)),
            tonalElevation = 0.dp
        ) {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { ctx ->
                    val container = android.widget.FrameLayout(ctx)
                    LayoutInflater.from(ctx).inflate(
                        R.layout.view_native_ad_card,
                        container,
                        false
                    ) as NativeAdView
                },
                update = { adView ->
                    val badgeView = adView.findViewById<TextView>(R.id.ad_attribution_badge)
                    val sponsoredView = adView.findViewById<TextView>(R.id.ad_sponsored_label)
                    val adChoicesView = adView.findViewById<AdChoicesView>(R.id.ad_choices_view)
                    val mediaView = adView.findViewById<MediaView>(R.id.ad_media)
                    val iconView = adView.findViewById<ImageView>(R.id.ad_app_icon)
                    val headlineView = adView.findViewById<TextView>(R.id.ad_headline)
                    val advertiserView = adView.findViewById<TextView>(R.id.ad_advertiser)
                    val bodyView = adView.findViewById<TextView>(R.id.ad_body)
                    val ctaView = adView.findViewById<Button>(R.id.ad_call_to_action)

                    badgeView.setTextColor(accentColor)
                    badgeView.background = GradientDrawable().apply {
                        cornerRadius = with(density) { 4.dp.toPx() }
                        setColor(Color.argb(34, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)))
                        setStroke(
                            with(density) { 1.dp.toPx().roundToInt().coerceAtLeast(1) },
                            Color.argb(90, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                        )
                    }
                    sponsoredView.setTextColor(mutedColor)
                    headlineView.setTextColor(headlineColor)
                    advertiserView.setTextColor(mutedColor)
                    bodyView.setTextColor(mutedColor)
                    ctaView.setTextColor(primaryColor)
                    ctaView.background = GradientDrawable().apply {
                        cornerRadius = with(density) { 8.dp.toPx() }
                        setColor(Color.argb(28, Color.red(primaryColor), Color.green(primaryColor), Color.blue(primaryColor)))
                        setStroke(
                            with(density) { 1.dp.toPx().roundToInt().coerceAtLeast(1) },
                            Color.argb(136, Color.red(primaryColor), Color.green(primaryColor), Color.blue(primaryColor))
                        )
                    }

                    val mediaContent = nativeAd.mediaContent
                    val hasVisualMedia = mediaContent != null && (
                        mediaContent.hasVideoContent() ||
                            mediaContent.mainImage != null ||
                            nativeAd.images.isNotEmpty() ||
                            mediaContent.aspectRatio > 0.1f
                        )

                    if (hasVisualMedia) {
                        val rawRatio = mediaContent.aspectRatio.takeIf { it > 0.1f } ?: (16f / 9f)
                        val clampedRatio = rawRatio.coerceIn(0.6f, 2.2f)
                        val minMediaDp = 124f // Strictly >= 120dp minimum required for Native Video
                        val maxMediaHeightDp = if (isShortViewport) 144f else 220f

                        var targetHDp = mediaMaxWidthDp / clampedRatio
                        var targetWDp = mediaMaxWidthDp

                        if (targetHDp > maxMediaHeightDp) {
                            targetHDp = maxMediaHeightDp
                            targetWDp = (targetHDp * clampedRatio).coerceIn(minMediaDp, mediaMaxWidthDp)
                        } else if (targetHDp < minMediaDp) {
                            targetHDp = minMediaDp
                        }

                        val targetWPx = with(density) { targetWDp.dp.toPx().roundToInt() }
                        val targetHPx = with(density) { targetHDp.dp.toPx().roundToInt() }
                        val lp = (mediaView.layoutParams as? LinearLayout.LayoutParams)
                            ?: LinearLayout.LayoutParams(targetWPx, targetHPx)
                        if (lp.width != targetWPx || lp.height != targetHPx || lp.gravity != Gravity.CENTER_HORIZONTAL) {
                            lp.width = targetWPx
                            lp.height = targetHPx
                            lp.gravity = Gravity.CENTER_HORIZONTAL
                            mediaView.layoutParams = lp
                        }
                        mediaView.setImageScaleType(ImageView.ScaleType.FIT_CENTER)
                        mediaView.visibility = View.VISIBLE
                    } else {
                        mediaView.visibility = View.GONE
                    }

                    // Bind NativeAd assets & MediaContent only when the NativeAd instance changes
                    // so playing videos never reset/stutter on unrelated Compose recompositions.
                    if (adView.tag !== nativeAd) {
                        adView.adChoicesView = adChoicesView
                        adView.mediaView = mediaView
                        adView.headlineView = headlineView
                        adView.advertiserView = advertiserView
                        adView.bodyView = bodyView
                        adView.iconView = iconView
                        adView.callToActionView = ctaView

                        if (hasVisualMedia) {
                            mediaView.mediaContent = mediaContent
                        }

                        headlineView.text = nativeAd.headline.orEmpty()

                        val advertiser = nativeAd.advertiser
                        if (!advertiser.isNullOrBlank()) {
                            advertiserView.text = advertiser
                            advertiserView.visibility = View.VISIBLE
                        } else {
                            advertiserView.visibility = View.GONE
                        }

                        val body = nativeAd.body
                        if (!body.isNullOrBlank()) {
                            bodyView.text = body
                            bodyView.visibility = View.VISIBLE
                        } else {
                            bodyView.visibility = View.GONE
                        }

                        val iconDrawable = nativeAd.icon?.drawable
                        if (iconDrawable != null) {
                            iconView.setImageDrawable(iconDrawable)
                            iconView.visibility = View.VISIBLE
                        } else {
                            iconView.setImageDrawable(null)
                            iconView.visibility = View.GONE
                        }

                        val ctaText = nativeAd.callToAction
                        if (!ctaText.isNullOrBlank()) {
                            ctaView.text = ctaText
                            ctaView.visibility = View.VISIBLE
                        } else {
                            ctaView.visibility = View.GONE
                        }

                        adView.tag = nativeAd
                        adView.setNativeAd(nativeAd)
                    }
                }
            )
        }
    }
}
