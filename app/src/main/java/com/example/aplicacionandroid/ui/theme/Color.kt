package com.example.aplicacionandroid.ui.theme

import androidx.compose.ui.graphics.Color

val AzulPrimario = Color(0xFF1565C0)      // Botones principales y acciones clave
val AzulTitulo = Color(0xFF0D47A1)        // Títulos y encabezados
val AzulOscuro = Color(0xFF002171)        // Énfasis máximo e íconos activos
val AzulClaro = Color(0xFFD6E4FF)         // Indicadores de selección (NavigationBar, Chips)
val AzulSuperficie = Color(0xFFEBF3FE)    // Tarjetas destacadas suaves

val FondoPantalla = Color(0xFFF5F7FA)     // Gris azulado muy suave (descansa la vista)
val SuperficieBlanca = Color(0xFFFFFFFF)  // Tarjetas limpias
val BordeSuave = Color(0xFFDCE3EC)        // Divisores y bordes sutiles
val TextoPrincipal = Color(0xFF1A202C)    // Texto oscuro de alto contraste
val TextoSecundario = Color(0xFF4A5568)   // Subtítulos y descripciones legibles

val VerdeExito = Color(0xFF2E7D32)        // Finalizado / Revisado / Disponible
val VerdeFondo = Color(0xFFE8F5E9)

val AmbarAlerta = Color(0xFFD84315)       // Por revisar / Pendiente de atención
val AmbarFondo = Color(0xFFFFF3E0)

val MoradoAlumno = Color(0xFF512DA8)      // Sección Alumnos y perfiles
val MoradoFondo = Color(0xFFEDE7F6)

val RojoError = Color(0xFFC62828)         // Errores y acciones destructivas
val RojoFondo = Color(0xFFFFEBEE)

class PaletaTarjeta(val fondo: Color, val titulo: Color)

val PaletaAzul = PaletaTarjeta(AzulSuperficie, AzulTitulo)
val PaletaVerde = PaletaTarjeta(VerdeFondo, VerdeExito)
val PaletaNaranja = PaletaTarjeta(AmbarFondo, AmbarAlerta)
val PaletaMorada = PaletaTarjeta(MoradoFondo, MoradoAlumno)

val PaletasTarjeta = listOf(PaletaAzul, PaletaVerde, PaletaNaranja, PaletaMorada)