package app.sudoku.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Board colours that Material's scheme has no roles for. */
class BoardColors(
    val cell: Color,
    val related: Color,
    val sameDigit: Color,
    val selected: Color,
    val wrong: Color,
    val thinLine: Color,
    val thickLine: Color,
    val clueText: Color,
    val entryText: Color,
    val noteText: Color,
    val wrongText: Color,
)

val LocalBoardColors = staticCompositionLocalOf<BoardColors> { error("Use SudokuTheme") }

private val lightScheme = lightColorScheme(
    primary = Color(0xFF2F4FA8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4FF),
    onPrimaryContainer = Color(0xFF12265E),
    secondaryContainer = Color(0xFFE6E9F4),
    onSecondaryContainer = Color(0xFF1C2338),
    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF1A1D27),
    surface = Color(0xFFF7F8FC),
    onSurface = Color(0xFF1A1D27),
    onSurfaceVariant = Color(0xFF555B6E),
)

private val darkScheme = darkColorScheme(
    primary = Color(0xFFAFC1FF),
    onPrimary = Color(0xFF12265E),
    primaryContainer = Color(0xFF2C4387),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondaryContainer = Color(0xFF262B3A),
    onSecondaryContainer = Color(0xFFE1E5F2),
    background = Color(0xFF11131A),
    onBackground = Color(0xFFE4E6EF),
    surface = Color(0xFF11131A),
    onSurface = Color(0xFFE4E6EF),
    onSurfaceVariant = Color(0xFFA9AFC2),
)

private val lightBoard = BoardColors(
    cell = Color.White,
    related = Color(0xFFEDF0FA),
    sameDigit = Color(0xFFCBD6FB),
    selected = Color(0xFFA9BCF8),
    wrong = Color(0xFFFFDAD8),
    thinLine = Color(0xFFC3C8D8),
    thickLine = Color(0xFF3A4157),
    clueText = Color(0xFF1A1D27),
    entryText = Color(0xFF2F4FA8),
    noteText = Color(0xFF555B6E),
    wrongText = Color(0xFFB3161B),
)

private val darkBoard = BoardColors(
    cell = Color(0xFF181B25),
    related = Color(0xFF222738),
    sameDigit = Color(0xFF33457F),
    selected = Color(0xFF4560B5),
    wrong = Color(0xFF55222A),
    thinLine = Color(0xFF3A4055),
    thickLine = Color(0xFF9AA3BF),
    clueText = Color(0xFFF1F2F8),
    entryText = Color(0xFFAFC1FF),
    noteText = Color(0xFFB4BACD),
    wrongText = Color(0xFFFFB3AE),
)

@Composable
fun SudokuTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalBoardColors provides if (dark) darkBoard else lightBoard) {
        MaterialTheme(colorScheme = if (dark) darkScheme else lightScheme, content = content)
    }
}
