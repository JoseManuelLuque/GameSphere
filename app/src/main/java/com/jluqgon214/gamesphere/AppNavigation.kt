package com.jluqgon214.gamesphere

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.jluqgon214.gamesphere.ui.auth.LoginScreen
import com.jluqgon214.gamesphere.ui.auth.RegisterScreen
import com.jluqgon214.gamesphere.viewmodel.AuthViewModel
import com.jluqgon214.gamesphere.viewmodel.GameViewModel

// Definición de las rutas de navegación
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object MainContent : Screen("main_content")
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    gameViewModel: GameViewModel, // Necesario si MainContentScreen lo requiere directamente aquí
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onLoginSuccess = {
                    navController.navigate(Screen.MainContent.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.MainContent.route) {
                        // Limpiar el stack de atrás hasta Login y Register
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.MainContent.route) {
            // Cargar detalles del juego solo cuando se navega a esta pantalla
            // Asegúrate que GameInfoScreen o MainContentScreen tengan acceso a GameViewModel
            LaunchedEffect(Unit) {
                gameViewModel.fetchGameDetails(1942) // O el ID que prefieras
            }
            // Aquí llamarías a tu pantalla principal, por ejemplo, MainContentScreen
            // que estaría definida en MainActivity o en su propio archivo.
            // Por ahora, asumimos que MainContentScreen está en MainActivity.kt
            MainContentScreen(gameViewModel = gameViewModel, authViewModel = authViewModel)
        }
    }
}
