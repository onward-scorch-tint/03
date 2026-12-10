package com.onwardscorch.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.onwardscorch.sudoku.data.GameStore
import com.onwardscorch.sudoku.ui.StillSudokuTheme
import com.onwardscorch.sudoku.ui.SudokuApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val store = remember { GameStore(this@MainActivity) }
            var darkTheme by remember { mutableStateOf(store.loadDarkTheme()) }

            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            StillSudokuTheme(darkTheme = darkTheme) {
                SudokuApp(
                    isDarkTheme = darkTheme,
                    onToggleTheme = {
                        val next = !darkTheme
                        darkTheme = next
                        store.saveDarkTheme(next)
                    }
                )
            }
        }
    }
}
