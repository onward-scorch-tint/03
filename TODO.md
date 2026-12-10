# TODO

Project: Still Sudoku — Kotlin Android Sudoku with automated APK releases.

## Current status
- Public repository: onward-scorch-tint/03; default branch main.
- v1.0.0, v1.1.0, and v1.2.0 are published.
- v1.2.0 release: https://github.com/onward-scorch-tint/03/releases/tag/v1.2.0
- v1.1.0 release: https://github.com/onward-scorch-tint/03/releases/tag/v1.1.0
- v1.2.0 is validated and published with dark mode, deterministic daily puzzles, and personal statistics.
- Offline puzzle generation, Easy/Medium/Hard, pencil marks, Auto Notes, Undo/Redo, erase, hints, mistake tracking, timer, and local save/restore are implemented.

## Completed
- [x] Kotlin/Jetpack Compose Android app and unique-solution puzzle generator.
- [x] Responsive phone and tablet layouts.
- [x] Offline game persistence and mistake/timer tracking.
- [x] Refined typography, action hierarchy, and new-game confirmation.
- [x] Undo and Redo with a 100-move history cap.
- [x] Automatic candidate notes.
- [x] Dark and light themes, with locally persisted preference.
- [x] Deterministic Daily Challenge puzzle based on local calendar date.
- [x] Personal statistics: completions, daily streaks, and best times by difficulty.
- [x] Unit tests for puzzle generation, game history, candidate calculation, and statistics.
- [x] CI build and APK release automation.
- [x] v1.0.0 and v1.1.0 Releases.

## Remaining
- [x] Verify v1.2.0 build, unit tests, APK packaging, and Release (GitHub Actions run #17).
- [ ] Install and play-test v1.2.0 on a physical Android phone.
- [ ] Check tablet layout on a physical tablet or emulator.
- [ ] Perform a focused accessibility pass: contrast, touch targets, TalkBack descriptions, and font scaling.
- [ ] Consider optional haptics/sound settings.
- [ ] For Play Store distribution, configure a private release keystore and signed release build.

## Notes
- APKs are debug-signed for direct sideloading/testing, not Play Store production distribution.
- Undo/Redo history is in-memory for the active session; the current puzzle and board state persist across restarts.
- Daily challenges use the Android device's local date and a deterministic seed; the same date and app version produce the same puzzle.
- Daily streaks remain active on the completion date and the following calendar day; a missed full day breaks the streak.
- No physical-device install test has been performed.
- Append to WORKLOG.md at each session end.
