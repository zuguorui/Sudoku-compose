package com.zu.sudoku

import com.zu.sudoku.business.SudokuLogic
import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun testGenerate() {
        val question = SudokuLogic.generate()
        SudokuLogic.printSudokuBoard(question)
    }
}