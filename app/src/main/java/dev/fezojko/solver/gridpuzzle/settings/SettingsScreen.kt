package dev.fezojko.solver.gridpuzzle.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.fezojko.solver.core.ui.navigation.GeneralSubNavigationScreen
import dev.fezojko.solver.gridpuzzle.R
import dev.fezojko.solver.gridpuzzle.navigation.SettingsScreenItem
import dev.fezojko.solver.gridpuzzle.navigation.SettingsScreenItem.Companion.settingsMenuItems

@Composable
fun SettingsScreen(
    onNavigateToSubscreenClick: (SettingsScreenItem) -> Unit,
    onBackClick: () -> Unit
) {
    GeneralSubNavigationScreen(
        screenTitle = stringResource(R.string.main_menu_item_settings),
        getItems = { settingsMenuItems },
        onNavigateToSubscreenClick = onNavigateToSubscreenClick,
        onBackClick = onBackClick
    )
}