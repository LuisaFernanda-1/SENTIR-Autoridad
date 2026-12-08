package com.ufpso.sentir.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ufpso.sentir.datos.ZonaItem
import com.ufpso.sentir.ui.componentes.*
import com.ufpso.sentir.ui.viewmodel.*

// emergenciaId = 0 muestra las zonas de todas las emergencias activas
@Composable
fun MapaScreen(nav: NavController, emergenciaId: Int) {
    val vm: MapaViewModel = viewModel { MapaViewModel(emergenciaId) }
    val estado = vm.estado


    val subtitulo = if (emergenciaId == 0) "Todas las emergencias activas"
    else (estado as? Estado.Listo<List<ZonaItem>>)?.datos?.firstOrNull()?.emergencia

    // si venimos desde el panorama se muestra "Atrás", si es desde la barra de abajo no
    val atras: (() -> Unit)? = if (emergenciaId != 0) {
        { nav.popBackStack() }
    } else null

    Scaffold(
        topBar = { BarraSuperior("Mapa general", subtitulo, onAtras = atras) },
        bottomBar = { BarraInferior(nav, "mapa") }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TextoAyuda("Toca un marcador para ver la zona")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = vm.filtro == null, onClick = { vm.filtrar(null) }, label = { Text("Todas") })
                    listOf("alta", "media", "baja").forEach { g ->
                        FilterChip(selected = vm.filtro == g, onClick = { vm.filtrar(g) },
                            label = { Text(g.replaceFirstChar { it.uppercase() }) })
                    }
                }
                Leyenda()
            }

            SegunEstado(estado, onReintentar = { vm.cargar() }, textoCargando = "Cargando mapa...") { zonas ->
                Box(Modifier.fillMaxSize()) {
                    MapaZonas(
                        zonas = zonas,
                        modifier = Modifier.fillMaxSize(),
                        onZonaClick = { vm.seleccionada = it }
                    )

                    if (zonas.isEmpty()) {
                        Card(Modifier.align(Alignment.Center).padding(24.dp)) {
                            Text("No hay zonas con esa gravedad", Modifier.padding(16.dp))
                        }
                    }

                    // Tarjeta flotante con la zona que tocaron
                    vm.seleccionada?.let { zona ->
                        Card(
                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(zona.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(zona.emergencia, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                ChipGravedad(zona.gravedad)
                                Text("${zona.personasAfectadas} personas afectadas")
                                Text(zona.motivo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { nav.navigate("zona/${zona.id}") },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Ver detalle de la zona") }
                            }
                        }
                    }
                }
            }
        }
    }
}
