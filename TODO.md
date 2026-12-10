# TODO

Project: Kotlin Android application with automated APK builds and GitHub Releases.

## Current status
- Repository is public; default branch is `main`.
- The current `main` tree is empty.
- No Android/Gradle project exists yet.
- Build/release automation is not configured.

## Next steps
- [ ] Confirm the app's purpose, core features, and minimum Android version.
- [ ] Choose the Android project setup (Kotlin, Gradle, Android Gradle Plugin, UI toolkit).
- [ ] Create the Android project structure and initial application.
- [ ] Add a GitHub Actions workflow to build a debug APK on pushes and manual dispatch.
- [ ] Add tag-triggered release automation (for example, `v1.0.0`) that builds and attaches the intended APK to a GitHub Release.
- [ ] Validate the workflow with a real GitHub Actions run.
- [ ] Document local build and release steps in `README.md`.

## Working rules
- Update this file when tasks are completed, added, or reprioritized.
- Keep `WORKLOG.md` chronological and append an entry for each work session.
- Do not mark a build/release task complete until it has been verified by an actual workflow run.
