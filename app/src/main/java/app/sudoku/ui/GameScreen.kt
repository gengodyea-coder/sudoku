package app.sudoku.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.sudoku.GameViewModel
import app.sudoku.R
import app.sudoku.game.Game

private const val DISABLED = 0.38f

/** Beyond this, larger text would push the number keys off small screens. Board digits scale with the board instead. */
private const val MAX_FONT_SCALE = 1.3f

@Composable
fun GameScreen(model: GameViewModel, game: Game) {
    val density = LocalDensity.current
    val capped = Density(density.density, density.fontScale.coerceAtMost(MAX_FONT_SCALE))
    CompositionLocalProvider(LocalDensity provides capped) {
        BoxWithConstraints(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (maxWidth > maxHeight) Landscape(model, game)
            // On short or square windows the board gives way so the controls stay reachable.
            else Portrait(model, game, contentWidth = minOf(maxWidth, maxHeight * 0.54f), roomy = maxHeight > 640.dp)
        }
    }
    if (game.isComplete) SolvedDialog(model, game)
}

@Composable
private fun Landscape(model: GameViewModel, game: Game) {
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
        Board(game, model.selected, model::select, Modifier.fillMaxHeight())
        Column(
            Modifier.widthIn(max = 440.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Header(game, model::goHome)
            Tools(model, game)
            Digits(model, game, perRow = 5)
        }
    }
}

@Composable
private fun Portrait(model: GameViewModel, game: Game, contentWidth: Dp, roomy: Boolean) {
    Column(Modifier.width(contentWidth)) {
        Header(game, model::goHome)
        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(if (roomy) 24.dp else 6.dp, Alignment.CenterVertically),
        ) {
            Board(game, model.selected, model::select)
            Tools(model, game)
            Digits(model, game, perRow = 9)
        }
    }
}

@Composable
private fun Header(game: Game, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
        }
        Column(Modifier.weight(1f).padding(start = 4.dp)) {
            Text(game.difficulty.label(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.mistakes, game.mistakes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            formatTime(game.seconds),
            // Fixed-width digits stop the clock shifting every second.
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            modifier = Modifier.padding(end = 8.dp),
        )
    }
}

@Composable
private fun Tools(model: GameViewModel, game: Game) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val each = Modifier.weight(1f)
        Tool(R.string.undo, R.drawable.ic_undo, each.clickable(game.canUndo, role = Role.Button, onClick = model::undo), enabled = game.canUndo)
        Tool(R.string.erase, R.drawable.ic_erase, each.clickable(role = Role.Button, onClick = model::erase))
        Tool(
            R.string.notes, R.drawable.ic_notes,
            each.toggleable(model.notesMode, role = Role.Switch, onValueChange = { model.toggleNotesMode() }),
            active = model.notesMode,
        )
        Tool(R.string.hint, R.drawable.ic_hint, each.clickable(role = Role.Button, onClick = model::hint))
    }
}

@Composable
private fun Tool(
    @StringRes label: Int,
    @DrawableRes icon: Int,
    modifier: Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val content = if (active) scheme.onPrimary else scheme.onSurface
    Column(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(modifier)
            .background(if (active) scheme.primary else scheme.surface)
            .heightIn(min = 56.dp)
            .alpha(if (enabled) 1f else DISABLED)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Icon(painterResource(icon), null, tint = content)
        Text(stringResource(label), style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
    }
}

@Composable
private fun Digits(model: GameViewModel, game: Game, perRow: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in (1..9).chunked(perRow)) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (digit in row) DigitKey(digit, game.remaining(digit), { model.digit(digit) }, Modifier.weight(1f))
            repeat(perRow - row.size) { Box(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun DigitKey(digit: Int, left: Int, onClick: () -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val description = stringResource(R.string.digit_description, digit, left)
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(scheme.secondaryContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .heightIn(min = 60.dp)
            .alpha(if (left > 0) 1f else DISABLED)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            digit.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = scheme.primary,
            modifier = Modifier.clearAndSetSemantics {},
        )
        Text(
            left.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

@Composable
private fun SolvedDialog(model: GameViewModel, game: Game) {
    val best = model.bestTimes[game.difficulty]
    AlertDialog(
        onDismissRequest = model::goHome,
        title = { Text(stringResource(R.string.solved)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.solved_time, game.difficulty.label(), formatTime(game.seconds)),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(stringResource(R.string.mistakes, game.mistakes))
                when {
                    model.newBest -> Text(stringResource(R.string.new_best))
                    best != null -> Text(stringResource(R.string.best_time, formatTime(best)))
                }
                if (game.hints > 0) Text(stringResource(R.string.hints_no_best))
            }
        },
        confirmButton = {
            TextButton(onClick = { model.newGame(game.difficulty) }, enabled = !model.generating) {
                Text(stringResource(R.string.new_game))
            }
        },
        dismissButton = {
            TextButton(onClick = model::goHome, enabled = !model.generating) { Text(stringResource(R.string.home)) }
        },
    )
}
