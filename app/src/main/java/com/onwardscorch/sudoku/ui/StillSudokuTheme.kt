package com.onwardscorch.sudoku.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private data class SudokuPalette(
    val canvas: Color,
    val paper: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val accentSoft: Color,
    val related: Color,
    val sameNumber: Color,
    val grid: Color,
    val gridStrong: Color,
    val border: Color,
    val wrong: Color,
    val wrongSoft: Color
)

private val LightPalette = SudokuPalette(
    canvas = Color(0xFFF5F4EF),
    paper = Color(0xFFFFFEFC),
    ink = Color(0xFF202821),
    muted = Color(0xFF7C847B),
    accent = Color(0xFF486B55),
    accentSoft = Color(0xFFE1EADF),
    related = Color(0xFFF0F3ED),
    sameNumber = Color(0xFFE4EDE3),
    grid = Color(0xFFD7DDD4),
    gridStrong = Color(0xFF98A498),
    border = Color(0xFFE2E3DC),
    wrong = Color(0xFFB64E40),
    wrongSoft = Color(0xFFFBE8E3)
)

private val DarkPalette = SudokuPalette(
    canvas = Color(0xFF111712),
    paper = Color(0xFF1B241D),
    ink = Color(0xFFE8EEE7),
    muted = Color(0xFFA0ADA0),
    accent = Color(0xFFA6C5A8),
    accentSoft = Color(0xFF2C4532),
    related = Color(0xFF222D24),
    sameNumber = Color(0xFF2C3D2F),
    grid = Color(0xFF38463A),
    gridStrong = Color(0xFF758A77),
    border = Color(0xFF354237),
    wrong = Color(0xFFFF9A8D),
    wrongSoft = Color(0xFF472B28)
)

private val LocalSudokuPalette = staticCompositionLocalOf { LightPalette }

internal object SudokuColors {
    val canvas: Color @Composable get() = LocalSudokuPalette.current.canvas
    val paper: Color @Composable get() = LocalSudokuPalette.current.paper
    val ink: Color @Composable get() = LocalSudokuPalette.current.ink
    val muted: Color @Composable get() = LocalSudokuPalette.current.muted
    val accent: Color @Composable get() = LocalSudokuPalette.current.accent
    val accentSoft: Color @Composable get() = LocalSudokuPalette.current.accentSoft
    val related: Color @Composable get() = LocalSudokuPalette.current.related
    val sameNumber: Color @Composable get() = LocalSudokuPalette.current.sameNumber
    val grid: Color @Composable get() = LocalSudokuPalette.current.grid
    val gridStrong: Color @Composable get() = LocalSudokuPalette.current.gridStrong
    val border: Color @Composable get() = LocalSudokuPalette.current.border
    val wrong: Color @Composable get() = LocalSudokuPalette.current.wrong
    val wrongSoft: Color @Composable get() = LocalSudokuPalette.current.wrongSoft
}

@Composable
fun StillSudokuTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color(0xFF152118),
            secondary = palette.accent,
            onSecondary = Color(0xFF152118),
            background = palette.canvas,
            onBackground = palette.ink,
            surface = palette.paper,
            onSurface = palette.ink,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            secondary = palette.accent,
            onSecondary = Color.White,
            background = palette.canvas,
            onBackground = palette.ink,
            surface = palette.paper,
            onSurface = palette.ink,
            outline = palette.border
        )
    }

    CompositionLocalProvider(LocalSudokuPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
