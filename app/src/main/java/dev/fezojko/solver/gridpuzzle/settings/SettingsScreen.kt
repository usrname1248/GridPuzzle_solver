package dev.fezojko.solver.gridpuzzle.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.fezojko.solver.core.ui.components.BackButton
import dev.fezojko.solver.gridpuzzle.R
import dev.fezojko.solver.gridpuzzle.navigation.SettingsScreenItem
import dev.fezojko.solver.gridpuzzle.navigation.SettingsScreenItem.Companion.sudokuMenuItems
import dev.fezojko.solver.gridpuzzle.ui.theme.MainScreenCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToSubscreenClick: (SettingsScreenItem) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.main_menu_item_settings)
                    )
                },
                navigationIcon = {
                    BackButton(
                        onBackClick
                    )
                },
            )
        },
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier.padding(
                scaffoldPadding
            )
        ) {
            repeat(sudokuMenuItems.size) { index ->
                val menuItem = sudokuMenuItems[index]

                MainScreenCard(
                    iconResId = menuItem.iconRes,
                    text = menuItem.label,
                    onClick = {
                        onNavigateToSubscreenClick(menuItem)
                    }
                )
            }
        }
    }
}