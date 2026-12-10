package com.onwardscorch.sudoku.core

data class SudokuGame(
    val difficulty: Difficulty,
    val puzzle: List<Int>,
    val solution: List<Int>,
    val values: List<Int>,
    val fixed: List<Boolean>,
    val notes: List<Int>,
    val selectedCell: Int,
    val noteMode: Boolean = false,
    val mistakes: Int = 0,
    val elapsedSeconds: Long = 0L,
    val completed: Boolean = false
) {
    fun selectCell(index: Int): SudokuGame =
        if (index in 0 until 81) copy(selectedCell = index) else this

    fun enterNumber(number: Int): SudokuGame {
        if (completed || number !in 1..9 || selectedCell !in 0 until 81) return this
        if (fixed[selectedCell]) return this

        if (noteMode) {
            if (values[selectedCell] != 0) return this
            val updatedNotes = notes.toMutableList()
            updatedNotes[selectedCell] = updatedNotes[selectedCell] xor (1 shl number)
            return copy(notes = updatedNotes)
        }

        if (values[selectedCell] == number) return this

        val updatedValues = values.toMutableList()
        updatedValues[selectedCell] = number
        val updatedNotes = notes.toMutableList()
        updatedNotes[selectedCell] = 0

        return copy(
            values = updatedValues,
            notes = updatedNotes,
            mistakes = mistakes + if (number == solution[selectedCell]) 0 else 1,
            completed = updatedValues == solution
        )
    }

    fun eraseSelectedCell(): SudokuGame {
        if (completed || selectedCell !in 0 until 81 || fixed[selectedCell]) return this
        if (values[selectedCell] == 0 && notes[selectedCell] == 0) return this

        val updatedValues = values.toMutableList()
        val updatedNotes = notes.toMutableList()
        updatedValues[selectedCell] = 0
        updatedNotes[selectedCell] = 0
        return copy(values = updatedValues, notes = updatedNotes)
    }

    fun toggleNoteMode(): SudokuGame =
        if (completed) this else copy(noteMode = !noteMode)

    fun revealHint(): SudokuGame {
        if (completed) return this

        val target = if (
            selectedCell in 0 until 81 &&
            !fixed[selectedCell] &&
            values[selectedCell] == 0
        ) {
            selectedCell
        } else {
            values.indexOfFirst { it == 0 }
        }

        if (target !in 0 until 81) return this

        val updatedValues = values.toMutableList()
        val updatedNotes = notes.toMutableList()
        updatedValues[target] = solution[target]
        updatedNotes[target] = 0

        return copy(
            values = updatedValues,
            notes = updatedNotes,
            selectedCell = target,
            completed = updatedValues == solution
        )
    }

    fun tick(): SudokuGame =
        if (completed) this else copy(elapsedSeconds = elapsedSeconds + 1L)

    val canEditSelectedCell: Boolean
        get() = !completed && selectedCell in 0 until 81 && !fixed[selectedCell]

    companion object {
        fun fromPuzzle(difficulty: Difficulty, puzzle: SudokuPuzzle): SudokuGame {
            val fixedCells = puzzle.cells.map { it != 0 }
            val firstEmpty = puzzle.cells.indexOfFirst { it == 0 }.let { if (it < 0) 0 else it }
            return SudokuGame(
                difficulty = difficulty,
                puzzle = puzzle.cells,
                solution = puzzle.solution,
                values = puzzle.cells,
                fixed = fixedCells,
                notes = List(81) { 0 },
                selectedCell = firstEmpty,
                completed = puzzle.cells == puzzle.solution
            )
        }
    }
}
