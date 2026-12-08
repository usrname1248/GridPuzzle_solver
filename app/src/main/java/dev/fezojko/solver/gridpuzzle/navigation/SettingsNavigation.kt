package dev.fezojko.solver.gridpuzzle.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.fezojko.solver.gridpuzzle.R
import kotlinx.serialization.Serializable

sealed interface SettingsScreenItem: MainNavigationDestination {

    val label: String
        @Composable get

    val iconRes: Int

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
        val sudokuMenuItems: List<SettingsScreenItem> = listOf(
            Ui, Sudoku,
        )
    }
}