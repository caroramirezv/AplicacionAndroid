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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aplicacionandroid.model.EstadoAplicacion
import com.example.aplicacionandroid.ui.componentes.AvatarIniciales
import com.example.aplicacionandroid.ui.componentes.inicialesDe
import com.example.aplicacionandroid.ui.theme.AzulTitulo
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaControl
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.PaletaAzul
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

/** Perfil del psicólogo: sus datos de cuenta y un resumen de su trabajo. */
@Composable
fun PerfilPsicologo(vm: ApplicationViewModel, onCerrarSesion: () -> Unit) {
    val aplicaciones = vm.aplicaciones
    val alumnos = vm.alumnos
    val instrumentos = vm.instrumentos

    val mias = aplicaciones.filter { it.creadaPor == vm.usuario }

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
                AvatarIniciales(inicialesDe(vm.usuario), tamano = 80.dp)
                Text(vm.usuario, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AzulTitulo)
                Text("Psicólogo PIE", style = MaterialTheme.typography.bodyLarge, color = TextoSecundario)
                if (vm.correo.isNotBlank()) {
                    Text(vm.correo, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Cifra("Asignadas por mí", mias.size.toString(), Modifier.weight(1f))
            Cifra("Por revisar", mias.count { it.estado == EstadoAplicacion.FINALIZADA }.toString(), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Cifra("Alumnos", alumnos.size.toString(), Modifier.weight(1f))
            Cifra("Materiales", instrumentos.size.toString(), Modifier.weight(1f))
        }

        OutlinedButton(
            onClick = onCerrarSesion,
            shape = FormaControl,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) { Text("Cerrar sesión", fontWeight = FontWeight.SemiBold) }
    }
}
