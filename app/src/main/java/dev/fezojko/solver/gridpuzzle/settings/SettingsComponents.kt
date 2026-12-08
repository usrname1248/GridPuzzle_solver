package dev.fezojko.solver.gridpuzzle.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.fezojko.solver.core.ui.extensions.Spacer
import dev.fezojko.solver.gridpuzzle.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.enums.EnumEntries

@Composable
internal fun <T> SettingsRadioButton(
    value: T,
    isSelected: (T) -> Boolean,
    isEnabled: (T) -> Boolean,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    text: @Composable (T) -> String? = { null }
) {

    val isSelectedLocal = isSelected(value)
    val isEnabledLocal = isEnabled(value)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(1f)
            .clickable(
                enabled = isEnabledLocal,
                role = Role.RadioButton,
                onClick = {
                    onSelected(value)
                }
            )
            .padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RadioButton(
            selected = isSelectedLocal,
            onClick = null,
            enabled = isEnabledLocal,
        )

        text(value)?.let { text ->
            Spacer(8)

            Text(
                text,
                modifier = Modifier.alpha(if (isEnabledLocal) 1f else 0.66f),
                fontWeight = FontWeight.SemiBold,
                color = if (isSelectedLocal) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Unspecified
                },
                textAlign = TextAlign.Center,

                )
        }

    }
}

@Composable
internal fun SettingsValueDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 24.dp),
        thickness = 1.dp,
    )
}

@Composable
internal fun ContentWithLoadingOverlay(
    getIsLoadingVisible: () -> Boolean,
    content: @Composable BoxScope.(Modifier) -> Unit
) {
    Box(
        modifier = Modifier
    ) {
        content(Modifier.zIndex(1f))

        Box(
            modifier = Modifier
                .graphicsLayer {
                    alpha = if (getIsLoadingVisible()) 1f else 0f
                }
                .matchParentSize()
                .background(color = MaterialTheme.colorScheme.background.copy(alpha = 0.33f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun <T : Enum<T>> SettingsRadioButtonEnumSection(
    description: String,
    entries: EnumEntries<T>,
    getCurrentValue: () -> T?,
    onValueChange: (T) -> Unit,
    getValueString: @Composable (T) -> String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            description
        )

        Spacer(16)

        ContentWithLoadingOverlay(
            {
                getCurrentValue() == null
            }
        ) { modifier ->
            Row(
                modifier = modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                repeat(entries.size) { index ->
                    val entry = entries[index]
                    SettingsRadioButton(
                        entry,
                        isSelected = {
                            it == getCurrentValue()
                        },
                        isEnabled = {
                            getCurrentValue() != null
                        },
                        onSelected = onValueChange,
                        text = getValueString,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun handleOneTimeSettingsError(
    getErrorFlow: () -> Flow<SettingsUiError.OneTimeError>
): SnackbarHostState {
    val lifecycleOwner = LocalLifecycleOwner.current

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val updateDataFailedError = stringResource(R.string.settings_onetime_error_update_data)
    val errorFlow = getErrorFlow()

    LaunchedEffect(errorFlow, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            errorFlow.collect { error ->
                when (error) {
                    SettingsUiError.OneTimeError.UpdateDataFailedError -> {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = updateDataFailedError
                            )
                        }
                    }
                }
            }
        }
    }

    return snackbarHostState
}