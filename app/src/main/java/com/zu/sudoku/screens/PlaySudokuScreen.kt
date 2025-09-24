package com.zu.sudoku.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.zu.sudoku.bean.SudokuBoard
import com.zu.sudoku.navigation.LocalAppNavigator
import com.zu.sudoku.view_model.SudokuViewModel
import com.zu.sudoku.views.SudokuBoardActionCallback
import com.zu.sudoku.views.SudokuBoardView
import kotlinx.coroutines.flow.MutableStateFlow
import timber.log.Timber

@Composable
fun PlaySudokuScreen(
    navController: NavController = LocalAppNavigator.current,
) {
    val sudokuVm = viewModel<SudokuViewModel>()
    val actionCallback = remember {
        object : PlaySudokuActionCallback {
            override fun back() {
                navController.popBackStack()
            }

            override fun solve() {
                sudokuVm.solve()
            }

            override fun generate() {
                sudokuVm.generate()
            }

            override fun updateCell(row: Int, col: Int, value: Int) {
                sudokuVm.put(row, col, value)
            }
        }
    }


    PlaySudokuScreenContent(
        board = sudokuVm.board,
        callback = actionCallback
    )
}

@Composable
fun PlaySudokuScreenContent(
    callback: PlaySudokuActionCallback,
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
                onClick = { callback.generate() }
            ) {
                Text("新一局")
            }
            FilledTonalButton(
                onClick = { callback.solve() }
            ) {
                Text("解数独")
            }
        }
    }
}

interface PlaySudokuActionCallback {
    fun back()
    fun solve()
    fun generate()
    fun updateCell(row: Int, col: Int, value: Int)
}

@Preview(showBackground = true)
@Composable
fun PlaySudokuScreenPreview() {
    PlaySudokuScreenContent(
        callback = object : PlaySudokuActionCallback{
            override fun back() {
                Timber.d("back")
            }

            override fun generate() {
                Timber.d("generate")
            }
            override fun solve() {
                Timber.d("solve")
            }
            override fun updateCell(row: Int, col: Int, value: Int) {
                Timber.d("updateCell: row: $row, col: $col, value: $value")
            }
        },
        board = SudokuBoard(2)
    )
}