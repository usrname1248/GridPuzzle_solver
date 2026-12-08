package dev.fezojko.solver.sudoku.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import dev.fezojko.solver.core.ui.navigation.GeneralSubNavigationDestination
import dev.fezojko.solver.sudoku.R
import dev.fezojko.solver.sudoku.presentation.screen.findSolution.SudokuFindSolutionScreen
import dev.fezojko.solver.sudoku.presentation.theme.SudokuTheme
import kotlinx.serialization.Serializable

fun NavGraphBuilder.sudokuNavigation(navController: NavHostController) {
    composable<SudokuNavigationDestination.FindSolution> {
        SudokuTheme {
            SudokuFindSolutionScreen {
                navController.popBackStack<SudokuNavigationDestination.FindSolution>(inclusive = true)
            }
        }
    }
}

sealed interface SudokuNavigationDestination: GeneralSubNavigationDestination {
    @Serializable
    object FindSolution: SudokuNavigationDestination {
        override val label: String
            @Composable get() = stringResource(R.string.sudoku_navigation_find_solution)

        override val iconRes: Int
            get() = R.drawable.sudoku_find_solution
    }

    companion object {
        val sudokuMenuItems: List<SudokuNavigationDestination> = listOf(
            FindSolution,
        )
    }
}