package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

class ConsentManager(context: Context) {
    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(context.applicationContext)

    private val isMobileAdsInitializeCalled = AtomicBoolean(false)

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    val canRequestAds: Boolean
        get() = consentInformation.canRequestAds()

    fun gatherConsent(activity: Activity, onConsentGathered: (canRequestAds: Boolean) -> Unit) {
        if (activity.isFinishing || activity.isDestroyed) return

        // If prior consent already permits ads, notify immediately so UI & banners aren't delayed
        if (consentInformation.canRequestAds() && isMobileAdsInitializeCalled.compareAndSet(false, true)) {
            onConsentGathered(true)
        }

        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        try {
            consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                {
                    if (activity.isFinishing || activity.isDestroyed) return@requestConsentInfoUpdate
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(TAG, "UMP consent form error: ${formError.message}")
                        }
                        _isPrivacyOptionsRequired.value =
                            consentInformation.privacyOptionsRequirementStatus ==
                                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                        if (consentInformation.canRequestAds() && isMobileAdsInitializeCalled.compareAndSet(false, true)) {
                            onConsentGathered(true)
                        } else if (!consentInformation.canRequestAds()) {
                            onConsentGathered(false)
                        }
                    }
                },
                { requestError ->
                    Log.w(TAG, "UMP consent info update failed (offline or unconfigured): ${requestError.message}")
                    _isPrivacyOptionsRequired.value =
                        consentInformation.privacyOptionsRequirementStatus ==
                            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    if (consentInformation.canRequestAds() && isMobileAdsInitializeCalled.compareAndSet(false, true)) {
                        onConsentGathered(true)
                    } else {
                        onConsentGathered(consentInformation.canRequestAds())
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "UMP consent check exception: ${t.message}")
            if (isMobileAdsInitializeCalled.compareAndSet(false, true)) {
                onConsentGathered(true)
            }
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onComplete: (String?) -> Unit) {
        if (activity.isFinishing || activity.isDestroyed) return
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            _isPrivacyOptionsRequired.value =
                consentInformation.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
            onComplete(formError?.message)
        }
    }

    companion object {
        private const val TAG = "ConsentManager"
    }
}
