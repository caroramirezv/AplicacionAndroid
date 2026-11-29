package com.example.aplicacionandroid.model

data class ResumenResultados(
    val total: Int,
    val pendientes: Int,
    val enDesarrollo: Int,
    val finalizadas: Int,
    val revisadas: Int,
    val promedio: Double?,
    val maximo: Double?,
    val minimo: Double?
) {
    val terminadas: Int get() = finalizadas + revisadas
    val completitud: Double get() = if (total == 0) 0.0 else terminadas * 100.0 / total
}

data class EstadisticaPregunta(
    val pregunta: Pregunta,
    val respondieron: Int,
    /** Cuántos alumnos eligieron cada alternativa (misma posición que las alternativas). */
    val conteos: List<Int>,
    val media: Double?,
    val porcentajeAciertos: Double?
) {
    /** 0 a 100. En preguntas con respuesta correcta es el % de aciertos; en escalas, la media sobre el máximo. */
    val indicador: Double
        get() {
            porcentajeAciertos?.let { return it }
            val m = media ?: return 0.0
            val maximo = pregunta.alternativas.size - 1
            return if (maximo <= 0) 0.0 else m * 100.0 / maximo
        }
}

object Analisis {

    /** Puntaje de la aplicación como porcentaje del máximo del instrumento (null si no calcula puntaje). */
    fun porcentaje(app: Aplicacion, instrumento: Instrumento?): Double? {
        val maximo = instrumento?.puntajeMaximo() ?: return null
        val puntaje = app.puntaje ?: return null
        return if (maximo <= 0) null else puntaje * 100.0 / maximo
    }

    fun resumen(apps: List<Aplicacion>, instrumentos: List<Instrumento>): ResumenResultados {
        val porcentajes = apps
            .filter { it.terminada }
            .mapNotNull { a -> porcentaje(a, instrumentos.firstOrNull { it.id == a.instrumentoId }) }
        return ResumenResultados(
            total = apps.size,
            pendientes = apps.count { it.estado == EstadoAplicacion.PENDIENTE },
            enDesarrollo = apps.count { it.estado == EstadoAplicacion.EN_DESARROLLO },
            finalizadas = apps.count { it.estado == EstadoAplicacion.FINALIZADA },
            revisadas = apps.count { it.estado == EstadoAplicacion.REVISADA },
            promedio = if (porcentajes.isEmpty()) null else porcentajes.sum() / porcentajes.size,
            maximo = porcentajes.maxOrNull(),
            minimo = porcentajes.minOrNull()
        )
    }

    /** Estadística por pregunta, usando solo las aplicaciones terminadas del instrumento. */
    fun estadisticasPreguntas(instrumento: Instrumento, apps: List<Aplicacion>): List<EstadisticaPregunta> {
        val terminadas = apps.filter { it.terminada && it.instrumentoId == instrumento.id }
        return instrumento.preguntas.map { p ->
            val conteos = MutableList(p.alternativas.size) { 0 }
            for (a in terminadas) {
                val elegida = a.respuestas[p.id] ?: continue
                if (elegida in conteos.indices) conteos[elegida] = conteos[elegida] + 1
            }
            val respondieron = conteos.sum()
            var suma = 0
            conteos.forEachIndexed { i, c -> suma += i * c }
            val media = if (respondieron == 0) null else suma.toDouble() / respondieron
            val aciertos = p.correcta?.let { c ->
                if (respondieron == 0) null else conteos.getOrElse(c) { 0 } * 100.0 / respondieron
            }
            EstadisticaPregunta(p, respondieron, conteos, media, aciertos)
        }
    }
}
