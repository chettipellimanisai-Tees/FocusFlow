package com.example.focusflow.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.focusflow.ui.screens.HomeScreen
import com.example.focusflow.ui.screens.SplashScreen

// App navigation routes
object AppRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
}

// Main navigation
@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH,
    ) {

        // Splash Screen
        composable(AppRoutes.SPLASH) {
            SplashScreen {
                navController.navigate(AppRoutes.HOME) {
                    popUpTo(AppRoutes.SPLASH) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        }

        // Home Screen
        composable(AppRoutes.HOME) {
            HomeScreen()
        }
    }
}
