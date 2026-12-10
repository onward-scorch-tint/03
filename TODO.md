# TODO

Project: Still Sudoku — Kotlin Android Sudoku with automated APK releases.

## Current status
- Public repository, default branch main.
- Kotlin/Jetpack Compose app, Sudoku engine, persistence, tests, and release workflow are committed.
- Offline puzzle generation, Easy/Medium/Hard, pencil marks, erase, hints, mistake tracking, timer, and save/restore are implemented.
- Phone and wide-screen/tablet layouts are implemented.
- Android SDK36 installation and Gradle wrapper checksum pass in CI.
- Compose BOM 2026.06.00 with Activity Compose 1.12.4 resolves on API36.
- Kotlin compilation exposed and is fixing a JVM signature clash in GameStore's generic-list JSON helpers.

## Completed
- [x] Gradle and Android/Kotlin/Compose project setup.
- [x] Unique-solution Sudoku generator.
- [x] Game state, pencil notes, erase, hint, mistakes, timer, persistence.
- [x] Phone and tablet layouts.
- [x] Core unit tests.
- [x] CI build/artifact and tag-triggered GitHub Release workflow.
- [x] README and signing notes.
- [x] Use a published Compose BOM compatible with Android API36.

## Remaining
- [ ] Pass Kotlin compilation and unit tests after the GameStore serialization fix.
- [ ] Fix remaining build/test failures.
- [ ] Verify APK artifact.
- [ ] Publish v1.0.0 and verify the APK asset.
- [ ] Record final workflow and Release links.

## Notes
- Initial APK will be debug-signed for sideloading/testing, not Play Store distribution.
- Play distribution requires a private release keystore and signed build.
- Append to WORKLOG.md at each session end.
