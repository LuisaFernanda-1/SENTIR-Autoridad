package com.ufpso.sentir.datos

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.widget.Toast

// Descarga el archivo del reporte a la carpeta "Descargas" del celular.
// Usamos el DownloadManager de Android porque muestra la notificación solo.
fun descargarReporte(context: Context, reporte: ReporteItem) {
    val extension = reporte.formato.lowercase()
    val nombreArchivo = "reporte_sentir_${reporte.id}.$extension"

    val peticion = DownloadManager.Request(Uri.parse("${RetrofitClient.URL_BASE}reportes/${reporte.id}/archivo"))
        .addRequestHeader("Authorization", "Bearer ${Sesion.token}")
        .setTitle(reporte.nombre)
        .setDescription("Descargando reporte de SENTIR")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, nombreArchivo)

    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    manager.enqueue(peticion)
    Toast.makeText(context, "Descargando $nombreArchivo en la carpeta Descargas", Toast.LENGTH_LONG).show()
}
