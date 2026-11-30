package com.example.aplicacionandroid.ui.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Ruta(val ruta: String, val titulo: String, val icono: ImageVector? = null) {
    object Login : Ruta("login", "Inicio de sesión")

    // --- perfil psicólogo: pestañas de la barra inferior ---
    object Inicio : Ruta("inicio", "Inicio", Icons.Default.Home)
    object Instrumentos : Ruta("instrumentos", "Materiales", Icons.AutoMirrored.Filled.List)
    object Nueva : Ruta("nueva", "Nueva", Icons.Default.AddCircle)
    object Resultados : Ruta("resultados", "Resultados", Icons.Default.BarChart)
    object Historial : Ruta("historial", "Historial", Icons.Default.History)

    // --- perfil psicólogo: pantallas secundarias ---
    object Ajustes : Ruta("ajustes", "Ajustes", Icons.Default.Settings)
    object Perfil : Ruta("perfil", "Mi perfil")
    object Alumnos : Ruta("alumnos", "Alumnos")
    object PerfilAlumno : Ruta("alumno/{id}", "Perfil del alumno") {
        fun conId(id: Int) = "alumno/$id"
    }
    object Editor : Ruta("editor/{id}", "Material") {
        const val NUEVO = "nuevo"
        fun conId(id: String) = "editor/$id"
    }
    object Detalle : Ruta("detalle/{id}", "Detalle") {
        fun conId(id: Int) = "detalle/$id"
    }

    // --- perfil alumno ---
    object Estudiante : Ruta("estudiante", "Acceso estudiante")
    object EstInstrucciones : Ruta("est_instrucciones", "Mi perfil")
    object EstCuestionario : Ruta("est_cuestionario", "Cuestionario")
    object EstFin : Ruta("est_fin", "Envío completado")

    companion object {
        // Inicio va al centro de la barra
        val barra: List<Ruta> get() = listOf(Instrumentos, Nueva, Inicio, Resultados, Historial)

        private val secundariasPsicologo: List<Ruta>
            get() = listOf(Ajustes, Perfil, Alumnos, PerfilAlumno, Editor, Detalle)

        /** Rutas a las que solo se llega con sesión de psicólogo activa. */
        val rutasPsicologo: Set<String>
            get() = (barra + secundariasPsicologo).map { it.ruta }.toSet()

        val rutasSecundarias: Set<String>
            get() = secundariasPsicologo.map { it.ruta }.toSet()

        /** Pestaña que debe verse seleccionada cuando se está en una pantalla secundaria. */
        fun pestanaPadre(actual: String?): Ruta? = when (actual) {
            Detalle.ruta -> Historial
            Editor.ruta -> Instrumentos
            Alumnos.ruta, PerfilAlumno.ruta, Perfil.ruta, Ajustes.ruta -> Inicio
            else -> null
        }
    }
}
