package com.ufpso.sentir.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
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

@Composable
fun ZonasScreen(nav: NavController, emergenciaId: Int) {
    val vm: ZonasViewModel = viewModel { ZonasViewModel(emergenciaId) }
    val estado = vm.estado


    val subtitulo = (estado as? Estado.Listo<List<ZonaItem>>)?.datos?.firstOrNull()?.emergencia

    Scaffold(
        topBar = { BarraSuperior("Zonas afectadas", subtitulo, onAtras = { nav.popBackStack() }) },
        bottomBar = { BarraInferior(nav, "emergencias") }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            TextoAyuda("Toca una zona para ver su detalle. Están ordenadas de la más grave a la menos grave.")
            Spacer(Modifier.height(8.dp))
            SegunEstado(estado, onReintentar = { vm.cargar() }, textoCargando = "Cargando zonas...") { zonas ->
                if (zonas.isEmpty()) {
                    PantallaVacia("Esta emergencia todavía no tiene zonas afectadas")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                        items(zonas, key = { it.id }) { zona ->
                            Card(Modifier.fillMaxWidth().clickable { nav.navigate("zona/${zona.id}") }) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    IconoCirculo(Icons.Filled.LocationOn, colorTexto(zona.gravedad))
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(zona.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(Modifier.height(4.dp))
                                        ChipGravedad(zona.gravedad)
                                        Text("${zona.personasAfectadas} personas afectadas", fontSize = 14.sp)
                                        Text(zona.motivo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Ver detalle")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
