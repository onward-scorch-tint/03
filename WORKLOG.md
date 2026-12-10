# Work Log

## 2026-12-10 — Still Sudoku v1.2.0 feature upgrade and release

### Baseline and prior release
- Repository: onward-scorch-tint/03; default branch main.
- v1.0.0 published.
- v1.1.0 published: https://github.com/onward-scorch-tint/03/releases/tag/v1.1.0
- v1.1.0 workflow passed Kotlin compilation, unit tests, and APK assembly after fixing version parsing in the release script.
- v1.1.0 APK: https://github.com/onward-scorch-tint/03/releases/download/v1.1.0/Still-Sudoku-v1.1.0.apk

### v1.2.0 implementation
- Added a design-token palette with light and dark modes. The selected theme is saved locally and status/navigation bar icon contrast follows the selected palette.
- Added a deterministic daily puzzle. Difficulty rotates through Easy, Medium, and Hard by local calendar day; the seed is derived from the date and difficulty so users on the same app version get the same puzzle for the date.
- Added daily-date metadata to the saved game so an in-progress daily challenge can be restored.
- Added locally persisted player statistics: completed puzzles, daily challenges, current/best daily streaks, and best completion times by difficulty.
- Added duplicate-completion protection based on a stable puzzle key.
- Added tests for repeatable seeded puzzle generation, best-time aggregation, daily streak continuation/reset, and streak expiry.
- Updated documentation and incremented Android version to 1.2.0.

### Validation status
- Initial GitHub Actions run #16 exposed a Kotlin smart-cast error for the delegated Compose state; fixed by capturing `game.dailyDate` in a local immutable value in `SudokuScreen.kt`.
- GitHub Actions run #17 passed unit tests, Kotlin compilation, debug APK assembly, artifact upload, and release publication.
- v1.2.0 release: https://github.com/onward-scorch-tint/03/releases/tag/v1.2.0
- APK: https://github.com/onward-scorch-tint/03/releases/download/v1.2.0/Still-Sudoku-v1.2.0.apk (11,683,190 bytes; SHA-256: ac5813df8c7c2a9c45c2e9e6d6195a3999fb42083381093a6f106abb060ab565).
- Physical phone/tablet testing and the accessibility pass remain outstanding.
- APK is debug-signed for sideloading/testing; Play Store signing is not configured.

## Earlier v1.1.0 changes
- Refined UI typography and action hierarchy.
- Added confirmation before replacing an unfinished puzzle.
- Added Undo/Redo capped at 100 session moves and automatic candidate notes.
- Added tests for history and candidate calculation.
