package com.onwardscorch.sudoku.core

import kotlin.random.Random

enum class Difficulty(val label: String, val emptyCells: Int) {
    EASY("Easy", 34),
    MEDIUM("Medium", 43),
    HARD("Hard", 49)
}

data class SudokuPuzzle(
    val cells: List<Int>,
    val solution: List<Int>
)

object SudokuEngine {
    private const val FULL_DIGIT_MASK = 0x3FE

    fun generatePuzzle(difficulty: Difficulty, seed: Long = System.nanoTime()): SudokuPuzzle {
        val random = Random(seed)
        val solution = generateSolvedGrid(random)
        val puzzle = solution.copyOf()
        var removed = 0

        for (index in (0..80).shuffled(random)) {
            if (removed >= difficulty.emptyCells) break
            val previous = puzzle[index]
            puzzle[index] = 0
            if (countSolutions(puzzle.toList(), limit = 2) == 1) {
                removed++
            } else {
                puzzle[index] = previous
            }
        }

        return SudokuPuzzle(puzzle.toList(), solution.toList())
    }

    fun countSolutions(grid: List<Int>, limit: Int = 2): Int {
        if (grid.size != 81 || limit < 1 || !isConsistent(grid)) return 0
        val board = grid.toIntArray()

        fun search(): Int {
            var bestIndex = -1
            var bestMask = 0
            var fewestCandidates = 10

            for (index in 0 until 81) {
                if (board[index] != 0) continue
                val mask = candidateMask(board, index)
                val count = Integer.bitCount(mask)
                if (count == 0) return 0
                if (count < fewestCandidates) {
                    fewestCandidates = count
                    bestIndex = index
                    bestMask = mask
                    if (count == 1) break
                }
            }

            if (bestIndex == -1) return 1

            var solutions = 0
            var remaining = bestMask
            while (remaining != 0 && solutions < limit) {
                val bit = remaining and -remaining
                remaining = remaining xor bit
                board[bestIndex] = Integer.numberOfTrailingZeros(bit)
                solutions += search()
            }
            board[bestIndex] = 0
            return solutions.coerceAtMost(limit)
        }

        return search()
    }

    fun isConsistent(grid: List<Int>): Boolean {
        if (grid.size != 81 || grid.any { it !in 0..9 }) return false

        for (unit in 0 until 9) {
            var rowMask = 0
            var columnMask = 0
            for (offset in 0 until 9) {
                val rowValue = grid[unit * 9 + offset]
                if (rowValue != 0) {
                    val bit = 1 shl rowValue
                    if (rowMask and bit != 0) return false
                    rowMask = rowMask or bit
                }

                val columnValue = grid[offset * 9 + unit]
                if (columnValue != 0) {
                    val bit = 1 shl columnValue
                    if (columnMask and bit != 0) return false
                    columnMask = columnMask or bit
                }
            }
        }

        for (boxRow in 0 until 3) {
            for (boxColumn in 0 until 3) {
                var boxMask = 0
                for (rowOffset in 0 until 3) {
                    for (columnOffset in 0 until 3) {
                        val row = boxRow * 3 + rowOffset
                        val column = boxColumn * 3 + columnOffset
                        val value = grid[row * 9 + column]
                        if (value != 0) {
                            val bit = 1 shl value
                            if (boxMask and bit != 0) return false
                            boxMask = boxMask or bit
                        }
                    }
                }
            }
        }

        return true
    }

    fun isSolved(grid: List<Int>): Boolean =
        grid.size == 81 && grid.none { it == 0 } && isConsistent(grid)

    private fun generateSolvedGrid(random: Random): IntArray {
        val rows = shuffledAxis(random)
        val columns = shuffledAxis(random)
        val digits = (1..9).shuffled(random)

        return IntArray(81) { index ->
            val row = rows[index / 9]
            val column = columns[index % 9]
            val pattern = (row * 3 + row / 3 + column) % 9
            digits[pattern]
        }
    }

    private fun shuffledAxis(random: Random): List<Int> =
        (0..2).shuffled(random).flatMap { group ->
            (0..2).shuffled(random).map { withinGroup -> group * 3 + withinGroup }
        }

    private fun candidateMask(board: IntArray, index: Int): Int {
        val row = index / 9
        val column = index % 9
        var used = 0

        for (offset in 0 until 9) {
            val rowValue = board[row * 9 + offset]
            val columnValue = board[offset * 9 + column]
            if (rowValue != 0) used = used or (1 shl rowValue)
            if (columnValue != 0) used = used or (1 shl columnValue)
        }

        val boxRow = row / 3 * 3
        val boxColumn = column / 3 * 3
        for (rowOffset in 0 until 3) {
            for (columnOffset in 0 until 3) {
                val value = board[(boxRow + rowOffset) * 9 + boxColumn + columnOffset]
                if (value != 0) used = used or (1 shl value)
            }
        }

        return FULL_DIGIT_MASK and used.inv()
    }
}
