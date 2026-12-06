package com.example.ads

import android.app.Activity
import android.content.ComponentCallbacks2
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.ui.components.AppImageCache
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

sealed interface BannerLoadGate {
    data object Ready : BannerLoadGate
    data class Wait(val delayMs: Long) : BannerLoadGate
    data object OfflineOrNotReady : BannerLoadGate
}

/**
 * Coordinates Google UMP consent, single MobileAds initialization,
 * and a low-RAM-safe bounded NativeAd cache + request queue.
 */
object AdMobManager {

    private const val TAG = "HomeResetAds"
    private const val RETRY_COOLDOWN_MS = 20_000L
    private const val BANNER_MIN_REQUEST_GAP_MS = 2_000L
    private const val MAX_PENDING_NATIVE_QUEUE = 2

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val consentFlowStarted = AtomicBoolean(false)
    private val sdkInitStarted = AtomicBoolean(false)

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    private val cacheLock = Any()
    private val nativeAdOrder = ArrayDeque<AdPlacement>()
    private val nativeAdStore = mutableMapOf<AdPlacement, NativeAd>()
    private val pendingNativeQueue = ArrayDeque<AdPlacement>()
    private val inFlightPlacements = Collections.synchronizedSet(mutableSetOf<AdPlacement>())
    private val lastFailureAtMs = ConcurrentHashMap<AdPlacement, Long>()
    private val lastBannerLoadAtMs = ConcurrentHashMap<AdPlacement, Long>()

    private val _nativeAds = MutableStateFlow<Map<AdPlacement, NativeAd>>(emptyMap())
    val nativeAds: StateFlow<Map<AdPlacement, NativeAd>> = _nativeAds.asStateFlow()

    private val _failedNativePlacements = MutableStateFlow<Set<AdPlacement>>(emptySet())
    val failedNativePlacements: StateFlow<Set<AdPlacement>> = _failedNativePlacements.asStateFlow()

    private val _failedBannerPlacements = MutableStateFlow<Set<AdPlacement>>(emptySet())
    val failedBannerPlacements: StateFlow<Set<AdPlacement>> = _failedBannerPlacements.asStateFlow()

    /**
     * Triggered AFTER Splash completes and Home is already visible.
     * Safe to invoke across Activity recreations; runs UMP check once per app session.
     */
    fun initializeAfterStartup(activity: Activity) {
        val appContext = activity.applicationContext
        val consentInfo = UserMessagingPlatform.getConsentInformation(appContext)
        val inTestMode = AdMobConfig.isTestMode()

        syncConsentFlags(consentInfo, inTestMode = inTestMode, allowTestFallback = false)

        if (consentInfo.canRequestAds() || inTestMode) {
            initializeMobileAdsOnce(appContext)
        }

        if (!consentFlowStarted.compareAndSet(false, true)) {
            return
        }

        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        consentInfo.requestConsentInfoUpdate(
            activity,
            params,
            {
                if (activity.isFinishing || activity.isDestroyed) {
                    consentFlowStarted.set(false)
                    return@requestConsentInfoUpdate
                }
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { loadError ->
                    if (loadError != null) {
                        Log.w(TAG, "UMP form result: ${loadError.message}")
                    }
                    syncConsentFlags(
                        consentInfo = consentInfo,
                        inTestMode = inTestMode,
                        allowTestFallback = inTestMode
                    )
                    if (_canRequestAds.value) {
                        initializeMobileAdsOnce(appContext)
                    }
                }
            },
            { requestError ->
                Log.w(TAG, "UMP update skipped/failed (${requestError.errorCode}): ${requestError.message}")
                syncConsentFlags(
                    consentInfo = consentInfo,
                    inTestMode = inTestMode,
                    allowTestFallback = inTestMode
                )
                if (_canRequestAds.value) {
                    initializeMobileAdsOnce(appContext)
                } else {
                    consentFlowStarted.set(false)
                }
            }
        )
    }

    private fun syncConsentFlags(
        consentInfo: ConsentInformation,
        inTestMode: Boolean,
        allowTestFallback: Boolean
    ) {
        val allowed = AdMobConfig.evaluateAdPermission(
            consentInfoCanRequestAds = consentInfo.canRequestAds(),
            isTestMode = inTestMode,
            allowTestFallback = allowTestFallback
        )
        _canRequestAds.value = allowed
        _isPrivacyOptionsRequired.value =
            consentInfo.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }

