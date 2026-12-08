package com.ufpso.sentir.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ufpso.sentir.datos.Inicio
import com.ufpso.sentir.datos.Sesion
import com.ufpso.sentir.ui.componentes.*
import com.ufpso.sentir.ui.viewmodel.*
import com.ufpso.sentir.ui.tema.RojoAlta

@Composable
fun InicioScreen(nav: NavController) {
    val vm: InicioViewModel = viewModel()
    val estado = vm.estado


    Scaffold(
        topBar = { BarraSuperior("Hola, ${Sesion.entidad}") },
        bottomBar = { BarraInferior(nav, "inicio") }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            SegunEstado(estado, onReintentar = { vm.cargar() }) { datos ->
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextoAyuda("Este es el resumen de hoy")
                    TarjetaContador(Icons.Filled.Warning, datos.emergenciasActivas, "emergencias activas", true)
                    TarjetaContador(Icons.Filled.Description, datos.reportesGenerados, "reportes generados", false)
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { nav.navigate("emergencias") },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text("Ver emergencias activas", fontSize = 16.sp) }
                    OutlinedButton(
                        onClick = { nav.navigate("registrar") },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Filled.AddLocationAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Registrar emergencia", fontSize = 16.sp)
                    }
                    OutlinedButton(
                        onClick = { nav.navigate("mapa") },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ver mapa general", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaContador(icono: ImageVector, numero: Int, texto: String, rojo: Boolean) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icono, contentDescription = null, modifier = Modifier.size(40.dp),
                tint = if (rojo) RojoAlta else MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text("$numero", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(texto, fontSize = 16.sp)
            }
        }
    }
}
