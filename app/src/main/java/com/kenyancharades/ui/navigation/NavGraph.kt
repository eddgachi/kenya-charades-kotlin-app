package com.kenyancharades.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.kenyancharades.ui.screens.HomeScreen
import com.kenyancharades.ui.screens.MatchDashboardScreen
import com.kenyancharades.ui.screens.TeamSetupScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object TeamSetup : Screen("team_setup")
    object MatchDashboard : Screen("match_dashboard")
    object RoundGame : Screen("round_game")
    // add others later
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(Screen.TeamSetup.route) {
            TeamSetupScreen(navController)
        }
        composable(Screen.MatchDashboard.route) {
            MatchDashboardScreen(navController)
        }
    }
}
