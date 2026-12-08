package dev.fezojko.solver.gridpuzzle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.fezojko.solver.core.datastore.`interface`.UiPreferencesRepository
import dev.fezojko.solver.core.datastore.model.PreferredColor
import dev.fezojko.solver.core.datastore.model.PreferredUiTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MainActivityViewModel(
    uiPreferencesRepository: UiPreferencesRepository
): ViewModel() {
    val preferredTheme: StateFlow<PreferredUiTheme> = uiPreferencesRepository.preferredUiThemeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = PreferredUiTheme.defaultValue,
        )

    val preferredColor: StateFlow<PreferredColor> = uiPreferencesRepository.preferredPreferredColorFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = PreferredColor.defaultValue,
        )
}