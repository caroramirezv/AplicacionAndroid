package com.example.aplicacionandroid

import com.example.aplicacionandroid.model.Analisis
import com.example.aplicacionandroid.model.Aplicacion
import com.example.aplicacionandroid.model.EstadoAplicacion
import com.example.aplicacionandroid.model.EstadoInstrumento
import com.example.aplicacionandroid.model.Instrumento
import com.example.aplicacionandroid.model.Pregunta
import com.example.aplicacionandroid.model.RespuestaServidor
import com.example.aplicacionandroid.model.TipoInstrumento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AnalisisTest {

    private val instrumento = Instrumento(
        id = "i1",
        nombre = "Prueba",
        tipo = TipoInstrumento.CUESTIONARIO_EDUCATIVO,
        descripcion = "",
        rangoEdad = "",
        instruccionesServidor = "",
        minutosEstimados = 5,
        estado = EstadoInstrumento.DISPONIBLE,
        calculaPuntaje = true,
        preguntasServidor = listOf(
            Pregunta(1, "P1", listOf("a", "b", "c"), correcta = 1),
            Pregunta(2, "P2", listOf("x", "y", "z"))
        )
    )

    private fun app(id: Int, estado: EstadoAplicacion, puntaje: Int?, respuestas: Map<Int, Int>) = Aplicacion(
        id = id,
        idEstudiante = "EST-$id",
        curso = "3.° Básico A",
        instrumentoId = "i1",
        codigo = "ABC23$id",
        codigoGeneradoEnIso = "2026-01-01T10:00:00+00:00",
        estado = estado,
        fechaCreacionIso = "2026-01-01T10:00:00+00:00",
        puntaje = puntaje,
        creadaPor = "Ana",
        respuestasServidor = respuestas.map { RespuestaServidor(it.key, it.value) }
    )

    @Test
    fun resumen_cuentaEstadosYPromedia() {
        // puntaje máximo = 1 (pregunta con correcta) + 2 (escala de 3 alternativas) = 3
        val apps = listOf(
            app(1, EstadoAplicacion.FINALIZADA, 3, mapOf(1 to 1, 2 to 2)),
            app(2, EstadoAplicacion.REVISADA, 0, mapOf(1 to 0, 2 to 0)),
            app(3, EstadoAplicacion.PENDIENTE, null, emptyMap())
        )
        val r = Analisis.resumen(apps, listOf(instrumento))
        assertEquals(3, r.total)
        assertEquals(2, r.terminadas)
        assertEquals(1, r.pendientes)
        assertEquals(50.0, r.promedio!!, 0.001)
        assertEquals(100.0, r.maximo!!, 0.001)
        assertEquals(0.0, r.minimo!!, 0.001)
    }

    @Test
    fun resumen_sinTerminadas_noTienePromedio() {
        val r = Analisis.resumen(listOf(app(1, EstadoAplicacion.PENDIENTE, null, emptyMap())), listOf(instrumento))
        assertNull(r.promedio)
        assertEquals(0.0, r.completitud, 0.001)
    }

    @Test
    fun estadisticasPreguntas_aciertosYMedia() {
        val apps = listOf(
            app(1, EstadoAplicacion.FINALIZADA, 3, mapOf(1 to 1, 2 to 2)),
            app(2, EstadoAplicacion.FINALIZADA, 0, mapOf(1 to 0, 2 to 0)),
            app(3, EstadoAplicacion.EN_DESARROLLO, null, mapOf(1 to 1))
        )
        val e = Analisis.estadisticasPreguntas(instrumento, apps)
        assertEquals(2, e.size)
        // P1: de 2 terminadas, 1 acertó
        assertEquals(2, e[0].respondieron)
        assertEquals(50.0, e[0].porcentajeAciertos!!, 0.001)
        // P2: escala, respuestas 2 y 0 -> media 1 de máximo 2
        assertNull(e[1].porcentajeAciertos)
        assertNotNull(e[1].media)
        assertEquals(1.0, e[1].media!!, 0.001)
        assertEquals(50.0, e[1].indicador, 0.001)
    }
}
