package com.tecsup.authfirebaseapp.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tecsup.authfirebaseapp.ui.screen.LoginScreen
import com.tecsup.authfirebaseapp.ui.screen.RegisterScreen
import com.tecsup.authfirebaseapp.ui.screen.HomeScreen
import com.tecsup.authfirebaseapp.ui.screen.CourseDetailScreen
import com.tecsup.authfirebaseapp.ui.screen.ProfileScreen

// Definición de las rutas de la aplicación
object Destinations {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PROFILE = "profile"
    const val COURSE_DETAILS = "courseDetails/{courseId}"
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
    NavHost(navController = navController, startDestination = Destinations.LOGIN) {
        // LOGIN
        composable(Destinations.LOGIN) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Destinations.REGISTER) },
                onLoginSuccess = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        // REGISTER
        composable(Destinations.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        // HOME
        composable(Destinations.HOME) {
            HomeScreen(
                onLogout = {
                    navController.navigate(Destinations.LOGIN) {
                        popUpTo(Destinations.HOME) { inclusive = true }
                    }
                },
                onProfile = { navController.navigate(Destinations.PROFILE) },
                onCourseDetail = { courseId -> navController.navigate("courseDetails/$courseId") }
            )
        }
        // PROFILE (edición de correo y contraseña)
        composable(Destinations.PROFILE) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
        // DETAILS (detalle de curso)
        composable(
            route = Destinations.COURSE_DETAILS,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            CourseDetailScreen(courseId = courseId, onBack = { navController.popBackStack() })
        }
    }
}