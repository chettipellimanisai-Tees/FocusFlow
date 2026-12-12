
package com.example.focusflow.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.focusflow.ui.screens.SplashScreen
import com.example.focusflow.ui.screens.LoginScreen
import com.example.focusflow.ui.screens.SignUpScreen
import com.example.focusflow.ui.screens.HomeScreen

import com.google.firebase.auth.FirebaseAuth

// Navigation routes
object AppRoutes {

    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH
    ) {

        // SPLASH SCREEN
        composable(AppRoutes.SPLASH) {

            SplashScreen(
                onSplashFinished = {

                    // Check whether user is signed in
                    val user = auth.currentUser

                    val destination = if (user != null) {
                        AppRoutes.HOME
                    } else {
                        AppRoutes.LOGIN
                    }

                    navController.navigate(destination) {

                        popUpTo(AppRoutes.SPLASH) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // LOGIN SCREEN
        composable(AppRoutes.LOGIN) {

            LoginScreen(

                onLoginSuccess = {

                    navController.navigate(AppRoutes.HOME) {

                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onNavigateSignUp = {

                    navController.navigate(AppRoutes.SIGNUP)
                }
            )
        }

        // SIGNUP SCREEN
        composable(AppRoutes.SIGNUP) {

            SignUpScreen(

                onSignUpSuccess = {

                    // Account created and signed in
                    navController.navigate(AppRoutes.HOME) {

                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onNavigateLogin = {

                    navController.popBackStack()
                }
            )
        }

        // HOME SCREEN
        composable(AppRoutes.HOME) {

            if (auth.currentUser == null) {

                // Prevent unauthenticated access
                LaunchedEffect(Unit) {

                    navController.navigate(AppRoutes.LOGIN) {

                        popUpTo(AppRoutes.HOME) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }

            } else {

                HomeScreen(

                    onLogout = {

                        // Sign out from Firebase
                        auth.signOut()

                        // Return to Login
                        navController.navigate(AppRoutes.LOGIN) {

                            popUpTo(AppRoutes.HOME) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
