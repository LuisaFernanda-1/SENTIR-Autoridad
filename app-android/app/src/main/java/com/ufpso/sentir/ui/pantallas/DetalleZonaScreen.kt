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
import com.ufpso.sentir.datos.ZonaDetalle
import com.ufpso.sentir.datos.ZonaItem
import com.ufpso.sentir.ui.componentes.*
import com.ufpso.sentir.ui.viewmodel.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetalleZonaScreen(nav: NavController, zonaId: Int) {
    val vm: DetalleZonaViewModel = viewModel { DetalleZonaViewModel(zonaId) }
    val estado = vm.estado
    var verCriterios by remember { mutableStateOf(false) }


    val zona = (estado as? Estado.Listo<ZonaDetalle>)?.datos

    Scaffold(
        topBar = {
            BarraSuperior(
                if (zona != null) "Zona: ${zona.nombre}" else "Detalle de zona",
                zona?.emergencia,
                onAtras = { nav.popBackStack() }
            )
        },
        bottomBar = { BarraInferior(nav, "emergencias") }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            SegunEstado(estado, onReintentar = { vm.cargar() }) { z ->
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChipGravedad(z.gravedad, onInfo = { verCriterios = true })

                    // el mapa recibe una lista, así que armamos un ZonaItem con los datos de esta zona
                    MapaZonas(
                        zonas = listOf(ZonaItem(z.id, z.emergenciaId, z.emergencia, z.nombre, z.latitud, z.longitud, z.gravedad, "", z.personasAfectadas)),
                        zoom = 15.5,
                        modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
                    )

                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Datos de la zona", fontWeight = FontWeight.Bold)
                            FilaDato(Icons.Filled.Groups, "Personas afectadas", "${z.personasAfectadas}")
                            HorizontalDivider()
                            FilaDato(Icons.Filled.Healing, "Heridos", "${z.heridos}")
                            HorizontalDivider()
                            FilaDato(Icons.Filled.PersonSearch, "Desaparecidos", "${z.desaparecidos}")
                            HorizontalDivider()
                            FilaDato(Icons.Filled.Home, "Viviendas afectadas", "${z.viviendasAfectadas}")
                            HorizontalDivider()
                            FilaDato(Icons.Filled.Inventory2, "Recursos disponibles", "${z.recursosDisponibles} de ${z.recursosRequeridos}")
                            HorizontalDivider()
                            FilaDato(Icons.Filled.Schedule, "Última actualización", z.actualizado)
                        }
                    }

                    TarjetaMotivos(z.gravedad, z.motivos)

                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Qué necesita esta zona", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            if (z.necesidades.isEmpty()) {
                                Text("No hay necesidades registradas")
                            } else {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    z.necesidades.forEach { necesidad ->
                                        AssistChip(
                                            onClick = { },
                                            label = { Text(necesidad) },
                                            leadingIcon = { Icon(Icons.Filled.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            // vuelve al panorama de la emergencia de esta zona
                            nav.navigate("panorama/${z.emergenciaId}") {
                                popUpTo("emergencias")
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text("Volver al panorama") }
                }
            }
        }
    }

    if (verCriterios) {
        HojaGravedad(onCerrar = { verCriterios = false })
    }
}

@Composable
private fun FilaDato(icono: ImageVector, etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Text(etiqueta, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}
