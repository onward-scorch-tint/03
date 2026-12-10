# Work Log

## 2026-12-10 — Still Sudoku v1.0.0 published

### Setup
- Repository: onward-scorch-tint/03; public; default branch main.
- App: Still Sudoku; package com.onwardscorch.sudoku.
- Gradle 9.6.0; AGP 9.4.1; Kotlin Compose plugin 2.5.0; JDK17; minSdk26; compile/target SDK36.

### Application
- Added randomized Sudoku generation, backtracking solution counting, and uniqueness checking.
- Added Easy/Medium/Hard difficulty.
- Added number entry, pencil notes, erase, hints, mistake tracking, elapsed time, and SharedPreferences save/restore.
- Added ivory/sage theme, adaptive launcher icon, responsive phone layout, and wide tablet layout.
- Added unit tests for generation, uniqueness, invalid grids, givens, mistakes, notes, and hints.

### CI findings and fixes
- Replaced obsolete Android SDK package tools with platform-tools.
- Selected Android SDK36 and Compose BOM 2026.06.00 / Activity Compose 1.12.4 after API37 packages were unavailable and a newer BOM required API37.
- Fixed JVM signature clash in GameStore JSON helpers by renaming toIntJsonArray and toBooleanJsonArray.

### Verification and release
- Build/test workflow: https://github.com/onward-scorch-tint/03/actions/runs/48519313741 — passed.
- Release workflow: https://github.com/onward-scorch-tint/03/actions/runs/48520133747 — passed.
- Gradle test task, Kotlin compilation, and debug APK assembly succeeded.
- GitHub Release v1.0.0: https://github.com/onward-scorch-tint/03/releases/tag/v1.0.0
- Published asset: Still-Sudoku-v1.0.0.apk; 11,650,422 bytes.
- Workflow artifact still-sudoku-apk also uploaded.
- APK is debug-signed for sideloading/testing, not Google Play production distribution.

### Remaining validation
1. Install and play-test on a physical Android phone.
2. Check the responsive layout on a tablet or tablet emulator.
3. If targeting Google Play, configure a private release keystore and signed release build.
