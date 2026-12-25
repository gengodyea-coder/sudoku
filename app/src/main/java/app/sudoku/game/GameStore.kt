package app.sudoku.game

import android.content.Context
import androidx.core.content.edit
import app.sudoku.engine.Difficulty

/** Keeps the current game and best times on the device. */
class GameStore(context: Context) {
    private val prefs = context.getSharedPreferences("sudoku", Context.MODE_PRIVATE)

    fun load(): Game? = GameCodec.decode(prefs.getString(GAME, null))

    fun save(game: Game) = prefs.edit { putString(GAME, GameCodec.encode(game)) }

    fun clear() = prefs.edit { remove(GAME) }

    fun bestTimes(): Map<Difficulty, Long> = Difficulty.entries
        .associateWith { prefs.getLong(bestKey(it), 0) }
        .filterValues { it > 0 }

    fun saveBest(difficulty: Difficulty, seconds: Long) = prefs.edit { putLong(bestKey(difficulty), seconds) }

    private fun bestKey(difficulty: Difficulty) = "best_${difficulty.name}"

    private companion object {
        const val GAME = "game"
    }
}
