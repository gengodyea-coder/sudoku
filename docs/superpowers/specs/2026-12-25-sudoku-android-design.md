# Sudoku for Android: design

**Intent:** a polished, offline, native Sudoku game to publish on the Play Store.

## What it does
- **Home:** Continue (when a game is in progress) and New Game in Easy, Medium, Hard, Expert, with the best time for each. Starting over an unfinished game asks first.
- **Game:** 9×9 board, mistakes, timer, Undo, Erase, Notes, Hint, digits 1–9 with the count left.
- Tap a cell, then a number. Row, column, box and matching digits are highlighted.
- Wrong numbers turn red and are counted, but never end the game. Placing a right number clears it from related notes.
- Undo restores the board, never the mistake or hint count.
- Every generated puzzle has exactly one solution. Easy and Medium are solvable with single-candidate logic alone.
- Saved after every move; the timer runs only while the game is on screen.
- Finishing shows the time and the best time. Games that used hints don't set a best time.
- Light and dark themes follow the phone.

## Play Store
Target SDK 36, minimum 26. Minified app bundle, upload key read from an untracked file, adaptive icon, listing text and graphics, privacy policy.

## Non-goals
Ads, accounts, network access, analytics, daily challenges.

## Approaches
1. **Kotlin + Jetpack Compose (chosen):** current native standard, least UI code.
2. XML views: native, but more code for the same screens.
3. Flutter / React Native: cross-platform, not truly native.

## Structure
`engine` (solver, generator) and `game` (rules, save format) are plain Kotlin with no Android imports. `GameViewModel` joins them to `GameStore` (SharedPreferences) and the Compose `ui`.
