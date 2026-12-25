package app.sudoku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.sudoku.GameViewModel
import app.sudoku.R
import app.sudoku.engine.Difficulty

private val buttonShape = RoundedCornerShape(16.dp)
private val buttonPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp)

@Composable
fun HomeScreen(model: GameViewModel) {
    val saved = model.game
    var confirming by rememberSaveable { mutableStateOf<Difficulty?>(null) }

    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = 440.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(20.dp))
            if (saved != null) {
                Button(
                    onClick = model::resume,
                    enabled = !model.generating,
                    shape = buttonShape,
                    contentPadding = buttonPadding,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ButtonRow(
                        stringResource(R.string.continue_game),
                        stringResource(R.string.continue_detail, saved.difficulty.label(), formatTime(saved.seconds)),
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            Text(stringResource(R.string.new_game), style = MaterialTheme.typography.titleMedium)
            for (difficulty in Difficulty.entries) {
                FilledTonalButton(
                    onClick = { if (saved == null) model.newGame(difficulty) else confirming = difficulty },
                    enabled = !model.generating,
                    shape = buttonShape,
                    contentPadding = buttonPadding,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ButtonRow(
                        difficulty.label(),
                        model.bestTimes[difficulty]?.let { stringResource(R.string.best_time, formatTime(it)) },
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(4.dp)) {
                if (model.generating) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }

    confirming?.let { difficulty ->
        AlertDialog(
            onDismissRequest = { confirming = null },
            title = { Text(stringResource(R.string.replace_title)) },
            text = { Text(stringResource(R.string.replace_text, saved?.difficulty?.label().orEmpty())) },
            confirmButton = {
                TextButton(onClick = {
                    confirming = null
                    model.newGame(difficulty)
                }) { Text(stringResource(R.string.replace_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun ButtonRow(title: String, detail: String?) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (detail != null) Text(detail, style = MaterialTheme.typography.bodyMedium)
    }
}
