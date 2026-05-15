package com.mindmatrix.gramayatri.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.gramayatri.ui.navigation.AppDestination
import com.mindmatrix.gramayatri.ui.screens.AlertsScreen
import com.mindmatrix.gramayatri.ui.screens.HomeScreen
import com.mindmatrix.gramayatri.ui.screens.PingScreen
import com.mindmatrix.gramayatri.ui.screens.RouteScreen
import com.mindmatrix.gramayatri.ui.screens.WelcomeScreen
import com.mindmatrix.gramayatri.viewmodel.GramaYatriViewModel
import com.mindmatrix.gramayatri.viewmodel.GramaYatriViewModelFactory

@Composable
fun GramaYatriApp() {
    val context = LocalContext.current.applicationContext
    val factory = remember(context) { GramaYatriViewModelFactory(context) }
    val viewModel: GramaYatriViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppDestination.Welcome.route
    ) {
        composable(AppDestination.Welcome.route) {
            WelcomeScreen(
                state = state,
                onRequirementSelected = viewModel::selectRequirement,
                onContinue = {
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Welcome.route) { inclusive = true }
                    }
                }
            )
        }
        composable(AppDestination.Home.route) {
            HomeScreen(
                state = state,
                onSelectStop = viewModel::selectStop,
                onOpenRoute = { navController.navigate(AppDestination.Route.route) },
                onOpenPing = { navController.navigate(AppDestination.Ping.route) },
                onOpenAlerts = { navController.navigate(AppDestination.Alerts.route) }
            )
        }
        composable(AppDestination.Route.route) {
            RouteScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onPing = { navController.navigate(AppDestination.Ping.route) }
            )
        }
        composable(AppDestination.Ping.route) {
            PingScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSubmitPing = viewModel::submitPing,
                onSubmitted = {
                    navController.navigate(AppDestination.Route.route) {
                        popUpTo(AppDestination.Home.route)
                    }
                }
            )
        }
        composable(AppDestination.Alerts.route) {
            AlertsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSubmitAlert = viewModel::submitAlert
            )
        }
    }
}
