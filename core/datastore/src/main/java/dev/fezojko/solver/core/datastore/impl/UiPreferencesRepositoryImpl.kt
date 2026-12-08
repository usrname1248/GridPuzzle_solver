package dev.fezojko.solver.core.datastore.impl

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import dev.fezojko.solver.core.datastore.enumPreferencesKey
import dev.fezojko.solver.core.datastore.impl.UiPreferencesRepositoryImpl.PreferencesKeys.PREFERRED_COLOR
import dev.fezojko.solver.core.datastore.impl.UiPreferencesRepositoryImpl.PreferencesKeys.PREFERRED_UI_THEME
import dev.fezojko.solver.core.datastore.`interface`.UiPreferencesRepository
import dev.fezojko.solver.core.datastore.model.PreferredColor
import dev.fezojko.solver.core.datastore.model.PreferredUiTheme
import dev.fezojko.solver.core.datastore.preferenceEnumFlow
import dev.fezojko.solver.core.datastore.updateEnumPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class UiPreferencesRepositoryImpl(
    private val context: Context,
): UiPreferencesRepository {
    private val Context.dataStore by preferencesDataStore(name = "ui_preferences")

    private object PreferencesKeys {
        val PREFERRED_UI_THEME = enumPreferencesKey("preferred_ui_theme")
        val PREFERRED_COLOR = enumPreferencesKey("preferred_color")
    }


    override val preferredUiThemeFlow: Flow<PreferredUiTheme> =
        preferenceEnumFlow(context.dataStore, PREFERRED_UI_THEME, PreferredUiTheme.defaultValue)

    override val preferredPreferredColorFlow: Flow<PreferredColor> =
        preferenceEnumFlow(context.dataStore, PREFERRED_COLOR, PreferredColor.defaultValue)

    override suspend fun updatePreferredUiTheme(theme: PreferredUiTheme) =
        updateEnumPreference(context.dataStore, PREFERRED_UI_THEME, theme)

    override suspend fun updatePreferredColor(color: PreferredColor) =
        updateEnumPreference(context.dataStore, PREFERRED_COLOR, color)

    override suspend fun getPreferredColor(): PreferredColor = preferredPreferredColorFlow.first()

    override suspend fun getPreferredUiTheme(): PreferredUiTheme = preferredUiThemeFlow.first()
}