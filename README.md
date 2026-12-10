# Still Sudoku

A calm, offline-first Sudoku game for Android, built with Kotlin and Jetpack Compose. The interface adapts to phones and tablets.

## Play
- Choose Easy, Medium, or Hard.
- Tap an empty square and enter a number.
- Pencil toggles candidate notes; Auto Notes fills all currently valid candidates.
- Undo and Redo let you safely explore moves (up to 100 moves in the active session).
- Erase clears a value or notes.
- Hint reveals one empty square.
- The app asks before replacing an unfinished puzzle.
- The current puzzle, notes, mistakes, and timer are saved locally.

Puzzles are generated on-device and checked to have a unique solution. No account, network access, or permissions are required.

## Build locally
Requirements: Android Studio with Android SDK Platform 36 and JDK 17 or later.

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The installable debug APK is in app/build/outputs/apk/debug/app-debug.apk.

## Releases
The v1.1.0 upgrade is published as a GitHub Release. Subsequent versions can be published by pushing a matching version tag:

```bash
git tag v1.2.0
git push origin v1.2.0
```

Release APKs are debug-signed for direct sideloading/testing, not Google Play production distribution. A private release keystore and GitHub Actions secrets are required for a Play Store-grade signed build.

## Structure
- core/SudokuEngine.kt: generation and solution counting.
- core/SudokuGame.kt: immutable game state, input rules, move history, and candidate notes.
- data/GameStore.kt: local persistence.
- ui/SudokuScreen.kt: responsive interface.
- .github/workflows/android.yml: CI and Release automation.
- TODO.md and WORKLOG.md: session handoff.
