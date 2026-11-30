package com.example.aplicacionandroid.ui.navegacion

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.aplicacionandroid.data.remote.Sesion
import com.example.aplicacionandroid.ui.pantallas.AccesoEstudiante
import com.example.aplicacionandroid.ui.pantallas.Ajustes
import com.example.aplicacionandroid.ui.pantallas.Alumnos
import com.example.aplicacionandroid.ui.pantallas.CuestionarioEstudiante
import com.example.aplicacionandroid.ui.pantallas.DetalleAplicacion
import com.example.aplicacionandroid.ui.pantallas.EditorInstrumento
import com.example.aplicacionandroid.ui.pantallas.FinEstudiante
import com.example.aplicacionandroid.ui.pantallas.Historial
import com.example.aplicacionandroid.ui.pantallas.Inicio
import com.example.aplicacionandroid.ui.pantallas.InicioEstudiante
import com.example.aplicacionandroid.ui.pantallas.Instrumentos
import com.example.aplicacionandroid.ui.pantallas.LoginScreen
import com.example.aplicacionandroid.ui.pantallas.NuevaAplicacion
import com.example.aplicacionandroid.ui.pantallas.PerfilAlumno
import com.example.aplicacionandroid.ui.pantallas.PerfilPsicologo
import com.example.aplicacionandroid.ui.pantallas.Resultados
import com.example.aplicacionandroid.viewModel.ApplicationViewModel
import com.example.aplicacionandroid.viewModel.EstudianteViewModel
import com.example.aplicacionandroid.viewModel.LoginViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    padding: PaddingValues,
    vm: ApplicationViewModel,
    login: LoginViewModel,
    estudiante: EstudianteViewModel
) {
    fun volverAlLogin() {
        navController.navigate(Ruta.Login.ruta) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    fun cerrarSesionPsicologo() {
        vm.cerrarSesion()
        login.limpiar()
        volverAlLogin()
    }

    // --- Guarda de sesión -------------------------------------------------------------------
    // Cualquier pantalla del psicólogo exige sesión activa. Si la sesión se pierde (token vencido
    // que no se pudo renovar, proceso reiniciado por el sistema, etc.) se vuelve al login.
    val sesionActiva by Sesion.activa.collectAsState()
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route
    LaunchedEffect(sesionActiva, rutaActual) {
        if (!sesionActiva && rutaActual in Ruta.rutasPsicologo) volverAlLogin()
    }

    var confirmarSalida by remember { mutableStateOf(false) }

    @Composable
    fun SoloPsicologo(contenido: @Composable () -> Unit) {
        if (sesionActiva) contenido()
    }

    NavHost(
        navController = navController,
        startDestination = Ruta.Login.ruta,
        modifier = Modifier.padding(padding),
        enterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
        exitTransition = { slideOutHorizontally { -it / 4 } + fadeOut() },
        popEnterTransition = { slideInHorizontally { -it / 4 } + fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 4 } + fadeOut() }
    ) {
        composable(Ruta.Login.ruta) {
            LoginScreen(
                viewModel = login,
                onLoginSuccess = { psicologo ->
                    vm.iniciarSesion(psicologo)
                    navController.navigate(Ruta.Inicio.ruta) {
                        popUpTo(Ruta.Login.ruta) { inclusive = true }
                    }
                },
                onAccesoEstudiante = { navController.navigate(Ruta.Estudiante.ruta) }
            )
        }

        // ----------------------------- PERFIL PSICÓLOGO -----------------------------
        composable(Ruta.Inicio.ruta) {
            SoloPsicologo {
                // Atrás en el inicio NO deja la sesión abierta: se pide confirmar y se cierra.
                BackHandler { confirmarSalida = true }
                Inicio(vm = vm, onIr = { destino -> navController.navigate(destino) { launchSingleTop = true } })
            }
        }
        composable(Ruta.Instrumentos.ruta) {
            SoloPsicologo {
                Instrumentos(vm, onEditar = { id -> navController.navigate(Ruta.Editor.conId(id)) })
            }
        }
        composable(
            route = Ruta.Editor.ruta,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entrada ->
            SoloPsicologo {
                val id = entrada.arguments?.getString("id") ?: Ruta.Editor.NUEVO
                EditorInstrumento(
                    vm = vm,
                    idInicial = id,
                    onCreado = { nuevoId ->
                        // reemplaza la pantalla "nuevo" por la del instrumento ya creado
                        navController.navigate(Ruta.Editor.conId(nuevoId)) {
                            popUpTo(Ruta.Editor.ruta) { inclusive = true }
                        }
                    },
                    onVolver = { navController.popBackStack() }
                )
            }
        }
        composable(Ruta.Nueva.ruta) {
            SoloPsicologo {
                NuevaAplicacion(vm, onRegistrarAlumno = { navController.navigate(Ruta.Alumnos.ruta) })
            }
        }
        composable(Ruta.Resultados.ruta) {
            SoloPsicologo {
                Resultados(vm, onAbrirDetalle = { navController.navigate(Ruta.Detalle.conId(it)) })
            }
        }
        composable(Ruta.Historial.ruta) {
            SoloPsicologo {
                Historial(vm, onAbrirDetalle = { navController.navigate(Ruta.Detalle.conId(it)) })
            }
        }
        composable(Ruta.Alumnos.ruta) {
            SoloPsicologo {
                Alumnos(vm, onAbrirPerfil = { navController.navigate(Ruta.PerfilAlumno.conId(it)) })
            }
        }
        composable(
            route = Ruta.PerfilAlumno.ruta,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            SoloPsicologo {
                PerfilAlumno(
                    alumnoId = entrada.arguments?.getInt("id") ?: -1,
                    vm = vm,
                    onAsignar = { navController.navigate(Ruta.Nueva.ruta) { launchSingleTop = true } },
                    onAbrirDetalle = { navController.navigate(Ruta.Detalle.conId(it)) }
                )
            }
        }
        composable(
            route = Ruta.Detalle.ruta,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            SoloPsicologo {
                DetalleAplicacion(id = entrada.arguments?.getInt("id") ?: -1, vm = vm)
            }
        }
        composable(Ruta.Perfil.ruta) {
            SoloPsicologo {
                PerfilPsicologo(vm, onCerrarSesion = { cerrarSesionPsicologo() })
            }
        }
        composable(Ruta.Ajustes.ruta) {
            SoloPsicologo { Ajustes(vm, onCerrarSesion = { cerrarSesionPsicologo() }) }
        }

        // ------------------------------ PERFIL ALUMNO -------------------------------
        composable(Ruta.Estudiante.ruta) {
            AccesoEstudiante(
                vm = estudiante,
                onContinuar = {
                    navController.navigate(Ruta.EstInstrucciones.ruta) {
                        popUpTo(Ruta.Estudiante.ruta) { inclusive = true }
                    }
                },
                onVolverLogin = {
                    estudiante.reiniciar()
                    volverAlLogin()
                }
            )
        }
        composable(Ruta.EstInstrucciones.ruta) {
            // Solo se entra con código validado
            if (estudiante.autenticado) {
                InicioEstudiante(
                    vm = estudiante,
                    onComenzar = {
                        estudiante.comenzar()
                        navController.navigate(Ruta.EstCuestionario.ruta)
                    },
                    onSalir = {
                        estudiante.reiniciar()
                        volverAlLogin()
                    }
                )
            } else {
                LaunchedEffect(Unit) { volverAlLogin() }
            }
        }
        composable(Ruta.EstCuestionario.ruta) {
            if (estudiante.autenticado) {
                CuestionarioEstudiante(
                    vm = estudiante,
                    onFinalizado = {
                        navController.navigate(Ruta.EstFin.ruta) {
                            popUpTo(Ruta.EstCuestionario.ruta) { inclusive = true }
                        }
                    },
                    onSalir = {
                        estudiante.reiniciar()
                        volverAlLogin()
                    }
                )
            } else {
                LaunchedEffect(Unit) { volverAlLogin() }
            }
        }
        composable(Ruta.EstFin.ruta) {
            // La pantalla final solo existe si el servidor confirmó el envío
            if (estudiante.terminado) {
                FinEstudiante(onSalir = {
                    estudiante.reiniciar()
                    volverAlLogin()
                })
            } else {
                LaunchedEffect(Unit) { volverAlLogin() }
            }
        }
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Al salir del panel se cerrará tu sesión de psicólogo.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarSalida = false
                    cerrarSesionPsicologo()
                }) { Text("Cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") }
            }
        )
    }
}
