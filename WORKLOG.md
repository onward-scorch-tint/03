# Work Log

## 2026-12-10 — Initial implementation and CI troubleshooting

### Setup
- Repository: onward-scorch-tint/03; public; default branch main.
- App: Still Sudoku; package com.onwardscorch.sudoku.
- Gradle 9.6.0; AGP 9.4.1; Kotlin Compose plugin 2.5.0; JDK17; minSdk26.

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
- First run failed because the Android setup action requested obsolete SDK package tools; changed setup to install platform-tools only.
- SDK36 install worked. December Compose BOM dependencies required compileSdk37, unavailable via the runner's SDK package repository.
- Tried BOM 2026.07.00, but that exact stable BOM coordinate is not published.
- Next candidate is published BOM 2026.06.00 with Activity Compose 1.12.4 on SDK36.

### Verification
- Gradle wrapper checksum passes in CI.
- No successful Kotlin compile/test or APK build has yet been confirmed.
- Do not announce release until a tagged workflow succeeds and its Release asset is verified.

### Next
1. Validate BOM 2026.06.00 and SDK36 dependency resolution.
2. Fix Gradle/Kotlin/test errors.
3. Confirm APK artifact and publish v1.0.0.
