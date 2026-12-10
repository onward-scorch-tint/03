# Still Sudoku

A calm, offline-first Sudoku game for Android, built with Kotlin and Jetpack Compose. The interface adapts to phones and tablets.

## Play
- Choose Easy, Medium, or Hard.
- Tap an empty square and enter a number.
- Pencil toggles candidate notes; Auto Notes fills all currently valid candidates.
- Undo and Redo let you safely explore moves (up to 100 moves in the active session).
- Erase clears a value or notes; Hint reveals one empty square.
- Daily Challenge offers the same locally generated puzzle for a given calendar date on every installation using the same app version and date.
- Personal Stats tracks puzzle completions, daily completion streaks, and best times by difficulty.
- Switch between the ivory/sage light palette and a low-glare dark palette. The choice is saved locally.
- The app asks before replacing an unfinished puzzle.
- The current puzzle, notes, mistakes, timer, and daily challenge date are saved locally.

Puzzles are generated on-device and checked to have a unique solution. No account, network access, or permissions are required. Daily challenges use the device's local calendar date.

## Build locally
Requirements: Android Studio with Android SDK Platform 36 and JDK 17 or later.

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The installable debug APK is in app/build/outputs/apk/debug/app-debug.apk.

## Releases
- [Still Sudoku v1.2.0](https://github.com/onward-scorch-tint/03/releases/tag/v1.2.0)
- [Still Sudoku v1.0.0](https://github.com/onward-scorch-tint/03/releases/tag/v1.0.0)
- [Still Sudoku v1.1.0](https://github.com/onward-scorch-tint/03/releases/tag/v1.1.0)

Versioned GitHub Releases are created by pushing a matching version tag, or by adding a `[publish-vX.Y.Z]` marker to a main-branch commit:

```bash
git tag v1.2.0
git push origin v1.2.0
```

Release APKs are debug-signed for direct sideloading/testing, not Google Play production distribution. A private release keystore and GitHub Actions secrets are required for a Play Store-grade signed build.

## Structure
- core/SudokuEngine.kt: generation and solution counting.
- core/SudokuGame.kt: game state, input rules, move history, and candidate notes.
- core/PlayerStats.kt: completion totals, best times, and daily streaks.
- data/GameStore.kt: local persistence for game, preferences, and statistics.
- ui/SudokuScreen.kt: responsive interface and gameplay.
- ui/StillSudokuTheme.kt: light/dark design palettes.
- .github/workflows/android.yml: CI and Release automation.
- TODO.md and WORKLOG.md: session handoff.
