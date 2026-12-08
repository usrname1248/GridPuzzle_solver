package dev.fezojko.solver.gridpuzzle.settings.sudoku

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
import dev.fezojko.solver.core.datastore.model.HandwrittenRecognizerModel
import dev.fezojko.solver.core.datastore.model.SudokuImageProcessingType
import dev.fezojko.solver.core.ui.components.BackButton
import dev.fezojko.solver.gridpuzzle.R
import dev.fezojko.solver.gridpuzzle.settings.SettingsRadioButtonEnumSection
import dev.fezojko.solver.gridpuzzle.settings.SettingsValueDivider
import dev.fezojko.solver.gridpuzzle.settings.handleOneTimeSettingsError
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SudokuSettingsScreen(
    onBackClick: () -> Unit
) {
    val vm = koinViewModel<SudokuSettingsViewModel>()

    val snackbarHostState = handleOneTimeSettingsError {
        vm.oneTimeErrorFlow
    }
    val handwrittenRecognizerModelState = vm.handwrittenRecognizerModelFlow.collectAsStateWithLifecycle()
    val sudokuImageProcessingTypeFlowState = vm.sudokuImageProcessingTypeFlow.collectAsStateWithLifecycle()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(scaffoldPadding)
        ) {

            SudokuImageProcessingTypeSection(
                getSudokuImageProcessingTypeFlowState = { sudokuImageProcessingTypeFlowState.value },
                onSudokuImageProcessingTypeChange = vm::onImageProcessingTypeChange,
            )

            SettingsValueDivider()

            SudokuHandwrittenRecognizerModelSection(
                getHandwrittenRecognizerModelState = { handwrittenRecognizerModelState.value },
                onHandwrittenRecognizerModelChange = vm::onHandwrittenRecognizerModelChange,
            )
        }
    }
}

@Composable
fun SudokuImageProcessingTypeSection(
    getSudokuImageProcessingTypeFlowState: () -> SudokuImageProcessingType?,
    onSudokuImageProcessingTypeChange: (SudokuImageProcessingType) -> Unit,
) {
    val entries = SudokuImageProcessingType.entries

    SettingsRadioButtonEnumSection(
        description = stringResource(R.string.image_processing_type_description),
        entries = entries,
        getCurrentValue = getSudokuImageProcessingTypeFlowState,
        onValueChange = onSudokuImageProcessingTypeChange,
        getValueString = {
            stringResource(it.toUserTextId())
        }
    )
}

fun SudokuImageProcessingType.toUserTextId(): Int = when (this) {
    SudokuImageProcessingType.FastestLeastReliable -> R.string.image_processing_type_fastest
    SudokuImageProcessingType.Average -> R.string.image_processing_type_average
    SudokuImageProcessingType.SlowestMostReliable -> R.string.image_processing_type_most_precise
}

@Composable
fun SudokuHandwrittenRecognizerModelSection(
    getHandwrittenRecognizerModelState: () -> HandwrittenRecognizerModel?,
    onHandwrittenRecognizerModelChange: (HandwrittenRecognizerModel) -> Unit,
) {
    val entries = HandwrittenRecognizerModel.entries

    SettingsRadioButtonEnumSection(
        description = stringResource(R.string.handwritten_recognizer_model_description),
        entries = entries,
        getCurrentValue = getHandwrittenRecognizerModelState,
        onValueChange = onHandwrittenRecognizerModelChange,
        getValueString = {
            stringResource(it.toUserTextId())
        }
    )
}

fun HandwrittenRecognizerModel.toUserTextId(): Int = when (this) {
    HandwrittenRecognizerModel.Model1 -> R.string.handwritten_recognizer_model_1
    HandwrittenRecognizerModel.Model2 -> R.string.handwritten_recognizer_model_2
    HandwrittenRecognizerModel.Model3 -> R.string.handwritten_recognizer_model_3
    HandwrittenRecognizerModel.Model4 -> R.string.handwritten_recognizer_model_4
}

