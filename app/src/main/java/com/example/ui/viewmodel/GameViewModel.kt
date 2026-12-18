package com.example.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ads.AdManager
import com.example.ads.RewardedAdPurpose
import com.example.audio.SoundEngine
import com.example.data.local.GameRepository
import com.example.domain.engine.GameEngine
import com.example.domain.engine.PieceGenerator
import com.example.domain.model.BlockPiece
import com.example.domain.model.BoardSnapshot
import com.example.domain.model.CellState
import com.example.domain.model.DailyChallengeSpec
import com.example.domain.model.DailyGoalType
import com.example.domain.model.GameMode
import com.example.domain.model.GridPoint
import com.example.domain.model.PlacementPreview
import com.example.domain.model.SavedGameState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class ClearedCellEffect(
    val point: GridPoint,
    val colorIndex: Int,
    val id: Long
)

data class GameUiState(
    val mode: GameMode = GameMode.CLASSIC,
    val board: List<CellState> = GameEngine.createEmptyBoard(),
    val tray: List<BlockPiece?> = listOf(null, null, null),
    val score: Int = 0,
    val bestScore: Int = 0,
    val coins: Int = 100,
    val comboCount: Int = 0,
    val maxComboInRun: Int = 0,
    val linesClearedInRun: Int = 0,
    val blocksPlacedInRun: Int = 0,
    val multiClearCountInRun: Int = 0,
    val freeUndoRemaining: Int = 1,
    val canUndo: Boolean = false,
    val extraLifeUsed: Boolean = false,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val showExtraLifeOffer: Boolean = false,
    val showDailyVictoryDialog: Boolean = false,
    val dailyVictoryDoubleClaimed: Boolean = false,
    val dailySpec: DailyChallengeSpec? = null,
    val dailyGoalProgress: Int = 0,
    val clearedEffects: List<ClearedCellEffect> = emptyList(),
    val lastPointsGained: Int = 0,
    val comboCallout: String? = null,
    val isNewBestScore: Boolean = false
)

