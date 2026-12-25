package app.sudoku.game

import app.sudoku.engine.Difficulty
import app.sudoku.engine.Puzzle
import app.sudoku.engine.peers

/** Player-visible board. [notes] holds a bitmask per cell, bit 0 for digit 1. */
data class Snapshot(val values: List<Int>, val notes: List<Int>)

/** An immutable game. Every move returns the next state, or this same instance when the move isn't allowed. */
data class Game(
    val difficulty: Difficulty,
    val clues: List<Int>,
    val solution: List<Int>,
    val board: Snapshot,
    val history: List<Snapshot> = emptyList(),
    val mistakes: Int = 0,
    val hints: Int = 0,
    val seconds: Long = 0,
) {
    val values get() = board.values
    val isComplete get() = values == solution
    val canUndo get() = history.isNotEmpty() && !isComplete

    fun isClue(cell: Int) = clues[cell] != 0
    fun isWrong(cell: Int) = values[cell] != 0 && values[cell] != solution[cell]
    fun hasNote(cell: Int, digit: Int) = board.notes[cell] and bit(digit) != 0
    fun remaining(digit: Int) = 9 - (0 until 81).count { values[it] == digit && solution[it] == digit }

    /** Places [digit], or clears the cell when it already holds it. */
    fun enter(cell: Int, digit: Int): Game = when {
        locked(cell) -> this
        values[cell] == digit -> erase(cell)
        solution[cell] == digit -> move(place(cell, digit))
        else -> move(Snapshot(values.with(cell, digit), board.notes.with(cell, 0))).copy(mistakes = mistakes + 1)
    }

    fun toggleNote(cell: Int, digit: Int): Game =
        if (locked(cell) || values[cell] != 0) this
        else move(board.copy(notes = board.notes.with(cell, board.notes[cell] xor bit(digit))))

    fun erase(cell: Int): Game =
        if (locked(cell) || (values[cell] == 0 && board.notes[cell] == 0)) this
        else move(Snapshot(values.with(cell, 0), board.notes.with(cell, 0)))

    /** The cell a hint would fill: [selected] if it still needs solving, otherwise any that does. */
    fun hintCell(selected: Int?): Int? =
        selected?.takeIf { values[it] != solution[it] }
            ?: (0 until 81).filter { values[it] != solution[it] }.randomOrNull()

    fun hint(cell: Int): Game =
        if (locked(cell) || values[cell] == solution[cell]) this
        else move(place(cell, solution[cell])).copy(hints = hints + 1)

    fun undo(): Game = if (canUndo) copy(board = history.last(), history = history.dropLast(1)) else this

    private fun locked(cell: Int) = isClue(cell) || isComplete

    private fun move(next: Snapshot) = copy(board = next, history = (history + board).takeLast(MAX_UNDO))

    private fun place(cell: Int, digit: Int): Snapshot {
        val notes = board.notes.toMutableList()
        notes[cell] = 0
        for (p in peers[cell]) notes[p] = notes[p] and bit(digit).inv()
        return Snapshot(values.with(cell, digit), notes)
    }

    private fun bit(digit: Int) = 1 shl digit - 1

    private fun List<Int>.with(index: Int, value: Int) = toMutableList().also { it[index] = value }

    companion object {
        const val MAX_UNDO = 100

        fun start(difficulty: Difficulty, puzzle: Puzzle): Game {
            val clues = puzzle.clues.toList()
            return Game(difficulty, clues, puzzle.solution.toList(), Snapshot(clues, List(81) { 0 }))
        }
    }
}
