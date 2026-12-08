package dev.fezojko.solver.gridpuzzle.settings.sudoku

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.fezojko.solver.core.datastore.model.PreferredColor
import dev.fezojko.solver.core.datastore.model.PreferredUiTheme
import dev.fezojko.solver.core.ui.components.BackButton
import dev.fezojko.solver.gridpuzzle.R
import dev.fezojko.solver.gridpuzzle.settings.SettingsRadioButtonEnumSection
import dev.fezojko.solver.gridpuzzle.settings.SettingsValueDivider
import dev.fezojko.solver.gridpuzzle.settings.handleOneTimeSettingsError
import dev.fezojko.solver.gridpuzzle.settings.ui.UiSettingsViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UiSettingsScreen(
    onBackClick: () -> Unit
) {
    val vm = koinViewModel<UiSettingsViewModel>()

    val snackbarHostState = handleOneTimeSettingsError {
        vm.oneTimeErrorFlow
    }
    val preferredUiThemeState = vm.preferredUiThemeFlow.collectAsStateWithLifecycle()
    val preferredPreferredColorState = vm.preferredPreferredColorFlow.collectAsStateWithLifecycle()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_menu_item_visual)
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
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(scaffoldPadding)
        ) {

            PreferredUiThemeSection(
                getPreferredUiTheme = { preferredUiThemeState.value },
                onPreferredUiThemeChange = vm::onPreferredUiThemeChange
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SettingsValueDivider()

                PreferredColorSection(
                    getPreferredColor = { preferredPreferredColorState.value },
                    onPreferredColorChange = vm::onPreferredColorChange
                )
            }
        }
    }
}

@Composable
fun PreferredUiThemeSection(
    getPreferredUiTheme: () -> PreferredUiTheme?,
    onPreferredUiThemeChange: (PreferredUiTheme) -> Unit,
) {
    val entries = PreferredUiTheme.entries

    SettingsRadioButtonEnumSection(
        description = stringResource(R.string.preferred_ui_theme_description),
        entries = entries,
        getCurrentValue = getPreferredUiTheme,
        onValueChange = onPreferredUiThemeChange,
        getValueString = {
            stringResource(it.toUserTextId())
        }
    )
}

fun PreferredUiTheme.toUserTextId(): Int = when (this) {
    PreferredUiTheme.FollowSystemTheme -> R.string.preferred_ui_theme_system
    PreferredUiTheme.LightOnly -> R.string.preferred_ui_theme_light
    PreferredUiTheme.DarkOnly -> R.string.preferred_ui_theme_dark
}

@Composable
fun PreferredColorSection(
    getPreferredColor: () -> PreferredColor?,
    onPreferredColorChange: (PreferredColor) -> Unit,
) {
    val entries = PreferredColor.entries

    SettingsRadioButtonEnumSection(
        description = stringResource(R.string.preferred_color_description),
        entries = entries,
        getCurrentValue = getPreferredColor,
        onValueChange = onPreferredColorChange,
        getValueString = {
            stringResource(it.toUserTextId())
        }
    )
}

fun PreferredColor.toUserTextId(): Int = when (this) {
    PreferredColor.AppDefaultColor -> R.string.preferred_color_app
    PreferredColor.SystemColor -> R.string.preferred_color_system
}

