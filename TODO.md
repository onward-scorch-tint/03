# TODO

Project: Still Sudoku — Kotlin Android Sudoku with automated APK releases.

## Current status
- Public repository, default branch main.
- Kotlin/Jetpack Compose app, Sudoku engine, persistence, tests, and release workflow are committed.
- Offline puzzle generation, Easy/Medium/Hard, pencil marks, erase, hints, mistake tracking, timer, and save/restore are implemented.
- Phone and wide-screen/tablet layouts are implemented.
- Android SDK36 installation, Gradle wrapper verification, Kotlin compilation, unit tests, and APK packaging all pass in GitHub Actions.
- Successful CI run: https://github.com/onward-scorch-tint/03/actions/runs/48519313741
- APK artifact uploaded: still-sudoku-apk (11.2 MB; artifact retention through 2027-01-09).
- Release publishing is now configured for the initial v1.0.0 commit and future v* tags.

## Completed
- [x] Gradle and Android/Kotlin/Compose project setup.
- [x] Unique-solution Sudoku generator.
- [x] Game state, pencil notes, erase, hint, mistakes, timer, persistence.
- [x] Phone and tablet layouts.
- [x] Core unit tests.
- [x] CI build and APK artifact upload.
- [x] README and signing notes.
- [x] Stable Compose dependency set compatible with Android API36.

## Remaining
- [ ] Verify v1.0.0 GitHub Release was created and includes the APK.
- [ ] Download/install smoke test on Android phone and tablet/emulator.
- [ ] Record final Release URL and asset details.

## Notes
- Initial APK is debug-signed for sideloading/testing, not Play Store distribution.
- Play distribution requires a private release keystore and signed build.
- Append to WORKLOG.md at each session end.
