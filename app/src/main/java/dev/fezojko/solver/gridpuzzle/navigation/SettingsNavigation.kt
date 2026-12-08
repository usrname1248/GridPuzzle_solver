package dev.fezojko.solver.gridpuzzle.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import dev.fezojko.solver.core.ui.navigation.GeneralSubNavigationDestination
import dev.fezojko.solver.gridpuzzle.R
import dev.fezojko.solver.gridpuzzle.settings.sudoku.SudokuSettingsScreen
import dev.fezojko.solver.gridpuzzle.settings.sudoku.UiSettingsScreen
import kotlinx.serialization.Serializable

fun NavGraphBuilder.settingsNavigation(navController: NavHostController) {
    composable<SettingsScreenItem.Sudoku> {
        SudokuSettingsScreen {
            navController.popBackStack<SettingsScreenItem.Sudoku>(inclusive = true)
        }
    }

    composable<SettingsScreenItem.Ui> {
        UiSettingsScreen {
            navController.popBackStack<SettingsScreenItem.Ui>(inclusive = true)
        }
    }
}

sealed interface SettingsScreenItem: GeneralSubNavigationDestination {
    @Serializable
    object Sudoku: SettingsScreenItem {
        override val label: String
            @Composable get() = stringResource(R.string.settings_menu_item_sudoku)

        override val iconRes: Int
            get() = R.drawable.ic_sudoku
    }
    @Serializable
    object Ui: SettingsScreenItem {
        override val label: String
            @Composable get() = stringResource(R.string.settings_menu_item_visual)

        override val iconRes: Int
            get() = R.drawable.outline_format_paint_24
    }

    companion object {
        val settingsMenuItems: List<SettingsScreenItem> = listOf(
            Ui, Sudoku,
        )
    }
}