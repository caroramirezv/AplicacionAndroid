package com.example.aplicacionandroid.ui.componentes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.aplicacionandroid.ui.navegacion.Ruta
import com.example.aplicacionandroid.ui.theme.AzulClaro
import com.example.aplicacionandroid.ui.theme.AzulOscuro
import com.example.aplicacionandroid.ui.theme.AzulTitulo

private fun tituloDe(ruta: String?): String = when (ruta) {
    Ruta.Ajustes.ruta -> "Ajustes"
    Ruta.Perfil.ruta -> "Mi perfil"
    Ruta.Alumnos.ruta -> "Alumnos"
    Ruta.PerfilAlumno.ruta -> "Perfil del alumno"
    Ruta.Editor.ruta -> "Material de evaluación"
    Ruta.Detalle.ruta -> "Detalle de aplicación"
    Ruta.Estudiante.ruta -> "Acceso estudiante"
    Ruta.EstInstrucciones.ruta -> "Mi perfil"
    else -> ""
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    navController: NavHostController,
    onAtras: () -> Unit = { navController.popBackStack() },
    content: @Composable (PaddingValues) -> Unit
) {
    val actual = navController.currentBackStackEntryAsState().value?.destination?.route
    val esPestana = Ruta.barra.any { it.ruta == actual }
    val esSecundariaPsicologo = actual in Ruta.rutasSecundarias
    // Solo el acceso del alumno tiene flecha de volver (el cuestionario y el perfil no, para no salirse a medias)
    val enAccesoEstudiante = actual == Ruta.Estudiante.ruta
    val enPerfilEstudiante = actual == Ruta.EstInstrucciones.ruta
    // La barra inferior solo existe en el perfil psicólogo
    val mostrarBarra = esPestana || esSecundariaPsicologo
    val pestanaPadre = Ruta.pestanaPadre(actual)

    Scaffold(
        topBar = {
            if (esPestana || esSecundariaPsicologo || enAccesoEstudiante || enPerfilEstudiante) {
                CenterAlignedTopAppBar(
                    title = { Text(tituloDe(actual), fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        if (esSecundariaPsicologo || enAccesoEstudiante) {
                            IconButton(onClick = onAtras) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    },
                    actions = {
                        if (esPestana) {
                            IconButton(onClick = {
                                navController.navigate(Ruta.Perfil.ruta) { launchSingleTop = true }
                            }) {
                                Icon(Icons.Default.Person, contentDescription = "Mi perfil")
                            }
                            IconButton(onClick = {
                                navController.navigate(Ruta.Ajustes.ruta) { launchSingleTop = true }
                            }) {
                                Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar(containerColor = Color.White) {
                    Ruta.barra.forEach { item ->
                        NavigationBarItem(
                            selected = actual == item.ruta || pestanaPadre == item,
                            onClick = {
                                if (actual == item.ruta) return@NavigationBarItem
                                if (item == Ruta.Inicio) {
                                    // Volver al inicio: sacar de la pila todo lo que esté encima
                                    val volvio = navController.popBackStack(Ruta.Inicio.ruta, inclusive = false)
                                    if (!volvio) {
                                        navController.navigate(Ruta.Inicio.ruta) { launchSingleTop = true }
                                    }
                                } else {
                                    navController.navigate(item.ruta) {
                                        popUpTo(Ruta.Inicio.ruta) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            icon = {
                                item.icono?.let {
                                    Icon(
                                        it,
                                        item.titulo,
                                        modifier = if (item == Ruta.Inicio) Modifier.size(32.dp) else Modifier
                                    )
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                unselectedIconColor = AzulTitulo,
                                selectedIconColor = AzulOscuro,
                                indicatorColor = AzulClaro
                            )
                        )
                    }
                }
            }
        },
        content = content
    )
}
