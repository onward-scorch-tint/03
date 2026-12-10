# Work Log

## 2026-12-10 — Still Sudoku v1.1.0 upgrade

### Starting point
- Repository: onward-scorch-tint/03; default branch main.
- v1.0.0 release was published and its APK verified.
- Existing UI used an ivory/sage palette, serif display title, responsive Compose layout, and offline gameplay.

### v1.1.0 changes
- Improved action hierarchy and typography: clearer display/body contrast, consistent compact labels, and tabular monospace timer.
- Added a confirmation step before starting a fresh puzzle or changing difficulty, reducing accidental loss of progress.
- Added undo and redo with a 100-move history cap. History covers entries, erasures, hints, and pencil-mark edits; it is scoped to the active app session.
- Added Auto Notes, which calculates candidates from the current row, column, and 3x3 box.
- Added unit tests for undo/redo, redo invalidation after a new move, and candidate validity.
- Incremented Android version to 1.1.0.
- Updated README and CI release workflow to support a version marker in a main-branch commit as well as normal v* tags.

### Validation status
- Pending GitHub Actions run for Kotlin compilation, unit tests, and APK assembly.
- Pending publication of v1.1.0 release APK after CI succeeds.
- Physical phone/tablet testing remains outstanding.

### Existing release reference
- v1.0.0: https://github.com/onward-scorch-tint/03/releases/tag/v1.0.0
- v1.0.0 APK is debug-signed and intended for sideloading/testing, not Google Play production distribution.
