package com.mindmatrix.gramayatri.ui.navigation

sealed class AppDestination(val route: String) {
    data object Welcome : AppDestination("welcome")
    data object Home : AppDestination("home")
    data object Route : AppDestination("route")
    data object Ping : AppDestination("ping")
    data object Alerts : AppDestination("alerts")
}
