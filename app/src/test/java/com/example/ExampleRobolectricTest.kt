package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ads.AdConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Block Puzzle Pro", appName)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `ad config preserves production admob ids`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val config = AdConfig.load(context)
    assertEquals("ca-app-pub-2640031743175864~3164383529", config.appId)
    assertEquals("ca-app-pub-2640031743175864/7003876989", config.bannerAdUnitId)
    assertEquals("ca-app-pub-2640031743175864/3958590444", config.interstitialAdUnitId)
    assertEquals("ca-app-pub-2640031743175864/9775536670", config.rewardedAdUnitId)
    assertFalse(config.isTestMode)
  }
}
