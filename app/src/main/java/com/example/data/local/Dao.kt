package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameRecordDao {
    @Query("SELECT * FROM game_records ORDER BY score DESC, timestamp DESC LIMIT 25")
    fun getTopScores(): Flow<List<GameRecordEntity>>

    @Query("SELECT * FROM game_records ORDER BY timestamp DESC LIMIT 50")
    fun getRecentGames(): Flow<List<GameRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: GameRecordEntity)

    @Query("DELETE FROM game_records")
    suspend fun clearAll()
}

@Dao
interface RewardHistoryDao {
    @Query("SELECT * FROM reward_history ORDER BY timestamp DESC LIMIT 60")
    fun getRewardHistory(): Flow<List<RewardHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: RewardHistoryEntity)

    @Query("DELETE FROM reward_history")
    suspend fun clearAll()
}

@Dao
interface DailyChallengeDao {
    @Query("SELECT * FROM daily_challenges WHERE dateKey = :dateKey LIMIT 1")
    fun observeChallenge(dateKey: String): Flow<DailyChallengeEntity?>

    @Query("SELECT * FROM daily_challenges WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getChallengeOnce(dateKey: String): DailyChallengeEntity?

    @Query("SELECT * FROM daily_challenges ORDER BY dateKey DESC LIMIT 14")
    fun getRecentChallenges(): Flow<List<DailyChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenge(entity: DailyChallengeEntity)

    @Query("DELETE FROM daily_challenges")
    suspend fun clearAll()
}
