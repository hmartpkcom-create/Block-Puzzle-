package com.example

import android.app.Application
import com.example.ads.AdManager
import com.example.audio.SoundEngine
import com.example.data.local.BlockPuzzleDatabase
import com.example.data.local.GameRepository
import com.example.data.local.UserPreferencesRepository

class BlockPuzzleApp : Application() {
    lateinit var database: BlockPuzzleDatabase
        private set
    lateinit var prefsRepository: UserPreferencesRepository
        private set
    lateinit var gameRepository: GameRepository
        private set
    lateinit var soundEngine: SoundEngine
        private set
    lateinit var adManager: AdManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = BlockPuzzleDatabase.getInstance(this)
        prefsRepository = UserPreferencesRepository(this)
        gameRepository = GameRepository(database, prefsRepository)
        soundEngine = SoundEngine(this)
        adManager = AdManager(this)
    }
}
