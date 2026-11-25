package com.example.aplicacionandroid.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aplicacionandroid.model.EstadoAplicacion
import com.example.aplicacionandroid.ui.componentes.IconoCircular
import com.example.aplicacionandroid.ui.componentes.TituloPantalla
import com.example.aplicacionandroid.ui.navegacion.Ruta
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.PaletaAzul
import com.example.aplicacionandroid.ui.theme.PaletaMorada
import com.example.aplicacionandroid.ui.theme.PaletaNaranja
import com.example.aplicacionandroid.ui.theme.PaletaTarjeta
import com.example.aplicacionandroid.ui.theme.PaletaVerde
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

@Composable
fun Inicio(vm: ApplicationViewModel, onIr: (String) -> Unit) {
    val alumnos by vm.alumnos.collectAsState()
    val aplicaciones by vm.aplicaciones.collectAsState()
    val instrumentos by vm.instrumentos.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TituloPantalla("Panel de psicólogo PIE")

        Text(
            text = "Hola, ${vm.usuario}",
            style = MaterialTheme.typography.titleMedium,
            color = TextoSecundario,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Dato("Alumnos", alumnos.size.toString(), Modifier.weight(1f))
            Dato("Materiales", instrumentos.size.toString(), Modifier.weight(1f))
            Dato(
                "Por revisar",
                aplicaciones.count { it.estado == EstadoAplicacion.FINALIZADA }.toString(),
                Modifier.weight(1f)
            )
        }

        Text(
            text = "Acciones principales",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextoSecundario,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        TarjetaAccion(
            icono = Icons.Default.AddCircle,
            titulo = "Nueva aplicación",
            descripcion = "Asigna un instrumento a un alumno y genera su código",
            paleta = PaletaAzul,
            onClick = { onIr(Ruta.Nueva.ruta) }
        )
        TarjetaAccion(
            icono = Icons.Default.Groups,
            titulo = "Alumnos",
            descripcion = "Registra y administra los perfiles de alumnos",
            paleta = PaletaMorada,
            onClick = { onIr(Ruta.Alumnos.ruta) }
        )
        TarjetaAccion(
            icono = Icons.AutoMirrored.Filled.List,
            titulo = "Materiales de evaluación",
            descripcion = "Crea y modifica instrumentos y preguntas",
            paleta = PaletaVerde,
            onClick = { onIr(Ruta.Instrumentos.ruta) }
        )
        TarjetaAccion(
            icono = Icons.Default.BarChart,
            titulo = "Resultados",
            descripcion = "Analiza los resultados de los alumnos",
            paleta = PaletaNaranja,
            onClick = { onIr(Ruta.Resultados.ruta) }
        )
        TarjetaAccion(
            icono = Icons.Default.History,
            titulo = "Historial",
            descripcion = "Aplicaciones registradas, respuestas y anotaciones",
            paleta = PaletaAzul,
            onClick = { onIr(Ruta.Historial.ruta) }
        )

        Spacer(Modifier.height(8.dp))

    }
}

@Composable
private fun Dato(titulo: String, valor: String, modifier: Modifier = Modifier) {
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

@Composable
private fun TarjetaAccion(
    icono: ImageVector,
    titulo: String,
    descripcion: String,
    paleta: PaletaTarjeta,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = FormaTarjeta,
        colors = CardDefaults.elevatedCardColors(containerColor = paleta.fondo),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp, pressedElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IconoCircular(icono)
            Column(Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = paleta.titulo
                )
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = paleta.titulo
            )
        }
    }
}
