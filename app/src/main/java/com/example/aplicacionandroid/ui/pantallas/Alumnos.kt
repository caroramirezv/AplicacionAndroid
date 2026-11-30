package com.example.aplicacionandroid.ui.pantallas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.aplicacionandroid.model.Alumno
import com.example.aplicacionandroid.ui.componentes.AvatarIniciales
import com.example.aplicacionandroid.ui.componentes.CursosDisponibles
import com.example.aplicacionandroid.ui.componentes.TituloPantalla
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaControl
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

/** Perfiles de alumnos: el psicólogo los registra, modifica y elimina. */
@Composable
fun Alumnos(vm: ApplicationViewModel, onAbrirPerfil: (Int) -> Unit) {
    val contexto = LocalContext.current
    val alumnos = vm.alumnos
    val aplicaciones = vm.aplicaciones

    var busqueda by rememberSaveable { mutableStateOf("") }
    var dialogo by remember { mutableStateOf(false) }
    var enEdicion by remember { mutableStateOf<Alumno?>(null) }
    var aEliminar by remember { mutableStateOf<Alumno?>(null) }

    val filtrados = alumnos.filter {
        busqueda.isBlank() ||
            it.nombre.contains(busqueda, ignoreCase = true) ||
            it.identificador.contains(busqueda, ignoreCase = true) ||
            it.curso.contains(busqueda, ignoreCase = true)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(FondoPantalla)
    ) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                TituloPantalla("Alumnos")
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar por nombre, ID o curso") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (filtrados.isEmpty()) {
                Text(
                    if (alumnos.isEmpty()) "Aún no hay alumnos. Registra el primero con el botón +."
                    else "Sin resultados para la búsqueda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario,
                    modifier = Modifier.padding(24.dp)
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtrados, key = { it.id }) { alumno ->
                    val cantidad = aplicaciones.count { it.alumnoId == alumno.id }
                    ElevatedCard(
                        onClick = { onAbrirPerfil(alumno.id) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = FormaTarjeta
                    ) {
                        Row(
                            Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvatarIniciales(alumno.iniciales)
                            Column(Modifier.weight(1f)) {
                                Text(alumno.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "ID ${alumno.identificador} · ${alumno.curso}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextoSecundario
                                )
                                Text(
                                    if (cantidad == 1) "1 evaluación asignada" else "$cantidad evaluaciones asignadas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoSecundario
                                )
                            }
                            IconButton(onClick = {
                                enEdicion = alumno
                                dialogo = true
                            }) { Icon(Icons.Default.Edit, contentDescription = "Editar alumno") }
                            IconButton(onClick = { aEliminar = alumno }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar alumno", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                enEdicion = null
                dialogo = true
            },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Nuevo alumno") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }

    if (dialogo) {
        DialogoAlumno(vm = vm, inicial = enEdicion, onCerrar = { dialogo = false })
    }

    aEliminar?.let { alumno ->
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("¿Eliminar a ${alumno.nombre}?") },
            text = { Text("Solo es posible si no tiene evaluaciones asignadas.") },
            confirmButton = {
                TextButton(onClick = {
                    aEliminar = null
                    vm.eliminarAlumno(alumno.id) { mensaje ->
                        Toast.makeText(contexto, mensaje ?: "Alumno eliminado", Toast.LENGTH_LONG).show()
                    }
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { aEliminar = null }) { Text("Cancelar") } }
        )
    }
}

/** Formulario para crear ([inicial] nulo) o modificar el perfil de un alumno. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoAlumno(vm: ApplicationViewModel, inicial: Alumno?, onCerrar: () -> Unit) {
    val contexto = LocalContext.current
    var identificador by remember { mutableStateOf(inicial?.identificador ?: "") }
    var nombre by remember { mutableStateOf(inicial?.nombre ?: "") }
    var curso by remember { mutableStateOf(inicial?.curso ?: "") }
    var expandido by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!guardando) onCerrar() },
        title = { Text(if (inicial == null) "Nuevo alumno" else "Editar alumno") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Usa datos ficticios. El alumno ingresará con su ID y el código que se le asigne.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = identificador,
                    onValueChange = { identificador = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' }.take(20) },
                    label = { Text("ID de estudiante (ej: EST-001)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Next),
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = expandido,
                    onExpandedChange = { expandido = !expandido },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = curso,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Curso") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                        shape = FormaControl,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                        CursosDisponibles.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = {
                                    curso = opcion
                                    expandido = false
                                }
                            )
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !guardando,
                onClick = {
                    when {
                        nombre.isBlank() -> error = "Ingresa el nombre"
                        identificador.isBlank() -> error = "Ingresa el ID de estudiante"
                        curso.isBlank() -> error = "Selecciona el curso"
                        else -> {
                            error = null
                            guardando = true
                            vm.guardarAlumno(inicial?.id, identificador, nombre, curso) { mensaje ->
                                guardando = false
                                if (mensaje == null) {
                                    Toast.makeText(contexto, "Alumno guardado", Toast.LENGTH_SHORT).show()
                                    onCerrar()
                                } else {
                                    error = mensaje
                                }
                            }
                        }
                    }
                }
            ) { Text(if (guardando) "Guardando..." else "Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar, enabled = !guardando) { Text("Cancelar") } }
    )
}
