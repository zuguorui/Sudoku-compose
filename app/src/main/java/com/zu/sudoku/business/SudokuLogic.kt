package com.zu.sudoku.business

import kotlin.random.Random

typealias IntBoard = Array<Array<Int>>

object SudokuLogic {

    private fun generateEmptyIntBoard(initValue: Int = 0): IntBoard {
        return Array(9) {
            Array(9) { initValue }
        }
    }

    fun generate(): IntBoard {
        val board = generateEmptyIntBoard()
        val a = Array(9) { it + 1 }

        for (i in 1..5) {
            val m = Random.nextInt(0, 9)
            val n = Random.nextInt(0, 9)
            if (m == n) {
                continue
            }
            val temp = a[m]
            a[m] = a[n]
            a[n] = temp
        }


        for (i in 0 until 3) {
            a.copyInto(board[i], 0, 3 * i, 3 * i + 3)
        }

        subGenerate(board, 0, 0)

        return board
    }

    private fun subGenerate(board: IntBoard, startRow: Int, startCol: Int): Boolean {
        val (row, col) = findNextEmptyPos(board, startRow, startCol) ?: run {
            return true
        }
        val values = getAvailableNums(board, row, col)
        if (values.isEmpty()) {
            return false
        }
        randomListOrder(values)
        for (v in values) {
            board[row][col] = v
            if (subGenerate(board, row, col)) {
                return true
            }
        }
        board[row][col] = 0
        return false
    }

    fun solve(board: IntBoard): IntBoard? {
        var answer = board.clone()
        if (subSolve(answer, 0, 0)) {
            return answer
        }
        return null
    }

    private fun subSolve(board: IntBoard, startRow: Int, startCol: Int): Boolean {
        val (row, col) = findNextEmptyPos(board, startRow, startCol) ?: run {
            return true
        }
        val nums = getAvailableNums(board, row, col)
        if (nums.isEmpty()) {
            return false
        }
        for (n in nums) {
            board[row][col] = n
            if (subSolve(board, row, col)) {
                return true
            }
        }
        board[row][col] = 0
        return false
    }

    private fun findNextEmptyPos(board: IntBoard, startRow: Int, startCol: Int): Pair<Int, Int>? {
        var row = startRow
        var col = startCol
        while (true) {
            if (col > 8) {
                col = 0
                row += 1
            }
            if (row > 8) {
                return null
            }
            if (board[row][col] == 0) {
                return Pair(row, col)
            } else {
                col += 1
            }
        }
    }

    private fun getAvailableNums(board: IntBoard, row: Int, col: Int): MutableList<Int> {
        val result = mutableListOf<Int>()
        val existSet = mutableSetOf<Int>()

        // 检查行
        for (i in 0 until 9) {
            if (board[row][i] != 0) {
                existSet.add(board[row][i])
            }
        }

        // 检查列
        for (i in 0 until 9) {
            if (board[i][col] != 0) {
                existSet.add(board[i][col])
            }
        }

        // 检查块
        val blockRow = row / 3
        val blockCol = col / 3
        for (i in 0..2) {
            for (j in 0..2) {
                val v = board[blockRow * 3 + i][blockCol * 3 + j]
                if (v != 0) {
                    existSet.add(v)
                }
            }
        }

        for (i in 1..9) {
            if (!existSet.contains(i)) {
                result.add(i)
            }
        }

        return result
    }

    private fun randomSwitchPosition(board: IntBoard) {
        fun randomSwitchRow() {
            val a = Random.nextInt(0, 9)
            var b = a
            while (b == a) {
                b = Random.nextInt(0, 9)
            }
            for (col in 0 until 9) {
                val temp = board[a][col]
                board[a][col] = board[b][col]
                board[b][col] = temp
            }
        }

        fun randomSwitchCol() {
            val a = Random.nextInt(0, 9)
            var b = a
            while (b == a) {
                b = Random.nextInt(0, 9)
            }
            for (row in 0 until 9) {
                val temp = board[row][a]
                board[row][a] = board[row][b]
                board[row][b] = temp
            }
        }

        for (i in 1..15) {
            if (Random.nextInt() % 2 == 0) {
                randomSwitchRow()
            } else {
                randomSwitchCol()
            }
        }
    }

