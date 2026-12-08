package com.ufpso.sentir.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufpso.sentir.datos.*
import com.ufpso.sentir.ui.componentes.Estado
import com.ufpso.sentir.ui.componentes.consultar
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Casi todas las pantallas hacen lo mismo: consultar algo y mostrar Cargando / Error / Listo.
// Esta clase tiene esa parte común y cada ViewModel solo dice QUÉ consulta.
abstract class ConsultaViewModel<T> : ViewModel() {

    var estado by mutableStateOf<Estado<T>>(Estado.Cargando)
        protected set

    private var trabajo: Job? = null

    protected abstract suspend fun consulta(): T

    fun cargar() {
        trabajo?.cancel()   // si había una consulta anterior, se cancela
        trabajo = viewModelScope.launch {
            estado = Estado.Cargando
            estado = consultar { consulta() }
        }
    }
}

class InicioViewModel : ConsultaViewModel<Inicio>() {
    init { cargar() }
    override suspend fun consulta() = SentirRepositorio.inicio()
}

class PanoramaViewModel(private val idEmergencia: Int) : ConsultaViewModel<DatosPanorama>() {
    init { cargar() }
    override suspend fun consulta() = DatosPanorama(
        SentirRepositorio.resumen(idEmergencia),
        SentirRepositorio.zonas(idEmergencia = idEmergencia)
    )
}

// Lo que necesita la pantalla del panorama: el resumen y las zonas para el mapa
data class DatosPanorama(val resumen: Resumen, val zonas: List<ZonaItem>)

class ZonasViewModel(private val idEmergencia: Int) : ConsultaViewModel<List<ZonaItem>>() {
    init { cargar() }
    override suspend fun consulta() = SentirRepositorio.zonas(idEmergencia = idEmergencia)
}

class DetalleZonaViewModel(private val idZona: Int) : ConsultaViewModel<ZonaDetalle>() {
    init { cargar() }
    override suspend fun consulta() = SentirRepositorio.zona(idZona)
}

class UbicacionViewModel(private val idEmergencia: Int) : ConsultaViewModel<UbicacionEmergencia>() {
    init { cargar() }
    override suspend fun consulta() = SentirRepositorio.ubicacion(idEmergencia)
}

class ReportesAnterioresViewModel : ConsultaViewModel<List<ReporteItem>>() {
    init { cargar() }
    override suspend fun consulta() = SentirRepositorio.reportes()
}

class CriteriosViewModel : ConsultaViewModel<Criterios>() {
    init { cargar() }
    override suspend fun consulta() = SentirRepositorio.criterios()
}

// ---- Pantallas con filtros: al cambiar el filtro se vuelve a consultar ----

class EmergenciasViewModel : ConsultaViewModel<List<EmergenciaItem>>() {
    var busqueda by mutableStateOf("")
        private set
    var filtro by mutableStateOf<String?>(null)   // null = todas
        private set

    init { cargar() }

    override suspend fun consulta(): List<EmergenciaItem> {
        kotlinx.coroutines.delay(300)   // espera a que termine de escribir
        return SentirRepositorio.emergencias(gravedad = filtro, buscar = busqueda.ifBlank { null })
    }

    fun buscar(texto: String) { busqueda = texto; cargar() }
    fun filtrar(gravedad: String?) { filtro = gravedad; cargar() }
}

class MapaViewModel(private val idEmergencia: Int) : ConsultaViewModel<List<ZonaItem>>() {
    var filtro by mutableStateOf<String?>(null)
        private set
    var seleccionada by mutableStateOf<ZonaItem?>(null)

    init { cargar() }

    override suspend fun consulta() = SentirRepositorio.zonas(
        idEmergencia = if (idEmergencia == 0) null else idEmergencia,
        gravedad = filtro
    )

    fun filtrar(gravedad: String?) { filtro = gravedad; seleccionada = null; cargar() }
}
