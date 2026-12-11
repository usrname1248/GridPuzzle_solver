package dev.fezojko.solver.sudoku.data

import kotlin.math.roundToInt

enum class SudokuDifficulty(private val percentage: Float) {
    SuperEasy(0.9f),
    Easy(0.8f),
    Normal(0.6f),
    Hard(0.4f),
    Extreme(0.2f),
    Legendary(0.01f);

    fun getTileCountToLeave(fieldSize: Int): Int {
        return fieldSize.times(percentage).roundToInt().coerceAtLeast(1)
    }
}