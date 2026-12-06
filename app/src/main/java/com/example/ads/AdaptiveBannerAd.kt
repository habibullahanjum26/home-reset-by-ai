package com.example.ads

import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.LocalHomeResetColors
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import kotlinx.coroutines.delay

/**
 * Screen-scoped holder for an [AdView] so inline banners inside a [LazyColumn] survive
 * vertical scrolling (re-attaching cleanly without destroying/reloading on scroll) while
 * still releasing WebView memory the instant the parent screen or chapter exits composition.
 */
@Stable
class AdaptiveBannerController internal constructor(
    val placement: AdPlacement,
    val style: BannerStyle,
    val adWidthDp: Int,
    val adSize: AdSize,
    val reservedHeightDp: Dp
) {
    var requestedVisibility by mutableStateOf(false)
        internal set
    var settledReady by mutableStateOf(false)
        internal set
    var isLoaded by mutableStateOf(false)
        internal set
    var failedToLoad by mutableStateOf(false)
        internal set
    var waitingForCooldown by mutableStateOf(false)
        internal set
    internal var resumeTick by mutableStateOf(0)

    internal var adView: AdView? = null

    fun getOrCreateAdView(context: Context, unitId: String): AdView {
        adView?.let { existing ->
            (existing.parent as? ViewGroup)?.removeView(existing)
            return existing
        }
        AdMobManager.recordBannerRequest(placement)
        val created = AdView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            adUnitId = unitId
            setAdSize(this@AdaptiveBannerController.adSize)
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    Log.d("HomeResetAds", "${style.name} Banner loaded (${placement.placementName})")
                    AdMobManager.markBannerLoaded(placement)
                    isLoaded = true
                    failedToLoad = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(
                        "HomeResetAds",
                        "${style.name} Banner failed (${placement.placementName}) code=${error.code}: ${error.message}"
                    )
                    AdMobManager.markBannerFailed(placement)
                    isLoaded = false
                    failedToLoad = true
                }
            }
            loadAd(AdRequest.Builder().build())
        }
        adView = created
        return created
    }

    internal fun destroy() {
        adView?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
            runCatching { view.destroy() }
        }
        adView = null
    }
}

/**
 * Remembers and manages the lifecycle of an [AdaptiveBannerController] at screen/page scope.
 * Returns null when the viewport is ineligible (too narrow or too short for safe separation).
 */
@Composable
fun rememberAdaptiveBannerController(
    placement: AdPlacement,
    availableWidth: Dp,
    availableHeight: Dp,
    canLoad: Boolean = true
): AdaptiveBannerController? {
    if (placement.format != AdFormat.ADAPTIVE_BANNER) return null
    val style = placement.bannerStyle ?: BannerStyle.ANCHORED

    val minHeightRequired = if (style == BannerStyle.ANCHORED) 460.dp else 300.dp
    if (availableHeight < minHeightRequired || availableWidth < 300.dp) return null

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val canRequestAds by AdMobManager.canRequestAds.collectAsStateWithLifecycle()
    val isSdkInitialized by AdMobManager.isSdkInitialized.collectAsStateWithLifecycle()
    val unitId = remember(placement) { AdMobConfig.resolveUnitId(placement) } ?: return null

    val adWidthDp = when (style) {
        BannerStyle.ANCHORED -> availableWidth.value.toInt().coerceIn(300, 728)
        BannerStyle.INLINE -> availableWidth.value.toInt().coerceIn(300, 680)
    }
    val maxInlineHeightDp = if (availableHeight < 460.dp) 140 else 250

    val adSize = remember(style, adWidthDp, maxInlineHeightDp, context) {
        when (style) {
            BannerStyle.ANCHORED ->
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp)
            BannerStyle.INLINE ->
                AdSize.getInlineAdaptiveBannerAdSize(adWidthDp, maxInlineHeightDp)
        }
    }

    val reservedHeightDp = remember(style, adSize) {
        when (style) {
            BannerStyle.ANCHORED -> adSize.height.coerceAtLeast(50).dp
            BannerStyle.INLINE -> 96.dp
        }
    }

    val controller = remember(placement, unitId, adWidthDp, style, maxInlineHeightDp) {
        AdaptiveBannerController(
            placement = placement,
            style = style,
            adWidthDp = adWidthDp,
            adSize = adSize,
            reservedHeightDp = reservedHeightDp
        )
    }

    LaunchedEffect(
        controller,
        controller.requestedVisibility,
        controller.resumeTick,
        canLoad,
        canRequestAds,
        isSdkInitialized
    ) {
        if (!controller.settledReady &&
            !controller.failedToLoad &&
            controller.requestedVisibility &&
            canLoad &&
            canRequestAds &&
            isSdkInitialized
        ) {
            delay(300L)
            while (true) {
                when (val gate = AdMobManager.evaluateBannerLoadGate(context, placement)) {
                    BannerLoadGate.Ready -> {
                        controller.waitingForCooldown = false
                        controller.settledReady = true
                        break
                    }
                    is BannerLoadGate.Wait -> {
                        controller.waitingForCooldown = gate.delayMs > 2_500L
                        delay(gate.delayMs)
                    }
                    BannerLoadGate.OfflineOrNotReady -> {
                        controller.waitingForCooldown = false
                        break
                    }
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    controller.adView?.let { runCatching { it.resume() } }
                    if (!controller.settledReady && !controller.failedToLoad) {
                        controller.resumeTick++
                    }
                }
                Lifecycle.Event.ON_PAUSE -> controller.adView?.let { runCatching { it.pause() } }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.destroy()
        }
    }

    return controller
}

