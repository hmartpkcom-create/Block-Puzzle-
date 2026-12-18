# Block Puzzle Pro — AdMob, Play Store & Signed Release Guide

## 1. Google AdMob Production Configuration
`app/src/main/res/values/strings.xml` is configured with your **production Google AdMob App ID and Ad Unit IDs** (`ca-app-pub-2640031743175864~3164383529`):
- **Banner:** `ca-app-pub-2640031743175864/7003876989`
- **Interstitial:** `ca-app-pub-2640031743175864/3958590444`
- **Rewarded:** `ca-app-pub-2640031743175864/9775536670`

`AdConfig.load(context)` reads these IDs directly (`isTestMode = false`), while `AdManager` automatically registers `AdRequest.DEVICE_ID_EMULATOR` when `BuildConfig.DEBUG` is true to protect your account during local debug builds.

---

## 2. Consent Management (UMP) & `app-ads.txt`
- **Google UMP SDK** is integrated in `ConsentManager.kt` and runs at launch before MobileAds initialization.
- In AdMob Console > **Privacy & messaging**, create and publish a European regulations (GDPR) & US state regulations message linked to your app.
- **app-ads.txt**: Host an `app-ads.txt` file at the root of your developer website (listed in Google Play Console Store Listing):
  ```
  google.com, pub-XXXXXXXXXXXXXXXX, DIRECT, f08c47fec0942fa0
  ```
  (Replace `pub-XXXXXXXXXXXXXXXX` with your AdMob Publisher ID from AdMob > Settings > Account Information.)

---

## 3. Google Play Data Safety & Content Rating
- **Permissions**: Only `INTERNET`, `ACCESS_NETWORK_STATE`, and `VIBRATE` (all install-time normal permissions).
- **Local Storage**: Scores, coins, themes, and daily challenges are stored locally on-device (Room + DataStore).
- **Data Safety Disclosure**: Declare that your app uses the **Google Mobile Ads SDK**, which may collect Device/Other IDs, App Interactions, and Crash/Diagnostics for Advertising & Analytics. No personal account, email, location, or photos are collected.
- **Content Rating**: Suitable for **Everyone / PEGI 3**.
- **Virtual Economy Disclosure**: Coins are strictly in-game items with zero real-world monetary value.

---

## 4. Generating a Signed APK & Android App Bundle (`.aab`)

### Option A: Android Studio (Recommended)
1. Export/open the project in **Android Studio**.
2. Go to **Build > Generate Signed Bundle / APK...**
3. Select **Android App Bundle** (required for Google Play Store) or **APK** (for direct sideload testing).
4. Click **Create new...** to create your release upload keystore (`my-upload-key.jks`), set strong passwords, and use key alias `upload` (or choose your own alias).
5. Select **release** build variant and click **Create**.
   - Output AAB path: `app/build/outputs/bundle/release/app-release.aab`
   - Output APK path: `app/build/outputs/apk/release/app-release.apk`

### Option B: Command Line (Gradle)
Set your keystore environment variables and run:
```bash
export KEYSTORE_PATH="/path/to/my-upload-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"

# Build signed Android App Bundle (.aab) for Google Play
./gradlew bundleRelease

# Build signed Release APK for direct testing
./gradlew assembleRelease
```
