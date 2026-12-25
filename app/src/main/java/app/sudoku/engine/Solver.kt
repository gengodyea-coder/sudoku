package app.sudoku.engine

/** The 20 cells sharing a row, column or box with each cell. */
val peers: Array<IntArray> = Array(81) { a ->
    (0 until 81).filter { b -> a != b && (a / 9 == b / 9 || a % 9 == b % 9 || boxOf(a) == boxOf(b)) }.toIntArray()
}

private val units: List<IntArray> = buildList {
    for (u in 0 until 9) {
        add(IntArray(9) { u * 9 + it })
        add(IntArray(9) { it * 9 + u })
        add((0 until 81).filter { boxOf(it) == u }.toIntArray())
    }
}

fun boxOf(cell: Int): Int = cell / 27 * 3 + cell % 9 / 3

/** Boards are 81 ints in row order, 0 meaning empty. */
object Solver {
    private const val ALL = 0x1FF

    fun countSolutions(cells: IntArray, limit: Int): Int = Search(cells, limit).also { it.run() }.found

    fun solve(cells: IntArray): IntArray? = Search(cells, 1).also { it.run() }.first

    /** True if naked and hidden singles alone finish the board, so no guessing or advanced techniques are needed. */
    fun solvableBySingles(cells: IntArray): Boolean {
        if (hasConflict(cells)) return false
        val board = cells.copyOf()
        do {
            var progress = false
            for (i in 0 until 81) if (board[i] == 0) {
                val c = candidates(board, i)
                if (c.countOneBits() == 1) {
                    board[i] = c.countTrailingZeroBits() + 1
                    progress = true
                }
            }
            for (unit in units) for (digit in 1..9) {
                if (unit.any { board[it] == digit }) continue
                val spot = unit.filter { board[it] == 0 && candidates(board, it) and (1 shl digit - 1) != 0 }
                if (spot.size == 1) {
                    board[spot[0]] = digit
                    progress = true
                }
            }
        } while (progress)
        return board.none { it == 0 } && !hasConflict(board)
    }

    private fun hasConflict(cells: IntArray) =
        (0 until 81).any { i -> cells[i] != 0 && peers[i].any { cells[it] == cells[i] } }

    private fun candidates(board: IntArray, cell: Int): Int {
        var used = 0
        for (p in peers[cell]) if (board[p] != 0) used = used or (1 shl board[p] - 1)
        return ALL and used.inv()
    }

    /** Backtracking that always branches on the cell with the fewest candidates. */
    private class Search(cells: IntArray, private val limit: Int) {
        private val board = cells.copyOf()
        private val rows = IntArray(9)
        private val cols = IntArray(9)
        private val boxes = IntArray(9)
        private val valid = !hasConflict(cells)
        var found = 0
        var first: IntArray? = null

        init {
            for (i in 0 until 81) if (board[i] != 0) flip(i, 1 shl board[i] - 1)
        }

        private fun flip(cell: Int, bit: Int) {
            rows[cell / 9] = rows[cell / 9] xor bit
            cols[cell % 9] = cols[cell % 9] xor bit
            boxes[boxOf(cell)] = boxes[boxOf(cell)] xor bit
        }

        fun run() {
            if (valid) step()
        }

        private fun step() {
            var cell = -1
            var options = 0
            var fewest = 10
            for (i in 0 until 81) if (board[i] == 0) {
                val c = ALL and (rows[i / 9] or cols[i % 9] or boxes[boxOf(i)]).inv()
                val n = c.countOneBits()
                if (n < fewest) {
                    fewest = n
                    cell = i
                    options = c
                    if (n <= 1) break
                }
            }
            if (cell == -1) {
                if (found++ == 0) first = board.copyOf()
                return
            }
            while (options != 0 && found < limit) {
                val bit = options.takeLowestOneBit()
                options = options xor bit
                board[cell] = bit.countTrailingZeroBits() + 1
                flip(cell, bit)
                step()
                flip(cell, bit)
                board[cell] = 0
            }
        }
    }
}
