package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GameRecordEntity::class,
        RewardHistoryEntity::class,
        DailyChallengeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BlockPuzzleDatabase : RoomDatabase() {
    abstract fun gameRecordDao(): GameRecordDao
    abstract fun rewardHistoryDao(): RewardHistoryDao
    abstract fun dailyChallengeDao(): DailyChallengeDao

    companion object {
        @Volatile
        private var INSTANCE: BlockPuzzleDatabase? = null

        fun getInstance(context: Context): BlockPuzzleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BlockPuzzleDatabase::class.java,
                    "block_puzzle_pro.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
