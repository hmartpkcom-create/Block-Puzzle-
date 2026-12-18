package com.example.domain.engine

import com.example.domain.model.BlockPiece
import com.example.domain.model.BlockShape
import com.example.domain.model.CellState
import com.example.domain.model.ClearResult
import com.example.domain.model.GridPoint
import com.example.domain.model.PlacementPreview
import kotlin.random.Random

object GameEngine {
    const val BOARD_SIZE = 8
    const val TOTAL_CELLS = BOARD_SIZE * BOARD_SIZE

    fun createEmptyBoard(): List<CellState> = List(TOTAL_CELLS) { CellState() }

    /**
     * Creates a lightly seeded 8x8 board for Daily Challenge variety, leaving plenty of open lines.
     */
    fun createSeededDailyBoard(seed: Long, paletteSize: Int = 6): List<CellState> {
        val rng = Random(seed)
        val board = MutableList(TOTAL_CELLS) { CellState() }
        // Place 10-14 scattered cells avoiding full rows/cols
        val targetCount = rng.nextInt(10, 15)
        var placed = 0
        var attempts = 0
        while (placed < targetCount && attempts < 100) {
            attempts++
            val r = rng.nextInt(BOARD_SIZE)
            val c = rng.nextInt(BOARD_SIZE)
            val idx = index(r, c)
            if (!board[idx].occupied) {
                val rowFilled = (0 until BOARD_SIZE).count { col -> board[index(r, col)].occupied }
                val colFilled = (0 until BOARD_SIZE).count { row -> board[index(row, c)].occupied }
                if (rowFilled < 5 && colFilled < 5) {
                    board[idx] = CellState(occupied = true, colorIndex = rng.nextInt(paletteSize))
                    placed++
                }
            }
        }
        return board
    }

    fun index(row: Int, col: Int): Int = row * BOARD_SIZE + col

    fun isInBounds(row: Int, col: Int): Boolean =
        row in 0 until BOARD_SIZE && col in 0 until BOARD_SIZE

    fun canPlace(
        board: List<CellState>,
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int
    ): Boolean {
        for (cell in shape.cells) {
            val r = anchorRow + cell.row
            val c = anchorCol + cell.col
            if (!isInBounds(r, c)) return false
            if (board[index(r, c)].occupied) return false
        }
        return true
    }

    fun canShapeFitAnywhere(board: List<CellState>, shape: BlockShape): Boolean {
        val maxRow = BOARD_SIZE - shape.rows
        val maxCol = BOARD_SIZE - shape.cols
        if (maxRow < 0 || maxCol < 0) return false
        for (r in 0..maxRow) {
            for (c in 0..maxCol) {
                if (canPlace(board, shape, r, c)) return true
            }
        }
        return false
    }

    fun isGameOver(board: List<CellState>, tray: List<BlockPiece?>): Boolean {
        val remaining = tray.filterNotNull()
        if (remaining.isEmpty()) return false
        return remaining.none { piece -> canShapeFitAnywhere(board, piece.shape) }
    }

    /**
     * Computes placement preview including any rows/columns that would be completed on drop.
     */
    fun computePreview(
        board: List<CellState>,
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int
    ): PlacementPreview {
        val cells = shape.cells.map { GridPoint(anchorRow + it.row, anchorCol + it.col) }
        val inBounds = cells.all { isInBounds(it.row, it.col) }
        val valid = inBounds && cells.all { !board[index(it.row, it.col)].occupied }

        if (!valid) {
            return PlacementPreview(
                anchorRow = anchorRow,
                anchorCol = anchorCol,
                isValid = false,
                previewCells = cells.filter { isInBounds(it.row, it.col) }.toSet(),
                willClearRows = emptySet(),
                willClearCols = emptySet()
            )
        }

        val cellSet = cells.toSet()
        val clearRows = mutableSetOf<Int>()
        val clearCols = mutableSetOf<Int>()

        for (r in 0 until BOARD_SIZE) {
            val rowComplete = (0 until BOARD_SIZE).all { c ->
                board[index(r, c)].occupied || GridPoint(r, c) in cellSet
            }
            if (rowComplete) clearRows.add(r)
        }
        for (c in 0 until BOARD_SIZE) {
            val colComplete = (0 until BOARD_SIZE).all { r ->
                board[index(r, c)].occupied || GridPoint(r, c) in cellSet
            }
            if (colComplete) clearCols.add(c)
        }

        return PlacementPreview(
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            isValid = true,
            previewCells = cellSet,
            willClearRows = clearRows,
            willClearCols = clearCols
        )
    }

    /**
     * Places the piece onto the board, clears completed rows/columns, and calculates score + combo + coins.
     */
    fun placePiece(
        board: List<CellState>,
        piece: BlockPiece,
        anchorRow: Int,
        anchorCol: Int,
        currentCombo: Int
    ): ClearResult {
        require(canPlace(board, piece.shape, anchorRow, anchorCol)) {
            "Invalid placement at ($anchorRow, $anchorCol) for ${piece.shape.id}"
        }

        val working = board.toMutableList()
        for (cell in piece.shape.cells) {
            val r = anchorRow + cell.row
            val c = anchorCol + cell.col
            working[index(r, c)] = CellState(occupied = true, colorIndex = piece.colorIndex)
        }

        val clearedRows = mutableSetOf<Int>()
        val clearedCols = mutableSetOf<Int>()

        for (r in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { c -> working[index(r, c)].occupied }) {
                clearedRows.add(r)
            }
        }
        for (c in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { r -> working[index(r, c)].occupied }) {
                clearedCols.add(c)
            }
        }

        val totalLines = clearedRows.size + clearedCols.size
        val clearedCells = mutableListOf<Pair<GridPoint, Int>>()

        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                if (r in clearedRows || c in clearedCols) {
                    val idx = index(r, c)
                    clearedCells.add(GridPoint(r, c) to working[idx].colorIndex)
                    working[idx] = CellState(occupied = false, colorIndex = 0)
                }
            }
        }

        val placementPoints = piece.shape.cellCount * 10
        val newCombo = if (totalLines > 0) currentCombo + 1 else 0

        val baseLinePoints = when (totalLines) {
            0 -> 0
            1 -> 100
            2 -> 300
            3 -> 600
            4 -> 1000
            else -> 1000 + (totalLines - 4) * 400
        }

        val comboMultiplier = if (newCombo > 1) 1.0 + (newCombo - 1) * 0.5 else 1.0
        val linePoints = (baseLinePoints * comboMultiplier).toInt()
        val totalPoints = placementPoints + linePoints

        // In-game coins earned: 2 coins per line cleared + combo bonus
        val coinsEarned = if (totalLines > 0) {
            totalLines * 3 + if (newCombo > 1) newCombo * 2 else 0
        } else 0

        return ClearResult(
            newBoard = working,
            clearedRows = clearedRows,
            clearedCols = clearedCols,
            clearedCells = clearedCells,
            totalLinesCleared = totalLines,
            pointsEarned = totalPoints,
            newCombo = newCombo,
            coinsEarned = coinsEarned
        )
    }

    /**
     * Extra Life rescue: clears a 4x4 central zone (rows 2..5, cols 2..5) so the player can continue smoothly.
     */
    fun applyExtraLifeRescue(board: List<CellState>): List<CellState> {
        val working = board.toMutableList()
        for (r in 2..5) {
            for (c in 2..5) {
                working[index(r, c)] = CellState(occupied = false, colorIndex = 0)
            }
        }
        return working
    }
}
