package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.GameThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "block_puzzle_prefs")

data class UserPrefsSnapshot(
    val bestScore: Int = 0,
    val coins: Int = 100,
    val totalGamesPlayed: Int = 0,
    val totalLinesCleared: Int = 0,
    val totalBlocksPlaced: Int = 0,
    val highestCombo: Int = 0,
    val selectedThemeKey: String = GameThemeId.CLASSIC.storageKey,
    val unlockedThemeKeys: Set<String> = setOf(GameThemeId.CLASSIC.storageKey),
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val languageCode: String = "en",
    val lastDailyLoginDate: String = "",
    val dailyLoginStreak: Int = 0,
    val dailyChallengeStreak: Int = 0,
    val lastDailyChallengeCompletedDate: String = "",
    val missionDateKey: String = "",
    val missionGamesToday: Int = 0,
    val missionLinesToday: Int = 0,
    val missionBestScoreToday: Int = 0,
    val claimedMissionIds: Set<String> = emptySet(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val activeClassicGameJson: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val BEST_SCORE = intPreferencesKey("best_score")
        val COINS = intPreferencesKey("coins")
        val TOTAL_GAMES = intPreferencesKey("total_games")
        val TOTAL_LINES = intPreferencesKey("total_lines")
        val TOTAL_BLOCKS = intPreferencesKey("total_blocks")
        val HIGHEST_COMBO = intPreferencesKey("highest_combo")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_themes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val LAST_DAILY_LOGIN = stringPreferencesKey("last_daily_login")
        val DAILY_LOGIN_STREAK = intPreferencesKey("daily_login_streak")
        val DAILY_CHALLENGE_STREAK = intPreferencesKey("daily_challenge_streak")
        val LAST_DAILY_CHALLENGE_COMPLETED = stringPreferencesKey("last_daily_challenge_completed")
        val MISSION_DATE = stringPreferencesKey("mission_date")
        val MISSION_GAMES_TODAY = intPreferencesKey("mission_games_today")
        val MISSION_LINES_TODAY = intPreferencesKey("mission_lines_today")
        val MISSION_BEST_SCORE_TODAY = intPreferencesKey("mission_best_score_today")
        val CLAIMED_MISSIONS = stringSetPreferencesKey("claimed_missions")
        val CLAIMED_ACHIEVEMENTS = stringSetPreferencesKey("claimed_achievements")
        val ACTIVE_CLASSIC_GAME_JSON = stringPreferencesKey("active_classic_game_json")
    }

    val prefsFlow: Flow<UserPrefsSnapshot> = context.dataStore.data.map { prefs ->
        UserPrefsSnapshot(
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            coins = prefs[Keys.COINS] ?: 100,
            totalGamesPlayed = prefs[Keys.TOTAL_GAMES] ?: 0,
            totalLinesCleared = prefs[Keys.TOTAL_LINES] ?: 0,
            totalBlocksPlaced = prefs[Keys.TOTAL_BLOCKS] ?: 0,
            highestCombo = prefs[Keys.HIGHEST_COMBO] ?: 0,
            selectedThemeKey = prefs[Keys.SELECTED_THEME] ?: GameThemeId.CLASSIC.storageKey,
            unlockedThemeKeys = prefs[Keys.UNLOCKED_THEMES] ?: setOf(GameThemeId.CLASSIC.storageKey),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            lastDailyLoginDate = prefs[Keys.LAST_DAILY_LOGIN] ?: "",
            dailyLoginStreak = prefs[Keys.DAILY_LOGIN_STREAK] ?: 0,
            dailyChallengeStreak = prefs[Keys.DAILY_CHALLENGE_STREAK] ?: 0,
            lastDailyChallengeCompletedDate = prefs[Keys.LAST_DAILY_CHALLENGE_COMPLETED] ?: "",
            missionDateKey = prefs[Keys.MISSION_DATE] ?: "",
            missionGamesToday = prefs[Keys.MISSION_GAMES_TODAY] ?: 0,
            missionLinesToday = prefs[Keys.MISSION_LINES_TODAY] ?: 0,
            missionBestScoreToday = prefs[Keys.MISSION_BEST_SCORE_TODAY] ?: 0,
            claimedMissionIds = prefs[Keys.CLAIMED_MISSIONS] ?: emptySet(),
            claimedAchievementIds = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet(),
            activeClassicGameJson = prefs[Keys.ACTIVE_CLASSIC_GAME_JSON] ?: ""
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun selectTheme(themeKey: String) {
        context.dataStore.edit { it[Keys.SELECTED_THEME] = themeKey }
    }

    suspend fun unlockTheme(themeKey: String, costPaid: Int): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 100
            val unlocked = prefs[Keys.UNLOCKED_THEMES] ?: setOf(GameThemeId.CLASSIC.storageKey)
            if (themeKey in unlocked) {
                prefs[Keys.SELECTED_THEME] = themeKey
                success = true
            } else if (currentCoins >= costPaid) {
                prefs[Keys.COINS] = currentCoins - costPaid
                prefs[Keys.UNLOCKED_THEMES] = unlocked + themeKey
                prefs[Keys.SELECTED_THEME] = themeKey
                success = true
            }
        }
        return success
    }

    suspend fun addCoins(delta: Int) {
        if (delta <= 0) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 100
            prefs[Keys.COINS] = current + delta
        }
    }

    suspend fun saveActiveClassicGameJson(json: String) {
        context.dataStore.edit { it[Keys.ACTIVE_CLASSIC_GAME_JSON] = json }
    }

    suspend fun ensureMissionDate(todayKey: String) {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.MISSION_DATE] != todayKey) {
                prefs[Keys.MISSION_DATE] = todayKey
                prefs[Keys.MISSION_GAMES_TODAY] = 0
                prefs[Keys.MISSION_LINES_TODAY] = 0
                prefs[Keys.MISSION_BEST_SCORE_TODAY] = 0
                prefs[Keys.CLAIMED_MISSIONS] = emptySet()
            }
        }
    }

    suspend fun updateLiveProgress(
        score: Int,
        linesAdded: Int,
        blocksAdded: Int,
        combo: Int,
        todayKey: String
    ) {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.MISSION_DATE] != todayKey) {
                prefs[Keys.MISSION_DATE] = todayKey
                prefs[Keys.MISSION_GAMES_TODAY] = 0
                prefs[Keys.MISSION_LINES_TODAY] = 0
                prefs[Keys.MISSION_BEST_SCORE_TODAY] = 0
                prefs[Keys.CLAIMED_MISSIONS] = emptySet()
            }
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            if (score > currentBest) prefs[Keys.BEST_SCORE] = score

            val currentHighestCombo = prefs[Keys.HIGHEST_COMBO] ?: 0
            if (combo > currentHighestCombo) prefs[Keys.HIGHEST_COMBO] = combo

            if (linesAdded > 0) {
                prefs[Keys.TOTAL_LINES] = (prefs[Keys.TOTAL_LINES] ?: 0) + linesAdded
                prefs[Keys.MISSION_LINES_TODAY] = (prefs[Keys.MISSION_LINES_TODAY] ?: 0) + linesAdded
            }
            if (blocksAdded > 0) {
                prefs[Keys.TOTAL_BLOCKS] = (prefs[Keys.TOTAL_BLOCKS] ?: 0) + blocksAdded
            }
            val todayBest = prefs[Keys.MISSION_BEST_SCORE_TODAY] ?: 0
            if (score > todayBest) prefs[Keys.MISSION_BEST_SCORE_TODAY] = score
        }
    }

    suspend fun recordGameFinished(score: Int, todayKey: String) {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.MISSION_DATE] != todayKey) {
                prefs[Keys.MISSION_DATE] = todayKey
                prefs[Keys.MISSION_GAMES_TODAY] = 0
                prefs[Keys.MISSION_LINES_TODAY] = 0
                prefs[Keys.MISSION_BEST_SCORE_TODAY] = 0
                prefs[Keys.CLAIMED_MISSIONS] = emptySet()
            }
            prefs[Keys.TOTAL_GAMES] = (prefs[Keys.TOTAL_GAMES] ?: 0) + 1
            prefs[Keys.MISSION_GAMES_TODAY] = (prefs[Keys.MISSION_GAMES_TODAY] ?: 0) + 1
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            if (score > currentBest) prefs[Keys.BEST_SCORE] = score
            val todayBest = prefs[Keys.MISSION_BEST_SCORE_TODAY] ?: 0
            if (score > todayBest) prefs[Keys.MISSION_BEST_SCORE_TODAY] = score
        }
    }

    suspend fun claimDailyLogin(todayKey: String, yesterdayKey: String, rewardCoins: Int): Boolean {
        var claimed = false
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_DAILY_LOGIN] ?: ""
            if (last != todayKey) {
                val oldStreak = prefs[Keys.DAILY_LOGIN_STREAK] ?: 0
                val newStreak = if (last == yesterdayKey) (oldStreak % 7) + 1 else 1
                prefs[Keys.LAST_DAILY_LOGIN] = todayKey
                prefs[Keys.DAILY_LOGIN_STREAK] = newStreak
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 100) + rewardCoins
                claimed = true
            }
        }
        return claimed
    }

    suspend fun markDailyChallengeCompleted(todayKey: String, yesterdayKey: String) {
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_DAILY_CHALLENGE_COMPLETED] ?: ""
            if (last != todayKey) {
                val oldStreak = prefs[Keys.DAILY_CHALLENGE_STREAK] ?: 0
                val newStreak = if (last == yesterdayKey) oldStreak + 1 else 1
                prefs[Keys.LAST_DAILY_CHALLENGE_COMPLETED] = todayKey
                prefs[Keys.DAILY_CHALLENGE_STREAK] = newStreak
            }
        }
    }

    suspend fun markMissionClaimed(missionId: String, rewardCoins: Int): Boolean {
        var claimed = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CLAIMED_MISSIONS] ?: emptySet()
            if (missionId !in current) {
                prefs[Keys.CLAIMED_MISSIONS] = current + missionId
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 100) + rewardCoins
                claimed = true
            }
        }
        return claimed
    }

    suspend fun markAchievementClaimed(achievementId: String, rewardCoins: Int): Boolean {
        var claimed = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet()
            if (achievementId !in current) {
                prefs[Keys.CLAIMED_ACHIEVEMENTS] = current + achievementId
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 100) + rewardCoins
                claimed = true
            }
        }
        return claimed
    }

    suspend fun resetAllData() {
        context.dataStore.edit { it.clear() }
    }
}
