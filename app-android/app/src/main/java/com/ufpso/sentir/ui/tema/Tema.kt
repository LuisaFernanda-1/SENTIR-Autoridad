package com.ufpso.sentir.ui.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Indigo = Color(0xFF3F51B5)
val FondoGris = Color(0xFFF5F6FA)

// Colores de la gravedad (texto y fondo suave)
val RojoAlta = Color(0xFFC62828)
val FondoAlta = Color(0xFFFDE7E9)
val NaranjaMedia = Color(0xFFE65100)
val FondoMedia = Color(0xFFFFF0E0)
val VerdeBaja = Color(0xFF2E7D32)
val FondoBaja = Color(0xFFE6F4EA)

private val colores = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFE3E6F8),
    background = FondoGris,
    surface = Color.White
)

@Composable
fun SentirTema(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colores, content = content)
}
