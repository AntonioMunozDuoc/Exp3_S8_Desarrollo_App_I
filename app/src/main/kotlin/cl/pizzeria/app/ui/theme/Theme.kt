package cl.pizzeria.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = Color(0xFFC0392B),
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFFFE0B2),
    onSecondaryContainer = Color(0xFF3E2000),
    tertiary = Color(0xFF2E7D32)
)

private val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFFFFB4A8),
    onPrimary = Color(0xFF3B0A06),
    secondaryContainer = Color(0xFF5C3A00),
    onSecondaryContainer = Color(0xFFFFE0B2),
    tertiary = Color(0xFF81C784)
)

// Tema Material 3 de la app; sigue el modo claro/oscuro del sistema.
@Composable
fun PizzeriaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        content = content
    )
}
