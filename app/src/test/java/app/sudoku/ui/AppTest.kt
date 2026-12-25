package app.sudoku.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import app.sudoku.GameViewModel
import app.sudoku.MainActivity
import app.sudoku.engine.Difficulty
import app.sudoku.game.Game
import app.sudoku.game.GameStore
import app.sudoku.game.sampleGame
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-420dpi")
class AppTest {
    @get:Rule val compose = createEmptyComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val store = GameStore(context)
    private var scenario: ActivityScenario<MainActivity>? = null

    @After fun close() {
        scenario?.close()
    }

    private fun launch(game: Game? = null) {
        game?.let(store::save)
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    private fun resume(game: Game) {
        launch(game)
        compose.onNodeWithText("Continue").performClick()
    }

    private fun cell(row: Int, col: Int, state: String) =
        compose.onNodeWithContentDescription("Row $row, column $col, $state")

    private fun key(digit: Int) = compose.onNode(
        SemanticsMatcher("key $digit") { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it.matches(Regex("$digit, \\d left")) } == true
        },
    )

    private fun press(digit: Int) {
        key(digit).performClick()
    }

    private fun almostDone(): Game {
        val g = sampleGame()
        return (0 until 80).filter { !g.isClue(it) && it != 2 }.fold(g) { s, i -> s.enter(i, s.solution[i]) }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        scenario!!.onActivity { activity ->
            val view = activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            val file = File("build/screenshots/$name.png").apply { parentFile!!.mkdirs() }
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun newGameOpensABoard() {
        launch()
        compose.onNodeWithText("Continue").assertDoesNotExist()
        compose.onNodeWithText("Easy").performClick()
        compose.waitUntil(20_000) {
            compose.onAllNodesWithContentDescription("given", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(Difficulty.EASY, store.load()!!.difficulty)
    }

    @Test fun playUndoNotesAndMistakes() {
        resume(sampleGame())
        cell(1, 3, "empty").performClick()
        press(1)
        cell(1, 3, "1, wrong").assertIsDisplayed()
        compose.onNodeWithText("Mistakes 1").assertIsDisplayed()
        compose.onNodeWithText("Undo").performClick()
        cell(1, 3, "empty").assertIsDisplayed()
        compose.onNodeWithText("Notes").performClick()
        press(4)
        press(1)
        cell(1, 3, "notes 1 4").assertIsDisplayed()
        compose.onNodeWithText("Erase").performClick()
        cell(1, 3, "empty").assertIsDisplayed()
    }

    @Test fun gameSurvivesRestartWithUndo() {
        resume(sampleGame())
        cell(1, 3, "empty").performClick()
        press(4)
        scenario!!.close()
        launch()
        compose.onNodeWithText("Continue").performClick()
        cell(1, 3, "4").assertIsDisplayed()
        compose.onNodeWithText("Undo").performClick()
        cell(1, 3, "empty").assertIsDisplayed()
    }

    @Test fun timerRunsOnlyInForeground() {
        resume(sampleGame().copy(seconds = 10))
        compose.waitForIdle()
        shadowOf(RuntimeEnvironment.getApplication().mainLooper).idleFor(Duration.ofSeconds(5))
        scenario!!.moveToState(Lifecycle.State.CREATED)
        val paused = store.load()!!.seconds
        assertTrue("was $paused", paused in 14..16)
        shadowOf(RuntimeEnvironment.getApplication().mainLooper).idleFor(Duration.ofSeconds(60))
        scenario!!.moveToState(Lifecycle.State.RESUMED)
        scenario!!.moveToState(Lifecycle.State.CREATED)
        assertTrue(store.load()!!.seconds <= paused + 1)
    }

    @Test fun finishingSavesBestTime() {
        resume(almostDone().copy(seconds = 200))
        cell(1, 3, "empty").performClick()
        press(4)
        compose.onNodeWithText("Solved").assertIsDisplayed()
        compose.onNodeWithText("New best time").assertIsDisplayed()
        assertNull(store.load())
        assertTrue(store.bestTimes()[Difficulty.MEDIUM]!! in 200..205)
        compose.onNodeWithText("Home").performClick()
        compose.onNodeWithText("Continue").assertDoesNotExist()
        compose.onNodeWithText("Best 03:2", substring = true).assertIsDisplayed()
    }

    @Test fun finishingWithAHintSavesNoBestTime() {
        resume(almostDone())
        compose.onNodeWithText("Hint").performClick()
        compose.onNodeWithText("Solved").assertIsDisplayed()
        compose.onNodeWithText("New best time").assertDoesNotExist()
        assertTrue(store.bestTimes().isEmpty())
    }

    @Test fun replacingAGameAsksFirst() {
        launch(sampleGame())
        compose.onNodeWithText("Hard").performClick()
        compose.onNodeWithText("Start a new game?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(Difficulty.MEDIUM, store.load()!!.difficulty)
        compose.onNodeWithText("Continue").assertIsDisplayed()
    }

    @Test fun doubleTapStartsOneGame() {
        val model = GameViewModel(store)
        model.newGame(Difficulty.EASY)
        model.newGame(Difficulty.EXPERT)
        compose.waitUntil(20_000) {
            shadowOf(RuntimeEnvironment.getApplication().mainLooper).idle()
            !model.generating
        }
        assertEquals(Difficulty.EASY, model.game!!.difficulty)
    }

    @Test fun damagedSaveOpensHome() {
        context.getSharedPreferences("sudoku", Context.MODE_PRIVATE).edit().putString("game", "1|broken").commit()
        launch()
        compose.onNodeWithText("Easy").assertIsDisplayed()
        compose.onNodeWithText("Continue").assertDoesNotExist()
    }

    private fun midGame(): Game {
        var g = sampleGame().copy(seconds = 272)
        for (i in listOf(3, 10, 14, 20, 28, 33, 39, 46, 57, 66)) if (!g.isClue(i)) g = g.enter(i, g.solution[i])
        for ((cell, digits) in mapOf(2 to listOf(1, 2, 4), 5 to listOf(2, 4, 8), 29 to listOf(5, 9), 55 to listOf(6, 8), 74 to listOf(1, 5)))
            for (d in digits) if (g.values[cell] == 0) g = g.toggleNote(cell, d)
        return g.enter(6, 1)
    }

    private fun gameShot(name: String) {
        resume(midGame())
        cell(5, 5, "empty").performClick()
        key(9).assertIsDisplayed()
        press(5)
        cell(5, 5, "5").assertIsDisplayed()
        shot(name)
    }

    @Test fun shotHome() = homeShot("home")

    private fun homeShot(name: String) {
        store.saveBest(Difficulty.EASY, 251)
        store.saveBest(Difficulty.MEDIUM, 498)
        launch(midGame())
        shot(name)
    }

    @Test fun shotGame() = gameShot("game")

    // Play Store screenshots may be at most twice as tall as they are wide.
    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun storeGame() = gameShot("store-2-game")

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun storeHome() = homeShot("store-1-home")

    @Test @Config(qualifiers = "w360dp-h640dp-night-xxhdpi") fun storeDark() = gameShot("store-3-dark")

    @Test @Config(qualifiers = "+night") fun shotDark() = gameShot("game-dark")

    @Test @Config(qualifiers = "+w891dp-h411dp-land") fun shotLandscape() {
        gameShot("landscape")
        compose.onNodeWithText("Hint").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w320dp-h533dp-xhdpi", fontScale = 2f) fun shotSmallLargeFont() = gameShot("small-large-font")

    @Test @Config(qualifiers = "w800dp-h1280dp-xhdpi") fun shotTablet() = gameShot("tablet")
}
