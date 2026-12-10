# TODO

Project: Still Sudoku — Kotlin Android Sudoku with automated APK releases.

## Current status
- Public repository, default branch main.
- Still Sudoku v1.0.0 is published; v1.1.0 upgrade is being prepared.
- Offline puzzle generation, Easy/Medium/Hard, pencil marks, auto notes, undo/redo, erase, hints, mistake tracking, timer, local persistence, and adaptive phone/tablet layouts are implemented.
- v1.0.0 release: https://github.com/onward-scorch-tint/03/releases/tag/v1.0.0

## Completed
- [x] Kotlin/Jetpack Compose Android app and unique-solution puzzle generator.
- [x] Game state, pencil notes, erase, hints, mistakes, timer, and SharedPreferences save/restore.
- [x] Responsive phone and tablet layouts.
- [x] Core unit tests and GitHub Actions CI/release automation.
- [x] v1.0.0 release and APK asset.
- [x] v1.1.0 visual/UX pass: typography hierarchy, clearer game actions, and safer new-game confirmation.
- [x] v1.1.0 gameplay: undo, redo (100-move session history), and automatic candidate notes.
- [x] Tests for undo/redo and candidate generation.

## Remaining
- [ ] Verify v1.1.0 CI build and unit tests.
- [ ] Publish v1.1.0 APK after CI passes.
- [ ] Install and play-test on a physical Android phone.
- [ ] Check tablet layout on a physical tablet or emulator.
- [ ] Consider next improvements: daily challenge, personal statistics/streaks, dark theme, accessibility pass, and sound/haptics preferences.
- [ ] For Play Store distribution, configure a private release keystore and signed release build.

## Notes
- APKs are debug-signed for direct sideloading/testing, not Play Store production distribution.
- Undo/redo history is in-memory for the active session; the current puzzle and board state persist across restarts.
- No physical-device install test has been performed.
- Append to WORKLOG.md at each session end.
