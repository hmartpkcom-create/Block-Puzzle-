package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

enum class RewardedAdPurpose {
    EXTRA_LIFE,
    UNDO_MOVE,
    SHUFFLE_BLOCKS,
    DOUBLE_DAILY_COINS,
    BONUS_COINS,
    UNLOCK_THEME
}

class AdManager(context: Context) {
    private val appContext = context.applicationContext
    val config: AdUnitConfig = AdConfig.load(appContext)
    val consentManager = ConsentManager(appContext)

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private var isInitialized = false
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private val isShowingFullscreen = AtomicBoolean(false)

    // Interstitial frequency cap state:
    // Never show on app launch; require >= 2 completed games and >= 90s cooldown between interstitials
    private var completedGamesSinceLastInterstitial = 0
    private var lastInterstitialShownTimeMs = 0L
    private var rewardedWatchedInCurrentSessionRound = false

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _isRewardedAdReady = MutableStateFlow(false)
    val isRewardedAdReady: StateFlow<Boolean> = _isRewardedAdReady.asStateFlow()

    private val _canShowAds = MutableStateFlow(false)
    val canShowAds: StateFlow<Boolean> = _canShowAds.asStateFlow()

    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    fun initializeWithConsent(activity: Activity) {
        consentManager.gatherConsent(activity) { canRequest ->
            _canShowAds.value = canRequest
            if (canRequest) {
                initializeSdkIfNeeded()
            }
        }
    }

    private fun initializeSdkIfNeeded() {
        if (isInitialized) return
        isInitialized = true

        scope.launch {
            try {
                if (config.isTestMode || BuildConfig.DEBUG) {
                    val requestConfig = RequestConfiguration.Builder()
                        .setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
                        .build()
                    MobileAds.setRequestConfiguration(requestConfig)
                }

                MobileAds.initialize(appContext) {
                    Log.d(TAG, "Google Mobile Ads SDK initialized (testMode=${config.isTestMode})")
                    scope.launch {
                        withContext(Dispatchers.Main) {
                            _isSdkInitialized.value = true
                            preloadInterstitial()
                            preloadRewarded()
                        }
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "MobileAds initialization skipped/failed: ${t.message}")
            }
        }
    }

    fun buildAdRequest(): AdRequest = AdRequest.Builder().build()

    fun preloadInterstitial() {
        if (!isInitialized || !consentManager.canRequestAds) return
        if (interstitialAd != null || isLoadingInterstitial) return

        isLoadingInterstitial = true
        InterstitialAd.load(
            appContext,
            config.interstitialAdUnitId,
            buildAdRequest(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    isLoadingInterstitial = false
                    interstitialAd = ad
                    Log.d(TAG, "Interstitial ad preloaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingInterstitial = false
                    interstitialAd = null
                    Log.w(TAG, "Interstitial failed to load: ${error.message}")
                }
            }
        )
    }

    fun preloadRewarded() {
        if (!isInitialized || !consentManager.canRequestAds) return
        if (rewardedAd != null || isLoadingRewarded) return

        isLoadingRewarded = true
        RewardedAd.load(
            appContext,
            config.rewardedAdUnitId,
            buildAdRequest(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoadingRewarded = false
                    rewardedAd = ad
                    _isRewardedAdReady.value = true
                    Log.d(TAG, "Rewarded ad preloaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingRewarded = false
                    rewardedAd = null
                    _isRewardedAdReady.value = false
                    Log.w(TAG, "Rewarded ad failed to load: ${error.message}")
                }
            }
        )
    }

    /**
     * Shows an interstitial at natural game-over transitions only, obeying strict frequency caps.
     */
    fun maybeShowInterstitialAfterGame(activity: Activity?, onFinished: () -> Unit) {
        completedGamesSinceLastInterstitial++
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onFinished()
            return
        }
        if (rewardedWatchedInCurrentSessionRound) {
            // Respect user's time: do not show an interstitial right after they watched a rewarded ad
            rewardedWatchedInCurrentSessionRound = false
            onFinished()
            return
        }
        val now = System.currentTimeMillis()
        val elapsedSinceLast = now - lastInterstitialShownTimeMs
        val capSatisfied = completedGamesSinceLastInterstitial >= INTERSTITIAL_MIN_GAMES &&
            (lastInterstitialShownTimeMs == 0L || elapsedSinceLast >= INTERSTITIAL_COOLDOWN_MS)

        val ad = interstitialAd
        if (!capSatisfied || ad == null || !isShowingFullscreen.compareAndSet(false, true)) {
            if (ad == null) preloadInterstitial()
            onFinished()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowingFullscreen.set(false)
                lastInterstitialShownTimeMs = System.currentTimeMillis()
                completedGamesSinceLastInterstitial = 0
                preloadInterstitial()
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                isShowingFullscreen.set(false)
                preloadInterstitial()
                onFinished()
            }
        }
        ad.show(activity)
    }

    /**
     * Displays an optional Rewarded Video Ad.
     * Reward is ONLY granted when Google Mobile Ads SDK invokes OnUserEarnedRewardListener,
     * and guarded against duplicate callbacks for the same ad impression.
     */
    fun showRewardedAd(
        activity: Activity?,
        purpose: RewardedAdPurpose,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit,
        onDismissedWithoutReward: () -> Unit = {}
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onUnavailable()
            return
        }

        val ad = rewardedAd
        if (ad == null) {
            _isRewardedAdReady.value = false
            preloadRewarded()
            onUnavailable()
            return
        }

        if (!isShowingFullscreen.compareAndSet(false, true)) {
            onUnavailable()
            return
        }

        // Strict single-reward guard for this impression
        val rewardGrantedForThisAd = AtomicBoolean(false)

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedAdReady.value = false
                isShowingFullscreen.set(false)
                preloadRewarded()
                if (!rewardGrantedForThisAd.get()) {
                    onDismissedWithoutReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Rewarded ad failed to show ($purpose): ${adError.message}")
                rewardedAd = null
                _isRewardedAdReady.value = false
                isShowingFullscreen.set(false)
                preloadRewarded()
                onUnavailable()
            }
        }

        ad.show(activity) { _ ->
            if (rewardGrantedForThisAd.compareAndSet(false, true)) {
                rewardedWatchedInCurrentSessionRound = true
                Log.d(TAG, "Rewarded ad earned reward for $purpose")
                onRewardEarned()
            }
        }
    }

    companion object {
        private const val TAG = "AdManager"
        private const val INTERSTITIAL_MIN_GAMES = 2
        private const val INTERSTITIAL_COOLDOWN_MS = 90_000L
    }
}
