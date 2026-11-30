package com.example.aplicacionandroid.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.aplicacionandroid.ui.componentes.IconoCircular
import com.example.aplicacionandroid.ui.componentes.TituloPantalla
import com.example.aplicacionandroid.ui.componentes.copiarCodigo
import com.example.aplicacionandroid.ui.theme.AzulTitulo
import com.example.aplicacionandroid.ui.theme.FormaControl
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.PaletaAzul
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

/** El psicólogo asigna un instrumento a un alumno registrado; el sistema genera el código de acceso. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaAplicacion(vm: ApplicationViewModel, onRegistrarAlumno: () -> Unit) {
    var expandidoAlumno by remember { mutableStateOf(false) }

    val contexto = LocalContext.current
    val aplicaciones = vm.aplicaciones
    val instrumentos = vm.instrumentos
    val alumnos = vm.alumnos

    var alumnoId by rememberSaveable { mutableStateOf<Int?>(null) }
    var instrumentoId by rememberSaveable { mutableStateOf<String?>(null) }
    var creadaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }

    // Si se llegó desde el perfil de un alumno, queda elegido
    LaunchedEffect(vm.alumnoPreseleccionado) {
        vm.alumnoPreseleccionado?.let {
            alumnoId = it
            creadaId = null
            vm.alumnoPreseleccionado = null
        }
    }

    val creada = aplicaciones.firstOrNull { it.id == creadaId }
    val alumnoElegido = alumnos.firstOrNull { it.id == alumnoId }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TituloPantalla(if (creada != null) "Aplicación creada" else "Asignar evaluación")

        if (creada != null) {
            val nombreInstrumento = instrumentos.firstOrNull { it.id == creada.instrumentoId }?.nombre ?: creada.instrumentoId
            ElevatedCard(
                Modifier.fillMaxWidth(),
                shape = FormaTarjeta,
                colors = CardDefaults.elevatedCardColors(containerColor = PaletaAzul.fondo)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconoCircular(Icons.Default.CheckCircle, 64.dp)
                    Text(
                        "$nombreInstrumento\n${creada.etiquetaAlumno} · ID ${creada.estudiante.idEstudiante} · ${creada.estudiante.curso}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Código de acceso (vigente por 2 horas)",
                        style = MaterialTheme.typography.labelLarge,
                        color = AzulTitulo
                    )
                    Text(
                        creada.codigo,
                        style = MaterialTheme.typography.displayMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AzulTitulo
                    )
                    Text(
                        "El alumno debe ingresar con su ID (${creada.estudiante.idEstudiante}) y este código.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { copiarCodigo(contexto, creada.codigo) },
                        shape = FormaControl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Text("  Copiar código", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    creadaId = null
                    alumnoId = null
                    instrumentoId = null
                },
                shape = FormaControl,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("Crear otra aplicación", fontWeight = FontWeight.SemiBold) }
        } else {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Alumno", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    if (alumnos.isEmpty()) {
                        Text(
                            "Todavía no hay alumnos registrados. Primero crea el perfil del alumno.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoSecundario
                        )
                        OutlinedButton(onClick = onRegistrarAlumno, shape = FormaControl) { Text("Registrar alumno") }
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = expandidoAlumno,
                            onExpandedChange = { expandidoAlumno = !expandidoAlumno },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = alumnoElegido?.let { "${it.nombre} · ${it.identificador}" } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Selecciona el alumno") },
                                supportingText = { if (alumnoElegido != null) Text(alumnoElegido.curso) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandidoAlumno) },
                                shape = FormaControl,
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandidoAlumno,
                                onDismissRequest = { expandidoAlumno = false }
                            ) {
                                alumnos.forEach { alumno ->
                                    DropdownMenuItem(
                                        text = { Text("${alumno.nombre} · ${alumno.identificador} · ${alumno.curso}") },
                                        onClick = {
                                            alumnoId = alumno.id
                                            expandidoAlumno = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Text("Instrumento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    instrumentos.forEach { inst ->
                        val habilitado = inst.asignable
                        val seleccionado = instrumentoId == inst.id
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = FormaControl,
                            colors = CardDefaults.cardColors(
                                containerColor = if (seleccionado) PaletaAzul.fondo
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = seleccionado,
                                        enabled = habilitado,
                                        role = Role.RadioButton,
                                        onClick = { instrumentoId = inst.id }
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RadioButton(selected = seleccionado, onClick = null, enabled = habilitado)
                                Column {
                                    Text(inst.nombre, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        if (habilitado) "${inst.preguntas.size} preguntas · ${inst.minutosEstimados} min"
                                        else if (inst.preguntas.isEmpty()) "Sin preguntas todavía"
                                        else inst.estado.etiqueta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                    Button(
                        onClick = {
                            val alumno = alumnoId
                            val instrumento = instrumentoId
                            when {
                                alumno == null -> error = "Selecciona un alumno"
                                instrumento == null -> error = "Selecciona un instrumento"
                                else -> {
                                    enviando = true
                                    error = null
                                    vm.crearAplicacion(alumno, instrumento) { nueva, mensaje ->
                                        enviando = false
                                        if (nueva == null) {
                                            error = mensaje ?: "No se pudo crear la aplicación con ese instrumento"
                                        } else {
                                            creadaId = nueva.id
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !enviando,
                        shape = FormaControl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (enviando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Asignar y generar código", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
