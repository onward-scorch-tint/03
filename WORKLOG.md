# Work Log

## 2026-12-10 — Initial Android implementation

### Project setup
- Confirmed repository: `onward-scorch-tint/03`; default branch: `main`.
- Confirmed the current branch started from an empty source tree.
- Added Gradle wrapper 9.6.0 and pinned Android Gradle Plugin 9.4.1, Kotlin Compose plugin 2.5.0, Compose BOM 2026.12.00, Android compile SDK 37, min SDK 26, and JDK 17 for CI.
- App package: `com.onwardscorch.sudoku`; display name: `Still Sudoku`.

### Application implementation
- Added randomized Sudoku puzzle generation and a backtracking uniqueness counter.
- Added immutable game state with difficulty, value entry, pencil marks, erasing, hints, mistake count, and timer.
- Added local save/restore using Android SharedPreferences.
- Added a warm ivory/sage visual palette and responsive layouts: board-and-controls side-by-side on wide displays; vertically scrollable layout on phones.
- Added adaptive launcher icon resources.
- Added unit tests for generated puzzles and core game actions.

### Build and release automation
- Added GitHub Actions workflow to run unit tests and build a debug APK on main pushes, pull requests, and manual dispatch.
- Added a tag-triggered job path to attach the APK to a published GitHub Release.
- Added README build instructions and noted that debug signing is for sideloading/testing, not Play Store production.

### Verification status
- Source and workflow have been prepared, but no GitHub Actions build has yet been verified.
- Do not announce the app as published until a successful tag workflow and Release APK asset are confirmed.

### Next steps
1. Commit the application source, workflow, docs, and updated project tracking files.
2. Inspect the workflow run and resolve any Gradle, Kotlin, Android SDK, or test issues.
3. Push a version tag after CI succeeds and confirm the APK asset exists on the published Release.
