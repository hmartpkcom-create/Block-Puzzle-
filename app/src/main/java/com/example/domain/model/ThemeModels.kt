package com.example.domain.model

import androidx.compose.ui.graphics.Color

enum class GameThemeId(
    val storageKey: String,
    val displayName: String,
    val unlockCost: Int,
    val isDefaultUnlocked: Boolean = false
) {
    CLASSIC("classic", "Classic Color", 0, isDefaultUnlocked = true),
    NEON_GLOW("neon_glow", "Neon Glow", 250),
    OCEAN_BLUE("ocean_blue", "Ocean Blue", 300),
    SUNSET("sunset", "Sunset", 350),
    DARK_MODE("dark_mode", "Dark Mode", 200),
    GALAXY("galaxy", "Galaxy", 500)
}

data class BlockColorPalette(
    val core: Color,
    val light: Color,
    val shadow: Color,
    val glow: Color
)

data class GameThemeSpec(
    val id: GameThemeId,
    val bgTop: Color,
    val bgBottom: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val boardFrame: Color,
    val boardBackground: Color,
    val emptyCell: Color,
    val emptyCellBorder: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val blockPalettes: List<BlockColorPalette>
)

object GameThemes {
    val all: List<GameThemeSpec> = listOf(
        GameThemeSpec(
            id = GameThemeId.CLASSIC,
            bgTop = Color(0xFF141B3E),
            bgBottom = Color(0xFF212D63),
            surfaceCard = Color(0xFF1E2754),
            surfaceElevated = Color(0xFF27346D),
            boardFrame = Color(0xFF2D3B7A),
            boardBackground = Color(0xFF101633),
            emptyCell = Color(0xFF1A224B),
            emptyCellBorder = Color(0xFF2C3870),
            accentPrimary = Color(0xFF38BDF8),
            accentSecondary = Color(0xFFFBBF24),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFA5B4FC),
            blockPalettes = listOf(
                BlockColorPalette(Color(0xFF06B6D4), Color(0xFF67E8F9), Color(0xFF0E7490), Color(0xFF22D3EE)), // Cyan
                BlockColorPalette(Color(0xFFF97316), Color(0xFFFDBA74), Color(0xFFC2410C), Color(0xFFFB923C)), // Orange
                BlockColorPalette(Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFF047857), Color(0xFF34D399)), // Emerald
                BlockColorPalette(Color(0xFFF59E0B), Color(0xFFFDE047), Color(0xFFB45309), Color(0xFFFBBF24)), // Amber
                BlockColorPalette(Color(0xFF8B5CF6), Color(0xFFC4B5FD), Color(0xFF5B21B6), Color(0xFFA78BFA)), // Violet
                BlockColorPalette(Color(0xFFEC4899), Color(0xFFF9A8D4), Color(0xFF9D174D), Color(0xFFF472B6))  // Pink
            )
        ),
        GameThemeSpec(
            id = GameThemeId.NEON_GLOW,
            bgTop = Color(0xFF070B19),
            bgBottom = Color(0xFF140A2B),
            surfaceCard = Color(0xFF121631),
            surfaceElevated = Color(0xFF1C2147),
            boardFrame = Color(0xFF2A1D5E),
            boardBackground = Color(0xFF060814),
            emptyCell = Color(0xFF0F132B),
            emptyCellBorder = Color(0xFF292E5C),
            accentPrimary = Color(0xFF00F5D4),
            accentSecondary = Color(0xFFFF2A85),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFF93C5FD),
            blockPalettes = listOf(
                BlockColorPalette(Color(0xFF00E5FF), Color(0xFF80F3FF), Color(0xFF008394), Color(0xFF00FFFF)),
                BlockColorPalette(Color(0xFFFF2A85), Color(0xFFFF85B8), Color(0xFF990042), Color(0xFFFF4D97)),
                BlockColorPalette(Color(0xFF39FF14), Color(0xFF9EFF8A), Color(0xFF1A8F00), Color(0xFF62FF42)),
                BlockColorPalette(Color(0xFFFFE600), Color(0xFFFFF48A), Color(0xFF9E8E00), Color(0xFFFFEC3D)),
                BlockColorPalette(Color(0xFFBF5AF2), Color(0xFFE0A8FF), Color(0xFF6C1899), Color(0xFFD17BFF)),
                BlockColorPalette(Color(0xFFFF6B00), Color(0xFFFFAD70), Color(0xFF993E00), Color(0xFFFF852E))
            )
        ),
        GameThemeSpec(
            id = GameThemeId.OCEAN_BLUE,
            bgTop = Color(0xFF042235),
            bgBottom = Color(0xFF0A3D58),
            surfaceCard = Color(0xFF0A3047),
            surfaceElevated = Color(0xFF124463),
            boardFrame = Color(0xFF19587D),
            boardBackground = Color(0xFF031826),
            emptyCell = Color(0xFF08263A),
            emptyCellBorder = Color(0xFF164766),
            accentPrimary = Color(0xFF2DD4BF),
            accentSecondary = Color(0xFFFB7185),
            textPrimary = Color(0xFFF0FDFA),
            textSecondary = Color(0xFF99F6E4),
            blockPalettes = listOf(
                BlockColorPalette(Color(0xFF14B8A6), Color(0xFF5EEAD4), Color(0xFF0F766E), Color(0xFF2DD4BF)),
                BlockColorPalette(Color(0xFF0EA5E9), Color(0xFF7DD3FC), Color(0xFF0369A1), Color(0xFF38BDF8)),
                BlockColorPalette(Color(0xFFFB7185), Color(0xFFFDA4AF), Color(0xFFBE123C), Color(0xFFF43F5E)),
                BlockColorPalette(Color(0xFFFACC15), Color(0xFFFEF08A), Color(0xFFA16207), Color(0xFFFDE047)),
                BlockColorPalette(Color(0xFF34D399), Color(0xFFA7F3D0), Color(0xFF047857), Color(0xFF6EE7B7)),
                BlockColorPalette(Color(0xFF60A5FA), Color(0xFFBFDBFE), Color(0xFF1D4ED8), Color(0xFF93C5FD))
            )
        ),
        GameThemeSpec(
            id = GameThemeId.SUNSET,
            bgTop = Color(0xFF26102E),
            bgBottom = Color(0xFF521931),
            surfaceCard = Color(0xFF36143A),
            surfaceElevated = Color(0xFF4A1D47),
            boardFrame = Color(0xFF69254D),
            boardBackground = Color(0xFF1A0920),
            emptyCell = Color(0xFF2A1132),
            emptyCellBorder = Color(0xFF4E204E),
            accentPrimary = Color(0xFFFF8A47),
            accentSecondary = Color(0xFFF43F5E),
            textPrimary = Color(0xFFFFF7ED),
            textSecondary = Color(0xFFFDBA74),
            blockPalettes = listOf(
                BlockColorPalette(Color(0xFFFF6B35), Color(0xFFFFAC8C), Color(0xFFB3380A), Color(0xFFFF8559)),
                BlockColorPalette(Color(0xFFF43F5E), Color(0xFFFDA4AF), Color(0xFF9F1239), Color(0xFFFB7185)),
                BlockColorPalette(Color(0xFFF59E0B), Color(0xFFFDE047), Color(0xFFB45309), Color(0xFFFBBF24)),
                BlockColorPalette(Color(0xFFD946EF), Color(0xFFF5A3FF), Color(0xFF86198F), Color(0xFFE879F9)),
                BlockColorPalette(Color(0xFFFF9F1C), Color(0xFFFFCC80), Color(0xFFB36800), Color(0xFFFFB74D)),
                BlockColorPalette(Color(0xFFEC4899), Color(0xFFF9A8D4), Color(0xFF9D174D), Color(0xFFF472B6))
            )
        ),
        GameThemeSpec(
            id = GameThemeId.DARK_MODE,
            bgTop = Color(0xFF0B0D12),
            bgBottom = Color(0xFF161A24),
            surfaceCard = Color(0xFF181C26),
            surfaceElevated = Color(0xFF222836),
            boardFrame = Color(0xFF2E3648),
            boardBackground = Color(0xFF080A0E),
            emptyCell = Color(0xFF131720),
            emptyCellBorder = Color(0xFF262D3D),
            accentPrimary = Color(0xFF60A5FA),
            accentSecondary = Color(0xFF34D399),
            textPrimary = Color(0xFFF1F5F9),
            textSecondary = Color(0xFF94A3B8),
            blockPalettes = listOf(
                BlockColorPalette(Color(0xFF3B82F6), Color(0xFF93C5FD), Color(0xFF1D4ED8), Color(0xFF60A5FA)),
                BlockColorPalette(Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFF047857), Color(0xFF34D399)),
                BlockColorPalette(Color(0xFFF59E0B), Color(0xFFFCD34D), Color(0xFFB45309), Color(0xFFFBBF24)),
                BlockColorPalette(Color(0xFFEF4444), Color(0xFFFCA5A5), Color(0xFFB91C1C), Color(0xFFF87171)),
                BlockColorPalette(Color(0xFFA855F7), Color(0xFFD8B4FE), Color(0xFF7E22CE), Color(0xFFC084FC)),
                BlockColorPalette(Color(0xFF06B6D4), Color(0xFF67E8F9), Color(0xFF0E7490), Color(0xFF22D3EE))
            )
        ),
        GameThemeSpec(
            id = GameThemeId.GALAXY,
            bgTop = Color(0xFF09051A),
            bgBottom = Color(0xFF210F42),
            surfaceCard = Color(0xFF160C32),
            surfaceElevated = Color(0xFF24144E),
            boardFrame = Color(0xFF382073),
            boardBackground = Color(0xFF060312),
            emptyCell = Color(0xFF110929),
            emptyCellBorder = Color(0xFF2D1C5C),
            accentPrimary = Color(0xFFC084FC),
            accentSecondary = Color(0xFFFDE047),
            textPrimary = Color(0xFFFAF5FF),
            textSecondary = Color(0xFFD8B4FE),
            blockPalettes = listOf(
                BlockColorPalette(Color(0xFF9333EA), Color(0xFFD8B4FE), Color(0xFF581C87), Color(0xFFA855F7)),
                BlockColorPalette(Color(0xFF06B6D4), Color(0xFF67E8F9), Color(0xFF0E7490), Color(0xFF22D3EE)),
                BlockColorPalette(Color(0xFFEAB308), Color(0xFFFEF08A), Color(0xFF854D0E), Color(0xFFFACC15)),
                BlockColorPalette(Color(0xFFF43F5E), Color(0xFFFDA4AF), Color(0xFF9F1239), Color(0xFFFB7185)),
                BlockColorPalette(Color(0xFF3B82F6), Color(0xFF93C5FD), Color(0xFF1D4ED8), Color(0xFF60A5FA)),
                BlockColorPalette(Color(0xFF2DD4BF), Color(0xFF99F6E4), Color(0xFF0F766E), Color(0xFF5EEAD4))
            )
        )
    )

    fun byId(id: GameThemeId): GameThemeSpec = all.firstOrNull { it.id == id } ?: all.first()

    fun byKey(key: String): GameThemeSpec {
        val id = GameThemeId.entries.firstOrNull { it.storageKey == key } ?: GameThemeId.CLASSIC
        return byId(id)
    }
}
