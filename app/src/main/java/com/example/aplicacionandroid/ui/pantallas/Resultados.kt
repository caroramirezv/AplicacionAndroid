package com.example.aplicacionandroid.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aplicacionandroid.model.Analisis
import com.example.aplicacionandroid.model.Aplicacion
import com.example.aplicacionandroid.ui.componentes.TituloPantalla
import com.example.aplicacionandroid.ui.theme.FondoPantalla
import com.example.aplicacionandroid.ui.theme.FormaTarjeta
import com.example.aplicacionandroid.ui.theme.TextoSecundario
import com.example.aplicacionandroid.viewModel.ApplicationViewModel

/** Porcentaje bajo el cual se marca un puntaje como "bajo" (solo orientativo: los instrumentos son simulados). */
private const val UMBRAL_BAJO = 40.0

/** El psicólogo ve y analiza los resultados de los alumnos: resumen, preguntas y ranking. */
@Composable
fun Resultados(vm: ApplicationViewModel, onAbrirDetalle: (Int) -> Unit) {
    val aplicaciones = vm.aplicaciones
    val instrumentos = vm.instrumentos

    LaunchedEffect(Unit) { vm.recargarAplicaciones() }

    var instrumentoSel by rememberSaveable { mutableStateOf<String?>(null) }
    var cursoSel by rememberSaveable { mutableStateOf<String?>(null) }

    val instrumentosConDatos = instrumentos.filter { inst -> aplicaciones.any { it.instrumentoId == inst.id } }
    val cursos = aplicaciones.map { it.estudiante.curso }.distinct().sorted()

    val filtradas = aplicaciones.filter {
        (instrumentoSel == null || it.instrumentoId == instrumentoSel) &&
            (cursoSel == null || it.estudiante.curso == cursoSel)
    }
    val resumen = Analisis.resumen(filtradas, instrumentos)
    val instrumento = instrumentos.firstOrNull { it.id == instrumentoSel }

    Column(
        Modifier
            .fillMaxSize()
            .background(FondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TituloPantalla("Resultados")

        // ------------------------ Filtros ------------------------
        Text("Instrumento", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = TextoSecundario)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = instrumentoSel == null, onClick = { instrumentoSel = null }, label = { Text("Todos") })
            instrumentosConDatos.forEach { inst ->
                FilterChip(
                    selected = instrumentoSel == inst.id,
                    onClick = { instrumentoSel = inst.id },
                    label = { Text(inst.nombre.take(28)) }
                )
            }
        }
        if (cursos.size > 1) {
            Text("Curso", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = TextoSecundario)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = cursoSel == null, onClick = { cursoSel = null }, label = { Text("Todos") })
                cursos.forEach { curso ->
                    FilterChip(selected = cursoSel == curso, onClick = { cursoSel = curso }, label = { Text(curso) })
                }
            }
        }

        if (filtradas.isEmpty()) {
            Text(
                if (vm.cargando) "Cargando..." else "No hay aplicaciones para los filtros elegidos.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario
            )
            return@Column
        }

        // ------------------------ Resumen ------------------------
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Cifra("Aplicaciones", resumen.total.toString(), Modifier.weight(1f))
            Cifra("Terminadas", resumen.terminadas.toString(), Modifier.weight(1f))
            Cifra("Completitud", "${resumen.completitud.toInt()}%", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Cifra("Promedio", resumen.promedio?.let { "${it.toInt()}%" } ?: "—", Modifier.weight(1f))
            Cifra("Más alto", resumen.maximo?.let { "${it.toInt()}%" } ?: "—", Modifier.weight(1f))
            Cifra("Más bajo", resumen.minimo?.let { "${it.toInt()}%" } ?: "—", Modifier.weight(1f))
        }

        // ------------------------ Estado de las aplicaciones ------------------------
        Panel("Estado de las aplicaciones") {
            val maximo = resumen.total.toFloat()
            BarraHorizontal("Pendientes", resumen.pendientes.toString(), resumen.pendientes / maximo, MaterialTheme.colorScheme.tertiary)
            BarraHorizontal("En desarrollo", resumen.enDesarrollo.toString(), resumen.enDesarrollo / maximo, MaterialTheme.colorScheme.secondary)
            BarraHorizontal("Finalizadas", resumen.finalizadas.toString(), resumen.finalizadas / maximo, MaterialTheme.colorScheme.primary)
            BarraHorizontal("Revisadas", resumen.revisadas.toString(), resumen.revisadas / maximo, Color(0xFF2E7D32))
        }

        // ------------------------ Análisis por pregunta ------------------------
        if (instrumento != null) {
            val estadisticas = Analisis.estadisticasPreguntas(instrumento, filtradas)
            Panel("Análisis por pregunta") {
                if (resumen.terminadas == 0) {
                    Text("Aún no hay aplicaciones terminadas de este instrumento.", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                }
                estadisticas.forEach { e ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${e.pregunta.id}. ${e.pregunta.texto}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        if (e.respondieron == 0) {
                            Text("Sin respuestas todavía", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                        } else {
                            val resumenTexto = if (e.porcentajeAciertos != null) {
                                val aciertos = e.conteos.getOrElse(e.pregunta.correcta ?: -1) { 0 }
                                "${e.porcentajeAciertos.toInt()}% acertó ($aciertos de ${e.respondieron})"
                            } else {
                                val maxEscala = e.pregunta.alternativas.size - 1
                                "Promedio ${"%.1f".format(e.media ?: 0.0)} de $maxEscala (${e.respondieron} respuestas)"
                            }
                            BarraHorizontal(null, resumenTexto, (e.indicador / 100.0).toFloat(), MaterialTheme.colorScheme.primary)
                            Text(
                                e.pregunta.alternativas.mapIndexed { i, alt -> "$alt: ${e.conteos.getOrElse(i) { 0 }}" }
                                    .joinToString("  ·  "),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoSecundario
                            )
                        }
                    }
                }
            }
        }

        // ------------------------ Resultados por alumno ------------------------
        val terminadas = filtradas.filter { it.terminada }
        Panel("Resultados por alumno") {
            if (terminadas.isEmpty()) {
                Text("Todavía no hay alumnos que hayan terminado.", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
            }
            terminadas
                .map { app ->
                    val inst = instrumentos.firstOrNull { it.id == app.instrumentoId }
                    Triple(app, inst?.nombre, Analisis.porcentaje(app, inst))
                }
                .sortedByDescending { it.third ?: -1.0 }
                .forEach { (app, nombreInstrumento, porcentaje) ->
                    FilaAlumno(app, nombreInstrumento, onAbrirDetalle, porcentaje)
                }
        }
    }
}

