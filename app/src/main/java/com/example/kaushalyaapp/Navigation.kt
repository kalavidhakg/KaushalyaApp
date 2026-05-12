package com.example.kaushalyaapp

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Auth : Screen("auth")
    object RoleSelection : Screen("role_selection")
    object WorkerDashboard : Screen("worker_dashboard")
    object AddService : Screen("add_service")
    object CustomerDashboard : Screen("customer_dashboard")
    object WorkerDetail : Screen("worker_detail/{workerId}") {
        fun createRoute(workerId: String) = "worker_detail/$workerId"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // 1. Check if the user is already logged into Firebase
    val auth = FirebaseAuth.getInstance()
    val startingScreen = if (auth.currentUser != null) {
        Screen.RoleSelection.route // Skip login if already signed in!
    } else {
        Screen.Welcome.route // Go to welcome/login if brand new
    }

    // 2. Set the startDestination dynamically
    NavHost(navController = navController, startDestination = startingScreen) {

        // WELCOME SCREEN
        composable(Screen.Welcome.route) {
            WelcomeScreen(onNext = {
                navController.navigate(Screen.Auth.route) {
                    popUpTo(Screen.Welcome.route) { inclusive = true }
                }
            })
        }

        // AUTH SCREEN (Login/Register)
        composable(Screen.Auth.route) {
            AuthScreen(onAuthSuccess = {
                navController.navigate(Screen.RoleSelection.route) {
                    popUpTo(Screen.Auth.route) { inclusive = true }
                }
            })
        }

        // ROLE SELECTION SCREEN
        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    if (role == "Worker") {
                        navController.navigate(Screen.WorkerDashboard.route) {
                            popUpTo(Screen.RoleSelection.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.CustomerDashboard.route) {
                            popUpTo(Screen.RoleSelection.route) { inclusive = true }
                        }
                    }
                },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        // Clear the backstack so the user can't hit the back button to return
                        popUpTo(0)
                    }
                }
            )
        }

        // WORKER DASHBOARD
        composable(Screen.WorkerDashboard.route) {
            WorkerDashboard(
                onAddService = { navController.navigate(Screen.AddService.route) },
                onLogout = {
                    auth.signOut()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) // This clears the history so they can't go back after logout
                    }
                }
            )
        }

        // ADD SERVICE SCREEN
        composable(Screen.AddService.route) {
            AddServiceScreen(onBack = { navController.popBackStack() })
        }

        // CUSTOMER DASHBOARD
        composable(Screen.CustomerDashboard.route) {
            CustomerDashboard(
                onWorkerClick = { workerId ->
                    navController.navigate(Screen.WorkerDetail.createRoute(workerId))
                },
                onLogout = {
                    auth.signOut() // Log out of Firebase
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0)
                    }
                }
            )
        }

        // WORKER DETAIL SCREEN
        composable(Screen.WorkerDetail.route) { backStackEntry ->
            val workerId = backStackEntry.arguments?.getString("workerId") ?: ""
            WorkerDetailScreen(workerId = workerId, onBack = { navController.popBackStack() })
        }
    }
}