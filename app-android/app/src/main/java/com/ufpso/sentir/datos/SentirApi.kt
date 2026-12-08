package com.ufpso.sentir.datos

import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

interface SentirApi {

    @POST("auth/login")
    suspend fun login(@Body datos: LoginEntrada): LoginRespuesta

    @GET("inicio")
    suspend fun inicio(): Inicio

    @GET("emergencias")
    suspend fun emergencias(
        @Query("gravedad") gravedad: String? = null,
        @Query("buscar") buscar: String? = null
    ): List<EmergenciaItem>

    @POST("emergencias")
    suspend fun registrarEmergencia(@Body datos: EmergenciaEntrada): EmergenciaItem

    @GET("emergencias/{id}/ubicacion")
    suspend fun ubicacion(@Path("id") id: Int): UbicacionEmergencia

    @GET("emergencias/{id}/resumen")
    suspend fun resumen(@Path("id") id: Int): Resumen

    @GET("zonas")
    suspend fun zonas(
        @Query("emergenciaId") emergenciaId: Int? = null,
        @Query("gravedad") gravedad: String? = null
    ): List<ZonaItem>

    @GET("zonas/{id}")
    suspend fun zona(@Path("id") id: Int): ZonaDetalle

    @GET("gravedad/criterios")
    suspend fun criterios(): Criterios

    @POST("reportes")
    suspend fun generarReporte(@Body datos: ReporteEntrada): ReporteItem

    @GET("reportes")
    suspend fun reportes(@Query("emergenciaId") emergenciaId: Int? = null): List<ReporteItem>
}

// Datos de la sesión mientras la app está abierta
object Sesion {
    var token: String? = null
    var nombre = ""
    var entidad = ""
    var ultimoReporte: ReporteItem? = null
}

object RetrofitClient {

    // API del equipo SOA en Vercel.
    // Para usar la API local de pruebas: "http://10.0.2.2:8000/" (el computador visto desde el emulador)
    const val URL_BASE = "https://sentir-tawny.vercel.app/"

    // A cada petición le agregamos el token si ya hay sesión
    private val cliente = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)   // Vercel puede tardar en "despertar"
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { cadena ->
            val peticion = cadena.request().newBuilder()
            Sesion.token?.let { peticion.addHeader("Authorization", "Bearer $it") }
            cadena.proceed(peticion.build())
        }
        .build()

    val api: SentirApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SentirApi::class.java)
    }
}

// Convierte cualquier error en un mensaje que entienda la persona
fun mensajeError(e: Exception): String = when (e) {
    is IOException -> "No pudimos cargar la información. Revisa tu conexión a internet."
    is HttpException -> when (e.code()) {
        401 -> "Tu sesión no es válida. Vuelve a iniciar sesión."
        400, 422 -> "Revisa los datos: hay campos vacíos o con valores no válidos."
        404 -> "No encontramos la información solicitada."
        else -> "El servidor respondió con un error (${e.code()}). Intenta de nuevo."
    }
    else -> "Ocurrió un error inesperado: ${e.message}"
}
