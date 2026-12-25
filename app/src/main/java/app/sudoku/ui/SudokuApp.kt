package app.sudoku.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sudoku.GameViewModel
import app.sudoku.R
import app.sudoku.engine.Difficulty

@Composable
fun SudokuApp(model: GameViewModel = viewModel(factory = GameViewModel.Factory)) = SudokuTheme {
    Surface(Modifier.fillMaxSize()) {
        val game = model.game
        if (model.playing && game != null) {
            BackHandler(onBack = model::goHome)
            LifecycleResumeEffect(Unit) {
                model.startTimer()
                onPauseOrDispose { model.stopTimer() }
            }
            GameScreen(model, game)
        } else {
            HomeScreen(model)
        }
    }
}

@Composable
fun Difficulty.label(): String = stringResource(
    when (this) {
        Difficulty.EASY -> R.string.easy
        Difficulty.MEDIUM -> R.string.medium
        Difficulty.HARD -> R.string.hard
        Difficulty.EXPERT -> R.string.expert
    },
)

fun formatTime(seconds: Long): String {
    val h = seconds / 3600
    val m = seconds / 60 % 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
