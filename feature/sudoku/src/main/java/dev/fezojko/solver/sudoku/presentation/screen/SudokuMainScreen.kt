package dev.fezojko.solver.sudoku.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.fezojko.solver.core.ui.navigation.GeneralSubNavigationScreen
import dev.fezojko.solver.sudoku.R
import dev.fezojko.solver.sudoku.presentation.SudokuNavigationDestination
import dev.fezojko.solver.sudoku.presentation.SudokuNavigationDestination.Companion.sudokuMenuItems
import dev.fezojko.solver.sudoku.presentation.theme.SudokuTheme

@Composable
fun SudokuMainScreen(
    onNavigateToSubscreenClick: (SudokuNavigationDestination) -> Unit,
    onBackClick: () -> Unit
) {
    SudokuTheme {
        GeneralSubNavigationScreen(
            screenTitle = stringResource(R.string.sudoku),
            getItems = { sudokuMenuItems },
            onNavigateToSubscreenClick = onNavigateToSubscreenClick,
            onBackClick = onBackClick
        )
    }
}