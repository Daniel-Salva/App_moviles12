package com.tecsup.authfirebaseapp.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.tecsup.authfirebaseapp.ui.screen.HomeScreen
import com.tecsup.authfirebaseapp.ui.screen.LoginScreen
import com.tecsup.authfirebaseapp.ui.screen.RegisterScreen

// Definición de las rutas de la aplicación
object Destinations {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
}

// Función Composable principal de la aplicación que inicializa el NavController
@Composable
fun AuthApp() {
    val navController = rememberNavController()
    AuthNavGraph(navController = navController)
}

// Función Composable que define el grafo de navegación (NavHost)
@Composable
fun AuthNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Destinations.LOGIN // La pantalla inicial de la app
    ) {
        // ------------------ DESTINO LOGIN --------------------
        composable(Destinations.LOGIN) {
            LoginScreen(
                // Navega a la pantalla de Registro
                onNavigateToRegister = {
                    navController.navigate(Destinations.REGISTER)
                },
                // Navega a Home al iniciar sesión con éxito,
                // eliminando Login del back stack para que el usuario no pueda volver.
                onLoginSuccess = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // ------------------ DESTINO REGISTER --------------------
        composable(Destinations.REGISTER) {
            RegisterScreen(
                // Navega a Home al registrarse con éxito,
                // eliminando Login del back stack (si estuviera debajo).
                onRegisterSuccess = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                    }
                },
                // Vuelve a la pantalla anterior (Login)
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // -------------------- DESTINO HOME ----------------------
        composable(Destinations.HOME) {
            HomeScreen(
                // Navega a Login al cerrar sesión,
                // eliminando Home del back stack para que el usuario no pueda volver.
                onLogout = {
                    navController.navigate(Destinations.LOGIN) {
                        popUpTo(Destinations.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}