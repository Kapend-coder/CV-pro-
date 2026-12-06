package com.example.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.DocumentAnalysisScreen
import com.example.ui.screens.FormScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LettreScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.PreviewScreen
import com.example.ui.screens.SplashScreen
import com.example.viewmodel.CVViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Form : Screen("form?modelId={modelId}") {
        fun createRoute(modelId: Int = 1) = "form?modelId=$modelId"
    }
    object Preview : Screen("preview")
    object Lettre : Screen("lettre")
    object Payment : Screen("payment")
    object About : Screen("about")
    object DocumentAnalyzer : Screen("document_analyzer")
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: CVViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController = navController, viewModel = viewModel)
        }
        composable(
            route = Screen.Form.route,
            arguments = listOf(
                navArgument("modelId") {
                    type = NavType.IntType
                    defaultValue = 1
                }
            )
        ) { backStackEntry ->
            val modelId = backStackEntry.arguments?.getInt("modelId") ?: 1
            FormScreen(navController = navController, viewModel = viewModel, modelId = modelId)
        }
        composable(Screen.Preview.route) {
            PreviewScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.Lettre.route) {
            LettreScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.Payment.route) {
            PaymentScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.About.route) {
            AboutScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.DocumentAnalyzer.route) {
            DocumentAnalysisScreen(navController = navController)
        }
    }
}
