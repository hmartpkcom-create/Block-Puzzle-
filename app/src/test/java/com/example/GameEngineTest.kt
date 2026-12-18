package com.example

import com.example.domain.engine.BlockShapes
import com.example.domain.engine.GameEngine
import com.example.domain.engine.PieceGenerator
import com.example.domain.model.BlockPiece
import com.example.domain.model.CellState
import com.example.domain.model.GridPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    @Test
    fun `canPlace rejects out of bounds and occupied cells`() {
        val board = GameEngine.createEmptyBoard().toMutableList()
        board[GameEngine.index(0, 0)] = CellState(occupied = true, colorIndex = 1)

        val sq2x2 = BlockShapes.allShapes.first { it.id == "sq_2x2" }
        assertFalse(GameEngine.canPlace(board, sq2x2, 0, 0)) // overlaps (0,0)
        assertFalse(GameEngine.canPlace(board, sq2x2, 7, 7)) // out of bounds
        assertTrue(GameEngine.canPlace(board, sq2x2, 0, 1))  // valid
    }

    @Test
    fun `placePiece clears simultaneous row and column and awards combo`() {
        val board = GameEngine.createEmptyBoard().toMutableList()
        // Fill row 0 except (0, 0)
        for (c in 1 until GameEngine.BOARD_SIZE) {
            board[GameEngine.index(0, c)] = CellState(occupied = true, colorIndex = 0)
        }
        // Fill col 0 except (0, 0)
        for (r in 1 until GameEngine.BOARD_SIZE) {
            board[GameEngine.index(r, 0)] = CellState(occupied = true, colorIndex = 1)
        }

        val dot = BlockPiece(
            instanceId = 1L,
            shape = BlockShapes.allShapes.first { it.id == "dot_1x1" },
            colorIndex = 2
        )

        val result = GameEngine.placePiece(board, dot, 0, 0, currentCombo = 0)
        assertEquals(2, result.totalLinesCleared)
        assertTrue(0 in result.clearedRows)
        assertTrue(0 in result.clearedCols)
        assertEquals(1, result.newCombo)
        // 10 placement + 300 double-line bonus = 310
        assertEquals(310, result.pointsEarned)
        assertTrue(result.newBoard.all { !it.occupied })
    }

    @Test
    fun `consecutive line clears increase combo multiplier`() {
        val board = GameEngine.createEmptyBoard().toMutableList()
        for (c in 1 until GameEngine.BOARD_SIZE) {
            board[GameEngine.index(3, c)] = CellState(occupied = true, colorIndex = 0)
        }
        val dot = BlockPiece(2L, BlockShapes.allShapes.first { it.id == "dot_1x1" }, 0)
        val result = GameEngine.placePiece(board, dot, 3, 0, currentCombo = 2)

        assertEquals(3, result.newCombo)
        // 10 + 100 * (1 + 0.5 * (3 - 1)) = 10 + 200 = 210
        assertEquals(210, result.pointsEarned)
    }

    @Test
    fun `isGameOver detects when no piece in tray can fit`() {
        val board = MutableList(GameEngine.TOTAL_CELLS) { CellState(occupied = true, colorIndex = 0) }
        // Leave only a 1x1 hole
        board[GameEngine.index(4, 4)] = CellState(occupied = false)

        val sq2x2 = BlockPiece(3L, BlockShapes.allShapes.first { it.id == "sq_2x2" }, 0)
        val line3 = BlockPiece(4L, BlockShapes.allShapes.first { it.id == "h_1x3" }, 1)

        assertTrue(GameEngine.isGameOver(board, listOf(sq2x2, line3, null)))
        val dot = BlockPiece(5L, BlockShapes.allShapes.first { it.id == "dot_1x1" }, 2)
        assertFalse(GameEngine.isGameOver(board, listOf(sq2x2, dot, null)))
    }

    @Test
    fun `extra life rescue clears center 4x4 grid`() {
        val board = MutableList(GameEngine.TOTAL_CELLS) { CellState(occupied = true, colorIndex = 3) }
        val rescued = GameEngine.applyExtraLifeRescue(board)

        for (r in 2..5) {
            for (c in 2..5) {
                assertFalse("Expected ($r,$c) cleared", rescued[GameEngine.index(r, c)].occupied)
            }
        }
        assertTrue(rescued[GameEngine.index(0, 0)].occupied)
    }

    @Test
    fun `piece generator deals 3 pieces and guarantees at least 1 fits on sparse board`() {
        val generator = PieceGenerator(Random(42))
        val board = GameEngine.createEmptyBoard().toMutableList()
        // Fill almost entire board leaving a 2x2 area at (6,6)..(7,7)
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (!(r >= 6 && c >= 6)) {
                    board[GameEngine.index(r, c)] = CellState(occupied = true, colorIndex = 0)
                }
            }
        }

        val tray = generator.generateTray(board)
        assertEquals(3, tray.size)
        assertFalse(GameEngine.isGameOver(board, tray))
    }
}
