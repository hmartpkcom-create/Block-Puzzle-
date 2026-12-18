package com.example.domain.engine

import com.example.domain.model.BlockPiece
import com.example.domain.model.BlockShape
import com.example.domain.model.CellState
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

class PieceGenerator(
    private val random: Random = Random.Default
) {
    private val idGenerator = AtomicLong(System.currentTimeMillis())

    fun generateTray(board: List<CellState>, paletteSize: Int = 6): List<BlockPiece> {
        val occupiedRatio = board.count { it.occupied }.toFloat() / GameEngine.TOTAL_CELLS
        val placeableShapes = BlockShapes.allShapes.filter { shape ->
            GameEngine.canShapeFitAnywhere(board, shape)
        }

        // Prevent impossible trays: ensure at least 1 piece fits if ANY shape can fit on the board
        val chosen = mutableListOf<BlockPiece>()
        var largeCount = 0

        for (slot in 0 until 3) {
            val mustFit = (slot == 0 && placeableShapes.isNotEmpty())
            val candidatePool = when {
                mustFit -> {
                    // Prefer moderate or small fitting shapes when board gets crowded
                    val smallOrMed = placeableShapes.filter { it.cellCount <= 4 }
                    if (occupiedRatio > 0.55f && smallOrMed.isNotEmpty()) smallOrMed else placeableShapes
                }
                occupiedRatio > 0.62f -> {
                    val relief = BlockShapes.allShapes.filter { it.cellCount <= 4 }
                    relief.ifEmpty { BlockShapes.allShapes }
                }
                largeCount >= 1 -> {
                    // Don't flood tray with multiple 5+ cell mega blocks
                    BlockShapes.allShapes.filter { it.cellCount <= 5 }
                }
                else -> BlockShapes.allShapes
            }

            val shape = pickWeighted(candidatePool)
            if (shape.cellCount >= 6) largeCount++

            val colorIndex = random.nextInt(paletteSize)
            chosen.add(
                BlockPiece(
                    instanceId = idGenerator.incrementAndGet(),
                    shape = shape,
                    colorIndex = colorIndex
                )
            )
        }

        // Shuffle tray order so the guaranteed-fitting piece isn't always slot 0
        return chosen.shuffled(random)
    }

    private fun pickWeighted(pool: List<BlockShape>): BlockShape {
        val totalWeight = pool.sumOf { it.weight }.coerceAtLeast(1)
        var roll = random.nextInt(totalWeight)
        for (shape in pool) {
            roll -= shape.weight
            if (roll < 0) return shape
        }
        return pool.first()
    }
}
