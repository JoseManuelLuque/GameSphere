
package com.jluqgon214.gamesphere

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.jluqgon214.gamesphere.screens.GameListScreen
import com.jluqgon214.gamesphere.ui.auth.LoginScreen
import com.jluqgon214.gamesphere.ui.auth.RegisterScreen
import com.jluqgon214.gamesphere.viewmodel.AuthViewModel
import com.jluqgon214.gamesphere.viewmodel.GameViewModel

// Definición de las rutas de navegación
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object MainContent : Screen("main_content")
    object GameList : Screen("game_list") // Nueva ruta
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    gameViewModel: GameViewModel,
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
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.MainContent.route) {
            MainContentScreen(
                gameViewModel = gameViewModel,
                authViewModel = authViewModel,
                onNavigateToGameList = { navController.navigate(Screen.GameList.route) } // Pasamos la acción de navegación
            )
        }
        // Añadimos el nuevo destino de navegación
        composable(Screen.GameList.route) {
            GameListScreen() // Aquí no necesitamos pasar ViewModels si usa hiltViewModel() o viewModel()
        }
    }
}

// --- Pantalla Principal Temporal (para poner el botón) ---
// Asumo que esta es tu pantalla principal. Si está en otro archivo, deberás añadir el botón allí.
@Composable
fun MainContentScreen(
    gameViewModel: GameViewModel, 
    authViewModel: AuthViewModel,
    onNavigateToGameList: () -> Unit // Callback para navegar
) {
    // Aquí puedes poner el contenido de tu pantalla principal. Por ahora, solo un botón.
    Column {
        Text(text = "Pantalla Principal")
        Button(onClick = onNavigateToGameList) {
            Text("Ir a la Lista de Juegos")
        }
    }
} 

