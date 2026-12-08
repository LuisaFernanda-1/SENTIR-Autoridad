package com.ufpso.sentir.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ufpso.sentir.datos.EmergenciaItem
import com.ufpso.sentir.ui.componentes.*
import com.ufpso.sentir.ui.viewmodel.*

@Composable
fun EmergenciasScreen(nav: NavController) {
    val vm: EmergenciasViewModel = viewModel()
    val estado = vm.estado


    Scaffold(
        topBar = { BarraSuperior("Emergencias activas") },
        bottomBar = { BarraInferior(nav, "emergencias") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.navigate("registrar") },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Registrar") }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = vm.busqueda,
                onValueChange = { vm.buscar(it) },
                placeholder = { Text("Buscar emergencia por nombre") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = vm.filtro == null, onClick = { vm.filtrar(null) }, label = { Text("Todas") })
                listOf("alta", "media", "baja").forEach { g ->
                    FilterChip(
                        selected = vm.filtro == g,
                        onClick = { vm.filtrar(g) },
                        label = { Text(g.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
            TextoAyuda("Toca una emergencia para ver su resumen")
            Spacer(Modifier.height(8.dp))

            SegunEstado(estado, onReintentar = { vm.cargar() }, textoCargando = "Cargando emergencias...") { lista ->
                if (lista.isEmpty()) {
                    PantallaVacia(
                        if (vm.filtro == null && vm.busqueda.isBlank()) "No hay emergencias activas en este momento"
                        else "No hay emergencias que coincidan con la búsqueda"
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 88.dp)) {
                        items(lista, key = { it.id }) { emergencia ->
                            TarjetaEmergencia(emergencia) { nav.navigate("panorama/${emergencia.id}") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaEmergencia(e: EmergenciaItem, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoCirculo(iconoTipo(e.tipo))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(e.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                ChipGravedad(e.gravedad)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Inicio: ${e.fechaInicio}", fontSize = 13.sp)
                }
                val zonas = if (e.zonasAfectadas == 1) "1 zona" else "${e.zonasAfectadas} zonas"
                Text("$zonas · ${e.personasAfectadas} personas afectadas", fontSize = 13.sp)
                Text(e.motivo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Ver resumen")
        }
    }
}
