package com.onwardscorch.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.onwardscorch.sudoku.ui.StillSudokuTheme
import com.onwardscorch.sudoku.ui.SudokuApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StillSudokuTheme {
                SudokuApp()
            }
        }
    }
}
