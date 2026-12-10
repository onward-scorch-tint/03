package com.onwardscorch.sudoku.core

import java.time.LocalDate

data class PlayerStats(
    val puzzlesCompleted: Int = 0,
    val dailyChallengesCompleted: Int = 0,
    val currentDailyStreak: Int = 0,
    val bestDailyStreak: Int = 0,
    val lastDailyDate: String? = null,
    val bestTimes: Map<Difficulty, Long> = emptyMap()
) {
    fun currentStreakOn(date: LocalDate = LocalDate.now()): Int {
        val last = lastDailyDate?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        } ?: return 0
        return if (last == date || last == date.minusDays(1)) currentDailyStreak else 0
    }

    fun afterCompletion(
        difficulty: Difficulty,
        elapsedSeconds: Long,
        dailyDate: String?
    ): PlayerStats {
        val best = bestTimes.toMutableMap()
        val previousBest = best[difficulty]
        if (previousBest == null || elapsedSeconds < previousBest) {
            best[difficulty] = elapsedSeconds.coerceAtLeast(0L)
        }

        if (dailyDate == null) {
            return copy(
                puzzlesCompleted = puzzlesCompleted + 1,
                bestTimes = best
            )
        }

        val completedDate = runCatching { LocalDate.parse(dailyDate) }.getOrNull()
            ?: return copy(
                puzzlesCompleted = puzzlesCompleted + 1,
                bestTimes = best
            )
        val previousDate = lastDailyDate?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }

        if (previousDate == completedDate) {
            return copy(bestTimes = best)
        }
        if (previousDate != null && completedDate.isBefore(previousDate)) {
            return copy(
                puzzlesCompleted = puzzlesCompleted + 1,
                bestTimes = best
            )
        }

        val streak = if (previousDate == completedDate.minusDays(1)) {
            currentDailyStreak + 1
        } else {
            1
        }

        return copy(
            puzzlesCompleted = puzzlesCompleted + 1,
            dailyChallengesCompleted = dailyChallengesCompleted + 1,
            currentDailyStreak = streak,
            bestDailyStreak = maxOf(bestDailyStreak, streak),
            lastDailyDate = completedDate.toString(),
            bestTimes = best
        )
    }
}
