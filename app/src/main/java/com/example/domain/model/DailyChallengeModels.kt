package com.example.domain.model

enum class DailyGoalType {
    CLEAR_LINES,
    REACH_SCORE,
    COMBO_STREAK,
    MULTI_LINE_CLEARS
}

data class DailyChallengeSpec(
    val dateKey: String,
    val title: String,
    val description: String,
    val goalType: DailyGoalType,
    val targetValue: Int,
    val rewardCoins: Int,
    val seed: Long
)

data class DailyMission(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
    val rewardCoins: Int,
    val claimed: Boolean
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
    val rewardCoins: Int,
    val claimed: Boolean
)
