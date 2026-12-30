package com.example.wyverndex.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.wyverndex.local.SessionManager
import com.example.wyverndex.ui.components.WyvernDexBottomBar
import com.example.wyverndex.ui.screens.*
import com.example.wyverndex.viewmodel.*

@Composable
fun WyvernDexNavGraph(
    sessionManager: SessionManager,
    authViewModel: AuthViewModel,
    monsterViewModel: MonsterViewModel,
    seriesViewModel: SeriesViewModel,
    loadoutViewModel: LoadoutViewModel,
    huntLogViewModel: HuntLogViewModel,
    userViewModel: UserViewModel
) {
    val navController = rememberNavController()
    val accessToken by sessionManager.accessTokenFlow.collectAsState(initial = null)
    val role by sessionManager.roleFlow.collectAsState(initial = null)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val startDestination = if (!accessToken.isNullOrBlank()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    val bottomBarRoutes = listOf(
        Screen.Home.route,
        Screen.Series.route,
        Screen.Loadout.route,
        Screen.HuntLog.route,
        Screen.Users.route,
        Screen.Profile.route
    )

    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                WyvernDexBottomBar(
                    currentRoute = currentRoute,
                    role = role,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onReselect = { route ->
                        navController.popBackStack(route, inclusive = false)
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.popBackStack()
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = monsterViewModel,
                    role = role,
                    onMonsterClick = { monsterId ->
                        navController.navigate(Screen.MonsterDetail.createRoute(monsterId))
                    }
                )
            }

            composable(
                route = Screen.MonsterDetail.route,
                arguments = listOf(navArgument("monsterId") { type = NavType.IntType })
            ) { backStackEntry ->
                val monsterId = backStackEntry.arguments?.getInt("monsterId") ?: 0
                MonsterDetailScreen(
                    monsterId = monsterId,
                    viewModel = monsterViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Series.route) {
                SeriesScreen(
                    viewModel = seriesViewModel,
                    role = role
                )
            }

            composable(Screen.Loadout.route) {
                LoadoutScreen(
                    viewModel = loadoutViewModel
                )
            }

            composable(Screen.HuntLog.route) {
                HuntLogScreen(
                    viewModel = huntLogViewModel,
                    role = role,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Users.route) {
                UsersScreen(
                    viewModel = userViewModel
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    userViewModel = userViewModel,
                    authViewModel = authViewModel,
                    onNavigateToHuntLog = {
                        navController.navigate(Screen.HuntLog.route)
                    },
                    onLoggedOut = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
