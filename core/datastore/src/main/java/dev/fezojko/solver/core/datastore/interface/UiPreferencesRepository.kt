package dev.fezojko.solver.core.datastore.`interface`

import dev.fezojko.solver.core.datastore.model.PreferredColor
import dev.fezojko.solver.core.datastore.model.PreferredUiTheme
import kotlinx.coroutines.flow.Flow

interface UiPreferencesRepository {
    val preferredUiThemeFlow: Flow<PreferredUiTheme>

    val preferredPreferredColorFlow: Flow<PreferredColor>

    suspend fun updatePreferredUiTheme(theme: PreferredUiTheme)

    suspend fun updatePreferredColor(color: PreferredColor)

    suspend fun getPreferredColor(): PreferredColor

    suspend fun getPreferredUiTheme(): PreferredUiTheme
}