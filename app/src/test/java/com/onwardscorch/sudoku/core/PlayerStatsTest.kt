package com.onwardscorch.sudoku.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PlayerStatsTest {
    @Test
    fun completedPuzzlesUpdateTotalsAndBestTime() {
        val first = PlayerStats().afterCompletion(
            difficulty = Difficulty.EASY,
            elapsedSeconds = 420L,
            dailyDate = null
        )
        val second = first.afterCompletion(
            difficulty = Difficulty.EASY,
            elapsedSeconds = 390L,
            dailyDate = null
        )

        assertEquals(2, second.puzzlesCompleted)
        assertEquals(390L, second.bestTimes[Difficulty.EASY])
        assertEquals(0, second.dailyChallengesCompleted)
    }

    @Test
    fun dailyCompletionsBuildAndResetStreak() {
        val dayOne = PlayerStats().afterCompletion(
            Difficulty.MEDIUM, 600L, "2026-12-08"
        )
        val dayTwo = dayOne.afterCompletion(
            Difficulty.HARD, 800L, "2026-12-09"
        )
        val sameDay = dayTwo.afterCompletion(
            Difficulty.EASY, 500L, "2026-12-09"
        )
        val gap = sameDay.afterCompletion(
            Difficulty.MEDIUM, 550L, "2026-12-11"
        )

        assertEquals(1, dayOne.currentDailyStreak)
        assertEquals(2, dayTwo.currentDailyStreak)
        assertEquals(2, sameDay.currentDailyStreak)
        assertEquals(2, sameDay.dailyChallengesCompleted)
        assertEquals(2, sameDay.puzzlesCompleted)
        assertEquals(2, gap.bestDailyStreak)
        assertEquals(1, gap.currentDailyStreak)
    }

    @Test
    fun aStreakIsNotShownAsActiveAfterAnExtraMissedDay() {
        val stats = PlayerStats().afterCompletion(
            Difficulty.EASY, 500L, "2026-12-08"
        )

        assertEquals(1, stats.currentStreakOn(LocalDate.parse("2026-12-09")))
        assertEquals(0, stats.currentStreakOn(LocalDate.parse("2026-12-10")))
    }
}
