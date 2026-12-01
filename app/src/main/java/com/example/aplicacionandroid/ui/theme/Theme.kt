package com.example.aplicacionandroid.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = Color.White,
    primaryContainer = AzulClaro,
    onPrimaryContainer = AzulOscuro,

    secondary = MoradoAlumno,
    onSecondary = Color.White,
    secondaryContainer = MoradoFondo,
    onSecondaryContainer = MoradoAlumno,

    tertiary = VerdeExito,
    onTertiary = Color.White,
    tertiaryContainer = VerdeFondo,
    onTertiaryContainer = VerdeExito,

    background = FondoPantalla,
    onBackground = TextoPrincipal,

    surface = SuperficieBlanca,
    onSurface = TextoPrincipal,
    surfaceVariant = Color(0xFFE8EEF5),
    onSurfaceVariant = TextoSecundario,

    outline = BordeSuave,
    error = RojoError,
    onError = Color.White,
    errorContainer = RojoFondo,
    onErrorContainer = RojoError
)

@Composable
fun AplicacionAndroidTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}