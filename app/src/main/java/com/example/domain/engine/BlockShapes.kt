package com.example.domain.engine

import com.example.domain.model.BlockShape
import com.example.domain.model.GridPoint

object BlockShapes {
    private fun shape(id: String, weight: Int, vararg coords: Pair<Int, Int>): BlockShape =
        BlockShape(
            id = id,
            cells = coords.map { (r, c) -> GridPoint(r, c) },
            weight = weight
        )

    val allShapes: List<BlockShape> = listOf(
        // Singles & Lines
        shape("dot_1x1", 8, 0 to 0),
        shape("h_1x2", 12, 0 to 0, 0 to 1),
        shape("v_2x1", 12, 0 to 0, 1 to 0),
        shape("h_1x3", 14, 0 to 0, 0 to 1, 0 to 2),
        shape("v_3x1", 14, 0 to 0, 1 to 0, 2 to 0),
        shape("h_1x4", 10, 0 to 0, 0 to 1, 0 to 2, 0 to 3),
        shape("v_4x1", 10, 0 to 0, 1 to 0, 2 to 0, 3 to 0),
        shape("h_1x5", 6, 0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4),
        shape("v_5x1", 6, 0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0),

        // Squares & Rectangles
        shape("sq_2x2", 15, 0 to 0, 0 to 1, 1 to 0, 1 to 1),
        shape("rect_2x3", 7, 0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2),
        shape("rect_3x2", 7, 0 to 0, 0 to 1, 1 to 0, 1 to 1, 2 to 0, 2 to 1),
        shape("sq_3x3", 5,
            0 to 0, 0 to 1, 0 to 2,
            1 to 0, 1 to 1, 1 to 2,
            2 to 0, 2 to 1, 2 to 2
        ),

        // Small Corners (3 cells)
        shape("c3_tl", 12, 0 to 0, 0 to 1, 1 to 0),
        shape("c3_tr", 12, 0 to 0, 0 to 1, 1 to 1),
        shape("c3_bl", 12, 0 to 0, 1 to 0, 1 to 1),
        shape("c3_br", 12, 0 to 1, 1 to 0, 1 to 1),

        // Big 3x3 Corners (5 cells)
        shape("c5_tl", 5, 0 to 0, 0 to 1, 0 to 2, 1 to 0, 2 to 0),
        shape("c5_tr", 5, 0 to 0, 0 to 1, 0 to 2, 1 to 2, 2 to 2),
        shape("c5_bl", 5, 0 to 0, 1 to 0, 2 to 0, 2 to 1, 2 to 2),
        shape("c5_br", 5, 0 to 2, 1 to 2, 2 to 0, 2 to 1, 2 to 2),

        // Classic L & J Tetrominoes (4 cells)
        shape("l_0", 9, 0 to 0, 1 to 0, 2 to 0, 2 to 1),
        shape("l_90", 9, 0 to 0, 0 to 1, 0 to 2, 1 to 0),
        shape("l_180", 9, 0 to 0, 0 to 1, 1 to 1, 2 to 1),
        shape("l_270", 9, 0 to 2, 1 to 0, 1 to 1, 1 to 2),

        shape("j_0", 9, 0 to 1, 1 to 1, 2 to 0, 2 to 1),
        shape("j_90", 9, 0 to 0, 1 to 0, 1 to 1, 1 to 2),
        shape("j_180", 9, 0 to 0, 0 to 1, 1 to 0, 2 to 0),
        shape("j_270", 9, 0 to 0, 0 to 1, 0 to 2, 1 to 2),

        // T Tetrominoes (4 cells)
        shape("t_up", 9, 0 to 1, 1 to 0, 1 to 1, 1 to 2),
        shape("t_down", 9, 0 to 0, 0 to 1, 0 to 2, 1 to 1),
        shape("t_left", 9, 0 to 1, 1 to 0, 1 to 1, 2 to 1),
        shape("t_right", 9, 0 to 0, 1 to 0, 1 to 1, 2 to 0),

        // S & Z Tetrominoes (4 cells)
        shape("s_h", 8, 0 to 1, 0 to 2, 1 to 0, 1 to 1),
        shape("s_v", 8, 0 to 0, 1 to 0, 1 to 1, 2 to 1),
        shape("z_h", 8, 0 to 0, 0 to 1, 1 to 1, 1 to 2),
        shape("z_v", 8, 0 to 1, 1 to 0, 1 to 1, 2 to 0)
    )
}
