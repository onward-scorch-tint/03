# TODO

Project: Still Sudoku — a native Kotlin Android game with automated APK releases.

## Current status
- Repository is public; default branch is `main`.
- Initial Kotlin/Jetpack Compose implementation has been added.
- The app is offline-first and uses local puzzle generation and SharedPreferences persistence.
- Responsive layouts are implemented for compact phone screens and wide tablet screens.
- GitHub Actions workflow is configured for tests, APK builds, artifacts, and tag-triggered GitHub Releases.
- CI has not yet completed successfully; the workflow and app still require a real build verification.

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
- [ ] Run GitHub Actions and fix all build/test/workflow failures.
- [ ] Inspect the produced APK and verify it is attached to a published GitHub Release.
- [ ] Record the final release URL and APK details here.

## Notes
- The first APK is built from the Android debug variant. It is signed for direct sideloading/testing, not Google Play production distribution.
- For Play Store distribution, configure a private release keystore and GitHub Actions secrets, then add a signed release build.
- Update this file and append to `WORKLOG.md` at the end of every project session.
