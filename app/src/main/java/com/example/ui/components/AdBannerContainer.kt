package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.AdManager
import com.example.ui.theme.LocalGameTheme
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@SuppressLint("MissingPermission")
private fun isNetworkAvailable(context: Context): Boolean {
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
        false
    }
}

/**
 * Dedicated anchored adaptive banner container that reserves clean bottom space,
 * waits for MobileAds SDK initialization so it never blocks the UI thread,
 * and never overlaps interactive game controls.
 */
@Composable
fun AdBannerContainer(
    adManager: AdManager,
    modifier: Modifier = Modifier,
    includeNavBarPadding: Boolean = true
) {
    val context = LocalContext.current
    val theme = LocalGameTheme.current
    val online = remember { isNetworkAvailable(context) }
    val isSdkReady by adManager.isSdkInitialized.collectAsStateWithLifecycle()
    val canShowAds by adManager.canShowAds.collectAsStateWithLifecycle()

    if (!online || !isSdkReady || !canShowAds) return

    var adLoaded by remember { mutableStateOf(false) }
    var adFailed by remember { mutableStateOf(false) }

    if (adFailed) return

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .then(if (includeNavBarPadding) Modifier.navigationBarsPadding() else Modifier)
            .background(theme.bgTop.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        val widthDp = maxWidth.value.toInt().coerceAtLeast(320)
        val adSize = remember(widthDp) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
        }
        val heightDp = adSize.getHeightInPixels(context) / context.resources.displayMetrics.density

        val adView = remember(adSize) {
            runCatching {
                AdView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    isFocusable = false
                    isFocusableInTouchMode = false
                    setAdSize(adSize)
                    adUnitId = adManager.config.bannerAdUnitId
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            adLoaded = true
                            adFailed = false
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            adLoaded = false
                            adFailed = true
                        }
                    }
                    loadAd(adManager.buildAdRequest())
                }
            }.getOrNull()
        }

        if (adView == null) return@BoxWithConstraints

        DisposableEffect(adView) {
            onDispose {
                runCatching { adView.destroy() }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.coerceAtLeast(50f).dp),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { adView },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
