# Still Sudoku

A calm, offline-first Sudoku game for Android. Built with Kotlin and Jetpack Compose, with a responsive layout for phones and tablets.

## Play

- Choose **Easy**, **Medium**, or **Hard**.
- Tap an empty square and enter a number.
- Use **Pencil** to toggle candidate notes in a square.
- Use **Erase** to clear a value or its notes.
- Use **Hint** to reveal one empty square.
- Your current puzzle, notes, mistakes, and elapsed time are saved locally on the device.

Puzzles are generated on-device and checked to have a unique solution. The game does not require an account, network access, or permissions.

## Build locally

Requirements: Android Studio with Android SDK Platform 37 and JDK 17 or later.

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The installable debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions and releases

The Android workflow runs unit tests and builds an APK on pushes to `main`, pull requests, and manual dispatches. Each successful run also uploads the APK as a workflow artifact.

To publish a GitHub Release, push a version tag:

```bash
git tag v1.0.0
git push origin v1.0.0
```

The tag workflow creates a published GitHub Release and attaches `Still-Sudoku-v1.0.0.apk`.

**Signing note:** The initial release asset is built from Android's debug variant, which is signed with the standard debug key so it can be installed for testing. It is suitable for direct sideloading, not Google Play production distribution. A private release keystore and GitHub Actions secrets should be configured before publishing a Play Store-grade signed build.

## Project structure

- `core/SudokuEngine.kt`: puzzle generation, consistency checks, and solution counting.
- `core/SudokuGame.kt`: immutable game state and input rules.
- `data/GameStore.kt`: local persistence.
- `ui/SudokuScreen.kt`: responsive phone/tablet interface.
- `.github/workflows/android.yml`: test, build, and release automation.
- `TODO.md` and `WORKLOG.md`: ongoing project handoff records.
