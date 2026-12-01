package com.example.aplicacionandroid.ui.componentes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.aplicacionandroid.ui.navegacion.Ruta
import com.example.aplicacionandroid.ui.theme.AzulClaro
import com.example.aplicacionandroid.ui.theme.AzulOscuro
import com.example.aplicacionandroid.ui.theme.AzulTitulo
import com.example.aplicacionandroid.ui.theme.FondoPantalla

private fun tituloDe(ruta: String?): String = when (ruta) {
    Ruta.Inicio.ruta -> "MPAZ PsicoEvalúa"
    Ruta.Nueva.ruta -> "Asignar evaluación"
    Ruta.Instrumentos.ruta -> "Materiales"
    Ruta.Resultados.ruta -> "Resultados"
    Ruta.Historial.ruta -> "Historial"
    Ruta.Ajustes.ruta -> "Ajustes"
    Ruta.Perfil.ruta -> "Mi perfil"
    Ruta.Alumnos.ruta -> "Alumnos"
    Ruta.PerfilAlumno.ruta -> "Ficha del alumno"
    Ruta.Editor.ruta -> "Editor de material"
    Ruta.Detalle.ruta -> "Detalle de aplicación"
    Ruta.Estudiante.ruta -> "Acceso estudiante"
    Ruta.EstInstrucciones.ruta -> "Instrucciones"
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
    val enAccesoEstudiante = actual == Ruta.Estudiante.ruta
    val enPerfilEstudiante = actual == Ruta.EstInstrucciones.ruta
    val mostrarTopBar = esPestana || esSecundariaPsicologo || enAccesoEstudiante || enPerfilEstudiante
    val mostrarBottomBar = esPestana || esSecundariaPsicologo
    val pestanaPadre = Ruta.pestanaPadre(actual)

    Scaffold(
        containerColor = FondoPantalla,
        topBar = {
            if (mostrarTopBar) {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = AzulTitulo,
                        navigationIconContentColor = AzulTitulo,
                        actionIconContentColor = AzulTitulo
                    ),
                    title = {
                        Text(
                            text = tituloDe(actual),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        if (esSecundariaPsicologo || enAccesoEstudiante) {
                            IconButton(onClick = onAtras) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver atrás"
                                )
                            }
                        }
                    },
                    actions = {
                        if (esPestana || esSecundariaPsicologo) {
                            val enPerfil = actual == Ruta.Perfil.ruta
                            val enAjustes = actual == Ruta.Ajustes.ruta

                            IconButton(onClick = {
                                if (!enPerfil) {
                                    navController.navigate(Ruta.Perfil.ruta) { launchSingleTop = true }
                                }
                            }) {
                                Icon(
                                    imageVector = if (enPerfil) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle,
                                    contentDescription = "Mi perfil",
                                    tint = if (enPerfil) AzulOscuro else AzulTitulo
                                )
                            }
                            IconButton(onClick = {
                                if (!enAjustes) {
                                    navController.navigate(Ruta.Ajustes.ruta) { launchSingleTop = true }
                                }
                            }) {
                                Icon(
                                    imageVector = if (enAjustes) Icons.Filled.Settings else Icons.Outlined.Settings,
                                    contentDescription = "Ajustes",
                                    tint = if (enAjustes) AzulOscuro else AzulTitulo
                                )
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (mostrarBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 6.dp
                ) {
                    Ruta.barra.forEach { item ->
                        val seleccionado = actual == item.ruta || pestanaPadre == item
                        NavigationBarItem(
                            selected = seleccionado,
                            alwaysShowLabel = true,
                            onClick = {
                                if (actual == item.ruta) return@NavigationBarItem
                                if (item == Ruta.Inicio) {
                                    val volvio = navController.popBackStack(Ruta.Inicio.ruta, inclusive = false)
                                    if (!volvio) {
                                        navController.navigate(Ruta.Inicio.ruta) { launchSingleTop = true }
                                    }
                                } else {
                                    navController.navigate(item.ruta) {
                                        popUpTo(Ruta.Inicio.ruta) {
                                            inclusive = false
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                item.icono?.let {
                                    Icon(
                                        imageVector = it,
                                        contentDescription = item.titulo,
                                        modifier = Modifier.size(if (item == Ruta.Inicio) 26.dp else 24.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.titulo,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AzulOscuro,
                                selectedTextColor = AzulOscuro,
                                unselectedIconColor = AzulTitulo.copy(alpha = 0.75f),
                                unselectedTextColor = AzulTitulo.copy(alpha = 0.75f),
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