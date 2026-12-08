package dev.fezojko.solver.sudoku.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SudokuColors(
    val sudokuBorder: Color,
    val tileBackground: Color,
    val specialTileBackground: Color,
    val textValueColor: Color,
    val tileErrorBackground: Color,
    val areaErrorBackground: Color,
    val markedAsReasonTileBackground: Color,
    val markedAsAreaTileBackground: Color,
    val markedAsAddedTileBackground: Color,
)

val LocalSudokuColors = staticCompositionLocalOf<SudokuColors> {
    error("No SudokuColors provided")
}

val LightSudokuColors = SudokuColors(
    sudokuBorder = Color(0xFF212121),
    tileBackground = Color.White,
    specialTileBackground = Color(0xFFE3F2FD),
    textValueColor = Color(0xFF212121),
    tileErrorBackground = Color(0xFFFC6969),
    areaErrorBackground = Color(0xFFFFEBEE),
    markedAsAreaTileBackground = Color(0xFFFFF9C4),
    markedAsReasonTileBackground = Color(0xFFC5EEC8),
    markedAsAddedTileBackground = Color(0xFF94CE96),
)

val DarkSudokuColors = SudokuColors(
    sudokuBorder = Color(0xFFE0E0E0),
    tileBackground = Color(0xFF0A0A0A),
    specialTileBackground = Color(0xFF312D2D),
    textValueColor = Color(0xFFE0E0E0),
    tileErrorBackground = Color(0xFFB01919),
    areaErrorBackground = Color(0xFF4B1414),
    markedAsReasonTileBackground = Color(0xFF304127),
    markedAsAreaTileBackground = Color(0xFF383623),
    markedAsAddedTileBackground = Color(0xFF2E7D32),
)
