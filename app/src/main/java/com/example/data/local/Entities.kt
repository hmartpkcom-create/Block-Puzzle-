package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_records")
data class GameRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val score: Int,
    val linesCleared: Int,
    val maxCombo: Int,
    val blocksPlaced: Int,
    val mode: String,
    val durationSeconds: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reward_history")
data class RewardHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Int,
    val source: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_challenges")
data class DailyChallengeEntity(
    @PrimaryKey val dateKey: String,
    val goalType: String,
    val targetValue: Int,
    val progressValue: Int,
    val completed: Boolean,
    val rewardClaimed: Boolean,
    val doubleBonusClaimed: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)
