# Block Puzzle Pro — 100% Free App Store Publishing Kit

This kit contains everything you need to publish **Block Puzzle Pro** on **$0 / Free Android App Stores** (without paying Google Play's $25 fee).

---

## 1. Best 100% Free Stores That Support AdMob & Android APKs

| Store | Registration Fee | AdMob Works? | Upload Format | Link |
| :--- | :--- | :--- | :--- | :--- |
| **Amazon Appstore** | **$0 (Free)** | Yes (Android phones & Fire tablets) | Signed Release `.apk` | https://developer.amazon.com/apps-and-games |
| **Uptodown** | **$0 (Free)** | Yes (huge global APK traffic) | Signed Release `.apk` | https://www.uptodown.com/developers |
| **Samsung Galaxy Store** | **$0 (Free)** | Yes (all Samsung Galaxy devices) | Signed Release `.apk` | https://seller.samsungapps.com |
| **itch.io** | **$0 (Free)** | Yes (great for indie games & direct APK link) | Signed Release `.apk` | https://itch.io |

---

## 2. Files Prepared For You in `store_assets/`

1. **`store_assets/icon_512x512.png`** — High-res 512x512 App Icon (required by Amazon Appstore, Uptodown, Galaxy Store).
2. **`store_assets/feature_graphic_1024x500.png`** & **`.jpg`** — 1024x500 Promotional Feature Banner.
3. **`store_assets/privacy-policy.html`** — Ready-to-host Privacy Policy page (host free on GitHub Pages, Netlify Drop, or Blogger).
4. **`store_assets/app-ads.txt`** — Pre-filled with your AdMob Publisher ID:
   ```
   google.com, pub-2640031743175864, DIRECT, f08c47fec0942fa0
   ```

---

## 3. Copy-Paste Store Listing Details

- **App Title:** `Block Puzzle Pro`
- **Package Name / Application ID:** `com.aistudio.blockpuzzlepro.kxvqzm`
- **Version Name / Code:** `1.0` / `1`
- **Developer Contact / Support Email:** `hmartpk.com@gmail.com`
- **Category:** `Games > Puzzle` (Casual / Brain & Puzzle)
- **Age / Content Rating:** `Everyone / All Ages / 3+` (Contains Ads, No violence, No chat, No real-money gambling)
- **Price:** `Free`
- **In-App Purchases:** `No` (All coins are 100% virtual and earned in-game)

### Short Description (80 chars max)
```
Addictive 8x8 block puzzle with daily challenges, combos, themes & offline play!
```

### Full Description (Copy-Paste)
```
Challenge your mind with Block Puzzle Pro — a vibrant, sleek 8x8 geometric block puzzle game built for quick sessions and deep strategy!

HOW TO PLAY
• Drag and drop colorful geometric blocks onto the 8x8 board.
• Complete full horizontal rows or vertical columns to clear them and earn points.
• Clear multiple lines at once and chain consecutive clears for massive Combo Multipliers!
• Plan ahead — the game ends when none of the three available pieces can fit on the board.

KEY FEATURES
• Classic Endless Mode: Auto-saves your progress so you can resume anytime.
• Daily Challenges: Fresh seeded puzzle goals every day with streak tracking and bonus coins.
• 6 Original Visual Themes: Classic Color, Neon Glow, Ocean Blue, Sunset, Dark Mode, and Galaxy — unlock with in-game coins!
• Daily Rewards & Missions: Earn virtual coins through daily logins, missions, achievements, and optional rewarded boosts.
• Helpful Power Tools: Free Undo move, Shuffle blocks, and Second-Chance Extra Life.
• Personal Leaderboard & Statistics: Track your best scores, lines cleared, highest combos, and total games offline.
• Play Anywhere: 100% playable offline with crisp sound effects, relaxing background music, and tactile haptics.
```

### Tags / Keywords
`block puzzle, puzzle game, brain game, offline puzzle, 8x8 block game, logic puzzle, casual game, daily puzzle`

---

## 4. How to Get Your Signed Release APK (Required by Uptodown)

> **Important:** Never upload `app-debug.apk` to Uptodown. Uptodown rejects debug-signed APKs. You must upload a **signed release APK** (`app-release.apk`).

### Option A: Automated Build on GitHub (`hmartpkcom-create/Block-Puzzle` — No PC Required)
This repository includes `.github/workflows/build-apk.yml`.
1. Sync your latest project changes from AI Studio to `hmartpkcom-create/Block-Puzzle`.
2. Create your permanent upload keystore once (`alias` must be `upload` to match `app/build.gradle.kts`):
   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   base64 -w 0 my-upload-key.jks > keystore_base64.txt
   ```
   *(Keep `my-upload-key.jks` and passwords safe — you need the same key for future app updates.)*
3. In GitHub repo **Settings > Secrets and variables > Actions**, add 3 secrets:
   - `RELEASE_KEYSTORE_BASE64` (contents of `keystore_base64.txt`)
   - `STORE_PASSWORD`
   - `KEY_PASSWORD`
4. Open the **Actions** tab > **Build Block Puzzle Pro APK** > **Run workflow**.
5. Download the **`block-puzzle-pro-signed-release-uptodown`** artifact (`app-release.apk`).

### Option B: In Android Studio (PC)
1. Download/export the project ZIP and open it in **Android Studio**.
2. Click **Build > Generate Signed Bundle / APK...** > **APK** > **Next**.
3. Click **Create new...** to create `my-upload-key.jks` (Key alias: `upload`), select **release**, and click **Create**.
4. Upload `app/build/outputs/apk/release/app-release.apk` to Uptodown.

---

## 5. Free Privacy Policy & `app-ads.txt` Hosting via GitHub Pages
Your `/docs/` folder is already prepared with `index.html`, `privacy-policy.html` (`hmartpk.com@gmail.com`), and `app-ads.txt`.
1. In GitHub `hmartpkcom-create/Block-Puzzle` > **Settings > Pages**, set **Source** to **Deploy from a branch**, select **`main`** and **`/docs`**, and click **Save**.
2. Your live URLs will be:
   - **Developer Website:** `https://hmartpkcom-create.github.io/Block-Puzzle/`
   - **Privacy Policy URL (for Uptodown):** `https://hmartpkcom-create.github.io/Block-Puzzle/privacy-policy.html`
3. **For AdMob `app-ads.txt` verification:** AdMob checks the root domain (`https://hmartpkcom-create.github.io/app-ads.txt`), so create a public repo named `hmartpkcom-create.github.io` with `store_assets/app-ads.txt` at its root, and set `https://hmartpkcom-create.github.io` as your developer website in AdMob.

---

## 6. Anti-Rejection Checklist for Uptodown
- [x] Unique package ID (`com.aistudio.blockpuzzlepro.kxvqzm`) — not `com.example`
- [x] Production AdMob IDs configured & `hmartpk.com@gmail.com` in-app + in `privacy-policy.html`
- [x] Minimal permissions only (`INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`)
- [x] Zero template/placeholder text inside the app
- [x] `store_assets/icon_512x512.png` and `store_assets/feature_graphic_1024x500.png` ready
- [ ] **You must upload a Signed Release APK** (`app-release.apk`, NOT debug APK)
- [ ] **You must enable GitHub Pages** (`/docs`) so your Privacy Policy URL works live
- [ ] **You must capture 3–5 real gameplay screenshots** after installing the APK on your phone and upload them to Uptodown