    private fun <T> randomListOrder(list: MutableList<T>) {
        if (list.size < 2) {
            return
        }
        for (i in 0 until 5) {
            val m = Random.nextInt(0, list.size)
            val n = Random.nextInt(0, list.size)
            if (m == n) {
                continue
            }
            val temp = list[m]
            list[m] = list[n]
            list[n] = temp
        }
    }

    fun checkPositionConflict(board: IntBoard, row: Int, col: Int): MutableList<Pair<Int, Int>> {
        val ret = mutableListOf<Pair<Int, Int>>()

        val t = board[row][col]

        if (t == 0) {
            return ret
        }

        for (c in 0 until 9) {
            if (c != col && board[row][c] == t) {
                ret.add(Pair(row, c))
            }
        }

        for (r in 0 until 9) {
            if (r != row && board[r][col] == t) {
                ret.add(Pair(r, col))
            }
        }

        val blockRow = row / 3
        val blockCol = col / 3
        for (i in 0..2) {
            for (j in 0..2) {
                val mRow = blockRow * 3 + i
                val mCol = blockCol * 3 + j
                val v = board[mRow][mCol]
                if (mRow != row && mCol != col && v == t) {
                    ret.add(Pair(mRow, mCol))
                }
            }
        }

        return ret
    }

    fun checkConflict(board: IntBoard): MutableList<Pair<Int, Int>> {
        val posMap = hashMapOf<Int, MutableList<Pair<Int, Int>>>()
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                val v = board[row][col]
                if (v == 0) {
                    continue
                }
                if (posMap[v] == null) {
                    posMap[v] = mutableListOf()
                }
                posMap[v]!!.add(Pair(row, col))
            }
        }

        val conflictMat = Array(9) {
            Array(9) {0}
        }

        for (row in 0 until 9) {
            for (col in 0 until 9) {
                val v = board[row][col]
                if (v == 0) {
                    continue
                }
                val blockRow = row / 3
                val blockCol = col / 3
                val conflictsPos = posMap[v]?.filter {
                    it.first == row || it.second == col
                            || ((it.first / 3 == blockRow) && (it.second / 3 == blockCol))
                }?.filterNot {
                    it.first == row && it.second == col
                }
                conflictsPos?.forEach {
                    conflictMat[it.first][it.second] = 1
                }
            }
        }

        val ans = mutableListOf<Pair<Int, Int>>()
        for (row in 0 until 9) {
            for (col in 0 until 9) {
                if (conflictMat[row][col] == 1) {
                    ans.add(Pair(row, col))
                }
            }
        }

        return ans
    }

    fun checkIsRight(board: IntBoard): Boolean {
        for (row in 0 until 9) {
            val sets = hashSetOf<Int>()
            for (col in 0 until 9) {
                if (sets.contains(board[row][col])) {
                    return false
                }
                sets.add(board[row][col])
            }
        }

        for (col in 0 until 9) {
            val sets = hashSetOf<Int>()
            for (row in 0 until 9) {
                if (sets.contains(board[row][col])) {
                    return false
                }
                sets.add(board[row][col])
            }
        }

        for (blockRow in 0 until 3) {
            for (blockCol in 0 until 3) {
                val sets = hashSetOf<Int>()
                for (i in 0 until 3) {
                    for (j in 0 until 3) {
                        val v = board[blockRow * 3 + i][blockCol * 3 + j]
                        if (sets.contains(v)) {
                            return false
                        }
                        sets.add(v)
                    }
                }
            }
        }

        return true
    }

    fun printSudokuBoard(board: IntBoard) {
        val sb = StringBuilder()
        for (i in 0 until 9) {
            for (j in 0 until 9) {
                sb.append(if (board[i][j] == 0) " " else "${board[i][j]}")
                if (j < 8) {
                    sb.append(", ")
                }
            }
            if (i < 8) {
                sb.append("\n")
            }
        }
        println(sb.toString())
    }
}