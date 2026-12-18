package com.example.ads

import android.content.Context
import com.example.R

/**
 * Centralized AdMob configuration loaded from res/values/strings.xml.
 * Falls back to Google's official test IDs only if string resources are blank.
 */
data class AdUnitConfig(
    val appId: String,
    val bannerAdUnitId: String,
    val interstitialAdUnitId: String,
    val rewardedAdUnitId: String,
    val isTestMode: Boolean = true
)

object AdConfig {
    // Google-provided official test IDs (fallback defaults)
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"
    const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

    fun load(context: Context): AdUnitConfig {
        val appId = context.getString(R.string.admob_app_id).ifBlank { TEST_APP_ID }
        val banner = context.getString(R.string.admob_banner_id).ifBlank { TEST_BANNER_ID }
        val interstitial = context.getString(R.string.admob_interstitial_id).ifBlank { TEST_INTERSTITIAL_ID }
        val rewarded = context.getString(R.string.admob_rewarded_id).ifBlank { TEST_REWARDED_ID }
        val testMode = appId == TEST_APP_ID || banner == TEST_BANNER_ID
        return AdUnitConfig(
            appId = appId,
            bannerAdUnitId = banner,
            interstitialAdUnitId = interstitial,
            rewardedAdUnitId = rewarded,
            isTestMode = testMode
        )
    }
}
