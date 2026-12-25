# Sudoku for Android Implementation Plan

**Goal:** build the app in the spec and leave it ready to sign and upload.
**Spec:** ../specs/2026-12-25-sudoku-android-design.md
**Execution:** inline, test-first, one commit per task.

## Global constraints
Kotlin 2.4.21, AGP 9.5.3, Compose BOM 2026.12.00; minSdk 26, targetSdk 36, compileSdk 37.2. No permissions.

## Review focus
- Corrupt or old saved data: start with no game, never crash.
- Process killed mid-game: Continue restores board, notes, undo, time.
- Double tap on New Game: one game generated.
- Large font sizes and landscape: board and controls stay usable.
- Hint on the last empty cell: game completes, no best time.

## Tasks
- [x] 1. Engine: `Solver.countSolutions(cells, limit)`, `Solver.solve`, `Solver.solvableBySingles`; `Generator(random).generate(difficulty): Puzzle`. Tests: uniqueness, clue counts, singles rule, contradictions.
- [x] 2. Rules: immutable `Game` with `enter`, `toggleNote`, `erase`, `hint`, `undo`; `GameCodec.encode/decode`. Tests: every rule in the spec, round trip, corrupt input.
- [x] 3. App: `GameStore`, `GameViewModel`, theme, Home and Game screens, icon. Tests: Compose UI tests on Robolectric, screenshots light, dark, landscape, large font.
- [x] 4. Release: signing config, R8 bundle, listing graphics and text, privacy policy, README.
