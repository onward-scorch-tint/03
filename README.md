# Still Sudoku

A calm, offline-first Sudoku game for Android, built with Kotlin and Jetpack Compose. The interface adapts to phones and tablets.

## Play
- Choose Easy, Medium, or Hard.
- Tap an empty square and enter a number.
- Pencil toggles candidate notes.
- Erase clears a value or notes.
- Hint reveals one empty square.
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
Push a version tag to publish a GitHub Release with an APK attachment:

```bash
git tag v1.0.0
git push origin v1.0.0
```

The release APK is debug-signed for direct sideloading/testing, not Google Play production distribution. A private release keystore and GitHub Actions secrets are required for a Play Store-grade signed build.

## Structure
- core/SudokuEngine.kt: generation and solution counting.
- core/SudokuGame.kt: immutable game state and input rules.
- data/GameStore.kt: local persistence.
- ui/SudokuScreen.kt: responsive interface.
- .github/workflows/android.yml: CI and Release automation.
- TODO.md and WORKLOG.md: session handoff.
