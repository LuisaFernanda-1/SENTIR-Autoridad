package com.ufpso.sentir.ui.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ufpso.sentir.datos.mensajeError
import com.ufpso.sentir.ui.tema.VerdeBaja
import kotlinx.coroutines.CancellationException

// Los 3 estados en los que puede estar una pantalla que consulta la API
sealed class Estado<out T> {
    object Cargando : Estado<Nothing>()
    data class Listo<T>(val datos: T) : Estado<T>()
    data class Error(val mensaje: String) : Estado<Nothing>()
}

// Hace la consulta y devuelve el estado (Listo o Error)
suspend fun <T> consultar(peticion: suspend () -> T): Estado<T> {
    return try {
        Estado.Listo(peticion())
    } catch (e: CancellationException) {
        throw e  // la pantalla se cerró, no es un error real
    } catch (e: Exception) {
        Estado.Error(mensajeError(e))
    }
}

@Composable
fun PantallaCargando(texto: String = "Cargando información...") {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PantallaError(mensaje: String, onReintentar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Filled.CloudOff, contentDescription = null,
            modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(12.dp))
        Text(mensaje, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

@Composable
fun PantallaVacia(texto: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(56.dp), tint = VerdeBaja)
        Spacer(Modifier.height(12.dp))
        Text(texto, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// Muestra la pantalla que toca según el estado
@Composable
fun <T> SegunEstado(
    estado: Estado<T>,
    onReintentar: () -> Unit,
    textoCargando: String = "Cargando información...",
    contenido: @Composable (T) -> Unit
) {
    when (estado) {
        is Estado.Cargando -> PantallaCargando(textoCargando)
        is Estado.Error -> PantallaError(estado.mensaje, onReintentar)
        is Estado.Listo -> contenido(estado.datos)
    }
}
