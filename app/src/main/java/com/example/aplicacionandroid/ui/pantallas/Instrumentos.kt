package com.example.aplicacionandroid.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aplicacionandroid.model.EstadoInstrumento
import com.example.aplicacionandroid.model.Instrumento
import com.example.aplicacionandroid.ui.componentes.IconoCircular
import com.example.aplicacionandroid.ui.componentes.TituloPantalla
import com.example.aplicacionandroid.ui.navegacion.Ruta
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.PaletaTarjeta
import com.example.aplicacionandroid.ui.theme.PaletasTarjeta
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

private val iconosInstrumento = listOf(Icons.Default.Extension, Icons.Default.Visibility, Icons.Default.School)

/** Catálogo de materiales. Tocar un instrumento (o el botón +) abre el editor. */
@Composable
fun Instrumentos(vm: ApplicationViewModel, onEditar: (String) -> Unit) {
    val instrumentos = vm.instrumentos

    Box(
        Modifier
            .fillMaxSize()
            .background(FondoPantalla)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TituloPantalla("Materiales")
            Text(
                "Crea y modifica los instrumentos que se aplican a los alumnos. Toca uno para editarlo.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario
            )

            if (instrumentos.isEmpty()) {
                if (vm.cargando) {
                    CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                } else {
                    Text(
                        vm.error ?: "No hay instrumentos todavía. Crea el primero con el botón +.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario
                    )
                    OutlinedButton(onClick = { vm.recargar() }) { Text("Reintentar") }
                }
            }

            instrumentos.forEachIndexed { i, inst ->
                TarjetaInstrumento(
                    inst = inst,
                    icono = if (inst.asignable) iconosInstrumento[i % iconosInstrumento.size] else Icons.Default.Lock,
                    paleta = PaletasTarjeta[i % PaletasTarjeta.size],
                    onClick = { onEditar(inst.id) }
                )
            }
            // espacio para que el botón flotante no tape la última tarjeta
            Spacer(Modifier.height(72.dp))
        }

        ExtendedFloatingActionButton(
            onClick = { onEditar(Ruta.Editor.NUEVO) },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Nuevo material") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Composable
private fun TarjetaInstrumento(inst: Instrumento, icono: ImageVector, paleta: PaletaTarjeta, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = FormaTarjeta,
        colors = CardDefaults.elevatedCardColors(containerColor = paleta.fondo),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IconoCircular(icono)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = inst.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = paleta.titulo
                )
                Text(inst.tipo.etiqueta, style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
                if (inst.descripcion.isNotBlank()) {
                    Text(inst.descripcion, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                }
                if (inst.rangoEdad.isNotBlank()) {
                    Text("Dirigido a: ${inst.rangoEdad}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                }
                Text(
                    "${inst.preguntas.size} preguntas · ${inst.minutosEstimados} min aprox.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
                Text(
                    "Estado: ${inst.estado.etiqueta}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (inst.estado == EstadoInstrumento.DISPONIBLE)
                        MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = paleta.titulo)
        }
    }
}
