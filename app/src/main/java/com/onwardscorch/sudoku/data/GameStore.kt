package com.onwardscorch.sudoku.data

import android.content.Context
import com.onwardscorch.sudoku.core.Difficulty
import com.onwardscorch.sudoku.core.SudokuGame
import org.json.JSONArray
import org.json.JSONObject

class GameStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "still_sudoku_game",
        Context.MODE_PRIVATE
    )

    fun load(): SudokuGame? = runCatching {
        val raw = preferences.getString(KEY_GAME, null) ?: return null
        val json = JSONObject(raw)
        val difficulty = Difficulty.valueOf(json.getString("difficulty"))
        val puzzle = json.intList("puzzle")
        val solution = json.intList("solution")
        val values = json.intList("values")
        val fixed = json.booleanList("fixed")
        val notes = json.intList("notes")

        if (
            puzzle.size != 81 ||
            solution.size != 81 ||
            values.size != 81 ||
            fixed.size != 81 ||
            notes.size != 81 ||
            puzzle.any { it !in 0..9 } ||
            solution.any { it !in 1..9 } ||
            values.any { it !in 0..9 } ||
            notes.any { it !in 0..0x3FE }
        ) return null

        SudokuGame(
            difficulty = difficulty,
            puzzle = puzzle,
            solution = solution,
            values = values,
            fixed = fixed,
            notes = notes,
            selectedCell = json.optInt("selectedCell", 0).coerceIn(0, 80),
            noteMode = json.optBoolean("noteMode", false),
            mistakes = json.optInt("mistakes", 0).coerceAtLeast(0),
            elapsedSeconds = json.optLong("elapsedSeconds", 0L).coerceAtLeast(0L),
            completed = values == solution
        )
    }.getOrNull()

    fun save(game: SudokuGame) {
        val json = JSONObject()
            .put("difficulty", game.difficulty.name)
            .put("puzzle", game.puzzle.toIntJsonArray())
            .put("solution", game.solution.toIntJsonArray())
            .put("values", game.values.toIntJsonArray())
            .put("fixed", game.fixed.toBooleanJsonArray())
            .put("notes", game.notes.toIntJsonArray())
            .put("selectedCell", game.selectedCell)
            .put("noteMode", game.noteMode)
            .put("mistakes", game.mistakes)
            .put("elapsedSeconds", game.elapsedSeconds)

        preferences.edit().putString(KEY_GAME, json.toString()).apply()
    }

    private fun JSONObject.intList(key: String): List<Int> {
        val array = getJSONArray(key)
        return (0 until array.length()).map { array.getInt(it) }
    }

    private fun JSONObject.booleanList(key: String): List<Boolean> {
        val array = getJSONArray(key)
        return (0 until array.length()).map { array.getBoolean(it) }
    }

    private fun List<Int>.toIntJsonArray(): JSONArray =
        JSONArray().also { array -> forEach { array.put(it) } }

    private fun List<Boolean>.toBooleanJsonArray(): JSONArray =
        JSONArray().also { array -> forEach { array.put(it) } }

    private companion object {
        const val KEY_GAME = "current_game"
    }
}
