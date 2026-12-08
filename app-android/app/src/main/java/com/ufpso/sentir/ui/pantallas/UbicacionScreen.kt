package com.ufpso.sentir.ui.pantallas

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ufpso.sentir.datos.UbicacionEmergencia
import com.ufpso.sentir.datos.ZonaItem
import com.ufpso.sentir.ui.componentes.*
import com.ufpso.sentir.ui.tema.FondoBaja
import com.ufpso.sentir.ui.tema.VerdeBaja
import com.ufpso.sentir.ui.viewmodel.UbicacionViewModel
import java.util.Locale

// Muestra dónde está una emergencia (GET /emergencias/{id}/ubicacion)
@Composable
fun UbicacionScreen(nav: NavController, emergenciaId: Int, recienRegistrada: Boolean) {
    val vm: UbicacionViewModel = viewModel { UbicacionViewModel(emergenciaId) }
    val context = LocalContext.current

    Scaffold(
        topBar = { BarraSuperior("Ubicación de la emergencia", onAtras = { nav.popBackStack() }) },
        bottomBar = { BarraInferior(nav, "emergencias") }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            SegunEstado(vm.estado, onReintentar = { vm.cargar() }, textoCargando = "Buscando la ubicación...") { u ->
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (recienRegistrada) {
                        Card(colors = CardDefaults.cardColors(containerColor = FondoBaja), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VerdeBaja)
                                Spacer(Modifier.width(8.dp))
                                Text("¡Emergencia registrada correctamente!", color = VerdeBaja, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoCirculo(iconoTipo(u.tipo))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(u.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("Inicio: ${u.fechaInicio}", fontSize = 13.sp)
                                Spacer(Modifier.height(4.dp))
                                ChipGravedad(u.gravedad)
                            }
                        }
                    }

                    TextoAyuda("El marcador azul es el punto donde se reportó la emergencia. Los demás son las zonas afectadas.")
                    MapaZonas(
                        zonas = puntosDelMapa(u),
                        zoom = 15.0,
                        modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(12.dp)),
                        onZonaClick = { zona -> if (zona.id > 0) nav.navigate("zona/${zona.id}") }
                    )
                    Leyenda()

                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Datos de la ubicación", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text("Dirección o referencia: ${u.ubicacion.direccion.ifBlank { "Sin dirección" }}")
                            Text("Municipio: ${u.ubicacion.municipio}")
                            Text(
                                "Coordenadas: ${String.format(Locale.US, "%.5f", u.ubicacion.latitud)}, " +
                                    String.format(Locale.US, "%.5f", u.ubicacion.longitud)
                            )
                            Text("Zonas afectadas registradas: ${u.zonas.size}")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            // abre la ubicación en Google Maps u otra app de mapas del celular
                            val uri = Uri.parse("geo:${u.ubicacion.latitud},${u.ubicacion.longitud}?q=${u.ubicacion.latitud},${u.ubicacion.longitud}")
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(context, "No hay una app de mapas instalada", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Filled.Directions, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Abrir en la app de mapas")
                    }

                    Button(
                        onClick = { nav.navigate("panorama/${u.idEmergencia}") },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text("Ver panorama de la emergencia") }
                }
            }
        }
    }
}

// El punto del reporte se dibuja como un marcador más (id = -1, sin gravedad para que salga azul).
// Va de último en la lista para que quede encima si coincide con una zona.
private fun puntosDelMapa(u: UbicacionEmergencia): List<ZonaItem> {
    val punto = ZonaItem(
        id = -1, emergenciaId = u.idEmergencia, emergencia = u.nombre, nombre = "Punto del reporte",
        latitud = u.ubicacion.latitud, longitud = u.ubicacion.longitud,
        gravedad = "punto", motivo = "", personasAfectadas = 0
    )
    return u.zonas + punto
}
