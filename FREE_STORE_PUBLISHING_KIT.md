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

## 4. How to Get Your Signed Release APK

### Option A: Directly in AI Studio
1. Open the **Settings / Export menu** in AI Studio and choose **Generate APK** (or **Export ZIP** to open in Android Studio).

### Option B: In Android Studio (Best for Stores)
1. Download/export the project ZIP and open it in **Android Studio**.
2. Click **Build > Generate Signed Bundle / APK...**
3. Choose **APK** > **Next**.
4. Click **Create new...** to make your keystore file (`my-upload-key.jks`) — **save this `.jks` file and passwords safely!** You need the same key for future app updates.
5. Select **release** build variant and click **Create**.
6. Your upload-ready APK will be generated at:
   `app/build/outputs/apk/release/app-release.apk`

---

## 5. Free Privacy Policy & `app-ads.txt` Hosting (2 Minutes)
Uptodown, Amazon Appstore, and AdMob ask for a **Privacy Policy URL**:
1. Go to **GitHub Pages** (`github.com`), **Google Sites** (`sites.google.com`), or **Netlify Drop** (`app.netlify.com/drop`) — all free.
2. Upload `store_assets/privacy-policy.html` (already pre-filled with `hmartpk.com@gmail.com`) and `store_assets/app-ads.txt`.
3. Paste the public link as your **Privacy Policy URL** in your Uptodown developer listing, and add your domain to your AdMob app settings so `app-ads.txt` verifies automatically.

---

## 6. Quick Upload Checklist (Uptodown Focus)
- **Uptodown (Primary Target):**
  1. Register or sign in with your verified developer account at `uptodown.com/developers`.
  2. Click **Add App** and set package name `com.aistudio.blockpuzzlepro.kxvqzm`, title `Block Puzzle Pro`, support email `hmartpk.com@gmail.com`, and description above.
  3. Upload `store_assets/icon_512x512.png`, `store_assets/feature_graphic_1024x500.png`, and **3–5 genuine gameplay screenshots** captured from your Android phone/emulator.
  4. Upload your **signed release APK** (`app-release.apk`) built with your upload keystore and submit for Uptodown review.
- **Optional Backup Store (Amazon Appstore):** Create free account at `developer.amazon.com` -> **Add a New App (Android)** -> Fill listing text above -> Upload `icon_512x512.png`, `feature_graphic_1024x500.png`, screenshots, and `app-release.apk`.
