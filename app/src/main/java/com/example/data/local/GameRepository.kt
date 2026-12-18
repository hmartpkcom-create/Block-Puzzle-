package com.example.data.local

import com.example.domain.model.AchievementDef
import com.example.domain.model.DailyChallengeSpec
import com.example.domain.model.DailyGoalType
import com.example.domain.model.DailyMission
import com.example.domain.model.GameThemeId
import com.example.domain.model.SavedGameState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class GameRepository(
    private val db: BlockPuzzleDatabase,
    val prefs: UserPreferencesRepository
) {
    private val json = Json { ignoreUnknownKeys = true }

    val userPrefs: Flow<UserPrefsSnapshot> = prefs.prefsFlow
    val topScores: Flow<List<GameRecordEntity>> = db.gameRecordDao().getTopScores()
    val recentGames: Flow<List<GameRecordEntity>> = db.gameRecordDao().getRecentGames()
    val rewardHistory: Flow<List<RewardHistoryEntity>> = db.rewardHistoryDao().getRewardHistory()
    val recentDailyChallenges: Flow<List<DailyChallengeEntity>> = db.dailyChallengeDao().getRecentChallenges()

    fun todayDateKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Calendar.getInstance().time)
    }

    fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }

    fun getDailyChallengeForDate(dateKey: String = todayDateKey()): DailyChallengeSpec {
        val hash = abs(dateKey.hashCode())
        val seed = dateKey.replace("-", "").toLongOrNull() ?: hash.toLong()
        val goalIndex = hash % 4
        return when (goalIndex) {
            0 -> DailyChallengeSpec(
                dateKey = dateKey,
                title = "Line Sweeper",
                description = "Clear 10 full lines in today's puzzle",
                goalType = DailyGoalType.CLEAR_LINES,
                targetValue = 10,
                rewardCoins = 100,
                seed = seed
            )
            1 -> DailyChallengeSpec(
                dateKey = dateKey,
                title = "Score Sprint",
                description = "Reach 1,200 points in today's challenge",
                goalType = DailyGoalType.REACH_SCORE,
                targetValue = 1200,
                rewardCoins = 120,
                seed = seed
            )
            2 -> DailyChallengeSpec(
                dateKey = dateKey,
                title = "Combo Ignition",
                description = "Reach a 3x consecutive line combo",
                goalType = DailyGoalType.COMBO_STREAK,
                targetValue = 3,
                rewardCoins = 130,
                seed = seed
            )
            else -> DailyChallengeSpec(
                dateKey = dateKey,
                title = "Double Impact",
                description = "Clear 2+ lines at once 2 times",
                goalType = DailyGoalType.MULTI_LINE_CLEARS,
                targetValue = 2,
                rewardCoins = 110,
                seed = seed
            )
        }
    }

    fun observeTodayChallenge(): Flow<DailyChallengeEntity?> {
        return db.dailyChallengeDao().observeChallenge(todayDateKey())
    }

    suspend fun ensureTodayChallengeInitialized() {
        val today = todayDateKey()
        prefs.ensureMissionDate(today)
        val existing = db.dailyChallengeDao().getChallengeOnce(today)
        if (existing == null) {
            val spec = getDailyChallengeForDate(today)
            db.dailyChallengeDao().upsertChallenge(
                DailyChallengeEntity(
                    dateKey = today,
                    goalType = spec.goalType.name,
                    targetValue = spec.targetValue,
                    progressValue = 0,
                    completed = false,
                    rewardClaimed = false,
                    doubleBonusClaimed = false
                )
            )
        }
    }

    suspend fun isDailyChallengeCompleted(dateKey: String): Boolean {
        return db.dailyChallengeDao().getChallengeOnce(dateKey)?.completed == true
    }

    suspend fun updateDailyChallengeProgress(
        dateKey: String,
        newProgress: Int,
        completedNow: Boolean
    ): DailyChallengeEntity {
        val spec = getDailyChallengeForDate(dateKey)
        val current = db.dailyChallengeDao().getChallengeOnce(dateKey) ?: DailyChallengeEntity(
            dateKey = dateKey,
            goalType = spec.goalType.name,
            targetValue = spec.targetValue,
            progressValue = 0,
            completed = false,
            rewardClaimed = false,
            doubleBonusClaimed = false
        )
        val bestProgress = maxOf(current.progressValue, newProgress).coerceAtMost(spec.targetValue)
        val isCompleted = current.completed || completedNow || bestProgress >= spec.targetValue
        var rewardClaimed = current.rewardClaimed
        if (isCompleted && !rewardClaimed) {
            rewardClaimed = true
            awardCoins(spec.rewardCoins, "Daily Challenge: ${spec.title}", "DAILY_CHALLENGE")
            prefs.markDailyChallengeCompleted(dateKey, yesterdayDateKey())
        }
        val updated = current.copy(
            progressValue = bestProgress,
            completed = isCompleted,
            rewardClaimed = rewardClaimed,
            updatedAt = System.currentTimeMillis()
        )
        db.dailyChallengeDao().upsertChallenge(updated)
        return updated
    }

    suspend fun claimDoubleDailyChallengeCoins(dateKey: String): Int {
        val current = db.dailyChallengeDao().getChallengeOnce(dateKey) ?: return 0
        if (!current.completed || current.doubleBonusClaimed) return 0
        val spec = getDailyChallengeForDate(dateKey)
        db.dailyChallengeDao().upsertChallenge(
            current.copy(doubleBonusClaimed = true, updatedAt = System.currentTimeMillis())
        )
        awardCoins(spec.rewardCoins, "2x Daily Challenge Bonus", "REWARDED_AD")
        return spec.rewardCoins
    }

    suspend fun awardCoins(amount: Int, title: String, source: String) {
        if (amount <= 0) return
        prefs.addCoins(amount)
        db.rewardHistoryDao().insertReward(
            RewardHistoryEntity(
                title = title,
                amount = amount,
                source = source
            )
        )
    }

    suspend fun claimDailyLogin(): Int {
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()
        // Determine streak bonus based on next day
        val rewards = listOf(25, 35, 50, 75, 100, 125, 200)
        // Compute current day reward safely
        var awarded = 0
        val snapshot = prefs.prefsFlow.firstOrNull()
        val currentStreak = snapshot?.dailyLoginStreak ?: 0
        val lastDate = snapshot?.lastDailyLoginDate ?: ""
        if (lastDate == today) return 0
        val nextDay = if (lastDate == yesterday) (currentStreak % 7) + 1 else 1
        val reward = rewards[(nextDay - 1).coerceIn(0, 6)]
        if (prefs.claimDailyLogin(today, yesterday, reward)) {
            db.rewardHistoryDao().insertReward(
                RewardHistoryEntity(
                    title = "Daily Login Day $nextDay",
                    amount = reward,
                    source = "DAILY_LOGIN"
                )
            )
            awarded = reward
        }
        return awarded
    }

    suspend fun saveClassicGameSnapshot(state: SavedGameState?) {
        val encoded = if (state == null) "" else json.encodeToString(state)
        prefs.saveActiveClassicGameJson(encoded)
    }

    fun decodeSavedClassicGame(raw: String): SavedGameState? {
        if (raw.isBlank()) return null
        return runCatching { json.decodeFromString<SavedGameState>(raw) }.getOrNull()
    }

    suspend fun updateLiveStats(score: Int, linesAdded: Int, blocksAdded: Int, combo: Int) {
        prefs.updateLiveProgress(score, linesAdded, blocksAdded, combo, todayDateKey())
    }

    suspend fun recordCompletedGame(
        score: Int,
        linesCleared: Int,
        maxCombo: Int,
        blocksPlaced: Int,
        mode: String,
        durationSeconds: Long
    ) {
        if (score > 0) {
            db.gameRecordDao().insertRecord(
                GameRecordEntity(
                    score = score,
                    linesCleared = linesCleared,
                    maxCombo = maxCombo,
                    blocksPlaced = blocksPlaced,
                    mode = mode,
                    durationSeconds = durationSeconds
                )
            )
        }
        prefs.recordGameFinished(score, todayDateKey())
    }

    suspend fun claimMission(mission: DailyMission): Boolean {
        if (mission.claimed || mission.current < mission.target) return false
        val ok = prefs.markMissionClaimed(mission.id, mission.rewardCoins)
        if (ok) {
            db.rewardHistoryDao().insertReward(
                RewardHistoryEntity(
                    title = "Mission: ${mission.title}",
                    amount = mission.rewardCoins,
                    source = "MISSION"
                )
            )
        }
        return ok
    }

    suspend fun claimAchievement(achievement: AchievementDef): Boolean {
        if (achievement.claimed || achievement.current < achievement.target) return false
        val ok = prefs.markAchievementClaimed(achievement.id, achievement.rewardCoins)
        if (ok) {
            db.rewardHistoryDao().insertReward(
                RewardHistoryEntity(
                    title = "Achievement: ${achievement.title}",
                    amount = achievement.rewardCoins,
                    source = "ACHIEVEMENT"
                )
            )
        }
        return ok
    }

    suspend fun unlockThemeWithCoins(themeId: GameThemeId): Boolean {
        return prefs.unlockTheme(themeId.storageKey, themeId.unlockCost)
    }

    suspend fun unlockThemeWithAd(themeId: GameThemeId) {
        prefs.unlockTheme(themeId.storageKey, costPaid = 0)
        db.rewardHistoryDao().insertReward(
            RewardHistoryEntity(
                title = "Unlocked Theme: ${themeId.displayName}",
                amount = 0,
                source = "REWARDED_AD"
            )
        )
    }

    fun buildDailyMissions(snapshot: UserPrefsSnapshot): List<DailyMission> {
        val today = todayDateKey()
        val sameDay = snapshot.missionDateKey == today
        val games = if (sameDay) snapshot.missionGamesToday else 0
        val lines = if (sameDay) snapshot.missionLinesToday else 0
        val bestToday = if (sameDay) snapshot.missionBestScoreToday else 0
        val claimed = if (sameDay) snapshot.claimedMissionIds else emptySet()

        return listOf(
            DailyMission(
                id = "m_play_2",
                title = "Warm Up",
                description = "Complete 2 puzzle games today",
                current = games.coerceAtMost(2),
                target = 2,
                rewardCoins = 40,
                claimed = "m_play_2" in claimed
            ),
            DailyMission(
                id = "m_lines_10",
                title = "Line Architect",
                description = "Clear 10 total lines today",
                current = lines.coerceAtMost(10),
                target = 10,
                rewardCoins = 60,
                claimed = "m_lines_10" in claimed
            ),
            DailyMission(
                id = "m_score_800",
                title = "High Flyer",
                description = "Score 800+ points in one run today",
                current = bestToday.coerceAtMost(800),
                target = 800,
                rewardCoins = 75,
                claimed = "m_score_800" in claimed
            )
        )
    }

    fun buildAchievements(snapshot: UserPrefsSnapshot): List<AchievementDef> {
        val claimed = snapshot.claimedAchievementIds
        return listOf(
            AchievementDef(
                id = "ach_first_clear",
                title = "First Spark",
                description = "Clear 5 total lines",
                current = snapshot.totalLinesCleared.coerceAtMost(5),
                target = 5,
                rewardCoins = 30,
                claimed = "ach_first_clear" in claimed
            ),
            AchievementDef(
                id = "ach_lines_50",
                title = "Line Master",
                description = "Clear 50 total lines",
                current = snapshot.totalLinesCleared.coerceAtMost(50),
                target = 50,
                rewardCoins = 100,
                claimed = "ach_lines_50" in claimed
            ),
            AchievementDef(
                id = "ach_combo_3",
                title = "Combo Ace",
                description = "Reach a 3x combo streak",
                current = snapshot.highestCombo.coerceAtMost(3),
                target = 3,
                rewardCoins = 80,
                claimed = "ach_combo_3" in claimed
            ),
            AchievementDef(
                id = "ach_score_2500",
                title = "Puzzle Legend",
                description = "Reach a best score of 2,500",
                current = snapshot.bestScore.coerceAtMost(2500),
                target = 2500,
                rewardCoins = 150,
                claimed = "ach_score_2500" in claimed
            ),
            AchievementDef(
                id = "ach_themes_3",
                title = "Style Collector",
                description = "Unlock 3 visual themes",
                current = snapshot.unlockedThemeKeys.size.coerceAtMost(3),
                target = 3,
                rewardCoins = 90,
                claimed = "ach_themes_3" in claimed
            )
        )
    }

    suspend fun resetAllGameData() {
        db.gameRecordDao().clearAll()
        db.rewardHistoryDao().clearAll()
        db.dailyChallengeDao().clearAll()
        prefs.resetAllData()
    }
}
