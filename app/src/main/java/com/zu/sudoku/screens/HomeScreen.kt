package com.zu.sudoku.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.zu.sudoku.navigation.LocalAppNavigator
import com.zu.sudoku.navigation.NavHome
import com.zu.sudoku.navigation.NavPlaySudoku
import com.zu.sudoku.navigation.NavSolveSudoku
import com.zu.sudoku.ui.theme.Purple40
import com.zu.sudoku.ui.theme.White


@Composable
fun HomeScreen(
    navController: NavController = LocalAppNavigator.current
) {

    Column(
        modifier = Modifier.fillMaxSize().background(White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = { navController.navigate(NavPlaySudoku) },
        ) {
            Text("玩数独")
        }
        Button(
            onClick = { navController.navigate(NavSolveSudoku) },
        ) {
            Text("解数独")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(navController = rememberNavController())
}