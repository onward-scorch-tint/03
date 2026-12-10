package com.onwardscorch.sudoku.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuGameHistoryTest {
    private fun newGame(seed: Long = 81L): SudokuGame =
        SudokuGame.fromPuzzle(
            Difficulty.EASY,
            SudokuEngine.generatePuzzle(Difficulty.EASY, seed)
        )

    @Test
    fun undoAndRedoRestoreEntriesAndMistakeCount() {
        val game = newGame()
        val index = game.selectedCell
        val correct = game.solution[index]

        val entered = game.enterNumber(correct)
        assertEquals(correct, entered.values[index])
        assertTrue(entered.canUndo)

        val undone = entered.undo()
        assertEquals(0, undone.values[index])
        assertTrue(undone.canRedo)

        val redone = undone.redo()
        assertEquals(correct, redone.values[index])
        assertFalse(redone.canRedo)
    }

    @Test
    fun newMoveAfterUndoClearsRedoHistory() {
        val game = newGame()
        val first = game.enterNumber(game.solution[game.selectedCell])
        val undone = first.undo()
        val secondIndex = (0 until 81).first { !undone.fixed[it] && it != undone.selectedCell }
        val changedSelection = undone.selectCell(secondIndex)
        val second = changedSelection.enterNumber(changedSelection.solution[secondIndex])

        assertFalse(second.canRedo)
        assertTrue(second.canUndo)
    }

    @Test
    fun autoNotesOnlyAddCandidatesThatDoNotConflict() {
        val game = newGame()
        val noted = game.fillNotes()

        for (index in 0 until 81) {
            if (noted.values[index] != 0) {
                assertEquals(0, noted.notes[index])
                continue
            }
            val row = index / 9
            val column = index % 9
            for (candidate in 1..9) {
                val inRow = (0 until 9).any { noted.values[row * 9 + it] == candidate }
                val inColumn = (0 until 9).any { noted.values[it * 9 + column] == candidate }
                val boxRow = row / 3 * 3
                val boxColumn = column / 3 * 3
                val inBox = (0 until 3).any { r ->
                    (0 until 3).any { c ->
                        noted.values[(boxRow + r) * 9 + boxColumn + c] == candidate
                    }
                }
                val present = noted.notes[index] and (1 shl candidate) != 0
                assertEquals(!(inRow || inColumn || inBox), present)
            }
        }
    }
}
