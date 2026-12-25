package app.sudoku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.sudoku.R
import app.sudoku.engine.boxOf
import app.sudoku.game.Game

@Composable
fun Board(game: Game, selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalBoardColors.current
    BoxWithConstraints(modifier.aspectRatio(1f)) {
        val cellSize = maxWidth / 9
        Column(
            Modifier.fillMaxSize().drawWithContent {
                drawContent()
                // Thin lines first so the box borders sit on top of them.
                for (thick in listOf(false, true)) for (i in 0..9) {
                    if ((i % 3 == 0) != thick) continue
                    val at = size.width * i / 9
                    val color = if (thick) colors.thickLine else colors.thinLine
                    val width = (if (thick) 2.dp else 1.dp).toPx()
                    drawLine(color, Offset(at, 0f), Offset(at, size.height), width, StrokeCap.Square)
                    drawLine(color, Offset(0f, at), Offset(size.width, at), width, StrokeCap.Square)
                }
            },
        ) {
            for (row in 0 until 9) Row(Modifier.fillMaxWidth().weight(1f)) {
                for (col in 0 until 9) {
                    val cell = row * 9 + col
                    Cell(
                        game, cell, cellSize,
                        background = cellColor(game, cell, selected, colors),
                        isSelected = cell == selected,
                        onSelect = { onSelect(cell) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

private fun cellColor(game: Game, cell: Int, selected: Int?, colors: BoardColors): Color = when {
    cell == selected -> colors.selected
    game.isWrong(cell) -> colors.wrong
    selected == null -> colors.cell
    game.values[cell] != 0 && game.values[cell] == game.values[selected] -> colors.sameDigit
    cell / 9 == selected / 9 || cell % 9 == selected % 9 || boxOf(cell) == boxOf(selected) -> colors.related
    else -> colors.cell
}

@Composable
private fun Cell(
    game: Game,
    cell: Int,
    size: Dp,
    background: Color,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier,
) {
    val colors = LocalBoardColors.current
    val value = game.values[cell]
    val notes = (1..9).filter { game.hasNote(cell, it) }
    val state = when {
        game.isClue(cell) -> stringResource(R.string.cell_clue, value)
        game.isWrong(cell) -> stringResource(R.string.cell_wrong, value)
        value != 0 -> stringResource(R.string.cell_value, value)
        notes.isNotEmpty() -> stringResource(R.string.cell_notes, notes.joinToString(" "))
        else -> stringResource(R.string.cell_empty)
    }
    val description = stringResource(R.string.cell_position, cell / 9 + 1, cell % 9 + 1) + ", " + state
    Box(
        modifier
            .background(background)
            .clickable(onClick = onSelect)
            .clearAndSetSemantics {
                contentDescription = description
                selected = isSelected
                onClick { onSelect(); true }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (value != 0) {
            val wrong = game.isWrong(cell)
            Text(
                value.toString(),
                color = if (wrong) colors.wrongText else if (game.isClue(cell)) colors.clueText else colors.entryText,
                fontWeight = if (game.isClue(cell)) FontWeight.SemiBold else FontWeight.Normal,
                textDecoration = if (wrong) TextDecoration.Underline else null,
                style = digitStyle(size * 0.6f),
            )
        } else if (notes.isNotEmpty()) {
            Column(Modifier.fillMaxSize(0.88f)) {
                for (r in 0 until 3) Row(Modifier.fillMaxWidth().weight(1f)) {
                    for (c in 1..3) Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        val digit = r * 3 + c
                        if (digit in notes) Text(digit.toString(), color = colors.noteText, style = digitStyle(size * 0.26f))
                    }
                }
            }
        }
    }
}

/** Sized from the cell, not the font setting, so digits always fit the board. */
@Composable
private fun digitStyle(size: Dp): TextStyle {
    val text = with(LocalDensity.current) { size.toSp() }
    return TextStyle(
        fontSize = text,
        lineHeight = text,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
}
