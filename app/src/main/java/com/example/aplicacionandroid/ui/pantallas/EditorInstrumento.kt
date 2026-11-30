package com.example.aplicacionandroid.ui.pantallas

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.aplicacionandroid.model.BorradorInstrumento
import com.example.aplicacionandroid.model.EstadoInstrumento
import com.example.aplicacionandroid.model.Pregunta
import com.example.aplicacionandroid.model.TipoInstrumento
import com.example.aplicacionandroid.ui.navegacion.Ruta
import com.example.aplicacionandroid.ui.theme.AzulTitulo
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaControl
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

/**
 * Crear o modificar un material de evaluación (instrumento) y sus preguntas.
 * [idInicial] = [Ruta.Editor.NUEVO] para crear uno nuevo.
 */
@Composable
fun EditorInstrumento(
    vm: ApplicationViewModel,
    idInicial: String,
    onCreado: (String) -> Unit,
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current
    val instrumentos = vm.instrumentos
    val esNuevo = idInicial == Ruta.Editor.NUEVO
    val existente = instrumentos.firstOrNull { it.id == idInicial }

    var nombre by rememberSaveable(idInicial) { mutableStateOf(existente?.nombre ?: "") }
    var tipo by rememberSaveable(idInicial) {
        mutableStateOf((existente?.tipo ?: TipoInstrumento.CUESTIONARIO_EDUCATIVO).name)
    }
    var descripcion by rememberSaveable(idInicial) { mutableStateOf(existente?.descripcion ?: "") }
    var rangoEdad by rememberSaveable(idInicial) { mutableStateOf(existente?.rangoEdad ?: "") }
    var instrucciones by rememberSaveable(idInicial) { mutableStateOf(existente?.instrucciones ?: "") }
    var minutos by rememberSaveable(idInicial) { mutableStateOf((existente?.minutosEstimados ?: 5).toString()) }
    var estado by rememberSaveable(idInicial) {
        mutableStateOf((existente?.estado ?: EstadoInstrumento.DISPONIBLE).name)
    }
    var calculaPuntaje by rememberSaveable(idInicial) { mutableStateOf(existente?.calculaPuntaje ?: true) }
    var inicializado by rememberSaveable(idInicial) { mutableStateOf(esNuevo || existente != null) }

    // Si el catálogo llega después de abrir la pantalla, se rellenan los campos una sola vez.
    LaunchedEffect(existente?.id) {
        if (!inicializado && existente != null) {
            nombre = existente.nombre
            tipo = existente.tipo.name
            descripcion = existente.descripcion
            rangoEdad = existente.rangoEdad
            instrucciones = existente.instrucciones
            minutos = existente.minutosEstimados.toString()
            estado = existente.estado.name
            calculaPuntaje = existente.calculaPuntaje
            inicializado = true
        }
    }

    var errorForm by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

    var dialogoPregunta by remember { mutableStateOf(false) }
    var preguntaEnEdicion by remember { mutableStateOf<Pregunta?>(null) }
    var preguntaAEliminar by remember { mutableStateOf<Pregunta?>(null) }
    var errorPregunta by remember { mutableStateOf<String?>(null) }
    var guardandoPregunta by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }

    fun guardar() {
        val minutosInt = minutos.trim().toIntOrNull()
        when {
            nombre.isBlank() -> errorForm = "El nombre es obligatorio"
            minutosInt == null || minutosInt < 0 || minutosInt > 300 ->
                errorForm = "Los minutos estimados deben ser un número entre 0 y 300"
            else -> {
                errorForm = null
                guardando = true
                val borrador = BorradorInstrumento(
                    id = if (esNuevo) null else idInicial,
                    nombre = nombre,
                    tipo = TipoInstrumento.valueOf(tipo),
                    descripcion = descripcion,
                    rangoEdad = rangoEdad,
                    instrucciones = instrucciones,
                    minutos = minutosInt,
                    estado = EstadoInstrumento.valueOf(estado),
                    calculaPuntaje = calculaPuntaje
                )
                vm.guardarInstrumento(borrador) { id, mensaje ->
                    guardando = false
                    if (mensaje != null || id == null) {
                        errorForm = mensaje ?: "No se pudo guardar el instrumento"
                    } else if (esNuevo) {
                        Toast.makeText(contexto, "Instrumento creado. Ahora agrega sus preguntas.", Toast.LENGTH_LONG).show()
                        onCreado(id)
                    } else {
                        Toast.makeText(contexto, "Cambios guardados", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!esNuevo && existente == null) {
            if (vm.cargando) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            } else {
                Text("El instrumento no existe o aún no se carga.", color = TextoSecundario)
                OutlinedButton(onClick = { vm.recargar() }) { Text("Reintentar") }
            }
            return@Column
        }

        Text(
            if (esNuevo) "Nuevo material" else "Editar material",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = AzulTitulo
        )

        // ---------------- Datos generales ----------------
        ElevatedCard(Modifier.fillMaxWidth(), shape = FormaTarjeta) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Datos del instrumento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    minLines = 2,
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rangoEdad,
                    onValueChange = { rangoEdad = it },
                    label = { Text("Dirigido a (ej: 3.º a 8.º básico)") },
                    singleLine = true,
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = instrucciones,
                    onValueChange = { instrucciones = it },
                    label = { Text("Instrucciones para el alumno") },
                    minLines = 3,
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = minutos,
                    onValueChange = { minutos = it.filter(Char::isDigit).take(3) },
                    label = { Text("Minutos estimados") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Tipo", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                TipoInstrumento.entries.forEach { t ->
                    OpcionRadio(t.etiqueta, tipo == t.name) { tipo = t.name }
                }

                Text("Estado", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                EstadoInstrumento.entries.forEach { e ->
                    OpcionRadio(e.etiqueta, estado == e.name) { estado = e.name }
                }
                Text(
                    "Solo los instrumentos \"Disponibles\" con al menos una pregunta pueden asignarse a un alumno.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Calcular puntaje automáticamente", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Con alternativa correcta suma 1 por acierto; en escalas suma la posición elegida (0, 1, 2…).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario
                        )
                    }
                    Switch(checked = calculaPuntaje, onCheckedChange = { calculaPuntaje = it })
                }

                errorForm?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Button(
                    onClick = { guardar() },
                    enabled = !guardando,
                    shape = FormaControl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        when {
                            guardando -> "Guardando..."
                            esNuevo -> "Crear instrumento"
                            else -> "Guardar cambios"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // ---------------- Preguntas ----------------
        if (existente != null) {
            ElevatedCard(Modifier.fillMaxWidth(), shape = FormaTarjeta) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Preguntas (${existente.preguntas.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(onClick = {
                            errorPregunta = null
                            preguntaEnEdicion = null
                            dialogoPregunta = true
                        }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text(" Agregar")
                        }
                    }

                    if (existente.preguntas.isEmpty()) {
                        Text("Aún no hay preguntas.", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                    }

                    existente.preguntas.forEach { p ->
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = FormaControl,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${p.id}. ${p.texto}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    p.alternativas.forEachIndexed { i, alt ->
                                        val marca = if (p.correcta == i) "✓ " else "• "
                                        Text(
                                            marca + alt,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (p.correcta == i) MaterialTheme.colorScheme.primary else TextoSecundario
                                        )
                                    }
                                }
                                IconButton(onClick = {
                                    errorPregunta = null
                                    preguntaEnEdicion = p
                                    dialogoPregunta = true
                                }) { Icon(Icons.Default.Edit, contentDescription = "Editar pregunta") }
                                IconButton(onClick = { preguntaAEliminar = p }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar pregunta", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { confirmarEliminar = true },
                shape = FormaControl,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("Eliminar instrumento", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold) }
        }
    }

    // ---------------- Diálogos ----------------
    if (dialogoPregunta && existente != null) {
        DialogoPregunta(
            inicial = preguntaEnEdicion,
            guardando = guardandoPregunta,
            errorServidor = errorPregunta,
            onDismiss = { if (!guardandoPregunta) dialogoPregunta = false },
            onGuardar = { texto, alternativas, correcta ->
                guardandoPregunta = true
                errorPregunta = null
                vm.guardarPregunta(existente.id, preguntaEnEdicion?.id, texto, alternativas, correcta) { mensaje ->
                    guardandoPregunta = false
                    if (mensaje == null) {
                        dialogoPregunta = false
                        Toast.makeText(contexto, "Pregunta guardada", Toast.LENGTH_SHORT).show()
                    } else {
                        errorPregunta = mensaje
                    }
                }
            }
        )
    }

    preguntaAEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { preguntaAEliminar = null },
            title = { Text("¿Eliminar pregunta ${p.id}?") },
            text = { Text(p.texto) },
            confirmButton = {
                TextButton(onClick = {
                    preguntaAEliminar = null
                    vm.eliminarPregunta(idInicial, p.id) { mensaje ->
                        Toast.makeText(contexto, mensaje ?: "Pregunta eliminada", Toast.LENGTH_LONG).show()
                    }
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { preguntaAEliminar = null }) { Text("Cancelar") } }
        )
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("¿Eliminar este instrumento?") },
            text = { Text("Se eliminarán también todas sus preguntas. Solo es posible si aún no tiene aplicaciones.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarEliminar = false
                    vm.eliminarInstrumento(idInicial) { mensaje ->
                        if (mensaje == null) {
                            Toast.makeText(contexto, "Instrumento eliminado", Toast.LENGTH_SHORT).show()
                            onVolver()
                        } else {
                            errorForm = mensaje
                        }
                    }
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun OpcionRadio(texto: String, seleccionada: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = seleccionada, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = seleccionada, onClick = null)
        Text(texto, modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp))
    }
}

@Composable
private fun DialogoPregunta(
    inicial: Pregunta?,
    guardando: Boolean,
    errorServidor: String?,
    onDismiss: () -> Unit,
    onGuardar: (texto: String, alternativas: List<String>, correcta: Int?) -> Unit
) {
    var texto by remember { mutableStateOf(inicial?.texto ?: "") }
    val alternativas = remember {
        mutableStateListOf<String>().apply { addAll(inicial?.alternativas ?: listOf("", "")) }
    }
    var correcta by remember { mutableStateOf(inicial?.correcta) }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (inicial == null) "Nueva pregunta" else "Editar pregunta ${inicial.id}") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Enunciado") },
                    minLines = 2,
                    shape = FormaControl,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Alternativas", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                alternativas.forEachIndexed { i, alt ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = correcta == i,
                            onClick = { correcta = if (correcta == i) null else i }
                        )
                        OutlinedTextField(
                            value = alt,
                            onValueChange = { alternativas[i] = it },
                            label = { Text("Alternativa ${i + 1}") },
                            singleLine = true,
                            shape = FormaControl,
                            modifier = Modifier.weight(1f)
                        )
                        if (alternativas.size > 2) {
                            IconButton(onClick = {
                                alternativas.removeAt(i)
                                val c = correcta
                                correcta = when {
                                    c == null -> null
                                    c == i -> null
                                    c > i -> c - 1
                                    else -> c
                                }
                            }) { Icon(Icons.Default.Delete, contentDescription = "Quitar alternativa") }
                        }
                    }
                }
                if (alternativas.size < 8) {
                    TextButton(onClick = { alternativas.add("") }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text(" Agregar alternativa")
                    }
                }
                Text(
                    "Marca el círculo de la alternativa correcta. Si es una escala (sin respuesta correcta), déjalo sin marcar: " +
                        "el puntaje sumará la posición elegida.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
                (errorLocal ?: errorServidor)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !guardando,
                onClick = {
                    when {
                        texto.isBlank() -> errorLocal = "Escribe el enunciado de la pregunta"
                        alternativas.size < 2 -> errorLocal = "Agrega al menos 2 alternativas"
                        alternativas.any { it.isBlank() } -> errorLocal = "Hay alternativas vacías"
                        else -> {
                            errorLocal = null
                            onGuardar(texto, alternativas.toList(), correcta)
                        }
                    }
                }
            ) { Text(if (guardando) "Guardando..." else "Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
