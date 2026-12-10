# Work Log

## 2026-12-10 — Initial implementation and CI troubleshooting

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

### CI findings
- First run failed because Android setup requested obsolete SDK package tools; changed setup to install platform-tools only.
- SDK36 install worked. December Compose BOM dependencies required compileSdk37, unavailable via runner SDK package repository.
- Compose BOM 2026.07.00 was not a published coordinate.
- Compose BOM 2026.06.00 and Activity Compose 1.12.4 resolved successfully with Android SDK36.
- Kotlin compilation caught a JVM signature clash: extension functions named toJsonArray on List<Int> and List<Boolean> erased to the same signature. Renamed these to toIntJsonArray and toBooleanJsonArray.

### Verification
- Wrapper checksum passes.
- SDK36 and dependency resolution pass.
- Current build is being rerun after the GameStore helper rename.
- No APK has yet been confirmed or released. Do not announce release until a tagged workflow succeeds and its Release asset is verified.

### Next
1. Verify Kotlin compilation and unit tests.
2. Fix remaining compiler/test errors if any.
3. Confirm APK artifact and publish v1.0.0.
