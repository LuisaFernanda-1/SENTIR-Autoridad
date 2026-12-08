package com.ufpso.sentir.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ufpso.sentir.datos.descargarReporte
import com.ufpso.sentir.ui.componentes.*
import com.ufpso.sentir.ui.viewmodel.*

@Composable
fun ReporteScreen(nav: NavController, emergenciaId: Int, pestanaInicial: Int) {
    var pestana by remember { mutableIntStateOf(pestanaInicial) }

    Scaffold(
        topBar = {
            BarraSuperior("Reportes", onAtras = if (emergenciaId != 0) {
                { nav.popBackStack() }
            } else null)
        },
        bottomBar = { BarraInferior(nav, "reporte") }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            TabRow(selectedTabIndex = pestana, containerColor = Color.White) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("Nuevo reporte") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("Reportes anteriores") })
            }
            if (pestana == 0) {
                NuevoReporte(nav, emergenciaId)
            } else {
                ReportesAnteriores()
            }
        }
    }
}

@Composable
private fun NuevoReporte(nav: NavController, emergenciaId: Int) {
    val vm: ReporteViewModel = viewModel { ReporteViewModel(emergenciaId) }

    SegunEstado(vm.estado, onReintentar = { vm.cargar() }) { lista ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TextoAyuda("Completa los pasos para crear el reporte")

            Paso(1, "Elige la emergencia", "El reporte tendrá los datos de esta emergencia")
            Desplegable(
                valor = vm.elegida?.nombre ?: "Selecciona una emergencia",
                opciones = lista.map { it.nombre },
                onElegir = { i -> vm.elegida = lista[i] }
            )

            Paso(2, "Elige el tipo de reporte", "Define qué información incluirá")
            Desplegable(valor = vm.tipo, opciones = TIPOS_REPORTE, onElegir = { i -> vm.tipo = TIPOS_REPORTE[i] })

            Paso(3, "Elige el formato", "PDF sirve para compartir o imprimir. CSV se abre en Excel")
            Desplegable(valor = vm.formato, opciones = FORMATOS, onElegir = { i -> vm.formato = FORMATOS[i] })

            Paso(4, "Revisa las opciones", null)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = vm.incluirZonas, onCheckedChange = { vm.incluirZonas = it })
                Text("Incluir los datos de todas las zonas")
            }

            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { vm.generar(onListo = { nav.navigate("generado") }) },
                enabled = vm.elegida != null && !vm.generando,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (vm.generando) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Filled.Description, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generar reporte", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun ReportesAnteriores() {
    val context = LocalContext.current
    val vm: ReportesAnterioresViewModel = viewModel()

    Column(Modifier.padding(16.dp)) {
        TextoAyuda("Toca \"Descargar\" para guardar un reporte en tu celular")
        Spacer(Modifier.height(8.dp))
        SegunEstado(vm.estado, onReintentar = { vm.cargar() }, textoCargando = "Cargando reportes...") { reportes ->
            if (reportes.isEmpty()) {
                PantallaVacia("Todavía no has generado reportes")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(reportes, key = { it.id }) { r ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(r.nombre, fontWeight = FontWeight.Bold)
                                    Text("${r.tipo} · ${r.formato}", fontSize = 13.sp)
                                    Text(r.fecha, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { descargarReporte(context, r) }) {
                                    Icon(Icons.Filled.Download, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Descargar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Título de cada paso con su número en un círculo
@Composable
private fun Paso(numero: Int, titulo: String, ayuda: String?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text("$numero", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(titulo, fontWeight = FontWeight.Bold)
            if (ayuda != null) Text(ayuda, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// Lista desplegable sencilla: un botón con borde que abre un menú
@Composable
private fun Desplegable(valor: String, opciones: List<String>, onElegir: (Int) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { abierto = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(valor, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Abrir opciones")
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEachIndexed { i, texto ->
                DropdownMenuItem(text = { Text(texto) }, onClick = {
                    onElegir(i)
                    abierto = false
                })
            }
        }
    }
}
