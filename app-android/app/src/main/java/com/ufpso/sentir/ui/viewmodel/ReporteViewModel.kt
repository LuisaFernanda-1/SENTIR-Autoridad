package com.ufpso.sentir.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.ufpso.sentir.datos.*
import kotlinx.coroutines.launch

val TIPOS_REPORTE = listOf("Reporte de situación actual", "Reporte de recursos")
val FORMATOS = listOf("PDF", "CSV")

// Formulario de "Nuevo reporte". Primero carga las emergencias para el paso 1.
class ReporteViewModel(private val idEmergencia: Int) : ConsultaViewModel<List<EmergenciaItem>>() {

    var elegida by mutableStateOf<EmergenciaItem?>(null)
    var tipo by mutableStateOf(TIPOS_REPORTE[0])
    var formato by mutableStateOf(FORMATOS[0])
    var incluirZonas by mutableStateOf(true)
    var generando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init { cargar() }

    override suspend fun consulta(): List<EmergenciaItem> {
        val lista = SentirRepositorio.emergencias()
        // si venimos del panorama, la emergencia ya queda elegida
        elegida = lista.find { it.id == idEmergencia } ?: lista.firstOrNull()
        return lista
    }

    fun generar(onListo: () -> Unit) {
        val e = elegida ?: return
        generando = true
        error = null
        viewModelScope.launch {
            try {
                SentirRepositorio.generarReporte(ReporteEntrada(e.id, tipo, formato, incluirZonas))
                onListo()
            } catch (ex: Exception) {
                error = mensajeError(ex)
            }
            generando = false
        }
    }
}
