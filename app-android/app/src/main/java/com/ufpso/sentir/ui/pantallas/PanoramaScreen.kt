package com.ufpso.sentir.ui.pantallas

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ufpso.sentir.datos.Resumen
import com.ufpso.sentir.datos.ZonaItem
import com.ufpso.sentir.ui.componentes.*
import com.ufpso.sentir.ui.viewmodel.*
import com.ufpso.sentir.ui.tema.NaranjaMedia


@Composable
fun PanoramaScreen(nav: NavController, emergenciaId: Int) {
    val vm: PanoramaViewModel = viewModel { PanoramaViewModel(emergenciaId) }
    val estado = vm.estado
    var verCriterios by remember { mutableStateOf(false) }


    val titulo = (estado as? Estado.Listo<DatosPanorama>)?.datos?.resumen?.nombre ?: "Panorama consolidado"

    Scaffold(
        topBar = { BarraSuperior(titulo, "Panorama consolidado", onAtras = { nav.popBackStack() }) },
        bottomBar = { BarraInferior(nav, "emergencias") }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            SegunEstado(estado, onReintentar = { vm.cargar() }) { (r, zonas) ->
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChipGravedad(r.gravedad, onInfo = { verCriterios = true })
                    TextoAyuda("Resumen general de la emergencia")

                    TarjetaNumero(Icons.Filled.LocationOn, "${r.zonasAfectadas} de ${r.zonasMonitoreadas} zonas", "están afectadas")
                    TarjetaNumero(Icons.Filled.Groups, "${r.personasAfectadas} personas", "afectadas de ${r.personasRegistradas} registradas")

                    // Recursos con barra de progreso
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconoCirculo(Icons.Filled.Inventory2)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "${r.recursosDisponibles} de ${r.recursosRequeridos} recursos disponibles",
                                    fontWeight = FontWeight.Bold, fontSize = 17.sp
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { r.porcentajeRecursos / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            val faltan = r.recursosRequeridos - r.recursosDisponibles
                            Spacer(Modifier.height(6.dp))
                            if (faltan > 0) {
                                Text("Faltan $faltan recursos (${r.porcentajeRecursos} % cubierto)", color = NaranjaMedia, fontWeight = FontWeight.SemiBold)
                            } else {
                                Text("Todos los recursos están cubiertos")
                            }
                        }
                    }

                    // Mapa pequeño
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Zonas más afectadas", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                TextButton(onClick = { nav.navigate("mapa?emergenciaId=$emergenciaId") }) {
                                    Text("Ver mapa completo")
                                }
                            }
                            MapaZonas(
                                zonas = zonas,
                                zoom = 13.5,
                                interactivo = false,
                                modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.height(8.dp))
                            Leyenda()
                        }
                    }

                    TarjetaMotivos(r.gravedad, r.motivos)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Actualizado hoy a las ${r.actualizado}", modifier = Modifier.weight(1f))
                        TextButton(onClick = { vm.cargar() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Actualizar")
                        }
                    }

                    OutlinedButton(
                        onClick = { nav.navigate("ubicacion/$emergenciaId") },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ver ubicación de la emergencia")
                    }

                    OutlinedButton(
                        onClick = { nav.navigate("zonas/$emergenciaId") },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text("Ver todas las zonas afectadas") }

                    Button(
                        onClick = { nav.navigate("reporte?emergenciaId=$emergenciaId") },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Generar reporte de esta emergencia")
                    }
                }
            }
        }
    }

    if (verCriterios) {
        HojaGravedad(onCerrar = { verCriterios = false })
    }
}

@Composable
private fun TarjetaNumero(icono: ImageVector, numero: String, texto: String) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoCirculo(icono)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(numero, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
