package com.tecsup.authfirebaseapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Celeste,
    onPrimary = Blanco,
    primaryContainer = CelesteClaro,
    secondary = Naranja,
    onSecondary = Blanco,
    background = Gris,
    onBackground = AzulContraste,
    surface = Blanco,
    onSurface = AzulContraste,
    error = Color(0xFFD32F2F),
    onError = Blanco
)

private val DarkColors = darkColorScheme(
    primary = CelesteOscuro,
    onPrimary = Blanco,
    primaryContainer = AzulContraste,
    secondary = Naranja,
    onSecondary = Blanco,
    background = Color(0xFF1E1E1E),
    onBackground = Blanco,
    surface = Color(0xFF121212),
    onSurface = Blanco,
    error = Color(0xFFD32F2F),
    onError = Blanco
)

@Composable
fun AuthFirebaseAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(), // Puedes personalizarlo también
        shapes = Shapes(),         // Y las formas modernas aquí
        content = content
    )
}
