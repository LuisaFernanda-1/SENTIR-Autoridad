package com.ufpso.sentir.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufpso.sentir.datos.EmergenciaEntrada
import com.ufpso.sentir.datos.SentirRepositorio
import com.ufpso.sentir.datos.mensajeError
import kotlinx.coroutines.launch

// tipo que se manda a la API -> texto que ve la persona
val TIPOS_EMERGENCIA = listOf(
    "inundacion" to "Inundación",
    "deslizamiento" to "Deslizamiento",
    "incendio" to "Incendio",
    "huracan" to "Huracán / vendaval fuerte",
    "sismo" to "Sismo",
    "otro" to "Otro"
)

class RegistrarEmergenciaViewModel : ViewModel() {

    var nombre by mutableStateOf("")
    var tipo by mutableStateOf(TIPOS_EMERGENCIA[0])
    var descripcion by mutableStateOf("")
    var direccion by mutableStateOf("")
    var municipio by mutableStateOf("Ocaña")
    var personas by mutableStateOf("")
    var heridos by mutableStateOf("")
    var desaparecidos by mutableStateOf("")
    var fallecidos by mutableStateOf("")

    // la ubicación se elige tocando el mapa
    var latitud by mutableStateOf<Double?>(null)
    var longitud by mutableStateOf<Double?>(null)

    var guardando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun elegirUbicacion(lat: Double, lon: Double) {
        latitud = lat
        longitud = lon
    }

    fun registrar(onListo: (idNueva: Int) -> Unit) {
        // validaciones antes de llamar a la API
        val lat = latitud
        val lon = longitud
        error = when {
            nombre.isBlank() -> "Escribe un nombre para la emergencia"
            direccion.isBlank() -> "Escribe el barrio, vereda o un punto de referencia"
            lat == null || lon == null -> "Toca el mapa para marcar dónde está la emergencia"
            else -> null
        }
        if (error != null || lat == null || lon == null) return

        guardando = true
        viewModelScope.launch {
            try {
                val nueva = SentirRepositorio.registrarEmergencia(
                    EmergenciaEntrada(
                        nombre = nombre.trim(),
                        tipo = tipo.first,
                        descripcion = descripcion.trim(),
                        municipio = municipio.trim(),
                        direccion = direccion.trim(),
                        latitud = lat,
                        longitud = lon,
                        personasAfectadas = personas.toIntOrNull() ?: 0,
                        heridos = heridos.toIntOrNull() ?: 0,
                        desaparecidos = desaparecidos.toIntOrNull() ?: 0,
                        fallecidos = fallecidos.toIntOrNull() ?: 0
                    )
                )
                onListo(nueva.id)
            } catch (e: Exception) {
                error = mensajeError(e)
            }
            guardando = false
        }
    }
}
