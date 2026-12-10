# TODO

Project: Still Sudoku — a native Kotlin Android game with automated APK releases.

## Current status
- Repository is public; default branch is `main`.
- Kotlin/Jetpack Compose app, puzzle engine, persistence, tests, and release workflow are committed.
- The app is offline-first and uses local puzzle generation and SharedPreferences persistence.
- Responsive layouts are implemented for compact phone screens and wide tablet screens.
- GitHub Actions workflow is active.
- Android SDK setup and Gradle wrapper verification have passed in CI.
- The first Gradle build found that Compose 1.12 / Material 3 1.5.0 require compile SDK 37; CI is being adjusted to install that platform from the preview channel.
- No APK has been verified or published yet.

## Completed
- [x] Create Android project structure and pin Gradle/Android/Kotlin/Compose versions.
- [x] Implement randomized Sudoku generation with unique-solution checking.
- [x] Implement game state, difficulty selection, pencil notes, erase, hints, mistakes, and timer.
- [x] Save and restore the current game locally.
- [x] Build responsive phone and tablet Compose layouts with a restrained visual theme.
- [x] Add unit tests for generation, solution uniqueness, invalid grids, givens, mistakes, notes, and hints.
- [x] Add GitHub Actions workflow for tests, debug APK build, artifacts, and tag-based Release uploads.
- [x] Add README and release installation/signing notes.

## Remaining
- [ ] Get the Android SDK 37 install and Gradle compile/test workflow passing.
- [ ] Fix any Kotlin, Compose, or unit-test failures reported by CI.
- [ ] Verify APK artifact and create the first version tag/release.
- [ ] Confirm the APK is attached to a published GitHub Release and record its URL here.

## Notes
- The first APK is built from the Android debug variant. It is signed for direct sideloading/testing, not Google Play production distribution.
- For Play Store distribution, configure a private release keystore and GitHub Actions secrets, then add a signed release build.
- Update this file and append to `WORKLOG.md` at the end of every project session.
