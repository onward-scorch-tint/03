# TODO

Project: Still Sudoku — Kotlin Android Sudoku with automated APK releases.

## Current status
- Public repository, default branch main.
- Kotlin/Jetpack Compose app, Sudoku engine, persistence, tests, and release workflow are committed.
- Offline puzzle generation, Easy/Medium/Hard, pencil marks, erase, hints, mistake tracking, timer, and save/restore are implemented.
- Phone and wide-screen/tablet layouts are implemented.
- CI SDK setup and wrapper checksum have passed.
- API36 and Activity Compose 1.12.4 are selected. Compose BOM 2026.06.00 is the next verified dependency candidate after 2026.07.00 was found to be an unpublished coordinate.

## Completed
- [x] Gradle and Android/Kotlin/Compose project setup.
- [x] Unique-solution Sudoku generator.
- [x] Game state, pencil notes, erase, hint, mistakes, timer, persistence.
- [x] Phone and tablet layouts.
- [x] Core unit tests.
- [x] CI build/artifact and tag-triggered GitHub Release workflow.
- [x] README and signing notes.

## Remaining
- [ ] Pass dependency resolution, Kotlin compilation, and unit tests with Compose BOM 2026.06.00 and SDK36.
- [ ] Fix any build/test failures.
- [ ] Verify APK artifact.
- [ ] Publish v1.0.0 and verify the APK asset.
- [ ] Record final workflow and Release links.

## Notes
- Initial APK will be debug-signed for sideloading/testing, not Play Store distribution.
- Play distribution requires a private release keystore and signed build.
- Append to WORKLOG.md at each session end.
