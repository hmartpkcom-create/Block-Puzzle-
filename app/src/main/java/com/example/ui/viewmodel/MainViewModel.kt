package com.example.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ads.AdManager
import com.example.ads.RewardedAdPurpose
import com.example.audio.SoundEngine
import com.example.data.local.DailyChallengeEntity
import com.example.data.local.GameRecordEntity
import com.example.data.local.GameRepository
import com.example.data.local.RewardHistoryEntity
import com.example.data.local.UserPrefsSnapshot
import com.example.domain.model.AchievementDef
import com.example.domain.model.DailyChallengeSpec
import com.example.domain.model.DailyMission
import com.example.domain.model.GameThemeId
import com.example.domain.model.GameThemeSpec
import com.example.domain.model.GameThemes
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val prefs: UserPrefsSnapshot = UserPrefsSnapshot(),
    val activeTheme: GameThemeSpec = GameThemes.all.first(),
    val hasSavedClassicGame: Boolean = false,
    val todaySpec: DailyChallengeSpec? = null,
    val todayProgress: DailyChallengeEntity? = null,
    val recentChallenges: List<DailyChallengeEntity> = emptyList(),
    val missions: List<DailyMission> = emptyList(),
    val achievements: List<AchievementDef> = emptyList(),
    val topScores: List<GameRecordEntity> = emptyList(),
    val recentGames: List<GameRecordEntity> = emptyList(),
    val rewardHistory: List<RewardHistoryEntity> = emptyList(),
    val canClaimDailyLogin: Boolean = false,
    val isRewardedAdReady: Boolean = false,
    val isPrivacyOptionsRequired: Boolean = false
)

