package com.kenyancharades.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kenyancharades.ui.screens.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object TeamSetup : Screen("team_setup")
    object DifficultySelect : Screen("difficulty_select")
    object MatchDashboard : Screen("match_dashboard/{difficulty}")
    object CategorySelect : Screen("category_select")
    object PreRoundBriefing : Screen("pre_round_briefing/{category}/{difficulty}")
    object RoundGame : Screen("round_game")
    object StealPrompt : Screen("steal_prompt")
    object RoundSummary : Screen("round_summary")
    object Winner : Screen("winner")
    object History : Screen("history")
    object MatchDetail : Screen("match_detail/{matchId}")
    object Settings : Screen("settings")
    object Tutorial : Screen("tutorial")
    object CustomWords : Screen("custom_words")
    object Calibration : Screen("calibration")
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
        composable(Screen.DifficultySelect.route) {
            DifficultySelectScreen(navController)
        }
        composable(
            Screen.MatchDashboard.route,
            arguments = listOf(
                navArgument("difficulty") { type = NavType.StringType; defaultValue = "MEDIUM" }
            )
        ) { backStackEntry ->
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "MEDIUM"
            MatchDashboardScreen(navController, difficulty)
        }
        composable(Screen.CategorySelect.route) {
            CategorySelectScreen(navController)
        }
        composable(
            Screen.PreRoundBriefing.route,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType; defaultValue = "" },
                navArgument("difficulty") { type = NavType.StringType; defaultValue = "EASY" }
            )
        ) { backStackEntry ->
            val category = java.net.URLDecoder.decode(
                backStackEntry.arguments?.getString("category") ?: "", "UTF-8"
            )
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "EASY"
            PreRoundBriefingScreen(navController, category, difficulty)
        }
        composable(Screen.RoundGame.route) {
            RoundGameScreen(navController)
        }
        composable(Screen.StealPrompt.route) {
            StealPromptOverlay(navController)
        }
        composable(Screen.RoundSummary.route) {
            RoundSummaryDialog(navController)
        }
        composable(Screen.Winner.route) {
            WinnerScreen(navController)
        }
        composable(Screen.History.route) { HistoryScreen(navController) }
        composable(Screen.MatchDetail.route) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getString("matchId") ?: return@composable
            MatchDetailScreen(matchId = matchId)
        }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        composable(Screen.Tutorial.route) { TutorialScreen(navController) }
        composable(Screen.CustomWords.route) {
            CustomWordsScreen(navController)
        }
        composable(Screen.Calibration.route) {
            CalibrationScreen(
                onCalibrated = { navController.popBackStack() }
            )
        }
    }
}
