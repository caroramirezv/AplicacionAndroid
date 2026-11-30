package com.example.aplicacionandroid.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aplicacionandroid.model.Analisis
import com.example.aplicacionandroid.ui.componentes.AvatarIniciales
import com.example.aplicacionandroid.ui.componentes.EtiquetaEstado
import com.example.aplicacionandroid.ui.componentes.formatearFecha
import com.example.aplicacionandroid.ui.theme.AzulTitulo
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaControl
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.PaletaAzul
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

/** Perfil de un alumno visto por el psicólogo: sus datos y todas sus evaluaciones. */
@Composable
fun PerfilAlumno(
    alumnoId: Int,
    vm: ApplicationViewModel,
    onAsignar: () -> Unit,
    onAbrirDetalle: (Int) -> Unit
) {
    val alumnos = vm.alumnos
    val aplicaciones = vm.aplicaciones
    val instrumentos = vm.instrumentos
    var editando by remember { mutableStateOf(false) }

    LaunchedEffect(alumnoId) { vm.recargarAplicaciones() }

    val alumno = alumnos.firstOrNull { it.id == alumnoId }
    if (alumno == null) {
        Text("El alumno no existe.", Modifier.padding(16.dp))
        return
    }
    val suyas = aplicaciones.filter { it.alumnoId == alumno.id }
    val resumen = Analisis.resumen(suyas, instrumentos)

    Column(
        Modifier
            .fillMaxSize()
            .background(FondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AvatarIniciales(alumno.iniciales, tamano = 80.dp)
                Text(alumno.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AzulTitulo)
                Text("ID ${alumno.identificador}", style = MaterialTheme.typography.bodyLarge, color = TextoSecundario)
                Text(alumno.curso, style = MaterialTheme.typography.bodyLarge, color = TextoSecundario)
                OutlinedButton(onClick = { editando = true }, shape = FormaControl) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Text("  Editar datos")
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Cifra("Evaluaciones", resumen.total.toString(), Modifier.weight(1f))
            Cifra("Terminadas", resumen.terminadas.toString(), Modifier.weight(1f))
            Cifra("Promedio", resumen.promedio?.let { "${it.toInt()}%" } ?: "—", Modifier.weight(1f))
        }

        Button(
            onClick = {
                vm.alumnoPreseleccionado = alumno.id
                onAsignar()
            },
            shape = FormaControl,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Default.AddCircle, contentDescription = null)
            Text("  Asignar nueva evaluación", fontWeight = FontWeight.SemiBold)
        }

        Text("Evaluaciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextoSecundario)
        if (suyas.isEmpty()) {
            Text("Este alumno aún no tiene evaluaciones.", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
        }
        suyas.forEach { app ->
            val inst = instrumentos.firstOrNull { it.id == app.instrumentoId }
            val porcentaje = Analisis.porcentaje(app, inst)
            ElevatedCard(onClick = { onAbrirDetalle(app.id) }, modifier = Modifier.fillMaxWidth(), shape = FormaTarjeta) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            inst?.nombre ?: app.instrumentoId,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        EtiquetaEstado(app.estado)
                    }
                    Text("Asignada: ${formatearFecha(app.fechaCreacion)}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    if (porcentaje != null) {
                        Text(
                            "Puntaje: ${app.puntaje} (${porcentaje.toInt()}% del máximo)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    if (editando) {
        DialogoAlumno(vm = vm, inicial = alumno, onCerrar = { editando = false })
    }
}

@Composable
internal fun Cifra(titulo: String, valor: String, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier, shape = FormaTarjeta) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(titulo, style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
        }
    }
}
