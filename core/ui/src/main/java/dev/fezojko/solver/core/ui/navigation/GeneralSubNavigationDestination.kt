package dev.fezojko.solver.core.ui.navigation

import androidx.compose.runtime.Composable

interface GeneralSubNavigationDestination: MainNavigationDestination {
    val label: String
        @Composable get

    val iconRes: Int
}