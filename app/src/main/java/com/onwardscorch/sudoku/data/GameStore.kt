package com.onwardscorch.sudoku.data

import android.content.Context
import com.onwardscorch.sudoku.core.Difficulty
import com.onwardscorch.sudoku.core.PlayerStats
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
            completed = values == solution,
            dailyDate = if (json.isNull("dailyDate")) null else json.optString("dailyDate").takeIf { it.isNotBlank() }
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
            .put("dailyDate", game.dailyDate ?: JSONObject.NULL)

        preferences.edit().putString(KEY_GAME, json.toString()).apply()
    }


    fun loadDarkTheme(): Boolean =
        preferences.getBoolean(KEY_DARK_THEME, false)

    fun saveDarkTheme(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    fun loadPlayerStats(): PlayerStats = runCatching {
        val raw = preferences.getString(KEY_STATS, null) ?: return PlayerStats()
        val json = JSONObject(raw)
        val timesJson = json.optJSONObject("bestTimes") ?: JSONObject()
        val bestTimes = Difficulty.entries.mapNotNull { difficulty ->
            if (timesJson.has(difficulty.name)) {
                difficulty to timesJson.optLong(difficulty.name).coerceAtLeast(0L)
            } else {
                null
            }
        }.toMap()

        PlayerStats(
            puzzlesCompleted = json.optInt("puzzlesCompleted", 0).coerceAtLeast(0),
            dailyChallengesCompleted = json.optInt("dailyChallengesCompleted", 0).coerceAtLeast(0),
            currentDailyStreak = json.optInt("currentDailyStreak", 0).coerceAtLeast(0),
            bestDailyStreak = json.optInt("bestDailyStreak", 0).coerceAtLeast(0),
            lastDailyDate = if (json.isNull("lastDailyDate")) null else {
                json.optString("lastDailyDate").takeIf { it.isNotBlank() }
            },
            bestTimes = bestTimes
        )
    }.getOrDefault(PlayerStats())

    @Synchronized
    fun recordCompletion(game: SudokuGame): PlayerStats {
        val puzzleKey = buildString {
            append(game.dailyDate ?: "practice")
            append(':')
            append(game.difficulty.name)
            append(':')
            append(game.puzzle.joinToString(separator = ""))
        }
        if (preferences.getString(KEY_LAST_RECORDED_PUZZLE, null) == puzzleKey) {
            return loadPlayerStats()
        }

        val updated = loadPlayerStats().afterCompletion(
            difficulty = game.difficulty,
            elapsedSeconds = game.elapsedSeconds,
            dailyDate = game.dailyDate
        )
        val timesJson = JSONObject()
        updated.bestTimes.forEach { (difficulty, seconds) ->
            timesJson.put(difficulty.name, seconds)
        }
        val statsJson = JSONObject()
            .put("puzzlesCompleted", updated.puzzlesCompleted)
            .put("dailyChallengesCompleted", updated.dailyChallengesCompleted)
            .put("currentDailyStreak", updated.currentDailyStreak)
            .put("bestDailyStreak", updated.bestDailyStreak)
            .put("lastDailyDate", updated.lastDailyDate ?: JSONObject.NULL)
            .put("bestTimes", timesJson)

        preferences.edit()
            .putString(KEY_STATS, statsJson.toString())
            .putString(KEY_LAST_RECORDED_PUZZLE, puzzleKey)
            .apply()
        return updated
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
        const val KEY_DARK_THEME = "dark_theme"
        const val KEY_STATS = "player_stats"
        const val KEY_LAST_RECORDED_PUZZLE = "last_recorded_puzzle"
    }
}
