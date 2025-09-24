package com.zu.sudoku.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.createGraph
import com.zu.sudoku.screens.HomeScreen
import com.zu.sudoku.screens.PlaySudokuScreen
import com.zu.sudoku.screens.SolveSudokuScreen
import kotlinx.serialization.Serializable

@Serializable
object NavPlaySudoku

@Serializable
object NavSolveSudoku

@Serializable
object NavHome

val LocalAppNavigator = staticCompositionLocalOf<NavHostController> {
    error("no navigator provided")
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val navGraph = remember(navController) {
        navController.createGraph(startDestination = NavHome) {
            composable<NavHome> {
                HomeScreen()
            }
            composable<NavPlaySudoku> {
                PlaySudokuScreen()
            }
            composable<NavSolveSudoku> {
                SolveSudokuScreen()
            }
        }
    }
    CompositionLocalProvider(LocalAppNavigator provides navController) {
        NavHost(
            navController =  navController,
            graph = navGraph,
            modifier = Modifier.safeDrawingPadding(),
            enterTransition = { slideInHorizontally(initialOffsetX = {fullWidth -> fullWidth}) },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { slideOutHorizontally(targetOffsetX = {fullWidth -> fullWidth}) }
        )
    }
}