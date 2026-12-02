package com.example.aplicacionandroid.ui.navegacion

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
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
            launchSingleTop = true
        }
    }

    fun cerrarSesionPsicologo() {
        vm.cerrarSesion()
        login.limpiar()
        volverAlLogin()
    }

    fun navegarDesdeInicio(destino: String) {
        val esPestanaPrincipal = Ruta.barra.any { it.ruta == destino }
        navController.navigate(destino) {
            if (esPestanaPrincipal) {
                popUpTo(Ruta.Inicio.ruta) {
                    inclusive = false
                    saveState = true
                }
                restoreState = true
            }
            launchSingleTop = true
        }
    }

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
        enterTransition = { slideInHorizontally { it / 5 } + fadeIn() },
        exitTransition = { slideOutHorizontally { -it / 5 } + fadeOut() },
        popEnterTransition = { slideInHorizontally { -it / 5 } + fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 5 } + fadeOut() }
    ) {
        composable(Ruta.Login.ruta) {
            LoginScreen(
                viewModel = login,
                onLoginSuccess = { psicologo ->
                    vm.iniciarSesion(psicologo)
                    navController.navigate(Ruta.Inicio.ruta) {
                        popUpTo(Ruta.Login.ruta) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onAccesoEstudiante = {
                    estudiante.reiniciar()
                    navController.navigate(Ruta.Estudiante.ruta) {
                        popUpTo(Ruta.Login.ruta) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Ruta.Inicio.ruta) {
            SoloPsicologo {
                BackHandler { confirmarSalida = true }
                Inicio(vm = vm, onIr = ::navegarDesdeInicio)
            }
        }
        composable(Ruta.Instrumentos.ruta) {
            SoloPsicologo {
                Instrumentos(vm, onEditar = { id ->
                    navController.navigate(Ruta.Editor.conId(id)) { launchSingleTop = true }
                })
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
                NuevaAplicacion(vm, onRegistrarAlumno = {
                    navController.navigate(Ruta.Alumnos.ruta) { launchSingleTop = true }
                })
            }
        }
        composable(Ruta.Resultados.ruta) {
            SoloPsicologo {
                Resultados(vm, onAbrirDetalle = {
                    navController.navigate(Ruta.Detalle.conId(it)) { launchSingleTop = true }
                })
            }
        }
        composable(Ruta.Historial.ruta) {
            SoloPsicologo {
                Historial(vm, onAbrirDetalle = {
                    navController.navigate(Ruta.Detalle.conId(it)) { launchSingleTop = true }
                })
            }
        }
        composable(Ruta.Alumnos.ruta) {
            SoloPsicologo {
                Alumnos(vm, onAbrirPerfil = {
                    navController.navigate(Ruta.PerfilAlumno.conId(it)) { launchSingleTop = true }
                })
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
                    onAbrirDetalle = {
                        navController.navigate(Ruta.Detalle.conId(it)) { launchSingleTop = true }
                    }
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
            if (estudiante.autenticado) {
                InicioEstudiante(
                    vm = estudiante,
                    onComenzar = {
                        estudiante.comenzar()
                        navController.navigate(Ruta.EstCuestionario.ruta) { launchSingleTop = true }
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
            title = { Text("¿Cerrar sesión?", fontWeight = FontWeight.Bold) },
            text = { Text("Si sales ahora tendrás que volver a ingresar tu correo y contraseña.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarSalida = false
                        cerrarSesionPsicologo()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Cerrar sesión", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalida = false }) { Text("Quedarme") }
            }
        )
    }
}