class GameViewModel(
    private val repository: GameRepository,
    private val soundEngine: SoundEngine,
    private val adManager: AdManager
) : ViewModel() {

    private var generator = PieceGenerator()
    private val undoStack = ArrayDeque<BoardSnapshot>()
    private var startTimeMs = System.currentTimeMillis()
    private var gameRecordedForRun = false
    private var effectCounter = 0L
    private var hasStartedSession = false
    private var dailyVictoryAlreadyTriggered = false

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _snackbarEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.userPrefs.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        bestScore = maxOf(state.bestScore, prefs.bestScore),
                        coins = prefs.coins
                    )
                }
            }
        }
    }

    fun startSession(
        mode: GameMode,
        resumeClassicIfAvailable: Boolean,
        forceRestart: Boolean = false
    ) {
        if (hasStartedSession && !forceRestart && _uiState.value.mode == mode) {
            return
        }
        hasStartedSession = true
        viewModelScope.launch {
            val prefs = repository.userPrefs.first()
            undoStack.clear()
            startTimeMs = System.currentTimeMillis()
            gameRecordedForRun = false
            dailyVictoryAlreadyTriggered = false

            if (mode == GameMode.CLASSIC && resumeClassicIfAvailable) {
                val saved = repository.decodeSavedClassicGame(prefs.activeClassicGameJson)
                if (saved != null && saved.mode == GameMode.CLASSIC) {
                    generator = PieceGenerator()
                    _uiState.value = GameUiState(
                        mode = GameMode.CLASSIC,
                        board = saved.board,
                        tray = saved.tray,
                        score = saved.score,
                        bestScore = maxOf(prefs.bestScore, saved.score),
                        coins = prefs.coins,
                        comboCount = saved.comboCount,
                        maxComboInRun = saved.comboCount,
                        linesClearedInRun = saved.linesCleared,
                        blocksPlacedInRun = saved.blocksPlaced,
                        multiClearCountInRun = saved.multiClearCount,
                        freeUndoRemaining = if (saved.freeUndoUsed) 0 else 1,
                        canUndo = false,
                        extraLifeUsed = saved.extraLifeUsed
                    )
                    checkGameOverAfterStateChange()
                    return@launch
                }
            }

            if (mode == GameMode.DAILY_CHALLENGE) {
                val today = repository.todayDateKey()
                val spec = repository.getDailyChallengeForDate(today)
                dailyVictoryAlreadyTriggered = repository.isDailyChallengeCompleted(today)
                generator = PieceGenerator(Random(spec.seed))
                val initialBoard = GameEngine.createSeededDailyBoard(spec.seed)
                val initialTray = generator.generateTray(initialBoard)
                _uiState.value = GameUiState(
                    mode = GameMode.DAILY_CHALLENGE,
                    board = initialBoard,
                    tray = initialTray,
                    score = 0,
                    bestScore = prefs.bestScore,
                    coins = prefs.coins,
                    dailySpec = spec,
                    dailyGoalProgress = 0
                )
            } else {
                generator = PieceGenerator()
                val emptyBoard = GameEngine.createEmptyBoard()
                val initialTray = generator.generateTray(emptyBoard)
                _uiState.value = GameUiState(
                    mode = GameMode.CLASSIC,
                    board = emptyBoard,
                    tray = initialTray,
                    score = 0,
                    bestScore = prefs.bestScore,
                    coins = prefs.coins
                )
                persistClassicState()
            }
        }
    }

    fun restartGame() {
        soundEngine.playClick()
        startSession(_uiState.value.mode, resumeClassicIfAvailable = false, forceRestart = true)
    }

    fun setPaused(paused: Boolean) {
        soundEngine.playClick()
        _uiState.update { it.copy(isPaused = paused) }
    }

    fun computePlacementPreview(
        piece: BlockPiece,
        anchorRow: Int,
        anchorCol: Int
    ): PlacementPreview {
        return GameEngine.computePreview(_uiState.value.board, piece.shape, anchorRow, anchorCol)
    }

    fun placePiece(trayIndex: Int, anchorRow: Int, anchorCol: Int): Boolean {
        val current = _uiState.value
        if (current.isPaused || current.isGameOver || current.showDailyVictoryDialog) return false
        val piece = current.tray.getOrNull(trayIndex) ?: return false

        if (!GameEngine.canPlace(current.board, piece.shape, anchorRow, anchorCol)) {
            return false
        }

        // Push snapshot for Undo
        undoStack.addLast(
            BoardSnapshot(
                board = current.board,
                tray = current.tray,
                score = current.score,
                comboCount = current.comboCount,
                linesCleared = current.linesClearedInRun,
                blocksPlaced = current.blocksPlacedInRun,
                multiClearCount = current.multiClearCountInRun
            )
        )
        if (undoStack.size > 5) undoStack.removeFirst()

        val result = GameEngine.placePiece(
            board = current.board,
            piece = piece,
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            currentCombo = current.comboCount
        )

        val nextTray = current.tray.toMutableList()
        nextTray[trayIndex] = null
        val finalTray = if (nextTray.all { it == null }) {
            generator.generateTray(result.newBoard)
        } else {
            nextTray
        }

        val newScore = current.score + result.pointsEarned
        val newLines = current.linesClearedInRun + result.totalLinesCleared
        val newBlocks = current.blocksPlacedInRun + 1
        val newMaxCombo = maxOf(current.maxComboInRun, result.newCombo)
        val newMultiClears = current.multiClearCountInRun + if (result.totalLinesCleared >= 2) 1 else 0
        val newBest = maxOf(current.bestScore, newScore)
        val becameNewBest = newScore > current.bestScore && current.bestScore > 0

        if (result.totalLinesCleared > 0) {
            soundEngine.playClear(result.newCombo)
        } else {
            soundEngine.playPlace()
        }

        val effects = result.clearedCells.map { (pt, colorIdx) ->
            ClearedCellEffect(pt, colorIdx, ++effectCounter)
        }

        val callout = when {
            result.totalLinesCleared >= 4 -> "UNBELIEVABLE! +${result.pointsEarned}"
            result.newCombo >= 3 -> "COMBO x${result.newCombo}! +${result.pointsEarned}"
            result.totalLinesCleared >= 2 -> "MULTI CLEAR x${result.totalLinesCleared}!"
            result.newCombo == 2 -> "COMBO x2!"
            else -> null
        }

        // Daily challenge progress evaluation
        val spec = current.dailySpec
        var dailyProgress = current.dailyGoalProgress
        var dailyCompletedNow = false
        if (current.mode == GameMode.DAILY_CHALLENGE && spec != null) {
            dailyProgress = when (spec.goalType) {
                DailyGoalType.CLEAR_LINES -> newLines
                DailyGoalType.REACH_SCORE -> newScore
                DailyGoalType.COMBO_STREAK -> newMaxCombo
                DailyGoalType.MULTI_LINE_CLEARS -> newMultiClears
            }
            if (dailyProgress >= spec.targetValue && !dailyVictoryAlreadyTriggered && !current.showDailyVictoryDialog) {
                dailyCompletedNow = true
                dailyVictoryAlreadyTriggered = true
            }
        }

        _uiState.update {
            it.copy(
                board = result.newBoard,
                tray = finalTray,
                score = newScore,
                bestScore = newBest,
                comboCount = result.newCombo,
                maxComboInRun = newMaxCombo,
                linesClearedInRun = newLines,
                blocksPlacedInRun = newBlocks,
                multiClearCountInRun = newMultiClears,
                canUndo = undoStack.isNotEmpty(),
                clearedEffects = effects,
                lastPointsGained = result.pointsEarned,
                comboCallout = callout,
                isNewBestScore = it.isNewBestScore || becameNewBest,
                dailyGoalProgress = dailyProgress
            )
        }

        if (effects.isNotEmpty() || callout != null) {
            viewModelScope.launch {
                delay(750)
                _uiState.update { it.copy(clearedEffects = emptyList(), comboCallout = null) }
            }
        }

        viewModelScope.launch {
            repository.updateLiveStats(
                score = newScore,
                linesAdded = result.totalLinesCleared,
                blocksAdded = 1,
                combo = result.newCombo
            )
            if (result.coinsEarned > 0) {
                repository.awardCoins(result.coinsEarned, "Line Clear Bonus", "GAMEPLAY")
            }
            if (current.mode == GameMode.DAILY_CHALLENGE && spec != null) {
                val updatedDaily = repository.updateDailyChallengeProgress(
                    dateKey = spec.dateKey,
                    newProgress = dailyProgress,
                    completedNow = dailyCompletedNow
                )
                if (dailyCompletedNow && updatedDaily.completed) {
                    soundEngine.playCoin()
                    _uiState.update {
                        it.copy(
                            showDailyVictoryDialog = true,
                            dailyVictoryDoubleClaimed = updatedDaily.doubleBonusClaimed
                        )
                    }
                }
            } else {
                persistClassicState()
            }
            checkGameOverAfterStateChange()
        }

        return true
    }

    private suspend fun checkGameOverAfterStateChange() {
        val st = _uiState.value
        if (st.showDailyVictoryDialog) return
        if (GameEngine.isGameOver(st.board, st.tray)) {
            soundEngine.playGameOver()
            if (!st.extraLifeUsed) {
                _uiState.update { it.copy(showExtraLifeOffer = true, isGameOver = true) }
            } else {
                finalizeGameOver()
            }
        }
    }

    fun declineExtraLifeAndFinish(activity: Activity?) {
        soundEngine.playClick()
        viewModelScope.launch {
            _uiState.update { it.copy(showExtraLifeOffer = false, isGameOver = true) }
            finalizeGameOver()
            adManager.maybeShowInterstitialAfterGame(activity) {}
        }
    }

    fun watchAdForExtraLife(activity: Activity?) {
        soundEngine.playClick()
        adManager.showRewardedAd(
            activity = activity,
            purpose = RewardedAdPurpose.EXTRA_LIFE,
            onRewardEarned = {
                val st = _uiState.value
                val rescuedBoard = GameEngine.applyExtraLifeRescue(st.board)
                val freshTray = if (GameEngine.isGameOver(rescuedBoard, st.tray)) {
                    generator.generateTray(rescuedBoard)
                } else {
                    st.tray
                }
                _uiState.update {
                    it.copy(
                        board = rescuedBoard,
                        tray = freshTray,
                        extraLifeUsed = true,
                        showExtraLifeOffer = false,
                        isGameOver = false
                    )
                }
                soundEngine.playCoin()
                viewModelScope.launch { persistClassicState() }
                _snackbarEvent.tryEmit("Board cleared! Continue playing!")
            },
            onUnavailable = {
                _snackbarEvent.tryEmit("Rewarded ad is still loading. Try again in a moment.")
            }
        )
    }

    fun performFreeOrAdUndo(activity: Activity?) {
        val st = _uiState.value
        if (undoStack.isEmpty() || st.isGameOver || st.isPaused) return

        if (st.freeUndoRemaining > 0) {
            applyUndo(consumeFree = true)
        } else {
            adManager.showRewardedAd(
                activity = activity,
                purpose = RewardedAdPurpose.UNDO_MOVE,
                onRewardEarned = {
                    applyUndo(consumeFree = false)
                    _snackbarEvent.tryEmit("Undo unlocked!")
                },
                onUnavailable = {
                    _snackbarEvent.tryEmit("Ad unavailable right now. Try again shortly.")
                }
            )
        }
    }

    private fun applyUndo(consumeFree: Boolean) {
        val snap = undoStack.removeLastOrNull() ?: return
        soundEngine.playClick()
        _uiState.update {
            it.copy(
                board = snap.board,
                tray = snap.tray,
                score = snap.score,
                comboCount = snap.comboCount,
                linesClearedInRun = snap.linesCleared,
                blocksPlacedInRun = snap.blocksPlaced,
                multiClearCountInRun = snap.multiClearCount,
                freeUndoRemaining = if (consumeFree) (it.freeUndoRemaining - 1).coerceAtLeast(0) else it.freeUndoRemaining,
                canUndo = undoStack.isNotEmpty()
            )
        }
        viewModelScope.launch { persistClassicState() }
    }

    fun shuffleTrayWithAd(activity: Activity?) {
        val st = _uiState.value
        if (st.isGameOver || st.isPaused) return
        soundEngine.playClick()
        adManager.showRewardedAd(
            activity = activity,
            purpose = RewardedAdPurpose.SHUFFLE_BLOCKS,
            onRewardEarned = {
                val newTray = generator.generateTray(_uiState.value.board)
                _uiState.update { it.copy(tray = newTray) }
                soundEngine.playCoin()
                viewModelScope.launch { persistClassicState() }
                _snackbarEvent.tryEmit("Fresh blocks dealt!")
            },
            onUnavailable = {
                _snackbarEvent.tryEmit("Rewarded ad unavailable right now. Try again shortly.")
            }
        )
    }

    fun watchAdToDoubleDailyCoins(activity: Activity?) {
        val spec = _uiState.value.dailySpec ?: return
        adManager.showRewardedAd(
            activity = activity,
            purpose = RewardedAdPurpose.DOUBLE_DAILY_COINS,
            onRewardEarned = {
                viewModelScope.launch {
                    val bonus = repository.claimDoubleDailyChallengeCoins(spec.dateKey)
                    if (bonus > 0) {
                        soundEngine.playCoin()
                        _uiState.update { it.copy(dailyVictoryDoubleClaimed = true) }
                        _snackbarEvent.tryEmit("+$bonus Bonus Coins claimed!")
                    }
                }
            },
            onUnavailable = {
                _snackbarEvent.tryEmit("Rewarded ad unavailable right now.")
            }
        )
    }

    fun dismissDailyVictoryDialog() {
        _uiState.update { it.copy(showDailyVictoryDialog = false) }
        viewModelScope.launch {
            checkGameOverAfterStateChange()
        }
    }

    private suspend fun finalizeGameOver() {
        val st = _uiState.value
        _uiState.update { it.copy(isGameOver = true, showExtraLifeOffer = false) }
        if (!gameRecordedForRun) {
            gameRecordedForRun = true
            val durationSec = ((System.currentTimeMillis() - startTimeMs) / 1000L).coerceAtLeast(1L)
            repository.recordCompletedGame(
                score = st.score,
                linesCleared = st.linesClearedInRun,
                maxCombo = st.maxComboInRun,
                blocksPlaced = st.blocksPlacedInRun,
                mode = st.mode.name,
                durationSeconds = durationSec
            )
            // Participation coin reward for completed games
            val participationCoins = (st.score / 150).coerceIn(5, 30)
            repository.awardCoins(participationCoins, "Match Completion Bonus", "GAMEPLAY")
            if (st.mode == GameMode.CLASSIC) {
                repository.saveClassicGameSnapshot(null)
            }
        }
    }

    private suspend fun persistClassicState() {
        val st = _uiState.value
        if (st.mode != GameMode.CLASSIC || st.isGameOver) return
        val snapshot = SavedGameState(
            mode = GameMode.CLASSIC,
            board = st.board,
            tray = st.tray,
            score = st.score,
            comboCount = st.comboCount,
            linesCleared = st.linesClearedInRun,
            blocksPlaced = st.blocksPlacedInRun,
            multiClearCount = st.multiClearCountInRun,
            freeUndoUsed = st.freeUndoRemaining <= 0,
            extraLifeUsed = st.extraLifeUsed,
            elapsedSeconds = (System.currentTimeMillis() - startTimeMs) / 1000L
        )
        repository.saveClassicGameSnapshot(snapshot)
    }

    class Factory(
        private val repository: GameRepository,
        private val soundEngine: SoundEngine,
        private val adManager: AdManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository, soundEngine, adManager) as T
        }
    }
}
