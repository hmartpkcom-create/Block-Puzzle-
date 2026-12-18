package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.domain.model.GameThemeSpec
import com.example.domain.model.GameThemes

val LocalGameTheme = staticCompositionLocalOf { GameThemes.all.first() }

@Composable
fun BlockPuzzleProTheme(
    themeSpec: GameThemeSpec = GameThemes.all.first(),
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = themeSpec.accentPrimary,
        secondary = themeSpec.accentSecondary,
        tertiary = GoldCoin,
        background = themeSpec.bgTop,
        surface = themeSpec.surfaceCard,
        surfaceVariant = themeSpec.surfaceElevated,
        onPrimary = themeSpec.bgTop,
        onSecondary = themeSpec.bgTop,
        onBackground = themeSpec.textPrimary,
        onSurface = themeSpec.textPrimary,
        onSurfaceVariant = themeSpec.textSecondary,
        error = CoralDanger
    )

    CompositionLocalProvider(LocalGameTheme provides themeSpec) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
