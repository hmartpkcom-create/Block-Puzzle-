package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class GridPoint(val row: Int, val col: Int)

@Serializable
data class BlockShape(
    val id: String,
    val cells: List<GridPoint>,
    val weight: Int = 10
) {
    val rows: Int = (cells.maxOfOrNull { it.row } ?: 0) + 1
    val cols: Int = (cells.maxOfOrNull { it.col } ?: 0) + 1
    val cellCount: Int = cells.size
}

@Serializable
data class BlockPiece(
    val instanceId: Long,
    val shape: BlockShape,
    val colorIndex: Int
)

@Serializable
data class CellState(
    val occupied: Boolean = false,
    val colorIndex: Int = 0
)

@Serializable
enum class GameMode {
    CLASSIC,
    DAILY_CHALLENGE
}

@Serializable
data class BoardSnapshot(
    val board: List<CellState>,
    val tray: List<BlockPiece?>,
    val score: Int,
    val comboCount: Int,
    val linesCleared: Int,
    val blocksPlaced: Int,
    val multiClearCount: Int
)

@Serializable
data class SavedGameState(
    val mode: GameMode = GameMode.CLASSIC,
    val board: List<CellState>,
    val tray: List<BlockPiece?>,
    val score: Int,
    val comboCount: Int,
    val linesCleared: Int,
    val blocksPlaced: Int,
    val multiClearCount: Int,
    val freeUndoUsed: Boolean,
    val extraLifeUsed: Boolean,
    val elapsedSeconds: Long,
    val dailyDateKey: String = ""
)

data class PlacementPreview(
    val anchorRow: Int,
    val anchorCol: Int,
    val isValid: Boolean,
    val previewCells: Set<GridPoint>,
    val willClearRows: Set<Int>,
    val willClearCols: Set<Int>
)

data class ClearResult(
    val newBoard: List<CellState>,
    val clearedRows: Set<Int>,
    val clearedCols: Set<Int>,
    val clearedCells: List<Pair<GridPoint, Int>>,
    val totalLinesCleared: Int,
    val pointsEarned: Int,
    val newCombo: Int,
    val coinsEarned: Int
)