    fun showPrivacyOptionsForm(activity: Activity, onComplete: (String?) -> Unit) {
        if (!isNetworkAvailable(activity.applicationContext)) {
            onComplete("Connect to the internet to update ad privacy options.")
            return
        }
        val consentInfo = UserMessagingPlatform.getConsentInformation(activity.applicationContext)
        val inTestMode = AdMobConfig.isTestMode()
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            syncConsentFlags(consentInfo, inTestMode = inTestMode, allowTestFallback = inTestMode)
            if (_canRequestAds.value) {
                initializeMobileAdsOnce(activity.applicationContext)
            } else {
                destroyAllNativeAds()
            }
            onComplete(formError?.message)
        }
    }

    private fun initializeMobileAdsOnce(appContext: Context) {
        if (!sdkInitStarted.compareAndSet(false, true)) return
        scope.launch {
            runCatching {
                val requestConfig = MobileAds.getRequestConfiguration()
                    .toBuilder()
                    .setTagForChildDirectedTreatment(
                        RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE
                    )
                    .setTagForUnderAgeOfConsent(
                        RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_FALSE
                    )
                    .build()
                MobileAds.setRequestConfiguration(requestConfig)

                MobileAds.initialize(appContext) {
                    Log.d(TAG, "MobileAds initialized (testMode=${AdMobConfig.isTestMode()})")
                    _isSdkInitialized.value = true
                }
            }.onFailure { err ->
                Log.w(TAG, "MobileAds init failed: ${err.message}")
                sdkInitStarted.set(false)
            }
        }
    }

    /**
     * Lazily requests a standard NativeAd when its placement approaches visibility and consent/SDK are ready.
     * Supports both image and muted-autoplay video creatives via MediaView, bounds concurrent
     * requests on low-RAM phones with a tiny FIFO queue (so skipped screens never drop),
     * skips offline requests, and throttles retries on failure.
     */
    fun requestNativeAdIfNeeded(context: Context, placement: AdPlacement) {
        if (placement.format != AdFormat.NATIVE) return
        if (!_canRequestAds.value || !_isSdkInitialized.value) return

        val appContext = context.applicationContext
        if (!isNetworkAvailable(appContext)) return

        synchronized(cacheLock) {
            if (nativeAdStore.containsKey(placement)) return
        }

        val lastFail = lastFailureAtMs[placement] ?: 0L
        if (System.currentTimeMillis() - lastFail < RETRY_COOLDOWN_MS) {
            return
        }
        markNativeNotFailed(placement)

        val maxConcurrent = if (AppImageCache.isLowRamDevice(appContext)) 1 else 2
        synchronized(cacheLock) {
            if (inFlightPlacements.contains(placement)) return
            if (inFlightPlacements.size >= maxConcurrent) {
                pendingNativeQueue.remove(placement)
                if (pendingNativeQueue.size >= MAX_PENDING_NATIVE_QUEUE) {
                    pendingNativeQueue.removeFirst()
                }
                pendingNativeQueue.addLast(placement)
                return
            }
            inFlightPlacements.add(placement)
            pendingNativeQueue.remove(placement)
        }

        val unitId = AdMobConfig.resolveUnitId(placement)
        if (unitId == null) {
            synchronized(cacheLock) {
                inFlightPlacements.remove(placement)
            }
            drainNextPendingNative(appContext)
            return
        }

        val videoOptions = VideoOptions.Builder()
            .setStartMuted(true)
            .build()
        val nativeOptions = NativeAdOptions.Builder()
            .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
            .setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_ANY)
            .setVideoOptions(videoOptions)
            .setReturnUrlsForImageAssets(false)
            .setRequestMultipleImages(false)
            .build()

        mainHandler.post {
            runCatching {
                val adLoader = AdLoader.Builder(appContext, unitId)
                    .forNativeAd { loadedAd ->
                        synchronized(cacheLock) {
                            inFlightPlacements.remove(placement)
                        }
                        lastFailureAtMs.remove(placement)
                        markNativeNotFailed(placement)
                        Log.d(TAG, "Native test/ad loaded for ${placement.placementName}")
                        storeBoundedNativeAd(appContext, placement, loadedAd)
                        drainNextPendingNative(appContext)
                    }
                    .withAdListener(object : AdListener() {
                        override fun onAdFailedToLoad(error: LoadAdError) {
                            synchronized(cacheLock) {
                                inFlightPlacements.remove(placement)
                            }
                            lastFailureAtMs[placement] = System.currentTimeMillis()
                            markNativeFailed(placement)
                            Log.w(
                                TAG,
                                "Native load failed (${placement.placementName}) code=${error.code}: ${error.message}"
                            )
                            drainNextPendingNative(appContext)
                        }
                    })
                    .withNativeAdOptions(nativeOptions)
                    .build()

                adLoader.loadAd(AdRequest.Builder().build())
            }.onFailure { err ->
                synchronized(cacheLock) {
                    inFlightPlacements.remove(placement)
                }
                lastFailureAtMs[placement] = System.currentTimeMillis()
                markNativeFailed(placement)
                Log.w(TAG, "Native AdLoader exception: ${err.message}")
                drainNextPendingNative(appContext)
            }
        }
    }

    private fun drainNextPendingNative(appContext: Context) {
        val next = synchronized(cacheLock) {
            if (pendingNativeQueue.isEmpty()) null else pendingNativeQueue.removeFirst()
        } ?: return
        requestNativeAdIfNeeded(appContext, next)
    }

    private fun markNativeFailed(placement: AdPlacement) {
        _failedNativePlacements.value = _failedNativePlacements.value + placement
    }

    private fun markNativeNotFailed(placement: AdPlacement) {
        if (_failedNativePlacements.value.contains(placement)) {
            _failedNativePlacements.value = _failedNativePlacements.value - placement
        }
    }

    /**
     * Evaluates whether a banner slot can load immediately, needs to wait for a rate-limit or
     * failure cooldown, or should collapse because consent/SDK/network are unavailable.
     */
    fun evaluateBannerLoadGate(context: Context, placement: AdPlacement): BannerLoadGate {
        if (!_canRequestAds.value || !_isSdkInitialized.value) return BannerLoadGate.OfflineOrNotReady
        if (!isNetworkAvailable(context.applicationContext)) return BannerLoadGate.OfflineOrNotReady
        val now = System.currentTimeMillis()
        val lastFail = lastFailureAtMs[placement] ?: 0L
        val failRemaining = RETRY_COOLDOWN_MS - (now - lastFail)
        val lastBannerLoad = lastBannerLoadAtMs[placement] ?: 0L
        val gapRemaining = BANNER_MIN_REQUEST_GAP_MS - (now - lastBannerLoad)
        val waitMs = maxOf(failRemaining, gapRemaining)
        return if (waitMs <= 0L) BannerLoadGate.Ready else BannerLoadGate.Wait(waitMs)
    }

    fun recordBannerRequest(placement: AdPlacement) {
        lastBannerLoadAtMs[placement] = System.currentTimeMillis()
    }

    fun markBannerFailed(placement: AdPlacement) {
        lastFailureAtMs[placement] = System.currentTimeMillis()
        _failedBannerPlacements.value = _failedBannerPlacements.value + placement
    }

    fun markBannerLoaded(placement: AdPlacement) {
        lastFailureAtMs.remove(placement)
        if (_failedBannerPlacements.value.contains(placement)) {
            _failedBannerPlacements.value = _failedBannerPlacements.value - placement
        }
    }

    private fun storeBoundedNativeAd(
        appContext: Context,
        placement: AdPlacement,
        nativeAd: NativeAd
    ) {
        val maxEntries = if (AppImageCache.isLowRamDevice(appContext)) 1 else 2
        var toDestroy: List<NativeAd> = emptyList()
        synchronized(cacheLock) {
            val evicted = mutableListOf<NativeAd>()
            nativeAdStore.remove(placement)?.let { evicted.add(it) }
            nativeAdOrder.remove(placement)

            while (nativeAdStore.size >= maxEntries && nativeAdOrder.isNotEmpty()) {
                val oldest = nativeAdOrder.removeFirst()
                nativeAdStore.remove(oldest)?.let { evicted.add(it) }
                lastFailureAtMs.remove(oldest)
            }

            nativeAdStore[placement] = nativeAd
            nativeAdOrder.addLast(placement)
            _nativeAds.value = nativeAdStore.toMap()
            toDestroy = evicted
        }
        toDestroy.forEach { runCatching { it.destroy() } }
    }

    fun releaseNativeAd(placement: AdPlacement) {
        var removed: NativeAd?
        synchronized(cacheLock) {
            pendingNativeQueue.remove(placement)
            removed = nativeAdStore.remove(placement)
            nativeAdOrder.remove(placement)
            lastFailureAtMs.remove(placement)
            _nativeAds.value = nativeAdStore.toMap()
        }
        markNativeNotFailed(placement)
        removed?.let { runCatching { it.destroy() } }
    }

    fun trimMemory(level: Int) {
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            destroyAllNativeAds()
        }
    }

    fun destroyAllNativeAds() {
        val toDestroy: List<NativeAd>
        synchronized(cacheLock) {
            pendingNativeQueue.clear()
            toDestroy = nativeAdStore.values.toList()
            nativeAdStore.clear()
            nativeAdOrder.clear()
            lastFailureAtMs.clear()
            _nativeAds.value = emptyMap()
        }
        _failedNativePlacements.value = emptySet()
        toDestroy.forEach { runCatching { it.destroy() } }
    }

    fun isNetworkAvailable(context: Context): Boolean {
        return runCatching {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE)
                as? ConnectivityManager ?: return false
            val activeNetwork = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }
}
