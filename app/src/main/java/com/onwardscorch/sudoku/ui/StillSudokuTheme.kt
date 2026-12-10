package com.onwardscorch.sudoku.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal object SudokuColors {
    val canvas = Color(0xFFF5F4EF)
    val paper = Color(0xFFFFFEFC)
    val ink = Color(0xFF202821)
    val muted = Color(0xFF7C847B)
    val accent = Color(0xFF486B55)
    val accentSoft = Color(0xFFE1EADF)
    val related = Color(0xFFF0F3ED)
    val sameNumber = Color(0xFFE4EDE3)
    val grid = Color(0xFFD7DDD4)
    val gridStrong = Color(0xFF98A498)
    val border = Color(0xFFE2E3DC)
    val wrong = Color(0xFFB64E40)
    val wrongSoft = Color(0xFFFBE8E3)
}

private val StillColorScheme = lightColorScheme(
    primary = SudokuColors.accent,
    onPrimary = Color.White,
    secondary = SudokuColors.accent,
    onSecondary = Color.White,
    background = SudokuColors.canvas,
    onBackground = SudokuColors.ink,
    surface = SudokuColors.paper,
    onSurface = SudokuColors.ink,
    outline = SudokuColors.border
)

@Composable
fun StillSudokuTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = StillColorScheme, content = content)
}
