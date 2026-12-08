package dev.fezojko.solver.core.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.fezojko.solver.core.ui.components.BackButton
import dev.fezojko.solver.core.ui.components.GeneralNavigationItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T: GeneralSubNavigationDestination> GeneralSubNavigationScreen(
    screenTitle: String,
    getItems: () -> List<T>,
    onNavigateToSubscreenClick: (T) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = screenTitle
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
            getItems().forEach { menuItem ->
                GeneralNavigationItem(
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