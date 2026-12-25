package app.sudoku.game

import app.sudoku.engine.Difficulty

/** Saves a game as one line of text. Anything unreadable decodes to null, so bad data can't stop the app opening. */
object GameCodec {
    private const val VERSION = "1"

    fun encode(game: Game): String = with(game) {
        listOf(
            VERSION, difficulty.name, mistakes, hints, seconds,
            clues.joinToString(""), solution.joinToString(""), encode(board),
            history.joinToString(",") { encode(it) },
        ).joinToString("|")
    }

    fun decode(text: String?): Game? {
        val parts = text?.split("|") ?: return null
        if (parts.size != 9 || parts[0] != VERSION) return null
        return try {
            val clues = digits(parts[5])
            val solution = digits(parts[6])
            val board = snapshot(parts[7])
            val history = if (parts[8].isEmpty()) emptyList() else parts[8].split(",").map(::snapshot)
            require(solution.none { it == 0 })
            require((history + board + Snapshot(solution, clues)).all { s -> clues.indices.all { clues[it] == 0 || clues[it] == s.values[it] } })
            Game(
                Difficulty.valueOf(parts[1]), clues, solution, board, history,
                mistakes = parts[2].toInt(), hints = parts[3].toInt(), seconds = parts[4].toLong(),
            )
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    /** 81 digits, then each cell's notes as two base-36 characters. */
    private fun encode(s: Snapshot) =
        s.values.joinToString("") + s.notes.joinToString("") { it.toString(36).padStart(2, '0') }

    private fun snapshot(text: String): Snapshot {
        require(text.length == 81 * 3)
        val notes = text.drop(81).chunked(2).map { it.toInt(36) }
        require(notes.all { it in 0..0x1FF })
        return Snapshot(digits(text.take(81)), notes)
    }

    private fun digits(text: String): List<Int> {
        require(text.length == 81)
        return text.map { it.digitToInt() }
    }
}
