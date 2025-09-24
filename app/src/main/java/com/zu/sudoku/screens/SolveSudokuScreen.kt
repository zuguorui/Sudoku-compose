package com.zu.sudoku.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.zu.sudoku.bean.SudokuBoard
import com.zu.sudoku.navigation.LocalAppNavigator
import com.zu.sudoku.view_model.SudokuViewModel
import com.zu.sudoku.views.SudokuBoardActionCallback
import com.zu.sudoku.views.SudokuBoardView
import timber.log.Timber

@Composable
fun SolveSudokuScreen(
    navController: NavController = LocalAppNavigator.current,
) {
    val sudokuVm = viewModel<SudokuViewModel>()
    val actionCallback = remember {
        object : SolveSudokuActionCallback {
            override fun back() {
                navController.popBackStack()
            }

            override fun solve() {
                sudokuVm.solve()
            }

            override fun clear() {
                sudokuVm.clear()
            }

            override fun updateCell(row: Int, col: Int, value: Int) {
                sudokuVm.put(row, col, value)
            }
        }
    }

    SolveSudokuScreenContent(callback = actionCallback, board = sudokuVm.board)
}

@Composable
fun SolveSudokuScreenContent(
    callback: SolveSudokuActionCallback,
    board: SudokuBoard
) {
    val boardEventCallback = remember(callback) {
        object : SudokuBoardActionCallback {
            override fun updateCell(row: Int, col: Int, value: Int) {
                callback.updateCell(row, col, value)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color.White)
    ) {
        SudokuBoardView(board, boardEventCallback)
        Spacer(
            modifier = Modifier.weight(1f)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FilledTonalButton(
                onClick = { callback.back() }
            ) {
                Text("返回")
            }
            FilledTonalButton(
                onClick = { callback.clear() }
            ) {
                Text("清除")
            }
            FilledTonalButton(
                onClick = { callback.solve() }
            ) {
                Text("解数独")
            }
        }
    }
}

interface SolveSudokuActionCallback {
    fun back()
    fun solve()
    fun clear()
    fun updateCell(row: Int, col: Int, value: Int)
}

@Preview(showBackground = true)
@Composable
fun SolveSudokuPreview() {
    SolveSudokuScreenContent(
        callback = object : SolveSudokuActionCallback {
            override fun back() {

            }

            override fun solve() {

            }

            override fun clear() {

            }

            override fun updateCell(row: Int, col: Int, value: Int) {

            }
        },
        board = SudokuBoard()
    )
}
