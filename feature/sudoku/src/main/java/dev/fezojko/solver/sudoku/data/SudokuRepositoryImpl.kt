package dev.fezojko.solver.sudoku.data

import dev.fezojko.solver.sudoku.model.FinalSudokuResult
import dev.fezojko.solver.sudoku.model.PartiallySolvedSudokuResult
import dev.fezojko.solver.sudoku.model.SudokuFieldInputModel
import dev.fezojko.solver.sudoku.model.SudokuPosition
import dev.fezojko.solver.sudoku.model.SudokuResult
import dev.fezojko.solver.sudoku.model.SudokuSolvedTurnReason
import dev.fezojko.solver.sudoku.model.SudokuTileValueDataModel
import dev.fezojko.solver.sudoku.model.SudokuTileValueFullSolvedModel
import dev.fezojko.solver.sudoku.model.SudokuTileValueInputModel
import dev.fezojko.solver.sudoku.util.DefaultDispatcherProvider
import dev.fezojko.solver.sudoku.util.DispatcherProvider
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

internal class SudokuTile(
    val position: SudokuPosition,
    var tileValue: SudokuTileValueDataModel,
) {
    fun toFullSolvedModel(): SudokuTileValueFullSolvedModel =
        when (val localTileValue = tileValue) {
            is SudokuTileValueDataModel.FixedTileValue -> SudokuTileValueFullSolvedModel.FixedTileValue(
                value = localTileValue.value,
                position = position
            )

            is SudokuTileValueDataModel.FlexibleTileValue.SolvedTileValue -> SudokuTileValueFullSolvedModel.SolvedTileValue(
                value = localTileValue.value,
                position = position,
            )

            is SudokuTileValueDataModel.FlexibleTileValue.UnsolvedTileValue -> throw IllegalStateException(
                "Cannot map to FullSolvedModel because tile at position $position is unsolved."
            )
        }
}

internal data class ItemSolution(
    val value: Int,
    val position: SudokuPosition,
    val solveType: SudokuSolveType
)

