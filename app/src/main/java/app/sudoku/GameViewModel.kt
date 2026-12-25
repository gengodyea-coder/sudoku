package app.sudoku

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.sudoku.engine.Difficulty
import app.sudoku.engine.Generator
import app.sudoku.game.Game
import app.sudoku.game.GameStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(private val store: GameStore) : ViewModel() {
    private var timer: Job? = null

    var game by mutableStateOf(store.load())
        private set
    var bestTimes by mutableStateOf(store.bestTimes())
        private set
    var selected by mutableStateOf<Int?>(null)
        private set
    var notesMode by mutableStateOf(false)
        private set
    var generating by mutableStateOf(false)
        private set
    var playing by mutableStateOf(false)
        private set

    /** True when the game just finished set a best time. */
    var newBest by mutableStateOf(false)
        private set

    fun newGame(difficulty: Difficulty) {
        if (generating) return
        generating = true
        viewModelScope.launch {
            val puzzle = withContext(Dispatchers.Default) { Generator().generate(difficulty) }
            val fresh = Game.start(difficulty, puzzle)
            store.save(fresh)
            game = fresh
            generating = false
            resume()
        }
    }

    fun resume() {
        if (game == null) return
        selected = null
        notesMode = false
        newBest = false
        playing = true
    }

    fun goHome() {
        if (generating) return
        playing = false
        if (game?.isComplete == true) game = null
    }

    fun select(cell: Int) {
        selected = cell
    }

    fun toggleNotesMode() {
        notesMode = !notesMode
    }

    fun digit(digit: Int) = onSelected { if (notesMode) toggleNote(it, digit) else enter(it, digit) }

    fun erase() = onSelected { erase(it) }

    fun undo() = update { undo() }

    fun hint() {
        val cell = game?.hintCell(selected) ?: return
        selected = cell
        update { hint(cell) }
    }

    /** Runs only while the game screen is in the foreground. */
    fun startTimer() {
        timer?.cancel()
        timer = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val current = game ?: continue
                if (!current.isComplete) game = current.copy(seconds = current.seconds + 1)
            }
        }
    }

    fun stopTimer() {
        timer?.cancel()
        timer = null
        game?.takeUnless { it.isComplete }?.let(store::save)
    }

    private fun onSelected(move: Game.(Int) -> Game) {
        selected?.let { cell -> update { move(cell) } }
    }

    private fun update(move: Game.() -> Game) {
        val before = game ?: return
        val after = before.move()
        if (after === before) return
        game = after
        if (after.isComplete) finish(after) else store.save(after)
    }

    private fun finish(done: Game) {
        store.clear()
        val best = bestTimes[done.difficulty]
        if (done.hints == 0 && (best == null || done.seconds < best)) {
            store.saveBest(done.difficulty, done.seconds.coerceAtLeast(1))
            bestTimes = store.bestTimes()
            newBest = true
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { GameViewModel(GameStore(checkNotNull(this[APPLICATION_KEY]))) }
        }
    }
}
