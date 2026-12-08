package dev.fezojko.solver.gridpuzzle.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.fezojko.solver.core.datastore.`interface`.UiPreferencesRepository
import dev.fezojko.solver.core.datastore.model.PreferredColor
import dev.fezojko.solver.core.datastore.model.PreferredUiTheme
import dev.fezojko.solver.gridpuzzle.settings.SettingsUiError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class UiSettingsViewModel(
    private val uiPreferencesRepository: UiPreferencesRepository
): ViewModel() {
    private val _errorChannel: Channel<SettingsUiError.OneTimeError> = Channel()
    val oneTimeErrorFlow: Flow<SettingsUiError.OneTimeError> = _errorChannel.receiveAsFlow()


    val preferredUiThemeFlow: StateFlow<PreferredUiTheme?> = uiPreferencesRepository.preferredUiThemeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val preferredPreferredColorFlow: StateFlow<PreferredColor?> = uiPreferencesRepository.preferredPreferredColorFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun onPreferredUiThemeChange(theme: PreferredUiTheme) {
        viewModelScope.launch {
            try {
                uiPreferencesRepository.updatePreferredUiTheme(theme)
            } catch (e: IOException) {
                _errorChannel.send(SettingsUiError.OneTimeError.UpdateDataFailedError)
            }
        }
    }

    fun onPreferredColorChange(color: PreferredColor) {
        viewModelScope.launch {
            try {
                uiPreferencesRepository.updatePreferredColor(color)
            } catch (e: IOException) {
                _errorChannel.send(SettingsUiError.OneTimeError.UpdateDataFailedError)
            }
        }
    }
}