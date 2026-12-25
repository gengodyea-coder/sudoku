package app.sudoku.game

import app.sudoku.engine.Difficulty
import app.sudoku.engine.Puzzle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

private const val CLUES = "530070000600195000098000060800060003400803001700020006060000280000419005000080079"
private const val SOLUTION = "534678912672195348198342567859761423426853791713924856961537284287419635345286179"

fun sampleGame(): Game = Game.start(
    Difficulty.MEDIUM,
    Puzzle(IntArray(81) { CLUES[it].digitToInt() }, IntArray(81) { SOLUTION[it].digitToInt() }),
)

class GameTest {
    private val game = sampleGame()

    @Test fun rightNumberIsPlacedWithoutMistake() {
        val g = game.enter(2, 4)
        assertEquals(4, g.values[2])
        assertEquals(0, g.mistakes)
        assertFalse(g.isWrong(2))
    }

    @Test fun wrongNumberIsShownAndCounted() {
        val g = game.enter(2, 1)
        assertTrue(g.isWrong(2))
        assertEquals(1, g.mistakes)
    }

    @Test fun enteringTheSameNumberClearsIt() = assertEquals(0, game.enter(2, 4).enter(2, 4).values[2])

    @Test fun cluesCannotChange() {
        assertSame(game, game.enter(0, 1))
        assertSame(game, game.erase(0))
        assertSame(game, game.toggleNote(0, 1))
    }

    @Test fun rightNumberClearsRelatedNotesOnly() {
        // Cell 3 shares a row with cell 2; cell 62 shares nothing.
        val g = game.toggleNote(3, 4).toggleNote(3, 6).toggleNote(62, 4).enter(2, 4)
        assertFalse(g.hasNote(3, 4))
        assertTrue(g.hasNote(3, 6))
        assertTrue(g.hasNote(62, 4))
    }

    @Test fun wrongNumberKeepsRelatedNotes() =
        assertTrue(game.toggleNote(3, 1).enter(2, 1).hasNote(3, 1))

    @Test fun notesToggleAndNeedAnEmptyCell() {
        val g = game.toggleNote(2, 4)
        assertTrue(g.hasNote(2, 4))
        assertFalse(g.toggleNote(2, 4).hasNote(2, 4))
        val filled = game.enter(2, 1)
        assertSame(filled, filled.toggleNote(2, 4))
    }

    @Test fun eraseClearsValueThenNotes() {
        assertEquals(0, game.enter(2, 1).erase(2).values[2])
        assertFalse(game.toggleNote(2, 4).erase(2).hasNote(2, 4))
        assertSame(game, game.erase(2))
    }

    @Test fun undoRestoresBoardAndNotesButNotMistakes() {
        val g = game.toggleNote(3, 4).enter(2, 4).enter(5, 1)
        val back = g.undo().undo()
        assertEquals(0, back.values[2])
        assertTrue(back.hasNote(3, 4))
        assertEquals(1, back.mistakes)
        assertFalse(back.undo().canUndo)
        assertSame(game, game.undo())
    }

    @Test fun hintFillsSelectedCellElseAnUnsolvedOne() {
        val g = game.enter(2, 1)
        assertEquals(2, g.hintCell(2))
        val hinted = g.hint(2)
        assertEquals(4, hinted.values[2])
        assertEquals(1, hinted.hints)
        val other = hinted.hintCell(2)!!
        assertTrue(hinted.values[other] == 0)
    }

    @Test fun hintOnLastCellCompletesTheGame() {
        var g = game
        val open = (0 until 81).filter { CLUES[it] == '0' }
        for (i in open.dropLast(1)) g = g.enter(i, SOLUTION[i].digitToInt())
        assertFalse(g.isComplete)
        g = g.hint(g.hintCell(null)!!)
        assertTrue(g.isComplete)
        assertNull(g.hintCell(null))
        assertSame(g, g.enter(2, 1))
        assertSame(g, g.undo())
    }

    @Test fun remainingCountsRightPlacementsOnly() {
        val fives = CLUES.count { it == '5' }
        assertEquals(9 - fives, game.remaining(5))
        assertEquals(9 - fives, game.enter(2, 5).remaining(5))
    }

    @Test fun codecRoundTrips() {
        val g = game.toggleNote(3, 9).toggleNote(3, 1).enter(2, 1).enter(2, 4).hint(5).copy(seconds = 4000)
        assertEquals(g, GameCodec.decode(GameCodec.encode(g)))
        assertEquals(game, GameCodec.decode(GameCodec.encode(game)))
    }

    @Test fun codecRejectsDamagedData() {
        val good = GameCodec.encode(game.enter(2, 4))
        val bad = listOf("", "junk", "2" + good.drop(1), good.dropLast(5), good.replace("MEDIUM", "NOPE"), good.replaceFirst(SOLUTION, SOLUTION.replace('5', '0')))
        for (s in bad) assertNull(s.take(20), GameCodec.decode(s))
        assertNull(GameCodec.decode(null))
    }

    @Test fun historyIsBounded() {
        var g = game
        repeat(500) { g = g.toggleNote(2, 4) }
        assertTrue(GameCodec.encode(g).length < 40_000)
    }
}