class MainViewModel(
    private val repository: GameRepository,
    private val soundEngine: SoundEngine,
    private val adManager: AdManager
) : ViewModel() {

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent = _toastEvent.asSharedFlow()

    private val _todayDateKey = MutableStateFlow(repository.todayDateKey())

    init {
        viewModelScope.launch {
            repository.ensureTodayChallengeInitialized()
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.userPrefs,
        repository.observeTodayChallenge(),
        repository.recentDailyChallenges,
        repository.topScores,
        repository.recentGames,
        repository.rewardHistory,
        adManager.isRewardedAdReady,
        adManager.consentManager.isPrivacyOptionsRequired
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val prefs = values[0] as UserPrefsSnapshot
        val todayEntity = values[1] as DailyChallengeEntity?
        @Suppress("UNCHECKED_CAST")
        val recentChallenges = values[2] as List<DailyChallengeEntity>
        @Suppress("UNCHECKED_CAST")
        val topScores = values[3] as List<GameRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val recentGames = values[4] as List<GameRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val rewardHistory = values[5] as List<RewardHistoryEntity>
        val adReady = values[6] as Boolean
        val privacyRequired = values[7] as Boolean

        soundEngine.updatePreferences(
            sound = prefs.soundEnabled,
            music = prefs.musicEnabled,
            vibration = prefs.vibrationEnabled
        )

        val today = repository.todayDateKey()
        _todayDateKey.value = today
        val themeSpec = GameThemes.byKey(prefs.selectedThemeKey)
        val hasSaved = repository.decodeSavedClassicGame(prefs.activeClassicGameJson) != null

        MainUiState(
            prefs = prefs,
            activeTheme = themeSpec,
            hasSavedClassicGame = hasSaved,
            todaySpec = repository.getDailyChallengeForDate(today),
            todayProgress = todayEntity,
            recentChallenges = recentChallenges,
            missions = repository.buildDailyMissions(prefs),
            achievements = repository.buildAchievements(prefs),
            topScores = topScores,
            recentGames = recentGames,
            rewardHistory = rewardHistory,
            canClaimDailyLogin = prefs.lastDailyLoginDate != today,
            isRewardedAdReady = adReady,
            isPrivacyOptionsRequired = privacyRequired
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(todaySpec = repository.getDailyChallengeForDate())
    )

    fun toggleSound() {
        viewModelScope.launch {
            val next = !uiState.value.prefs.soundEnabled
            repository.prefs.setSoundEnabled(next)
            if (next) soundEngine.playClick()
        }
    }

    fun toggleMusic() {
        viewModelScope.launch {
            soundEngine.playClick()
            repository.prefs.setMusicEnabled(!uiState.value.prefs.musicEnabled)
        }
    }

    fun toggleVibration() {
        viewModelScope.launch {
            soundEngine.playClick()
            repository.prefs.setVibrationEnabled(!uiState.value.prefs.vibrationEnabled)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            soundEngine.playClick()
            repository.prefs.setLanguageCode(code)
        }
    }

    fun selectOrBuyTheme(themeId: GameThemeId) {
        viewModelScope.launch {
            soundEngine.playClick()
            val unlocked = themeId.storageKey in uiState.value.prefs.unlockedThemeKeys
            if (unlocked) {
                repository.prefs.selectTheme(themeId.storageKey)
                _toastEvent.tryEmit("${themeId.displayName} applied!")
            } else {
                val purchased = repository.unlockThemeWithCoins(themeId)
                if (purchased) {
                    soundEngine.playCoin()
                    _toastEvent.tryEmit("${themeId.displayName} unlocked!")
                } else {
                    _toastEvent.tryEmit("Need ${themeId.unlockCost} coins or watch an optional ad to unlock.")
                }
            }
        }
    }

    fun unlockThemeWithAd(activity: Activity?, themeId: GameThemeId) {
        soundEngine.playClick()
        adManager.showRewardedAd(
            activity = activity,
            purpose = RewardedAdPurpose.UNLOCK_THEME,
            onRewardEarned = {
                viewModelScope.launch {
                    repository.unlockThemeWithAd(themeId)
                    soundEngine.playCoin()
                    _toastEvent.tryEmit("${themeId.displayName} unlocked!")
                }
            },
            onUnavailable = {
                _toastEvent.tryEmit("Rewarded ad is loading. Please try again in a moment.")
            }
        )
    }

    fun claimDailyLogin() {
        viewModelScope.launch {
            val coins = repository.claimDailyLogin()
            if (coins > 0) {
                soundEngine.playCoin()
                _toastEvent.tryEmit("+$coins Daily Login Coins claimed!")
            } else {
                _toastEvent.tryEmit("Today's daily login bonus is already claimed.")
            }
        }
    }

    fun claimBonusCoinsWithAd(activity: Activity?) {
        soundEngine.playClick()
        adManager.showRewardedAd(
            activity = activity,
            purpose = RewardedAdPurpose.BONUS_COINS,
            onRewardEarned = {
                viewModelScope.launch {
                    val bonus = 50
                    repository.awardCoins(bonus, "Rewarded Bonus Coins", "REWARDED_AD")
                    soundEngine.playCoin()
                    _toastEvent.tryEmit("+$bonus Bonus Coins earned!")
                }
            },
            onUnavailable = {
                _toastEvent.tryEmit("Ad is currently unavailable. Try again shortly.")
            }
        )
    }

    fun doubleDailyChallengeCoinsWithAd(activity: Activity?, dateKey: String) {
        soundEngine.playClick()
        adManager.showRewardedAd(
            activity = activity,
            purpose = RewardedAdPurpose.DOUBLE_DAILY_COINS,
            onRewardEarned = {
                viewModelScope.launch {
                    val bonus = repository.claimDoubleDailyChallengeCoins(dateKey)
                    if (bonus > 0) {
                        soundEngine.playCoin()
                        _toastEvent.tryEmit("+$bonus Bonus Coins! Daily Reward Doubled!")
                    }
                }
            },
            onUnavailable = {
                _toastEvent.tryEmit("Rewarded ad unavailable right now.")
            }
        )
    }

    fun claimMission(mission: DailyMission) {
        viewModelScope.launch {
            if (repository.claimMission(mission)) {
                soundEngine.playCoin()
                _toastEvent.tryEmit("+${mission.rewardCoins} Coins from mission!")
            }
        }
    }

    fun claimAchievement(achievement: AchievementDef) {
        viewModelScope.launch {
            if (repository.claimAchievement(achievement)) {
                soundEngine.playCoin()
                _toastEvent.tryEmit("+${achievement.rewardCoins} Coins from achievement!")
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllGameData()
            repository.ensureTodayChallengeInitialized()
            _toastEvent.tryEmit("All local game data has been reset.")
        }
    }

    fun showPrivacyOptions(activity: Activity?) {
        if (activity == null) return
        adManager.consentManager.showPrivacyOptionsForm(activity) { err ->
            if (err != null) {
                _toastEvent.tryEmit("Privacy form unavailable: $err")
            }
        }
    }

    class Factory(
        private val repository: GameRepository,
        private val soundEngine: SoundEngine,
        private val adManager: AdManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, soundEngine, adManager) as T
        }
    }
}
