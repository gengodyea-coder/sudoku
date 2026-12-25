package app.sudoku.engine

import kotlin.random.Random
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineTest {
    private val puzzle = parse("530070000600195000098000060800060003400803001700020006060000280000419005000080079")
    private val solution = parse("534678912672195348198342567859761423426853791713924856961537284287419635345286179")

    private fun parse(s: String) = IntArray(81) { s[it].digitToInt() }

    @Test fun solvesKnownPuzzle() {
        assertArrayEquals(solution, Solver.solve(puzzle))
        assertEquals(1, Solver.countSolutions(puzzle, 2))
        assertTrue(Solver.solvableBySingles(puzzle))
    }

    @Test fun countStopsAtLimit() = assertEquals(2, Solver.countSolutions(IntArray(81), 2))

    @Test fun contradictionHasNoSolution() {
        val bad = IntArray(81).also { it[0] = 5; it[8] = 5 }
        assertEquals(0, Solver.countSolutions(bad, 2))
        assertNull(Solver.solve(bad))
        assertFalse(Solver.solvableBySingles(bad))
    }

    @Test fun generatedPuzzlesAreUniqueAndMatchDifficulty() {
        for (difficulty in Difficulty.entries) for (seed in 0 until 25) {
            val p = Generator(Random(seed)).generate(difficulty)
            val label = "$difficulty seed $seed"
            assertEquals(label, 1, Solver.countSolutions(p.clues, 2))
            assertArrayEquals(label, p.solution, Solver.solve(p.clues))
            val clues = p.clues.count { it != 0 }
            assertTrue("$label has $clues clues", clues in difficulty.clues..difficulty.clues + 3)
            if (difficulty.singlesOnly) assertTrue(label, Solver.solvableBySingles(p.clues))
        }
    }

    @Test fun peersAreTwentyDistinctCells() {
        for (i in 0 until 81) {
            assertEquals(20, peers[i].distinct().size)
            assertFalse(i in peers[i])
        }
    }
}
