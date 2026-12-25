package app.sudoku.engine

import kotlin.random.Random

enum class Difficulty(val clues: Int, val singlesOnly: Boolean) {
    EASY(42, true),
    MEDIUM(34, true),
    HARD(29, false),
    EXPERT(25, false),
}

class Puzzle(val clues: IntArray, val solution: IntArray)

class Generator(private val random: Random = Random.Default) {

    /** Digs clues out of a full board while it keeps one solution, retrying when a board can't be dug far enough. */
    fun generate(difficulty: Difficulty): Puzzle {
        var best: Puzzle? = null
        repeat(MAX_ATTEMPTS) {
            val puzzle = dig(difficulty)
            val size = puzzle.clues.count { it != 0 }
            if (size == difficulty.clues) return puzzle
            if (best == null || size < best.clues.count { it != 0 }) best = puzzle
        }
        return best!!
    }

    private fun dig(difficulty: Difficulty): Puzzle {
        val solution = fullBoard()
        val board = solution.copyOf()
        var left = 81
        for (cell in (0 until 81).shuffled(random)) {
            if (left == difficulty.clues) break
            val digit = board[cell]
            board[cell] = 0
            val ok = if (difficulty.singlesOnly) Solver.solvableBySingles(board) else Solver.countSolutions(board, 2) == 1
            if (ok) left-- else board[cell] = digit
        }
        return Puzzle(board, solution)
    }

    /** The three diagonal boxes don't constrain each other, so any shuffle of them can be completed. */
    private fun fullBoard(): IntArray {
        val board = IntArray(81)
        for (box in 0 until 3) {
            val digits = (1..9).shuffled(random)
            for (i in 0 until 9) board[(box * 3 + i / 3) * 9 + box * 3 + i % 3] = digits[i]
        }
        return checkNotNull(Solver.solve(board))
    }

    private companion object {
        const val MAX_ATTEMPTS = 20
    }
}