@Composable
private fun FilaAlumno(app: Aplicacion, nombreInstrumento: String?, onAbrir: (Int) -> Unit, porcentaje: Double?) {
    val bajo = porcentaje != null && porcentaje < UMBRAL_BAJO
    ElevatedCard(
        onClick = { onAbrir(app.id) },
        modifier = Modifier.fillMaxWidth(),
        shape = FormaTarjeta
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(app.etiquetaAlumno, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (bajo) {
                    Text("Puntaje bajo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            }
            Text("${app.estudiante.curso} · ${nombreInstrumento ?: app.instrumentoId}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            if (porcentaje != null) {
                BarraHorizontal(
                    null,
                    "${app.puntaje} pts · ${porcentaje.toInt()}%",
                    (porcentaje / 100.0).toFloat(),
                    if (bajo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            } else {
                Text("Este instrumento no calcula puntaje", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
        }
    }
}

@Composable
private fun Panel(titulo: String, contenido: @Composable () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth(), shape = FormaTarjeta) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            contenido()
        }
    }
}

/** Barra horizontal con el valor al lado. [fraccion] va de 0 a 1. */
@Composable
private fun BarraHorizontal(etiqueta: String?, valor: String, fraccion: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (etiqueta != null) Text(etiqueta, style = MaterialTheme.typography.bodySmall)
            Text(valor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraccion.coerceIn(0f, 1f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}
