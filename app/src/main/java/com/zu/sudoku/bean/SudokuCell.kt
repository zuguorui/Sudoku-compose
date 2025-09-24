package com.zu.sudoku.bean

data class SudokuCell(
    val value: Int,
    val editable: Boolean,
    val correct: Boolean
)