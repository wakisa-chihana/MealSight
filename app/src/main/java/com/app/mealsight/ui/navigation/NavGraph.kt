package com.app.mealsight.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.app.mealsight.MealSightApp
import com.app.mealsight.ui.screens.analysis.AnalysisScreen
import com.app.mealsight.ui.screens.auth.LoginScreen
import com.app.mealsight.ui.screens.auth.RegisterScreen
import com.app.mealsight.ui.screens.capture.CaptureScreen
import com.app.mealsight.ui.screens.history.HistoryScreen
import com.app.mealsight.ui.screens.home.HomeScreen
import com.app.mealsight.ui.screens.profile.ProfileScreen
import com.app.mealsight.ui.theme.PrimaryGreen
import com.app.mealsight.ui.viewmodel.AuthViewModel
import com.app.mealsight.ui.viewmodel.HomeViewModel
import com.app.mealsight.ui.viewmodel.ProfileViewModel

@Composable
fun MealSightNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Check if already logged in
    val isLoggedIn by MealSightApp.instance.sessionManager.isLoggedIn.collectAsState(initial = false)
    val startDestination = if (isLoggedIn) Screen.Home.route else Screen.Login.route

    // Routes that show the bottom nav bar
    val bottomBarRoutes = listOf(Screen.Home.route, Screen.History.route, Screen.Profile.route)
    val showBottomBar = currentRoute in bottomBarRoutes

    // Shared ViewModels
    val authViewModel: AuthViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryGreen,
                                selectedTextColor = PrimaryGreen,
                                indicatorColor = PrimaryGreen.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = if (showBottomBar) Modifier else Modifier.padding(PaddingValues())
        ) {
            // Auth Screens
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = {
                        navController.popBackStack()
                    },
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            // Main Screens (with bottom nav)
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToCapture = {
                        navController.navigate(Screen.Capture.route)
                    },
                    contentPadding = innerPadding
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onNavigateToCapture = {
                        navController.navigate(Screen.Capture.route)
                    },
                    contentPadding = innerPadding
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = profileViewModel,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    contentPadding = innerPadding
                )
            }

            // Full-screen Screens (no bottom nav)
            composable(Screen.Capture.route) {
                CaptureScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onAnalyze = { imageUri ->
                        val encodedUri = java.net.URLEncoder.encode(imageUri, "UTF-8")
                        navController.navigate("analysis/$encodedUri")
                    }
                )
            }

            composable(
                route = Screen.Analysis.route,
                arguments = listOf(navArgument("mealId") { type = NavType.StringType })
            ) { backStackEntry ->
                val mealId = backStackEntry.arguments?.getString("mealId") ?: ""
                val decodedUri = java.net.URLDecoder.decode(mealId, "UTF-8")
                AnalysisScreen(
                    mealImageUri = decodedUri,
                    onNavigateBack = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
