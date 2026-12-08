package dev.fezojko.solver.gridpuzzle.ui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.fezojko.solver.core.ui.components.GeneralNavigationItem
import dev.fezojko.solver.gridpuzzle.navigation.MainScreenItem

@Composable
fun MainScreen(
    onNavigateToMenuItem: (MainScreenItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { scaffoldPadding ->
        Column(
            modifier = modifier.padding(
                scaffoldPadding
            ).systemBarsPadding()
        ) {
            repeat(MainScreenItem.mainMenuItems.size) { index ->
                val menuItem = MainScreenItem.mainMenuItems[index]

                GeneralNavigationItem(
                    iconResId = menuItem.iconRes,
                    text = menuItem.label,
                    onClick = {
                        onNavigateToMenuItem(menuItem)
                    }
                )
            }
        }
    }
}

