package com.boleta.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.boleta.app.data.remote.dto.UserDto
import com.boleta.app.ui.common.ViewModelFactory
import com.boleta.app.ui.grades.GradesScreen
import com.boleta.app.ui.login.LoginScreen
import com.boleta.app.ui.profile.ProfileScreen

private object Routes {
    const val LOGIN = "login"
    const val MAIN = "main"
    const val PROFILE = "profile"
    const val GRADES = "grades"
}

@Composable
fun BoletaNavGraph(
    factory: ViewModelFactory,
    startAtLogin: Boolean
) {
    val navController = rememberNavController()
    // Guardamos el usuario recién autenticado para mostrarlo de inmediato en Perfil,
    // sin depender de que la API tenga un endpoint separado de "mi perfil".
    var currentUser by remember { mutableStateOf<UserDto?>(null) }

    NavHost(
        navController = navController,
        startDestination = if (startAtLogin) Routes.LOGIN else Routes.MAIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                factory = factory,
                onLoginSuccess = { user ->
                    currentUser = user
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MAIN) {
            MainScaffold(
                factory = factory,
                user = currentUser,
                onLoggedOut = {
                    currentUser = null
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                },
                onSessionExpired = {
                    currentUser = null
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
private fun MainScaffold(
    factory: ViewModelFactory,
    user: UserDto?,
    onLoggedOut: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val innerNavController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by innerNavController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination

                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.route == Routes.GRADES } == true,
                    onClick = {
                        innerNavController.navigate(Routes.GRADES) {
                            popUpTo(innerNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.Assignment, contentDescription = null) },
                    label = { Text("Boleta") }
                )
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.route == Routes.PROFILE } == true,
                    onClick = {
                        innerNavController.navigate(Routes.PROFILE) {
                            popUpTo(innerNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = innerNavController,
            startDestination = Routes.GRADES,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.GRADES) {
                GradesScreen(factory = factory, onSessionExpired = onSessionExpired)
            }
            composable(Routes.PROFILE) {
                ProfileScreen(factory = factory, user = user, onLoggedOut = onLoggedOut)
            }
        }
    }
}
