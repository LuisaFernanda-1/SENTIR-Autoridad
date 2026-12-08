package com.ufpso.sentir.datos

// El Repository es el único que habla con la API.
// Los ViewModel le piden los datos a él y no saben si vienen de nuestra API local
// o de la API de Vercel del equipo SOA. Cuando SOA entregue su API, los cambios
// se hacen aquí (y en Modelos.kt), no en las pantallas.
object SentirRepositorio {

    private val api = RetrofitClient.api

    suspend fun iniciarSesion(correo: String, clave: String) {
        val respuesta = api.login(LoginEntrada(correo, clave))
        Sesion.token = respuesta.token
        Sesion.nombre = respuesta.nombre
        Sesion.entidad = respuesta.entidad
    }

    suspend fun inicio() = api.inicio()

    // ---- Emergencias (endpoints de la guía) ----
    suspend fun emergencias(gravedad: String? = null, buscar: String? = null) =
        api.emergencias(gravedad, buscar)

    suspend fun registrarEmergencia(datos: EmergenciaEntrada) = api.registrarEmergencia(datos)

    suspend fun ubicacion(idEmergencia: Int) = api.ubicacion(idEmergencia)

    // ---- Análisis de la autoridad ----
    suspend fun resumen(idEmergencia: Int) = api.resumen(idEmergencia)

    suspend fun zonas(idEmergencia: Int? = null, gravedad: String? = null) = api.zonas(idEmergencia, gravedad)

    suspend fun zona(id: Int) = api.zona(id)

    suspend fun criterios() = api.criterios()

    // ---- Reportes ----
    suspend fun generarReporte(datos: ReporteEntrada): ReporteItem {
        val reporte = api.generarReporte(datos)
        Sesion.ultimoReporte = reporte
        return reporte
    }

    suspend fun reportes() = api.reportes()
}
