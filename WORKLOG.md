# Work Log

## 2026-12-10 — Initial implementation, CI fixes, and first release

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

### Automation
- Added GitHub Actions for PR/main builds, manual builds, APK artifacts, and v* GitHub Releases.
- Added README, TODO.md, and this work log.

### CI findings and fixes
- Replaced obsolete Android SDK package tools with platform-tools.
- Selected Android SDK36 and Compose BOM 2026.06.00 / Activity Compose 1.12.4 after API37 packages were unavailable and a newer BOM required API37.
- Fixed JVM signature clash in GameStore JSON helpers by renaming toIntJsonArray and toBooleanJsonArray.

### Verification
- Successful workflow run: https://github.com/onward-scorch-tint/03/actions/runs/48519313741
- Gradle reported BUILD SUCCESSFUL in 2m 16s.
- Unit test task and debug APK assembly both succeeded.
- APK artifact still-sudoku-apk uploaded; size 11,185,230 bytes; SHA-256 a85fa59ca6fdd7a0e383eeec3151f7a601bdb7f978008f616a162df342fb34dc.
- Release publish step was skipped on the normal main push, as expected. Added a one-time initial v1.0.0 publishing trigger plus future v* tag release support.

### Next
1. Verify initial v1.0.0 Release and APK asset after the publish workflow completes.
2. Perform an install/play smoke test on real Android hardware or emulator.
3. For Play Store distribution, configure a private release signing key and GitHub Actions secrets.
