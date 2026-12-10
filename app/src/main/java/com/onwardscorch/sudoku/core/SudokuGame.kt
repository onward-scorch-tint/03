package com.onwardscorch.sudoku.core

data class GameSnapshot(
    val values: List<Int>,
    val notes: List<Int>,
    val mistakes: Int
)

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
    val completed: Boolean = false,
    val dailyDate: String? = null,
    val undoStack: List<GameSnapshot> = emptyList(),
    val redoStack: List<GameSnapshot> = emptyList()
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
            return withHistory(copy(notes = updatedNotes))
        }

        if (values[selectedCell] == number) return this

        val updatedValues = values.toMutableList()
        updatedValues[selectedCell] = number
        val updatedNotes = notes.toMutableList()
        updatedNotes[selectedCell] = 0

        return withHistory(
            copy(
                values = updatedValues,
                notes = updatedNotes,
                mistakes = mistakes + if (number == solution[selectedCell]) 0 else 1,
                completed = updatedValues == solution
            )
        )
    }

    fun eraseSelectedCell(): SudokuGame {
        if (!canEditSelectedCell) return this
        if (values[selectedCell] == 0 && notes[selectedCell] == 0) return this

        val updatedValues = values.toMutableList()
        val updatedNotes = notes.toMutableList()
        updatedValues[selectedCell] = 0
        updatedNotes[selectedCell] = 0
        return withHistory(copy(values = updatedValues, notes = updatedNotes))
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

        return withHistory(
            copy(
                values = updatedValues,
                notes = updatedNotes,
                selectedCell = target,
                completed = updatedValues == solution
            )
        )
    }

    fun fillNotes(): SudokuGame {
        if (completed) return this
        val generatedNotes = MutableList(81) { 0 }
        for (index in 0 until 81) {
            if (fixed[index] || values[index] != 0) continue
            val row = index / 9
            val column = index % 9
            val used = mutableSetOf<Int>()
            for (offset in 0 until 9) {
                used += values[row * 9 + offset]
                used += values[offset * 9 + column]
            }
            val boxRow = row / 3 * 3
            val boxColumn = column / 3 * 3
            for (r in 0 until 3) for (c in 0 until 3) {
                used += values[(boxRow + r) * 9 + boxColumn + c]
            }
            var mask = 0
            for (candidate in 1..9) {
                if (candidate !in used) mask = mask or (1 shl candidate)
            }
            generatedNotes[index] = mask
        }
        return if (generatedNotes == notes) this else withHistory(copy(notes = generatedNotes))
    }

    fun undo(): SudokuGame {
        if (undoStack.isEmpty()) return this
        val previous = undoStack.last()
        val current = GameSnapshot(values, notes, mistakes)
        return copy(
            values = previous.values,
            notes = previous.notes,
            mistakes = previous.mistakes,
            completed = previous.values == solution,
            undoStack = undoStack.dropLast(1),
            redoStack = redoStack + current
        )
    }

    fun redo(): SudokuGame {
        if (redoStack.isEmpty()) return this
        val next = redoStack.last()
        val current = GameSnapshot(values, notes, mistakes)
        return copy(
            values = next.values,
            notes = next.notes,
            mistakes = next.mistakes,
            completed = next.values == solution,
            undoStack = (undoStack + current).takeLast(100),
            redoStack = redoStack.dropLast(1)
        )
    }

    fun tick(): SudokuGame =
        if (completed) this else copy(elapsedSeconds = elapsedSeconds + 1L)

    val canEditSelectedCell: Boolean
        get() = !completed && selectedCell in 0 until 81 && !fixed[selectedCell]

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    private fun withHistory(next: SudokuGame): SudokuGame {
        val snapshot = GameSnapshot(values, notes, mistakes)
        return next.copy(
            undoStack = (undoStack + snapshot).takeLast(100),
            redoStack = emptyList()
        )
    }

    companion object {
        fun fromPuzzle(
            difficulty: Difficulty,
            puzzle: SudokuPuzzle,
            dailyDate: String? = null
        ): SudokuGame {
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
                completed = puzzle.cells == puzzle.solution,
                dailyDate = dailyDate
            )
        }
    }
}
