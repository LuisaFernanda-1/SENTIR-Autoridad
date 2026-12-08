package com.ufpso.sentir.datos

// Estas clases tienen los mismos nombres de campos que el JSON que devuelve la API,
// así Gson las llena solo.

data class LoginEntrada(val correo: String, val clave: String)

data class LoginRespuesta(val token: String, val nombre: String, val entidad: String)

data class Inicio(
    val nombre: String,
    val entidad: String,
    val emergenciasActivas: Int,
    val reportesGenerados: Int
)

data class EmergenciaItem(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val municipio: String,
    val fechaInicio: String,
    val gravedad: String,
    val motivo: String,
    val zonasAfectadas: Int,
    val personasAfectadas: Int
)

data class Resumen(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val fechaInicio: String,
    val gravedad: String,
    val motivos: List<String>,
    val zonasAfectadas: Int,
    val zonasMonitoreadas: Int,
    val personasAfectadas: Int,
    val personasRegistradas: Int,
    val recursosDisponibles: Int,
    val recursosRequeridos: Int,
    val porcentajeRecursos: Int,
    val actualizado: String
)

data class ZonaItem(
    val id: Int,
    val emergenciaId: Int,
    val emergencia: String,
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val gravedad: String,
    val motivo: String,
    val personasAfectadas: Int
)

data class ZonaDetalle(
    val id: Int,
    val emergenciaId: Int,
    val emergencia: String,
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val gravedad: String,
    val motivos: List<String>,
    val personasAfectadas: Int,
    val heridos: Int,
    val desaparecidos: Int,
    val fallecidos: Int,
    val viviendasAfectadas: Int,
    val recursosDisponibles: Int,
    val recursosRequeridos: Int,
    val necesidades: List<String>,
    val actualizado: String
)

data class Criterio(val nombre: String, val alta: String, val media: String, val baja: String)

data class Criterios(val criterios: List<Criterio>, val regla: String)

data class ReporteEntrada(
    val emergenciaId: Int,
    val tipo: String,
    val formato: String,
    val incluirZonas: Boolean
)

data class ReporteItem(
    val id: Int,
    val emergenciaId: Int,
    val nombre: String,
    val tipo: String,
    val formato: String,
    val fecha: String
)

// ---- Registrar emergencia (POST /emergencias) ----
data class EmergenciaEntrada(
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val municipio: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val personasAfectadas: Int,
    val heridos: Int,
    val desaparecidos: Int,
    val fallecidos: Int
)

// ---- Ubicación (GET /emergencias/{id}/ubicacion) ----
data class Ubicacion(
    val latitud: Double,
    val longitud: Double,
    val direccion: String,
    val municipio: String
)

data class UbicacionEmergencia(
    val idEmergencia: Int,
    val nombre: String,
    val tipo: String,
    val gravedad: String,
    val fechaInicio: String,
    val ubicacion: Ubicacion,
    val zonas: List<ZonaItem>
)