class SudokuRepositoryImpl(
    private val dispatchers: DispatcherProvider = DefaultDispatcherProvider()
) : SudokuRepository {

    override suspend fun solve(
        values: List<SudokuTileValueInputModel>,
        fieldParams: SudokuFieldInputModel,
        allowGuessing: Boolean
    ): Flow<SudokuResult> = flow {
        val sudokuField = SudokuField(
            valuesInputModel = values,
            areasInputModel = fieldParams.areasInputModel
        )

        sudokuField.findFirstInvalidEntry()?.let {
            emit(
                FinalSudokuResult.Failure.InputWithDuplicate(
                    it.first.position,
                    it.second.position
                )
            )
            return@flow
        }

        solveInternal(
            sudokuField = sudokuField,
            onPartialResultFound = {
                emit(it)
            },
            allowGuessing = allowGuessing
        )?.let {
            emit(it)
            return@flow
        }

        emit(
            FinalSudokuResult.Success(
                successValues = sudokuField.toFullSolvedModel()
            )
        )
    }.flowOn(dispatchers.default)

    private suspend fun solveInternal(
        sudokuField: SudokuField,
        onPartialResultFound: suspend (PartiallySolvedSudokuResult) -> Unit,
        allowGuessing: Boolean,
    ): FinalSudokuResult.Failure? {
        while (true) {
            if (sudokuField.isSolved()) {
                //nothing to solve return no problem
                return null
            }

            if (sudokuField.hasDeadEnd()) {
                return FinalSudokuResult.Failure.NoSolutionFound
            }

            val founds: MutableMap<SudokuPosition, ItemSolution> =
                findSingleOptionInAllAreas(sudokuField)

            if (founds.isEmpty()) {
                // make a guess
                return if (allowGuessing) {
                    startGuessing(
                        sudokuField,
                        onPartialResultFound
                    )
                } else {
                    FinalSudokuResult.Failure.NoSolutionFound
                }
            } else {
                founds.values.forEach { found ->
                    onSolutionForTileFound(found, sudokuField, onPartialResultFound)
                }
            }
        }
    }

    private suspend fun startGuessing(
        sudokuField: SudokuField,
        onPartialResultFound: suspend (PartiallySolvedSudokuResult) -> Unit,
    ): FinalSudokuResult.Failure? {
        val alreadyGuessedValues = mutableMapOf<SudokuPosition, MutableList<Int>>()

        while (true) {
            val partialResults = mutableListOf<PartiallySolvedSudokuResult>()
            val newGuess = sudokuField.getTileWithLeastOptions(alreadyGuessedValues)
                ?: return FinalSudokuResult.Failure.NoSolutionFound
            alreadyGuessedValues[newGuess.first]?.add(newGuess.second)?:run {
                alreadyGuessedValues[newGuess.first] = mutableListOf(newGuess.second)
            }
            val finalResult = this.solveInternal(
                sudokuField = sudokuField.createNewFieldWithGuessedValue(
                    newGuess.second,
                    newGuess.first
                ),
                onPartialResultFound = {
                    partialResults.add(it)
                },
                allowGuessing = true
            )

            if (finalResult == null) {
                partialResults.add(0, PartiallySolvedSudokuResult(
                    value = newGuess.second,
                    position = newGuess.first,
                    reason = SudokuSolvedTurnReason.GuessedValue
                ))

                partialResults.forEach {
                    onPartialResultFound(it)
                    sudokuField.setNumberToPosition(
                        value = it.value,
                        position = it.position,
                        isFixed = false,
                    )
                }

                return null
            }
        }
    }

    private suspend fun onSolutionForTileFound(
        found: ItemSolution,
        sudokuField: SudokuField,
        onPartialResultFound: suspend (PartiallySolvedSudokuResult) -> Unit
    ) {
        val reason: SudokuSolvedTurnReason = when (found.solveType) {
            is SudokuSolveType.TheOnlyOptionInArea -> {
                SudokuSolvedTurnReason.OnlyOptionInArea(
                    area = found.solveType.area.toDomainModel(),
                    positionReasons = found.solveType.area.findReasonPositionForValue(found)
                )
            }

            is SudokuSolveType.TheOnlyOptionInPlace -> {
                SudokuSolvedTurnReason.OnlyValueOptionForThisTile(
                    otherValuesPositions = (sudokuField[found.position].tileValue as? SudokuTileValueDataModel.FlexibleTileValue.UnsolvedTileValue)
                        ?.getAllReasons()
                        ?: throw IllegalStateException("getAllReasons can be used only at unsolved tile")
                )
            }

            is SudokuSolveType.TheOnlyUnsolvedTileInArea -> {
                SudokuSolvedTurnReason.OnlyFreeSpaceInArea(
                    area = found.solveType.area.toDomainModel(),
                )
            }
        }

        onPartialResultFound(
            PartiallySolvedSudokuResult(
                value = found.value,
                position = found.position,
                reason = reason
            )
        )

        sudokuField.setNumberToPosition(
            value = found.value,
            position = found.position,
            isFixed = false,
        )
    }

    private fun findSingleOptionInAllAreas(sudokuField: SudokuField): MutableMap<SudokuPosition, ItemSolution> {
        val founds: MutableMap<SudokuPosition, ItemSolution> = mutableMapOf()

        val allAreasSortedByPriority = sudokuField.allAreas.sortedByDescending { it.priority }

        allAreasSortedByPriority.forEach {
            it.findSingleUnsolvedTileSolution()?.also { itemSolution ->
                founds.putIfAbsent(itemSolution.position, itemSolution)
            }
        }

        allAreasSortedByPriority.forEach {
            it.findAllItemsWithSinglePossibility().forEach { itemSolution ->
                founds.putIfAbsent(itemSolution.position, itemSolution)
            }
        }

        // At last check, if tile has single possibility for its value, cause others has been ruled out
        sudokuField.findAllItemsWithSingleAreaPossibility()
            .forEach { itemSolution ->
                // we only add resolves, that are not there, cause those, which are already there have priority
                founds.putIfAbsent(itemSolution.position, itemSolution)
            }

        val foundsPositions = founds.map {
            it.value
        }.groupBy {
            it.value
        }.mapValues { mappedValue ->
            mappedValue.value.map {
                it.position
            }
        }.values

        foundsPositions.forEach { allPositionsForDigit ->
            val areasAlreadyClaimedByThisDigit = mutableSetOf<SudokuArea>()

            allPositionsForDigit.forEach { pos ->
                val areasForThisPos = sudokuField.areasByPosition[pos] ?: emptyList()

                // Check if any area of this tile was already claimed by another tile in this batch
                val conflict = areasForThisPos.any { it in areasAlreadyClaimedByThisDigit }

                if (conflict) {
                    founds.remove(pos)
                } else {
                    areasAlreadyClaimedByThisDigit.addAll(areasForThisPos)
                }
            }
        }

        return founds
    }

    override suspend fun generate(
        fieldParams: SudokuFieldInputModel,
//        difficulty: SudokuDifficulty
    ): List<SudokuTileValueFullSolvedModel.FixedTileValue> {
        val field = generateFilledSudoku(fieldParams)
        return unsolveSudoku(field.valueByPositionMap.mapValues { it.value.tileValue.valueOrNull()!! }, field.areasByPosition)
    }

    private suspend fun generateFilledSudoku(
        fieldParams: SudokuFieldInputModel
    ): SudokuField {
        while (true) {
            val field = SudokuField(
                valuesInputModel = emptyList(),
                areasInputModel = fieldParams.areasInputModel
            )

            do {
                val emptyTiles =
                    field.allValues.filter { it.tileValue is SudokuTileValueDataModel.FlexibleTileValue.UnsolvedTileValue }
                val randomTile = emptyTiles.random()
                val possibleValues = (randomTile.tileValue as SudokuTileValueDataModel.FlexibleTileValue.UnsolvedTileValue).possibleValues
                if (possibleValues.isEmpty()) {
                    return generateFilledSudoku(fieldParams)
                }
                val randomValue = possibleValues.random()
                field.setNumberToPosition(
                    value = randomValue,
                    position = randomTile.position,
                    isFixed = true
                )

                if (field.findFirstInvalidEntry() != null || field.hasDeadEnd()) {
                    return generateFilledSudoku(fieldParams)
                }

                val founds: MutableMap<SudokuPosition, ItemSolution> =
                    findSingleOptionInAllAreas(field)

                founds.values.forEach { found ->
                    onSolutionForTileFound(found, field) {}
                }
            } while (emptyTiles.size.times(3) > field.allValues.size.times(2))

            val result = solveInternal(
                field,
                onPartialResultFound = {},
                allowGuessing = true,
            )

            if (result == null) {
                return field
            }
        }
    }

    private suspend fun unsolveSudoku(
        values: Map<SudokuPosition, Int>,
        areasByPosition: Map<SudokuPosition, List<SudokuArea>>
    ): List<SudokuTileValueFullSolvedModel.FixedTileValue> {
        val currentValues = values.toMutableMap()
        val tilesWaitingToCheck = values.keys.toMutableSet()
        val notRemovablePositions = mutableSetOf<SudokuPosition>()

        do {
            val suggestedToRemove = tilesWaitingToCheck.random()
            if (canBeRemoved(
                    position = suggestedToRemove,
                    currentValues = currentValues,
                    areasByPosition = areasByPosition
                )
            ) {
                currentValues.remove(suggestedToRemove)
            } else {
                notRemovablePositions.add(suggestedToRemove)
            }

            tilesWaitingToCheck.remove(suggestedToRemove)
        } while (tilesWaitingToCheck.isNotEmpty())

        return notRemovablePositions.toList().map {
            SudokuTileValueFullSolvedModel.FixedTileValue(
                value = currentValues.getValue(it),
                position = it
            )
        }
    }

    private suspend fun canBeRemoved(
        position: SudokuPosition,
        currentValues: Map<SudokuPosition, Int>,
        areasByPosition: Map<SudokuPosition, List<SudokuArea>>
    ): Boolean = coroutineScope {
        val areasWithThisTile = areasByPosition.getValue(position)
        val size = areasWithThisTile.size
        val channel = Channel<Boolean>(capacity = size)
        areasWithThisTile.forEach { area ->
            val result = canTileBeRemovedFromArea(
                currentlySearchedPosition = position,
                currentlySearchedArea = area,
                currentValues = currentValues,
                areasByPosition = areasByPosition
            )
            channel.send(result)
        }

        repeat(size) {
            val found = channel.receive()
            if (found) {
                // FIRST RESULT FOUND: Cancel all other pending scans immediately
                coroutineContext.cancelChildren()
                return@coroutineScope true
            }
        }

        return@coroutineScope false
    }

    private fun canTileBeRemovedFromArea(
        currentlySearchedPosition: SudokuPosition,
        currentlySearchedArea: SudokuArea,
        currentValues: Map<SudokuPosition, Int>,
        areasByPosition: Map<SudokuPosition, List<SudokuArea>>
    ): Boolean {
        val currentlySearchedValue = currentValues.getValue(currentlySearchedPosition)
        val emptyTilesInArea = currentlySearchedArea.tiles.filter {
            currentValues.contains(it.position).not()
        }
        // all other values in this area are solved
        if (emptyTilesInArea.isEmpty()) {
            return true
        }


        // go through empty tiles, and find all areas where they are
        return emptyTilesInArea.all { emptyTile ->
            val allAreasForThisEmptyTile: List<SudokuArea> = areasByPosition.getValue(emptyTile.position)
                .toMutableList().apply {
                    // remove currently searched Area
                    remove(currentlySearchedArea)
                }
            allAreasForThisEmptyTile.any { allAreaForThisEmptyTile ->
                allAreaForThisEmptyTile.tiles.filter { it.position != currentlySearchedPosition }.map { currentValues[it.position]?:0 }.contains(currentlySearchedValue)
            }
        }
    }
}