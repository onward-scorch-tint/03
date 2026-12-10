# Work Log

## 2026-12-10 — Initial Android implementation and CI debugging

### Project setup
- Confirmed repository: `onward-scorch-tint/03`; default branch: `main`.
- Confirmed the branch started from an empty source tree.
- Added Gradle wrapper 9.6.0 and pinned Android Gradle Plugin 9.4.1, Kotlin Compose plugin 2.5.0, Compose BOM 2026.12.00, min SDK 26, target SDK 36, and JDK 17 for CI.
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
- Added a tag-triggered path to attach the APK to a published GitHub Release.
- Added README build instructions and noted that debug signing is for sideloading/testing, not Play Store production.

### CI attempts
- First push run failed in Android SDK setup because the action's default package list requested obsolete SDK package `tools`. Set the action to install only `platform-tools`.
- Second run failed because `platforms;android-37` was not found in the default SDK channel. Then API 36 was temporarily selected.
- Gradle then correctly reported that Compose 1.12.1 / Material 3 1.5.0 and transitive AndroidX dependencies require compile SDK 37. Restored compile SDK 37 and changed the SDK install command to include preview channel 3.
- Wrapper JAR checksum verification passed in CI against Gradle's published checksum.

### Verification status
- No successful Kotlin compile/test or APK build has yet been confirmed.
- Do not publish or announce the app as released until a successful version-tag workflow and Release APK asset are confirmed.

### Next steps
1. Validate that SDK Manager can install API 37 from preview channel 3.
2. Fix all Gradle/Kotlin/test failures from the next run.
3. Confirm APK artifact, push a version tag, and verify the published Release contains the APK.
