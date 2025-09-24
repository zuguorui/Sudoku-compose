package com.zu.sudoku.bean

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SudokuBoard(initValue: Int = 0) {
    private val board = Array(9) {
        Array(9) {
            MutableStateFlow(
                SudokuCell(
                    value = initValue,
                    correct = true,
                    editable = true
                )
            )
        }
    }

    fun getCellFlow(row: Int, col: Int): StateFlow<SudokuCell> {
        assert(row in 0 until 9)
        assert(col in 0 until 9)
        return board[row][col].asStateFlow()
    }

    fun getCell(row: Int, col: Int): SudokuCell {
        assert(row in 0 until 9)
        assert(col in 0 until 9)
        return board[row][col].value
    }

    fun setCell(row: Int, col: Int, cell: SudokuCell) {
        assert(row in 0 until 9)
        assert(col in 0 until 9)
        board[row][col].value = cell
    }

    fun reset(initValue: Int = 0) {
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                board[row][col].value = SudokuCell(
                    value = initValue,
                    editable = true,
                    correct = true
                )
            }
        }
    }
}