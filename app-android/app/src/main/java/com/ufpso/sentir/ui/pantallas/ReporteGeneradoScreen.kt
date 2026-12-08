package com.ufpso.sentir.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ufpso.sentir.datos.Sesion
import com.ufpso.sentir.datos.descargarReporte
import com.ufpso.sentir.ui.tema.VerdeBaja

@Composable
fun ReporteGeneradoScreen(nav: NavController) {
    val context = LocalContext.current
    val reporte = Sesion.ultimoReporte

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VerdeBaja, modifier = Modifier.size(88.dp))
            Spacer(Modifier.height(12.dp))
            Text("¡Reporte generado correctamente!", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))

            if (reporte != null) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${reporte.tipo} – ${reporte.nombre.removePrefix("Reporte - ")}", fontWeight = FontWeight.Bold)
                        Text("Formato: ${reporte.formato}")
                        Text("Generado el ${reporte.fecha}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { descargarReporte(context, reporte) },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Descargar ${reporte.formato}")
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    nav.navigate("reporte?tab=1") {
                        popUpTo("inicio")
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Ver reportes anteriores") }
            TextButton(onClick = {
                val id = reporte?.emergenciaId
                if (id != null) {
                    nav.navigate("panorama/$id") {
                        popUpTo("inicio")
                    }
                } else {
                    nav.popBackStack()
                }
            }) { Text("Volver al panorama") }
        }
    }
}
