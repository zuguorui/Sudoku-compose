package com.zu.sudoku.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zu.sudoku.bean.SudokuBoard
import com.zu.sudoku.bean.SudokuCell
import com.zu.sudoku.business.IntBoard
import com.zu.sudoku.business.SudokuLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import kotlin.random.Random
import kotlin.random.nextInt


class SudokuViewModel: ViewModel() {

    private val boardMutex = Mutex()
    val board = SudokuBoard()

    private val _error = MutableStateFlow<String>("")
    val error = _error.asStateFlow()

    fun put(row: Int, col: Int, value: Int?) = viewModelScope.launch(Dispatchers.IO) {
        assert(value in 0 .. 9)
        Timber.d("put $value in [$row, $col]")
        boardMutex.withLock {
            val cell = board.getCell(row, col)
            board.setCell(row, col, cell.copy(value = value ?: 0))
            val intBoard = parseIntBoardFromSudokuBoard(board)
            val conflicts = SudokuLogic.checkConflict(intBoard)
            installIntBoardToSudokuBoard(intBoard, board) { row, col, oldCell, newValue ->
                val isCorrect = conflicts.find { it.first == row && it.second == col } == null
                oldCell.copy(value = newValue, correct = isCorrect)
            }
        }
    }

    fun solve() = viewModelScope.launch(Dispatchers.IO) {

        val intBoard = parseIntBoardFromSudokuBoard(board)
        val answer = SudokuLogic.solve(intBoard)
        if (answer == null) {
            _error.emit("此题无解")
            return@launch
        }
        installIntBoardToSudokuBoard(answer, board) { row, col, oldCell, newValue ->
            val isEditable = oldCell.value == 0
            oldCell.copy(value = newValue, editable = isEditable, correct = true)
        }
    }

    fun generate() = viewModelScope.launch(Dispatchers.IO) {
        board.reset()
        val intBoard = SudokuLogic.generate()
        for (row in 0 until 9) {
            var skipCount = 0
            for (col in 0 until 9) {
                val r = Random.nextInt(1..27647) % 2
                if (skipCount < 4 && r == 0) {
                    intBoard[row][col] = 0
                    skipCount++
                }
            }
        }
        installIntBoardToSudokuBoard(intBoard, board) { row, col, oldCell, newValue ->
            val isEditable = newValue == 0
            oldCell.copy(value = newValue, editable = isEditable, correct = true)
        }
    }

    fun clear() = viewModelScope.launch(Dispatchers.IO) {
        board.reset()
    }

    companion object {
        fun parseIntBoardFromSudokuBoard(sudokuBoard: SudokuBoard): IntBoard {
            val intBoard = Array(9) {
                Array(9){0}
            }
            for (row in 0 until 9) {
                for (col in 0 until 9) {
                    intBoard[row][col] = sudokuBoard.getCell(row, col).value
                }
            }
            return intBoard
        }

        fun installIntBoardToSudokuBoard(intBoard:
                                         IntBoard, sudokuBoard: SudokuBoard,
                                         cellCreator: ((row: Int, col: Int, oldCell: SudokuCell, newValue: Int) -> SudokuCell)) {
            for (row in 0 until 9) {
                for (col in 0 until 9) {
                    val newCell = cellCreator(row, col, sudokuBoard.getCell(row, col), intBoard[row][col])
                    sudokuBoard.setCell(row, col, newCell)
                }
            }
        }
    }
}


