package com.onwardscorch.sudoku.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuEngineTest {
    @Test
    fun generatedPuzzlesAreValidAndHaveOneSolution() {
        Difficulty.entries.forEach { difficulty ->
            val puzzle = SudokuEngine.generatePuzzle(
                difficulty,
                seed = 20261210L + difficulty.ordinal
            )
            assertEquals(81, puzzle.cells.size)
            assertEquals(81, puzzle.solution.size)
            assertTrue(SudokuEngine.isConsistent(puzzle.cells))
            assertTrue(SudokuEngine.isSolved(puzzle.solution))
            assertEquals(1, SudokuEngine.countSolutions(puzzle.cells))
            assertEquals(difficulty.emptyCells, puzzle.cells.count { it == 0 })
        }
    }

    @Test
    fun fixedSeedAlwaysProducesTheSameDailyPuzzle() {
        val first = SudokuEngine.generatePuzzle(Difficulty.MEDIUM, seed = 20261210L)
        val second = SudokuEngine.generatePuzzle(Difficulty.MEDIUM, seed = 20261210L)

        assertEquals(first.cells, second.cells)
        assertEquals(first.solution, second.solution)
    }

    @Test
    fun inconsistentGridHasNoSolutions() {
        val puzzle = SudokuEngine.generatePuzzle(Difficulty.EASY, seed = 42L)
        val invalid = puzzle.cells.toMutableList()
        val givenIndex = invalid.indexOfFirst { it != 0 }
        val rowStart = givenIndex / 9 * 9
        val duplicateIndex = (rowStart until rowStart + 9).first {
            it != givenIndex && invalid[it] == 0
        }
        invalid[duplicateIndex] = invalid[givenIndex]

        assertFalse(SudokuEngine.isConsistent(invalid))
        assertEquals(0, SudokuEngine.countSolutions(invalid))
    }

    @Test
    fun givenCellsCannotBeChanged() {
        val game = SudokuGame.fromPuzzle(
            Difficulty.EASY,
            SudokuEngine.generatePuzzle(Difficulty.EASY, seed = 7L)
        )
        val givenIndex = game.fixed.indexOfFirst { it }
        val unchanged = game.selectCell(givenIndex).enterNumber(9)
        assertEquals(game.values, unchanged.values)
    }

    @Test
    fun incorrectEntryIsCountedAndCanBeCorrected() {
        val puzzle = SudokuEngine.generatePuzzle(Difficulty.EASY, seed = 8L)
        val game = SudokuGame.fromPuzzle(Difficulty.EASY, puzzle)
        val index = game.selectedCell
        val wrongNumber = (1..9).first { it != puzzle.solution[index] }

        val incorrect = game.enterNumber(wrongNumber)
        val corrected = incorrect.enterNumber(puzzle.solution[index])

        assertEquals(1, incorrect.mistakes)
        assertEquals(wrongNumber, incorrect.values[index])
        assertEquals(puzzle.solution[index], corrected.values[index])
        assertEquals(1, corrected.mistakes)
    }

    @Test
    fun pencilMarksToggleWithoutChangingCellValue() {
        val game = SudokuGame.fromPuzzle(
            Difficulty.EASY,
            SudokuEngine.generatePuzzle(Difficulty.EASY, seed = 9L)
        )
        val index = game.selectedCell
        val withNotes = game.toggleNoteMode().enterNumber(4)
        val withoutNotes = withNotes.enterNumber(4)

        assertEquals(0, withNotes.values[index])
        assertEquals(1 shl 4, withNotes.notes[index])
        assertEquals(0, withoutNotes.notes[index])
    }

    @Test
    fun hintFillsAnEmptyCellWithTheSolution() {
        val game = SudokuGame.fromPuzzle(
            Difficulty.EASY,
            SudokuEngine.generatePuzzle(Difficulty.EASY, seed = 10L)
        )
        val selected = game.selectedCell
        val hinted = game.revealHint()

        assertEquals(game.solution[selected], hinted.values[selected])
        assertEquals(0, hinted.mistakes)
    }
}
