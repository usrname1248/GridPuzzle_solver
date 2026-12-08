package dev.fezojko.solver.gridpuzzle.di.module

import dev.fezojko.solver.core.datastore.dataStoreModule
import dev.fezojko.solver.gridpuzzle.MainActivityViewModel
import dev.fezojko.solver.gridpuzzle.settings.sudoku.SudokuSettingsViewModel
import dev.fezojko.solver.gridpuzzle.settings.ui.UiSettingsViewModel
import dev.fezojko.solver.sudoku.sudokuModule
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    includes(sudokuModule)
    includes(dataStoreModule)

    viewModel {
        MainActivityViewModel(
            uiPreferencesRepository = get(),
        )
    }

    viewModel {
        SudokuSettingsViewModel(
            sudokuPreferencesRepository = get(),
        )
    }

    viewModel {
        UiSettingsViewModel(
            uiPreferencesRepository = get(),
        )
    }
}