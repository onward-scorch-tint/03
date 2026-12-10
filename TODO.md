# TODO

Project: Still Sudoku — Kotlin Android Sudoku with automated APK releases.

## Current status
- Public repository, default branch main.
- Still Sudoku v1.0.0 is published on GitHub Releases.
- Release page: https://github.com/onward-scorch-tint/03/releases/tag/v1.0.0
- APK: Still-Sudoku-v1.0.0.apk (11,650,422 bytes).
- Release workflow: https://github.com/onward-scorch-tint/03/actions/runs/48520133747 — completed successfully.
- Android SDK36 setup, Gradle wrapper verification, Kotlin compilation, unit tests, APK packaging, artifact upload, and Release publishing all passed.
- Offline puzzle generation, Easy/Medium/Hard, pencil marks, erase, hints, mistake tracking, timer, and local save/restore are implemented.
- Phone and wide-screen/tablet layouts are implemented.

## Completed
- [x] Gradle and Android/Kotlin/Compose project setup.
- [x] Unique-solution Sudoku generator.
- [x] Game state, pencil notes, erase, hint, mistakes, timer, persistence.
- [x] Phone and tablet layouts.
- [x] Core unit tests.
- [x] CI build and APK artifact upload.
- [x] Automatic v* tag release publishing.
- [x] Publish v1.0.0 and verify the APK asset.

## Remaining
- [ ] Install and play-test on a physical Android phone.
- [ ] Check tablet layout on a physical tablet or emulator.
- [ ] For Play Store distribution, configure a private release keystore and signed release build.

## Notes
- The v1.0.0 APK is debug-signed for direct sideloading/testing, not Play Store production distribution.
- No physical-device install test has been performed in this session.
- Append to WORKLOG.md at each session end.
