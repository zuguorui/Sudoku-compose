package com.zu.sudoku.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zu.sudoku.bean.SudokuBoard
import com.zu.sudoku.bean.SudokuCell
import com.zu.sudoku.ui.theme.ErrorBack
import com.zu.sudoku.ui.theme.ErrorBoard
import com.zu.sudoku.ui.theme.EvenBack
import com.zu.sudoku.ui.theme.EvenBorder
import com.zu.sudoku.ui.theme.OddBack
import com.zu.sudoku.ui.theme.OddBorder
import com.zu.sudoku.ui.theme.SelectedBack
import com.zu.sudoku.ui.theme.SelectedBorder

import kotlinx.coroutines.flow.flowOf
import timber.log.Timber

@Composable
fun SudokuBoardView(board: SudokuBoard, action: SudokuBoardActionCallback? = null) {

    val selectedPos = remember { mutableStateOf<Pair<Int, Int>?>(null) }

    BoxWithConstraints(
        modifier = Modifier.wrapContentSize()
    ) {
        val size = min(this.maxWidth, this.maxHeight)
        val cellSize = size / 9
        Column(
            modifier = Modifier.size(size)
        ) {
            repeat(9) { row ->
                Row {
                    repeat(9) { col ->
                        val cellState = board.getCellFlow(row, col).collectAsStateWithLifecycle()
                        SudokuCellView(
                            cellState.value,
                            modifier = Modifier.size(cellSize),
                            row = row,
                            col = col,
                            action = action,
                            selectedPos = selectedPos
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SudokuCellView(
    cell: SudokuCell,
    row: Int,
    col: Int,
    modifier: Modifier,
    action: SudokuBoardActionCallback?,
    selectedPos: MutableState<Pair<Int, Int>?>
) {
    val shape = RoundedCornerShape(5.dp)
    val isOdd = (row / 3 * 3 + col / 3) % 2 == 0
    val isSelected = selectedPos.value?.let {
        it.first == row && it.second == col
    } ?: false

    val backColor = if (isSelected) {
        SelectedBack
    } else if (!cell.correct) {
        ErrorBack
    } else {
        if (isOdd) {
            OddBack
        } else {
            EvenBack
        }
    }

    val boardColor = if (isSelected) {
        SelectedBorder
    } else if (!cell.correct) {
        ErrorBoard
    } else {
        if (isOdd) {
            OddBorder
        } else {
            EvenBorder
        }
    }

    val textColor = if (cell.editable) {
        Color(0xFF000000)
    } else {
        Color(0xFF555555)
    }

    var currentValue by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .padding(1.dp)
            .clip(shape)
            .background(backColor)
            .border(
                1.dp,
                shape = RoundedCornerShape(5.dp),
                color = boardColor
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (cell.value <= 0) "" else "${cell.value}",
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        if (cell.editable) {
            BasicTextField(
                value = currentValue,
                onValueChange = { newValue ->
                    Timber.d("onValueChanged: ${newValue}")
                    when {
                        newValue.isEmpty() -> {
                            action?.updateCell(row, col, 0)
                            currentValue = ""
                        }
                        else -> {
                            val c = newValue.last()
                            if (c in '1' .. '9') {
                                action?.updateCell(row, col, c.digitToInt())
                                currentValue = c.toString()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .alpha(0f)
                    .onFocusChanged { focusState ->
                        if (focusState.hasFocus) {
                            selectedPos.value = Pair(row, col)
                        } else {
                            selectedPos.value?.let {
                                if (it.first == row && it.second == col) {
                                    selectedPos.value = null
                                }
                            }
                        }
                    },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true
            )
        }
    }
}

interface SudokuBoardActionCallback {
    fun updateCell(row: Int, col: Int, value: Int)
}

@Preview(showBackground = true)
@Composable
fun SudokuBoardViewPreview() {
    SudokuBoardView(SudokuBoard(2))
}
