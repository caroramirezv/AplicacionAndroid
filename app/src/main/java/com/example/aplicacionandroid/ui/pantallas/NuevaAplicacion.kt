package com.example.aplicacionandroid.ui.pantallas

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplicacionandroid.ui.componentes.AvatarIniciales
import com.example.aplicacionandroid.ui.componentes.IconoCircular
import com.example.aplicacionandroid.ui.componentes.TituloPantalla
import com.example.aplicacionandroid.ui.componentes.copiarCodigo
import com.example.aplicacionandroid.ui.theme.AzulTitulo
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaControl
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.PaletaAzul
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaAplicacion(vm: ApplicationViewModel, onRegistrarAlumno: () -> Unit) {
    val contexto = LocalContext.current
    val aplicaciones = vm.aplicaciones
    val instrumentos = vm.instrumentos
    val alumnos = vm.alumnos

    var alumnoId by rememberSaveable { mutableStateOf<Int?>(null) }
    var textoBusquedaAlumno by rememberSaveable { mutableStateOf("") }
    var expandidoAlumno by remember { mutableStateOf(false) }

    var instrumentoId by rememberSaveable { mutableStateOf<String?>(null) }
    var creadaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }

    LaunchedEffect(vm.alumnoPreseleccionado) {
        vm.alumnoPreseleccionado?.let {
            alumnoId = it
            creadaId = null
            vm.alumnoPreseleccionado = null
        }
    }

    val creada = aplicaciones.firstOrNull { it.id == creadaId }
    val alumnoElegido = alumnos.firstOrNull { it.id == alumnoId }
    val alumnosFiltrados = alumnos.filter {
        textoBusquedaAlumno.isBlank() ||
                it.nombre.contains(textoBusquedaAlumno, ignoreCase = true) ||
                it.identificador.contains(textoBusquedaAlumno, ignoreCase = true) ||
                it.curso.contains(textoBusquedaAlumno, ignoreCase = true)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(FondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TituloPantalla(if (creada != null) "¡Evaluación lista!" else "Nueva aplicación")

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
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconoCircular(Icons.Default.CheckCircle, 64.dp)
                    Text(
                        nombreInstrumento,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = AzulTitulo,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "${creada.etiquetaAlumno} · ${creada.estudiante.curso}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(4.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = FormaTarjeta,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "ID Estudiante: ${creada.estudiante.idEstudiante}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TextoSecundario
                            )
                            Text(
                                creada.codigo,
                                style = MaterialTheme.typography.displayMedium,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 4.sp,
                                color = AzulTitulo
                            )
                            Text(
                                "Vigente por 2 horas",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextoSecundario
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { copiarCodigo(contexto, creada.codigo) },
                            shape = FormaControl,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text("Copiar", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                val mensaje = "Hola, ingresa a MPAZ PsicoEvalúa ($nombreInstrumento) con:\n• ID: ${creada.estudiante.idEstudiante}\n• Código: ${creada.codigo}"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, mensaje)
                                }
                                contexto.startActivity(Intent.createChooser(intent, "Compartir acceso"))
                            },
                            shape = FormaControl,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text("Compartir", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    creadaId = null
                    alumnoId = null
                    textoBusquedaAlumno = ""
                    instrumentoId = null
                },
                shape = FormaControl,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("Asignar otra evaluación", fontWeight = FontWeight.SemiBold) }
        } else {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = FormaTarjeta) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "1. ¿A quién evaluarás?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AzulTitulo
                    )

                    if (alumnos.isEmpty()) {
                        Text(
                            "Todavía no hay alumnos registrados. Crea primero el perfil del estudiante.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoSecundario
                        )
                        OutlinedButton(onClick = onRegistrarAlumno, shape = FormaControl) {
                            Text("Registrar primer alumno")
                        }
                    } else if (alumnoElegido != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PaletaAzul.fondo),
                            shape = FormaControl,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AvatarIniciales(alumnoElegido.iniciales, tamano = 42.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        alumnoElegido.nombre,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AzulTitulo
                                    )
                                    Text(
                                        "ID ${alumnoElegido.identificador} · ${alumnoElegido.curso}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextoSecundario
                                    )
                                }
                                IconButton(onClick = {
                                    alumnoId = null
                                    textoBusquedaAlumno = ""
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Cambiar alumno")
                                }
                            }
                        }
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = expandidoAlumno,
                            onExpandedChange = { expandidoAlumno = !expandidoAlumno },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = textoBusquedaAlumno,
                                onValueChange = {
                                    textoBusquedaAlumno = it
                                    expandidoAlumno = true
                                },
                                label = { Text("Busca por nombre, curso o ID") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = FormaControl,
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandidoAlumno && alumnosFiltrados.isNotEmpty(),
                                onDismissRequest = { expandidoAlumno = false }
                            ) {
                                alumnosFiltrados.forEach { alumno ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(alumno.nombre, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    "ID ${alumno.identificador} · ${alumno.curso}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextoSecundario
                                                )
                                            }
                                        },
                                        onClick = {
                                            alumnoId = alumno.id
                                            textoBusquedaAlumno = ""
                                            expandidoAlumno = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = FormaTarjeta) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "2. Elige el instrumento",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AzulTitulo
                    )

                    if (instrumentos.isEmpty()) {
                        Text(
                            "No hay materiales creados todavía.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoSecundario
                        )
                    }

                    instrumentos.forEach { inst ->
                        val habilitado = inst.asignable
                        val seleccionado = instrumentoId == inst.id
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = FormaControl,
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    seleccionado -> PaletaAzul.fondo
                                    habilitado -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                }
                            ),
                            border = if (seleccionado) BorderStroke(2.dp, AzulTitulo) else null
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
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RadioButton(selected = seleccionado, onClick = null, enabled = habilitado)
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        inst.nombre,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                                        color = if (habilitado) MaterialTheme.colorScheme.onSurface else TextoSecundario
                                    )
                                    Text(
                                        if (habilitado) "${inst.preguntas.size} preguntas · ~${inst.minutosEstimados} min"
                                        else if (inst.preguntas.isEmpty()) "No disponible (sin preguntas)"
                                        else "No disponible (${inst.estado.etiqueta})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextoSecundario
                                    )
                                }
                            }
                        }
                    }
                }
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = {
                    val alumno = alumnoId
                    val instrumento = instrumentoId
                    if (alumno != null && instrumento != null) {
                        enviando = true
                        error = null
                        vm.crearAplicacion(alumno, instrumento) { nueva, mensaje ->
                            enviando = false
                            if (nueva == null) {
                                error = mensaje ?: "No se pudo crear la aplicación"
                            } else {
                                creadaId = nueva.id
                            }
                        }
                    }
                },
                enabled = alumnoId != null && instrumentoId != null && !enviando,
                shape = FormaControl,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (enviando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        "Generar código de acceso",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}