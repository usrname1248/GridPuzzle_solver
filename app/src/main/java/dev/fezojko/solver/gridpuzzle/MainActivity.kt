package dev.fezojko.solver.gridpuzzle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import dev.fezojko.solver.core.datastore.model.PreferredColor
import dev.fezojko.solver.core.datastore.model.PreferredUiTheme
import dev.fezojko.solver.core.ui.theme.GridPuzzleSolverTheme
import dev.fezojko.solver.gridpuzzle.navigation.MainNavHost
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    val vm: MainActivityViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferredThemeState = vm.preferredTheme.collectAsState()
            val preferredColorState = vm.preferredColor.collectAsState()
            GridPuzzleSolverTheme(
                darkTheme = when (preferredThemeState.value) {
                    PreferredUiTheme.FollowSystemTheme -> isSystemInDarkTheme()
                    PreferredUiTheme.LightOnly -> false
                    PreferredUiTheme.DarkOnly -> true
                },
                dynamicColor = when (preferredColorState.value) {
                    PreferredColor.AppDefaultColor -> false
                    PreferredColor.SystemColor -> true
                }
            ) {
                val navController = rememberNavController()

                MainNavHost(
                    navController,
                )
            }
        }
    }
}