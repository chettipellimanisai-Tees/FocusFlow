
package com.example.focusflow.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.focusflow.ui.screens.SplashScreen
import com.example.focusflow.ui.screens.LoginScreen
import com.example.focusflow.ui.screens.SignUpScreen
import com.example.focusflow.ui.screens.HomeScreen
import com.google.firebase.auth.FirebaseAuth

object AppRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH
    ) {

        // SPLASH - CHECK LOGIN STATUS
        composable(AppRoutes.SPLASH) {

            SplashScreen(
                onSplashFinished = {

                    val user = auth.currentUser

                    if (user == null) {
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.SPLASH) {
                                inclusive = true
                            }
                        }
                    } else {
                        user.reload()
                            .addOnCompleteListener { result ->

                                val verified =
                                    result.isSuccessful &&
                                            auth.currentUser
                                                ?.isEmailVerified == true

                                if (!verified) {
                                    auth.signOut()
                                }

                                val destination =
                                    if (verified) {
                                        AppRoutes.HOME
                                    } else {
                                        AppRoutes.LOGIN
                                    }

                                navController.navigate(destination) {
                                    popUpTo(AppRoutes.SPLASH) {
                                        inclusive = true
                                    }
                                }
                            }
                    }
                }
            )
        }

        // LOGIN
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

        // SIGNUP
        composable(AppRoutes.SIGNUP) {

            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.SIGNUP) {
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

        // HOME - AUTHENTICATED USERS ONLY
        composable(AppRoutes.HOME) {

            val user = auth.currentUser

            if (user == null || !user.isEmailVerified) {

                LaunchedEffect(Unit) {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.HOME) {
                            inclusive = true
                        }
                    }
                }

            } else {

                HomeScreen(
                    onLogout = {
                        auth.signOut()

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