/**
 * Renders either an Anchored or Inline Adaptive Banner backed by [controller] (or creates one if omitted).
 * - Inline banners render the [AdView] at exact [availableWidth] (no horizontal padding clipping).
 * - Preserves loaded [AdView]s across LazyColumn vertical scroll recycling when hoisted via [controller].
 * - Collapses cleanly to 0.dp when offline, unconsented, or on no-fill/error.
 */
@Composable
fun AdaptiveBannerSlot(
    placement: AdPlacement,
    availableWidth: Dp,
    availableHeight: Dp,
    modifier: Modifier = Modifier,
    canLoad: Boolean = true,
    controller: AdaptiveBannerController? = null
) {
    val resolvedController = controller ?: rememberAdaptiveBannerController(
        placement = placement,
        availableWidth = availableWidth,
        availableHeight = availableHeight,
        canLoad = canLoad
    ) ?: return

    val context = LocalContext.current
    val ext = LocalHomeResetColors.current
    val canRequestAds by AdMobManager.canRequestAds.collectAsStateWithLifecycle()
    val isSdkInitialized by AdMobManager.isSdkInitialized.collectAsStateWithLifecycle()
    if (!canRequestAds || !isSdkInitialized) return

    val unitId = remember(placement) { AdMobConfig.resolveUnitId(placement) } ?: return

    // Notify screen-scoped controller only once this slot actually enters LazyColumn visibility/prefetch
    LaunchedEffect(resolvedController) {
        resolvedController.requestedVisibility = true
    }

    if (resolvedController.failedToLoad) return

    if (!resolvedController.settledReady) {
        if (!resolvedController.waitingForCooldown &&
            AdMobManager.isNetworkAvailable(context) &&
            canLoad
        ) {
            BannerLoadingSpacer(
                style = resolvedController.style,
                height = resolvedController.reservedHeightDp,
                modifier = modifier
            )
        }
        return
    }

    if (resolvedController.style == BannerStyle.ANCHORED) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(ext.linenSurface)
                .then(
                    if (resolvedController.isLoaded) {
                        Modifier.testTag("adaptive_banner_slot_${placement.placementName}")
                    } else {
                        Modifier
                    }
                )
        ) {
            HorizontalDivider(thickness = 1.dp, color = ext.hairline)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = resolvedController.reservedHeightDp)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx -> resolvedController.getOrCreateAdView(ctx, unitId) },
                    modifier = Modifier
                        .width(resolvedController.adWidthDp.dp)
                        .wrapContentHeight()
                )
            }
        }
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .then(
                    if (resolvedController.isLoaded) {
                        Modifier.testTag("inline_banner_slot_${placement.placementName}")
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(12.dp),
            color = ext.linenSurface,
            border = BorderStroke(1.dp, ext.terracotta.copy(alpha = 0.22f)),
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp)
            ) {
                Text(
                    text = "ADVERTISEMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedInk,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(
                            min = if (resolvedController.isLoaded) 0.dp else resolvedController.reservedHeightDp
                        )
                        .padding(top = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx -> resolvedController.getOrCreateAdView(ctx, unitId) },
                        modifier = Modifier
                            .width(resolvedController.adWidthDp.dp)
                            .wrapContentHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerLoadingSpacer(
    style: BannerStyle,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val ext = LocalHomeResetColors.current
    if (style == BannerStyle.ANCHORED) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(ext.linenSurface)
        ) {
            HorizontalDivider(thickness = 1.dp, color = ext.hairline)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = height)
                    .padding(vertical = 6.dp)
            )
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = ext.linenSurface,
            border = BorderStroke(1.dp, ext.terracotta.copy(alpha = 0.14f)),
            tonalElevation = 0.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = height)
                    .padding(12.dp),
                contentAlignment = Alignment.TopStart
            ) {
                Text(
                    text = "ADVERTISEMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedInk.copy(alpha = 0.6f)
                )
            }
        }
    }
}
